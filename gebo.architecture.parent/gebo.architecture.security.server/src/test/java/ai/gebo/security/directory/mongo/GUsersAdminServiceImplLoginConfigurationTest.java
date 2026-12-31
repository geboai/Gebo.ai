package ai.gebo.security.directory.mongo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.architecture.environment.ArchitectureType;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.repository.UsersGroupRepository;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGUserPasswordService;
import ai.gebo.security.services.IGeboSystemUserService;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import ai.gebo.security.services.impl.AclGrantedAccessorServiceImpl;
import ai.gebo.security.services.impl.GUserAdminHookServiceRepositoryPatternImpl;

/**
 * A user that signs in through an OAuth2 provider belongs to one login
 * configuration, and the service that writes users holds an administrator to it.
 *
 * <p>
 * The sign-in looks for its user among those of the configuration it ran through.
 * A user bound to no configuration, to one that does not exist, to one that is not
 * for logins or to one of another provider could never be found by it, so none of
 * them is stored. And the permanent id the provider gave a person is written by the
 * sign-in alone: an administrator can clear it, to let in again a person the
 * provider now knows under another id, and can never choose it.
 * </p>
 */
class GUsersAdminServiceImplLoginConfigurationTest {

	private static final String LOGIN_CONFIGURATION = "keycloak-company";
	private static final String SUBJECT = "0b0e5b1c-permanent-id";

	private UserRepository users;
	private IGUserPasswordService passwords;
	private IGOauth2RuntimeConfigurationDao configurations;
	private RecordingAuditLogger auditLogger;
	private GUsersAdminServiceImpl service;

	@BeforeEach
	void setUp() {
		users = mock(UserRepository.class);
		passwords = mock(IGUserPasswordService.class);
		configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		auditLogger = new RecordingAuditLogger();
		AclGrantedAccessorServiceImpl accessors = mock(AclGrantedAccessorServiceImpl.class);
		when(accessors.getUniqueId(any(ai.gebo.security.model.UserInfos.class))).thenReturn("user:someone");
		service = new GUsersAdminServiceImpl(users, mock(UsersGroupRepository.class), passwords, accessors,
				mock(IAclAliasesDao.class), mock(IGeboSystemUserService.class), auditLogger, configurations,
				new GUserAdminHookServiceRepositoryPatternImpl(null), null, null);
		when(users.findById(anyString())).thenReturn(Optional.empty());
		when(users.insert(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(users.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
		configuration(LOGIN_CONFIGURATION, AuthProvider.keycloak, Oauth2ConfigurationType.AUTHENTICATION);
	}

	private void configuration(String id, AuthProvider provider, Oauth2ConfigurationType type) {
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(id);
		configuration.setProvider(provider);
		configuration.setConfigurationType(type);
		when(configurations.findByCode(id)).thenReturn(configuration);
	}

	private static EditableUser user(AuthProvider provider, String registrationId) {
		EditableUser user = new EditableUser();
		user.setUsername("jdoe");
		user.setName("John");
		user.setSourname("Doe");
		user.setRoles(List.of("USER"));
		user.setDisabled(false);
		user.setAuthProvider(provider);
		user.setOauth2RegistrationId(registrationId);
		return user;
	}

	/** The user as the store holds it, for the updates. */
	private User stored(AuthProvider provider, String registrationId, String subject) {
		User user = new User();
		user.assignValues(user(provider, registrationId));
		user.setOauth2Subject(subject);
		when(users.findById("jdoe")).thenReturn(Optional.of(user));
		return user;
	}

	private User inserted() {
		ArgumentCaptor<User> written = ArgumentCaptor.forClass(User.class);
		verify(users).insert(written.capture());
		return written.getValue();
	}

	private User saved() {
		ArgumentCaptor<User> written = ArgumentCaptor.forClass(User.class);
		verify(users).save(written.capture());
		return written.getValue();
	}

	private void assertRefusedInsert(EditableUser user, String... messageParts) throws Exception {
		assertThatThrownBy(() -> service.insertUser(user, "A-password-1!")).isInstanceOf(IllegalStateException.class)
				.hasMessageContainingAll(messageParts);
		// refused before anything is written: no user, and no password secret left behind
		verify(users, never()).insert(any(User.class));
		verify(passwords, never()).storePassword(anyString(), anyString());
		assertThat(auditLogger.events).hasSize(1);
		assertThat(auditLogger.events.get(0).getAction()).isEqualTo(SecurityAuditTaxonomy.Action.USER_INSERT);
		assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
		assertThat((String) auditLogger.events.get(0).getDetails().get("error")).contains(messageParts);
	}

	private void assertRefusedUpdate(EditableUser user, String... messageParts) {
		assertThatThrownBy(() -> service.updateUser(user)).isInstanceOf(IllegalStateException.class)
				.hasMessageContainingAll(messageParts);
		verify(users, never()).save(any(User.class));
		assertThat(auditLogger.events).hasSize(1);
		assertThat(auditLogger.events.get(0).getAction()).isEqualTo(SecurityAuditTaxonomy.Action.USER_UPDATE);
		assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
		assertThat((String) auditLogger.events.get(0).getDetails().get("error")).contains(messageParts);
	}

	// --- insert ---------------------------------------------------------------

	@Test
	void anOauth2UserIsInsertedWithItsLoginConfiguration() throws Exception {
		EditableUser user = user(AuthProvider.keycloak, LOGIN_CONFIGURATION);
		user.setEmail(" John.Doe@Example.com ");

		EditableUser out = service.insertUser(user, "A-password-1!");

		assertThat(inserted().getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		assertThat(inserted().getEmail()).isEqualTo("john.doe@example.com");
		assertThat(out.getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		assertThat(out.getEmail()).isEqualTo("john.doe@example.com");
		assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("newOauth2RegistrationId",
				LOGIN_CONFIGURATION);
	}

	@Test
	void anOauth2UserWithoutALoginConfigurationIsRefused() throws Exception {
		assertRefusedInsert(user(AuthProvider.keycloak, null), "keycloak", "oauth2RegistrationId");
	}

	@Test
	void anEmptyLoginConfigurationIsNone() throws Exception {
		assertRefusedInsert(user(AuthProvider.keycloak, "  "), "keycloak", "oauth2RegistrationId");
	}

	@Test
	void aLoginConfigurationThatDoesNotExistIsRefused() throws Exception {
		assertRefusedInsert(user(AuthProvider.keycloak, "keycloak-gone"), "keycloak-gone", "does not exist");
	}

	/** A configuration that connects a content system signs nobody in. */
	@Test
	void aConfigurationThatIsNotForLoginsIsRefused() throws Exception {
		configuration("keycloak-connector", AuthProvider.keycloak, Oauth2ConfigurationType.INTEGRATION);

		assertRefusedInsert(user(AuthProvider.keycloak, "keycloak-connector"), "keycloak-connector",
				"not a login configuration");
	}

	@Test
	void aLoginConfigurationOfAnotherProviderIsRefused() throws Exception {
		configuration("google-1", AuthProvider.google, Oauth2ConfigurationType.AUTHENTICATION);

		assertRefusedInsert(user(AuthProvider.keycloak, "google-1"), "google-1", "google", "keycloak");
	}

	/** A local or LDAP user signs in through no configuration, and is bound to none. */
	@Test
	void aLocalOrLdapUserCarriesNoLoginConfiguration() throws Exception {
		assertRefusedInsert(user(AuthProvider.local, LOGIN_CONFIGURATION), "local", "must be empty");
		auditLogger.events.clear();
		assertRefusedInsert(user(AuthProvider.ldap, LOGIN_CONFIGURATION), "ldap", "must be empty");
	}

	/** The form asks no password for a user that signs in at the provider: the store gets one nobody knows. */
	@Test
	void anOauth2UserIsInsertedWithoutAPassword() throws Exception {
		service.insertUser(user(AuthProvider.keycloak, LOGIN_CONFIGURATION), null);
		assertThat(inserted().getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		service.insertUser(user(AuthProvider.keycloak, LOGIN_CONFIGURATION), "  ");

		org.mockito.ArgumentCaptor<String> stored = org.mockito.ArgumentCaptor.forClass(String.class);
		verify(passwords, org.mockito.Mockito.times(2)).storePassword(anyString(), stored.capture());
		assertThat(stored.getAllValues()).allSatisfy(password -> assertThat(password).isNotBlank());
		assertThat(stored.getAllValues().get(0)).isNotEqualTo(stored.getAllValues().get(1));
	}

	@Test
	void aLocalUserStillNeedsAPassword() throws Exception {
		assertThatThrownBy(() -> service.insertUser(user(AuthProvider.local, null), null))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("Empty password");
		assertThatThrownBy(() -> service.insertUser(user(AuthProvider.local, null), " "))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("Empty password");
		verify(passwords, never()).storePassword(anyString(), anyString());
	}

	@Test
	void aLocalUserIsInsertedAsBefore() throws Exception {
		service.insertUser(user(AuthProvider.local, null), "A-password-1!");

		assertThat(inserted().getOauth2RegistrationId()).isNull();
		// no configuration is read for a user that has none
		verify(configurations, never()).findByCode(anyString());
	}

	/** Typed by hand, the permanent id would bind the account to whoever holds it at the provider. */
	@Test
	void anAdministratorCannotInsertAPermanentId() throws Exception {
		EditableUser user = user(AuthProvider.keycloak, LOGIN_CONFIGURATION);
		user.setOauth2Subject(SUBJECT);

		assertRefusedInsert(user, "oauth2Subject", "sign-in");
	}

	// --- the automatic onboarding -----------------------------------------------

	private static Oauth2UserIdentity identity(String registrationId, String subject, String email) {
		return new Oauth2UserIdentity("jdoe", AuthProvider.keycloak, registrationId, subject, email);
	}

	/**
	 * The onboarding of a person who signed in knows which configuration the sign-in
	 * ran through, and creates its user with what the sign-in learned: the permanent
	 * id too, which an administrator may not write.
	 */
	@Test
	void theAutomaticOnboardingCreatesItsUserWithWhatTheSignInLearned() throws Exception {
		service.createUserIfNotExists(new Oauth2UserIdentity("JDoe@Example.com", AuthProvider.keycloak,
				LOGIN_CONFIGURATION, SUBJECT, " John.Doe@Example.com "));

		User created = inserted();
		// looked for, and stored, lower-cased
		verify(users, never()).findById("JDoe@Example.com");
		assertThat(created.getUsername()).isEqualTo("jdoe@example.com");
		assertThat(created.getProvider()).isEqualTo(AuthProvider.keycloak);
		assertThat(created.getRoles()).containsExactly("USER");
		assertThat(created.getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		assertThat(created.getOauth2Subject()).isEqualTo(SUBJECT);
		assertThat(created.getEmail()).isEqualTo("john.doe@example.com");
		assertThat(auditLogger.events).extracting(event -> event.getAction() + ":" + event.getOutcome())
				.containsExactly(
						SecurityAuditTaxonomy.Action.USER_INSERT + ":" + SecurityAuditTaxonomy.Outcome.SUCCESS,
						SecurityAuditTaxonomy.Action.USER_AUTO_PROVISION + ":" + SecurityAuditTaxonomy.Outcome.SUCCESS);
	}

	/** It is held to the login configuration like an administrator: the exception it had is gone. */
	@Test
	void theAutomaticOnboardingIsHeldToTheLoginConfiguration() throws Exception {
		configuration("drive-content", AuthProvider.keycloak, Oauth2ConfigurationType.INTEGRATION);
		configuration("google-company", AuthProvider.google, Oauth2ConfigurationType.AUTHENTICATION);

		assertThatThrownBy(() -> service.createUserIfNotExists(identity(null, SUBJECT, null)))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("oauth2RegistrationId");
		assertThatThrownBy(() -> service.createUserIfNotExists(identity("keycloak-gone", SUBJECT, null)))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("does not exist");
		assertThatThrownBy(() -> service.createUserIfNotExists(identity("drive-content", SUBJECT, null)))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("not a login configuration");
		assertThatThrownBy(() -> service.createUserIfNotExists(identity("google-company", SUBJECT, null)))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("google");

		// refused before anything is written: no user, and no password secret left behind
		verify(users, never()).insert(any(User.class));
		verify(passwords, never()).storePassword(anyString(), anyString());
		assertThat(auditLogger.events).extracting(event -> event.getAction() + ":" + event.getOutcome())
				.containsOnly(
						SecurityAuditTaxonomy.Action.USER_INSERT + ":" + SecurityAuditTaxonomy.Outcome.FAILURE,
						SecurityAuditTaxonomy.Action.USER_AUTO_PROVISION + ":" + SecurityAuditTaxonomy.Outcome.FAILURE);
	}

	@Test
	void theAutomaticOnboardingLeavesAUserThatExistsAsItIs() {
		stored(AuthProvider.keycloak, null, null);

		service.createUserIfNotExists(identity(LOGIN_CONFIGURATION, SUBJECT, "john.doe@example.com"));

		verify(users, never()).insert(any(User.class));
		verify(users, never()).save(any(User.class));
		assertThat(auditLogger.events).hasSize(1);
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("created", false);
	}

	@Test
	void anIdentityWithNoUsernameBecomesNobody() {
		assertThatThrownBy(() -> service.createUserIfNotExists(
				new Oauth2UserIdentity(" ", AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT, null)))
				.isInstanceOf(IllegalStateException.class);

		verify(users, never()).insert(any(User.class));
	}

	// --- what a sign-in learned ---------------------------------------------------

	private void assertRefusedRecord(Oauth2UserIdentity identity, String... messageParts) {
		assertThatThrownBy(() -> service.recordOauth2Identity(identity)).isInstanceOf(IllegalStateException.class)
				.hasMessageContainingAll(messageParts);
		verify(users, never()).save(any(User.class));
		assertThat(auditLogger.events).hasSize(1);
		assertThat(auditLogger.events.get(0).getAction())
				.isEqualTo(SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD);
		assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
	}

	/**
	 * A single sign-on user stored before users were bound to a configuration gets
	 * its configuration, its permanent id and its e-mail at its next sign-in.
	 */
	@Test
	void aSignInBindsAUserStoredBeforeUsersWereBoundToAConfiguration() {
		stored(AuthProvider.keycloak, null, null);

		EditableUser out = service.recordOauth2Identity(identity(LOGIN_CONFIGURATION, SUBJECT, "John.Doe@Example.com"));

		assertThat(saved().getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		assertThat(saved().getOauth2Subject()).isEqualTo(SUBJECT);
		assertThat(saved().getEmail()).isEqualTo("john.doe@example.com");
		assertThat(out.getOauth2Subject()).isEqualTo(SUBJECT);
		assertThat(auditLogger.events).hasSize(1);
		assertThat(auditLogger.events.get(0).getAction())
				.isEqualTo(SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD);
		assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
		assertThat(auditLogger.events.get(0).getResourceId()).isEqualTo("jdoe");
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("oauth2RegistrationId", LOGIN_CONFIGURATION)
				.containsEntry("oauth2RegistrationIdRecorded", true).containsEntry("oauth2SubjectRecorded", true)
				.containsEntry("emailChanged", true);
		// which fields were written, not the permanent id itself
		assertThat(auditLogger.events.get(0).getDetails().values()).doesNotContain(SUBJECT);
	}

	/** The user an administrator inserted has its configuration and no permanent id: the sign-in writes it. */
	@Test
	void aSignInWritesThePermanentIdAnAdministratorCannot() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, null);

		service.recordOauth2Identity(identity(LOGIN_CONFIGURATION, SUBJECT, null));

		assertThat(saved().getOauth2Subject()).isEqualTo(SUBJECT);
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("oauth2RegistrationIdRecorded", false)
				.containsEntry("oauth2SubjectRecorded", true).containsEntry("emailChanged", false);
	}

	@Test
	void aSignInRefreshesTheEmail() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT).setEmail("john.doe@example.com");

		service.recordOauth2Identity(identity(LOGIN_CONFIGURATION, SUBJECT, "john.doe@new.example"));

		assertThat(saved().getEmail()).isEqualTo("john.doe@new.example");
		assertThat(saved().getOauth2Subject()).isEqualTo(SUBJECT);
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("oauth2SubjectRecorded", false)
				.containsEntry("emailChanged", true);
	}

	/** Every later sign-in of the same person: nothing to write, and nothing in the log. */
	@Test
	void aSignInThatLearnedNothingWritesNothing() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT).setEmail("john.doe@example.com");

		EditableUser out = service.recordOauth2Identity(identity(LOGIN_CONFIGURATION, SUBJECT, "John.Doe@example.com"));
		// a sign-in that carries no e-mail, or no permanent id, says nothing of the stored ones
		service.recordOauth2Identity(identity(LOGIN_CONFIGURATION, null, null));

		assertThat(out.getUsername()).isEqualTo("jdoe");
		verify(users, never()).save(any(User.class));
		assertThat(auditLogger.events).isEmpty();
	}

	/** The account stays the one of the person it was bound to. */
	@Test
	void aSignInNeverReplacesAStoredPermanentId() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT);

		assertRefusedRecord(identity(LOGIN_CONFIGURATION, "the-id-of-somebody-else", "john.doe@example.com"),
				"permanent id");
	}

	@Test
	void aSignInNeverMovesAUserToAnotherConfiguration() {
		configuration("keycloak-other", AuthProvider.keycloak, Oauth2ConfigurationType.AUTHENTICATION);
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, null);

		assertRefusedRecord(identity("keycloak-other", SUBJECT, null), LOGIN_CONFIGURATION);
	}

	@Test
	void aSignInOfAnotherProviderWritesNothingOnAUser() {
		stored(AuthProvider.local, null, null);

		assertRefusedRecord(identity(LOGIN_CONFIGURATION, SUBJECT, null), "local", "keycloak");
	}

	/** A user is bound to a login configuration only, here as when an administrator saves it. */
	@Test
	void aSignInBindsAUserToALoginConfigurationOnly() {
		configuration("drive-content", AuthProvider.keycloak, Oauth2ConfigurationType.INTEGRATION);
		stored(AuthProvider.keycloak, null, null);

		assertRefusedRecord(identity("drive-content", SUBJECT, null), "not a login configuration");
	}

	@Test
	void aSignInOfNobodyIsRefused() {
		assertRefusedRecord(identity(LOGIN_CONFIGURATION, SUBJECT, null), "Non existent user");
	}

	// --- update ---------------------------------------------------------------

	/**
	 * A single sign-on user stored before users were bound to a configuration has
	 * none: saving it is when it gets one.
	 */
	@Test
	void anOauth2UserWithoutAConfigurationIsNotSavedUntilItGetsOne() {
		stored(AuthProvider.keycloak, null, null);

		assertRefusedUpdate(user(AuthProvider.keycloak, null), "keycloak", "oauth2RegistrationId");
	}

	@Test
	void anOauth2UserIsBoundToItsLoginConfigurationByAnUpdate() {
		stored(AuthProvider.keycloak, null, null);

		EditableUser out = service.updateUser(user(AuthProvider.keycloak, LOGIN_CONFIGURATION));

		assertThat(saved().getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		assertThat(out.getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("previousOauth2RegistrationId", null)
				.containsEntry("newOauth2RegistrationId", LOGIN_CONFIGURATION);
	}

	@Test
	void anUpdateIsHeldToTheSameChecksAsAnInsert() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, null);
		configuration("keycloak-connector", AuthProvider.keycloak, Oauth2ConfigurationType.INTEGRATION);
		configuration("google-1", AuthProvider.google, Oauth2ConfigurationType.AUTHENTICATION);

		assertRefusedUpdate(user(AuthProvider.keycloak, "keycloak-gone"), "does not exist");
		auditLogger.events.clear();
		assertRefusedUpdate(user(AuthProvider.keycloak, "keycloak-connector"), "not a login configuration");
		auditLogger.events.clear();
		assertRefusedUpdate(user(AuthProvider.keycloak, "google-1"), "google", "keycloak");
		auditLogger.events.clear();
		assertRefusedUpdate(user(AuthProvider.local, LOGIN_CONFIGURATION), "must be empty");
	}

	/** What every read followed by a write does: the permanent id comes back as it was read. */
	@Test
	void thePermanentIdSentBackAsReadIsKept() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT);
		EditableUser read = service.findUserByUsername("jdoe");
		read.setName("Johnny");

		service.updateUser(read);

		assertThat(saved().getOauth2Subject()).isEqualTo(SUBJECT);
		assertThat(saved().getName()).isEqualTo("Johnny");
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("oauth2SubjectCleared", false);
	}

	/**
	 * A person the provider now knows under another id is refused at the sign-in, to
	 * protect the account from whoever took over the name. The administrator lets the
	 * person in again by clearing the stored id.
	 */
	@Test
	void anAdministratorCanClearThePermanentId() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT);
		EditableUser read = service.findUserByUsername("jdoe");
		read.setOauth2Subject(null);

		service.updateUser(read);

		assertThat(saved().getOauth2Subject()).isNull();
		assertThat(saved().getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("oauth2SubjectCleared", true);
	}

	@Test
	void anAdministratorCannotSetOrChangeThePermanentId() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT);
		EditableUser changed = user(AuthProvider.keycloak, LOGIN_CONFIGURATION);
		changed.setOauth2Subject("somebody-else");

		assertRefusedUpdate(changed, "oauth2Subject", "cleared, not set");

		auditLogger.events.clear();
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, null);
		EditableUser set = user(AuthProvider.keycloak, LOGIN_CONFIGURATION);
		set.setOauth2Subject(SUBJECT);
		assertRefusedUpdate(set, "oauth2Subject", "cleared, not set");
	}

	/**
	 * A permanent id is one of a configuration's provider. A user moved to another
	 * configuration, or made a local one, does not take it along: the next sign-in
	 * writes the right one.
	 */
	@Test
	void aUserMovedToAnotherConfigurationLeavesItsPermanentIdBehind() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT);
		configuration("keycloak-other", AuthProvider.keycloak, Oauth2ConfigurationType.AUTHENTICATION);
		EditableUser moved = service.findUserByUsername("jdoe");
		moved.setOauth2RegistrationId("keycloak-other");

		service.updateUser(moved);

		assertThat(saved().getOauth2RegistrationId()).isEqualTo("keycloak-other");
		assertThat(saved().getOauth2Subject()).isNull();
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("oauth2SubjectCleared", true);
	}

	@Test
	void aUserMadeLocalLeavesItsPermanentIdBehind() {
		stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT);
		EditableUser local = service.findUserByUsername("jdoe");
		local.setAuthProvider(AuthProvider.local);
		local.setOauth2RegistrationId(null);

		service.updateUser(local);

		assertThat(saved().getProvider()).isEqualTo(AuthProvider.local);
		assertThat(saved().getOauth2RegistrationId()).isNull();
		assertThat(saved().getOauth2Subject()).isNull();
	}

	// --- queries ----------------------------------------------------------------

	@Test
	void aUserIsFoundByTheConfigurationAndThePermanentId() {
		User user = stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT);
		when(users.findByOauth2RegistrationIdAndOauth2Subject(LOGIN_CONFIGURATION, SUBJECT)).thenReturn(List.of(user));

		EditableUser found = service.findUserByOauth2Subject(LOGIN_CONFIGURATION, SUBJECT);

		assertThat(found.getUsername()).isEqualTo("jdoe");
		assertThat(found.getOauth2Subject()).isEqualTo(SUBJECT);
		assertThat(service.findUserByOauth2Subject("keycloak-other", SUBJECT)).isNull();
	}

	@Test
	void theUsersOfAnEmailAreFoundAmongAllOrAmongThoseOfAConfiguration() {
		User user = stored(AuthProvider.keycloak, LOGIN_CONFIGURATION, SUBJECT);
		when(users.findByEmail("john.doe@example.com")).thenReturn(List.of(user, user));
		when(users.findByEmailAndOauth2RegistrationId("john.doe@example.com", LOGIN_CONFIGURATION))
				.thenReturn(List.of(user));

		// asked in any case, with spaces around: compared as it is stored
		assertThat(service.findUsersByEmail(" John.Doe@Example.com ", null)).hasSize(2);
		assertThat(service.findUsersByEmail("John.Doe@Example.com", LOGIN_CONFIGURATION)).hasSize(1)
				.allSatisfy(found -> assertThat(found.getUsername()).isEqualTo("jdoe"));
	}

	@Test
	void theUsersOfAConfigurationAreCountedByTheStore() {
		when(users.countUsersOfOauth2Configuration(LOGIN_CONFIGURATION, AuthProvider.keycloak)).thenReturn(8L);

		assertThat(service.countUsersOfOauth2Configuration(LOGIN_CONFIGURATION, AuthProvider.keycloak)).isEqualTo(8);
	}

	/** Keeps the events instead of writing them, so the tests can read what was audited. */
	private static class RecordingAuditLogger implements IGSecurityAuditLoggerService {

		final List<SecurityEvent> events = new ArrayList<>();

		@Override
		public void log(SecurityEvent event) {
			events.add(event);
		}

		@Override
		public SecurityEvent newSecurityEvent() {
			return new SecurityEvent(ArchitectureType.MONOLITHIC, "test-admin", "203.0.113.7", "test-app",
					"test-correlation-id", Instant.now().toString(), "test", "POST", "/test");
		}
	}
}
