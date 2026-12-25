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

/**
 * A subset of a user's information - the shape in which a user is handed to the
 * rest of the platform.
 *
 * <p>
 * <b>It used to be nested inside {@code UserRepository}</b>, a {@code MongoRepository},
 * which meant that the ~30 modules that merely wanted to <i>name a user</i> had to
 * import a Mongo repository type to do it. That is the wrong dependency: it is a
 * model, not a persistence detail, and it belongs with {@code User} and
 * {@code UsersGroup} - i.e. in the module that becomes
 * {@code security.interface-models}, which a service without a user store still
 * carries.
 * </p>
 *
 * <p>
 * It remains what Spring Data projects {@code UserRepository.findBy(...)} into; a
 * projection interface may be declared anywhere.
 * </p>
 *
 * Gebo.ai comment agent
 */
public interface UserInfos {

	/**
	 * Gets the username of the user.
	 *
	 * @return The username.
	 */
	String getUsername();

	/**
	 * Gets the name of the user.
	 *
	 * @return The user's name.
	 */
	String getName();

	/**
	 * Gets the sourname of the user.
	 *
	 * @return The user's surname.
	 */
	String getSourname();

	/**
	 * Indicates if the user is disabled.
	 *
	 * @return True if disabled, false otherwise.
	 */
	Boolean getDisabled();

	@JsonIgnore
	Map<String, Object> getCustomInfos();

	/**
	 * Retrieves the roles associated with the user.
	 *
	 * @return A list of roles.
	 */
	List<String> getRoles();

	/**
	 * The person's e-mail, which is not the username and is not unique.
	 *
	 * @return the e-mail, lower-cased; {@code null} if the user has none
	 */
	String getEmail();

	/**
	 * The OAuth2 login configuration the user signs in through.
	 *
	 * @return its registration id; {@code null} for a local or LDAP user, and for a
	 *         single sign-on user that has not been bound to one yet
	 */
	String getOauth2RegistrationId();

	/**
	 * The permanent id the provider of that configuration gave the person.
	 *
	 * @return the id; {@code null} until a sign-in wrote it
	 */
	String getOauth2Subject();

	/**
	 * The language the person chose in the bar of the application, kept in their
	 * profile: what is written to them is in it, where the writer has it.
	 *
	 * @return its code (as {@code en} or {@code it}); {@code null} if they chose
	 *         none, or the directory does not keep it
	 */
	default String getLangCode() {
		return null;
	}

	/**
	 * A view of a {@link User} as {@link UserInfos}.
	 *
	 * @param user the user
	 * @return the user's infos
	 */
	public static UserInfos of(final User user) {
		return new UserInfos() {
			@Override
			@JsonIgnore
			public Map<String, Object> getCustomInfos() {

				return user.getCustomInfos();
			}

			@Override
			public Boolean getDisabled() {

				return user.getDisabled();
			}

			@Override
			public String getUsername() {

				return user.getUsername();
			}

			@Override
			public String getName() {
				return user.getName();
			}

			@Override
			public String getSourname() {
				return user.getSourname();
			}

			@Override
			public List<String> getRoles() {

				return user.getRoles();
			}

			@Override
			public String getEmail() {
				return user.getEmail();
			}

			@Override
			public String getOauth2RegistrationId() {
				return user.getOauth2RegistrationId();
			}

			@Override
			public String getOauth2Subject() {
				return user.getOauth2Subject();
			}

			@Override
			public String getLangCode() {
				return user.getLangCode();
			}
		};

	}
}
