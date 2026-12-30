package ai.gebo.architecture.mcpclients.service.impl;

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

import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.McpAuthMode;
import ai.gebo.architecture.mcpclients.repository.McpClientConfigRepository;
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
 * The MCP servers reached with tokens got through an OAuth2 configuration are what
 * the community asks about before deleting it: {@link McpClientConnector} reads it
 * on every connection under the client-credentials mode.
 */
class McpClientOauth2ConfigurationUsageTest {

	private static final String REGISTRATION = "oauth2_generic-tools";
	private static final String SECRET_ID = "the-secret-of-the-tools-client";

	private static MCPClientConfig connection(String code, String description, McpAuthMode authMode,
			String oauth2AuthenticatorCode) {
		MCPClientConfig connection = new MCPClientConfig();
		connection.setCode(code);
		connection.setDescription(description);
		connection.setAuthMode(authMode);
		connection.setOauth2AuthenticatorCode(oauth2AuthenticatorCode);
		return connection;
	}

	private static McpClientOauth2ConfigurationUsage usage(MCPClientConfig... connections) {
		McpClientConfigRepository repository = mock(McpClientConfigRepository.class);
		when(repository.findAll()).thenReturn(List.of(connections));
		return new McpClientOauth2ConfigurationUsage(repository);
	}

	@Test
	void reportsTheServersReachedWithTokensGotThroughTheConfiguration() {
		McpClientOauth2ConfigurationUsage usage = usage(
				connection("mcp-1", "Tickets", McpAuthMode.OAUTH2_CLIENT_CREDENTIALS, REGISTRATION),
				connection("mcp-2", " ", McpAuthMode.OAUTH2_CLIENT_CREDENTIALS, REGISTRATION));

		assertThat(usage.usesOf(REGISTRATION)).containsExactly("the MCP server Tickets (mcp-1)",
				"the MCP server mcp-2");
	}

	/** Under any other mode the connector does not read the code; another code, or a padded one, finds another configuration or none. */
	@Test
	void ignoresTheServersNotReachedThroughIt() {
		McpClientOauth2ConfigurationUsage usage = usage(
				connection("other", "Other", McpAuthMode.OAUTH2_CLIENT_CREDENTIALS, "oauth2_generic-other"),
				connection("padded", "Padded", McpAuthMode.OAUTH2_CLIENT_CREDENTIALS, " " + REGISTRATION + " "),
				connection("none", "None", McpAuthMode.OAUTH2_CLIENT_CREDENTIALS, null),
				connection("per-user", "Per user", McpAuthMode.OAUTH2_AUTHORIZATION_CODE_PER_USER, REGISTRATION),
				connection("bearer", "Bearer", McpAuthMode.STATIC_BEARER_TOKEN, REGISTRATION),
				connection("relay", "Relay", McpAuthMode.USER_TOKEN_RELAY, REGISTRATION),
				connection("no-mode", "No mode", null, REGISTRATION));

		assertThat(usage.usesOf(REGISTRATION)).isEmpty();
		assertThat(usage.usesOf(null)).isEmpty();
	}

	/**
	 * With the community service: an integration configuration that a server is
	 * reached through is not deleted, the refusal and the form name the server; once
	 * the server is reached otherwise, it is deleted.
	 */
	@Test
	@SuppressWarnings("unchecked")
	void theCommunityServiceRefusesWhileAServerIsReachedThroughTheConfiguration() throws Exception {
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
		MCPClientConfig tickets = connection("mcp-1", "Tickets", McpAuthMode.OAUTH2_CLIENT_CREDENTIALS, REGISTRATION);
		StaticListableBeanFactory beans = new StaticListableBeanFactory();
		beans.addBean("usage", usage(tickets));
		ReflectionTestUtils.setField(service, "configurationUsages",
				beans.getBeanProvider(IGOauth2ConfigurationUsage.class));

		assertThatThrownBy(() -> service.deleteOauth2Configuration(REGISTRATION))
				.isInstanceOf(GeboOauth2Exception.class)
				.hasMessageContaining("is used by the MCP server Tickets (mcp-1) and cannot be deleted");
		assertThat(service.usesOfOauth2Configuration(REGISTRATION)).containsExactly("the MCP server Tickets (mcp-1)");
		verify(repository, never()).delete(any());
		verify(secrets, never()).deleteSecret(anyString());

		// the server is reached with a stored bearer token now: nothing uses this one
		tickets.setAuthMode(McpAuthMode.STATIC_BEARER_TOKEN);
		service.deleteOauth2Configuration(REGISTRATION);
		verify(secrets).deleteSecret(SECRET_ID);
		verify(repository).delete(configuration);
	}

	/** The single sign-on of the person uses two configurations: the login's and the client's at the server. */
	@Test
	void theSingleSignOnOfThePersonUsesItsTwoConfigurations() {
		MCPClientConfig crm = connection("crm", "CRM", McpAuthMode.IDENTITY_ASSERTION_GRANT, "client-at-the-server");
		crm.setOauth2LoginConfigurationCode(" company-sso ");
		McpClientOauth2ConfigurationUsage usage = usage(crm);

		assertThat(usage.usesOf("client-at-the-server")).containsExactly("the MCP server CRM (crm)");
		assertThat(usage.usesOf("company-sso")).containsExactly("the MCP server CRM (crm)");
		assertThat(usage.usesOf("another")).isEmpty();
	}
}
