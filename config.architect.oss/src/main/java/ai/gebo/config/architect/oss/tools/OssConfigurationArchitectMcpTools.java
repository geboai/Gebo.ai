/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.tools;

import org.springframework.ai.tool.ToolCallback;

import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.architect.agents.tools.AskUserEntityOperationsToolFactory;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;

/**
 * The tools of the configuration architect for the tools the platform imports from
 * external MCP servers: each asks the administrator to insert, or to change, the
 * connection to one MCP server ({@link MCPClientConfig}), whose tools the agents of the
 * platform then choose among theirs.
 * <p>
 * Inserting, the agent drafts what the entity marks as its to propose: the name of the
 * server, its address and the path of its endpoint, how it is reached, how it is signed
 * in to, the header of its key and the prefix of its tools. The administrator chooses
 * the credential in the form, checks the connection there, which reads the tools of
 * the server, and decides who may use them.
 * <p>
 * They open the form the angular UI registers as {@link #MCP_SERVER_ENTITY}.
 */
public final class OssConfigurationArchitectMcpTools {
	/**
	 * The connection to an MCP server as the angular UI names its form: the tools are
	 * askUserInsertMCPClientConfig and askUserUpdateMCPClientConfig.
	 */
	public static final String MCP_SERVER_ENTITY = "MCPClientConfig";
	private static final String MCP_SERVER_DESCRIPTION = "connection to an external MCP server, whose tools the agents of the platform get";

	private OssConfigurationArchitectMcpTools() {
	}

	/**
	 * The tool asking to insert the connection to an MCP server, which the agent drafts.
	 *
	 * @param access tells whether the entries a draft names by their code exist and the
	 *               administrator may work on them
	 */
	public static ToolCallback declareInsertTool(IEntityOperationAccessService access) {
		return AskUserEntityOperationsToolFactory.declareAskUserInsertTool(MCPClientConfig.class, MCP_SERVER_ENTITY,
				MCP_SERVER_DESCRIPTION, access, false);
	}

	/**
	 * The tool asking to change the connection to an MCP server there is, named by its code.
	 *
	 * @param access tells whether the entry named exists and the administrator may change it
	 */
	public static ToolCallback declareUpdateTool(IEntityOperationAccessService access) {
		return AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(MCPClientConfig.class, MCP_SERVER_ENTITY,
				MCP_SERVER_DESCRIPTION, access, false);
	}
}
