package ai.gebo.llms.chat.client.rest.controllers;

import ai.gebo.acl.AclGrantType;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatMessageEnvelope;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedState;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatResponse;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatException;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.client.rest.model.PipelineRequestBody;
import ai.gebo.llms.chat.client.rest.model.PipelineRequestBody.PipelineEnvironment;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpening;
import ai.gebo.llms.chat.pipelines.model.ui.PipelineChatMenu;
import ai.gebo.llms.chat.pipelines.service.ChatPipelineException;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineService;
import ai.gebo.llms.chat.pipelines.service.IConversationOpeningService;
import ai.gebo.security.services.IGSecurityService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Flux;

@PreAuthorize("hasAnyRole('USER','ADMIN','APPLICATION')")
@RestController
@RequestMapping(path = "api/users/GeboChatPipelinesController")
@AllArgsConstructor
public class GeboChatPipelinesController {
	protected final IChatPipelineService chatPipelineService;
	protected final GUserChatSessionRepository sessionRepository;
	protected final IGSecurityService securityService;
	protected final IConversationOpeningService conversationOpeningService;

	@PostMapping(value = "streamDefaultChatPipeline", produces = MediaType.TEXT_EVENT_STREAM_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public Flux<GeboChatMessageEnvelope> streamDefaultChatPipeline(
			@RequestBody @NotNull @Valid PipelineRequestBody data)
			throws ChatPipelineException, GeboPersistenceException, IOException, LLMConfigException, GeboChatException {

		return chatPipelineService.streamingChat(data.getRequest(), toLinkedHashMap(data.getEnvironment()));
	}

	@PostMapping(value = "streamChatPipeline", produces = MediaType.TEXT_EVENT_STREAM_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public Flux<GeboChatMessageEnvelope> streamChatPipeline(
			@RequestParam(name = "pipelineCode", required = false) String pipelineCode,
			@RequestBody @NotNull @Valid PipelineRequestBody data) throws ChatPipelineException, GeboChatException {

		return chatPipelineService.streamingChat(pipelineCode, data.getRequest(),
				toLinkedHashMap(data.getEnvironment()));
	}

	@GetMapping(value = "stopChatPipeline", produces = MediaType.APPLICATION_JSON_VALUE)
	public void stopChatPipeline(
			@RequestParam(name = "userChatContextCode", required = true) String userChatContextCode)
			throws ChatPipelineException {
		Optional<GUserChatSession> session = sessionRepository.findById(userChatContextCode);
		if (session.isEmpty()) {
			return;
		}
		securityService.checkBeingCreatorOrGranted(session.get(), AclGrantType.WRITE);
		chatPipelineService.stopPipeline(userChatContextCode);
	}

	@PostMapping(value = "executeDefaultChatPipeline", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public GeboChatResponse executeDefaultChatPipeline(@RequestBody @NotNull @Valid PipelineRequestBody data)
			throws ChatPipelineException, GeboChatException {
		return chatPipelineService.chat(data.getRequest(), toLinkedHashMap(data.getEnvironment()));
	}

	private LinkedHashMap<String, Object> toLinkedHashMap(PipelineEnvironment environment) {
		LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
		if (environment != null && environment.getValues() != null) {
			data.putAll(environment.getValues());
		}
		return data;
	}

	@PostMapping(value = "executeChatPipeline", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public GeboChatResponse executeChatPipeline(
			@RequestParam(name = "pipelineCode", required = false) String pipelineCode,
			@RequestBody @NotNull @Valid PipelineRequestBody data)
			throws ChatPipelineException, GeboPersistenceException, IOException, LLMConfigException, GeboChatException {
		return chatPipelineService.chat(pipelineCode, data.getRequest(), toLinkedHashMap(data.getEnvironment()));
	}

	@GetMapping(value = "defaultPersonalPipelinesChatMenu", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<PipelineChatMenu> getDefaultPersonalPipelinesChatMenu(
			@RequestParam(name = "chatProfileCode", required = true) String chatProfileCode)
			throws ChatPipelineException {
		String pipelineCode = null;
		return chatPipelineService.getPersonalPipelinesChatMenu(pipelineCode, chatProfileCode);
	}

	// chatProfileCode is declared first (and both params optional) so the generated
	// client keeps the stable (chatProfileCode, pipelineCode) argument order. A
	// pipeline-only chat (no chat profile) passes chatProfileCode undefined.
	@GetMapping(value = "personalPipelinesChatMenu", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<PipelineChatMenu> getPersonalPipelinesChatMenu(
			@RequestParam(name = "chatProfileCode", required = false) String chatProfileCode,
			@RequestParam(name = "pipelineCode", required = false) String pipelineCode) throws ChatPipelineException {
		return chatPipelineService.getPersonalPipelinesChatMenu(pipelineCode, chatProfileCode);
	}

	/**
	 * What a conversation of the pipeline (the default one when none is named) nobody
	 * wrote in yet opens with: the introduction and the suggested first questions its
	 * opening provider chooses, with the mode the pipeline is configured with. No model
	 * is called.
	 */
	@GetMapping(value = "conversationOpening", produces = MediaType.APPLICATION_JSON_VALUE)
	public ConversationOpening getConversationOpening(
			@RequestParam(name = "chatProfileCode", required = false) String chatProfileCode,
			@RequestParam(name = "pipelineCode", required = false) String pipelineCode) throws ChatPipelineException {
		return conversationOpeningService.getConversationOpening(pipelineCode, chatProfileCode);
	}

	/**
	 * The opening a model writes for a pipeline configured with a generated opening, in
	 * the language of the interface of the person; what
	 * {@link #getConversationOpening(String, String)} gives for any other pipeline and
	 * whenever the model gives nothing to show.
	 */
	@PostMapping(value = "generateConversationOpening", produces = MediaType.APPLICATION_JSON_VALUE)
	public ConversationOpening generateConversationOpening(
			@RequestParam(name = "chatProfileCode", required = false) String chatProfileCode,
			@RequestParam(name = "pipelineCode", required = false) String pipelineCode,
			@RequestParam(name = "languageCode", required = false) String languageCode)
			throws ChatPipelineException {
		return conversationOpeningService.generateConversationOpening(pipelineCode, chatProfileCode, languageCode);
	}

	/** The suspended network of agents the conversation still waits for; nothing when it waits for none. */
	@GetMapping(value = "pendingNetworkOfAgentsSuspension", produces = MediaType.APPLICATION_JSON_VALUE)
	public NetworkOfAgentsSuspendedState pendingNetworkOfAgentsSuspension(
			@RequestParam(name = "userChatContextCode", required = true) String userChatContextCode) {
		return chatPipelineService.pendingNetworkOfAgentsSuspension(userChatContextCode).orElse(null);
	}

	@PostMapping(value = "executeDefaultRespawnAgenticChat", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public GeboChatResponse executeDefaultRespawnAgenticChat(@RequestBody @NotNull @Valid PipelineRequestBody data)
			throws ChatPipelineException, GeboChatException {
		return chatPipelineService.respawnAgenticChat(data.getRequest(), toLinkedHashMap(data.getEnvironment()));
	}

	@PostMapping(value = "executeRespawnAgenticChat", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public GeboChatResponse executeRespawnAgenticChat(
			@RequestParam(name = "pipelineCode", required = false) String pipelineCode,
			@RequestBody @NotNull @Valid PipelineRequestBody data)
			throws ChatPipelineException, GeboPersistenceException, IOException, LLMConfigException, GeboChatException {
		return chatPipelineService.respawnAgenticChat(pipelineCode, data.getRequest(),
				toLinkedHashMap(data.getEnvironment()));
	}

	@PostMapping(value = "streamDefaultRespawnAgenticChat", produces = MediaType.TEXT_EVENT_STREAM_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public Flux<GeboChatMessageEnvelope> streamDefaultRespawnAgenticChat(
			@RequestBody @NotNull @Valid PipelineRequestBody data)
			throws ChatPipelineException, GeboPersistenceException, IOException, LLMConfigException, GeboChatException {

		return chatPipelineService.streamingRespawnAgenticChat(data.getRequest(),
				toLinkedHashMap(data.getEnvironment()));
	}

	@PostMapping(value = "streamRespawnAgenticChat", produces = MediaType.TEXT_EVENT_STREAM_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public Flux<GeboChatMessageEnvelope> streamRespawnAgenticChat(
			@RequestParam(name = "pipelineCode", required = false) String pipelineCode,
			@RequestBody @NotNull @Valid PipelineRequestBody data) throws ChatPipelineException, GeboChatException {

		return chatPipelineService.streamingRespawnAgenticChat(pipelineCode, data.getRequest(),
				toLinkedHashMap(data.getEnvironment()));
	}

}
