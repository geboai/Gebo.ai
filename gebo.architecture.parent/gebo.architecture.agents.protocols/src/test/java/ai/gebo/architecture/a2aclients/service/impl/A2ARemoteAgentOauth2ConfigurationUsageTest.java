package ai.gebo.architecture.a2aclients.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.test.util.ReflectionTestUtils;

import ai.gebo.architecture.a2aclients.model.A2AAuthMode;
import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.architecture.a2aclients.repository.A2ARemoteAgentConfigRepository;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.GeboOauth2Exception;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2ConfigurationUsage;
import ai.gebo.security.services.IGOauth2ProvidersLibraryDao;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.security.services.impl.GOauth2ConfigurationServiceImpl;

/**
 * The remote A2A agents that get their tokens through an OAuth2 configuration are
 * what the community asks about before deleting it: {@link A2AClientConnector}
 * reads it on every call under the client-credentials mode.
 */
class A2ARemoteAgentOauth2ConfigurationUsageTest {

	private static final String REGISTRATION = "oauth2_generic-tools";
	private static final String SECRET_ID = "the-secret-of-the-tools-client";

	private static A2ARemoteAgentConfig agent(String code, String description, A2AAuthMode authMode,
			String oauth2AuthenticatorCode) {
		A2ARemoteAgentConfig agent = new A2ARemoteAgentConfig();
		agent.setCode(code);
		agent.setDescription(description);
		agent.setAuthMode(authMode);
		agent.setOauth2AuthenticatorCode(oauth2AuthenticatorCode);
		return agent;
	}

	private static A2ARemoteAgentOauth2ConfigurationUsage usage(A2ARemoteAgentConfig... agents) {
		A2ARemoteAgentConfigRepository repository = mock(A2ARemoteAgentConfigRepository.class);
		when(repository.findAll()).thenReturn(List.of(agents));
		return new A2ARemoteAgentOauth2ConfigurationUsage(repository);
	}

	/** Enabled or not: a disabled agent names the configuration all the same, and is enabled again as it is. */
	@Test
	void reportsTheAgentsGettingTheirTokensThroughTheConfiguration() {
		A2ARemoteAgentConfig disabled = agent("a2a-2", null, A2AAuthMode.OAUTH2_CLIENT_CREDENTIALS, REGISTRATION);
		disabled.setEnabled(false);
		A2ARemoteAgentOauth2ConfigurationUsage usage = usage(
				agent("a2a-1", "Weather", A2AAuthMode.OAUTH2_CLIENT_CREDENTIALS, REGISTRATION), disabled);

		assertThat(usage.usesOf(REGISTRATION)).containsExactly("the remote A2A agent Weather (a2a-1)",
				"the remote A2A agent a2a-2");
	}

	/** Under any other mode the connector does not read the code; another code, or a padded one, finds another configuration or none. */
	@Test
	void ignoresTheAgentsThatDoNotGetTheirTokensThroughIt() {
		A2ARemoteAgentOauth2ConfigurationUsage usage = usage(
				agent("other", "Other", A2AAuthMode.OAUTH2_CLIENT_CREDENTIALS, "oauth2_generic-other"),
				agent("padded", "Padded", A2AAuthMode.OAUTH2_CLIENT_CREDENTIALS, " " + REGISTRATION + " "),
				agent("none", "None", A2AAuthMode.OAUTH2_CLIENT_CREDENTIALS, null),
				agent("per-user", "Per user", A2AAuthMode.OAUTH2_AUTHORIZATION_CODE_PER_USER, REGISTRATION),
				agent("api-key", "Api key", A2AAuthMode.API_KEY, REGISTRATION),
				agent("exchange", "Exchange", A2AAuthMode.TOKEN_EXCHANGE, REGISTRATION),
				agent("no-mode", "No mode", null, REGISTRATION));

		assertThat(usage.usesOf(REGISTRATION)).isEmpty();
		assertThat(usage.usesOf(null)).isEmpty();
	}

	/**
	 * Under the single sign-on of the person an agent names two configurations, read
	 * trimmed as the connector reads them: the login configuration whose people reach
	 * it, and the client at its own authorization server when it has one.
	 */
	@Test
	void reportsBothConfigurationsOfAnAgentReachedWithTheSingleSignOnOfThePerson() {
		A2ARemoteAgentConfig ownServer = agent("a2a-sso", "Orders", A2AAuthMode.IDENTITY_ASSERTION_GRANT,
				" " + REGISTRATION + " ");
		ownServer.setOauth2LoginConfigurationCode("company-sso");
		A2ARemoteAgentConfig oneProvider = agent("a2a-sso-2", null, A2AAuthMode.IDENTITY_ASSERTION_GRANT, null);
		oneProvider.setOauth2LoginConfigurationCode("company-sso");
		// under another mode the login configuration it once named is not read
		A2ARemoteAgentConfig key = agent("a2a-key", "Key", A2AAuthMode.API_KEY, null);
		key.setOauth2LoginConfigurationCode("company-sso");
		A2ARemoteAgentOauth2ConfigurationUsage usage = usage(ownServer, oneProvider, key);

		assertThat(usage.usesOf(REGISTRATION)).containsExactly("the remote A2A agent Orders (a2a-sso)");
		assertThat(usage.usesOf("company-sso")).containsExactly("the remote A2A agent Orders (a2a-sso)",
				"the remote A2A agent a2a-sso-2");
	}

	/**
	 * With the community service: an integration configuration that an agent gets its
	 * tokens through is not deleted, the refusal and the form name the agent; once
	 * the agent uses another one, it is deleted.
	 */
	@Test
	@SuppressWarnings("unchecked")
	void theCommunityServiceRefusesWhileAnAgentGetsItsTokensThroughTheConfiguration() throws Exception {
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(REGISTRATION);
		configuration.setProvider(AuthProvider.oauth2_generic);
		configuration.setConfigurationType(Oauth2ConfigurationType.INTEGRATION);
		configuration.setClientSecretId(SECRET_ID);
		GOauth2ConfigurationServiceImpl service = new GOauth2ConfigurationServiceImpl();
		IGOauth2RuntimeConfigurationDao repository = mock(IGOauth2RuntimeConfigurationDao.class);
		when(repository.findByCode(REGISTRATION)).thenReturn(configuration);
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		IGSecurityAuditLoggerService audit = mock(IGSecurityAuditLoggerService.class);
		when(audit.newSecurityEvent()).thenAnswer(x -> mock(SecurityEvent.class));
		ObjectProvider<IGSecurityDirectory> directory = mock(ObjectProvider.class);
		when(directory.getObject()).thenReturn(mock(IGSecurityDirectory.class));
		ReflectionTestUtils.setField(service, "repository", repository);
		ReflectionTestUtils.setField(service, "secretService", secrets);
		ReflectionTestUtils.setField(service, "providersLibraryDao", mock(IGOauth2ProvidersLibraryDao.class));
		ReflectionTestUtils.setField(service, "securityAuditLoggerService", audit);
		ReflectionTestUtils.setField(service, "securityDirectory", directory);
		A2ARemoteAgentConfig weather = agent("a2a-1", "Weather", A2AAuthMode.OAUTH2_CLIENT_CREDENTIALS, REGISTRATION);
		StaticListableBeanFactory beans = new StaticListableBeanFactory();
		beans.addBean("usage", usage(weather));
		ReflectionTestUtils.setField(service, "configurationUsages",
				beans.getBeanProvider(IGOauth2ConfigurationUsage.class));

		assertThatThrownBy(() -> service.deleteOauth2Configuration(REGISTRATION))
				.isInstanceOf(GeboOauth2Exception.class)
				.hasMessageContaining("is used by the remote A2A agent Weather (a2a-1) and cannot be deleted");
		assertThat(service.usesOfOauth2Configuration(REGISTRATION))
				.containsExactly("the remote A2A agent Weather (a2a-1)");
		verify(repository, never()).delete(any());
		verify(secrets, never()).deleteSecret(anyString());

		// the agent gets its tokens through another configuration: nothing uses this one
		weather.setOauth2AuthenticatorCode("oauth2_generic-other");
		service.deleteOauth2Configuration(REGISTRATION);
		verify(secrets).deleteSecret(SECRET_ID);
		verify(repository).delete(configuration);
	}
}
