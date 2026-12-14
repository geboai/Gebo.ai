/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.serpapisearch.handler.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import ai.gebo.architecture.ai.model.ContextContentRequired;
import ai.gebo.architecture.ai.model.GPromptPlaceholderInfo;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.GPromptUseInfo;
import ai.gebo.architecture.ai.service.IGStaticPromptUseInfoProvider;
import ai.gebo.architecture.ai.service.IGStaticPromptsProvider;
import lombok.Data;

/**
 * Registers the single SerpApi native-search planner prompt (the provider is an
 * INativeSearchService: the LLM produces a {@code SerpapiNativeSearchQuery} via
 * structured output).
 */
@Configuration
@ConfigurationProperties(value = "ai.gebo.serpapisearch")
@Data
public class SerpapiSearchHandlerConfig implements IGStaticPromptsProvider, IGStaticPromptUseInfoProvider {

	public static final String SERPAPI_SEARCH_QUERY_EXTRACTION_PROMPT = "serpapi-search-query-extraction-prompt";

	private static final String queryExtractionPrompt = "You are a WEB SEARCH PLANNER using SerpApi (a real search-engine results proxy).\r\n"
			+ "\r\n"
			+ "Produce a native SerpApi query object:\r\n"
			+ "- searchedTexts: 2 to 8 concise web search queries (no duplicates). Google operators (\"exact\", -exclude, site:, filetype:) are allowed when they clearly help.\r\n"
			+ "- engine (optional): \"google\" (default), \"bing\" or \"duckduckgo\".\r\n"
			+ "- gl (optional): 2-letter country code (e.g. \"us\", \"it\") when the question is region-specific.\r\n"
			+ "- hl (optional): interface language code (e.g. \"en\", \"it\").\r\n"
			+ "- tbs (optional): Google recency filter \"qdr:d\", \"qdr:w\", \"qdr:m\" or \"qdr:y\" when recency matters.\r\n"
			+ "\r\n"
			+ "Only set an option when it clearly improves the search; leave it unset otherwise.\r\n"
			+ "\r\n"
			+ "Today is {currentDate}: use it to judge how recent the results must be.\r\n"
			+ "\r\n"
			+ "Fill the OUTPUT FORMAT below. If it has other fields than the ones listed above, put the search queries in its list of queries and leave out the options it does not have.\r\n"
			+ "\r\n"
			+ "OUTPUT FORMAT\r\n"
			+ "{format}\r\n";

	private GPromptTemplateConfig prompt = null;

	public SerpapiSearchHandlerConfig() {
		prompt = new GPromptTemplateConfig();
		prompt.setChatHistory(ContextContentRequired.NOT_REQUIRED);
		// a query is planned from the question alone: no documents are given to it
		prompt.setContextDocuments(ContextContentRequired.NOT_REQUIRED);
		prompt.setPromptUse(SERPAPI_SEARCH_QUERY_EXTRACTION_PROMPT);
		prompt.setSystemPromptTemplate(queryExtractionPrompt);
		prompt.setUserPromptTemplate("INPUT\r\nThe user question is: {question}\r\n");
	}

	@Override
	public List<GPromptTemplateConfig> promptsList() {
		return List.of(prompt);
	}

	@Override
	public List<GPromptUseInfo> uses() {
		GPromptUseInfo info = new GPromptUseInfo();
		info.setCode(SERPAPI_SEARCH_QUERY_EXTRACTION_PROMPT);
		info.setDescription(
				"Plans a native SerpApi query (search strings plus optional engine/country/language/recency options) from the user's question.");
		info.setModule("serpapisearch");
		GPromptPlaceholderInfo currentDate = new GPromptPlaceholderInfo();
		currentDate.setPlaceholder("currentDate");
		currentDate.setDescription("Today's date (ISO yyyy-MM-dd), filled by the prompt context providers: it lets the planner judge how recent the results must be.");
		GPromptPlaceholderInfo format = new GPromptPlaceholderInfo();
		format.setPlaceholder("format");
		format.setDescription("The structured-output format/schema instructions the native query object must comply with.");
		GPromptPlaceholderInfo question = new GPromptPlaceholderInfo();
		question.setPlaceholder("question");
		question.setDescription("The user's current question or request text.");
		info.setPlaceholders(List.of(currentDate, format, question));
		return List.of(info);
	}
}
