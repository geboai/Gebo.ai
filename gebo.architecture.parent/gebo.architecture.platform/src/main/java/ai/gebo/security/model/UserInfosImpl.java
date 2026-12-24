/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.security.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ai.gebo.security.model.UserInfos;

/**
 * Gebo.ai comment agent An implementation of the UserInfos interface that holds
 * user information such as email, name, surname, roles, and disability status.
 */
public class UserInfosImpl implements UserInfos {
	// The username was held in a field called "email" for as long as the two were one
	// thing. They are two now: the username is the id, the e-mail a field of its own.
	String username, name, sourname;
	// The person's e-mail, the login configuration and the provider's permanent id
	String email, oauth2RegistrationId, oauth2Subject;
	// The language of the person's profile, chosen in the bar of the application
	String langCode;
	// List of roles associated with the user
	List<String> roles;
	// Indicates whether the user is disabled
	Boolean disabled;
	@JsonIgnore
	Map<String, Object> customInfos;

	/**
	 * Constructs a UserInfosImpl object from a User object.
	 * 
	 * @param user the User object to retrieve information from
	 */
	public UserInfosImpl(User user) {
		username = user.getUsername(); // Initialize username with the user's username
		name = user.getName(); // Initialize name with the user's name
		sourname = user.getSourname(); // Initialize surname with the user's surname
		roles = user.getRoles(); // Initialize roles with the user's roles
		disabled = user.getDisabled(); // Initialize disabled status with the user's disabled status
		customInfos = user.getCustomInfos();
		email = user.getEmail();
		oauth2RegistrationId = user.getOauth2RegistrationId();
		oauth2Subject = user.getOauth2Subject();
		langCode = user.getLangCode();
	}

	/**
	 * Empty constructor - this type is also the wire carrier for {@link UserInfos},
	 * which is an interface and so cannot itself be deserialised, and Jackson needs
	 * somewhere to start. Used by the security directory server-proxy/client
	 * ({@code gebo.microservices.security.*}).
	 */
	public UserInfosImpl() {
	}

	/** @param username the username */
	public void setUsername(String username) {
		this.username = username;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public void setOauth2RegistrationId(String oauth2RegistrationId) {
		this.oauth2RegistrationId = oauth2RegistrationId;
	}

	public void setOauth2Subject(String oauth2Subject) {
		this.oauth2Subject = oauth2Subject;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setSourname(String sourname) {
		this.sourname = sourname;
	}

	public void setRoles(List<String> roles) {
		this.roles = roles;
	}

	public void setDisabled(Boolean disabled) {
		this.disabled = disabled;
	}

	/** @param langCode the language of the person's profile */
	public void setLangCode(String langCode) {
		this.langCode = langCode;
	}

	@Override
	public String getLangCode() {
		return langCode;
	}

	public void setCustomInfos(Map<String, Object> customInfos) {
		this.customInfos = customInfos;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public String getEmail() {
		return email;
	}

	@Override
	public String getOauth2RegistrationId() {
		return oauth2RegistrationId;
	}

	@Override
	public String getOauth2Subject() {
		return oauth2Subject;
	}

	@Override
	public String getName() {
		// Returns the name of the user
		return name;
	}

	@Override
	public String getSourname() {
		// Returns the surname of the user
		return sourname;
	}

	@Override
	public Boolean getDisabled() {
		// Returns whether the user is disabled
		return disabled;
	}

	@Override
	public List<String> getRoles() {
		// Returns the roles associated with the user
		return roles;
	}

	@Override
	@JsonIgnore
	public Map<String, Object> getCustomInfos() {

		return customInfos;
	}
}