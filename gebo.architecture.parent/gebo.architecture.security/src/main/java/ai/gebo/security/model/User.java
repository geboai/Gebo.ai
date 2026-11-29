/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.security.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.GrantedAuthority;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.NotNull;

/**
 * This class represents a user entity in the security model. It includes user
 * details such as name, username, provider, roles, etc. Each user is uniquely
 * identified by their username in the MongoDB document.
 *
 * <p>
 * It deliberately holds <b>no password</b>. A local user's password is a
 * {@code USERNAME_PASSWORD} secret in the secret store, filed under the context
 * code {@code "user:<username>"} and reached through
 * {@link ai.gebo.security.services.IGUserPasswordService} - see that interface for
 * why the credential was taken out of this document, and
 * {@code UserPasswordSecretMigration} for how already-deployed installations are
 * moved over. Adding a password field back here would quietly reintroduce a second
 * place a credential can live.
 * </p>
 *
 * AI generated comments
 */
@Document
// How a sign-in finds its user first: the login configuration and the permanent id
// the provider gave the person.
@CompoundIndex(name = "oauth2RegistrationId_oauth2Subject", def = "{'oauth2RegistrationId': 1, 'oauth2Subject': 1}")
public class User {
	private String name = null;
	private String sourname = null;

	@Id
	private String username;

	private String imageUrl;

	private Boolean emailVerified = false;

	private Boolean disabled = null;

	@NotNull
	private AuthProvider provider;

	private List<String> roles = new ArrayList<String>();

	private String langCode = null;
	@JsonIgnore
	private Map<String, Object> customInfos=new HashMap<>();

	/**
	 * The person's e-mail: written from the provider at a single sign-on, or typed by
	 * an administrator. Kept lower-cased and trimmed, so that a lookup by e-mail is an
	 * equality. It is <b>not unique</b> and it is not the username: two users may
	 * carry the same e-mail, and a user may carry none.
	 */
	@Indexed
	private String email = null;

	/**
	 * The id of the OAuth2 login configuration the user signs in through. Empty for a
	 * local or LDAP user, and for a single sign-on user created before the field
	 * existed, until the next sign-in fills it.
	 */
	private String oauth2RegistrationId = null;

	/**
	 * The id the provider of {@link #oauth2RegistrationId} gives the person for good
	 * (see {@link AuthProvider#getPermanentIdClaim()}). Only a sign-in writes it; an
	 * administrator can only clear it.
	 */
	private String oauth2Subject = null;

	/**
	 * Gets the name of the user.
	 * 
	 * @return the user's name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the name of the user.
	 * 
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Gets the username of the user.
	 * 
	 * @return the user's username
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * Sets the username of the user.
	 * 
	 * @param username the username to set
	 */
	public void setUsername(String username) {
		this.username = username;
	}

	/**
	 * Gets the image URL of the user.
	 * 
	 * @return the user's image URL
	 */
	public String getImageUrl() {
		return imageUrl;
	}

	/**
	 * Sets the image URL of the user.
	 * 
	 * @param imageUrl the image URL to set
	 */
	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	/**
	 * Checks if the user's email is verified.
	 * 
	 * @return true if the email is verified, false otherwise
	 */
	public Boolean getEmailVerified() {
		return emailVerified;
	}

	/**
	 * Sets the email verification status of the user.
	 * 
	 * @param emailVerified the email verification status to set
	 */
	public void setEmailVerified(Boolean emailVerified) {
		this.emailVerified = emailVerified;
	}

	/**
	 * Gets the authentication provider used by the user.
	 * 
	 * @return the user's authentication provider
	 */
	public AuthProvider getProvider() {
		return provider;
	}

	/**
	 * Sets the authentication provider for the user.
	 * 
	 * @param provider the authentication provider to set
	 */
	public void setProvider(AuthProvider provider) {
		this.provider = provider;
	}

	/**
	 * Gets the list of roles assigned to the user.
	 * 
	 * @return the user's roles
	 */
	public List<String> getRoles() {
		return roles;
	}

	/**
	 * Sets the list of roles assigned to the user.
	 * 
	 * @param roles the list of roles to set
	 */
	public void setRoles(List<String> roles) {
		this.roles = roles;
	}

	/**
	 * This inner class represents a user's granted authority. It implements the
	 * GrantedAuthority interface from Spring Security.
	 */
	public static class GAuth implements GrantedAuthority {
		String authority;

		/**
		 * Default constructor for GAuth.
		 */
		public GAuth() {
		}

		/**
		 * Constructs a GAuth with the specified authority.
		 * 
		 * @param s the authority string
		 */
		public GAuth(String s) {
			this.authority = s;
		}

		/**
		 * Returns the authority granted to the user.
		 * 
		 * @return the authority
		 */
		@Override
		public String getAuthority() {
			return authority;
		}

		/**
		 * Sets the authority granted to the user.
		 * 
		 * @param authority the authority to set
		 */
		public void setAuthority(String authority) {
			this.authority = authority;
		}

		/**
		 * Converts a list of strings to a list of GAuth objects. Each string in the
		 * input list is converted into a GAuth object.
		 * 
		 * @param c the list of authority strings
		 * @return the list of GAuth objects
		 */
		public static List<GAuth> of(List<String> c) {
			List<GAuth> g = new ArrayList<User.GAuth>();
			if (c != null) {
				for (String string : c) {
					g.add(new GAuth(string));
				}
			}
			return g;
		}
	}

	/**
	 * Gets the surname of the user.
	 * 
	 * @return the user's surname
	 */
	public String getSourname() {
		return sourname;
	}

	/**
	 * Sets the surname of the user.
	 * 
	 * @param sourname the surname to set
	 */
	public void setSourname(String sourname) {
		this.sourname = sourname;
	}

	/**
	 * Checks if the user's account is disabled.
	 * 
	 * @return true if the account is disabled, false otherwise
	 */
	public Boolean getDisabled() {
		return disabled;
	}

	/**
	 * Sets the disabled status of the user's account.
	 * 
	 * @param disabled the disabled status to set
	 */
	public void setDisabled(Boolean disabled) {
		this.disabled = disabled;
	}

	/**
	 * Assigns values from an EditableUser to this User object. Ensures the username
	 * is consistent between the two.
	 * 
	 * @param u the EditableUser object to assign values from
	 * @throws IllegalStateException if there is a mismatch in the username
	 */
	public void assignValues(EditableUser u) {
		if (this.username == null)
			this.username = u.getUsername() != null ? u.getUsername().toLowerCase() : null;
		else {
			// Check if the username is consistent or non-empty
			if (this.username != null && ((u.getUsername() == null || u.getUsername().trim().length() == 0)
					|| (!u.getUsername().equals(username)))) {
				throw new IllegalStateException(
						"assignValues has to be called with parameter and User with same email field");
			}
		}
		this.name = u.getName();
		this.provider = u.getAuthProvider();
		this.sourname = u.getSourname();
		this.disabled = u.getDisabled();
		this.roles = u.getRoles();
		this.langCode = u.getLangCode();
		// Only when the caller actually supplied one. Every other field here is
		// overwritten unconditionally because a caller posts a whole user, but custom
		// infos are written by code that knows about one particular key (OAuth2
		// provisioning provenance, say) and are invisible to callers that do not - a
		// blind copy would let any of those erase the rest. null therefore means
		// "leave what is stored alone", which is also what a client that has never
		// heard of the field sends.
		if (u.getCustomInfos() != null)
			this.customInfos = u.getCustomInfos();
		// Through the setters, which normalise them. They are copied as they come, an
		// empty one included: who may write which of them is decided by the service
		// that calls this (GUsersAdminServiceImpl), not here.
		setEmail(u.getEmail());
		setOauth2RegistrationId(u.getOauth2RegistrationId());
		setOauth2Subject(u.getOauth2Subject());
	}

	public String getLangCode() {
		return langCode;
	}

	public void setLangCode(String langCode) {
		this.langCode = langCode;
	}

	public Map<String, Object> getCustomInfos() {
		return customInfos;
	}

	public void setCustomInfos(Map<String, Object> customInfos) {
		this.customInfos = customInfos;
	}

	public String getEmail() {
		return email;
	}

	/**
	 * Sets the e-mail, lower-cased and trimmed; an empty one is no e-mail.
	 *
	 * @param email the e-mail to set
	 */
	public void setEmail(String email) {
		String value = emptyToNull(email);
		this.email = value != null ? value.toLowerCase() : null;
	}

	public String getOauth2RegistrationId() {
		return oauth2RegistrationId;
	}

	public void setOauth2RegistrationId(String oauth2RegistrationId) {
		this.oauth2RegistrationId = emptyToNull(oauth2RegistrationId);
	}

	public String getOauth2Subject() {
		return oauth2Subject;
	}

	public void setOauth2Subject(String oauth2Subject) {
		this.oauth2Subject = emptyToNull(oauth2Subject);
	}

	// One stored form for "none": the queries that look for users without a login
	// configuration, or without a permanent id, would otherwise have two to cover.
	private static String emptyToNull(String value) {
		if (value == null)
			return null;
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}