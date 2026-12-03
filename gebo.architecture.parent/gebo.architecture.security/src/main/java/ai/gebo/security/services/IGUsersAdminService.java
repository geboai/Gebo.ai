/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.security.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.core.user.OAuth2User;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.model.UserInfos;

/**
 * Gebo.ai comment agent
 * 
 * An interface for administering users and groups within the application.
 * Provides capabilities to manage user and group information including
 * creation, update, retrieval, and deletion.
 */
public interface IGUsersAdminService {

	/**
	 * Inserts a new user into the system. A user whose provider is neither local nor
	 * LDAP is inserted with the OAuth2 login configuration it signs in through
	 * (oauth2RegistrationId): one that exists, is for logins and is of that provider.
	 * A local or LDAP user carries none. The provider's permanent id (oauth2Subject)
	 * is not accepted here: a sign-in writes it.
	 * 
	 * @param user     The EditableUser object containing user details.
	 * @param password The password for the new user.
	 * @return The inserted EditableUser object.
	 */
	public EditableUser insertUser(EditableUser user, String password);

	/**
	 * Updates an existing user's information. The user is held to the same OAuth2
	 * login configuration as on insert, also when it was stored without one. The
	 * provider's permanent id (oauth2Subject) comes back as it was read or empty,
	 * which clears it; any other value is refused. It is also dropped when the user
	 * moves to another configuration.
	 * 
	 * @param user The EditableUser object containing updated user details.
	 * @return The updated EditableUser object.
	 */
	public EditableUser updateUser(EditableUser user);

	/**
	 * Retrieves a user by their username.
	 * 
	 * @param email The username (email) of the user to find.
	 * @return The EditableUser object if the user is found.
	 */
	public EditableUser findUserByUsername(String email);

	/**
	 * Deletes a user from the system.
	 * 
	 * @param user The EditableUser object representing the user to delete.
	 */
	public void deleteUser(EditableUser user);

	/**
	 * Finds users based on a query-by-example (QBE).
	 * 
	 * @param qbe      The User object serving as the QBE.
	 * @param pageable The Pageable object for pagination information.
	 * @return A Page of UserInfos that match the QBE.
	 */
	public Page<UserInfos> findUserByQbe(User qbe, Pageable pageable);

	public Page<UserInfos> findUserByQbe(EditableUser qbe, Pageable pageable);

	/**
	 * Inserts a new user group into the system.
	 * 
	 * @param group The UsersGroup object containing group details.
	 * @return The inserted UsersGroup object.
	 */
	public UsersGroup insertGroup(UsersGroup group);

	/**
	 * Finds a group by its code.
	 * 
	 * @param code The code of the group to find.
	 * @return The UsersGroup object if the group is found.
	 */
	public UsersGroup findGroupByCode(String code);

	/**
	 * Updates an existing group's information.
	 * 
	 * @param group The UsersGroup object containing updated group details.
	 * @return The updated UsersGroup object.
	 */
	public UsersGroup updateGroup(UsersGroup group);

	/**
	 * Deletes a group from the system.
	 * 
	 * @param group The UsersGroup object representing the group to delete.
	 */
	public void deleteGroup(UsersGroup group);

	/**
	 * Finds user groups based on a query-by-example (QBE).
	 * 
	 * @param qbe      The UsersGroup object serving as the QBE.
	 * @param pageable The Pageable object for pagination information.
	 * @return A Page of UsersGroups that match the QBE.
	 */
	public Page<UsersGroup> findUsersGroupByQbe(UsersGroup qbe, Pageable pageable);

	/**
	 * Retrieves a list of all user groups in the system.
	 * 
	 * @return A List of all UsersGroup objects.
	 */
	public List<UsersGroup> getAllGroups();

	/**
	 * Retrieves a list of all users in the system.
	 * 
	 * @return A List of all UserInfos objects.
	 */
	public List<UserInfos> getAllUsers();

	/**
	 * Creates the user of a person who signed in through an OAuth2 login
	 * configuration, if no user carries the identity's username yet: the automatic
	 * onboarding. The user is created with the role USER, the provider, the login
	 * configuration, the permanent id and the e-mail of the identity, and is held to
	 * the same login configuration as a user an administrator inserts. A user that
	 * exists already is left as it is, except for the ACL aliases it lacks: a sign-up
	 * interrupted after the user was written left it without them, and they are added.
	 * 
	 * @param identity The identity the sign-in resolved (see Oauth2UserResolver).
	 */
	public void createUserIfNotExists(Oauth2UserIdentity identity);

	/**
	 * Records on an existing user what a sign-in learned: the login configuration it
	 * signs in through and the provider's permanent id, when the user carries none
	 * yet, and the e-mail the provider gives now. This is the only way a permanent id
	 * is written on an existing user (updateUser refuses to set one).
	 * 
	 * It never replaces a stored login configuration or a stored permanent id with
	 * another one: a sign-in that carries another is refused before it gets here, and
	 * is refused here again. An identity that carries no e-mail leaves the stored one.
	 * Nothing is written, and nothing audited, when the user already carries it all.
	 *
	 * Every OAuth2 sign-in of an existing user comes here, under every login policy,
	 * so it also registers the ACL aliases the user lacks (one per grant type), after
	 * the refusals above.
	 *
	 * @param identity The identity the sign-in resolved, with the username of the
	 *                 user to write on.
	 * @return The user as it is stored after the call.
	 * @throws IllegalStateException if the user does not exist, is of another
	 *                               provider, or carries another login configuration
	 *                               or another permanent id.
	 */
	public EditableUser recordOauth2Identity(Oauth2UserIdentity identity);

	public void changePassword(String username, String password) throws GeboCryptSecretException;

	/**
	 * The user of an OAuth2 login configuration that carries a permanent id of its
	 * provider.
	 * 
	 * @param oauth2RegistrationId The id of the login configuration.
	 * @param oauth2Subject        The permanent id the provider gave the person.
	 * @return The user, or null if no user of that configuration carries the id, or if
	 *         either argument is empty.
	 * @throws ai.gebo.security.model.oauth2.AmbiguousOauth2SubjectException if more than one user carries it.
	 */
	public EditableUser findUserByOauth2Subject(String oauth2RegistrationId, String oauth2Subject);

	/**
	 * The users that carry an e-mail. The e-mail is not unique.
	 * 
	 * @param email                The e-mail; compared trimmed and lower-cased, as it
	 *                             is stored.
	 * @param oauth2RegistrationId The id of an OAuth2 login configuration, to look only
	 *                             among its users; null or empty to look among all.
	 * @return The users found; empty if none, or if the e-mail is empty.
	 */
	public List<EditableUser> findUsersByEmail(String email, String oauth2RegistrationId);

	/**
	 * How many users an OAuth2 configuration has: the users that carry its id, plus,
	 * when a provider is given, the users of that provider that carry no configuration
	 * id yet.
	 * 
	 * @param oauth2RegistrationId The id of the configuration.
	 * @param provider             The provider whose unbound users are counted too;
	 *                             null to count only the users that carry the id.
	 * @return The number of users; 0 if the id is empty.
	 */
	public long countUsersOfOauth2Configuration(String oauth2RegistrationId, AuthProvider provider);

	

	
}