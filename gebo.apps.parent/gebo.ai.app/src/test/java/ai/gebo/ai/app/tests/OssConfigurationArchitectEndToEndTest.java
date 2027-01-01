/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import com.fasterxml.jackson.databind.ObjectMapper;

import ai.gebo.acl.AclGrantType;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.tools.AskUserSingleChoiceQuestionTool;
import ai.gebo.architecture.architect.agents.configmonster.controllers.ConfigMonsterController;
import ai.gebo.architecture.architect.agents.model.WaitedEntityOperation;
import ai.gebo.config.architect.oss.agents.OssConfigurationArchitectAgentService;
import ai.gebo.config.architect.oss.config.OssConfigurationArchitectConfiguration;
import ai.gebo.config.architect.oss.guides.OssConfigurationArchitectGuides;
import ai.gebo.config.architect.oss.opening.OssConfigurationArchitectOpeningProvider;
import ai.gebo.config.architect.oss.pipelines.OssConfigurationArchitectPipeline;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectContentTools;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectMcpTools;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectPagesTool;
import ai.gebo.config.architect.oss.tools.OssConfigurationArchitectWebSearchTools;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.tests.TestChatModel;
import ai.gebo.llms.abstraction.layer.tests.TestChatModelConfiguration;
import ai.gebo.llms.abstraction.layer.tests.TestChatModelSupportServiceImpl;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GUserInterfaceNavigation;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.client.rest.controllers.GeboChatPipelinesController;
import ai.gebo.llms.chat.pipelines.config.ChatPipelinesConfiguration;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineConfiguration;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpening;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineService;
import ai.gebo.searxngsearch.handler.model.GSearxngSearchApiCredentials;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGAclSupport;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandlerRepositoryPattern;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;

/**
 * The configuration architect of the community version is told the configuration of
 * the platform in the prompt of each iteration of its loop, as it is then and read as
 * the administrator asking: the content systems, the users and their groups, the
 * knowledge bases and the chat profiles. A knowledge base created while the agent waits
 * for an answer of the administrator is in the prompt of the iteration that follows.
 * <p>
 * Its agent runs on the model the administrator gave the system architect role to,
 * and on the default one while no model has it.
 * <p>
 * It asks the administrator to insert a users group and a user it drafted: each form
 * is asked for with the draft, and the iteration that follows the insert reads the new
 * entry in the configuration.
 * <p>
 * It asks the same for what the contents are made of: a knowledge base it gives in
 * reading to the users group it is meant for, whose form is asked for with that access
 * list, and a content system, by the fast setup form of its type.
 */
@TestPropertySource(properties = { "ai.gebo.agents.standard.enabled=true" })
public class OssConfigurationArchitectEndToEndTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String PIPELINE = OssConfigurationArchitectPipeline.OSS_CONFIGURATION_ARCHITECT_PIPELINE;
	private static final String ASKING_QUESTION = "GEBO_TEST_OSS_ARCHITECT_ASKING: ask me the provider first.";
	private static final String ANSWER = "GEBO_TEST_OSS_ARCHITECT_ANSWER";
	private static final String TOLD_THE_CHOICE = " chose: Ollama";
	private static final String INSERTING = "GEBO_TEST_OSS_ARCHITECT_INSERTING: a group for the sales, and Ada in it.";
	private static final String INSERTED = "GEBO_TEST_OSS_ARCHITECT_INSERTED";
	private static final String BUILDING = "GEBO_TEST_OSS_ARCHITECT_BUILDING: a knowledge base for the readers group,"
			+ " then our GLPI at https://glpi.architect.test .";
	private static final String BUILT = "GEBO_TEST_OSS_ARCHITECT_BUILT";
	private static final String SEARCHING = "GEBO_TEST_OSS_ARCHITECT_SEARCHING: our people need the news of the web,"
			+ " we host a SearXNG at https://searx.architect.test .";
	private static final String SEARCH_READY = "GEBO_TEST_OSS_ARCHITECT_SEARCH_READY";
	private static final String INSERT_WEB_SEARCH_TOOL = "askUserInsertWebSearchProvider";
	/** The provider the administrator activated, as the configuration of the iterations that follow tells it. */
	private static final String WEB_SEARCH_LINE = "- web search provider: SEARXNG";
	private static final String INSERT_KNOWLEDGE_BASE_TOOL = "askUserInsertGKnowledgeBase";
	private static final String INSERT_GLPI_SYSTEM_TOOL = "askUserInsertFastGGlpiSystem";
	private static final String READERS_GROUP = "ARCHITECT_TEST_READERS";
	/** The knowledge base the administrator saved, as the configuration of the iterations that follow lists it. */
	private static final String READERS_KNOWLEDGE_BASE_LINE = "description: Architect test knowledge base of the readers";
	private static final String TOLD_THE_SYSTEM = "inserted the system of type ";
	private static final String INSERT_GROUP_TOOL = "askUserInsertUsersGroup";
	private static final String INSERT_USER_TOOL = "askUserInsertEditableUser";
	private static final String NEW_GROUP = "ARCHITECT_TEST_SALES";
	private static final String NEW_USER = "architect-test-ada@gebo.ai";
	private static final String GROUP_LINE = "- group code: " + NEW_GROUP;
	private static final String USER_LINE = "- user username: " + NEW_USER;
	private static final String KNOWLEDGE_BASE_LINE = "- knowledge base code: ";
	private static final String NOT_READABLE = "(this part of the configuration cannot be read now)";
	private static final Duration TIMEOUT = Duration.ofSeconds(120);
	@Autowired
	private IChatPipelineService chatPipelineService;
	@Autowired
	private ConfigMonsterController configMonster;
	@Autowired
	private OssConfigurationArchitectAgentService architectAgent;
	@Autowired
	private IGUsersAdminService usersAdmin;
	@Autowired
	private IGAclSupport acl;
	@Autowired
	private IEntityOperationAccessService entityAccess;
	@Autowired
	private IGContentManagementSystemHandlerRepositoryPattern contentHandlers;
	private final ObjectMapper objectMapper = new ObjectMapper();
	private static final String READING_GUIDE = "Guide me to connect our GLPI helpdesk glpi.architect.test (architect test)";
	private static final String GUIDE_TOOL = "readAdminGuideGlpiConnector";
	/** An address of GLPI only its guide gives. */
	private static final String GUIDE_ADDRESS = "https://<your-glpi>/front/oauthclient.php";
	/** What the tool reading the guide returned to the model, call after call. */
	private final List<String> guideRead = new CopyOnWriteArrayList<>();
	/** The page of the guide on the host the administrator gave, and a page no guide writes. */
	private static final String GUIDED_ADDRESS = "https://glpi.architect.test/front/oauthclient.php";
	private static final String MADE_UP_ADDRESS = "https://glpi.architect.test/front/architect-made-up.php";
	private static final String GUIDED = "In GLPI open Setup > OAuth clients (architect test answer) at "
			+ GUIDED_ADDRESS + " and not at " + MADE_UP_ADDRESS + " .";
	/** What the model was asked, call after call. */
	private static final String FORM_SENTENCE = "Insert a new users group";
	private final List<String> prompts = new CopyOnWriteArrayList<>();
	private static final String SHOWING_PAGE = "Where do I manage the users? (architect test page)";
	private static final String SHOW_PAGE_TOOL = OssConfigurationArchitectPagesTool.SHOW_PAGE_TOOL;
	private static final String PAGE_SHOWN = "The users and the groups are on the page now open under this chat (architect test answer).";
	/** What the tool showing a page returned to the model, call after call. */
	private final List<String> pageShown = new CopyOnWriteArrayList<>();
	/** What the model writing the opening of a conversation is asked. */
	private static final String OPENING_REQUEST = "Write the opening of this conversation.";
	private static final String GENERATED_OPENING = "INTRODUCTION: Qui configuri Gebo.ai (architect test opening).\n"
			+ "SUGGESTION: Parti dalla mia azienda || Spiegami il sistema e chiedimi della mia azienda.\n"
			+ "SUGGESTION: Collega i documenti || Quali sorgenti posso collegare?\n";
	@Autowired
	private GeboChatPipelinesController pipelinesController;
	@Autowired
	private ChatPipelinesConfiguration chatPipelinesConfiguration;

	@Override
	protected void beforeEachCallback() throws Exception {
		guideRead.clear();
		pageShown.clear();
		// what the tools returned to the model: the contents of a prompt do not carry it
		TestChatModel.setGlobalPromptObserver(prompt -> prompt.getInstructions().stream()
				.filter(ToolResponseMessage.class::isInstance).map(ToolResponseMessage.class::cast)
				.flatMap(x -> x.getResponses().stream()).forEach(x -> {
					if (GUIDE_TOOL.equals(x.name())) {
						guideRead.add(x.responseData());
					} else if (SHOW_PAGE_TOOL.equals(x.name())) {
						pageShown.add(x.responseData());
					}
				}));
		TestChatModel.setGlobalToolCallLogic(prompt -> {
			prompts.add(String.valueOf(prompt));
			if (prompt != null && prompt.contains(READING_GUIDE)) {
				// the guide of the system is read once, then the answer is written from it
				return guideRead.isEmpty()
						? List.of(new AssistantMessage.ToolCall("call-oss-architect-guide", "function", GUIDE_TOOL, "{}"))
						: null;
			}
			if (prompt != null && prompt.contains(SHOWING_PAGE)) {
				// the page is shown once, then the answer tells what is on it
				return pageShown.isEmpty() ? List.of(new AssistantMessage.ToolCall("call-oss-architect-page", "function",
						SHOW_PAGE_TOOL, "{\"page\":\"ADMIN_USERS_AND_GROUPS\"}")) : null;
			}
			if (prompt != null && prompt.contains(SEARCHING)) {
				// the provider is proposed once: then the configuration tells it is active
				return prompt.contains(WEB_SEARCH_LINE) ? null
						: List.of(new AssistantMessage.ToolCall("call-oss-architect-web-search", "function",
								INSERT_WEB_SEARCH_TOOL, webSearchDraftArguments()));
			}
			if (prompt != null && prompt.contains(BUILDING)) {
				// the knowledge base for its group first, then the system its contents come from
				if (!prompt.contains(READERS_KNOWLEDGE_BASE_LINE)) {
					return List.of(new AssistantMessage.ToolCall("call-oss-architect-kb", "function",
							INSERT_KNOWLEDGE_BASE_TOOL, knowledgeBaseDraftArguments()));
				}
				return prompt.contains(TOLD_THE_SYSTEM) ? null
						: List.of(new AssistantMessage.ToolCall("call-oss-architect-system", "function",
								INSERT_GLPI_SYSTEM_TOOL, systemDraftArguments()));
			}
			if (prompt != null && prompt.contains(INSERTING)) {
				// the group first, then, once it is in the configuration, the user
				if (!prompt.contains(GROUP_LINE)) {
					return List.of(new AssistantMessage.ToolCall("call-oss-architect-group", "function",
							INSERT_GROUP_TOOL, groupDraftArguments()));
				}
				return prompt.contains(USER_LINE) ? null
						: List.of(new AssistantMessage.ToolCall("call-oss-architect-user", "function",
								INSERT_USER_TOOL, userDraftArguments()));
			}
			return prompt != null && prompt.contains(ASKING_QUESTION) && !prompt.contains(TOLD_THE_CHOICE)
					? List.of(new AssistantMessage.ToolCall("call-oss-architect-1", "function",
							AskUserSingleChoiceQuestionTool.TOOL_NAME, questionArguments()))
					: null;
		});
		TestChatModel.setGlobalResponseLogic(prompt -> {
			prompts.add(String.valueOf(prompt));
			if (prompt != null && prompt.contains(OPENING_REQUEST)) {
				return GENERATED_OPENING;
			}
			if (prompt != null && prompt.contains(READING_GUIDE)) {
				return guideRead.isEmpty() ? "" : GUIDED;
			}
			if (prompt != null && prompt.contains(SHOWING_PAGE)) {
				return pageShown.isEmpty() ? "" : PAGE_SHOWN;
			}
			if (prompt != null && prompt.contains(SEARCHING)) {
				return prompt.contains(WEB_SEARCH_LINE) ? SEARCH_READY : "";
			}
			if (prompt != null && prompt.contains(BUILDING)) {
				return prompt.contains(READERS_KNOWLEDGE_BASE_LINE) && prompt.contains(TOLD_THE_SYSTEM) ? BUILT : "";
			}
			if (prompt != null && prompt.contains(INSERTING)) {
				return prompt.contains(GROUP_LINE) && prompt.contains(USER_LINE) ? INSERTED : "";
			}
			return prompt != null && prompt.contains(TOLD_THE_CHOICE) ? ANSWER : "";
		});
	}

	@Override
	protected void afterEachCallback() throws Exception {
		TestChatModel.clearGlobalToolCallLogic();
		TestChatModel.clearGlobalResponseLogic();
		TestChatModel.clearGlobalPromptObserver();
	}

	private String questionArguments() {
		try {
			return objectMapper.writeValueAsString(Map.of("question", "Which provider?", "whyNeeded", "To set it up.",
					"options", List.of(Map.of("label", "Ollama", "description", "Local models"),
							Map.of("label", "OpenAI", "description", "Remote models")),
					"customAnswerAllowed", false, "mandatory", true));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private String groupDraftArguments() {
		try {
			return objectMapper.writeValueAsString(Map.of("dialog",
					Map.of("stepTitle", "The sales group", "stepDetailedIndications", "Write its code and check who is in it"),
					"draft", Map.of("code", "made-up", "description", "Sales", "userIds", List.of(DEFAULT_ALL_ROLES_USER)),
					"whyNeeded", "The sales people are given their contents through it"));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private String knowledgeBaseDraftArguments() {
		try {
			return objectMapper.writeValueAsString(Map.of("dialog",
					Map.of("stepTitle", "The knowledge base", "stepDetailedIndications", "Check who reads it"), "draft",
					Map.of("description", "Architect test knowledge base of the readers", "aclAliases", List.of(987654)),
					"readerGroupCodes", List.of(READERS_GROUP), "whyNeeded", "The readers find their documents in it"));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private String systemDraftArguments() {
		try {
			return objectMapper.writeValueAsString(Map.of("dialog",
					Map.of("stepTitle", "Our GLPI", "stepDetailedIndications", "Write the credentials"), "draft",
					Map.of("description", "Architect test GLPI", "baseUri", "https://glpi.architect.test"),
					"whyNeeded", "The tickets are read from it"));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private String webSearchDraftArguments() {
		try {
			return objectMapper.writeValueAsString(Map.of("dialog",
					Map.of("stepTitle", "The web search", "stepDetailedIndications", "Check the address and activate it"),
					"draft", Map.of("provider", "SEARXNG", "baseUrl", "https://searx.architect.test"), "whyNeeded",
					"The chats search the web with it"));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private String userDraftArguments() {
		try {
			return objectMapper.writeValueAsString(Map.of("dialog",
					Map.of("stepTitle", "Ada", "stepDetailedIndications", "Write her password"), "draft",
					Map.of("username", NEW_USER, "name", "Ada", "sourname", "Lovelace", "email", NEW_USER, "roles",
							List.of("USER"), "authProvider", "local"),
					"whyNeeded", "She is in the sales"));
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	/** The administrator did what the form of the waited condition asked: the run goes on, told so. */
	private List<GeboChatMessageEnvelope> inserted(String chat, NetworkOfAgentsSuspendedState state, String code,
			String description) throws Exception {
		final AgentSuspendedWaitingConditionReactionDto done = new AgentSuspendedWaitingConditionReactionDto();
		done.setConditionId(state.getConditions().get(0).getConditionId());
		done.setConditionType(WaitedEntityOperation.CONDITION_TYPE);
		done.setAttributes(
				new LinkedHashMap<>(Map.of("feedbackAction", "INSERTED", "code", code, "description", description)));
		final NetworkOfAgentsSuspendedStateReaction reaction = new NetworkOfAgentsSuspendedStateReaction();
		reaction.setNetworkOfAgentsBlockId(state.getNetworkOfAgentsBlockId());
		reaction.setReactions(List.of(done));
		final GeboChatRequest respawn = request(chat, "Done");
		respawn.setNetworkOfAgentsSuspendedStateReaction(reaction);
		return chatPipelineService.streamingRespawnAgenticChat(PIPELINE, respawn, new LinkedHashMap<>()).collectList()
				.block(TIMEOUT);
	}

	/** The form the agent asked to open, with its draft. */
	private Map<String, Object> askedForm(NetworkOfAgentsSuspendedState state, String entity) {
		assertEquals(1, state.getConditions().size(), "one operation at a time");
		assertEquals(WaitedEntityOperation.CONDITION_TYPE, state.getConditions().get(0).getConditionType());
		final Map<String, Object> asked = state.getConditions().get(0).getAttributes();
		assertEquals(entity, asked.get("entityAlias"), "the form the UI registers by this name");
		assertEquals("NEW", asked.get("uiAction"));
		return asked;
	}

	private GKnowledgeBase aKnowledgeBase(String description) throws Exception {
		final GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setDescription(description);
		return persistentObjectManager.insert(knowledgeBase);
	}

	private static GeboChatRequest request(String chat, String query) {
		final GeboChatRequest request = new GeboChatRequest();
		request.setUserChatContextCode(chat);
		request.setQuery(query);
		return request;
	}

	/** The prompts of the agent's iterations: the ones carrying the configuration. */
	private List<String> iterationPrompts() {
		return prompts.stream().filter(x -> x.contains("# Knowledge bases") && x.contains(ASKING_QUESTION)).toList();
	}

	@Test
	public void eachIterationIsToldTheConfigurationAsItIsThen() throws Exception {
		final GKnowledgeBase first = aKnowledgeBase("Architect test knowledge base before the question");
		final String chat = configMonster.createConfigMonsterChat(PIPELINE).getCode();

		// the first iteration asks the administrator a question: the run waits
		chatPipelineService.streamingChat(PIPELINE, request(chat, ASKING_QUESTION), new LinkedHashMap<>()).collectList()
				.block(TIMEOUT);
		final NetworkOfAgentsSuspendedState state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the network waits for the answer"));
		final List<String> beforeTheAnswer = iterationPrompts();
		assertFalse(beforeTheAnswer.isEmpty(), "the first iteration carries the configuration: " + prompts);
		final String firstPrompt = beforeTheAnswer.get(beforeTheAnswer.size() - 1);
		assertTrue(firstPrompt.contains(KNOWLEDGE_BASE_LINE + first.getCode()), firstPrompt);
		assertTrue(firstPrompt.contains("# Content systems"), firstPrompt);
		assertTrue(firstPrompt.contains("# Users and groups"), firstPrompt);
		assertTrue(firstPrompt.contains("- user username: " + DEFAULT_ALL_ROLES_USER),
				"the whole directory: read as the administrator asking. " + firstPrompt);
		assertTrue(firstPrompt.contains("# Chat profiles"), firstPrompt);
		assertTrue(firstPrompt.contains("# MCP servers"), firstPrompt);
		assertFalse(firstPrompt.contains(NOT_READABLE), firstPrompt);

		// the configuration changes while the agent waits
		final GKnowledgeBase second = aKnowledgeBase("Architect test knowledge base after the question");
		assertFalse(firstPrompt.contains(second.getCode()), firstPrompt);
		prompts.clear();
		final AgentSuspendedWaitingConditionReactionDto chosen = new AgentSuspendedWaitingConditionReactionDto();
		chosen.setConditionId(state.getConditions().get(0).getConditionId());
		chosen.setConditionType(state.getConditions().get(0).getConditionType());
		chosen.setAttributes(new LinkedHashMap<>(Map.of("chosenOption", "Ollama")));
		final NetworkOfAgentsSuspendedStateReaction reaction = new NetworkOfAgentsSuspendedStateReaction();
		reaction.setNetworkOfAgentsBlockId(state.getNetworkOfAgentsBlockId());
		reaction.setReactions(List.of(chosen));
		final GeboChatRequest respawn = request(chat, "Ollama");
		respawn.setNetworkOfAgentsSuspendedStateReaction(reaction);
		final List<GeboChatMessageEnvelope> streamed = chatPipelineService
				.streamingRespawnAgenticChat(PIPELINE, respawn, new LinkedHashMap<>()).collectList().block(TIMEOUT);
		final GeboChatResponse answer = streamed.stream()
				.filter(x -> x.isLastMessage() && x.getContent() instanceof GeboChatResponse)
				.map(x -> (GeboChatResponse) x.getContent()).reduce((a, b) -> b).orElse(null);
		assertNotNull(answer, "the respawn ends with its response");
		assertTrue(String.valueOf(answer.getQueryResponse()).contains(ANSWER), answer.getQueryResponse());

		// the iteration that follows is told the configuration as it is now
		final List<String> afterTheAnswer = iterationPrompts();
		assertFalse(afterTheAnswer.isEmpty(), "the next iteration carries the configuration: " + prompts);
		final String nextPrompt = afterTheAnswer.get(afterTheAnswer.size() - 1);
		assertTrue(nextPrompt.contains(TOLD_THE_CHOICE), nextPrompt);
		assertTrue(nextPrompt.contains(KNOWLEDGE_BASE_LINE + first.getCode()), nextPrompt);
		assertTrue(nextPrompt.contains(KNOWLEDGE_BASE_LINE + second.getCode()), nextPrompt);
		assertFalse(nextPrompt.contains(NOT_READABLE), nextPrompt);
	}

	@Test
	public void theAgentRunsOnTheSystemArchitectModel() throws Exception {
		final GAgentConfig agentConfig = architectAgent.getAccessibleConfigurations().stream()
				.filter(x -> OssConfigurationArchitectConfiguration.OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG
						.equals(x.getCode()))
				.findFirst().orElseThrow(() -> new AssertionError("the agent of the architect is declared"));
		assertEquals(ChatModelsUses.ARCHITECT, agentConfig.getUseChatModelWithUse());
		assertEquals(DEFAULT_TEST_CHAT_MODEL_CODE, architectAgent.resolveAgentChatModel(agentConfig).getCode(),
				"no model has the system architect role: the default one");

		final TestChatModelConfiguration architectModel = new TestChatModelConfiguration();
		architectModel.setModelTypeCode(TestChatModelSupportServiceImpl.TEST_CONFIGURABLE_CHAT_MODEL_SERVICE);
		architectModel.setChoosedModel(new GBaseModelChoice());
		architectModel.getChoosedModel().setCode(TestChatModelSupportServiceImpl.TEST_MODEL_001);
		architectModel.setDefaultModel(false);
		architectModel.setCode("oss-architect-test-model");
		architectModel.setForUses(List.of(ChatModelsUses.ARCHITECT));
		chatModelRuntimeDao.addRuntimeByConfig(architectModel);
		try {
			assertEquals(architectModel.getCode(), architectAgent.resolveAgentChatModel(agentConfig).getCode(),
					"the model given the system architect role");
		} finally {
			// the other tests run on the default model, or give the role to a model of their own
			chatModelRuntimeDao.deleteByCode(architectModel.getCode());
		}
	}

	@Test
	public void itAsksToInsertAUsersGroupAndThenAUser() throws Exception {
		final String chat = configMonster.createConfigMonsterChat(PIPELINE).getCode();

		// the first iteration drafts the group: the run waits for the administrator
		chatPipelineService.streamingChat(PIPELINE, request(chat, INSERTING), new LinkedHashMap<>()).collectList()
				.block(TIMEOUT);
		NetworkOfAgentsSuspendedState state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the agent waits for the group to be inserted"));
		Map<String, Object> asked = askedForm(state, OssConfigurationArchitectConfiguration.USERS_GROUP_ENTITY);
		assertEquals("users group", asked.get("entityDescription"));
		assertEquals("The sales group", asked.get("stepTitle"));
		Map<?, ?> draft = (Map<?, ?>) asked.get("draft");
		assertEquals("Sales", draft.get("description"));
		assertEquals(List.of(DEFAULT_ALL_ROLES_USER), draft.get("userIds"));
		assertFalse(draft.containsKey("code"), "the platform writes the code of the group when it is saved");

		// the administrator saves the form, which inserts the group as its REST service does
		final UsersGroup group = new UsersGroup();
		group.setCode(NEW_GROUP);
		group.setDescription("Sales");
		group.setUserIds(List.of(DEFAULT_ALL_ROLES_USER));
		usersAdmin.insertGroup(group);
		prompts.clear();
		inserted(chat, state, NEW_GROUP, "Sales");

		// the iteration that follows reads the group in the configuration and drafts the user
		assertTrue(prompts.stream().anyMatch(x -> x.contains(INSERTING) && x.contains(GROUP_LINE)
				&& x.contains("inserted the users group with code: " + NEW_GROUP)), String.valueOf(prompts));
		state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the agent waits for the user to be inserted"));
		asked = askedForm(state, OssConfigurationArchitectConfiguration.USER_ENTITY);
		assertEquals("user", asked.get("entityDescription"));
		draft = (Map<?, ?>) asked.get("draft");
		assertEquals(NEW_USER, draft.get("username"));
		assertEquals("Ada", draft.get("name"));
		assertEquals("Lovelace", draft.get("sourname"));
		assertEquals(List.of("USER"), draft.get("roles"));
		assertEquals("local", draft.get("authProvider"));
		assertFalse(draft.keySet().stream().anyMatch(x -> String.valueOf(x).toLowerCase().contains("password")),
				"the password is the administrator's to write");

		final EditableUser user = new EditableUser();
		user.setUsername(NEW_USER);
		user.setName("Ada");
		user.setSourname("Lovelace");
		user.setEmail(NEW_USER);
		user.setRoles(List.of("USER"));
		user.setAuthProvider(AuthProvider.local);
		usersAdmin.insertUser(user, "A-password-of-the-test-1");
		prompts.clear();
		final List<Message> readByTheModel = new CopyOnWriteArrayList<>();
		TestChatModel.setGlobalPromptObserver(prompt -> readByTheModel.addAll(prompt.getInstructions()));
		final List<GeboChatMessageEnvelope> streamed;
		try {
			streamed = inserted(chat, state, NEW_USER, "Ada Lovelace");
		} finally {
			TestChatModel.clearGlobalPromptObserver();
		}
		// the forms opened before are told as what its tools put to the administrator: read as
		// answers of its own, a model writes the sentence again and calls no tool
		assertTrue(readByTheModel.stream().noneMatch(x -> x.getMessageType() == MessageType.ASSISTANT
				&& String.valueOf(x.getText()).contains(FORM_SENTENCE)), readByTheModel.toString());
		assertTrue(readByTheModel.stream().anyMatch(x -> x.getMessageType() == MessageType.USER
				&& x.getText().contains("you called one of your tools") && x.getText().contains(FORM_SENTENCE)),
				readByTheModel.toString());

		final GeboChatResponse answer = streamed.stream()
				.filter(x -> x.isLastMessage() && x.getContent() instanceof GeboChatResponse)
				.map(x -> (GeboChatResponse) x.getContent()).reduce((a, b) -> b).orElse(null);
		assertNotNull(answer, "the agent goes on once the user is inserted");
		assertTrue(String.valueOf(answer.getQueryResponse()).contains(INSERTED), answer.getQueryResponse());
		assertTrue(prompts.stream().anyMatch(x -> x.contains(USER_LINE) && x.contains(GROUP_LINE)
				&& x.contains("inserted the user with code: " + NEW_USER)), String.valueOf(prompts));
		// what the agent drafted can be verified in the configuration: the e-mail and the provider too
		assertTrue(prompts.stream().anyMatch(x -> x.contains(USER_LINE + " | name: Ada Lovelace | e-mail: " + NEW_USER
				+ " | authentication provider: local")), String.valueOf(prompts));
		assertTrue(chatPipelineService.pendingNetworkOfAgentsSuspension(chat).isEmpty(), "nothing else is waited");
	}

	@Test
	public void itAsksToInsertAKnowledgeBaseForItsGroupAndThenASystemByItsFastForm() throws Exception {
		final List<String> tools = architectAgent.getAccessibleConfigurations().stream()
				.filter(x -> OssConfigurationArchitectConfiguration.OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG
						.equals(x.getCode()))
				.findFirst().orElseThrow(() -> new AssertionError("the agent of the architect is declared"))
				.getInlineTools().getToolNames();
		// the types of the content handlers of the application, each with its tools
		assertTrue(tools.containsAll(List.of(INSERT_KNOWLEDGE_BASE_TOOL, "askUserInsertGProject",
				INSERT_GLPI_SYSTEM_TOOL, "askUserInsertGGlpiProjectEndpoint", "askUserInsertGFilesystemProjectEndpoint",
				"askUserInsertGSharepointProjectEndpoint", "askUserInsertFastGSharepointContentManagementSystem")),
				tools.toString());
		assertFalse(tools.contains("askUserInsertGUserspaceProjectEndpoint"),
				"the space of a user is written by the platform: " + tools);
		// every handler telling the request of its fast setup has the tool of its fast form
		assertTrue(tools.containsAll(List.of("askUserInsertFastGAwsS3System", "askUserInsertFastGConfluenceSystem",
				"askUserInsertFastGGitHubSystem", "askUserInsertFastGGoogleDriveSystem",
				"askUserInsertFastGJiraSystem", "askUserInsertFastGOpenProjectSystem",
				"askUserInsertFastGRedmineSystem", "askUserInsertFastGWebdavContentManagementSystem",
				"askUserInsertFastGZammadSystem")), tools.toString());
		assertFalse(tools.contains("askUserInsertFastGGitContentManagementSystem"),
				"a type with no fast setup has no such tool: " + tools);
		// a system is drafted by what the request of its fast setup marks: for Confluence also
		// which Confluence it is, so that the form opens on the cloud one when it is; never the credentials
		final JsonNode confluence = objectMapper.readTree(OssConfigurationArchitectContentTools
				.declareInsertTools(entityAccess, acl, contentHandlers.getImplementations()).stream()
				.filter(x -> "askUserInsertFastGConfluenceSystem".equals(x.getToolDefinition().name())).findFirst()
				.orElseThrow(() -> new AssertionError("the tool of the fast form of Confluence is declared"))
				.getToolDefinition().inputSchema()).path("properties").path("draft").path("properties");
		final List<String> drafted = new ArrayList<>();
		confluence.fieldNames().forEachRemaining(drafted::add);
		assertEquals(List.of("baseUri", "confluenceVersion", "description"), drafted.stream().sorted().toList(),
				"the name, the address and the version, not the username, the password or the token");
		assertEquals(List.of("ONPREMISE7X", "CLOUD"), objectMapper.convertValue(
				confluence.path("confluenceVersion").path("enum"), List.class), confluence.toString());
		assertTrue(confluence.path("confluenceVersion").path("description").asText().contains(".atlassian.net"),
				"the model is told when it is the cloud one: " + confluence);
		// every entry can be put to the administrator to be changed: a system by its whole form
		assertTrue(tools.containsAll(List.of("askUserUpdateUsersGroup", "askUserUpdateEditableUser",
				"askUserUpdateGKnowledgeBase", "askUserUpdateGProject", "askUserUpdateGGlpiSystem",
				"askUserUpdateGGitContentManagementSystem", "askUserUpdateGGlpiProjectEndpoint")), tools.toString());
		// a system with no connector is reached by the tools of its MCP server: looked for, then proposed
		assertTrue(tools.containsAll(List.of("searchMcpServersRegistry", "readAdminGuideMcpServerConnection",
				"askUserInsertMCPClientConfig", "askUserUpdateMCPClientConfig")), tools.toString());
		final String mcpServerSchema = OssConfigurationArchitectMcpTools.declareInsertTool(entityAccess)
				.getToolDefinition().inputSchema();
		assertTrue(mcpServerSchema.contains("baseUrl") && mcpServerSchema.contains("apiKeyHeaderName")
				&& mcpServerSchema.contains("STREAMABLE_HTTP"), mcpServerSchema);
		assertFalse(mcpServerSchema.contains("secretCode"), "its credential is the administrator's: " + mcpServerSchema);
		final UsersGroup readers = new UsersGroup();
		readers.setCode(READERS_GROUP);
		readers.setDescription("Readers");
		readers.setUserIds(List.of(DEFAULT_ALL_ROLES_USER));
		usersAdmin.insertGroup(readers);
		final String chat = configMonster.createConfigMonsterChat(PIPELINE).getCode();

		// the first iteration drafts the knowledge base and says who reads it
		chatPipelineService.streamingChat(PIPELINE, request(chat, BUILDING), new LinkedHashMap<>()).collectList()
				.block(TIMEOUT);
		NetworkOfAgentsSuspendedState state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the agent waits for the knowledge base to be inserted"));
		Map<String, Object> asked = askedForm(state, OssConfigurationArchitectContentTools.KNOWLEDGE_BASE_ENTITY);
		assertEquals("knowledge base", asked.get("entityDescription"));
		Map<?, ?> draft = (Map<?, ?>) asked.get("draft");
		assertEquals("Architect test knowledge base of the readers", draft.get("description"));
		@SuppressWarnings("unchecked")
		final List<Integer> draftedAcl = (List<Integer>) draft.get("aclAliases");
		assertNotNull(draftedAcl, "the form opens with the access list of who the agent named: " + draft);
		assertFalse(draftedAcl.contains(987654), "written by the platform, not by the model: " + draftedAcl);
		assertEquals(List.of(READERS_GROUP), acl.describe(draftedAcl, AclGrantType.READ).groups());
		assertFalse(acl.describe(draftedAcl, null).everyone(), "kept to the group it is meant for");
		assertEquals(Boolean.FALSE, draft.get("aclInherited"), "its own list");

		// the administrator saves the form as it opened
		final GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setDescription("Architect test knowledge base of the readers");
		knowledgeBase.setAclAliases(draftedAcl);
		knowledgeBase.setAclInherited(false);
		final String code = persistentObjectManager.insert(knowledgeBase).getCode();
		prompts.clear();
		inserted(chat, state, code, knowledgeBase.getDescription());

		// the iteration that follows reads who the knowledge base is given to, and drafts the system
		assertTrue(prompts.stream().anyMatch(x -> x.contains(KNOWLEDGE_BASE_LINE + code)
				&& x.contains("access: READ to groups " + READERS_GROUP)), String.valueOf(prompts));
		state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the agent waits for the system to be inserted"));
		asked = askedForm(state,
				OssConfigurationArchitectContentTools.FAST_SYSTEM_FORM_PREFIX + "GGlpiSystem");
		assertTrue(String.valueOf(asked.get("entityDescription")).startsWith("system of type "),
				String.valueOf(asked.get("entityDescription")));
		assertEquals(Map.of("description", "Architect test GLPI", "baseUri", "https://glpi.architect.test"),
				asked.get("draft"), "its name and its address: the credentials are the administrator's to write");

		prompts.clear();
		final List<GeboChatMessageEnvelope> streamed = inserted(chat, state, "architect-test-glpi",
				"Architect test GLPI");
		final GeboChatResponse answer = streamed.stream()
				.filter(x -> x.isLastMessage() && x.getContent() instanceof GeboChatResponse)
				.map(x -> (GeboChatResponse) x.getContent()).reduce((a, b) -> b).orElse(null);
		assertNotNull(answer, "the agent goes on once the system is inserted");
		assertTrue(String.valueOf(answer.getQueryResponse()).contains(BUILT), answer.getQueryResponse());
		assertTrue(prompts.stream().anyMatch(x -> x.contains(TOLD_THE_SYSTEM) && x.contains("architect-test-glpi")),
				String.valueOf(prompts));
		assertTrue(chatPipelineService.pendingNetworkOfAgentsSuspension(chat).isEmpty(), "nothing else is waited");
	}

	@Test
	public void itAsksToActivateTheProviderTheWebIsSearchedWith() throws Exception {
		assertTrue(architectAgent.getAccessibleConfigurations().stream()
				.filter(x -> OssConfigurationArchitectConfiguration.OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG
						.equals(x.getCode()))
				.findFirst().orElseThrow().getInlineTools().getToolNames().contains(INSERT_WEB_SEARCH_TOOL),
				"the tool of the web search");
		final String chat = configMonster.createConfigMonsterChat(PIPELINE).getCode();

		// the first iteration reads that the web is not searched yet, and proposes the provider it was told
		prompts.clear();
		chatPipelineService.streamingChat(PIPELINE, request(chat, SEARCHING), new LinkedHashMap<>()).collectList()
				.block(TIMEOUT);
		assertTrue(prompts.stream().anyMatch(x -> x.contains(SEARCHING) && x.contains("# Web search")
				&& x.contains("(no web search provider")), String.valueOf(prompts));
		final NetworkOfAgentsSuspendedState state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the agent waits for the provider to be activated"));
		final Map<String, Object> asked = askedForm(state,
				OssConfigurationArchitectWebSearchTools.WEB_SEARCH_PROVIDER_ENTITY);
		assertTrue(String.valueOf(asked.get("entityDescription")).startsWith("web search provider"),
				String.valueOf(asked.get("entityDescription")));
		assertEquals(Map.of("provider", "SEARXNG", "baseUrl", "https://searx.architect.test"), asked.get("draft"),
				"the provider and its address: the key is the administrator's to write");

		// the administrator activates it in the form, which saves its settings
		GSearxngSearchApiCredentials settings = new GSearxngSearchApiCredentials();
		settings.setDescription("Architect test SearXNG");
		settings.setBaseUrl("https://searx.architect.test");
		settings = persistentObjectManager.insert(settings);
		try {
			prompts.clear();
			final List<GeboChatMessageEnvelope> streamed = inserted(chat, state, settings.getCode(),
					"SearXNG (self-hosted)");
			final GeboChatResponse answer = streamed.stream()
					.filter(x -> x.isLastMessage() && x.getContent() instanceof GeboChatResponse)
					.map(x -> (GeboChatResponse) x.getContent()).reduce((a, b) -> b).orElse(null);
			assertNotNull(answer, "the agent goes on once the provider is activated");
			assertTrue(String.valueOf(answer.getQueryResponse()).contains(SEARCH_READY), answer.getQueryResponse());
			assertTrue(prompts.stream().anyMatch(x -> x.contains(WEB_SEARCH_LINE)),
					"the iteration that follows reads the provider in the configuration: " + prompts);
			assertTrue(chatPipelineService.pendingNetworkOfAgentsSuspension(chat).isEmpty(), "nothing else is waited");
		} finally {
			persistentObjectManager.delete(settings);
		}
	}

	@Test
	public void itReadsTheGuideOfASystemAndAnswersFromIt() throws Exception {
		// a model with the context of the ones in use: the guide fits the room left to the tools
		final TestChatModelConfiguration wideModel = new TestChatModelConfiguration();
		wideModel.setModelTypeCode(TestChatModelSupportServiceImpl.TEST_CONFIGURABLE_CHAT_MODEL_SERVICE);
		wideModel.setChoosedModel(new GBaseModelChoice());
		wideModel.getChoosedModel().setCode(TestChatModelSupportServiceImpl.TEST_MODEL_001);
		wideModel.setDefaultModel(false);
		wideModel.setCode("oss-architect-wide-test-model");
		wideModel.setContextLength(128000);
		wideModel.setForUses(List.of(ChatModelsUses.ARCHITECT));
		chatModelRuntimeDao.addRuntimeByConfig(wideModel);
		try {
			final GAgentConfig agentConfig = architectAgent.getAccessibleConfigurations().stream()
					.filter(x -> OssConfigurationArchitectConfiguration.OSS_CONFIGURATION_ARCHITECT_AGENT_CONFIG
							.equals(x.getCode()))
					.findFirst().orElseThrow(() -> new AssertionError("the agent of the architect is declared"));
			assertEquals(wideModel.getCode(), architectAgent.resolveAgentChatModel(agentConfig).getCode());
			assertTrue(architectAgent.resolveAgentChatModel(agentConfig).getContextLength() > 100000,
					"context: " + architectAgent.resolveAgentChatModel(agentConfig).getContextLength());
			final String chat = configMonster.createConfigMonsterChat(PIPELINE).getCode();

			final List<GeboChatMessageEnvelope> streamed = chatPipelineService
					.streamingChat(PIPELINE, request(chat, READING_GUIDE), new LinkedHashMap<>()).collectList()
					.block(TIMEOUT);

			assertTrue(chatPipelineService.pendingNetworkOfAgentsSuspension(chat).isEmpty(),
					"reading a guide does not wait for the administrator");
			assertFalse(guideRead.isEmpty(), "the model is given what the tool of the guide returned");
			final String withTheGuide = guideRead.get(0);
			assertTrue(withTheGuide.startsWith("# Gebo.ai: GLPI connection guide"), "the guide from its beginning");
			// the full text with one call; the platform writes the agent's reminder after a tool's result
			assertTrue(withTheGuide.startsWith(OssConfigurationArchitectGuides.read(OssConfigurationArchitectGuides
					.guides().stream().filter(x -> GUIDE_TOOL.equals(x.toolName())).findFirst().orElseThrow())),
					"the full text of the guide");
			assertTrue(withTheGuide.contains(GUIDE_ADDRESS), "with the addresses of the pages of GLPI");
			assertTrue(withTheGuide.contains("## Part A. In GLPI") && withTheGuide.contains("## Part B. In Gebo.ai")
					&& withTheGuide.contains("## URL references"), "the part in GLPI, the one in Gebo.ai, the addresses");
			assertTrue(withTheGuide.contains("**Setup** > **OAuth clients**"), "with the menu paths of GLPI");
			assertTrue(withTheGuide.contains("```\n# open a shell in the Gebo.ai container (local Docker installation)\ndocker exec"),
					"as Markdown, not quoted as a JSON string");
			final GeboChatResponse answer = streamed.stream()
					.filter(x -> x.isLastMessage() && x.getContent() instanceof GeboChatResponse)
					.map(x -> (GeboChatResponse) x.getContent()).reduce((a, b) -> b).orElse(null);
			assertNotNull(answer, "the request ends with its response");
			final String guided = String.valueOf(answer.getQueryResponse());
			assertTrue(guided.contains("In GLPI open Setup > OAuth clients (architect test answer)"), guided);
			assertTrue(guided.contains(GUIDED_ADDRESS),
					"the address of the guide on the host the administrator gave reaches the administrator: " + guided);
			assertFalse(guided.contains(MADE_UP_ADDRESS), "an address no guide writes is removed: " + guided);
		} finally {
			chatModelRuntimeDao.deleteByCode(wideModel.getCode());
		}
	}

	/**
	 * The architect shows a page of the application: the page is sent in the stream of the
	 * conversation, where the application showing it moves to the page, and the answer
	 * goes on without waiting for the administrator.
	 */
	@Test
	public void itShowsAPageOfTheApplicationBesideTheConversation() throws Exception {
		final String chat = configMonster.createConfigMonsterChat(PIPELINE).getCode();

		final List<GeboChatMessageEnvelope> streamed = chatPipelineService
				.streamingChat(PIPELINE, request(chat, SHOWING_PAGE), new LinkedHashMap<>()).collectList()
				.block(TIMEOUT);

		assertTrue(chatPipelineService.pendingNetworkOfAgentsSuspension(chat).isEmpty(),
				"showing a page does not wait for the administrator");
		final List<String> routes = streamed.stream().map(GeboChatMessageEnvelope::getContent)
				.filter(GUserInterfaceNavigation.class::isInstance)
				.map(x -> ((GUserInterfaceNavigation) x).getRoute()).toList();
		assertEquals(List.of("ui/admin/users-groups"), routes, "the page, once, in the stream of the conversation");
		assertEquals("GUserInterfaceNavigation",
				streamed.stream().filter(x -> x.getContent() instanceof GUserInterfaceNavigation).findFirst()
						.orElseThrow().getContentObjectType());
		assertFalse(pageShown.isEmpty(), "the model is told what the administrator has on screen");
		assertTrue(pageShown.get(0).startsWith("The page Admin > Users and groups is on the administrator's screen"),
				pageShown.get(0));
		final GeboChatResponse answer = streamed.stream()
				.filter(x -> x.isLastMessage() && x.getContent() instanceof GeboChatResponse)
				.map(x -> (GeboChatResponse) x.getContent()).reduce((a, b) -> b).orElse(null);
		assertNotNull(answer, "the request ends with its response");
		assertTrue(String.valueOf(answer.getQueryResponse()).contains(PAGE_SHOWN),
				String.valueOf(answer.getQueryResponse()));
	}

	/**
	 * A conversation with the architect opens with an introduction and suggested first
	 * questions, as the configuration of its pipeline says: the ones chosen by the state
	 * of the configuration, with no model call, unless it is configured for the ones a
	 * model writes, in the language of the interface of the administrator.
	 */
	@Test
	public void theConversationOpensAsTheConfigurationOfThePipelineSays() throws Exception {
		final ChatPipelineConfiguration pipeline = chatPipelinesConfiguration.getPipelines().stream()
				.filter(x -> PIPELINE.equals(x.getCode())).findFirst()
				.orElseThrow(() -> new AssertionError("the pipeline of the architect is registered"));
		assertEquals(ConversationOpeningMode.FIXED, pipeline.getConversationOpening(),
				"the mode of the architect is in the configuration of its pipeline");
		prompts.clear();

		final ConversationOpening fixed = pipelinesController.getConversationOpening(null, PIPELINE);

		assertEquals(ConversationOpeningMode.FIXED, fixed.getMode());
		assertEquals(PIPELINE, fixed.getPipelineId());
		assertFalse(fixed.isGenerated());
		assertTrue(List.of(OssConfigurationArchitectOpeningProvider.NOTHING_CONFIGURED,
				OssConfigurationArchitectOpeningProvider.NO_CHAT_PROFILE,
				OssConfigurationArchitectOpeningProvider.CONFIGURED).contains(fixed.getOpeningId()),
				"chosen by the state of the configuration: " + fixed.getOpeningId());
		assertNotNull(fixed.getIntroduction());
		assertEquals(4, fixed.getSuggestions().size());
		// asked to generate, a pipeline configured as fixed gives the same without a model
		assertFalse(pipelinesController.generateConversationOpening(null, PIPELINE, "it").isGenerated());
		assertTrue(prompts.isEmpty(), "no model is called for a fixed opening");
		// the chats of the users, on the default pipeline, open as they always did
		assertEquals(ConversationOpeningMode.NONE, pipelinesController.getConversationOpening(null, null).getMode());

		pipeline.setConversationOpening(ConversationOpeningMode.GENERATED);
		try {
			final ConversationOpening atOnce = pipelinesController.getConversationOpening(null, PIPELINE);
			assertEquals(ConversationOpeningMode.GENERATED, atOnce.getMode());
			assertFalse(atOnce.isGenerated(), "the fixed opening is shown while the model writes");
			assertEquals(fixed.getOpeningId(), atOnce.getOpeningId());
			assertTrue(prompts.isEmpty());

			final ConversationOpening generated = pipelinesController.generateConversationOpening(null, PIPELINE,
					"it");

			assertTrue(generated.isGenerated());
			assertEquals(ConversationOpeningMode.GENERATED, generated.getMode());
			assertEquals("Qui configuri Gebo.ai (architect test opening).", generated.getIntroduction());
			assertEquals(2, generated.getSuggestions().size());
			assertEquals("Parti dalla mia azienda", generated.getSuggestions().get(0).getLabel());
			assertEquals("Spiegami il sistema e chiedimi della mia azienda.",
					generated.getSuggestions().get(0).getQuestion());
			final String asked = prompts.stream().filter(x -> x.contains(OPENING_REQUEST)).findFirst()
					.orElseThrow(() -> new AssertionError("the model is asked to write the opening"));
			assertTrue(asked.contains("Write everything in Italian"), "in the language of the interface: " + asked);
			assertTrue(asked.contains("The AI Implementation Consultant of Gebo.ai"), asked);
			assertTrue(asked.contains("# Content systems") && asked.contains("# Knowledge bases")
					&& asked.contains("# Chat profiles"), "told the configuration as it is: " + asked);
			assertFalse(asked.contains("# Users"), "an opening names no person: " + asked);
		} finally {
			pipeline.setConversationOpening(ConversationOpeningMode.FIXED);
		}
	}

	/**
	 * A project whose parent is given the code of its knowledge base, the mistake seen
	 * live: the model is told in the result of the call, corrects the draft, and only then
	 * the form opens.
	 */
	@Test
	public void aWrongCodeInADraftIsToldToTheModelWhichCorrectsIt() throws Exception {
		final String placing = "GEBO_TEST_OSS_ARCHITECT_PLACING: a project for the drawings.";
		final String insertProject = "askUserInsertGProject";
		final String knowledgeBase = aKnowledgeBase("Architect test knowledge base of the drawings").getCode();
		final Map<String, Object> right = Map.of("description", "Architect test drawings", "rootKnowledgeBaseCode",
				knowledgeBase);
		final Map<String, Object> wrong = new LinkedHashMap<>(right);
		wrong.put("parentProjectCode", knowledgeBase);
		final List<String> told = new CopyOnWriteArrayList<>();
		TestChatModel.setGlobalPromptObserver(prompt -> prompt.getInstructions().stream()
				.filter(ToolResponseMessage.class::isInstance).map(ToolResponseMessage.class::cast)
				.flatMap(x -> x.getResponses().stream()).filter(x -> insertProject.equals(x.name()))
				.forEach(x -> told.add(x.responseData())));
		TestChatModel.setGlobalToolCallLogic(prompt -> {
			if (prompt == null || !prompt.contains(placing)) {
				return null;
			}
			try {
				return List.of(new AssistantMessage.ToolCall("call-oss-architect-project-" + told.size(), "function",
						insertProject, objectMapper.writeValueAsString(Map.of("draft", told.isEmpty() ? wrong : right,
								"whyNeeded", "The drawings are kept in it"))));
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
		});
		final String chat = configMonster.createConfigMonsterChat(PIPELINE).getCode();

		chatPipelineService.streamingChat(PIPELINE, request(chat, placing), new LinkedHashMap<>()).collectList()
				.block(TIMEOUT);

		assertFalse(told.isEmpty(), "the wrong draft goes back to the model");
		assertTrue(told.get(0).contains("Field: parentProjectCode, code: " + knowledgeBase)
				&& told.get(0).contains("It is the code of a knowledge base, which the field rootKnowledgeBaseCode takes."),
				told.get(0));
		final NetworkOfAgentsSuspendedState state = chatPipelineService.pendingNetworkOfAgentsSuspension(chat)
				.orElseThrow(() -> new AssertionError("the form opens on the corrected draft"));
		assertEquals(right, askedForm(state, OssConfigurationArchitectContentTools.PROJECT_ENTITY).get("draft"));
	}
}
