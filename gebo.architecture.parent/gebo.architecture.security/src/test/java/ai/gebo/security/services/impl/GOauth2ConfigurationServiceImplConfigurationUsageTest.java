package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.StaticListableBeanFactory;

import ai.gebo.architecture.environment.ArchitectureType;
import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.GeboOauth2Exception;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2ConfigurationUsage;
import ai.gebo.security.services.IGOauth2LoginConfigurationUsage;
import ai.gebo.security.services.IGOauth2ProvidersLibraryDao;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * What a use of a configuration of any purpose locks (see
 * {@link IGOauth2ConfigurationUsage}).
 *
 * <p>
 * An MCP server or a remote A2A agent gets its tokens through the configuration it
 * names, whatever the purpose of that configuration: deleted, it would leave them
 * failing every call. So, while something uses it, a configuration of any purpose
 * cannot be deleted, and the refusal says what uses it. Its purpose is not locked
 * by such a use: only a use of a login configuration
 * ({@link IGOauth2LoginConfigurationUsage}) keeps it one.
 * </p>
 */
class GOauth2ConfigurationServiceImplConfigurationUsageTest {

    private static final String REGISTRATION = "oauth2_generic-integration";
    private static final String SECRET_ID = "the-secret-of-this-configuration";
    private static final String A2A_AGENT = "the remote A2A agent Weather (a2a-1)";
    private static final String MCP_SERVER = "the MCP server Tickets (mcp-1)";
    private static final String CONTENT_SYSTEM = "the shared SSO binding of the content system SHAREPOINT_MAIN";

    private GOauth2ConfigurationServiceImpl service;
    private RecordingAuditLogger auditLogger;
    private StaticListableBeanFactory beans;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() throws Exception {
        service = new GOauth2ConfigurationServiceImpl();
        service.secretService = mock(IGeboSecretsAccessService.class);
        service.repository = mock(IGOauth2RuntimeConfigurationDao.class);
        service.providersLibraryDao = mock(IGOauth2ProvidersLibraryDao.class);
        auditLogger = new RecordingAuditLogger();
        service.securityAuditLoggerService = auditLogger;
        // no users: what is locked here is locked by the uses alone
        service.securityDirectory = mock(ObjectProvider.class);
        when(service.securityDirectory.getObject()).thenReturn(mock(IGSecurityDirectory.class));
        beans = new StaticListableBeanFactory();
        service.loginConfigurationUsages = beans.getBeanProvider(IGOauth2LoginConfigurationUsage.class);
        service.configurationUsages = beans.getBeanProvider(IGOauth2ConfigurationUsage.class);
        when(service.secretService.getSecretInfoById(SECRET_ID)).thenReturn(mock(SecretInfo.class));
    }

    private Oauth2RuntimeConfiguration stored(Oauth2ConfigurationType type) {
        Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
        configuration.setRegistrationId(REGISTRATION);
        configuration.setProvider(AuthProvider.oauth2_generic);
        configuration.setConfigurationType(type);
        configuration.setClientSecretId(SECRET_ID);
        configuration.setDescription("Client credentials of the tools");
        when(service.repository.findByCode(REGISTRATION)).thenReturn(configuration);
        return configuration;
    }

    /** A product that uses the configuration of this test, whatever its purpose, as it says. */
    private RecordingUsage usage(String... uses) {
        RecordingUsage usage = new RecordingUsage(List.of(uses));
        beans.addBean("usage" + beans.getBeanDefinitionCount(), usage);
        return usage;
    }

    /** A product that uses the configuration of this test as a login configuration. */
    private RecordingLoginUsage loginUsage(String... uses) {
        RecordingLoginUsage usage = new RecordingLoginUsage(List.of(uses));
        beans.addBean("loginUsage" + beans.getBeanDefinitionCount(), usage);
        return usage;
    }

    private static GeboOauth2SecretContent client() {
        GeboOauth2SecretContent content = new GeboOauth2SecretContent();
        content.setClientId("gebo-ai-tools");
        content.setSecret("a-client-secret");
        return content;
    }

    private void update(Oauth2ConfigurationType type) throws GeboOauth2Exception {
        service.updateOauth2Configuration(REGISTRATION, null, client(), null, null, type, "A new description", null,
                null);
    }

    @Test
    void anIntegrationConfigurationUsedByAnAgentOrAServerIsNotDeleted() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.INTEGRATION);
        RecordingUsage agents = usage(A2A_AGENT);
        RecordingUsage servers = usage(MCP_SERVER);

        assertThatThrownBy(() -> service.deleteOauth2Configuration(REGISTRATION))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining(REGISTRATION)
                .hasMessageContaining("is used by " + A2A_AGENT + ", " + MCP_SERVER)
                .hasMessageContaining("cannot be deleted: make them use another configuration first");

        assertThat(agents.asked).containsExactly(REGISTRATION);
        assertThat(servers.asked).containsExactly(REGISTRATION);
        // refused whole: its client secret is still there too
        verify(service.repository, never()).delete(configuration);
        verify(service.secretService, never()).deleteSecret(anyString());
        assertThat(auditLogger.events).hasSize(1);
        assertThat(auditLogger.events.get(0).getAction())
                .isEqualTo(SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_DELETE);
        assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
    }

    /** A login configuration is asked about too: an agent may get its tokens through one. */
    @Test
    void aLoginConfigurationUsedByAnAgentIsNotDeleted() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION);
        usage(A2A_AGENT);

        assertThatThrownBy(() -> service.deleteOauth2Configuration(REGISTRATION))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining("is used by " + A2A_AGENT);

        verify(service.repository, never()).delete(configuration);
    }

    @Test
    void anUnusedIntegrationConfigurationIsDeleted() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.INTEGRATION);
        RecordingUsage usage = usage();

        service.deleteOauth2Configuration(REGISTRATION);

        assertThat(usage.asked).containsExactly(REGISTRATION);
        verify(service.secretService).deleteSecret(SECRET_ID);
        verify(service.repository).delete(configuration);
    }

    /**
     * The agents and the servers read the configuration whatever its purpose: theirs
     * locks no purpose, in either direction, and nobody is asked.
     */
    @Test
    void aUseOfAnyPurposeLocksNoPurpose() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION);
        RecordingUsage usage = usage(A2A_AGENT);

        update(Oauth2ConfigurationType.INTEGRATION);
        configuration.setConfigurationType(Oauth2ConfigurationType.INTEGRATION);
        update(Oauth2ConfigurationType.AUTHENTICATION);

        verify(service.repository, times(2)).save(any());
        assertThat(usage.asked).isEmpty();
    }

    /** A login configuration used both ways: only the login use keeps it one. */
    @Test
    void onlyTheLoginUsesLockThePurpose() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION);
        usage(A2A_AGENT);
        loginUsage(CONTENT_SYSTEM);

        assertThatThrownBy(() -> update(Oauth2ConfigurationType.INTEGRATION))
                .isInstanceOf(GeboOauth2Exception.class)
                .hasMessage("The oauth2 configuration " + REGISTRATION + " is used by " + CONTENT_SYSTEM
                        + ": it must stay a login configuration until they use another one");

        verify(service.repository, never()).save(any());
    }

    /** What the form shows: every use, those of a login configuration first. */
    @Test
    void theFormsAreToldEveryUse() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION);
        usage(A2A_AGENT);
        usage(MCP_SERVER);
        loginUsage(CONTENT_SYSTEM);

        assertThat(service.usesOfOauth2Configuration(REGISTRATION)).containsExactly(CONTENT_SYSTEM, A2A_AGENT,
                MCP_SERVER);
        // an integration configuration has no login uses, the others stay
        configuration.setConfigurationType(Oauth2ConfigurationType.INTEGRATION);
        assertThat(service.usesOfOauth2Configuration(REGISTRATION)).containsExactly(A2A_AGENT, MCP_SERVER);
        assertThat(service.usesOfOauth2Configuration("no-such-configuration")).isEmpty();
    }

    /** Built by hand, with no provider of these uses, the service behaves as with no product. */
    @Test
    void withoutTheProviderNothingIsLocked() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.INTEGRATION);
        service.configurationUsages = null;

        assertThat(service.usesOfOauth2Configuration(REGISTRATION)).isEmpty();
        service.deleteOauth2Configuration(REGISTRATION);

        verify(service.repository).delete(configuration);
    }

    /** Says what it was told to, and keeps what it was asked about. */
    private static class RecordingUsage implements IGOauth2ConfigurationUsage {
        final List<String> uses;
        final List<String> asked = new ArrayList<>();

        RecordingUsage(List<String> uses) {
            this.uses = uses;
        }

        @Override
        public List<String> usesOf(String registrationId) {
            asked.add(registrationId);
            return uses;
        }
    }

    /** The same, for a use of a login configuration. */
    private static class RecordingLoginUsage implements IGOauth2LoginConfigurationUsage {
        final List<String> uses;

        RecordingLoginUsage(List<String> uses) {
            this.uses = uses;
        }

        @Override
        public List<String> usesOfLoginConfiguration(String registrationId) {
            return uses;
        }
    }

    /** Keeps the events instead of writing them, so the tests can read what was audited. */
    private static class RecordingAuditLogger implements IGSecurityAuditLoggerService {

        final List<SecurityEvent> events = new ArrayList<>();

        @Override
        public void log(SecurityEvent event) {
            events.add(event);
        }

        @Override
        public SecurityEvent newSecurityEvent() {
            return new SecurityEvent(ArchitectureType.MONOLITHIC, "test-admin", "203.0.113.7", "test-app",
                    "test-correlation-id", Instant.now().toString(), "test", "POST", "/test");
        }
    }
}
