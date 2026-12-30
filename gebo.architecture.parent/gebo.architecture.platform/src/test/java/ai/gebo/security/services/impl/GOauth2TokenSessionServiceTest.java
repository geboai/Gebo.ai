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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import ai.gebo.crypting.services.IGeboCryptingService;
import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil;
import ai.gebo.security.model.SecurityHeaderUtil.XAuthType;
import ai.gebo.security.model.oauth2.GOauth2TokenSession;
import ai.gebo.security.model.oauth2.GOauth2TokenSession.DeliveredToken;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2TokenSessionRepository;
import ai.gebo.security.services.IGHttpRequestAuthenticationManagerResolver;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGOauth2TokenRefresher;
import ai.gebo.security.services.IGOauth2TokenRefresher.RefreshedTokens;
import ai.gebo.security.services.IGOauth2TokenRevoker;
import ai.gebo.security.services.Oauth2TokenNotDeliverableException;
import ai.gebo.security.services.impl.GOauth2TokenSessionService.ProviderTokens;
import ai.gebo.security.services.impl.GOauth2TokenSessionService.SessionIdToken;

/**
 * Which of the provider's tokens a single sign-on login hands to the browser, and
 * how the session of that login is renewed by the provider. The API's own
 * authentication is played by a table of the tokens it accepts and for whom.
 */
class GOauth2TokenSessionServiceTest {

	private static final String REGISTRATION = "keycloak-company";
	private static final String USER = "anna.bianchi@example.com";

	/** token -> the user the API accepts it for, with the life the token says it has. */
	private record AcceptedFor(String username, Instant issuedAt, Instant expiresAt) {
	}

	private final Map<String, GOauth2TokenSession> stored = new LinkedHashMap<>();
	private final Map<String, AcceptedFor> acceptedByTheApi = new LinkedHashMap<>();
	private Oauth2TokenSessionRepository repository;
	private IGOauth2TokenRefresher refresher;
	private IGOauth2TokenRevoker revoker;
	private Oauth2RuntimeConfiguration configuration;
	private GOauth2TokenSessionService service;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() throws Exception {
		repository = mock(Oauth2TokenSessionRepository.class);
		when(repository.save(any(GOauth2TokenSession.class))).thenAnswer(invocation -> {
			GOauth2TokenSession session = invocation.getArgument(0);
			stored.put(session.getId(), session);
			return session;
		});
		when(repository.findById(anyString()))
				.thenAnswer(invocation -> Optional.ofNullable(stored.get(invocation.<String>getArgument(0))));
		when(repository.findFirstByTokensTokenId(anyString())).thenAnswer(invocation -> stored.values().stream()
				.filter(session -> session.getTokens().stream()
						.anyMatch(token -> token.getTokenId().equals(invocation.<String>getArgument(0))))
				.findFirst());

		when(repository.findByUsernameAndRegistrationIdAndClosedIsNullOrderByDateCreatedDesc(anyString(), anyString()))
				.thenAnswer(invocation -> stored.values().stream()
						.filter(session -> session.getClosed() == null
								&& invocation.<String>getArgument(0).equals(session.getUsername())
								&& invocation.<String>getArgument(1).equals(session.getRegistrationId()))
						.sorted((a, b) -> b.getDateCreated().compareTo(a.getDateCreated())).toList());
		// "crypted" recognizably, so a test can tell a stored token is not in clear
		IGeboCryptingService crypting = mock(IGeboCryptingService.class);
		when(crypting.crypt(anyString())).thenAnswer(invocation -> "crypted:" + invocation.getArgument(0));
		when(crypting.decrypt(anyString()))
				.thenAnswer(invocation -> invocation.<String>getArgument(0).substring("crypted:".length()));

		configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(REGISTRATION);
		IGOauth2RuntimeConfigurationDao configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		when(configurations.findByCode(REGISTRATION)).thenReturn(configuration);

		IGHttpRequestAuthenticationManagerResolver api = mock(IGHttpRequestAuthenticationManagerResolver.class);
		when(api.authenticateOauth2Token(eq(configuration), anyString())).thenAnswer(invocation -> {
			String token = invocation.getArgument(1);
			AcceptedFor accepted = acceptedByTheApi.get(token);
			if (accepted == null) {
				throw new BadCredentialsException("not accepted");
			}
			Jwt jwt = Jwt.withTokenValue(token).header("alg", "RS256").subject(accepted.username())
					.issuedAt(accepted.issuedAt()).expiresAt(accepted.expiresAt()).build();
			return new JwtAuthenticationToken(jwt, List.of(), accepted.username());
		});
		ObjectProvider<IGHttpRequestAuthenticationManagerResolver> apiProvider = mock(ObjectProvider.class);
		when(apiProvider.getObject()).thenReturn(api);

		refresher = mock(IGOauth2TokenRefresher.class);
		revoker = mock(IGOauth2TokenRevoker.class);
		when(revoker.revokeRefreshToken(anyString(), anyString())).thenReturn(IGOauth2TokenRevoker.Outcome.REVOKED);
		service = new GOauth2TokenSessionService(repository, null, crypting, refresher, revoker, apiProvider,
				configurations);
	}

	/** The API accepts the token for the user, and the token lives from now for the given seconds. */
	private void theApiAccepts(String token, String username, long issuedSecondsAgo, long expiresInSeconds) {
		Instant now = Instant.now();
		acceptedByTheApi.put(token,
				new AcceptedFor(username, now.minusSeconds(issuedSecondsAgo), now.plusSeconds(expiresInSeconds)));
	}

	private static ProviderTokens issued(String accessToken, String idToken, String refreshToken) {
		Instant now = Instant.now();
		return new ProviderTokens(accessToken, now, now.plusSeconds(300), idToken, now, now.plusSeconds(300),
				refreshToken);
	}

	private static SecurityHeaderData presenting(String token) {
		return new SecurityHeaderData(token, XAuthType.OAUTH2, REGISTRATION, SecurityHeaderUtil.DEFAULT_TENANT, false);
	}

	private GOauth2TokenSession theSession() {
		assertThat(stored).hasSize(1);
		return stored.values().iterator().next();
	}

	// ---------------------------------------------------------------------- login

	@Test
	void theAccessTokenIsHandedOutWhenTheApiAcceptsItForTheUser() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		theApiAccepts("id-1", USER, 0, 300);

		SecurityHeaderData header = service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));

		assertThat(header.getToken()).isEqualTo("access-1");
		assertThat(header.getAuthType()).isEqualTo(XAuthType.OAUTH2);
		assertThat(header.getAuthProviderId()).isEqualTo(REGISTRATION);
		assertThat(header.getAuthTenantId()).isEqualTo(SecurityHeaderUtil.DEFAULT_TENANT);
		GOauth2TokenSession session = theSession();
		assertThat(session.getDeliveredToken()).isEqualTo(DeliveredToken.ACCESS_TOKEN);
		assertThat(session.getUsername()).isEqualTo(USER);
		assertThat(session.getPrincipalName()).isEqualTo("sub-1");
		assertThat(session.getRegistrationId()).isEqualTo(REGISTRATION);
		// kept encrypted, and listed by hash only
		assertThat(session.getCurrentToken()).isEqualTo("crypted:access-1");
		assertThat(session.getRefreshToken()).isEqualTo("crypted:refresh-1");
		assertThat(session.getTokens()).extracting("tokenId")
				.containsExactly(LocalJwtTokenProvider.tokenHash("access-1"));
	}

	/** Google's access token is opaque, Entra's is meant for Microsoft Graph: the API verifies neither. */
	@Test
	void theIdTokenIsHandedOutWhenTheApiCannotVerifyTheAccessToken() throws Exception {
		theApiAccepts("id-1", USER, 0, 3600);

		SecurityHeaderData header = service.open(configuration, USER, "sub-1",
				issued("an-opaque-access-token", "id-1", "refresh-1"));

		assertThat(header.getToken()).isEqualTo("id-1");
		assertThat(theSession().getDeliveredToken()).isEqualTo(DeliveredToken.ID_TOKEN);
	}

	/** An access token that names somebody else to the API is not the token of this login. */
	@Test
	void anAccessTokenTheApiAcceptsForAnotherUserIsNotHandedOut() throws Exception {
		theApiAccepts("access-1", "service-account@example.com", 0, 300);
		theApiAccepts("id-1", USER, 0, 300);

		SecurityHeaderData header = service.open(configuration, USER, "sub-1", issued("access-1", "id-1", null));

		assertThat(header.getToken()).isEqualTo("id-1");
	}

	@Test
	void theLoginIsRefusedWhenTheApiAcceptsNeitherToken() {
		assertThatThrownBy(() -> service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1")))
				.isInstanceOf(Oauth2TokenNotDeliverableException.class).hasMessageContaining(REGISTRATION);

		assertThat(stored).isEmpty();
		verify(repository, never()).save(any());
	}

	/** What the verified token says of its own life wins over what the provider wrote beside it. */
	@Test
	void theSessionKeepsTheLifeTheTokenItselfDeclares() throws Exception {
		theApiAccepts("access-1", USER, 10, 120);

		service.open(configuration, USER, "sub-1", issued("access-1", null, null));

		GOauth2TokenSession session = theSession();
		long life = session.getCurrentTokenExpiresAt().getTime() - session.getCurrentTokenIssuedAt().getTime();
		assertThat(life).isEqualTo(130_000L);
		assertThat(session.getRefreshToken()).isNull();
	}

	// ------------------------------------------------------------------ directory

	@Test
	void aTokenHandedOutBelongsToTheSessionOfItsLoginAndAnyOtherToNone() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", null, "refresh-1"));

		assertThat(service.sessionIdOfToken(LocalJwtTokenProvider.tokenHash("access-1")))
				.isEqualTo(theSession().getId());
		assertThat(service.sessionIdOfToken(LocalJwtTokenProvider.tokenHash("a-token-of-an-api-client"))).isNull();
		assertThat(service.sessionIdOfToken(null)).isNull();
	}

	/** Asked for every request: the store is read once per token. */
	@Test
	void theSessionOfATokenIsRememberedKnownOrNot() throws Exception {
		String unknown = LocalJwtTokenProvider.tokenHash("a-token-of-an-api-client");

		service.sessionIdOfToken(unknown);
		service.sessionIdOfToken(unknown);
		service.sessionIdOfToken(unknown);

		verify(repository, times(1)).findFirstByTokensTokenId(unknown);
	}

	// -------------------------------------------------------------------- renewal

	@Test
	void aTokenWithLifeAheadIsNotRenewed() throws Exception {
		theApiAccepts("access-1", USER, 0, 3600);
		service.open(configuration, USER, "sub-1", issued("access-1", null, "refresh-1"));

		SecurityHeaderData renewed = service.renew(presenting("access-1"));

		assertThat(renewed.getToken()).isEqualTo("access-1");
		verify(refresher, never()).refresh(anyString(), anyString());
	}

	@Test
	void aTokenCloseToItsEndIsRenewedByTheProvider() throws Exception {
		// five minutes of life, one left: inside the half-life window
		theApiAccepts("access-1", USER, 240, 60);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		theApiAccepts("access-2", USER, 0, 300);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(new RefreshedTokens("access-2", Instant.now(),
				Instant.now().plusSeconds(300), "id-2", "refresh-2"));

		SecurityHeaderData renewed = service.renew(presenting("access-1"));

		assertThat(renewed.getToken()).isEqualTo("access-2");
		assertThat(renewed.getAuthType()).isEqualTo(XAuthType.OAUTH2);
		assertThat(renewed.getAuthProviderId()).isEqualTo(REGISTRATION);
		GOauth2TokenSession session = theSession();
		// one session, both tokens: the renewed one is left to expire
		assertThat(service.sessionIdOfToken(LocalJwtTokenProvider.tokenHash("access-1"))).isEqualTo(session.getId());
		assertThat(service.sessionIdOfToken(LocalJwtTokenProvider.tokenHash("access-2"))).isEqualTo(session.getId());
		assertThat(session.getTokens()).hasSize(2);
		assertThat(session.getCurrentTokenId()).isEqualTo(LocalJwtTokenProvider.tokenHash("access-2"));
		// the provider rotated its refresh token: the new one is the one kept
		assertThat(session.getRefreshToken()).isEqualTo("crypted:refresh-2");
		assertThat(session.getLastRenewed()).isNotNull();
	}

	@Test
	void aSessionOfTheIdTokenIsRenewedWithTheNewIdToken() throws Exception {
		theApiAccepts("id-1", USER, 3300, 300);
		service.open(configuration, USER, "sub-1", issued("an-opaque-access-token", "id-1", "refresh-1"));
		theApiAccepts("id-2", USER, 0, 3600);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(new RefreshedTokens("another-opaque-token",
				Instant.now(), Instant.now().plusSeconds(3600), "id-2", null));

		SecurityHeaderData renewed = service.renew(presenting("id-1"));

		assertThat(renewed.getToken()).isEqualTo("id-2");
		// no new refresh token came: the one of the login is kept
		assertThat(theSession().getRefreshToken()).isEqualTo("crypted:refresh-1");
	}

	/** Disabled at the provider, or their session there ended: the session here ends with its token. */
	@Test
	void aSessionTheProviderRefusesToRenewEndsWithItsToken() throws Exception {
		theApiAccepts("access-1", USER, 240, 60);
		service.open(configuration, USER, "sub-1", issued("access-1", null, "refresh-1"));
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenThrow(new IllegalStateException("invalid_grant"));

		SecurityHeaderData renewed = service.renew(presenting("access-1"));

		assertThat(renewed.getToken()).isEqualTo("access-1");
		assertThat(theSession().getTokens()).hasSize(1);
	}

	@Test
	void aSessionWithoutARefreshTokenEndsWithItsToken() throws Exception {
		theApiAccepts("id-1", USER, 3540, 60);
		service.open(configuration, USER, "sub-1", issued(null, "id-1", null));

		assertThat(service.renew(presenting("id-1")).getToken()).isEqualTo("id-1");
		verify(refresher, never()).refresh(anyString(), anyString());
	}

	/** The new token goes through the same test as the first: nothing is handed out untested. */
	@Test
	void aRenewedTokenTheApiDoesNotAcceptIsNotHandedOutButItsRefreshTokenIsKept() throws Exception {
		theApiAccepts("access-1", USER, 240, 60);
		service.open(configuration, USER, "sub-1", issued("access-1", null, "refresh-1"));
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(new RefreshedTokens("access-of-somebody-else",
				Instant.now(), Instant.now().plusSeconds(300), null, "refresh-2"));
		theApiAccepts("access-of-somebody-else", "somebody.else@example.com", 0, 300);

		assertThat(service.renew(presenting("access-1")).getToken()).isEqualTo("access-1");
		// a provider that rotates has spent refresh-1: losing refresh-2 would end the session for nothing
		assertThat(theSession().getRefreshToken()).isEqualTo("crypted:refresh-2");
		assertThat(theSession().getCurrentTokenId()).isEqualTo(LocalJwtTokenProvider.tokenHash("access-1"));
	}

	/** Two tabs share a session: the second to ask gets the token the first obtained. */
	@Test
	void aTokenAlreadyRenewedGetsTheCurrentTokenWithoutAskingTheProviderAgain() throws Exception {
		theApiAccepts("access-1", USER, 240, 60);
		service.open(configuration, USER, "sub-1", issued("access-1", null, "refresh-1"));
		theApiAccepts("access-2", USER, 0, 300);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(new RefreshedTokens("access-2", Instant.now(),
				Instant.now().plusSeconds(300), null, "refresh-2"));
		service.renew(presenting("access-1"));

		SecurityHeaderData second = service.renew(presenting("access-1"));

		assertThat(second.getToken()).isEqualTo("access-2");
		verify(refresher, times(1)).refresh(anyString(), anyString());
	}

	/** A token of an API client, of a plugin: not a session of a login here, nothing to renew. */
	@Test
	void aTokenNotHandedOutHereComesBackAsItIs() {
		SecurityHeaderData presented = presenting("a-token-of-an-api-client");

		assertThat(service.renew(presented)).isSameAs(presented);
		verify(refresher, never()).refresh(anyString(), anyString());
	}

	@Test
	void theTokensThatExpiredAreForgottenAtTheNextRenewal() throws Exception {
		theApiAccepts("access-1", USER, 240, 60);
		service.open(configuration, USER, "sub-1", issued("access-1", null, "refresh-1"));
		// as if a token handed out long ago were still listed
		theSession().getTokens()
				.add(new GOauth2TokenSession.HandedOutToken("hash-of-an-old-token", new Date(0)));
		theApiAccepts("access-2", USER, 0, 300);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(new RefreshedTokens("access-2", Instant.now(),
				Instant.now().plusSeconds(300), null, null));

		service.renew(presenting("access-1"));

		assertThat(theSession().getTokens()).extracting("tokenId").containsExactly(
				LocalJwtTokenProvider.tokenHash("access-1"), LocalJwtTokenProvider.tokenHash("access-2"));
	}

	// ------------------------------------------------------------------------ end

	@Test
	void anEndedSessionRevokesItsRefreshTokenAtTheProviderAndForgetsItsTokens() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		String sessionId = theSession().getId();

		service.sessionEnded(sessionId);

		verify(revoker).revokeRefreshToken(REGISTRATION, "refresh-1");
		GOauth2TokenSession session = theSession();
		assertThat(session.getRefreshToken()).isNull();
		assertThat(session.getCurrentToken()).isNull();
		assertThat(session.getClosed()).isNotNull();
		// its tokens are still known as its own: that is what refuses them
		assertThat(service.sessionIdOfToken(LocalJwtTokenProvider.tokenHash("access-1"))).isEqualTo(sessionId);

		// told again, it asks the provider nothing more
		service.sessionEnded(sessionId);
		verify(revoker, times(1)).revokeRefreshToken(anyString(), anyString());
	}

	@Test
	void theRefreshTokenRevokedIsTheOneTheProviderLastIssued() throws Exception {
		theApiAccepts("access-1", USER, 240, 60);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		theApiAccepts("access-2", USER, 0, 300);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(new RefreshedTokens("access-2", Instant.now(),
				Instant.now().plusSeconds(300), "id-2", "refresh-2"));
		service.renew(presenting("access-1"));

		service.sessionEnded(theSession().getId());

		verify(revoker).revokeRefreshToken(REGISTRATION, "refresh-2");
		verify(revoker, never()).revokeRefreshToken(REGISTRATION, "refresh-1");
	}

	@Test
	void anEndedSessionIsForgottenHereEvenWhenTheProviderDoesNotRevoke() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		when(revoker.revokeRefreshToken(REGISTRATION, "refresh-1")).thenReturn(IGOauth2TokenRevoker.Outcome.FAILED);

		service.sessionEnded(theSession().getId());

		assertThat(theSession().getRefreshToken()).isNull();
		assertThat(theSession().getClosed()).isNotNull();
	}

	@Test
	void anEndedSessionWithoutARefreshTokenAsksTheProviderNothing() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", null));

		service.sessionEnded(theSession().getId());

		verify(revoker, never()).revokeRefreshToken(anyString(), anyString());
		assertThat(theSession().getCurrentToken()).isNull();
		assertThat(theSession().getClosed()).isNotNull();
	}

	@Test
	void anEndedSessionIsNotRenewed() throws Exception {
		theApiAccepts("access-1", USER, 240, 60);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		service.sessionEnded(theSession().getId());

		SecurityHeaderData answer = service.renew(presenting("access-1"));

		assertThat(answer.getToken()).isEqualTo("access-1");
		verify(refresher, never()).refresh(anyString(), anyString());
	}

	@Test
	void aSessionThatIsNotOfASingleSignOnLoginGivesNothingUp() {
		service.sessionEnded("a-local-session");
		service.sessionEnded(null);

		verify(revoker, never()).revokeRefreshToken(anyString(), anyString());
		assertThat(stored).isEmpty();
	}

	// ------------------------------------------------------------------- ID token

	/** A token shaped as a JWT that says it expires in the given seconds. */
	private static String jwtExpiringIn(String name, long seconds) {
		String payload = "{\"sub\":\"" + name + "\",\"exp\":" + Instant.now().plusSeconds(seconds).getEpochSecond() + "}";
		return "eyJhbGciOiJSUzI1NiJ9." + java.util.Base64.getUrlEncoder().withoutPadding()
				.encodeToString(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8)) + ".signature";
	}

	private static ProviderTokens issuedWithIdTokenExpiringIn(String accessToken, String idToken, long seconds,
			String refreshToken) {
		Instant now = Instant.now();
		return new ProviderTokens(accessToken, now, now.plusSeconds(300), idToken, now.minusSeconds(600),
				now.plusSeconds(seconds), refreshToken);
	}

	@Test
	void theIdTokenOfTheLoginIsKeptEncryptedBesideTheAccessTokenHandedOut() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));

		assertThat(theSession().getDeliveredToken()).isEqualTo(DeliveredToken.ACCESS_TOKEN);
		assertThat(theSession().getIdToken()).isEqualTo("crypted:id-1");
		assertThat(theSession().getIdTokenExpiresAt()).isNotNull();

		SessionIdToken answer = service.idTokenOfPresentedToken("access-1", false);

		assertThat(answer.idToken()).isEqualTo("id-1");
		assertThat(answer.sessionId()).isEqualTo(theSession().getId());
		assertThat(answer.registrationId()).isEqualTo(REGISTRATION);
		assertThat(answer.username()).isEqualTo(USER);
		assertThat(answer.toString()).doesNotContain("id-1");
		verify(refresher, never()).refresh(anyString(), anyString());
	}

	@Test
	void whenTheBrowserPresentsTheIdTokenThatOneIsGivenAndNoSecondCopyIsKept() throws Exception {
		theApiAccepts("id-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("opaque-access", "id-1", "refresh-1"));

		assertThat(theSession().getDeliveredToken()).isEqualTo(DeliveredToken.ID_TOKEN);
		assertThat(theSession().getIdToken()).isNull();
		assertThat(service.idTokenOfPresentedToken("id-1", false).idToken()).isEqualTo("id-1");
		verify(refresher, never()).refresh(anyString(), anyString());
	}

	@Test
	void aTokenOfNoSessionGivesNoIdToken() {
		assertThat(service.idTokenOfPresentedToken("a-token-minted-here", false)).isNull();
		assertThat(service.idTokenOfPresentedToken(null, false)).isNull();
	}

	@Test
	void anIdTokenPastItsEndIsAskedAgainOfTheProviderAsARenewalDoes() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issuedWithIdTokenExpiringIn("access-1", "id-1", -10, "refresh-1"));
		String newIdToken = jwtExpiringIn("id-2", 300);
		theApiAccepts("access-2", USER, 0, 300);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(
				new RefreshedTokens("access-2", Instant.now(), Instant.now().plusSeconds(300), newIdToken, "refresh-2"));

		SessionIdToken answer = service.idTokenOfPresentedToken("access-1", false);

		assertThat(answer.idToken()).isEqualTo(newIdToken);
		assertThat(answer.expiresAt()).isAfter(Instant.now().plusSeconds(200));
		// the session is renewed as by the browser: new tokens kept, the old access token still of the session
		assertThat(theSession().getRefreshToken()).isEqualTo("crypted:refresh-2");
		assertThat(theSession().getCurrentToken()).isEqualTo("crypted:access-2");
		assertThat(theSession().getIdToken()).isEqualTo("crypted:" + newIdToken);
		assertThat(service.sessionIdOfToken(LocalJwtTokenProvider.tokenHash("access-1"))).isEqualTo(theSession().getId());
	}

	@Test
	void anIdTokenAtThirtySecondsFromItsEndIsNotGivenForAGrant() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issuedWithIdTokenExpiringIn("access-1", "id-1", 20, null));

		SessionIdToken answer = service.idTokenOfPresentedToken("access-1", false);

		assertThat(answer).isNotNull();
		assertThat(answer.idToken()).isNull();
		verify(refresher, never()).refresh(anyString(), anyString());
	}

	@Test
	void aProviderThatRenewsWithoutAnIdTokenGivesNone() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issuedWithIdTokenExpiringIn("access-1", "id-1", -10, "refresh-1"));
		theApiAccepts("access-2", USER, 0, 300);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(
				new RefreshedTokens("access-2", Instant.now(), Instant.now().plusSeconds(300), null, "refresh-2"));

		SessionIdToken answer = service.idTokenOfPresentedToken("access-1", false);

		assertThat(answer.sessionId()).isEqualTo(theSession().getId());
		assertThat(answer.idToken()).isNull();
		assertThat(theSession().getRefreshToken()).isEqualTo("crypted:refresh-2");
	}

	@Test
	void aNewIdTokenIsAskedWhenTheProviderRefusedTheOneHeld() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		String newIdToken = jwtExpiringIn("id-2", 300);
		theApiAccepts("access-2", USER, 0, 300);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(
				new RefreshedTokens("access-2", Instant.now(), Instant.now().plusSeconds(300), newIdToken, null));

		assertThat(service.idTokenOfPresentedToken("access-1", true).idToken()).isEqualTo(newIdToken);
	}

	@Test
	void theOneHeldIsNotGivenAgainWhenANewOneWasAskedAndTheProviderGaveNone() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenThrow(new IllegalStateException("invalid_grant"));

		assertThat(service.idTokenOfPresentedToken("access-1", true).idToken()).isNull();
		assertThat(theSession().getIdToken()).isEqualTo("crypted:id-1");
	}

	@Test
	void aRenewalByTheBrowserKeepsTheNewIdToken() throws Exception {
		theApiAccepts("access-1", USER, 240, 60);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		String newIdToken = jwtExpiringIn("id-2", 300);
		theApiAccepts("access-2", USER, 0, 300);
		when(refresher.refresh(REGISTRATION, "refresh-1")).thenReturn(
				new RefreshedTokens("access-2", Instant.now(), Instant.now().plusSeconds(300), newIdToken, null));

		service.renew(presenting("access-1"));

		assertThat(theSession().getIdToken()).isEqualTo("crypted:" + newIdToken);
		assertThat(service.idTokenOfPresentedToken("access-2", false).idToken()).isEqualTo(newIdToken);
	}

	@Test
	void theLatestOpenSessionOfAnOwnerGivesItsIdToken() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		GOauth2TokenSession first = stored.values().iterator().next();
		first.setDateCreated(new Date(System.currentTimeMillis() - 3_600_000L));
		theApiAccepts("access-2", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-2", "id-2", "refresh-2"));

		SessionIdToken answer = service.idTokenOfOwner(USER, REGISTRATION, false);

		assertThat(answer.idToken()).isEqualTo("id-2");
		assertThat(answer.sessionId()).isNotEqualTo(first.getId());
		assertThat(service.idTokenOfOwner("somebody.else@example.com", REGISTRATION, false)).isNull();
		assertThat(service.idTokenOfOwner(USER, "another-configuration", false)).isNull();
	}

	@Test
	void anEndedSessionGivesItsIdTokenUpAndIsNotTheOwnersAnyMore() throws Exception {
		theApiAccepts("access-1", USER, 0, 300);
		service.open(configuration, USER, "sub-1", issued("access-1", "id-1", "refresh-1"));
		service.sessionEnded(theSession().getId());

		assertThat(theSession().getIdToken()).isNull();
		assertThat(theSession().getIdTokenExpiresAt()).isNull();
		assertThat(service.idTokenOfPresentedToken("access-1", false)).isNull();
		assertThat(service.idTokenOfOwner(USER, REGISTRATION, false)).isNull();
	}

	@Test
	void theEndOfAnIdTokenIsReadFromTheTokenWhenTheProviderSaysItNowhereElse() {
		assertThat(GOauth2TokenSessionService.expiryClaimOf(jwtExpiringIn("id", 120)))
				.isBetween(Instant.now().plusSeconds(110), Instant.now().plusSeconds(130));
		assertThat(GOauth2TokenSessionService.expiryClaimOf("an-opaque-token")).isNull();
		assertThat(GOauth2TokenSessionService.expiryClaimOf("a.b.c")).isNull();
		assertThat(GOauth2TokenSessionService.expiryClaimOf(null)).isNull();
	}

	// --------------------------------------------------------------------- window

	@Test
	void theRenewalWindowIsHalfTheLifeOfAShortTokenAndTheUsualOneOtherwise() {
		GOauth2TokenSession fiveMinutes = new GOauth2TokenSession();
		fiveMinutes.setCurrentTokenIssuedAt(new Date(0));
		fiveMinutes.setCurrentTokenExpiresAt(new Date(300_000L));
		assertThat(GOauth2TokenSessionService.renewalWindowMillis(fiveMinutes)).isEqualTo(150_000L);

		GOauth2TokenSession oneHour = new GOauth2TokenSession();
		oneHour.setCurrentTokenIssuedAt(new Date(0));
		oneHour.setCurrentTokenExpiresAt(new Date(3_600_000L));
		assertThat(GOauth2TokenSessionService.renewalWindowMillis(oneHour))
				.isEqualTo(LocalJwtTokenProvider.RENEWAL_WINDOW.toMillis());
	}
}
