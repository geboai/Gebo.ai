/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.ai.files.IGConversationGeneratedFilesStore;
import ai.gebo.architecture.openapiclients.config.OpenApiClientsConfig;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.security.services.ExternalToolCallAudit;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import lombok.AllArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Calls an operation of a registered web service and gives its answer as the result
 * of a tool. What goes wrong is a result too, starting with {@value #ERROR}: the
 * model that called the tool reads it and can correct the call.
 */
@Component
@AllArgsConstructor
class OpenApiOperationCaller {
	private static final Logger LOGGER = LoggerFactory.getLogger(OpenApiOperationCaller.class);
	/** What begins the result of a call that failed, as for the tools of an MCP server. */
	static final String ERROR = IGExternalToolCallback.FAILURE;
	private static final JsonMapper JSON = JsonMapper.builder().build();
	private static final int MAX_ERROR = 4000;

	private final OpenApiClientsConfig settings;
	private final OpenApiHttpClient http;
	private final OpenApiAuthenticator authenticator;
	private final OpenApiToolFiles files;
	private final ExternalToolCallAudit audit;

	/**
	 * Calls the operation with the arguments of its tool, a JSON object, and writes
	 * the call in the security log.
	 */
	String call(OpenApiServiceConfig service, OpenApiOperation operation, String tool, String input,
			ToolContext context) {
		final ExternalToolCallAudit.Trace trace = new ExternalToolCallAudit.Trace();
		final String result = call(service, operation, tool, input, context, trace);
		audit.called(audited(service, operation, tool, context), trace, result.startsWith(ERROR));
		return result;
	}

	/**
	 * Writes in the security log that the operation was not called: it needs a
	 * person's consent, and a person refused it or nobody could be asked.
	 */
	void refused(OpenApiServiceConfig service, OpenApiOperation operation, String tool, ToolContext context,
			String reason) {
		audit.refused(audited(service, operation, tool, context), reason);
	}

	private static ExternalToolCallAudit.Call audited(OpenApiServiceConfig service, OpenApiOperation operation,
			String tool, ToolContext context) {
		return new ExternalToolCallAudit.Call(SecurityAuditTaxonomy.Action.OPENAPI_TOOL_CALL,
				SecurityAuditTaxonomy.ResourceType.OPENAPI_SERVICE, service.getCode(), tool, operation.key(),
				addressOf(service, operation), ToolCallbackDeclarationUtil.chatSessionCode(context),
				ToolCallbackDeclarationUtil.requestId(context));
	}

	/** Where the operation is, its path as described (the arguments are not in it). */
	private static String addressOf(OpenApiServiceConfig service, OpenApiOperation operation) {
		return service.getBaseUrl() != null && operation.getPath() != null
				? OpenApiRequest.addressOf(service.getBaseUrl(), operation.getPath())
				: null;
	}

	private String call(OpenApiServiceConfig service, OpenApiOperation operation, String tool, String input,
			ToolContext context, ExternalToolCallAudit.Trace trace) {
		try {
			final JsonNode given = input == null || input.isBlank() ? JsonNodeFactory.instance.objectNode()
					: JSON.readTree(input);
			if (!given.isObject()) {
				trace.failed("the arguments are not a JSON object");
				return ERROR + "the arguments of a tool are a JSON object";
			}
			OpenApiHttpClient.Answer answer = send(service, operation, given, context, false);
			trace.answered(answer.status());
			if (answer.status() == 401 && OpenApiAuthenticator.usesAccessTokens(service)) {
				// the access token ended before its time here: the call was refused, not made
				trace.tokenRenewed();
				answer = send(service, operation, given, context, true);
				trace.answered(answer.status());
			}
			return render(answer, tool, context);
		} catch (IllegalArgumentException wrong) {
			LOGGER.info("The web service tool " + tool + " was called wrong: " + wrong.getMessage());
			trace.failed("called wrong: " + wrong.getMessage());
			return ERROR + wrong.getMessage();
		} catch (Exception failed) {
			LOGGER.error("Error calling the web service tool " + tool + " of " + service.getCode(), failed);
			trace.failed("not made: " + why(failed));
			return ERROR + "the web service could not be called: " + why(failed);
		}
	}

	private OpenApiHttpClient.Answer send(OpenApiServiceConfig service, OpenApiOperation operation, JsonNode given,
			ToolContext context, boolean again) throws Exception {
		final OpenApiRequest request = OpenApiRequest.of(service.getBaseUrl(), operation, given,
				where -> files.read(where, context));
		request.header("Accept", accepted(operation.getAnswerContentTypes()));
		authenticator.authenticate(request, service, again);
		return http.send(request, service.getRequestTimeoutSeconds(), settings.getMaxAnswerBytes());
	}

	/** What is asked for: what the operation answers with, JSON before the rest, and anything else it gives. */
	private static String accepted(List<String> described) {
		if (described == null || described.isEmpty()) {
			return "application/json, */*;q=0.8";
		}
		final String json = described.stream().filter(OpenApiDescriptionReader::isJson).findFirst().orElse(null);
		final String first = json != null ? json : described.get(0);
		return first.contains("*/*") ? "application/json, */*;q=0.8" : first + ", */*;q=0.8";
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

	// ------------------------------------------------------------- the answer

	String render(OpenApiHttpClient.Answer answer, String tool, ToolContext context) throws IOException {
		final String status = "HTTP " + answer.status() + reason(answer.status());
		if (answer.tooLarge()) {
			return ERROR + "the answer of the web service is larger than the " + settings.getMaxAnswerBytes()
					+ " bytes this installation reads (" + status + ")";
		}
		final MediaType type = typeOf(answer);
		final boolean text = type == null || OpenApiDescriptionReader.isText(type.toString());
		if (answer.isRedirection()) {
			return ERROR + "the web service sends to another address (" + status + ", "
					+ answer.headers().getLocation() + "): an administrator has to correct its registration";
		}
		if (answer.isError()) {
			final String said = text ? textOf(answer, type).strip() : "";
			return ERROR + "the web service answered " + status
					+ (said.isEmpty() ? "" : ": " + (said.length() > MAX_ERROR ? said.substring(0, MAX_ERROR) + "…" : said));
		}
		if (answer.body().length == 0) {
			final java.net.URI location = answer.headers().getLocation();
			return "Done (" + status + (location != null ? ", " + location : "") + "): the web service answered nothing else";
		}
		if (!text) {
			return files.keep(nameOf(answer, type, tool), type.toString(), answer.body(), tool, context);
		}
		final String whole = textOf(answer, type);
		final int most = settings.getMaxAnswerCharacters();
		if (whole.length() <= most) {
			return whole;
		}
		final String kept = files.canKeep(context)
				? " " + files.keep(nameOf(answer, type, tool), type != null ? type.toString() : "text/plain",
						answer.body(), tool, context)
				: "";
		return whole.substring(0, most) + "\n[the answer is cut here: " + most + " of " + whole.length() + " characters]"
				+ kept;
	}

	private static String reason(int status) {
		final HttpStatus known = HttpStatus.resolve(status);
		return known != null ? " " + known.getReasonPhrase() : "";
	}

	private static MediaType typeOf(OpenApiHttpClient.Answer answer) {
		try {
			return answer.headers().getContentType();
		} catch (RuntimeException unreadable) {
			return MediaType.APPLICATION_OCTET_STREAM;
		}
	}

	private static String textOf(OpenApiHttpClient.Answer answer, MediaType type) {
		Charset charset = null;
		try {
			charset = type != null ? type.getCharset() : null;
		} catch (RuntimeException unknown) {
			LOGGER.debug("The web service answers in a character set that is not known: " + type);
		}
		return new String(answer.body(), charset != null ? charset : StandardCharsets.UTF_8);
	}

	/** The name the service gives to a file, else one made from the tool and the kind of file. */
	private static String nameOf(OpenApiHttpClient.Answer answer, MediaType type, String tool) {
		try {
			final ContentDisposition disposition = answer.headers().getContentDisposition();
			if (disposition.getFilename() != null && !disposition.getFilename().isBlank()) {
				final String name = disposition.getFilename().replace('\\', '/');
				return name.substring(name.lastIndexOf('/') + 1);
			}
		} catch (RuntimeException unreadable) {
			LOGGER.debug("The name of the file a web service answered with cannot be read");
		}
		return tool + IGConversationGeneratedFilesStore.extensionOf(type != null ? type.toString() : "text/plain");
	}
}
