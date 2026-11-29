/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.controller;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.model.UserInfosImpl;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityDirectory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;

/**
 * The security <b>directory</b> exposed to the other microservices of the
 * cluster: who the users are, which groups they are in, and whether a password is
 * theirs.
 *
 * <p>
 * This is the entire server-proxy for security, and that is the point. The
 * authorization <i>algorithm</i> never crosses the network - every service runs it
 * locally over its own objects, against a locally replicated
 * {@code IAclAliasesDao} - so the only thing heimdall has to answer is the
 * directory. A REST mirror of {@code IGSecurityService} would have been impossible
 * anyway: 9 of its 16 methods take the caller's own entity graphs.
 * </p>
 *
 * <p>
 * Reachable only from a microservice currently registered in service discovery -
 * every method checks {@link ClusterParticipantsGuard#check}, explicitly, first
 * line - never from the edge.
 * </p>
 *
 * <p>
 * A plain {@code @RestController}: this module is only ever a dependency of the
 * service that owns the directory (heimdall), so component-scan discovery is
 * already scoped correctly by Maven, and there is no separate guard bean whose
 * presence needs to stay atomic with this one's - the guard is inline, in every
 * method body, below.
 * </p>
 *
 * Gebo.ai comment agent
 */
@RestController
@ConditionalOnProperty(prefix = "ai.gebo.security.cluster", name = "enabled", havingValue = "true",
		matchIfMissing = true)
@RequestMapping("${ai.gebo.security.cluster.base-path:api/cluster/SecurityController}")
public class SecurityDirectoryClusterController {

	private final IGSecurityDirectory directory;
	private final GeboClusterParticipants participants;

	public SecurityDirectoryClusterController(IGSecurityDirectory directory, GeboClusterParticipants participants) {
		this.directory = directory;
		this.participants = participants;
	}

	/**
	 * @param username the username
	 * @return the user, or {@code null} (HTTP 200, empty body) if unknown - the same
	 *         contract the local directory has
	 */
	@GetMapping(value = "findUserByUsername", produces = MediaType.APPLICATION_JSON_VALUE)
	public UserInfosImpl infrastructureFindUserByUsername(@RequestParam("username") String username, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		UserInfos user = directory.findUserByUsername(username);
		// UserInfos is an interface; the wire needs the concrete carrier.
		return user == null ? null : toImpl(user);
	}

	@GetMapping(value = "findGroupsOfUser", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<UsersGroup> infrastructureFindGroupsOfUser(@RequestParam("username") String username, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return directory.findGroupsOfUser(username);
	}

	@GetMapping(value = "findAllGroups", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<UsersGroup> infrastructureFindAllGroups(HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return directory.findAllGroups();
	}

	/**
	 * Verifies a password <b>here</b>, where the hash lives.
	 *
	 * <p>
	 * The presented password is sent to be checked; the stored hash is never returned,
	 * so no password hash ever leaves this service. It is a POST because the secret
	 * belongs in a body, not in a query string that lands in access logs.
	 * </p>
	 *
	 * @param checkRequest the username and the presented plaintext password
	 * @return whether it matches
	 */
	@PostMapping(value = "checkPassword", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public boolean infrastructureCheckPassword(@RequestBody @NotNull CheckPasswordRequest checkRequest, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return directory.checkPassword(checkRequest.getUsername(), checkRequest.getPassword());
	}

	/**
	 * The automatic onboarding of a person who signed in through an OAuth2 login
	 * configuration, asked for by a service that does not own the user store. A
	 * provider's token is validated on whichever microservice it is presented to, not
	 * only on heimdall, so the service that met an unknown identity asks here for its
	 * user.
	 *
	 * <p>
	 * The request carries the identity as {@code Oauth2UserResolver} (in
	 * {@code gebo.architecture.security}) resolved it on the calling service: the
	 * username, the provider, the login configuration, the permanent id and the e-mail.
	 * Nothing is read from a token's claims here. The decision to call this at all
	 * (governed by {@code ai.gebo.security.loginPolicy}) is made by the caller; this
	 * endpoint performs the write, exactly like the local
	 * {@link IGSecurityDirectory#createUserIfNotExists} it delegates to, which holds
	 * the user of an OAuth2 provider to a login configuration of that provider.
	 * </p>
	 */
	@PostMapping(value = "createUserIfNotExists", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public UserInfosImpl infrastructureCreateUserIfNotExists(@RequestBody @NotNull CreateUserIfNotExistsRequest createRequest,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		UserInfos user = directory.createUserIfNotExists(createRequest.toIdentity());
		return user == null ? null : toImpl(user);
	}

	/**
	 * The user of a login configuration that carries a permanent id of its provider.
	 * A POST, as {@code checkPassword} is: the permanent id belongs in a body, not in
	 * a query string that lands in access logs.
	 *
	 * @return the user, or {@code null} (HTTP 200, empty body) if nobody carries the
	 *         id. More than one user carrying it is the local directory's
	 *         {@code IllegalStateException}, and leaves as an error status: the caller
	 *         must not take either of them.
	 */
	@PostMapping(value = "findUserByOauth2Subject", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public UserInfosImpl infrastructureFindUserByOauth2Subject(@RequestBody @NotNull Oauth2SubjectLookupRequest lookup,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		UserInfos user = directory.findUserByOauth2Subject(lookup.getOauth2RegistrationId(),
				lookup.getOauth2Subject());
		return user == null ? null : toImpl(user);
	}

	/**
	 * The users that carry an e-mail, among all of them or among those of one login
	 * configuration. A POST too: a person's e-mail stays out of the url, where its
	 * {@code +} would also be read as a space.
	 */
	@PostMapping(value = "findUsersByEmail", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public List<UserInfosImpl> infrastructureFindUsersByEmail(@RequestBody @NotNull UsersByEmailLookupRequest lookup,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return directory.findUsersByEmail(lookup.getEmail(), lookup.getOauth2RegistrationId()).stream()
				.map(SecurityDirectoryClusterController::toImpl).toList();
	}

	/**
	 * How many users an OAuth2 configuration has: what a service that does not own the
	 * user store asks before it lets a configuration be deleted or its matching be
	 * changed.
	 */
	@PostMapping(value = "countUsersOfOauth2Configuration", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public long infrastructureCountUsersOfOauth2Configuration(
			@RequestBody @NotNull Oauth2ConfigurationUsersCountRequest count, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return directory.countUsersOfOauth2Configuration(count.getOauth2RegistrationId(), count.getProvider());
	}

	private static UserInfosImpl toImpl(UserInfos user) {
		if (user instanceof UserInfosImpl impl) {
			return impl;
		}
		UserInfosImpl impl = new UserInfosImpl();
		impl.setUsername(user.getUsername());
		impl.setName(user.getName());
		impl.setSourname(user.getSourname());
		impl.setRoles(user.getRoles());
		impl.setDisabled(user.getDisabled());
		// What the OAuth2 user matching reads of a user, on the other side as here.
		impl.setEmail(user.getEmail());
		impl.setOauth2RegistrationId(user.getOauth2RegistrationId());
		impl.setOauth2Subject(user.getOauth2Subject());
		return impl;
	}

	/** Body of {@code checkPassword} - keeps the password out of the url. */
	public static class CheckPasswordRequest {
		private String username;
		private String password;

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}
	}

	/**
	 * Body of {@code createUserIfNotExists}: an {@link Oauth2UserIdentity}, which has
	 * no setters to be read from the wire into.
	 */
	public static class CreateUserIfNotExistsRequest {
		private String username;
		private AuthProvider authProvider;
		private String oauth2RegistrationId;
		private String oauth2Subject;
		private String email;

		/** The identity asked for, trimmed and lower-cased as every identity is. */
		public Oauth2UserIdentity toIdentity() {
			return new Oauth2UserIdentity(username, authProvider, oauth2RegistrationId, oauth2Subject, email);
		}

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public AuthProvider getAuthProvider() {
			return authProvider;
		}

		public void setAuthProvider(AuthProvider authProvider) {
			this.authProvider = authProvider;
		}

		public String getOauth2RegistrationId() {
			return oauth2RegistrationId;
		}

		public void setOauth2RegistrationId(String oauth2RegistrationId) {
			this.oauth2RegistrationId = oauth2RegistrationId;
		}

		public String getOauth2Subject() {
			return oauth2Subject;
		}

		public void setOauth2Subject(String oauth2Subject) {
			this.oauth2Subject = oauth2Subject;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}
	}

	/** Body of {@code findUserByOauth2Subject} - keeps the permanent id out of the url. */
	public static class Oauth2SubjectLookupRequest {
		private String oauth2RegistrationId;
		private String oauth2Subject;

		public String getOauth2RegistrationId() {
			return oauth2RegistrationId;
		}

		public void setOauth2RegistrationId(String oauth2RegistrationId) {
			this.oauth2RegistrationId = oauth2RegistrationId;
		}

		public String getOauth2Subject() {
			return oauth2Subject;
		}

		public void setOauth2Subject(String oauth2Subject) {
			this.oauth2Subject = oauth2Subject;
		}
	}

	/** Body of {@code findUsersByEmail} - keeps the e-mail out of the url. */
	public static class UsersByEmailLookupRequest {
		private String email;
		/** Empty to look among every user. */
		private String oauth2RegistrationId;

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getOauth2RegistrationId() {
			return oauth2RegistrationId;
		}

		public void setOauth2RegistrationId(String oauth2RegistrationId) {
			this.oauth2RegistrationId = oauth2RegistrationId;
		}
	}

	/** Body of {@code countUsersOfOauth2Configuration}. */
	public static class Oauth2ConfigurationUsersCountRequest {
		private String oauth2RegistrationId;
		/** The provider whose users that carry no configuration yet are counted too; may be empty. */
		private AuthProvider provider;

		public String getOauth2RegistrationId() {
			return oauth2RegistrationId;
		}

		public void setOauth2RegistrationId(String oauth2RegistrationId) {
			this.oauth2RegistrationId = oauth2RegistrationId;
		}

		public AuthProvider getProvider() {
			return provider;
		}

		public void setProvider(AuthProvider provider) {
			this.provider = provider;
		}
	}
}
