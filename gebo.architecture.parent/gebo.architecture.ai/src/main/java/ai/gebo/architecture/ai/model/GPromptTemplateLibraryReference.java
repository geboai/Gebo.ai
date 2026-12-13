package ai.gebo.architecture.ai.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GPromptTemplateLibraryReference {
	@NotNull
	private String description=null;
	@NotNull
	private String promptUse = null;
	@NotNull
	private ContextContentRequired chatHistory = null;
	@NotNull
	private ContextContentRequired contextDocuments = null;
	private String langCode = null;
	private String modelProvider = null;
	private String modelCode = null;
	private Boolean agentPrompt = null;
	private String agentId = null;
	@NotNull
	private String systemReference = null;
	@NotNull
	private String userReference = null;
	/**
	 * Optional resource of the text closing every tool result of the prompt's model
	 * calls (see {@link GPromptTemplateConfig#getToolsResultsPromptTemplate()}).
	 */
	private String toolsResultsReference = null;
	/**
	 * Whether the template is kept out of the prompt templates list of the UI and
	 * cannot be copied ({@link GPromptTemplateConfig#getHidden()}).
	 */
	private Boolean hidden = null;

}
