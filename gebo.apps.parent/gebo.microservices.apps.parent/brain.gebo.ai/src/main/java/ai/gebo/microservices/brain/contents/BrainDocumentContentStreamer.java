/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contents;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.architecture.documents.access.DocumentContentStreamerException;
import ai.gebo.architecture.documents.access.IGDocumentContentStreamer;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.architecture.search.service.ISearchServiceRepositoryPattern;
import ai.gebo.microservices.searchservices.client.AbstractSearchServiceRestClient;
import ai.gebo.model.base.IGComponentOriginatedDocument;
import ai.gebo.model.base.TypedInputStream;

/**
 * Where brain reads the contents from. It has no content handler: a document, and what a
 * search found in a system of another service, is read through the chunker, that asks it
 * to the service it comes from. Only the results of the searches brain does itself (the
 * web) are read here: the chunker would ask them back to brain.
 */
public class BrainDocumentContentStreamer implements IGDocumentContentStreamer {
	private static final Logger LOGGER = LoggerFactory.getLogger(BrainDocumentContentStreamer.class);
	private final IGDocumentContentStreamer here;
	private final IGDocumentContentStreamer chunker;
	private final ISearchServiceRepositoryPattern searchServices;

	public BrainDocumentContentStreamer(IGDocumentContentStreamer here, IGDocumentContentStreamer chunker,
			ISearchServiceRepositoryPattern searchServices) {
		this.here = here;
		this.chunker = chunker;
		this.searchServices = searchServices;
	}

	@Override
	public TypedInputStream streamContent(StreamingPurpose purpose, IGComponentOriginatedDocument document)
			throws DocumentContentStreamerException, IOException {
		final boolean searchedHere = document instanceof SearchResult result && isSearchedHere(result);
		LOGGER.debug("streamContent({}, {}) read {}", purpose, document != null ? document.getCode() : null,
				searchedHere ? "here" : "through the chunker");
		return (searchedHere ? here : chunker).streamContent(purpose, document);
	}

	private boolean isSearchedHere(SearchResult result) {
		final ISearchService<?> service = searchServices.findByOriginComponent(result.getOriginComponent());
		return service != null && !(service instanceof AbstractSearchServiceRestClient);
	}
}
