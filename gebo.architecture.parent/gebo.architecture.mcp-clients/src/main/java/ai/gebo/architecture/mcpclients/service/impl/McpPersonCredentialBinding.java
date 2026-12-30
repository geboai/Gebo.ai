/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.mcpclients.service.impl;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import ai.gebo.security.services.IGIdentityAssertionCredentialService;
import ai.gebo.security.services.IGIdentityAssertionCredentialService.Credential;
import ai.gebo.security.services.IGIdentityAssertionCredentialService.Target;
import ai.gebo.security.services.IdentityAssertionGrantException;
import io.modelcontextprotocol.client.transport.HttpRequestSnapshot;
import io.modelcontextprotocol.common.McpTransportContext;

/**
 * What ties one connection to an MCP server to the credential of the person who
 * uses it. The access token is not captured when the connection opens: it is
 * resolved for each operation, on the thread that asks the operation, where the
 * person's request is ({@link #context()}), and travels with the operation to the
 * requests the transport makes for it ({@link #customize}). A token the server
 * refuses is dropped and the request made once more with a new one
 * ({@link #refused}).
 * <p>
 * A binding made for the application ties the connection to the credential of
 * the application Gebo.ai itself instead, whoever is on the thread: the
 * connection of the content handler that reads the server into a knowledge
 * base. A connection is of a person or of the application from its opening to
 * its end.
 */
final class McpPersonCredentialBinding {
	private static final Logger LOGGER = LoggerFactory.getLogger(McpPersonCredentialBinding.class);
	private static final String KEY = "ai.gebo.mcp.person-credential";

	/** The credential of one operation: whose it is, and the token to present now. */
	private static final class Operation {
		private final Authentication authentication;
		private volatile Credential credential;

		private Operation(Authentication authentication, Credential credential) {
			this.authentication = authentication;
			this.credential = credential;
		}
	}

	private final IGIdentityAssertionCredentialService credentials;
	private final Target target;
	/** The check of a connection: its first token is asked of the servers at that moment. */
	private final AtomicBoolean freshPending;
	/** The token last resolved, for the requests the transport makes outside an operation (the closing). */
	private volatile String lastToken = null;
	/** Whether the connection presents the credential of the application itself, and never one of a person. */
	private final boolean application;

	McpPersonCredentialBinding(IGIdentityAssertionCredentialService credentials, Target target, boolean check) {
		this(credentials, target, check, false);
	}

	McpPersonCredentialBinding(IGIdentityAssertionCredentialService credentials, Target target, boolean check,
			boolean application) {
		this.credentials = credentials;
		this.target = target;
		this.freshPending = new AtomicBoolean(check);
		this.application = application;
	}

	/**
	 * The context of an operation that starts: called by the MCP client on the
	 * thread that asks the operation.
	 *
	 * @throws McpPersonCredentialException when no token can be obtained for the
	 *                                      person: the operation is not made
	 */
	McpTransportContext context() {
		Authentication authentication = application ? null : SecurityContextHolder.getContext().getAuthentication();
		try {
			Credential credential = application ? credentials.forApplication(target, freshPending.getAndSet(false))
					: credentials.forAuthentication(authentication, target, freshPending.getAndSet(false));
			lastToken = credential.accessToken();
			return McpTransportContext.create(Map.of(KEY, new Operation(authentication, credential)));
		} catch (IdentityAssertionGrantException e) {
			throw new McpPersonCredentialException(e);
		}
	}

	/** Puts the token of the operation on a request of the transport. */
	void customize(HttpRequest.Builder request, String method, URI endpoint, String body,
			McpTransportContext context) {
		Object operation = context != null ? context.get(KEY) : null;
		String token = operation instanceof Operation own ? own.credential.accessToken() : lastToken;
		if (token != null) {
			request.setHeader("Authorization", "Bearer " + token);
		}
	}

	/**
	 * The server refused the authorization of a request: with a 401 the token kept
	 * for the session is dropped and a new one is asked for the person of the
	 * operation.
	 *
	 * @return true when the request is to be made again, with the new token
	 */
	boolean refused(HttpRequestSnapshot request, HttpResponse.ResponseInfo response, McpTransportContext context) {
		Object found = context != null ? context.get(KEY) : null;
		if (response == null || response.statusCode() != 401 || !(found instanceof Operation operation)) {
			return false;
		}
		Credential refused = operation.credential;
		if (application) {
			credentials.forgetApplication(target);
			try {
				Credential renewed = credentials.forApplication(target, false);
				operation.credential = renewed;
				lastToken = renewed.accessToken();
				LOGGER.debug("The MCP server of the connection {} refused the access token of the application: the "
						+ "request is made again with a new one", target.connection());
				return true;
			} catch (IdentityAssertionGrantException e) {
				LOGGER.debug("The MCP server of the connection {} refused the access token of the application, and "
						+ "no new one was obtained: {}", target.connection(), e.getMessage());
				return false;
			}
		}
		credentials.forget(target, refused.sessionId());
		try {
			// from the open session of the owner when the refused one came from there: a call a person allowed
			Credential renewed = refused.ownerSession() ? credentials.forOwner(refused.username(), target)
					: credentials.forAuthentication(operation.authentication, target, false);
			operation.credential = renewed;
			lastToken = renewed.accessToken();
			LOGGER.debug("The MCP server of the connection {} refused the access token of user {} (session {}): the "
					+ "request is made again with a new one", target.connection(), refused.username(),
					refused.sessionId());
			return true;
		} catch (IdentityAssertionGrantException e) {
			LOGGER.debug("The MCP server of the connection {} refused the access token of user {} (session {}), and "
					+ "no new one was obtained: {}", target.connection(), refused.username(), refused.sessionId(),
					e.getMessage());
			return false;
		}
	}
}
