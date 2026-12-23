/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.agents.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GFlatAclClassPolicy;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;

/**
 * The ACL the agents and the networks of agents are born with: everyone sees them
 * and runs them, until an administrator says otherwise.
 */
@Configuration
public class AgentsAclPolicies {

	/** An agent is listed with READ and run with EXECUTE. */
	@Bean
	public IGAclClassPolicy agentConfigAclPolicy() {
		return new GFlatAclClassPolicy(GAgentConfig.class, List.of(AclGrantType.READ, AclGrantType.EXECUTE),
				List.of(AclGrantType.READ, AclGrantType.EXECUTE));
	}

	/** A network of agents is listed with READ and run with EXECUTE. */
	@Bean
	public IGAclClassPolicy agentsNetworkAclPolicy() {
		return new GFlatAclClassPolicy(GAgentsNetwork.class, List.of(AclGrantType.READ, AclGrantType.EXECUTE),
				List.of(AclGrantType.READ, AclGrantType.EXECUTE));
	}
}
