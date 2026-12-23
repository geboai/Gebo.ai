/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.mcpserver.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GFlatAclClassPolicy;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.architecture.mcpserver.model.GeboMCPServerConfig;

/**
 * The ACL the MCP server configuration is born with: everyone may connect.
 */
@Configuration
public class McpServerAclPolicies {

	/** Connecting to the MCP server asks READ or EXECUTE. */
	@Bean
	public IGAclClassPolicy mcpServerAclPolicy() {
		return new GFlatAclClassPolicy(GeboMCPServerConfig.class, List.of(AclGrantType.READ, AclGrantType.EXECUTE),
				List.of(AclGrantType.READ, AclGrantType.EXECUTE));
	}
}
