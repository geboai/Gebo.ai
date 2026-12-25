/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.AuthProviderType;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.oauth2.AmbiguousOauth2SubjectException;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.Oauth2UserResolution.MatchedBy;
import ai.gebo.security.services.impl.Oauth2UserResolution.Refusal;
import ai.gebo.security.services.impl.authmanagers.OAuth2UsernameClaims;

/**
 * The one rule that says which Gebo.ai user a person who signed in through an
 * OAuth2 login configuration is: the browser login, the token it mints, and a
 * provider's token presented to the API all ask here.
 *
 * <p>
 * There used to be two rules. The browser login read the {@code email} claim, and
 * the API read the first present of a list of claims: the same person could be two
 * users, and a provider that sends no {@code email} could not log in at all. Now
 * the configuration says what its users are matched by, and the permanent id the
 * provider gives a person is looked for before any name, so a person renamed at
 * the provider keeps the account.
 * </p>
 *
 * <p>
 * <b>It is only ever called with the claims of a login or a token that was already
 * validated</b> against the configuration given: it trusts every claim it reads. It
 * reads and never writes: creating the user that is missing and recording what a
 * sign-in learned are decided by the caller.
 * </p>
 *
 * <p>
 * The users are read through {@link IGUsersAdminService} because the checks need
 * the provider a user signs in through, which the directory's view of a user does
 * not carry.
 * </p>
 */
public class Oauth2UserResolver {

	private static final Logger LOGGER = LoggerFactory.getLogger(Oauth2UserResolver.class);

	/** The claim of the e-mail, the same at every provider. */
	private static final String EMAIL_CLAIM = "email";

	private final IGUsersAdminService users;

	public Oauth2UserResolver(IGUsersAdminService users) {
		this.users = users;
	}

	/**
	 * Finds the Gebo.ai user of a validated identity.
	 *
	 * @param configuration the login configuration the login or the token was
	 *                      validated against
	 * @param claims        the claims of that login or token
	 * @return what was found; never {@code null}
	 */
	public Oauth2UserResolution resolve(Oauth2RuntimeConfiguration configuration, Map<String, Object> claims) {
		// Users are bound to login configurations only (see
		// GUsersAdminServiceImpl.checkLoginConfiguration): matched through any other, a
		// user would be bound to a configuration no login can run through.
		if (!isLoginConfiguration(configuration)) {
			return Oauth2UserResolution.refused(Refusal.NOT_A_LOGIN_CONFIGURATION, null,
					new Oauth2UserIdentity(null, configuration != null ? configuration.getProvider() : null,
							configuration != null ? configuration.getRegistrationId() : null, null, null),
					null, null);
		}
		AuthProvider provider = configuration.getProvider();
		String registrationId = configuration.getRegistrationId().trim();
		String permanentIdClaim = provider.getPermanentIdClaim();
		String subject = claim(claims, permanentIdClaim);
		String email = claim(claims, EMAIL_CLAIM);
		List<String> fieldClaims = configuration.effectiveUserMatching() == Oauth2UserMatching.LOGIN_NAME
				? provider.getLoginNameClaims()
				: List.of(EMAIL_CLAIM);

		// 1. The permanent id first: whatever was renamed at the provider, the person
		// who carries it is the user that carries it.
		if (subject != null) {
			EditableUser bySubject;
			try {
				bySubject = users.findUserByOauth2Subject(registrationId, subject);
			} catch (AmbiguousOauth2SubjectException e) {
				// More than one user carries it: either of them would be a guess. Any other
				// failure of the lookup is not a refusal and goes on to the caller: a user
				// store that does not answer is an outage, not an identity to turn away.
				LOGGER.warn("The oauth2 configuration {} cannot tell its user by the permanent id: {}",
						registrationId, e.getMessage());
				return Oauth2UserResolution.refused(Refusal.AMBIGUOUS_PERMANENT_ID, null,
						new Oauth2UserIdentity(null, provider, registrationId, subject, email), permanentIdClaim,
						fieldClaims);
			}
			if (bySubject != null) {
				Oauth2UserIdentity identity = new Oauth2UserIdentity(bySubject.getUsername(), provider,
						registrationId, subject, email);
				// It carries this configuration's id, so its provider is the configuration's
				// unless the two were edited apart: then it is not this configuration's user.
				if (bySubject.getAuthProvider() != provider) {
					return Oauth2UserResolution.refused(Refusal.AUTH_PROVIDER_MISMATCH, bySubject, identity,
							permanentIdClaim, fieldClaims);
				}
				return Oauth2UserResolution.found(bySubject, MatchedBy.PERMANENT_ID, identity, permanentIdClaim,
						fieldClaims);
			}
		}

		// 2. Otherwise the field the configuration matches by, read as the username.
		String fieldClaim = firstPresent(claims, fieldClaims);
		// 4. Usernames are stored lower-cased (User.assignValues): looked up as the
		// provider wrote it, a name in mixed case found nobody.
		String username = fieldClaim != null ? claim(claims, fieldClaim).toLowerCase() : null;
		if (username != null) {
			EditableUser byName = users.findUserByUsername(username);
			if (byName != null) {
				Oauth2UserIdentity identity = new Oauth2UserIdentity(byName.getUsername(), provider, registrationId,
						subject, email);
				// 5. A name alone proves less than a permanent id: the user of that name must
				// be one this configuration can sign in.
				Refusal refusal = refusalOf(byName, provider, registrationId, subject);
				if (refusal != null) {
					return Oauth2UserResolution.refused(refusal, byName, identity, fieldClaim, fieldClaims);
				}
				return Oauth2UserResolution.found(byName, MatchedBy.CONFIGURED_FIELD, identity, fieldClaim,
						fieldClaims);
			}
		}

		// 7. The configured field named nobody, or is not in the claims. A user created
		// before users were bound to a configuration may still be there under the name
		// the old claim list gave it: it is that person's account, not a new one.
		for (String oldClaim : OAuth2UsernameClaims.USERNAME_CLAIMS) {
			String value = claim(claims, oldClaim);
			if (value == null) {
				continue;
			}
			String oldUsername = value.toLowerCase();
			if (oldUsername.equals(username)) {
				// looked for already
				continue;
			}
			EditableUser candidate = users.findUserByUsername(oldUsername);
			if (isAdoptable(candidate, provider, subject)) {
				return Oauth2UserResolution.found(candidate, MatchedBy.ADOPTED, new Oauth2UserIdentity(
						candidate.getUsername(), provider, registrationId, subject, email), oldClaim, fieldClaims);
			}
		}

		Oauth2UserIdentity identity = new Oauth2UserIdentity(username, provider, registrationId, subject, email);
		if (username == null) {
			// 3. Claim NAMES only: what a claim holds is the person's own.
			LOGGER.debug("The oauth2 configuration {} matches its users by {} and the claims carry none of {}",
					registrationId, configuration.effectiveUserMatching(), fieldClaims);
			return Oauth2UserResolution.fieldMissing(identity, fieldClaims);
		}
		// 6. Nobody: whether this identity becomes a user is the login policy's.
		return Oauth2UserResolution.noUser(identity, fieldClaim, fieldClaims);
	}

	private static boolean isLoginConfiguration(Oauth2RuntimeConfiguration configuration) {
		return configuration != null && configuration.getRegistrationId() != null
				&& !configuration.getRegistrationId().trim().isEmpty() && configuration.getProvider() != null
				&& configuration.getProvider().getType() == AuthProviderType.OAUTH2
				&& configuration.getConfigurationType() == Oauth2ConfigurationType.AUTHENTICATION;
	}

	/**
	 * Why a user found by its username may not sign in through this configuration, or
	 * {@code null} when it may.
	 */
	private static Refusal refusalOf(EditableUser user, AuthProvider provider, String registrationId,
			String subject) {
		if (user.getAuthProvider() != provider) {
			return Refusal.AUTH_PROVIDER_MISMATCH;
		}
		// A user stored before users were bound to a configuration carries none, and
		// is accepted on its provider: this sign-in is when it gets one.
		if (!isBlank(user.getOauth2RegistrationId()) && !user.getOauth2RegistrationId().equals(registrationId)) {
			return Refusal.OTHER_LOGIN_CONFIGURATION;
		}
		// The name is the same and the person is not: somebody else now holds that name
		// at the provider. A sign-in that carries no permanent id cannot contradict the
		// stored one, and is matched by the name as it always was.
		if (!isBlank(user.getOauth2Subject()) && subject != null && !user.getOauth2Subject().equals(subject)) {
			return Refusal.PERMANENT_ID_MISMATCH;
		}
		return null;
	}

	/**
	 * Whether a user found under a name of the old claim list is one to adopt: of this
	 * provider, bound to no configuration yet, and not known under another permanent
	 * id.
	 */
	private static boolean isAdoptable(EditableUser candidate, AuthProvider provider, String subject) {
		return candidate != null && candidate.getAuthProvider() == provider
				&& isBlank(candidate.getOauth2RegistrationId()) && (isBlank(candidate.getOauth2Subject())
						|| subject == null || candidate.getOauth2Subject().equals(subject));
	}

	/** The name of the first claim that is present and not blank, or {@code null}. */
	private static String firstPresent(Map<String, Object> claims, List<String> names) {
		for (String name : names) {
			if (claim(claims, name) != null) {
				return name;
			}
		}
		return null;
	}

	/** The value of a claim, trimmed; {@code null} when it is absent or blank. */
	private static String claim(Map<String, Object> claims, String name) {
		if (claims == null || name == null) {
			return null;
		}
		Object value = claims.get(name);
		if (value == null) {
			return null;
		}
		String text = value.toString().trim();
		return text.isEmpty() ? null : text;
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
