/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.GeboOauth2Exception;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2ProvidersLibraryDao;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;

/**
 * The description an administrator types when creating an OAUTH2 configuration is
 * the only human-readable name it ever gets: it names the configuration in the
 * setup list and it is the label of the provider's button on the login page. It
 * used to be accepted by the controller and then dropped on the way to the store,
 * so a freshly created configuration came back with a null description and an
 * unlabelled login button until someone edited and saved it again.
 */
class GOauth2ConfigurationServiceImplInsertTest {

    private GOauth2ConfigurationServiceImpl service;
    private ArgumentCaptor<Oauth2RuntimeConfiguration> inserted;

    @BeforeEach
    void setUp() throws Exception {
        service = new GOauth2ConfigurationServiceImpl();
        service.secretService = mock(IGeboSecretsAccessService.class);
        service.repository = mock(IGOauth2RuntimeConfigurationDao.class);
        service.providersLibraryDao = mock(IGOauth2ProvidersLibraryDao.class);
        service.securityAuditLoggerService = mock(IGSecurityAuditLoggerService.class);
        when(service.securityAuditLoggerService.newSecurityEvent()).thenReturn(mock(SecurityEvent.class));
        when(service.secretService.storeSecret(any(), anyString(), anyString())).thenReturn("a-secret-id");
        inserted = ArgumentCaptor.forClass(Oauth2RuntimeConfiguration.class);
    }

    private static GeboOauth2SecretContent client() {
        GeboOauth2SecretContent content = new GeboOauth2SecretContent();
        content.setClientId("gebo-ai");
        content.setSecret("a-client-secret");
        return content;
    }

    @Test
    void theDescriptionSurvivesTheGenericProviderInsert() throws Exception {
        Oauth2ProviderConfig providerConfig = new Oauth2ProviderConfig();
        providerConfig.setProvider(AuthProvider.oauth2_generic);
        providerConfig.setIssuerUri("https://sso.example.com/realms/company");

        service.insertOauth2Configuration(providerConfig, client(), null, null, Oauth2ConfigurationType.AUTHENTICATION,
                "Company single sign-on", java.util.List.of("gebo-ai"), null);

        org.mockito.Mockito.verify(service.repository).insert(inserted.capture());
        assertThat(inserted.getValue().getDescription()).isEqualTo("Company single sign-on");
        // the audiences typed in the form reach the store too
        assertThat(inserted.getValue().getResourceServerAudiences()).containsExactly("gebo-ai");
    }

    @Test
    void theDescriptionSurvivesTheLibraryProviderInsert() throws Exception {
        service.insertOauth2Configuration(AuthProvider.keycloak, client(), null, null,
                Oauth2ConfigurationType.AUTHENTICATION, "Keycloak company realm", null, null);

        org.mockito.Mockito.verify(service.repository).insert(inserted.capture());
        assertThat(inserted.getValue().getDescription()).isEqualTo("Keycloak company realm");
        assertThat(inserted.getValue().getProvider()).isEqualTo(AuthProvider.keycloak);
        // none given is none stored: any token of the provider stays accepted, as before
        assertThat(inserted.getValue().getResourceServerAudiences()).isNull();
        // and no matching given is none stored, which matches by e-mail
        assertThat(inserted.getValue().getUserMatching()).isNull();
        assertThat(inserted.getValue().effectiveUserMatching()).isEqualTo(Oauth2UserMatching.EMAIL);
    }

    /** The matching chosen in the form reaches the store, from both inserts. */
    @Test
    void theUserMatchingOfALoginConfigurationIsStored() throws Exception {
        service.insertOauth2Configuration(AuthProvider.keycloak, client(), null, null,
                Oauth2ConfigurationType.AUTHENTICATION, "Keycloak company realm", null,
                Oauth2UserMatching.LOGIN_NAME);
        Oauth2ProviderConfig providerConfig = new Oauth2ProviderConfig();
        providerConfig.setProvider(AuthProvider.oauth2_generic);
        service.insertOauth2Configuration(providerConfig, client(), null, null, Oauth2ConfigurationType.AUTHENTICATION,
                "Company single sign-on", null, Oauth2UserMatching.LOGIN_NAME);

        org.mockito.Mockito.verify(service.repository, org.mockito.Mockito.times(2)).insert(inserted.capture());
        assertThat(inserted.getAllValues()).extracting(Oauth2RuntimeConfiguration::getUserMatching)
                .containsExactly(Oauth2UserMatching.LOGIN_NAME, Oauth2UserMatching.LOGIN_NAME);
    }

    /**
     * Only a login configuration matches anybody: for an integration one the choice
     * is not kept, so that it cannot be read as meaning something there.
     */
    @Test
    void anIntegrationConfigurationKeepsNoUserMatching() throws Exception {
        service.insertOauth2Configuration(AuthProvider.keycloak, client(), null, null,
                Oauth2ConfigurationType.INTEGRATION, "Keycloak for a connector", null, Oauth2UserMatching.LOGIN_NAME);

        org.mockito.Mockito.verify(service.repository).insert(inserted.capture());
        assertThat(inserted.getValue().getUserMatching()).isNull();
    }

    /**
     * Google tells no login name: a configuration matched by it could never match a
     * sign-in. It is refused before anything is written, the client secret included.
     */
    @Test
    void matchingByLoginNameIsRefusedWhereTheProviderTellsNone() throws Exception {
        assertThatThrownBy(() -> service.insertOauth2Configuration(AuthProvider.google, client(), null, null,
                Oauth2ConfigurationType.AUTHENTICATION, "Google", null, Oauth2UserMatching.LOGIN_NAME))
                .isInstanceOf(GeboOauth2Exception.class).hasMessageContaining("google");

        org.mockito.Mockito.verify(service.repository, org.mockito.Mockito.never()).insert(any());
        org.mockito.Mockito.verify(service.secretService, org.mockito.Mockito.never()).storeSecret(any(),
                anyString(), anyString());
        // by e-mail it is a configuration like any other
        service.insertOauth2Configuration(AuthProvider.google, client(), null, null,
                Oauth2ConfigurationType.AUTHENTICATION, "Google", null, Oauth2UserMatching.EMAIL);
        org.mockito.Mockito.verify(service.repository).insert(inserted.capture());
        assertThat(inserted.getValue().getUserMatching()).isEqualTo(Oauth2UserMatching.EMAIL);
    }
}
