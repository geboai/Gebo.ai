package ai.gebo.security.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Inner class representing user information, including username and roles.
 */
public class UserInfo {
	private String username;
	private List<String> roles = new ArrayList<String>();
	private String email;
	/** The language the user chose in the bar of the application; null while they chose none. */
	private String langCode;

	public String getLangCode() {
		return langCode;
	}

	public void setLangCode(String langCode) {
		this.langCode = langCode;
	}

	/**
	 * Gets the username of the user.
	 * 
	 * @return username
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * Sets the username of the user.
	 * 
	 * @param email the email to be set as username
	 */
	public void setUsername(String email) {
		this.username = email;
	}

	/**
	 * The user's e-mail address, when the user has one: a single sign-on writes the
	 * one the provider gives, an administrator may type one.
	 */
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	/**
	 * Gets the list of roles assigned to the user.
	 * 
	 * @return list of roles
	 */
	public List<String> getRoles() {
		return roles;
	}

	/**
	 * Sets the roles for the user.
	 * 
	 * @param roles list of roles to be assigned
	 */
	public void setRoles(List<String> roles) {
		this.roles = roles;
	}
}