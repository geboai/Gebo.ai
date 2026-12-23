package ai.gebo.llms.abstraction.layer.model;

import ai.gebo.model.annotations.EntityDescription;

@EntityDescription(description = "An image generation model configuration", entityCategory = GBaseModelConfig.class)
public class GBaseImageModelConfig<ModelChoice extends GBaseImageModelChoice> extends GBaseModelConfig<ModelChoice> {

}
