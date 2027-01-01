/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contents;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.documents.access.IGDocumentContentStreamer;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.architecture.search.service.ISearchServiceRepositoryPattern;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.microservices.searchservices.client.JiraSearchServiceRestClient;

/** Brain reads here only what it searches itself. */
class BrainDocumentContentStreamerTest {
	private final IGDocumentContentStreamer here = mock(IGDocumentContentStreamer.class);
	private final IGDocumentContentStreamer chunker = mock(IGDocumentContentStreamer.class);
	private final ISearchServiceRepositoryPattern searchServices = mock(ISearchServiceRepositoryPattern.class);
	private final BrainDocumentContentStreamer streamer = new BrainDocumentContentStreamer(here, chunker,
			searchServices);

	@Test
	void aDocumentIsReadThroughTheChunker() throws Exception {
		final GDocumentReference document = new GDocumentReference();

		streamer.streamContent(StreamingPurpose.SERVING, document);

		verify(chunker).streamContent(StreamingPurpose.SERVING, document);
		verifyNoInteractions(here);
	}

	/** Read here, its client would ask it to this same streamer, without an end. */
	@Test
	void whatAnotherServiceSearchesIsReadThroughTheChunker() throws Exception {
		final SearchResult issue = new SearchResult();
		when(searchServices.findByOriginComponent(issue.getOriginComponent()))
				.thenReturn(mock(JiraSearchServiceRestClient.class));

		streamer.streamContent(StreamingPurpose.INGESTING, issue);

		verify(chunker).streamContent(StreamingPurpose.INGESTING, issue);
		verifyNoInteractions(here);
	}

	/** Through the chunker it would be asked back to brain, without an end. */
	@Test
	void whatBrainSearchesIsReadHere() throws Exception {
		final SearchResult page = new SearchResult();
		when(searchServices.findByOriginComponent(page.getOriginComponent())).thenReturn(mock(ISearchService.class));

		streamer.streamContent(StreamingPurpose.INGESTING, page);

		verify(here).streamContent(StreamingPurpose.INGESTING, page);
		verifyNoInteractions(chunker);
	}
}
