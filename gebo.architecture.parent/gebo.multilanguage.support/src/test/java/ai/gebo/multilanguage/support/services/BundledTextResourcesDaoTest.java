/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.multilanguage.support.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class BundledTextResourcesDaoTest {

	private static class Texts extends BundledTextResourcesDao {
		Texts(String mainFile, String... otherFiles) {
			super(file(mainFile), Stream.of(otherFiles).map(Texts::file).toArray(TextsFile[]::new));
		}

		private static TextsFile file(String resource) {
			return new TextsFile(resource, "sources" + resource);
		}
	}

	@Test
	void mergesTheFilesOfTheLibrariesInsideTheSameModule() {
		Map<?, ?> texts = new Texts("/bundled-texts/shared.json", "/bundled-texts/admin.json").getAllEnglishResources();
		assertEquals(Map.of("Tools", Map.of("Panel", Map.of("Title", Map.of("label", "Tools"))), "Setup", Map.of("Panel", Map.of("Title", Map.of("label", "Setup")), "Wizard",
				Map.of("Title", Map.of("label", "Wizard"))), "Chat",
				Map.of("Panel", Map.of("Title", Map.of("label", "Chat of the administration", "help", "Shared help")))), texts);
	}

	@Test
	void goesOnWithoutAnOptionalFileButNotWithoutTheMainOne() {
		assertEquals(2, new Texts("/bundled-texts/shared.json", "/bundled-texts/none.json").getAllEnglishResources().size());
		Texts noMain = new Texts("/bundled-texts/none.json");
		assertThrows(RuntimeException.class, noMain::getAllEnglishResources);
	}

}
