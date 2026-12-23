/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.impl;

import java.util.List;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchResultReference;
import ai.gebo.architecture.search.service.LinkTypeGuesser;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse;
import ai.gebo.nestdaddysearch.handler.model.NestdaddyApiResponse.NestdaddyResult;

/** The items of a NestDaddy answer as search results, the same for every NestDaddy searcher. */
final class NestdaddyResults {
	private static final Logger LOGGER = LoggerFactory.getLogger(NestdaddyResults.class);

	private NestdaddyResults() {
	}

	/**
	 * Adds the items of the answer to the results, at most up to the limit: those
	 * without a link are skipped, they can be neither read nor cited.
	 *
	 * @param serviceId the code of the system of the searcher
	 * @param origin    sets the searcher as the origin of a result
	 */
	static void mapInto(NestdaddyApiResponse answer, List<SearchResult> results, int limit, String serviceId,
			Consumer<SearchResult> origin) {
		if (answer == null) {
			return;
		}
		for (NestdaddyResult item : answer.items()) {
			if (limit > 0 && results.size() >= limit) {
				break;
			}
			if (item == null || item.getUrl() == null || item.getUrl().isBlank()) {
				LOGGER.debug("NestDaddy item without url skipped");
				continue;
			}
			final String text = textOf(item);
			SearchResult result = new SearchResult();
			result.setDescriptiveText(text);
			result.setResultReference(new SearchResultReference());
			result.getResultReference().setId(item.getUrl());
			result.getResultReference().setUri(item.getUrl());
			result.getResultReference().setName(item.getTitle() != null ? item.getTitle() : item.getUrl());
			result.getResultReference().setTitle(text != null ? text : item.getTitle());
			result.getResultReference().setExtension(extensionOf(item.getUrl()));
			result.getResultReference().setContentType(contentTypeOf(item.getUrl()));
			result.setSystemConfigurationCode(serviceId);
			origin.accept(result);
			results.add(result);
		}
	}

	/**
	 * The text of an item: its snippet or description, an article's publication and
	 * date before it, so the model knows where and when the news is from.
	 */
	static String textOf(NestdaddyResult item) {
		final String body = item.getSnippet() != null && !item.getSnippet().isBlank() ? item.getSnippet()
				: item.getDescription();
		final String date = item.getPublished_at() != null ? item.getPublished_at() : item.getPublished_date();
		final StringBuilder out = new StringBuilder();
		if (item.getSource() != null && !item.getSource().isBlank()) {
			out.append(item.getSource());
		}
		if (date != null && !date.isBlank()) {
			out.append(out.length() > 0 ? ", " : "").append(date);
		}
		if (body != null && !body.isBlank()) {
			out.append(out.length() > 0 ? ": " : "").append(body);
		}
		return out.length() > 0 ? out.toString() : null;
	}

	private static String contentTypeOf(String link) {
		final String contentType = LinkTypeGuesser.tryArgueContentType(link);
		return contentType != null ? contentType : "text/html";
	}

	private static String extensionOf(String link) {
		final String extension = LinkTypeGuesser.tryArgueExtension(link);
		return extension != null ? "." + extension : ".html";
	}
}
