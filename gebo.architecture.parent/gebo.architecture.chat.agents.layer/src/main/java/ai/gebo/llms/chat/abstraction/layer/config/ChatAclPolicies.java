/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GFlatAclClassPolicy;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import ai.gebo.llms.chat.abstraction.layer.model.GChatRule;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.deepsearch.model.DeepSearchConfig;

/**
 * The ACLs of the chat: what its configurations are born with, and what the
 * legacy access lists of each stood for.
 */
@Configuration
public class ChatAclPolicies {

	/** A chat profile is chosen by who can read it. */
	@Bean
	public IGAclClassPolicy chatProfileAclPolicy() {
		return new GFlatAclClassPolicy(GChatProfileConfiguration.class, List.of(AclGrantType.READ),
				List.of(AclGrantType.READ));
	}

	/** A chat rule is its creator's until it is shared: born without an ACL. */
	@Bean
	public IGAclClassPolicy chatRuleAclPolicy() {
		return new GFlatAclClassPolicy(GChatRule.class, List.of(),
				List.of(AclGrantType.READ));
	}

	/**
	 * The deep search configuration is born without an ACL: "nobody is given access"
	 * is a state of its own there, which hands the decision to its default for the
	 * external sources.
	 */
	@Bean
	public IGAclClassPolicy deepSearchAclPolicy() {
		return new GFlatAclClassPolicy(DeepSearchConfig.class, List.of(),
				List.of(AclGrantType.READ));
	}

	/** A chat is its creator's: born without an ACL; sharing it grants READ and WRITE. */
	@Bean
	public IGAclClassPolicy chatSessionAclPolicy() {
		return new GFlatAclClassPolicy(GUserChatSession.class, List.of(),
				List.of(AclGrantType.READ, AclGrantType.WRITE));
	}
}
