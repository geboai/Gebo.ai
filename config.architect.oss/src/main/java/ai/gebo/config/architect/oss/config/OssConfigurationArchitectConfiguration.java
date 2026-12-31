/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.config;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.architecture.agents.model.AgentInlineTools;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.services.IDynamicAgentsNetworkDataSource;
import ai.gebo.architecture.agents.services.IGDynamicAgentConfigDataSource;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.architect.agents.tools.AskUserEntityOperationsToolFactory;
import ai.gebo.architecture.architect.agents.tools.DraftedCode;
import ai.gebo.config.architect.oss.agents.OssConfigurationArchitectAgentService;
import ai.gebo.config.architect.oss.guides.OssConfigurationArchitectGuides;
import ai.gebo.config.architect.oss.pipelines.OssConfigurationArchitectPipeline;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectContentTools;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectMcpRegistryTool;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectMcpTools;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectWebSearchTools;
import ai.gebo.config.architect.oss.services.IMcpServersRegistryService;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectPagesTool;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.agent.chat.service.impl.GReactiveChatAgentsNetworkServiceFactoryImpl;
import ai.gebo.llms.agent.standard.services.ChatRuntimeDataQueryAdapterAgentService;
import ai.gebo.llms.agent.standardlibraries.UserQuestionsLibrarySource;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGAclSupport;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandlerRepositoryPattern;

/**
 * The main configuration architect of the community version: its admin-level
 * pipeline ({@link OssConfigurationArchitectPipeline}), which the administrators
 * choose to be helped in the configuration of the platform, over its own hidden
 * network of agents.
 * <p>
 * The network has the shape of the standard agentic loop
 * ({@link ai.gebo.llms.agent.standard.config.AgenticLoopAgentsInitialization}): the
 * chat input adapter feeding a single agent that works in a loop with its tools,
 * controller and output node of the network. The agent runs its own service
 * ({@link OssConfigurationArchitectAgentService}), the pure chat agentic loop (the
 * config monster conversations having no chat profile and so no knowledge base)
 * that is told, at each iteration, the configuration of the platform as it is then.
 * <p>
 * As every config monster assistant, the agent runs on the system architect model
 * ({@link ChatModelsUses#ARCHITECT}) and its configuration tools are written inline in
 * its configuration ({@code GAgentConfig.inlineTools}), so that no other agent, chat or
 * catalogue has them.
 * <p>
 * The agent's main loop prompt is its own, hidden
 * ({@link OssConfigurationArchitectPromptsLibraryConfig#OSS_CONFIGURATION_ARCHITECT_AGENT_PROMPT}).
 * <p>
 * Its tools: the questions to the administrator (user questions library) and, inline,
 * the ones asking the administrator to insert a users group ({@link #USERS_GROUP_ENTITY})
 * and a user ({@link #USER_ENTITY}), then a knowledge base, a project, and a content
 * system and a data source of each type the installation has a content handler of
 * ({@link OssConfigurationArchitectContentTools}), then the connection to an external
 * MCP server the platform imports the tools of ({@link OssConfigurationArchitectMcpTools}),
 * which the agent drafts, looking for the server of a product in the public registry of
 * the MCP servers ({@link OssConfigurationArchitectMcpRegistryTool}) when the platform
 * has no connector of that product, then the provider the web is searched with
 * ({@link OssConfigurationArchitectWebSearchTools}). They open the form the angular UI registers by that name. Each
 * of these entries but the web search provider, which is activated again to change it,
 * can also be put to the administrator to be changed, named by its
 * code: the form opens on it and the administrator alone changes the data.
 * <p>
 * Its conversations open with an introduction and suggested first questions
 * ({@link ai.gebo.config.architect.oss.opening.OssConfigurationArchitectOpeningProvider}),
 * in the mode the property {@link #CONVERSATION_OPENING_PROPERTY} puts in the
 * configuration of the pipeline.
 */
@Configuration
public class OssConfigurationArchitectConfiguration {
	private static final Logger LOGGER = LoggerFactory.getLogger(OssConfigurationArchitectConfiguration.class);
	/** The hidden network every request of the pipeline is handed to. */
	public static final String OSS_CONFIGURATION_ARCHITECT_NETWORK = "OSS_CONFIGURATION_ARCHITECT_NETWORK";
	/** The configuration of the single agent of the network. */
	public static final String OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG = "ossConfigurationArchitectAgent";
	/** The loop runs inside the agent: the limit is its cycles, as in the standard agentic loop. */
	public static final int MAX_LOOP_ITERATION = 5;
	/** The users group as the angular UI names its form: the tool is askUserInsertUsersGroup. */
	public static final String USERS_GROUP_ENTITY = "UsersGroup";
	/** The user as the angular UI names its form: the tool is askUserInsertEditableUser. */
	public static final String USER_ENTITY = "EditableUser";
	private static final String USERS_GROUP_DESCRIPTION = "users group";
	private static final String USER_DESCRIPTION = "user";
	private static final String AGENT_ROLE = "CONFIGURATION_ARCHITECT_AGENT";
	private static final String AGENT_DESCRIPTION = "Single agent helping the administrator to configure the platform";
	private static final String NETWORK_DESCRIPTION = "Main configuration architect of the platform";
	private static final String NETWORK_SCENARIO = "A single agent helps the administrator to configure the platform:"
			+ " it operates the available tools as many times as needed and decides by itself when the work is done.";
	/** The property choosing how the conversations of the architect open: NONE, FIXED or GENERATED. */
	public static final String CONVERSATION_OPENING_PROPERTY = "ai.gebo.config.architect.oss.conversation-opening";
	/**
	 * How a conversation with the architect opens before the administrator writes, put in
	 * the configuration of its pipeline: the suggestions chosen by the state of the
	 * configuration ({@link ConversationOpeningMode#FIXED}) unless the installation chooses
	 * the ones a model writes ({@link ConversationOpeningMode#GENERATED}) or none.
	 */
	@Value("${" + CONVERSATION_OPENING_PROPERTY + ":FIXED}")
	private ConversationOpeningMode conversationOpening = ConversationOpeningMode.FIXED;

	@Bean
	public IGDynamicAgentConfigDataSource ossConfigurationArchitectAgentConfigDataSource(
			IEntityOperationAccessService access, IGAclSupport acl,
			IGContentManagementSystemHandlerRepositoryPattern contentHandlers, IGUsersAdminService usersAdmin,
			IGSecurityService securityService, IMcpServersRegistryService mcpServersRegistry) {
		// the directory is the administrators' to change: one answer for who is not there and who may not
		final Predicate<String> group = code -> securityService.isCurrentUserAdmin() && found(usersAdmin::findGroupByCode, code);
		final Predicate<String> user = code -> securityService.isCurrentUserAdmin() && found(usersAdmin::findUserByUsername, code);
		return IGDynamicAgentConfigDataSource
				.of(createAgentConfig(access, acl, contentHandlers.getImplementations(), group, user,
						mcpServersRegistry));
	}

	/** Whether the directory has the entry with the code given; false when it cannot be read. */
	private static boolean found(Function<String, ?> finder, String code) {
		try {
			return finder.apply(code) != null;
		} catch (RuntimeException e) {
			LOGGER.debug("The entry of the directory with code " + code + " cannot be read: " + e.getMessage());
			return false;
		}
	}

	@Bean
	public IDynamicAgentsNetworkDataSource ossConfigurationArchitectNetworkDataSource() {
		final GAgentsNetwork network = createNetwork();
		return () -> List.of(network);
	}

	@Bean
	public IConfigurationMonsterPipeline ossConfigurationArchitectPipeline() {
		return new OssConfigurationArchitectPipeline(conversationOpening);
	}

	/**
	 * The single agent of the network, working in a loop on the configuration architect's own service.
	 *
	 * @param contentHandlers the content handlers of the installation: the agent has the
	 *                        tools inserting and changing the systems and the data sources
	 *                        of their types
	 * @param groupCanChange  tells whether the users group with the code given is there and
	 *                        the person asking may change it
	 * @param userCanChange   the same for the user with the username given
	 * @param mcpServersRegistry the public registry of the MCP servers, the agent looks in
	 *                        for the servers of a product that has no connector
	 */
	static GAgentConfig createAgentConfig(IEntityOperationAccessService access, IGAclSupport acl,
			Collection<? extends IGContentManagementSystemHandler> contentHandlers, Predicate<String> groupCanChange,
			Predicate<String> userCanChange, IMcpServersRegistryService mcpServersRegistry) {
		final GAgentConfig config = new GAgentConfig();
		config.setCode(OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG);
		config.setDescription(AGENT_DESCRIPTION);
		config.setAgentServiceId(
				OssConfigurationArchitectAgentService.OSS_CONFIGURATION_ARCHITECT_AGENT_SERVICE);
		config.setMainLoopPromptUseCode(OssConfigurationArchitectPromptsLibraryConfig.OSS_CONFIGURATION_ARCHITECT_AGENT_PROMPT);
		config.setAgentRoleCode(AGENT_ROLE);
		config.setAccessibleToAll(true);
		// the system architect model, else the default chat model
		config.setUseChatModelWithUse(ChatModelsUses.ARCHITECT);
		// the agent may ask the administrator a question the work waits for: the tools
		// are mounted only on the agents naming their library
		config.setLibraryTypeIds(List.of(UserQuestionsLibrarySource.TYPE_ID));
		// the configuration tools, of this agent only: each asks the administrator to insert
		// the entry the agent drafted, and the conversation is not held by it
		final AgentInlineTools.Builder tools = AgentInlineTools.builder()
				.add(AskUserEntityOperationsToolFactory.declareAskUserInsertTool(UsersGroup.class,
						USERS_GROUP_ENTITY, USERS_GROUP_DESCRIPTION, access, false,
						List.of(new DraftedCode("userIds", USER_DESCRIPTION, userCanChange))))
				.add(AskUserEntityOperationsToolFactory.declareAskUserInsertTool(EditableUser.class, USER_ENTITY,
						USER_DESCRIPTION, access, false,
						List.of(DraftedCode.chosenByTheUser("oauth2RegistrationId", "login configuration"))));
		// what the contents are made of: a knowledge base, a project, the systems and the data sources
		for (ToolCallback content : OssConfigurationArchitectContentTools.declareInsertTools(access, acl,
				contentHandlers)) {
			tools.add(content);
		}
		// the tools of an external MCP server, imported for the agents of the platform
		tools.add(OssConfigurationArchitectMcpTools.declareInsertTool(access));
		// the provider the platform searches the web with, which the administrator activates with its key
		tools.add(OssConfigurationArchitectWebSearchTools.declareInsertTool(access));
		// the same entries, there already: the form opens on the one named and the administrator changes it
		tools.add(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(UsersGroup.class, USERS_GROUP_ENTITY,
				USERS_GROUP_DESCRIPTION, groupCanChange, false))
				.add(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(EditableUser.class, USER_ENTITY,
						USER_DESCRIPTION, userCanChange, false));
		for (ToolCallback content : OssConfigurationArchitectContentTools.declareUpdateTools(access, contentHandlers)) {
			tools.add(content);
		}
		tools.add(OssConfigurationArchitectMcpTools.declareUpdateTool(access));
		// the MCP servers of a product the platform has no connector of, looked for in their public registry
		tools.add(OssConfigurationArchitectMcpRegistryTool.declareTool(mcpServersRegistry));
		// a page of the application, shown on the administrator's screen under the window of the conversation
		tools.add(OssConfigurationArchitectPagesTool.declareTool());
		// the guides the agent reads: what the software can do, and the administrator's guides
		// of the content systems and of the single sign-on providers, a tool each
		for (ToolCallback guide : OssConfigurationArchitectGuides.declareTools()) {
			tools.add(guide);
		}
		config.setInlineTools(tools.build());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Declaring the configuration architect agent config code:" + config.getCode() + " service:"
					+ config.getAgentServiceId() + " on prompt use:" + config.getMainLoopPromptUseCode()
					+ " model use:" + config.getUseChatModelWithUse() + " libraries:" + config.getLibraryTypeIds()
					+ " inline tools:" + config.getInlineTools().getToolNames());
		}
		return config;
	}

	/** The hidden network: the chat input adapter feeding the single agent, its controller and output node. */
	static GAgentsNetwork createNetwork() {
		final GAgentsNetwork network = new GAgentsNetwork();
		network.setCode(OSS_CONFIGURATION_ARCHITECT_NETWORK);
		network.setDescription(NETWORK_DESCRIPTION);
		network.setScenarioDescription(NETWORK_SCENARIO);
		// neither listed nor copied in the administration screens
		network.setHidden(true);
		network.setReadOnly(true);
		network.setAccessibleToAll(true);
		network.setAgentsNetworkServiceFactoryId(
				GReactiveChatAgentsNetworkServiceFactoryImpl.REACTIVE_CHAT_AGENTS_NETWORK);
		network.setMaxLoopIteration(MAX_LOOP_ITERATION);
		final AgentNetworkParticipant input = new AgentNetworkParticipant();
		input.setAgentConfigCode(ChatRuntimeDataQueryAdapterAgentService.CHAT_RUNTIME_DATA_QUERY_ADAPTER);
		input.setInputNode(true);
		input.setOutputNode(false);
		final AgentNetworkParticipant agent = new AgentNetworkParticipant();
		agent.setAgentConfigCode(OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG);
		agent.setInputNode(false);
		agent.setOutputNode(true);
		agent.setController(true);
		input.setCommunicationList(List.of(agent.getNetworkAgentName()));
		agent.setCommunicationList(List.of());
		network.setAgents(List.of(input, agent));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Created the configuration architect network code:" + network.getCode() + " hidden:"
					+ network.getHidden() + " input:" + input.getNetworkAgentName() + " -> agent:"
					+ agent.getNetworkAgentName());
		}
		return network;
	}
}
