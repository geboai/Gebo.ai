/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.agents;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;

import ai.gebo.architecture.agents.services.IAgentRoleDao;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.config.architect.oss.guides.OssConfigurationArchitectGuides;
import ai.gebo.config.architect.oss.services.IGSystemConfigurationCatalogService;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.agent.chat.service.impl.AgenticLoopPureChatReactiveAgentServiceImpl;
import ai.gebo.security.services.IGSecurityService;

/**
 * The agent of the main configuration architect of the community version: the single
 * agent working in a loop of the free chats, which is also told, in the prompt of each
 * iteration, the configuration of the platform as it is then
 * ({@link IGSystemConfigurationCatalogService}): the content systems, the users and
 * their groups, the knowledge bases and the chat profiles.
 * <p>
 * Each catalog fills the placeholder of its name, and is read only when the prompt of
 * the agent names it: an installation overriding the prompt chooses the catalogs it
 * carries. The catalogs are read as the administrator asking, as the loop reads
 * whatever it adds to an iteration.
 */
@Service
public class OssConfigurationArchitectAgentService extends AgenticLoopPureChatReactiveAgentServiceImpl {
	public static final String OSS_CONFIGURATION_ARCHITECT_AGENT_SERVICE = "OssConfigurationArchitectAgentService";
	/** The content handlers with the systems configured for each. */
	public static final String SYSTEMS_CATALOG_PARAM = "SYSTEMS_CATALOG";
	/** The users and their groups. */
	public static final String USERS_GROUPS_CATALOG_PARAM = "USERS_GROUPS_CATALOG";
	/** The knowledge bases, with their projects and data sources. */
	public static final String KNOWLEDGE_BASES_CATALOG_PARAM = "KNOWLEDGE_BASES_CATALOG";
	/** The chat profiles. */
	public static final String CHAT_PROFILES_CATALOG_PARAM = "CHAT_PROFILES_CATALOG";
	/** The external MCP servers the platform imports the tools of. */
	public static final String MCP_SERVERS_CATALOG_PARAM = "MCP_SERVERS_CATALOG";
	/** The provider the platform searches the web with. */
	public static final String WEB_SEARCH_CATALOG_PARAM = "WEB_SEARCH_CATALOG";
	/** What a placeholder is filled with when its catalog cannot be read. */
	static final String NOT_READABLE = "(this part of the configuration cannot be read now)";
	private static final String DESCRIPTION = "Single agent helping the administrator to configure the platform, told the"
			+ " configuration of the platform as it is at each iteration of its loop";
	private final IGSystemConfigurationCatalogService catalog;

	public OssConfigurationArchitectAgentService(IGChatModelRuntimeConfigurationDao chatModelsDao,
			IGToolCallbackSourceRepositoryPattern toolsRepositoryPattern, IGPromptConfigDao promptsDao,
			IGRuntimeBinder runtimeBinder, IGSecurityService securityService, IAgentRoleDao agentRoleDao,
			IGDocumentContentRendererProvider rendererFactory, IGSystemConfigurationCatalogService catalog) {
		super(chatModelsDao, toolsRepositoryPattern, promptsDao, runtimeBinder, securityService, agentRoleDao,
				rendererFactory);
		this.catalog = catalog;
	}

	@Override
	public String getId() {
		return OSS_CONFIGURATION_ARCHITECT_AGENT_SERVICE;
	}

	@Override
	public String getDescription() {
		return DESCRIPTION;
	}

	/** The guides: their addresses are kept in an answer written after a pause, without reading them again. */
	@Override
	protected Collection<String> ownDocumentation() {
		final Collection<String> texts = OssConfigurationArchitectGuides.texts();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Configuration architect agent id:" + getId() + " checks an address against its "
					+ texts.size() + " guide(s)");
		}
		return texts;
	}

	/** The catalogs the prompt names, as they are at this iteration. */
	@Override
	protected Map<String, Object> iterationTemplateParams(GPromptTemplateConfig agentPrompt) {
		final Map<String, Object> params = new HashMap<>(super.iterationTemplateParams(agentPrompt));
		final Map<String, Boolean> named = agentPrompt != null ? agentPrompt.getPlaceholders() : Map.of();
		fill(params, named, SYSTEMS_CATALOG_PARAM, catalog::getSystemsCatalog);
		fill(params, named, USERS_GROUPS_CATALOG_PARAM, catalog::getUsersGroupsCatalog);
		fill(params, named, KNOWLEDGE_BASES_CATALOG_PARAM, catalog::getKnowledgeBasesCatalog);
		fill(params, named, CHAT_PROFILES_CATALOG_PARAM, catalog::getChatProfilesCatalog);
		fill(params, named, MCP_SERVERS_CATALOG_PARAM, catalog::getMcpServersCatalog);
		fill(params, named, WEB_SEARCH_CATALOG_PARAM, catalog::getWebSearchCatalog);
		return params;
	}

	/** A catalog that cannot be read costs its own part of the prompt, not the answer. */
	private void fill(Map<String, Object> params, Map<String, Boolean> named, String placeholder,
			Supplier<String> reader) {
		if (!named.containsKey(placeholder)) {
			return;
		}
		String text;
		try {
			text = reader.get();
		} catch (RuntimeException e) {
			LOGGER.error("Configuration architect agent id:" + getId() + " cannot read the catalog of " + placeholder, e);
			text = NOT_READABLE;
		}
		params.put(placeholder, text != null ? text : NOT_READABLE);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Configuration architect agent id:" + getId() + " fills " + placeholder + " with "
					+ (text != null ? text.length() : 0) + " character(s)");
		}
	}
}
