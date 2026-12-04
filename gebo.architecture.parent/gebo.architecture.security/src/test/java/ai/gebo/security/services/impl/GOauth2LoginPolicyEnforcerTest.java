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
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;

import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.GeboLoginPolicy;
import ai.gebo.security.model.Oauth2SyncUsersData;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2ConfigurationService;
import ai.gebo.security.services.IGOauth2UserSyncService;
import ai.gebo.security.services.IGOauth2UserSyncServiceConditionedImplementationProvider;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * The decision {@code ai.gebo.security.loginPolicy} governs, which until now never
 * ran for a browser login: every configuration saved through the administration
 * form logs in with the standard openid scopes, and those logins went to Spring's
 * own user service.
 *
 * <p>
 * Which user the identity is, is said by {@link Oauth2UserResolver}: the cases
 * below that are about the matching check that the enforcer asks it, refuses what
 * it refuses under every policy, hands what it found to the sync handler, and
 * records what the login learned.
 * </p>
 */
class GOauth2LoginPolicyEnforcerTest {

    private static final String REGISTRATION = "keycloak-1";
    private static final String EMAIL = "invited@demo-company.example";
    private static final String SUBJECT = "f81d4fae-permanent-id";
    private static final Oauth2UserIdentity IDENTITY = new Oauth2UserIdentity(EMAIL, AuthProvider.keycloak,
            REGISTRATION, SUBJECT, EMAIL);

    private IGOauth2ConfigurationService configurations;
    private IGUsersAdminService users;
    private GeboSecurityConfig securityConfig;
    private IGOauth2UserSyncServiceConditionedImplementationProvider syncProvider;
    private IGOauth2UserSyncService sync;
    private GOauth2LoginPolicyEnforcer enforcer;
    private OAuth2User identity;
    private Map<String, Object> attributes;
    private Oauth2RuntimeConfiguration runtime;
    private SecurityEvent event;
    private Map<String, Object> details;

    @BeforeEach
    void setUp() throws Exception {
        configurations = mock(IGOauth2ConfigurationService.class);
        users = mock(IGUsersAdminService.class);
        securityConfig = new GeboSecurityConfig();
        syncProvider = mock(IGOauth2UserSyncServiceConditionedImplementationProvider.class);
        sync = mock(IGOauth2UserSyncService.class);
        IGSecurityAuditLoggerService audit = mock(IGSecurityAuditLoggerService.class);
        event = mock(SecurityEvent.class);
        details = new HashMap<>();
        when(event.getDetails()).thenReturn(details);
        when(audit.newSecurityEvent()).thenReturn(event);
        when(syncProvider.handlerOf(any(Oauth2SyncUsersData.class))).thenReturn(sync);

        runtime = new Oauth2RuntimeConfiguration();
        runtime.setRegistrationId(REGISTRATION);
        runtime.setProvider(AuthProvider.keycloak);
        runtime.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
        when(configurations.findOauth2ClientRegistrationByRegistrationId(REGISTRATION))
                .thenReturn(new Oauth2ClientRegistration(null, runtime));

        // what the provider said of the person who logged in
        attributes = new HashMap<>();
        attributes.put("sub", SUBJECT);
        attributes.put("email", EMAIL);
        identity = mock(OAuth2User.class);
        when(identity.getAttributes()).thenReturn(attributes);

        enforcer = new GOauth2LoginPolicyEnforcer(configurations, users, securityConfig, syncProvider, audit);
    }

    private static EditableUser userOf(AuthProvider provider) {
        EditableUser user = new EditableUser();
        user.setUsername(EMAIL);
        user.setAuthProvider(provider);
        return user;
    }

    private static EditableUser disabledUserOf(AuthProvider provider) {
        EditableUser user = userOf(provider);
        user.setDisabled(true);
        return user;
    }

    @Test
    void anIdentityNobodyInvitedIsRefused() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        when(users.findUserByUsername(EMAIL)).thenReturn(null);

        assertThatThrownBy(() -> enforcer.enforce(REGISTRATION, identity))
                .isInstanceOf(OAuth2AuthenticationException.class);
        verify(sync, never()).createOrSyncUser(any());
    }

    @Test
    void anIdentityRegisteredAgainstAnotherProviderIsRefused() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        when(users.findUserByUsername(EMAIL)).thenReturn(userOf(AuthProvider.google));

        assertThatThrownBy(() -> enforcer.enforce(REGISTRATION, identity))
                .isInstanceOf(OAuth2AuthenticationException.class);
    }

    @Test
    void anInvitedIdentityIsLetInAndRefreshed() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        when(users.findUserByUsername(EMAIL)).thenReturn(userOf(AuthProvider.keycloak));

        assertThatCode(() -> enforcer.enforce(REGISTRATION, identity)).doesNotThrowAnyException();
        verify(sync).syncUser(any(Oauth2SyncUsersData.class));
    }

    @Test
    void whereEveryIdentityIsTrustedAnUnknownOneBecomesAUser() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
        when(users.findUserByUsername(EMAIL)).thenReturn(null);

        assertThatCode(() -> enforcer.enforce(REGISTRATION, identity)).doesNotThrowAnyException();
        verify(sync).createOrSyncUser(any(Oauth2SyncUsersData.class));
    }

    /**
     * The password login and every token refuse a disabled account; the provider's
     * login has to as well, whatever the policy, and before the account is refreshed.
     */
    @Test
    void aDisabledAccountIsRefusedWhateverThePolicy() {
        for (GeboLoginPolicy policy : GeboLoginPolicy.values()) {
            securityConfig.setLoginPolicy(policy);
            when(users.findUserByUsername(EMAIL)).thenReturn(disabledUserOf(AuthProvider.keycloak));
            details.clear();

            assertThatThrownBy(() -> enforcer.enforce(REGISTRATION, identity)).as("%s", policy)
                    .isInstanceOf(OAuth2AuthenticationException.class);
            assertThat(details.get("reason")).as("%s", policy).isEqualTo("userDisabled");
        }
        verify(sync, never()).syncUser(any());
        verify(sync, never()).createOrSyncUser(any());
    }

    @Test
    void theRefusalOfADisabledAccountIsAudited() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        when(users.findUserByUsername(EMAIL)).thenReturn(disabledUserOf(AuthProvider.keycloak));

        assertThatThrownBy(() -> enforcer.enforce(REGISTRATION, identity))
                .isInstanceOf(OAuth2AuthenticationException.class);
        verify(event).setOutcome(SecurityAuditTaxonomy.Outcome.DENIED);
        verify(event).setResourceId(EMAIL);
    }

    /**
     * An account of that name registered against another provider is the more
     * telling reason, and the one recorded, disabled or not.
     */
    @Test
    void aDisabledAccountOfAnotherProviderIsRecordedAsAMismatch() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        when(users.findUserByUsername(EMAIL)).thenReturn(disabledUserOf(AuthProvider.google));

        assertThatThrownBy(() -> enforcer.enforce(REGISTRATION, identity))
                .isInstanceOf(OAuth2AuthenticationException.class);
        assertThat(details.get("reason")).isEqualTo("authProviderMismatch");
    }

    @Test
    void anAccountExplicitlyEnabledIsLetIn() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        EditableUser enabled = userOf(AuthProvider.keycloak);
        enabled.setDisabled(false);
        when(users.findUserByUsername(EMAIL)).thenReturn(enabled);

        assertThatCode(() -> enforcer.enforce(REGISTRATION, identity)).doesNotThrowAnyException();
        verify(sync).syncUser(any(Oauth2SyncUsersData.class));
    }

    /**
     * The field the configuration matches its users by is not in what the provider
     * said: there is nobody to look for. It used to be refused with no event at all.
     */
    @Test
    void anIdentityWithoutAnEmailIsRefused() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
        attributes.remove("email");

        assertThatThrownBy(() -> enforcer.enforce(REGISTRATION, identity))
                .isInstanceOf(OAuth2AuthenticationException.class);
        assertThat(details.get("reason")).isEqualTo("noUsernameClaim");
        // the NAMES of the claims that were looked for, never what a claim holds
        assertThat(details.get("lookedForClaims")).isEqualTo(List.of("email"));
        verify(event).setOutcome(SecurityAuditTaxonomy.Outcome.DENIED);
        verify(sync, never()).createOrSyncUser(any());
        verify(users, never()).recordOauth2Identity(any());
    }

    // --- which user: the resolver's answer ---------------------------------------

    /** Renamed at the provider, the person keeps the account: it is told by the permanent id. */
    @Test
    void theUserIsToldByThePermanentIdWhateverTheProviderCallsItNow() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        EditableUser bound = userOf(AuthProvider.keycloak);
        bound.setOauth2RegistrationId(REGISTRATION);
        bound.setOauth2Subject(SUBJECT);
        when(users.findUserByOauth2Subject(REGISTRATION, SUBJECT)).thenReturn(bound);
        attributes.put("email", "renamed@demo-company.example");

        assertThatCode(() -> enforcer.enforce(REGISTRATION, identity)).doesNotThrowAnyException();

        assertThat(details.get("matchedBy")).isEqualTo("PERMANENT_ID");
        assertThat(details.get("usernameClaim")).isEqualTo("sub");
        assertThat(details.get("alreadyExisted")).isEqualTo(true);
        // the event names the Gebo.ai user, not what the provider calls the person now
        verify(event).setResourceId(EMAIL);
        verify(users, never()).findUserByUsername("renamed@demo-company.example");
        // the e-mail the provider gives now is what there is to write
        verify(users).recordOauth2Identity(new Oauth2UserIdentity(EMAIL, AuthProvider.keycloak, REGISTRATION, SUBJECT,
                "renamed@demo-company.example"));
    }

    /** Usernames are stored lower-cased: a provider e-mail in mixed case finds its user. */
    @Test
    void aProviderEmailInMixedCaseFindsTheUserStoredLowerCased() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        attributes.put("email", "Invited@Demo-Company.Example");
        when(users.findUserByUsername(EMAIL)).thenReturn(userOf(AuthProvider.keycloak));

        assertThatCode(() -> enforcer.enforce(REGISTRATION, identity)).doesNotThrowAnyException();

        verify(users, never()).findUserByUsername("Invited@Demo-Company.Example");
        verify(event).setResourceId(EMAIL);
        assertThat(details.get("matchedBy")).isEqualTo("CONFIGURED_FIELD");
        assertThat(details.get("usernameClaim")).isEqualTo("email");
    }

    /** A provider that sends no e-mail can be used by login name. Before, it could not log in at all. */
    @Test
    void byLoginNameAnIdentityWithoutAnEmailIsLetIn() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        runtime.setUserMatching(Oauth2UserMatching.LOGIN_NAME);
        attributes.remove("email");
        attributes.put("preferred_username", "Invited");
        EditableUser invited = userOf(AuthProvider.keycloak);
        invited.setUsername("invited");
        when(users.findUserByUsername("invited")).thenReturn(invited);

        assertThatCode(() -> enforcer.enforce(REGISTRATION, identity)).doesNotThrowAnyException();

        assertThat(details.get("userMatching")).isEqualTo("LOGIN_NAME");
        assertThat(details.get("usernameClaim")).isEqualTo("preferred_username");
        verify(event).setResourceId("invited");
        verify(users).recordOauth2Identity(
                new Oauth2UserIdentity("invited", AuthProvider.keycloak, REGISTRATION, SUBJECT, null));
    }

    /** The sync handler is told who the person is: it does not read the username out of the claims again. */
    @Test
    void theSyncHandlerIsGivenWhatTheResolverFound() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        EditableUser invited = userOf(AuthProvider.keycloak);
        when(users.findUserByUsername(EMAIL)).thenReturn(invited);

        enforcer.enforce(REGISTRATION, identity);

        ArgumentCaptor<Oauth2SyncUsersData> data = ArgumentCaptor.forClass(Oauth2SyncUsersData.class);
        verify(sync).syncUser(data.capture());
        assertThat(data.getValue().getIdentity()).isEqualTo(IDENTITY);
        assertThat(data.getValue().getIdentity().getOauth2Subject()).isEqualTo(SUBJECT);
        assertThat(data.getValue().getUser()).isSameAs(invited);
        assertThat(data.getValue().getOauth2User()).isSameAs(identity);
        assertThat(data.getValue().getConfig().getRuntimeConfiguration()).isSameAs(runtime);
    }

    /**
     * An accepted login of a user that exists records what it learned BEFORE the
     * handler runs, and hands the handler the user as stored then: a handler saves
     * the user it syncs, and one stored before users were bound to a configuration
     * could not be saved without it.
     */
    @Test
    void anAcceptedLoginRecordsItsConfigurationPermanentIdAndEmailBeforeTheHandler() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        when(users.findUserByUsername(EMAIL)).thenReturn(userOf(AuthProvider.keycloak));
        EditableUser stored = userOf(AuthProvider.keycloak);
        stored.setOauth2RegistrationId(REGISTRATION);
        when(users.recordOauth2Identity(IDENTITY)).thenReturn(stored);

        enforcer.enforce(REGISTRATION, identity);

        InOrder order = inOrder(sync, users);
        order.verify(users).recordOauth2Identity(IDENTITY);
        ArgumentCaptor<Oauth2SyncUsersData> data = ArgumentCaptor.forClass(Oauth2SyncUsersData.class);
        order.verify(sync).syncUser(data.capture());
        assertThat(data.getValue().getUser()).isSameAs(stored);
        verify(users, times(1)).recordOauth2Identity(IDENTITY);
    }

    @Test
    void theUserCreatedForATrustedIdentityCarriesWhatTheLoginLearned() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);

        enforcer.enforce(REGISTRATION, identity);

        ArgumentCaptor<Oauth2SyncUsersData> data = ArgumentCaptor.forClass(Oauth2SyncUsersData.class);
        verify(sync).createOrSyncUser(data.capture());
        assertThat(data.getValue().getUser()).isNull();
        assertThat(data.getValue().getIdentity()).isEqualTo(IDENTITY);
        assertThat(details.get("alreadyExisted")).isEqualTo(false);
        verify(users).recordOauth2Identity(IDENTITY);
        verify(event).setAction(SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_PROVISION);
        verify(event).setOutcome(SecurityAuditTaxonomy.Outcome.SUCCESS);
    }

    /** The handler of an installation with none of its own creates the user from the resolved identity. */
    @Test
    void theDefaultHandlerCreatesTheUserFromTheResolvedIdentity() {
        IGOauth2UserSyncService defaultHandler = new GOauth2UserSyncServiceConditionedImplementationProviderImpl(
                List.of(), users).defaultHandler();
        // a provider that calls the person otherwise than the username it was resolved to
        attributes.put("email", "Somebody.Else@Demo-Company.Example");

        defaultHandler.createOrSyncUser(new Oauth2SyncUsersData(null, identity,
                new Oauth2ClientRegistration(null, runtime), IDENTITY));

        verify(users).createUserIfNotExists(IDENTITY);
    }

    /**
     * What the resolver refuses is refused under every policy, with its reason, and
     * nobody is created or refreshed: a user of that name of another provider, of
     * another configuration, or known under another permanent id.
     */
    @Test
    void whatTheResolverRefusesIsRefusedWhateverThePolicyWithItsReason() {
        EditableUser ofAnotherProvider = userOf(AuthProvider.google);
        EditableUser ofAnotherConfiguration = userOf(AuthProvider.keycloak);
        ofAnotherConfiguration.setOauth2RegistrationId("keycloak-2");
        EditableUser ofAnotherPerson = userOf(AuthProvider.keycloak);
        ofAnotherPerson.setOauth2RegistrationId(REGISTRATION);
        ofAnotherPerson.setOauth2Subject("the-id-of-who-left");
        Map<EditableUser, String> reasons = new LinkedHashMap<>();
        reasons.put(ofAnotherProvider, "authProviderMismatch");
        reasons.put(ofAnotherConfiguration, "otherLoginConfiguration");
        reasons.put(ofAnotherPerson, "permanentIdMismatch");

        for (GeboLoginPolicy policy : GeboLoginPolicy.values()) {
            for (Map.Entry<EditableUser, String> refused : reasons.entrySet()) {
                securityConfig.setLoginPolicy(policy);
                when(users.findUserByUsername(EMAIL)).thenReturn(refused.getKey());
                details.clear();

                assertThatThrownBy(() -> enforcer.enforce(REGISTRATION, identity)).as("%s %s", policy, refused.getValue())
                        .isInstanceOf(OAuth2AuthenticationException.class);
                assertThat(details.get("reason")).as("%s", policy).isEqualTo(refused.getValue());
                assertThat(details.get("registeredAuthProvider")).as("%s", policy)
                        .isEqualTo(String.valueOf(refused.getKey().getAuthProvider()));
            }
        }
        verify(sync, never()).syncUser(any());
        verify(sync, never()).createOrSyncUser(any());
        verify(users, never()).recordOauth2Identity(any());
        verify(users, never()).createUserIfNotExists(any());
    }

    /** A login whose identity cannot be recorded fails, and says so in the audit. */
    @Test
    void aLoginWhoseIdentityCannotBeRecordedFails() {
        securityConfig.setLoginPolicy(GeboLoginPolicy.REQUIRE_INVITATION);
        when(users.findUserByUsername(EMAIL)).thenReturn(userOf(AuthProvider.keycloak));
        when(users.recordOauth2Identity(IDENTITY)).thenThrow(new IllegalStateException("cannot be written"));

        assertThatThrownBy(() -> enforcer.enforce(REGISTRATION, identity)).isInstanceOf(IllegalStateException.class);
        assertThat(details.get("error")).isEqualTo("cannot be written");
        verify(event).setOutcome(SecurityAuditTaxonomy.Outcome.FAILURE);
    }
}
