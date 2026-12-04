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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.qxotic.format.gguf.Builder;
import com.qxotic.format.gguf.GGUF;

import ai.gebo.llms.jinfer.config.JinferProperties;
import ai.gebo.llms.jinfer.hub.model.JinferModelCompanion;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * The companion files of a model found without anybody naming them: the file lists are those of
 * the repositories on Hugging Face (read 2026-12-03).
 */
class JinferCompanionResolverTest {

	@Test
	void theProjectorOfTheModelsQuantizationIsTaken() {
		final List<String> vl = List.of("LFM2.5-VL-3B-F16.gguf", "LFM2.5-VL-3B-Q4_0.gguf", "LFM2.5-VL-3B-Q8_0.gguf",
				"mmproj-LFM2.5-VL-3B-F16.gguf", "mmproj-LFM2.5-VL-3B-Q8_0.gguf", "README.md");
		assertEquals(List.of("mmproj-LFM2.5-VL-3B-Q8_0.gguf", "mmproj-LFM2.5-VL-3B-F16.gguf"),
				JinferCompanionResolver.candidates("mmproj", "LFM2.5-VL-3B-Q8_0.gguf", vl));
		// a quantization no projector shares: F16 first, then BF16, then F32
		final List<String> gemma = List.of("gemma-4-E2B-it-Q8_0.gguf", "mmproj-BF16.gguf", "mmproj-F32.gguf",
				"mmproj-F16.gguf");
		assertEquals(List.of("mmproj-F16.gguf", "mmproj-BF16.gguf", "mmproj-F32.gguf"),
				JinferCompanionResolver.candidates("mmproj", "gemma-4-E2B-it-Q8_0.gguf", gemma));
	}

	@Test
	void aLexiconAndTheVoicesAreFound() {
		final List<String> inflect = List.of("inflect_nano_v2_f16.gguf", "inflect_nano_v2_q4_0.gguf",
				"inflect_nano_v2_q8_0.gguf", "lexicon.bin", "samples/a.wav");
		assertEquals(List.of("lexicon.bin"),
				JinferCompanionResolver.candidates("lexicon", "inflect_nano_v2_q8_0.gguf", inflect));
		final List<String> kokoro = List.of("kokoro-82m-f16.gguf", "kokoro-82m-q8_0.gguf", "voices/README.md",
				"voices/kokoro-voice-af_heart.gguf", "voices/kokoro-voice-af_alloy.gguf");
		assertEquals(List.of("voices/kokoro-voice-af_alloy.gguf", "voices/kokoro-voice-af_heart.gguf"),
				JinferCompanionResolver.candidates("voice", "kokoro-82m-q8_0.gguf", kokoro));
		assertEquals("q8_0", JinferCompanionResolver.quantOf("inflect_nano_v2_q8_0.gguf"));
		assertEquals("q4_k_m", JinferCompanionResolver.quantOf("owner/Model-Q4_K_M.gguf"));
		assertEquals("f16", JinferCompanionResolver.quantOf("mmproj-F16.gguf"));
	}

	@Test
	void jinferDeclaresTheCompanionsOfItsPorts(@TempDir Path dir) throws IOException {
		final JinferCompanionResolver resolver = new JinferCompanionResolver(store(dir));
		final Path lfm2 = dir.resolve("lfm2.gguf");
		GGUF.write(Builder.newBuilder().putString("general.architecture", "lfm2").build(), lfm2);
		assertEquals(Map.of("media", "mmproj"), resolver.declaredCompanions(lfm2));
		final Path projector = dir.resolve("mmproj.gguf");
		GGUF.write(Builder.newBuilder().putString("general.name", "a projector").build(), projector);
		assertTrue(resolver.declaredCompanions(projector).isEmpty());
	}

	@Test
	void theCompanionsAreFoundNextToTheModel(@TempDir Path area) throws IOException {
		final JinferModelStoreService store = store(area);
		final Path repo = Files.createDirectories(area.resolve("chat-models/hf.co/LiquidAI/LFM2.5-VL-3B-GGUF"));
		final Path model = file(repo.resolve("LFM2.5-VL-3B-Q8_0.gguf"));
		file(repo.resolve("mmproj-LFM2.5-VL-3B-F16.gguf"));
		final Path projector = file(repo.resolve("mmproj-LFM2.5-VL-3B-Q8_0.gguf"));
		final JinferCompanionResolver resolver = new JinferCompanionResolver(store,
				path -> path.getFileName().toString().startsWith("mmproj") ? Map.of() : Map.of("media", "mmproj"));

		assertEquals(Map.of("media", projector), resolver.localCompanions(JinferModelKind.CHAT, model, Set.of()));
		// a companion the configuration names is not looked for
		assertTrue(resolver.localCompanions(JinferModelKind.CHAT, model, Set.of("media")).isEmpty());

		final List<JinferModelCompanion> described = resolver.describe(JinferModelKind.CHAT, model, Map.of());
		assertEquals(1, described.size());
		assertEquals("LiquidAI/LFM2.5-VL-3B-GGUF/mmproj-LFM2.5-VL-3B-Q8_0.gguf", described.get(0).getRef());
		assertEquals(2, described.get(0).getCandidates().size());
		assertTrue(described.get(0).getDownloaded());
		assertFalse(described.get(0).getDeclared());
		assertFalse(described.get(0).getChoosable());
	}

	@Test
	void theVoicesAreChosenAndAreNoModels(@TempDir Path area) throws IOException {
		final JinferModelStoreService store = store(area);
		final Path repo = Files.createDirectories(area.resolve("text-to-speech-models/hf.co/simonfxr/kokoro.cpp-GGUF"));
		final Path model = file(repo.resolve("kokoro-82m-q8_0.gguf"));
		final Path alloy = file(Files.createDirectories(repo.resolve("voices")).resolve("kokoro-voice-af_alloy.gguf"));
		final Path heart = file(repo.resolve("voices/kokoro-voice-af_heart.gguf"));
		final JinferCompanionResolver resolver = new JinferCompanionResolver(store,
				path -> path.getFileName().toString().contains("voice") ? Map.of() : Map.of("voice", "voice"));

		assertEquals(Map.of("voice", alloy), resolver.localCompanions(JinferModelKind.TEXT_TO_SPEECH, model, Set.of()));
		final String chosen = "simonfxr/kokoro.cpp-GGUF/voices/kokoro-voice-af_heart.gguf";
		final JinferModelCompanion voice = resolver
				.describe(JinferModelKind.TEXT_TO_SPEECH, model, Map.of("voice", chosen)).get(0);
		assertEquals(chosen, voice.getRef());
		assertTrue(voice.getChoosable());
		assertTrue(voice.getDeclared());
		assertEquals(2, voice.getCandidates().size());
		assertEquals(heart, store.findCached(JinferModelKind.TEXT_TO_SPEECH, chosen).orElseThrow());

		assertTrue(resolver.isCompanionFile(JinferModelKind.TEXT_TO_SPEECH, alloy));
		assertFalse(resolver.isCompanionFile(JinferModelKind.TEXT_TO_SPEECH, model));
	}

	@Test
	void theRepositoryGivesTheFilesToDownload(@TempDir Path area) throws IOException {
		final JinferModelStoreService store = store(area);
		final Path repo = Files.createDirectories(area.resolve("text-to-speech-models/hf.co/remixerdec/Inflect-Nano-v2-GGUF"));
		final Path model = file(repo.resolve("inflect_nano_v2_q8_0.gguf"));
		final JinferCompanionResolver resolver = new JinferCompanionResolver(store, path -> Map.of("lexicon", "lexicon")) {
			@Override
			List<RepositoryFile> repositoryFiles(String modelRef, String token) {
				return List.of(new RepositoryFile("inflect_nano_v2_q4_0.gguf", 2_400_000),
						new RepositoryFile("inflect_nano_v2_q8_0.gguf", 4_100_000), new RepositoryFile("lexicon.bin", 900_000));
			}
		};
		final String ref = "remixerdec/Inflect-Nano-v2-GGUF/inflect_nano_v2_q8_0.gguf";
		final List<JinferCompanionResolver.RepositoryFile> wanted = resolver
				.remoteCompanions(JinferModelKind.TEXT_TO_SPEECH, ref, model, Set.of(), null);
		assertEquals(List.of(new JinferCompanionResolver.RepositoryFile("lexicon.bin", 900_000)), wanted);
		assertEquals("remixerdec/Inflect-Nano-v2-GGUF/lexicon.bin",
				resolver.refOf(JinferModelKind.TEXT_TO_SPEECH, model, "lexicon.bin"));
		// the catalog names the lexicon: nothing more to download
		assertTrue(resolver.remoteCompanions(JinferModelKind.TEXT_TO_SPEECH, ref, model, Set.of("lexicon"), null)
				.isEmpty());
	}

	private static JinferModelStoreService store(Path area) {
		final JinferProperties properties = new JinferProperties();
		properties.setOffline(true);
		return new JinferModelStoreService(properties, area);
	}

	private static Path file(Path path) throws IOException {
		Files.writeString(path, "weights");
		return path;
	}
}
