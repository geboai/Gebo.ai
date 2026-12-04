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

import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;

/**
 * What {@link Oauth2UserResolver} found for a validated login or token: the Gebo.ai
 * user and how it was matched, or no user, or the configured field missing from the
 * claims, or a refusal with its reason.
 *
 * <p>
 * It only says what was found. Creating the user that is missing, according to the
 * login policy, and writing what the sign-in learned are the caller's.
 * </p>
 */
public final class Oauth2UserResolution {

	/** The four answers of the resolver. */
	public enum Status {
		/** A Gebo.ai user was matched: {@link #getUser()} and {@link #getMatchedBy()}. */
		USER_FOUND,
		/** The identity is readable and no user carries it: the login policy decides. */
		NO_USER,
		/**
		 * The claims carry neither a permanent id that is known nor the field the
		 * configuration matches by: there is no username to look for.
		 */
		FIELD_MISSING,
		/** The identity may not sign in through this configuration: {@link #getRefusal()}. */
		REFUSED
	}

	/** How the user was matched. */
	public enum MatchedBy {
		/** By the login configuration and the permanent id the provider gave the person. */
		PERMANENT_ID,
		/** By the field the configuration matches by, read as the username. */
		CONFIGURED_FIELD,
		/**
		 * A user created before users were bound to a configuration, found under the
		 * username the old claim list gave it.
		 */
		ADOPTED
	}

	/** Why an identity is refused, with the code written in the audit events. */
	public enum Refusal {
		/** The configuration is missing, is not for logins or is not of an OAuth2 provider. */
		NOT_A_LOGIN_CONFIGURATION("notALoginConfiguration"),
		/** The user of that name signs in through another provider. */
		AUTH_PROVIDER_MISMATCH("authProviderMismatch"),
		/** The user of that name belongs to another login configuration. */
		OTHER_LOGIN_CONFIGURATION("otherLoginConfiguration"),
		/**
		 * The user of that name carries another permanent id: somebody else now holds
		 * the name at the provider.
		 */
		PERMANENT_ID_MISMATCH("permanentIdMismatch"),
		/** More than one user of the configuration carries the permanent id. */
		AMBIGUOUS_PERMANENT_ID("ambiguousPermanentId");

		private final String code;

		Refusal(String code) {
			this.code = code;
		}

		public String getCode() {
			return code;
		}
	}

	/** The reason code of {@link Status#NO_USER}. */
	public static final String REASON_UNKNOWN_IDENTITY = "unknownIdentity";
	/** The reason code of {@link Status#FIELD_MISSING}. */
	public static final String REASON_FIELD_MISSING = "noUsernameClaim";

	private final Status status;
	private final EditableUser user;
	private final MatchedBy matchedBy;
	private final Oauth2UserIdentity identity;
	private final String usernameClaim;
	private final List<String> fieldClaims;
	private final Refusal refusal;

	private Oauth2UserResolution(Status status, EditableUser user, MatchedBy matchedBy, Oauth2UserIdentity identity,
			String usernameClaim, List<String> fieldClaims, Refusal refusal) {
		this.status = status;
		this.user = user;
		this.matchedBy = matchedBy;
		this.identity = identity;
		this.usernameClaim = usernameClaim;
		this.fieldClaims = fieldClaims != null ? List.copyOf(fieldClaims) : List.of();
		this.refusal = refusal;
	}

	static Oauth2UserResolution found(EditableUser user, MatchedBy matchedBy, Oauth2UserIdentity identity,
			String usernameClaim, List<String> fieldClaims) {
		return new Oauth2UserResolution(Status.USER_FOUND, user, matchedBy, identity, usernameClaim, fieldClaims,
				null);
	}

	static Oauth2UserResolution noUser(Oauth2UserIdentity identity, String usernameClaim, List<String> fieldClaims) {
		return new Oauth2UserResolution(Status.NO_USER, null, null, identity, usernameClaim, fieldClaims, null);
	}

	static Oauth2UserResolution fieldMissing(Oauth2UserIdentity identity, List<String> fieldClaims) {
		return new Oauth2UserResolution(Status.FIELD_MISSING, null, null, identity, null, fieldClaims, null);
	}

	static Oauth2UserResolution refused(Refusal refusal, EditableUser user, Oauth2UserIdentity identity,
			String usernameClaim, List<String> fieldClaims) {
		return new Oauth2UserResolution(Status.REFUSED, user, null, identity, usernameClaim, fieldClaims, refusal);
	}

	public Status getStatus() {
		return status;
	}

	public boolean isUserFound() {
		return status == Status.USER_FOUND;
	}

	public boolean isNoUser() {
		return status == Status.NO_USER;
	}

	public boolean isFieldMissing() {
		return status == Status.FIELD_MISSING;
	}

	public boolean isRefused() {
		return status == Status.REFUSED;
	}

	/**
	 * The user matched; for a refusal, the user of that name the identity was refused
	 * for, when there is one. {@code null} otherwise.
	 */
	public EditableUser getUser() {
		return user;
	}

	/** How the user was matched; {@code null} unless a user was found. */
	public MatchedBy getMatchedBy() {
		return matchedBy;
	}

	/**
	 * The identity read from the claims. Its username is the one of the user found,
	 * else the one the configured field gives, else {@code null}. Never {@code null}
	 * itself.
	 */
	public Oauth2UserIdentity getIdentity() {
		return identity;
	}

	/**
	 * The NAME of the claim that named the user: the permanent-id claim, the claim of
	 * the configured field, or the claim of the old list an adopted user was found
	 * under. {@code null} when no claim named anybody.
	 */
	public String getUsernameClaim() {
		return usernameClaim;
	}

	/** The NAMES of the claims the configured field is read from, in their order. */
	public List<String> getFieldClaims() {
		return fieldClaims;
	}

	/** Why the identity is refused; {@code null} unless it is. */
	public Refusal getRefusal() {
		return refusal;
	}

	/**
	 * The machine-readable reason why no user is answered, for the audit events;
	 * {@code null} when a user was found.
	 */
	public String getReasonCode() {
		switch (status) {
		case NO_USER:
			return REASON_UNKNOWN_IDENTITY;
		case FIELD_MISSING:
			return REASON_FIELD_MISSING;
		case REFUSED:
			return refusal.getCode();
		default:
			return null;
		}
	}

	/**
	 * Whether this sign-in learned something the user found does not carry yet: its
	 * login configuration, its permanent id, or another e-mail. A request that
	 * learned nothing must not write.
	 */
	public boolean isIdentityToRecord() {
		if (status != Status.USER_FOUND)
			return false;
		// none or an empty one: a user stored before users were bound to a configuration
		if (user.getOauth2RegistrationId() == null || user.getOauth2RegistrationId().isBlank())
			return true;
		if (identity.getOauth2Subject() != null && user.getOauth2Subject() == null)
			return true;
		// A sign-in that carries no e-mail says nothing of the stored one.
		return identity.getEmail() != null && !identity.getEmail().equals(user.getEmail());
	}
}
