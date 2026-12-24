/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.mistralai.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.models.metainfos.GProviderModelsLibrary;
import ai.gebo.llms.mistralai.config.MistralModelsLibrary;
import ai.gebo.llms.models.metainfos.config.ModelsLibraryConfig;
import ai.gebo.llms.models.metainfos.impl.GModelsLibraryDaoImpl;

/** Pins the Mistral segment of the models library this module ships. */
class MistralModelsLibrarySegmentTest {

	/**
	 * The system architect role is for the models the library flags as fit for it:
	 * the GLM 5 models served here (a million tokens of context) but their flash variant,
	 * which is not a frontier model, and no other model.
	 */
	@Test
	void onlyTheGlm5ModelsAreFitForTheArchitectRole() throws Exception {
		GModelsLibraryDaoImpl library = new GModelsLibraryDaoImpl(new ModelsLibraryConfig(),
				List.of(GProviderModelsLibrary.load(MistralModelsLibrary.YML, MistralModelsLibrary.PREFIX, MistralModelsLibrary.class)));

		for (String id : List.of("zai-glm-5-3", "zai-glm-5")) {
			org.junit.jupiter.api.Assertions.assertTrue(library.isArchitectModel("mistralai", id), id);
		}
		for (String id : List.of("zai-glm-5-3-flash", "zai-glm-latest", "mistral-large-4-0", "mistral-small-latest", "ministral-8b-latest")) {
			org.junit.jupiter.api.Assertions.assertFalse(library.isArchitectModel("mistralai", id), id);
		}
	}

	@Test
	void theMistralSegmentCarriesTheDocumentedEfforts() throws Exception {
		GModelsLibraryDaoImpl library = new GModelsLibraryDaoImpl(new ModelsLibraryConfig(),
				List.of(GProviderModelsLibrary.load(MistralModelsLibrary.YML, MistralModelsLibrary.PREFIX, MistralModelsLibrary.class)));

		assertTrue(library.findParameterRules("mistralai", "mistral-small-latest").acceptsEffort("high"));
		assertFalse(library.findParameterRules("mistralai", "zai-glm-5-3").acceptsEffort("none"));
		assertNull(library.findParameterRules("mistralai", "ministral-8b-latest"), "undocumented: no rule");

		// the vision page's models take images, Codestral text and code only
		assertEquals(java.util.List.of(ai.gebo.llms.abstraction.layer.model.GModelInputModality.TEXT,
				ai.gebo.llms.abstraction.layer.model.GModelInputModality.IMAGE),
				library.findByProviderIdAndModelId("mistralai", "ministral-8b-latest").getInputModalities());
		assertEquals(java.util.List.of(ai.gebo.llms.abstraction.layer.model.GModelInputModality.TEXT),
				library.findByProviderIdAndModelId("mistralai", "codestral-latest").getInputModalities());
		assertNull(library.findByProviderIdAndModelId("mistralai", "zai-glm-5-3").getInputModalities(),
				"its page states none");
	}
}
