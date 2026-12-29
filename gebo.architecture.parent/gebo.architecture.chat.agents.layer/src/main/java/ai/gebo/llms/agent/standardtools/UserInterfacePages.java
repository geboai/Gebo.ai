/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.agent.standardtools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;

import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GUserInterfaceNavigation;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.pipelines.service.ISinkUIEmitter;

/**
 * Lets a tool show a page of the application to the person the conversation is held
 * with: the page is sent in the conversation's stream
 * ({@link GUserInterfaceNavigation}), through the notifier the calling agent shares
 * with its tools ({@link ToolsProgress}), and the application showing the conversation
 * moves to it. The application decides whether the person may open the page, as it
 * does for every page: the tool only asks.
 */
public final class UserInterfacePages {
	private static final Logger LOGGER = LoggerFactory.getLogger(UserInterfacePages.class);

	private UserInterfacePages() {
	}

	/**
	 * Asks the application showing the conversation to show the page of the route.
	 *
	 * @return true when the page was sent in the stream of the conversation; false when
	 *         the call runs where no conversation is shown (a run without a stream to the
	 *         person, an agent that shares no notifier with its tools)
	 */
	public static boolean show(ToolContext toolContext, String route) {
		if (route == null || route.isBlank()) {
			return false;
		}
		if (!(ToolsProgress.from(toolContext) instanceof ISinkUIEmitter ui)) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The page " + route + " is not shown: the call has no stream to the person");
			}
			return false;
		}
		try {
			ui.next(new GeboChatMessageEnvelope<GUserInterfaceNavigation>(new GUserInterfaceNavigation(route)));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Asked the application to show the page " + route);
			}
			return true;
		} catch (RuntimeException e) {
			LOGGER.warn("The page " + route + " could not be sent in the stream of the conversation: " + e);
			return false;
		}
	}
}
