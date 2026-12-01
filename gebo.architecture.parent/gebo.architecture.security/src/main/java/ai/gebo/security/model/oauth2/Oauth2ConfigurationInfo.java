/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.model.oauth2;

import ai.gebo.security.model.AuthProvider;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * What an administrator needs to know of an OAuth2 configuration, of any purpose, to
 * choose it where something gets its tokens through one: which one it is, of which
 * provider, its description and its purpose.
 *
 * <p>
 * It is apart from {@link Oauth2LoginConfigurationInfo}, which lists the login
 * configurations only, with how their users are matched and how many they are: what
 * a user is bound to.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Oauth2ConfigurationInfo {
	@NotNull
	private String registrationId = null;
	private AuthProvider provider = null;
	private String description = null;
	/**
	 * Its purpose: empty for a configuration of the application's configuration files
	 * that states none.
	 */
	private Oauth2ConfigurationType configurationType = null;
}
