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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knowledgebase.repositories.DocumentReferenceView;
import ai.gebo.knowledgebase.repositories.access.DocumentsLookupPage;
import ai.gebo.knowledgebase.repositories.access.IGDocumentsLookup;
import ai.gebo.microservices.cluster.GeboClusterParticipants;

/** The records of its documents a content service gives, and to whom. */
class DocumentsLookupClusterControllerTest {
	private final IGDocumentsLookup documents = mock(IGDocumentsLookup.class);
	private final GeboClusterParticipants participants = mock(GeboClusterParticipants.class);
	private final MockMvc mvc = MockMvcBuilders
			.standaloneSetup(new DocumentsLookupClusterController(documents, participants)).build();

	@BeforeEach
	void aServiceOfTheCluster() {
		when(participants.isParticipantAddress(any())).thenReturn(true);
	}

	@Test
	void theRecordsCarryTheirAcl() throws Exception {
		final GDocumentReference document = new GDocumentReference();
		document.setCode("a");
		document.setAclAliases(List.of(3));
		when(documents.findByCodes(List.of("a"))).thenReturn(List.of(document));

		ask("findDocumentsByCodes", "{\"documentCodes\":[\"a\"]}").andExpect(status().isOk())
				.andExpect(content().json("[{\"code\":\"a\",\"aclAliases\":[3]}]"));
	}

	@Test
	void aPageIsTheFirstOnesInTheOrderAskedAndTheTotal() throws Exception {
		final DocumentsLookupPage.View view = new DocumentsLookupPage.View();
		view.setCode("a");
		final PageRequest first = PageRequest.of(0, 4, Sort.by(Sort.Order.desc("name")));
		when(documents.searchViewsByName(List.of("kb"), "x", List.of(3), first))
				.thenReturn(new PageImpl<>(List.<DocumentReferenceView>of(view), first, 9));

		ask("searchDocumentViewsByName",
				"{\"knowledgeBaseCodes\":[\"kb\"],\"name\":\"x\",\"readerAliases\":[3],\"limit\":4,"
						+ "\"sort\":[{\"property\":\"name\",\"descending\":true}]}")
				.andExpect(status().isOk()).andExpect(content().json("{\"total\":9,\"documents\":[{\"code\":\"a\"}]}"));
	}

	/** Every document is read only by who is said to: a reader that is not told reads nothing. */
	@Test
	void everythingIsReadOnlyWhenItIsSaid() throws Exception {
		ask("findDocumentViewsByCodes", "{\"documentCodes\":[\"a\"],\"readerAliases\":null}").andExpect(status().isOk());
		verify(documents).findViewsByCodes(List.of("a"), List.of());

		ask("findDocumentViewsByCodes", "{\"documentCodes\":[\"a\"],\"readsEverything\":true}").andExpect(status().isOk());
		verify(documents).findViewsByCodes(List.of("a"), null);
	}

	@Test
	void whoIsNotInTheClusterIsNotAnswered() throws Exception {
		when(participants.isParticipantAddress(any())).thenReturn(false);

		for (String operation : List.of("findDocumentsByCodes", "findDocumentViewsByCodes", "searchDocumentViewsByName")) {
			ask(operation, "{}").andExpect(status().isForbidden());
		}
		verifyNoInteractions(documents);
	}

	private ResultActions ask(String operation, String query) throws Exception {
		return mvc.perform(post("/api/cluster/DocumentsLookupController/" + operation)
				.contentType(MediaType.APPLICATION_JSON).content(query));
	}
}
