package ai.gebo.architecture.search.service;

import ai.gebo.architecture.search.model.WebSearchQueryObject;

/**
 * Base of every web search provider connector (Google, Brave, SerpApi, Tavily,
 * SearXNG, NestDaddy...). Only one web search provider is active at a time, and
 * every consumer shows it to the models as "the web", whichever vendor is behind
 * it: the one {@value #WEB_SEARCH_TOOL_NAME} tool, the one web deep search tool, the
 * generic web search code of the routing. A searcher of the open network that is
 * not "the web" (a news search, a news feed) extends
 * {@link AbstractOpenNetworkSearchServiceImpl} instead, and is a search source of
 * its own.
 * <p>
 * Generic over the native query type {@code N} so a provider that exposes richer,
 * engine-specific options (Tavily search depth, Brave freshness, SearXNG
 * categories, ...) can declare its own {@link INativeQueryObject} subtype for the
 * LLM to fill via structured output, while plain providers keep using
 * {@link WebSearchQueryObject}. The default {@link #nativeSearch} treats the native
 * object as a bag of query strings ({@link INativeQueryObject#relevantKeywords()});
 * providers that carry options override it to pass them through.
 */
public abstract class AbstractWebSearchServiceImpl<N extends INativeQueryObject>
		extends AbstractOpenNetworkSearchServiceImpl<N> {

	/**
	 * Generic, provider-agnostic description for every web-search provider. The
	 * pipeline surfaces web search to the routing LLM and the deep-search menu as a
	 * single "Web search" choice, regardless of which provider (Google, Brave,
	 * SerpApi, Tavily, SearXNG, ...) is actually configured behind it. Individual
	 * providers must not override {@link #getDescription()}.
	 */
	public static final String WEB_SEARCH_DESCRIPTION = "Web search";

	/**
	 * Provider-agnostic name and description of the web-search LLM tool. Only one
	 * web-search provider is active at a time, so every provider exposes the same
	 * generic tool to the model: the chatbot decides to "search the web" without
	 * ever seeing which vendor (Google, Brave, SerpApi, Tavily, SearXNG, ...) is
	 * configured behind it.
	 */
	public static final String WEB_SEARCH_TOOL_NAME = "searchWeb";
	public static final String WEB_SEARCH_TOOL_DESCRIPTION = "Search the public web for current, external information relevant to the user's question, and return the most relevant results.";

	@Override
	public String getDescription() {
		return WEB_SEARCH_DESCRIPTION;
	}
}
