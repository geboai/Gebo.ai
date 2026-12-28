/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.services.ClientChatCallUtil;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCallingManagerFactory;
import ai.gebo.llms.chat.abstraction.layer.config.GeboPromptsLibrary;
import ai.gebo.llms.chat.abstraction.layer.services.UserLanguageDetection;
import ai.gebo.llms.chat.pipelines.config.ChatPipelinesConfiguration;
import ai.gebo.llms.chat.pipelines.model.ChatPipelineConfiguration;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningGenerationBrief;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpening;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpeningSuggestion;
import ai.gebo.llms.chat.pipelines.service.IConversationOpeningService;
import ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderService;
import ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderServiceRepositoryPattern;

/**
 * The opening of the conversations of a pipeline: the mode is read in the
 * configuration of the pipeline, the texts come from the pipeline's provider, and in
 * the generated mode from the internal services model, told what the provider's brief
 * says through the prompt {@link GeboPromptsLibrary#CONVERSATION_OPENING_PROMPT}.
 * <p>
 * An opening is an help to start: whatever goes wrong while it is prepared is logged
 * and the conversation opens with what is left, the fixed opening or nothing.
 */
@Service
public class ConversationOpeningServiceImpl implements IConversationOpeningService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ConversationOpeningServiceImpl.class);
	/** The caller the opening names itself as in its model call: {@code opening:<pipeline code>}. */
	public static final String OPENING_CALLER_PREFIX = "opening:";
	static final String ASSISTANT_PARAM = "assistant";
	static final String SITUATION_PARAM = "situation";
	static final String GUIDANCE_PARAM = "guidance";
	static final String MAX_SUGGESTIONS_PARAM = "maxSuggestions";
	static final String REQUEST = "Write the opening of this conversation.";
	static final String INTRODUCTION_LINE = "INTRODUCTION:";
	static final String SUGGESTION_LINE = "SUGGESTION:";
	static final String LABEL_SEPARATOR = "||";
	/** The language the opening is written in when the interface of the person names none. */
	static final String DEFAULT_LANGUAGE = "English";
	/** However many a brief asks for, no more suggestions than these are shown. */
	static final int MAX_SUGGESTIONS = 8;
	static final int MAX_INTRODUCTION_LENGTH = 1200;
	static final int MAX_LABEL_LENGTH = 80;
	static final int MAX_QUESTION_LENGTH = 600;
	private final ChatPipelinesConfiguration pipelinesConfiguration;
	private final IPipelineConversationOpeningProviderServiceRepositoryPattern providers;
	private final IGPromptConfigDao promptsDao;
	private final IGChatModelRuntimeConfigurationDao chatModelsDao;
	/** Builds what the opening adds to its model call: itself as the caller. */
	private final ObjectProvider<GeboToolCallingManagerFactory> toolCallingFactory;

	public ConversationOpeningServiceImpl(ChatPipelinesConfiguration pipelinesConfiguration,
			IPipelineConversationOpeningProviderServiceRepositoryPattern providers, IGPromptConfigDao promptsDao,
			IGChatModelRuntimeConfigurationDao chatModelsDao,
			ObjectProvider<GeboToolCallingManagerFactory> toolCallingFactory) {
		this.pipelinesConfiguration = pipelinesConfiguration;
		this.providers = providers;
		this.promptsDao = promptsDao;
		this.chatModelsDao = chatModelsDao;
		this.toolCallingFactory = toolCallingFactory;
	}

	@Override
	public ConversationOpening getConversationOpening(String pipelineCode, String chatProfileCode) {
		final ChatPipelineConfiguration pipeline = pipelineOf(pipelineCode);
		final ConversationOpeningMode mode = modeOf(pipeline);
		final String code = pipeline != null ? pipeline.getCode() : pipelineCode;
		if (mode == ConversationOpeningMode.NONE) {
			return ConversationOpening.none(code);
		}
		final IPipelineConversationOpeningProviderService provider = providers.findByCode(code);
		if (provider == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Pipeline:" + code + " is configured to open its conversations as " + mode
						+ " but has no opening provider: it opens with nothing");
			}
			return ConversationOpening.none(code);
		}
		final ConversationOpening fixed;
		try {
			fixed = provider.getFixedOpening(chatProfileCode);
		} catch (RuntimeException e) {
			LOGGER.error("The opening provider of pipeline:" + code + " cannot give its opening", e);
			return ConversationOpening.none(code);
		}
		if (fixed == null) {
			return ConversationOpening.none(code);
		}
		fixed.setPipelineId(code);
		fixed.setMode(mode);
		fixed.setGenerated(false);
		if (fixed.getSuggestions() == null) {
			fixed.setSuggestions(new ArrayList<>());
		}
		return fixed;
	}

	@Override
	public ConversationOpening generateConversationOpening(String pipelineCode, String chatProfileCode,
			String languageCode) {
		final ConversationOpening fixed = getConversationOpening(pipelineCode, chatProfileCode);
		if (fixed.getMode() != ConversationOpeningMode.GENERATED) {
			return fixed;
		}
		final String code = fixed.getPipelineId();
		try {
			final IPipelineConversationOpeningProviderService provider = providers.findByCode(code);
			final ConversationOpeningGenerationBrief brief = provider != null
					? provider.getGenerationBrief(chatProfileCode)
					: null;
			if (brief == null) {
				return fixed;
			}
			final IGConfigurableChatModel<?> model = chatModelsDao
					.findByUsesOrGetDefault(ChatModelsUses.INTERNAL_SERVICES);
			final GPromptTemplateConfig prompt = promptsDao
					.findByPromptUse(GeboPromptsLibrary.CONVERSATION_OPENING_PROMPT);
			if (model == null || prompt == null) {
				LOGGER.warn("The opening of pipeline:" + code + " is not generated: "
						+ (model == null ? "no internal services or default chat model" : "its prompt is missing"));
				return fixed;
			}
			final int wanted = Math.max(1, Math.min(MAX_SUGGESTIONS,
					brief.getMaxSuggestions() > 0 ? brief.getMaxSuggestions()
							: ConversationOpeningGenerationBrief.DEFAULT_MAX_SUGGESTIONS));
			final String language = languageOf(languageCode);
			final Map<String, Object> params = Map.of(IChatRequestContext.USER_QUESTION_PROMPT_PARAM, REQUEST,
					ASSISTANT_PARAM, text(brief.getAssistant()), SITUATION_PARAM, text(brief.getSituation()),
					GUIDANCE_PARAM, text(brief.getGuidance()), MAX_SUGGESTIONS_PARAM, String.valueOf(wanted));
			final IChatRequestContext context = IChatRequestContext.builder().actualUserRequest(REQUEST)
					.interactions(List.of()).userLanguage(language).build();
			final GeboToolCallingManagerFactory factory = toolCallingFactory != null
					? toolCallingFactory.getIfAvailable()
					: null;
			final GeboToolCalling toolCalling = factory != null
					? factory.builder().caller(OPENING_CALLER_PREFIX + code).build()
					: null;
			final String reply = toolCalling != null ? model.textResponse(prompt, params, context, toolCalling)
					: model.textResponse(prompt, params, context);
			final ConversationOpening generated = parse(ClientChatCallUtil.removeThinking(reply), wanted);
			if (generated == null) {
				LOGGER.warn("The model wrote no opening to show for pipeline:" + code + ", its fixed one is kept");
				return fixed;
			}
			generated.setPipelineId(code);
			generated.setMode(ConversationOpeningMode.GENERATED);
			generated.setOpeningId(fixed.getOpeningId());
			generated.setGenerated(true);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Opening of pipeline:" + code + " generated in " + language + " by model:"
						+ model.getCode() + ": " + generated.getSuggestions().size() + " suggestion(s)");
			}
			return generated;
		} catch (LLMConfigException | RuntimeException e) {
			LOGGER.error("The opening of pipeline:" + code + " cannot be generated, its fixed one is kept", e);
			return fixed;
		}
	}

	/** The configuration of the pipeline with the code, of the default one for no code; null when there is none. */
	private ChatPipelineConfiguration pipelineOf(String pipelineCode) {
		final List<ChatPipelineConfiguration> pipelines = pipelinesConfiguration.getPipelines();
		if (pipelines == null) {
			return null;
		}
		final boolean byDefault = pipelineCode == null || pipelineCode.isBlank();
		return pipelines.stream()
				.filter(x -> byDefault ? x.isDefaultPipeline() : pipelineCode.equals(x.getCode())).findFirst()
				.orElse(null);
	}

	private static ConversationOpeningMode modeOf(ChatPipelineConfiguration pipeline) {
		return pipeline != null && pipeline.getConversationOpening() != null ? pipeline.getConversationOpening()
				: ConversationOpeningMode.NONE;
	}

	/** The language named in English, as the prompts name it. */
	static String languageOf(String languageCode) {
		final String name = UserLanguageDetection.englishName(languageCode);
		return name != null ? name : DEFAULT_LANGUAGE;
	}

	private static String text(String value) {
		return value != null ? value : "";
	}

	/**
	 * What the model wrote, read line by line: the introduction, which may go on in
	 * the lines after its own, and each suggestion with its label before the
	 * separator. Null when no suggestion can be read: there is nothing to choose then.
	 */
	static ConversationOpening parse(String reply, int maxSuggestions) {
		if (reply == null || reply.isBlank()) {
			return null;
		}
		final StringBuilder introduction = new StringBuilder();
		final List<ConversationOpeningSuggestion> suggestions = new ArrayList<>();
		boolean inIntroduction = false;
		for (String raw : reply.split("\\R")) {
			// without the list marks and the bold a model may put around its lines
			final String line = raw.replace("**", "").strip().replaceFirst("^([-*•]|\\d+[.)])\\s*", "").strip();
			if (line.isEmpty()) {
				continue;
			}
			final String upper = line.toUpperCase(Locale.ROOT);
			if (upper.startsWith(INTRODUCTION_LINE)) {
				inIntroduction = true;
				append(introduction, line.substring(INTRODUCTION_LINE.length()));
			} else if (upper.startsWith(SUGGESTION_LINE)) {
				inIntroduction = false;
				final ConversationOpeningSuggestion suggestion = suggestionOf(
						line.substring(SUGGESTION_LINE.length()));
				if (suggestion != null && suggestions.size() < maxSuggestions
						&& suggestions.stream().noneMatch(x -> x.getQuestion().equals(suggestion.getQuestion()))) {
					suggestions.add(suggestion);
				}
			} else if (inIntroduction) {
				append(introduction, line);
			}
		}
		if (suggestions.isEmpty()) {
			return null;
		}
		final ConversationOpening opening = new ConversationOpening();
		opening.setIntroduction(introduction.length() > 0 ? cut(introduction.toString(), MAX_INTRODUCTION_LENGTH) : null);
		opening.setSuggestions(suggestions);
		return opening;
	}

	private static void append(StringBuilder introduction, String text) {
		final String part = text.strip();
		if (part.isEmpty()) {
			return;
		}
		if (introduction.length() > 0) {
			introduction.append(' ');
		}
		introduction.append(part);
	}

	private static ConversationOpeningSuggestion suggestionOf(String written) {
		final int separator = written.indexOf(LABEL_SEPARATOR);
		final String label = separator >= 0 ? written.substring(0, separator).strip() : "";
		final String question = (separator >= 0 ? written.substring(separator + LABEL_SEPARATOR.length()) : written)
				.strip();
		if (question.isEmpty()) {
			return null;
		}
		return new ConversationOpeningSuggestion(null, label.isEmpty() ? null : cut(label, MAX_LABEL_LENGTH),
				cut(question, MAX_QUESTION_LENGTH));
	}

	private static String cut(String text, int length) {
		return text.length() > length ? text.substring(0, length) : text;
	}
}
