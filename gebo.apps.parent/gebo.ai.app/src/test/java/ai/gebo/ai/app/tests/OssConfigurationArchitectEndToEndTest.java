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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import com.fasterxml.jackson.databind.ObjectMapper;

import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.tools.AskUserSingleChoiceQuestionTool;
import ai.gebo.architecture.architect.agents.configmonster.controllers.ConfigMonsterController;
import ai.gebo.config.architect.oss.agents.OssConfigurationArchitectAgentService;
import ai.gebo.config.architect.oss.config.OssConfigurationArchitectConfiguration;
import ai.gebo.config.architect.oss.pipelines.OssConfigurationArchitectPipeline;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseModelChoice;
import ai.gebo.llms.abstraction.layer.tests.TestChatModel;
import ai.gebo.llms.abstraction.layer.tests.TestChatModelConfiguration;
import ai.gebo.llms.abstraction.layer.tests.TestChatModelSupportServiceImpl;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineService;

/**
 * The configuration architect of the community version is told the configuration of
 * the platform in the prompt of each iteration of its loop, as it is then and read as
 * the administrator asking: the content systems, the users and their groups, the
 * knowledge bases and the chat profiles. A knowledge base created while the agent waits
 * for an answer of the administrator is in the prompt of the iteration that follows.
 * <p>
 * Its agent runs on the model the administrator gave the system architect role to,
 * and on the default one while no model has it.
 */
@TestPropertySource(properties = { "ai.gebo.agents.standard.enabled=true" })
public class OssConfigurationArchitectEndToEndTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String PIPELINE = OssConfigurationArchitectPipeline.OSS_CONFIGURATION_ARCHITECT_PIPELINE;
	private static final String ASKING_QUESTION = "GEBO_TEST_OSS_ARCHITECT_ASKING: ask me the provider first.";
	private static final String ANSWER = "GEBO_TEST_OSS_ARCHITECT_ANSWER";
	private static final String TOLD_THE_CHOICE = " chose: Ollama";
	private static final String KNOWLEDGE_BASE_LINE = "- knowledge base code: ";
	private static final String NOT_READABLE = "(this part of the configuration cannot be read now)";
	private static final Duration TIMEOUT = Duration.ofSeconds(120);
	@Autowired
	private IChatPipelineService chatPipelineService;
	@Autowired
	private ConfigMonsterController configMonster;
	@Autowired
	private OssConfigurationArchitectAgentService architectAgent;
	private final ObjectMapper objectMapper = new ObjectMapper();
	/** What the model was asked, call after call. */
	private final List<String> prompts = new CopyOnWriteArrayList<>();

	@Override
	protected void beforeEachCallback() throws Exception {
		TestChatModel.setGlobalToolCallLogic(prompt -> {
			prompts.add(String.valueOf(prompt));
			return prompt != null && prompt.contains(ASKING_QUESTION) && !prompt.contains(TOLD_THE_CHOICE)
					? List.of(new AssistantMessage.ToolCall("call-oss-architect-1", "function",
							AskUserSingleChoiceQuestionTool.TOOL_NAME, questionArguments()))
					: null;
		});
		TestChatModel.setGlobalResponseLogic(prompt -> {
			prompts.add(String.valueOf(prompt));
			return prompt != null && prompt.contains(TOLD_THE_CHOICE) ? ANSWER : "";
		});
	}

	@Override
	protected void afterEachCallback() throws Exception {
		TestChatModel.clearGlobalToolCallLogic();
		TestChatModel.clearGlobalResponseLogic();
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

		assertEquals(architectModel.getCode(), architectAgent.resolveAgentChatModel(agentConfig).getCode(),
				"the model given the system architect role");
	}
}
