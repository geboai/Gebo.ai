/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.model;

import java.util.List;

import lombok.Data;

/** A way to authenticate that the description of a web service declares. */
@Data
public class OpenApiDescribedAuthentication {
	/** Its name in the description. */
	private String name = null;
	private String description = null;
	/** The same way here, null when it is one the platform does not have. */
	private OpenApiAuthenticationType type = null;
	private String apiKeyName = null;
	private OpenApiKeyLocation apiKeyLocation = null;
	private String tokenUrl = null;
	private List<String> scopes = null;
}
