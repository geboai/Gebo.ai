/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.humanintheloop.targets;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.agents.model.ConditionTarget;

/**
 * Who the requests of a conversation are waited from, asked of the resolvers of
 * the installation in turn: the first that names somebody decides, and a
 * resolver that fails is skipped, so that a request is never asked of nobody
 * because of it.
 */
public class HumanInTheLoopRequestTargets {
	private static final Logger LOGGER = LoggerFactory.getLogger(HumanInTheLoopRequestTargets.class);
	/** The targets of an installation with no resolver: every request is left to the usual answerers. */
	public static final HumanInTheLoopRequestTargets NONE = new HumanInTheLoopRequestTargets(null);

	private final ObjectProvider<IHumanInTheLoopRequestTargetResolver> resolvers;

	public HumanInTheLoopRequestTargets(ObjectProvider<IHumanInTheLoopRequestTargetResolver> resolvers) {
		this.resolvers = resolvers;
	}

	/** Who a request asked in the conversation is waited from; null leaves it to the usual answerers. */
	public ConditionTarget targetOf(String conversationCode) {
		if (resolvers == null || conversationCode == null || conversationCode.isBlank()) {
			return null;
		}
		final List<IHumanInTheLoopRequestTargetResolver> all = new ArrayList<IHumanInTheLoopRequestTargetResolver>();
		resolvers.orderedStream().forEach(all::add);
		for (IHumanInTheLoopRequestTargetResolver resolver : all) {
			try {
				final ConditionTarget target = resolver.targetOf(conversationCode);
				if (target != null && target.isSet()) {
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("The requests of conversation " + conversationCode + " are waited from "
								+ target.label() + " (" + resolver.getClass().getSimpleName() + ")");
					}
					return target;
				}
			} catch (RuntimeException failed) {
				LOGGER.error("The resolver " + resolver.getClass().getName()
						+ " could not say who the requests of conversation " + conversationCode + " are waited from",
						failed);
			}
		}
		return null;
	}
}
