/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;

/**
 * Writes the call of a tool of an external system (an operation of a web service,
 * OpenAPI/REST or SOAP, a tool of an MCP server) in the security log: who called it
 * (the user of the conversation, from the request context the tool runs in), which
 * service and operation, where, how it ended and how long it took. Never the
 * arguments nor the answer: they can hold personal data and secrets.
 * <p>
 * A failure to write the event never fails the call: it is logged and the tool
 * result goes back to the model as it is.
 * </p>
 */
@Component
public class ExternalToolCallAudit {
	private static final Logger LOGGER = LoggerFactory.getLogger(ExternalToolCallAudit.class);

	private final IGSecurityAuditLoggerService securityAuditLogger;

	public ExternalToolCallAudit(IGSecurityAuditLoggerService securityAuditLogger) {
		this.securityAuditLogger = securityAuditLogger;
	}

	/** Which tool of which service is called, and for which conversation and request. */
	public record Call(String action, String resourceType, String serviceCode, String tool, String operation,
			String address, String chatSession, String requestId) {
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
	public void called(Call call, Trace trace, boolean failed) {
		write(call, trace, failed ? SecurityAuditTaxonomy.Outcome.FAILURE : SecurityAuditTaxonomy.Outcome.SUCCESS);
	}

	/**
	 * A call that was not made: the operation needs a person's consent, and a person
	 * refused it or nobody could be asked.
	 */
	public void refused(Call call, String reason) {
		final Trace trace = new Trace();
		trace.failed(reason);
		write(call, trace, SecurityAuditTaxonomy.Outcome.DENIED);
	}

	private void write(Call call, Trace trace, String outcome) {
		try {
			final SecurityEvent event = securityAuditLogger.newSecurityEvent();
			event.setEventType(SecurityAuditTaxonomy.EventType.TOOL_INVOCATION);
			event.setCategory(SecurityAuditTaxonomy.Category.TOOL_INVOCATION);
			event.setAction(call.action());
			event.setResourceType(call.resourceType());
			event.setResourceId(call.serviceCode());
			event.setOutcome(outcome);
			event.getDetails().put("tool", call.tool());
			event.getDetails().put("operation", call.operation());
			if (call.address() != null) {
				event.getDetails().put("address", call.address());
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
			if (call.chatSession() != null) {
				event.getDetails().put("chatSession", call.chatSession());
			}
			if (call.requestId() != null) {
				event.getDetails().put("requestId", call.requestId());
			}
			securityAuditLogger.log(event);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Security event " + call.action() + " " + outcome + " written for the tool " + call.tool()
						+ " of " + call.serviceCode());
			}
		} catch (RuntimeException notWritten) {
			LOGGER.error("The security event of the call of the tool " + call.tool() + " of " + call.serviceCode()
					+ " could not be written", notWritten);
		}
	}
}
