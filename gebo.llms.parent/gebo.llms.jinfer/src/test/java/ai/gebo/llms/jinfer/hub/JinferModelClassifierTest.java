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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.ApplicationEventPublisher;

import com.qxotic.format.gguf.Builder;
import com.qxotic.format.gguf.GGUF;

import ai.gebo.llms.jinfer.config.JinferProperties;
import ai.gebo.llms.jinfer.hub.model.JinferDownloadStatus;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * The kind of a GGUF file from its header, through the jinfer ports on the classpath: the headers
 * are those of the catalog's models as Hugging Face serves them (read remotely, 2026-12-02).
 */
class JinferModelClassifierTest {
	private final JinferModelClassifier classifier = new JinferModelClassifier();

	private static GGUF header(String architecture, Map<String, Object> keys) {
		final Builder builder = Builder.newBuilder().putString("general.architecture", architecture);
		keys.forEach((key, value) -> {
			if (value instanceof String s) {
				builder.putString(key, s);
			} else if (value instanceof Boolean b) {
				builder.putBoolean(key, b);
			} else {
				builder.putUnsignedInteger(key, (Integer) value);
			}
		});
		return builder.build();
	}

	private JinferModelKind kindOf(String architecture, Map<String, Object> keys) {
		return classifier.classify(header(architecture, keys)).evident();
	}

	@Test
	void theCatalogModelsAreTold() {
		assertEquals(JinferModelKind.EMBEDDING, kindOf("qwen3",
				Map.of("general.name", "Qwen3 Embedding 0.6b", "qwen3.pooling_type", 3)));
		assertEquals(JinferModelKind.RANKER, kindOf("qwen3", Map.of("general.name", "Qwen3 Reranker 0.6B")));
		assertEquals(JinferModelKind.DECISION, kindOf("lfm3",
				Map.of("general.name", "D1 2B", "lfm3.attention.causal", false, "lfm3.decision.type", "lfm3-d1")));
		assertEquals(JinferModelKind.CHAT, kindOf("lfm2", Map.of("general.name", "LFM2.5 1.2B Instruct")));
		assertEquals(JinferModelKind.TEXT_TO_SPEECH, kindOf("inflect-v2", Map.of()));
		assertEquals(JinferModelKind.TRANSCRIPT, kindOf("parakeet", Map.of("general.name", "nvidia/parakeet-ctc-0.6b")));
	}

	@Test
	void aLanguageModelWithoutDecisionKeyIsNotADecisionModel() {
		assertEquals(JinferModelKind.CHAT, kindOf("lfm3", Map.of("general.name", "LFM3 chat")));
	}

	@Test
	void aHeaderThatDoesNotProveAKindMovesNothing() {
		// a projector, or any architecture no port loads
		final JinferModelClassifier.Classification projector = classifier.classify(header("clip", Map.of()));
		assertNull(projector.evident());
		assertTrue(projector.possible().isEmpty());
		// no architecture at all
		assertNull(classifier.classify(Builder.newBuilder().putString("general.name", "nameless").build()).evident());
	}

	@Test
	void aDownloadOfAnotherKindIsMovedToItsFolder(@TempDir Path area) throws Exception {
		final JinferProperties properties = new JinferProperties();
		properties.setOffline(true);
		final JinferModelStoreService store = new JinferModelStoreService(properties, area);
		// a chat model downloaded from the embedding editor, through a quant selector
		final Path repo = Files.createDirectories(area.resolve("embedding-models/hf.co/owner/Chat-GGUF"));
		final Path model = repo.resolve("chat-q8_0.gguf");
		GGUF.write(header("lfm2", Map.of("general.name", "a chat model")), model);
		Files.createDirectories(repo.resolve("quants"));
		Files.writeString(repo.resolve("quants/q8_0"), "chat-q8_0.gguf");
		Files.writeString(repo.resolve("lexicon.bin"), "not a model");
		final String ref = "hf.co/owner/Chat-GGUF/chat-q8_0.gguf";

		final JinferDownloadService downloads = new JinferDownloadService(store, classifier,
				mock(JinferHubCredentials.class), mock(ApplicationEventPublisher.class),
				mock(JinferCompanionResolver.class));
		final JinferDownloadStatus status = new JinferDownloadStatus();
		status.setKind(JinferModelKind.EMBEDDING);
		status.setRef(ref);
		assertEquals(JinferModelKind.CHAT, downloads.coherentKind(status, model));

		final List<Path> moved = store.relocate(JinferModelKind.EMBEDDING, JinferModelKind.CHAT,
				List.of(ref, "hf.co/owner/Chat-GGUF/lexicon.bin"));
		assertEquals(2, moved.size(), moved.toString());
		assertTrue(store.findCached(JinferModelKind.CHAT, ref).isPresent());
		assertTrue(store.findCached(JinferModelKind.EMBEDDING, ref).isEmpty());
		assertFalse(Files.exists(model));
		assertEquals("chat-q8_0.gguf",
				Files.readString(area.resolve("chat-models/hf.co/owner/Chat-GGUF/quants/q8_0")).trim());
		assertTrue(Files.exists(area.resolve("chat-models/hf.co/owner/Chat-GGUF/lexicon.bin")));
		// the folders the move emptied are gone, the kind's folder stays
		assertFalse(Files.exists(area.resolve("embedding-models/hf.co")));
		assertTrue(Files.isDirectory(area.resolve("embedding-models")));

		// a companion alone is never moved: it has no kind of its own
		status.setKind(JinferModelKind.TEXT_TO_SPEECH);
		assertEquals(JinferModelKind.TEXT_TO_SPEECH,
				downloads.coherentKind(status, area.resolve("chat-models/hf.co/owner/Chat-GGUF/lexicon.bin")));
	}
}
