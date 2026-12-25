/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.oauth2.AmbiguousOauth2SubjectException;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.Oauth2UserResolution.MatchedBy;
import ai.gebo.security.services.impl.Oauth2UserResolution.Refusal;
import ai.gebo.security.services.impl.Oauth2UserResolution.Status;

/**
 * The one rule that says which Gebo.ai user a person who signed in through an OAuth2
 * login configuration is: the permanent id first, then the field the configuration
 * matches by, read as the lower-cased username; the checks on a user found by its
 * name; the adoption of a user created under the old claim list; and what is
 * answered when there is nobody.
 */
class Oauth2UserResolverTest {

	private static final String CONFIGURATION = "keycloak-company";
	private static final String SUBJECT = "0b0e5b1c-permanent-id";
	private static final String EMAIL = "anna.bianchi@example.com";

	private IGUsersAdminService users;
	private Oauth2UserResolver resolver;

	@BeforeEach
	void setUp() {
		users = mock(IGUsersAdminService.class);
		resolver = new Oauth2UserResolver(users);
	}

	private static Oauth2RuntimeConfiguration configuration(AuthProvider provider, Oauth2UserMatching matching) {
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(CONFIGURATION);
		configuration.setProvider(provider);
		configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		configuration.setUserMatching(matching);
		return configuration;
	}

	private static Oauth2RuntimeConfiguration keycloakByEmail() {
		return configuration(AuthProvider.keycloak, null);
	}

	private static Map<String, Object> claims(Object... namesAndValues) {
		Map<String, Object> claims = new LinkedHashMap<>();
		for (int i = 0; i < namesAndValues.length; i += 2) {
			claims.put((String) namesAndValues[i], namesAndValues[i + 1]);
		}
		return claims;
	}

	private static EditableUser user(String username, AuthProvider provider, String registrationId, String subject) {
		EditableUser user = new EditableUser();
		user.setUsername(username);
		user.setAuthProvider(provider);
		user.setOauth2RegistrationId(registrationId);
		user.setOauth2Subject(subject);
		return user;
	}

	private EditableUser stored(String username, AuthProvider provider, String registrationId, String subject) {
		EditableUser user = user(username, provider, registrationId, subject);
		when(users.findUserByUsername(username)).thenReturn(user);
		return user;
	}

	// --- 1. the permanent id ---------------------------------------------------

	/** Renamed at the provider, the person keeps the account: the name is not even looked for. */
	@Test
	void theUserThatCarriesThePermanentIdIsTheUserWhateverWasRenamed() {
		EditableUser bound = user("anna.rossi@example.com", AuthProvider.keycloak, CONFIGURATION, SUBJECT);
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT)).thenReturn(bound);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.USER_FOUND);
		assertThat(resolution.getMatchedBy()).isEqualTo(MatchedBy.PERMANENT_ID);
		assertThat(resolution.getUser()).isSameAs(bound);
		assertThat(resolution.getUsernameClaim()).isEqualTo("sub");
		// the stored username, with the e-mail the provider gives now
		assertThat(resolution.getIdentity()).isEqualTo(new Oauth2UserIdentity("anna.rossi@example.com",
				AuthProvider.keycloak, CONFIGURATION, SUBJECT, EMAIL));
		verify(users, never()).findUserByUsername(anyString());
	}

	@Test
	void aUserThatCarriesThePermanentIdButIsOfAnotherProviderIsRefused() {
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
				.thenReturn(user("anna", AuthProvider.google, CONFIGURATION, SUBJECT));

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.REFUSED);
		assertThat(resolution.getRefusal()).isEqualTo(Refusal.AUTH_PROVIDER_MISMATCH);
	}

	/** Two users under one permanent id: either would be a guess. */
	@Test
	void aPermanentIdThatTwoUsersCarryIsRefused() {
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
				.thenThrow(new AmbiguousOauth2SubjectException("2 users carry the same permanent id"));

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.REFUSED);
		assertThat(resolution.getRefusal()).isEqualTo(Refusal.AMBIGUOUS_PERMANENT_ID);
		assertThat(resolution.getReasonCode()).isEqualTo("ambiguousPermanentId");
		verify(users, never()).findUserByUsername(anyString());
	}

	/** A user store that does not answer is an outage: it is not turned into a refused identity. */
	@Test
	void aLookupThatFailsIsNotARefusal() {
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT))
				.thenThrow(new IllegalStateException("the user store does not answer"));

		assertThatThrownBy(() -> resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL)))
				.isInstanceOf(IllegalStateException.class).isNotInstanceOf(AmbiguousOauth2SubjectException.class)
				.hasMessageContaining("does not answer");
	}

	/**
	 * Microsoft gives a different "sub" to each client application and the same "oid"
	 * to all of them: the permanent id is the "oid".
	 */
	@Test
	void microsoftUsersAreToldByTheirOidNotByTheirSub() {
		EditableUser bound = user(EMAIL, AuthProvider.microsoft, CONFIGURATION, "oid-of-anna");
		when(users.findUserByOauth2Subject(CONFIGURATION, "oid-of-anna")).thenReturn(bound);

		Oauth2UserResolution resolution = resolver.resolve(configuration(AuthProvider.microsoft, null),
				claims("sub", "sub-for-another-client", "oid", "oid-of-anna"));

		assertThat(resolution.getMatchedBy()).isEqualTo(MatchedBy.PERMANENT_ID);
		assertThat(resolution.getUsernameClaim()).isEqualTo("oid");
		assertThat(resolution.getIdentity().getOauth2Subject()).isEqualTo("oid-of-anna");
		verify(users, never()).findUserByOauth2Subject(CONFIGURATION, "sub-for-another-client");
	}

	/** A Microsoft token with no "oid" carries no permanent id: its "sub" is not taken for one. */
	@Test
	void aMicrosoftSubIsNeverTakenForThePermanentId() {
		stored(EMAIL, AuthProvider.microsoft, null, null);

		Oauth2UserResolution resolution = resolver.resolve(configuration(AuthProvider.microsoft, null),
				claims("sub", "sub-for-this-client", "email", EMAIL));

		assertThat(resolution.getMatchedBy()).isEqualTo(MatchedBy.CONFIGURED_FIELD);
		assertThat(resolution.getIdentity().getOauth2Subject()).isNull();
		verify(users, never()).findUserByOauth2Subject(anyString(), anyString());
	}

	// --- 2. and 4. the configured field, as the username -------------------------

	@Test
	void aConfigurationThatStatesNothingMatchesByEmail() {
		EditableUser invited = stored(EMAIL, AuthProvider.keycloak, CONFIGURATION, null);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(),
				claims("sub", SUBJECT, "email", EMAIL, "preferred_username", "abianchi"));

		assertThat(resolution.getStatus()).isEqualTo(Status.USER_FOUND);
		assertThat(resolution.getMatchedBy()).isEqualTo(MatchedBy.CONFIGURED_FIELD);
		assertThat(resolution.getUser()).isSameAs(invited);
		assertThat(resolution.getUsernameClaim()).isEqualTo("email");
		assertThat(resolution.getFieldClaims()).containsExactly("email");
		verify(users, never()).findUserByUsername("abianchi");
	}

	/** Usernames are stored lower-cased: a provider that writes its e-mails in mixed case finds its user. */
	@Test
	void theUsernameIsLookedUpTrimmedAndLowerCased() {
		EditableUser invited = stored(EMAIL, AuthProvider.keycloak, null, null);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(),
				claims("email", "  Anna.Bianchi@Example.COM "));

		assertThat(resolution.getUser()).isSameAs(invited);
		assertThat(resolution.getIdentity().getUsername()).isEqualTo(EMAIL);
		assertThat(resolution.getIdentity().getEmail()).isEqualTo(EMAIL);
		verify(users, never()).findUserByUsername("  Anna.Bianchi@Example.COM ");
		verify(users, never()).findUserByUsername("Anna.Bianchi@Example.COM");
	}

	@Test
	void byLoginNameTheUsernameIsTheProvidersLoginName() {
		EditableUser invited = stored("abianchi", AuthProvider.keycloak, CONFIGURATION, null);

		Oauth2UserResolution resolution = resolver.resolve(
				configuration(AuthProvider.keycloak, Oauth2UserMatching.LOGIN_NAME),
				claims("sub", SUBJECT, "email", EMAIL, "preferred_username", "ABianchi"));

		assertThat(resolution.getMatchedBy()).isEqualTo(MatchedBy.CONFIGURED_FIELD);
		assertThat(resolution.getUser()).isSameAs(invited);
		assertThat(resolution.getUsernameClaim()).isEqualTo("preferred_username");
		// the e-mail is still what the provider says, though it is not the username
		assertThat(resolution.getIdentity()).isEqualTo(
				new Oauth2UserIdentity("abianchi", AuthProvider.keycloak, CONFIGURATION, SUBJECT, EMAIL));
		verify(users, never()).findUserByUsername(EMAIL);
	}

	/** The id token of Cognito names the login "cognito:username". */
	@Test
	void aCognitoIdTokenGivesItsLoginNameAsCognitoUsername() {
		stored("abianchi", AuthProvider.aws_cognito, CONFIGURATION, null);

		Oauth2UserResolution resolution = resolver.resolve(
				configuration(AuthProvider.aws_cognito, Oauth2UserMatching.LOGIN_NAME),
				claims("sub", SUBJECT, "cognito:username", "abianchi", "email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.USER_FOUND);
		assertThat(resolution.getUsernameClaim()).isEqualTo("cognito:username");
	}

	/** The access token of Cognito names it "username", and carries no e-mail. */
	@Test
	void aCognitoAccessTokenGivesItsLoginNameAsUsername() {
		stored("abianchi", AuthProvider.aws_cognito, CONFIGURATION, null);

		Oauth2UserResolution resolution = resolver.resolve(
				configuration(AuthProvider.aws_cognito, Oauth2UserMatching.LOGIN_NAME),
				claims("sub", SUBJECT, "cognito:username", "  ", "username", "abianchi"));

		assertThat(resolution.getStatus()).isEqualTo(Status.USER_FOUND);
		assertThat(resolution.getUsernameClaim()).isEqualTo("username");
		assertThat(resolution.getFieldClaims()).containsExactly("cognito:username", "username");
		assertThat(resolution.getIdentity().getEmail()).isNull();
	}

	// --- 3. the field missing ----------------------------------------------------

	@Test
	void aTokenWithoutTheEmailOfAnEmailConfigurationHasItsFieldMissing() {
		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(),
				claims("sub", SUBJECT, "scope", "openid"));

		assertThat(resolution.getStatus()).isEqualTo(Status.FIELD_MISSING);
		assertThat(resolution.getReasonCode()).isEqualTo("noUsernameClaim");
		assertThat(resolution.getFieldClaims()).containsExactly("email");
		assertThat(resolution.getUser()).isNull();
		// what the token does say is kept, for the caller that asks the provider
		assertThat(resolution.getIdentity())
				.isEqualTo(new Oauth2UserIdentity(null, AuthProvider.keycloak, CONFIGURATION, SUBJECT, null));
	}

	@Test
	void aBlankFieldIsAMissingField() {
		assertThat(resolver.resolve(keycloakByEmail(), claims("email", "   ")).getStatus())
				.isEqualTo(Status.FIELD_MISSING);
		assertThat(resolver.resolve(keycloakByEmail(), null).getStatus()).isEqualTo(Status.FIELD_MISSING);
	}

	/** By login name, the e-mail is not a second choice for the username. */
	@Test
	void byLoginNameAnEmailAloneIsAMissingField() {
		stored(EMAIL, AuthProvider.keycloak, CONFIGURATION, null);

		Oauth2UserResolution resolution = resolver.resolve(
				configuration(AuthProvider.keycloak, Oauth2UserMatching.LOGIN_NAME), claims("email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.FIELD_MISSING);
		assertThat(resolution.getFieldClaims()).containsExactly("preferred_username");
	}

	// --- 5. the checks on a user found by its name --------------------------------

	@Test
	void aUserOfThatNameOfAnotherProviderIsRefused() {
		EditableUser local = stored(EMAIL, AuthProvider.local, null, null);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.REFUSED);
		assertThat(resolution.getRefusal()).isEqualTo(Refusal.AUTH_PROVIDER_MISMATCH);
		assertThat(resolution.getReasonCode()).isEqualTo("authProviderMismatch");
		// for the audit, which names the provider the account is registered against
		assertThat(resolution.getUser()).isSameAs(local);
		assertThat(resolution.getMatchedBy()).isNull();
	}

	@Test
	void aUserOfThatNameOfAnotherConfigurationIsRefused() {
		stored(EMAIL, AuthProvider.keycloak, "keycloak-partners", null);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.REFUSED);
		assertThat(resolution.getRefusal()).isEqualTo(Refusal.OTHER_LOGIN_CONFIGURATION);
		assertThat(resolution.getReasonCode()).isEqualTo("otherLoginConfiguration");
	}

	/** The name is the same and the person is not: somebody else now holds it at the provider. */
	@Test
	void aUserOfThatNameKnownUnderAnotherPermanentIdIsRefused() {
		stored(EMAIL, AuthProvider.keycloak, CONFIGURATION, "the-id-of-who-left");

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.REFUSED);
		assertThat(resolution.getRefusal()).isEqualTo(Refusal.PERMANENT_ID_MISMATCH);
		assertThat(resolution.getReasonCode()).isEqualTo("permanentIdMismatch");
	}

	/** Stored before users were bound to a configuration: accepted on its provider. */
	@Test
	void aUserWithNoConfigurationYetIsAcceptedWhenItsProviderMatches() {
		EditableUser old = stored(EMAIL, AuthProvider.keycloak, null, null);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.USER_FOUND);
		assertThat(resolution.getUser()).isSameAs(old);
		assertThat(resolution.isIdentityToRecord()).isTrue();
	}

	@Test
	void aTokenThatCarriesNoPermanentIdCannotContradictTheStoredOne() {
		stored(EMAIL, AuthProvider.keycloak, CONFIGURATION, SUBJECT);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(), claims("email", EMAIL));

		assertThat(resolution.getStatus()).isEqualTo(Status.USER_FOUND);
		assertThat(resolution.getMatchedBy()).isEqualTo(MatchedBy.CONFIGURED_FIELD);
	}

	// --- 6. nobody -----------------------------------------------------------------

	@Test
	void anIdentityNobodyCarriesIsAnsweredWithWhatAUserWouldBeCreatedFrom() {
		Oauth2UserResolution resolution = resolver.resolve(
				configuration(AuthProvider.keycloak, Oauth2UserMatching.LOGIN_NAME),
				claims("sub", SUBJECT, "email", "Anna.Bianchi@Example.com", "preferred_username", "ABianchi"));

		assertThat(resolution.getStatus()).isEqualTo(Status.NO_USER);
		assertThat(resolution.getReasonCode()).isEqualTo("unknownIdentity");
		assertThat(resolution.getUser()).isNull();
		assertThat(resolution.getMatchedBy()).isNull();
		assertThat(resolution.getUsernameClaim()).isEqualTo("preferred_username");
		assertThat(resolution.getIdentity()).isEqualTo(
				new Oauth2UserIdentity("abianchi", AuthProvider.keycloak, CONFIGURATION, SUBJECT, EMAIL));
		assertThat(resolution.isIdentityToRecord()).isFalse();
	}

	// --- 7. the adoption of a user created under the old claim list -----------------

	/**
	 * A Cognito access token carries no e-mail: the old list created its user under
	 * the "sub". The same token finds that user, though its configured field is
	 * missing.
	 */
	@Test
	void aUserCreatedUnderTheSubOfATokenWithoutEmailIsAdopted() {
		EditableUser old = stored(SUBJECT, AuthProvider.aws_cognito, null, null);

		Oauth2UserResolution resolution = resolver.resolve(configuration(AuthProvider.aws_cognito, null),
				claims("sub", SUBJECT, "username", "abianchi"));

		assertThat(resolution.getStatus()).isEqualTo(Status.USER_FOUND);
		assertThat(resolution.getMatchedBy()).isEqualTo(MatchedBy.ADOPTED);
		assertThat(resolution.getUser()).isSameAs(old);
		assertThat(resolution.getUsernameClaim()).isEqualTo("sub");
		assertThat(resolution.getIdentity().getUsername()).isEqualTo(SUBJECT);
		assertThat(resolution.isIdentityToRecord()).isTrue();
	}

	/** The browser login of the same person carries the e-mail, which finds nobody: the old user is still theirs. */
	@Test
	void aUserCreatedUnderAnOldNameIsAdoptedWhenTheConfiguredFieldFindsNobody() {
		EditableUser old = stored("abianchi", AuthProvider.aws_cognito, null, null);

		Oauth2UserResolution resolution = resolver.resolve(configuration(AuthProvider.aws_cognito, null),
				claims("sub", SUBJECT, "email", EMAIL, "cognito:username", "ABianchi"));

		assertThat(resolution.getMatchedBy()).isEqualTo(MatchedBy.ADOPTED);
		assertThat(resolution.getUser()).isSameAs(old);
		assertThat(resolution.getUsernameClaim()).isEqualTo("cognito:username");
		// the account keeps its username, and gets the e-mail the provider says
		assertThat(resolution.getIdentity()).isEqualTo(
				new Oauth2UserIdentity("abianchi", AuthProvider.aws_cognito, CONFIGURATION, SUBJECT, EMAIL));
	}

	/** Once: each name of the old list in its order, and the name already looked for is not asked again. */
	@Test
	void theOldNamesAreTriedOnceInTheirOrder() {
		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(),
				claims("sub", SUBJECT, "email", EMAIL, "preferred_username", "abianchi", "upn", "anna@corp"));

		assertThat(resolution.getStatus()).isEqualTo(Status.NO_USER);
		InOrder order = inOrder(users);
		order.verify(users).findUserByOauth2Subject(CONFIGURATION, SUBJECT);
		order.verify(users).findUserByUsername(EMAIL);
		order.verify(users).findUserByUsername("abianchi");
		order.verify(users).findUserByUsername("anna@corp");
		order.verify(users).findUserByUsername(SUBJECT);
		order.verifyNoMoreInteractions();
	}

	@Test
	void aUserBoundToAConfigurationIsNotAdopted() {
		stored("abianchi", AuthProvider.keycloak, "keycloak-partners", null);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(),
				claims("sub", SUBJECT, "email", EMAIL, "preferred_username", "abianchi"));

		assertThat(resolution.getStatus()).isEqualTo(Status.NO_USER);
		assertThat(resolution.getIdentity().getUsername()).isEqualTo(EMAIL);
	}

	@Test
	void aUserOfAnotherProviderIsNotAdopted() {
		stored("abianchi", AuthProvider.local, null, null);

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(),
				claims("sub", SUBJECT, "email", EMAIL, "preferred_username", "abianchi"));

		assertThat(resolution.getStatus()).isEqualTo(Status.NO_USER);
	}

	@Test
	void aUserKnownUnderAnotherPermanentIdIsNotAdopted() {
		stored("abianchi", AuthProvider.keycloak, null, "the-id-of-who-left");

		Oauth2UserResolution resolution = resolver.resolve(keycloakByEmail(),
				claims("sub", SUBJECT, "email", EMAIL, "preferred_username", "abianchi"));

		assertThat(resolution.getStatus()).isEqualTo(Status.NO_USER);
	}

	// --- the configuration ---------------------------------------------------------

	@Test
	void onlyALoginConfigurationOfAnOauth2ProviderHasUsers() {
		Oauth2RuntimeConfiguration notForLogins = keycloakByEmail();
		notForLogins.setConfigurationType(null);
		Oauth2RuntimeConfiguration notOauth2 = configuration(AuthProvider.local, null);
		Oauth2RuntimeConfiguration noId = keycloakByEmail();
		noId.setRegistrationId(" ");

		for (Oauth2RuntimeConfiguration configuration : new Oauth2RuntimeConfiguration[] { null, notForLogins,
				notOauth2, noId }) {
			Oauth2UserResolution resolution = resolver.resolve(configuration, claims("sub", SUBJECT, "email", EMAIL));

			assertThat(resolution.getStatus()).isEqualTo(Status.REFUSED);
			assertThat(resolution.getRefusal()).isEqualTo(Refusal.NOT_A_LOGIN_CONFIGURATION);
			assertThat(resolution.getIdentity()).isNotNull();
		}
		verify(users, never()).findUserByUsername(anyString());
		verify(users, never()).findUserByOauth2Subject(any(), any());
	}

	// --- what a sign-in learned ------------------------------------------------------

	@Test
	void aUserThatCarriesAllTheSignInSaysHasNothingToRecord() {
		EditableUser bound = user(EMAIL, AuthProvider.keycloak, CONFIGURATION, SUBJECT);
		bound.setEmail(EMAIL);
		when(users.findUserByOauth2Subject(CONFIGURATION, SUBJECT)).thenReturn(bound);

		assertThat(resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL)).isIdentityToRecord())
				.isFalse();
		// a token that carries no e-mail says nothing of the stored one
		assertThat(resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT)).isIdentityToRecord()).isFalse();
		// another e-mail is something to write
		assertThat(resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", "anna@new.example"))
				.isIdentityToRecord()).isTrue();
	}

	@Test
	void aUserWithoutItsPermanentIdHasItToRecord() {
		EditableUser invited = stored(EMAIL, AuthProvider.keycloak, CONFIGURATION, null);
		invited.setEmail(EMAIL);

		assertThat(resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL)).isIdentityToRecord())
				.isTrue();
		assertThat(resolver.resolve(keycloakByEmail(), claims("email", EMAIL)).isIdentityToRecord()).isFalse();
	}

	/** The resolver reads: creating and recording are its callers'. */
	@Test
	void theResolverNeverWrites() {
		stored(EMAIL, AuthProvider.keycloak, null, null);

		resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", EMAIL));
		resolver.resolve(keycloakByEmail(), claims("sub", SUBJECT, "email", "nobody@example.com"));

		verify(users, never()).createUserIfNotExists(any());
		verify(users, never()).recordOauth2Identity(any());
		verify(users, never()).updateUser(any());
		verify(users, never()).insertUser(any(), any());
	}
}
