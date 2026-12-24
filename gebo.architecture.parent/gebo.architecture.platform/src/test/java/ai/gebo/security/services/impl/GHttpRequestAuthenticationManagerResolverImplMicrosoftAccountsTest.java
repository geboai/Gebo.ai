/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import static ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner.CONTOSO;
import static ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner.FABRIKAM;
import static ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner.claimsOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;

import ai.gebo.architecture.environment.ArchitectureType;
import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.GeboLoginPolicy;
import ai.gebo.security.model.Oauth2SyncUsersData;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGOauth2UserSyncService;
import ai.gebo.security.services.IGOauth2UserSyncServiceConditionedImplementationProvider;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.authmanagers.GOauth2ResourceServerUserProvisioner;
import ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner;
import ai.gebo.security.services.impl.authmanagers.Oauth2ResourceServerSyncTokenCache;

/**
 * A bearer token of a person of an organization, sent to the API as a client sends
 * it, with no header of Gebo's own, while the only configuration that admits that
 * organization is the Microsoft accounts one.
 */
class GHttpRequestAuthenticationManagerResolverImplMicrosoftAccountsTest {

    private static final String EMAIL = "anna.bianchi@contoso.example";

    private static MicrosoftTokenSigner signer;

    private IGOauth2RuntimeConfigurationDao configurations;
    private UserDetailsService users;
    private IGUsersAdminService usersAdmin;
    private GeboSecurityConfig securityConfig;

    @BeforeAll
    static void serveTheKeys() throws Exception {
        signer = new MicrosoftTokenSigner();
    }

    @AfterAll
    static void stopServingTheKeys() {
        signer.close();
    }

    @BeforeEach
    void setUp() {
        Oauth2RuntimeConfiguration microsoft = signer.microsoftAccounts("microsoft-test", "consumers, " + CONTOSO,
                null);
        configurations = mock(IGOauth2RuntimeConfigurationDao.class);
        when(configurations.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION))
                .thenReturn(List.of(microsoft));
        when(configurations.findByCode("microsoft-test")).thenReturn(microsoft);
        users = mock(UserDetailsService.class);
        usersAdmin = mock(IGUsersAdminService.class);
        securityConfig = new GeboSecurityConfig();
    }

    /** The person as a user of the Microsoft accounts provider, under the e-mail of the token. */
    private static EditableUser storedUser() {
        EditableUser stored = new EditableUser();
        stored.setUsername(EMAIL);
        stored.setAuthProvider(AuthProvider.microsoft);
        stored.setOauth2RegistrationId("microsoft-test");
        return stored;
    }

    private Authentication authenticate(String token) {
        IGSecurityAuditLoggerService audit = mock(IGSecurityAuditLoggerService.class);
        when(audit.newSecurityEvent()).thenAnswer(invocation -> new SecurityEvent(ArchitectureType.MONOLITHIC, null,
                "203.0.113.7", "test", "test-correlation-id", Instant.now().toString(), "test", "GET", "/api"));
        IGOauth2UserSyncServiceConditionedImplementationProvider handlers = mock(
                IGOauth2UserSyncServiceConditionedImplementationProvider.class);
        // the handler of an installation with no handler of its own: it creates the user
        // from the identity the token resolved to
        when(handlers.handlerOf(any(Oauth2SyncUsersData.class))).thenReturn(new IGOauth2UserSyncService() {
            @Override
            public void createOrSyncUser(Oauth2SyncUsersData data) {
                usersAdmin.createUserIfNotExists(data.getIdentity());
            }

            @Override
            public void syncUser(Oauth2SyncUsersData data) {
            }

            @Override
            public boolean isHandlerFor(Oauth2SyncUsersData data) {
                return true;
            }
        });
        GOauth2ResourceServerUserProvisioner provisioner = new GOauth2ResourceServerUserProvisioner(handlers,
                usersAdmin, securityConfig, new Oauth2ResourceServerSyncTokenCache(300), audit);
        GHttpRequestAuthenticationManagerResolverImpl resolver = new GHttpRequestAuthenticationManagerResolverImpl(
                users, mock(PasswordEncoder.class), configurations, mock(LocalJwtTokenProvider.class), users,
                usersAdmin, provisioner, null, false);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/anything");
        request.addHeader("Authorization", "Bearer " + token);
        return resolver.resolve(request).authenticate(new BearerTokenAuthenticationToken(token));
    }

    private static UserDetails user() {
        return User.withUsername(EMAIL).password("").roles("USER").build();
    }

    @Test
    void aPersonOfAnAdmittedOrganizationIsAuthenticated() throws Exception {
        when(usersAdmin.findUserByUsername(EMAIL)).thenReturn(storedUser());
        when(users.loadUserByUsername(EMAIL)).thenReturn(user());

        Authentication authenticated = authenticate(signer.sign(claimsOf(CONTOSO)));

        assertThat(authenticated.isAuthenticated()).isTrue();
        assertThat(authenticated.getName()).isEqualTo(EMAIL);
    }

    @Test
    void aPersonOfAnotherOrganizationIsRefused() throws Exception {
        when(usersAdmin.findUserByUsername(EMAIL)).thenReturn(storedUser());
        when(users.loadUserByUsername(EMAIL)).thenReturn(user());
        String token = signer.sign(claimsOf(FABRIKAM));

        assertThatThrownBy(() -> authenticate(token)).isInstanceOf(AuthenticationException.class);
    }

    /**
     * Where the policy creates the people it does not know yet, the new account is
     * recorded against the provider that admitted the token, found from the
     * organization's issuer, with the configuration that validated it and the
     * permanent id Microsoft gives the person: the "oid", not the "sub".
     */
    @Test
    void aPersonCreatedOnFirstSightIsRecordedAgainstTheMicrosoftAccountsProvider() throws Exception {
        securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
        Oauth2UserIdentity identity = new Oauth2UserIdentity(EMAIL, AuthProvider.microsoft, "microsoft-test",
                "00000000-0000-0000-0000-00000000a11a", EMAIL);
        EditableUser created = storedUser();
        created.setOauth2Subject(identity.getOauth2Subject());
        // nobody at first; once created, the same token finds its user by the permanent id
        doAnswer(invocation -> {
            when(usersAdmin.findUserByOauth2Subject("microsoft-test", identity.getOauth2Subject()))
                    .thenReturn(created);
            return null;
        }).when(usersAdmin).createUserIfNotExists(identity);
        when(users.loadUserByUsername(EMAIL)).thenReturn(user());

        String token = signer.sign(claimsOf(CONTOSO).claim("oid", identity.getOauth2Subject()));
        assertThat(authenticate(token).getName()).isEqualTo(EMAIL);

        verify(usersAdmin).createUserIfNotExists(identity);
    }

    /** Under the policy that invites its users, a person nobody invited stays out and nobody is created. */
    @Test
    void aPersonNobodyInvitedIsNotCreatedWhereUsersAreInvited() throws Exception {
        String token = signer.sign(claimsOf(CONTOSO));

        assertThatThrownBy(() -> authenticate(token)).isInstanceOf(AuthenticationException.class);
        verify(usersAdmin, never()).createUserIfNotExists(any());
    }
}
