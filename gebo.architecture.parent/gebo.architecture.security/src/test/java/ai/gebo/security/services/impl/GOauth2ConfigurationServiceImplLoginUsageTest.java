package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2LoginConfigurationUsage;
import ai.gebo.security.services.IGOauth2ProvidersLibraryDao;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * What a product's use of a login configuration locks (see
 * {@link IGOauth2LoginConfigurationUsage}).
 *
 * <p>
 * A content system whose people sign in to Gebo through a login configuration
 * resolves them among its users: deleted, or no longer for logins, the
 * configuration would resolve nobody and the content would be withdrawn at the next
 * crawl, silently. So, while something uses it, a login configuration cannot be
 * deleted nor stop being a login configuration, and the refusal says what uses it.
 * Everything else of it can still change, and with nothing using it, or no product
 * telling, nothing is locked.
 * </p>
 */
class GOauth2ConfigurationServiceImplLoginUsageTest {

    private static final String REGISTRATION = "keycloak-company";
    private static final String SECRET_ID = "the-secret-of-this-configuration";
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
        when(service.secretService.getSecretInfoById(SECRET_ID)).thenReturn(mock(SecretInfo.class));
    }

    private Oauth2RuntimeConfiguration stored(Oauth2ConfigurationType type) {
        Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
        configuration.setRegistrationId(REGISTRATION);
        configuration.setProvider(AuthProvider.keycloak);
        configuration.setConfigurationType(type);
        configuration.setClientSecretId(SECRET_ID);
        configuration.setDescription("Keycloak company realm");
        configuration.setUserMatching(Oauth2UserMatching.EMAIL);
        when(service.repository.findByCode(REGISTRATION)).thenReturn(configuration);
        return configuration;
    }

    /** A product that uses the login configuration of this test as it says. */
    private RecordingUsage usage(String... uses) {
        RecordingUsage usage = new RecordingUsage(List.of(uses));
        beans.addBean("usage" + beans.getBeanDefinitionCount(), usage);
        return usage;
    }

    private static GeboOauth2SecretContent client() {
        GeboOauth2SecretContent content = new GeboOauth2SecretContent();
        content.setClientId("gebo-ai");
        content.setSecret("a-client-secret");
        return content;
    }

    private void update(Oauth2ConfigurationType type) throws GeboOauth2Exception {
        service.updateOauth2Configuration(REGISTRATION, null, client(), null, null, type, "A new description", null,
                Oauth2UserMatching.EMAIL);
    }

    private void assertAuditedAsFailure(String action) {
        assertThat(auditLogger.events).hasSize(1);
        assertThat(auditLogger.events.get(0).getAction()).isEqualTo(action);
        assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
        assertThat(auditLogger.events.get(0).getResourceId()).isEqualTo(REGISTRATION);
    }

    @Test
    void aUsedLoginConfigurationIsNotDeleted() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION);
        RecordingUsage usage = usage(CONTENT_SYSTEM);

        assertThatThrownBy(() -> service.deleteOauth2Configuration(REGISTRATION))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining(REGISTRATION)
                .hasMessageContaining("is used by " + CONTENT_SYSTEM).hasMessageContaining("cannot be deleted");

        assertThat(usage.asked).containsExactly(REGISTRATION);
        // refused whole: its client secret is still there too
        verify(service.repository, never()).delete(configuration);
        verify(service.secretService, never()).deleteSecret(anyString());
        assertAuditedAsFailure(SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_DELETE);
    }

    @Test
    void aUsedLoginConfigurationStaysALoginOne() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION);
        usage(CONTENT_SYSTEM);

        assertThatThrownBy(() -> update(Oauth2ConfigurationType.INTEGRATION))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining(REGISTRATION)
                .hasMessageContaining("is used by " + CONTENT_SYSTEM)
                .hasMessageContaining("it must stay a login configuration");

        verify(service.repository, never()).save(any());
        verify(service.secretService, never()).updateSecret(any(), any(), any(), any());
        assertAuditedAsFailure(SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_UPDATE);
    }

    /** Every product is asked, and the refusal names all that use it. */
    @Test
    void theRefusalNamesEverythingThatUsesIt() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION);
        usage(CONTENT_SYSTEM);
        usage();
        usage("the shared SSO binding of the content system JIRA_MAIN (Jira)");

        assertThatThrownBy(() -> service.deleteOauth2Configuration(REGISTRATION))
                .hasMessageContaining("is used by " + CONTENT_SYSTEM
                        + ", the shared SSO binding of the content system JIRA_MAIN (Jira)");
    }

    /** While used, everything else of it can still change, and nobody is asked. */
    @Test
    void whatTheUsesDoNotLockCanStillChange() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION);
        RecordingUsage usage = usage(CONTENT_SYSTEM);

        update(Oauth2ConfigurationType.AUTHENTICATION);

        verify(service.repository).save(any());
        assertThat(usage.asked).isEmpty();
        assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
    }

    @Test
    void anUnusedLoginConfigurationIsDeleted() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION);
        RecordingUsage usage = usage();

        service.deleteOauth2Configuration(REGISTRATION);

        assertThat(usage.asked).containsExactly(REGISTRATION);
        verify(service.secretService).deleteSecret(SECRET_ID);
        verify(service.repository).delete(configuration);
    }

    @Test
    void anUnusedLoginConfigurationCanStopBeingOne() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION);
        RecordingUsage usage = usage();

        update(Oauth2ConfigurationType.INTEGRATION);

        assertThat(usage.asked).containsExactly(REGISTRATION);
        verify(service.repository).save(any());
    }

    /** No product telling, nothing uses a login configuration. */
    @Test
    void withNoProductTellingNothingIsLocked() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION);

        update(Oauth2ConfigurationType.INTEGRATION);
        configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
        service.deleteOauth2Configuration(REGISTRATION);

        verify(service.repository).save(any());
        verify(service.repository).delete(configuration);
    }

    /** Built by hand, with no provider at all, the service behaves as with no product. */
    @Test
    void withoutTheProviderNothingIsLocked() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION);
        service.loginConfigurationUsages = null;

        update(Oauth2ConfigurationType.INTEGRATION);
        configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
        service.deleteOauth2Configuration(REGISTRATION);

        verify(service.repository).delete(configuration);
    }

    /** The uses are of login configurations: one of another purpose is not asked about. */
    @Test
    void aConfigurationOfAnotherPurposeIsNotAskedAbout() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.INTEGRATION);
        RecordingUsage usage = usage(CONTENT_SYSTEM);

        update(Oauth2ConfigurationType.INTEGRATION);
        service.deleteOauth2Configuration(REGISTRATION);

        assertThat(usage.asked).isEmpty();
        verify(service.repository).delete(configuration);
    }

    /** What the form shows: the uses of a login configuration, none for another one. */
    @Test
    void theUsesOfAConfigurationAreToldForTheForms() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION);
        RecordingUsage usage = usage(CONTENT_SYSTEM);

        assertThat(service.usesOfOauth2Configuration(REGISTRATION)).containsExactly(CONTENT_SYSTEM);
        configuration.setConfigurationType(Oauth2ConfigurationType.INTEGRATION);
        assertThat(service.usesOfOauth2Configuration(REGISTRATION)).isEmpty();
        // an unknown configuration is used by nothing, and nobody is asked
        assertThat(service.usesOfOauth2Configuration("no-such-configuration")).isEmpty();
        assertThat(usage.asked).containsExactly(REGISTRATION);
    }

    /** Says what it was told to, and keeps what it was asked about. */
    private static class RecordingUsage implements IGOauth2LoginConfigurationUsage {
        final List<String> uses;
        final List<String> asked = new ArrayList<>();

        RecordingUsage(List<String> uses) {
            this.uses = uses;
        }

        @Override
        public List<String> usesOfLoginConfiguration(String registrationId) {
            asked.add(registrationId);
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
