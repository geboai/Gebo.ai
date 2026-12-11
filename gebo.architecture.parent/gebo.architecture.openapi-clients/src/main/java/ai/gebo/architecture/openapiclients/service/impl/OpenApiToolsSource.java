/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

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
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.openapiclients.repository.OpenApiServiceConfigRepository;
import ai.gebo.security.services.IGSecurityService;
import lombok.AllArgsConstructor;

/**
 * The operations chosen of the registered web services, as tools of the platform:
 * in the chooser of the tools under a category of their own, each for who is granted
 * EXECUTE on its service and, when it has a list of its own, on the operation.
 * <p>
 * They reach only the agents they are chosen for ({@link #isMountedOnlyWhenAsked()}):
 * an operation can write in a system of the company, so no agent has it because it
 * was registered.
 */
@Service
@AllArgsConstructor
public class OpenApiToolsSource implements IGToolCallbackSource {
	private static final Logger LOGGER = LoggerFactory.getLogger(OpenApiToolsSource.class);
	public static final String ID = "OpenApiToolsSource";
	public static final String CATEGORY = "OPENAPI_WEB_SERVICES_TOOLS";
	private static final ToolsCategory category = new ToolsCategory();
	static {
		category.setCode(CATEGORY);
		category.setDescription("Web services tools");
		category.setKnowledgeBaseRelative(false);
	}

	private final OpenApiServiceConfigRepository repository;
	private final IGSecurityService securityService;
	private final OpenApiOperationCaller caller;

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

	/** The tools, each with what the administrator reads of it: its service and the call it makes. */
	@Override
	public List<ToolReference> getFullToolReferences() {
		return tools().stream().map(tool -> {
			final ToolReference reference = new ToolReference(tool);
			reference.setUserUIfunctionDescription(tool.service().getDescription() + ": " + tool.operation().key()
					+ ". " + tool.getToolDefinition().description());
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
						"Web service " + x.service().getDescription(), x.service().getBaseUrl(),
						x.service().getSecretCode(), "Web service tool " + toolName + ": arguments sent to "
								+ x.service().getDescription() + ", " + x.operation().key())))
				.orElse(List.of());
	}

	private List<OpenApiToolCallback> tools() {
		final List<OpenApiToolCallback> found = new ArrayList<>();
		try {
			for (OpenApiServiceConfig service : securityService.filterCanDoAction(repository.findAllWithTools(), true,
					AclGrantType.EXECUTE)) {
				final List<OpenApiOperation> offered = service.getOperations().stream()
						.filter(x -> x != null && x.offered()).toList();
				// an operation without a list of its own is for whoever may use the service
				final List<OpenApiOperation> own = securityService.filterCanDoAction(
						offered.stream().filter(x -> Boolean.FALSE.equals(x.getAclInherited())).toList(), true,
						AclGrantType.EXECUTE);
				for (OpenApiOperation operation : offered) {
					if (!Boolean.FALSE.equals(operation.getAclInherited())
							|| own.stream().anyMatch(x -> x == operation)) {
						found.add(new OpenApiToolCallback(service, operation, caller));
					}
				}
			}
		} catch (RuntimeException failed) {
			// the other tools of the platform are offered all the same
			LOGGER.error("The tools of the web services cannot be read", failed);
		}
		return found;
	}
}
