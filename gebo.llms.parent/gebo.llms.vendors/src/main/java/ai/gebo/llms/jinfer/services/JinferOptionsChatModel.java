/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.StructuredOutputChatOptions;
import org.springframework.ai.model.tool.ToolCallingChatOptions;

import com.qxotic.jinfer.spring.ai.JinferChatModel;
import com.qxotic.jinfer.spring.ai.JinferChatOptions;

import reactor.core.publisher.Flux;

/**
 * One Gebo chat model's view of a shared pool of jinfer chat pipelines: each request runs on a free
 * pipeline (waiting for one when all are busy), with this view's own default options (sampling,
 * thinking, output limit, tools) under the request's, the request's winning, as a provider's chat
 * model applies its defaults. The pipeline applies the model's recommended sampling under both.
 */
public class JinferOptionsChatModel implements ChatModel {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferOptionsChatModel.class);
	private final JinferPipelines.Lease<JinferChatModel> pipelines;
	private final String modelName;
	private final JinferChatOptions defaults;

	public JinferOptionsChatModel(JinferPipelines.Lease<JinferChatModel> pipelines, String modelName,
			JinferChatOptions defaults) {
		this.pipelines = pipelines;
		this.modelName = modelName;
		this.defaults = defaults;
	}

	@Override
	public ChatResponse call(Prompt prompt) {
		final Prompt effective = effective(prompt);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer chat call on " + modelName + " with " + effective.getInstructions().size()
					+ " message(s)");
		}
		return pipelines.call(pipeline -> pipeline.call(effective));
	}

	@Override
	public Flux<ChatResponse> stream(Prompt prompt) {
		final Prompt effective = effective(prompt);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer chat stream on " + modelName + " with " + effective.getInstructions().size()
					+ " message(s)");
		}
		return pipelines.stream(pipeline -> pipeline.stream(effective));
	}

	@Override
	public ChatOptions getDefaultOptions() {
		return defaults;
	}

	/**
	 * The request with this view's defaults under its options: a request naming tools replaces the
	 * default tools, one naming none inherits them (Spring AI's tool precedence); the model is the
	 * pipelines' own, a jinfer pipeline refusing any other.
	 */
	Prompt effective(Prompt prompt) {
		final ChatOptions requested = prompt.getOptions();
		final JinferChatOptions.Builder merged = defaults.mutate();
		if (requested != null) {
			merged.combineWith(requested.mutate());
			if (requested instanceof ToolCallingChatOptions tools) {
				merged.toolCallbacks(
						ToolCallingChatOptions.mergeToolCallbacks(tools.getToolCallbacks(), defaults.getToolCallbacks()))
						.toolContext(ToolCallingChatOptions.mergeToolContext(tools.getToolContext(),
								defaults.getToolContext()));
			}
			if (requested instanceof StructuredOutputChatOptions structured && structured.getOutputSchema() != null) {
				merged.outputSchema(structured.getOutputSchema());
			}
		}
		merged.model(modelName);
		final JinferChatOptions options = merged.build();
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("jinfer chat options for " + modelName + ": temperature=" + options.getTemperature()
					+ " topP=" + options.getTopP() + " topK=" + options.getTopK() + " maxTokens="
					+ options.getMaxTokens() + " tools="
					+ (options.getToolCallbacks() != null ? options.getToolCallbacks().stream()
							.map(x -> x.getToolDefinition().name()).toList() : null));
		}
		return new Prompt(prompt.getInstructions(), options);
	}
}
