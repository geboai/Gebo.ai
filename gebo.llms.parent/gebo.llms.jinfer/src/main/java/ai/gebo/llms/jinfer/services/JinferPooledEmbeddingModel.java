/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.BatchingStrategy;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingOptions;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;

import com.qxotic.jinfer.spring.ai.JinferEmbeddingModel;

/** An embedding model over a pool of jinfer embedding pipelines: each call runs on a free one. */
public class JinferPooledEmbeddingModel implements EmbeddingModel {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferPooledEmbeddingModel.class);
	private final JinferPipelines.Lease<JinferEmbeddingModel> pipelines;
	private final String name;

	public JinferPooledEmbeddingModel(JinferPipelines.Lease<JinferEmbeddingModel> pipelines, String name) {
		this.pipelines = pipelines;
		this.name = name;
	}

	@Override
	public EmbeddingResponse call(EmbeddingRequest request) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer embedding " + name + ": " + request.getInstructions().size() + " text(s)");
		}
		return pipelines.call(pipeline -> pipeline.call(request));
	}

	@Override
	public float[] embed(String text) {
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("jinfer embedding " + name + " of: " + text);
		}
		return pipelines.call(pipeline -> pipeline.embed(text));
	}

	@Override
	public float[] embed(Document document) {
		return pipelines.call(pipeline -> pipeline.embed(document));
	}

	@Override
	public List<float[]> embed(List<String> texts) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer embedding " + name + ": " + texts.size() + " text(s)");
		}
		return pipelines.call(pipeline -> pipeline.embed(texts));
	}

	@Override
	public List<float[]> embed(List<Document> documents, EmbeddingOptions options, BatchingStrategy strategy) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer embedding " + name + ": " + documents.size() + " document(s)");
		}
		return pipelines.call(pipeline -> pipeline.embed(documents, options, strategy));
	}

	@Override
	public String getEmbeddingContent(Document document) {
		return pipelines.call(pipeline -> pipeline.getEmbeddingContent(document));
	}

	@Override
	public int dimensions() {
		return pipelines.call(JinferEmbeddingModel::dimensions);
	}
}
