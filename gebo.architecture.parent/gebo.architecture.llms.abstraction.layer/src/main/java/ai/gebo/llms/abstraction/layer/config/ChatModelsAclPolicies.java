/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GFlatAclClassPolicy;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;

/**
 * The ACL a chat model configuration is born with: everyone may choose it.
 */
@Configuration
public class ChatModelsAclPolicies {

	/** A chat model is offered to who can read it. */
	@Bean
	public IGAclClassPolicy chatModelAclPolicy() {
		return new GFlatAclClassPolicy(GBaseChatModelConfig.class, List.of(AclGrantType.READ),
				List.of(AclGrantType.READ));
	}
}
