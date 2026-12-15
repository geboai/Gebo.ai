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
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2RuntimeConfigurationRepository;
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

	public Oauth2ClusterController(Oauth2RuntimeConfigurationRepository configurations,
			LocalJwtTokenProvider tokenProvider, GeboClusterParticipants participants) {
		this.configurations = configurations;
		this.tokenProvider = tokenProvider;
		this.participants = participants;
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
