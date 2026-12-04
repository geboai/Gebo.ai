/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import java.util.ArrayList;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;

import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.Oauth2SyncUsersData;
import ai.gebo.security.model.oauth2.GeboOauth2Exception;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2ConfigurationService;
import ai.gebo.security.services.IGOauth2UserSyncService;
import ai.gebo.security.services.IGOauth2UserSyncServiceConditionedImplementationProvider;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * Where {@code ai.gebo.security.loginPolicy} decides whether an identity arriving
 * from a configured provider may become, or refresh, a user of this installation.
 *
 * <p>
 * This used to live inside the plain OAuth2 user service, and so only ran for a
 * login that was not an OpenID Connect one. Every configuration saved through the
 * administration form asks for the standard {@code openid profile email} scopes,
 * which makes every such login an OpenID Connect login, and those went to Spring's
 * own user service instead: the policy never ran, and an identity unknown here was
 * admitted as far as a token. The decision belongs to neither service in
 * particular, so it sits here and both call it.
 * </p>
 *
 * <h2>Auditing</h2>
 * <p>
 * The decision is a security event in its own right, separate from the login it
 * happens inside: the success and failure handlers record that an oauth2 login
 * succeeded or failed, which cannot say why, and carries no username when it was
 * refused. The events raised here name the identity, the provider, the policy in
 * force, and what made a refusal a refusal.
 * </p>
 *
 * <h2>Disabled accounts</h2>
 * <p>
 * An account an administrator disabled is refused here whatever the policy, with
 * the reason {@code userDisabled}. The password login and every token already
 * refuse it, through the user details service; this login did not, so a disabled
 * person signing in with their provider was handed a session token, and only the
 * requests that followed refused it, with an error rather than the login page's
 * refusal.
 * </p>
 *
 * <h2>Which user</h2>
 * <p>
 * Which Gebo.ai user the identity is, is not decided here: {@link Oauth2UserResolver}
 * says it, by the rule the configuration states, for this login as for a provider's
 * token presented to the API. This class used to read the {@code email} attribute
 * itself. What the resolver refuses is refused here whatever the policy, and audited
 * with its reason.
 * </p>
 */
public class GOauth2LoginPolicyEnforcer {

	private final IGOauth2ConfigurationService oauth2ConfigService;
	private final IGUsersAdminService userService;
	private final GeboSecurityConfig securityProperties;
	private final IGOauth2UserSyncServiceConditionedImplementationProvider oauth2SyncService;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;
	private final Oauth2UserResolver userResolver;

	public GOauth2LoginPolicyEnforcer(IGOauth2ConfigurationService oauth2ConfigService,
			IGUsersAdminService userService, GeboSecurityConfig securityProperties,
			IGOauth2UserSyncServiceConditionedImplementationProvider oauth2SyncService,
			IGSecurityAuditLoggerService securityAuditLoggerService) {
		this.oauth2ConfigService = oauth2ConfigService;
		this.userService = userService;
		this.securityProperties = securityProperties;
		this.oauth2SyncService = oauth2SyncService;
		this.securityAuditLoggerService = securityAuditLoggerService;
		this.userResolver = new Oauth2UserResolver(userService);
	}

	private static final String RESOURCE_TYPE_USER = "user";

	/**
	 * Fills in and emits a provisioning event.
	 *
	 * <p>
	 * It takes an event that is already made and never calls
	 * {@code newSecurityEvent()} itself, because that call captures the stack it is
	 * made from: made here, every event would name this one shared helper. Made where
	 * the decision starts, in {@link #enforce}, the captured stack names the enforcer
	 * and, right behind it, whichever user service was called, so an OpenID Connect
	 * login and a plain oauth2 one can still be told apart in the audit.
	 * </p>
	 */
	private void logProvisioningEvent(SecurityEvent event, String action, String username, String outcome) {
		event.setEventType(SecurityAuditTaxonomy.EventType.USER_ADMINISTRATION);
		event.setCategory(SecurityAuditTaxonomy.Category.USER_ADMINISTRATION);
		event.setAction(action);
		event.setResourceType(RESOURCE_TYPE_USER);
		event.setResourceId(username);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}

	/**
	 * Applies the policy to an identity that has just been authenticated by its
	 * provider.
	 *
	 * @param registrationId the configuration the login came through
	 * @param oauth2User     the identity the provider described
	 * @throws OAuth2AuthenticationException when the identity may not log in here
	 */
	public void enforce(String registrationId, OAuth2User oauth2User) {
		enforce(registrationId, oauth2User, "oauth2Login");
	}

	/**
	 * As {@link #enforce(String, OAuth2User)}, recording the login as the flow
	 * given, so the reactive login can still be told apart in the audit.
	 *
	 * @param registrationId the configuration the login came through
	 * @param oauth2User     the identity the provider described
	 * @param flow           the {@code flow} detail of the events raised
	 * @throws OAuth2AuthenticationException when the identity may not log in here
	 */
	public void enforce(String registrationId, OAuth2User oauth2User, String flow) {
		Oauth2ClientRegistration config = null;
		AuthProvider authProvider = null;
		try {
			config = oauth2ConfigService.findOauth2ClientRegistrationByRegistrationId(registrationId);
			if (config == null)
				throw new OAuth2AuthenticationException("oauth2 configuration not found");
			authProvider = config.getRuntimeConfiguration().getProvider();
		} catch (GeboOauth2Exception e) {
			throw new OAuth2AuthenticationException("oauth2 configuration not found");
		}

		Oauth2UserResolution resolution = userResolver.resolve(config.getRuntimeConfiguration(),
				oauth2User.getAttributes());
		// The stored username of the user found, else the one the configured field
		// gives; null when the provider did not say that field.
		String username = resolution.getIdentity().getUsername();
		EditableUser user = resolution.isUserFound() ? resolution.getUser() : null;

		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.getDetails().put("flow", flow);
		event.getDetails().put("registrationId", registrationId);
		event.getDetails().put("loginPolicy", String.valueOf(securityProperties.getLoginPolicy()));
		event.getDetails().put("authProvider", String.valueOf(authProvider));
		event.getDetails().put("userMatching", String.valueOf(config.getRuntimeConfiguration().effectiveUserMatching()));
		event.getDetails().put("alreadyExisted", user != null);
		// How the user was matched, and the NAME of the claim that named it: never what
		// the claim holds.
		event.getDetails().put("matchedBy",
				resolution.getMatchedBy() != null ? resolution.getMatchedBy().name() : null);
		event.getDetails().put("usernameClaim", resolution.getUsernameClaim());
		if (resolution.isFieldMissing()) {
			// It used to be refused with no event at all. The provider did not say the field
			// this configuration matches its users by: a matter of the provider's scopes or
			// of the configuration's matching, which only this event tells from any other
			// failed login.
			event.getDetails().put("reason", resolution.getReasonCode());
			event.getDetails().put("lookedForClaims", new ArrayList<>(resolution.getFieldClaims()));
			logProvisioningEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_PROVISION, null,
					SecurityAuditTaxonomy.Outcome.DENIED);
			throw new OAuth2AuthenticationException("Missing "
					+ (config.getRuntimeConfiguration().effectiveUserMatching() == Oauth2UserMatching.LOGIN_NAME
							? "login name"
							: "email")
					+ " attribute");
		}
		if (resolution.isRefused()) {
			// The refusal, with its reason and its username. The failure handler further
			// down the chain will log the login failure, but it sees neither: an account
			// registered against a DIFFERENT provider (someone presenting an account of the
			// same name from another IdP), one that belongs to another configuration, and a
			// name that somebody else now holds at the provider look identical there.
			event.getDetails().put("reason", resolution.getReasonCode());
			if (resolution.getUser() != null)
				event.getDetails().put("registeredAuthProvider",
						String.valueOf(resolution.getUser().getAuthProvider()));
			logProvisioningEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_PROVISION, username,
					SecurityAuditTaxonomy.Outcome.DENIED);
			throw new OAuth2AuthenticationException("User not authorized");
		}
		Oauth2SyncUsersData data = new Oauth2SyncUsersData(user, oauth2User, config, resolution.getIdentity());
		IGOauth2UserSyncService service = oauth2SyncService.handlerOf(data);
		// Which handler would do the write: a custom IGOauth2UserSyncService does not go
		// through the audited IGUsersAdminService path, so this is the only place the
		// identity of the writer is recorded.
		event.getDetails().put("syncHandler", service != null ? service.getClass().getName() : null);
		// "This identity became a user" and "this identity was refreshed" are different
		// events to a SIEM - the first is an account appearing out of a trusted provider.
		String action = user == null ? SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_PROVISION
				: SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_SYNC;
		switch (securityProperties.getLoginPolicy()) {
		case TRUST_EVERY_OAUTH_IDENTITY: {
			refuseIfDisabled(event, user, username);
			try {
				service.createOrSyncUser(recordedOnAnExistingUser(data));
				// A new user is there to write on only after the handler, whichever handler
				// made it. On one that existed it was recorded before the handler.
				if (user == null)
					userService.recordOauth2Identity(resolution.getIdentity());
			} catch (RuntimeException e) {
				event.getDetails().put("error", e.getMessage());
				logProvisioningEvent(event, action, username, SecurityAuditTaxonomy.Outcome.FAILURE);
				throw e;
			}
			logProvisioningEvent(event, action, username, SecurityAuditTaxonomy.Outcome.SUCCESS);
		}
			break;
		case USER_SELF_REGISTERS:
		case REQUIRE_INVITATION: {

			if (user == null) {
				// An identity turned away because it was never invited. One registered
				// against another provider was refused above, by the resolver, as under
				// every policy.
				event.getDetails().put("reason", resolution.getReasonCode());
				logProvisioningEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_PROVISION, username,
						SecurityAuditTaxonomy.Outcome.DENIED);
				throw new OAuth2AuthenticationException("User not authorized");
			}
			// after the provider check: an account claimed through another provider is the
			// more telling reason to record, disabled or not
			refuseIfDisabled(event, user, username);
			try {
				service.syncUser(recordedOnAnExistingUser(data));
			} catch (RuntimeException e) {
				event.getDetails().put("error", e.getMessage());
				logProvisioningEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_SYNC, username,
						SecurityAuditTaxonomy.Outcome.FAILURE);
				throw e;
			}
			logProvisioningEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_SYNC, username,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
		}
		}
	}

	/**
	 * What a handler is given to work on. For a user that exists, what this sign-in
	 * learned is recorded first, and the handler gets the user as it is stored then.
	 *
	 * <p>
	 * A handler saves the user it syncs, and a user of an OAuth2 provider is not saved
	 * without its login configuration: one stored before users were bound to a
	 * configuration would fail its first sign-in in the handler, before the record
	 * that followed the handler could bind it. A new user has nothing to record on
	 * yet: the handler creates it from the identity, and the caller records after
	 * the handler, which covers a handler that creates it otherwise.
	 * </p>
	 */
	private Oauth2SyncUsersData recordedOnAnExistingUser(Oauth2SyncUsersData data) {
		if (data.getUser() == null)
			return data;
		EditableUser stored = userService.recordOauth2Identity(data.getIdentity());
		return new Oauth2SyncUsersData(stored != null ? stored : data.getUser(), data.getOauth2User(),
				data.getConfig(), data.getIdentity());
	}

	/**
	 * Refuses an existing account an administrator disabled, before it is refreshed
	 * from the provider.
	 */
	private void refuseIfDisabled(SecurityEvent event, EditableUser user, String email) {
		if (user != null && Boolean.TRUE.equals(user.getDisabled())) {
			event.getDetails().put("reason", "userDisabled");
			logProvisioningEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_SYNC, email,
					SecurityAuditTaxonomy.Outcome.DENIED);
			throw new OAuth2AuthenticationException("User disabled");
		}
	}
}
