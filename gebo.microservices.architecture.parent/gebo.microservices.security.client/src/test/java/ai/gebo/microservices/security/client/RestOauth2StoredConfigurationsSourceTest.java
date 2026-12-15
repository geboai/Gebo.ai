/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.microservices.security.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;

/**
 * What a service that does not keep the OAuth2 configurations does with heimdall's:
 * reading them as they are stored, keeping the list a short time, giving copies,
 * and having none when heimdall does not answer.
 */
class RestOauth2StoredConfigurationsSourceTest {

	private static final String URL = HeimdallStub.BASE_URL + "/" + HeimdallStub.BASE_PATH
			+ "/findStoredOauth2Configurations";
	private static final String TWO = "[{\"registrationId\":\"keycloak-1\",\"provider\":\"keycloak\","
			+ "\"configurationType\":\"AUTHENTICATION\",\"clientSecretId\":\"secret-1\","
			+ "\"resourceServerAudiences\":[\"gebo-ai\",\"office-plugin\"],\"userMatching\":\"EMAIL\"},"
			+ "{\"registrationId\":\"google-1\",\"provider\":\"google\",\"configurationType\":\"INTEGRATION\","
			+ "\"clientSecretId\":\"secret-2\"}]";

	private HeimdallStub heimdall;
	private RestOauth2StoredConfigurationsSource source;

	@BeforeEach
	void setUp() {
		heimdall = new HeimdallStub();
		source = sourceWithTtl(Duration.ofMinutes(10));
	}

	private RestOauth2StoredConfigurationsSource sourceWithTtl(Duration ttl) {
		return new RestOauth2StoredConfigurationsSource(heimdall.webClient(), HeimdallStub.urlResolver(),
				() -> "service-token", HeimdallStub.MICROSERVICE_ID, HeimdallStub.BASE_PATH, new GeboTtlCache(ttl, 100));
	}

	@Test
	void theConfigurationsAreReadAsHeimdallStoresThem() {
		heimdall.answers(TWO);

		List<Oauth2RuntimeConfiguration> read = source.getConfigurations();

		assertThat(read).extracting(Oauth2RuntimeConfiguration::getRegistrationId).containsExactly("keycloak-1",
				"google-1");
		Oauth2RuntimeConfiguration keycloak = read.get(0);
		assertThat(keycloak.getProvider()).isEqualTo(AuthProvider.keycloak);
		assertThat(keycloak.getConfigurationType()).isEqualTo(Oauth2ConfigurationType.AUTHENTICATION);
		assertThat(keycloak.getClientSecretId()).isEqualTo("secret-1");
		assertThat(keycloak.getResourceServerAudiences()).containsExactly("gebo-ai", "office-plugin");
		assertThat(keycloak.getClient()).isNull();
		HeimdallStub.Sent sent = heimdall.last();
		assertThat(sent.method()).isEqualTo(HttpMethod.GET);
		assertThat(sent.url()).hasToString(URL);
		assertThat(sent.headers().getFirst("Authorization")).isEqualTo("Bearer service-token");
	}

	@Test
	void oneIsFoundByItsRegistrationIdAndAnUnknownOneIsNot() {
		heimdall.answers(TWO);

		assertThat(source.findByCode("google-1").getProvider()).isEqualTo(AuthProvider.google);
		assertThat(source.findByCode("deleted-1")).isNull();
		assertThat(source.findByCode(null)).isNull();
	}

	@Test
	void theListIsKeptForItsTimeAndEachReadGivesCopies() {
		heimdall.answers(TWO);

		Oauth2RuntimeConfiguration first = source.findByCode("keycloak-1");
		// what a caller does to its copy (the DAO completes it with endpoints and client)
		first.setDescription("changed by the caller");
		Oauth2RuntimeConfiguration second = source.findByCode("keycloak-1");

		assertThat(heimdall.requests).hasSize(1);
		assertThat(second).isNotSameAs(first);
		assertThat(second.getDescription()).isNull();
	}

	@Test
	void aChangeOnHeimdallIsSeenWhenTheTimeIsOver() {
		source = sourceWithTtl(Duration.ZERO);
		heimdall.answers(TWO);
		assertThat(source.getConfigurations()).hasSize(2);

		heimdall.answers("[]");

		assertThat(source.getConfigurations()).isEmpty();
		assertThat(heimdall.requests).hasSize(2);
	}

	@Test
	void whenHeimdallDoesNotAnswerThereAreNoneAndItIsAskedAgain() {
		heimdall.fails(HttpStatus.SERVICE_UNAVAILABLE);

		assertThat(source.getConfigurations()).isEmpty();
		assertThat(source.findByCode("keycloak-1")).isNull();

		heimdall.answers(TWO);
		assertThat(source.findByCode("keycloak-1")).isNotNull();
		assertThat(heimdall.requests).hasSize(3);
	}
}
