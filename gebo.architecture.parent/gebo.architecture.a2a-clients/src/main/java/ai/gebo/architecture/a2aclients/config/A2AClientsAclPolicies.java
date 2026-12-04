/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.a2aclients.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GFlatAclClassPolicy;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;

/**
 * The ACL a remote A2A agent is born with: everyone sees it and calls it.
 */
@Configuration
public class A2AClientsAclPolicies {

	/** A remote agent is listed with READ and called with EXECUTE. */
	@Bean
	public IGAclClassPolicy a2aRemoteAgentAclPolicy() {
		return new GFlatAclClassPolicy(A2ARemoteAgentConfig.class, List.of(AclGrantType.READ, AclGrantType.EXECUTE),
				List.of(AclGrantType.READ, AclGrantType.EXECUTE));
	}
}
