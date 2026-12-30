/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.crypting.services.IGeboCryptingService;
import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil;
import ai.gebo.security.model.SecurityHeaderUtil.XAuthType;
import ai.gebo.security.model.oauth2.GOauth2TokenSession;
import ai.gebo.security.model.oauth2.GOauth2TokenSession.DeliveredToken;
import ai.gebo.security.model.oauth2.GOauth2TokenSession.HandedOutToken;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2TokenSessionRepository;
import ai.gebo.security.services.IGExternalTokenSessionDirectory;
import ai.gebo.security.services.IGHttpRequestAuthenticationManagerResolver;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGOauth2TokenRefresher;
import ai.gebo.security.services.IGOauth2TokenRefresher.RefreshedTokens;
import ai.gebo.security.services.IGOauth2TokenRevoker;
import ai.gebo.security.services.Oauth2TokenNotDeliverableException;
import ai.gebo.security.services.impl.authmanagers.SessionTracking;
import jakarta.annotation.PostConstruct;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * The single sign-on sessions: which of the provider's tokens a login hands to
 * the browser, and how that token is renewed.
 *
 * <p>
 * <b>At login</b> ({@link #open}) the browser is given the provider's own token,
 * not one minted here. The access token is given when the API accepts it for the
 * user who logged in, exactly as it would on a request; the ID token otherwise,
 * under the same test; and when neither passes the login is refused. The test is
 * the API's own authentication, so a token is handed out only if the very next
 * request made with it will be accepted.
 * </p>
 *
 * <p>
 * <b>On renewal</b> ({@link #renew}) the provider is asked for a new token with
 * the session's refresh token, when the one presented is close to its end. So the
 * session lasts as long as the provider lets it: a person disabled at the
 * provider, or whose provider session was ended, gets no new token. The renewed
 * token is left to expire; revoking the session refuses both.
 * </p>
 *
 * <p>
 * <b>For an identity assertion grant</b> ({@link #idTokenOfPresentedToken},
 * {@link #idTokenOfOwner}) the session gives the provider's ID token of its login:
 * the one the browser presents, or the one kept beside the access token it
 * presents. One past its end is asked again of the provider with the refresh
 * token, as a renewal does.
 * </p>
 *
 * <p>
 * <b>For every request</b> ({@link #sessionIdOfToken}) the sessions store asks
 * which session a presented token belongs to, so all the tokens of one login are
 * one session.
 * </p>
 */
@Service
public class GOauth2TokenSessionService implements IGExternalTokenSessionDirectory {
	private static final Logger LOGGER = LoggerFactory.getLogger(GOauth2TokenSessionService.class);
	/** Sessions are dropped this long after their last token expired. */
	private static final long KEEP_EXPIRED_MILLIS = 24L * 3600_000L;
	/** Sessions of tokens without a known expiration are dropped this long after their login. */
	private static final long KEEP_UNDATED_MILLIS = 7L * 24L * 3600_000L;
	/**
	 * A token found in no session is looked up again after this long. A token handed
	 * out here is recorded before it leaves, so "in no session" does not change; the
	 * second look covers a read that came before the record was visible to it.
	 */
	private static final long UNKNOWN_RECHECK_MILLIS = 60_000L;
	private static final int MAX_REMEMBERED_TOKENS = 20_000;
	/** An ID token this close to its end is not given for a grant: the provider would refuse it on arrival. */
	private static final long ID_TOKEN_MARGIN_MILLIS = 30_000L;
	/** How many open sessions of an owner are tried for an ID token, the latest login first. */
	private static final int MAX_OWNER_SESSIONS = 5;
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	/** What is remembered of a token: its session (null: none), and when that was read. */
	private record Remembered(String sessionId, long readAt) {
	}

	/** What the API's authentication told about a token it accepted. */
	private record Accepted(Instant issuedAt, Instant expiresAt) {
	}

	/** The tokens a login or a refresh obtained from the provider. */
	public record ProviderTokens(String accessToken, Instant accessTokenIssuedAt, Instant accessTokenExpiresAt,
			String idToken, Instant idTokenIssuedAt, Instant idTokenExpiresAt, String refreshToken) {
		@Override
		public String toString() {
			// never the values: this ends up in logs
			return "ProviderTokens[accessToken=" + (accessToken != null) + ", idToken=" + (idToken != null)
					+ ", refreshToken=" + (refreshToken != null) + "]";
		}
	}

	/**
	 * The ID token a session holds for an identity assertion grant.
	 *
	 * @param sessionId      the single sign-on session
	 * @param registrationId the login configuration of the session
	 * @param username       the Gebo.ai user of the session
	 * @param idToken        the provider's ID token, null when the session holds none
	 *                       that is still valid and the provider gave no new one
	 * @param expiresAt      when the ID token expires, null when it does not say
	 */
	public record SessionIdToken(String sessionId, String registrationId, String username, String idToken,
			Instant expiresAt) {
		@Override
		public String toString() {
			// never the value: this ends up in logs
			return "SessionIdToken[sessionId=" + sessionId + ", registrationId=" + registrationId + ", username="
					+ username + ", idToken=" + (idToken != null) + ", expiresAt=" + expiresAt + "]";
		}
	}

	private final Oauth2TokenSessionRepository repository;
	private final ObjectProvider<MongoTemplate> mongoTemplate;
	private final IGeboCryptingService cryptingService;
	private final IGOauth2TokenRefresher refresher;
	private final IGOauth2TokenRevoker revoker;
	// Asked for when a token is tested, not when this is built: the resolver is a
	// bean of the security configuration, which is itself built on the login
	// services that use this one.
	private final ObjectProvider<IGHttpRequestAuthenticationManagerResolver> resolver;
	private final IGOauth2RuntimeConfigurationDao configurations;
	private final ConcurrentHashMap<String, Remembered> sessionByTokenId = new ConcurrentHashMap<>();
	// One renewal at a time for a session, in this instance: a lock among a fixed few,
	// chosen by the session id. Two sessions may share one, and then merely wait for
	// each other.
	private final Object[] renewalLocks = new Object[64];

	public GOauth2TokenSessionService(Oauth2TokenSessionRepository repository,
			ObjectProvider<MongoTemplate> mongoTemplate, IGeboCryptingService cryptingService,
			IGOauth2TokenRefresher refresher, IGOauth2TokenRevoker revoker,
			ObjectProvider<IGHttpRequestAuthenticationManagerResolver> resolver,
			IGOauth2RuntimeConfigurationDao configurations) {
		this.repository = repository;
		this.mongoTemplate = mongoTemplate;
		this.cryptingService = cryptingService;
		this.refresher = refresher;
		this.revoker = revoker;
		this.resolver = resolver;
		this.configurations = configurations;
		for (int i = 0; i < renewalLocks.length; i++) {
			renewalLocks[i] = new Object();
		}
	}

	@PostConstruct
	void ensureIndexes() {
		try {
			MongoTemplate template = mongoTemplate != null ? mongoTemplate.getIfAvailable() : null;
			if (template != null) {
				template.indexOps(GOauth2TokenSession.class)
						.createIndex(new Index().on("tokens.tokenId", Sort.Direction.ASC));
				template.indexOps(GOauth2TokenSession.class)
						.createIndex(new Index().on("currentTokenExpiresAt", Sort.Direction.ASC));
				template.indexOps(GOauth2TokenSession.class)
						.createIndex(new Index().on("username", Sort.Direction.ASC));
			}
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot create the oauth2 token sessions indexes (the store works without them): {}",
					e.getMessage());
		}
	}

	// ------------------------------------------------------------------ directory

	@Override
	public String sessionIdOfToken(String tokenId) {
		if (tokenId == null) {
			return null;
		}
		long now = System.currentTimeMillis();
		Remembered remembered = sessionByTokenId.get(tokenId);
		if (remembered != null
				&& (remembered.sessionId() != null || now - remembered.readAt() < UNKNOWN_RECHECK_MILLIS)) {
			return remembered.sessionId();
		}
		String sessionId = repository.findFirstByTokensTokenId(tokenId).map(GOauth2TokenSession::getId).orElse(null);
		remember(tokenId, sessionId, now);
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Token {} belongs to the single sign-on session {}", tokenId, sessionId);
		}
		return sessionId;
	}

	private void remember(String tokenId, String sessionId, long now) {
		sessionByTokenId.put(tokenId, new Remembered(sessionId, now));
		if (sessionByTokenId.size() > MAX_REMEMBERED_TOKENS) {
			// what is forgotten is only read again
			sessionByTokenId.entrySet().removeIf(e -> e.getValue().sessionId() == null
					&& now - e.getValue().readAt() >= UNKNOWN_RECHECK_MILLIS);
			if (sessionByTokenId.size() > MAX_REMEMBERED_TOKENS) {
				sessionByTokenId.clear();
			}
		}
	}

	// ---------------------------------------------------------------------- login

	/**
	 * Opens the session of a login and tells which token the browser presents from
	 * now on.
	 *
	 * @param configuration the login configuration the person logged in with
	 * @param username      the Gebo.ai user the login was resolved to
	 * @param principalName the person as the provider names them
	 * @param tokens        what the provider issued for this login
	 * @return the token to present, with the headers it is presented with
	 * @throws Oauth2TokenNotDeliverableException when the API accepts neither the
	 *                                            access token nor the ID token for
	 *                                            that user: nothing is handed out
	 */
	public SecurityHeaderData open(Oauth2RuntimeConfiguration configuration, String username, String principalName,
			ProviderTokens tokens) throws Oauth2TokenNotDeliverableException {
		String registrationId = configuration != null ? configuration.getRegistrationId() : null;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Opening the single sign-on session of user {} on the oauth2 configuration {} with {}",
					username, registrationId, tokens);
		}
		if (configuration == null || tokens == null) {
			throw new Oauth2TokenNotDeliverableException(
					"The oauth2 configuration of the login is gone: no token of its provider can be verified");
		}
		DeliveredToken kind = DeliveredToken.ACCESS_TOKEN;
		String token = tokens.accessToken();
		Accepted accepted = token != null ? accept(configuration, token, username, kind) : null;
		Instant issuedAt = tokens.accessTokenIssuedAt();
		Instant expiresAt = tokens.accessTokenExpiresAt();
		if (accepted == null) {
			kind = DeliveredToken.ID_TOKEN;
			token = tokens.idToken();
			accepted = token != null ? accept(configuration, token, username, kind) : null;
			issuedAt = tokens.idTokenIssuedAt();
			expiresAt = tokens.idTokenExpiresAt();
		}
		if (accepted == null) {
			LOGGER.warn("Login of user {} on the oauth2 configuration {} refused: the API accepts neither the "
					+ "access token nor the ID token of the provider for that user", username, registrationId);
			throw new Oauth2TokenNotDeliverableException("The identity provider issued no token this installation "
					+ "can verify for the user: the login configuration " + registrationId
					+ " has to be checked by an administrator (issuer, keys, accepted audiences, user matching)");
		}
		// what the verified token says of itself wins over what came beside it
		issuedAt = accepted.issuedAt() != null ? accepted.issuedAt() : issuedAt;
		expiresAt = accepted.expiresAt() != null ? accepted.expiresAt() : expiresAt;
		Date now = new Date();
		GOauth2TokenSession session = new GOauth2TokenSession();
		session.setId(UUID.randomUUID().toString());
		session.setRegistrationId(registrationId);
		session.setPrincipalName(principalName);
		session.setUsername(username);
		session.setDeliveredToken(kind);
		session.setDateCreated(now);
		session.setRefreshToken(tokens.refreshToken() != null ? crypt(tokens.refreshToken()) : null);
		if (kind == DeliveredToken.ACCESS_TOKEN && tokens.idToken() != null) {
			keepIdToken(session, tokens.idToken(), tokens.idTokenExpiresAt());
		}
		current(session, token, issuedAt, expiresAt);
		repository.save(session);
		remember(session.getCurrentTokenId(), session.getId(), now.getTime());
		if (tokens.refreshToken() == null) {
			LOGGER.info("The provider of the oauth2 configuration {} gave no refresh token to the login of user {}: "
					+ "the session {} ends with its token, at {}", registrationId, username, session.getId(),
					expiresAt);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Single sign-on session {} opened for user {} on {}: the browser presents the {}, "
					+ "expiring at {}; refresh token: {}", session.getId(), username, registrationId, kind,
					expiresAt, tokens.refreshToken() != null);
		}
		return new SecurityHeaderData(token, XAuthType.OAUTH2, registrationId, SecurityHeaderUtil.DEFAULT_TENANT,
				false);
	}

	/**
	 * Whether the API accepts the token for the user, asked of the API's own
	 * authentication.
	 *
	 * @return what the accepted token says of itself, or null when it is not
	 *         accepted
	 */
	private Accepted accept(Oauth2RuntimeConfiguration configuration, String token, String username,
			DeliveredToken kind) {
		try {
			Authentication authentication = resolver.getObject().authenticateOauth2Token(configuration, token);
			if (authentication == null || !authentication.isAuthenticated()) {
				LOGGER.debug("The {} of the oauth2 configuration {} is not accepted by the API",
						kind, configuration.getRegistrationId());
				return null;
			}
			if (username == null || !username.equalsIgnoreCase(authentication.getName())) {
				LOGGER.debug("The {} of the oauth2 configuration {} is accepted by the API, but for user {} and "
						+ "not for user {} who logged in: not handed out", kind, configuration.getRegistrationId(),
						authentication.getName(), username);
				return null;
			}
			LOGGER.debug("The {} of the oauth2 configuration {} is accepted by the API for user {}", kind,
					configuration.getRegistrationId(), username);
			return new Accepted(SessionTracking.issuedAtOf(authentication), SessionTracking.expiryOf(authentication));
		} catch (RuntimeException e) {
			// refused as a request presenting it would be: an opaque token, one meant
			// for another API, another audience, a user it does not resolve to
			LOGGER.debug("The {} of the oauth2 configuration {} is not accepted by the API: {}", kind,
					configuration.getRegistrationId(), e.getMessage());
			return null;
		}
	}

	// -------------------------------------------------------------------- renewal

	/**
	 * Renews the token of a single sign-on session that is about to expire.
	 *
	 * <p>
	 * A new token is asked of the provider only for a token handed out here that is
	 * within its renewal window. Every other request gets back the token it
	 * presented: a token of no session of this store, one with more life than that
	 * ahead, a session without a refresh token, and a session the provider refuses
	 * to renew - which then ends when its token does.
	 * </p>
	 *
	 * @param data the token presented, with the headers it was sent with
	 * @return the renewed token, or {@code data} itself when nothing is renewed
	 */
	public SecurityHeaderData renew(SecurityHeaderData data) {
		if (data == null || data.isEmpty() || data.getToken() == null) {
			return data;
		}
		String tokenId = LocalJwtTokenProvider.tokenHash(data.getToken());
		String sessionId = sessionIdOfToken(tokenId);
		if (sessionId == null) {
			LOGGER.debug("Token renewal: the token was not handed out by a single sign-on login here, "
					+ "returned as it is");
			return data;
		}
		synchronized (renewalLocks[Math.floorMod(sessionId.hashCode(), renewalLocks.length)]) {
			return renew(data, tokenId, sessionId);
		}
	}

	private SecurityHeaderData renew(SecurityHeaderData data, String tokenId, String sessionId) {
		GOauth2TokenSession session = repository.findById(sessionId).orElse(null);
		if (session == null) {
			LOGGER.debug("Token renewal: the single sign-on session {} is gone, the token is returned as it is",
					sessionId);
			return data;
		}
		if (session.getClosed() != null) {
			LOGGER.debug("Token renewal: the single sign-on session {} was ended, the token is returned as it is",
					sessionId);
			return data;
		}
		long now = System.currentTimeMillis();
		Date expiresAt = session.getCurrentTokenExpiresAt();
		if (!tokenId.equals(session.getCurrentTokenId())) {
			// renewed already, by another tab or another instance: the same answer again
			if (session.getCurrentToken() != null && (expiresAt == null || expiresAt.getTime() > now)) {
				LOGGER.debug("Token renewal: the session {} was renewed already, its current token is given",
						sessionId);
				return renewed(data, decrypt(session.getCurrentToken()));
			}
			LOGGER.debug("Token renewal: the session {} has no later valid token, returned as it is", sessionId);
			return data;
		}
		if (expiresAt == null) {
			LOGGER.debug("Token renewal: the token of session {} has no known expiration, returned as it is",
					sessionId);
			return data;
		}
		long remainingMillis = expiresAt.getTime() - now;
		long windowMillis = renewalWindowMillis(session);
		if (remainingMillis > windowMillis) {
			LOGGER.debug("Token renewal: the token of session {} expires in {} s, beyond the {} s renewal window, "
					+ "returned as it is", sessionId, remainingMillis / 1000, windowMillis / 1000);
			return data;
		}
		if (session.getRefreshToken() == null) {
			LOGGER.debug("Token renewal: the session {} has no refresh token, it ends with its token in {} s",
					sessionId, remainingMillis / 1000);
			return data;
		}
		LOGGER.debug("Token renewal: the token of session {} expires in {} s, within the {} s renewal window, "
				+ "asking the provider of {}", sessionId, remainingMillis / 1000, windowMillis / 1000,
				session.getRegistrationId());
		String token = refreshAtProvider(session, sessionId, now, remainingMillis);
		return token != null ? renewed(data, token) : data;
	}

	/**
	 * Asks the provider for new tokens with the refresh token of the session, and
	 * makes them the session's. To be called under the renewal lock of the session.
	 *
	 * @param remainingMillis what is left of the token the session presents, for the
	 *                        log
	 * @return the new token the browser presents from now on, or null when the
	 *         provider gave none the API accepts for the user: the session then
	 *         keeps the token it has
	 */
	private String refreshAtProvider(GOauth2TokenSession session, String sessionId, long now, long remainingMillis) {
		RefreshedTokens refreshed;
		try {
			refreshed = refresher.refresh(session.getRegistrationId(), decrypt(session.getRefreshToken()));
		} catch (RuntimeException e) {
			LOGGER.warn("The provider of the oauth2 configuration {} did not renew the session {} of user {}: {}. "
					+ "The session ends with its token, in {} s", session.getRegistrationId(), sessionId,
					session.getUsername(), e.getMessage(), remainingMillis / 1000);
			return null;
		}
		// a provider that rotates its refresh tokens has just spent the old one: the
		// new one is kept whatever becomes of the token that came with it
		if (refreshed.refreshToken() != null) {
			session.setRefreshToken(crypt(refreshed.refreshToken()));
		}
		if (session.getDeliveredToken() == DeliveredToken.ACCESS_TOKEN && refreshed.idToken() != null) {
			keepIdToken(session, refreshed.idToken(), null);
		}
		String token = session.getDeliveredToken() == DeliveredToken.ID_TOKEN ? refreshed.idToken()
				: refreshed.accessToken();
		Oauth2RuntimeConfiguration configuration = configurations.findByCode(session.getRegistrationId());
		Accepted accepted = token != null && configuration != null
				? accept(configuration, token, session.getUsername(), session.getDeliveredToken())
				: null;
		if (accepted == null) {
			repository.save(session);
			LOGGER.warn("The provider of the oauth2 configuration {} renewed the session {} of user {} with no {} "
					+ "the API accepts for that user: the session ends with its token, in {} s",
					session.getRegistrationId(), sessionId, session.getUsername(), session.getDeliveredToken(),
					remainingMillis / 1000);
			return null;
		}
		Instant issuedAt = accepted.issuedAt() != null ? accepted.issuedAt()
				: session.getDeliveredToken() == DeliveredToken.ACCESS_TOKEN ? refreshed.accessTokenIssuedAt()
						: Instant.ofEpochMilli(now);
		Instant newExpiry = accepted.expiresAt() != null ? accepted.expiresAt()
				: session.getDeliveredToken() == DeliveredToken.ACCESS_TOKEN ? refreshed.accessTokenExpiresAt()
						: null;
		current(session, token, issuedAt, newExpiry);
		session.setLastRenewed(new Date(now));
		repository.save(session);
		remember(session.getCurrentTokenId(), sessionId, now);
		LOGGER.debug("Token renewal: the session {} of user {} has a new {}, expiring at {}; the one it replaces "
				+ "is left to expire", sessionId, session.getUsername(), session.getDeliveredToken(), newExpiry);
		return token;
	}

	private static SecurityHeaderData renewed(SecurityHeaderData presented, String token) {
		return new SecurityHeaderData(token, presented.getAuthType(), presented.getAuthProviderId(),
				presented.getAuthTenantId(), false);
	}

	/**
	 * How long before its end a token is renewed: the window of the tokens minted
	 * here, or half the life of the token when that is shorter. A provider whose
	 * tokens live five minutes would otherwise be asked for a new one at every
	 * request to renew.
	 */
	static long renewalWindowMillis(GOauth2TokenSession session) {
		long window = LocalJwtTokenProvider.RENEWAL_WINDOW.toMillis();
		if (session.getCurrentTokenIssuedAt() != null && session.getCurrentTokenExpiresAt() != null) {
			long life = session.getCurrentTokenExpiresAt().getTime() - session.getCurrentTokenIssuedAt().getTime();
			if (life > 0) {
				window = Math.min(window, life / 2);
			}
		}
		return window;
	}

	/** Makes the token the current one of the session, and forgets the expired ones. */
	private void current(GOauth2TokenSession session, String token, Instant issuedAt, Instant expiresAt) {
		String tokenId = LocalJwtTokenProvider.tokenHash(token);
		Date now = new Date();
		Date expiry = expiresAt != null ? Date.from(expiresAt) : null;
		List<HandedOutToken> tokens = new ArrayList<>();
		if (session.getTokens() != null) {
			for (HandedOutToken handedOut : session.getTokens()) {
				boolean expired = handedOut.getExpiresAt() != null && handedOut.getExpiresAt().before(now);
				if (!expired && !tokenId.equals(handedOut.getTokenId())) {
					tokens.add(handedOut);
				}
			}
		}
		tokens.add(new HandedOutToken(tokenId, expiry));
		session.setTokens(tokens);
		session.setCurrentTokenId(tokenId);
		session.setCurrentTokenIssuedAt(issuedAt != null ? Date.from(issuedAt) : now);
		session.setCurrentTokenExpiresAt(expiry);
		session.setCurrentToken(crypt(token));
	}

	private String crypt(String value) {
		try {
			return cryptingService.crypt(value);
		} catch (GeboCryptSecretException e) {
			throw new IllegalStateException("Cannot encrypt a token of a single sign-on session", e);
		}
	}

	private String decrypt(String value) {
		try {
			return cryptingService.decrypt(value);
		} catch (GeboCryptSecretException e) {
			throw new IllegalStateException("Cannot decrypt a token of a single sign-on session", e);
		}
	}

	// ------------------------------------------------------------------- ID token

	/**
	 * The ID token of the session a presented token belongs to.
	 *
	 * @param token    the provider's token a request presented
	 * @param newOne   true to ask the provider for a new ID token even when the
	 *                 session holds one that looks valid: the provider refused it
	 * @return null when the token belongs to no single sign-on session of this
	 *         store that is still open; otherwise the session, with its ID token
	 *         when it has one to give
	 */
	public SessionIdToken idTokenOfPresentedToken(String token, boolean newOne) {
		if (token == null) {
			return null;
		}
		String sessionId = sessionIdOfToken(LocalJwtTokenProvider.tokenHash(token));
		return sessionId != null ? idTokenOfSession(sessionId, newOne) : null;
	}

	/**
	 * The ID token of an open single sign-on session of a user on a login
	 * configuration, the latest login first: for what runs in the name of a person
	 * who is not presenting a token at that moment.
	 *
	 * @return null when the user has no open session on that configuration;
	 *         otherwise the first session that gives an ID token, or the latest
	 *         one, without, when none does
	 */
	public SessionIdToken idTokenOfOwner(String username, String registrationId, boolean newOne) {
		if (username == null || registrationId == null) {
			return null;
		}
		List<GOauth2TokenSession> sessions = repository
				.findByUsernameAndRegistrationIdAndClosedIsNullOrderByDateCreatedDesc(username, registrationId);
		SessionIdToken without = null;
		int tried = 0;
		for (GOauth2TokenSession session : sessions) {
			if (tried++ >= MAX_OWNER_SESSIONS) {
				break;
			}
			SessionIdToken found = idTokenOfSession(session.getId(), newOne);
			if (found != null && found.idToken() != null) {
				return found;
			}
			if (without == null) {
				without = found;
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("No ID token for user {} on the oauth2 configuration {}: {} open session(s), {} tried",
					username, registrationId, sessions.size(), Math.min(tried, sessions.size()));
		}
		return without;
	}

	private SessionIdToken idTokenOfSession(String sessionId, boolean newOne) {
		// under the lock of the renewals: asking the provider again spends the refresh
		// token of a provider that rotates them
		synchronized (renewalLocks[Math.floorMod(sessionId.hashCode(), renewalLocks.length)]) {
			GOauth2TokenSession session = repository.findById(sessionId).orElse(null);
			if (session == null || session.getClosed() != null) {
				LOGGER.debug("ID token: the single sign-on session {} is gone or was ended", sessionId);
				return null;
			}
			long now = System.currentTimeMillis();
			String held = heldIdToken(session, now);
			if (held != null && !newOne) {
				return idTokenOf(session, held);
			}
			if (session.getRefreshToken() == null) {
				LOGGER.debug("ID token: the session {} of user {} holds none that is valid, and no refresh token to "
						+ "ask a new one with", sessionId, session.getUsername());
				return idTokenOf(session, null);
			}
			LOGGER.debug("ID token: the session {} of user {} holds none that is valid{}, asking the provider of {}",
					sessionId, session.getUsername(), newOne ? " for the provider" : "", session.getRegistrationId());
			Date expiresAt = session.getCurrentTokenExpiresAt();
			refreshAtProvider(session, sessionId, now, expiresAt != null ? expiresAt.getTime() - now : 0L);
			String obtained = heldIdToken(session, System.currentTimeMillis());
			// asked for a new one: the one held before is not an answer
			return idTokenOf(session, obtained != null && !obtained.equals(held) ? obtained : null);
		}
	}

	/** The ID token the session holds, when it is not at its end. */
	private String heldIdToken(GOauth2TokenSession session, long now) {
		boolean presented = session.getDeliveredToken() == DeliveredToken.ID_TOKEN;
		String crypted = presented ? session.getCurrentToken() : session.getIdToken();
		Date expiresAt = presented ? session.getCurrentTokenExpiresAt() : session.getIdTokenExpiresAt();
		if (crypted == null || (expiresAt != null && expiresAt.getTime() - ID_TOKEN_MARGIN_MILLIS <= now)) {
			return null;
		}
		return decrypt(crypted);
	}

	private static SessionIdToken idTokenOf(GOauth2TokenSession session, String idToken) {
		Date expiresAt = session.getDeliveredToken() == DeliveredToken.ID_TOKEN ? session.getCurrentTokenExpiresAt()
				: session.getIdTokenExpiresAt();
		return new SessionIdToken(session.getId(), session.getRegistrationId(), session.getUsername(), idToken,
				idToken != null && expiresAt != null ? expiresAt.toInstant() : null);
	}

	/** Keeps the ID token of the login beside the access token the browser presents. */
	private void keepIdToken(GOauth2TokenSession session, String idToken, Instant expiresAt) {
		Instant expiry = expiresAt != null ? expiresAt : expiryClaimOf(idToken);
		session.setIdToken(crypt(idToken));
		session.setIdTokenExpiresAt(expiry != null ? Date.from(expiry) : null);
	}

	/**
	 * What a token of the provider says of its own end. Read without verifying it:
	 * the token came from the provider's token endpoint, and the date only decides
	 * when a new one is asked.
	 */
	static Instant expiryClaimOf(String jwt) {
		if (jwt == null) {
			return null;
		}
		try {
			String[] parts = jwt.split("\\.");
			if (parts.length != 3) {
				return null;
			}
			JsonNode payload = OBJECT_MAPPER
					.readTree(new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8));
			JsonNode exp = payload != null ? payload.get("exp") : null;
			return exp != null && exp.isNumber() ? Instant.ofEpochSecond(exp.asLong()) : null;
		} catch (RuntimeException e) {
			return null;
		}
	}

	// ---------------------------------------------------------------------- end

	/**
	 * The session was ended here, by a logout or a revocation. Its refresh token is
	 * revoked at the provider, where the provider has an endpoint for that, and
	 * forgotten here with the token the session held: nothing is left that could
	 * obtain a token again. The list of the tokens it handed out stays until they
	 * expire, since it is what tells each of them belongs to a revoked session.
	 *
	 * <p>
	 * The provider not answering, or refusing, does not keep the session alive here:
	 * the refresh token is forgotten all the same, and is then good at the provider,
	 * for whoever holds a copy, until it expires or is revoked there.
	 * </p>
	 */
	@Override
	public void sessionEnded(String sessionId) {
		if (sessionId == null) {
			return;
		}
		// under the lock of the renewals: a renewal in flight ends first, and what it
		// obtained is what gets revoked
		synchronized (renewalLocks[Math.floorMod(sessionId.hashCode(), renewalLocks.length)]) {
			GOauth2TokenSession session = repository.findById(sessionId).orElse(null);
			if (session == null) {
				LOGGER.debug("Session {} ended: not the session of a single sign-on login, nothing to give up",
						sessionId);
				return;
			}
			if (session.getClosed() != null) {
				LOGGER.debug("Single sign-on session {} ended: given up already", sessionId);
				return;
			}
			IGOauth2TokenRevoker.Outcome outcome = null;
			if (session.getRefreshToken() != null) {
				try {
					outcome = revoker.revokeRefreshToken(session.getRegistrationId(),
							decrypt(session.getRefreshToken()));
				} catch (RuntimeException e) {
					LOGGER.warn("The refresh token of the single sign-on session {} of user {} could not be "
							+ "revoked at the provider: {}", sessionId, session.getUsername(), e.getMessage());
					outcome = IGOauth2TokenRevoker.Outcome.FAILED;
				}
			}
			session.setRefreshToken(null);
			session.setCurrentToken(null);
			session.setIdToken(null);
			session.setIdTokenExpiresAt(null);
			session.setClosed(new Date());
			repository.save(session);
			LOGGER.debug("Single sign-on session {} of user {} ended: its tokens are forgotten here; refresh "
					+ "token at the provider of {}: {}", sessionId, session.getUsername(),
					session.getRegistrationId(), outcome != null ? outcome : "none was held");
		}
	}

	// ---------------------------------------------------------------------- purge

	/** Drops the sessions nobody can present a token of any more. */
	@Scheduled(fixedDelay = 3600_000L, initialDelay = 360_000L)
	public void purgeExpired() {
		try {
			long now = System.currentTimeMillis();
			long removed = repository.deleteByCurrentTokenExpiresAtBefore(new Date(now - KEEP_EXPIRED_MILLIS))
					+ repository.deleteByCurrentTokenExpiresAtIsNullAndDateCreatedBefore(
							new Date(now - KEEP_UNDATED_MILLIS));
			if (removed > 0) {
				LOGGER.info("Purged {} expired single sign-on session(s)", removed);
			}
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot purge the expired single sign-on sessions: {}", e.getMessage());
		}
	}
}
