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
 * A product's use of the OAuth2 login configurations: something of it that names
 * one by its registration id and relies on it staying a login configuration, as a
 * content system does when its people sign in to Gebo through it. Optional: any
 * number of beans may be declared, none means nothing uses one.
 * Consulted by {@link IGOauth2ConfigurationService}: a login configuration that is
 * used cannot be deleted, nor stop being a login configuration, and the refusal
 * says what uses it. A use that needs the configuration whatever its purpose is
 * told by {@link IGOauth2ConfigurationUsage}.
 */
public interface IGOauth2LoginConfigurationUsage {
	/**
	 * What uses the login configuration, each described so that an administrator can
	 * find it; empty when nothing does.
	 *
	 * @param registrationId the registration id of the login configuration
	 */
	List<String> usesOfLoginConfiguration(String registrationId);
}
