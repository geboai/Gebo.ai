/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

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

import javax.net.ssl.SSLContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.service.IGWebServiceToolNames;
import ai.gebo.architecture.openapiclients.service.WebServiceDescriptionAsks;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiAuthenticator;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiHttpClient;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiRequest;
import ai.gebo.architecture.soapclients.config.SoapClientsConfig;
import ai.gebo.architecture.soapclients.model.SoapDescribedPort;
import ai.gebo.architecture.soapclients.model.SoapDescriptionSource;
import ai.gebo.architecture.soapclients.model.SoapKeyReference;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapPasswordType;
import ai.gebo.architecture.soapclients.model.SoapServiceConfig;
import ai.gebo.architecture.soapclients.model.SoapSignatureAlgorithm;
import ai.gebo.architecture.soapclients.model.SoapVersion;
import ai.gebo.architecture.soapclients.repository.SoapServiceConfigRepository;
import ai.gebo.architecture.soapclients.service.SoapDescriptionException;
import ai.gebo.architecture.soapclients.service.SoapServiceManagementService;
import ai.gebo.model.OperationStatus;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityService;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class SoapServiceManagementServiceImpl implements SoapServiceManagementService {
	private static final Logger LOGGER = LoggerFactory.getLogger(SoapServiceManagementServiceImpl.class);
	/** What the names of tools can have; 16 characters leave the 48 of the longest name. */
	private static final Pattern PREFIX = Pattern.compile("[A-Za-z0-9_-]{1,16}");
	/** An HTTP header name: a token of RFC 9110 (section 5.6.2). It is also what a cookie name can be. */
	private static final Pattern HTTP_TOKEN = Pattern.compile("[!#$%&'*+\\-.^_`|~0-9A-Za-z]+");
	/** The headers that are of the call itself: a key put there would break it. */
	private static final Set<String> HEADERS_OF_THE_CALL = Set.of("host", "connection", "content-length",
			"content-type", "transfer-encoding", "expect", "upgrade", "cookie", "soapaction");
	private static final Set<GeboSecretType> USERNAME_SECRETS = Set.of(GeboSecretType.USERNAME_PASSWORD,
			GeboSecretType.TOKEN);

	private final SoapServiceConfigRepository repository;
	private final IGSecurityService securityService;
	private final IGeboSecretsAccessService secrets;
	private final OpenApiHttpClient http;
	private final OpenApiAuthenticator authenticator;
	private final SoapCredentials credentials;
	private final SoapClientsConfig settings;
	private final ObjectProvider<IGWebServiceToolNames> toolNames;

	// ------------------------------------------------------------- the WSDL

	@Override
	public OperationStatus<SoapServiceConfig> readDescription(SoapServiceConfig config) {
		final List<GUserMessage> messages = new ArrayList<>();
		checkSource(config, messages);
		if (hasErrors(messages)) {
			return rejected(messages);
		}
		try {
			final SoapDescription description = describe(config, messages);
			final boolean first = config.getOperations() == null || config.getOperations().isEmpty();
			take(config, description, messages);
			final List<SoapOperation> operations = config.getOperations();
			final int added = first ? 0
					: (int) operations.stream().filter(x -> Boolean.TRUE.equals(x.getAdded())).count();
			final int removed = (int) operations.stream().filter(x -> Boolean.TRUE.equals(x.getRemoved())).count();
			final int notUsable = (int) operations.stream().filter(x -> x.getNotUsableWhy() != null).count();
			final int described = (int) operations.stream().filter(x -> !Boolean.TRUE.equals(x.getRemoved()))
					.count();
			messages.add(0, GUserMessage.successMessage("The WSDL was read",
					described + " operation(s) of the port " + config.getPortName() + " of "
							+ (description.title() != null ? description.title() : "the web service")
							+ (added > 0 ? ", " + added + " new" : "") + (removed > 0 ? ", " + removed + " gone" : "")
							+ (notUsable > 0 ? ", " + notUsable + " that cannot be a tool" : "")));
			if (described == 0) {
				messages.add(GUserMessage.warnMessage("No operations", "The port has no operation to choose"));
			}
			return OperationStatus.of(config, messages);
		} catch (SoapDescriptionException unreadable) {
			LOGGER.warn("The WSDL of " + config.getCode() + " cannot be read: " + unreadable.getMessage());
			messages.add(unreadableMessage(unreadable, unreadable.getMessage()));
			return rejected(messages);
		}
	}

	/** Why the WSDL cannot be read; when it asked for credentials, keyed so that the editor highlights them. */
	private static GUserMessage unreadableMessage(SoapDescriptionException unreadable, String detail) {
		if (unreadable.getAsks() == null) {
			return GUserMessage.errorMessage("The WSDL cannot be read", detail);
		}
		return new GUserMessage(unreadable.getAsks().messageKey(),
				unreadable.getAsks() == WebServiceDescriptionAsks.CLIENT_CERTIFICATE
						? "The WSDL asks for a client certificate"
						: "The WSDL asks for credentials",
				detail, MsgServerity.error);
	}

	/**
	 * Reads the WSDL. The notes, when given, are told that it was read with the credentials
	 * of the registration.
	 */
	private SoapDescription describe(SoapServiceConfig config, List<GUserMessage> notes) throws SoapDescriptionException {
		if (config.getDescriptionSource() == SoapDescriptionSource.DOCUMENT) {
			String content = config.getDescriptionContent();
			if (isBlank(content) && !isBlank(config.getCode())) {
				// the list gives the registrations without it
				content = repository.findById(config.getCode()).map(SoapServiceConfig::getDescriptionContent)
						.orElse(null);
				config.setDescriptionContent(content);
			}
			if (isBlank(content)) {
				throw new SoapDescriptionException("The document of the WSDL is empty");
			}
			return WsdlReader.read(content.getBytes(StandardCharsets.UTF_8), null, location -> {
				throw new SoapDescriptionException("It imports " + location
						+ ": a WSDL given as a document imports nothing, give the address of the WSDL instead");
			}, settings.getMaxImportedDocuments(), settings.getMaxArgumentsDepth());
		}
		final URI wsdl = URI.create(config.getDescriptionUrl().trim());
		final byte[] content = fetch(config, wsdl, notes);
		return WsdlReader.read(content, wsdl, location -> {
			// what it imports is read where it is, on the same host only
			if (!sameHost(wsdl, location)) {
				throw new SoapDescriptionException("It imports " + location + ", which is not on the host of the WSDL ("
						+ wsdl.getHost() + "): it is not read");
			}
			return fetch(config, location, null);
		}, settings.getMaxImportedDocuments(), settings.getMaxArgumentsDepth());
	}

	/**
	 * Reads a document of the WSDL. The client certificate, when one is chosen, is offered
	 * to the TLS handshake: a server sees it only when it asks for one. The document is read
	 * without the other credentials; when it is refused (HTTP 401 or 403) it is read again
	 * with them, the ones of the calls: the WSDL is as protected as the service.
	 */
	/** The time the probe of a certificate request takes at most: the one of the request. */
	private int probeTimeoutMillis(SoapServiceConfig config) {
		final Integer seconds = config.getRequestTimeoutSeconds() != null ? config.getRequestTimeoutSeconds()
				: http.defaultTimeoutSeconds();
		return (int) Math.min(Integer.MAX_VALUE, 1000L * Math.max(1, seconds));
	}

	private byte[] fetch(SoapServiceConfig config, URI location, List<GUserMessage> notes)
			throws SoapDescriptionException {
		final boolean withCertificate = !isBlank(config.getClientCertificateSecretCode());
		boolean withCredentials = false;
		final OpenApiHttpClient.Answer answer;
		try {
			final SSLContext tls = withCertificate ? credentials.tls(config.getClientCertificateSecretCode()) : null;
			OpenApiHttpClient.Answer open = http.send(read(location), config.getRequestTimeoutSeconds(),
					settings.getMaxDescriptionBytes(), tls);
			if (WebServiceDescriptionAsks.refusesCredentials(open.status()) && hasCredentials(config)) {
				LOGGER.debug("The WSDL at {} answers HTTP {}: read again with the {} credentials of the secret {}",
						location, open.status(), config.getAuthenticationType(), config.getSecretCode());
				final OpenApiRequest request = read(location);
				authenticator.authenticate(request, config, false);
				open = http.send(request, config.getRequestTimeoutSeconds(), settings.getMaxDescriptionBytes(), tls);
				withCredentials = true;
			}
			answer = open;
		} catch (SoapDescriptionException refused) {
			throw refused;
		} catch (Exception unreachable) {
			// without a certificate, the refusal's alert can race the request (TLS 1.3): a
			// probe handshake tells whether the server asks for one
			if (WebServiceDescriptionAsks.refusesTheCertificate(unreachable) || (!withCertificate
					&& WebServiceDescriptionAsks.asksForACertificate(location, probeTimeoutMillis(config)))) {
				LOGGER.debug("The WSDL at {} refuses the TLS handshake {}", location,
						withCertificate ? "with the certificate of the secret " + config.getClientCertificateSecretCode()
								: "without a client certificate");
				throw new SoapDescriptionException(withCertificate
						? location + " refuses the client certificate of the chosen secret (" + unreachable.getMessage()
								+ "): check the certificate secret, then read the WSDL again"
						: location + " asks for a client certificate (mutual TLS): choose the secret of the certificate,"
								+ " then read the WSDL again: it is offered to read it and registered with the web service",
						WebServiceDescriptionAsks.CLIENT_CERTIFICATE);
			}
			Throwable why = unreachable;
			while (why.getCause() != null && why.getCause() != why) {
				why = why.getCause();
			}
			throw new SoapDescriptionException("There is no answer from " + location + ": "
					+ why.getClass().getSimpleName() + (why.getMessage() != null ? ", " + why.getMessage() : ""),
					unreachable);
		}
		if (answer.tooLarge()) {
			throw new SoapDescriptionException(
					location + " is larger than the " + settings.getMaxDescriptionBytes() + " bytes this installation reads");
		}
		if (WebServiceDescriptionAsks.refusesCredentials(answer.status())) {
			LOGGER.debug("The WSDL at {} answers HTTP {} {}", location, answer.status(),
					withCredentials ? "to the credentials of the secret " + config.getSecretCode() : "and no credentials are chosen");
			throw new SoapDescriptionException(withCredentials
					? location + " answers HTTP " + answer.status() + " to the credentials of the chosen secret: check the"
							+ " secret and the way to authenticate, then read the WSDL again"
					: location + " answers HTTP " + answer.status() + ": it asks for credentials. Choose how the web service"
							+ " authenticates over HTTP and the secret of its credentials, then read the WSDL again: they are"
							+ " sent to read it and registered with the web service",
					WebServiceDescriptionAsks.CREDENTIALS);
		}
		if (answer.status() != 200) {
			throw new SoapDescriptionException(location + " answers HTTP " + answer.status()
					+ (answer.headers().getLocation() != null ? " and sends to " + answer.headers().getLocation() : ""));
		}
		if (withCredentials || withCertificate) {
			LOGGER.debug("The WSDL at {} was read{}{}", location,
					withCredentials ? " with the credentials of the secret " + config.getSecretCode() : "",
					withCertificate ? " offering the client certificate of the secret " + config.getClientCertificateSecretCode() : "");
		}
		if (withCredentials && notes != null) {
			notes.add(GUserMessage.infoMessage("Read with the credentials",
					"The address of the WSDL asked for credentials: the chosen secret opened it, and it is registered"
							+ " with the web service for its calls"));
		}
		return answer.body();
	}

	/**
	 * Whether a way to authenticate over HTTP and its secret are chosen: they are sent to the
	 * address of the WSDL when it refuses to give it without, and are the ones of the calls.
	 */
	private static boolean hasCredentials(SoapServiceConfig config) {
		return config.getAuthenticationType() != null && config.getAuthenticationType() != OpenApiAuthenticationType.NONE
				&& !isBlank(config.getSecretCode());
	}

	private static OpenApiRequest read(URI location) {
		final OpenApiRequest request = OpenApiRequest.get(location.toString());
		request.header("Accept", "text/xml, application/xml, application/wsdl+xml, */*;q=0.5");
		return request;
	}

	private static boolean sameHost(URI one, URI other) {
		return one.getHost() != null && other.getHost() != null && Objects.equals(one.getScheme(), other.getScheme())
				&& one.getHost().equalsIgnoreCase(other.getHost()) && one.getPort() == other.getPort();
	}

	/** Puts in a registration what its WSDL says, keeping what the administrator set. */
	private static void take(SoapServiceConfig config, SoapDescription description, List<GUserMessage> messages)
			throws SoapDescriptionException {
		config.setDescribedTitle(description.title());
		config.setDescribedNamespace(description.namespace());
		config.setDescribedPorts(description.ports());
		if (description.ports().isEmpty()) {
			throw new SoapDescriptionException(
					"It declares no SOAP port over HTTP: there is nothing to call");
		}
		if (isBlank(config.getDescription())) {
			config.setDescription(description.title());
		}
		// the port chosen, else the first of SOAP 1.1, the most widely taken
		SoapDescribedPort port = description.ports().stream()
				.filter(x -> x.getPortName().equals(config.getPortName())
						&& (config.getServiceName() == null || x.getServiceName().equals(config.getServiceName())))
				.findFirst().orElse(null);
		if (port == null) {
			if (config.getPortName() != null) {
				messages.add(GUserMessage.warnMessage("The port is not there any more",
						"The WSDL has no port " + config.getPortName() + " any more: another is chosen"));
			}
			port = description.ports().stream()
					.filter(x -> x.getSoapVersion() == SoapVersion.SOAP_11)
					.findFirst().orElse(description.ports().get(0));
		}
		config.setServiceName(port.getServiceName());
		config.setPortName(port.getPortName());
		config.setSoapVersion(port.getSoapVersion());
		// the address of the port, unless the administrator gave one of their own
		final String endpoint = config.getEndpointUrl() != null ? config.getEndpointUrl().trim() : "";
		if (endpoint.isEmpty() || description.ports().stream().anyMatch(x -> endpoint.equals(x.getAddress()))) {
			config.setEndpointUrl(port.getAddress());
		}
		if (config.getWsAddressing() == null && Boolean.TRUE.equals(port.getAddressing())) {
			config.setWsAddressing(Boolean.TRUE);
		}
		if (isBlank(config.getExportingPrefix()) && description.title() != null) {
			config.setExportingPrefix(prefixOf(description.title()));
		}
		if (config.getAuthenticationType() == null) {
			config.setAuthenticationType(OpenApiAuthenticationType.NONE);
		}
		// what the policy of the binding asks for, proposed
		final String binding = port.getBindingName();
		if (config.getWssUsernameToken() == null && description.usernameToken().contains(binding)) {
			config.setWssUsernameToken(Boolean.TRUE);
			config.setWssPasswordType(SoapPasswordType.TEXT);
			messages.add(GUserMessage.warnMessage("The service asks for a UsernameToken",
					"Its WS-Policy asks for a WS-Security UsernameToken: choose the secret of its user"));
		}
		if (config.getWssSignature() == null && description.x509Token().contains(binding)) {
			config.setWssSignature(Boolean.TRUE);
			messages.add(GUserMessage.warnMessage("The service asks for an X.509 signature",
					"Its WS-Policy asks for messages signed with an X.509 certificate: choose the certificate secret."
							+ " The answers are not decrypted: a policy that also encrypts is not supported"));
		}
		if (isBlank(config.getClientCertificateSecretCode()) && description.clientCertificate().contains(binding)) {
			messages.add(GUserMessage.warnMessage("The service asks for a client certificate",
					"Its WS-Policy asks for a client certificate over https (mutual TLS): choose the certificate secret"));
		}
		takeOperations(config, description.operationsOf(port));
	}

	private static void takeOperations(SoapServiceConfig config, List<SoapOperation> described) {
		final boolean first = config.getOperations() == null || config.getOperations().isEmpty();
		final Map<String, SoapOperation> known = new LinkedHashMap<>();
		if (!first) {
			config.getOperations().forEach(x -> known.put(x.key(), x));
		}
		final Set<String> names = new HashSet<>();
		known.values().stream().map(SoapOperation::getName).filter(Objects::nonNull).forEach(names::add);
		final List<SoapOperation> all = new ArrayList<>();
		for (SoapOperation operation : described) {
			final SoapOperation before = known.remove(operation.key());
			if (before != null) {
				operation.setName(before.getName() != null ? before.getName() : operation.getName());
				operation.setExported(before.getExported());
				operation.setConfirmation(before.getConfirmation());
				operation.setOwnDescription(before.getOwnDescription());
				operation.setAclAliases(before.getAclAliases());
				operation.setAclInherited(before.getAclInherited());
			} else if (!first) {
				operation.setName(WsdlReader.unique(operation.getName(), names));
				operation.setAdded(Boolean.TRUE);
			}
			// proposed by what its name says it does, until the administrator says otherwise
			operation.setConfirmation(operation.confirmationOrProposed());
			all.add(operation);
		}
		for (SoapOperation gone : known.values()) {
			// one that was not chosen leaves with the WSDL
			if (Boolean.TRUE.equals(gone.getExported())) {
				gone.setAdded(null);
				gone.setRemoved(Boolean.TRUE);
				all.add(gone);
			}
		}
		config.setOperations(all);
	}

	private static String prefixOf(String title) {
		final String plain = title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
		return plain.isEmpty() ? "soap_" : plain.substring(0, Math.min(plain.length(), 14)).replaceAll("_+$", "") + "_";
	}

	// ------------------------------------------------------------- the registrations

	@Override
	public OperationStatus<SoapServiceConfig> insert(SoapServiceConfig config) {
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
	public OperationStatus<SoapServiceConfig> update(SoapServiceConfig config) {
		final Optional<SoapServiceConfig> stored = isBlank(config.getCode()) ? Optional.empty()
				: repository.findById(config.getCode());
		if (stored.isEmpty()) {
			return OperationStatus.ofError("The web service is not there",
					"No SOAP web service with the code '" + config.getCode() + "' is registered");
		}
		try {
			securityService.checkBeingCreator(stored.get());
		} catch (SecurityException refused) {
			return notAllowed(config.getCode());
		}
		if (config.getDescriptionSource() == SoapDescriptionSource.DOCUMENT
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

	private OperationStatus<SoapServiceConfig> save(SoapServiceConfig config, List<GUserMessage> messages,
			boolean isNew) {
		try {
			final SoapServiceConfig saved = isNew ? repository.insert(config) : repository.save(config);
			final long tools = saved.getOperations() == null ? 0
					: saved.getOperations().stream().filter(SoapOperation::offered).count();
			messages.add(GUserMessage.successMessage(isNew ? "SOAP web service registered" : "SOAP web service updated",
					saved.getDescription() + ": " + tools + " of its operations are tools"));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("SOAP web service " + saved.getCode() + (isNew ? " registered" : " updated") + " at "
						+ saved.getEndpointUrl() + ": " + tools + " tool(s)");
			}
			return OperationStatus.of(saved, messages);
		} catch (RuntimeException failed) {
			LOGGER.error("The SOAP web service " + config.getCode() + " cannot be saved", failed);
			messages.add(GUserMessage.errorMessage("The web service cannot be saved", failed));
			return rejected(messages);
		}
	}

	@Override
	public OperationStatus<Boolean> delete(SoapServiceConfig config) {
		final Optional<SoapServiceConfig> stored = isBlank(config.getCode()) ? Optional.empty()
				: repository.findById(config.getCode());
		if (stored.isEmpty()) {
			return OperationStatus.ofError("The web service is not there",
					"No SOAP web service with the code '" + config.getCode() + "' is registered");
		}
		try {
			securityService.checkBeingCreator(stored.get());
		} catch (SecurityException refused) {
			return notAllowed(config.getCode());
		}
		repository.delete(stored.get());
		return OperationStatus.of(Boolean.TRUE, GUserMessage.successMessage("SOAP web service deleted",
				stored.get().getDescription() + " is not registered any more, and its operations are not tools"));
	}

	@Override
	public OperationStatus<SoapServiceConfig> findByCode(String code) {
		return repository.findById(code).map(OperationStatus::of).orElseGet(() -> OperationStatus.ofError(
				"The web service is not there", "No SOAP web service with the code '" + code + "' is registered"));
	}

	@Override
	public Page<SoapServiceConfig> list(Pageable pageable) {
		return repository.findPageWithoutDescription(pageable != null ? pageable : Pageable.unpaged());
	}

	// ------------------------------------------------------------- what is checked before saving

	private List<GUserMessage> check(SoapServiceConfig config) {
		final List<GUserMessage> messages = new ArrayList<>();
		checkSource(config, messages);
		if (isBlank(config.getDescription())) {
			messages.add(GUserMessage.errorMessage("No name", "Give the web service a description: it is named by it"));
		}
		if (notAnHttpAddress(config.getEndpointUrl(), true)) {
			messages.add(GUserMessage.errorMessage("The address of the web service is not right",
					"Give the http or https address its operations are called at"
							+ (isBlank(config.getEndpointUrl()) ? "" : ": " + config.getEndpointUrl() + " is not one")));
		}
		if (config.getSoapVersion() == null || isBlank(config.getPortName())) {
			messages.add(GUserMessage.errorMessage("No port", "Read the WSDL and choose the port that is called"));
		}
		checkAuthentication(config, messages);
		checkTransportCertificate(config, messages);
		checkWsSecurity(config, messages);
		checkOperations(config, messages);
		return messages;
	}

	private static void checkSource(SoapServiceConfig config, List<GUserMessage> messages) {
		if (config.getDescriptionSource() == null) {
			messages.add(GUserMessage.errorMessage("No WSDL",
					"Say where the WSDL of the web service is: at an address, or in a document"));
		} else if (config.getDescriptionSource() == SoapDescriptionSource.ADDRESS
				&& notAnHttpAddress(config.getDescriptionUrl(), true)) {
			messages.add(GUserMessage.errorMessage("The address of the WSDL is not right",
					"Give the http or https address of the WSDL, as http://host/service?wsdl"));
		}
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

	/** Checks that a secret is there and of a kind taken; adds the error when it is not. */
	private void checkSecret(String code, Set<GeboSecretType> taken, String what, List<GUserMessage> messages) {
		if (isBlank(code)) {
			messages.add(GUserMessage.errorMessage("No credentials", "Choose the secret of " + what));
			return;
		}
		try {
			final SecretInfo secret = secrets.getSecretInfoById(code);
			if (secret == null) {
				messages.add(GUserMessage.errorMessage("The credentials are not there",
						"The secret chosen for " + what + " is not there any more: choose another"));
			} else if (!taken.contains(secret.getSecretType())) {
				messages.add(GUserMessage.errorMessage("The credentials are of another kind",
						"The secret chosen for " + what + " is of the kind " + secret.getSecretType()
								+ ", that it does not take"));
			}
		} catch (Exception unreadable) {
			LOGGER.error("The secret of a SOAP web service cannot be read", unreadable);
			messages.add(GUserMessage.errorMessage("The credentials cannot be read", unreadable.getMessage()));
		}
	}

	private void checkAuthentication(SoapServiceConfig config, List<GUserMessage> messages) {
		final OpenApiAuthenticationType type = config.getAuthenticationType();
		if (type == null || type == OpenApiAuthenticationType.NONE) {
			config.setAuthenticationType(OpenApiAuthenticationType.NONE);
			config.setSecretCode(null);
			return;
		}
		checkSecret(config.getSecretCode(), type.secretTypes(), "the HTTP authentication", messages);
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

	private void checkTransportCertificate(SoapServiceConfig config, List<GUserMessage> messages) {
		if (isBlank(config.getClientCertificateSecretCode())) {
			config.setClientCertificateSecretCode(null);
			return;
		}
		if (!isBlank(config.getEndpointUrl()) && config.getEndpointUrl().trim().toLowerCase(Locale.ROOT)
				.startsWith("http:")) {
			messages.add(GUserMessage.errorMessage("A client certificate needs https",
					"A client certificate is presented only on https connections: the address is http"));
		}
		checkCertificate(config.getClientCertificateSecretCode(), "the client certificate (mutual TLS)", messages);
	}

	private void checkCertificate(String code, String what, List<GUserMessage> messages) {
		final int before = messages.size();
		checkSecret(code, Set.of(GeboSecretType.X509_CERTIFICATE), what, messages);
		if (messages.size() > before) {
			return;
		}
		try {
			final SoapCredentials.Credential credential = credentials.credential(code);
			final Date until = credential.certificate().getNotAfter();
			if (until.before(new Date())) {
				messages.add(GUserMessage.warnMessage("The certificate has expired",
						"The certificate of " + what + " expired on " + until + ": the service will likely refuse it"));
			}
		} catch (Exception unreadable) {
			messages.add(GUserMessage.errorMessage("The certificate cannot be read",
					"The certificate of " + what + " cannot be read: " + unreadable.getMessage()));
		}
	}

	private void checkWsSecurity(SoapServiceConfig config, List<GUserMessage> messages) {
		if (Boolean.TRUE.equals(config.getWssUsernameToken())) {
			checkSecret(config.getWssUsernameSecretCode(), USERNAME_SECRETS, "the WS-Security UsernameToken",
					messages);
			if (config.getWssPasswordType() == null) {
				config.setWssPasswordType(SoapPasswordType.TEXT);
			}
			if (config.getWssPasswordType() == SoapPasswordType.TEXT && !isBlank(config.getEndpointUrl())
					&& config.getEndpointUrl().trim().toLowerCase(Locale.ROOT).startsWith("http:")) {
				messages.add(GUserMessage.warnMessage("The password is sent as it is over http",
						"The UsernameToken sends the password as text on a connection that is not encrypted: use https,"
								+ " or the password digest when the service takes it"));
			}
		} else {
			config.setWssUsernameToken(null);
			config.setWssUsernameSecretCode(null);
			config.setWssPasswordType(null);
		}
		if (Boolean.TRUE.equals(config.getWssSignature())) {
			checkCertificate(config.getWssSignatureSecretCode(), "the WS-Security signature", messages);
			if (config.getWssKeyReference() == null) {
				config.setWssKeyReference(SoapKeyReference.BINARY_SECURITY_TOKEN);
			}
			if (config.getWssSignatureAlgorithm() == null) {
				config.setWssSignatureAlgorithm(SoapSignatureAlgorithm.RSA_SHA256);
			}
		} else {
			config.setWssSignature(null);
			config.setWssSignatureSecretCode(null);
			config.setWssSignatureAlgorithm(null);
			config.setWssKeyReference(null);
		}
	}

	private void checkOperations(SoapServiceConfig config, List<GUserMessage> messages) {
		final String prefix = config.getExportingPrefix() != null ? config.getExportingPrefix().trim() : "";
		config.setExportingPrefix(prefix);
		if (!PREFIX.matcher(prefix).matches()) {
			messages.add(GUserMessage.errorMessage("The prefix of the tools is not right",
					"Give from 1 to 16 letters, digits, '_' or '-': it begins the name of each tool of the web service"));
		}
		final List<SoapOperation> operations = config.getOperations() != null ? config.getOperations() : List.of();
		if (operations.stream().anyMatch(x -> x.offered() && (x.getInputSchema() == null || x.getInputParts() == null))) {
			describeAgain(config, messages);
		}
		for (SoapOperation operation : operations) {
			if (Boolean.TRUE.equals(operation.getExported()) && operation.getNotUsableWhy() != null) {
				messages.add(GUserMessage.errorMessage("An operation cannot be a tool",
						operation.getOperationName() + ": " + operation.getNotUsableWhy()));
			}
			operation.setConfirmation(operation.confirmationOrProposed());
			if (!Boolean.TRUE.equals(operation.getExported())) {
				// what only a call needs is read again when the operation is chosen
				operation.setInputSchema(null);
				operation.setInputParts(null);
			}
			if (!Boolean.FALSE.equals(operation.getAclInherited())) {
				operation.setAclAliases(config.getAclAliases() != null ? new ArrayList<>(config.getAclAliases()) : null);
				operation.setAclInherited(Boolean.TRUE);
			}
		}
		checkNames(config, messages);
	}

	/** Reads the WSDL again for the operations chosen since it was read: the others are kept without details. */
	private void describeAgain(SoapServiceConfig config, List<GUserMessage> messages) {
		try {
			final SoapDescription description = describe(config, null);
			final SoapDescribedPort port = description.ports().stream()
					.filter(x -> x.getPortName().equals(config.getPortName())).findFirst().orElse(null);
			if (port == null) {
				messages.add(GUserMessage.errorMessage("The port is gone",
						"The WSDL has no port " + config.getPortName() + " any more: read the WSDL again"));
				return;
			}
			final Map<String, SoapOperation> described = new LinkedHashMap<>();
			description.operationsOf(port).forEach(x -> described.put(x.key(), x));
			for (SoapOperation operation : config.getOperations()) {
				if (!operation.offered() || operation.getInputSchema() != null && operation.getInputParts() != null) {
					continue;
				}
				final SoapOperation now = described.get(operation.key());
				if (now == null) {
					messages.add(GUserMessage.errorMessage("An operation is gone", operation.getOperationName()
							+ " is not in the WSDL any more: read the WSDL again"));
					continue;
				}
				operation.setInputSchema(now.getInputSchema());
				operation.setInputParts(now.getInputParts());
				operation.setSoapAction(now.getSoapAction());
				operation.setAddressingAction(now.getAddressingAction());
				operation.setStyle(now.getStyle());
				operation.setRpcNamespace(now.getRpcNamespace());
				operation.setNotUsableWhy(now.getNotUsableWhy());
			}
		} catch (SoapDescriptionException unreadable) {
			LOGGER.warn("The WSDL of " + config.getCode() + " cannot be read again: " + unreadable.getMessage());
			messages.add(unreadableMessage(unreadable,
					"It is read again for the operations just chosen. " + unreadable.getMessage()));
		}
	}

	/** Agents and processes know a tool by its name: two web services cannot give the same one. */
	private void checkNames(SoapServiceConfig config, List<GUserMessage> messages) {
		final Set<String> names = new HashSet<>();
		for (SoapOperation operation : config.getOperations() != null ? config.getOperations()
				: List.<SoapOperation>of()) {
			if (operation.offered() && !names.add(SoapToolCallback.exposedName(config, operation))) {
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
				"Only who registered the SOAP web service '" + code + "' can change it");
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
