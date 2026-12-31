/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.directory.mongo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.architecture.persistence.impl.GCodeGeneratorEntityHandlerRepositoryPatternImpl;
import ai.gebo.architecture.persistence.impl.GMongoRepositoriesImplementationRepositoryPatternImpl;
import ai.gebo.architecture.persistence.impl.GPersistentObjectManagerImpl;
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
import ai.gebo.security.services.IGUserAdminHookService;
import ai.gebo.security.services.IGUserPasswordService;
import ai.gebo.security.services.IGeboSystemUserService;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import ai.gebo.security.services.impl.AclGrantedAccessorServiceImpl;
import ai.gebo.security.services.impl.GUserAdminHookServiceRepositoryPatternImpl;

/**
 * Every change GUsersAdminServiceImpl stores reaches every IGUserAdminHookService,
 * through the callback of its kind, once it is stored; a refused change reaches
 * none, and a hook that fails neither undoes the change nor keeps it from the
 * other hooks.
 */
class GUsersAdminServiceImplHooksTest {

	private static final String LOGIN_CONFIGURATION = "keycloak-company";

	private UserRepository users;
	private UsersGroupRepository groups;
	private RecordingAuditLogger auditLogger;
	private RecordingHook first;
	private RecordingHook second;
	private GUsersAdminServiceImpl service;

	@BeforeEach
	void setUp() throws Exception {
		users = mock(UserRepository.class);
		groups = mock(UsersGroupRepository.class);
		when(groups.getManagedType()).thenReturn(UsersGroup.class);
		IGOauth2RuntimeConfigurationDao configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		auditLogger = new RecordingAuditLogger();
		first = new RecordingHook("first");
		second = new RecordingHook("second");
		service = new GUsersAdminServiceImpl(users, groups, mock(IGUserPasswordService.class),
				mock(AclGrantedAccessorServiceImpl.class), mock(IAclAliasesDao.class),
				mock(IGeboSystemUserService.class), auditLogger, configurations,
				new GUserAdminHookServiceRepositoryPatternImpl(new ArrayList<>(List.of(first, second))), null,
				new GPersistentObjectManagerImpl(
						new GMongoRepositoriesImplementationRepositoryPatternImpl(List.of(groups)),
						new GCodeGeneratorEntityHandlerRepositoryPatternImpl(List.of())));
		when(users.findById(anyString())).thenReturn(Optional.empty());
		when(users.insert(any(User.class))).thenAnswer(x -> x.getArgument(0));
		when(users.save(any(User.class))).thenAnswer(x -> x.getArgument(0));
		when(groups.insert(any(UsersGroup.class))).thenAnswer(x -> x.getArgument(0));
		when(groups.save(any(UsersGroup.class))).thenAnswer(x -> x.getArgument(0));
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(LOGIN_CONFIGURATION);
		configuration.setProvider(AuthProvider.keycloak);
		configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		when(configurations.findByCode(LOGIN_CONFIGURATION)).thenReturn(configuration);
	}

	private static EditableUser user(Boolean disabled) {
		EditableUser user = new EditableUser();
		user.setUsername("jdoe");
		user.setName("John");
		user.setSourname("Doe");
		user.setEmail("john.doe@example.com");
		user.setRoles(List.of("USER"));
		user.setDisabled(disabled);
		user.setAuthProvider(AuthProvider.local);
		return user;
	}

	private void stored(Boolean disabled) {
		User user = new User();
		user.assignValues(user(disabled));
		when(users.findById("jdoe")).thenReturn(Optional.of(user));
	}

	private static UsersGroup group(String... members) {
		UsersGroup group = new UsersGroup();
		group.setCode("sales");
		group.setDescription("Sales");
		group.setUserIds(new ArrayList<>(List.of(members)));
		return group;
	}

	private void assertBothHeard(String... events) {
		assertThat(first.events).containsExactly(events);
		assertThat(second.events).containsExactly(events);
	}

	// --- users ------------------------------------------------------------------

	@Test
	void aCreatedUserIsReportedAsCreated() {
		service.insertUser(user(false), "A-password-1!");

		assertBothHeard("onUserCreated:jdoe");
		assertThat(first.users.get(0).getName()).isEqualTo("John");
		assertThat(first.users.get(0).getEmail()).isEqualTo("john.doe@example.com");
	}

	@Test
	void aUserOnboardedAtItsFirstSignInIsReportedAsCreated() {
		Oauth2UserIdentity identity = new Oauth2UserIdentity("jdoe", AuthProvider.keycloak,
				LOGIN_CONFIGURATION, "0b0e5b1c-permanent-id", "john.doe@example.com");

		service.createUserIfNotExists(identity);

		assertBothHeard("onUserCreated:jdoe");
	}

	@Test
	void aChangedUserIsReportedAsModified() {
		stored(false);
		EditableUser changed = user(false);
		changed.setName("Johnny");

		service.updateUser(changed);

		assertBothHeard("onUserModified:jdoe");
		assertThat(first.users.get(0).getName()).isEqualTo("Johnny");
	}

	@Test
	void aChangeThatDisablesAnEnabledUserIsReportedAsADisablement() {
		stored(false);

		service.updateUser(user(true));

		assertBothHeard("onUserDisabled:jdoe");
		assertThat(first.users.get(0).getDisabled()).isTrue();
	}

	@Test
	void aChangeThatEnablesADisabledUserIsReportedAsAModification() {
		stored(true);

		service.updateUser(user(false));

		assertBothHeard("onUserModified:jdoe");
	}

	@Test
	void aChangeOfAnAlreadyDisabledUserIsAModification() {
		stored(true);
		EditableUser changed = user(true);
		changed.setName("Johnny");

		service.updateUser(changed);

		assertBothHeard("onUserModified:jdoe");
	}

	@Test
	void aDeletedUserIsReportedAsDeleted() {
		service.deleteUser(user(false));

		assertBothHeard("onUserDeleted:jdoe");
	}

	@Test
	void anEmailASignInRecordsIsReportedAsAModification() {
		User user = new User();
		EditableUser single = user(false);
		single.setAuthProvider(AuthProvider.keycloak);
		single.setOauth2RegistrationId(LOGIN_CONFIGURATION);
		user.assignValues(single);
		when(users.findById("jdoe")).thenReturn(Optional.of(user));
		Oauth2UserIdentity identity = new Oauth2UserIdentity("jdoe", AuthProvider.keycloak,
				LOGIN_CONFIGURATION, null, "john@new.example.com");

		service.recordOauth2Identity(identity);

		assertBothHeard("onUserModified:jdoe");
		assertThat(first.users.get(0).getEmail()).isEqualTo("john@new.example.com");
	}

	@Test
	void aSignInThatChangesNothingIsNotReported() {
		User user = new User();
		EditableUser single = user(false);
		single.setAuthProvider(AuthProvider.keycloak);
		single.setOauth2RegistrationId(LOGIN_CONFIGURATION);
		user.assignValues(single);
		when(users.findById("jdoe")).thenReturn(Optional.of(user));
		Oauth2UserIdentity identity = new Oauth2UserIdentity("jdoe", AuthProvider.keycloak,
				LOGIN_CONFIGURATION, null, "john.doe@example.com");

		service.recordOauth2Identity(identity);

		assertBothHeard();
	}

	@Test
	void aRefusedChangeIsNotReported() {
		// no such user: the update is refused
		assertThatThrownBy(() -> service.updateUser(user(false))).isInstanceOf(RuntimeException.class);

		assertBothHeard();
	}

	// --- groups -----------------------------------------------------------------

	@Test
	void aCreatedGroupIsReportedAsCreated() {
		service.insertGroup(group("jdoe"));

		assertBothHeard("onGroupCreated:sales");
		assertThat(first.groups.get(0).getUserIds()).containsExactly("jdoe");
	}

	@Test
	void aChangedGroupIsReportedAsModified() {
		when(groups.findById("sales")).thenReturn(Optional.of(group("jdoe")));

		service.updateGroup(group("jdoe", "asmith"));

		assertBothHeard("onGroupModified:sales");
		assertThat(first.groups.get(0).getUserIds()).containsExactly("jdoe", "asmith");
	}

	@Test
	void aRefusedGroupChangeIsNotReported() {
		// no such group: the update is refused
		when(groups.findById("sales")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.updateGroup(group("jdoe"))).isInstanceOf(RuntimeException.class);

		assertBothHeard();
	}

	@Test
	void aDeletedGroupIsReportedAsDeleted() {
		service.deleteGroup(group("jdoe"));

		assertBothHeard("onGroupDeleted:sales");
	}

	// --- a failing hook ---------------------------------------------------------

	@Test
	void aHookThatFailsNeitherUndoesTheChangeNorKeepsItFromTheOthers() {
		first.failing = true;

		EditableUser out = service.insertUser(user(false), "A-password-1!");

		assertThat(out.getUsername()).isEqualTo("jdoe");
		assertThat(first.events).containsExactly("onUserCreated:jdoe");
		assertThat(second.events).containsExactly("onUserCreated:jdoe");
		assertThat(auditLogger.events).hasSize(1);
		assertThat(auditLogger.events.get(0).getOutcome()).isEqualTo(SecurityAuditTaxonomy.Outcome.SUCCESS);
	}

	private static class RecordingHook implements IGUserAdminHookService {

		final String id;
		final List<String> events = new ArrayList<>();
		final List<UserInfos> users = new ArrayList<>();
		final List<UsersGroup> groups = new ArrayList<>();
		boolean failing = false;

		RecordingHook(String id) {
			this.id = id;
		}

		private void heard(String event, String subject) {
			events.add(event + ":" + subject);
			if (failing)
				throw new IllegalStateException("hook " + id + " failing on purpose");
		}

		@Override
		public String getId() {
			return id;
		}

		@Override
		public void onUserCreated(UserInfos user) {
			users.add(user);
			heard("onUserCreated", user.getUsername());
		}

		@Override
		public void onUserModified(UserInfos user) {
			users.add(user);
			heard("onUserModified", user.getUsername());
		}

		@Override
		public void onUserDisabled(UserInfos user) {
			users.add(user);
			heard("onUserDisabled", user.getUsername());
		}

		@Override
		public void onUserDeleted(String username) {
			heard("onUserDeleted", username);
		}

		@Override
		public void onGroupCreated(UsersGroup group) {
			groups.add(group);
			heard("onGroupCreated", group.getCode());
		}

		@Override
		public void onGroupModified(UsersGroup group) {
			groups.add(group);
			heard("onGroupModified", group.getCode());
		}

		@Override
		public void onGroupDeleted(String code) {
			heard("onGroupDeleted", code);
		}
	}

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
