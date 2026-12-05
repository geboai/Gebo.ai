/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.mcpclients.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GFlatAclClassPolicy;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;

/**
 * The ACL an MCP client configuration is born with: everyone sees it and calls
 * its tools. Its tools, prompts and resources are stored inside it and take its
 * ACL when they are discovered.
 */
@Configuration
public class McpClientsAclPolicies {

	/** An MCP client is listed with READ, its tools are called with EXECUTE. */
	@Bean
	public IGAclClassPolicy mcpClientAclPolicy() {
		return new GFlatAclClassPolicy(MCPClientConfig.class, List.of(AclGrantType.READ, AclGrantType.EXECUTE),
				List.of(AclGrantType.READ, AclGrantType.EXECUTE));
	}
}
