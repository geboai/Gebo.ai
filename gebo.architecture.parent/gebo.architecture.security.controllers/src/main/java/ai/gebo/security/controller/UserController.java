/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.security.controller;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.security.exception.ResourceNotFoundException;
import ai.gebo.security.model.CurrentUser;
import ai.gebo.security.model.GroupInfo;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfo;
import ai.gebo.security.model.UserPrincipal;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.IGUserPasswordService;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * REST controller for managing user-related operations such as fetching current
 * user details, retrieving user groups, and changing passwords. AI generated
 * comments
 */
@RestController
@PreAuthorize("hasAnyRole('USER','ADMIN')")
@RequestMapping("/api/users/ActualUserController")
public class UserController {

	@Autowired
	private UserRepository userRepository; // Repository for accessing user data
	// The password is not a field of the user document any more - it is a secret filed
	// under "user:<username>". See IGUserPasswordService.
	@Autowired
	private IGUserPasswordService userPasswordService;
	@Autowired
	private IGSecurityService securityService; // Security service for accessing additional security features
	@Autowired
	private IGSecurityAuditLoggerService securityAuditLoggerService;
	@Autowired
	private MongoTemplate mongoTemplate;
	/** A language code as the bar of the application offers them: en, it, pt-BR, zh-Hant. */
	private static final Pattern LANGUAGE_CODE = Pattern.compile("[a-z]{2,3}(-[A-Za-z0-9]{2,8})*");

	/**
	 * Retrieves the current user's information based on the provided credentials.
	 *
	 * @param userPrincipal the principal of the current user
	 * @return UserInfo object containing current user details
	 * @throws ResourceNotFoundException if the user is not found
	 */
	@GetMapping(value = "me", produces = MediaType.APPLICATION_JSON_VALUE)
	public UserInfo getCurrentUser() {
		SecurityContext context = SecurityContextHolder.getContext();
		if (context != null && context.getAuthentication() != null && context.getAuthentication().getName() != null) {
			String userName = context.getAuthentication().getName();
			Optional<User> usr = userRepository.findById(userName);
			if (usr.isPresent()) {
				User u = usr.get();
				UserInfo userInfo = new UserInfo();
				userInfo.setUsername(u.getUsername());
				userInfo.setRoles(u.getRoles());
				userInfo.setEmail(u.getEmail());
				userInfo.setLangCode(u.getLangCode());
				return userInfo;
			} else {
				throw new ResourceNotFoundException("User", "id", userName);
			}
		} else
			throw new ResourceNotFoundException("User", "id", "unknown user");
	}

	/**
	 * Retrieves the groups that the current user belongs to.
	 *
	 * @return List of GroupInfo objects representing the user's groups
	 */
	@GetMapping(value = "getMyGroups", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GroupInfo> getMyGroups() {
		List<UsersGroup> glist = securityService.getCurrentUserGroups();

		return glist.stream().map(GroupInfo::of).toList();
	}

	/** The language the signed-in user chose in the bar of the application. */
	public static class MyLanguageParam {
		/** The language code, as en or pt-BR; empty to forget the one kept. */
		public String langCode = null;
	}

	/**
	 * Keeps the language the signed-in user chose in the bar of the application on
	 * their account, so that whatever the platform writes to them can be in it, and
	 * so that another browser shows it after they sign in. Only the language of the
	 * user is changed, in place: nothing else of the account is written.
	 *
	 * @return the user as {@link #getCurrentUser()} gives them, with the language kept
	 */
	@PostMapping(value = "setMyLanguage", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public UserInfo setMyLanguage(@RequestBody MyLanguageParam param) {
		final SecurityContext context = SecurityContextHolder.getContext();
		if (context == null || context.getAuthentication() == null || context.getAuthentication().getName() == null) {
			throw new ResourceNotFoundException("User", "id", "unknown user");
		}
		final String userName = context.getAuthentication().getName();
		final String said = param != null && param.langCode != null ? param.langCode.trim() : "";
		if (!said.isEmpty() && !LANGUAGE_CODE.matcher(said).matches()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not a language code: " + said);
		}
		final Update update = said.isEmpty() ? new Update().unset("langCode") : new Update().set("langCode", said);
		if (mongoTemplate.updateFirst(Query.query(Criteria.where("_id").is(userName)), update, User.class)
				.getMatchedCount() == 0) {
			throw new ResourceNotFoundException("User", "id", userName);
		}
		return getCurrentUser();
	}

	/**
	 * Inner class for encapsulating parameters required for changing a password.
	 */
	public static class ChangePasswordParam {
		@NotNull
		public String username = null;
		@NotNull
		public String oldPassword = null;
		@NotNull
		public String newPassword = null;
		@NotNull
		public String newPassword1 = null;
	}

	/**
	 * Inner class for capturing the response of a password change operation.
	 */
	public static class ChangePasswordResponse {
		public boolean ok = false, wrongPassword = true, newPasswordNeverMatch = true;
	}

	/**
	 * Endpoint to handle password change requests for the current user.
	 *
	 * @param param         the parameters required for changing the password
	 * @param userPrincipal the principal of the current user
	 * @return ChangePasswordResponse object indicating the result of the operation
	 * @throws RuntimeException if the user is not authenticated or existing
	 *                          credentials are invalid
	 */
	@PostMapping(value = "changePassword", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ChangePasswordResponse changePassword(@Valid @RequestBody ChangePasswordParam param,
			@CurrentUser UserPrincipal userPrincipal) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.setEventType(SecurityAuditTaxonomy.EventType.USER_ADMINISTRATION);
		event.setCategory(SecurityAuditTaxonomy.Category.USER_ADMINISTRATION);
		event.setAction(SecurityAuditTaxonomy.Action.PASSWORD_CHANGE_SELF);
		event.setResourceId(param != null ? param.username : null);
		try {
			if (param.username != null && userPrincipal != null && param.username.equals(userPrincipal.getUsername())) {
				Optional<User> userOpt = userRepository.findById(userPrincipal.getUsername());
				if (userOpt.isEmpty())
					throw new RuntimeException();
				else {
					ChangePasswordResponse response = new ChangePasswordResponse();
					User user = userOpt.get();
					// The persisted username, not the one the caller sent: it is what the password
					// secret's context code was built from.
					response.wrongPassword = !userPasswordService.matches(user.getUsername(), param.oldPassword);
					response.newPasswordNeverMatch = !param.newPassword.equals(param.newPassword1);
					if ((!response.wrongPassword) && (!response.newPasswordNeverMatch)) {
						try {
							userPasswordService.storePassword(user.getUsername(), param.newPassword);
						} catch (GeboCryptSecretException e) {
							throw new IllegalStateException("Cannot store the new password of user "
									+ user.getUsername(), e);
						}
						response.ok = true;
					}
					event.setOutcome(
							response.ok ? SecurityAuditTaxonomy.Outcome.SUCCESS : SecurityAuditTaxonomy.Outcome.FAILURE);
					securityAuditLoggerService.log(event);
					return response;
				}
			} else
				throw new RuntimeException();
		} catch (RuntimeException e) {
			event.setOutcome(SecurityAuditTaxonomy.Outcome.FAILURE);
			securityAuditLoggerService.log(event);
			throw e;
		}
	}
}