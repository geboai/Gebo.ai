/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.model.oauth2;

/**
 * Which field of the provider's identity names the Gebo.ai user of a person who
 * signs in through an OAuth2 login configuration.
 *
 * <p>
 * It is a choice of the configuration, not of the provider type, because the same
 * provider serves installations whose usernames are e-mail addresses and
 * installations whose usernames are the login names of the company directory. A
 * configuration that states nothing matches by e-mail, which is what every
 * configuration did before the choice existed.
 * </p>
 */
public enum Oauth2UserMatching {
	/** The provider's e-mail is the username. */
	EMAIL,

	/**
	 * The provider's login name is the username: the first present of the claims its
	 * provider declares (see {@code AuthProvider.getLoginNameClaims()}).
	 */
	LOGIN_NAME
}
