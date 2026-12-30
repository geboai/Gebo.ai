/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.client.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.util.ReflectionTestUtils;

import ai.gebo.microservices.cluster.config.GeboClusterCommonsAutoConfiguration;
import ai.gebo.microservices.security.client.RestExternalTokenSessionDirectory;
import ai.gebo.microservices.security.client.RestIdentityAssertionGrantSource;
import ai.gebo.microservices.security.client.RestOauth2StoredConfigurationsSource;
import ai.gebo.microservices.security.client.SessionActivityForwarder;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.config.GeboMicroservicesTopologyAutoConfiguration;
import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.services.GatewayRequestOrigins;
import ai.gebo.security.services.IGAuthenticatedTokenObserver;
import ai.gebo.security.services.IGExternalTokenSessionDirectory;
import ai.gebo.security.services.IGIdentityAssertionGrantSource;
import ai.gebo.security.services.IGOauth2StoredConfigurationsSource;
import ai.gebo.security.services.IGInstallationIdProvider;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.security.services.IGIssuedTokenRevocationChecker;
import ai.gebo.security.services.IGUsersAdminService;

/**
 * Where the security client reaches heimdall: through the topology, with the
 * load-balanced WebClient, or - with the topology switched off - at its
 * {@code base-url}, with a plain one.
 */
class GeboSecurityMicroserviceClientAutoConfigurationTest {

	private static final String HEIMDALL = "heimdall_gebo_ai";

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(GeboMicroservicesTopologyAutoConfiguration.class,
					GeboClusterCommonsAutoConfiguration.class, GeboSecurityMicroserviceClientAutoConfiguration.class))
			.withBean(GeboSecurityConfig.class, () -> mock(GeboSecurityConfig.class))
			.withBean(IGSecurityAuditLoggerService.class, () -> mock(IGSecurityAuditLoggerService.class));

	private static GeboMicroserviceUrlResolver urlResolverOf(Object client) {
		return (GeboMicroserviceUrlResolver) ReflectionTestUtils.getField(client, "urlResolver");
	}

	@Test
	void withTheTopologyOnHeimdallIsReachedThroughIt() {
		runner.run(context -> {
			assertThat(context).hasNotFailed()
					.hasBean(GeboSecurityMicroserviceClientAutoConfiguration.WEB_CLIENT_BUILDER_BEAN)
					.hasBean(GeboSecurityMicroserviceClientAutoConfiguration.WEB_CLIENT_BEAN)
					.hasSingleBean(IGSecurityDirectory.class).hasSingleBean(IGUsersAdminService.class)
					.hasSingleBean(IGIssuedTokenRevocationChecker.class);
			assertThat(context.getBeanFactory()
					.getBeanDefinition(GeboSecurityMicroserviceClientAutoConfiguration.WEB_CLIENT_BEAN)
					.getFactoryMethodName()).isEqualTo("geboSecurityClientWebClient");
			GeboMicroserviceUrlResolver topology = context.getBean(GeboMicroserviceUrlResolver.class);
			assertThat(urlResolverOf(context.getBean(IGSecurityDirectory.class))).isSameAs(topology);
			assertThat(urlResolverOf(context.getBean(IGUsersAdminService.class))).isSameAs(topology);
			assertThat(urlResolverOf(context.getBean(IGIssuedTokenRevocationChecker.class))).isSameAs(topology);
		});
	}

	@Test
	void withTheTopologyOffHeimdallIsReachedAtTheBaseUrlWithAPlainWebClient() {
		runner.withPropertyValues("gebo.microservices.topology.enabled=false",
				"ai.gebo.security.client.base-url=http://gebo-ai:12999").run(context -> {
					assertThat(context).hasNotFailed()
							.doesNotHaveBean(GeboSecurityMicroserviceClientAutoConfiguration.WEB_CLIENT_BUILDER_BEAN)
							.hasBean(GeboSecurityMicroserviceClientAutoConfiguration.WEB_CLIENT_BEAN)
							.doesNotHaveBean(GeboMicroserviceUrlResolver.class);
					assertThat(context.getBeanFactory()
							.getBeanDefinition(GeboSecurityMicroserviceClientAutoConfiguration.WEB_CLIENT_BEAN)
							.getFactoryMethodName()).isEqualTo("geboSecurityClientDirectWebClient");
					for (Object client : new Object[] { context.getBean(IGSecurityDirectory.class),
							context.getBean(IGUsersAdminService.class),
							context.getBean(IGInstallationIdProvider.class) }) {
						assertThat(urlResolverOf(client).baseUrlForMicroserviceId(HEIMDALL))
								.contains("http://gebo-ai:12999");
					}
				});
	}

	@Test
	void withTheTopologyOffAndNoBaseUrlTheServiceDoesNotStart() {
		runner.withPropertyValues("gebo.microservices.topology.enabled=false")
				.run(context -> assertThat(context).hasFailed().getFailure().rootCause()
						.hasMessageContaining("ai.gebo.security.client.base-url"));
	}

	/**
	 * The sessions activity of a service is forwarded to heimdall by an observer of the
	 * tokens that authenticate its requests, every two minutes unless configured.
	 */
	@Test
	void theSessionsActivityIsForwardedToHeimdall() {
		runner.run(context -> {
			assertThat(context).hasNotFailed().hasSingleBean(IGAuthenticatedTokenObserver.class)
					// the service sits behind the gateway
					.hasSingleBean(GatewayRequestOrigins.class);
			SessionActivityForwarder forwarder = context.getBean(SessionActivityForwarder.class);
			assertThat(urlResolverOf(forwarder)).isSameAs(context.getBean(GeboMicroserviceUrlResolver.class));
			assertThat(ReflectionTestUtils.getField(forwarder, "interval")).isEqualTo(Duration.ofMinutes(2));
		});
		runner.withPropertyValues("ai.gebo.security.client.session-activity-interval=30s")
				.run(context -> assertThat(
						ReflectionTestUtils.getField(context.getBean(SessionActivityForwarder.class), "interval"))
						.isEqualTo(Duration.ofSeconds(30)));
	}

	/**
	 * What a single sign-on login needs outside heimdall: the stored OAuth2
	 * configurations and the session of a provider token are asked of heimdall, and
	 * the directory that asks takes precedence over the one of the service's own
	 * store, which nothing fills there.
	 */
	@Test
	void theConfigurationsAndTheSessionsOfTheProviderTokensAreAskedOfHeimdall() {
		runner.withBean("ownStoreDirectory", IGExternalTokenSessionDirectory.class,
				() -> mock(IGExternalTokenSessionDirectory.class)).run(context -> {
					assertThat(context).hasNotFailed().hasSingleBean(IGOauth2StoredConfigurationsSource.class);
					GeboMicroserviceUrlResolver topology = context.getBean(GeboMicroserviceUrlResolver.class);
					IGOauth2StoredConfigurationsSource source = context
							.getBean(IGOauth2StoredConfigurationsSource.class);
					assertThat(source).isInstanceOf(RestOauth2StoredConfigurationsSource.class);
					assertThat(urlResolverOf(source)).isSameAs(topology);
					assertThat(context.getBeansOfType(IGExternalTokenSessionDirectory.class)).hasSize(2);
					IGExternalTokenSessionDirectory directory = context
							.getBeanProvider(IGExternalTokenSessionDirectory.class).getIfAvailable();
					assertThat(directory).isInstanceOf(RestExternalTokenSessionDirectory.class);
					assertThat(urlResolverOf(directory)).isSameAs(topology);
				});
	}

	/**
	 * The single sign-on sessions are on heimdall: the identity assertion grant of a
	 * person is asked there, and the source that asks takes precedence over the one
	 * of the service's own sessions, which there are none of.
	 */
	@Test
	void theIdentityAssertionGrantOfAPersonIsAskedOfHeimdall() {
		runner.withBean("ownSessionsSource", IGIdentityAssertionGrantSource.class,
				() -> mock(IGIdentityAssertionGrantSource.class)).run(context -> {
					assertThat(context).hasNotFailed();
					assertThat(context.getBeansOfType(IGIdentityAssertionGrantSource.class)).hasSize(2);
					IGIdentityAssertionGrantSource source = context
							.getBeanProvider(IGIdentityAssertionGrantSource.class).getIfAvailable();
					assertThat(source).isInstanceOf(RestIdentityAssertionGrantSource.class);
					assertThat(urlResolverOf(source)).isSameAs(context.getBean(GeboMicroserviceUrlResolver.class));
				});
	}

	@Test
	void anIntervalThatIsNotPositiveStopsTheService() {
		runner.withPropertyValues("ai.gebo.security.client.session-activity-interval=0s")
				.run(context -> assertThat(context).hasFailed().getFailure().rootCause()
						.hasMessageContaining("ai.gebo.security.client.session-activity-interval"));
	}
}
