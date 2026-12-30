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
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.security.services.IGIdentityAssertionGrantSource;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;

/**
 * The identity assertion grant of a person, asked of the service that completes
 * the single sign-on logins (heimdall).
 *
 * <p>
 * The grant is issued by the identity provider for the ID token of the person's
 * single sign-on session. That session, with its ID token and its refresh token,
 * is kept on heimdall and stays there: a service that reaches another party in
 * the person's name (an MCP server) asks heimdall for the grant, and takes it
 * itself to that party's authorization server. Heimdall does not package this
 * module.
 * </p>
 *
 * <ul>
 * <li><b>For the person whose request it is</b>, the person's own token is the
 * bearer of the call: heimdall finds the session from it, and nothing else says
 * who the person is.</li>
 * <li><b>For an owner who is not connected</b> (a call a person allowed), the call
 * is made with a token of the platform's own identity and names the owner:
 * heimdall answers that to the platform only.</li>
 * <li>Nothing is kept here: the access token obtained with a grant is kept by who
 * asked, a grant is taken once.</li>
 * <li>When heimdall does not answer there is no grant, and the failure says
 * so.</li>
 * </ul>
 */
public class RestIdentityAssertionGrantSource implements IGIdentityAssertionGrantSource {
	private static final Logger LOGGER = LoggerFactory.getLogger(RestIdentityAssertionGrantSource.class);
	private static final ParameterizedTypeReference<Map<String, Object>> ANSWER = new ParameterizedTypeReference<>() {
	};
	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final Supplier<String> systemToken;
	private final String microserviceId;
	private final String basePath;

	/**
	 * @param systemToken a token of the platform's own identity, minted when asked
	 *                    ({@code IGeboSystemUserService::createToken})
	 */
	public RestIdentityAssertionGrantSource(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			Supplier<String> systemToken, String microserviceId, String basePath) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.systemToken = systemToken;
		this.microserviceId = microserviceId;
		this.basePath = trimSlashes(basePath);
	}

	@Override
	public Grant grantForPresentedToken(String presentedToken, GrantRequest request)
			throws IdentityAssertionGrantException {
		if (!StringUtils.hasText(presentedToken)) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.NOT_A_SINGLE_SIGN_ON_SESSION,
					"The request presents no token of an open single sign-on session");
		}
		return ask(presentedToken, null, request);
	}

	@Override
	public Grant grantForOwner(String username, GrantRequest request) throws IdentityAssertionGrantException {
		if (!StringUtils.hasText(username)) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.NO_OPEN_SESSION,
					"No user to ask an identity assertion grant for");
		}
		String token;
		try {
			token = systemToken != null ? systemToken.get() : null;
		} catch (RuntimeException e) {
			token = null;
		}
		if (!StringUtils.hasText(token)) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.CONFIGURATION,
					"This service has no token of the platform's own identity to ask " + microserviceId
							+ " for the grant of a user who is not connected");
		}
		return ask(token, username, request);
	}

	private Grant ask(String bearer, String owner, GrantRequest request) throws IdentityAssertionGrantException {
		Map<String, Object> asked = new LinkedHashMap<>();
		if (owner != null) {
			asked.put("owner", owner);
		}
		asked.put("loginRegistrationId", request.loginRegistrationId());
		asked.put("audience", request.audience());
		if (StringUtils.hasText(request.resource())) {
			asked.put("resource", request.resource());
		}
		if (StringUtils.hasText(request.scope())) {
			asked.put("scope", request.scope());
		}
		Map<String, Object> answer;
		try {
			answer = webClient.post().uri(uri("issueIdentityAssertionGrant"))
					.headers(headers -> headers.setBearerAuth(bearer)).contentType(MediaType.APPLICATION_JSON)
					.accept(MediaType.APPLICATION_JSON).bodyValue(asked).retrieve().bodyToMono(ANSWER).block();
		} catch (WebClientResponseException e) {
			// heimdall answered, and refused: the status only, the body may quote the request
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.UNEXPECTED_ANSWER, null, null,
					"The service that holds the single sign-on sessions (" + microserviceId + ") answered "
							+ e.getStatusCode() + " to the request of an identity assertion grant",
					e);
		} catch (RuntimeException e) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.UNREACHABLE, null, null,
					"The service that holds the single sign-on sessions (" + microserviceId + ") did not answer: "
							+ e.getMessage(),
					e);
		}
		if (answer == null) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.UNEXPECTED_ANSWER,
					"The service that holds the single sign-on sessions (" + microserviceId + ") gave no answer");
		}
		String reason = text(answer.get("failureReason"));
		if (reason != null) {
			throw new IdentityAssertionGrantException(stepOf(text(answer.get("failureStep"))), reasonOf(reason),
					text(answer.get("failureCode")), text(answer.get("failureDescription")),
					text(answer.get("failureMessage")), null);
		}
		String assertion = text(answer.get("assertion"));
		if (assertion == null) {
			throw new IdentityAssertionGrantException(Step.GRANT, Reason.UNEXPECTED_ANSWER,
					"The service that holds the single sign-on sessions (" + microserviceId
							+ ") answered neither a grant nor why there is none");
		}
		Instant expiresAt = answer.get("expiresAt") instanceof Number millis ? Instant.ofEpochMilli(millis.longValue())
				: null;
		Grant grant = new Grant(assertion, text(answer.get("sessionId")), text(answer.get("username")), expiresAt);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("{} gave the identity assertion grant of user {} (session {}{}) for the audience {}, "
					+ "resource {}, scope {}", microserviceId, grant.username(), grant.sessionId(),
					owner != null ? ", not connected" : "", request.audience(), request.resource(), request.scope());
		}
		return grant;
	}

	private static Step stepOf(String name) {
		try {
			return name != null ? Step.valueOf(name) : Step.GRANT;
		} catch (IllegalArgumentException e) {
			return Step.GRANT;
		}
	}

	private static Reason reasonOf(String name) {
		try {
			return Reason.valueOf(name);
		} catch (IllegalArgumentException e) {
			return Reason.UNEXPECTED_ANSWER;
		}
	}

	private static String text(Object value) {
		return value != null && StringUtils.hasText(value.toString()) ? value.toString() : null;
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
