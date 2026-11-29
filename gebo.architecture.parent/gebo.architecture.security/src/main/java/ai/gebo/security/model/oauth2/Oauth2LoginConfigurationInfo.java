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
 * What an administrator needs to know of an OAuth2 login configuration to bind a
 * user to it: which one it is, of which provider, what the username of its users
 * must be (the provider's e-mail or the provider's login name), and how many users
 * it already has.
 *
 * <p>
 * It is apart from {@link Oauth2ClientAuthorizativeInfo}, which names the same
 * configurations: that one is answered to the login page, to anybody, and the
 * number of users of a configuration is not for anybody.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Oauth2LoginConfigurationInfo {
	@NotNull
	private String registrationId = null;
	@NotNull
	private AuthProvider provider = null;
	private String description = null;
	/** The matching in force: never empty, a configuration that states none matches by e-mail. */
	@NotNull
	private Oauth2UserMatching userMatching = null;
	/** See {@code IGOauth2ConfigurationService.countUsersOfOauth2Configuration}. */
	@NotNull
	private long userCount = 0;
}
