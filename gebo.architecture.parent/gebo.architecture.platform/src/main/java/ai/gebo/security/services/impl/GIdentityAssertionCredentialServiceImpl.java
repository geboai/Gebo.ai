/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGExternalTokenSessionDirectory;
import ai.gebo.security.services.IGIdentityAssertionCredentialService;
import ai.gebo.security.services.IGIdentityAssertionGrantSource;
import ai.gebo.security.services.IGIdentityAssertionGrantSource.Grant;
import ai.gebo.security.services.IGIdentityAssertionGrantSource.GrantRequest;
import ai.gebo.security.services.IGOauth2AuthorizationServerMetadataService;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.PersonAllowedCall;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;

/**
 * The whole flow for a target: the grant is asked where the session of the login
 * is ({@link IGIdentityAssertionGrantSource}, request 1), then redeemed at the
 * target's authorization server by the client registered there (request 2, the
 * JWT bearer grant). Request 2 goes to the token address the OAuth2 configuration
 * of that client names: the client secret is sent where its own configuration
 * says, never to an address a target announces. The access token obtained is kept in the memory of this
 * instance for the session and the connection it was asked for, until shortly
 * before its end; it is never written anywhere.
 */
@Service
public class GIdentityAssertionCredentialServiceImpl implements IGIdentityAssertionCredentialService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GIdentityAssertionCredentialServiceImpl.class);
	/** An access token this close to its end is not given: it would end on the way. */
	private static final long ACCESS_TOKEN_MARGIN_MILLIS = 30_000L;
	private static final int MAX_KEPT = 10_000;
	/**
	 * What stands for the session in the key of the token kept for the application
	 * itself: no session has an id that starts with this character, so a token of
	 * the application is never the one found for a person, nor the other way round.
	 */
	private static final String APPLICATION = "\u0000application";

	private final IGIdentityAssertionGrantSource grants;
	private final IGOauth2RuntimeConfigurationDao configurations;
	private final GOauth2TokenEndpointClient tokenEndpoint;
	private final ObjectProvider<IGExternalTokenSessionDirectory> sessionDirectory;
	private final ConcurrentHashMap<String, Credential> kept = new ConcurrentHashMap<>();
	// One exchange at a time for a session and a connection, in this instance: a lock
	// among a fixed few, chosen by the key. Two keys may share one, and then merely
	// wait for each other.
	private final Object[] locks = new Object[64];

	public GIdentityAssertionCredentialServiceImpl(IGIdentityAssertionGrantSource grants,
			IGOauth2RuntimeConfigurationDao configurations,
			GOauth2TokenEndpointClient tokenEndpoint,
			ObjectProvider<IGExternalTokenSessionDirectory> sessionDirectory) {
		this.grants = grants;
		this.configurations = configurations;
		this.tokenEndpoint = tokenEndpoint;
		this.sessionDirectory = sessionDirectory;
		for (int i = 0; i < locks.length; i++) {
			locks[i] = new Object();
		}
	}

	@Override
	public Credential forCurrentRequest(Target target, boolean fresh) throws IdentityAssertionGrantException {
		return forAuthentication(SecurityContextHolder.getContext().getAuthentication(), target, fresh);
	}

	@Override
	public Credential forAuthentication(Authentication authentication, Target target, boolean fresh)
			throws IdentityAssertionGrantException {
		if (!(authentication instanceof AbstractOAuth2TokenAuthenticationToken<?> presented)
				|| presented.getToken() == null) {
			PersonAllowedCall allowed = PersonAllowedCall.current();
			if (allowed != null && authentication != null && authentication.isAuthenticated()
					&& authentication.getCredentials() == null && authentication.getName() != null) {
				// a call a person allowed, run in the owner's name with nobody connected: no token
				// was presented at all, the identity was rebuilt from the account
				return forOwner(authentication.getName(), target);
			}
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.NOT_A_SINGLE_SIGN_ON_SESSION,
					"The request presents no token of a single sign-on login");
		}
		String token = presented.getToken().getTokenValue();
		IGExternalTokenSessionDirectory directory = sessionDirectory.getIfAvailable();
		String sessionId = directory != null ? directory.sessionIdOfToken(LocalJwtTokenProvider.tokenHash(token)) : null;
		if (sessionId == null) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.NOT_A_SINGLE_SIGN_ON_SESSION,
					"The token the request presents was not handed out by a single sign-on login here");
		}
		String key = keyOf(target, sessionId);
		synchronized (locks[Math.floorMod(key.hashCode(), locks.length)]) {
			Credential known = fresh ? null : valid(key);
			if (known != null) {
				return known;
			}
			GrantRequest request = requestOf(target);
			Credential credential = redeem(target, () -> grants.grantForPresentedToken(token, request), false);
			keep(key, credential);
			return credential;
		}
	}

	@Override
	public Credential forOwner(String username, Target target) throws IdentityAssertionGrantException {
		// the session is known only once the grant is asked: what is kept is looked
		// for under the session the grant names, after request 1
		GrantRequest request = requestOf(target);
		Credential credential = redeem(target, () -> grants.grantForOwner(username, request), true);
		keep(keyOf(target, credential.sessionId()), credential);
		PersonAllowedCall allowed = PersonAllowedCall.current();
		LOGGER.info("Access token of the authorization server {} obtained from the open single sign-on session {} of "
				+ "user {}, who is not presenting a token, on the connection {}{}", target.authorizationServer(),
				credential.sessionId(), username, target.connection(),
				allowed != null ? ": a call allowed by " + (allowed.allowedBy() != null ? allowed.allowedBy() : "a person")
						: "");
		return credential;
	}

	@Override
	public void forget(Target target, String sessionId) {
		if (target != null && sessionId != null && kept.remove(keyOf(target, sessionId)) != null) {
			LOGGER.debug("The access token kept for the session {} and the connection {} is dropped", sessionId,
					target.connection());
		}
	}

	@Override
	public Credential forApplication(Target target, boolean fresh) throws IdentityAssertionGrantException {
		if (target == null || target.clientConfigurationCode() == null || target.authorizationServer() == null) {
			throw new IdentityAssertionGrantException(Step.APPLICATION, Reason.CONFIGURATION,
					"The target names no client or no authorization server");
		}
		String key = keyOf(target, APPLICATION);
		synchronized (locks[Math.floorMod(key.hashCode(), locks.length)]) {
			Credential known = fresh ? null : valid(key);
			if (known != null) {
				return known;
			}
			Credential credential = askAsApplication(target);
			keep(key, credential);
			return credential;
		}
	}

	@Override
	public void forgetApplication(Target target) {
		if (target != null && kept.remove(keyOf(target, APPLICATION)) != null) {
			LOGGER.debug("The access token kept for the application on the connection {} is dropped",
					target.connection());
		}
	}

	/**
	 * The client-credentials grant, by the client of the target at the token address
	 * its own OAuth2 configuration names: no person, no grant of the identity
	 * provider.
	 */
	private Credential askAsApplication(Target target) throws IdentityAssertionGrantException {
		Oauth2RuntimeConfiguration client = configurations.findByCode(target.clientConfigurationCode());
		GeboOauth2SecretContent secret = client != null ? client.getClient() : null;
		if (secret == null || secret.getClientId() == null) {
			throw new IdentityAssertionGrantException(Step.APPLICATION, Reason.CONFIGURATION,
					"The OAuth2 configuration " + target.clientConfigurationCode()
							+ " of the client at the authorization server " + target.authorizationServer()
							+ " is gone, or has no client");
		}
		String tokenAddress = client.getProviderConfig() != null ? client.getProviderConfig().getTokenUri() : null;
		if (tokenAddress == null || tokenAddress.isBlank()) {
			throw new IdentityAssertionGrantException(Step.APPLICATION, Reason.CONFIGURATION,
					"The OAuth2 configuration " + target.clientConfigurationCode() + " names no token address");
		}
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("grant_type", "client_credentials");
		if (target.scope() != null && !target.scope().isBlank()) {
			form.add("scope", target.scope());
		}
		if (target.resource() != null && !target.resource().isBlank()) {
			form.add("resource", target.resource());
		}
		GOauth2TokenEndpointClient.Answer answer;
		try {
			answer = tokenEndpoint.post(tokenAddress, secret.getClientId(), secret.getSecret(),
					client.getClientAuthMethod(), form);
		} catch (IOException e) {
			throw new IdentityAssertionGrantException(Step.APPLICATION, Reason.UNREACHABLE, null, null,
					"The authorization server " + target.authorizationServer() + " did not answer: " + e.getMessage(),
					e);
		} catch (IllegalArgumentException e) {
			throw new IdentityAssertionGrantException(Step.APPLICATION, Reason.CONFIGURATION, null, null,
					e.getMessage(), e);
		}
		if (!answer.ok()) {
			LOGGER.debug("The authorization server {} gave no token to the application on the connection {}: {} {} "
					+ "({})", target.authorizationServer(), target.connection(), answer.status(), answer.error(),
					answer.errorDescription());
			throw new IdentityAssertionGrantException(Step.APPLICATION,
					answer.error() != null ? Reason.REFUSED : Reason.UNEXPECTED_ANSWER, answer.error(),
					answer.errorDescription(),
					"The authorization server " + target.authorizationServer()
							+ " gave no access token to the application: "
							+ (answer.error() != null ? answer.error() : "HTTP " + answer.status())
							+ (answer.errorDescription() != null ? " (" + answer.errorDescription() + ")" : ""),
					null);
		}
		String accessToken = answer.string("access_token");
		String type = answer.string("token_type");
		if (accessToken == null || type == null || !"bearer".equalsIgnoreCase(type)) {
			throw new IdentityAssertionGrantException(Step.APPLICATION, Reason.UNEXPECTED_ANSWER,
					"The authorization server " + target.authorizationServer() + " answered a token of type " + type
							+ ", not a bearer access token");
		}
		Instant expiresAt = expiryOf(answer, accessToken);
		LOGGER.info("Access token of the authorization server {} obtained for the application itself, with the client "
				+ "of the OAuth2 configuration {}, on the connection {}, resource {}, scope {}, expiring at {}",
				target.authorizationServer(), target.clientConfigurationCode(), target.connection(), target.resource(),
				answer.string("scope"), expiresAt);
		return new Credential(accessToken, expiresAt, answer.string("scope"), null, null, false);
	}

	private interface GrantCall {
		Grant ask() throws IdentityAssertionGrantException;
	}

	/** Request 2, with the grant of request 1: once more, with a new grant, when the server answers invalid_grant. */
	private Credential redeem(Target target, GrantCall request1, boolean ownerSession)
			throws IdentityAssertionGrantException {
		Oauth2RuntimeConfiguration client = configurations.findByCode(target.clientConfigurationCode());
		GeboOauth2SecretContent secret = client != null ? client.getClient() : null;
		if (secret == null || secret.getClientId() == null) {
			throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.CONFIGURATION,
					"The OAuth2 configuration " + target.clientConfigurationCode()
							+ " of the client at the authorization server " + target.authorizationServer()
							+ " is gone, or has no client");
		}
		String tokenAddress = client.getProviderConfig() != null ? client.getProviderConfig().getTokenUri() : null;
		if (tokenAddress == null || tokenAddress.isBlank()) {
			throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.CONFIGURATION,
					"The OAuth2 configuration " + target.clientConfigurationCode() + " names no token address");
		}
		for (int attempt = 0;; attempt++) {
			Grant grant = request1.ask();
			MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
			form.add("grant_type", IGOauth2AuthorizationServerMetadataService.JWT_BEARER_GRANT);
			form.add("assertion", grant.assertion());
			if (target.scope() != null && !target.scope().isBlank()) {
				form.add("scope", target.scope());
			}
			GOauth2TokenEndpointClient.Answer answer;
			try {
				answer = tokenEndpoint.post(tokenAddress, secret.getClientId(), secret.getSecret(),
						client.getClientAuthMethod(), form);
			} catch (IOException e) {
				throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.UNREACHABLE, null, null,
						"The authorization server " + target.authorizationServer() + " did not answer: "
								+ e.getMessage(),
						e);
			} catch (IllegalArgumentException e) {
				throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.CONFIGURATION, null, null,
						e.getMessage(), e);
			}
			if (answer.ok()) {
				return credentialOf(answer, grant, target, ownerSession);
			}
			if (attempt == 0 && "invalid_grant".equals(answer.error())) {
				LOGGER.debug("Identity assertion grant: the authorization server {} answered invalid_grant ({}) for "
						+ "user {} on the connection {}, a new grant is asked once", target.authorizationServer(),
						answer.errorDescription(), grant.username(), target.connection());
				continue;
			}
			LOGGER.debug("Identity assertion grant: the authorization server {} refused the grant of user {} "
					+ "(session {}) on the connection {}: {} {} ({})", target.authorizationServer(), grant.username(),
					grant.sessionId(), target.connection(), answer.status(), answer.error(),
					answer.errorDescription());
			throw new IdentityAssertionGrantException(Step.REDEMPTION,
					answer.error() != null ? Reason.REFUSED : Reason.UNEXPECTED_ANSWER, answer.error(),
					answer.errorDescription(),
					"The authorization server " + target.authorizationServer() + " gave no access token: "
							+ (answer.error() != null ? answer.error() : "HTTP " + answer.status())
							+ (answer.errorDescription() != null ? " (" + answer.errorDescription() + ")" : ""),
					null);
		}
	}

	private static Credential credentialOf(GOauth2TokenEndpointClient.Answer answer, Grant grant, Target target,
			boolean ownerSession) throws IdentityAssertionGrantException {
		String accessToken = answer.string("access_token");
		String type = answer.string("token_type");
		if (accessToken == null || type == null || !"bearer".equalsIgnoreCase(type)) {
			throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.UNEXPECTED_ANSWER,
					"The authorization server " + target.authorizationServer() + " answered a token of type " + type
							+ ", not a bearer access token");
		}
		Instant expiresAt = expiryOf(answer, accessToken);
		LOGGER.debug("Access token of the authorization server {} obtained for user {} (session {}) on the "
				+ "connection {}, resource {}, scope {}, expiring at {}", target.authorizationServer(),
				grant.username(), grant.sessionId(), target.connection(), target.resource(), answer.string("scope"),
				expiresAt);
		return new Credential(accessToken, expiresAt, answer.string("scope"), grant.sessionId(), grant.username(),
				ownerSession);
	}

	/** When an access token ends: what the answer says, else the claim of the token itself. */
	private static Instant expiryOf(GOauth2TokenEndpointClient.Answer answer, String accessToken) {
		Instant expiresAt = null;
		Object expiresIn = answer.body().get("expires_in");
		if (expiresIn instanceof Number seconds) {
			expiresAt = Instant.now().plusSeconds(seconds.longValue());
		} else if (expiresIn != null) {
			try {
				expiresAt = Instant.now().plusSeconds(Long.parseLong(expiresIn.toString().trim()));
			} catch (NumberFormatException e) {
				expiresAt = null;
			}
		}
		if (expiresAt == null) {
			expiresAt = GOauth2TokenSessionService.expiryClaimOf(accessToken);
		}
		return expiresAt;
	}

	private static GrantRequest requestOf(Target target) throws IdentityAssertionGrantException {
		if (target == null || target.loginRegistrationId() == null || target.authorizationServer() == null) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.CONFIGURATION,
					"The target names no login configuration or no authorization server");
		}
		return new GrantRequest(target.loginRegistrationId(), target.authorizationServer(), target.resource(),
				target.scope());
	}

	private static String keyOf(Target target, String sessionId) {
		return sessionId + '\n' + target.connection() + '\n' + target.loginRegistrationId() + '\n'
				+ target.clientConfigurationCode() + '\n' + target.authorizationServer() + '\n' + target.resource()
				+ '\n' + target.scope();
	}

	private Credential valid(String key) {
		Credential credential = kept.get(key);
		if (credential == null) {
			return null;
		}
		if (credential.expiresAt() == null
				|| credential.expiresAt().toEpochMilli() - ACCESS_TOKEN_MARGIN_MILLIS <= System.currentTimeMillis()) {
			kept.remove(key, credential);
			return null;
		}
		return credential;
	}

	/** A token whose end is not known is used for the call it was asked for, and not kept. */
	private void keep(String key, Credential credential) {
		if (credential.expiresAt() == null) {
			kept.remove(key);
			return;
		}
		if (kept.size() >= MAX_KEPT) {
			long now = System.currentTimeMillis();
			kept.entrySet().removeIf(e -> e.getValue().expiresAt() == null
					|| e.getValue().expiresAt().toEpochMilli() - ACCESS_TOKEN_MARGIN_MILLIS <= now);
			if (kept.size() >= MAX_KEPT) {
				kept.clear();
			}
		}
		kept.put(key, credential);
	}
}
