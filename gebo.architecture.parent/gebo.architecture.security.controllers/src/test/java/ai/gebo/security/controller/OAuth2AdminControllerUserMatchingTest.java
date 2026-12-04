package ai.gebo.security.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import com.fasterxml.jackson.databind.ObjectMapper;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.Oauth2ProviderModifiableData;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2LoginConfigurationInfo;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2ConfigurationService;

/**
 * What the administration of the OAuth2 configurations carries of the user matching:
 * the choice of a login configuration, by e-mail or by login name, on the way in,
 * and on the way out the matching in force and the number of users that lock it.
 */
class OAuth2AdminControllerUserMatchingTest {

	private static final String REGISTRATION = "keycloak-company";

	private IGOauth2ConfigurationService service;
	private OAuth2AdminController controller;

	@BeforeEach
	void setUp() {
		service = mock(IGOauth2ConfigurationService.class);
		controller = new OAuth2AdminController(service);
	}

	private static GeboOauth2SecretContent client() {
		GeboOauth2SecretContent content = new GeboOauth2SecretContent();
		content.setClientId("gebo-ai");
		content.setSecret("a-client-secret");
		return content;
	}

	private void registered(Oauth2ConfigurationType type, Oauth2UserMatching matching) throws Exception {
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(REGISTRATION);
		configuration.setProvider(AuthProvider.keycloak);
		configuration.setConfigurationType(type);
		configuration.setDescription("Keycloak company realm");
		configuration.setUserMatching(matching);
		when(service.findOauth2ClientRegistrationByRegistrationId(REGISTRATION))
				.thenReturn(new Oauth2ClientRegistration(client(), configuration));
	}

	private static Oauth2ProviderModifiableData posted(AuthProvider provider, Oauth2UserMatching matching) {
		Oauth2ProviderModifiableData data = new Oauth2ProviderModifiableData();
		data.setCode(REGISTRATION);
		data.setAuthProvider(provider);
		data.setOauth2ClientContent(client());
		data.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		data.setDescription("Keycloak company realm");
		data.setUserMatching(matching);
		return data;
	}

	@Test
	void theReadAnswersTheMatchingAndHowManyUsersLockIt() throws Exception {
		registered(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);
		when(service.countUsersOfOauth2Configuration(REGISTRATION)).thenReturn(4L);

		Oauth2ProviderModifiableData read = controller.findOauth2ProviderRegistrationByRegistrationId(REGISTRATION);

		assertThat(read.getUserMatching()).isEqualTo(Oauth2UserMatching.LOGIN_NAME);
		assertThat(read.getUserCount()).isEqualTo(4);
	}

	/** A login configuration that never stated a matching is shown as what it does: by e-mail. */
	@Test
	void aLoginConfigurationThatStatesNoMatchingIsAnsweredAsByEmail() throws Exception {
		registered(Oauth2ConfigurationType.AUTHENTICATION, null);

		Oauth2ProviderModifiableData read = controller.findOauth2ProviderRegistrationByRegistrationId(REGISTRATION);

		assertThat(read.getUserMatching()).isEqualTo(Oauth2UserMatching.EMAIL);
		assertThat(read.getUserCount()).isZero();
	}

	/** A configuration that is not for logins matches nobody, and is answered without a matching. */
	@Test
	void anIntegrationConfigurationIsAnsweredWithoutAMatching() throws Exception {
		registered(Oauth2ConfigurationType.INTEGRATION, null);

		assertThat(controller.findOauth2ProviderRegistrationByRegistrationId(REGISTRATION).getUserMatching())
				.isNull();
	}

	@Test
	void theMatchingChosenInTheFormReachesTheInsertOfALibraryProvider() throws Exception {
		when(service.insertOauth2Configuration(eq(AuthProvider.keycloak), any(), any(), any(), any(), any(), any(),
				any())).thenReturn(REGISTRATION);
		registered(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);

		Oauth2ProviderModifiableData inserted = controller
				.insertOauth2ProviderRegistration(posted(AuthProvider.keycloak, Oauth2UserMatching.LOGIN_NAME));

		verify(service).insertOauth2Configuration(eq(AuthProvider.keycloak), any(), isNull(), isNull(),
				eq(Oauth2ConfigurationType.AUTHENTICATION), eq("Keycloak company realm"), isNull(),
				eq(Oauth2UserMatching.LOGIN_NAME));
		assertThat(inserted.getUserMatching()).isEqualTo(Oauth2UserMatching.LOGIN_NAME);
	}

	@Test
	void theMatchingChosenInTheFormReachesTheInsertOfAGenericProvider() throws Exception {
		Oauth2ProviderModifiableData data = posted(AuthProvider.oauth2_generic, Oauth2UserMatching.LOGIN_NAME);
		Oauth2ProviderConfig providerConfig = new Oauth2ProviderConfig();
		data.setProviderConfiguration(providerConfig);
		when(service.insertOauth2Configuration(eq(providerConfig), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(REGISTRATION);
		registered(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.LOGIN_NAME);

		controller.insertOauth2ProviderRegistration(data);

		verify(service).insertOauth2Configuration(eq(providerConfig), any(), isNull(), isNull(),
				eq(Oauth2ConfigurationType.AUTHENTICATION), eq("Keycloak company realm"), isNull(),
				eq(Oauth2UserMatching.LOGIN_NAME));
	}

	@Test
	void theMatchingChosenInTheFormReachesTheUpdate() throws Exception {
		registered(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);

		controller.updateOauth2ProviderRegistration(posted(AuthProvider.keycloak, Oauth2UserMatching.EMAIL));

		verify(service).updateOauth2Configuration(eq(REGISTRATION), isNull(), any(), isNull(), isNull(),
				eq(Oauth2ConfigurationType.AUTHENTICATION), eq("Keycloak company realm"), isNull(),
				eq(Oauth2UserMatching.EMAIL));
	}

	/**
	 * The number of users is answered, never read: a form sends back what it was
	 * given, and what comes back in it changes nothing. The answer carries the count
	 * the service gives, whatever was posted.
	 */
	@Test
	void theUserCountSentBackByTheFormIsNotRead() throws Exception {
		Oauth2ProviderModifiableData data = new ObjectMapper().readValue("{\"code\":\"" + REGISTRATION
				+ "\",\"authProvider\":\"keycloak\",\"configurationType\":\"AUTHENTICATION\","
				+ "\"description\":\"Keycloak company realm\",\"userMatching\":\"EMAIL\",\"userCount\":99}",
				Oauth2ProviderModifiableData.class);
		registered(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
		when(service.countUsersOfOauth2Configuration(REGISTRATION)).thenReturn(2L);

		Oauth2ProviderModifiableData updated = controller.updateOauth2ProviderRegistration(data);

		assertThat(updated.getUserCount()).isEqualTo(2);
	}

	/** What uses the configuration is answered as the service tells it. */
	@Test
	void theReadAnswersWhatUsesTheConfiguration() throws Exception {
		registered(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
		when(service.usesOfOauth2Configuration(REGISTRATION))
				.thenReturn(List.of("the shared SSO binding of the content system SHAREPOINT_MAIN"));

		Oauth2ProviderModifiableData read = controller.findOauth2ProviderRegistrationByRegistrationId(REGISTRATION);

		assertThat(read.getUsedBy()).containsExactly("the shared SSO binding of the content system SHAREPOINT_MAIN");
	}

	/**
	 * What uses the configuration is answered, never read: what a form sends back in it
	 * reaches nothing, and the answer carries what the service tells.
	 */
	@Test
	void theUsesSentBackByTheFormAreNotRead() throws Exception {
		Oauth2ProviderModifiableData data = new ObjectMapper().readValue("{\"code\":\"" + REGISTRATION
				+ "\",\"authProvider\":\"keycloak\",\"configurationType\":\"AUTHENTICATION\","
				+ "\"description\":\"Keycloak company realm\",\"userMatching\":\"EMAIL\","
				+ "\"usedBy\":[\"something made up\"]}", Oauth2ProviderModifiableData.class);
		registered(Oauth2ConfigurationType.AUTHENTICATION, Oauth2UserMatching.EMAIL);
		when(service.usesOfOauth2Configuration(REGISTRATION)).thenReturn(List.of());

		Oauth2ProviderModifiableData updated = controller.updateOauth2ProviderRegistration(data);

		verify(service).updateOauth2Configuration(eq(REGISTRATION), isNull(), isNull(), isNull(), isNull(),
				eq(Oauth2ConfigurationType.AUTHENTICATION), eq("Keycloak company realm"), isNull(),
				eq(Oauth2UserMatching.EMAIL));
		assertThat(updated.getUsedBy()).isEmpty();
	}

	/** What the user form chooses among, as the service lists it. */
	@Test
	void theLoginConfigurationsAreListed() {
		List<Oauth2LoginConfigurationInfo> configurations = List.of(new Oauth2LoginConfigurationInfo(REGISTRATION,
				AuthProvider.keycloak, "Keycloak company realm", Oauth2UserMatching.LOGIN_NAME, 12));
		when(service.findLoginConfigurations()).thenReturn(configurations);

		assertThat(controller.getOauth2LoginConfigurations()).isEqualTo(configurations);
	}

	/** The number of users of a configuration is for administrators only, as the whole controller is. */
	@Test
	void theListingIsForAdministratorsOnly() {
		assertThat(OAuth2AdminController.class.getAnnotation(PreAuthorize.class).value())
				.isEqualTo("hasRole('ADMIN')");
	}
}
