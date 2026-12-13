/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.secrets.services.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.crypting.services.impl.GeboCryptingServiceImpl;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboAwsConnectionCredentials;
import ai.gebo.secrets.model.GeboGitHubAppContent;
import ai.gebo.secrets.model.GeboX509CertificateContent;
import ai.gebo.secrets.model.GeboCustomSecretContent;
import ai.gebo.secrets.model.GeboGoogleJsonSecretContent;
import ai.gebo.secrets.model.GeboGoogleOauth2SecretContent;
import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.secrets.model.GeboSecret;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboSshKeySecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.repository.GeboSecretRepository;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.secrets.services.IGSecretsAdditionalProvider;
import ai.gebo.secrets.services.IGSecretsAdditionalProviderRepositoryPattern;
import ai.gebo.secrets.services.IGeboSecretsExternalStorageService;
import ai.gebo.secrets.services.IGSecretsStaticConfigurationDao;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import lombok.AllArgsConstructor;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * AI Generated Comments Service implementation of Gebo Secrets Access. Provides
 * functionality to manage secrets including storing, retrieving, and deleting.
 *
 * <h2>Where a secret is looked up, and in which order</h2>
 * <p>
 * A read resolves against, in order:
 * </p>
 * <ol>
 * <li>the {@link IGSecretsStaticConfigurationDao} - the secrets declared under
 * {@code ai.gebo.secrets.config.*} in the configuration;</li>
 * <li>the {@link IGeboSecretsExternalStorageService}, when one is configured and
 * active;</li>
 * <li>the Mongo {@link GeboSecretRepository}.</li>
 * </ol>
 *
 * <p>
 * The configuration comes first on purpose: a secret an operator declared in
 * {@code application.yml} is the deployment's answer for that code, and it must
 * not be possible for anything written into the store later to quietly take its
 * place. The practical consequence is that a configured code <b>shadows</b> a
 * stored secret of the same code - which is also why the write paths refuse that
 * code outright instead of letting a caller create the shadowed record.
 * </p>
 *
 * <h2>Two write guards, for two different things</h2>
 * <ul>
 * <li><b>The content is read-only</b> - {@code readOnly == true} on the passed
 * content, which only this implementation's configuration loader ever sets. A
 * caller that read a configured secret and tried to write it back lands here.</li>
 * <li><b>The code is taken by the configuration</b> - the only check a delete can
 * make, since a delete is given nothing but a code, and the check that keeps the
 * store free of records the read chain could never reach.</li>
 * </ul>
 */
@Service
@AllArgsConstructor
public class GeboSecretsAccessServiceImpl implements IGeboSecretsAccessService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GeboSecretsAccessServiceImpl.class);
	private static final ObjectMapper mapper = new ObjectMapper();

	private final GeboSecretRepository repository;
	private final GeboCryptingServiceImpl cryptService;
	private final Optional<IGeboSecretsExternalStorageService> externalStorage;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;
	private final IGSecretsStaticConfigurationDao staticConfigurationDao;
	private final IGSecretsAdditionalProviderRepositoryPattern additionalProviders;

	// NOTE: takes an already-created SecurityEvent (never calls newSecurityEvent()
	// itself) so the caller-stack metadata newSecurityEvent() captures points at
	// the actual storeSecret/updateSecret/deleteSecret call site, not at this
	// shared helper.
	private void logSecretEvent(SecurityEvent event, String action, String secretId, String outcome) {
		event.setEventType(SecurityAuditTaxonomy.EventType.SECRET_MANAGEMENT);
		event.setCategory(SecurityAuditTaxonomy.Category.SECRET_MANAGEMENT);
		event.setAction(action);
		event.setResourceId(secretId);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}

	private boolean isExternalStorageActive() {
		return externalStorage.isPresent() && externalStorage.get().isConfigured()
				&& externalStorage.get().isActiveStorage();
	}

	/**
	 * Refuses a write whose content is marked read-only.
	 *
	 * @param secret the content about to be written
	 * @throws GeboCryptSecretException if the content is a configuration-declared
	 *                                  secret
	 */
	private void checkNotReadOnly(AbstractGeboSecretContent secret) throws GeboCryptSecretException {
		if (AbstractGeboSecretContent.isReadOnlySecret(secret))
			throw new GeboCryptSecretException(READ_ONLY_SECRET_MESSAGE);
	}

	/**
	 * Refuses a write - or a delete - aimed at a code the configuration declares.
	 *
	 * @param code the code about to be written or deleted
	 * @throws GeboCryptSecretException if the configuration declares that code
	 */
	private void checkCodeNotConfigured(String code) throws GeboCryptSecretException {
		if (staticConfigurationDao.isConfiguredCode(code))
			throw new GeboCryptSecretException(READ_ONLY_SECRET_MESSAGE);
	}

	/**
	 * Retrieve secret content by its ID.
	 * 
	 * @param id The ID of the secret to retrieve.
	 * @return The secret content as an AbstractGeboSecretContent.
	 * @throws GeboCryptSecretException if the secret cannot be decrypted or does
	 *                                  not exist.
	 */
	/**
	 * Gives every bound {@link IGSecretsAdditionalProvider} a chance to resolve
	 * the id before the predefined chain does.
	 *
	 * The untyped counterpart of
	 * {@link #resolveFromAdditionalProviders(String, Class)}, integrated
	 * identically: providers are cycled in repository order, the first non-null
	 * content wins, and a provider that throws is logged and skipped so it
	 * cannot take resolution down for ids it does not own.
	 *
	 * @param id the secret id being resolved
	 * @return the first content a provider produced, or {@code null} if none did
	 */
	private AbstractGeboSecretContent resolveContentFromAdditionalProviders(String id) {
		if (additionalProviders == null)
			return null;
		for (IGSecretsAdditionalProvider provider : additionalProviders.getImplementations()) {
			try {
				AbstractGeboSecretContent content = provider.getSecretContentById(id);
				if (content != null) {
					LOGGER.debug("Secret {} resolved by additional provider {}", id, provider.getProviderId());
					return content;
				}
			} catch (RuntimeException | GeboCryptSecretException e) {
				LOGGER.error("Additional secrets provider " + provider.getProviderId()
						+ " failed resolving secret " + id + "; continuing with the remaining providers", e);
			}
		}
		return null;
	}

	@Override
	public AbstractGeboSecretContent getSecretContentById(String id) throws GeboCryptSecretException {
		AbstractGeboSecretContent provided = resolveContentFromAdditionalProviders(id);
		if (provided != null)
			return provided;
		AbstractGeboSecretContent configured = staticConfigurationDao.findByCode(id);
		if (configured != null)
			return configured;
		if (isExternalStorageActive())
			return externalStorage.get().getSecretContentById(id);
		Optional<GeboSecret> content = repository.findById(id);
		GeboSecret secret = content.isPresent() ? content.get() : null;
		if (secret == null)
			throw new GeboCryptSecretException("Unkown secret with code=>" + id);
		switch (secret.getSecretType()) {
		case SSH_KEY: {
			return uncryptContent(secret, GeboSshKeySecretContent.class);
		}

		case USERNAME_PASSWORD: {
			return uncryptContent(secret, GeboUsernamePasswordContent.class);
		}

		case TOKEN: {
			return uncryptContent(secret, GeboTokenContent.class);
		}
		case CUSTOM_SECRET: {
			return uncryptContent(secret, GeboCustomSecretContent.class);
		}
		case OAUTH2_STANDARD: {
			return uncryptContent(secret, GeboOauth2SecretContent.class);
		}
		case OAUTH2_GOOGLE: {
			return uncryptContent(secret, GeboGoogleOauth2SecretContent.class);
		}
		case GOOGLE_CLOUD_JSON_CREDENTIALS: {
			return uncryptContent(secret, GeboGoogleJsonSecretContent.class);
		}
		case AWS_CONNECTION: {
			return uncryptContent(secret, GeboAwsConnectionCredentials.class);
		}
		case X509_CERTIFICATE: {
			return uncryptContent(secret, GeboX509CertificateContent.class);
		}
		case GITHUB_APP: {
			return uncryptContent(secret, GeboGitHubAppContent.class);
		}
		default:
			throw new GeboCryptSecretException("Unkown value of SecretType ");
		}

	}

	/**
	 * Encrypt secret content.
	 * 
	 * @param secret The secret to encrypt.
	 * @return The encrypted string.
	 * @throws GeboCryptSecretException if encryption fails.
	 */
	private <SecretType extends AbstractGeboSecretContent> String cryptContent(SecretType secret)
			throws GeboCryptSecretException {

		String crypted = null;
		try {
			String serialized = mapper.writeValueAsString(secret);
			crypted = cryptService.crypt(serialized);
		} catch (JacksonException e) {
			throw new GeboCryptSecretException("exception while running storeSecret(...)", e);
		}
		return crypted;
	}

	/**
	 * Decrypt secret content.
	 * 
	 * @param secret The encrypted secret.
	 * @param type   The type to which the secret belongs.
	 * @return The decrypted secret content.
	 * @throws GeboCryptSecretException if decryption fails.
	 */
	private <SecretType extends AbstractGeboSecretContent> SecretType uncryptContent(GeboSecret secret,
			Class<SecretType> type) throws GeboCryptSecretException {
		String cripted = secret.getSecretContent(); // Get encrypted content
		String uncripted = cryptService.decrypt(cripted); // Decrypt content

		try {
			return mapper.readValue(uncripted, type); // Deserialize content
		} catch (JacksonException e) {
			throw new GeboCryptSecretException("Cannot read from secret json format", e);
		}
	}

	/**
	 * Store a new secret.
	 * 
	 * @param secret      The secret content to store.
	 * @param description A description of the secret.
	 * @param contextCode The context code associated with the secret.
	 * @return The generated unique code for the new secret.
	 * @throws GeboCryptSecretException if storing fails.
	 */
	@Override
	public <SecretType extends AbstractGeboSecretContent> String storeSecret(SecretType secret, String description,
			String contextCode) throws GeboCryptSecretException {
		checkNotReadOnly(secret);
		if (isExternalStorageActive()) {
			SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
			try {
				String code = externalStorage.get().storeSecret(secret, description, contextCode);
				logSecretEvent(event, SecurityAuditTaxonomy.Action.SECRET_CREATE, code,
						SecurityAuditTaxonomy.Outcome.SUCCESS);
				return code;
			} catch (RuntimeException e) {
				logSecretEvent(event, SecurityAuditTaxonomy.Action.SECRET_CREATE, null,
						SecurityAuditTaxonomy.Outcome.FAILURE);
				throw e;
			}
		}
		String code = UUID.randomUUID().toString();
		this.storeSecret(secret, description, contextCode, code); // Use detailed store method
		return code;
	}

	/**
	 * Update an existing secret.
	 * 
	 * @param secret      The updated secret content.
	 * @param description The new description.
	 * @param contextCode The new context code.
	 * @param code        The unique code of the secret.
	 * @throws GeboCryptSecretException if the secret cannot be found or updated.
	 */
	@Override
	public <SecretType extends AbstractGeboSecretContent> void updateSecret(SecretType secret, String description,
			String contextCode, String code) throws GeboCryptSecretException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			checkNotReadOnly(secret);
			checkCodeNotConfigured(code);
			if (isExternalStorageActive()) {
				externalStorage.get().updateSecret(secret, description, contextCode, code);
			} else {
				GeboSecret _secret;
				Optional<GeboSecret> foundSecret = repository.findById(code);
				if (foundSecret.isEmpty())
					throw new GeboCryptSecretException("Secret with code=>" + code + " not found");
				_secret = foundSecret.get();
				_secret.setSecretContent(cryptContent(secret)); // Update encrypted content
				_secret.setDescription(description);
				_secret.setContextCode(contextCode);
				_secret.setSecretType(secret.type());
				repository.save(_secret); // Save updated secret
			}
			logSecretEvent(event, SecurityAuditTaxonomy.Action.SECRET_UPDATE, code, SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException | GeboCryptSecretException e) {
			logSecretEvent(event, SecurityAuditTaxonomy.Action.SECRET_UPDATE, code, SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Delete a secret by its unique code.
	 * 
	 * @param code The unique code of the secret to delete.
	 * @throws GeboCryptSecretException if the deletion fails.
	 */
	@Override
	public void deleteSecret(String code) throws GeboCryptSecretException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			checkCodeNotConfigured(code);
			if (isExternalStorageActive()) {
				externalStorage.get().deleteSecret(code);
			} else {
				repository.deleteById(code);
			}
			logSecretEvent(event, SecurityAuditTaxonomy.Action.SECRET_DELETE, code, SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException | GeboCryptSecretException e) {
			logSecretEvent(event, SecurityAuditTaxonomy.Action.SECRET_DELETE, code, SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Retrieve all secrets associated with a specific context code.
	 * 
	 * @param contextCode The context code.
	 * @return A list of secret information.
	 * @throws GeboCryptSecretException if the retrieval fails.
	 */
	/**
	 * Gives every bound {@link IGSecretsAdditionalProvider} a chance to list the
	 * context before the predefined chain does.
	 *
	 * Integrated exactly like
	 * {@link #resolveFromAdditionalProviders(String, Class)}: providers are
	 * cycled in repository order, the first non-null answer is returned as-is,
	 * and a provider that throws is logged and skipped.
	 *
	 * An empty list from a provider is an answer, not a decline - it claims the
	 * context and reports it as holding nothing - so the configured and stored
	 * secrets of that context are then not listed. Declining is returning null.
	 *
	 * @param contextCode the context whose secrets are being listed
	 * @return the first list a provider produced, or {@code null} if none claimed
	 *         the context
	 */
	private List<SecretInfo> listFromAdditionalProviders(String contextCode) {
		if (additionalProviders == null)
			return null;
		for (IGSecretsAdditionalProvider provider : additionalProviders.getImplementations()) {
			try {
				List<SecretInfo> infos = provider.getSecretInfoByContextCode(contextCode);
				if (infos != null) {
					LOGGER.debug("Context {} listed by additional provider {}", contextCode, provider.getProviderId());
					return infos;
				}
			} catch (RuntimeException | GeboCryptSecretException e) {
				LOGGER.error("Additional secrets provider " + provider.getProviderId()
						+ " failed listing context " + contextCode + "; continuing with the remaining providers", e);
			}
		}
		return null;
	}

	@Override
	public List<SecretInfo> getSecretInfoByContextCode(String contextCode) throws GeboCryptSecretException {
		List<SecretInfo> provided = listFromAdditionalProviders(contextCode);
		if (provided != null)
			return provided;
		// The configured secrets of the context come first, and a stored secret whose
		// code one of them shadows is left out: the admin surface must not offer a
		// record that no read of that code can ever reach.
		List<SecretInfo> infos = new ArrayList<SecretInfo>(staticConfigurationDao.findInfoByContextCode(contextCode));
		List<SecretInfo> stored = isExternalStorageActive()
				? externalStorage.get().getSecretInfoByContextCode(contextCode)
				: repository.findByContextCode(contextCode).stream().map(x -> new SecretInfo(x)).toList();
		for (SecretInfo info : stored) {
			if (!staticConfigurationDao.isConfiguredCode(info.getCode()))
				infos.add(info);
		}
		return infos;
	}

	/**
	 * Retrieve secret information by secret ID.
	 * 
	 * @param code The unique code of the secret.
	 * @return Secret information, or null if not found.
	 * @throws GeboCryptSecretException if retrieval fails.
	 */
	@Override
	public SecretInfo getSecretInfoById(String code) throws GeboCryptSecretException {
		SecretInfo configured = staticConfigurationDao.findInfoByCode(code);
		if (configured != null)
			return configured;
		if (isExternalStorageActive())
			return externalStorage.get().getSecretInfoById(code);
		Optional<GeboSecret> content = repository.findById(code);
		return content.isPresent() ? new SecretInfo(content.get()) : null;
	}

	/**
	 * Store a new secret with a specified unique code.
	 * 
	 * @param secret      The secret content to store.
	 * @param description A description of the secret.
	 * @param contextCode The context code associated with the secret.
	 * @param secretId    The unique code for the new secret.
	 * @throws GeboCryptSecretException if storing fails.
	 */
	@Override
	public <SecretType extends AbstractGeboSecretContent> void storeSecret(SecretType secret, String description,
			String contextCode, String secretId) throws GeboCryptSecretException {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		try {
			checkNotReadOnly(secret);
			checkCodeNotConfigured(secretId);
			if (isExternalStorageActive()) {
				externalStorage.get().storeSecret(secret, description, contextCode, secretId);
			} else {
				GeboSecret _secret = new GeboSecret();
				_secret.setSecretContent(cryptContent(secret)); // Store the encrypted content
				_secret.setDescription(description);
				_secret.setContextCode(contextCode);
				_secret.setSecretType(secret.type());
				_secret.setCreationDate(new Date()); // Set creation date
				_secret.setCode(secretId);
				_secret = repository.insert(_secret); // Insert into repository
			}
			logSecretEvent(event, SecurityAuditTaxonomy.Action.SECRET_CREATE, secretId, SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException | GeboCryptSecretException e) {
			logSecretEvent(event, SecurityAuditTaxonomy.Action.SECRET_CREATE, secretId, SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
	}

	/**
	 * Gives every bound {@link IGSecretsAdditionalProvider} a chance to resolve
	 * the id before the predefined chain (configuration-declared secrets, the
	 * external storage service, then the encrypted store) is consulted.
	 *
	 * Providers are cycled in repository order and the first non-null content
	 * wins. A provider that throws is logged and skipped rather than allowed to
	 * abort resolution: one deployment-supplied provider must not be able to
	 * take secret access down for every id, including the ones it does not own.
	 *
	 * The community platform binds no provider, so this is an iteration over an
	 * empty list and the behaviour of the chain below is unchanged.
	 *
	 * @param id   the secret id being resolved
	 * @param type the caller-side content subclass to return
	 * @return the first content a provider produced, or {@code null} if none did
	 */
	private <T extends GeboCustomSecretContent> T resolveFromAdditionalProviders(String id, Class<T> type) {
		if (additionalProviders == null)
			return null;
		for (IGSecretsAdditionalProvider provider : additionalProviders.getImplementations()) {
			try {
				T content = provider.getCustomSecretContentById(id, type);
				if (content != null) {
					LOGGER.debug("Secret {} resolved by additional provider {}", id, provider.getProviderId());
					return content;
				}
			} catch (RuntimeException | GeboCryptSecretException e) {
				LOGGER.error("Additional secrets provider " + provider.getProviderId()
						+ " failed resolving secret " + id + "; continuing with the remaining providers", e);
			}
		}
		return null;
	}

	@Override
	public <T extends GeboCustomSecretContent> T getCustomSecretContentById(String id, Class<T> type)
			throws GeboCryptSecretException {
		T provided = resolveFromAdditionalProviders(id, type);
		if (provided != null)
			return provided;
		AbstractGeboSecretContent configured = staticConfigurationDao.findByCode(id);
		if (configured != null) {
			if (configured.type() != GeboSecretType.CUSTOM_SECRET)
				throw new GeboCryptSecretException("SecretType must be CUSTOM_SECRET");
			// The caller's subclass is a caller-side type the configuration bound as a
			// plain GeboCustomSecretContent; re-reading the content through Jackson is
			// what recovers whichever of `type`'s fields the configuration declared -
			// the same round trip the stored path gets from decrypt + readValue.
			return mapper.convertValue(configured, type);
		}
		if (isExternalStorageActive())
			return externalStorage.get().getCustomSecretContentById(id, type);
		Optional<GeboSecret> content = repository.findById(id);
		GeboSecret secret = content.isPresent() ? content.get() : null;
		if (secret == null)
			throw new GeboCryptSecretException("Unkown secret with code=>" + id);
		switch (secret.getSecretType()) {

		case CUSTOM_SECRET: {
			return uncryptContent(secret, type);
		}

		default:
			throw new GeboCryptSecretException("SecretType must be CUSTOM_SECRET");
		}
	}

	@Override
	public List<String> getAllSecretsId() {
		List<String> ids = new ArrayList<String>(staticConfigurationDao.getAllSecretsId());
		List<String> stored = isExternalStorageActive() ? externalStorage.get().getAllSecretsId()
				: repository.findAll().stream().map(x -> x.getCode()).toList();
		for (String id : stored) {
			if (!staticConfigurationDao.isConfiguredCode(id))
				ids.add(id);
		}
		return ids;
	}

}