/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.nestdaddysearch.handler.config;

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
 * Registers the NestDaddy native-search planner prompts, one for each kind of
 * searcher: the web search fills a {@code NestdaddyNativeSearchQuery}, the news
 * search a {@code NestdaddyNewsNativeSearchQuery}, the news feeds a
 * {@code NestdaddyFeedNativeQuery}, via structured output.
 */
@Configuration
@ConfigurationProperties(value = "ai.gebo.nestdaddysearch")
@Data
public class NestdaddySearchHandlerConfig implements IGStaticPromptsProvider, IGStaticPromptUseInfoProvider {

	public static final String NESTDADDY_SEARCH_QUERY_EXTRACTION_PROMPT = "nestdaddy-search-query-extraction-prompt";
	public static final String NESTDADDY_NEWS_QUERY_EXTRACTION_PROMPT = "nestdaddy-news-query-extraction-prompt";
	public static final String NESTDADDY_FEED_QUERY_EXTRACTION_PROMPT = "nestdaddy-feed-query-extraction-prompt";

	private static final String DATE_AND_FORMAT = "Today is {currentDate}: use it to judge how recent the results must be.\r\n"
			+ "\r\n"
			+ "Fill the OUTPUT FORMAT below. If it has other fields than the ones listed above, put the search queries in its list of queries and leave out the options it does not have.\r\n"
			+ "\r\n"
			+ "OUTPUT FORMAT\r\n"
			+ "{format}\r\n";

	private static final String queryExtractionPrompt = "You are a WEB SEARCH PLANNER using NestDaddy (a web search API over its own independent index).\r\n"
			+ "\r\n"
			+ "Produce a native NestDaddy query object:\r\n"
			+ "- searchedTexts: 2 to 8 concise web search queries (no duplicates), plain keywords.\r\n"
			+ "- lang (optional): 2-letter language code of the results (e.g. \"en\", \"it\") when the question asks for a language.\r\n"
			+ "- location (optional): 2-letter country code (e.g. \"US\", \"IT\") when the question is region-specific.\r\n"
			+ "\r\n"
			+ "Only set an option when it clearly improves the search; leave it unset otherwise.\r\n"
			+ "\r\n"
			+ "Today is {currentDate}: use it to judge how recent the results must be.\r\n"
			+ "\r\n"
			+ "Fill the OUTPUT FORMAT below. If it has other fields than the ones listed above, put the search queries in its list of queries and leave out the options it does not have.\r\n"
			+ "\r\n"
			+ "OUTPUT FORMAT\r\n"
			+ "{format}\r\n";

	private static final String newsQueryExtractionPrompt = "You are a NEWS SEARCH PLANNER using the NestDaddy news search (news articles, newest first).\r\n"
			+ "\r\n"
			+ "Produce a native NestDaddy news query object:\r\n"
			+ "- searchedTexts: 1 to 4 concise news search queries (no duplicates), plain keywords.\r\n"
			+ "- country (optional): 2-letter country code (e.g. \"US\", \"IT\") when the question is about a country's news.\r\n"
			+ "- days (optional): how many days back the news may be, a whole number (1 = today, 7 = this week, 30 = this month) when the question says how recent.\r\n"
			+ "\r\n"
			+ "Only set an option when it clearly improves the search; leave it unset otherwise.\r\n"
			+ "\r\n"
			+ DATE_AND_FORMAT;

	private static final String feedQueryExtractionPrompt = "You are reading a NEWS FEED of NestDaddy: it gives its latest articles, it is NOT searched by words.\r\n"
			+ "\r\n"
			+ "Produce a native NestDaddy feed query object:\r\n"
			+ "- keywords: 2 to 8 single words of what the question looks for in the latest articles (no duplicates).\r\n"
			+ "- country (optional): 2-letter country code (e.g. \"US\", \"IT\") when the question is about a country's news; only the world news feed uses it.\r\n"
			+ "\r\n"
			+ DATE_AND_FORMAT;

	private GPromptTemplateConfig prompt = null;
	private GPromptTemplateConfig newsPrompt = null;
	private GPromptTemplateConfig feedPrompt = null;

	public NestdaddySearchHandlerConfig() {
		prompt = promptOf(NESTDADDY_SEARCH_QUERY_EXTRACTION_PROMPT, queryExtractionPrompt);
		newsPrompt = promptOf(NESTDADDY_NEWS_QUERY_EXTRACTION_PROMPT, newsQueryExtractionPrompt);
		feedPrompt = promptOf(NESTDADDY_FEED_QUERY_EXTRACTION_PROMPT, feedQueryExtractionPrompt);
	}

	private static GPromptTemplateConfig promptOf(String use, String systemTemplate) {
		GPromptTemplateConfig config = new GPromptTemplateConfig();
		config.setChatHistory(ContextContentRequired.NOT_REQUIRED);
		// a query is planned from the question alone: no documents are given to it
		config.setContextDocuments(ContextContentRequired.NOT_REQUIRED);
		config.setPromptUse(use);
		config.setSystemPromptTemplate(systemTemplate);
		config.setUserPromptTemplate("INPUT\r\nThe user question is: {question}\r\n");
		return config;
	}

	@Override
	public List<GPromptTemplateConfig> promptsList() {
		return List.of(prompt, newsPrompt, feedPrompt);
	}

	@Override
	public List<GPromptUseInfo> uses() {
		return List.of(
				useOf(NESTDADDY_SEARCH_QUERY_EXTRACTION_PROMPT,
						"Plans a native NestDaddy web query (search strings plus optional language/country options) from the user's question."),
				useOf(NESTDADDY_NEWS_QUERY_EXTRACTION_PROMPT,
						"Plans a native NestDaddy news query (search strings plus optional country and number of days back) from the user's question."),
				useOf(NESTDADDY_FEED_QUERY_EXTRACTION_PROMPT,
						"Plans what to look for in a NestDaddy news feed (keywords plus an optional country for the world news) from the user's question."));
	}

	private static GPromptUseInfo useOf(String code, String description) {
		GPromptUseInfo info = new GPromptUseInfo();
		info.setCode(code);
		info.setDescription(description);
		info.setModule("nestdaddysearch");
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
		return info;
	}
}
