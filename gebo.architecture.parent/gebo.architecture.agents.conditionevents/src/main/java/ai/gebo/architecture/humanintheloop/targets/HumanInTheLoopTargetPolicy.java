/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.targets;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.architecture.agents.services.IWaitingConditionTargetPolicy;

/**
 * A human in the loop request the tool asked of nobody in particular - the confirmation
 * of a call, above all - is waited from who the resolvers of the installation name for
 * the conversation ({@link IHumanInTheLoopRequestTargetResolver}).
 */
@Component
public class HumanInTheLoopTargetPolicy implements IWaitingConditionTargetPolicy {
	private final HumanInTheLoopRequestTargets targets;

	public HumanInTheLoopTargetPolicy(ObjectProvider<IHumanInTheLoopRequestTargetResolver> resolvers) {
		this.targets = new HumanInTheLoopRequestTargets(resolvers);
	}

	@Override
	public ConditionTarget targetOf(String conversationCode) {
		return targets.targetOf(conversationCode);
	}
}
