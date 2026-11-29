/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.security.services.impl.GMicrosoftAccountsIdTokenValidator;

/**
 * Which providers an administrator is offered when configuring single sign-on.
 */
class AuthProviderTest {

    private List<AuthProvider> offered() {
        return AuthProvider.getOauth2Providers().stream().map(dto -> dto.getProvider()).toList();
    }

    @Test
    void onlyOauth2ProvidersAreOffered() {
        assertThat(offered()).doesNotContain(AuthProvider.local, AuthProvider.ldap);
        assertThat(offered()).contains(AuthProvider.google, AuthProvider.keycloak, AuthProvider.oauth2_generic);
    }

    /**
     * Both kinds of Microsoft configuration can be made: the Microsoft accounts one,
     * for personal accounts and the organizations it admits, and the one for the
     * accounts of a single organization, by its tenant id.
     */
    @Test
    void bothKindsOfMicrosoftAccountAreOffered() {
        assertThat(offered()).contains(AuthProvider.microsoft, AuthProvider.microsoft_multitenant);
    }

    /**
     * The administration form asks for the attributes a provider declares, and the
     * login of the Microsoft accounts configuration reads the tenants it admits from
     * one of them: the two names must be the same, or the list typed in the form would
     * never be read.
     */
    @Test
    void theMicrosoftAccountsProviderAsksForTheTenantsItAdmits() {
        assertThat(AuthProvider.microsoft.getAuthProviderDto().getCustomAttributes().stream()
                .map(attribute -> attribute.getAttributeName()))
                .containsExactly(GMicrosoftAccountsIdTokenValidator.ALLOWED_TENANTS);
    }

    /**
     * The constant for personal accounts was first written against Microsoft's shared
     * endpoints and is kept under that name: installations that saved a configuration
     * against it still read it back, and an enum that no longer has the name simply
     * fails to load them.
     */
    @Test
    void theConstantStaysSoOldConfigurationsStillLoad() {
        assertThat(AuthProvider.valueOf("microsoft")).isEqualTo(AuthProvider.microsoft);
        assertThat(AuthProvider.getAllProviders().stream().map(dto -> dto.getProvider()))
                .contains(AuthProvider.microsoft);
    }

    /**
     * Where each provider says the login name of a person. A configuration that
     * matches its users by login name reads the first of these the provider sent.
     */
    @Test
    void eachProviderTellsWhereTheLoginNameComes() {
        assertThat(AuthProvider.keycloak.getLoginNameClaims()).containsExactly("preferred_username");
        assertThat(AuthProvider.microsoft.getLoginNameClaims()).containsExactly("preferred_username");
        assertThat(AuthProvider.microsoft_multitenant.getLoginNameClaims()).containsExactly("preferred_username");
        assertThat(AuthProvider.oauth2_generic.getLoginNameClaims()).containsExactly("preferred_username");
        // the id token names it one way, the access token another: in this order
        assertThat(AuthProvider.aws_cognito.getLoginNameClaims()).containsExactly("cognito:username", "username");
    }

    /**
     * Google tells no login name apart from the e-mail, and the one of an Identity
     * Center user is not verified yet: their users are matched by e-mail only.
     */
    @Test
    void theProvidersWithoutALoginNameMatchByEmailOnly() {
        assertThat(AuthProvider.google.getLoginNameClaims()).isEmpty();
        assertThat(AuthProvider.aws_identity_center.getLoginNameClaims()).isEmpty();
        assertThat(AuthProvider.google.isLoginNameMatchingAvailable()).isFalse();
        assertThat(AuthProvider.aws_identity_center.isLoginNameMatchingAvailable()).isFalse();
        assertThat(AuthProvider.keycloak.isLoginNameMatchingAvailable()).isTrue();
        assertThat(AuthProvider.aws_cognito.isLoginNameMatchingAvailable()).isTrue();
    }

    /**
     * The id a person keeps for good. Microsoft gives a different "sub" to each
     * client application and the same "oid" to all of them, so a token issued to
     * another client would not be recognised by "sub".
     */
    @Test
    void eachProviderTellsWhereThePermanentIdComes() {
        assertThat(AuthProvider.microsoft.getPermanentIdClaim()).isEqualTo("oid");
        assertThat(AuthProvider.microsoft_multitenant.getPermanentIdClaim()).isEqualTo("oid");
        assertThat(List.of(AuthProvider.keycloak, AuthProvider.aws_cognito, AuthProvider.google,
                AuthProvider.oauth2_generic, AuthProvider.aws_identity_center))
                .allSatisfy(provider -> assertThat(provider.getPermanentIdClaim()).isEqualTo("sub"));
    }

    /** A local or LDAP user signs in through no provider that sends claims. */
    @Test
    void theProvidersThatAreNotOauth2TellNeither() {
        for (AuthProvider provider : List.of(AuthProvider.local, AuthProvider.ldap)) {
            assertThat(provider.getLoginNameClaims()).isEmpty();
            assertThat(provider.getPermanentIdClaim()).isNull();
            assertThat(provider.isLoginNameMatchingAvailable()).isFalse();
        }
    }

    /**
     * The forms read the claims from what the providers endpoint answers: every
     * provider's answer carries them as the provider declares them.
     */
    @Test
    void whatTheFormsReadCarriesTheClaimsOfEachProvider() {
        assertThat(AuthProvider.getAllProviders()).allSatisfy(dto -> {
            assertThat(dto.getLoginNameClaims()).isEqualTo(dto.getProvider().getLoginNameClaims());
            assertThat(dto.getPermanentIdClaim()).isEqualTo(dto.getProvider().getPermanentIdClaim());
            assertThat(dto.isLoginNameMatchingAvailable()).isEqualTo(!dto.getLoginNameClaims().isEmpty());
        });
    }
}
