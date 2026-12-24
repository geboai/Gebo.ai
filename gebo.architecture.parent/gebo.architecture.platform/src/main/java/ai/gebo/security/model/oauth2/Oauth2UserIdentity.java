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
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Who a person that signed in through an OAuth2 login configuration is for Gebo.ai:
 * what a validated login or a validated token said of the person, already turned
 * into the values the user record holds.
 *
 * <p>
 * It is what the sign-in paths hand to whoever creates the user or writes what the
 * sign-in learned, so that none of them reads the provider's claims again and comes
 * to another username. The username and the e-mail are held as the user record
 * stores them, trimmed and lower-cased, whoever built the identity.
 * </p>
 */
@Getter
@EqualsAndHashCode
public final class Oauth2UserIdentity {
	/** The Gebo.ai username; {@code null} when the provider did not say the field it is read from. */
	private final String username;
	/** The provider of the login configuration. */
	private final AuthProvider provider;
	/** The id of the login configuration the login or the token was validated against. */
	private final String oauth2RegistrationId;
	/** The id the provider gives the person for good; {@code null} when it did not say it. */
	private final String oauth2Subject;
	/** The person's e-mail at the provider; {@code null} when it did not say it. */
	private final String email;

	public Oauth2UserIdentity(String username, AuthProvider provider, String oauth2RegistrationId,
			String oauth2Subject, String email) {
		// As User.assignValues and User.setEmail store them.
		this.username = lowerCased(username);
		this.provider = provider;
		this.oauth2RegistrationId = emptyToNull(oauth2RegistrationId);
		this.oauth2Subject = emptyToNull(oauth2Subject);
		this.email = lowerCased(email);
	}

	private static String lowerCased(String value) {
		String trimmed = emptyToNull(value);
		return trimmed != null ? trimmed.toLowerCase() : null;
	}

	private static String emptyToNull(String value) {
		if (value == null)
			return null;
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	/** Without the permanent id, which is not for the logs. */
	@Override
	public String toString() {
		return "Oauth2UserIdentity[username=" + username + ", provider=" + provider + ", oauth2RegistrationId="
				+ oauth2RegistrationId + ", email=" + email + "]";
	}
}
