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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.GJwtAuthenticationConverter;
import ai.gebo.security.services.impl.GOpaqueTokenAuthenticationConverter;

/**
 * The four converters of a provider's validated token (JWT and opaque, servlet and
 * reactive) say who the token is by the rule of the configuration that validated
 * it, the one of the browser login: not by a claim list of their own. They create
 * nobody: a token that is no user leaves as not found, for the provisioner. And they
 * write what the token says of its user only when the user does not carry it yet.
 */
class Oauth2TokenConvertersTest {

	private static final String CONFIGURATION = "keycloak-company";
	private static final String SUBJECT = "0b0e5b1c-permanent-id";
	private static final String EMAIL = "anna.bianchi@example.com";
	private static final String TOKEN = "the-token";

	private IGUsersAdminService users;
	private UserDetailsService userDetails;
	private Oauth2TokenUserLoader loader;
	private Oauth2RuntimeConfiguration configuration;

	@BeforeEach
	void setUp() {
		users = mock(IGUsersAdminService.class);
		// every username it is asked for is an enabled user with the role USER
		userDetails = mock(UserDetailsService.class);
		when(userDetails.loadUserByUsername(anyString())).thenAnswer(invocation -> User
				.withUsername(invocation.<String>getArgument(0)).password("").authorities("USER").build());
		loader = new Oauth2TokenUserLoader(users, userDetails);
		configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(CONFIGURATION);
		configuration.setProvider(AuthProvider.keycloak);
		configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
	}

	private static Map<String, Object> claims(Object... namesAndValues) {
		Map<String, Object> claims = new LinkedHashMap<>();
		for (int i = 0; i < namesAndValues.length; i += 2) {
			claims.put((String) namesAndValues[i], namesAndValues[i + 1]);
		}
		return claims;
	}

	private static Jwt jwt(Map<String, Object> claims) {
		return Jwt.withTokenValue(TOKEN).header("alg", "RS256").claims(all -> all.putAll(claims)).build();
	}

	private static OAuth2AuthenticatedPrincipal introspected(Map<String, Object> attributes) {
		return new DefaultOAuth2AuthenticatedPrincipal(attributes, List.of());
	}

	/** A user as the store holds it. */
	private static EditableUser stored(String username, String registrationId, String subject, String email) {
		EditableUser user = new EditableUser();
		user.setUsername(username);
		user.setAuthProvider(AuthProvider.keycloak);
		user.setOauth2RegistrationId(registrationId);
		user.setOauth2Subject(subject);
		user.setEmail(email);
		return user;
	}

	// --- the JWT converter of the servlet chain ------------------------------------

	@Test
	void aJwtIsTheUserThatCarriesItsPermanentIdWhateverItsEmailSays() {
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
				.thenReturn(stored(EMAIL, CONFIGURATION, SUBJECT, "anna.rossi@example.com"));
		Jwt token = jwt(claims("sub", SUBJECT, "email", "anna.rossi@example.com"));

		AbstractAuthenticationToken authentication = new GJwtAuthenticationConverter(loader).convert(token,
				configuration);

		assertThat(authentication).isInstanceOf(JwtAuthenticationToken.class);
		assertThat(authentication.getName()).isEqualTo(EMAIL);
		assertThat(authentication.getAuthorities()).extracting(Object::toString).containsExactly("USER");
		assertThat(((JwtAuthenticationToken) authentication).getToken()).isSameAs(token);
		verify(users, never()).findUserByUsername(anyString());
	}

	/** The configuration decides: the same token is another user through a configuration that matches by login name. */
	@Test
	void aJwtIsMatchedByTheRuleOfTheConfigurationGivenWithTheCall() {
		when(users.findUserByUsername(EMAIL)).thenReturn(stored(EMAIL, CONFIGURATION, SUBJECT, EMAIL));
		when(users.findUserByUsername("abianchi")).thenReturn(stored("abianchi", "keycloak-by-name", SUBJECT, EMAIL));
		Oauth2RuntimeConfiguration byLoginName = new Oauth2RuntimeConfiguration(configuration);
		byLoginName.setRegistrationId("keycloak-by-name");
		byLoginName.setUserMatching(Oauth2UserMatching.LOGIN_NAME);
		Jwt token = jwt(claims("sub", SUBJECT, "email", "Anna.Bianchi@Example.com", "preferred_username", "ABianchi"));
		// one converter for every request and every configuration: it holds none
		GJwtAuthenticationConverter converter = new GJwtAuthenticationConverter(loader);

		assertThat(converter.convert(token, configuration).getName()).isEqualTo(EMAIL);
		assertThat(converter.convert(token, byLoginName).getName()).isEqualTo("abianchi");
	}

	/** It used to create the user itself where every identity is trusted: that is the provisioner's alone now. */
	@Test
	void aJwtOfNobodyIsNotFoundAndNobodyIsCreatedHere() {
		Jwt token = jwt(claims("sub", SUBJECT, "email", EMAIL));

		assertThatThrownBy(() -> new GJwtAuthenticationConverter(loader).convert(token, configuration))
				.isInstanceOf(UsernameNotFoundException.class).hasMessageContaining("unknownIdentity")
				// the reason, never what a claim holds
				.hasMessageNotContaining(EMAIL).hasMessageNotContaining(SUBJECT);
		verify(users, never()).createUserIfNotExists(any());
		verifyNoInteractions(userDetails);
	}

	/** What the resolver refuses is no user either: the user details are not even asked. */
	@Test
	void aJwtOfAUserOfAnotherConfigurationOrProviderIsNotFound() {
		when(users.findUserByUsername(EMAIL)).thenReturn(stored(EMAIL, "keycloak-partners", null, EMAIL));
		Jwt token = jwt(claims("sub", SUBJECT, "email", EMAIL));

		assertThatThrownBy(() -> new GJwtAuthenticationConverter(loader).convert(token, configuration))
				.isInstanceOf(UsernameNotFoundException.class).hasMessageContaining("otherLoginConfiguration");

		EditableUser local = stored(EMAIL, null, null, null);
		local.setAuthProvider(AuthProvider.local);
		when(users.findUserByUsername(EMAIL)).thenReturn(local);
		assertThatThrownBy(() -> new GJwtAuthenticationConverter(loader).convert(token, configuration))
				.isInstanceOf(UsernameNotFoundException.class).hasMessageContaining("authProviderMismatch");
		verify(userDetails, never()).loadUserByUsername(anyString());
	}

	/**
	 * The user details service answers the platform's own identity by its name. It is
	 * asked only for the username of a stored user, never for a name read in a claim.
	 */
	@Test
	void aNameReadInAClaimIsNeverHandedToTheUserDetailsService() {
		Jwt token = jwt(claims("sub", SUBJECT, "email", "system@gebo.ai", "preferred_username", "system@gebo.ai"));

		assertThatThrownBy(() -> new GJwtAuthenticationConverter(loader).convert(token, configuration))
				.isInstanceOf(UsernameNotFoundException.class);
		verifyNoInteractions(userDetails);
	}

	/** A disabled account is refused by the user details service, and nothing is written on it. */
	@Test
	void aJwtOfADisabledUserIsRefusedAndNothingIsRecorded() {
		when(users.findUserByUsername(EMAIL)).thenReturn(stored(EMAIL, null, null, null));
		when(userDetails.loadUserByUsername(EMAIL)).thenThrow(new UsernameNotFoundException("User is disabled"));

		assertThatThrownBy(() -> new GJwtAuthenticationConverter(loader)
				.convert(jwt(claims("sub", SUBJECT, "email", EMAIL)), configuration))
				.isInstanceOf(UsernameNotFoundException.class);
		verify(users, never()).recordOauth2Identity(any());
	}

	// --- what a token says of its user is written once ------------------------------

	/** A user stored before users were bound to a configuration gets its configuration and permanent id. */
	@Test
	void theFirstTokenOfAUserNotBoundYetRecordsItsIdentity() {
		when(users.findUserByUsername(EMAIL)).thenReturn(stored(EMAIL, null, null, null));

		new GJwtAuthenticationConverter(loader).convert(jwt(claims("sub", SUBJECT, "email", "Anna.Bianchi@Example.com")),
				configuration);

		verify(users).recordOauth2Identity(
				new Oauth2UserIdentity(EMAIL, AuthProvider.keycloak, CONFIGURATION, SUBJECT, EMAIL));
	}

	/** Every request converts its token: one that says nothing new writes nothing. */
	@Test
	void aTokenThatSaysNothingNewWritesNothing() {
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
				.thenReturn(stored(EMAIL, CONFIGURATION, SUBJECT, EMAIL));
		GJwtAuthenticationConverter converter = new GJwtAuthenticationConverter(loader);

		for (int request = 0; request < 3; request++) {
			converter.convert(jwt(claims("sub", SUBJECT, "email", EMAIL)), configuration);
			// an access token that carries no e-mail says nothing of the stored one
			converter.convert(jwt(claims("sub", SUBJECT)), configuration);
		}

		verify(users, never()).recordOauth2Identity(any());
		verify(userDetails, times(6)).loadUserByUsername(EMAIL);
	}

	@Test
	void anotherEmailOnTheTokenIsWritten() {
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
				.thenReturn(stored(EMAIL, CONFIGURATION, SUBJECT, EMAIL));

		new GJwtAuthenticationConverter(loader).convert(jwt(claims("sub", SUBJECT, "email", "anna@new.example")),
				configuration);

		verify(users).recordOauth2Identity(
				new Oauth2UserIdentity(EMAIL, AuthProvider.keycloak, CONFIGURATION, SUBJECT, "anna@new.example"));
	}

	/** The token is its user's whether or not that could be written. */
	@Test
	void aRecordingThatFailsDoesNotRefuseTheToken() {
		when(users.findUserByUsername(EMAIL)).thenReturn(stored(EMAIL, null, null, null));
		when(users.recordOauth2Identity(any())).thenThrow(new IllegalStateException("the store is away"));

		AbstractAuthenticationToken authentication = new GJwtAuthenticationConverter(loader)
				.convert(jwt(claims("sub", SUBJECT, "email", EMAIL)), configuration);

		assertThat(authentication.getName()).isEqualTo(EMAIL);
	}

	// --- the opaque token converter of the servlet chain ----------------------------

	/** What a Cognito introspection answers: no e-mail, the login under "username". */
	@Test
	void anOpaqueTokenIsMatchedByTheSameRule() {
		configuration.setProvider(AuthProvider.aws_cognito);
		configuration.setUserMatching(Oauth2UserMatching.LOGIN_NAME);
		EditableUser user = stored("abianchi", CONFIGURATION, SUBJECT, EMAIL);
		user.setAuthProvider(AuthProvider.aws_cognito);
		when(users.findUserByUsername("abianchi")).thenReturn(user);
		Map<String, Object> answered = claims("active", true, "username", "ABianchi", "client_id", "gebo");

		Authentication authentication = new GOpaqueTokenAuthenticationConverter(loader).convert(TOKEN,
				introspected(answered), configuration);

		assertThat(authentication).isInstanceOf(BearerTokenAuthentication.class);
		assertThat(authentication.getName()).isEqualTo("abianchi");
		assertThat(authentication.getAuthorities()).extracting(Object::toString).containsExactly("USER");
		assertThat(((BearerTokenAuthentication) authentication).getTokenAttributes()).containsEntry("username",
				"ABianchi");
		assertThat(((BearerTokenAuthentication) authentication).getToken().getTokenValue()).isEqualTo(TOKEN);
	}

	@Test
	void anOpaqueTokenOfNobodyIsNotFoundAndNobodyIsCreatedHere() {
		assertThatThrownBy(() -> new GOpaqueTokenAuthenticationConverter(loader).convert(TOKEN,
				introspected(claims("sub", SUBJECT, "email", EMAIL)), configuration))
				.isInstanceOf(UsernameNotFoundException.class);
		verify(users, never()).createUserIfNotExists(any());
	}

	/** It used to fall back on "sub" as a username: a token with nothing to match by is nobody. */
	@Test
	void anOpaqueTokenWithoutTheConfiguredFieldIsNotFound() {
		assertThatThrownBy(() -> new GOpaqueTokenAuthenticationConverter(loader).convert(TOKEN,
				introspected(claims("sub", SUBJECT, "scope", "openid")), configuration))
				.isInstanceOf(UsernameNotFoundException.class).hasMessageContaining("noUsernameClaim");
		verifyNoInteractions(userDetails);
	}

	// --- the reactive converters -----------------------------------------------------

	@Test
	void theReactiveJwtConverterMatchesByTheRuleOfItsConfiguration() {
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
				.thenReturn(stored(EMAIL, CONFIGURATION, SUBJECT, EMAIL));
		GOauth2ResourceServerUserProvisioner provisioner = mock(GOauth2ResourceServerUserProvisioner.class);

		AbstractAuthenticationToken authentication = new GReactiveJwtAuthenticationConverter(loader, provisioner,
				configuration).convert(jwt(claims("sub", SUBJECT, "email", "anna.rossi@example.com"))).block();

		assertThat(authentication.getName()).isEqualTo(EMAIL);
		verifyNoInteractions(provisioner);
	}

	/** A token that is no user goes to the provisioner, with the configuration, and is looked for again. */
	@Test
	void theReactiveJwtConverterHandsATokenOfNobodyToTheProvisioner() {
		Map<String, Object> tokenClaims = claims("sub", SUBJECT, "email", EMAIL);
		GOauth2ResourceServerUserProvisioner provisioner = mock(GOauth2ResourceServerUserProvisioner.class);
		when(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, tokenClaims)).thenAnswer(invocation -> {
			// the provisioner created the user
			when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
					.thenReturn(stored(EMAIL, CONFIGURATION, SUBJECT, EMAIL));
			return true;
		});
		GReactiveJwtAuthenticationConverter converter = new GReactiveJwtAuthenticationConverter(loader, provisioner,
				configuration);

		assertThat(converter.convert(jwt(tokenClaims)).block().getName()).isEqualTo(EMAIL);
		verify(provisioner).provisionOnValidatedUnknownUser(configuration, TOKEN, tokenClaims);
	}

	@Test
	void theReactiveJwtConverterRefusesATokenTheProvisionerDeclines() {
		GOauth2ResourceServerUserProvisioner provisioner = mock(GOauth2ResourceServerUserProvisioner.class);
		GReactiveJwtAuthenticationConverter converter = new GReactiveJwtAuthenticationConverter(loader, provisioner,
				configuration);
		Jwt token = jwt(claims("sub", SUBJECT, "email", EMAIL));

		assertThatThrownBy(() -> converter.convert(token).block()).isInstanceOf(UsernameNotFoundException.class);
		assertThatThrownBy(() -> new GReactiveJwtAuthenticationConverter(loader, null, configuration).convert(token)
				.block()).isInstanceOf(UsernameNotFoundException.class);
	}

	@Test
	void theReactiveOpaqueConverterMatchesByTheRuleOfItsConfiguration() {
		when(users.findUserByUsername(EMAIL)).thenReturn(stored(EMAIL, CONFIGURATION, SUBJECT, EMAIL));
		GOauth2ResourceServerUserProvisioner provisioner = mock(GOauth2ResourceServerUserProvisioner.class);

		Authentication authentication = new GReactiveOpaqueTokenAuthenticationConverter(loader, provisioner,
				configuration).convert(TOKEN, introspected(claims("email", "Anna.Bianchi@Example.com"))).block();

		assertThat(authentication).isInstanceOf(BearerTokenAuthentication.class);
		assertThat(authentication.getName()).isEqualTo(EMAIL);
		verifyNoInteractions(provisioner);
	}

	@Test
	void theReactiveOpaqueConverterHandsATokenOfNobodyToTheProvisioner() {
		Map<String, Object> answered = claims("sub", SUBJECT, "email", EMAIL);
		GOauth2ResourceServerUserProvisioner provisioner = mock(GOauth2ResourceServerUserProvisioner.class);
		when(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, answered)).thenAnswer(invocation -> {
			when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
					.thenReturn(stored(EMAIL, CONFIGURATION, SUBJECT, EMAIL));
			return true;
		});

		Authentication authentication = new GReactiveOpaqueTokenAuthenticationConverter(loader, provisioner,
				configuration).convert(TOKEN, introspected(answered)).block();

		assertThat(authentication.getName()).isEqualTo(EMAIL);
	}
}
