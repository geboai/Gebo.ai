/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.directory.mongo;

import java.util.List;

import ai.gebo.security.model.User;
import ai.gebo.security.model.oauth2.AmbiguousOauth2SubjectException;
import ai.gebo.security.repository.UserRepository;

/**
 * The lookups of a user by what an OAuth2 provider says of a person, written once
 * for the two services of this module that answer them
 * ({@link MongoSecurityDirectory} and {@link GUsersAdminServiceImpl}): they decide
 * who a sign-in is, and two copies of that rule could come to disagree.
 */
final class UserLookups {

	private UserLookups() {
	}

	/**
	 * The user of a login configuration that carries a permanent id.
	 *
	 * @return the user, or {@code null} if none carries it or an argument is empty
	 * @throws AmbiguousOauth2SubjectException if more than one user carries it
	 */
	static User byOauth2Subject(UserRepository users, String oauth2RegistrationId, String oauth2Subject) {
		// An empty argument is never a match: the derived query would otherwise read
		// "the users without a configuration", or "without a permanent id", and answer
		// somebody.
		if (isBlank(oauth2RegistrationId) || isBlank(oauth2Subject)) {
			return null;
		}
		List<User> found = users.findByOauth2RegistrationIdAndOauth2Subject(oauth2RegistrationId.trim(),
				oauth2Subject.trim());
		if (found.isEmpty()) {
			return null;
		}
		// Nothing in the store makes the pair unique. Should two users ever carry it,
		// answering either would sign the person in as one of two accounts by chance.
		if (found.size() > 1) {
			throw new AmbiguousOauth2SubjectException(found.size() + " users of the oauth2 configuration "
					+ oauth2RegistrationId + " carry the same permanent id: "
					+ found.stream().map(User::getUsername).toList());
		}
		return found.get(0);
	}

	/**
	 * The users that carry an e-mail, among those of a login configuration or among
	 * all of them.
	 *
	 * @return the users found; empty if none, or if the e-mail is empty
	 */
	static List<User> byEmail(UserRepository users, String email, String oauth2RegistrationId) {
		if (isBlank(email)) {
			return List.of();
		}
		// As User.setEmail stores it.
		String stored = email.trim().toLowerCase();
		if (isBlank(oauth2RegistrationId)) {
			return users.findByEmail(stored);
		}
		return users.findByEmailAndOauth2RegistrationId(stored, oauth2RegistrationId.trim());
	}

	static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
