/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.abstraction.layer.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments The GBaseChatModelConfig class represents the
 * configuration for a chat model. It includes various configurable parameters
 * related to model behavior. A chat model has no access list of its own: who may
 * use it is decided by what uses it (a chat profile, an agent, a network of
 * agents), each with its own access.
 *
 * @param <ModelChoice> A type parameter that extends GBaseChatModelChoice.
 */
@Data
@EntityDescription(description = "A chat model configuration", entityCategory = GBaseModelConfig.class)
public class GBaseChatModelConfig<ModelChoice extends GBaseChatModelChoice> extends GBaseModelConfig<ModelChoice>
		implements IGVoiceCheckedConfig {
	@AllArgsConstructor
	@Getter
	public static enum ChatModelThinkingOption {
		NO_THINKING("Disable thinking"), LOW_THINKING("Low thinking"), MEDIUM_THINKING("Medium thinking"),
		HIGH_THINKING("Maximum thinking"), AUTO("Default thinking");

		private final String description;
	}

	/**
	 * The probability threshold used for sampling, null by default.
	 */
	private Double topP = null;

	/**
	 * The temperature setting of the model, which affects randomness in responses.
	 * Null by default.
	 */
	protected Double temperature = null;

	/***
	 * Signes the specific uses for wich the model can work and being a default
	 */
	protected List<ChatModelsUses> forUses = null;
	protected List<ChatModelFeatures> features = null;
	protected ChatModelThinkingOption thinking = null;
	protected Integer maxGeneratedTokens = null;
	/**
	 * What the model accepts as input (text, images, audio, video, documents), set at
	 * setup from the presets or the model's metadata, or by hand. Null or empty means
	 * text only: a configuration made before it existed stays text only until it is
	 * edited or given its model's metadata. A file of a request goes to the model as it
	 * is only when its modality is declared here and the provider's integration
	 * carries its type, see {@link GModelMediaGuard}.
	 */
	protected List<GModelInputModality> inputModalities = null;
	/** Whether the model heard the recording it was given when it was set. */
	protected GModelVoiceCheck voiceCheck = null;
}