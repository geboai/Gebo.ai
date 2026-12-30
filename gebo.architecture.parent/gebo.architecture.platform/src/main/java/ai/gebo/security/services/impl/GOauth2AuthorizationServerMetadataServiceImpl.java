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
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.security.services.IGOauth2AuthorizationServerMetadataService;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;

/**
 * Reads the metadata of an authorization server at the addresses its issuer
 * gives, and keeps what it read for some minutes in the memory of the instance.
 */
@Service
public class GOauth2AuthorizationServerMetadataServiceImpl implements IGOauth2AuthorizationServerMetadataService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GOauth2AuthorizationServerMetadataServiceImpl.class);
	private static final long KEEP_MILLIS = 10L * 60_000L;
	private static final int MAX_KEPT = 500;

	private record Kept(AuthorizationServerMetadata metadata, long readAt) {
	}

	private final GOauth2TokenEndpointClient http;
	private final ConcurrentHashMap<String, Kept> kept = new ConcurrentHashMap<>();

	public GOauth2AuthorizationServerMetadataServiceImpl(GOauth2TokenEndpointClient http) {
		this.http = http;
	}

	@Override
	public AuthorizationServerMetadata metadataOf(String issuer, boolean fresh) throws IdentityAssertionGrantException {
		if (issuer == null || issuer.isBlank()) {
			throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.CONFIGURATION,
					"No authorization server is known for the target");
		}
		long now = System.currentTimeMillis();
		Kept known = kept.get(issuer);
		if (!fresh && known != null && now - known.readAt() < KEEP_MILLIS) {
			return known.metadata();
		}
		AuthorizationServerMetadata metadata = read(issuer);
		if (kept.size() >= MAX_KEPT) {
			kept.clear();
		}
		kept.put(issuer, new Kept(metadata, now));
		return metadata;
	}

	private AuthorizationServerMetadata read(String issuer) throws IdentityAssertionGrantException {
		List<String> tried = new ArrayList<>();
		String lastProblem = null;
		for (String address : addressesOf(issuer)) {
			tried.add(address);
			GOauth2TokenEndpointClient.Answer answer;
			try {
				answer = http.get(address);
			} catch (IOException e) {
				lastProblem = e.getMessage();
				LOGGER.debug("Authorization server metadata of {}: {}", issuer, lastProblem);
				continue;
			}
			if (answer.status() != 200 || answer.body().isEmpty()) {
				lastProblem = address + " answered " + answer.status();
				LOGGER.debug("Authorization server metadata of {}: {}", issuer, lastProblem);
				continue;
			}
			String declared = answer.string("issuer");
			if (!issuer.equals(declared)) {
				// a document that names another issuer is not this server's (RFC 8414 §3.3)
				throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.UNEXPECTED_ANSWER,
						"The metadata at " + address + " names the issuer " + declared + ", not " + issuer
								+ ": the document is not used");
			}
			String tokenEndpoint = answer.string("token_endpoint");
			if (tokenEndpoint == null || tokenEndpoint.isBlank()) {
				throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.UNEXPECTED_ANSWER,
						"The metadata at " + address + " names no token endpoint");
			}
			LOGGER.debug("Authorization server metadata of {} read from {}", issuer, address);
			return new AuthorizationServerMetadata(issuer, tokenEndpoint, address, answer.body());
		}
		throw new IdentityAssertionGrantException(Step.REDEMPTION, Reason.UNREACHABLE,
				"The authorization server " + issuer + " publishes no metadata at " + tried
						+ (lastProblem != null ? " (" + lastProblem + ")" : ""));
	}

	/**
	 * Where an issuer publishes its metadata, in the order they are tried: the
	 * OAuth 2.0 document, then the OpenID Connect one, each at the well-known
	 * address built from the issuer; for an issuer with a path, the OpenID Connect
	 * document under the path as well.
	 */
	static List<String> addressesOf(String issuer) {
		URI uri = URI.create(issuer);
		String origin = uri.getScheme() + "://" + uri.getRawAuthority();
		String path = uri.getRawPath() != null ? uri.getRawPath() : "";
		while (path.endsWith("/")) {
			path = path.substring(0, path.length() - 1);
		}
		List<String> addresses = new ArrayList<>();
		addresses.add(origin + "/.well-known/oauth-authorization-server" + path);
		addresses.add(origin + "/.well-known/openid-configuration" + path);
		if (!path.isEmpty()) {
			addresses.add(origin + path + "/.well-known/openid-configuration");
		}
		return addresses;
	}
}
