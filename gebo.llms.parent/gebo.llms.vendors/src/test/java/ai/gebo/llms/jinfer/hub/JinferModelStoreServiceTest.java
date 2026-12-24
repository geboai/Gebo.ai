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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.qxotic.jinfer.hub.ModelStore;

import ai.gebo.llms.jinfer.config.JinferProperties;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/** The models area keeps each kind's files in its own folder and lists what jinfer leaves out. */
class JinferModelStoreServiceTest {

	private static JinferModelStoreService service(Path area) {
		final JinferProperties properties = new JinferProperties();
		properties.setOffline(true);
		return new JinferModelStoreService(properties, area);
	}

	@Test
	void eachKindHasItsFolder(@TempDir Path area) {
		final JinferModelStoreService service = service(area);
		assertEquals(area.resolve("chat-models").toAbsolutePath().normalize(), service.root(JinferModelKind.CHAT));
		assertEquals(area.resolve("text-to-speech-models").toAbsolutePath().normalize(),
				service.root(JinferModelKind.TEXT_TO_SPEECH));
		assertEquals(area.toAbsolutePath().normalize().toString(), service.runtimeInfo().getModelsDirectory());
	}

	@Test
	void aFileIsFoundOnlyInTheFolderOfItsKind(@TempDir Path area) throws Exception {
		final Path repo = Files.createDirectories(area.resolve("chat-models/hf.co/owner/Model-GGUF"));
		Files.write(repo.resolve("model-q4_0.gguf"), new byte[] { 1, 2, 3 });
		final JinferModelStoreService service = service(area);
		final String ref = "hf.co/owner/Model-GGUF/model-q4_0.gguf";
		assertTrue(service.findCached(JinferModelKind.CHAT, ref).isPresent());
		assertTrue(service.findCached(JinferModelKind.EMBEDDING, ref).isEmpty());
		assertTrue(service.cached(JinferModelKind.EMBEDDING).stream().noneMatch(c -> c.ref().equals(ref)));
		// a file named by its path outside the folder of the kind is not served
		final Path outside = Files.write(area.resolve("stray.gguf"), new byte[] { 1 });
		assertTrue(service.findCached(JinferModelKind.CHAT, outside.toString()).isEmpty());
	}

	@Test
	void binCompanionsAreListedByTheirReference(@TempDir Path area) throws Exception {
		final Path root = area.resolve("text-to-speech-models");
		final Path repo = Files.createDirectories(root.resolve("hf.co/owner/Model-GGUF"));
		Files.write(repo.resolve("model-q4_0.gguf"), new byte[] { 1, 2, 3 });
		Files.write(repo.resolve("lexicon.bin"), new byte[] { 1, 2, 3, 4, 5 });
		// a file outside any repository has no reference of its own
		Files.write(root.resolve("stray.bin"), new byte[] { 1 });
		final JinferModelStoreService service = service(area);

		final Map<String, Long> listed = service.cached(JinferModelKind.TEXT_TO_SPEECH).stream()
				.collect(Collectors.toMap(ModelStore.Cached::ref, ModelStore.Cached::sizeBytes, (a, b) -> a));
		assertTrue(listed.containsKey("hf.co/owner/Model-GGUF/model-q4_0.gguf"), listed.toString());
		assertEquals(5L, listed.get("hf.co/owner/Model-GGUF/lexicon.bin"), listed.toString());
		final List<String> stray = listed.keySet().stream().filter(r -> r.contains("stray")).toList();
		assertTrue(stray.isEmpty(), stray.toString());

		// a listed companion is removed from its kind's folder, and only from there
		assertFalse(service.remove(JinferModelKind.CHAT, "hf.co/owner/Model-GGUF/lexicon.bin"));
		assertTrue(Files.exists(repo.resolve("lexicon.bin")));
		assertTrue(service.remove(JinferModelKind.TEXT_TO_SPEECH, "hf.co/owner/Model-GGUF/lexicon.bin"));
		assertFalse(Files.exists(repo.resolve("lexicon.bin")));
	}
}
