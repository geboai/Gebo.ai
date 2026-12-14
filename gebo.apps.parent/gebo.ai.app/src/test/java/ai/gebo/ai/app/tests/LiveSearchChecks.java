/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;

import ai.gebo.architecture.documents.cache.model.ChunkingParams;
import ai.gebo.architecture.documents.cache.model.IDocumentChunkWithRef;
import ai.gebo.architecture.documents.cache.service.IDocumentsChunkService;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.llms.deepsearch.service.SearchResultsChunker;
import ai.gebo.model.base.TypedInputStream;

/**
 * What the integration tests of the ticketing and wiki handlers check of the live
 * search services the chat agents use, on the system the test runs in a container:
 * the system is among the searchable ones, a result is found by its title, and a
 * result streams back what the system holds.
 */
final class LiveSearchChecks {
	private LiveSearchChecks() {
	}

	/** The searchable system made of the configuration with the code. */
	static SearchableSystemMetaData searchable(ISearchService<?> service, Predicate<Object> isTheSystem)
			throws Exception {
		SearchableSystemMetaData found = service.getSearchableSystems().stream()
				.filter(m -> isTheSystem.test(m.getSystemConfigurationReference())).findFirst().orElse(null);
		assertNotNull(found, "The system must be among the searchable systems of " + service.getId());
		return found;
	}

	/** The first result whose title holds the text. */
	static SearchResult withTitle(List<SearchResult> results, String title) {
		return results.stream()
				.filter(r -> r.getResultReference() != null && r.getResultReference().getTitle() != null
						&& r.getResultReference().getTitle().contains(title))
				.findFirst().orElseThrow(() -> new AssertionError("No search result titled " + title + ": "
						+ titles(results)));
	}

	/** The first child whose id starts with the prefix. */
	static SearchResult childWithId(SearchResult result, String idPrefix) {
		return result.getChilds().stream().filter(c -> c.getId() != null && c.getId().startsWith(idPrefix))
				.findFirst().orElseThrow(() -> new AssertionError(
						"No child " + idPrefix + "* of " + result.getId() + ": " + ids(result.getChilds())));
	}

	/** The titles of the results, for the failure messages. */
	static List<String> titles(List<SearchResult> results) {
		return results.stream().map(r -> r.getResultReference() != null ? r.getResultReference().getTitle() : null)
				.map(String::valueOf).toList();
	}

	static List<String> ids(List<SearchResult> results) {
		return results.stream().map(SearchResult::getId).filter(Objects::nonNull).toList();
	}

	/**
	 * The text the chat agents read of a result: the result chunked by the chunking
	 * service, as the search tools load what they found. Every chunk in error fails.
	 */
	static String chunked(IDocumentsChunkService chunkingService, SearchResult result) {
		ChunkingParams params = SearchResultsChunker.buildChunkingParams(4 * SearchResultsChunker.LLM_CHUNK_TOKENS, 4,
				List.of());
		String session = chunkingService.createChunkingSession("live-search-check:" + UUID.randomUUID());
		List<IDocumentChunkWithRef> chunks = chunkingService.streamChunks(result, params, session).collectList()
				.block(Duration.ofMinutes(2));
		assertNotNull(chunks, "The chunking of " + result.getId() + " must end");
		List<String> errors = chunks.stream().filter(IDocumentChunkWithRef::isErrorState)
				.map(c -> String.valueOf(c.getErrorMessage())).toList();
		if (!errors.isEmpty()) {
			throw new AssertionError("The chunking of " + result.getId() + " failed: " + errors);
		}
		StringBuilder text = new StringBuilder();
		chunks.stream().filter(c -> c.getChunk() != null && c.getChunk().getChunkData() != null)
				.forEach(c -> text.append(c.getChunk().getChunkData()).append('\n'));
		return text.toString();
	}

	/**
	 * What a result holds is read by the chat with it: an address (a code) of its own,
	 * else the search tools take it for the result and leave it unread, and its content
	 * read through the chunking service.
	 */
	static void assertReadAlongWith(IDocumentsChunkService chunkingService, SearchResult holder, SearchResult held,
			String expected) {
		if (holder.getCode().equals(held.getCode())) {
			throw new AssertionError(held.getId() + " has the code of " + holder.getId() + ": " + held.getCode());
		}
		String read = chunked(chunkingService, held);
		if (!read.contains(expected)) {
			throw new AssertionError("The chat reads " + held.getId() + " of " + holder.getId() + ": \"" + read + "\"");
		}
	}

	/** What the result streams, read as UTF-8 text. */
	static String load(ISearchService<?> service, SearchResult result) throws Exception {
		TypedInputStream content = service.loadSearchResult(result);
		assertNotNull(content, "The search result " + result.getId() + " must be loadable");
		try (InputStream in = content.getInputStream()) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8);
		}
	}
}
