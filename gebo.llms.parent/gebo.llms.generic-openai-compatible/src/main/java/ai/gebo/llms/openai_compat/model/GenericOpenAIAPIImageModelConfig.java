package ai.gebo.llms.openai_compat.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseImageModelConfig;
import ai.gebo.model.annotations.EntityDescription;

@Document
@EntityDescription(description = "An image generation model configuration for an OpenAI compatible provider", entityCategory = GBaseImageModelConfig.class)
public class GenericOpenAIAPIImageModelConfig extends GBaseImageModelConfig<GenericOpenAIAPIImageModelChoice> {

}
