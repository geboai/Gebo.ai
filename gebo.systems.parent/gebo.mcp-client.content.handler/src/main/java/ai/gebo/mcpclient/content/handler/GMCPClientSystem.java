/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.mcpclient.content.handler;

import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.annotations.EntityDescription;

/**
 * The MCP client content management system.
 * <p>
 * Like the filesystem handler, MCP integrations have no per-instance system
 * configuration: a single, static {@link GContentManagementSystem} instance
 * represents "the MCP client subsystem" and is served by
 * {@link ai.gebo.mcpclient.content.handler.impl.GMCPClientConfigurationDao} (no
 * Mongo repository, no CRUD). The connection/credential details are not held
 * here — each {@link MCPClientProjectEndpoint} (virtual drive) references its own
 * {@link ai.gebo.architecture.mcpclients.model.MCPClientConfig} by code.
 */
@EntityDescription(description = "The MCP client subsystem: remote MCP (Model Context Protocol) servers whose resources are read as documents", entityCategory = GContentManagementSystem.class)
public class GMCPClientSystem extends GContentManagementSystem {

	public GMCPClientSystem() {

	}
}
