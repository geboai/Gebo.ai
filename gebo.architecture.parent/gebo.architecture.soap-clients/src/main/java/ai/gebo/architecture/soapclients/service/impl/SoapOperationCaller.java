/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import javax.net.ssl.SSLContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import ai.gebo.architecture.ai.files.GToolReturnedFiles;
import ai.gebo.architecture.ai.files.IGConversationGeneratedFilesStore;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiAuthenticator;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiHttpClient;
import ai.gebo.architecture.openapiclients.service.impl.OpenApiRequest;
import ai.gebo.architecture.soapclients.config.SoapClientsConfig;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapPasswordType;
import ai.gebo.architecture.soapclients.model.SoapServiceConfig;
import ai.gebo.architecture.soapclients.model.SoapVersion;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.ExternalToolCallAudit;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import lombok.AllArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Calls an operation of a SOAP web service with the arguments of its tool: it writes
 * the envelope, secures it, sends it with the HTTP client of the web services, and
 * gives what the service answered, a fault being an error.
 */
@Component
@AllArgsConstructor
class SoapOperationCaller {
	private static final Logger LOGGER = LoggerFactory.getLogger(SoapOperationCaller.class);
	/** What begins the result of a call that failed, as for the other tools of external services. */
	static final String ERROR = IGExternalToolCallback.FAILURE;
	private static final JsonMapper JSON = JsonMapper.builder().build();
	private static final int MAX_ERROR = 4000;
	private static final int DEFAULT_TIMESTAMP_TTL = 300;

	private final SoapClientsConfig settings;
	private final OpenApiHttpClient http;
	private final OpenApiAuthenticator authenticator;
	private final SoapCredentials credentials;
	private final IGeboSecretsAccessService secrets;
	private final ObjectProvider<IGConversationGeneratedFilesStore> generated;
	private final ExternalToolCallAudit audit;

	/**
	 * Calls the operation with the arguments of its tool, a JSON object, and writes
	 * the call in the security log.
	 */
	String call(SoapServiceConfig service, SoapOperation operation, String tool, String input, ToolContext context) {
		final ExternalToolCallAudit.Trace trace = new ExternalToolCallAudit.Trace();
		final String result = call(service, operation, tool, input, context, trace);
		audit.called(audited(service, operation, tool, context), trace, result.startsWith(ERROR));
		return result;
	}

	/**
	 * Writes in the security log that the operation was not called: it needs a
	 * person's consent, and a person refused it or nobody could be asked.
	 */
	void refused(SoapServiceConfig service, SoapOperation operation, String tool, ToolContext context,
			String reason) {
		audit.refused(audited(service, operation, tool, context), reason);
	}

	private static ExternalToolCallAudit.Call audited(SoapServiceConfig service, SoapOperation operation, String tool,
			ToolContext context) {
		return new ExternalToolCallAudit.Call(SecurityAuditTaxonomy.Action.SOAP_TOOL_CALL,
				SecurityAuditTaxonomy.ResourceType.SOAP_SERVICE, service.getCode(), tool, operation.getOperationName(),
				service.getEndpointUrl(), ToolCallbackDeclarationUtil.chatSessionCode(context),
				ToolCallbackDeclarationUtil.requestId(context));
	}

	private String call(SoapServiceConfig service, SoapOperation operation, String tool, String input,
			ToolContext context, ExternalToolCallAudit.Trace trace) {
		try {
			final JsonNode given = input == null || input.isBlank() ? JsonNodeFactory.instance.objectNode()
					: JSON.readTree(input);
			if (!given.isObject()) {
				trace.failed("the arguments are not a JSON object");
				return ERROR + "the arguments of a tool are a JSON object";
			}
			OpenApiHttpClient.Answer answer = send(service, operation, given, false);
			trace.answered(answer.status());
			if (answer.status() == 401 && OpenApiAuthenticator.usesAccessTokens(service)) {
				// the access token ended before its time here: the call was refused, not made
				trace.tokenRenewed();
				answer = send(service, operation, given, true);
				trace.answered(answer.status());
			}
			return render(answer, tool, context);
		} catch (IllegalArgumentException wrong) {
			LOGGER.info("The SOAP web service tool " + tool + " was called wrong: " + wrong.getMessage());
			trace.failed("called wrong: " + wrong.getMessage());
			return ERROR + wrong.getMessage();
		} catch (Exception failed) {
			LOGGER.error("Error calling the SOAP web service tool " + tool + " of " + service.getCode(), failed);
			trace.failed("not made: " + why(failed));
			return ERROR + "the web service could not be called: " + why(failed);
		}
	}

	/** Writes the request of a call: written again for each try, its nonce and its timestamp new. */
	OpenApiRequest request(SoapServiceConfig service, SoapOperation operation, JsonNode given) throws Exception {
		final SoapVersion version = service.getSoapVersion() != null ? service.getSoapVersion() : SoapVersion.SOAP_11;
		final SoapEnvelopeWriter.Envelope envelope = SoapEnvelopeWriter.write(version, operation, given,
				service.getEndpointUrl(), Boolean.TRUE.equals(service.getWsAddressing()));
		if (service.hasWsSecurity()) {
			SoapWsSecurity.secure(envelope, wsSecurity(service));
		}
		final byte[] body = SoapXml.write(envelope.document());
		final String action = operation.getSoapAction() != null ? operation.getSoapAction() : "";
		final OpenApiRequest request;
		if (version == SoapVersion.SOAP_12) {
			request = OpenApiRequest.post(service.getEndpointUrl(), "application/soap+xml; charset=utf-8"
					+ (action.isEmpty() ? "" : "; action=\"" + action.replace("\"", "") + "\""), body);
			request.header("Accept", "application/soap+xml, multipart/related, text/xml;q=0.8, */*;q=0.5");
		} else {
			request = OpenApiRequest.post(service.getEndpointUrl(), "text/xml; charset=utf-8", body);
			request.header("SOAPAction", "\"" + action.replace("\"", "") + "\"");
			request.header("Accept", "text/xml, multipart/related, */*;q=0.5");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("The envelope of " + operation.getOperationName() + ": "
					+ new String(body, StandardCharsets.UTF_8));
		}
		return request;
	}

	private OpenApiHttpClient.Answer send(SoapServiceConfig service, SoapOperation operation, JsonNode given,
			boolean again) throws Exception {
		final OpenApiRequest request = request(service, operation, given);
		authenticator.authenticate(request, service, again);
		final SSLContext tls = service.getClientCertificateSecretCode() != null
				&& !service.getClientCertificateSecretCode().isBlank()
						? credentials.tls(service.getClientCertificateSecretCode())
						: null;
		return http.send(request, service.getRequestTimeoutSeconds(), settings.getMaxAnswerBytes(), tls);
	}

	/** The WS-Security of a service, its secrets read. */
	private SoapWsSecurity.Settings wsSecurity(SoapServiceConfig service) throws Exception {
		String username = null;
		String password = null;
		if (Boolean.TRUE.equals(service.getWssUsernameToken())) {
			final AbstractGeboSecretContent secret = service.getWssUsernameSecretCode() != null
					? secrets.getSecretContentById(service.getWssUsernameSecretCode())
					: null;
			if (secret instanceof GeboUsernamePasswordContent user) {
				username = user.getUsername();
				password = user.getPassword();
			} else if (secret instanceof GeboTokenContent token) {
				username = token.getUser();
				password = token.getToken();
			} else {
				throw new IllegalStateException(secret == null ? "the secret of the UsernameToken is not there any more"
						: "the secret of the UsernameToken is of the kind " + secret.type()
								+ ", not a user name and a password");
			}
		}
		final SoapCredentials.Credential signer = Boolean.TRUE.equals(service.getWssSignature())
				? credentials.credential(service.getWssSignatureSecretCode())
				: null;
		final boolean timestamp = service.getWssTimestamp() != null ? service.getWssTimestamp()
				: username != null || signer != null;
		return new SoapWsSecurity.Settings(
				timestamp ? (service.getWssTimestampTtlSeconds() != null ? service.getWssTimestampTtlSeconds()
						: DEFAULT_TIMESTAMP_TTL) : null,
				username, password,
				service.getWssPasswordType() != null ? service.getWssPasswordType() : SoapPasswordType.TEXT, signer,
				service.getWssSignatureAlgorithm(), service.getWssKeyReference());
	}

	// ------------------------------------------------------------- the answer

	String render(OpenApiHttpClient.Answer answer, String tool, ToolContext context) {
		final String status = "HTTP " + answer.status() + reason(answer.status());
		if (answer.tooLarge()) {
			return ERROR + "the answer of the web service is larger than the " + settings.getMaxAnswerBytes()
					+ " bytes this installation reads (" + status + ")";
		}
		if (answer.isRedirection()) {
			return ERROR + "the web service sends to another address (" + status + ", "
					+ answer.headers().getLocation() + "): an administrator has to correct its registration";
		}
		final MediaType type = typeOf(answer);
		byte[] content = answer.body();
		if (type != null && "multipart".equalsIgnoreCase(type.getType())) {
			// MTOM: the envelope is the first part, its attachments are not read
			content = rootPart(content, type.getParameter("boundary"));
		}
		if (content.length == 0) {
			return answer.isError() ? ERROR + "the web service answered " + status
					: "Done (" + status + "): the web service answered nothing else";
		}
		final Document document;
		try {
			document = SoapXml.parse(content);
		} catch (Exception notXml) {
			final String text = new String(content, charsetOf(type)).strip();
			LOGGER.debug("The answer of " + tool + " is not XML: " + notXml.getMessage());
			return answer.isError() ? ERROR + "the web service answered " + status + ": " + cut(text, MAX_ERROR)
					: cut(text, settings.getMaxAnswerCharacters());
		}
		final Element root = document.getDocumentElement();
		final Element body = "Envelope".equals(root.getLocalName()) ? SoapXml.children(root).stream()
				.filter(x -> "Body".equals(x.getLocalName())).findFirst().orElse(null) : null;
		if (body == null) {
			final String text = SoapXml.readable(List.of(root));
			return answer.isError() ? ERROR + "the web service answered " + status + ": " + cut(text, MAX_ERROR)
					: keepIfLong(text, content, tool, context);
		}
		final List<Element> children = SoapXml.children(body);
		final Element fault = children.stream().filter(x -> "Fault".equals(x.getLocalName())
				&& (SoapXml.SOAP_11_ENVELOPE.equals(x.getNamespaceURI())
						|| SoapXml.SOAP_12_ENVELOPE.equals(x.getNamespaceURI())))
				.findFirst().orElse(null);
		if (fault != null) {
			return ERROR + "the web service answered with a SOAP fault (" + status + "): "
					+ cut(faultOf(fault), MAX_ERROR);
		}
		if (answer.isError()) {
			return ERROR + "the web service answered " + status
					+ (children.isEmpty() ? "" : ": " + cut(SoapXml.readable(children), MAX_ERROR));
		}
		if (children.isEmpty()) {
			return "Done (" + status + "): the web service answered nothing else";
		}
		return keepIfLong(SoapXml.readable(children), content, tool, context);
	}

	/** The code, the reason and the detail of a fault, of SOAP 1.1 or 1.2. */
	private static String faultOf(Element fault) {
		final StringBuilder said = new StringBuilder();
		for (Element part : SoapXml.children(fault)) {
			final String name = part.getLocalName();
			if ("faultcode".equals(name) || "Code".equals(name)) {
				final Element value = SoapXml.children(part).stream().filter(x -> "Value".equals(x.getLocalName()))
						.findFirst().orElse(null);
				said.append("code ").append((value != null ? value : part).getTextContent().strip()).append("; ");
			} else if ("faultstring".equals(name) || "Reason".equals(name)) {
				said.append(part.getTextContent().replaceAll("\\s+", " ").strip()).append("; ");
			} else if ("detail".equals(name) || "Detail".equals(name)) {
				final List<Element> detail = SoapXml.children(part);
				if (!detail.isEmpty()) {
					said.append("detail:\n").append(SoapXml.readable(detail)).append('\n');
				} else if (!part.getTextContent().isBlank()) {
					said.append("detail: ").append(part.getTextContent().strip());
				}
			}
		}
		return said.toString().replaceAll("[;\\s]+$", "");
	}

	/** The text, cut when it is longer than the installation gives, the whole answer kept as a file. */
	private String keepIfLong(String text, byte[] content, String tool, ToolContext context) {
		final int most = settings.getMaxAnswerCharacters();
		if (text.length() <= most) {
			return text;
		}
		final String kept = ToolCallbackDeclarationUtil.chatSessionCode(context) != null
				&& generated.getIfAvailable() != null
						? " " + GToolReturnedFiles.keep("file", tool + ".xml", "application/xml", content, tool,
								context, generated)
						: "";
		return text.substring(0, most) + "\n[the answer is cut here: " + most + " of " + text.length()
				+ " characters]" + kept;
	}

	/** The first part of a multipart answer, without its headers. */
	static byte[] rootPart(byte[] content, String boundary) {
		if (boundary == null || boundary.isBlank()) {
			return content;
		}
		final byte[] delimiter = ("--" + boundary.replace("\"", "")).getBytes(StandardCharsets.ISO_8859_1);
		final int start = indexOf(content, delimiter, 0);
		if (start < 0) {
			return content;
		}
		final byte[] blank = "\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1);
		final int headersEnd = indexOf(content, blank, start);
		if (headersEnd < 0) {
			return content;
		}
		final int from = headersEnd + blank.length;
		final int end = indexOf(content, ("\r\n--" + boundary.replace("\"", "")).getBytes(StandardCharsets.ISO_8859_1),
				from);
		return Arrays.copyOfRange(content, from, end < 0 ? content.length : end);
	}

	private static int indexOf(byte[] content, byte[] searched, int from) {
		outer: for (int i = Math.max(0, from); i <= content.length - searched.length; i++) {
			for (int j = 0; j < searched.length; j++) {
				if (content[i + j] != searched[j]) {
					continue outer;
				}
			}
			return i;
		}
		return -1;
	}

	private static String cut(String text, int most) {
		return text.length() > most ? text.substring(0, most) + "…" : text;
	}

	private static String reason(int status) {
		final HttpStatus known = HttpStatus.resolve(status);
		return known != null ? " " + known.getReasonPhrase() : "";
	}

	private static MediaType typeOf(OpenApiHttpClient.Answer answer) {
		try {
			return answer.headers().getContentType();
		} catch (RuntimeException unreadable) {
			return null;
		}
	}

	private static Charset charsetOf(MediaType type) {
		try {
			return type != null && type.getCharset() != null ? type.getCharset() : StandardCharsets.UTF_8;
		} catch (RuntimeException unknown) {
			return StandardCharsets.UTF_8;
		}
	}

	/** The innermost reason: the outer ones say only that the call failed. */
	private static String why(Throwable failed) {
		Throwable at = failed;
		while (at.getCause() != null && at.getCause() != at) {
			at = at.getCause();
		}
		return at.getMessage() != null ? at.getClass().getSimpleName() + ", " + at.getMessage()
				: at.getClass().getSimpleName();
	}
}
