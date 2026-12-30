/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services;

import java.util.List;
import java.util.Map;

/**
 * Reads the metadata document an authorization server publishes about itself
 * (RFC 8414, or the OpenID Connect discovery document).
 */
public interface IGOauth2AuthorizationServerMetadataService {
	String JWT_BEARER_GRANT = "urn:ietf:params:oauth:grant-type:jwt-bearer";
	String ID_JAG_GRANT_PROFILE = "urn:ietf:params:oauth:grant-profile:id-jag";
	String ID_JAG_TOKEN_TYPE = "urn:ietf:params:oauth:token-type:id-jag";

	/**
	 * What an authorization server says of itself.
	 *
	 * @param issuer        its issuer, identical to the one that was asked
	 * @param tokenEndpoint its token endpoint
	 * @param readFrom      the address the document was read from
	 * @param document      the whole document
	 */
	record AuthorizationServerMetadata(String issuer, String tokenEndpoint, String readFrom,
			Map<String, Object> document) {

		/** The values of a field of the document that is a list of strings; empty when it is not there. */
		public List<String> list(String field) {
			Object value = document != null ? document.get(field) : null;
			return value instanceof List<?> list ? list.stream().map(String::valueOf).toList() : List.of();
		}

		/** Whether the server lists the JWT bearer grant type, which redeems an identity assertion grant. */
		public boolean listsJwtBearerGrant() {
			return list("grant_types_supported").contains(JWT_BEARER_GRANT);
		}

		/** Whether the server lists the identity assertion grant profile. */
		public boolean listsIdentityAssertionGrantProfile() {
			return list("authorization_grant_profiles_supported").contains(ID_JAG_GRANT_PROFILE);
		}

		/** Whether the server, as an identity provider, lists the identity assertion grant among the tokens it issues. */
		public boolean issuesIdentityAssertionGrants() {
			return list("identity_chaining_requested_token_types_supported").contains(ID_JAG_TOKEN_TYPE);
		}
	}

	/**
	 * The metadata of the authorization server with the given issuer.
	 *
	 * @param fresh true to read the document now, whatever was read before
	 * @throws IdentityAssertionGrantException when no document is published at the
	 *                                         addresses of the issuer, or the
	 *                                         document names another issuer
	 */
	AuthorizationServerMetadata metadataOf(String issuer, boolean fresh) throws IdentityAssertionGrantException;
}
