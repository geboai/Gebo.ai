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
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.environment.ArchitectureType;
import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.GeboOauth2Exception;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2LoginConfigurationInfo;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2ProvidersLibraryDao;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * What the users of an OAuth2 login configuration lock.
 *
 * <p>
 * Their usernames were written by the matching in force when they first signed in,
 * the provider's e-mail or its login name, and they sign in through that
 * configuration and no other. So, while it has users, a configuration keeps its
 * matching, stays a login configuration and cannot be deleted. Everything else of it
 * can still change.
 * </p>
 *
 * <p>
 * Its users are the ones that carry its id, and also the users of its provider that
 * carry no configuration id yet: they were created before users were bound to a
 * configuration, and any login configuration of their provider may be theirs.
 * </p>
 */
class GOauth2ConfigurationServiceImplUsersGuardTest {

    private static final String REGISTRATION = "keycloak-company";
    private static final String SECRET_ID = "the-secret-of-this-configuration";

    private GOauth2ConfigurationServiceImpl service;
    private IGSecurityDirectory directory;
    private RecordingAuditLogger auditLogger;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() throws Exception {
        service = new GOauth2ConfigurationServiceImpl();
        service.secretService = mock(IGeboSecretsAccessService.class);
        service.repository = mock(IGOauth2RuntimeConfigurationDao.class);
        service.providersLibraryDao = mock(IGOauth2ProvidersLibraryDao.class);
        auditLogger = new RecordingAuditLogger();
        service.securityAuditLoggerService = auditLogger;
        directory = mock(IGSecurityDirectory.class);
        service.securityDirectory = mock(ObjectProvider.class);
        when(service.securityDirectory.getObject()).thenReturn(directory);
        when(service.secretService.getSecretInfoById(SECRET_ID)).thenReturn(mock(SecretInfo.class));
    }

    private Oauth2RuntimeConfiguration stored(Oauth2ConfigurationType type, Oauth2UserMatching matching) {
        Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
        configuration.setRegistrationId(REGISTRATION);
        configuration.setProvider(AuthProvider.keycloak);
        configuration.setConfigurationType(type);
        configuration.setClientSecretId(SECRET_ID);
        configuration.setDescription("Keycloak company realm");
        configuration.setUserMatching(matching);
        when(service.repository.findByCode(REGISTRATION)).thenReturn(configuration);
        return configuration;
    }

    private void users(long count) {
        when(directory.countUsersOfOauth2Configuration(REGISTRATION, AuthProvider.keycloak)).thenReturn(count);
    }

    private static GeboOauth2SecretContent client() {
        GeboOauth2SecretContent content = new GeboOauth2SecretContent();
        content.setClientId("gebo-ai");
        content.setSecret("a-client-secret");
        return content;
    }

    private void update(Oauth2ConfigurationType type, Oauth2UserMatching matching) throws GeboOauth2Exception {
        service.updateOauth2Configuration(REGISTRATION, null, client(), null, null, type, "A new description", null,
                matching);
    }

    private Oauth2RuntimeConfiguration saved() {
        ArgumentCaptor<Oauth2RuntimeConfiguration> written = ArgumentCaptor
                .forClass(Oauth2RuntimeConfiguration.class);
        verify(service.repository).save(written.capture());
        return written.getValue();
    }

    private void assertAuditedAsFailure(String action) {
        assertThat(auditLogger.events).hasSize(1);
        assertThat(auditLogger.events.get(0).getAction()).isEqualTo(action);
        assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
        assertThat(auditLogger.events.get(0).getResourceId()).isEqualTo(REGISTRATION);
    }

    @Test
    void theMatchingCannotChangeWhileTheConfigurationHasUsers() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
        users(3);

        assertThatThrownBy(() -> update(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining("3 user(s)")
                .hasMessageContaining(REGISTRATION);

        verify(service.repository, never()).save(any());
        verify(service.secretService, never()).updateSecret(any(), any(), any(), any());
        assertAuditedAsFailure(SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_UPDATE);
    }

    /**
     * A configuration saved before the choice existed matches by e-mail: asking for
     * the login name is a change, and asking for nothing or for the e-mail is none.
     */
    @Test
    void noMatchingStatedIsByEmailOnBothSidesOfTheComparison() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, null);
        users(1);

        assertThatThrownBy(() -> update(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining("1 user(s)");
        update(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
        update(Oauth2ConfigurationType.AUTHENTICATION, null);

        verify(service.repository, org.mockito.Mockito.times(2)).save(any());
    }

    /** A caller that sends no matching asks for the e-mail: with users, that too is a change. */
    @Test
    void anUpdateWithoutAMatchingDoesNotQuietlyTurnLoginNamesIntoEmails() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);
        users(2);

        assertThatThrownBy(() -> update(Oauth2ConfigurationType.AUTHENTICATION, null))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining("2 user(s)");

        verify(service.repository, never()).save(any());
    }

    @Test
    void theConfigurationStaysALoginOneWhileItHasUsers() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
        users(5);

        assertThatThrownBy(() -> update(Oauth2ConfigurationType.INTEGRATION, Oauth2UserMatching.EMAIL))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining("5 user(s)")
                .hasMessageContaining("login configuration");

        verify(service.repository, never()).save(any());
        assertAuditedAsFailure(SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_UPDATE);
    }

    /** With users, everything else of the configuration can still be changed. */
    @Test
    void whatTheUsersDoNotLockCanStillChange() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);
        users(5);

        update(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);

        Oauth2RuntimeConfiguration written = saved();
        assertThat(written.getDescription()).isEqualTo("A new description");
        assertThat(written.getUserMatching()).isEqualTo(Oauth2UserMatching.LOGIN_NAME);
        // nothing guarded changes, so nobody is counted
        verify(directory, never()).countUsersOfOauth2Configuration(anyString(), any());
        assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
    }

    @Test
    void withoutUsersBothCanChange() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
        users(0);

        update(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);
        assertThat(saved().getUserMatching()).isEqualTo(Oauth2UserMatching.LOGIN_NAME);
    }

    /** No longer for logins, the configuration matches nobody: the choice is not kept. */
    @Test
    void aConfigurationThatLeavesTheLoginsDropsItsMatching() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);
        users(0);

        update(Oauth2ConfigurationType.INTEGRATION, Oauth2UserMatching.LOGIN_NAME);

        Oauth2RuntimeConfiguration written = saved();
        assertThat(written.getConfigurationType()).isEqualTo(Oauth2ConfigurationType.INTEGRATION);
        assertThat(written.getUserMatching()).isNull();
    }

    /**
     * Nobody ever signed in through an integration configuration: turning it into a
     * login one, with whatever matching, changes nothing under anybody. The users of
     * its provider that are not bound to a configuration yet are not its own.
     */
    @Test
    void anIntegrationConfigurationBecomesALoginOneWhateverUsersItsProviderHas() throws Exception {
        stored(Oauth2ConfigurationType.INTEGRATION, null);
        users(7);

        update(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);

        assertThat(saved().getUserMatching()).isEqualTo(Oauth2UserMatching.LOGIN_NAME);
        verify(directory, never()).countUsersOfOauth2Configuration(anyString(), any());
    }

    @Test
    void aConfigurationWithUsersIsNotDeleted() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION, null);
        users(4);

        assertThatThrownBy(() -> service.deleteOauth2Configuration(REGISTRATION))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining("4 user(s)")
                .hasMessageContaining(REGISTRATION);

        // refused whole: its client secret is still there too
        verify(service.repository, never()).delete(configuration);
        verify(service.secretService, never()).deleteSecret(anyString());
        assertAuditedAsFailure(SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_DELETE);
    }

    @Test
    void aConfigurationWithoutUsersIsDeleted() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.AUTHENTICATION, null);
        users(0);

        service.deleteOauth2Configuration(REGISTRATION);

        verify(service.secretService).deleteSecret(SECRET_ID);
        verify(service.repository).delete(configuration);
    }

    /**
     * The users of a provider that carry no configuration id lock its login
     * configurations, not the configurations that connect a content system to the
     * same provider: those are counted by their own id alone, which no user carries.
     */
    @Test
    void anIntegrationConfigurationIsNotLockedByTheUnboundUsersOfItsProvider() throws Exception {
        Oauth2RuntimeConfiguration configuration = stored(Oauth2ConfigurationType.INTEGRATION, null);
        users(9);
        when(directory.countUsersOfOauth2Configuration(REGISTRATION, null)).thenReturn(0L);

        service.deleteOauth2Configuration(REGISTRATION);

        verify(directory).countUsersOfOauth2Configuration(REGISTRATION, null);
        verify(directory, never()).countUsersOfOauth2Configuration(REGISTRATION, AuthProvider.keycloak);
        verify(service.repository).delete(configuration);
    }

    @Test
    void theUsersOfAConfigurationAreCountedForTheForms() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, null);
        users(6);

        assertThat(service.countUsersOfOauth2Configuration(REGISTRATION)).isEqualTo(6);
        // an unknown configuration has none, and nobody is asked
        assertThat(service.countUsersOfOauth2Configuration("no-such-configuration")).isZero();
        verify(directory, never()).countUsersOfOauth2Configuration(org.mockito.ArgumentMatchers.eq("no-such-configuration"),
                any());
    }

    /**
     * What the user form chooses among: the login configurations, each with the
     * matching in force, which tells what the username of its users must be, and the
     * number of its users.
     */
    @Test
    void theLoginConfigurationsAreListedWithTheirMatchingAndTheirUsers() throws Exception {
        Oauth2RuntimeConfiguration byEmail = new Oauth2RuntimeConfiguration();
        byEmail.setRegistrationId("google-1");
        byEmail.setProvider(AuthProvider.google);
        byEmail.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
        byEmail.setDescription("Google");
        Oauth2RuntimeConfiguration byLoginName = new Oauth2RuntimeConfiguration();
        byLoginName.setRegistrationId(REGISTRATION);
        byLoginName.setProvider(AuthProvider.keycloak);
        byLoginName.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
        byLoginName.setDescription("Keycloak company realm");
        byLoginName.setUserMatching(Oauth2UserMatching.LOGIN_NAME);
        when(service.repository.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION))
                .thenReturn(List.of(byEmail, byLoginName));
        when(directory.countUsersOfOauth2Configuration("google-1", AuthProvider.google)).thenReturn(0L);
        users(12);

        List<Oauth2LoginConfigurationInfo> listed = service.findLoginConfigurations();

        assertThat(listed).containsExactly(
                new Oauth2LoginConfigurationInfo("google-1", AuthProvider.google, "Google", Oauth2UserMatching.EMAIL,
                        0),
                new Oauth2LoginConfigurationInfo(REGISTRATION, AuthProvider.keycloak, "Keycloak company realm",
                        Oauth2UserMatching.LOGIN_NAME, 12));
    }

    /**
     * The insert stores the client secret under the context "oauth2-" and the
     * provider: an update keeps it there, it does not move it to the registration id.
     */
    @Test
    void anUpdateKeepsTheContextOfItsSecret() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
        SecretInfo info = new SecretInfo();
        info.setCode(SECRET_ID);
        info.setDescription("Oauth2 configuration for keycloak");
        info.setContextCode("oauth2-keycloak");
        when(service.secretService.getSecretInfoById(SECRET_ID)).thenReturn(info);

        update(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);

        verify(service.secretService).updateSecret(any(GeboOauth2SecretContent.class),
                org.mockito.ArgumentMatchers.eq("Oauth2 configuration for keycloak"),
                org.mockito.ArgumentMatchers.eq("oauth2-keycloak"), org.mockito.ArgumentMatchers.eq(SECRET_ID));
    }

    /** A client secret that is not there is told as such, not as a NullPointerException. */
    @Test
    void aMissingSecretIsReportedAsSuch() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
        when(service.secretService.getSecretContentById(SECRET_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.findOauth2ClientRegistrationByRegistrationId(REGISTRATION))
                .isInstanceOf(GeboOauth2Exception.class)
                .hasMessage("Problems in the underlying secret storage layer for " + SECRET_ID + " is NULL");
    }

    /** A secret of another kind is told by its kind, after what the message is about. */
    @Test
    void aSecretOfAnotherKindIsReportedWithItsKind() throws Exception {
        stored(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
        when(service.secretService.getSecretContentById(SECRET_ID))
                .thenReturn(new ai.gebo.secrets.model.GeboTokenContent());

        assertThatThrownBy(() -> service.findOauth2ClientRegistrationByRegistrationId(REGISTRATION))
                .isInstanceOf(GeboOauth2Exception.class)
                .hasMessage("Problems in the underlying secret storage layer for " + SECRET_ID + " is TOKEN");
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
