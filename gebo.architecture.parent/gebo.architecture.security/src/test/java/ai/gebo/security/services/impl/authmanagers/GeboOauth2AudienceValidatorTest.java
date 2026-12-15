/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl.authmanagers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;

/**
 * The audience gate that keeps a validly-signed token from another client of the
 * same issuer out of this resource server: accept only when the token's {@code aud}
 * or its {@code client_id} names an audience this registration declared.
 */
class GeboOauth2AudienceValidatorTest {

	private static final List<String> ACCEPTED = List.of("gebo-api");

	private static Jwt.Builder baseJwt() {
		return Jwt.withTokenValue("token").header("alg", "RS256").issuedAt(Instant.now())
				.expiresAt(Instant.now().plusSeconds(300)).subject("jane@example.com");
	}

	@Test
	void acceptsWhenAudMatches() {
		Jwt jwt = baseJwt().audience(List.of("gebo-api")).build();
		assertThat(new GeboOauth2AudienceValidator(ACCEPTED).validate(jwt).hasErrors()).isFalse();
	}

	@Test
	void acceptsWhenOneOfSeveralAudMatches() {
		Jwt jwt = baseJwt().audience(List.of("other-service", "gebo-api")).build();
		assertThat(new GeboOauth2AudienceValidator(ACCEPTED).validate(jwt).hasErrors()).isFalse();
	}

	@Test
	void acceptsCognitoAccessTokenViaClientId() {
		// Cognito access tokens carry no aud; the recipient is the client_id claim.
		Jwt jwt = baseJwt().claim("client_id", "gebo-api").build();
		assertThat(new GeboOauth2AudienceValidator(ACCEPTED).validate(jwt).hasErrors()).isFalse();
	}

	@Test
	void acceptsDefaultKeycloakAccessTokenViaAzp() {
		// What a default Keycloak realm issues for a user: addressed to its own account
		// service, the requesting client named only in azp.
		Jwt jwt = baseJwt().audience(List.of("account")).claim("azp", "gebo-api").build();
		assertThat(new GeboOauth2AudienceValidator(ACCEPTED).validate(jwt).hasErrors()).isFalse();
	}

	@Test
	void rejectsKeycloakTokenRequestedByAnotherClientOfTheRealm() {
		// the threat the check exists for: another application of the same realm
		Jwt jwt = baseJwt().audience(List.of("account")).claim("azp", "some-other-app").build();
		assertThat(new GeboOauth2AudienceValidator(ACCEPTED).validate(jwt).hasErrors()).isTrue();
	}

	@Test
	void aDistinctAudienceKeepsTheStrictReading() {
		// A deployment wanting the strict reading accepts an audience of its own, given
		// by a Keycloak audience mapper, distinct from the client id: a token this
		// deployment's own client obtained for another API names only the client.
		List<String> strict = List.of("gebo-api-resource");
		Jwt forAnotherApi = baseJwt().audience(List.of("another-api")).claim("azp", "gebo-api").build();
		Jwt forGebo = baseJwt().audience(List.of("gebo-api-resource")).claim("azp", "gebo-api").build();
		assertThat(new GeboOauth2AudienceValidator(strict).validate(forAnotherApi).hasErrors()).isTrue();
		assertThat(new GeboOauth2AudienceValidator(strict).validate(forGebo).hasErrors()).isFalse();
	}

	@Test
	void rejectsTokenForAnotherClient() {
		Jwt jwt = baseJwt().audience(List.of("some-other-app")).claim("client_id", "some-other-app").build();
		assertThat(new GeboOauth2AudienceValidator(ACCEPTED).validate(jwt).hasErrors()).isTrue();
	}

	@Test
	void rejectsTokenWithNoAudienceInformation() {
		Jwt jwt = baseJwt().build();
		assertThat(new GeboOauth2AudienceValidator(ACCEPTED).validate(jwt).hasErrors()).isTrue();
	}

	@Test
	void refusesToBeBuiltWithNoAcceptedAudiences() {
		// A caller with nothing to enforce must not install the validator at all,
		// rather than install one that accepts everything.
		assertThatThrownBy(() -> new GeboOauth2AudienceValidator(List.of()))
				.isInstanceOf(IllegalArgumentException.class);
	}

	private static Oauth2RuntimeConfiguration configuration(String clientId, List<String> audiences) {
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId("keycloak-1");
		if (clientId != null) {
			GeboOauth2SecretContent client = new GeboOauth2SecretContent();
			client.setClientId(clientId);
			configuration.setClient(client);
		}
		configuration.setResourceServerAudiences(audiences);
		return configuration;
	}

	@Test
	void aConfigurationAcceptsTheAudiencesItLists() {
		// and those only: its own client id is one more value to list
		assertThat(GeboOauth2AudienceValidator.acceptedBy(configuration("gebo-ai", List.of("office-plugin", "proxy"))))
				.containsExactly("office-plugin", "proxy");
	}

	@Test
	void aConfigurationThatListsNoAudienceAcceptsItsOwnClientId() {
		assertThat(GeboOauth2AudienceValidator.acceptedBy(configuration("gebo-ai", null))).containsExactly("gebo-ai");
		assertThat(GeboOauth2AudienceValidator.acceptedBy(configuration("gebo-ai", List.of())))
				.containsExactly("gebo-ai");
		// what an editor may leave behind is no audience either
		assertThat(GeboOauth2AudienceValidator.acceptedBy(configuration("gebo-ai", Arrays.asList(" ", null))))
				.containsExactly("gebo-ai");
	}

	@Test
	void aConfigurationWithNoAudienceAndNoKnownClientAcceptsNothing() {
		// the client of a stored configuration is not there when its secret cannot be read
		assertThat(GeboOauth2AudienceValidator.acceptedBy(configuration(null, null))).isEmpty();
		assertThat(GeboOauth2AudienceValidator.acceptedBy(null)).isEmpty();

		Jwt forItsOwnClient = baseJwt().audience(List.of("gebo-ai")).claim("azp", "gebo-ai").build();
		assertThat(GeboOauth2AudienceValidator.refusingEveryToken().validate(forItsOwnClient).hasErrors()).isTrue();
		assertThat(GeboOauth2AudienceValidator.refusingEveryToken().validate(baseJwt().build()).hasErrors()).isTrue();
	}
}
