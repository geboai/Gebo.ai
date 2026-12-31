/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.tools;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.ai.tool.metadata.ToolMetadata;
import org.springframework.core.ResolvableType;

import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.services.IGWaitExternalCondition;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.architect.agents.model.ExistingEntityParam;
import ai.gebo.architecture.architect.agents.model.InsertEntityDraftParam;
import ai.gebo.architecture.architect.agents.model.InsertEntityDraftWithReadersParam;
import ai.gebo.architecture.architect.agents.model.InsertEntityParam;
import ai.gebo.architecture.architect.agents.model.UserEntityEventOperation;
import ai.gebo.architecture.architect.agents.model.UserPerformedEntityOperation;
import ai.gebo.architecture.architect.agents.model.WaitedEntityOperation;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCallingManagerFactory;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.security.services.IGAclSupport;

/**********************************************************************************************************************************************************
 * This tool factory creates tools that let user interact with editing entities
 * on the UI.
 * <p>
 * Calling one suspends the run: the tool declares what the user is asked to do to
 * the loaded {@link IGWaitExternalCondition}, which ends the call, the UI opens the
 * form of the entity and the run goes on, told what the user did (a
 * {@link UserPerformedEntityOperation}), when they are done. The model never reads
 * what the tool returns once it asked, so its description tells it
 * ({@link #STOPS_THE_WORK}).
 * <p>
 * Asking for an insert, the model may draft the new entity ({@link EntityDraftReader}):
 * its form opens already filled with the draft, which the user checks, changes and
 * saves. The draft never has a code, whatever the model gives. For an entity that has
 * an access list, the model may also name who the new entity is given to in reading
 * ({@link #declareAskUserInsertTool(Class, String, String, IEntityOperationAccessService, boolean, IGAclSupport)}):
 * the form opens with that list, the user's to check as the rest of the draft.
 * <p>
 * Whoever declares a tool says whether its condition is mandatory: a mandatory one
 * holds the conversation until the user does the operation or skips it, which is an
 * answer; one that is not leaves the conversation free to go on, the suspended run
 * being dropped when the user writes another message. The model has no say in it.
 */
public final class AskUserEntityOperationsToolFactory {
	private static final Logger LOGGER = LoggerFactory.getLogger(AskUserEntityOperationsToolFactory.class);
	private static final String ASK_USER_INSERT_TOOL_PREFIX = "askUserInsert";
	private static final String ASK_USER_UPDATE_TOOL_PREFIX = "askUserUpdate";
	private static final String ASK_USER_DELETE_TOOL_PREFIX = "askUserDelete";
	/** What a model provider does not take in the name of a tool. */
	private static final String NOT_IN_A_TOOL_NAME = "[^a-zA-Z0-9_-]";
	static final String NOT_AVAILABLE = "Asking the user is not available here: this operation cannot be performed, go on without it and say so.";
	static final String NO_CODE = "The code is missing: give the code of the entry the user must work on.";
	static final String NOT_ACCESSIBLE = "There is no entry with this code the user may change. Code: ";
	static final String TAKES_THE_CODE_OF = ". This tool takes the code of an entry of type: ";
	static final String WAITING = "The operation was put to the user: the work stops here and goes on when they are done.";
	/** What a model is told of the draft of the entry to insert. */
	static final String DRAFTS_THE_ENTRY = " Give in draft the entry as you propose it: the form opens already filled"
			+ " with it, and the user checks it, changes what they want and saves it. Leave out of the draft what you"
			+ " do not know. Its code is written by the platform when it is saved, and you are told it then.";
	/** What a model is told of who the entry to insert is given to. */
	static final String NAMES_THE_READERS = " Say who may read the new entry in readerGroupCodes, readerUsernames or"
			+ " readableByEveryone: the form opens with that access list, which the user checks. Name the group the entry"
			+ " is meant for to keep it to that group. When you say nothing of it the form proposes its usual list: the"
			+ " one of what the entry is under, or every user.";
	/** How every tool's description ends: what calling it does to the model's work. */
	static final String STOPS_THE_WORK = " The user may also skip the operation."
			+ " You will not see what this tool returns: your work stops here, and when the user is done"
			+ " you are executed again from the start on the same message, told what they did."
			+ " Do not count on what you worked out up to now being there then: write in notesForLater"
			+ " the very values and results you will need, not just that you have them.";

	private AskUserEntityOperationsToolFactory() {
	}

	/**************************************************************************************
	 * Declares a tool to let the user insert an entry of type passed, which the model
	 * may draft: the fields of the type are the ones it is offered.
	 * 
	 * @param entityAlias       the name of the entity in the code: the angular UI must
	 *                          have an editor registered for it, and it ends the name
	 *                          of the tool
	 * @param entityDescription the name of the entity the user and the model read, as
	 *                          "knowledge base"
	 * @param access            tells whether the entries a draft names by their code
	 *                          exist and the user may work on them
	 * @param mandatory         whether the conversation waits for the user to do or skip it
	 */
	public static <T> ToolCallback declareAskUserInsertTool(Class<T> type, String entityAlias,
			String entityDescription, IEntityOperationAccessService access, boolean mandatory) {
		return declareAskUserInsertTool(type, entityAlias, entityDescription, access, mandatory, List.of());
	}

	/**************************************************************************************
	 * The same, for an entity with fields holding the code of something its class cannot
	 * declare a reference to: a draft naming one that is not there goes back to the model.
	 * 
	 * @param codes those fields, each with how its code is looked for
	 */
	public static <T> ToolCallback declareAskUserInsertTool(Class<T> type, String entityAlias,
			String entityDescription, IEntityOperationAccessService access, boolean mandatory,
			List<DraftedCode> codes) {
		final WorkedEntity entity = new WorkedEntity(type, entityAlias, entityDescription);
		final EntityDraftReader drafts = new EntityDraftReader(type, access, codes);
		final ToolDefinition definition = ToolDefinition.builder()
				.name(toolName(ASK_USER_INSERT_TOOL_PREFIX, entityAlias))
				.description("Asks the user to insert a new entry of type: " + entityDescription + "."
						+ DRAFTS_THE_ENTRY + STOPS_THE_WORK)
				.inputSchema(drafts.parameterSchema()).build();
		// the draft is taken as it comes and read here, so that the model is told what is wrong in it
		return new FunctionToolCallback<InsertEntityDraftParam<Object>, String>(definition,
				ToolMetadata.builder().build(),
				ResolvableType.forClassWithGenerics(InsertEntityDraftParam.class, Object.class).getType(),
				(param, toolContext) -> askToInsert(entity, drafts, null, mandatory, param, waitIn(toolContext)), null);
	}

	/**************************************************************************************
	 * Declares a tool to let the user insert an entry of type passed, which has an
	 * access list: the model may draft it and say who may read it, by the codes of the
	 * users groups and by the usernames. The form opens with the draft and with that
	 * access list, the entry's own.
	 * 
	 * @param entityAlias       as in
	 *                          {@link #declareAskUserInsertTool(Class, String, String, IEntityOperationAccessService, boolean)}
	 * @param entityDescription as there
	 * @param access            as there
	 * @param mandatory         as there
	 * @param acl               turns who the model names into the access list as the
	 *                          platform stores it
	 */
	public static <T extends IAclGrantedResource> ToolCallback declareAskUserInsertTool(Class<T> type,
			String entityAlias, String entityDescription, IEntityOperationAccessService access, boolean mandatory,
			IGAclSupport acl) {
		return declareAskUserInsertTool(type, entityAlias, entityDescription, access, mandatory, acl, List.of());
	}

	/**************************************************************************************
	 * The same, for an entity with fields holding the code of something its class cannot
	 * declare a reference to: a draft naming one that is not there goes back to the model.
	 * 
	 * @param codes those fields, each with how its code is looked for
	 */
	public static <T extends IAclGrantedResource> ToolCallback declareAskUserInsertTool(Class<T> type,
			String entityAlias, String entityDescription, IEntityOperationAccessService access, boolean mandatory,
			IGAclSupport acl, List<DraftedCode> codes) {
		Objects.requireNonNull(acl, "The ACL support is required: the model names who the entry is given to");
		final WorkedEntity entity = new WorkedEntity(type, entityAlias, entityDescription);
		final EntityDraftReader drafts = new EntityDraftReader(type, access, codes);
		final ToolDefinition definition = ToolDefinition.builder()
				.name(toolName(ASK_USER_INSERT_TOOL_PREFIX, entityAlias))
				.description("Asks the user to insert a new entry of type: " + entityDescription + "."
						+ DRAFTS_THE_ENTRY + NAMES_THE_READERS + STOPS_THE_WORK)
				.inputSchema(drafts.parameterSchema(InsertEntityDraftWithReadersParam.class)).build();
		return new FunctionToolCallback<InsertEntityDraftWithReadersParam<Object>, String>(definition,
				ToolMetadata.builder().build(),
				ResolvableType.forClassWithGenerics(InsertEntityDraftWithReadersParam.class, Object.class).getType(),
				(param, toolContext) -> askToInsert(entity, drafts, acl, mandatory, param, waitIn(toolContext)), null);
	}

	/**************************************************************************************
	 * Declares a tool to let the user update the entry of type passed whose code the
	 * model gives.
	 * 
	 * @param entityAlias       as in {@link #declareAskUserInsertTool}
	 * @param entityDescription as in {@link #declareAskUserInsertTool}
	 * @param access            tells whether the entry exists and the user may change it
	 * @param mandatory         whether the conversation waits for the user to do or skip it
	 */
	public static <T extends GBaseObject> ToolCallback declareAskUserUpdateTool(Class<T> type, String entityAlias,
			String entityDescription, IEntityOperationAccessService access, boolean mandatory) {
		return declareAskUserUpdateTool(type, entityAlias, entityDescription, access, mandatory, null);
	}

	/**************************************************************************************
	 * Declares a tool to let the user update the entry of type passed whose code the
	 * model gives, telling the model what the form of an entry already saved does not
	 * change: it would otherwise send the user to do there what they cannot.
	 * 
	 * @param entityAlias       as in {@link #declareAskUserInsertTool}
	 * @param entityDescription as in {@link #declareAskUserInsertTool}
	 * @param access            tells whether the entry exists and the user may change it
	 * @param mandatory         whether the conversation waits for the user to do or skip it
	 * @param notChanged        whole sentences for the model alone, the user does not read
	 *                          them; null when the form changes everything
	 */
	public static <T extends GBaseObject> ToolCallback declareAskUserUpdateTool(Class<T> type, String entityAlias,
			String entityDescription, IEntityOperationAccessService access, boolean mandatory, String notChanged) {
		Objects.requireNonNull(access, "The access service is required: the code comes from the model");
		return declareOnExisting(new WorkedEntity(type, entityAlias, entityDescription),
				code -> access.isCanChange(type, code), mandatory, UserEntityEventOperation.UPDATE,
				ASK_USER_UPDATE_TOOL_PREFIX, "Asks the user to update the entry with the given code, of type: ",
				notChanged);
	}

	/**************************************************************************************
	 * Declares a tool to let the user update the entry whose code the model gives, of a
	 * type the platform does not store as its other entities and so finds by a service
	 * of its own, as a user by its username.
	 * 
	 * @param type              the class of the entity
	 * @param entityAlias       as in {@link #declareAskUserInsertTool}
	 * @param entityDescription as in {@link #declareAskUserInsertTool}
	 * @param canChange         tells whether the entry with the code given exists and the
	 *                          current user may change it: one answer for both, so that
	 *                          the model does not learn which codes exist
	 * @param mandatory         whether the conversation waits for the user to do or skip it
	 */
	public static ToolCallback declareAskUserUpdateTool(Class<?> type, String entityAlias, String entityDescription,
			Predicate<String> canChange, boolean mandatory) {
		return declareOnExisting(new WorkedEntity(type, entityAlias, entityDescription), canChange, mandatory,
				UserEntityEventOperation.UPDATE, ASK_USER_UPDATE_TOOL_PREFIX,
				"Asks the user to update the entry with the given code, of type: ");
	}

	/**************************************************************************************
	 * Declares a tool to let the user delete the entry of type passed whose code the
	 * model gives.
	 * 
	 * @param entityAlias       as in {@link #declareAskUserInsertTool}
	 * @param entityDescription as in {@link #declareAskUserInsertTool}
	 * @param access            tells whether the entry exists and the user may change it
	 * @param mandatory         whether the conversation waits for the user to do or skip it
	 */
	public static <T extends GBaseObject> ToolCallback declareAskUserDeleteTool(Class<T> type, String entityAlias,
			String entityDescription, IEntityOperationAccessService access, boolean mandatory) {
		return declareOnExisting(type, new WorkedEntity(type, entityAlias, entityDescription), access, mandatory,
				UserEntityEventOperation.DELETE, ASK_USER_DELETE_TOOL_PREFIX,
				"Asks the user to delete the entry with the given code, of type: ");
	}

	/** The entity a tool works on: its class, its name in the code and the one people read. */
	private record WorkedEntity(Class<?> type, String alias, String description) {
		private WorkedEntity {
			Objects.requireNonNull(type, "The type of the entity is required");
			requireText(alias, "The alias of the entity is required: the UI opens its form by it");
			requireText(description, "The description of the entity is required: the user reads it");
		}

		private static void requireText(String text, String otherwise) {
			if (text == null || text.isBlank()) {
				throw new IllegalArgumentException(otherwise);
			}
		}
	}

	private static <T extends GBaseObject> ToolCallback declareOnExisting(Class<T> type, WorkedEntity entity,
			IEntityOperationAccessService access, boolean mandatory, UserEntityEventOperation operation,
			String toolPrefix, String description) {
		Objects.requireNonNull(access, "The access service is required: the code comes from the model");
		return declareOnExisting(entity, code -> access.isCanChange(type, code), mandatory, operation, toolPrefix,
				description);
	}

	private static ToolCallback declareOnExisting(WorkedEntity entity, Predicate<String> canChange, boolean mandatory,
			UserEntityEventOperation operation, String toolPrefix, String description) {
		return declareOnExisting(entity, canChange, mandatory, operation, toolPrefix, description, null);
	}

	private static ToolCallback declareOnExisting(WorkedEntity entity, Predicate<String> canChange, boolean mandatory,
			UserEntityEventOperation operation, String toolPrefix, String description, String note) {
		Objects.requireNonNull(canChange, "Who tells whether the entry may be changed is required: the code comes from the model");
		return ToolCallbackDeclarationUtil.declare(
				(ExistingEntityParam param, ToolContext toolContext) -> askOnExisting(entity, canChange, mandatory,
						operation, param, toolContext),
				toolName(toolPrefix, entity.alias()), description + entity.description() + "."
						+ (note != null && !note.isBlank() ? " " + note.strip() : "") + STOPS_THE_WORK,
				ExistingEntityParam.class, String.class);
	}

	/**
	 * @param acl null for an entity whose access list the model does not propose
	 */
	private static String askToInsert(WorkedEntity entity, EntityDraftReader drafts, IGAclSupport acl,
			boolean mandatory, InsertEntityDraftParam<Object> param, IGWaitExternalCondition wait) {
		String draft = null;
		if (wait != null && param != null) {
			try {
				if (param.getDraft() != null) {
					draft = drafts.read(param.getDraft());
				}
				if (acl != null && param instanceof InsertEntityDraftWithReadersParam<Object> named) {
					draft = drafts.withReaders(draft, acl, named);
				}
			} catch (EntityDraftReader.DraftRefusedException e) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("INSERT of " + entity.alias() + " not put to the user, the draft goes back to the model");
				}
				if (LOGGER.isTraceEnabled()) {
					LOGGER.trace("Draft of " + entity.alias() + ": " + param + " refused: " + e.getMessage());
				}
				return e.getMessage();
			}
		}
		return ask(entity, mandatory, UserEntityEventOperation.INSERT, null, draft, param, wait);
	}

	private static String toolName(String prefix, String entityAlias) {
		return prefix + entityAlias.replaceAll(NOT_IN_A_TOOL_NAME, "_");
	}

	private static String askOnExisting(WorkedEntity entity, Predicate<String> canChange, boolean mandatory,
			UserEntityEventOperation operation, ExistingEntityParam param, ToolContext toolContext) {
		final String code = param != null && param.getCode() != null ? param.getCode().strip() : "";
		if (code.isEmpty()) {
			return NO_CODE;
		}
		final IGWaitExternalCondition wait = waitIn(toolContext);
		if (wait != null && !canChange.test(code)) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug(operation + " of " + entity.alias() + " code:" + code
						+ " not put to the user: no such entry they may change");
			}
			return NOT_ACCESSIBLE + code + TAKES_THE_CODE_OF + entity.description()
					+ ": read it in the configuration and ask again.";
		}
		return ask(entity, mandatory, operation, code, null, param, wait);
	}

	private static IGWaitExternalCondition waitIn(ToolContext toolContext) {
		return GeboToolCallingManagerFactory.control(toolContext, IGWaitExternalCondition.class);
	}

	/** Declares the operation to the loaded wait, which ends the call. */
	private static String ask(WorkedEntity entity, boolean mandatory, UserEntityEventOperation operation, String code,
			String draft, InsertEntityParam param, IGWaitExternalCondition wait) {
		if (wait == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug(operation + " of " + entity.alias() + " called where nothing can wait for the user");
			}
			return NOT_AVAILABLE;
		}
		final WaitedEntityOperation waited = new WaitedEntityOperation(entity.type().getName(), entity.alias(),
				entity.description(), code, operation, param != null ? param.getDialog() : null, draft);
		final AgentSuspendedWaitingCondition<UserPerformedEntityOperation, WaitedEntityOperation> condition = new AgentSuspendedWaitingCondition<UserPerformedEntityOperation, WaitedEntityOperation>(
				UserPerformedEntityOperation.class, statementOf(operation, entity.description(), code),
				param != null ? param.getWhyNeeded() : null, null, mandatory, WaitedEntityOperation.class, waited);
		condition.setConditionType(WaitedEntityOperation.CONDITION_TYPE);
		if (param != null && param.getNotesForLater() != null && !param.getNotesForLater().isBlank()) {
			condition.setNotesForLater(param.getNotesForLater().strip());
		}
		wait.waitFor(condition);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug(operation + " of " + entity.alias() + (code != null ? " code:" + code : "") + " put to the user"
					+ (mandatory ? ", mandatory" : ", may be left undone")
					+ (draft != null ? ", drafted" : "")
					+ (condition.getNotesForLater() != null ? ", with notes for later" : "") + " (condition:"
					+ condition.getSuspendedConditionId() + ")");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Condition:" + condition.getSuspendedConditionId() + " asked with: " + param);
		}
		return WAITING;
	}

	/** Read by the user above the form, and by the model after "You were waiting for: ". */
	private static String statementOf(UserEntityEventOperation operation, String entityDescription, String code) {
		return switch (operation) {
		case INSERT -> "Insert a new " + entityDescription;
		case UPDATE -> "Update the " + entityDescription + " with code " + code;
		case DELETE -> "Delete the " + entityDescription + " with code " + code;
		case SKIP -> throw new IllegalArgumentException("Skipping is an answer of the user, not an operation to ask");
		};
	}
}
