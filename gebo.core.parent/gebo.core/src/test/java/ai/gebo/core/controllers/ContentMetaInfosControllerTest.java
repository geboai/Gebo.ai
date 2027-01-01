/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ai.gebo.architecture.documents.access.DocumentContentStreamerException;
import ai.gebo.architecture.documents.access.IGDocumentContentStreamer;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsLookup;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.model.base.TypedInputStream;
import ai.gebo.security.services.IGSecurityService;

/** Where the text of a document shown to the user is read from. */
class ContentMetaInfosControllerTest {
	@TempDir
	Path disk;
	private final GDocumentReference document = new GDocumentReference();
	private final ContentMetaInfosController controller = new ContentMetaInfosController();

	@BeforeEach
	void aDocument() {
		document.setCode("kb/crane.txt");
		document.setProjectEndpointReference(new GObjectRef<GProjectEndpoint>());
		controller.documentsLookup = mock(IGDocumentsLookup.class);
		controller.securityService = mock(IGSecurityService.class);
		controller.contentStreamer = mock(IGDocumentContentStreamer.class);
		when(controller.documentsLookup.findByCode("kb/crane.txt")).thenReturn(Optional.of(document));
		when(controller.securityService.isCanReadContent(any())).thenReturn(true);
	}

	@Test
	void aFileOfThisDiskIsReadHere() throws Exception {
		document.setAbsolutePath(Files.writeString(disk.resolve("crane.txt"), "from the disk").toString());

		assertThat(controller.getContentObject("kb/crane.txt").content).contains("from the disk");
		verifyNoInteractions(controller.contentStreamer);
	}

	@Test
	void aFileOfAnotherServiceIsAskedToItsSource() throws Exception {
		document.setAbsolutePath(disk.resolve("elsewhere.txt").toString());
		when(controller.contentStreamer.streamContent(StreamingPurpose.SERVING, document)).thenReturn(TypedInputStream
				.of(new ByteArrayInputStream("from its source".getBytes(StandardCharsets.UTF_8)), "text/plain", ".txt"));

		assertThat(controller.getContentObject("kb/crane.txt").content).contains("from its source");
	}

	@Test
	void aSourceThatCannotBeReadGivesNoContent() throws Exception {
		when(controller.contentStreamer.streamContent(StreamingPurpose.SERVING, document))
				.thenThrow(mock(DocumentContentStreamerException.class));

		assertThat(controller.getContentObject("kb/crane.txt")).isNull();
	}

	@Test
	void whoMayNotReadTheDocumentGetsNothing() throws Exception {
		when(controller.securityService.isCanReadContent(any())).thenReturn(false);

		assertThat(controller.getContentObject("kb/crane.txt")).isNull();
		verifyNoInteractions(controller.contentStreamer);
	}
}
