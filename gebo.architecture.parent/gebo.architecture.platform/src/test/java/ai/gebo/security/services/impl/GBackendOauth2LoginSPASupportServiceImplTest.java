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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import ai.gebo.crypting.services.IGeboCryptingService;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil;
import ai.gebo.security.model.SecurityHeaderUtil.XAuthType;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2DeliveryData;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.repository.Oauth2DeliveryDataRepository;
import ai.gebo.security.services.BackendOauth2LoginSPASupportException;
import ai.gebo.security.services.IGBackendOauth2LoginSPASupportService.Oauth2LoginOutcome;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.Oauth2TokenNotDeliverableException;
import ai.gebo.security.services.impl.GOauth2TokenSessionService.ProviderTokens;
import tools.jackson.databind.ObjectMapper;

/**
 * What a browser login through an OAuth2 provider leaves for the browser: the
 * provider's own token, handed out for the Gebo.ai user the login was resolved
 * to, or the reason why none is. No token is minted here for such a login.
 *
 * <p>
 * The user is the stored one: it used to be read from the provider's e-mail as the
 * provider wrote it, which is not the username of a user stored lower-cased,
 * matched by login name, or renamed at the provider.
 * </p>
 */
class GBackendOauth2LoginSPASupportServiceImplTest {

	private static final String REGISTRATION = "keycloak-company";
	private static final String SUBJECT = "0b0e5b1c-permanent-id";
	private static final String ATTEMPT = "attempt-1";
	private static final String ADDRESS = "203.0.113.7";

	private Oauth2DeliveryDataRepository deliveries;
	private IGUsersAdminService users;
	private Oauth2RuntimeConfiguration configuration;
	private GOauth2TokenSessionService tokenSessions;
	private Oauth2DeliveryData attempt;
	private GBackendOauth2LoginSPASupportServiceImpl service;

	@BeforeEach
	void setUp() throws Exception {
		// "crypted" in clear, so the test can read what the service delivers
		IGeboCryptingService crypting = mock(IGeboCryptingService.class);
		when(crypting.crypt(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
		when(crypting.decrypt(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

		attempt = new Oauth2DeliveryData();
		attempt.setId(ATTEMPT);
		attempt.setRemoteAddress(ADDRESS);
		attempt.setRegistrationId(REGISTRATION);
		attempt.setNextUri("/ui/chat");
		attempt.setExpires(new Date(System.currentTimeMillis() + 600_000L));
		deliveries = mock(Oauth2DeliveryDataRepository.class);
		when(deliveries.findById(ATTEMPT)).thenReturn(Optional.of(attempt));

		configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(REGISTRATION);
		configuration.setProvider(AuthProvider.keycloak);
		configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		IGOauth2RuntimeConfigurationDao configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		when(configurations.findByCode(REGISTRATION)).thenReturn(configuration);

		// hands out the access token of whatever login it is asked to open
		tokenSessions = mock(GOauth2TokenSessionService.class);
		when(tokenSessions.open(any(), anyString(), anyString(), any()))
				.thenAnswer(invocation -> new SecurityHeaderData(invocation.<ProviderTokens>getArgument(3).accessToken(),
						XAuthType.OAUTH2, REGISTRATION, SecurityHeaderUtil.DEFAULT_TENANT, false));

		users = mock(IGUsersAdminService.class);
		service = new GBackendOauth2LoginSPASupportServiceImpl(crypting, deliveries, tokenSessions, configurations,
				users);
	}

	private static DefaultOidcUser login(Instant expiresAt, Object... namesAndValues) {
		Map<String, Object> claims = new LinkedHashMap<>();
		claims.put("sub", SUBJECT);
		// as a decoded id token carries them
		claims.put("iat", expiresAt.minusSeconds(300));
		claims.put("exp", expiresAt);
		for (int i = 0; i < namesAndValues.length; i += 2) {
			claims.put((String) namesAndValues[i], namesAndValues[i + 1]);
		}
		return new DefaultOidcUser(List.of(), new OidcIdToken("an-id-token", expiresAt.minusSeconds(300), expiresAt, claims));
	}

	/** The tokens Spring obtained from the provider for the login. */
	private static OAuth2AuthorizedClient providerTokens(String refreshToken) {
		Instant now = Instant.now();
		ClientRegistration registration = ClientRegistration.withRegistrationId(REGISTRATION).clientId("gebo-ai")
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
				.authorizationUri("https://sso.example.com/auth").tokenUri("https://sso.example.com/token").build();
		return new OAuth2AuthorizedClient(registration, SUBJECT,
				new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "an-access-token", now,
						now.plusSeconds(300)),
				refreshToken != null ? new OAuth2RefreshToken(refreshToken, now) : null);
	}

	private static EditableUser user(String username, String registrationId, String subject) {
		EditableUser user = new EditableUser();
		user.setUsername(username);
		user.setAuthProvider(AuthProvider.keycloak);
		user.setOauth2RegistrationId(registrationId);
		user.setOauth2Subject(subject);
		return user;
	}

	/** The user the provider's token was asked for. */
	private String userTheTokenWasAskedFor() throws Exception {
		ArgumentCaptor<String> username = ArgumentCaptor.forClass(String.class);
		verify(tokenSessions).open(eq(configuration), username.capture(), eq(SUBJECT), any());
		return username.getValue();
	}

	/** The browser is left the provider's token, with the headers a request presents it with. */
	@Test
	void theBrowserIsLeftTheProvidersTokenNotOneMintedHere() throws Exception {
		when(users.findUserByUsername("anna.bianchi@example.com"))
				.thenReturn(user("anna.bianchi@example.com", REGISTRATION, SUBJECT));

		Oauth2LoginOutcome outcome = service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "anna.bianchi@example.com"),
				providerTokens("a-refresh-token"));

		assertThat(outcome.nextUri()).isEqualTo("/ui/chat");
		assertThat(outcome.isRefused()).isFalse();
		ArgumentCaptor<ProviderTokens> tokens = ArgumentCaptor.forClass(ProviderTokens.class);
		verify(tokenSessions).open(eq(configuration), eq("anna.bianchi@example.com"), eq(SUBJECT), tokens.capture());
		assertThat(tokens.getValue().accessToken()).isEqualTo("an-access-token");
		assertThat(tokens.getValue().idToken()).isEqualTo("an-id-token");
		assertThat(tokens.getValue().refreshToken()).isEqualTo("a-refresh-token");

		ArgumentCaptor<Oauth2DeliveryData> saved = ArgumentCaptor.forClass(Oauth2DeliveryData.class);
		verify(deliveries).save(saved.capture());
		var delivered = new ObjectMapper().readTree(saved.getValue().getData());
		assertThat(delivered.get("token").asString()).isEqualTo("an-access-token");
		assertThat(delivered.get("authType").asString()).isEqualTo("OAUTH2");
		assertThat(delivered.get("authProviderId").asString()).isEqualTo(REGISTRATION);

		OperationStatus<SecurityHeaderData> collected = service.getAuthorizationData(ATTEMPT, ADDRESS);
		assertThat(collected.getResult().getToken()).isEqualTo("an-access-token");
		assertThat(collected.getResult().getAuthType()).isEqualTo(XAuthType.OAUTH2);
	}

	/** Only the ID token is known when the tokens of the login cannot be read: it is still a login. */
	@Test
	void aLoginWhoseOtherTokensAreNotKnownOffersItsIdTokenOnly() throws Exception {
		when(users.findUserByUsername("anna.bianchi@example.com"))
				.thenReturn(user("anna.bianchi@example.com", REGISTRATION, SUBJECT));

		service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "anna.bianchi@example.com"), null);

		ArgumentCaptor<ProviderTokens> tokens = ArgumentCaptor.forClass(ProviderTokens.class);
		verify(tokenSessions).open(eq(configuration), anyString(), anyString(), tokens.capture());
		assertThat(tokens.getValue().accessToken()).isNull();
		assertThat(tokens.getValue().refreshToken()).isNull();
		assertThat(tokens.getValue().idToken()).isEqualTo("an-id-token");
	}

	/**
	 * The provider accepted the person and the API would accept none of its tokens
	 * for them: nothing is handed out, and the browser is told why.
	 */
	@Test
	void aLoginWithNoTokenTheApiAcceptsIsRefusedAndTheBrowserIsToldWhy() throws Exception {
		when(users.findUserByUsername("anna.bianchi@example.com"))
				.thenReturn(user("anna.bianchi@example.com", REGISTRATION, SUBJECT));
		doThrow(new Oauth2TokenNotDeliverableException("no token this installation can verify")).when(tokenSessions)
				.open(any(), anyString(), anyString(), any());

		Oauth2LoginOutcome outcome = service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "anna.bianchi@example.com"), providerTokens(null));

		assertThat(outcome.isRefused()).isTrue();
		assertThat(outcome.refusal()).contains("no token this installation can verify");
		assertThat(outcome.nextUri()).isEqualTo("/ui/chat");
		assertThat(attempt.getData()).isNull();

		OperationStatus<SecurityHeaderData> collected = service.getAuthorizationData(ATTEMPT, ADDRESS);
		assertThat(collected.getResult()).isNull();
		assertThat(collected.getMessages()).anySatisfy(
				message -> assertThat(message.getDetail()).contains("no token this installation can verify"));
	}

	/**
	 * A provider that writes its e-mails in mixed case: the user is stored
	 * lower-cased, and the token is asked for the stored user. Asked as the provider
	 * wrote it, it was the token of nobody.
	 */
	@Test
	void theTokenIsAskedForTheStoredUsernameOfAProviderEmailInMixedCase() throws Exception {
		when(users.findUserByUsername("anna.bianchi@example.com"))
				.thenReturn(user("anna.bianchi@example.com", REGISTRATION, SUBJECT));

		service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "Anna.Bianchi@Example.COM"), providerTokens(null));

		assertThat(userTheTokenWasAskedFor()).isEqualTo("anna.bianchi@example.com");
		verify(users, never()).findUserByUsername("Anna.Bianchi@Example.COM");
	}

	/** Renamed at the provider: the token is still asked for the Gebo.ai user. */
	@Test
	void theTokenIsAskedForTheUserThatCarriesThePermanentIdWhateverTheEmailSaysNow() throws Exception {
		when(users.findUserByOauth2Subject(REGISTRATION, SUBJECT))
				.thenReturn(user("anna.bianchi@example.com", REGISTRATION, SUBJECT));

		service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "anna.rossi@example.com"), providerTokens(null));

		assertThat(userTheTokenWasAskedFor()).isEqualTo("anna.bianchi@example.com");
	}

	@Test
	void byLoginNameTheTokenIsAskedForTheLoginNameNotTheEmail() throws Exception {
		configuration.setUserMatching(Oauth2UserMatching.LOGIN_NAME);
		when(users.findUserByUsername("abianchi")).thenReturn(user("abianchi", REGISTRATION, null));

		service.oauth2LoginSuccess(ATTEMPT, ADDRESS, login(Instant.now().plusSeconds(600), "email",
				"anna.bianchi@example.com", "preferred_username", "ABianchi"), providerTokens(null));

		assertThat(userTheTokenWasAskedFor()).isEqualTo("abianchi");
	}

	/** A login that is no user of the configuration its attempt was registered for gets no token. */
	@Test
	void aLoginThatIsNoUserOfItsConfigurationGetsNoToken() throws Exception {
		// nobody of that name
		assertThatThrownBy(() -> service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "nobody@example.com"), providerTokens(null)))
				.isInstanceOf(BackendOauth2LoginSPASupportException.class).hasMessageContaining("unknownIdentity");
		// a user of that name of another configuration
		when(users.findUserByUsername("anna.bianchi@example.com"))
				.thenReturn(user("anna.bianchi@example.com", "keycloak-partners", null));
		assertThatThrownBy(() -> service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "anna.bianchi@example.com"), providerTokens(null)))
				.isInstanceOf(BackendOauth2LoginSPASupportException.class)
				.hasMessageContaining("otherLoginConfiguration");

		verify(deliveries, never()).save(any());
		verify(tokenSessions, never()).open(any(), anyString(), anyString(), any());
	}
}
