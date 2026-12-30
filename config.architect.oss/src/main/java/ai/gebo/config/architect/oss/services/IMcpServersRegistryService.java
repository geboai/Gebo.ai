/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.services;

import java.util.List;

import ai.gebo.mcp.registry.client.model.ServerResponse;

/**
 * The public registry of the MCP servers, where their publishers declare where each one
 * answers and what it asks to be connected to: the configuration architect looks in it
 * for the servers of a product the platform has no connector of.
 */
public interface IMcpServersRegistryService {
	/**
	 * The servers of the registry whose name contains the text given, the latest version of each.
	 *
	 * @param name a part of the name of the server, as the name of the product or of
	 *             its vendor: three characters at least
	 * @throws McpServersRegistryException when the registry does not answer
	 */
	public List<ServerResponse> findByName(String name) throws McpServersRegistryException;

	/** The address of the registry asked. */
	public String getRegistryAddress();

	/** The registry cannot be read now. */
	public static class McpServersRegistryException extends Exception {
		private static final long serialVersionUID = 1L;

		public McpServersRegistryException(String message, Throwable cause) {
			super(message, cause);
		}
	}
}
