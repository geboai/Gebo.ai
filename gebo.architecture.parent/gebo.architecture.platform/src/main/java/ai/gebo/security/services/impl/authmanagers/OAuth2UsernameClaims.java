/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl.authmanagers;

import java.util.List;
import java.util.Map;

/**
 * The claim list that used to say the username of a provider's token presented to
 * the API. <b>It decides no username any more</b>: it is kept for one thing, finding
 * the users it created.
 *
 * <p>
 * Which Gebo.ai user a login or a token is, is said by
 * {@code ai.gebo.security.services.impl.Oauth2UserResolver}: by the provider's
 * permanent id, then by the field its login configuration matches users by. This
 * list was the rule of the resource-server converters and of
 * {@link GOauth2ResourceServerUserProvisioner} until then: the first present of
 * {@code email}, an issuer-scoped login name, the opaque {@code sub}. It was not the
 * rule of the browser login, which read {@code email} alone, so a person whose
 * access token carries no {@code email} (AWS Cognito) was one user in the browser
 * and another on the API.
 * </p>
 *
 * <p>
 * A user created from such a token carries a username this list gave it, which the
 * configured field does not give. When the configured field finds nobody, the
 * resolver looks under the names of this list for a user of the same provider that
 * is bound to no login configuration yet, and adopts it, so that no account is
 * duplicated. Nothing else should read it.
 * </p>
 */
public final class OAuth2UsernameClaims {

	/**
	 * Claim names, in the order they were preferred, that could carry the username of
	 * a user created before users were bound to a login configuration. {@code upn}
	 * and {@code cognito:username} covered Microsoft Entra and Cognito access tokens
	 * respectively; {@code sub} was the always-present last resort.
	 */
	public static final List<String> USERNAME_CLAIMS = List.of("email", "preferred_username", "upn",
			"cognito:username", "sub");

	private OAuth2UsernameClaims() {
	}

	/**
	 * Returns the name of the first claim in {@link #USERNAME_CLAIMS} that is
	 * present and non-blank, or {@code null} when none is.
	 *
	 * @param claims the validated token claims / introspection attributes (may be
	 *               {@code null})
	 * @return the winning claim name, or {@code null}
	 */
	public static String pickClaimName(Map<String, Object> claims) {
		if (claims == null) {
			return null;
		}
		for (String claim : USERNAME_CLAIMS) {
			Object value = claims.get(claim);
			if (value != null && !value.toString().trim().isEmpty()) {
				return claim;
			}
		}
		return null;
	}

	/**
	 * Returns the username value carried by the first present, non-blank claim in
	 * {@link #USERNAME_CLAIMS}, or {@code null} when none is.
	 *
	 * @param claims the validated token claims / introspection attributes (may be
	 *               {@code null})
	 * @return the resolved username, or {@code null}
	 */
	public static String resolveUsername(Map<String, Object> claims) {
		String claimName = pickClaimName(claims);
		return claimName == null ? null : claims.get(claimName).toString();
	}
}
