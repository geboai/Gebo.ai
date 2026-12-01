package ai.gebo.security.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.AuthProvider.AuthProviderDto;
import ai.gebo.security.model.Oauth2ProviderModifiableData;
import ai.gebo.security.model.oauth2.GeboOauth2Exception;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationInfo;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2LoginConfigurationInfo;
import ai.gebo.security.services.IGOauth2ConfigurationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/OAuth2AdminController")
public class OAuth2AdminController {

	final IGOauth2ConfigurationService oauth2ConfiguratoinService;

	public OAuth2AdminController(IGOauth2ConfigurationService oauth2ConfiguratoinService) {
		this.oauth2ConfiguratoinService = oauth2ConfiguratoinService;
	}

	@GetMapping(value = "getProviders", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<AuthProviderDto> getProviders() {

		return AuthProvider.getOauth2Providers();

	}

	@PostMapping(value = "insertOauth2ProviderRegistration", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Oauth2ProviderModifiableData insertOauth2ProviderRegistration(
			@NotNull @Valid @RequestBody Oauth2ProviderModifiableData data) throws GeboOauth2Exception {
		String registrationId = null;
		if (data.getAuthProvider() == AuthProvider.oauth2_generic) {
			if (data.getOauth2ClientContent() == null) {
				throw new RuntimeException(
						"If authProvider is oauth2_generic a custom provider configuration has to be inserted");
			}
			registrationId = oauth2ConfiguratoinService.insertOauth2Configuration(data.getProviderConfiguration(),
					data.getOauth2ClientContent(), data.getAuthClientMethod(), data.getAuthGrantType(),
					data.getConfigurationType(), data.getDescription(), data.getResourceServerAudiences(),
					data.getUserMatching());
		} else {
			registrationId = oauth2ConfiguratoinService.insertOauth2Configuration(data.getAuthProvider(),
					data.getOauth2ClientContent(), data.getAuthClientMethod(), data.getAuthGrantType(),
					data.getConfigurationType(), data.getDescription(), data.getResourceServerAudiences(),
					data.getUserMatching());
		}
		Oauth2ClientRegistration registration = oauth2ConfiguratoinService
				.findOauth2ClientRegistrationByRegistrationId(registrationId);
		return toModifiableData(registration);
	}

	@GetMapping(value = "findOauth2ProviderRegistrationByRegistrationId", produces = MediaType.APPLICATION_JSON_VALUE)
	public Oauth2ProviderModifiableData findOauth2ProviderRegistrationByRegistrationId(
			@RequestParam("registrationId") String registrationId) throws GeboOauth2Exception {
		Oauth2ClientRegistration registration = oauth2ConfiguratoinService
				.findOauth2ClientRegistrationByRegistrationId(registrationId);
		return toModifiableData(registration);
	}

	@PostMapping(value = "updateOauth2ProviderRegistration", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Oauth2ProviderModifiableData updateOauth2ProviderRegistration(
			@NotNull @Valid @RequestBody Oauth2ProviderModifiableData data) throws GeboOauth2Exception {
		oauth2ConfiguratoinService.updateOauth2Configuration(data.getCode(), data.getProviderConfiguration(),
				data.getOauth2ClientContent(), data.getAuthClientMethod(), data.getAuthGrantType(),
				data.getConfigurationType(), data.getDescription(), data.getResourceServerAudiences(),
				data.getUserMatching());
		Oauth2ClientRegistration registration = oauth2ConfiguratoinService
				.findOauth2ClientRegistrationByRegistrationId(data.getCode());
		return toModifiableData(registration);
	}

	@DeleteMapping(value = "deleteOauth2ProviderRegistration", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void deleteOauth2ProviderRegistration(@NotNull @Valid @RequestBody Oauth2ProviderModifiableData data)
			throws GeboOauth2Exception {
		this.oauth2ConfiguratoinService.deleteOauth2Configuration(data.getCode());
	}

	/**
	 * The login configurations, each with how its users are matched and how many it
	 * has: what the user form offers when a user is bound to one, and what tells it
	 * whether the username to type is the provider's e-mail or the provider's login
	 * name. The method name is the operationId, and it is not the name of any other
	 * controller method.
	 */
	@GetMapping(value = "getOauth2LoginConfigurations", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<Oauth2LoginConfigurationInfo> getOauth2LoginConfigurations() {
		return oauth2ConfiguratoinService.findLoginConfigurations();
	}

	/**
	 * Every OAuth2 configuration, of both purposes: what the MCP server and the remote
	 * A2A agent forms offer for the client-credentials grant, which gets its tokens
	 * through a configuration whatever its purpose. The method name is the
	 * operationId, and it is not the name of any other controller method.
	 */
	@GetMapping(value = "getOauth2Configurations", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<Oauth2ConfigurationInfo> getOauth2Configurations() {
		return oauth2ConfiguratoinService.findConfigurations();
	}

	private Oauth2ProviderModifiableData toModifiableData(Oauth2ClientRegistration registration) {
		if (registration == null)
			return null;
		Oauth2ProviderModifiableData data = new Oauth2ProviderModifiableData();
		data.setConfigurationType(registration.getRuntimeConfiguration().getConfigurationType());
		data.setOauth2ClientContent(registration.getClientRegistration());
		data.setAuthClientMethod(registration.getRuntimeConfiguration().getClientAuthMethod());
		data.setAuthGrantType(registration.getRuntimeConfiguration().getAuthGrantType());
		data.setDescription(registration.getRuntimeConfiguration().getDescription());
		data.setAuthProvider(registration.getRuntimeConfiguration().getProvider());
		data.setCode(registration.getRuntimeConfiguration().getRegistrationId());
		data.setResourceServerAudiences(registration.getRuntimeConfiguration().getResourceServerAudiences());
		// only a configuration declared in the application's configuration is read only, the
		// others carry no value: answered as null, it was refused by the update it was sent back to
		data.setReadOnly(Boolean.TRUE.equals(registration.getRuntimeConfiguration().getReadOnly()));
		if (data.getAuthProvider() != null && data.getAuthProvider() == AuthProvider.oauth2_generic) {
			data.setProviderConfiguration(registration.getRuntimeConfiguration().getProviderConfig());
		}
		// the matching in force, so that the form shows by e-mail for a login configuration
		// that never stated one; a configuration that is not for logins has none
		if (data.getConfigurationType() == Oauth2ConfigurationType.AUTHENTICATION) {
			data.setUserMatching(registration.getRuntimeConfiguration().effectiveUserMatching());
		}
		// how many users lock the matching and the deletion of this configuration
		data.setUserCount(oauth2ConfiguratoinService.countUsersOfOauth2Configuration(data.getCode()));
		// what uses it locks its deletion, and the purpose of a login configuration
		data.setUsedBy(oauth2ConfiguratoinService.usesOfOauth2Configuration(data.getCode()));
		return data;
	}
}
