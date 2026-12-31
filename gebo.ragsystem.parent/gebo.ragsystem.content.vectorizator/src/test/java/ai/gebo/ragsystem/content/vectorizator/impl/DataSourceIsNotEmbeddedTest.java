/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.content.vectorizator.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;

import ai.gebo.model.DocumentMetaInfos;

/**
 * Pins that the data source written with each vector serves to find it only: the text
 * embedded is the one of a vector without it, the metadata stored keeps it.
 */
class DataSourceIsNotEmbeddedTest {

	private static Document chunk(Map<String, Object> dataSource) {
		final Map<String, Object> metadata = new HashMap<>(Map.of(DocumentMetaInfos.TITLE, "Title"));
		metadata.putAll(dataSource);
		return new Document("id", "the text", metadata);
	}

	@Test
	void theTextEmbeddedIsTheSameWithAndWithoutTheDataSource() {
		final Document with = chunk(Map.of(DocumentMetaInfos.PROJECT_ENDPOINT_CLASS, "a.b.JiraEndpoint",
				DocumentMetaInfos.PROJECT_ENDPOINT_CODE, "ds-1"));
		final Document without = chunk(Map.of());
		// as embedded before the data source was recorded: Spring AI's own format
		final Document before = chunk(Map.of(DocumentMetaInfos.EMBED_TYPE, "DOCUMENT"));

		DocumentIdentityVectors.markContents(List.of(with, without));

		assertEquals(before.getFormattedContent(MetadataMode.EMBED), without.getFormattedContent(MetadataMode.EMBED));
		assertEquals(without.getFormattedContent(MetadataMode.EMBED), with.getFormattedContent(MetadataMode.EMBED));
		assertTrue(with.getFormattedContent(MetadataMode.EMBED).contains("Title"), "the other metadata are embedded");
		assertEquals("ds-1", with.getMetadata().get(DocumentMetaInfos.PROJECT_ENDPOINT_CODE));
	}

	@Test
	void theFileNameVectorCarriesTheDataSourceToo() {
		final Document contents = chunk(Map.of(DocumentMetaInfos.PROJECT_ENDPOINT_CLASS, "a.b.JiraEndpoint",
				DocumentMetaInfos.PROJECT_ENDPOINT_CODE, "ds-1"));

		final Document fileName = DocumentIdentityVectors.of("report.pdf", List.of(contents)).fileName();

		assertEquals("a.b.JiraEndpoint", fileName.getMetadata().get(DocumentMetaInfos.PROJECT_ENDPOINT_CLASS));
		assertEquals("ds-1", fileName.getMetadata().get(DocumentMetaInfos.PROJECT_ENDPOINT_CODE));
	}
}
