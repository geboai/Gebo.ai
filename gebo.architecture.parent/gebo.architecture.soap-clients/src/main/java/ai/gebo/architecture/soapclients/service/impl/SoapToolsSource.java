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
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import ai.gebo.acl.AclGrantType;
import ai.gebo.architecture.ai.model.ToolDataFlowTarget;
import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.ai.model.ToolsCategory;
import ai.gebo.architecture.ai.service.IGToolCallbackSource;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapServiceConfig;
import ai.gebo.architecture.soapclients.repository.SoapServiceConfigRepository;
import ai.gebo.security.services.IGSecurityService;
import lombok.AllArgsConstructor;

/**
 * The tools of the registered SOAP web services: the operations chosen, for who may
 * call them. As the other web services, they are mounted on an agent only when its
 * configuration names them.
 */
@Service
@AllArgsConstructor
public class SoapToolsSource implements IGToolCallbackSource {
	private static final Logger LOGGER = LoggerFactory.getLogger(SoapToolsSource.class);
	public static final String ID = "SoapToolsSource";
	public static final String CATEGORY = "SOAP_WEB_SERVICES_TOOLS";
	private static final ToolsCategory category = new ToolsCategory();
	static {
		category.setCode(CATEGORY);
		category.setDescription("SOAP web services tools");
		category.setKnowledgeBaseRelative(false);
	}

	private final SoapServiceConfigRepository repository;
	private final IGSecurityService securityService;
	private final SoapOperationCaller caller;

	@Override
	public String getId() {
		return ID;
	}

	@Override
	public ToolsCategory getToolCategory() {
		return category;
	}

	@Override
	public boolean isMountedOnlyWhenAsked() {
		return true;
	}

	/** The tools, each with what the administrator reads of it: its service and the operation it calls. */
	@Override
	public List<ToolReference> getFullToolReferences() {
		return tools().stream().map(tool -> {
			final ToolReference reference = new ToolReference(tool);
			reference.setUserUIfunctionDescription(tool.service().getDescription() + ": "
					+ tool.operation().getOperationName() + ". " + tool.getToolDefinition().description());
			return reference;
		}).toList();
	}

	@Override
	public List<ToolCallback> getToolCallbacks() {
		return new ArrayList<>(tools());
	}

	@Override
	public List<ToolDataFlowTarget> getDataFlowTargets(String toolName) {
		return tools().stream().filter(x -> x.getToolDefinition().name().equals(toolName)).findFirst()
				.map(x -> List.of(new ToolDataFlowTarget(ToolDataFlowTarget.Kind.WEB_SERVICE, x.service().getCode(),
						"SOAP web service " + x.service().getDescription(), x.service().getEndpointUrl(),
						x.service().getSecretCode(), "SOAP web service tool " + toolName + ": arguments sent to "
								+ x.service().getDescription() + ", " + x.operation().getOperationName())))
				.orElse(List.of());
	}

	private List<SoapToolCallback> tools() {
		final List<SoapToolCallback> found = new ArrayList<>();
		try {
			for (SoapServiceConfig service : securityService.filterCanDoAction(repository.findAllWithTools(), true,
					AclGrantType.EXECUTE)) {
				final List<SoapOperation> offered = service.getOperations().stream()
						.filter(x -> x != null && x.offered()).toList();
				// an operation without a list of its own is for whoever may use the service
				final List<SoapOperation> own = securityService.filterCanDoAction(
						offered.stream().filter(x -> Boolean.FALSE.equals(x.getAclInherited())).toList(), true,
						AclGrantType.EXECUTE);
				for (SoapOperation operation : offered) {
					if (!Boolean.FALSE.equals(operation.getAclInherited())
							|| own.stream().anyMatch(x -> x == operation)) {
						found.add(new SoapToolCallback(service, operation, caller));
					}
				}
			}
		} catch (RuntimeException failed) {
			// the other tools of the platform are offered all the same
			LOGGER.error("The tools of the SOAP web services cannot be read", failed);
		}
		return found;
	}
}
