/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.architecture.rag.support.layer.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.HashMap;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentCacheItem;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentReferenceItem;
import ai.gebo.architecture.rag.support.layer.repository.RagDocumentCacheItemRepository;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;

/** The text of the whole documents given to a chat. */
class AIDocumentsCacheServiceTest {

	/**
	 * In the microservices the data source of a document is a record, and a class, that
	 * only its content service has.
	 */
	@Test
	void theDataSourceOfADocumentIsNotRead() throws Exception {
		final IGPersistentObjectManager persistentObjects = mock(IGPersistentObjectManager.class);
		final RagDocumentCacheItemRepository cached = mock(RagDocumentCacheItemRepository.class);
		final AIDocumentCacheItem item = new AIDocumentCacheItem();
		item.setText("The harbour crane");
		item.setMetaData(new HashMap<>());
		item.setDateModified(new Date(2000));
		when(cached.findById("kb/crane.txt")).thenReturn(Optional.of(item));
		final GDocumentReference document = new GDocumentReference();
		document.setCode("kb/crane.txt");
		document.setModificationDate(new Date(1000));
		final GObjectRef<GProjectEndpoint> dataSource = new GObjectRef<>();
		dataSource.setClassName("ai.gebo.only.in.the.content.Service");
		dataSource.setCode("folder");
		document.setProjectEndpointReference(dataSource);

		final AIDocumentReferenceItem read = new AIDocumentsCacheService(persistentObjects, null, cached, null, null,
				null).retrieve(document);

		assertThat(read.getFragments()).hasSize(1);
		verifyNoInteractions(persistentObjects);
	}
}
