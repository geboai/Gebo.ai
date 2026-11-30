/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.controller;

import java.util.Map;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;

/**
 * Tells the other services whether a token was revoked.
 *
 * <p>
 * Revocations are kept where the sessions and the generated API keys are, here:
 * the checkers that read them ({@code SessionRevocationChecker},
 * {@code GeneratedApiKeyRevocationChecker}) are packaged only in this service.
 * Every other service validates a token locally, by its signature, and asks this
 * endpoint whether it was revoked since ({@code RestIssuedTokenRevocationChecker}
 * of {@code gebo.microservices.security.client}). Without it, a session an
 * administrator ended, or an API key that was deleted, kept working on every
 * service but this one until the token expired.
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
public class TokenRevocationClusterController {

	private final LocalJwtTokenProvider tokenProvider;
	private final GeboClusterParticipants participants;

	public TokenRevocationClusterController(LocalJwtTokenProvider tokenProvider,
			GeboClusterParticipants participants) {
		this.tokenProvider = tokenProvider;
		this.participants = participants;
	}

	/**
	 * Whether a registered checker of this service revokes the token: the answer the
	 * calling service would have had with the checkers here.
	 *
	 * @param revocation the token's id and the claims a revocation is told by
	 * @return {@code true} when the token must no longer be accepted
	 */
	@PostMapping(value = "isTokenRevoked", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public boolean infrastructureIsTokenRevoked(@RequestBody @NotNull TokenRevocationRequest revocation,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		Map<String, Object> claims = revocation.getClaims() != null ? revocation.getClaims() : Map.of();
		return tokenProvider.isRevoked(revocation.getTokenId(), claims);
	}

	/** A token, by the parts its revocation is decided on. */
	public static class TokenRevocationRequest {
		private String tokenId;
		private Map<String, Object> claims;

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
	}
}
