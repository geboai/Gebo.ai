package ai.gebo.llms.openai_compat.modeltypes;

import ai.gebo.llms.abstraction.layer.model.GTextToSpeechModelType;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPITextToSpeechModelConfig;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;
@Data
@EntityDescription(description = "A text-to-speech model provider with an OpenAI compatible API", entityCategory = GTextToSpeechModelType.class)
public class GenericOpenAITextToSpeechModelType extends GTextToSpeechModelType {

	/** Base URL for the OpenAI-compatible API endpoint */
	private String baseUrl = null;
	/** Provider for the list of available models */
	private String modelsListProvider = null;
	// providerId is inherited from GModelType and bound from providers.yml.
	/** Flag indicating whether authentication is optional */
	private boolean optionalAuthentication = false;

	public GenericOpenAITextToSpeechModelType() {
		setModelConfigurationClass(GenericOpenAIAPITextToSpeechModelConfig.class.getName());
	}

}
