/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.jinfer.config.JinferCatalog;
import ai.gebo.llms.jinfer.config.JinferProperties;
import ai.gebo.llms.jinfer.hub.model.JinferHubModel;
import ai.gebo.llms.jinfer.hub.model.JinferHubSearchPage;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * The Hugging Face search of the repositories jinfer runs as a kind, over a fake hub answering
 * each tag searched with pages of repositories: the kind rules, the merge by downloads, the pages,
 * the hour a search is kept, and the token.
 */
class JinferHubSearchServiceTest {
	private static final String BASE = "https://hub.example";
	private static final Pattern TAG = Pattern.compile("filter=gguf&filter=([^&]+)");
	private static final Pattern CURSOR = Pattern.compile("cursor=(\\d+)");

	/** A clock the tests move. */
	private static final class MovingClock extends Clock {
		Instant now = Instant.parse("2026-12-03T10:00:00Z");

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}
	}

	/** A hub answering every tag from its repositories, FETCH_SIZE at a time, with a next link while more remain. */
	private static final class FakeHub implements JinferHubSearchService.Hub {
		final Map<String, List<String>> repositories = new HashMap<>();
		final List<String> urls = new CopyOnWriteArrayList<>();
		final List<String> tokens = new CopyOnWriteArrayList<>();
		int status = 200;

		void add(String tag, String json) {
			repositories.computeIfAbsent(tag, k -> new ArrayList<>()).add(json);
		}

		@Override
		public JinferHubSearchService.Answer get(String url, String token) {
			urls.add(url);
			tokens.add(String.valueOf(token));
			if (status != 200) {
				return new JinferHubSearchService.Answer(status, "{}", null);
			}
			final Matcher tag = TAG.matcher(url);
			assertTrue(tag.find(), url);
			final List<String> all = repositories.getOrDefault(URLDecoder.decode(tag.group(1), StandardCharsets.UTF_8),
					List.of());
			final Matcher cursor = CURSOR.matcher(url);
			final int from = cursor.find() ? Integer.parseInt(cursor.group(1)) : 0;
			final int to = Math.min(all.size(), from + JinferHubSearchService.FETCH_SIZE);
			final String next = to < all.size() ? url.replaceAll("&cursor=\\d+", "") + "&cursor=" + to : null;
			return new JinferHubSearchService.Answer(200, "[" + String.join(",", all.subList(from, to)) + "]", next);
		}
	}

	private static String repo(String id, String architecture, String pipeline, long downloads, String... tags) {
		final StringBuilder tagList = new StringBuilder("\"gguf\"");
		for (String t : tags) {
			tagList.append(",\"").append(t).append('"');
		}
		return "{\"id\":\"" + id + "\",\"downloads\":" + downloads + ",\"likes\":3,\"gated\":false,\"private\":false,"
				+ "\"lastModified\":\"2026-11-01T00:00:00.000Z\","
				+ (pipeline != null ? "\"pipeline_tag\":\"" + pipeline + "\"," : "")
				+ "\"tags\":[" + tagList + "],"
				+ "\"gguf\":{\"architecture\":\"" + architecture + "\",\"total\":595778560,\"context_length\":40960}}";
	}

	private final FakeHub hub = new FakeHub();
	private final MovingClock clock = new MovingClock();
	private final JinferProperties properties = new JinferProperties();
	private final JinferCatalog catalog = new JinferCatalog();
	private final JinferHubSearchService service = new JinferHubSearchService(new JinferModelClassifier(), properties,
			catalog, hub, BASE, clock, () -> null);

	@Test
	void onlyRepositoriesJinferRunsAsTheKindAreListed() {
		final JinferCatalog.JinferCatalogEntry entry = new JinferCatalog.JinferCatalogEntry();
		entry.setRef("owner/Reranker-GGUF:Q8_0");
		catalog.getModels().add(entry);
		hub.add("text-ranking", repo("owner/Reranker-GGUF", "qwen3", "text-ranking", 900, "text-ranking", "license:apache-2.0"));
		hub.add("text-ranking", repo("owner/Bert-Reranker-GGUF", "bert", "text-ranking", 800, "text-ranking"));
		// declared by a tag only, no pipeline
		hub.add("text-ranking", repo("owner/Tagged-Reranker-GGUF", "lfm2", null, 700, "text-ranking"));
		hub.add("qwen3", repo("owner/Qwen3-Chat-GGUF", "qwen3", "text-generation", 5000, "text-generation"));
		hub.add("qwen3", repo("owner/Qwen3-Untagged-GGUF", "qwen3", null, 850));
		hub.add("qwen3", repo("owner/Qwen3-Chat-Tag-GGUF", "qwen3", null, 600, "text-generation"));
		// a repository found by two searches is listed once
		hub.add("qwen3", repo("owner/Reranker-GGUF", "qwen3", "text-ranking", 900, "text-ranking"));

		final JinferHubSearchPage page = service.search(JinferModelKind.RANKER, null, 0, null);
		assertTrue(page.isSearchable());
		assertTrue(page.isReachable());
		assertFalse(page.isMore());
		assertEquals(List.of("owner/Reranker-GGUF", "owner/Qwen3-Untagged-GGUF", "owner/Tagged-Reranker-GGUF"),
				page.getModels().stream().map(JinferHubModel::getRepository).toList());
		final JinferHubModel first = page.getModels().get(0);
		assertTrue(first.isKindDeclared());
		assertEquals("text-ranking", first.getTask());
		assertEquals("apache-2.0", first.getLicense());
		assertEquals(595778560L, first.getParameters());
		assertEquals(40960L, first.getContextLength());
		assertTrue(first.isInCatalog());
		final JinferHubModel untagged = page.getModels().get(1);
		assertFalse(untagged.isKindDeclared());
		assertNull(untagged.getTask());
		assertFalse(untagged.isInCatalog());
		assertTrue(page.getModels().get(2).isKindDeclared());
		// one search per task tag of the kind and per architecture a port loads as it
		assertTrue(hub.urls.stream().anyMatch(u -> u.contains("filter=text-ranking")));
		assertTrue(hub.urls.stream().anyMatch(u -> u.contains("filter=lfm2&")));
		assertTrue(hub.urls.stream().allMatch(u -> u.startsWith(BASE + "/api/models?filter=gguf&")));
	}

	@Test
	void pagesFollowTheDownloadsAcrossTheSearches() {
		for (int i = 0; i < 60; i++) {
			hub.add("text-ranking", repo("tagged/r" + i, "qwen3", "text-ranking", 10_000 - 2 * i, "text-ranking"));
			hub.add("qwen3", repo("untagged/r" + i, "qwen3", null, 10_000 - 2 * i - 1));
		}
		final JinferHubSearchPage first = service.search(JinferModelKind.RANKER, null, 0, null);
		assertEquals(JinferHubSearchService.PAGE_SIZE, first.getModels().size());
		assertTrue(first.isMore());
		assertEquals("tagged/r0", first.getModels().get(0).getRepository());
		assertEquals("untagged/r0", first.getModels().get(1).getRepository());
		// the first page read one Hugging Face page of each search
		assertTrue(hub.urls.stream().noneMatch(u -> u.contains("cursor=")));
		final JinferHubSearchPage last = service.search(JinferModelKind.RANKER, null, 3, null);
		assertEquals(30, last.getModels().size());
		assertFalse(last.isMore());
		assertEquals("tagged/r45", last.getModels().get(0).getRepository());
		long previous = Long.MAX_VALUE;
		for (JinferHubModel model : last.getModels()) {
			assertTrue(model.getDownloads() < previous);
			previous = model.getDownloads();
		}
		assertTrue(hub.urls.stream().anyMatch(u -> u.contains("filter=text-ranking") && u.contains("cursor=50")));
		assertTrue(hub.urls.stream().anyMatch(u -> u.contains("filter=qwen3") && u.contains("cursor=50")));
		assertTrue(service.search(JinferModelKind.RANKER, null, 4, null).getModels().isEmpty());
	}

	@Test
	void aSearchIsKeptForAnHour() {
		hub.add("text-to-speech", repo("owner/kokoro-GGUF", "kokoro", "text-to-speech", 10, "text-to-speech"));
		assertEquals(1, service.search(JinferModelKind.TEXT_TO_SPEECH, "kokoro", 0, null).getModels().size());
		final int asked = hub.urls.size();
		clock.now = clock.now.plus(Duration.ofMinutes(59));
		assertEquals(1, service.search(JinferModelKind.TEXT_TO_SPEECH, " KOKORO ", 0, null).getModels().size());
		assertEquals(asked, hub.urls.size());
		clock.now = clock.now.plus(Duration.ofMinutes(2));
		service.search(JinferModelKind.TEXT_TO_SPEECH, "kokoro", 0, null);
		assertEquals(2 * asked, hub.urls.size());
		assertTrue(hub.urls.stream().allMatch(u -> u.contains("&search=kokoro")));
	}

	@Test
	void theTokenIsSentAndKeysItsOwnSearch() {
		hub.add("automatic-speech-recognition", repo("owner/parakeet", "parakeet", "automatic-speech-recognition", 10));
		service.search(JinferModelKind.TRANSCRIPT, null, 0, "hf_secret");
		assertTrue(hub.tokens.stream().allMatch("hf_secret"::equals));
		final int asked = hub.urls.size();
		service.search(JinferModelKind.TRANSCRIPT, null, 0, null);
		assertEquals(2 * asked, hub.urls.size());
		assertTrue(hub.tokens.subList(asked, hub.tokens.size()).stream().allMatch("null"::equals));
	}

	@Test
	void theNodeTokenIsSentWhenTheEditorChoseNone() {
		final JinferHubSearchService withNodeToken = new JinferHubSearchService(new JinferModelClassifier(), properties,
				catalog, hub, BASE, clock, () -> "hf_node");
		withNodeToken.search(JinferModelKind.TRANSCRIPT, null, 0, null);
		assertFalse(hub.tokens.isEmpty());
		assertTrue(hub.tokens.stream().allMatch("hf_node"::equals));
		hub.tokens.clear();
		withNodeToken.search(JinferModelKind.TRANSCRIPT, null, 0, "hf_editor");
		assertTrue(hub.tokens.stream().allMatch("hf_editor"::equals));
	}

	@Test
	void decisionModelsAreNotSearched() {
		final JinferHubSearchPage page = service.search(JinferModelKind.DECISION, null, 0, null);
		assertFalse(page.isSearchable());
		assertNotNull(page.getNote());
		assertTrue(hub.urls.isEmpty());
	}

	@Test
	void anOfflineNodeDoesNotSearch() {
		properties.setOffline(true);
		final JinferHubSearchPage page = service.search(JinferModelKind.CHAT, null, 0, null);
		assertFalse(page.isReachable());
		assertTrue(page.getModels().isEmpty());
		assertTrue(hub.urls.isEmpty());
	}

	@Test
	void aRefusedSearchIsToldAndAskedAgainNextTime() {
		hub.status = 429;
		final JinferHubSearchPage page = service.search(JinferModelKind.EMBEDDING, null, 0, null);
		assertFalse(page.isReachable());
		assertTrue(page.getNote().contains("limiting"), page.getNote());
		final int asked = hub.urls.size();
		hub.status = 200;
		hub.add("feature-extraction", repo("Qwen/Qwen3-Embedding-0.6B-GGUF", "qwen3", null, 10, "feature-extraction"));
		final JinferHubSearchPage again = service.search(JinferModelKind.EMBEDDING, null, 0, null);
		assertTrue(again.isReachable());
		assertEquals(1, again.getModels().size());
		assertTrue(again.getModels().get(0).isKindDeclared());
		assertTrue(hub.urls.size() > asked);
	}
}
