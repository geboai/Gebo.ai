package ai.gebo.llms.chat.pipelines.model;

import com.drew.lang.annotations.NotNull;

import ai.gebo.model.base.IGHiddenEntity;
import lombok.Data;

@Data
public class ChatPipelineConfiguration implements IGHiddenEntity {
	@NotNull
	private String code = null;
	@NotNull
	private String description = null;
	@NotNull
	private String stepInputId = null;
	@NotNull
	private String stepRouterId = null;
	private boolean defaultPipeline = false;
	/** The output step that respawns a suspended network of agents of a conversation; null for none. */
	private String respawnStepId = null;
	/**
	 * Whether the pipeline is kept out of sight: not listed where the administrator
	 * configures the pipelines. It runs as any other one, found by its code.
	 */
	private Boolean hidden = null;
	/**
	 * How the pipeline opens a conversation nobody wrote in yet, with what its opening
	 * provider tells
	 * ({@link ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderService}):
	 * null, as {@link ConversationOpeningMode#NONE}, for nothing.
	 */
	private ConversationOpeningMode conversationOpening = null;
}
