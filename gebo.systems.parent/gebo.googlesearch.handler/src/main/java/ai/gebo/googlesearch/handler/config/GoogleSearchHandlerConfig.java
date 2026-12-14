package ai.gebo.googlesearch.handler.config;

import java.io.IOException;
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

@Configuration
@ConfigurationProperties(value = "ai.gebo.googlesearch")
@Data
public class GoogleSearchHandlerConfig implements IGStaticPromptsProvider, IGStaticPromptUseInfoProvider {
	public static final String GOOGLE_SEARCH_QUERY_EXTRACTION_PROMPT = "google-search-query-extraction-prompt";
	final static String queryExtractionPrompt = "You are a GOOGLE SEARCH QUERY PLANNER.\r\n" + "\r\n" + "GOAL\r\n"
			+ "Given a user question, you must generate a small set of optimized Google Search queries.\r\n" + "\r\n"
			+ "Each query MUST:\r\n" + "- be a valid Google search string\r\n"
			+ "- focus on retrieving high-quality, relevant results\r\n"
			+ "- be short and focused (typically 3–12 words)\r\n"
			+ "- use Google operators only when they clearly improve precision\r\n" + "\r\n"
			+ "You can use the following Google Search features:\r\n" + "- Exact match: \"exact phrase\"\r\n"
			+ "- Alternatives: (term1 OR term2)  // use OR in uppercase\r\n" + "- Exclusion: -word\r\n"
			+ "- Site restriction: site:example.com\r\n" + "- File type: filetype:pdf, filetype:docx\r\n"
			+ "- Title focus: intitle:keyword\r\n" + "- URL focus: inurl:keyword\r\n"
			+ "- Time constraints (as plain words if needed, e.g., 2023, 2024)\r\n" + "\r\n" + "DO NOT:\r\n"
			+ "- invent non-standard operators (only use what Google supports)\r\n"
			+ "- overuse operators in every single query\r\n" + "- create excessively long or verbose queries\r\n"
			+ "- add explanations, comments, or natural language text outside the queries\r\n" + "\r\n" + "STRATEGY\r\n"
			+ "1. Understand the user question, its intent, and key concepts.\r\n" + "2. Identify:\r\n"
			+ "   - main entities (products, systems, companies, regulations, etc.)\r\n"
			+ "   - key technical terms\r\n" + "   - possible synonyms or alternative phrasings\r\n"
			+ "   - useful filters (site:, filetype:, intitle:, -exclude, etc.)\r\n"
			+ "3. Generate a set of complementary queries, for example:\r\n" + "   - a broad generic query\r\n"
			+ "   - a more focused query with exact phrase \"...\" and key terms\r\n"
			+ "   - a query with site: or filetype: if clearly relevant\r\n"
			+ "   - a variant with synonyms or related terminology\r\n"
			+ "4. Prefer fewer but high-quality queries over many noisy ones.\r\n" + "\r\n"
			+ "Today is {currentDate}: use it to judge how recent the results must be.\r\n" + "\r\n"
			+ "Fill the OUTPUT FORMAT below. If it has other fields than searchedTexts, put the search queries in its list of queries.\r\n"
			+ "\r\n" + "OUTPUT FORMAT\r\n"
			+ "{format}\r\n" + "\r\n" + "Rules for the search queries (\"searchedTexts\"):\r\n" + "- Between 2 and 8 queries\r\n"
			+ "- No duplicates\r\n" + "- Each item must be a single Google search string (no line breaks)\r\n"
			+ "- Do not include any explanation or natural language text outside the JSON structure.\r\n" + "";
	private GPromptTemplateConfig prompt = null;

	public GoogleSearchHandlerConfig() {
		prompt = new GPromptTemplateConfig();
		prompt.setChatHistory(ContextContentRequired.NOT_REQUIRED);
		// a query is planned from the question alone: no documents are given to it
		prompt.setContextDocuments(ContextContentRequired.NOT_REQUIRED);
		prompt.setPromptUse(GOOGLE_SEARCH_QUERY_EXTRACTION_PROMPT);
		prompt.setSystemPromptTemplate(queryExtractionPrompt);
		prompt.setUserPromptTemplate("INPUT\r\n" + "The user question is: {question}\r\n" );
	}

	@Override
	public List<GPromptTemplateConfig> promptsList() {

		return List.of(prompt);
	}

	@Override
	public List<GPromptUseInfo> uses() {
		GPromptUseInfo info = new GPromptUseInfo();
		info.setCode(GOOGLE_SEARCH_QUERY_EXTRACTION_PROMPT);
		info.setDescription(
				"Plans a small set of optimized Google Search query strings (with operators such as exact match, site:, filetype: when useful) from the user's question.");
		info.setModule("googlesearch");
		GPromptPlaceholderInfo currentDate = new GPromptPlaceholderInfo();
		currentDate.setPlaceholder("currentDate");
		currentDate.setDescription("Today's date (ISO yyyy-MM-dd), filled by the prompt context providers: it lets the planner judge how recent the results must be.");
		GPromptPlaceholderInfo format = new GPromptPlaceholderInfo();
		format.setPlaceholder("format");
		format.setDescription("The structured-output format/schema instructions the generated queries must comply with.");
		GPromptPlaceholderInfo question = new GPromptPlaceholderInfo();
		question.setPlaceholder("question");
		question.setDescription("The user's current question or request text.");
		info.setPlaceholders(List.of(currentDate, format, question));
		return List.of(info);
	}

}
