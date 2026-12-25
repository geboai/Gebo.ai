package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationInfo;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2ProvidersLibraryDao;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityDirectory;

/**
 * What the MCP server and the remote A2A agent forms choose among for the
 * client-credentials grant.
 *
 * <p>
 * Their connectors get the token through the configuration they name whatever its
 * purpose, so every configuration is listed: the login ones and the integration
 * ones, those of the application's configuration files too, and one that states no
 * purpose. Each with what tells it apart: its registration id, its provider, its
 * description and its purpose.
 * </p>
 */
class GOauth2ConfigurationServiceImplConfigurationsListTest {

    private GOauth2ConfigurationServiceImpl service;
    private IGSecurityDirectory directory;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        service = new GOauth2ConfigurationServiceImpl();
        service.secretService = mock(IGeboSecretsAccessService.class);
        service.repository = mock(IGOauth2RuntimeConfigurationDao.class);
        service.providersLibraryDao = mock(IGOauth2ProvidersLibraryDao.class);
        service.securityAuditLoggerService = mock(IGSecurityAuditLoggerService.class);
        directory = mock(IGSecurityDirectory.class);
        service.securityDirectory = mock(ObjectProvider.class);
        when(service.securityDirectory.getObject()).thenReturn(directory);
    }

    private static Oauth2RuntimeConfiguration configuration(String registrationId, AuthProvider provider,
            String description, Oauth2ConfigurationType type) {
        Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
        configuration.setRegistrationId(registrationId);
        configuration.setProvider(provider);
        configuration.setDescription(description);
        configuration.setConfigurationType(type);
        return configuration;
    }

    @Test
    void everyConfigurationIsListedWhateverItsPurpose() {
        Oauth2RuntimeConfiguration login = configuration("keycloak-1", AuthProvider.keycloak,
                "Keycloak company realm", Oauth2ConfigurationType.AUTHENTICATION);
        Oauth2RuntimeConfiguration integration = configuration("oauth2_generic-2", AuthProvider.oauth2_generic,
                "Tickets service account", Oauth2ConfigurationType.INTEGRATION);
        // of the application's configuration files: read only, and listed as the others
        Oauth2RuntimeConfiguration fromFiles = configuration("google-from-yaml", AuthProvider.google, null,
                Oauth2ConfigurationType.INTEGRATION);
        fromFiles.setReadOnly(true);
        // a configuration of the files may state no purpose: it is listed all the same
        Oauth2RuntimeConfiguration noPurpose = configuration("microsoft-from-yaml", AuthProvider.microsoft,
                "Entra", null);
        when(service.repository.getConfigurations()).thenReturn(List.of(login, integration, fromFiles, noPurpose));

        List<Oauth2ConfigurationInfo> listed = service.findConfigurations();

        assertThat(listed).containsExactly(
                new Oauth2ConfigurationInfo("keycloak-1", AuthProvider.keycloak, "Keycloak company realm",
                        Oauth2ConfigurationType.AUTHENTICATION),
                new Oauth2ConfigurationInfo("oauth2_generic-2", AuthProvider.oauth2_generic,
                        "Tickets service account", Oauth2ConfigurationType.INTEGRATION),
                new Oauth2ConfigurationInfo("google-from-yaml", AuthProvider.google, null,
                        Oauth2ConfigurationType.INTEGRATION),
                new Oauth2ConfigurationInfo("microsoft-from-yaml", AuthProvider.microsoft, "Entra", null));
        // a choice of a configuration, not of its users: nobody is asked how many it has
        verifyNoInteractions(directory);
    }

    @Test
    void withNoConfigurationNothingIsListed() {
        when(service.repository.getConfigurations()).thenReturn(List.of());

        assertThat(service.findConfigurations()).isEmpty();
    }
}
