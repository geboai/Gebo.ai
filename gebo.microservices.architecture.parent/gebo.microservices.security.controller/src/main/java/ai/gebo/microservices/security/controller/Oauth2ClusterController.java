/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.microservices.security.controller;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2RuntimeConfigurationRepository;
import ai.gebo.security.services.IGIdentityAssertionGrantSource;
import ai.gebo.security.services.IGIdentityAssertionGrantSource.Grant;
import ai.gebo.security.services.IGIdentityAssertionGrantSource.GrantRequest;
import ai.gebo.security.services.IGeboSystemUserService;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;

/**
 * What the other services need to accept the tokens of an identity provider as
 * this one does.
 *
 * <p>
 * The OAuth2 configurations are saved here, and the single sign-on logins are
 * completed here: this service knows which providers are trusted, and which
 * session each token it handed out belongs to. Every other service receives the
 * same tokens and knew neither: it refused every provider token, having no
 * configuration to verify it by, and would have taken each token of a login for a
 * session of its own, which a logout does not reach.
 * </p>
 *
 * <ul>
 * <li>The configurations are given as they are stored: no client secret is among
 * them, it lives in the secret store and each service reads it from there, as
 * this one does.</li>
 * <li>The session of a token is the one of the login that handed it out, or
 * none.</li>
 * <li>The identity assertion grant of a person is asked of the identity provider
 * here, where the ID token and the refresh token of the person's session are
 * kept: they do not leave. The service that reaches another party in the person's
 * name receives the grant, which that party's authorization server takes once.</li>
 * </ul>
 *
 * <p>
 * Same base path, guard and switch as {@link SecurityDirectoryClusterController};
 * like every cluster endpoint, it is left out of the OpenAPI specs.
 * </p>
 */
@RestController
@ConditionalOnProperty(prefix = "ai.gebo.security.cluster", name = "enabled", havingValue = "true",
		matchIfMissing = true)
@RequestMapping("${ai.gebo.security.cluster.base-path:api/cluster/SecurityController}")
public class Oauth2ClusterController {
	private static final Logger LOGGER = LoggerFactory.getLogger(Oauth2ClusterController.class);
	private final Oauth2RuntimeConfigurationRepository configurations;
	private final LocalJwtTokenProvider tokenProvider;
	private final GeboClusterParticipants participants;
	private final IGIdentityAssertionGrantSource grants;
	private final IGeboSystemUserService systemUsers;

	public Oauth2ClusterController(Oauth2RuntimeConfigurationRepository configurations,
			LocalJwtTokenProvider tokenProvider, GeboClusterParticipants participants,
			IGIdentityAssertionGrantSource grants, IGeboSystemUserService systemUsers) {
		this.configurations = configurations;
		this.tokenProvider = tokenProvider;
		this.participants = participants;
		this.grants = grants;
		this.systemUsers = systemUsers;
	}

	/**
	 * The OAuth2 configurations saved here, as they are stored.
	 *
	 * @return the stored configurations, none carrying its client
	 */
	@GetMapping(value = "findStoredOauth2Configurations", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<Oauth2RuntimeConfiguration> infrastructureFindStoredOauth2Configurations(
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		List<Oauth2RuntimeConfiguration> stored = new ArrayList<>();
		for (Oauth2RuntimeConfiguration configuration : configurations.findAll()) {
			// a client is not stored with its configuration; should one ever be, it
			// does not leave from here
			Oauth2RuntimeConfiguration sent = new Oauth2RuntimeConfiguration(configuration);
			sent.setClient(null);
			stored.add(sent);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{} stored oauth2 configuration(s) given to a service of the cluster", stored.size());
		}
		return stored;
	}

	/**
	 * The session a provider token belongs to, when a single sign-on login here
	 * handed it out.
	 *
	 * @param asked the hash of the token
	 * @return the same, with the id of the session, or without when the token is a
	 *         session of its own
	 */
	@PostMapping(value = "findSessionOfExternalToken", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ExternalTokenSession infrastructureFindSessionOfExternalToken(
			@RequestBody @NotNull ExternalTokenSession asked, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		ExternalTokenSession answer = new ExternalTokenSession();
		answer.setTokenId(asked.getTokenId());
		answer.setSessionId(tokenProvider.sessionIdOfExternalToken(asked.getTokenId()));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("External token {} asked by a service of the cluster: session {}", asked.getTokenId(),
					answer.getSessionId());
		}
		return answer;
	}

	/**
	 * The identity assertion authorization grant of a person, asked of the identity
	 * provider of a login configuration with the ID token of the person's single
	 * sign-on session.
	 *
	 * <ul>
	 * <li><b>For the person whose request it is</b> (no owner named): the calling
	 * service presents the person's own token as the bearer of this call, and the
	 * grant is asked for the session of that token. Nothing in the body says who the
	 * person is.</li>
	 * <li><b>For an owner who is not connected</b> (a call a person allowed, run in
	 * the owner's name): asked by the platform's own identity only, from the latest
	 * open session of the owner on the login configuration. Any other caller that
	 * names an owner is refused.</li>
	 * </ul>
	 *
	 * @param asked the login configuration, whom the grant is for (audience, resource,
	 *              scope) and, in the second case, the owner
	 * @return the grant, or where and why none was obtained, as the identity provider
	 *         answered
	 */
	@PostMapping(value = "issueIdentityAssertionGrant", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public IdentityAssertionGrantAnswer infrastructureIssueIdentityAssertionGrant(
			@RequestBody @NotNull IdentityAssertionGrantAsked asked, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		if (isBlank(asked.getLoginRegistrationId()) || isBlank(asked.getAudience())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"the login configuration and the audience of the grant are required");
		}
		Authentication caller = SecurityContextHolder.getContext().getAuthentication();
		GrantRequest wanted = new GrantRequest(asked.getLoginRegistrationId().trim(), asked.getAudience().trim(),
				asked.getResource(), asked.getScope());
		boolean forOwner = !isBlank(asked.getOwner());
		if (forOwner && (caller == null || !caller.isAuthenticated()
				|| caller instanceof AbstractOAuth2TokenAuthenticationToken<?>
				|| !systemUsers.isSystemUser(caller.getName()))) {
			// a grant for a person who is not the caller is asked by the platform itself, with a token
			// of its own: never by a person, never with a token of an identity provider
			LOGGER.warn("An identity assertion grant for user {} was asked from '{}' by {}, who is not the platform's "
					+ "own identity: refused", asked.getOwner(), request.getRemoteAddr(),
					caller != null ? caller.getName() : "nobody");
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"a grant for a named owner is asked by the platform's own identity only");
		}
		try {
			Grant grant;
			if (forOwner) {
				grant = grants.grantForOwner(asked.getOwner().trim(), wanted);
				LOGGER.info("Identity assertion grant given to the service of the cluster at '{}' for user {}, who is "
						+ "not connected, from the open single sign-on session {}: login configuration {}, "
						+ "audience {}, resource {}", request.getRemoteAddr(), grant.username(), grant.sessionId(),
						wanted.loginRegistrationId(), wanted.audience(), wanted.resource());
			} else {
				if (!(caller instanceof AbstractOAuth2TokenAuthenticationToken<?> presented)
						|| presented.getToken() == null) {
					throw new IdentityAssertionGrantException(Step.SESSION, Reason.NOT_A_SINGLE_SIGN_ON_SESSION,
							"The request presents no token of a single sign-on login");
				}
				grant = grants.grantForPresentedToken(presented.getToken().getTokenValue(), wanted);
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Identity assertion grant given to the service of the cluster at '{}' for user {} "
							+ "(session {}), who presents the token: login configuration {}, audience {}, resource {}",
							request.getRemoteAddr(), grant.username(), grant.sessionId(),
							wanted.loginRegistrationId(), wanted.audience(), wanted.resource());
				}
			}
			return IdentityAssertionGrantAnswer.of(grant);
		} catch (IdentityAssertionGrantException e) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("No identity assertion grant for the service of the cluster at '{}' (login "
						+ "configuration {}, audience {}{}): {} {} {}", request.getRemoteAddr(),
						wanted.loginRegistrationId(), wanted.audience(), forOwner ? ", owner " + asked.getOwner() : "",
						e.getStep(), e.getReason(), e.getMessage());
			}
			return IdentityAssertionGrantAnswer.of(e);
		}
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	/** Whom a grant is asked for, and from which login configuration. */
	public static class IdentityAssertionGrantAsked {
		private String owner;
		private String loginRegistrationId;
		private String audience;
		private String resource;
		private String scope;

		public String getOwner() {
			return owner;
		}

		public void setOwner(String owner) {
			this.owner = owner;
		}

		public String getLoginRegistrationId() {
			return loginRegistrationId;
		}

		public void setLoginRegistrationId(String loginRegistrationId) {
			this.loginRegistrationId = loginRegistrationId;
		}

		public String getAudience() {
			return audience;
		}

		public void setAudience(String audience) {
			this.audience = audience;
		}

		public String getResource() {
			return resource;
		}

		public void setResource(String resource) {
			this.resource = resource;
		}

		public String getScope() {
			return scope;
		}

		public void setScope(String scope) {
			this.scope = scope;
		}
	}

	/** A grant, or where and why none was obtained. */
	public static class IdentityAssertionGrantAnswer {
		private String assertion;
		private String sessionId;
		private String username;
		/** When the grant expires, in milliseconds since the epoch; null when it does not say. */
		private Long expiresAt;
		private String failureStep;
		private String failureReason;
		private String failureCode;
		private String failureDescription;
		private String failureMessage;

		static IdentityAssertionGrantAnswer of(Grant grant) {
			IdentityAssertionGrantAnswer answer = new IdentityAssertionGrantAnswer();
			answer.assertion = grant.assertion();
			answer.sessionId = grant.sessionId();
			answer.username = grant.username();
			answer.expiresAt = grant.expiresAt() != null ? grant.expiresAt().toEpochMilli() : null;
			return answer;
		}

		static IdentityAssertionGrantAnswer of(IdentityAssertionGrantException failure) {
			IdentityAssertionGrantAnswer answer = new IdentityAssertionGrantAnswer();
			answer.failureStep = failure.getStep() != null ? failure.getStep().name() : null;
			answer.failureReason = failure.getReason() != null ? failure.getReason().name() : null;
			answer.failureCode = failure.getCode();
			answer.failureDescription = failure.getDescription();
			answer.failureMessage = failure.getMessage();
			return answer;
		}

		public String getAssertion() {
			return assertion;
		}

		public String getSessionId() {
			return sessionId;
		}

		public String getUsername() {
			return username;
		}

		public Long getExpiresAt() {
			return expiresAt;
		}

		public String getFailureStep() {
			return failureStep;
		}

		public String getFailureReason() {
			return failureReason;
		}

		public String getFailureCode() {
			return failureCode;
		}

		public String getFailureDescription() {
			return failureDescription;
		}

		public String getFailureMessage() {
			return failureMessage;
		}
	}

	/** A provider token, by its hash, and the session it belongs to. */
	public static class ExternalTokenSession {
		private String tokenId;
		private String sessionId;

		public String getTokenId() {
			return tokenId;
		}

		public void setTokenId(String tokenId) {
			this.tokenId = tokenId;
		}

		public String getSessionId() {
			return sessionId;
		}

		public void setSessionId(String sessionId) {
			this.sessionId = sessionId;
		}
	}
}
