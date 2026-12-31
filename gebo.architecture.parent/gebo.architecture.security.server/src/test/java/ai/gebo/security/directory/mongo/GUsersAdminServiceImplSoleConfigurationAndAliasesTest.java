package ai.gebo.security.directory.mongo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.architecture.persistence.impl.GCodeGeneratorEntityHandlerRepositoryPatternImpl;
import ai.gebo.architecture.persistence.impl.GMongoRepositoriesImplementationRepositoryPatternImpl;
import ai.gebo.architecture.persistence.impl.GPersistentObjectManagerImpl;
import ai.gebo.acl.AclPrincipalCreatedEvent;
import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.architecture.environment.ArchitectureType;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;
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
 * Three rules of the service that writes users.
 *
 * <ul>
 * <li>A user of an OAuth2 provider that carries no login configuration gets the
 * only one its provider has, when it has exactly one: inserted, updated, or met
 * by a sign-in. One it carries is never replaced, and with several there is no
 * choosing for the administrator.</li>
 * <li>A deleted user, or group, takes its ACL aliases with it: they are keyed by
 * the name only, and a later account of the same name would otherwise take every
 * grant made to the deleted one.</li>
 * <li>An inserted user, or group, gets the ACL aliases it lacks and keeps the ones
 * already registered for it; a sign-in adds the ones a user still lacks.</li>
 * </ul>
 */
class GUsersAdminServiceImplSoleConfigurationAndAliasesTest {

	private static final String KEYCLOAK_LOGIN = "keycloak-company";

	private UserRepository users;
	private UsersGroupRepository groups;
	private IGOauth2RuntimeConfigurationDao configurations;
	private IAclAliasesDao aliases;
	private RecordingAuditLogger auditLogger;
	private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
	private GUsersAdminServiceImpl service;

	@BeforeEach
	void setUp() throws Exception {
		users = mock(UserRepository.class);
		groups = mock(UsersGroupRepository.class);
		when(groups.getManagedType()).thenReturn(UsersGroup.class);
		configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		aliases = mock(IAclAliasesDao.class);
		auditLogger = new RecordingAuditLogger();
		AclGrantedAccessorServiceImpl accessors = mock(AclGrantedAccessorServiceImpl.class);
		when(accessors.getUniqueId(any(UserInfos.class)))
				.thenAnswer(x -> "user:" + x.getArgument(0, UserInfos.class).getUsername());
		when(accessors.getUniqueId(any(UsersGroup.class)))
				.thenAnswer(x -> "group:" + x.getArgument(0, UsersGroup.class).getCode());
		service = new GUsersAdminServiceImpl(users, groups, mock(IGUserPasswordService.class), accessors, aliases,
				mock(IGeboSystemUserService.class), auditLogger, configurations,
				new GUserAdminHookServiceRepositoryPatternImpl(null), events,
				new GPersistentObjectManagerImpl(
						new GMongoRepositoriesImplementationRepositoryPatternImpl(List.of(groups)),
						new GCodeGeneratorEntityHandlerRepositoryPatternImpl(List.of())));
		when(users.findById(anyString())).thenReturn(Optional.empty());
		when(users.insert(any(User.class))).thenAnswer(x -> x.getArgument(0));
		when(users.save(any(User.class))).thenAnswer(x -> x.getArgument(0));
		when(groups.insert(any(UsersGroup.class))).thenAnswer(x -> x.getArgument(0));
	}

	/** The login configurations of a provider, as the store answers them. */
	private void loginConfigurations(AuthProvider provider, String... ids) {
		List<Oauth2RuntimeConfiguration> found = new ArrayList<>();
		for (String id : ids) {
			Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
			configuration.setRegistrationId(id);
			configuration.setProvider(provider);
			configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
			when(configurations.findByCode(id)).thenReturn(configuration);
			found.add(configuration);
		}
		when(configurations.findByProviderAndConfigurationType(provider, Oauth2ConfigurationType.AUTHENTICATION))
				.thenReturn(found);
	}

	private static EditableUser user(String username, AuthProvider provider, String registrationId) {
		EditableUser user = new EditableUser();
		user.setUsername(username);
		user.setRoles(List.of("USER"));
		user.setDisabled(false);
		user.setAuthProvider(provider);
		user.setOauth2RegistrationId(registrationId);
		return user;
	}

	/** A user as an earlier version stored it: its provider, no login configuration. */
	private User storedBeforeLoginConfigurations(String username) {
		User user = new User();
		user.assignValues(user(username, AuthProvider.keycloak, null));
		when(users.findById(username)).thenReturn(Optional.of(user));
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

	// --- the only login configuration of a provider ---------------------------------

	@Test
	void anInsertedUserGetsTheOnlyLoginConfigurationOfItsProvider() throws Exception {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);

		service.insertUser(user("jdoe@example.org", AuthProvider.keycloak, null), null);

		assertThat(inserted().getOauth2RegistrationId()).isEqualTo(KEYCLOAK_LOGIN);
		assertThat(auditLogger.events.get(auditLogger.events.size() - 1).getDetails())
				.containsEntry("oauth2RegistrationIdFilled", true);
	}

	@Test
	void anEmptyLoginConfigurationIsNoneAndIsFilledToo() throws Exception {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);

		service.insertUser(user("jdoe@example.org", AuthProvider.keycloak, " "), null);

		assertThat(inserted().getOauth2RegistrationId()).isEqualTo(KEYCLOAK_LOGIN);
	}

	@Test
	void theUserOfAnOnboardingWithNoConfigurationGetsTheOnlyOne() {
		// an identity of the old shape, as a service not updated yet would send it
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);

		service.createUserIfNotExists(new Oauth2UserIdentity("jdoe@example.org", AuthProvider.keycloak, null, null,
				"jdoe@example.org"));

		assertThat(inserted().getOauth2RegistrationId()).isEqualTo(KEYCLOAK_LOGIN);
	}

	@Test
	void withSeveralLoginConfigurationsTheAdministratorStillChooses() {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN, "keycloak-partners");

		assertThatThrownBy(() -> service.insertUser(user("jdoe@example.org", AuthProvider.keycloak, null), null))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("oauth2RegistrationId");
		verify(users, never()).insert(any(User.class));
	}

	@Test
	void withNoLoginConfigurationTheUserIsStillRefused() {
		loginConfigurations(AuthProvider.keycloak);

		assertThatThrownBy(() -> service.insertUser(user("jdoe@example.org", AuthProvider.keycloak, null), null))
				.isInstanceOf(IllegalStateException.class).hasMessageContaining("oauth2RegistrationId");
	}

	@Test
	void aConfigurationTheUserCarriesIsNeverReplaced() throws Exception {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);
		Oauth2RuntimeConfiguration other = new Oauth2RuntimeConfiguration();
		other.setRegistrationId("keycloak-old");
		other.setProvider(AuthProvider.keycloak);
		other.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		when(configurations.findByCode("keycloak-old")).thenReturn(other);

		service.insertUser(user("jdoe@example.org", AuthProvider.keycloak, "keycloak-old"), null);

		assertThat(inserted().getOauth2RegistrationId()).isEqualTo("keycloak-old");
	}

	@Test
	void aLocalUserGetsNoConfiguration() throws Exception {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);

		service.insertUser(user("jdoe", AuthProvider.local, null), "A-password-1!");

		assertThat(inserted().getOauth2RegistrationId()).isNull();
	}

	@Test
	void aUserStoredBeforeLoginConfigurationsGetsTheOnlyOneWhenItIsSaved() {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);
		storedBeforeLoginConfigurations("jdoe@example.org");

		service.updateUser(user("jdoe@example.org", AuthProvider.keycloak, null));

		assertThat(saved().getOauth2RegistrationId()).isEqualTo(KEYCLOAK_LOGIN);
		assertThat(auditLogger.events.get(auditLogger.events.size() - 1).getDetails())
				.containsEntry("newOauth2RegistrationId", KEYCLOAK_LOGIN);
	}

	@Test
	void aSignInRecordsItsConfigurationOnAUserThatCarriesAnEmptyOne() {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);
		User stored = storedBeforeLoginConfigurations("jdoe@example.org");
		// as a hand edit of the database would leave it: the setter would have made it null
		org.springframework.test.util.ReflectionTestUtils.setField(stored, "oauth2RegistrationId", "");

		EditableUser recorded = service.recordOauth2Identity(new Oauth2UserIdentity("jdoe@example.org",
				AuthProvider.keycloak, KEYCLOAK_LOGIN, "permanent-id", "jdoe@example.org"));

		assertThat(recorded.getOauth2RegistrationId()).isEqualTo(KEYCLOAK_LOGIN);
		assertThat(saved().getOauth2Subject()).isEqualTo("permanent-id");
	}

	@Test
	void aSignInThroughAnotherConfigurationIsStillRefusedForAUserThatCarriesOne() {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN, "keycloak-partners");
		User stored = storedBeforeLoginConfigurations("jdoe@example.org");
		stored.setOauth2RegistrationId("keycloak-partners");

		assertThatThrownBy(() -> service.recordOauth2Identity(new Oauth2UserIdentity("jdoe@example.org",
				AuthProvider.keycloak, KEYCLOAK_LOGIN, null, null))).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("keycloak-partners");
		verify(users, never()).save(any(User.class));
	}

	// --- the ACL aliases of an inserted user or group, and of a sign-in --------------

	@Test
	void anInsertedUserKeepsTheAliasResolvedInAdvanceAndGetsTheOthers() throws Exception {
		// Enterprise registered the READ alias of this person, named by an imported ACL
		when(aliases.findAlias(any())).thenReturn(null);
		when(aliases.findAlias(new GAclEntry("user:jdoe", AclGrantType.READ))).thenReturn(7);

		service.insertUser(user("jdoe", AuthProvider.local, null), "A-password-1!");

		verify(aliases, never()).addAcl(new GAclEntry("user:jdoe", AclGrantType.READ));
		verify(aliases).addAcl(new GAclEntry("user:jdoe", AclGrantType.WRITE));
		verify(aliases).addAcl(new GAclEntry("user:jdoe", AclGrantType.EXECUTE));
	}

	@Test
	void aCreatedUserAndACreatedGroupAreToldToTheApplication() {
		UsersGroup sales = new UsersGroup();
		sales.setCode("sales");
		service.insertGroup(sales);

		verify(events).publishEvent(new AclPrincipalCreatedEvent("group:sales"));
	}

	@Test
	void aGroupInsertedWithoutACodeAndWithoutMembersGetsACodeFromItsDescription() {
		when(aliases.findAlias(any())).thenReturn(null);
		UsersGroup design = new UsersGroup();
		design.setDescription("Hardware Design (R&D)");

		assertThat(service.insertGroup(design).getCode()).isEqualTo("hardware-design-rd");

		verify(aliases).addAcl(new GAclEntry("group:hardware-design-rd", AclGrantType.READ));
		verify(events).publishEvent(new AclPrincipalCreatedEvent("group:hardware-design-rd"));
	}

	@Test
	void aGeneratedGroupCodeNeverTakesTheOneOfAnotherGroup() {
		when(groups.existsById("sales")).thenReturn(true);
		UsersGroup sales = new UsersGroup();
		sales.setCode(" ");
		sales.setDescription("Sales");

		assertThat(service.insertGroup(sales).getCode()).startsWith("sales-").hasSizeGreaterThan("sales-".length());
	}

	@Test
	void anUpdatedGroupKeepsWhoCreatedItAndWhen() {
		UsersGroup stored = new UsersGroup();
		stored.setCode("sales");
		stored.setUserCreated("first-admin");
		stored.setDateCreated(new java.util.Date(0));
		when(groups.findById("sales")).thenReturn(Optional.of(stored));
		when(groups.save(any(UsersGroup.class))).thenAnswer(x -> x.getArgument(0));
		UsersGroup edited = new UsersGroup();
		edited.setCode("sales");
		edited.setDescription("Sales");

		UsersGroup saved = service.updateGroup(edited);

		assertThat(saved.getUserCreated()).isEqualTo("first-admin");
		assertThat(saved.getDateCreated()).isEqualTo(new java.util.Date(0));
		assertThat(saved.getDescription()).isEqualTo("Sales");
	}

	@Test
	void aGroupWithNeitherACodeNorADescriptionIsRefused() {
		assertThatThrownBy(() -> service.insertGroup(new UsersGroup())).isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("description");

		verify(groups, never()).insert(any(UsersGroup.class));
	}

	@Test
	void aListenerThatFailsDoesNotUndoTheCreation() {
		org.mockito.Mockito.doThrow(new IllegalStateException("listener")).when(events)
				.publishEvent(any(AclPrincipalCreatedEvent.class));
		UsersGroup sales = new UsersGroup();
		sales.setCode("sales");

		assertThat(service.insertGroup(sales)).isNotNull();
	}

	@Test
	void anInsertedGroupKeepsTheAliasResolvedInAdvanceAndGetsTheOthers() {
		when(aliases.findAlias(any())).thenReturn(null);
		when(aliases.findAlias(new GAclEntry("group:sales", AclGrantType.WRITE))).thenReturn(8);
		UsersGroup sales = new UsersGroup();
		sales.setCode("sales");

		service.insertGroup(sales);

		verify(aliases).addAcl(new GAclEntry("group:sales", AclGrantType.READ));
		verify(aliases, never()).addAcl(new GAclEntry("group:sales", AclGrantType.WRITE));
		verify(aliases).addAcl(new GAclEntry("group:sales", AclGrantType.EXECUTE));
	}

	@Test
	void aUserLeftWithoutAliasesGetsThemAtItsNextSignIn() {
		// the sign-up wrote the user row and stopped before its aliases
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);
		User stored = storedBeforeLoginConfigurations("jdoe@example.org");
		stored.setOauth2RegistrationId(KEYCLOAK_LOGIN);
		when(aliases.findAlias(any())).thenReturn(null);

		service.createUserIfNotExists(new Oauth2UserIdentity("jdoe@example.org", AuthProvider.keycloak,
				KEYCLOAK_LOGIN, null, "jdoe@example.org"));

		verify(users, never()).insert(any(User.class));
		for (AclGrantType grant : AclGrantType.values())
			verify(aliases).addAcl(new GAclEntry("user:jdoe@example.org", grant));
		assertThat(auditLogger.events.get(auditLogger.events.size() - 1).getDetails())
				.containsEntry("created", false).containsEntry("aclAliasesAdded", 3);
	}

	@Test
	void aUserWithItsAliasesGetsNoneAddedAtSignIn() {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);
		User stored = storedBeforeLoginConfigurations("jdoe@example.org");
		stored.setOauth2RegistrationId(KEYCLOAK_LOGIN);
		when(aliases.findAlias(any())).thenReturn(5);

		service.createUserIfNotExists(new Oauth2UserIdentity("jdoe@example.org", AuthProvider.keycloak,
				KEYCLOAK_LOGIN, null, "jdoe@example.org"));

		verify(aliases, never()).addAcl(any());
		assertThat(auditLogger.events.get(auditLogger.events.size() - 1).getDetails())
				.doesNotContainKey("aclAliasesAdded");
	}

	/** A user bound to its configuration, with its permanent id and e-mail: nothing for a sign-in to record. */
	private User boundUser(String username) {
		User stored = storedBeforeLoginConfigurations(username);
		stored.setOauth2RegistrationId(KEYCLOAK_LOGIN);
		stored.setOauth2Subject("permanent-id");
		stored.setEmail(username);
		return stored;
	}

	@Test
	void aSignInUnderAPolicyForExistingUsersOnlyRestoresTheMissingAliases() {
		// USER_SELF_REGISTERS / REQUIRE_INVITATION never reach createUserIfNotExists:
		// recordOauth2Identity is the call every sign-in of an existing user makes
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);
		boundUser("jdoe@example.org");
		when(aliases.findAlias(any())).thenReturn(null);
		when(aliases.findAlias(new GAclEntry("user:jdoe@example.org", AclGrantType.READ))).thenReturn(7);

		service.recordOauth2Identity(new Oauth2UserIdentity("jdoe@example.org", AuthProvider.keycloak,
				KEYCLOAK_LOGIN, "permanent-id", "jdoe@example.org"));

		verify(aliases, never()).addAcl(new GAclEntry("user:jdoe@example.org", AclGrantType.READ));
		verify(aliases).addAcl(new GAclEntry("user:jdoe@example.org", AclGrantType.WRITE));
		verify(aliases).addAcl(new GAclEntry("user:jdoe@example.org", AclGrantType.EXECUTE));
		verify(users, never()).save(any(User.class));
		assertThat(auditLogger.events).hasSize(1);
		assertThat(auditLogger.events.get(0).getAction())
				.isEqualTo(SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD);
		assertThat(auditLogger.events.get(0).getDetails()).containsEntry("aclAliasesAdded", 2);
	}

	@Test
	void aSignInOfAUserWithItsAliasesAndNothingToRecordLeavesNoEvent() {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);
		boundUser("jdoe@example.org");
		when(aliases.findAlias(any())).thenReturn(5);

		service.recordOauth2Identity(new Oauth2UserIdentity("jdoe@example.org", AuthProvider.keycloak,
				KEYCLOAK_LOGIN, "permanent-id", "jdoe@example.org"));

		verify(aliases, never()).addAcl(any());
		verify(users, never()).save(any(User.class));
		assertThat(auditLogger.events).isEmpty();
	}

	@Test
	void aSignInThatRecordsSomethingCountsTheRestoredAliasesInItsEvent() {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN);
		boundUser("jdoe@example.org");
		when(aliases.findAlias(any())).thenReturn(null);

		service.recordOauth2Identity(new Oauth2UserIdentity("jdoe@example.org", AuthProvider.keycloak,
				KEYCLOAK_LOGIN, "permanent-id", "new.address@example.org"));

		assertThat(saved().getEmail()).isEqualTo("new.address@example.org");
		assertThat(auditLogger.events.get(auditLogger.events.size() - 1).getDetails())
				.containsEntry("emailChanged", true).containsEntry("aclAliasesAdded", 3);
	}

	@Test
	void aRefusedSignInRegistersNoAlias() {
		loginConfigurations(AuthProvider.keycloak, KEYCLOAK_LOGIN, "keycloak-partners");
		boundUser("jdoe@example.org").setOauth2RegistrationId("keycloak-partners");
		when(aliases.findAlias(any())).thenReturn(null);

		assertThatThrownBy(() -> service.recordOauth2Identity(new Oauth2UserIdentity("jdoe@example.org",
				AuthProvider.keycloak, KEYCLOAK_LOGIN, "permanent-id", null)))
				.isInstanceOf(IllegalStateException.class);
		verify(aliases, never()).addAcl(any());
	}

	// --- the ACL aliases of a deleted user or group ---------------------------------

	@Test
	void aDeletedUserTakesItsAclAliasesWithIt() {
		when(aliases.findAliasesByAclGrantedUniqueId("user:jdoe@example.org")).thenReturn(List.of(11, 12, 13));

		service.deleteUser(user("jdoe@example.org", AuthProvider.keycloak, KEYCLOAK_LOGIN));

		verify(users).deleteById("jdoe@example.org");
		verify(aliases).removeAcl(11);
		verify(aliases).removeAcl(12);
		verify(aliases).removeAcl(13);
		assertThat(auditLogger.events.get(auditLogger.events.size() - 1).getDetails())
				.containsEntry("aclAliasesRemoved", 3);
	}

	@Test
	void aDeletedGroupTakesItsAclAliasesWithIt() {
		when(aliases.findAliasesByAclGrantedUniqueId("group:sales")).thenReturn(List.of(21, 22));
		UsersGroup sales = new UsersGroup();
		sales.setCode("sales");

		service.deleteGroup(sales);

		verify(groups).delete(sales);
		verify(aliases).removeAcl(21);
		verify(aliases).removeAcl(22);
	}

	@Test
	void aUserWithNoAliasesIsDeletedAllTheSame() {
		when(aliases.findAliasesByAclGrantedUniqueId(anyString())).thenReturn(List.of());

		service.deleteUser(user("jdoe@example.org", AuthProvider.keycloak, KEYCLOAK_LOGIN));

		verify(users).deleteById("jdoe@example.org");
		verify(aliases, never()).removeAcl(anyInt());
	}

	// --- the update of a group ------------------------------------------------------

	/** Saved, an unknown code would make a group without its ACL aliases. */
	@Test
	void anUpdateOfAnUnknownGroupIsRefused() {
		when(groups.findById("sales")).thenReturn(Optional.empty());
		UsersGroup sales = new UsersGroup();
		sales.setCode("sales");

		assertThatThrownBy(() -> service.updateGroup(sales)).isInstanceOf(RuntimeException.class)
				.hasMessage("Non existent group");

		verify(groups, never()).save(any(UsersGroup.class));
		assertThat(auditLogger.events.get(auditLogger.events.size() - 1).getOutcome())
				.isEqualTo(SecurityAuditTaxonomy.Outcome.FAILURE);
	}

	@Test
	void anExistingGroupIsUpdated() {
		UsersGroup stored = new UsersGroup();
		stored.setCode("sales");
		when(groups.findById("sales")).thenReturn(Optional.of(stored));
		when(groups.save(any(UsersGroup.class))).thenAnswer(x -> x.getArgument(0));
		UsersGroup sales = new UsersGroup();
		sales.setCode("sales");
		sales.setUserIds(new ArrayList<>(List.of("jdoe@example.org")));

		assertThat(service.updateGroup(sales)).isSameAs(sales);

		verify(groups).save(sales);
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
