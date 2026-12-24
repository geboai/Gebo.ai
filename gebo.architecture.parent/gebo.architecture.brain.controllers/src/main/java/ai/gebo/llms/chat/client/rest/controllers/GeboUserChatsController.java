/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.chat.client.rest.controllers;

import ai.gebo.acl.AclGrantType;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.utils.DataPage;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelRuntimeConfigurationDao;
import ai.gebo.llms.chat.abstraction.layer.model.GUserChatInfo;
import ai.gebo.llms.chat.abstraction.layer.model.GUserChatInfoData;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatException;
import ai.gebo.llms.chat.abstraction.layer.services.GeboChatSessionLifecycleException;
import ai.gebo.llms.chat.abstraction.layer.model.ChatAnswerFeedbackRating;
import ai.gebo.llms.chat.abstraction.layer.model.GChatAnswerFeedback;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatAnswerFeedbackService;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatSessionLifeCycleService;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatStorageAreaService;
import ai.gebo.llms.chat.abstraction.layer.services.IGResponseToFileService;
import ai.gebo.llms.chat.abstraction.layer.session.model.ChatInteractions;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.llms.chat.pipelines.config.ChatPipelinesConfiguration;
import ai.gebo.llms.chat.pipelines.service.IChatPipelineStepServiceRepositoryPattern;
import ai.gebo.llms.chat.client.rest.config.GeboChatUIConfig;
import ai.gebo.llms.chat.client.rest.model.ChatUIOptions;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GLookupEntry;
import ai.gebo.security.services.IGSecurityService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments
 * 
 * REST controller for managing user chat operations like retrieving, updating,
 * and deleting chat contexts. Provides endpoints for listing, searching, and
 * managing user chat histories.
 */
@PreAuthorize("hasAnyRole('USER','ADMIN','APPLICATION')")
@RestController
@RequestMapping(path = "api/users/GeboUserChatsController")
@AllArgsConstructor
public class GeboUserChatsController {
	private static final Logger LOGGER = LoggerFactory.getLogger(GeboUserChatsController.class);
	private static final String PDF_MIME = "application/pdf";
	private static final String DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
	private static final String EXCEL_MIME = "application/vnd.ms-excel";
	final GUserChatSessionRepository repository;
	final IGSecurityService securityService;
	final IGChatStorageAreaService chatStorageAreaService;
	final IGChatSessionLifeCycleService sessionLifeCycleService;
	final GeboChatUIConfig uiConfig;
	final IGResponseToFileService response2fileService;
	final IGChatModelRuntimeConfigurationDao chatModelRuntimeDao;
	final IGEmbeddingModelRuntimeConfigurationDao embeddingModelRuntimeDao;
	final ChatPipelinesConfiguration chatPipelinesConfiguration;
	final IChatPipelineStepServiceRepositoryPattern pipelineStepsRepository;
	final IGChatAnswerFeedbackService answerFeedbackService;

	/** Pipeline code of the open-chat pipeline (mirrors OpenChatConstants.OPEN_CHAT_PIPELINE). */
	private static final String OPEN_CHAT_PIPELINE = "open-chat";
	/**
	 * Streaming step of the open-chat network of agents (mirrors
	 * OpenChatConstants.OPEN_CHAT_NETWORK_STREAMING_STEP). It is registered only when
	 * both {@code ai.gebo.openchat.enabled} and {@code ai.gebo.agents.standard.enabled}
	 * are on, so its presence confirms the open-chat network of agents can run.
	 */
	private static final String OPEN_CHAT_NETWORK_STREAMING_STEP = "open-chat-network-streaming-step";

	/**
	 * Parameter class for filtering chat information using Query By Example
	 * pattern. Contains a filter object and pagination information.
	 */
	public static class ChatInfosByQbeParam {
		public GUserChatSession filter = new GUserChatSession();
		public DataPage page = new DataPage();
	};

	/**
	 * Retrieves chat information based on filter criteria using Query By Example
	 * pattern. Only returns chats belonging to the currently authenticated user.
	 * 
	 * @param param Contains filter criteria and pagination information
	 * @return A page of chat information matching the criteria
	 * @throws GeboChatException If there's an error retrieving chat information
	 */
	@PostMapping(value = "getChatInfosByQbe", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public Page<GUserChatInfo> getChatInfosByQbe(@RequestBody ChatInfosByQbeParam param) throws GeboChatException {
		param.filter.setUsername(securityService.getCurrentUser().getUsername());

		return repository.findAllBy(Example.of(param.filter), param.page.toPageable());
	}

	@GetMapping(value = "getChatInfosByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GUserChatInfo getChatInfosByCode(@RequestParam("id") String id) {
		Optional<GUserChatSession> optional = repository.findById(id);
		if (optional.isPresent()) {
			GUserChatSession data = optional.get();
			securityService.checkBeingCreatorOrGranted(data, AclGrantType.READ);
			return new GUserChatInfoData(data);
		}
		return null;
	}

	@GetMapping(value = "getMyChats", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GUserChatInfo> getMyChats() {
		// the last used first
		return repository.findByUsernameAndContextCodeIsNullAndTransientRunNotOrderByLastInteractionDateTimeDescDateCreatedDesc(
				securityService.getCurrentUser().getUsername(), Boolean.TRUE);
	}

	@GetMapping(value = "getMyChatsByContextCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GUserChatInfo> getMyChatsByContextCode(@RequestParam("contextCode") String contextCode) {
		return repository.findByUsernameAndContextCodeAndTransientRunNotOrderByLastInteractionDateTimeDescDateCreatedDesc(
				securityService.getCurrentUser().getUsername(), contextCode, Boolean.TRUE);
	}

	/**
	 * Retrieves a paginated list of chat information for the current user.
	 * 
	 * @param page     The page number to retrieve
	 * @param pageSize The number of items per page
	 * @return A page of chat information for the current user
	 * @throws GeboChatException If there's an error retrieving chat information
	 */
	@GetMapping(value = "getMyChatsPaged", produces = MediaType.APPLICATION_JSON_VALUE)
	public Page<GUserChatInfo> getMyChatsPaged(@RequestParam("page") Integer page,
			@RequestParam("pageSize") Integer pageSize) throws GeboChatException {
		DataPage _page = new DataPage();
		_page.setPage(page);
		_page.setPageSize(pageSize);

		return repository.findByUsernameAndContextCodeIsNullAndTransientRunNotOrderByLastInteractionDateTimeDescDateCreatedDesc(
				securityService.getCurrentUser().getUsername(), Boolean.TRUE, _page.toPageable());
	}

	/**
	 * A page of the current user's chats, the last used first, whose title or one of
	 * whose questions holds the text (case ignored); with no text, all of them.
	 * 
	 * @param text     The text searched, taken literally
	 * @param page     The page number to retrieve
	 * @param pageSize The number of items per page
	 * @return A page of chat information for the current user
	 */
	@GetMapping(value = "searchMyChats", produces = MediaType.APPLICATION_JSON_VALUE)
	public Page<GUserChatInfo> searchMyChats(@RequestParam(name = "text", required = false) String text,
			@RequestParam("page") Integer page, @RequestParam("pageSize") Integer pageSize) {
		final String username = securityService.getCurrentUser().getUsername();
		final DataPage _page = new DataPage();
		_page.setPage(page);
		_page.setPageSize(pageSize);
		final boolean searched = text != null && !text.isBlank();
		final Page<GUserChatInfo> found = searched
				? repository.findMyChatsHolding(username, text.trim(), _page.toPageable())
				: repository.findByUsernameAndContextCodeIsNullAndTransientRunNotOrderByLastInteractionDateTimeDescDateCreatedDesc(
						username, Boolean.TRUE, _page.toPageable());
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("searchMyChats {} page {} of {}: {} chats of {}", searched ? "by text" : "without text", page,
					pageSize, found.getNumberOfElements(), found.getTotalElements());
		}
		if (searched && LOGGER.isTraceEnabled()) {
			LOGGER.trace("searchMyChats text: {}", text);
		}
		return found;
	}

	/**
	 * Data transfer object for chat history information. Contains only the
	 * necessary information to be sent to the client.
	 */
	@EntityDescription(description = "The short information of a user's chat sent to the client to list the chat history")
	public static class UserChatHistory extends GBaseObject {
		private List<ChatInteractions> interactions = null;
		/** True for a closed chat: it is read, and nothing more is written in it. */
		private Boolean closed = null;

		public Boolean getClosed() {
			return closed;
		}

		public void setClosed(Boolean closed) {
			this.closed = closed;
		}

		public List<ChatInteractions> getInteractions() {
			return interactions;
		}

		public void setInteractions(List<ChatInteractions> interactions) {
			this.interactions = interactions;
		}

		/**
		 * Creates a UserChatHistory object from a GUserChatContext object.
		 * 
		 * @param context The chat context to convert
		 * @return A new UserChatHistory with data from the provided context
		 * @throws CloneNotSupportedException
		 */
		public static UserChatHistory from(GUserChatSession context) throws CloneNotSupportedException {
			UserChatHistory history = new UserChatHistory();
			history.setCode(context.getCode());
			history.setDescription(context.getDescription());
			history.setInteractions(context.getInteractions());
			history.setClosed(Boolean.TRUE.equals(context.getClosed()) ? Boolean.TRUE : null);
			return history;
		}

	}

	/**
	 * Retrieves chat history for a specific chat by its code. Ensures the
	 * requesting user has permission to access the chat.
	 * 
	 * @param code The unique identifier of the chat
	 * @return The chat history if found and accessible, null otherwise
	 * @throws CloneNotSupportedException
	 * @throws SecurityException          If the user tries to access a chat that
	 *                                    doesn't belong to them
	 */
	@GetMapping(value = "getChatHistory", produces = MediaType.APPLICATION_JSON_VALUE)
	public UserChatHistory getChatHistory(@RequestParam("code") String code) throws CloneNotSupportedException {
		Optional<GUserChatSession> optional = repository.findById(code);
		if (optional.isPresent()) {
			GUserChatSession uc = optional.get();
			// its owner, or whoever it is granted to
			securityService.checkBeingCreatorOrGranted(uc, AclGrantType.READ);
			return UserChatHistory.from(uc);
		} else
			return null;
	}

	/**
	 * Updates the description of a chat context.
	 * 
	 * @param entry Contains the chat code and new description
	 * @return The updated chat information as a lookup entry
	 * @throws IllegalStateException If the chat with the specified code doesn't
	 *                               exist
	 */
	@PostMapping(value = "changeChatDescription", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public GLookupEntry changeChatDescription(@RequestBody GLookupEntry entry) {
		Optional<GUserChatSession> data = repository.findById(entry.getCode());
		if (data.isPresent()) {
			GUserChatSession uc = data.get();
			securityService.checkBeingCreatorOrGranted(uc, AclGrantType.WRITE);
			uc.setDescription(entry.getDescription());
			repository.save(uc);
			return GLookupEntry.of(uc);
		} else
			throw new IllegalStateException("Chat not found with this code");
	}

	@GetMapping(value = "createCleanChatByModelCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GUserChatInfo createCleanChatByModelCode(
			@RequestParam(value = "modelCode", required = true) String modelCode,
			@RequestParam(value = "pipelineCode", required = false) String pipelineCode)
			throws GeboPersistenceException {
		return this.sessionLifeCycleService.createCleanChatByModelCode(modelCode, pipelineCode);
	}

	@GetMapping(value = "createCleanChatByDefaultModel", produces = MediaType.APPLICATION_JSON_VALUE)
	public GUserChatInfo createCleanChatByDefaultModel(
			@RequestParam(value = "pipelineCode", required = false) String pipelineCode)
			throws GeboPersistenceException {
		return this.sessionLifeCycleService.createCleanChatByDefaultModel(pipelineCode);
	}

	@GetMapping(value = "createCleanChatByChatProfileCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GUserChatInfo createCleanChatByChatProfileCode(
			@RequestParam(value = "chatProfileCode", required = true) String chatProfileCode,
			@RequestParam(value = "contextCode", required = false) String contextCode,
			@RequestParam(value = "pipelineCode", required = false) String pipelineCode)
			throws GeboPersistenceException {
		return this.sessionLifeCycleService.createCleanChatByChatProfileCode(chatProfileCode, contextCode, pipelineCode);
	}

	@DeleteMapping("deleteChat")
	public void deleteChat(@RequestParam("userChatContextCode") String userChatContextCode)
			throws GeboChatSessionLifecycleException {
		this.sessionLifeCycleService.removeChatSession(userChatContextCode);
	}

	@PostMapping(value = "branchChat", produces = MediaType.APPLICATION_JSON_VALUE)
	public GUserChatInfo branchChat(@RequestParam("userChatContextCode") String userChatContextCode,
			@RequestParam("requestId") String requestId)
			throws GeboChatSessionLifecycleException, GeboPersistenceException {
		return this.sessionLifeCycleService.branchChatSession(userChatContextCode, requestId);
	}

	public static record AnswerFeedbackRequest(String userChatContextCode, String requestId,
			ChatAnswerFeedbackRating rating, String comment) {
	}

	@PostMapping(value = "setAnswerFeedback", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public GChatAnswerFeedback setAnswerFeedback(@RequestBody AnswerFeedbackRequest feedback)
			throws GeboChatSessionLifecycleException {
		return this.answerFeedbackService.setFeedback(feedback.userChatContextCode(), feedback.requestId(),
				feedback.rating(), feedback.comment());
	}

	@DeleteMapping("removeAnswerFeedback")
	public void removeAnswerFeedback(@RequestParam("userChatContextCode") String userChatContextCode,
			@RequestParam("requestId") String requestId) throws GeboChatSessionLifecycleException {
		this.answerFeedbackService.removeFeedback(userChatContextCode, requestId);
	}

	@GetMapping(value = "getAnswerFeedbacks", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GChatAnswerFeedback> getAnswerFeedbacks(@RequestParam("userChatContextCode") String userChatContextCode)
			throws GeboChatSessionLifecycleException {
		return this.answerFeedbackService.getChatFeedbacks(userChatContextCode);
	}

	@GetMapping(value = "suggestChatDescription", produces = MediaType.APPLICATION_JSON_VALUE)
	public GUserChatInfo suggestChatDescription(@RequestParam("userChatContextCode") String userChatContextCode)
			throws GeboChatSessionLifecycleException {
		return this.sessionLifeCycleService.suggestChatDescription(userChatContextCode);
	}

	@GetMapping(value = "getUIConfig", produces = MediaType.APPLICATION_JSON_VALUE)
	public ChatUIOptions getUIConfig() {
		ChatUIOptions options = new ChatUIOptions(uiConfig);
		options.setOpenChatAvailable(isOpenChatAvailable());
		return options;
	}

	/**
	 * @return true when the open-chat experience can actually run: the open-chat
	 *         pipeline is registered AND its network-of-agents streaming step is
	 *         present. The step is registered only when {@code ai.gebo.openchat.enabled}
	 *         and {@code ai.gebo.agents.standard.enabled} are both on (it reuses the
	 *         standard/default agents network), so this single presence check also
	 *         covers the agents-network conditions.
	 */
	private boolean isOpenChatAvailable() {
		boolean pipelineRegistered = chatPipelinesConfiguration != null
				&& chatPipelinesConfiguration.getPipelines() != null
				&& chatPipelinesConfiguration.getPipelines().stream()
						.anyMatch(p -> OPEN_CHAT_PIPELINE.equals(p.getCode()));
		boolean networkRunning = pipelineStepsRepository != null
				&& pipelineStepsRepository.findByCode(OPEN_CHAT_NETWORK_STREAMING_STEP) != null;
		return pipelineRegistered && networkRunning;
	}

	/**
	 * Whether the minimal LLMs setup required to chat is done, i.e. at least one
	 * chat model and one embedding model are configured. Reachable by any
	 * authenticated user so the chat UI can show a clear message instead of
	 * failing when the administrator hasn't finished the LLMs setup yet.
	 *
	 * @return true if at least one chat model and one embedding model are
	 *         configured, false otherwise
	 */
	@GetMapping(value = "isMinimalLLMSSetupDone", produces = MediaType.APPLICATION_JSON_VALUE)
	public boolean isMinimalLLMSSetupDone() {
		return !chatModelRuntimeDao.getConfigurations().isEmpty()
				&& !embeddingModelRuntimeDao.getConfigurations().isEmpty();
	}

	@GetMapping(value = "exportResponse2file")
	public void exportResponse2file(@RequestParam("userContextCode") String userContextCode,
			@RequestParam("responseId") String responseId,
			@RequestParam("format") IGResponseToFileService.ResponseFormat format, HttpServletResponse response)
			throws IOException {
		String fileName = null;
		OutputStream os = response.getOutputStream();
		switch (format) {
		case EXCEL: {
			response.setContentType(EXCEL_MIME);
			fileName = "export.xlxs";
		}
			break;
		case WORD: {
			response.setContentType(DOCX_MIME);
			fileName = "export.docx";
		}
			break;
		case PDF: {
			response.setContentType(PDF_MIME);
			fileName = "export.pdf";
		}
			break;
		}

		response.setHeader("Content-Transfer-Encoding", "binary");
		response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

		response2fileService.convert(userContextCode, responseId, format, os);
	}
}