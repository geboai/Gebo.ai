/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl.authmanagers;

import static ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner.CLIENT_ID;
import static ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner.CONTOSO;
import static ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner.FABRIKAM;
import static ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner.PERSONAL;
import static ai.gebo.security.services.impl.authmanagers.MicrosoftTokenSigner.claimsOf;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtValidationException;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;

/**
 * Which bearer tokens the API accepts for a configuration, on tokens signed with a
 * key served as a provider serves its keys.
 *
 * <p>
 * The Microsoft accounts configuration has people of several tenants, each signing
 * under an issuer of its own: a token is accepted for it when it comes from a tenant
 * the configuration admits, exactly as the login admits the id token.
 * </p>
 */
class JwtDecoderCacheTest {

    private static MicrosoftTokenSigner signer;

    @BeforeAll
    static void serveTheKeys() throws Exception {
        signer = new MicrosoftTokenSigner();
    }

    @AfterAll
    static void stopServingTheKeys() {
        signer.close();
    }

    private static Oauth2RuntimeConfiguration admitting(String allowedTenants) {
        return signer.microsoftAccounts("microsoft-test", allowedTenants, null);
    }

    @Test
    void aTokenOfAnAdmittedTenantIsAccepted() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration configuration = admitting("consumers, " + CONTOSO);

        assertThat(cache.forConfiguration(configuration).decode(signer.sign(claimsOf(CONTOSO)))
                .getClaimAsString("tid")).isEqualTo(CONTOSO);
        assertThat(cache.forConfiguration(configuration).decode(signer.sign(claimsOf(PERSONAL)))
                .getClaimAsString("tid")).isEqualTo(PERSONAL);
    }

    @Test
    void aTokenOfATenantNotAdmittedIsRefused() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        String token = signer.sign(claimsOf(FABRIKAM));

        assertThatThrownBy(() -> cache.forConfiguration(admitting("consumers, " + CONTOSO)).decode(token))
                .isInstanceOf(JwtValidationException.class).hasMessageContaining(FABRIKAM);
    }

    /**
     * A configuration saved before the tenants could be listed was meant for
     * personal accounts, and keeps accepting their tokens, and only theirs.
     */
    @Test
    void aConfigurationThatListsNoTenantAcceptsPersonalAccountsOnly() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration configuration = admitting(null);

        assertThat(cache.forConfiguration(configuration).decode(signer.sign(claimsOf(PERSONAL)))).isNotNull();
        String organization = signer.sign(claimsOf(CONTOSO));
        assertThatThrownBy(() -> cache.forConfiguration(configuration).decode(organization))
                .isInstanceOf(JwtValidationException.class);
    }

    /** The tenant is only worth checking if it is the one that signed. */
    @Test
    void aTokenWhoseIssuerIsNotTheOneOfItsTenantIsRefused() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration configuration = admitting("consumers, " + CONTOSO + ", " + FABRIKAM);
        String token = signer.sign(claimsOf(FABRIKAM).claim("tid", CONTOSO));

        assertThatThrownBy(() -> cache.forConfiguration(configuration).decode(token))
                .isInstanceOf(JwtValidationException.class);
    }

    /** Admitting the tenant replaces the issuer check only, not the others. */
    @Test
    void theSignatureTimesAndAudiencesAreStillChecked() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration configuration = admitting(CONTOSO);
        String forged = signer.signWithAnotherKey(claimsOf(CONTOSO));
        assertThatThrownBy(() -> cache.forConfiguration(configuration).decode(forged))
                .as("signed with a key the provider does not serve").isInstanceOf(BadJwtException.class);

        Instant now = Instant.now();
        String expired = signer.sign(claimsOf(CONTOSO).issueTime(Date.from(now.minusSeconds(7200)))
                .expirationTime(Date.from(now.minusSeconds(3600))));
        assertThatThrownBy(() -> cache.forConfiguration(configuration).decode(expired)).as("expired")
                .isInstanceOf(JwtValidationException.class);

        Oauth2RuntimeConfiguration pinned = signer.microsoftAccounts("microsoft-test", CONTOSO, List.of(CLIENT_ID));
        assertThat(cache.forConfiguration(pinned).decode(signer.sign(claimsOf(CONTOSO)))).isNotNull();
        String forAnotherApplication = signer.sign(claimsOf(CONTOSO).audience("another-client"));
        assertThatThrownBy(() -> cache.forConfiguration(pinned).decode(forAnotherApplication))
                .as("issued to another application").isInstanceOf(JwtValidationException.class);
    }

    /** The configuration is read on every request, and so is the list. */
    @Test
    void aTenantTakenOffTheListIsRefusedFromTheNextRequest() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        String token = signer.sign(claimsOf(CONTOSO));
        assertThat(cache.forConfiguration(admitting("consumers, " + CONTOSO)).decode(token)).isNotNull();

        assertThatThrownBy(() -> cache.forConfiguration(admitting("consumers")).decode(token))
                .isInstanceOf(JwtValidationException.class);
    }

    /**
     * Only the Microsoft accounts configuration reads the list: any other keeps its
     * single issuer, whatever attribute it was saved with.
     */
    @Test
    void anotherProviderKeepsItsOneIssuer() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        String issuer = signer.serveIssuer("/realms/company");
        Oauth2RuntimeConfiguration keycloak = MicrosoftTokenSigner.otherProvider("keycloak-test",
                AuthProvider.keycloak, issuer, CONTOSO);

        assertThat(cache.forConfiguration(keycloak).decode(signer.sign(claimsOf(CONTOSO).issuer(issuer))))
                .isNotNull();
        String microsoft = signer.sign(claimsOf(CONTOSO));
        assertThatThrownBy(() -> cache.forConfiguration(keycloak).decode(microsoft))
                .isInstanceOf(JwtValidationException.class);
    }

    /** A configuration signing under an issuer of its own, as a Keycloak realm does. */
    private static Oauth2RuntimeConfiguration realm(String registrationId, String path, List<String> audiences) {
        Oauth2RuntimeConfiguration configuration = MicrosoftTokenSigner.otherProvider(registrationId,
                AuthProvider.keycloak, signer.serveIssuer(path), null);
        configuration.setResourceServerAudiences(audiences);
        return configuration;
    }

    private static String issuerOf(Oauth2RuntimeConfiguration configuration) {
        return configuration.getProviderConfig().getIssuerUri();
    }

    /**
     * A configuration that lists no audience used to accept every token of its
     * issuer, those of its other applications included. It accepts the tokens issued
     * to its own client, wherever the provider names the client.
     */
    @Test
    void aConfigurationThatListsNoAudienceAcceptsTheTokensOfItsOwnClientOnly() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration realm = realm("keycloak-own", "/realms/own", null);
        String issuer = issuerOf(realm);

        assertThat(cache.forConfiguration(realm).decode(signer.sign(claimsOf(CONTOSO).issuer(issuer))))
                .as("the client as the audience, as on an id token").isNotNull();
        assertThat(cache.forConfiguration(realm)
                .decode(signer.sign(claimsOf(CONTOSO).issuer(issuer).audience("account").claim("azp", CLIENT_ID))))
                .as("the client as the authorized party, as on a Keycloak access token").isNotNull();
        assertThat(cache.forConfiguration(realm).decode(
                signer.sign(claimsOf(CONTOSO).issuer(issuer).audience((String) null).claim("client_id", CLIENT_ID))))
                .as("the client as client_id, as on a Cognito access token").isNotNull();

        String ofAnotherApplication = signer
                .sign(claimsOf(CONTOSO).issuer(issuer).audience("account").claim("azp", "hr-portal"));
        assertThatThrownBy(() -> cache.forConfiguration(realm).decode(ofAnotherApplication))
                .as("issued to another application of the same realm").isInstanceOf(JwtValidationException.class);
    }

    /** The applications that present tokens of their own are listed, and the list is the rule. */
    @Test
    void theAudiencesListedReplaceTheClientId() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration realm = realm("keycloak-listed", "/realms/listed",
                List.of(CLIENT_ID, "office-plugin"));
        String issuer = issuerOf(realm);

        assertThat(cache.forConfiguration(realm)
                .decode(signer.sign(claimsOf(CONTOSO).issuer(issuer).audience("account").claim("azp", "office-plugin"))))
                .isNotNull();
        assertThat(cache.forConfiguration(realm).decode(signer.sign(claimsOf(CONTOSO).issuer(issuer)))).isNotNull();

        Oauth2RuntimeConfiguration pluginOnly = realm("keycloak-listed", "/realms/plugin-only",
                List.of("office-plugin"));
        String ofItsOwnClient = signer.sign(claimsOf(CONTOSO).issuer(issuerOf(pluginOnly)));
        assertThatThrownBy(() -> cache.forConfiguration(pluginOnly).decode(ofItsOwnClient))
                .as("the client id is not listed").isInstanceOf(JwtValidationException.class);
    }

    /** An edit of the list applies from the next request, as an edit of the tenants does. */
    @Test
    void anAudienceTakenOffTheListIsRefusedFromTheNextRequest() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration listing = realm("keycloak-edited", "/realms/edited",
                List.of(CLIENT_ID, "office-plugin"));
        String issuer = issuerOf(listing);
        String ofThePlugin = signer
                .sign(claimsOf(CONTOSO).issuer(issuer).audience("account").claim("azp", "office-plugin"));
        assertThat(cache.forConfiguration(listing).decode(ofThePlugin)).isNotNull();

        Oauth2RuntimeConfiguration emptied = MicrosoftTokenSigner.otherProvider("keycloak-edited",
                AuthProvider.keycloak, issuer, null);
        assertThatThrownBy(() -> cache.forConfiguration(emptied).decode(ofThePlugin))
                .isInstanceOf(JwtValidationException.class);
    }

    /** The Microsoft accounts configuration follows the same rule. */
    @Test
    void theMicrosoftAccountsConfigurationThatListsNoAudienceAcceptsItsOwnClientOnly() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration configuration = admitting(CONTOSO);

        assertThat(cache.forConfiguration(configuration).decode(signer.sign(claimsOf(CONTOSO)))).isNotNull();
        String forAnotherApplication = signer.sign(claimsOf(CONTOSO).audience("another-client"));
        assertThatThrownBy(() -> cache.forConfiguration(configuration).decode(forAnotherApplication))
                .as("issued to another application of the tenant").isInstanceOf(JwtValidationException.class);
    }

    /**
     * A stored configuration whose client secret cannot be read comes without its
     * client: with no audience listed either, there is nothing a token could be
     * addressed to.
     */
    @Test
    void aConfigurationWithNoAudienceAndNoKnownClientAcceptsNoToken() throws Exception {
        JwtDecoderCache cache = new JwtDecoderCache();
        Oauth2RuntimeConfiguration realm = realm("keycloak-clientless", "/realms/clientless", null);
        String token = signer.sign(claimsOf(CONTOSO).issuer(issuerOf(realm)));
        assertThat(cache.forConfiguration(realm).decode(token)).as("with its client").isNotNull();

        realm.setClient(null);

        assertThatThrownBy(() -> cache.forConfiguration(realm).decode(token)).as("without its client")
                .isInstanceOf(JwtValidationException.class);
    }

    @Test
    void theReactiveApiChecksTheAudienceTheSameWay() throws Exception {
        ReactiveJwtDecoderCache cache = new ReactiveJwtDecoderCache();
        Oauth2RuntimeConfiguration realm = realm("keycloak-reactive", "/realms/reactive", null);
        String issuer = issuerOf(realm);

        assertThat(cache.forConfiguration(realm)
                .decode(signer.sign(claimsOf(CONTOSO).issuer(issuer).audience("account").claim("azp", CLIENT_ID)))
                .block()).isNotNull();
        String ofAnotherApplication = signer
                .sign(claimsOf(CONTOSO).issuer(issuer).audience("account").claim("azp", "hr-portal"));
        assertThatThrownBy(() -> cache.forConfiguration(realm).decode(ofAnotherApplication).block())
                .isInstanceOf(JwtValidationException.class);

        Oauth2RuntimeConfiguration microsoft = admitting(CONTOSO);
        String forAnotherApplication = signer.sign(claimsOf(CONTOSO).audience("another-client"));
        assertThatThrownBy(() -> cache.forConfiguration(microsoft).decode(forAnotherApplication).block())
                .isInstanceOf(JwtValidationException.class);
    }

    @Test
    void theReactiveApiAcceptsTheSameTokens() throws Exception {
        ReactiveJwtDecoderCache cache = new ReactiveJwtDecoderCache();
        Oauth2RuntimeConfiguration configuration = admitting("consumers, " + CONTOSO);

        assertThat(cache.forConfiguration(configuration).decode(signer.sign(claimsOf(CONTOSO))).block()
                .getClaimAsString("tid")).isEqualTo(CONTOSO);
        String token = signer.sign(claimsOf(FABRIKAM));
        assertThatThrownBy(() -> cache.forConfiguration(configuration).decode(token).block())
                .isInstanceOf(JwtValidationException.class).hasMessageContaining(FABRIKAM);
    }
}
