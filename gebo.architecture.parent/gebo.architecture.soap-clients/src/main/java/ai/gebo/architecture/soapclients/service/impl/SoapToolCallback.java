/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;


import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.definition.ToolDefinition;

import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.model.ToolCallAttribute.Kind;
import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.architecture.ai.service.ToolCallAttributes;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapServiceConfig;

/** An operation of a SOAP web service, chosen by the administrator: a tool of the platform. */
class SoapToolCallback implements IGExternalToolCallback, IGConfirmableToolCallback {
	private static final Logger LOGGER = LoggerFactory.getLogger(SoapToolCallback.class);
	/** The longest description every model provider takes. */
	private static final int MAX_DESCRIPTION = 1024;

	private final SoapServiceConfig service;
	private final SoapOperation operation;
	private final SoapOperationCaller caller;
	private final ToolDefinition definition;

	SoapToolCallback(SoapServiceConfig service, SoapOperation operation, SoapOperationCaller caller) {
		this.service = service;
		this.operation = operation;
		this.caller = caller;
		this.definition = ToolDefinition.builder().name(exposedName(service, operation))
				.description(descriptionOf(service, operation))
				.inputSchema(operation.getInputSchema() != null ? operation.getInputSchema()
						: "{\"type\":\"object\",\"properties\":{}}")
				.build();
	}

	/** The name an operation has among the tools of the platform. */
	static String exposedName(SoapServiceConfig service, SoapOperation operation) {
		return (service.getExportingPrefix() != null ? service.getExportingPrefix() : "") + operation.getName();
	}

	private static String descriptionOf(SoapServiceConfig service, SoapOperation operation) {
		final String own = operation.getOwnDescription();
		final String described = own != null && !own.isBlank() ? own.trim()
				: operation.getDescription() != null ? operation.getDescription()
						: operation.getOperationName() + " of the SOAP web service " + service.getDescription();
		return described.length() > MAX_DESCRIPTION ? described.substring(0, MAX_DESCRIPTION - 1) + "…" : described;
	}

	SoapServiceConfig service() {
		return service;
	}

	SoapOperation operation() {
		return operation;
	}

	@Override
	public ToolDefinition getToolDefinition() {
		return definition;
	}

	@Override
	public String call(String toolInput) {
		return call(toolInput, null);
	}

	@Override
	public String call(String toolInput, ToolContext toolContext) {
		if (isConfirmationNeeded()) {
			LOGGER.info("The tool " + definition.name() + " was called where nobody is asked to allow "
					+ operation.getOperationName() + " of the SOAP web service " + service.getCode()
					+ ": the call is not made");
			caller.refused(service, operation, definition.name(), toolContext, NOBODY_ASKED);
			return NOT_CONFIRMED;
		}
		return callConfirmed(toolInput, toolContext);
	}

	@Override
	public void refused(String toolInput, ToolContext toolContext, String reason) {
		caller.refused(service, operation, definition.name(), toolContext, reason);
	}

	@Override
	public ToolCallConfirmation getConfirmation() {
		return operation.confirmationOrProposed();
	}

	@Override
	public String callConfirmed(String toolInput, ToolContext toolContext) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Calling " + operation.getOperationName() + " of the SOAP web service " + service.getCode()
					+ " for the tool " + definition.name());
		}
		return caller.call(service, operation, definition.name(), toolInput, toolContext);
	}

	/** What is called, where, what it does, and the arguments with what the WSDL says of each. */
	@Override
	public List<ToolCallAttribute> attributesOf(String toolInput) {
		final List<ToolCallAttribute> attributes = new ArrayList<>();
		attributes.add(ToolCallAttribute.of(Kind.SERVICE, "Web service", service.getDescription()));
		attributes.add(ToolCallAttribute.of(Kind.OPERATION, "Operation", operation.getOperationName()));
		attributes.add(ToolCallAttribute.of(Kind.ENDPOINT, "Address", service.getEndpointUrl()));
		attributes.add(ToolCallAttribute.of(Kind.DESCRIPTION, "What it does", definition.description()));
		attributes.addAll(ToolCallAttributes.parametersOf(definition.inputSchema(), toolInput));
		return attributes;
	}
}
