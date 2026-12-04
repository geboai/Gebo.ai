/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.client;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.security.services.IGAuthenticatedTokenObserver;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;

/**
 * Forwards to heimdall the activity of the sessions this service authenticates
 * requests with, so that the administrator's sessions page shows the last activity,
 * the address and the user agent of a person who works only through the other
 * services.
 *
 * <p>
 * The sessions store and the observer that records into it are on heimdall (and in
 * the monolith), which see only the requests they serve. This observer is registered
 * on every service that packages this module, and is told of every token that
 * authenticates a request there, on the LOCAL_JWT and the OAuth2 paths alike.
 * </p>
 *
 * <ul>
 * <li>On the request path it only records a touch: the token's id, the claims the
 * sessions store records a session by, the address, the user agent and the time. The
 * latest touch of each session is kept; nothing is called. The address and the user
 * agent are those of the requests the gateway forwarded ({@code GatewayRequestOrigins}):
 * a call from another service brings none and keeps those already pending.</li>
 * <li>Every interval a background thread forwards the touches recorded since, in one
 * call: each session at most once an interval. No request runs on that thread, so
 * the call goes with the service's own identity, never with a person's token, and
 * no token is ever sent: a touch carries the token's id.</li>
 * <li>When heimdall does not take them, the touches are kept for the next call, a
 * newer touch of a session winning, and the failure is logged once as a warning,
 * then at DEBUG until a call works again. A request is never slowed nor failed by
 * it.</li>
 * <li>The tokens of no session (those the services mint for each other) are not
 * recorded, as heimdall does not record them. At most {@code maxSessions} sessions
 * are kept between two calls: the touches of further sessions are dropped, and
 * counted in the log once an interval.</li>
 * </ul>
 */
public class SessionActivityForwarder implements IGAuthenticatedTokenObserver {

	private static final Logger LOGGER = LoggerFactory.getLogger(SessionActivityForwarder.class);

	/** The claims the sessions store records a session by; only these are sent. */
	static final List<String> SESSION_CLAIMS = List.of(LocalJwtTokenProvider.SESSION_ID_CLAIM,
			LocalJwtTokenProvider.API_KEY_CLAIM, LocalJwtTokenProvider.OAUTH2_TOKEN_CLAIM, "sub",
			LocalJwtTokenProvider.AUTH_TYPE_CLAIM, LocalJwtTokenProvider.AUTH_PROVIDER_CLAIM,
			LocalJwtTokenProvider.AUTH_PROVIDER_REGISTRATION_ID, "exp");

	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final IGeboCallerTokenPropagator tokenPropagator;
	private final String microserviceId;
	private final String basePath;
	private final Duration interval;
	private final int maxSessions;
	/** The latest touch of each session not forwarded yet. */
	private final ConcurrentHashMap<String, Map<String, Object>> pending = new ConcurrentHashMap<>();
	private final AtomicInteger dropped = new AtomicInteger();
	private volatile boolean failing = false;
	private ScheduledExecutorService scheduler;

	public SessionActivityForwarder(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, String microserviceId, String basePath, Duration interval,
			int maxSessions) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.tokenPropagator = tokenPropagator;
		this.microserviceId = microserviceId;
		this.basePath = trimSlashes(basePath);
		this.interval = interval;
		this.maxSessions = maxSessions;
	}

	@Override
	public void onAuthenticated(String tokenId, Map<String, Object> claims, String clientIp, String userAgent) {
		String session = RestIssuedTokenRevocationChecker.revocableIdOf(tokenId, claims);
		if (session == null) {
			return;
		}
		if (pending.size() >= maxSessions && !pending.containsKey(session)) {
			dropped.incrementAndGet();
			return;
		}
		Map<String, Object> sent = new LinkedHashMap<>();
		for (String name : SESSION_CLAIMS) {
			Object value = claims.get(name);
			if (value != null) {
				sent.put(name, claimValue(name, value));
			}
		}
		// a touch without an address or a user agent (a call from another service) keeps
		// those of the session's pending touch, as the sessions store keeps its own
		Map<String, Object> previous = pending.get(session);
		Map<String, Object> touch = new LinkedHashMap<>();
		touch.put("tokenId", tokenId);
		touch.put("claims", sent);
		touch.put("clientIp", clientIp != null || previous == null ? clientIp : previous.get("clientIp"));
		touch.put("userAgent", userAgent != null || previous == null ? userAgent : previous.get("userAgent"));
		touch.put("seenAt", System.currentTimeMillis());
		pending.put(session, touch);
	}

	/** A flag as it is, the expiration in epoch seconds as the store reads it, the rest as text. */
	private static Object claimValue(String name, Object value) {
		if (value instanceof Boolean) {
			return value;
		}
		if ("exp".equals(name)) {
			if (value instanceof Date date) {
				return date.getTime() / 1000L;
			}
			if (value instanceof Instant instant) {
				return instant.getEpochSecond();
			}
			if (value instanceof Number number) {
				return number.longValue();
			}
		}
		return value.toString();
	}

	/** Forwards the touches recorded since the last call, in one call. Never throws. */
	void forward() {
		List<Map.Entry<String, Map<String, Object>>> batch = new ArrayList<>();
		try {
			for (String session : pending.keySet()) {
				Map<String, Object> touch = pending.remove(session);
				if (touch != null) {
					batch.add(Map.entry(session, touch));
				}
			}
			if (!batch.isEmpty()) {
				List<Map<String, Object>> touches = batch.stream().map(Map.Entry::getValue).toList();
				webClient.post().uri(uri("touchSessions")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).bodyValue(touches).retrieve().toBodilessEntity()
						.block(interval);
				if (failing) {
					failing = false;
					LOGGER.info("The sessions activity reaches {} again", microserviceId);
				}
			}
		} catch (RuntimeException e) {
			for (Map.Entry<String, Map<String, Object>> entry : batch) {
				if (pending.size() < maxSessions) {
					pending.putIfAbsent(entry.getKey(), entry.getValue());
				} else if (!pending.containsKey(entry.getKey())) {
					dropped.incrementAndGet();
				}
			}
			if (!failing) {
				failing = true;
				LOGGER.warn("Cannot forward the sessions activity to {}, kept for the next try (further failures "
						+ "are logged at DEBUG): {}", microserviceId, e.getMessage());
			} else {
				LOGGER.debug("Cannot forward the sessions activity to {}: {}", microserviceId, e.getMessage());
			}
		}
		int lost = dropped.getAndSet(0);
		if (lost > 0) {
			LOGGER.warn("The activity of {} session(s) was not forwarded to {}: more than {} sessions between two "
					+ "forwards", lost, microserviceId, maxSessions);
		}
	}

	/** Starts forwarding every interval, on a thread of its own. */
	public synchronized void start() {
		if (scheduler != null) {
			return;
		}
		scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
			Thread thread = new Thread(runnable, "gebo-session-activity-forwarder");
			thread.setDaemon(true);
			return thread;
		});
		long millis = interval.toMillis();
		scheduler.scheduleWithFixedDelay(this::forward, millis, millis, TimeUnit.MILLISECONDS);
	}

	/** Stops forwarding; the touches not forwarded yet are left. */
	public synchronized void stop() {
		if (scheduler != null) {
			scheduler.shutdownNow();
			scheduler = null;
		}
	}

	private void applyCallerToken(HttpHeaders headers) {
		String token = tokenPropagator.currentToken();
		if (StringUtils.hasText(token)) {
			headers.setBearerAuth(token);
		}
	}

	private URI uri(String endpoint) {
		return UriComponentsBuilder.fromUriString(baseUrl() + "/" + basePath + "/" + endpoint).build().encode()
				.toUri();
	}

	private String baseUrl() {
		Optional<String> baseUrl = urlResolver.baseUrlForMicroserviceId(microserviceId);
		return baseUrl.orElseThrow(() -> new IllegalStateException("Cannot resolve the base url of the security "
				+ "microservice '" + microserviceId + "'"));
	}

	private static String trimSlashes(String path) {
		String trimmed = path == null ? "" : path.trim();
		while (trimmed.startsWith("/")) {
			trimmed = trimmed.substring(1);
		}
		while (trimmed.endsWith("/")) {
			trimmed = trimmed.substring(0, trimmed.length() - 1);
		}
		return trimmed;
	}
}
