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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;

import ai.gebo.multilanguage.support.config.RCFolderConfig;
import ai.gebo.multilanguage.support.controller.UITextResourcesController;
import ai.gebo.multilanguage.support.model.UIExistingText;
import ai.gebo.multilanguage.support.repository.UIExistingTextRepository;
import ai.gebo.multilanguage.support.services.BundledTextResourcesDao.TextsFile;
import tools.jackson.databind.ObjectMapper;

/** The download of the texts: each in the file of its UI library. Shared has Setup and Chat, admin too. */
class UIExistingTextServiceTest {
	private static final String SHARED = "shared-ui/en.json";
	private static final String ADMIN = "admin-ui/en.json";

	private static class Texts extends BundledTextResourcesDao {
		Texts() {
			super(new TextsFile("/bundled-texts/shared.json", SHARED), new TextsFile("/bundled-texts/admin.json", ADMIN));
		}
	}

	private static UIExistingTextService service(IExistingBundledTextResourcesDao dao, UIExistingText... recorded) {
		UIExistingTextRepository repository = mock(UIExistingTextRepository.class);
		when(repository.findAll()).thenReturn(List.of(recorded));
		return new UIExistingTextService(dao, repository);
	}

	private static UIExistingText text(String module, String entity, String component, String field, String value) {
		UIExistingText text = new UIExistingText();
		text.setModuleId(module);
		text.setEntityId(entity);
		text.setComponentId(component);
		text.setFieldId(field);
		text.setText(value);
		return text;
	}

	private static Object at(Map<?, ?> texts, String... path) {
		Object node = texts;
		for (String key : path)
			node = node instanceof Map<?, ?> map ? map.get(key) : null;
		return node;
	}

	@Test
	void nothingRecordedGivesTheFilesBack() {
		assertEquals(new Texts().getEnglishResourcesBySource(), service(new Texts()).getCurrentLanguageResourcesBySource());
	}

	@Test
	void aRecordedTextGoesToTheFileOfItsComponentEntityOrModule() {
		LinkedHashMap<String, LinkedHashMap<String, Object>> files = service(new Texts(),
				text("Setup", "Panel", "Title", "label", "Changed"), text("Setup", "Wizard", "NewButton", "label", "Go"),
				text("Tools", "NewScreen", "Title", "label", "A screen")).getCurrentLanguageResourcesBySource();
		assertEquals(List.of(SHARED, ADMIN), List.copyOf(files.keySet()));
		assertEquals("Changed", at(files.get(SHARED), "Setup", "Panel", "Title", "label"));
		assertEquals("Go", at(files.get(ADMIN), "Setup", "Wizard", "NewButton", "label"));
		assertEquals(null, at(files.get(SHARED), "Setup", "Wizard"));
		assertEquals("A screen", at(files.get(ADMIN), "Tools", "NewScreen", "Title", "label"));
	}

	@Test
	void aTextWhoseFileIsNotKnownIsKeptApart() {
		LinkedHashMap<String, LinkedHashMap<String, Object>> files = service(new Texts(),
				text("Brand", "New", "Title", "label", "New module"), text("Brand", "New", "Title", "help", "Its help"),
				text("Setup", "NewScreen", "Title", "label", "In a module of both")).getCurrentLanguageResourcesBySource();
		Map<String, Object> unassigned = files.get(UIExistingTextService.UNASSIGNED_FILE);
		assertEquals(Map.of("label", "New module", "help", "Its help"), at(unassigned, "Brand", "New", "Title"));
		assertEquals("In a module of both", at(unassigned, "Setup", "NewScreen", "Title", "label"));
		assertEquals(null, at(files.get(SHARED), "Setup", "NewScreen"));
		assertEquals(null, at(files.get(ADMIN), "Setup", "NewScreen"));
	}

	@Test
	void anApplicationWithASingleFileHasItInTheArchive() {
		IExistingBundledTextResourcesDao single = () -> new Texts().getAllEnglishResources();
		assertEquals(List.of("en.json"), List.copyOf(service(single).getCurrentLanguageResourcesBySource().keySet()));
	}

	@Test
	void theDownloadIsAZipOfTheFiles() throws IOException {
		RCFolderConfig config = new RCFolderConfig();
		config.setLiveRecording(true);
		UIExistingTextService service = service(new Texts(), text("Brand", "New", "Title", "label", "Perché no"));
		ResponseEntity<Resource> answer = new UITextResourcesController(config, service).getI18n();
		assertEquals("application/zip", answer.getHeaders().getContentType().toString());
		assertEquals("language-files.zip", answer.getHeaders().getContentDisposition().getFilename());
		LinkedHashMap<String, Object> unzipped = new LinkedHashMap<>();
		try (ZipInputStream zip = new ZipInputStream(answer.getBody().getInputStream())) {
			for (ZipEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry())
				unzipped.put(entry.getName(), new ObjectMapper().readValue(zip.readAllBytes(), LinkedHashMap.class));
		}
		assertEquals(service.getCurrentLanguageResourcesBySource(), unzipped);
		assertEquals(List.of(SHARED, ADMIN, UIExistingTextService.UNASSIGNED_FILE), List.copyOf(unzipped.keySet()));
	}

}
