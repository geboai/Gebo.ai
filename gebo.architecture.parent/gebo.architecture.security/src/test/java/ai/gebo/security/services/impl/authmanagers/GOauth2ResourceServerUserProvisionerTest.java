/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl.authmanagers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import ai.gebo.architecture.environment.ArchitectureType;
import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.GeboLoginPolicy;
import ai.gebo.security.model.Oauth2SyncUsersData;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2UserSyncService;
import ai.gebo.security.services.IGOauth2UserSyncServiceConditionedImplementationProvider;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * A validated token that is no user of its configuration: who it is, is said by the
 * resolver; a token that does not carry the field its configuration matches by has
 * the provider's user-info endpoint asked once, behind the throttle; a user is
 * created only where every identity is trusted; what the resolver refuses is audited
 * under every policy; and nothing is ever thrown out.
 *
 * <p>
 * The user-info endpoint is answered by {@link MockRestServiceServer}: no network.
 * </p>
 */
class GOauth2ResourceServerUserProvisionerTest {

	private static final String CONFIGURATION = "keycloak-company";
	private static final String SUBJECT = "0b0e5b1c-permanent-id";
	private static final String EMAIL = "anna.bianchi@example.com";
	private static final String TOKEN = "the-access-token";
	private static final String USER_INFO = "https://sso.example.com/realms/company/protocol/openid-connect/userinfo";
	private static final Oauth2UserIdentity IDENTITY = new Oauth2UserIdentity(EMAIL, AuthProvider.keycloak,
			CONFIGURATION, SUBJECT, EMAIL);

	private IGUsersAdminService users;
	private IGOauth2UserSyncService handler;
	private GeboSecurityConfig securityConfig;
	private MockRestServiceServer provider;
	private Oauth2RuntimeConfiguration configuration;
	private final List<SecurityEvent> events = new ArrayList<>();
	private GOauth2ResourceServerUserProvisioner provisioner;

	@BeforeEach
	void setUp() {
		users = mock(IGUsersAdminService.class);
		handler = mock(IGOauth2UserSyncService.class);
		IGOauth2UserSyncServiceConditionedImplementationProvider handlers = mock(
				IGOauth2UserSyncServiceConditionedImplementationProvider.class);
		when(handlers.handlerOf(any(Oauth2SyncUsersData.class))).thenReturn(handler);
		securityConfig = new GeboSecurityConfig();
		securityConfig.setLoginPolicy(GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY);
		IGSecurityAuditLoggerService audit = new IGSecurityAuditLoggerService() {
			@Override
			public void log(SecurityEvent event) {
				events.add(event);
			}

			@Override
			public SecurityEvent newSecurityEvent() {
				return new SecurityEvent(ArchitectureType.MONOLITHIC, null, "203.0.113.7", "test",
						"test-correlation-id", Instant.now().toString(), "test", "GET", "/api");
			}
		};
		RestClient.Builder http = RestClient.builder();
		provider = MockRestServiceServer.bindTo(http).build();
		provisioner = new GOauth2ResourceServerUserProvisioner(handlers, users, securityConfig,
				new Oauth2ResourceServerSyncTokenCache(300), audit, new Oauth2UserInfoClient(http.build()));

		// the endpoint as the provider library templates it, and the attribute that fills it
		Oauth2ProviderConfig providerConfig = new Oauth2ProviderConfig();
		providerConfig.setProvider(AuthProvider.keycloak);
		providerConfig.setUserInfoUri("{serverUrl}/realms/{realm}/protocol/openid-connect/userinfo");
		GeboOauth2SecretContent client = new GeboOauth2SecretContent();
		client.setClientId("gebo");
		client.setCustomAttributes(new LinkedHashMap<>(Map.of("serverUrl", "https://sso.example.com", "realm", "company")));
		configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(CONFIGURATION);
		configuration.setProvider(AuthProvider.keycloak);
		configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		configuration.setProviderConfig(providerConfig);
		configuration.setClient(client);
	}

	private static Map<String, Object> claims(Object... namesAndValues) {
		Map<String, Object> claims = new LinkedHashMap<>();
		for (int i = 0; i < namesAndValues.length; i += 2) {
			claims.put((String) namesAndValues[i], namesAndValues[i + 1]);
		}
		return claims;
	}

	private static EditableUser user(String registrationId, String subject) {
		EditableUser user = new EditableUser();
		user.setUsername(EMAIL);
		user.setAuthProvider(AuthProvider.keycloak);
		user.setOauth2RegistrationId(registrationId);
		user.setOauth2Subject(subject);
		return user;
	}

	/** The provider answers the user-info call, once, when asked with the token as a bearer. */
	private void theProviderAnswers(String json) {
		provider.expect(once(), requestTo(USER_INFO)).andExpect(method(HttpMethod.GET))
				.andExpect(header("Authorization", "Bearer " + TOKEN))
				.andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
	}

	private SecurityEvent theEvent() {
		assertThat(events).hasSize(1);
		assertThat(events.get(0).getAction()).isEqualTo(SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_PROVISION);
		return events.get(0);
	}

	private Oauth2SyncUsersData handedToTheHandler() {
		ArgumentCaptor<Oauth2SyncUsersData> data = ArgumentCaptor.forClass(Oauth2SyncUsersData.class);
		verify(handler).createOrSyncUser(data.capture());
		return data.getValue();
	}

	// --- a token that carries the configured field -----------------------------------

	@Test
	void anUnknownIdentityBecomesAUserFromWhatTheResolverFoundWithoutAskingTheProvider() {
		boolean retry = provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN,
				claims("sub", SUBJECT, "email", "Anna.Bianchi@Example.com"));

		assertThat(retry).isTrue();
		Oauth2SyncUsersData data = handedToTheHandler();
		assertThat(data.getUser()).isNull();
		assertThat(data.getIdentity()).isEqualTo(IDENTITY);
		assertThat(data.getConfig().getRuntimeConfiguration()).isSameAs(configuration);
		assertThat(data.getOauth2User().getName()).isEqualTo("Anna.Bianchi@Example.com");
		// after the handler, whichever it is: the user carries its configuration and permanent id
		InOrder order = inOrder(handler, users);
		order.verify(handler).createOrSyncUser(any());
		order.verify(users).recordOauth2Identity(IDENTITY);
		// the token said it all: the provider is not asked
		provider.verify();
		SecurityEvent event = theEvent();
		assertThat(event.getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
		assertThat(event.getResourceId()).isEqualTo(EMAIL);
		assertThat(event.getDetails()).containsEntry("alreadyExisted", false).containsEntry("usernameClaim", "email")
				.containsEntry("registrationId", CONFIGURATION).containsEntry("userMatching", "EMAIL")
				.doesNotContainKey("userInfoLookup");
	}

	// --- a token that lacks the configured field: the user-info endpoint -------------

	/** An access token with no e-mail: the provider is asked who its bearer is, with the token. */
	@Test
	void aTokenWithoutTheConfiguredFieldHasTheUserInfoEndpointAsked() {
		theProviderAnswers("{\"sub\":\"" + SUBJECT + "\",\"email\":\"Anna.Bianchi@Example.com\",\"name\":\"Anna\"}");

		boolean retry = provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN,
				claims("sub", SUBJECT, "scope", "openid"));

		assertThat(retry).isTrue();
		// the endpoint of the provider library with its placeholders filled, the token as a bearer
		provider.verify();
		Oauth2SyncUsersData data = handedToTheHandler();
		assertThat(data.getIdentity()).isEqualTo(IDENTITY);
		// the handler sees the token's claims completed by the answer
		assertThat(data.getOauth2User().getAttributes()).containsEntry("scope", "openid").containsEntry("name", "Anna");
		verify(users).recordOauth2Identity(IDENTITY);
		SecurityEvent event = theEvent();
		assertThat(event.getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
		assertThat(event.getDetails()).containsEntry("userInfoLookup", "answered").containsEntry("usernameClaim",
				"email");
	}

	/** The call is behind the throttle: the same token asks the provider once per window. */
	@Test
	void theSameTokenAsksTheProviderOncePerWindow() {
		theProviderAnswers("{\"sub\":\"" + SUBJECT + "\",\"email\":\"" + EMAIL + "\"}");
		Map<String, Object> tokenClaims = claims("sub", SUBJECT);

		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, tokenClaims)).isTrue();
		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, tokenClaims)).isFalse();
		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, tokenClaims)).isFalse();

		// once(): a second call would have failed the mock
		provider.verify();
		verify(handler).createOrSyncUser(any());
		assertThat(events).hasSize(1);
	}

	/** The claims of the token were validated: where both speak, they win over the answer. */
	@Test
	void theTokensOwnClaimsWinOverTheAnswer() {
		configuration.setUserMatching(Oauth2UserMatching.LOGIN_NAME);
		theProviderAnswers("{\"sub\":\"" + SUBJECT + "\",\"email\":\"other@example.com\",\"preferred_username\":\"ABianchi\"}");

		provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, claims("sub", SUBJECT, "email", EMAIL));

		assertThat(handedToTheHandler().getIdentity())
				.isEqualTo(new Oauth2UserIdentity("abianchi", AuthProvider.keycloak, CONFIGURATION, SUBJECT, EMAIL));
	}

	/** A user stored before, under the e-mail the token does not carry: found through the answer, and bound. */
	@Test
	void anExistingUserFoundThroughTheAnswerIsBoundToItsPermanentId() {
		EditableUser old = user(null, null);
		when(users.findUserByUsername(EMAIL)).thenReturn(old);
		theProviderAnswers("{\"sub\":\"" + SUBJECT + "\",\"email\":\"" + EMAIL + "\"}");

		boolean retry = provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, claims("sub", SUBJECT));

		assertThat(retry).isTrue();
		assertThat(handedToTheHandler().getUser()).isSameAs(old);
		// which is how the retry of the request, and the next requests of this token, find it
		verify(users).recordOauth2Identity(IDENTITY);
		assertThat(theEvent().getDetails()).containsEntry("alreadyExisted", true).containsEntry("matchedBy",
				"CONFIGURED_FIELD");
	}

	@Test
	void aUserInfoCallThatFailsLeavesTheTokenUnrecognised() {
		provider.expect(once(), requestTo(USER_INFO)).andRespond(withServerError().body("{\"error\":\"down\"}"));

		boolean retry = provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, claims("sub", SUBJECT));

		assertThat(retry).isFalse();
		verifyNoInteractions(handler);
		verify(users, never()).recordOauth2Identity(any());
		SecurityEvent event = theEvent();
		assertThat(event.getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.DENIED);
		assertThat(event.getDetails()).containsEntry("reason", "noUsernameClaim")
				.containsEntry("userInfoLookup", "failed").containsEntry("lookedForClaims", List.of("email"))
				// the NAMES of the claims the token presented
				.containsEntry("presentedClaims", List.of("sub"));
		// the kind of failure and its status, not what the provider sent back
		assertThat((String) event.getDetails().get("userInfoError")).contains("500").doesNotContain("down");
	}

	@Test
	void aUserInfoCallTheProviderRefusesLeavesTheTokenUnrecognised() {
		provider.expect(once(), requestTo(USER_INFO)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, claims("sub", SUBJECT))).isFalse();

		verifyNoInteractions(handler);
		assertThat(theEvent().getDetails()).containsEntry("userInfoLookup", "failed");
		assertThat((String) theEvent().getDetails().get("userInfoError")).contains("401");
	}

	/** An answer about another person is not an answer about the bearer of this token. */
	@Test
	void anAnswerForAnotherSubjectIsNotUsed() {
		theProviderAnswers("{\"sub\":\"somebody-else\",\"email\":\"" + EMAIL + "\"}");

		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, claims("sub", SUBJECT))).isFalse();

		verifyNoInteractions(handler);
		verify(users, never()).findUserByUsername(EMAIL);
		assertThat(theEvent().getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.DENIED);
		assertThat(theEvent().getDetails()).containsEntry("userInfoLookup", "subjectMismatch");
	}

	/**
	 * A token with neither the field nor the permanent id: what the provider would say
	 * could not be found again by the next request of the same token. It is not asked.
	 */
	@Test
	void aTokenWithoutPermanentIdDoesNotAskTheProvider() {
		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, claims("scope", "openid")))
				.isFalse();

		provider.verify();
		verifyNoInteractions(handler);
		assertThat(theEvent().getDetails()).containsEntry("userInfoLookup", "skippedNoPermanentId")
				.containsEntry("reason", "noUsernameClaim");
	}

	@Test
	void aConfigurationWithoutAUserInfoEndpointDoesNotAsk() {
		// an attribute missing: the endpoint keeps a placeholder, and is no address to send a token to
		configuration.getClient().setCustomAttributes(new LinkedHashMap<>(Map.of("realm", "company")));

		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, claims("sub", SUBJECT))).isFalse();

		provider.verify();
		assertThat(theEvent().getDetails()).containsEntry("userInfoLookup", "noEndpoint");
	}

	// --- the policy, the refusals, the failures ---------------------------------------

	/** Where users are invited an unknown identity is not created, the provider not asked, nothing audited. */
	@Test
	void whereUsersAreInvitedAnUnknownTokenCreatesNobodyAndAsksNobody() {
		for (GeboLoginPolicy policy : List.of(GeboLoginPolicy.REQUIRE_INVITATION, GeboLoginPolicy.USER_SELF_REGISTERS)) {
			securityConfig.setLoginPolicy(policy);

			assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, policy + "-token-1",
					claims("sub", SUBJECT, "email", EMAIL))).isFalse();
			assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, policy + "-token-2",
					claims("sub", SUBJECT))).isFalse();
		}

		provider.verify();
		verifyNoInteractions(handler);
		verify(users, never()).createUserIfNotExists(any());
		verify(users, never()).recordOauth2Identity(any());
		assertThat(events).isEmpty();
	}

	/**
	 * A valid token of a name that belongs to somebody else here is an event under
	 * every policy: of another provider, of another configuration, or known under
	 * another permanent id.
	 */
	@Test
	void whatTheResolverRefusesIsAuditedUnderEveryPolicy() {
		EditableUser ofAnotherPerson = user(CONFIGURATION, "the-id-of-who-left");
		EditableUser ofAnotherConfiguration = user("keycloak-partners", null);
		EditableUser local = user(null, null);
		local.setAuthProvider(AuthProvider.local);
		Map<EditableUser, String> reasons = new LinkedHashMap<>();
		reasons.put(ofAnotherPerson, "permanentIdMismatch");
		reasons.put(ofAnotherConfiguration, "otherLoginConfiguration");
		reasons.put(local, "authProviderMismatch");

		for (GeboLoginPolicy policy : GeboLoginPolicy.values()) {
			for (Map.Entry<EditableUser, String> refused : reasons.entrySet()) {
				securityConfig.setLoginPolicy(policy);
				when(users.findUserByUsername(EMAIL)).thenReturn(refused.getKey());
				events.clear();

				assertThat(provisioner.provisionOnValidatedUnknownUser(configuration,
						policy + "-token-" + refused.getValue(), claims("sub", SUBJECT, "email", EMAIL))).isFalse();

				SecurityEvent event = theEvent();
				assertThat(event.getOutcome()).as("%s", policy).isEqualTo(SecurityAuditTaxonomy.Outcome.DENIED);
				assertThat(event.getResourceId()).isEqualTo(EMAIL);
				assertThat(event.getDetails()).as("%s", policy).containsEntry("reason", refused.getValue())
						.containsEntry("registeredAuthProvider", String.valueOf(refused.getKey().getAuthProvider()));
			}
		}
		verifyNoInteractions(handler);
		verify(users, never()).recordOauth2Identity(any());
	}

	/** The user details service refused it, which is what brought the token here: not a success of any sync. */
	@Test
	void aDisabledAccountIsRefusedAndNotHandedToTheHandler() {
		EditableUser disabled = user(CONFIGURATION, SUBJECT);
		disabled.setDisabled(true);
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT)).thenReturn(disabled);

		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN,
				claims("sub", SUBJECT, "email", EMAIL))).isFalse();

		verifyNoInteractions(handler);
		assertThat(theEvent().getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.DENIED);
		assertThat(theEvent().getDetails()).containsEntry("reason", "userDisabled");
	}

	/** Never throws: a handler that fails is audited, and the token stays unrecognised. */
	@Test
	void aHandlerThatFailsIsAuditedAndNothingIsThrown() {
		doThrow(new IllegalStateException("the directory is away")).when(handler).createOrSyncUser(any());

		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN,
				claims("sub", SUBJECT, "email", EMAIL))).isFalse();

		assertThat(theEvent().getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
		assertThat(theEvent().getDetails()).containsEntry("error", "the directory is away");
		verify(users, never()).recordOauth2Identity(any());
	}

	@Test
	void nothingIsDoneWithoutAConfigurationOrClaims() {
		assertThat(provisioner.provisionOnValidatedUnknownUser(null, TOKEN, claims("sub", SUBJECT))).isFalse();
		assertThat(provisioner.provisionOnValidatedUnknownUser(configuration, TOKEN, null)).isFalse();

		assertThat(events).isEmpty();
		verifyNoInteractions(users);
	}

	// --- the endpoint -----------------------------------------------------------------

	@Test
	void theUserInfoEndpointIsTheLibraryOneWithItsPlaceholdersFilled() {
		assertThat(Oauth2UserInfoClient.userInfoUri(configuration)).hasToString(USER_INFO);

		configuration.getProviderConfig().setUserInfoUri("ftp://sso.example.com/userinfo");
		assertThat(Oauth2UserInfoClient.userInfoUri(configuration)).isNull();
		configuration.getProviderConfig().setUserInfoUri(" ");
		assertThat(Oauth2UserInfoClient.userInfoUri(configuration)).isNull();
		configuration.setProviderConfig(null);
		assertThat(Oauth2UserInfoClient.userInfoUri(configuration)).isNull();
	}
}
