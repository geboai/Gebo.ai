package ai.gebo.llms.abstraction.layer.model;

import org.springframework.security.web.util.UrlUtils;

import ai.gebo.llms.abstraction.layer.services.IGConfigurableRankerModel;
import ai.gebo.llms.abstraction.layer.services.IGRankerModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@EntityDescription(description = "A ranker model configuration", entityCategory = GBaseModelConfig.class)
public class GBaseRankerModelConfig<ModelChoiceType extends GBaseRankerModelChoice>
		extends GBaseModelConfig<ModelChoiceType> {
	private Integer maxDocumentsPerRequest = null;
	private Integer maxDocumentTokens = null;
	private Integer responseReserveTokens = null;
	private String fullServiceUrl = null;
	private String relativeServiceUrl = null;

	public String generateEndpointUrl() throws LLMConfigException {
		if (fullServiceUrl != null)
			return fullServiceUrl;
		if (baseUrl != null) {
			if (relativeServiceUrl != null) {
				return baseUrl + relativeServiceUrl;
			}
			return baseUrl + IGRankerModelConfigurationSupportService.STANDARD_RERANK_RELATIVE_URL;
		}
		return null;
	}
}
