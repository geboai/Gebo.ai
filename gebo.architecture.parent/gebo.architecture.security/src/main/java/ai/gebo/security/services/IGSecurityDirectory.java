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
import java.util.Map;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.model.UserInfos;

/**
 * The <b>directory</b>: who the users are, which groups they belong to, and
 * whether a password is theirs. Nothing else.
 *
 * <h2>Why this exists</h2>
 * <p>
 * It is the single seam that lets the security services run either in the process
 * that owns the user store or in a process that does not.
 * </p>
 *
 * <p>
 * {@code IGSecurityService} looks like it could never leave the owning service:
 * 9 of its 16 methods take the <i>caller's own domain objects</i> - collections of
 * {@code IGObjectWithSecurity} / {@code IAclGrantedResource}, a {@code GBaseObject}
 * - and those cannot be shipped over a network to be judged elsewhere. But read
 * what they actually do and the picture inverts: they run {@code AclAccessCheck}
 * over <i>local</i> objects, and everything they need from outside is the current
 * user's identity, roles, groups and ACL aliases. Likewise
 * {@code AclGrantedAccessorServiceImpl} touches only {@code IAclAliasesDao} (a
 * per-service replica) and the user's groups.
 * </p>
 *
 * <p>
 * So the authorization <b>algorithm never moves</b> - it keeps running locally,
 * on local objects. Only the directory moves. Swap the implementation and the same
 * {@code GSecurityServiceImpl} and {@code AclGrantedAccessorServiceImpl} classes
 * serve both worlds unchanged:
 * </p>
 * <ul>
 * <li>{@code MongoSecurityDirectory} - reads the user store directly (heimdall,
 * monolith);</li>
 * <li>{@code RestSecurityDirectory} - calls heimdall
 * ({@code gebo.microservices.security.client}), request-scope cached.</li>
 * </ul>
 *
 * <p>
 * The alternative - reimplementing the ACL algorithm inside a client-proxy - would
 * have meant two copies of the rules that decide who may read what. This has one.
 * </p>
 *
 * Gebo.ai comment agent
 */
public interface IGSecurityDirectory {

	/**
	 * The user with this username.
	 *
	 * @param username the username (the user's email / id)
	 * @return the user, or {@code null} if there is no such user
	 */
	UserInfos findUserByUsername(String username);

	/**
	 * The groups a user belongs to.
	 *
	 * @param username the username
	 * @return the user's groups; empty if none
	 */
	List<UsersGroup> findGroupsOfUser(String username);

	/**
	 * Every group known to the platform. Used for an administrator, who sees them all.
	 *
	 * @return all groups
	 */
	List<UsersGroup> findAllGroups();

	/**
	 * Whether a plaintext password is the one belonging to a user - a
	 * re-authentication check ("confirm your password"), never a login.
	 *
	 * <p>
	 * The password itself is verified <b>where it is stored</b>: no password hash ever
	 * leaves the owning service, and the remote implementation sends the presented
	 * password to be checked rather than pulling the hash back to compare it here.
	 * </p>
	 *
	 * @param username the username
	 * @param rawPassword the presented plaintext password
	 * @return {@code true} if it matches
	 */
	boolean checkPassword(String username, String rawPassword);

	/**
	 * Creates the user if it does not already exist, then returns it either way -
	 * the auto-provisioning counterpart of {@link #findUserByUsername} for the
	 * OAuth2 bearer-token (resource-server) authentication path, mirroring what
	 * {@code GOAuth2UserService}/{@code ReactiveGOAuth2UserService} already do for
	 * the interactive {@code oauth2Login} redirect flow via
	 * {@code IGUsersAdminService.createUserIfNotExists} - except that flow only ever
	 * runs on a service that owns the user store (heimdall/monolith), while a bearer
	 * token is validated on every microservice. This method is the seam that lets
	 * the decision ("should this identity be auto-created?", governed by
	 * {@code ai.gebo.security.loginPolicy == TRUST_EVERY_OAUTH_IDENTITY}) stay with
	 * the caller while the actual write always lands on the one real user store,
	 * exactly like every other method here.
	 *
	 * @param username     the username (the user's email / id)
	 * @param attributes   claims/attributes from the token or OAuth2 userinfo
	 *                     response, for an implementation that can derive something
	 *                     from them. They are deliberately <b>not</b> persisted
	 *                     wholesale - this said "stored as the new user's custom
	 *                     info", which no implementation did, and which would put a
	 *                     token's whole claim set, incidental personal data
	 *                     included, in a document that has no retention policy of
	 *                     its own. Code that wants a provenance record on the user
	 *                     writes a curated one into {@code EditableUser.customInfos}
	 *                     and saves it through
	 *                     {@link IGUsersAdminService#updateUser(ai.gebo.security.model.EditableUser)},
	 *                     which is audited like every other user write
	 * @param authProvider which provider this identity is being provisioned for
	 * @return the existing or newly created user; never {@code null}
	 */
	UserInfos createUserIfNotExists(String username, Map<String, Object> attributes, AuthProvider authProvider);

	/**
	 * The user of an OAuth2 login configuration that carries a permanent id of its
	 * provider: how a person is recognised whatever was renamed at the provider.
	 *
	 * @param oauth2RegistrationId the id of the login configuration the sign-in or the
	 *                             token was validated against
	 * @param oauth2Subject        the permanent id the provider gave the person
	 * @return the user, or {@code null} if no user of that configuration carries the
	 *         id, or if either argument is empty
	 * @throws IllegalStateException if more than one user carries it: which of them
	 *                               the person is cannot be told, and picking one
	 *                               would sign the person in as somebody else
	 */
	UserInfos findUserByOauth2Subject(String oauth2RegistrationId, String oauth2Subject);

	/**
	 * The users that carry an e-mail. The e-mail is not unique, so this answers a
	 * list: none, one or several.
	 *
	 * @param email                the e-mail; compared trimmed and lower-cased, as it
	 *                             is stored
	 * @param oauth2RegistrationId the id of an OAuth2 login configuration, to look only
	 *                             among its users; {@code null} or empty to look among
	 *                             all of them
	 * @return the users found; empty if none, or if the e-mail is empty
	 */
	List<UserInfos> findUsersByEmail(String email, String oauth2RegistrationId);

	/**
	 * How many users an OAuth2 configuration has: the users that carry its id, plus,
	 * when a provider is given, the users of that provider that carry no configuration
	 * id yet. Those were created before users were bound to a configuration and may
	 * belong to any login configuration of their provider, until their next sign-in
	 * binds them.
	 *
	 * @param oauth2RegistrationId the id of the configuration
	 * @param provider             the provider whose unbound users are counted too;
	 *                             {@code null} to count only the users that carry the
	 *                             id
	 * @return the number of users; 0 if the id is empty
	 */
	long countUsersOfOauth2Configuration(String oauth2RegistrationId, AuthProvider provider);
}
