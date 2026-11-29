package ai.gebo.security.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * The three fields that tie a user to what an OAuth2 provider says of a person: the
 * e-mail, the login configuration the user signs in through, and the permanent id
 * that provider gave the person. They must survive every copy between the stored
 * user and the shapes it is handed around in, or a read followed by a write, which
 * is what every caller of {@code IGUsersAdminService} does, would silently unbind
 * the user from its sign-in.
 */
class UserOauth2IdentityFieldsTest {

	private static User storedUser() {
		User user = new User();
		user.setUsername("jdoe");
		user.setName("John");
		user.setSourname("Doe");
		user.setRoles(List.of("USER"));
		user.setDisabled(false);
		user.setProvider(AuthProvider.keycloak);
		user.setEmail("john.doe@example.com");
		user.setOauth2RegistrationId("keycloak-company");
		user.setOauth2Subject("0b0e5b1c-permanent-id");
		return user;
	}

	/** A lookup by e-mail is an equality, so there is one stored form of an e-mail. */
	@Test
	void theEmailIsStoredLowerCasedAndTrimmed() {
		User user = new User();

		user.setEmail("  John.Doe@Example.COM ");

		assertThat(user.getEmail()).isEqualTo("john.doe@example.com");
	}

	/**
	 * A user may have no e-mail, no login configuration and no permanent id: an
	 * empty value is none, in one stored form, which is what the queries that look
	 * for the users without a login configuration rely on.
	 */
	@Test
	void anEmptyValueIsNoValue() {
		User user = storedUser();

		user.setEmail("   ");
		user.setOauth2RegistrationId("");
		user.setOauth2Subject(" ");

		assertThat(user.getEmail()).isNull();
		assertThat(user.getOauth2RegistrationId()).isNull();
		assertThat(user.getOauth2Subject()).isNull();
	}

	/** The e-mail is a field of its own: it is not the username, and does not replace it. */
	@Test
	void theEmailIsNotTheUsername() {
		User user = storedUser();

		assertThat(user.getUsername()).isEqualTo("jdoe");
		assertThat(new EditableUser(user).getUsername()).isEqualTo("jdoe");
		assertThat(new UserInfosImpl(user).getUsername()).isEqualTo("jdoe");
		assertThat(new UserInfosImpl(user).getEmail()).isEqualTo("john.doe@example.com");
	}

	@Test
	void theySurviveTheReadModifyWriteRoundTrip() {
		User stored = storedUser();

		// What findUserByUsername() hands a caller, and what updateUser() does with it.
		EditableUser read = new EditableUser(stored);
		User reloaded = storedUser();
		reloaded.setEmail(null);
		reloaded.setOauth2RegistrationId(null);
		reloaded.setOauth2Subject(null);
		reloaded.assignValues(read);

		assertThat(read.getEmail()).isEqualTo("john.doe@example.com");
		assertThat(read.getOauth2RegistrationId()).isEqualTo("keycloak-company");
		assertThat(read.getOauth2Subject()).isEqualTo("0b0e5b1c-permanent-id");
		assertThat(reloaded.getEmail()).isEqualTo("john.doe@example.com");
		assertThat(reloaded.getOauth2RegistrationId()).isEqualTo("keycloak-company");
		assertThat(reloaded.getOauth2Subject()).isEqualTo("0b0e5b1c-permanent-id");
	}

	/** What an administrator types is normalised as what a sign-in writes is. */
	@Test
	void whatIsAssignedIsNormalised() {
		User stored = storedUser();
		EditableUser posted = new EditableUser(stored);
		posted.setEmail(" J.Doe@Example.com ");
		posted.setOauth2Subject("");

		stored.assignValues(posted);

		assertThat(stored.getEmail()).isEqualTo("j.doe@example.com");
		// sent back empty, the permanent id is cleared
		assertThat(stored.getOauth2Subject()).isNull();
		assertThat(stored.getOauth2RegistrationId()).isEqualTo("keycloak-company");
	}

	@Test
	void bothShapesOfUserInfosCarryThem() {
		User stored = storedUser();

		for (UserInfos infos : List.of(UserInfos.of(stored), new UserInfosImpl(stored))) {
			assertThat(infos.getUsername()).isEqualTo("jdoe");
			assertThat(infos.getEmail()).isEqualTo("john.doe@example.com");
			assertThat(infos.getOauth2RegistrationId()).isEqualTo("keycloak-company");
			assertThat(infos.getOauth2Subject()).isEqualTo("0b0e5b1c-permanent-id");
		}
	}

	/**
	 * {@code UserInfosImpl} is what carries a user between two services. Its username
	 * used to live in a field called "email": on the wire the two are now two
	 * properties, and each comes back as itself.
	 */
	@Test
	void theWireCarrierKeepsUsernameAndEmailApart() throws Exception {
		ObjectMapper mapper = new ObjectMapper();

		String json = mapper.writeValueAsString(new UserInfosImpl(storedUser()));
		UserInfosImpl read = mapper.readValue(json, UserInfosImpl.class);

		assertThat(mapper.readTree(json).get("username").asText()).isEqualTo("jdoe");
		assertThat(mapper.readTree(json).get("email").asText()).isEqualTo("john.doe@example.com");
		assertThat(read.getUsername()).isEqualTo("jdoe");
		assertThat(read.getEmail()).isEqualTo("john.doe@example.com");
		assertThat(read.getOauth2RegistrationId()).isEqualTo("keycloak-company");
		assertThat(read.getOauth2Subject()).isEqualTo("0b0e5b1c-permanent-id");
	}

	/** What a service that does not know the fields yet sent: a user as it always was. */
	@Test
	void aCarrierWithoutThemStillReads() throws Exception {
		UserInfosImpl read = new ObjectMapper().readValue(
				"{\"username\":\"someone@example.com\",\"name\":\"Some\",\"sourname\":\"One\",\"roles\":[\"USER\"]}",
				UserInfosImpl.class);

		assertThat(read.getUsername()).isEqualTo("someone@example.com");
		assertThat(read.getEmail()).isNull();
		assertThat(read.getOauth2RegistrationId()).isNull();
		assertThat(read.getOauth2Subject()).isNull();
	}
}
