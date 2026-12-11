/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.model;

import java.util.Set;

import ai.gebo.secrets.model.GeboSecretType;

/**
 * How the calls to a web service are authenticated, and the kinds of secret each
 * way takes. Between them they take every kind of secret the platform keeps that can
 * authenticate an HTTP call: only the SSH keys are left out.
 */
public enum OpenApiAuthenticationType {
	/** The service is open: nothing is sent. */
	NONE(),
	/** {@code Authorization: Basic}, the user name and the password, or the user and the token. */
	BASIC(GeboSecretType.USERNAME_PASSWORD, GeboSecretType.TOKEN),
	/** {@code Authorization: Bearer} and the token as it is. */
	BEARER(GeboSecretType.TOKEN, GeboSecretType.OAUTH2_GOOGLE, GeboSecretType.CUSTOM_SECRET),
	/** The key, as it is, in a header, in the query or in a cookie of a given name. */
	API_KEY(GeboSecretType.TOKEN, GeboSecretType.CUSTOM_SECRET),
	/** An access token of the platform itself, asked with the client credentials grant. */
	OAUTH2_CLIENT_CREDENTIALS(GeboSecretType.OAUTH2_STANDARD),
	/** An access token of a Google service account, from its JSON credentials. */
	GOOGLE_SERVICE_ACCOUNT(GeboSecretType.GOOGLE_CLOUD_JSON_CREDENTIALS),
	/** Each call signed with the keys of an AWS account (Signature Version 4). */
	AWS_SIGNATURE(GeboSecretType.AWS_CONNECTION);

	private final Set<GeboSecretType> secretTypes;

	OpenApiAuthenticationType(GeboSecretType... secretTypes) {
		this.secretTypes = Set.of(secretTypes);
	}

	/** The kinds of secret this way takes; none when it takes no secret. */
	public Set<GeboSecretType> secretTypes() {
		return secretTypes;
	}
}
