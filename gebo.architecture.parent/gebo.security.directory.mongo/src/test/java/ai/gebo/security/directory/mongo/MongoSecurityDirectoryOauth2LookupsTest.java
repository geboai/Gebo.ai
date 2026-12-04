package ai.gebo.security.directory.mongo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.repository.UsersGroupRepository;
import ai.gebo.security.services.IGUserPasswordService;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.IGeboSystemUserService;

/**
 * How the directory finds a user by what an OAuth2 provider says of a person: by the
 * permanent id the provider gave within one login configuration, and by e-mail.
 *
 * <p>
 * These lookups decide who a sign-in is, so what matters most is what they do not
 * answer: an empty id never matches the users that have none, and two users with the
 * same permanent id are never resolved to one of them by chance.
 * </p>
 */
class MongoSecurityDirectoryOauth2LookupsTest {

	private static final String LOGIN_CONFIGURATION = "keycloak-company";
	private static final String SUBJECT = "0b0e5b1c-permanent-id";

	private UserRepository users;
	private IGUsersAdminService usersAdmin;
	private MongoSecurityDirectory directory;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		users = mock(UserRepository.class);
		usersAdmin = mock(IGUsersAdminService.class);
		ObjectProvider<IGUsersAdminService> usersAdminProvider = mock(ObjectProvider.class);
		when(usersAdminProvider.getObject()).thenReturn(usersAdmin);
		directory = new MongoSecurityDirectory(users, mock(UsersGroupRepository.class),
				mock(IGUserPasswordService.class), mock(IGeboSystemUserService.class), usersAdminProvider);
	}

	private static User user(String username) {
		User user = new User();
		user.setUsername(username);
		user.setProvider(AuthProvider.keycloak);
		user.setEmail("john.doe@example.com");
		user.setOauth2RegistrationId(LOGIN_CONFIGURATION);
		user.setOauth2Subject(SUBJECT);
		return user;
	}

	/**
	 * The onboarding asked of the directory is done by the users service, with the
	 * identity the sign-in resolved, and answers the user under that identity's
	 * username.
	 */
	@Test
	void theOnboardingAskedOfTheDirectoryIsDoneByTheUsersServiceWithTheResolvedIdentity() {
		Oauth2UserIdentity identity = new Oauth2UserIdentity("JDoe", AuthProvider.keycloak, LOGIN_CONFIGURATION,
				SUBJECT, "john.doe@example.com");
		when(users.findById("jdoe")).thenReturn(Optional.of(user("jdoe")));

		UserInfos created = directory.createUserIfNotExists(identity);

		verify(usersAdmin).createUserIfNotExists(identity);
		assertThat(created.getUsername()).isEqualTo("jdoe");
		assertThat(created.getOauth2Subject()).isEqualTo(SUBJECT);
	}

	@Test
	void aUserIsFoundByTheConfigurationAndThePermanentId() {
		when(users.findByOauth2RegistrationIdAndOauth2Subject(LOGIN_CONFIGURATION, SUBJECT))
				.thenReturn(List.of(user("jdoe")));

		UserInfos found = directory.findUserByOauth2Subject(LOGIN_CONFIGURATION, SUBJECT);

		assertThat(found.getUsername()).isEqualTo("jdoe");
		assertThat(found.getEmail()).isEqualTo("john.doe@example.com");
		assertThat(found.getOauth2RegistrationId()).isEqualTo(LOGIN_CONFIGURATION);
		assertThat(found.getOauth2Subject()).isEqualTo(SUBJECT);
	}

	/** The same permanent id under another configuration is another provider's, and nobody here. */
	@Test
	void thePermanentIdOfAnotherConfigurationIsNobody() {
		when(users.findByOauth2RegistrationIdAndOauth2Subject(LOGIN_CONFIGURATION, SUBJECT))
				.thenReturn(List.of(user("jdoe")));

		assertThat(directory.findUserByOauth2Subject("keycloak-other", SUBJECT)).isNull();
	}

	/**
	 * Asked with an empty id, the store would answer the users that have none: every
	 * local user for a missing configuration, every user never signed in for a
	 * missing permanent id. It is not asked.
	 */
	@Test
	void anEmptyConfigurationOrPermanentIdMatchesNobody() {
		assertThat(directory.findUserByOauth2Subject(null, SUBJECT)).isNull();
		assertThat(directory.findUserByOauth2Subject(" ", SUBJECT)).isNull();
		assertThat(directory.findUserByOauth2Subject(LOGIN_CONFIGURATION, null)).isNull();
		assertThat(directory.findUserByOauth2Subject(LOGIN_CONFIGURATION, "")).isNull();

		verify(users, never()).findByOauth2RegistrationIdAndOauth2Subject(any(), any());
	}

	/** Nothing in the store makes the pair unique: two users with it are not one person. */
	@Test
	void twoUsersWithTheSamePermanentIdAreNotResolvedToOneOfThem() {
		when(users.findByOauth2RegistrationIdAndOauth2Subject(LOGIN_CONFIGURATION, SUBJECT))
				.thenReturn(List.of(user("jdoe"), user("john.doe")));

		assertThatThrownBy(() -> directory.findUserByOauth2Subject(LOGIN_CONFIGURATION, SUBJECT))
				.isInstanceOf(IllegalStateException.class).hasMessageContainingAll("2 users", LOGIN_CONFIGURATION,
						"jdoe", "john.doe");
	}

	/** The e-mail is not unique: every user that carries it is answered. */
	@Test
	void theUsersOfAnEmailAreAllAnswered() {
		when(users.findByEmail("john.doe@example.com")).thenReturn(List.of(user("jdoe"), user("john.doe")));

		List<UserInfos> found = directory.findUsersByEmail("  John.Doe@EXAMPLE.com ", null);

		assertThat(found).extracting(UserInfos::getUsername).containsExactly("jdoe", "john.doe");
		// an empty configuration id is no restriction, as a missing one
		assertThat(directory.findUsersByEmail("john.doe@example.com", " ")).hasSize(2);
		verify(users, never()).findByEmailAndOauth2RegistrationId(anyString(), anyString());
	}

	@Test
	void theUsersOfAnEmailCanBeLookedForAmongThoseOfOneConfiguration() {
		when(users.findByEmailAndOauth2RegistrationId("john.doe@example.com", LOGIN_CONFIGURATION))
				.thenReturn(List.of(user("jdoe")));

		assertThat(directory.findUsersByEmail("John.Doe@example.com", LOGIN_CONFIGURATION))
				.extracting(UserInfos::getUsername).containsExactly("jdoe");
		assertThat(directory.findUsersByEmail("john.doe@example.com", "keycloak-other")).isEmpty();
	}

	/** No e-mail is nobody, not the users that have none. */
	@Test
	void anEmptyEmailMatchesNobody() {
		assertThat(directory.findUsersByEmail(null, null)).isEmpty();
		assertThat(directory.findUsersByEmail("  ", LOGIN_CONFIGURATION)).isEmpty();

		verify(users, never()).findByEmail(any());
		verify(users, never()).findByEmailAndOauth2RegistrationId(any(), any());
	}

	@Test
	void theUsersOfAConfigurationAreCountedByTheStore() {
		when(users.countUsersOfOauth2Configuration(LOGIN_CONFIGURATION, AuthProvider.keycloak)).thenReturn(3L);
		when(users.countUsersOfOauth2Configuration(LOGIN_CONFIGURATION, null)).thenReturn(1L);

		assertThat(directory.countUsersOfOauth2Configuration(LOGIN_CONFIGURATION, AuthProvider.keycloak)).isEqualTo(3);
		assertThat(directory.countUsersOfOauth2Configuration(LOGIN_CONFIGURATION, null)).isEqualTo(1);
	}
}
