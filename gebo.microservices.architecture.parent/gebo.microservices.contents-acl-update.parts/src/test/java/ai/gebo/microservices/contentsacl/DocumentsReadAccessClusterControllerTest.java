/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.contentsacl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.knowledgebase.repositories.access.IGDocumentsReadAccess;
import ai.gebo.microservices.cluster.GeboClusterParticipants;

/** What a content service answers about its documents, and to whom. */
class DocumentsReadAccessClusterControllerTest {
	private static final String URL = "/api/cluster/DocumentsReadAccessController/findReadableDocuments";
	private static final String QUERY = "{\"documentCodes\":[\"a\",\"b\"],\"readerAliases\":[3,7]}";
	private final IGDocumentsReadAccess access = mock(IGDocumentsReadAccess.class);
	private final GeboClusterParticipants participants = mock(GeboClusterParticipants.class);
	private final MockMvc mvc = MockMvcBuilders
			.standaloneSetup(new DocumentsReadAccessClusterController(access, participants)).build();

	@Test
	void theReadableDocumentsAreTold() throws Exception {
		when(participants.isParticipantAddress(any())).thenReturn(true);
		when(access.readable(List.of("a", "b"), List.of(3, 7))).thenReturn(Set.of("b"));

		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(QUERY)).andExpect(status().isOk())
				.andExpect(content().json("[\"b\"]"));
	}

	@Test
	void whoIsNotInTheClusterIsNotAnswered() throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(QUERY)).andExpect(status().isForbidden());

		verifyNoInteractions(access);
	}
}
