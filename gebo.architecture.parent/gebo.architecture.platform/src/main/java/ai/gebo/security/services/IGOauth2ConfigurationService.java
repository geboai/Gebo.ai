package ai.gebo.security.services;

import java.util.List;

import org.springframework.security.oauth2.client.registration.ClientRegistration;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.GeboOauth2Exception;
import ai.gebo.security.model.oauth2.Oauth2AuthorizationGrantType;
import ai.gebo.security.model.oauth2.Oauth2ClientAuthMethod;
import ai.gebo.security.model.oauth2.Oauth2ClientAuthorizativeInfo;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationInfo;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2LoginConfigurationInfo;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Service interface for managing OAuth2 configurations.
 * 
 * Provides methods to store, delete, and find OAuth2 configurations based on
 * specific parameters such as provider, configuration type, and client
 * registration id.
 * 
 * AI generated comments
 */
public interface IGOauth2ConfigurationService {

	/***************************************************************
	 * Store oauth2 configuration with standard (retrieved by authProvider enum)
	 * provider configuration
	 * 
	 * @param authProvider
	 * @param oauth2ClientContent
	 * @param authClientMethod
	 * @param authGrantType
	 * @param configurationType
	 * @param description
	 * @param userMatching how the users of a login configuration are matched; null
	 *                     means by e-mail. Kept only for a login configuration
	 * @return
	 * @throws GeboOauth2Exception 
	 */
	public String insertOauth2Configuration(AuthProvider authProvider, GeboOauth2SecretContent oauth2ClientContent,
			Oauth2ClientAuthMethod authClientMethod, Oauth2AuthorizationGrantType authGrantType,
			Oauth2ConfigurationType configurationType, String description, List<String> resourceServerAudiences,
			Oauth2UserMatching userMatching) throws GeboOauth2Exception;

	/**
	 * Store OAuth2 configuration with specified parameters, using a specific
	 * provider configuration.
	 * 
	 * @param providerConfiguration the provider configuration
	 * @param oauth2ClientContent   the OAuth2 client content
	 * @param authClientMethod      the client authentication method
	 * @param authGrantType         the authorization grant type
	 * @param configurationType     the list of configuration types
	 * @param description           TODO
	 * @param userMatching          how the users of a login configuration are
	 *                              matched; null means by e-mail. Kept only for a
	 *                              login configuration
	 * @return the ID of the stored configuration
	 * @throws GeboOauth2Exception if storage fails
	 */
	public String insertOauth2Configuration(@NotNull @Valid Oauth2ProviderConfig providerConfiguration,
			@NotNull @Valid GeboOauth2SecretContent oauth2ClientContent, Oauth2ClientAuthMethod authClientMethod,
			Oauth2AuthorizationGrantType authGrantType, @NotNull @NotEmpty Oauth2ConfigurationType configurationType,
			String description, List<String> resourceServerAudiences, Oauth2UserMatching userMatching)
			throws GeboOauth2Exception;

	/**
	 * Delete the OAuth2 configuration by its ID. A configuration that has users
	 * ({@link #countUsersOfOauth2Configuration(String)}) is not deleted: they could
	 * not sign in any more. Nor is a configuration that something uses
	 * ({@link IGOauth2ConfigurationUsage}, and for a login configuration
	 * {@link IGOauth2LoginConfigurationUsage}).
	 * 
	 * @param id the ID of the configuration to be deleted
	 * @throws GeboOauth2Exception if the deletion fails, or the configuration has users
	 *                             or is used
	 */
	public void deleteOauth2Configuration(String id) throws GeboOauth2Exception;

	/**
	 * Find an OAuth2 client registration by its registration ID.
	 * 
	 * @param id the registration ID
	 * @return the OAuth2 client registration
	 * @throws GeboOauth2Exception if retrieval fails
	 */
	public Oauth2ClientRegistration findOauth2ClientRegistrationByRegistrationId(String id) throws GeboOauth2Exception;

	/**
	 * Find a client registration by its registration ID.
	 * 
	 * @param id the registration ID
	 * @return the client registration
	 * @throws GeboOauth2Exception if retrieval fails
	 */
	public ClientRegistration findClientRegistrationByRegistrationId(String id) throws GeboOauth2Exception;

	/**
	 * Find OAuth2 client registrations by provider.
	 * 
	 * @param provider the authentication provider
	 * @return the list of OAuth2 client registrations
	 * @throws GeboOauth2Exception if retrieval fails
	 */
	public List<Oauth2ClientRegistration> findOauth2ClientRegistrationByProvider(AuthProvider provider)
			throws GeboOauth2Exception;

	/**
	 * Find OAuth2 client registrations by provider and configuration type.
	 * 
	 * @param provider the authentication provider
	 * @param type     the configuration type
	 * @return the list of OAuth2 client registrations
	 * @throws GeboOauth2Exception if retrieval fails
	 */
	public List<Oauth2ClientRegistration> findOauth2ClientRegistrationByProviderAndConfigurationType(
			AuthProvider provider, Oauth2ConfigurationType type) throws GeboOauth2Exception;

	public List<Oauth2ClientAuthorizativeInfo> findAllAauthorizativeRegistrations();

	/**
	 * Update an OAuth2 configuration. While a login configuration has users
	 * ({@link #countUsersOfOauth2Configuration(String)}) two things of it cannot
	 * change: how its users are matched, since their usernames were written by the
	 * matching in force, and its being a login configuration. While a product uses a
	 * login configuration ({@link IGOauth2LoginConfigurationUsage}) it stays a login
	 * configuration too.
	 * 
	 * @param userMatching how the users of a login configuration are matched; null
	 *                     means by e-mail. Kept only for a login configuration
	 * @throws GeboOauth2Exception if the update fails, or changes what the users of the
	 *                             configuration, or what uses it, lock
	 */
	public void updateOauth2Configuration(String registrationId, Oauth2ProviderConfig providerConfiguration,
			@NotNull @Valid GeboOauth2SecretContent oauth2ClientContent, Oauth2ClientAuthMethod authClientMethod,
			Oauth2AuthorizationGrantType authGrantType, Oauth2ConfigurationType configurationType, String description,
			List<String> resourceServerAudiences, Oauth2UserMatching userMatching) throws GeboOauth2Exception;

	/**
	 * How many users an OAuth2 configuration has. The users that carry its id, and,
	 * for a login configuration, also the users of its provider that carry no
	 * configuration id yet: they were created before users were bound to a
	 * configuration, any login configuration of their provider may be theirs, and
	 * their next sign-in tells which.
	 * 
	 * @param registrationId the registration ID
	 * @return the number of users; 0 for an unknown configuration
	 */
	public long countUsersOfOauth2Configuration(String registrationId);

	/**
	 * What uses a configuration, as the products describe it: the uses of any
	 * configuration ({@link IGOauth2ConfigurationUsage}) and, for a login
	 * configuration, the uses that need it to stay one
	 * ({@link IGOauth2LoginConfigurationUsage}).
	 * 
	 * @param registrationId the registration ID
	 * @return what uses it; empty for an unknown configuration
	 */
	public List<String> usesOfOauth2Configuration(String registrationId);

	/**
	 * The login configurations, each with the matching in force and the number of its
	 * users: what an administrator chooses among when binding a user to one.
	 * 
	 * @return the login configurations
	 */
	public List<Oauth2LoginConfigurationInfo> findLoginConfigurations();

	/**
	 * Every configuration, of both purposes, the ones of the application's
	 * configuration files among them: what an administrator chooses among where
	 * something gets its tokens through a configuration whatever its purpose, as an
	 * MCP server or a remote A2A agent does with the client-credentials grant.
	 *
	 * @return every configuration
	 */
	public List<Oauth2ConfigurationInfo> findConfigurations();

}