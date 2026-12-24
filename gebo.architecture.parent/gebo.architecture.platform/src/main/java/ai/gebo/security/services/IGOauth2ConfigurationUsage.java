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

/**
 * A use of an OAuth2 configuration, whatever its purpose: something that names one
 * by its registration id and stops working without it, as an MCP or A2A client
 * getting its tokens through it does. Optional: any number of beans may be
 * declared, none means nothing uses one.
 * Consulted by {@link IGOauth2ConfigurationService}: a configuration that is used
 * cannot be deleted, and the refusal says what uses it. A use that also needs the
 * configuration to stay a login configuration is told by
 * {@link IGOauth2LoginConfigurationUsage} instead.
 */
public interface IGOauth2ConfigurationUsage {
	/**
	 * What uses the configuration, each described so that an administrator can find
	 * it; empty when nothing does.
	 *
	 * @param registrationId the registration id of the configuration
	 */
	List<String> usesOf(String registrationId);
}
