/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * Writes the call of a web service operation made as a tool (OpenAPI/REST or SOAP)
 * in the security log: who called it (the user of the conversation, from the
 * request context the tool runs in), which service and operation, where, how it
 * ended and how long it took. Never the arguments nor the answer: they can hold
 * personal data and secrets.
 * <p>
 * A failure to write the event never fails the call: it is logged and the tool
 * result goes back to the model as it is.
 * </p>
 */
@Component
public class WebServiceToolCallAudit {
	private static final Logger LOGGER = LoggerFactory.getLogger(WebServiceToolCallAudit.class);

	private final IGSecurityAuditLoggerService securityAuditLogger;

	public WebServiceToolCallAudit(IGSecurityAuditLoggerService securityAuditLogger) {
		this.securityAuditLogger = securityAuditLogger;
	}

	/** What one call came to, filled while it runs. */
	public static final class Trace {
		private final long startedNanos = System.nanoTime();
		private Integer httpStatus = null;
		private String reason = null;
		private boolean tokenRenewed = false;

		/** The status of the last answer the service gave. */
		public void answered(int status) {
			this.httpStatus = status;
		}

		/** Why the call failed, without the answer of the service. */
		public void failed(String reason) {
			this.reason = reason;
		}

		/** The access token was refused and the call made again with a new one. */
		public void tokenRenewed() {
			this.tokenRenewed = true;
		}
	}

	/** A call that was made, or tried: {@code failed} when its result is an error. */
	public void called(String action, String resourceType, String serviceCode, String tool, String operation,
			String address, Trace trace, boolean failed, ToolContext context) {
		write(action, resourceType, serviceCode, tool, operation, address, trace,
				failed ? SecurityAuditTaxonomy.Outcome.FAILURE : SecurityAuditTaxonomy.Outcome.SUCCESS, context);
	}

	/** A call that was not made: the operation needs a person's consent and nobody gave it. */
	public void refused(String action, String resourceType, String serviceCode, String tool, String operation,
			String address, ToolContext context) {
		final Trace trace = new Trace();
		trace.failed("not allowed by a person");
		write(action, resourceType, serviceCode, tool, operation, address, trace,
				SecurityAuditTaxonomy.Outcome.DENIED, context);
	}

	private void write(String action, String resourceType, String serviceCode, String tool, String operation,
			String address, Trace trace, String outcome, ToolContext context) {
		try {
			final SecurityEvent event = securityAuditLogger.newSecurityEvent();
			event.setEventType(SecurityAuditTaxonomy.EventType.TOOL_INVOCATION);
			event.setCategory(SecurityAuditTaxonomy.Category.TOOL_INVOCATION);
			event.setAction(action);
			event.setResourceType(resourceType);
			event.setResourceId(serviceCode);
			event.setOutcome(outcome);
			event.getDetails().put("tool", tool);
			event.getDetails().put("operation", operation);
			if (address != null) {
				event.getDetails().put("address", address);
			}
			if (trace.httpStatus != null) {
				event.getDetails().put("httpStatus", trace.httpStatus);
			}
			if (trace.reason != null) {
				event.getDetails().put("reason", trace.reason);
			}
			if (trace.tokenRenewed) {
				event.getDetails().put("tokenRenewed", true);
			}
			event.getDetails().put("latencyMs", (System.nanoTime() - trace.startedNanos) / 1_000_000L);
			final String session = ToolCallbackDeclarationUtil.chatSessionCode(context);
			if (session != null) {
				event.getDetails().put("chatSession", session);
			}
			final String request = ToolCallbackDeclarationUtil.requestId(context);
			if (request != null) {
				event.getDetails().put("requestId", request);
			}
			securityAuditLogger.log(event);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Security event " + action + " " + outcome + " written for the tool " + tool
						+ " of the web service " + serviceCode);
			}
		} catch (RuntimeException notWritten) {
			LOGGER.error("The security event of the call of the tool " + tool + " of the web service " + serviceCode
					+ " could not be written", notWritten);
		}
	}
}
