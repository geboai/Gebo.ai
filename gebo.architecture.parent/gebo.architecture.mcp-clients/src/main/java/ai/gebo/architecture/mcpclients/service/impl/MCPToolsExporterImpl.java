/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.mcpclients.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import ai.gebo.acl.AclGrantType;
import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.ai.model.ToolDataFlowTarget;
import ai.gebo.architecture.ai.model.ToolsCategory;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.MCPTool;
import ai.gebo.architecture.mcpclients.model.MCPTransportType;
import ai.gebo.architecture.mcpclients.repository.McpClientConfigRepository;
import ai.gebo.architecture.mcpclients.service.MCPToolsExporter;
import ai.gebo.security.services.IGSecurityService;
import lombok.AllArgsConstructor;

/**
 * Exposes the tools of the configured MCP servers to the Gebo tool pipeline as
 * {@link ToolCallback}s, scoped to the current user.
 * <p>
 * For every {@link MCPClientConfig} the current user is allowed to use, this
 * exporter walks the tools captured for that server and returns a callback for
 * each tool that (a) still exists remotely (is not flagged
 * {@code deletedOnMCPServer}) and (b) is visible to the current user. Visibility
 * is enforced with {@link IGSecurityService#filterCanDoAction} using the
 * {@link AclGrantType#EXECUTE} grant, both at the server level and at the
 * individual tool level. The returned callbacks are
 * {@link McpRemoteToolCallback}s, which connect to the server lazily on
 * invocation, so building this list performs no network I/O.
 */
@Service
@AllArgsConstructor
public class MCPToolsExporterImpl implements MCPToolsExporter {

	private static final String MCP_SERVERS_TOOLS = "MCP Servers tools";

	private static final String ALLOWED_MCP_TOOLS = "ALLOWED_MCP_TOOLS";

	private static final String ERROR_EXPORTING_MCP_TOOLS = "Error exporting MCP tools";

	private static final String ERROR_EXPORTING_TOOLS_FOR_MCP_CLIENT = "Error exporting tools for MCP client '";

	private static final Logger LOGGER = LoggerFactory.getLogger(MCPToolsExporterImpl.class);

	private static final String MCP_TOOLS_EXPORTER_IMPL = "MCPToolsExporterImpl";
	private static final ToolsCategory category = new ToolsCategory();
	static {
		category.setCode(ALLOWED_MCP_TOOLS);
		category.setDescription(MCP_SERVERS_TOOLS);
		category.setKnowledgeBaseRelative(false);
	}

	private final McpClientConfigRepository repository;
	private final IGSecurityService securityService;
	private final McpClientPool clientPool;
	/** Where the files the remote tools return are kept; absent outside a chat application. */
	private final org.springframework.beans.factory.ObjectProvider<ai.gebo.architecture.ai.files.IGConversationGeneratedFilesStore> generatedFiles;
	/** Where the calls not made, refused or not answered by a person, are written. */
	private final org.springframework.beans.factory.ObjectProvider<ai.gebo.security.services.ExternalToolCallAudit> audit;

	@Override
	public String getId() {

		return MCP_TOOLS_EXPORTER_IMPL;
	}

	@Override
	public ToolsCategory getToolCategory() {

		return category;
	}

	/**
	 * The platform references of the imported tools, each telling whether the
	 * administrator keeps it out of automatic mounting ({@link MCPTool#isAutomountingSkipped()}).
	 */
	@Override
	public List<ToolReference> getFullToolReferences() {
		final List<ToolReference> references = new ArrayList<>();
		for (ToolCallback callback : getToolCallbacks()) {
			final ToolReference reference = new ToolReference(callback);
			if (callback instanceof McpRemoteToolCallback remote) {
				reference.setAutomountingSkipped(automountingSkippedOf(remote));
			}
			references.add(reference);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("MCP tools references: " + references.size() + ", skipping automatic mounting: "
					+ references.stream().filter(ToolReference::isAutomountingSkipped).map(ToolReference::getName)
							.toList());
		}
		return references;
	}

	/** Whether the imported tool a callback calls is kept out of automatic mounting, as its configuration says. */
	static boolean automountingSkippedOf(McpRemoteToolCallback remote) {
		final MCPClientConfig config = remote.getConfig();
		if (config == null || config.getTools() == null) {
			return false;
		}
		for (MCPTool tool : config.getTools()) {
			if (tool != null && remote.getRemoteToolName() != null && remote.getRemoteToolName().equals(tool.getName())) {
				return tool.isAutomountingSkipped();
			}
		}
		return false;
	}

	@Override
	public List<ToolCallback> getToolCallbacks() {
		List<ToolCallback> callbacks = new ArrayList<>();
		try {
			List<MCPClientConfig> allConfigs = repository.findAll();
			// Only the MCP servers the current user is allowed to use.
			List<MCPClientConfig> accessibleConfigs = securityService.filterCanDoAction(allConfigs, true,
					AclGrantType.EXECUTE);
			for (MCPClientConfig config : accessibleConfigs) {
				try {
					addVisibleToolsOf(config, callbacks);
				} catch (Throwable t) {
					// A single misbehaving server must not break the whole tool pipeline.
					LOGGER.error(ERROR_EXPORTING_TOOLS_FOR_MCP_CLIENT + safeCode(config) + "'", t);
				}
			}
		} catch (Throwable t) {
			LOGGER.error(ERROR_EXPORTING_MCP_TOOLS, t);
		}
		return callbacks;
	}

	/**
	 * An MCP tool sends what the model gives it to its external MCP server: the server
	 * it is exported from (among the ones the current identity may use).
	 */
	@Override
	public List<ToolDataFlowTarget> getDataFlowTargets(String toolName) {
		for (ToolCallback callback : getToolCallbacks()) {
			if (callback instanceof McpRemoteToolCallback remote
					&& remote.getToolDefinition().name().equals(toolName)) {
				return List.of(serverTarget(remote.getConfig(), toolName));
			}
		}
		return List.of();
	}

	/** The MCP server of a configuration, as a data-flow target. */
	static ToolDataFlowTarget serverTarget(MCPClientConfig config, String toolName) {
		final String product = "MCP server " + safeCode(config);
		return new ToolDataFlowTarget(ToolDataFlowTarget.Kind.MCP_SERVER, safeCode(config), product, locatorOf(config),
				config.getSecretCode(), "MCP tool " + toolName + ": arguments sent to " + product);
	}

	/**
	 * Where the server is reached: its endpoint URL, or the command started for a stdio
	 * server (its arguments are left out, they may carry credentials).
	 */
	static String locatorOf(MCPClientConfig config) {
		if (config.getTransportType() == MCPTransportType.STDIO) {
			return config.getStdioCommand() != null ? "stdio:" + config.getStdioCommand() : "stdio";
		}
		final String base = config.getBaseUrl() != null ? config.getBaseUrl() : "";
		final String path = config.getTransportType() == MCPTransportType.SSE_LEGACY ? config.getSseEndpoint()
				: config.getMcpEndpoint();
		return path != null ? base + path : base;
	}

	private void addVisibleToolsOf(MCPClientConfig config, List<ToolCallback> callbacks) {
		if (config == null || config.getTools() == null || config.getTools().isEmpty()) {
			return;
		}
		// Keep only tools that still exist remotely.
		List<MCPTool> liveTools = new ArrayList<>();
		for (MCPTool tool : config.getTools()) {
			if (tool != null && tool.getName() != null && !Boolean.TRUE.equals(tool.getDeletedOnMCPServer())) {
				liveTools.add(tool);
			}
		}
		// Then keep only the tools visible to the current user.
		List<MCPTool> visibleTools = securityService.filterCanDoAction(liveTools, true, AclGrantType.EXECUTE);
		String prefix = config.getExportingPrefix() != null ? config.getExportingPrefix() : "";
		for (MCPTool tool : visibleTools) {
			String exposedName = prefix + tool.getName();
			callbacks.add(new McpRemoteToolCallback(clientPool, config, exposedName, tool.getName(),
					tool.getDescription(), tool.getInputSchema(), generatedFiles, audit));
		}
	}

	private static String safeCode(MCPClientConfig config) {
		return config != null ? config.getCode() : null;
	}

}
