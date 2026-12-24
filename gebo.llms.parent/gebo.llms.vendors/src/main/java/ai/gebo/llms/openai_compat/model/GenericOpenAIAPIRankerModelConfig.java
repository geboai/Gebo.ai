package ai.gebo.llms.openai_compat.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseRankerModelConfig;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Document
@EntityDescription(description = "A ranker model configuration for an OpenAI compatible provider", entityCategory = GBaseRankerModelConfig.class)
public class GenericOpenAIAPIRankerModelConfig extends GBaseRankerModelConfig<GenericOpenAIAPIRankerModelChoice> {

	

}
