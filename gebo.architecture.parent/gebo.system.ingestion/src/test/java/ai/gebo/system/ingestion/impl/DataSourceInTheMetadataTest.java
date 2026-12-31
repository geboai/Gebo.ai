/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.system.ingestion.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;

import java.util.Map;

import org.junit.jupiter.api.Test;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.system.ingestion.IGLanguageDetector;

/** Pins that what is ingested tells its data source, by class name and code together. */
class DataSourceInTheMetadataTest {
	private final GDocumentReferenceIngestionHandlerImpl handler = new GDocumentReferenceIngestionHandlerImpl(
			mock(SpecializedHandlerRepositoryPattern.class), mock(IGLanguageDetector.class));

	private Map<String, Object> metadata(String className, String code) {
		final GDocumentReference document = new GDocumentReference();
		document.setCode("kb/project/ds-1/a.pdf");
		final GObjectRef<GProjectEndpoint> dataSource = new GObjectRef<>();
		dataSource.setClassName(className);
		dataSource.setCode(code);
		document.setProjectEndpointReference(dataSource);
		return handler.manageMetaInfo(document);
	}

	@Test
	void theDataSourceIsWritten() {
		final Map<String, Object> metadata = metadata("a.b.JiraEndpoint", "ds-1");

		assertEquals("a.b.JiraEndpoint", metadata.get(DocumentMetaInfos.PROJECT_ENDPOINT_CLASS));
		assertEquals("ds-1", metadata.get(DocumentMetaInfos.PROJECT_ENDPOINT_CODE));
	}

	@Test
	void aDocumentOfNoDataSourceTellsNone() {
		final Map<String, Object> none = handler.manageMetaInfo(new GDocumentReference());
		final Map<String, Object> incomplete = metadata(null, "ds-1");

		for (Map<String, Object> metadata : java.util.List.of(none, incomplete)) {
			assertFalse(metadata.containsKey(DocumentMetaInfos.PROJECT_ENDPOINT_CLASS));
			assertFalse(metadata.containsKey(DocumentMetaInfos.PROJECT_ENDPOINT_CODE));
		}
	}
}
