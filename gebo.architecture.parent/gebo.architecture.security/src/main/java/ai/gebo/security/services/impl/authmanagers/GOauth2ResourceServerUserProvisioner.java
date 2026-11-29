/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl.authmanagers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.client.RestClientResponseException;

import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.GeboLoginPolicy;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.Oauth2SyncUsersData;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2UserSyncService;
import ai.gebo.security.services.IGOauth2UserSyncServiceConditionedImplementationProvider;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import ai.gebo.security.services.impl.Oauth2UserResolution;
import ai.gebo.security.services.impl.Oauth2UserResolver;

/**
 * Provisions/syncs a user when a bearer token is accepted on the resource-server
 * path (which, unlike the interactive oauth2Login flow, never runs
 * {@code GOAuth2UserService}).
 *
 * <p>
 * A user is created only under the {@link GeboLoginPolicy#TRUST_EVERY_OAUTH_IDENTITY}
 * policy - "every identity from a configured provider is admitted". Under the
 * invitation / self-registration policies an unknown token keeps being rejected,
 * exactly as before, since those flows provision at interactive login.
 * </p>
 *
 * <p>
 * It is invoked only from the {@code UsernameNotFoundException} branch of the
 * resource-server converters - i.e. a validated token that is no user of its
 * configuration - so provisioning is, by construction, unreachable on an
 * unauthenticated token. It is the one place where such a token becomes a user, for
 * JWT and opaque tokens, servlet and reactive: the JWT converter used to have a
 * creation branch of its own. The actual create/sync is delegated to the same
 * {@link IGOauth2UserSyncServiceConditionedImplementationProvider} the login
 * flow uses, so it goes through {@link IGUsersAdminService} (seeding ACL alias
 * ids) and honours any per-provider handler. A TTL cache throttles this to at
 * most one attempt per token per window, so a token whose user cannot be created
 * does not drive a write on every request.
 * </p>
 *
 * <h2>Which user</h2>
 * <p>
 * Who the token is, is said by {@link Oauth2UserResolver}, by the rule of the
 * configuration that validated it: the same rule the converters and the browser
 * login ask. This class used to pick the username from a claim list of its own, and
 * the default handler then created the user under {@code email} whatever had been
 * picked.
 * </p>
 *
 * <h2>The user-info endpoint</h2>
 * <p>
 * An access token often does not carry the field its configuration matches users
 * by (no {@code email}, typically). For a person Gebo.ai does not know yet, the
 * provider is then asked once, at the configuration's user-info endpoint and with
 * that token ({@link Oauth2UserInfoClient}); what it answers completes the token's
 * own claims, which win where both speak. The call is made behind the throttle, so
 * at most once per token per window, and only for a token that carries the
 * provider's permanent id: what is learned is stored against that id, which is how
 * the following requests of the same token find their user without asking again. A
 * call that fails, is refused or answers for another person leaves the token
 * unrecognised.
 * </p>
 *
 * <h2>Auditing</h2>
 * <p>
 * Every outcome of an attempt is audited as {@code oauth2IdentityProvision} - the
 * chain's decision, distinct from the {@code userAutoProvision} the store raises when
 * this goes on to ask it for a write: the identity was created, the attempt failed, or
 * it was refused (and why). This method is
 * <b>designed to swallow failures</b> - a provisioning error is reported to the caller
 * as "do not retry" so the request simply fails to authenticate as it would have
 * anyway - which means that, before this, a bearer-token identity that could never be
 * provisioned left nothing on the security log but a stream of 401s. The events here
 * are what tells those two situations apart.
 * </p>
 *
 * <p>
 * <b>The throttle is also the log's rate limit.</b> The events are emitted after the
 * TTL cache gate, so a token that keeps being presented produces one provisioning
 * event per window rather than one per request. The gate now comes before the policy
 * is looked at, because one kind of refusal is worth an event under every policy:
 * the one the resolver gives (a user of that name of another provider, of another
 * configuration, or known under another permanent id - somebody else holding the
 * name), and a disabled account. The one outcome deliberately left unaudited is the
 * plain unknown identity under a non-{@code TRUST_EVERY_OAUTH_IDENTITY} policy: that
 * refusal is a standing configuration fact, and the request's own 401 already
 * records it.
 * </p>
 */
public class GOauth2ResourceServerUserProvisioner {

	private static final Logger LOGGER = LoggerFactory.getLogger(GOauth2ResourceServerUserProvisioner.class);

	/** {@code resourceType} of the events raised here: an external identity. */
	private static final String RESOURCE_TYPE_USER = "user";

	/** The claim of the subject, which a user-info answer must share with its token. */
	private static final String SUBJECT_CLAIM = "sub";

	private final IGOauth2UserSyncServiceConditionedImplementationProvider syncProvider;
	private final IGUsersAdminService usersAdminService;
	private final GeboSecurityConfig securityConfig;
	private final Oauth2ResourceServerSyncTokenCache tokenCache;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;
	private final Oauth2UserResolver userResolver;
	private final Oauth2UserInfoClient userInfoClient;

	public GOauth2ResourceServerUserProvisioner(
			IGOauth2UserSyncServiceConditionedImplementationProvider syncProvider,
			IGUsersAdminService usersAdminService, GeboSecurityConfig securityConfig,
			Oauth2ResourceServerSyncTokenCache tokenCache,
			IGSecurityAuditLoggerService securityAuditLoggerService) {
		this(syncProvider, usersAdminService, securityConfig, tokenCache, securityAuditLoggerService,
				new Oauth2UserInfoClient());
	}

	/** With the user-info client given: the tests answer its calls themselves. */
	public GOauth2ResourceServerUserProvisioner(
			IGOauth2UserSyncServiceConditionedImplementationProvider syncProvider,
			IGUsersAdminService usersAdminService, GeboSecurityConfig securityConfig,
			Oauth2ResourceServerSyncTokenCache tokenCache,
			IGSecurityAuditLoggerService securityAuditLoggerService, Oauth2UserInfoClient userInfoClient) {
		this.syncProvider = syncProvider;
		this.usersAdminService = usersAdminService;
		this.securityConfig = securityConfig;
		this.tokenCache = tokenCache;
		this.securityAuditLoggerService = securityAuditLoggerService;
		this.userResolver = new Oauth2UserResolver(usersAdminService);
		this.userInfoClient = userInfoClient;
	}

	/**
	 * Fills in and emits a provisioning event.
	 *
	 * <p>
	 * Takes an already-created {@link SecurityEvent} so the caller-stack captured by
	 * {@code newSecurityEvent()} points at {@code provisionOnValidatedUnknownUser} -
	 * and therefore names which converter (JWT, opaque, reactive) reached it - rather
	 * than at this helper.
	 * </p>
	 */
	private void logProvisioningEvent(SecurityEvent event, String username, String outcome) {
		event.setEventType(SecurityAuditTaxonomy.EventType.USER_ADMINISTRATION);
		event.setCategory(SecurityAuditTaxonomy.Category.USER_ADMINISTRATION);
		event.setAction(SecurityAuditTaxonomy.Action.OAUTH2_IDENTITY_PROVISION);
		event.setResourceType(RESOURCE_TYPE_USER);
		event.setResourceId(username);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}

	/**
	 * Provisions the identity carried by a resource-server token that has ALREADY
	 * been validated and that is no user of its configuration
	 * ({@code UsernameNotFoundException}).
	 *
	 * <p>
	 * Calling this only from the not-found branch of a converter makes the
	 * "must be authenticated first" guarantee self-evident from control flow: the
	 * exception is reachable only after the provider has decoded/introspected and
	 * validated the token, so this method can never run on an unauthenticated
	 * token, independent of Spring's converter-invocation ordering.
	 * </p>
	 *
	 * <p>
	 * Never throws: a provisioning failure is logged and reported as "do not retry"
	 * so the original not-found outcome stands (the request fails to authenticate,
	 * exactly as it would have without provisioning).
	 * </p>
	 *
	 * <p>
	 * Audited: see the class comment for which outcomes raise an event and why the
	 * plain unknown identity of another policy does not.
	 * </p>
	 *
	 * @param runtimeConfig the provider configuration the token validated against
	 * @param token         the raw bearer token (the throttle-cache key, and what the
	 *                      user-info endpoint is asked with)
	 * @param attributes    the validated token claims / introspection attributes
	 * @return {@code true} if a provisioning attempt ran and the caller should retry
	 *         loading the user; {@code false} if provisioning was skipped or failed
	 *         and the not-found result should stand
	 */
	public boolean provisionOnValidatedUnknownUser(Oauth2RuntimeConfiguration runtimeConfig, String token,
			Map<String, Object> attributes) {
		if (runtimeConfig == null || attributes == null)
			return false;

		// Throttle: at most one attempt per token per TTL window, whatever the outcome,
		// so a token whose user cannot be created does not drive a Mongo write, nor a
		// call to its provider, on every request. Evaluated before anything is read of
		// the token, so that everything below it - the lookups, the user-info call, the
		// writes AND the events describing them - is bounded to once per token per
		// window.
		if (tokenCache.contains(token))
			return false;
		tokenCache.put(token);
		boolean everyIdentityIsTrusted = securityConfig.getLoginPolicy() == GeboLoginPolicy.TRUST_EVERY_OAUTH_IDENTITY;

		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.getDetails().put("flow", "oauth2ResourceServer");
		event.getDetails().put("authProvider", String.valueOf(runtimeConfig.getProvider()));
		event.getDetails().put("registrationId", runtimeConfig.getRegistrationId());
		event.getDetails().put("userMatching", String.valueOf(runtimeConfig.effectiveUserMatching()));
		event.getDetails().put("loginPolicy", String.valueOf(securityConfig.getLoginPolicy()));

		String username = null;
		try {
			Map<String, Object> claims = attributes;
			Oauth2UserResolution resolution = userResolver.resolve(runtimeConfig, claims);
			if (resolution.isFieldMissing() && everyIdentityIsTrusted) {
				Map<String, Object> completed = completedByUserInfo(runtimeConfig, token, attributes,
						resolution.getIdentity().getOauth2Subject(), event);
				if (completed != null) {
					claims = completed;
					resolution = userResolver.resolve(runtimeConfig, claims);
				}
			}
			username = resolution.getIdentity().getUsername();
			// Claim NAMES, never their values: a token's claims can carry anything the
			// issuer chose to put in them.
			event.getDetails().put("usernameClaim", resolution.getUsernameClaim());
			event.getDetails().put("matchedBy",
					resolution.getMatchedBy() != null ? resolution.getMatchedBy().name() : null);

			if (resolution.isRefused()) {
				// Under every policy: a valid token of a name that belongs to somebody else
				// here is not a standing fact of the configuration, it is an event.
				event.getDetails().put("reason", resolution.getReasonCode());
				if (resolution.getUser() != null)
					event.getDetails().put("registeredAuthProvider",
							String.valueOf(resolution.getUser().getAuthProvider()));
				logProvisioningEvent(event, username, SecurityAuditTaxonomy.Outcome.DENIED);
				return false;
			}
			if (resolution.isUserFound() && Boolean.TRUE.equals(resolution.getUser().getDisabled())) {
				// The user details service refused it, which is what brought the token here.
				// It used to be handed to the sync handler and recorded as a success.
				event.getDetails().put("reason", "userDisabled");
				logProvisioningEvent(event, username, SecurityAuditTaxonomy.Outcome.DENIED);
				return false;
			}
			if (!everyIdentityIsTrusted) {
				// The standing refusal of the configured policy: not audited, see the class
				// comment.
				return false;
			}
			if (resolution.isFieldMissing()) {
				LOGGER.debug("Resource-server token for provider {} carries none of the claims {}; skipping provisioning",
						runtimeConfig.getProvider(), resolution.getFieldClaims());
				// No username means there is no identity to name in resourceId - which is
				// exactly what makes this worth an event: a validated token from a configured
				// provider that Gebo cannot turn into a user is a provider/claims
				// misconfiguration, and it would otherwise only ever surface as a 401.
				event.getDetails().put("reason", resolution.getReasonCode());
				event.getDetails().put("lookedForClaims", new ArrayList<>(resolution.getFieldClaims()));
				event.getDetails().put("presentedClaims", new ArrayList<>(claims.keySet()));
				logProvisioningEvent(event, null, SecurityAuditTaxonomy.Outcome.DENIED);
				return false;
			}

			OAuth2User oauth2User = new DefaultOAuth2User(List.of(), claims, resolution.getUsernameClaim());
			Oauth2ClientRegistration config = new Oauth2ClientRegistration(null, runtimeConfig);
			Oauth2SyncUsersData data = new Oauth2SyncUsersData(resolution.getUser(), oauth2User, config,
					resolution.getIdentity());
			event.getDetails().put("alreadyExisted", resolution.isUserFound());

			IGOauth2UserSyncService handler = syncProvider.handlerOf(data);
			if (handler == null) {
				LOGGER.warn("No OAuth2 user sync handler resolved for provider {}", runtimeConfig.getProvider());
				event.getDetails().put("reason", "noSyncHandler");
				logProvisioningEvent(event, username, SecurityAuditTaxonomy.Outcome.FAILURE);
				return false;
			}
			// A custom handler writes without going through the audited
			// IGUsersAdminService path, so record which one ran.
			event.getDetails().put("syncHandler", handler.getClass().getName());
			boolean existed = data.getUser() != null;
			if (existed) {
				// A user that exists: what the token tells is recorded before the handler,
				// which saves the user it syncs - and a user of an OAuth2 provider is not
				// saved without its login configuration. The handler gets it as stored.
				EditableUser stored = usersAdminService.recordOauth2Identity(resolution.getIdentity());
				data = new Oauth2SyncUsersData(stored != null ? stored : data.getUser(), oauth2User, config,
						resolution.getIdentity());
			}
			handler.createOrSyncUser(data);
			// A new user is there to write on only after the handler, whichever it was. The
			// user then carries its configuration and its permanent id, which is how the
			// retry of this request, and every later request of this token, find it.
			if (!existed)
				usersAdminService.recordOauth2Identity(resolution.getIdentity());
			logProvisioningEvent(event, username, SecurityAuditTaxonomy.Outcome.SUCCESS);
			return true;
		} catch (RuntimeException e) {
			// Do not break authentication on a sync failure: the caller keeps the original
			// not-found outcome and the request fails to authenticate as before.
			LOGGER.warn("Resource-server OAuth2 user provisioning failed for provider {}: {}",
					runtimeConfig.getProvider(), e.getMessage());
			// ... which is precisely why it is audited: swallowed here, the failure is
			// invisible to everything downstream.
			event.getDetails().put("error", e.getMessage());
			logProvisioningEvent(event, username, SecurityAuditTaxonomy.Outcome.FAILURE);
			return false;
		}
	}

	/**
	 * The token's claims completed by what the provider's user-info endpoint says of
	 * its bearer, for a token that does not carry the field its configuration matches
	 * users by.
	 *
	 * <p>
	 * Never throws: whatever goes wrong is written in the event's
	 * {@code userInfoLookup} detail and logged, and the token stays as it was.
	 * </p>
	 *
	 * @param permanentId the permanent id the token carries, or {@code null}
	 * @return the completed claims, or {@code null} when the provider was not asked or
	 *         its answer is not to be used
	 */
	private Map<String, Object> completedByUserInfo(Oauth2RuntimeConfiguration runtimeConfig, String token,
			Map<String, Object> attributes, String permanentId, SecurityEvent event) {
		if (permanentId == null) {
			// What the provider answers could be stored only against a name: the next
			// request of this token would carry neither that name nor an id to find the
			// user by, and would ask the provider again, for ever.
			event.getDetails().put("userInfoLookup", "skippedNoPermanentId");
			return null;
		}
		if (Oauth2UserInfoClient.userInfoUri(runtimeConfig) == null) {
			event.getDetails().put("userInfoLookup", "noEndpoint");
			return null;
		}
		Map<String, Object> answered;
		try {
			answered = userInfoClient.userInfo(runtimeConfig, token);
		} catch (RuntimeException e) {
			// The kind of failure and the status the provider answered, not its message:
			// that may quote what the provider sent back.
			String failure = e.getClass().getSimpleName() + (e instanceof RestClientResponseException refused
					? " " + refused.getStatusCode().value()
					: "");
			LOGGER.warn("The user-info endpoint of the oauth2 configuration {} did not answer for a token: {}",
					runtimeConfig.getRegistrationId(), failure);
			event.getDetails().put("userInfoLookup", "failed");
			event.getDetails().put("userInfoError", failure);
			return null;
		}
		// The answer is about the bearer of the token only if it names the same person
		// (OpenID Connect Core 5.3.2): one that names another is not used at all.
		String permanentIdClaim = runtimeConfig.getProvider().getPermanentIdClaim();
		if (namesAnotherPerson(attributes, answered, SUBJECT_CLAIM)
				|| namesAnotherPerson(attributes, answered, permanentIdClaim)) {
			LOGGER.warn("The user-info endpoint of the oauth2 configuration {} answered for another subject",
					runtimeConfig.getRegistrationId());
			event.getDetails().put("userInfoLookup", "subjectMismatch");
			return null;
		}
		event.getDetails().put("userInfoLookup", "answered");
		// The token's own claims win: they are the ones that were validated.
		Map<String, Object> completed = new LinkedHashMap<>(answered);
		completed.putAll(attributes);
		return completed;
	}

	/** Whether both carry the claim and do not agree on it. */
	private static boolean namesAnotherPerson(Map<String, Object> attributes, Map<String, Object> answered,
			String claim) {
		Object ofToken = claim != null ? attributes.get(claim) : null;
		Object ofAnswer = claim != null ? answered.get(claim) : null;
		return ofToken != null && ofAnswer != null
				&& !Objects.equals(ofToken.toString().trim(), ofAnswer.toString().trim());
	}
}
