/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.security.repository;

import java.util.Optional;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfos;

/**
 * Gebo.ai comment agent UserRepository interface for accessing User data in a
 * MongoDB database. Extends MongoRepository to provide basic CRUD operations on
 * User collection.
 */
@Repository
public interface UserRepository extends MongoRepository<User, String>, UserRepositoryCustom {

	/**
	 * Finds a User by their username.
	 * 
	 * @param email The username to search for.
	 * @return An Optional containing the found User, or empty if not found.
	 */
	Optional<User> findByUsername(String email);

	/**
	 * Finds Users by their roles.
	 * 
	 * @param role The role to search for.
	 * @return A list of Users with the specified role.
	 */
	java.util.List<User> findByRoles(String role);

	/**
	 * Checks if a User exists by their username.
	 * 
	 * @param email The username to check.
	 * @return True if a User with the username exists, false otherwise.
	 */
	Boolean existsByUsername(String email);

	/**
	 * Finds a pageable list of UserInfos that match the given example.
	 * 
	 * @param example  An example User for querying.
	 * @param pageable The pagination information.
	 * @return A page of UserInfos.
	 */
	Page<UserInfos> findBy(Example<User> example, Pageable pageable);

	/**
	 * The users of an OAuth2 login configuration that carry a permanent id of its
	 * provider. A list, because nothing in the store makes the pair unique: it is one
	 * user as long as only sign-ins write the id, and the caller decides what more
	 * than one means.
	 *
	 * @param oauth2RegistrationId the id of the login configuration
	 * @param oauth2Subject        the permanent id the provider gave the person
	 * @return the users found, empty if none
	 */
	java.util.List<User> findByOauth2RegistrationIdAndOauth2Subject(String oauth2RegistrationId,
			String oauth2Subject);

	/**
	 * The users that carry an e-mail. More than one may: the e-mail is not unique.
	 *
	 * @param email the e-mail, lower-cased as it is stored
	 * @return the users found, empty if none
	 */
	java.util.List<User> findByEmail(String email);

	/**
	 * The users of an OAuth2 login configuration that carry an e-mail.
	 *
	 * @param email                the e-mail, lower-cased as it is stored
	 * @param oauth2RegistrationId the id of the login configuration
	 * @return the users found, empty if none
	 */
	java.util.List<User> findByEmailAndOauth2RegistrationId(String email, String oauth2RegistrationId);

}