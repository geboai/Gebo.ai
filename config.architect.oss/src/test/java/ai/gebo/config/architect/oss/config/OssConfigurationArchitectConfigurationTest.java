/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.mockito.Mockito;

import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.config.architect.oss.guides.OssConfigurationArchitectGuides;
import ai.gebo.config.architect.oss.guides.OssConfigurationArchitectGuides.Guide;
import ai.gebo.config.architect.oss.pipelines.OssConfigurationArchitectPipeline;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.security.services.IGAclSupport;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;
import ai.gebo.config.architect.oss.agents.OssConfigurationArchitectAgentService;
import ai.gebo.config.architect.oss.services.IMcpServersRegistryService;
import ai.gebo.llms.agent.standard.services.ChatRuntimeDataQueryAdapterAgentService;

/**
 * The configuration architect is a config monster pipeline over a hidden network
 * shaped as the standard agentic loop: the chat input adapter feeding one agent.
 */
public class OssConfigurationArchitectConfigurationTest {
	/** A users group and a user name no other entry by its code: nothing is asked. */
	private static final IEntityOperationAccessService NOTHING_ELSE_NAMED = (type, code) -> false;
	private static final IGAclSupport ACL = Mockito.mock(IGAclSupport.class);
	/** An installation with no content handler: the tools of the systems and of the data sources are none. */
	private static final List<IGContentManagementSystemHandler> NO_HANDLER = List.of();
	/** The directory has the group sales and the user anna. */
	private static GAgentConfig agentConfig() {
		return OssConfigurationArchitectConfiguration.createAgentConfig(NOTHING_ELSE_NAMED, ACL, NO_HANDLER,
				"sales"::equals, "anna"::equals, Mockito.mock(IMcpServersRegistryService.class));
	}

	private final OssConfigurationArchitectConfiguration configuration = new OssConfigurationArchitectConfiguration();

	@Test
	public void thePipelineGoesToTheHiddenNetwork() {
		final IConfigurationMonsterPipeline pipeline = configuration.ossConfigurationArchitectPipeline();
		final List<GAgentsNetwork> networks = configuration.ossConfigurationArchitectNetworkDataSource()
				.getConfigurations();

		assertEquals(OssConfigurationArchitectPipeline.OSS_CONFIGURATION_ARCHITECT_PIPELINE,
				pipeline.getPipelineId());
		assertEquals("AI Implementation Consultant", pipeline.getTitle());
		assertFalse(pipeline.getSubtitle().isBlank(), "what the administrator is to tell it");
		assertEquals(1, networks.size());
		final GAgentsNetwork network = networks.get(0);
		assertEquals(pipeline.getAgentsNetworkCode(), network.getCode());
		assertTrue(network.getHidden(), "neither listed nor copied in the administration screens");
		assertEquals(1, pipeline.getUIMenu(null).size(), "the agentic chat alone");
		assertEquals(ConversationOpeningMode.FIXED, pipeline.getConversationOpeningMode(),
				"the suggestions chosen by the state of the configuration, unless the installation says otherwise");
		assertEquals(ConversationOpeningMode.GENERATED,
				new OssConfigurationArchitectPipeline(ConversationOpeningMode.GENERATED).getConversationOpeningMode());
	}

	@Test
	public void theNetworkIsTheInputAdapterFeedingASingleLoopAgent() {
		final GAgentsNetwork network = OssConfigurationArchitectConfiguration.createNetwork();
		final GAgentConfig agentConfig = agentConfig();

		assertEquals(2, network.getAgents().size());
		final AgentNetworkParticipant input = network.getAgents().get(0);
		final AgentNetworkParticipant agent = network.getAgents().get(1);
		assertEquals(ChatRuntimeDataQueryAdapterAgentService.CHAT_RUNTIME_DATA_QUERY_ADAPTER,
				input.getAgentConfigCode());
		assertTrue(input.isInputNode());
		assertFalse(input.isOutputNode());
		assertEquals(List.of(agent.getNetworkAgentName()), input.getCommunicationList());
		assertEquals(agentConfig.getCode(), agent.getAgentConfigCode());
		assertTrue(agent.isOutputNode());
		assertTrue(agent.isController());
		assertTrue(agent.getCommunicationList().isEmpty());
		assertEquals(OssConfigurationArchitectAgentService.OSS_CONFIGURATION_ARCHITECT_AGENT_SERVICE,
				agentConfig.getAgentServiceId());
		assertEquals(ChatModelsUses.ARCHITECT, agentConfig.getUseChatModelWithUse());
	}

	@Test
	public void theAgentAsksTheAdministratorToInsertAUsersGroupAndAUser() {
		final GAgentConfig agentConfig = agentConfig();

		assertEquals(List.of("askUserInsertUsersGroup", "askUserInsertEditableUser"),
				agentConfig.getInlineTools().getToolNames().subList(0, 2));
		final String group = agentConfig.getInlineTools().find("askUserInsertUsersGroup").getToolDefinition()
				.inputSchema();
		assertTrue(group.contains("\"description\"") && group.contains("\"userIds\""), group);
		final String user = agentConfig.getInlineTools().find("askUserInsertEditableUser").getToolDefinition()
				.inputSchema();
		assertTrue(user.contains("\"username\"") && user.contains("\"roles\"") && user.contains("\"email\""), user);
		assertFalse(user.contains("assword"), "the password is written by the administrator in the form");
	}

	@Test
	public void theAgentAsksTheAdministratorToInsertAKnowledgeBaseAndAProjectAndSaysWhoReadsThem() {
		final GAgentConfig agentConfig = agentConfig();

		assertEquals(List.of("askUserInsertGKnowledgeBase", "askUserInsertGProject"),
				agentConfig.getInlineTools().getToolNames().subList(2, 4), "after the users group and the user");
		for (String tool : List.of("askUserInsertGKnowledgeBase", "askUserInsertGProject")) {
			final String schema = agentConfig.getInlineTools().find(tool).getToolDefinition().inputSchema();
			assertTrue(schema.contains("\"readerGroupCodes\"") && schema.contains("\"readerUsernames\"")
					&& schema.contains("\"readableByEveryone\""), schema);
			assertFalse(schema.contains("aclAliases"), "the stored list is the platform's to write: " + schema);
		}
		assertTrue(agentConfig.getInlineTools().find("askUserInsertGProject").getToolDefinition().inputSchema()
				.contains("\"rootKnowledgeBaseCode\""));
	}

	@Test
	public void theAgentAsksTheAdministratorToInsertTheConnectionToAnMcpServerItsToolsAreImportedFrom() {
		final GAgentConfig agentConfig = agentConfig();

		assertEquals("askUserInsertMCPClientConfig", agentConfig.getInlineTools().getToolNames().get(4),
				"after the knowledge base and the project");
		final String schema = agentConfig.getInlineTools().find("askUserInsertMCPClientConfig").getToolDefinition()
				.inputSchema();
		assertTrue(schema.contains("\"baseUrl\"") && schema.contains("\"transportType\""), schema);
		assertFalse(schema.contains("\"secretCode\""), "the credential is the administrator's: " + schema);
	}

	@Test
	public void theAgentAsksTheAdministratorToActivateTheProviderTheWebIsSearchedWith() {
		final GAgentConfig agentConfig = agentConfig();

		assertEquals("askUserInsertWebSearchProvider", agentConfig.getInlineTools().getToolNames().get(5),
				"after the connection to an MCP server, the last of the tools that insert");
		final String schema = agentConfig.getInlineTools().find("askUserInsertWebSearchProvider").getToolDefinition()
				.inputSchema();
		assertTrue(schema.contains("\"provider\"") && schema.contains("SEARXNG"), schema);
		assertFalse(schema.contains("\"apiKey\""), "the key of the provider is the administrator's: " + schema);
		assertFalse(agentConfig.getInlineTools().getToolNames().contains("askUserUpdateWebSearchProvider"),
				"another provider is activated with the same tool");
	}

	@Test
	public void theAgentAsksTheAdministratorToChangeEveryEntryItAsksToInsert() {
		final GAgentConfig agentConfig = agentConfig();

		assertEquals(List.of("askUserUpdateUsersGroup", "askUserUpdateEditableUser", "askUserUpdateGKnowledgeBase",
				"askUserUpdateGProject", "askUserUpdateMCPClientConfig"),
				agentConfig.getInlineTools().getToolNames().subList(6, 11), "after the tools that insert, in their order");
		for (String tool : agentConfig.getInlineTools().getToolNames().subList(6, 11)) {
			final String schema = agentConfig.getInlineTools().find(tool).getToolDefinition().inputSchema();
			assertTrue(schema.contains("\"code\""), schema);
			assertFalse(schema.contains("\"draft\""), "the administrator alone changes the data: " + schema);
		}
		// a users group and a user are found by the directory: nothing waits here, so only the answer tells
		final String noSuchGroup = agentConfig.getInlineTools().find("askUserUpdateUsersGroup").call("{\"code\":\"\"}");
		assertTrue(noSuchGroup.contains("The code is missing"), noSuchGroup);
	}

	@Test
	public void theAgentShowsThePagesOfTheApplication() {
		final GAgentConfig agentConfig = agentConfig();

		assertEquals("searchMcpServersRegistry", agentConfig.getInlineTools().getToolNames().get(11),
				"after the tools that configure: the MCP servers of a product with no connector");
		assertEquals("showAdministrationPage", agentConfig.getInlineTools().getToolNames().get(12),
				"after the tools that configure");
		final ToolDefinition tool = agentConfig.getInlineTools().find("showAdministrationPage").getToolDefinition();
		assertTrue(tool.inputSchema().contains("\"page\"") && tool.inputSchema().contains("ADMIN_USERS_AND_GROUPS")
				&& tool.inputSchema().contains("SETUP_ENTERPRISE_INTEGRATIONS"), tool.inputSchema());
		assertTrue(tool.description().contains("ADMIN_KNOWLEDGE_BASES_AND_PROJECTS (Admin > Knowledge bases & projects)"),
				tool.description());
	}

	@Test
	public void theAgentReadsTheGuidesEachWithItsTool() {
		final List<String> tools = agentConfig()
				.getInlineTools().getToolNames();

		assertEquals(OssConfigurationArchitectGuides.guides().stream().map(Guide::toolName).toList(),
				tools.subList(13, tools.size()), "after the tool that shows a page, in the order of the guides");
		assertTrue(tools.contains("readAdminGuideMcpServerConnection"), tools.toString());
		assertTrue(tools.contains("readUseCaseExamplesGuide"), tools.toString());
		assertTrue(tools.containsAll(List.of("readAdminGuideSharePointConnector", "readAdminGuideGlpiConnector",
				"readAdminGuideKeycloakSingleSignOn", "readAdminGuideMicrosoftSingleSignOn")), tools.toString());
	}
}
