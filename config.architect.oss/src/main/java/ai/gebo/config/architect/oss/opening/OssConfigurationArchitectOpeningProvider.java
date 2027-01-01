/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.opening;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.config.architect.oss.pipelines.OssConfigurationArchitectPipeline;
import ai.gebo.config.architect.oss.services.IGSystemConfigurationCatalogService;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatProfileManagementService;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningGenerationBrief;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpening;
import ai.gebo.llms.chat.pipelines.model.ui.ConversationOpeningSuggestion;
import ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderService;
import ai.gebo.security.services.IGSecurityService;

/**
 * What a conversation with the configuration architect opens with, before the
 * administrator writes: chosen by how far the configuration of the platform is.
 * <ul>
 * <li>{@link #NOTHING_CONFIGURED}: no knowledge base yet. The introduction says
 * briefly what Gebo.ai is for, and the first suggestion starts from the company.</li>
 * <li>{@link #NO_CHAT_PROFILE}: knowledge bases, and no chat profile the people would
 * chat with them by.</li>
 * <li>{@link #CONFIGURED}: both are there.</li>
 * </ul>
 * In the generated mode the model is told the same state with the catalogs of the
 * configuration ({@link IGSystemConfigurationCatalogService}), the users one left out:
 * an opening names no person.
 * <p>
 * The architect is for the administrators: anybody else is told nothing.
 */
@Service
public class OssConfigurationArchitectOpeningProvider implements IPipelineConversationOpeningProviderService {
	private static final Logger LOGGER = LoggerFactory.getLogger(OssConfigurationArchitectOpeningProvider.class);
	public static final String NOTHING_CONFIGURED = "nothing-configured";
	public static final String NO_CHAT_PROFILE = "no-chat-profile";
	public static final String CONFIGURED = "configured";
	static final int MAX_SUGGESTIONS = 4;
	private static final String ASSISTANT = "The AI Implementation Consultant of Gebo.ai: it helps the administrator of this"
			+ " installation to configure the platform starting from what the company needs, proposes practical uses"
			+ " near the company's situation and guides the configuration step by step.";
	private static final String WHAT_GEBO_AI_IS = "Gebo.ai lets the people of a company ask questions in plain language"
			+ " and get answers from the company's own documents and systems, with the sources shown.";
	private static final ConversationOpeningSuggestion START_FROM_COMPANY = new ConversationOpeningSuggestion("company",
			"Start from my company", "I am new to Gebo.ai. Explain briefly what it does, then ask me about my company"
					+ " so we can decide what to set up first.");
	private static final ConversationOpeningSuggestion PRACTICAL_USES = new ConversationOpeningSuggestion("uses",
			"Show me practical uses", "Show me practical examples of what a company does with Gebo.ai, and ask me"
					+ " which ones are close to our situation.");
	private static final ConversationOpeningSuggestion CONNECT_DOCUMENTS = new ConversationOpeningSuggestion(
			"documents", "Connect our documents", "I want our people to ask questions about the company's documents."
					+ " Which sources can I connect, and what do you need to know from me?");
	private static final ConversationOpeningSuggestion WHAT_IS_CONFIGURED = new ConversationOpeningSuggestion("state",
			"What is configured now", "Tell me what is configured in this installation now and what to complete"
					+ " before our people use it.");
	private static final ConversationOpeningSuggestion CHAT_PROFILE = new ConversationOpeningSuggestion("chat-profile",
			"Let people chat", "Guide me to create the chat profile our people will choose to ask questions on our"
					+ " knowledge bases.");
	private static final ConversationOpeningSuggestion PEOPLE = new ConversationOpeningSuggestion("people",
			"Add people and groups", "Help me add the people who will use Gebo.ai and organise them in groups with"
					+ " the right access.");
	private static final ConversationOpeningSuggestion PLAN_FROM_COMPANY = new ConversationOpeningSuggestion("plan",
			"Plan from my company", "Ask me about what my company needs next and propose a new use of Gebo.ai, with"
					+ " the steps to configure it.");
	private static final ConversationOpeningSuggestion REVIEW = new ConversationOpeningSuggestion("review",
			"Review the configuration", "Review what is configured in this installation and tell me what to complete"
					+ " or improve next.");
	private static final ConversationOpeningSuggestion ANOTHER_SOURCE = new ConversationOpeningSuggestion("source",
			"Connect another source", "I want to connect another source of documents to a knowledge base. Which"
					+ " systems can I connect, and how?");
	private final IGSecurityService securityService;
	private final IGKnowledgebaseVisibilityService knowledgeBases;
	private final IGChatProfileManagementService chatProfiles;
	private final IGSystemConfigurationCatalogService catalog;

	public OssConfigurationArchitectOpeningProvider(IGSecurityService securityService,
			IGKnowledgebaseVisibilityService knowledgeBases, IGChatProfileManagementService chatProfiles,
			IGSystemConfigurationCatalogService catalog) {
		this.securityService = securityService;
		this.knowledgeBases = knowledgeBases;
		this.chatProfiles = chatProfiles;
		this.catalog = catalog;
	}

	@Override
	public String getPipelineId() {
		return OssConfigurationArchitectPipeline.OSS_CONFIGURATION_ARCHITECT_PIPELINE;
	}

	@Override
	public ConversationOpening getFixedOpening(String chatProfileCode) {
		if (!securityService.isCurrentUserAdmin()) {
			return null;
		}
		final String state = state();
		final ConversationOpening opening = new ConversationOpening();
		opening.setOpeningId(state);
		switch (state) {
		case NOTHING_CONFIGURED -> {
			opening.setIntroduction(WHAT_GEBO_AI_IS + " This installation has no knowledge base yet: tell me about"
					+ " your company and I will propose what to set up first, then guide you step by step.");
			opening.setSuggestions(copy(START_FROM_COMPANY, PRACTICAL_USES, CONNECT_DOCUMENTS, WHAT_IS_CONFIGURED));
		}
		case NO_CHAT_PROFILE -> {
			opening.setIntroduction("This installation has knowledge bases and no chat profile yet: a chat profile is"
					+ " what your people choose to chat with them. I can guide you through it, or we can start from"
					+ " what your company needs and plan the next steps.");
			opening.setSuggestions(copy(CHAT_PROFILE, REVIEW, PEOPLE, PLAN_FROM_COMPANY));
		}
		default -> {
			opening.setIntroduction("This installation has knowledge bases and chat profiles. I can review them with"
					+ " you, add sources and people, or plan a new use starting from what your company needs.");
			opening.setSuggestions(copy(REVIEW, ANOTHER_SOURCE, PEOPLE, PLAN_FROM_COMPANY));
		}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Configuration architect opening for state:" + state + ": "
					+ opening.getSuggestions().size() + " suggestion(s)");
		}
		return opening;
	}

	@Override
	public ConversationOpeningGenerationBrief getGenerationBrief(String chatProfileCode) {
		if (!securityService.isCurrentUserAdmin()) {
			return null;
		}
		final String state = state();
		final ConversationOpeningGenerationBrief brief = new ConversationOpeningGenerationBrief();
		brief.setAssistant(ASSISTANT);
		brief.setMaxSuggestions(MAX_SUGGESTIONS);
		final StringBuilder situation = new StringBuilder();
		switch (state) {
		case NOTHING_CONFIGURED -> {
			situation.append("The installation has no knowledge base yet: the administrator is starting.\n\n");
			brief.setGuidance("The introduction says in two sentences what Gebo.ai is for (" + WHAT_GEBO_AI_IS
					+ ") and that the work starts from knowing the company. The first suggestion asks to explain the"
					+ " system briefly and to start from the person's company. The others lead to practical uses near"
					+ " a company's situation and to connecting the first documents.");
		}
		case NO_CHAT_PROFILE -> {
			situation.append("The installation has knowledge bases and no chat profile yet: a chat profile is what"
					+ " the people choose to chat with them.\n\n");
			brief.setGuidance("The introduction says in one or two sentences what is configured, by its names, and"
					+ " that a chat profile is still to be created for the people to chat. The first suggestion leads"
					+ " to creating the chat profile. The others lead to reviewing the configuration, to adding people"
					+ " and to planning a new use from what the company needs.");
		}
		default -> {
			situation.append("The installation has knowledge bases and chat profiles.\n\n");
			brief.setGuidance("The introduction says in one or two sentences what is configured, by its names. The"
					+ " suggestions lead to the most useful next steps for this configuration: completing what the"
					+ " configuration shows as not finished first, then connecting another source or adding people,"
					+ " then planning a new use from what the company needs.");
		}
		}
		situation.append(catalog.getSystemsCatalog()).append('\n');
		situation.append(catalog.getKnowledgeBasesCatalog()).append('\n');
		situation.append(catalog.getChatProfilesCatalog());
		brief.setSituation(situation.toString());
		return brief;
	}

	/** How far the configuration is, as the administrator asking reads it. */
	String state() {
		final List<?> bases = knowledgeBases.allVisibleKnowledgebases();
		if (bases == null || bases.isEmpty()) {
			return NOTHING_CONFIGURED;
		}
		try {
			final List<?> profiles = chatProfiles.getAccessibleChatprofiles();
			return profiles == null || profiles.isEmpty() ? NO_CHAT_PROFILE : CONFIGURED;
		} catch (LLMConfigException e) {
			throw new IllegalStateException("The chat profiles cannot be read", e);
		}
	}

	/** Each opening its own suggestions: who receives one may change it. */
	private static List<ConversationOpeningSuggestion> copy(ConversationOpeningSuggestion... suggestions) {
		return java.util.Arrays.stream(suggestions)
				.map(x -> new ConversationOpeningSuggestion(x.getId(), x.getLabel(), x.getQuestion())).toList();
	}
}
