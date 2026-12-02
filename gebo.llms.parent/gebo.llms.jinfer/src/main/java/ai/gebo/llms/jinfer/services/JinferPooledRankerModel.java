/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;

import com.qxotic.jinfer.spring.ai.JinferDocumentPostProcessor;

import ai.gebo.ranker.model.RankerModel;
import ai.gebo.ranker.model.RankingInput;
import ai.gebo.ranker.model.RankingOutput;
import ai.gebo.ranker.model.RankingOutput.RankingItem;

/**
 * Gebo's ranker over a pool of jinfer reranking pipelines: each call scores every document against
 * the query on a free pipeline; the best first, the request's top K kept.
 */
public class JinferPooledRankerModel implements RankerModel {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferPooledRankerModel.class);
	private final JinferPipelines.Lease<JinferDocumentPostProcessor> pipelines;
	private final String name;

	public JinferPooledRankerModel(JinferPipelines.Lease<JinferDocumentPostProcessor> pipelines, String name) {
		this.pipelines = pipelines;
		this.name = name;
	}

	@Override
	public RankingOutput call(RankingInput input) {
		final List<Document> documents = input.getDocuments() != null ? input.getDocuments() : List.of();
		if (documents.isEmpty()) {
			return RankingOutput.builder().ranked(List.of()).build();
		}
		final long begin = System.currentTimeMillis();
		final Query query = new Query(input.getQuery() != null ? input.getQuery() : "");
		final List<Document> scored = pipelines.call(pipeline -> pipeline.process(query, documents));
		final int limit = input.getTopK() != null && input.getTopK() > 0 ? Math.min(input.getTopK(), scored.size())
				: scored.size();
		final List<RankingItem> ranked = new ArrayList<>(limit);
		for (int i = 0; i < limit; i++) {
			final Document document = scored.get(i);
			ranked.add(new RankingItem(document, document.getScore()));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer ranker " + name + " scored " + documents.size() + " document(s) in "
					+ (System.currentTimeMillis() - begin) + "ms, " + ranked.size() + " kept (topK "
					+ input.getTopK() + ")");
		}
		if (LOGGER.isTraceEnabled()) {
			ranked.forEach(x -> LOGGER.trace("jinfer ranker " + name + ": " + x.getRanking() + " for document "
					+ x.getDocument().getId()));
		}
		return RankingOutput.builder().ranked(ranked).build();
	}
}
