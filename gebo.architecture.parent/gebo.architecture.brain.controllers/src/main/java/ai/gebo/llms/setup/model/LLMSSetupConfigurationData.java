package ai.gebo.llms.setup.model;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.architecture.setup.model.RuntimeConfigurationContainer;
import ai.gebo.llms.setup.config.LLMSModelsPresets;
import ai.gebo.llms.setup.config.LLMSVendorInfo;
import lombok.Data;

@Data
public class LLMSSetupConfigurationData {
	public static class LLMSSetupConfiguration
			extends RuntimeConfigurationContainer<List<LLMSModelsPresets>, LLMSVendorInfo, LLMExistingConfiguration> {
	};

	private List<LLMSSetupConfiguration> configurations = new ArrayList<LLMSSetupConfigurationData.LLMSSetupConfiguration>();
	private Boolean canRunAutoconfigure = null;
	private Boolean embeddingModelExists = null;
	private Boolean defaultChatModelExists = null;
	private Boolean internalServicesChatModelExists = null;
	private Boolean architectChatModelExists = null;
	private Boolean rankerModelExists = null;
	private Boolean imagesModelExists = null;
	private Boolean ttsModelExists = null;
	private Boolean transcriptModelExists = null;
	private Boolean decisionModelExists = null;
}
