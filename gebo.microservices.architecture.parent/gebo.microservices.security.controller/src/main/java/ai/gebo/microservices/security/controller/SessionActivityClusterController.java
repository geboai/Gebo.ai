/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.security.services.IGAuthenticatedTokenObserver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;

/**
 * Takes the sessions activity the other services saw.
 *
 * <p>
 * The sessions store is here, and so is the observer that records, per session,
 * the last activity, the address and the user agent ({@code SessionRevocationChecker}
 * is packaged only in this service). Every other service records a touch of each
 * token that authenticates a request there and forwards its latest touches in
 * batches ({@code SessionActivityForwarder} of
 * {@code gebo.microservices.security.client}). Without them, a person who works
 * only through the other services looked idle on the administrator's sessions page.
 * </p>
 *
 * <p>
 * Each touch is told to the observers registered here, as a request authenticated
 * here would be, with when it was seen: the sessions store applies its own rule to
 * it.
 * </p>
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
public class SessionActivityClusterController {

	private static final Logger LOGGER = LoggerFactory.getLogger(SessionActivityClusterController.class);

	private final List<IGAuthenticatedTokenObserver> observers;
	private final GeboClusterParticipants participants;

	public SessionActivityClusterController(ObjectProvider<IGAuthenticatedTokenObserver> observers,
			GeboClusterParticipants participants) {
		this.observers = observers.orderedStream().toList();
		this.participants = participants;
	}

	/**
	 * Tells the observers of this service of every touch of the batch.
	 *
	 * @param touches the latest touch of each session the calling service saw
	 */
	@PostMapping(value = "touchSessions", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void infrastructureTouchSessions(@RequestBody @NotNull List<SessionTouch> touches,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		for (SessionTouch touch : touches) {
			if (touch == null || touch.getTokenId() == null) {
				continue;
			}
			Map<String, Object> claims = Collections
					.unmodifiableMap(touch.getClaims() != null ? touch.getClaims() : Map.of());
			long seenAt = touch.getSeenAt() != null ? touch.getSeenAt() : System.currentTimeMillis();
			for (IGAuthenticatedTokenObserver observer : observers) {
				try {
					observer.onAuthenticatedElsewhere(touch.getTokenId(), claims, touch.getClientIp(),
							touch.getUserAgent(), seenAt);
				} catch (RuntimeException e) {
					LOGGER.warn("Token observer failed (ignored): {}", e.getMessage());
				}
			}
		}
	}

	/**
	 * A token that authenticated a request on another service, by what the sessions
	 * store records of it: never the token itself.
	 */
	public static class SessionTouch {
		/** The token's {@code jti}, or the hash standing for a provider's token. */
		private String tokenId;
		/** The claims the session is recorded by. */
		private Map<String, Object> claims;
		private String clientIp;
		private String userAgent;
		/** When the request was authenticated, in epoch milliseconds; now when missing. */
		private Long seenAt;

		public String getTokenId() {
			return tokenId;
		}

		public void setTokenId(String tokenId) {
			this.tokenId = tokenId;
		}

		public Map<String, Object> getClaims() {
			return claims;
		}

		public void setClaims(Map<String, Object> claims) {
			this.claims = claims;
		}

		public String getClientIp() {
			return clientIp;
		}

		public void setClientIp(String clientIp) {
			this.clientIp = clientIp;
		}

		public String getUserAgent() {
			return userAgent;
		}

		public void setUserAgent(String userAgent) {
			this.userAgent = userAgent;
		}

		public Long getSeenAt() {
			return seenAt;
		}

		public void setSeenAt(Long seenAt) {
			this.seenAt = seenAt;
		}
	}
}
