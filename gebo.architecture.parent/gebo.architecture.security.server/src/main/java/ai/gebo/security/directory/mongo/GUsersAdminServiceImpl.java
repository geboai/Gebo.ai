/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.directory.mongo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.acl.AclPrincipalCreatedEvent;
import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.AuthProviderType;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfosImpl;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.repository.UsersGroupRepository;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGeboSystemUserService;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUserAdminHookServiceRepositoryPattern;
import ai.gebo.security.services.IGUserPasswordService;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import ai.gebo.security.services.impl.AclGrantedAccessorServiceImpl;
import lombok.AllArgsConstructor;

/**
 * The {@link IGUsersAdminService} of a service that <b>owns</b> the user store: it
 * reads/writes Mongo directly. This is heimdall and the monolith.
 *
 * <p>
 * <b>It lives in its own module, and that is the whole mechanism</b> - the same
 * reasoning as {@link MongoSecurityDirectory}. A service that does not own the user
 * store depends on {@code gebo.microservices.security.client} and gets
 * {@code RestUsersAdminService} instead (proxying to heimdall's
 * {@code UsersAdminClusterController}); a service that owns it depends on this
 * module. This class deliberately does NOT live in {@code gebo.architecture.security}
 * (a transitive dependency of virtually everything): shipped there, it would always
 * be present, would always win the {@code @ConditionalOnMissingBean} race, and the
 * remote implementation could never activate anywhere.
 * </p>
 *
 * <h2>Auditing</h2>
 * <p>
 * Every write here emits a {@code userAdministration} security event through
 * {@link IGSecurityAuditLoggerService}, on the dedicated Wazuh-ingested
 * "security-log" appender. This is the <b>store-level</b> tier: it fires no matter
 * which door the write came through - the admin UI ({@code UsersAdminController}),
 * heimdall's cluster surface ({@code UsersAdminClusterController}), the installation
 * bootstrap ({@code GeboFastInstallationSetupService}), the password-reset workflow,
 * or OAuth2 auto-provisioning - several of which have no controller instrumentation
 * of their own. The controller-level events that do exist stay: they record the
 * caller's <i>intent</i> (and outcomes the service never sees, such as an admin who
 * failed to confirm their own password), and correlate to these by
 * {@code correlationId}. That two-tier shape is the one already established for
 * {@code userAutoProvision}.
 * </p>
 *
 * <p>
 * Events carry the identity acted upon in {@code resourceId} and the security-relevant
 * shape of the change in {@code details} - roles, disabled flag, auth provider, group
 * membership size, and for updates the previous values, so a privilege escalation is
 * visible in the log itself rather than only by diffing the database. <b>No password
 * or secret material is ever put in an event.</b>
 * </p>
 *
 * Gebo.ai comment agent
 */
@AllArgsConstructor
public class GUsersAdminServiceImpl implements IGUsersAdminService {
	private final Logger LOGGER = LoggerFactory.getLogger(getClass());

	final UserRepository userRepo; // Repository for user-related database operations

	final UsersGroupRepository groupsRepo; // Repository for groups-related database operations

	// Passwords do not live in the user document any more: they are USERNAME_PASSWORD
	// secrets under "user:<username>". See IGUserPasswordService.
	final IGUserPasswordService userPasswordService;
	final AclGrantedAccessorServiceImpl grantedAccessorService;
	final IAclAliasesDao aclAliasesDao;
	final IGeboSystemUserService systemUserService;
	final IGSecurityAuditLoggerService securityAuditLoggerService;
	// Read to check the login configuration a single sign-on user is bound to. The dao,
	// not IGOauth2ConfigurationService: that service asks the directory how many users
	// a configuration has, and the two would depend on each other.
	final IGOauth2RuntimeConfigurationDao oauth2RuntimeConfigurationDao;
	// Every IGUserAdminHookService of the application: told of each user and group
	// change once it is stored and audited. A hook that fails is logged by the
	// repository pattern and changes nothing here.
	final IGUserAdminHookServiceRepositoryPattern userAdminHooks;
	// Tells the application that a user or a group now exists; may be null (nobody is told).
	final ApplicationEventPublisher eventPublisher;
	// Writes the code of a new group and keeps its creation data, as for the other entities.
	final IGPersistentObjectManager persistentObjectManager;

	/** {@code resourceType} of the events raised for a user identity. */
	private static final String RESOURCE_TYPE_USER = "user";

	/** {@code resourceType} of the events raised for a users group. */
	private static final String RESOURCE_TYPE_GROUP = "usersGroup";

	/**
	 * Fills in and emits an audit event.
	 *
	 * <p>
	 * Takes an already-created {@link SecurityEvent} and never calls
	 * {@code newSecurityEvent()} itself, so the caller-stack that
	 * {@code newSecurityEvent()} captures points at the real service method rather
	 * than at this shared helper - the same rule {@code UsersAdminController} follows.
	 * </p>
	 */
	private void logAdminEvent(SecurityEvent event, String action, String resourceType, String resourceId,
			String outcome) {
		event.setEventType(SecurityAuditTaxonomy.EventType.USER_ADMINISTRATION);
		event.setCategory(SecurityAuditTaxonomy.Category.USER_ADMINISTRATION);
		event.setAction(action);
		event.setResourceType(resourceType);
		event.setResourceId(resourceId);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}

	/**
	 * The security-relevant shape of a user, for an event's {@code details}: what it
	 * can do (roles), whether it can be used at all (disabled), and how it
	 * authenticates. Never the password.
	 */
	private static void describeUser(SecurityEvent event, String prefix, List<String> roles, Boolean disabled,
			Object authProvider) {
		event.getDetails().put(prefix + "Roles", roles == null ? List.of() : new ArrayList<>(roles));
		event.getDetails().put(prefix + "Disabled", disabled);
		event.getDetails().put(prefix + "AuthProvider", authProvider == null ? null : authProvider.toString());
	}

	/**
	 * Gives a user of an OAuth2 provider that carries no login configuration the only
	 * one its provider has, if it has exactly one: then there is nothing to choose, and
	 * the sign-in will run through that one. With none or several the user is left as
	 * it is, and {@link #checkLoginConfiguration} decides. A configuration the user
	 * already carries is never replaced.
	 */
	private void fillSoleLoginConfiguration(User user, SecurityEvent event) {
		AuthProvider provider = user.getProvider();
		if (provider == null || provider.getType() != AuthProviderType.OAUTH2
				|| (user.getOauth2RegistrationId() != null && !user.getOauth2RegistrationId().isBlank()))
			return;
		List<Oauth2RuntimeConfiguration> logins = oauth2RuntimeConfigurationDao.findByProviderAndConfigurationType(
				provider, Oauth2ConfigurationType.AUTHENTICATION);
		if (logins == null || logins.size() != 1 || logins.get(0).getRegistrationId() == null)
			return;
		user.setOauth2RegistrationId(logins.get(0).getRegistrationId().trim());
		event.getDetails().put("oauth2RegistrationIdFilled", true);
	}

	/**
	 * Checks the OAuth2 login configuration a user is bound to, against the way the
	 * user authenticates.
	 *
	 * <p>
	 * A user that signs in through an OAuth2 provider belongs to one login
	 * configuration: the sign-in looks for its user among those of the configuration
	 * it ran through, so a user bound to none, to one that does not exist, to one that
	 * is not for logins or to one of another provider could never be found by it. A
	 * local or LDAP user signs in through no configuration, and a reference to one
	 * would count it among that configuration's users for nothing.
	 * </p>
	 *
	 * @throws IllegalStateException if the reference is missing, wrong, or there where
	 *                               none belongs
	 */
	private void checkLoginConfiguration(AuthProvider provider, String oauth2RegistrationId) {
		boolean signsInByOauth2 = provider != null && provider.getType() == AuthProviderType.OAUTH2;
		if (!signsInByOauth2) {
			if (oauth2RegistrationId != null)
				throw new IllegalStateException("A user of the authentication provider " + provider
						+ " signs in through no oauth2 login configuration: its oauth2RegistrationId must be empty");
			return;
		}
		if (oauth2RegistrationId == null)
			throw new IllegalStateException("A user of the authentication provider " + provider
					+ " needs the oauth2 login configuration it signs in through (oauth2RegistrationId)");
		Oauth2RuntimeConfiguration configuration = oauth2RuntimeConfigurationDao.findByCode(oauth2RegistrationId);
		if (configuration == null)
			throw new IllegalStateException("The oauth2 configuration " + oauth2RegistrationId + " does not exist");
		if (configuration.getConfigurationType() != Oauth2ConfigurationType.AUTHENTICATION)
			throw new IllegalStateException(
					"The oauth2 configuration " + oauth2RegistrationId + " is not a login configuration");
		if (configuration.getProvider() != provider)
			throw new IllegalStateException("The oauth2 configuration " + oauth2RegistrationId
					+ " is of the authentication provider " + configuration.getProvider() + ", the user of "
					+ provider);
	}

	/**
	 * The security-relevant shape of a group: its membership, which is what grants
	 * whatever the group is granted.
	 */
	private static void describeGroup(SecurityEvent event, String prefix, UsersGroup group) {
		List<String> members = group == null || group.getUserIds() == null ? List.of() : group.getUserIds();
		event.getDetails().put(prefix + "MembersCount", members.size());
		event.getDetails().put(prefix + "Members", new ArrayList<>(members));
	}

	/**
	 * Inserts a new user into the database after validating uniqueness and
	 * password.
	 *
	 * @param user     The user details to insert.
	 * @param password The plaintext password of the user.
	 * @return An EditableUser object representing the newly created user.
	 * @throws IllegalStateException if the user already exists or the password is
	 *                               invalid.
	 */
	@Override
	public EditableUser insertUser(EditableUser user, String password) {
		// Opened before the reserved-identity guard below, so that an attempt to create
		// the system user is itself audited (as DENIED) rather than only rejected.
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		return insertUser(event, user, password, true);
	}

	/**
	 * The insert itself, for the two callers that reach it: an administrator
	 * ({@link #insertUser(EditableUser, String)}) and the automatic onboarding of a
	 * single sign-on identity ({@link #createUserIfNotExists}).
	 *
	 * @param event           the audit event of this insert, opened by the caller so
	 *                        that its caller-stack starts at the method that was asked
	 * @param byAdministrator whether the user comes from an administrator, who may
	 *                        not write a permanent id: the onboarding of a person who
	 *                        signed in writes the one the provider gave
	 */
	private EditableUser insertUser(SecurityEvent event, EditableUser user, String password,
			boolean byAdministrator) {
		String username = user != null ? user.getUsername() : null;
		if (user != null) {
			describeUser(event, "new", user.getRoles(), user.getDisabled(), user.getAuthProvider());
			event.getDetails().put("newOauth2RegistrationId", user.getOauth2RegistrationId());
		}
		// The system identity is virtual: it is defined by configuration, has no Mongo
		// document, and must never acquire one - a persisted row would shadow the
		// configured identity (and could be given a real, loginable password, turning
		// the platform's own ADMIN account into one a human can sign in as).
		//
		// This is the single chokepoint for user creation: createUserIfNotExists()
		// delegates here, and that is the hook OAuth2 login auto-provisions through. So
		// guarding here closes BOTH doors - admin creation and federation - at once.
		if (systemUserService.isSystemUser(username)) {
			event.getDetails().put("reason", "reservedSystemIdentity");
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_INSERT, RESOURCE_TYPE_USER, username,
					SecurityAuditTaxonomy.Outcome.DENIED);
			throw new IllegalStateException(
					"The user " + systemUserService.getUsername() + " is the reserved Gebo.ai system identity "
							+ "and cannot be created; it is defined by ai.gebo.security.system-user");
		}
		try {
			Optional<User> alreadyCheck = userRepo.findById(username);
			if (alreadyCheck.isPresent())
				throw new IllegalStateException("Already existing user");
			User u = new User();
			u.assignValues(user);
			// A user with no authentication provider could never sign in (the local login
			// takes AuthProvider.local users only, a federated one its own provider's), and
			// the admin operations that validate the user they are given (update, delete)
			// refuse it as it is stored. Checked before anything is written, so a refusal
			// leaves no password secret behind.
			if (u.getProvider() == null) {
				LOGGER.debug("insertUser refused for " + username + ": no authentication provider");
				throw new IllegalStateException("A user needs an authentication provider");
			}
			fillSoleLoginConfiguration(u, event);
			// Checked here too, before anything is written, and for the automatic onboarding
			// as for an administrator: the sign-in knows which configuration it ran through.
			checkLoginConfiguration(u.getProvider(), u.getOauth2RegistrationId());
			// The permanent id is what the provider said of a person who signed in. Typed
			// by hand it would bind the account to whoever holds that id at the provider.
			if (byAdministrator && u.getOauth2Subject() != null)
				throw new IllegalStateException(
						"The permanent id of a user (oauth2Subject) is written by a sign-in only");
			if (password == null || password.trim().length() == 0) {
				if (u.getProvider().getType() == AuthProviderType.LOCAL_JWT)
					throw new IllegalStateException("Empty password forbidden");
				// A user that signs in at an OAuth2 provider or at LDAP has no password here,
				// and the form that inserts one asks for none. The store still wants a secret
				// per user: a random one nobody knows, as the automatic onboarding writes. It
				// opens nothing, the local login admits users of the local provider only.
				password = UUID.randomUUID().toString();
			}
			// Written BEFORE the user row, and keyed on the username assignValues just
			// normalised. The two stores cannot be updated atomically, so the order is chosen
			// for which half is safe to have on its own: a password secret with no user is
			// inert (nothing can log in as a user that does not exist, and a retry overwrites
			// it), whereas a user row with no password would be an account nobody - including
			// its owner - could ever authenticate as.
			try {
				userPasswordService.storePassword(u.getUsername(), password);
			} catch (GeboCryptSecretException e) {
				throw new IllegalStateException("Cannot store the password of user " + u.getUsername(), e);
			}
			EditableUser out = new EditableUser(u = userRepo.insert(u));
			addMissingAclAliases(grantedAccessorService.getUniqueId(new UserInfosImpl(u)));
			tellItNowExists(grantedAccessorService.getUniqueId(new UserInfosImpl(u)));
			// The persisted username, not the one asked for: assignValues lower-cases it, and
			// the persisted form is what every later event about this identity will carry.
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_INSERT, RESOURCE_TYPE_USER, u.getUsername(),
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			// The single chokepoint of user creation (see above), so the hooks hear of the
			// users an administrator creates and of those a first sign-in onboards alike.
			userAdminHooks.notifyUserCreated(UserInfos.of(u));
			return out;
		} catch (RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_INSERT, RESOURCE_TYPE_USER, username,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Updates the information of an existing user.
	 *
	 * @param user The user details to update.
	 * @return An EditableUser object representing the updated user.
	 * @throws RuntimeException if the user does not exist.
	 */
	@Override
	public EditableUser updateUser(EditableUser user) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		String username = user != null ? user.getUsername() : null;
		try {
			Optional<User> u = userRepo.findById(username);
			if (u.isEmpty())
				throw new RuntimeException("Non existent user");
			User usr = u.get();
			// Captured before assignValues overwrites them: a grant of ADMIN, or the
			// re-enabling of a disabled account, is the most security-relevant thing this
			// method can do, and it is only visible as a *difference*.
			List<String> previousRoles = usr.getRoles() == null ? List.of() : new ArrayList<>(usr.getRoles());
			Boolean previousDisabled = usr.getDisabled();
			AuthProvider previousProvider = usr.getProvider();
			String previousRegistrationId = usr.getOauth2RegistrationId();
			String previousSubject = usr.getOauth2Subject();
			usr.assignValues(user);
			fillSoleLoginConfiguration(usr, event);
			event.getDetails().put("previousOauth2RegistrationId", previousRegistrationId);
			event.getDetails().put("newOauth2RegistrationId", usr.getOauth2RegistrationId());
			// Also for a single sign-on user stored before users were bound to a
			// configuration: saving it is when it gets one.
			checkLoginConfiguration(usr.getProvider(), usr.getOauth2RegistrationId());
			// Only a sign-in writes the permanent id. What comes back here is the one that
			// was read, or none: an administrator clears it to let in again a person the
			// provider now knows under another id, and never chooses it.
			if (usr.getOauth2Subject() != null && !usr.getOauth2Subject().equals(previousSubject))
				throw new IllegalStateException(
						"The permanent id of a user (oauth2Subject) is written by a sign-in only: it can be cleared, not set");
			// A permanent id is one of a configuration's provider. Moved to another
			// configuration, or to none, the user would carry an id that means nothing
			// there: the next sign-in writes the right one.
			if (!Objects.equals(previousRegistrationId, usr.getOauth2RegistrationId()))
				usr.setOauth2Subject(null);
			event.getDetails().put("oauth2SubjectCleared", previousSubject != null && usr.getOauth2Subject() == null);
			User saved = userRepo.save(usr);
			EditableUser out = new EditableUser(saved);
			describeUser(event, "previous", previousRoles, previousDisabled, previousProvider);
			describeUser(event, "new", usr.getRoles(), usr.getDisabled(), usr.getProvider());
			event.getDetails().put("rolesChanged",
					!Objects.equals(previousRoles, usr.getRoles() == null ? List.of() : usr.getRoles()));
			event.getDetails().put("disabledChanged", !Objects.equals(previousDisabled, usr.getDisabled()));
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_UPDATE, RESOURCE_TYPE_USER, usr.getUsername(),
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			// A change that turns an enabled user into a disabled one is a disablement;
			// every other change, re-enabling included, a modification.
			if (!Boolean.TRUE.equals(previousDisabled) && Boolean.TRUE.equals(saved.getDisabled()))
				userAdminHooks.notifyUserDisabled(UserInfos.of(saved));
			else
				userAdminHooks.notifyUserModified(UserInfos.of(saved));
			return out;
		} catch (RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_UPDATE, RESOURCE_TYPE_USER, username,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Deletes a user from the database.
	 *
	 * @param user The user to delete.
	 */
	@Override
	public void deleteUser(EditableUser user) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		String username = user != null ? user.getUsername() : null;
		if (user != null)
			describeUser(event, "deleted", user.getRoles(), user.getDisabled(), user.getAuthProvider());
		try {
			userRepo.deleteById(username);
			// The password outlives the user document unless it is deleted too - it is in a
			// different store. Done after the row so a failure here leaves an orphan secret
			// (inert: no user, no login) rather than a live account with no password.
			try {
				userPasswordService.deletePassword(username);
			} catch (GeboCryptSecretException e) {
				throw new IllegalStateException("Cannot delete the password of user " + username, e);
			}
			// The ACL aliases go with the user. They are keyed by the username only, so a
			// later account given the same name would find them and take every grant made to
			// this one. Grants already recorded on resources keep the removed alias ids,
			// which match nobody from now on. After the row, as the password: a failure
			// leaves aliases with no user (the earlier state), never a user with none.
			event.getDetails().put("aclAliasesRemoved", removeAclAliases(userAclUniqueId(username)));
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_DELETE, RESOURCE_TYPE_USER, username,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			userAdminHooks.notifyUserDeleted(username);
		} catch (RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_DELETE, RESOURCE_TYPE_USER, username,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Inserts a new user group into the database. A group without a code is given one
	 * by the persistence manager, as every other entity; one that comes with its code
	 * keeps it, as the groups a single sign-on creates do.
	 *
	 * @param group The group details to insert.
	 * @return The newly created UsersGroup object.
	 */
	@Override
	public UsersGroup insertGroup(UsersGroup group) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		String code = group != null ? group.getCode() : null;
		describeGroup(event, "new", group);
		try {
			group = group != null && (code == null || code.isBlank()) ? insertWithGeneratedCode(group)
					: groupsRepo.insert(group);
			addMissingAclAliases(grantedAccessorService.getUniqueId(group));
			tellItNowExists(grantedAccessorService.getUniqueId(group));
			logAdminEvent(event, SecurityAuditTaxonomy.Action.GROUP_INSERT, RESOURCE_TYPE_GROUP, group.getCode(),
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			userAdminHooks.notifyGroupCreated(group);
			return group;
		} catch (RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			logAdminEvent(event, SecurityAuditTaxonomy.Action.GROUP_INSERT, RESOURCE_TYPE_GROUP, code,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/** Stores a new group through the persistence manager, which writes its code. */
	private UsersGroup insertWithGeneratedCode(UsersGroup group) {
		group.setCode(null);
		try {
			return persistentObjectManager.insert(group);
		} catch (GeboPersistenceException e) {
			throw new IllegalStateException("The users group cannot be inserted: " + e.getMessage(), e);
		}
	}

	/**
	 * Updates the information of an existing user group.
	 *
	 * @param group The group details to update.
	 * @return The updated UsersGroup object.
	 */
	@Override
	public UsersGroup updateGroup(UsersGroup group) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		String code = group != null ? group.getCode() : null;
		try {
			// An extra read on a cold admin path, in exchange for the membership *delta*
			// being in the log: a group is an ACL principal, so who was added to (or
			// dropped from) it is the change that matters, and save() overwrites it.
			Optional<UsersGroup> previous = code == null ? Optional.empty() : groupsRepo.findById(code);
			describeGroup(event, "previous", previous.orElse(null));
			describeGroup(event, "new", group);
			// As for a user: an unknown code is refused, the save would create a group
			// without its ACL aliases.
			if (previous.isEmpty())
				throw new RuntimeException("Non existent group");
			event.getDetails().put("created", previous.isEmpty());
			// keeps who created the group and when, which an editor does not send back
			UsersGroup saved = persistentObjectManager.update(group);
			logAdminEvent(event, SecurityAuditTaxonomy.Action.GROUP_UPDATE, RESOURCE_TYPE_GROUP, code,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			userAdminHooks.notifyGroupModified(saved);
			return saved;
		} catch (GeboPersistenceException | RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			logAdminEvent(event, SecurityAuditTaxonomy.Action.GROUP_UPDATE, RESOURCE_TYPE_GROUP, code,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e instanceof RuntimeException unchecked ? unchecked
					: new IllegalStateException("The users group cannot be updated: " + e.getMessage(), e);
		}
	}

	/**
	 * Deletes a user group from the database.
	 *
	 * @param group The group to delete.
	 */
	@Override
	public void deleteGroup(UsersGroup group) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		String code = group != null ? group.getCode() : null;
		describeGroup(event, "deleted", group);
		try {
			groupsRepo.delete(group);
			// As for a user: a later group given the same code would take this one's grants.
			event.getDetails().put("aclAliasesRemoved", removeAclAliases(grantedAccessorService.getUniqueId(group)));
			logAdminEvent(event, SecurityAuditTaxonomy.Action.GROUP_DELETE, RESOURCE_TYPE_GROUP, code,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			userAdminHooks.notifyGroupDeleted(code);
		} catch (RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			logAdminEvent(event, SecurityAuditTaxonomy.Action.GROUP_DELETE, RESOURCE_TYPE_GROUP, code,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/** The ACL identity a username is granted under, as the insert registers it. */
	private String userAclUniqueId(String username) {
		UserInfosImpl infos = new UserInfosImpl();
		infos.setUsername(username);
		return grantedAccessorService.getUniqueId(infos);
	}

	/**
	 * Registers the ACL aliases an identity lacks, one per grant type. One already
	 * registered is kept, not doubled: Enterprise registers the aliases of a person its
	 * imported ACLs name before that person has an account here.
	 *
	 * @return how many were added
	 */
	private int addMissingAclAliases(String aclUniqueId) {
		int added = 0;
		for (AclGrantType aclGrantType : AclGrantType.values()) {
			GAclEntry entry = new GAclEntry(aclUniqueId, aclGrantType);
			if (aclAliasesDao.findAlias(entry) == null) {
				aclAliasesDao.addAcl(entry);
				added++;
				if (LOGGER.isTraceEnabled())
					LOGGER.trace("Registered the " + aclGrantType + " ACL alias of " + aclUniqueId);
			}
		}
		if (LOGGER.isDebugEnabled())
			LOGGER.debug("ACL aliases of " + aclUniqueId + ": " + added + " missing one(s) registered");
		return added;
	}

	/**
	 * Tells the application that a user or a group was created, so that what names
	 * it and waited for it (a record declared in the configuration) grants it now.
	 * A listener that fails does not undo the creation.
	 */
	private void tellItNowExists(String aclUniqueId) {
		if (eventPublisher == null) {
			LOGGER.debug("No event publisher: nobody is told that " + aclUniqueId + " now exists");
			return;
		}
		try {
			if (LOGGER.isDebugEnabled())
				LOGGER.debug("Telling the application that " + aclUniqueId + " now exists");
			eventPublisher.publishEvent(new AclPrincipalCreatedEvent(aclUniqueId));
		} catch (RuntimeException e) {
			LOGGER.error("What waited for " + aclUniqueId + " to exist could not be granted to it now;"
					+ " it will be at the next start", e);
		}
	}

	/**
	 * Removes every ACL alias registered for an identity, whatever its grant type.
	 *
	 * @return how many were removed
	 */
	private int removeAclAliases(String aclUniqueId) {
		List<Integer> aliases = aclAliasesDao.findAliasesByAclGrantedUniqueId(aclUniqueId);
		int removed = 0;
		if (aliases != null) {
			for (Integer alias : aliases) {
				if (alias != null) {
					aclAliasesDao.removeAcl(alias);
					removed++;
				}
			}
		}
		return removed;
	}

	/**
	 * Finds users by query-by-example, supporting pagination.
	 *
	 * @param qbe      The example user to search for.
	 * @param pageable The pagination information.
	 * @return A pageable list of users matching the example.
	 */
	@Override
	public Page<UserInfos> findUserByQbe(User qbe, Pageable pageable) {
		return userRepo.findBy(Example.of(qbe), pageable);
	}

	/**
	 * Finds user groups by query-by-example, supporting pagination.
	 *
	 * @param qbe      The example group to search for.
	 * @param pageable The pagination information.
	 * @return A pageable list of groups matching the example.
	 */
	@Override
	public Page<UsersGroup> findUsersGroupByQbe(UsersGroup qbe, Pageable pageable) {
		return groupsRepo.findBy(Example.of(qbe), pageable);
	}

	/**
	 * Finds a user by their username.
	 *
	 * @param email The username of the user to find.
	 * @return An EditableUser if found, otherwise null.
	 */
	@Override
	public EditableUser findUserByUsername(String email) {
		Optional<User> u = userRepo.findById(email);
		if (u.isPresent())
			return new EditableUser(u.get());
		return null;
	}

	/**
	 * Finds a group by its code.
	 *
	 * @param code The code of the group to find.
	 * @return The UsersGroup if found, otherwise null.
	 */
	@Override
	public UsersGroup findGroupByCode(String code) {
		Optional<UsersGroup> grOptional = groupsRepo.findById(code);
		if (grOptional.isPresent())
			return grOptional.get();
		return null;
	}

	/**
	 * Retrieves all the user groups from the database.
	 *
	 * @return A list of all UsersGroup objects.
	 */
	@Override
	public List<UsersGroup> getAllGroups() {
		return groupsRepo.findAll();
	}

	/**
	 * Retrieves all users from the database and converts them into UserInfos.
	 *
	 * @return A list of UserInfos representing all users.
	 */
	@Override
	public List<UserInfos> getAllUsers() {
		return new ArrayList<UserInfos>(userRepo.findAll().stream().map(x -> {
			return new UserInfosImpl(x);
		}).toList());
	}

	/**
	 * The automatic onboarding of a person who signed in through an OAuth2 login
	 * configuration, from the browser login or from a provider's token presented to
	 * the API - reached locally when this service owns the user store, or remotely via
	 * {@code UsersAdminClusterController} when a peer microservice's
	 * {@code RestUsersAdminService} calls it. Audited with its own
	 * {@code userAutoProvision} action - distinct from the {@code userInsert} that
	 * {@link #insertUser} raises when this decides to create - so that the log
	 * distinguishes "an unknown federated identity was let in" from "an administrator
	 * created an account", even though the first produces the second.
	 */
	@Override
	public void createUserIfNotExists(Oauth2UserIdentity identity) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		String username = identity != null ? identity.getUsername() : null;
		event.setEventType(SecurityAuditTaxonomy.EventType.USER_ADMINISTRATION);
		event.setCategory(SecurityAuditTaxonomy.Category.USER_ADMINISTRATION);
		event.setAction(SecurityAuditTaxonomy.Action.USER_AUTO_PROVISION);
		event.setResourceId(username);
		try {
			if (username == null)
				throw new IllegalStateException("An identity with no username cannot become a user");
			EditableUser user = this.findUserByUsername(username);
			if (user == null) {
				user = new EditableUser();
				user.setUsername(username);
				user.setRoles(List.of("USER"));
				user.setDisabled(false);
				user.setAuthProvider(identity.getProvider());
				user.setOauth2RegistrationId(identity.getOauth2RegistrationId());
				user.setOauth2Subject(identity.getOauth2Subject());
				user.setEmail(identity.getEmail());
				// Not as an administrator: the permanent id is the one the provider gave the
				// person who signed in. The login configuration is checked as for anyone.
				this.insertUser(securityAuditLoggerService.newSecurityEvent(), user, UUID.randomUUID().toString(),
						false);
				event.getDetails().put("created", true);
			} else {
				event.getDetails().put("created", false);
				// A sign-up interrupted after the user row was written left the user without
				// some or all of its ACL aliases, and nothing else would ever add them.
				int aclAliasesAdded = addMissingAclAliases(userAclUniqueId(user.getUsername()));
				if (aclAliasesAdded > 0)
					event.getDetails().put("aclAliasesAdded", aclAliasesAdded);
			}
			event.setOutcome(SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException e) {
			event.setOutcome(SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		} finally {
			securityAuditLoggerService.log(event);
		}
	}

	/**
	 * Writes on an existing user what a sign-in learned. See the interface for what it
	 * never replaces.
	 *
	 * <p>
	 * It is audited as {@code userOauth2IdentityRecord} when it writes or refuses,
	 * with which of the three fields were written; the permanent id itself is not put
	 * in the event. A call that finds nothing to write is every later sign-in of the
	 * same person, and leaves no event.
	 * </p>
	 *
	 * <p>
	 * It also registers the ACL aliases the user lacks, one per grant type, whatever
	 * the login policy: the count goes in the event as {@code aclAliasesAdded}, in an
	 * event of its own when nothing else was written.
	 * </p>
	 */
	@Override
	public EditableUser recordOauth2Identity(Oauth2UserIdentity identity) {
		String username = identity != null ? identity.getUsername() : null;
		try {
			if (username == null)
				throw new IllegalStateException("An identity with no username cannot be recorded");
			Optional<User> stored = userRepo.findById(username);
			if (stored.isEmpty())
				throw new IllegalStateException("Non existent user");
			User usr = stored.get();
			if (usr.getProvider() != identity.getProvider())
				throw new IllegalStateException("The user is of the authentication provider " + usr.getProvider()
						+ ", the sign-in of " + identity.getProvider());
			String registrationId = identity.getOauth2RegistrationId();
			String subject = identity.getOauth2Subject();
			// The resolver refused these two before the sign-in was accepted. Checked
			// again where the write is, so that no caller can rebind an account.
			// Only a configuration the user carries binds it: none, or an empty one, is what a
			// user stored before users were bound to a configuration has, and this sign-in
			// gives it one.
			boolean bound = usr.getOauth2RegistrationId() != null && !usr.getOauth2RegistrationId().isBlank();
			if (bound && !usr.getOauth2RegistrationId().equals(registrationId))
				throw new IllegalStateException(
						"The user belongs to the oauth2 login configuration " + usr.getOauth2RegistrationId());
			if (usr.getOauth2Subject() != null && subject != null && !usr.getOauth2Subject().equals(subject))
				throw new IllegalStateException("The user carries another permanent id (oauth2Subject)");
			boolean registrationIdRecorded = !bound;
			if (registrationIdRecorded)
				checkLoginConfiguration(usr.getProvider(), registrationId);
			boolean subjectRecorded = usr.getOauth2Subject() == null && subject != null;
			// A sign-in that carries no e-mail says nothing of the stored one.
			boolean emailChanged = identity.getEmail() != null && !identity.getEmail().equals(usr.getEmail());
			// Every OAuth2 sign-in of an existing user comes through here, under every login
			// policy and whichever sync handler runs: the policies that admit only existing
			// users never reach createUserIfNotExists, which repairs them too. So a user left
			// without some of its ACL aliases (a sign-up interrupted after the user row) gets
			// them back here. After every refusal above: a refused sign-in registers nothing.
			int aclAliasesAdded = addMissingAclAliases(userAclUniqueId(usr.getUsername()));
			if (!registrationIdRecorded && !subjectRecorded && !emailChanged) {
				if (aclAliasesAdded > 0) {
					SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
					event.getDetails().put("aclAliasesAdded", aclAliasesAdded);
					logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD, RESOURCE_TYPE_USER,
							usr.getUsername(), SecurityAuditTaxonomy.Outcome.SUCCESS);
				}
				return new EditableUser(usr);
			}
			if (registrationIdRecorded)
				usr.setOauth2RegistrationId(registrationId);
			if (subjectRecorded)
				usr.setOauth2Subject(subject);
			if (emailChanged)
				usr.setEmail(identity.getEmail());
			User saved = userRepo.save(usr);
			EditableUser out = new EditableUser(saved);
			SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
			event.getDetails().put("oauth2RegistrationId", usr.getOauth2RegistrationId());
			event.getDetails().put("oauth2RegistrationIdRecorded", registrationIdRecorded);
			event.getDetails().put("oauth2SubjectRecorded", subjectRecorded);
			event.getDetails().put("emailChanged", emailChanged);
			if (aclAliasesAdded > 0)
				event.getDetails().put("aclAliasesAdded", aclAliasesAdded);
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD, RESOURCE_TYPE_USER,
					usr.getUsername(), SecurityAuditTaxonomy.Outcome.SUCCESS);
			// The sign-in changed what is stored of the user (its login configuration,
			// permanent id or e-mail).
			userAdminHooks.notifyUserModified(UserInfos.of(saved));
			return out;
		} catch (RuntimeException e) {
			SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
			event.getDetails().put("oauth2RegistrationId", identity != null ? identity.getOauth2RegistrationId() : null);
			event.getDetails().put("error", e.getMessage());
			logAdminEvent(event, SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD, RESOURCE_TYPE_USER,
					username, SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Sets another account's password.
	 *
	 * <p>
	 * The actual write to the secret store is audited one tier down, by
	 * {@code IGUserPasswordService} ({@code passwordSecretStore}). What is audited
	 * <b>here</b> is the case that tier never sees: a change asked for on a username
	 * that does not exist, which this method deliberately swallows. Silently doing
	 * nothing is fine for the caller; silently leaving no trace is not, because a run
	 * of such calls is what username enumeration through this endpoint looks like.
	 * </p>
	 */
	@Override
	public void changePassword(String username, String password) throws GeboCryptSecretException {

		Optional<User> user = this.userRepo.findById(username);
		if (user.isPresent()) {
			// The persisted username, not the one asked for: it is what the secret's context
			// code was built from.
			userPasswordService.storePassword(user.get().getUsername(), password);
		} else {
			SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
			event.getDetails().put("reason", "unknownUser");
			logAdminEvent(event, SecurityAuditTaxonomy.Action.PASSWORD_CHANGE_ADMIN, RESOURCE_TYPE_USER, username,
					SecurityAuditTaxonomy.Outcome.FAILURE);
		}

	}

	@Override
	public Page<UserInfos> findUserByQbe(EditableUser qbe, Pageable pageable) {
		return this.userRepo.findByQbe(qbe, pageable);
	}

	@Override
	public EditableUser findUserByOauth2Subject(String oauth2RegistrationId, String oauth2Subject) {
		User user = UserLookups.byOauth2Subject(userRepo, oauth2RegistrationId, oauth2Subject);
		return user != null ? new EditableUser(user) : null;
	}

	@Override
	public List<EditableUser> findUsersByEmail(String email, String oauth2RegistrationId) {
		return UserLookups.byEmail(userRepo, email, oauth2RegistrationId).stream().map(EditableUser::new).toList();
	}

	@Override
	public long countUsersOfOauth2Configuration(String oauth2RegistrationId, AuthProvider provider) {
		return userRepo.countUsersOfOauth2Configuration(oauth2RegistrationId, provider);
	}

}
