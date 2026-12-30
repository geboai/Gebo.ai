/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.config.architect.oss.tools;

import org.springframework.ai.tool.ToolCallback;

import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.architect.agents.tools.AskUserEntityOperationsToolFactory;
import ai.gebo.model.annotations.GAgentDraftable;

/**
 * The tool of the configuration architect for the web search: it asks the
 * administrator to activate the provider the platform searches the web with, for the
 * chats, the deep search and the searching agents.
 * <p>
 * The agent drafts which provider, and what it was told of it that is not a
 * credential: the address of the SearXNG instance of the company, the id of the Google
 * Programmable Search Engine. The administrator writes the key of the provider in the
 * form, which checks the settings with one search before saving them, and the provider
 * activated takes the place of the one active before.
 * <p>
 * It opens the form the angular UI registers as {@link #WEB_SEARCH_PROVIDER_ENTITY}:
 * the one of Setup > External search > Configure web search.
 */
public final class OssConfigurationArchitectWebSearchTools {
	/**
	 * The web search provider as the angular UI names its form: the tool is
	 * askUserInsertWebSearchProvider.
	 */
	public static final String WEB_SEARCH_PROVIDER_ENTITY = "WebSearchProvider";
	private static final String WEB_SEARCH_PROVIDER_DESCRIPTION = "web search provider, the service the chats, the deep"
			+ " search and the searching agents of the platform search the web with. One provider is active at a"
			+ " time: the one the user activates takes the place of the one active before, and is checked with one"
			+ " search before it is saved";

	/**
	 * The providers the form has, by the product ids of their search services
	 * (ISearchService.getProductId) in upper case.
	 */
	public enum Provider {
		GOOGLE, TAVILY, BRAVE, SEARXNG, SERPAPI, NESTDADDY
	}

	/**
	 * What the form of the web search provider is opened with: the fields are the
	 * controls of the form the agent may propose. The key of the provider is not among
	 * them.
	 */
	public static class WebSearchProviderDraft {
		@GAgentDraftable(description = "The provider to propose: TAVILY, a search API made for language models that"
				+ " returns the extracted content of the pages, with an API key; BRAVE, Brave Search, an independent"
				+ " web index, with a subscription token; SEARXNG, the SearXNG metasearch engine the company hosts,"
				+ " with the address of its instance and a key only when the instance asks one; GOOGLE, Google"
				+ " Programmable Search (Custom Search JSON API), with an API key and the id of a Programmable"
				+ " Search Engine; SERPAPI, the results of Google, Bing and DuckDuckGo through SerpApi, with an API"
				+ " key; NESTDADDY, an independent web index with its news search and its world, financial and tech"
				+ " news feeds as search sources of their own, with an API key. Propose the one the administrator"
				+ " named or has an account of; the form lets them choose another")
		public Provider provider = null;
		@GAgentDraftable(description = "Only for SEARXNG: the address of the SearXNG instance, as"
				+ " https://searx.example.org, the one the administrator gave, never made up")
		public String baseUrl = null;
		@GAgentDraftable(description = "Only for GOOGLE: the id (cx) of the Programmable Search Engine, the one the"
				+ " administrator gave, never made up")
		public String customSearchEngineId = null;
	}

	private OssConfigurationArchitectWebSearchTools() {
	}

	/**
	 * The tool asking to activate a web search provider, which the agent drafts.
	 *
	 * @param access asked of every draft reader; this draft names no other entry
	 */
	public static ToolCallback declareInsertTool(IEntityOperationAccessService access) {
		return AskUserEntityOperationsToolFactory.declareAskUserInsertTool(WebSearchProviderDraft.class,
				WEB_SEARCH_PROVIDER_ENTITY, WEB_SEARCH_PROVIDER_DESCRIPTION, access, false);
	}
}
