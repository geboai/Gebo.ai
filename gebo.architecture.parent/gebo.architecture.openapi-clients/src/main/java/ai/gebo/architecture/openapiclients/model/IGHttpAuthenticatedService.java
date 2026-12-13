/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.model;

/**
 * A registered web service whose calls are authenticated over HTTP: the way, its
 * secret and what the way needs. The web services registered from their OpenAPI
 * description are, and so are the ones of other kinds that share their HTTP client.
 */
public interface IGHttpAuthenticatedService {
	/** The code of the registration. */
	String getCode();

	OpenApiAuthenticationType getAuthenticationType();

	/** The secret the calls are authenticated with: of a kind the way chosen takes. */
	String getSecretCode();

	/** API_KEY only: the name of the header, of the query parameter or of the cookie. */
	String getApiKeyName();

	OpenApiKeyLocation getApiKeyLocation();

	/** OAUTH2_CLIENT_CREDENTIALS only: where the access tokens are asked for. */
	String getOauth2TokenUrl();

	/** OAUTH2_CLIENT_CREDENTIALS and GOOGLE_SERVICE_ACCOUNT: the scopes asked for, separated by spaces. */
	String getOauth2Scopes();

	/** AWS_SIGNATURE only: the AWS service called, {@code execute-api} when blank. */
	String getAwsServiceName();
}
