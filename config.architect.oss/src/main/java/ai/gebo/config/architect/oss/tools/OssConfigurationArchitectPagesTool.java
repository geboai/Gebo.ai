/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.config.architect.oss.tools;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.ai.tool.metadata.ToolMetadata;
import org.springframework.ai.util.json.schema.JsonSchemaGenerator;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import ai.gebo.llms.agent.standardtools.UserInterfacePages;

/**
 * The tool the configuration architect shows a page of the application with: an
 * administration page or a group of the setup, opened on the administrator's screen
 * under the window of the conversation. The page is sent in the stream of the conversation
 * ({@link UserInterfacePages}) and the application moves to it; the call does not wait
 * for the administrator and the answer goes on.
 * <p>
 * The pages are the ones of the side menu of the community application (gebo.ui:
 * the sections of ui/admin, GEBO_AI_ADMIN_SECTION_PATHS, and the setup groups of
 * ui/setup, setup-wizard-groups.ts): a page added or renamed there is added or renamed
 * here.
 */
public final class OssConfigurationArchitectPagesTool {
	private static final Logger LOGGER = LoggerFactory.getLogger(OssConfigurationArchitectPagesTool.class);

	/** The tool showing a page. */
	public static final String SHOW_PAGE_TOOL = "showAdministrationPage";

	private static final String ADMIN = "ui/admin/";
	private static final String SETUP = "ui/setup/";

	/** A page the architect shows: how the administrator reaches it by the menu, and its route. */
	public enum Page {
		ADMIN_DASHBOARD("Admin > Dashboard", ADMIN + "dashboard"),
		ADMIN_LLMS_CONFIGURATIONS("Admin > LLMs configurations", ADMIN + "llms"),
		ADMIN_USERS_AND_GROUPS("Admin > Users and groups", ADMIN + "users-groups"),
		ADMIN_KNOWLEDGE_BASES_AND_PROJECTS("Admin > Knowledge bases & projects", ADMIN + "knowledge-bases"),
		ADMIN_RAG_CHAT_PROFILES("Admin > Rag chat profiles", ADMIN + "chat-profiles"),
		ADMIN_PROMPTS("Admin > Prompts", ADMIN + "prompts"),
		ADMIN_AGENTS_AND_NETWORKS("Admin > Agents/Networks of agents", ADMIN + "agents-networks"),
		ADMIN_LOGS("Admin > Logs", ADMIN + "logs"),
		ADMIN_COMPLIANCE("Admin > Compliance", ADMIN + "compliance"),
		SETUP_PLATFORM("Setup > Platform", SETUP + "platformSetupGroup"),
		SETUP_AI_MODELS_AND_AGENTS("Setup > AI Models, agents & interoperability", SETUP + "aiModelsAgentsSetupGroup"),
		SETUP_SECURITY("Setup > Security", SETUP + "securitySetupGroup"),
		SETUP_ENTERPRISE_INTEGRATIONS("Setup > Enterprise integrations", SETUP + "enterpriseIntegrationsSetupGroup"),
		SETUP_KNOWLEDGE_AND_CHAT("Setup > Knowledge & chat", SETUP + "knowledgeChatSetupGroup"),
		SETUP_EXTERNAL_SEARCH("Setup > External search", SETUP + "externalSearchSetupGroup");

		private final String menuPath;
		private final String route;

		Page(String menuPath, String route) {
			this.menuPath = menuPath;
			this.route = route;
		}

		/** The menu and the entry that reach the page, as the application shows them. */
		public String menuPath() {
			return menuPath;
		}

		/** The route of the page in the application. */
		public String route() {
			return route;
		}
	}

	/** What the model gives the tool: the page to show. */
	@JsonClassDescription("The page of the application to show on the administrator's screen")
	public record ShowPageParam(
			@JsonPropertyDescription("The page to show, one of the pages the description of the tool lists") Page page) {
	}

	private static final String DESCRIPTION = "Shows a page of the application on the administrator's screen, under "
			+ "the window of this conversation, which stays open: use it when the administrator's next step is on that page, or "
			+ "when they ask where something is. The call returns at once and you go on with the answer: say what the "
			+ "administrator finds on the page and what to do there. The pages, each with the menu path that reaches "
			+ "it: "
			+ Arrays.stream(Page.values()).map(page -> page.name() + " (" + page.menuPath() + ")")
					.collect(Collectors.joining("; "))
			+ ".";

	private OssConfigurationArchitectPagesTool() {
	}

	/** The tool showing a page of the application. */
	public static ToolCallback declareTool() {
		final ToolDefinition definition = ToolDefinition.builder().name(SHOW_PAGE_TOOL).description(DESCRIPTION)
				.inputSchema(JsonSchemaGenerator.generateForType(ShowPageParam.class)).build();
		return new FunctionToolCallback<ShowPageParam, String>(definition, ToolMetadata.builder().build(),
				ShowPageParam.class, OssConfigurationArchitectPagesTool::show,
				(result, type) -> result != null ? result.toString() : "");
	}

	/** Shows the page, and tells the model what the administrator has on screen. */
	static String show(ShowPageParam param, ToolContext toolContext) {
		final Page page = param != null ? param.page() : null;
		if (page == null) {
			return "Name the page to show, one of: "
					+ Arrays.stream(Page.values()).map(Page::name).collect(Collectors.joining(", "));
		}
		final boolean shown = UserInterfacePages.show(toolContext, page.route());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The configuration architect shows the page " + page + " route:" + page.route() + " sent:"
					+ shown);
		}
		return shown ? "The page " + page.menuPath() + " is on the administrator's screen, under the window of this conversation."
				: "The administrator opens the page from the side menu: " + page.menuPath()
						+ ". Give them this menu path as the next step.";
	}
}
