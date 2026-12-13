/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.OpenApiDescribedAuthentication;
import ai.gebo.architecture.openapiclients.model.OpenApiDescriptionSource;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.openapiclients.repository.OpenApiServiceConfigRepository;
import ai.gebo.architecture.openapiclients.service.OpenApiDescriptionException;
import ai.gebo.architecture.openapiclients.service.IGWebServiceToolNames;
import ai.gebo.architecture.openapiclients.service.OpenApiServiceManagementService;
import ai.gebo.architecture.openapiclients.service.WebServiceDescriptionAsks;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityService;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OpenApiServiceManagementServiceImpl implements OpenApiServiceManagementService {
	private static final Logger LOGGER = LoggerFactory.getLogger(OpenApiServiceManagementServiceImpl.class);
	/** What the names of tools can have; 16 characters leave the 48 of the longest name. */
	private static final Pattern PREFIX = Pattern.compile("[A-Za-z0-9_-]{1,16}");
	/** An HTTP header name: a token of RFC 9110 (section 5.6.2). It is also what a cookie name can be. */
	private static final Pattern HTTP_TOKEN = Pattern.compile("[!#$%&'*+\\-.^_`|~0-9A-Za-z]+");
	/** The headers that are of the call itself: a key put there would break it. */
	private static final Set<String> HEADERS_OF_THE_CALL = Set.of("host", "connection", "content-length",
			"content-type", "transfer-encoding", "expect", "upgrade", "cookie");

	private final OpenApiServiceConfigRepository repository;
	private final IGSecurityService securityService;
	private final IGeboSecretsAccessService secrets;
	private final OpenApiHttpClient http;
	private final OpenApiAuthenticator authenticator;
	private final OpenApiClientsConfig settings;
	private final ObjectProvider<IGWebServiceToolNames> toolNames;

	// ------------------------------------------------------------- the description

	@Override
	public OperationStatus<OpenApiServiceConfig> readDescription(OpenApiServiceConfig config) {
		final List<GUserMessage> messages = new ArrayList<>();
		checkSource(config, messages);
		if (hasErrors(messages)) {
			return rejected(messages);
		}
		try {
			final OpenApiDescription description = describe(config, messages);
			final boolean first = config.getOperations() == null || config.getOperations().isEmpty();
			take(config, description);
			final int added = first ? 0
					: (int) config.getOperations().stream().filter(x -> Boolean.TRUE.equals(x.getAdded())).count();
			final int removed = (int) config.getOperations().stream().filter(x -> Boolean.TRUE.equals(x.getRemoved()))
					.count();
			final int notUsable = (int) config.getOperations().stream().filter(x -> x.getNotUsableWhy() != null)
					.count();
			messages.add(GUserMessage.successMessage("The OpenAPI description was read",
					description.operations().size() + " operation(s) described by "
							+ (description.title() != null ? description.title() : "the web service")
							+ (added > 0 ? ", " + added + " new" : "") + (removed > 0 ? ", " + removed + " gone" : "")
							+ (notUsable > 0 ? ", " + notUsable + " that cannot be a tool" : "")));
			if (description.operations().isEmpty()) {
				messages.add(GUserMessage.warnMessage("No operations", "The description has no operation to choose"));
			}
			return OperationStatus.of(config, messages);
		} catch (OpenApiDescriptionException unreadable) {
			LOGGER.warn("The OpenAPI description of " + config.getCode() + " cannot be read: " + unreadable.getMessage());
			messages.add(unreadable.getAsks() != null
					// its key has the editor highlight the authentication
					? new GUserMessage(unreadable.getAsks().messageKey(), "The OpenAPI description asks for credentials",
							unreadable.getMessage(), MsgServerity.error)
					: GUserMessage.errorMessage("The OpenAPI description cannot be read", unreadable.getMessage()));
			return rejected(messages);
		}
	}

	/**
	 * Reads the description. The notes, when given, are told that it was read with the
	 * credentials of the registration.
	 */
	private OpenApiDescription describe(OpenApiServiceConfig config, List<GUserMessage> notes)
			throws OpenApiDescriptionException {
		if (config.getDescriptionSource() == OpenApiDescriptionSource.DOCUMENT) {
			String content = config.getDescriptionContent();
			if (isBlank(content) && !isBlank(config.getCode())) {
				// the list gives the registrations without it
				content = repository.findById(config.getCode()).map(OpenApiServiceConfig::getDescriptionContent)
						.orElse(null);
				config.setDescriptionContent(content);
			}
			return OpenApiDescriptionReader.read(content, null);
		}
		final String url = config.getDescriptionUrl().trim();
		final OpenApiHttpClient.Answer answer;
		boolean withCredentials = false;
		try {
			OpenApiHttpClient.Answer open = http.send(described(url), config.getRequestTimeoutSeconds(),
					settings.getMaxDescriptionBytes());
			if (WebServiceDescriptionAsks.refusesCredentials(open.status()) && hasCredentials(config)) {
				// the description is as protected as the service: the credentials chosen for it open it
				LOGGER.debug("The OpenAPI description at {} answers HTTP {}: read again with the {} credentials of the secret {}",
						url, open.status(), config.getAuthenticationType(), config.getSecretCode());
				final OpenApiRequest request = described(url);
				authenticator.authenticate(request, config, false);
				open = http.send(request, config.getRequestTimeoutSeconds(), settings.getMaxDescriptionBytes());
				withCredentials = true;
			}
			answer = open;
		} catch (Exception unreachable) {
			Throwable why = unreachable;
			while (why.getCause() != null && why.getCause() != why) {
				why = why.getCause();
			}
			throw new OpenApiDescriptionException("There is no answer from " + url + ": "
					+ why.getClass().getSimpleName() + (why.getMessage() != null ? ", " + why.getMessage() : ""),
					unreachable);
		}
		if (answer.tooLarge()) {
			throw new OpenApiDescriptionException("It is larger than the " + settings.getMaxDescriptionBytes()
					+ " bytes this installation reads");
		}
		if (WebServiceDescriptionAsks.refusesCredentials(answer.status())) {
			LOGGER.debug("The OpenAPI description at {} answers HTTP {} {}", url, answer.status(),
					withCredentials ? "to the credentials of the secret " + config.getSecretCode() : "and no credentials are chosen");
			throw new OpenApiDescriptionException(withCredentials
					? url + " answers HTTP " + answer.status() + " to the credentials of the chosen secret: check the secret"
							+ " and the way to authenticate, then read the description again"
					: url + " answers HTTP " + answer.status() + ": it asks for credentials. Choose how the web service"
							+ " authenticates and the secret of its credentials, then read the description again: they are"
							+ " sent to read it and registered with the web service",
					WebServiceDescriptionAsks.CREDENTIALS);
		}
		if (answer.status() != 200) {
			throw new OpenApiDescriptionException(url + " answers HTTP " + answer.status()
					+ (answer.headers().getLocation() != null ? " and sends to " + answer.headers().getLocation() : ""));
		}
		if (withCredentials) {
			LOGGER.debug("The OpenAPI description at {} was read with the credentials of the secret {}", url,
					config.getSecretCode());
			if (notes != null) {
				notes.add(GUserMessage.infoMessage("Read with the credentials",
						"The address of the description asked for credentials: the chosen secret opened it, and it is"
								+ " registered with the web service for its calls"));
			}
		}
		return OpenApiDescriptionReader.read(new String(answer.body(), StandardCharsets.UTF_8), URI.create(url));
	}

	private static OpenApiRequest described(String url) {
		final OpenApiRequest request = OpenApiRequest.get(url);
		request.header("Accept", "application/json, application/yaml, text/yaml, */*;q=0.5");
		return request;
	}

	/**
	 * Whether a way to authenticate and its secret are chosen: they are sent to the address of
	 * the description when it refuses to give it without, and are the ones of the calls.
	 */
	private static boolean hasCredentials(OpenApiServiceConfig config) {
		return config.getAuthenticationType() != null && config.getAuthenticationType() != OpenApiAuthenticationType.NONE
				&& !isBlank(config.getSecretCode());
	}

	/** Puts in a registration what its description says, keeping what the administrator set. */
	private static void take(OpenApiServiceConfig config, OpenApiDescription description) {
		config.setDescribedTitle(description.title());
		config.setDescribedVersion(description.version());
		config.setDescribedAddresses(description.addresses());
		config.setDescribedAuthentications(description.authentications());
		if (isBlank(config.getDescription())) {
			config.setDescription(description.title());
		}
		if (isBlank(config.getBaseUrl()) && !description.addresses().isEmpty()) {
			config.setBaseUrl(description.addresses().get(0));
		}
		if (isBlank(config.getExportingPrefix()) && description.title() != null) {
			config.setExportingPrefix(prefixOf(description.title()));
		}
		if (config.getAuthenticationType() == null) {
			propose(config, description.authentications());
		}
		final boolean first = config.getOperations() == null || config.getOperations().isEmpty();
		final Map<String, OpenApiOperation> known = new LinkedHashMap<>();
		if (!first) {
			config.getOperations().forEach(x -> known.put(x.key(), x));
		}
		final Set<String> names = new HashSet<>();
		known.values().stream().map(OpenApiOperation::getName).filter(Objects::nonNull).forEach(names::add);
		final List<OpenApiOperation> all = new ArrayList<>();
		for (OpenApiOperation described : description.operations()) {
			final OpenApiOperation before = known.remove(described.key());
			if (before != null) {
				described.setName(before.getName() != null ? before.getName() : described.getName());
				described.setExported(before.getExported());
				described.setConfirmation(before.getConfirmation());
				described.setOwnDescription(before.getOwnDescription());
				described.setAclAliases(before.getAclAliases());
				described.setAclInherited(before.getAclInherited());
			} else if (!first) {
				described.setName(OpenApiDescriptionReader.unique(described.getName(), names));
				described.setAdded(Boolean.TRUE);
			}
			// proposed by what the method does, until the administrator says otherwise
			described.setConfirmation(described.confirmationOrProposed());
			all.add(described);
		}
		for (OpenApiOperation gone : known.values()) {
			// one that was not chosen leaves with the description
			if (Boolean.TRUE.equals(gone.getExported())) {
				gone.setAdded(null);
				gone.setRemoved(Boolean.TRUE);
				all.add(gone);
			}
		}
		config.setOperations(all);
	}

	/** The way to authenticate the description declares, when the platform has it. */
	private static void propose(OpenApiServiceConfig config, List<OpenApiDescribedAuthentication> declared) {
		if (declared.isEmpty()) {
			config.setAuthenticationType(OpenApiAuthenticationType.NONE);
			return;
		}
		declared.stream().filter(x -> x.getType() != null).findFirst().ifPresent(way -> {
			config.setAuthenticationType(way.getType());
			config.setApiKeyName(way.getApiKeyName());
			config.setApiKeyLocation(way.getApiKeyLocation());
			config.setOauth2TokenUrl(way.getTokenUrl());
			config.setOauth2Scopes(way.getScopes() != null && !way.getScopes().isEmpty()
					? String.join(" ", way.getScopes())
					: null);
		});
	}

	private static String prefixOf(String title) {
		final String plain = title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
		return plain.isEmpty() ? "web_" : plain.substring(0, Math.min(plain.length(), 14)).replaceAll("_+$", "") + "_";
	}

	// ------------------------------------------------------------- the registrations

	@Override
	public OperationStatus<OpenApiServiceConfig> insert(OpenApiServiceConfig config) {
		final List<GUserMessage> messages = check(config);
		if (!isBlank(config.getCode()) && repository.existsById(config.getCode())) {
			messages.add(GUserMessage.errorMessage("The web service is there already",
					"A web service with the code '" + config.getCode() + "' is registered already"));
		}
		if (hasErrors(messages)) {
			return rejected(messages);
		}
		if (isBlank(config.getCode())) {
			config.setCode(UUID.randomUUID().toString());
		}
		final Date now = new Date();
		config.setUserCreated(currentUser());
		config.setUserModified(currentUser());
		config.setDateCreated(now);
		config.setDateModified(now);
		return save(config, messages, true);
	}

	@Override
	public OperationStatus<OpenApiServiceConfig> update(OpenApiServiceConfig config) {
		final Optional<OpenApiServiceConfig> stored = isBlank(config.getCode()) ? Optional.empty()
				: repository.findById(config.getCode());
		if (stored.isEmpty()) {
			return OperationStatus.ofError("The web service is not there",
					"No web service with the code '" + config.getCode() + "' is registered");
		}
		try {
			securityService.checkBeingCreator(stored.get());
		} catch (SecurityException refused) {
			return notAllowed(config.getCode());
		}
		if (config.getDescriptionSource() == OpenApiDescriptionSource.DOCUMENT
				&& isBlank(config.getDescriptionContent())) {
			config.setDescriptionContent(stored.get().getDescriptionContent());
		}
		final List<GUserMessage> messages = check(config);
		if (hasErrors(messages)) {
			return rejected(messages);
		}
		config.setUserCreated(stored.get().getUserCreated());
		config.setDateCreated(stored.get().getDateCreated());
		config.setUserModified(currentUser());
		config.setDateModified(new Date());
		return save(config, messages, false);
	}

	private OperationStatus<OpenApiServiceConfig> save(OpenApiServiceConfig config, List<GUserMessage> messages,
			boolean isNew) {
		try {
			final OpenApiServiceConfig saved = isNew ? repository.insert(config) : repository.save(config);
			final long tools = saved.getOperations() == null ? 0
					: saved.getOperations().stream().filter(OpenApiOperation::offered).count();
			messages.add(GUserMessage.successMessage(isNew ? "Web service registered" : "Web service updated",
					saved.getDescription() + ": " + tools + " of its operations are tools"));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Web service " + saved.getCode() + (isNew ? " registered" : " updated") + " at "
						+ saved.getBaseUrl() + ": " + tools + " tool(s)");
			}
			return OperationStatus.of(saved, messages);
		} catch (RuntimeException failed) {
			LOGGER.error("The web service " + config.getCode() + " cannot be saved", failed);
			messages.add(GUserMessage.errorMessage("The web service cannot be saved", failed));
			return rejected(messages);
		}
	}

	@Override
	public OperationStatus<Boolean> delete(OpenApiServiceConfig config) {
		final Optional<OpenApiServiceConfig> stored = isBlank(config.getCode()) ? Optional.empty()
				: repository.findById(config.getCode());
		if (stored.isEmpty()) {
			return OperationStatus.ofError("The web service is not there",
					"No web service with the code '" + config.getCode() + "' is registered");
		}
		try {
			securityService.checkBeingCreator(stored.get());
		} catch (SecurityException refused) {
			return notAllowed(config.getCode());
		}
		repository.delete(stored.get());
		return OperationStatus.of(Boolean.TRUE, GUserMessage.successMessage("Web service deleted",
				stored.get().getDescription() + " is not registered any more, and its operations are not tools"));
	}

	@Override
	public OperationStatus<OpenApiServiceConfig> findByCode(String code) {
		return repository.findById(code).map(OperationStatus::of).orElseGet(() -> OperationStatus
				.ofError("The web service is not there", "No web service with the code '" + code + "' is registered"));
	}

	@Override
	public Page<OpenApiServiceConfig> list(Pageable pageable) {
		return repository.findPageWithoutDescription(pageable != null ? pageable : Pageable.unpaged());
	}

	// ------------------------------------------------------------- what is checked before saving

	private List<GUserMessage> check(OpenApiServiceConfig config) {
		final List<GUserMessage> messages = new ArrayList<>();
		checkSource(config, messages);
		if (isBlank(config.getDescription())) {
			messages.add(GUserMessage.errorMessage("No name", "Give the web service a description: it is named by it"));
		}
		if (notAnHttpAddress(config.getBaseUrl())) {
			messages.add(GUserMessage.errorMessage("The address of the web service is not right",
					"Give the http or https address its operations are called at, without a query"
							+ (isBlank(config.getBaseUrl()) ? "" : ": " + config.getBaseUrl() + " is not one")));
		}
		checkAuthentication(config, messages);
		checkOperations(config, messages);
		return messages;
	}

	private static void checkSource(OpenApiServiceConfig config, List<GUserMessage> messages) {
		if (config.getDescriptionSource() == null) {
			messages.add(GUserMessage.errorMessage("No OpenAPI description",
					"Say where the OpenAPI description of the web service is: at an address, or in a document"));
		} else if (config.getDescriptionSource() == OpenApiDescriptionSource.ADDRESS
				&& notAnHttpAddress(config.getDescriptionUrl(), true)) {
			messages.add(GUserMessage.errorMessage("The address of the description is not right",
					"Give the http or https address of the OpenAPI description"));
		}
	}

	private static boolean notAnHttpAddress(String url) {
		return notAnHttpAddress(url, false);
	}

	private static boolean notAnHttpAddress(String url, boolean withQuery) {
		if (isBlank(url)) {
			return true;
		}
		try {
			final URI address = URI.create(url.trim());
			return address.getHost() == null || address.getUserInfo() != null || address.getFragment() != null
					|| !withQuery && address.getQuery() != null
					|| !List.of("http", "https").contains(String.valueOf(address.getScheme()).toLowerCase(Locale.ROOT));
		} catch (IllegalArgumentException notAnAddress) {
			return true;
		}
	}

	private void checkAuthentication(OpenApiServiceConfig config, List<GUserMessage> messages) {
		final OpenApiAuthenticationType type = config.getAuthenticationType();
		if (type == null) {
			messages.add(GUserMessage.errorMessage("No authentication",
					"Say how the web service is authenticated: without credentials, when it is open"));
			return;
		}
		if (type == OpenApiAuthenticationType.NONE) {
			config.setSecretCode(null);
			return;
		}
		if (isBlank(config.getSecretCode())) {
			messages.add(GUserMessage.errorMessage("No credentials", "Choose the secret of the web service"));
		} else {
			try {
				final SecretInfo secret = secrets.getSecretInfoById(config.getSecretCode());
				if (secret == null) {
					messages.add(GUserMessage.errorMessage("The credentials are not there",
							"The secret chosen is not there any more: choose another"));
				} else if (!type.secretTypes().contains(secret.getSecretType())) {
					messages.add(GUserMessage.errorMessage("The credentials are of another kind",
							"The secret chosen is of the kind " + secret.getSecretType()
									+ ", that this authentication does not take"));
				}
			} catch (Exception unreadable) {
				LOGGER.error("The secret of a web service cannot be read", unreadable);
				messages.add(GUserMessage.errorMessage("The credentials cannot be read", unreadable.getMessage()));
			}
		}
		if (type == OpenApiAuthenticationType.API_KEY) {
			if (isBlank(config.getApiKeyName()) || config.getApiKeyLocation() == null) {
				messages.add(GUserMessage.errorMessage("Where the key goes is not said",
						"Give the name the web service reads its key at, and whether it is a header, a parameter of the"
								+ " query or a cookie"));
			} else {
				config.setApiKeyName(config.getApiKeyName().trim());
				final boolean wrong = switch (config.getApiKeyLocation()) {
				case HEADER -> !HTTP_TOKEN.matcher(config.getApiKeyName()).matches()
						|| HEADERS_OF_THE_CALL.contains(config.getApiKeyName().toLowerCase(Locale.ROOT));
				case COOKIE -> !HTTP_TOKEN.matcher(config.getApiKeyName()).matches();
				case QUERY -> false;
				};
				if (wrong) {
					messages.add(GUserMessage.errorMessage("The name of the key is not right",
							"'" + config.getApiKeyName() + "' cannot be the name of a "
									+ config.getApiKeyLocation().name().toLowerCase(Locale.ROOT) + " with a key"));
				}
			}
		}
		if (type == OpenApiAuthenticationType.OAUTH2_CLIENT_CREDENTIALS
				&& notAnHttpAddress(config.getOauth2TokenUrl(), true)) {
			messages.add(GUserMessage.errorMessage("Where the access tokens are asked for is not said",
					"Give the http or https address of the token endpoint"));
		}
	}

	private void checkOperations(OpenApiServiceConfig config, List<GUserMessage> messages) {
		final String prefix = config.getExportingPrefix() != null ? config.getExportingPrefix().trim() : "";
		config.setExportingPrefix(prefix);
		if (!PREFIX.matcher(prefix).matches()) {
			messages.add(GUserMessage.errorMessage("The prefix of the tools is not right",
					"Give from 1 to 16 letters, digits, '_' or '-': it begins the name of each tool of the web service"));
		}
		final List<OpenApiOperation> operations = config.getOperations() != null ? config.getOperations() : List.of();
		if (operations.stream().anyMatch(x -> x.offered() && x.getInputSchema() == null)) {
			describeAgain(config, messages);
		}
		for (OpenApiOperation operation : config.getOperations() != null ? config.getOperations()
				: List.<OpenApiOperation>of()) {
			if (Boolean.TRUE.equals(operation.getExported()) && operation.getNotUsableWhy() != null) {
				messages.add(GUserMessage.errorMessage("An operation cannot be a tool",
						operation.key() + ": " + operation.getNotUsableWhy()));
			}
			operation.setConfirmation(operation.confirmationOrProposed());
			if (!Boolean.TRUE.equals(operation.getExported())) {
				// what only a call needs is read again when the operation is chosen
				operation.setInputSchema(null);
				operation.setArguments(null);
			}
			if (!Boolean.FALSE.equals(operation.getAclInherited())) {
				operation.setAclAliases(config.getAclAliases() != null ? new ArrayList<>(config.getAclAliases()) : null);
				operation.setAclInherited(Boolean.TRUE);
			}
		}
		checkNames(config, messages);
	}

	/** Reads the description again for the operations chosen since it was read: the others are kept without details. */
	private void describeAgain(OpenApiServiceConfig config, List<GUserMessage> messages) {
		try {
			final Map<String, OpenApiOperation> described = new LinkedHashMap<>();
			describe(config, null).operations().forEach(x -> described.put(x.key(), x));
			for (OpenApiOperation operation : config.getOperations()) {
				if (!operation.offered() || operation.getInputSchema() != null) {
					continue;
				}
				final OpenApiOperation now = described.get(operation.key());
				if (now == null) {
					messages.add(GUserMessage.errorMessage("An operation is gone", operation.key()
							+ " is not in the OpenAPI description any more: read the description again"));
					continue;
				}
				operation.setInputSchema(now.getInputSchema());
				operation.setArguments(now.getArguments());
				operation.setBodyContentType(now.getBodyContentType());
				operation.setBodyRequired(now.getBodyRequired());
				operation.setAnswerContentTypes(now.getAnswerContentTypes());
				operation.setNotUsableWhy(now.getNotUsableWhy());
			}
		} catch (OpenApiDescriptionException unreadable) {
			LOGGER.warn("The OpenAPI description of " + config.getCode() + " cannot be read again: " + unreadable.getMessage());
			final String detail = "It is read again for the operations just chosen. " + unreadable.getMessage();
			messages.add(unreadable.getAsks() != null
					? new GUserMessage(unreadable.getAsks().messageKey(), "The OpenAPI description asks for credentials",
							detail, MsgServerity.error)
					: GUserMessage.errorMessage("The OpenAPI description cannot be read", detail));
		}
	}

	/** Agents and processes know a tool by its name: two web services cannot give the same one. */
	private void checkNames(OpenApiServiceConfig config, List<GUserMessage> messages) {
		final Set<String> names = new HashSet<>();
		for (OpenApiOperation operation : config.getOperations() != null ? config.getOperations()
				: List.<OpenApiOperation>of()) {
			if (operation.offered() && !names.add(OpenApiToolCallback.exposedName(config, operation))) {
				messages.add(GUserMessage.errorMessage("Two tools with the same name",
						"Two of the operations chosen are called " + operation.getName()));
			}
		}
		// the tools of the other web services, of every kind
		for (IGWebServiceToolNames kind : toolNames) {
			kind.toolNames(config.getCode()).entrySet().stream().filter(x -> names.contains(x.getKey())).findFirst()
					.ifPresent(taken -> messages.add(GUserMessage.errorMessage("The name of a tool is taken",
							"The web service " + taken.getValue() + " has a tool called " + taken.getKey()
									+ " already: give this one another prefix")));
		}
	}

	private String currentUser() {
		final UserInfos user = securityService.getCurrentUser();
		return user != null && user.getUsername() != null ? user.getUsername() : "system";
	}

	private static boolean hasErrors(List<GUserMessage> messages) {
		return messages.stream().anyMatch(x -> x.getSeverity() == MsgServerity.error);
	}

	private static <T> OperationStatus<T> rejected(List<GUserMessage> messages) {
		final OperationStatus<T> status = new OperationStatus<>();
		status.setMessages(messages);
		return status;
	}

	private static <T> OperationStatus<T> notAllowed(String code) {
		return OperationStatus.ofError("Not allowed",
				"Only who registered the web service '" + code + "' can change it");
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
