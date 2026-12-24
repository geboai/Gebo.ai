/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.stereotype.Service;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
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
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.services.IGOauth2ConfigurationService;
import ai.gebo.security.services.IGOauth2ConfigurationUsage;
import ai.gebo.security.services.IGOauth2LoginConfigurationUsage;
import ai.gebo.security.services.IGOauth2ProvidersLibraryDao;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Service
public class GOauth2ConfigurationServiceImpl implements IGOauth2ConfigurationService {
	// AI generated comments
	// Autowired services for handling secrets and configurations
	@Autowired
	IGeboSecretsAccessService secretService;
	@Autowired
	IGOauth2RuntimeConfigurationDao repository;

	@Autowired
	IGOauth2ProvidersLibraryDao providersLibraryDao;

	@Autowired
	IGSecurityAuditLoggerService securityAuditLoggerService;

	// Asked how many users a configuration has. The directory, because it is there on
	// every service, with or without the user store. And through an ObjectProvider,
	// looked up at first use: this service is needed to build the security filter
	// chain, long before a directory has any reason to exist, and what a directory
	// depends on is not this service's to know.
	@Autowired
	ObjectProvider<IGSecurityDirectory> securityDirectory;

	/**
	 * The products' uses of the login configurations (see
	 * {@link IGOauth2LoginConfigurationUsage}); none by default. Looked up at first use,
	 * as the directory is.
	 */
	@Autowired
	ObjectProvider<IGOauth2LoginConfigurationUsage> loginConfigurationUsages;

	/**
	 * The products' uses of the configurations of any purpose (see
	 * {@link IGOauth2ConfigurationUsage}); none by default. Looked up at first use,
	 * as the directory is.
	 */
	@Autowired
	ObjectProvider<IGOauth2ConfigurationUsage> configurationUsages;

	/**
	 * What uses a login configuration and needs it to stay one, as the products
	 * describe it; empty for a configuration of another purpose.
	 */
	private List<String> loginUsesOf(Oauth2RuntimeConfiguration configuration) {
		if (configuration.getConfigurationType() != Oauth2ConfigurationType.AUTHENTICATION
				|| loginConfigurationUsages == null) {
			return List.of();
		}
		List<String> uses = new ArrayList<>();
		for (IGOauth2LoginConfigurationUsage usage : loginConfigurationUsages.stream().toList()) {
			List<String> found = usage.usesOfLoginConfiguration(configuration.getRegistrationId());
			if (found != null) {
				uses.addAll(found);
			}
		}
		return uses;
	}

	/**
	 * Everything that uses a configuration, as the products describe it: the uses of
	 * a login configuration first, then those of a configuration of any purpose.
	 */
	private List<String> usesOf(Oauth2RuntimeConfiguration configuration) {
		List<String> uses = new ArrayList<>(loginUsesOf(configuration));
		if (configurationUsages != null) {
			for (IGOauth2ConfigurationUsage usage : configurationUsages.stream().toList()) {
				List<String> found = usage.usesOf(configuration.getRegistrationId());
				if (found != null) {
					uses.addAll(found);
				}
			}
		}
		return uses;
	}

	/**
	 * How many users a configuration has, see
	 * {@link IGOauth2ConfigurationService#countUsersOfOauth2Configuration(String)}.
	 */
	private long usersOf(Oauth2RuntimeConfiguration configuration) {
		// The users of the provider that carry no configuration id yet are counted for a
		// login configuration only: nobody ever signed in through an integration one, so
		// none of them can be its own.
		boolean forLogins = configuration.getConfigurationType() == Oauth2ConfigurationType.AUTHENTICATION;
		AuthProvider providerOfUnboundUsers = forLogins ? configuration.getProvider() : null;
		return securityDirectory.getObject().countUsersOfOauth2Configuration(configuration.getRegistrationId(),
				providerOfUnboundUsers);
	}

	/**
	 * The matching to store for a configuration, out of the one asked for.
	 *
	 * <p>
	 * Only a login configuration keeps one: for any other purpose nobody is matched.
	 * And matching by login name needs a provider that says in which claim the login
	 * name comes: where it says none, no sign-in could ever be matched.
	 * </p>
	 */
	private static Oauth2UserMatching userMatchingToStore(AuthProvider provider,
			Oauth2ConfigurationType configurationType, Oauth2UserMatching userMatching) throws GeboOauth2Exception {
		if (configurationType != Oauth2ConfigurationType.AUTHENTICATION) {
			return null;
		}
		if (userMatching == Oauth2UserMatching.LOGIN_NAME && provider != null
				&& !provider.isLoginNameMatchingAvailable()) {
			throw new GeboOauth2Exception("The authentication provider " + provider
					+ " tells no login name: its users can be matched by e-mail only");
		}
		return userMatching;
	}

	// Takes an already-created SecurityEvent (never calls newSecurityEvent()
	// itself) so newSecurityEvent()'s caller-stack capture points at the real
	// public API method, not at this shared helper.
	private void logOauth2ConfigEvent(SecurityEvent event, String action, String resourceId, String outcome) {
		event.setEventType(SecurityAuditTaxonomy.EventType.INTEGRATION_CONFIGURATION);
		event.setCategory(SecurityAuditTaxonomy.Category.INTEGRATION_CONFIGURATION);
		event.setAction(action);
		event.setResourceId(resourceId);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}

	/**
	 * Default constructor
	 */
	public GOauth2ConfigurationServiceImpl() {

	}

	/**
	 * Stores a new OAuth2 configuration in the system using provider configuration.
	 *
	 * @param providerConfiguration The provider configuration.
	 * @param oauth2ClientContent   The secret content for the OAuth2 client.
	 * @param authClientMethod      The client authentication method.
	 * @param authGrantType         The authorization grant type.
	 * @param configurationType     The list of configuration types.
	 * @return The unique ID of the stored configuration.
	 * @throws GeboOauth2Exception If an error occurs during the storage process.
	 */
	@Override
	public String insertOauth2Configuration(@NotNull @Valid Oauth2ProviderConfig providerConfiguration,
			@NotNull @Valid GeboOauth2SecretContent oauth2ClientContent, Oauth2ClientAuthMethod authClientMethod,
			Oauth2AuthorizationGrantType authGrantType, @NotNull Oauth2ConfigurationType configurationType,
			String description, List<String> resourceServerAudiences, Oauth2UserMatching userMatching)
			throws GeboOauth2Exception {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			String id = insertOauth2ConfigurationInternal(providerConfiguration, oauth2ClientContent, authClientMethod,
					authGrantType, configurationType, description, resourceServerAudiences, userMatching);
			logOauth2ConfigEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_INSERT, id,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			return id;
		} catch (RuntimeException | GeboOauth2Exception e) {
			logOauth2ConfigEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_INSERT, null,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	private String insertOauth2ConfigurationInternal(Oauth2ProviderConfig providerConfiguration,
			GeboOauth2SecretContent oauth2ClientContent, Oauth2ClientAuthMethod authClientMethod,
			Oauth2AuthorizationGrantType authGrantType, Oauth2ConfigurationType configurationType,
			String description, List<String> resourceServerAudiences, Oauth2UserMatching userMatching)
			throws GeboOauth2Exception {
		AuthProvider authProvider = AuthProvider.oauth2_generic;
		String uniqueId = authProvider.name() + "-" + UUID.randomUUID().toString();
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		// Before the secret is stored: a refusal must leave nothing behind.
		configuration.setUserMatching(userMatchingToStore(authProvider, configurationType, userMatching));
		configuration.setAuthGrantType(authGrantType);
		configuration.setClientAuthMethod(authClientMethod);
		configuration.setConfigurationType(configurationType);
		configuration.setProvider(authProvider);
		configuration.setRegistrationId(uniqueId);
		// Without this the description typed when the configuration is created is lost:
		// it is what names the configuration in the setup list and what labels the
		// provider's button on the login page, which would otherwise be blank.
		configuration.setDescription(description);
		configuration.setResourceServerAudiences(resourceServerAudiences);
		configuration.setProviderConfig(providerConfiguration);
		try {
			// Store the secret content using a unique identifier
			String secretId = secretService.storeSecret(oauth2ClientContent,
					"Oauth2 configuration for " + authProvider.name(), "oauth2-" + authProvider.name());
			configuration.setClientSecretId(secretId);
		} catch (GeboCryptSecretException e) {
			// Handle any exceptions raised during the storage of secrets
			throw new GeboOauth2Exception("Secret layer raising an error", e);
		}
		repository.insert(configuration);
		return uniqueId;
	}

	@Override
	public String insertOauth2Configuration(AuthProvider authProvider, GeboOauth2SecretContent oauth2ClientContent,
			Oauth2ClientAuthMethod authClientMethod, Oauth2AuthorizationGrantType authGrantType,
			Oauth2ConfigurationType configurationType, String description, List<String> resourceServerAudiences,
			Oauth2UserMatching userMatching) throws GeboOauth2Exception {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			String id = insertOauth2ConfigurationInternal(authProvider, oauth2ClientContent, authClientMethod,
					authGrantType, configurationType, description, resourceServerAudiences, userMatching);
			logOauth2ConfigEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_INSERT, id,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
			return id;
		} catch (RuntimeException | GeboOauth2Exception e) {
			logOauth2ConfigEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_INSERT, null,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	private String insertOauth2ConfigurationInternal(AuthProvider authProvider,
			GeboOauth2SecretContent oauth2ClientContent, Oauth2ClientAuthMethod authClientMethod,
			Oauth2AuthorizationGrantType authGrantType, Oauth2ConfigurationType configurationType, String description,
			List<String> resourceServerAudiences, Oauth2UserMatching userMatching) throws GeboOauth2Exception {

		String uniqueId = authProvider.name() + "-" + UUID.randomUUID().toString();
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		// Before the secret is stored: a refusal must leave nothing behind.
		configuration.setUserMatching(userMatchingToStore(authProvider, configurationType, userMatching));
		configuration.setAuthGrantType(authGrantType);
		configuration.setClientAuthMethod(authClientMethod);
		configuration.setConfigurationType(configurationType);
		configuration.setProvider(authProvider);
		configuration.setRegistrationId(uniqueId);
		// See the generic insert above: the description has to be kept here too.
		configuration.setDescription(description);
		configuration.setResourceServerAudiences(resourceServerAudiences);
		try {
			// Store the secret content using a unique identifier
			String secretId = secretService.storeSecret(oauth2ClientContent,
					"Oauth2 configuration for " + authProvider.name(), "oauth2-" + authProvider.name());
			configuration.setClientSecretId(secretId);
		} catch (GeboCryptSecretException e) {
			// Handle any exceptions raised during the storage of secrets
			throw new GeboOauth2Exception("Secret layer raising an error", e);
		}
		repository.insert(configuration);
		return uniqueId;
	}

	/**
	 * Deletes an existing OAuth2 configuration based on ID.
	 *
	 * @param id The unique ID of the configuration.
	 * @throws GeboOauth2Exception If an error occurs during the deletion process.
	 */
	@Override
	public void deleteOauth2Configuration(String id) throws GeboOauth2Exception {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			Oauth2RuntimeConfiguration data = repository.findByCode(id);
			if (data != null) {
				if (data.getReadOnly() != null && data.getReadOnly())
					throw new GeboOauth2Exception("Trying to delete a readOnly oauth2 configuration " + id);
				// Its users sign in through it and nothing else: without it they would be
				// accounts nobody can reach. They are deleted, or moved to another
				// configuration, first. Checked before the secret goes, so that a refusal
				// leaves the configuration whole.
				long users = usersOf(data);
				if (users > 0)
					throw new GeboOauth2Exception("The oauth2 configuration " + id + " has " + users
							+ " user(s) and cannot be deleted: delete them or move them to another configuration first");
				// What a product binds to it would stop working, and say nothing.
				List<String> uses = usesOf(data);
				if (!uses.isEmpty())
					throw new GeboOauth2Exception("The oauth2 configuration " + id + " is used by "
							+ String.join(", ", uses)
							+ " and cannot be deleted: make them use another configuration first");
				try {
					// Attempt to delete the associated secret
					secretService.deleteSecret(data.getClientSecretId());
				} catch (GeboCryptSecretException e) {
					// Handle any exceptions raised during the deletion of secrets
					throw new GeboOauth2Exception("Secret layer raising an error in deletion", e);
				}
				repository.delete(data);
			}
			logOauth2ConfigEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_DELETE, id,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException | GeboOauth2Exception e) {
			logOauth2ConfigEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_DELETE, id,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Finds the OAuth2 client registration using the registration ID.
	 *
	 * @param id The unique ID of the registration.
	 * @return The OAuth2 client registration, or null if not found.
	 * @throws GeboOauth2Exception If an error occurs during the retrieval process.
	 */
	@Override
	public Oauth2ClientRegistration findOauth2ClientRegistrationByRegistrationId(String id) throws GeboOauth2Exception {
		Oauth2RuntimeConfiguration data = repository.findByCode(id);
		if (data == null)
			return null;
		Oauth2RuntimeConfiguration config = data;

		return complete(config);
	}

	/**
	 * Completes the OAuth2 client registration process using the runtime
	 * configuration.
	 *
	 * @param config The runtime configuration for OAuth2.
	 * @return A complete OAuth2 client registration.
	 * @throws GeboOauth2Exception If an error occurs during the completion process.
	 */
	private Oauth2ClientRegistration complete(Oauth2RuntimeConfiguration config) throws GeboOauth2Exception {
		GeboOauth2SecretContent secretClient = null;

		Oauth2ProviderConfig providerConfig = config.getProviderConfig();
		// for standard providers take references from static YML providerConfig =
		if (providerConfig == null && config.getProvider() != AuthProvider.oauth2_generic) {
			providerConfig = providersLibraryDao.findByCode(config.getProvider().name());
			config.setProviderConfig(providerConfig);
		}

		if (config.getReadOnly() == null || !config.getReadOnly()) {
			String secretId = config.getClientSecretId();
			try {
				// Retrieve secret content using the secret ID
				AbstractGeboSecretContent secretContent = secretService.getSecretContentById(secretId);
				if (secretContent != null && secretContent instanceof GeboOauth2SecretContent) {
					secretClient = (GeboOauth2SecretContent) secretContent;
				} else {
					// Throw exception if there's an issue with the secret storage layer
					throw new GeboOauth2Exception("Problems in the underlying secret storage layer for " + secretId
							+ " is " + (secretContent != null && secretContent.type() != null
									? secretContent.type().name()
									: "NULL"));
				}
			} catch (GeboCryptSecretException e) {
				// Handle any exceptions raised during the retrieval of secrets
				throw new GeboOauth2Exception("Problems in the underlying secret storage layer for " + secretId, e);
			}
		} else {
			// Build a mocked up GeboOauth2SecretContent for plain text secret received from
			// YML
			secretClient = config.getClient();
		}
		return new Oauth2ClientRegistration(secretClient, config);
	}

	/**
	 * Finds the Spring Security OAuth2 ClientRegistration using the registration
	 * ID.
	 *
	 * @param id The unique ID of the registration.
	 * @return The ClientRegistration.
	 * @throws GeboOauth2Exception If an error occurs during the retrieval process.
	 */
	@Override
	public ClientRegistration findClientRegistrationByRegistrationId(String id) throws GeboOauth2Exception {
		return Oauth2ClientRegistration.toClientRegistration(findOauth2ClientRegistrationByRegistrationId(id));
	}

	/**
	 * Finds all OAuth2 client registrations by provider.
	 *
	 * @param provider The authentication provider.
	 * @return A list of OAuth2 client registrations.
	 * @throws GeboOauth2Exception If an error occurs during the retrieval process.
	 */
	@Override
	public List<Oauth2ClientRegistration> findOauth2ClientRegistrationByProvider(AuthProvider provider)
			throws GeboOauth2Exception {
		List<Oauth2ClientRegistration> out = new ArrayList<>();
		List<Oauth2RuntimeConfiguration> list = repository.findByProvider(provider);
		for (Oauth2RuntimeConfiguration config : list) {
			out.add(complete(config));
		}
		return out;
	}

	/**
	 * Finds all OAuth2 client registrations by provider and configuration type.
	 *
	 * @param provider The authentication provider.
	 * @param type     The configuration type.
	 * @return A list of OAuth2 client registrations.
	 * @throws GeboOauth2Exception If an error occurs during the retrieval process.
	 */
	@Override
	public List<Oauth2ClientRegistration> findOauth2ClientRegistrationByProviderAndConfigurationType(
			AuthProvider provider, Oauth2ConfigurationType type) throws GeboOauth2Exception {
		List<Oauth2ClientRegistration> out = new ArrayList<>();
		List<Oauth2RuntimeConfiguration> list = repository.findByProviderAndConfigurationType(provider, type);
		for (Oauth2RuntimeConfiguration config : list) {
			out.add(complete(config));
		}
		return out;
	}

	@Override
	public List<Oauth2ClientAuthorizativeInfo> findAllAauthorizativeRegistrations() {
		List<Oauth2RuntimeConfiguration> list = repository
				.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		return list.stream().map(x -> {
			Oauth2ClientAuthorizativeInfo data = new Oauth2ClientAuthorizativeInfo(x.getRegistrationId(),
					x.getProvider().name(), x.getDescription());
			return data;
		}).toList();

	}

	@Override
	public void updateOauth2Configuration(String registrationId, Oauth2ProviderConfig providerConfiguration,
			@NotNull @Valid GeboOauth2SecretContent oauth2ClientContent, Oauth2ClientAuthMethod authClientMethod,
			Oauth2AuthorizationGrantType authGrantType, Oauth2ConfigurationType configurationType, String description,
			List<String> resourceServerAudiences, Oauth2UserMatching userMatching) throws GeboOauth2Exception {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			Oauth2RuntimeConfiguration data = repository.findByCode(registrationId);
			if (data == null)
				throw new GeboOauth2Exception("Unkown registrationid:" + registrationId);
			if (data != null && data.getReadOnly() != null && data.getReadOnly()) {
				throw new GeboOauth2Exception("registrationid:" + registrationId + " is not modifiable");
			}
			Oauth2UserMatching matchingToStore = userMatchingToStore(data.getProvider(), configurationType,
					userMatching);
			// What the users of a login configuration lock. Their usernames were written
			// by the matching in force, the provider's e-mail or its login name: changed
			// under them, their next sign-in would look for another username and find
			// nobody, or somebody else. And they sign in through this configuration: no
			// longer one for logins, they could not. The users are counted only when one
			// of the two is about to change.
			if (data.getConfigurationType() == Oauth2ConfigurationType.AUTHENTICATION) {
				boolean noLongerForLogins = configurationType != Oauth2ConfigurationType.AUTHENTICATION;
				Oauth2UserMatching matchingAsked = matchingToStore != null ? matchingToStore
						: Oauth2UserMatching.EMAIL;
				boolean matchingChanges = !noLongerForLogins && matchingAsked != data.effectiveUserMatching();
				if (noLongerForLogins || matchingChanges) {
					long users = usersOf(data);
					if (users > 0) {
						throw new GeboOauth2Exception("The oauth2 configuration " + registrationId + " has " + users
								+ " user(s): "
								+ (noLongerForLogins ? "it must stay a login configuration"
										: "how its users are matched (" + data.effectiveUserMatching()
												+ ") cannot change")
								+ " until they are deleted or moved to another configuration");
					}
				}
				// What a product binds to it as a login configuration relies on its being one
				// too. The uses of any purpose do not: they read it whatever its purpose.
				if (noLongerForLogins) {
					List<String> uses = loginUsesOf(data);
					if (!uses.isEmpty()) {
						throw new GeboOauth2Exception("The oauth2 configuration " + registrationId + " is used by "
								+ String.join(", ", uses)
								+ ": it must stay a login configuration until they use another one");
					}
				}
			}

			data.setDescription(description);
			data.setProviderConfig(providerConfiguration);
			data.setConfigurationType(configurationType);
			data.setClientAuthMethod(authClientMethod);
			data.setAuthGrantType(authGrantType);
			data.setResourceServerAudiences(resourceServerAudiences);
			data.setUserMatching(matchingToStore);
			repository.save(data);
			try {
				SecretInfo info = secretService.getSecretInfoById(data.getClientSecretId());
				// The context the insert gave the secret is kept: the registration id here would
				// take it out of the secrets of its context.
				secretService.updateSecret(oauth2ClientContent, info.getDescription(), info.getContextCode(),
						data.getClientSecretId());
			} catch (GeboCryptSecretException e) {
				throw new GeboOauth2Exception("Cannot modify secret on registrationId:" + registrationId, e);
			}
			logOauth2ConfigEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_UPDATE, registrationId,
					SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException | GeboOauth2Exception e) {
			logOauth2ConfigEvent(event, SecurityAuditTaxonomy.Action.OAUTH2_CLIENT_CONFIG_UPDATE, registrationId,
					SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	@Override
	public long countUsersOfOauth2Configuration(String registrationId) {
		Oauth2RuntimeConfiguration data = repository.findByCode(registrationId);
		return data != null ? usersOf(data) : 0;
	}

	@Override
	public List<String> usesOfOauth2Configuration(String registrationId) {
		Oauth2RuntimeConfiguration data = repository.findByCode(registrationId);
		return data != null ? usesOf(data) : List.of();
	}

	@Override
	public List<Oauth2LoginConfigurationInfo> findLoginConfigurations() {
		return repository.findByConfigurationType(Oauth2ConfigurationType.AUTHENTICATION).stream()
				.map(x -> new Oauth2LoginConfigurationInfo(x.getRegistrationId(), x.getProvider(), x.getDescription(),
						x.effectiveUserMatching(), usersOf(x)))
				.toList();
	}

	@Override
	public List<Oauth2ConfigurationInfo> findConfigurations() {
		return repository.getConfigurations().stream().map(x -> new Oauth2ConfigurationInfo(x.getRegistrationId(),
				x.getProvider(), x.getDescription(), x.getConfigurationType())).toList();
	}

}