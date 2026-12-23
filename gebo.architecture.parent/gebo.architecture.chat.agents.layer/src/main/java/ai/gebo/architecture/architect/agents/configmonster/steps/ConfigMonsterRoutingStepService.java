/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.steps;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.architect.agents.configmonster.ConfigMonsterConstants;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.DeliverableIntent;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineExecutionRuntimeData;
import ai.gebo.llms.chat.pipelines.model.IChatPipelineStepRuntimeData;
import ai.gebo.llms.chat.pipelines.model.IStepContribution;
import ai.gebo.llms.chat.pipelines.model.ModelUseInfos;
import ai.gebo.llms.chat.pipelines.model.RoutingDecision;
import ai.gebo.llms.chat.pipelines.service.IRoutingChatPipelineStepService;
import ai.gebo.llms.chat.pipelines.service.ISinkUIEmitter;

/**
 * The router of every config monster pipeline, which decides nothing: whatever the
 * request asks for, it goes to the network of agents of its pipeline. No model is
 * called to understand the request, so it is taken as a plain question.
 */
@Component
public class ConfigMonsterRoutingStepService implements IRoutingChatPipelineStepService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ConfigMonsterRoutingStepService.class);

	@Override
	public StepExecutorType getExecutorType() {
		return StepExecutorType.PROGRAMMATIC;
	}

	@Override
	public ModelUseInfos getChatModelUseInfos() {
		return ModelUseInfos.notUsed();
	}

	@Override
	public ModelUseInfos getServiceModelUseInfos() {
		return ModelUseInfos.notUsed();
	}

	@Override
	public String getStepId() {
		return ConfigMonsterConstants.CONFIG_MONSTER_ROUTING_STEP;
	}

	@Override
	public List<String> getReachableStepIds() {
		return List.of(ConfigMonsterConstants.CONFIG_MONSTER_NETWORK_STREAMING_STEP);
	}

	@Override
	public RoutingDecision execute(ChatPipelineExecutionRuntimeData runtimeData, ISinkUIEmitter emitter,
			IGConfigurableChatModel chatModel, IGConfigurableChatModel serviceModel) {
		final GeboChatRequest request = runtimeData.getCurrentRequest();
		if (request != null && request.getUserIntent() == null) {
			request.setUserIntent(DeliverableIntent.QA);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Config monster pipeline:" + runtimeData.getPipelineCode() + " routed to its network of agents");
		}
		final IChatPipelineStepRuntimeData runtimeEntry = new IChatPipelineStepRuntimeData() {

			@Override
			public String getStepId() {
				return ConfigMonsterConstants.CONFIG_MONSTER_ROUTING_STEP;
			}

			@Override
			public List<IStepContribution> getContextEnrichingContribution() {
				return List.of();
			}

			@Override
			public Map<String, Object> getEnvironmentContributions() {
				return Map.of();
			}
		};
		return new RoutingDecision(getReachableStepIds(), runtimeEntry,
				ConfigMonsterConstants.CONFIG_MONSTER_AGENTIC_ANSWER, new HashMap<>());
	}
}
