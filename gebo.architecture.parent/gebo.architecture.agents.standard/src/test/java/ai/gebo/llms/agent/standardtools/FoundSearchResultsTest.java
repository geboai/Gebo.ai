/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.agent.standardtools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchResultReference;

/** What a search tool reads of a result: the result and what it holds, each once. */
class FoundSearchResultsTest {

	@Test
	void aTicketBringsItsAttachmentsAndNotes() {
		SearchResult ticket = result("ticket-1", "http://tickets/1");
		SearchResult note = result("note-7", "http://tickets/1#note-7");
		SearchResult log = result("attachment-3", "http://tickets/attachments/3");
		ticket.getChilds().add(note);
		note.getChilds().add(log);
		Map<String, SearchResult> found = new LinkedHashMap<>();

		assertTrue(FoundSearchResults.add(found, ticket, "tool"), "The ticket is a new result");

		assertEquals(List.of(ticket, note, log), List.copyOf(found.values()),
				"The ticket, then what it holds, at every depth");
	}

	@Test
	void theBodyGivenAgainAsAChildIsReadOnce() {
		SearchResult ticket = result("ticket-1", "http://tickets/1");
		// the body of the ticket, as its child with the ticket's own address
		ticket.getChilds().add(result("ticket-content-1", "http://tickets/1"));
		Map<String, SearchResult> found = new LinkedHashMap<>();

		FoundSearchResults.add(found, ticket, "tool");

		assertEquals(1, found.size(), "The body of the ticket is not read twice");
		assertSame(ticket, found.values().iterator().next(), "The ticket itself is read");
	}

	@Test
	void aResultFoundBeforeIsNotNewButStillBringsWhatItHolds() {
		SearchResult ticket = result("ticket-1", "http://tickets/1");
		Map<String, SearchResult> found = new LinkedHashMap<>();
		FoundSearchResults.add(found, ticket, "tool");
		// found again by another search, now with its attachment
		SearchResult again = result("ticket-1", "http://tickets/1");
		again.getChilds().add(result("attachment-3", "http://tickets/attachments/3"));

		assertFalse(FoundSearchResults.add(found, again, "tool"), "The ticket was found before");
		assertEquals(2, found.size(), "Its attachment is read too");
	}

	@Test
	void nothingWithoutACodeIsAdded() {
		Map<String, SearchResult> found = new LinkedHashMap<>();

		assertFalse(FoundSearchResults.add(found, null, "tool"));
		assertTrue(found.isEmpty());
	}

	private static SearchResult result(String id, String uri) {
		SearchResult result = new SearchResult();
		result.setId(id);
		result.setResultReference(new SearchResultReference());
		result.getResultReference().setUri(uri);
		result.setSystemConfigurationCode("tickets");
		return result;
	}
}
