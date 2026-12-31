package ai.gebo.llms.chat.pipelines.service.impl;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.multithreading.IGeboThreadManager;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionStateShrinkerService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ToolCallsListener;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCallingManagerFactory;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMChatRequestResources;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.LLMRequestGenerationPolicy;
import ai.gebo.llms.chat.abstraction.layer.repository.ChatProfilesRepository;
import ai.gebo.llms.chat.abstraction.layer.services.ChatRequestEnding;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatException;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatSessionLifecycleException;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatFullSessionStateService;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.llms.chat.abstraction.layer.session.model.MinimalChatContext;
import ai.gebo.llms.chat.pipelines.config.ChatPipelinesConfiguration;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineConfiguration;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineExecutionRuntimeData;
import ai.gebo.llms.chat.pipelines.model.IChatPipelineStepRuntimeData;
import ai.gebo.llms.chat.pipelines.model.IStepContribution;
import ai.gebo.llms.chat.pipelines.model.PipelineRoutingInfos;
import ai.gebo.llms.chat.pipelines.model.PipelineRoutingInfosMessageEnvelope;
import ai.gebo.llms.chat.pipelines.model.RoutingDecision;
import ai.gebo.llms.chat.pipelines.model.StepEnvironmentParameter;
import ai.gebo.llms.chat.pipelines.service.ChatPipelineException;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineStepService;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineStepServiceRepositoryPattern;
import ai.gebo.llms.chat.pipelines.service.IChatPipelinesExecutor;
import ai.gebo.llms.abstraction.layer.model.GChatRunInfo;
import ai.gebo.llms.abstraction.layer.model.RequestContextType;
import ai.gebo.llms.chat.pipelines.service.IGRequestUnderstandingService;
import ai.gebo.llms.chat.pipelines.service.IInputChatPipelineStepService;
import ai.gebo.llms.chat.pipelines.service.IIntermediateProcessingChatPipelineStepService;
import ai.gebo.llms.chat.pipelines.service.IOutputChatPipelineService;
import ai.gebo.llms.chat.pipelines.service.IPipelineStepModelsService;
import ai.gebo.llms.chat.pipelines.service.IPipelineStepModelsService.StepModels;
import ai.gebo.llms.chat.pipelines.service.IRoutingChatPipelineStepService;
import ai.gebo.llms.chat.pipelines.service.ISinkUIEmitter;
import ai.gebo.llms.chat.pipelines.service.IStreamingOutputChatPipelineService;
import ai.gebo.llms.chat.pipelines.service.SinkUIEmitterImpl;
import ai.gebo.model.GUserMessage;
import ai.gebo.security.services.ReactiveIdentityUtil;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

@Component

@AllArgsConstructor
public class ChatPipelinesExecutorImpl implements IChatPipelinesExecutor {
	protected final IChatPipelineStepServiceRepositoryPattern stepsServiceRepoPattern;
	protected final ChatPipelinesConfiguration pipelinesConfiguration;
	protected final IGChatFullSessionStateService sessionStateService;
	protected final IGChatSessionLifeCycleService chatSessionLifecycleService;
	protected final ChatProfilesRepository chatProfilesRepository;
	protected final IGeboThreadManager threadManager;
	/**
	 * Names the language of each user's message for every prompt of the request
	 * (the same understanding a run from outside the pipelines is given).
	 */
	protected final IGRequestUnderstandingService requestUnderstanding;
	/**
	 * Builds what the chat adds to every model call made for a request (see
	 * {@link #toolCallingOf}).
	 */
	protected final GeboToolCallingManagerFactory toolCallingFactory;
	/** Gives each step its models, with the tools configured for it in the running pipeline. */
	protected final IPipelineStepModelsService stepModels;
	private static final Logger LOGGER = LoggerFactory.getLogger(ChatPipelinesExecutorImpl.class);

	/**
	 * The caller a chat request names itself as to its model calls:
	 * {@code chat:<request id>}.
	 */
	public static final String CHAT_CALLER_PREFIX = "chat:";

	/**
	 * What the chat adds to every model call made for the request, by any step or
	 * agent (see {@link GeboToolCalling}): the chat as the caller, the platform's
	 * loop limits, no listener - the request's recorder keeps recording the calls
	 * of every agent, chained from each agent's own.
	 */
	protected GeboToolCalling toolCallingOf(GeboChatRequest request) {
		return toolCallingFactory.builder().caller(CHAT_CALLER_PREFIX + (request != null ? request.getId() : null))
				.build();
	}

	/**
	 * Sets on the request the language its message is written in, when the detector
	 * is deployed and trusts its detection (see {@link UserLanguageDetection}).
	 */
	protected void detectUserLanguage(GeboChatRequest request) {
		if (request == null || request.getUserLanguage() != null) {
			return;
		}
		requestUnderstanding.detectLanguage(request);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Request:" + request.getId() + " user's language:" + request.getUserLanguage());
		}
	}

	/** The models a step runs with in the pipeline of this run. */
	protected StepModels modelsOf(IChatPipelineStepService step, ChatPipelineExecutionRuntimeData runtimeData,
			IGConfigurableChatModel chatModel, IGConfigurableChatModel serviceModel) throws LLMConfigException {
		return stepModels.modelsFor(runtimeData.getPipelineCode(), step.getStepId(), chatModel, serviceModel);
	}

	protected void add(ChatPipelineExecutionRuntimeData runtimeData, IChatPipelineStepRuntimeData stepdata) {
		runtimeData.getExecutedSteps().add(stepdata);
		List<IStepContribution> enrichings = stepdata.getContextEnrichingContribution();
		int budget = runtimeData.getRemainingTokens();
		if (enrichings != null) {
			for (IStepContribution abstractContextEnrichingData : enrichings) {
				budget -= abstractContextEnrichingData.getRenderedTokensLength() != null
						? abstractContextEnrichingData.getRenderedTokensLength().intValue()
						: 0;

			}
			runtimeData.setRemainingTokens(budget);
		}
	}

	protected ChatPipelineExecutionRuntimeData executeUntillOutput(GeboChatRequest request, GeboChatResponse response,
			ISinkUIEmitter emitter, LinkedHashMap<String, Object> environment, IGConfigurableChatModel chatModel,
			IGConfigurableChatModel serviceModel, String pipelineCode, boolean streaming)
			throws ChatPipelineException, IOException, LLMConfigException, GeboChatSessionLifecycleException {
		// the language of the user's own message, detected once for every step, agent
		// and
		// tool of the request: the prompts name it as the answer's language
		detectUserLanguage(request);
		// a chat: somebody is waiting for the answer, unless the caller said otherwise
		if (request.getRunOrigin() == null) {
			request.setRunOrigin(GChatRunInfo.CHAT);
		}
		if (request.getAttended() == null) {
			request.setAttended(Boolean.TRUE);
		}
		if (request.getRequestContextType() == null) {
			request.setRequestContextType(RequestContextType.CHAT);
		}
		ChatPipelineConfiguration config = getCfgOrDefault(pipelineCode);
		IChatPipelineStepService firstService = getStep(config.getStepInputId());
		IChatPipelineStepService routerService = getStep(config.getStepRouterId());
		LLMChatRequestResources resources = null;
		resources = this.chatSessionLifecycleService.startRequest(request, chatModel,
				LLMRequestGenerationPolicy.ADDING_RESOURCES_DO_NOT_FIT_TOKENS_BUDGET);
		MinimalChatContext minimalChatContext = this.chatSessionLifecycleService.getMinimalChatContext(request,
				IGChatSessionStateShrinkerService.serviceModelContextBudget(serviceModel));
		// One recorder for every tool called while answering this request, by any step
		// or agent: it fills the response's called functions as the calls happen, so
		// the
		// response carries them whenever and wherever it is saved or streamed.
		final ToolCallsListener requestToolCalls = ToolCallsListener.appendingTo(response.getCalledFunctions());
		resources.setToolCallsListener(requestToolCalls);
		minimalChatContext.setToolCallsListener(requestToolCalls);
		// one keeper for the files every tool of the request writes: the response
		// carries them as they are written, and with it the chat's history
		resources.setConversationFilesKeeper(
				new ai.gebo.architecture.ai.files.GConversationFilesKeeper(response::setWrittenFiles));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Recording the tool calls of request:" + request.getId() + " into its response");
		}
		ChatPipelineExecutionRuntimeData runtimeData = new ChatPipelineExecutionRuntimeData(config,
				chatModel.getContextLength(), resources, response, minimalChatContext, streaming,
				toolCallingOf(request));
		if (environment != null) {
			runtimeData.getSharedEnvironment().putAll(environment);
		}
		// putting a sintetic routing decision for the first 2 steps to mantain the
		// routing coherency
		runtimeData.getRoutingDecisions().add(
				new RoutingDecision(List.of(config.getStepInputId(), config.getStepRouterId()), null, null, Map.of()));
		if (firstService instanceof IInputChatPipelineStepService inputService) {
			final StepModels models = modelsOf(inputService, runtimeData, chatModel, serviceModel);
			IChatPipelineStepRuntimeData data = inputService.execute(runtimeData, emitter, models.getChatModel(),
					models.getServiceModel());

			if (data.getEnvironmentContributions() != null) {
				runtimeData.getSharedEnvironment().putAll(data.getEnvironmentContributions());
			}
			add(runtimeData, data);
		} else
			throw new ChatPipelineException("The step service " + firstService.getStepId() + " is not an input one");
		if (routerService instanceof IRoutingChatPipelineStepService routing) {
			final StepModels models = modelsOf(routing, runtimeData, chatModel, serviceModel);
			ai.gebo.llms.chat.pipelines.model.RoutingDecision routeData = routing.execute(runtimeData, emitter,
					models.getChatModel(), models.getServiceModel());
			if (runtimeData.getChatResponse() != null) {
				runtimeData.getChatResponse().setPipelineRouterDecisionCode(routeData.getPipelineRouterDecisionCode());
			}
			add(runtimeData, routeData.getProcessedOutput());
			if (routeData.getProcessedOutput() != null
					&& routeData.getProcessedOutput().getEnvironmentContributions() != null) {
				runtimeData.getSharedEnvironment().putAll(routeData.getProcessedOutput().getEnvironmentContributions());
			}
			runtimeData.getRoutingDecisions().add(routeData);
		} else
			throw new ChatPipelineException("The step service " + firstService.getStepId() + " is not a routing one");
		IChatPipelineStepService nextService = null;
		do {
			nextService = getNextStep(runtimeData);
			if (nextService.getStepType() != IChatPipelineStepService.StepType.OUTPUT) {
				if (nextService instanceof IRoutingChatPipelineStepService router) {
					final StepModels models = modelsOf(router, runtimeData, chatModel, serviceModel);
					RoutingDecision routeData = router.execute(runtimeData, emitter, models.getChatModel(),
							models.getServiceModel());
					if (runtimeData.getChatResponse() != null) {
						runtimeData.getChatResponse()
								.setPipelineRouterDecisionCode(routeData.getPipelineRouterDecisionCode());
					}
					add(runtimeData, routeData.getProcessedOutput());
					if (routeData.getProcessedOutput() != null
							&& routeData.getProcessedOutput().getEnvironmentContributions() != null) {
						runtimeData.getSharedEnvironment()
								.putAll(routeData.getProcessedOutput().getEnvironmentContributions());
					}
					runtimeData.getRoutingDecisions().add(routeData);
				} else if (nextService instanceof IIntermediateProcessingChatPipelineStepService intermediateStep) {
					final StepModels models = modelsOf(intermediateStep, runtimeData, chatModel, serviceModel);
					IChatPipelineStepRuntimeData data = intermediateStep.execute(runtimeData, emitter,
							models.getChatModel(), models.getServiceModel());
					add(runtimeData, data);
					if (data.getEnvironmentContributions() != null) {
						runtimeData.getSharedEnvironment().putAll(data.getEnvironmentContributions());
					}
				} else {
					throw new ChatPipelineException(
							"The step service " + nextService.getStepId() + " is not an intermediate service");
				}
			}
		} while (nextService != null && nextService.getStepType() != IChatPipelineStepService.StepType.OUTPUT);
		return runtimeData;
	}

	@Getter
	@AllArgsConstructor
	static class StreamingLastStep {
		final ChatPipelineExecutionRuntimeData runtimeData;
		final IChatPipelineStepService lastStepService;
		final GUserMessage errorMessage;
	}

	@Override
	public Flux<GeboChatMessageEnvelope> streamingExecute(GeboChatRequest request,
			LinkedHashMap<String, Object> environment, IGConfigurableChatModel chatModel,
			IGConfigurableChatModel serviceModel, String pipelineCode)
			throws ChatPipelineException, IOException, LLMConfigException, GeboChatException {

		GeboChatResponse response = this.chatSessionLifecycleService.createEmptyResponse(request);

		if (chatModel.getConfig() != null && chatModel.getConfig().getChoosedModel() != null) {
			response.setUsedChatModelCode(chatModel.getConfig().getChoosedModel().getCode());
		}

		final ReactiveIdentityUtil runAs = ReactiveIdentityUtil.create();

		Sinks.Many<GeboChatMessageEnvelope> sink = Sinks.many().unicast().onBackpressureBuffer();

		SinkUIEmitterImpl emitter = new SinkUIEmitterImpl(sink);

		Mono<StreamingLastStep> routingMono = Mono.fromCallable(() -> {
			return runAs.doRunAsWithReturnAndException(() -> {
				ChatPipelineExecutionRuntimeData runtimeData = executeUntillOutput(request, response, emitter,
						environment, chatModel, serviceModel, pipelineCode, true);

				IChatPipelineStepService nextStep = getNextStep(runtimeData);

				return new StreamingLastStep(runtimeData, nextStep, null);
			});
		}).subscribeOn(runAs.wrap(threadManager.getBoundedElastic())).onErrorResume(th -> {
			LOGGER.error("Exception while streaming chat pipeline", th);
			GUserMessage errorMessage = GUserMessage.errorMessage("Exception while streaming chat pipeline", th);

			return Mono.just(new StreamingLastStep(null, null, errorMessage));
		}).cache();

		Flux<GeboChatMessageEnvelope> sideChannelFlux = sink.asFlux()
				.subscribeOn(runAs.wrap(threadManager.getBoundedElastic()));

		Flux<GeboChatMessageEnvelope> mainFlux = routingMono.flatMapMany(lastStepData -> {
			try {
				if (lastStepData.getErrorMessage() != null) {
					return Flux.just(new GeboChatMessageEnvelope(lastStepData.getErrorMessage()));
				}

				if (lastStepData
						.getLastStepService() instanceof IStreamingOutputChatPipelineService streamingOutputService) {

					return runAs.doRunAsWithReturnAndException(() -> {
						final StepModels models = modelsOf(streamingOutputService, lastStepData.getRuntimeData(),
								chatModel, serviceModel);
						Flux<GeboChatMessageEnvelope> routingInfoFlux = Flux
								.just(buildRoutingInfos(lastStepData.getRuntimeData(), streamingOutputService, response,
										chatModel, serviceModel));

						// the request ends here, the same way for every route: its interaction
						// saved as the step's last message passes, before the client gets it, or
						// however the step's stream ends (see ChatRequestEnding)
						Flux<GeboChatMessageEnvelope> outputFlux = ChatRequestEnding.ending(
								streamingOutputService.execute(lastStepData.getRuntimeData(), emitter,
										models.getChatModel(), models.getServiceModel()),
								chatSessionLifecycleService, request, response, chatModel, runAs,
								emitter::getLastFailure);

						return Flux.concat(routingInfoFlux, outputFlux);
					});
				}

				throw new ChatPipelineException("The step service " + lastStepData.getLastStepService().getStepId()
						+ " is not a streaming one");

			} catch (Throwable th) {
				LOGGER.error("Exception while streaming chat pipeline", th);
				GUserMessage errorMessage = GUserMessage.errorMessage("Exception while streaming chat pipeline", th);

				return Flux.just(new GeboChatMessageEnvelope(errorMessage));
			}
		}).doFinally(signalType -> {
			emitter.complete();
			// a request that never reached its output step (its routing failed) is released
			// here; one that did was ended and released with its stream, and a second
			// release is a no-op
			this.chatSessionLifecycleService.releaseRequest(request);
		}).subscribeOn(runAs.wrap(threadManager.getBoundedElastic()));

		return Flux.defer(() -> Flux.merge(sideChannelFlux, mainFlux))
				.subscribeOn(runAs.wrap(threadManager.getBoundedElastic()));
	}

	protected PipelineRoutingInfosMessageEnvelope buildRoutingInfos(ChatPipelineExecutionRuntimeData runtimeData,
			IStreamingOutputChatPipelineService streamingOutputService, GeboChatResponse response,
			IGConfigurableChatModel chatModel, IGConfigurableChatModel serviceModel) {
		PipelineRoutingInfosMessageEnvelope data = new PipelineRoutingInfosMessageEnvelope();
		PipelineRoutingInfos content = new PipelineRoutingInfos();
		content.setPipelineRouterDecisionCode(response.getPipelineRouterDecisionCode());
		content.setChatModel(
				chatModel != null && chatModel.getConfig() != null && chatModel.getConfig().getChoosedModel() != null
						? chatModel.getConfig().getChoosedModel().getCode()
						: null);
		content.setServiceModel(serviceModel != null && serviceModel.getConfig() != null
				&& serviceModel.getConfig().getChoosedModel() != null
						? serviceModel.getConfig().getChoosedModel().getCode()
						: null);
		data.setContent(content);
		if (streamingOutputService != null && !streamingOutputService.getRequiredParameters().isEmpty()) {
			// Copied parameters to the UI infos
			for (StepEnvironmentParameter param : streamingOutputService.getRequiredParameters()) {
				content.getParameters().put(param.getParamName(),
						runtimeData.getSharedEnvironment().get(param.getParamName()));
			}
		}
		runtimeData.getRoutingDecisions().forEach(x -> {
			x.getFutureRoute().forEach(stepId -> {
				data.getContent().getStepIds().add(stepId);
			});
		});
		return data;
	}

	@Override
	public GeboChatResponse execute(GeboChatRequest request, LinkedHashMap<String, Object> environment,
			IGConfigurableChatModel chatModel, IGConfigurableChatModel serviceModel, String pipelineCode)
			throws ChatPipelineException, IOException, LLMConfigException, GeboChatSessionLifecycleException {
		GeboChatResponse response = this.chatSessionLifecycleService.createEmptyResponse(request);
		try {
			ChatPipelineExecutionRuntimeData runtimeData = executeUntillOutput(request, response, null, environment,
					chatModel, serviceModel, pipelineCode, false);
			IChatPipelineStepService nextStep = getNextStep(runtimeData);
			if (nextStep instanceof IOutputChatPipelineService outputService) {
				final StepModels models = modelsOf(outputService, runtimeData, chatModel, serviceModel);
				return outputService.execute(runtimeData, models.getChatModel(), models.getServiceModel());
			}
			throw new ChatPipelineException(
					"The step service " + nextStep.getStepId() + " is not an IOutputChatPipelineService");
		} finally {
			this.chatSessionLifecycleService.releaseRequest(request);
		}
	}

	private IChatPipelineStepService getStep(String id) throws ChatPipelineException {
		IChatPipelineStepService service = this.stepsServiceRepoPattern.findByCode(id);
		if (service == null)
			throw new ChatPipelineException("The step service " + id + " does not exist");
		return service;
	}

	private IChatPipelineStepService getNextStep(ChatPipelineExecutionRuntimeData runtimeData)
			throws ChatPipelineException {
		if (runtimeData.getRoutingDecisions() == null || runtimeData.getRoutingDecisions().isEmpty())
			throw new ChatPipelineException("No routing informations in this pipeline");
		List<IChatPipelineStepRuntimeData> stepsDone = runtimeData.getExecutedSteps();
		IChatPipelineStepRuntimeData lastStep = stepsDone != null && !stepsDone.isEmpty()
				? stepsDone.get(stepsDone.size() - 1)
				: null;
		if (lastStep == null)
			throw new ChatPipelineException("executing with no steps done in the runtime infos");

		String stepId = lastStep.getStepId();
		int routingDecisionIndex = 0;
		RoutingDecision currentRoutingThread = null;
		for (RoutingDecision r : runtimeData.getRoutingDecisions()) {
			if (r.getFutureRoute().contains(stepId)) {
				currentRoutingThread = r;
				break;
			} else {
				routingDecisionIndex++;
			}
		}
		if (currentRoutingThread == null)
			throw new ChatPipelineException("The actual executed step " + stepId + " is not any routing perspective");
		int index = currentRoutingThread.getFutureRoute().indexOf(stepId);
		if (index < 0)
			throw new ChatPipelineException(
					"The actual executed step " + stepId + " is not in the actual routing perspective");
		if (index + 1 < currentRoutingThread.getFutureRoute().size()) {
			return getStep(currentRoutingThread.getFutureRoute().get(index + 1));
		} else {
			routingDecisionIndex++;
			index = 0;
			if (routingDecisionIndex < runtimeData.getRoutingDecisions().size()) {
				currentRoutingThread = runtimeData.getRoutingDecisions().get(routingDecisionIndex);
				if (index < currentRoutingThread.getFutureRoute().size()) {
					return getStep(currentRoutingThread.getFutureRoute().get(index));
				}
			}
		}
		throw new ChatPipelineException("Reaching out of execution line without any output stage");
	}

	private ChatPipelineConfiguration getCfgOrDefault(String code) throws ChatPipelineException {
		if (code != null) {
			Optional<ChatPipelineConfiguration> matching = pipelinesConfiguration.getPipelines().stream()
					.filter(x -> x.getCode() != null && x.getCode().equals(code)).findFirst();
			if (matching.isPresent())
				return matching.get();
			throw new ChatPipelineException("cannot find chat pipeline config with code=" + code);
		} else {
			Optional<ChatPipelineConfiguration> matching = pipelinesConfiguration.getPipelines().stream()
					.filter(x -> x.isDefaultPipeline()).findFirst();
			if (matching.isPresent())
				return matching.get();
			throw new ChatPipelineException("cannot find default chat pipeline config");
		}
	}

	/**
	 * The runtime data of a respawn, prepared as a run's is (see
	 * {@link #executeUntillOutput}) but with no input and routing steps to run: the
	 * request started, its language detected, its origin and attendance defaulted,
	 * the tool calls recorded into the response, the environment given, and the
	 * respawner step as the one route.
	 */
	protected ChatPipelineExecutionRuntimeData prepareRespawn(GeboChatRequest request, GeboChatResponse response,
			LinkedHashMap<String, Object> environment, IGConfigurableChatModel chatModel,
			IGConfigurableChatModel serviceModel, ChatPipelineConfiguration config)
			throws IOException, LLMConfigException, GeboChatSessionLifecycleException {
		detectUserLanguage(request);
		if (request.getRunOrigin() == null) {
			request.setRunOrigin(GChatRunInfo.CHAT);
		}
		if (request.getAttended() == null) {
			request.setAttended(Boolean.TRUE);
		}
		if (request.getRequestContextType() == null) {
			request.setRequestContextType(RequestContextType.CHAT);
		}
		LLMChatRequestResources resources = this.chatSessionLifecycleService.startRequest(request, chatModel,
				LLMRequestGenerationPolicy.ADDING_RESOURCES_DO_NOT_FIT_TOKENS_BUDGET);
		MinimalChatContext minimalChatContext = this.chatSessionLifecycleService.getMinimalChatContext(request,
				IGChatSessionStateShrinkerService.serviceModelContextBudget(serviceModel));
		final ToolCallsListener requestToolCalls = ToolCallsListener.appendingTo(response.getCalledFunctions());
		resources.setToolCallsListener(requestToolCalls);
		minimalChatContext.setToolCallsListener(requestToolCalls);
		// one keeper for the files every tool of the request writes: the response
		// carries them as they are written, and with it the chat's history
		resources.setConversationFilesKeeper(
				new ai.gebo.architecture.ai.files.GConversationFilesKeeper(response::setWrittenFiles));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Recording the tool calls of respawn request:" + request.getId() + " into its response");
		}
		ChatPipelineExecutionRuntimeData runtimeData = new ChatPipelineExecutionRuntimeData(config,
				chatModel.getContextLength(), resources, response, minimalChatContext, true, toolCallingOf(request));
		if (environment != null) {
			runtimeData.getSharedEnvironment().putAll(environment);
		}
		// the one route of a respawn: the respawner step
		runtimeData.getRoutingDecisions()
				.add(new RoutingDecision(List.of(config.getRespawnStepId()), null, null, Map.of()));
		if (runtimeData.getChatResponse() != null) {
			runtimeData.getChatResponse().setPipelineRouterDecisionCode(config.getRespawnStepId());
		}
		return runtimeData;
	}

	/**
	 * Respawns the suspended network of agents of the request's conversation: the
	 * pipeline's respawner step is the one route, checked before the request starts;
	 * the request is started, run and ended as a run is (see {@link #streamingExecute}).
	 */
	@Override
	public Flux<GeboChatMessageEnvelope> streamingRespawnAgenticChat(@NotNull GeboChatRequest request,
			LinkedHashMap<String, Object> environment, IGConfigurableChatModel chatModel,
			IGConfigurableChatModel serviceModel, String pipelineCode) throws ChatPipelineException, IOException,
			LLMConfigException, GeboChatSessionLifecycleException, GeboChatException {
		final ChatPipelineConfiguration pipelineConfiguration = getCfgOrDefault(pipelineCode);
		final IChatPipelineStepService respawnerStep = pipelineConfiguration.getRespawnStepId() != null
				? stepsServiceRepoPattern.findByCode(pipelineConfiguration.getRespawnStepId())
				: null;
		if (!(respawnerStep instanceof IStreamingOutputChatPipelineService)) {
			throw new ChatPipelineException(
					"Pipeline: " + pipelineConfiguration.getCode() + " does not have a valid agentic chat respawner");
		}
		GeboChatResponse response = this.chatSessionLifecycleService.createEmptyResponse(request);
		if (chatModel.getConfig() != null && chatModel.getConfig().getChoosedModel() != null) {
			response.setUsedChatModelCode(chatModel.getConfig().getChoosedModel().getCode());
		}
		final ReactiveIdentityUtil runAs = ReactiveIdentityUtil.create();
		Sinks.Many<GeboChatMessageEnvelope> sink = Sinks.many().unicast().onBackpressureBuffer();
		SinkUIEmitterImpl emitter = new SinkUIEmitterImpl(sink);

		Mono<StreamingLastStep> routingMono = Mono.fromCallable(() -> {
			return runAs.doRunAsWithReturnAndException(() -> {
				ChatPipelineExecutionRuntimeData runtimeData = prepareRespawn(request, response, environment, chatModel,
						serviceModel, pipelineConfiguration);
				return new StreamingLastStep(runtimeData, respawnerStep, null);
			});
		}).subscribeOn(runAs.wrap(threadManager.getBoundedElastic())).onErrorResume(th -> {
			LOGGER.error("Exception while streaming the respawn of a chat pipeline", th);
			GUserMessage errorMessage = GUserMessage.errorMessage("Exception while streaming chat pipeline", th);
			return Mono.just(new StreamingLastStep(null, null, errorMessage));
		}).cache();

		Flux<GeboChatMessageEnvelope> sideChannelFlux = sink.asFlux()
				.subscribeOn(runAs.wrap(threadManager.getBoundedElastic()));

		Flux<GeboChatMessageEnvelope> mainFlux = routingMono.flatMapMany(lastStepData -> {
			try {
				if (lastStepData.getErrorMessage() != null) {
					return Flux.just(new GeboChatMessageEnvelope(lastStepData.getErrorMessage()));
				}
				if (lastStepData
						.getLastStepService() instanceof IStreamingOutputChatPipelineService streamingOutputService) {
					return runAs.doRunAsWithReturnAndException(() -> {
						final StepModels models = modelsOf(streamingOutputService, lastStepData.getRuntimeData(),
								chatModel, serviceModel);
						Flux<GeboChatMessageEnvelope> routingInfoFlux = Flux
								.just(buildRoutingInfos(lastStepData.getRuntimeData(), streamingOutputService, response,
										chatModel, serviceModel));
						// the request ends here as every run does (see ChatRequestEnding)
						Flux<GeboChatMessageEnvelope> outputFlux = ChatRequestEnding.ending(
								streamingOutputService.execute(lastStepData.getRuntimeData(), emitter,
										models.getChatModel(), models.getServiceModel()),
								chatSessionLifecycleService, request, response, chatModel, runAs,
								emitter::getLastFailure);
						return Flux.concat(routingInfoFlux, outputFlux);
					});
				}
				throw new ChatPipelineException("The step service " + lastStepData.getLastStepService().getStepId()
						+ " is not a streaming one");
			} catch (Throwable th) {
				LOGGER.error("Exception while streaming the respawn of a chat pipeline", th);
				GUserMessage errorMessage = GUserMessage.errorMessage("Exception while streaming chat pipeline", th);
				return Flux.just(new GeboChatMessageEnvelope(errorMessage));
			}
		}).doFinally(signalType -> {
			emitter.complete();
			// a request that never reached the respawner (its preparation failed) is released
			// here; one that did was ended and released with its stream, and a second
			// release is a no-op
			this.chatSessionLifecycleService.releaseRequest(request);
		}).subscribeOn(runAs.wrap(threadManager.getBoundedElastic()));

		return Flux.defer(() -> Flux.merge(sideChannelFlux, mainFlux))
				.subscribeOn(runAs.wrap(threadManager.getBoundedElastic()));
	}

}
