package ai.gebo.llms.openai.model;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.llms.abstraction.layer.model.GBaseImageModelConfig;
import ai.gebo.model.annotations.EntityDescription;

@Document
@EntityDescription(description = "An image generation model configuration for OpenAI", entityCategory = GBaseImageModelConfig.class)
public class GOpenAIImageModelConfig extends GBaseImageModelConfig<GOpenAIImageModelChoice> {

}
