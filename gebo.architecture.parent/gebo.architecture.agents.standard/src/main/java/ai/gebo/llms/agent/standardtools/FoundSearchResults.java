/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.agent.standardtools;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.architecture.search.model.SearchResult;

/**
 * The documents a search tool reads of what a search found: every result and, riding
 * along with it, what it holds (the attachments of a ticket, its notes, the body of a
 * knowledge base answer), each once by its code. A held item with the code of one
 * already found (the body of a ticket given again as its child) is not read twice.
 */
final class FoundSearchResults {
	private static final Logger LOGGER = LoggerFactory.getLogger(FoundSearchResults.class);

	private FoundSearchResults() {
	}

	/**
	 * Adds the result and what it holds to the documents found; true when the result
	 * itself was not found before.
	 */
	static boolean add(Map<String, SearchResult> found, SearchResult result, String toolName) {
		if (result == null || result.getCode() == null) {
			return false;
		}
		final boolean isNew = found.putIfAbsent(result.getCode(), result) == null;
		final int before = found.size();
		addHeld(found, result.getChilds());
		if (LOGGER.isDebugEnabled() && found.size() > before) {
			LOGGER.debug("Tool:" + toolName + " result:" + result.getId() + " brings " + (found.size() - before)
					+ " document(s) it holds");
		}
		return isNew;
	}

	private static void addHeld(Map<String, SearchResult> found, List<SearchResult> held) {
		if (held == null) {
			return;
		}
		for (SearchResult item : held) {
			if (item == null || item.getCode() == null) {
				continue;
			}
			if (found.putIfAbsent(item.getCode(), item) != null && LOGGER.isTraceEnabled()) {
				LOGGER.trace("Held document:" + item.getId() + " already found with the code:" + item.getCode());
			}
			addHeld(found, item.getChilds());
		}
	}
}
