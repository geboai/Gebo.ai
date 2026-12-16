package ai.gebo.llms.abstraction.layer.model;

/**
 * The uses a chat model configuration is made for. Three of them are system roles, each
 * held by one configuration only (see {@code ModelRuntimeConfigureHandler}): the system
 * default chat model ({@link #CHAT} with the default flag), the system default service
 * model ({@link #INTERNAL_SERVICES}) and the system architect model ({@link #ARCHITECT}).
 */
public enum ChatModelsUses {
	/** Answers the users; with the default flag, the system default chat model. */
	CHAT,
	/** The system default service model: extraction, routing, summaries, cheap and fast. */
	INTERNAL_SERVICES,
	/**
	 * The system architect model: the one the interactive configuration of the platform
	 * works with. Only a model the models library tells fit for it may hold the role
	 * (the {@code architect} flag of its rules, see
	 * {@code IGModelsLibraryDao#isArchitectModel(String, String)}): a frontier model with
	 * a context of about a million tokens.
	 */
	ARCHITECT
}
