/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.tools;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;

import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.services.IGWaitExternalCondition;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.architect.agents.model.ExistingEntityParam;
import ai.gebo.architecture.architect.agents.model.InsertEntityParam;
import ai.gebo.architecture.architect.agents.model.UserEntityEventOperation;
import ai.gebo.architecture.architect.agents.model.UserPerformedEntityOperation;
import ai.gebo.architecture.architect.agents.model.WaitedEntityOperation;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCallingManagerFactory;
import ai.gebo.model.base.GBaseObject;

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
	static final String WAITING = "The operation was put to the user: the work stops here and goes on when they are done.";
	/** How every tool's description ends: what calling it does to the model's work. */
	static final String STOPS_THE_WORK = " The user may also skip the operation."
			+ " You will not see what this tool returns: your work stops here, and when the user is done"
			+ " you are executed again from the start on the same message, told what they did."
			+ " Do not count on what you worked out up to now being there then: write in notesForLater"
			+ " the very values and results you will need, not just that you have them.";

	private AskUserEntityOperationsToolFactory() {
	}

	/**************************************************************************************
	 * Declares a tool to let the user insert an entry of type passed, the angular
	 * UI must have an editor for the type alias equivalent to the type simple type
	 * name
	 * 
	 * @param mandatory whether the conversation waits for the user to do or skip it
	 */
	public static <T> ToolCallback declareAskUserInsertTool(Class<T> type, boolean mandatory) {
		return declareAskUserInsertTool(type, type.getSimpleName(), mandatory);
	}

	/******************************************************************************************
	 * Declares a tool to let the user insert an entry of type passed, the angular
	 * UI must have an editor for the type alias equivalent to entityName
	 * 
	 * @param mandatory whether the conversation waits for the user to do or skip it
	 */
	public static <T> ToolCallback declareAskUserInsertTool(Class<T> type, String entityName, boolean mandatory) {
		return ToolCallbackDeclarationUtil.declare(
				(InsertEntityParam param, ToolContext toolContext) -> askInsert(type, entityName, mandatory, param,
						toolContext),
				toolName(ASK_USER_INSERT_TOOL_PREFIX, entityName),
				"Asks the user to insert an entry of type: " + entityName + "." + STOPS_THE_WORK,
				InsertEntityParam.class, String.class);
	}

	/**************************************************************************************
	 * Declares a tool to let the user update the entry of type passed whose code the
	 * model gives, the angular UI must have an editor for the type alias equivalent to
	 * the type simple type name
	 * 
	 * @param access    tells whether the entry exists and the user may change it
	 * @param mandatory whether the conversation waits for the user to do or skip it
	 */
	public static <T extends GBaseObject> ToolCallback declareAskUserUpdateTool(Class<T> type,
			IEntityOperationAccessService access, boolean mandatory) {
		return declareAskUserUpdateTool(type, type.getSimpleName(), access, mandatory);
	}

	/** As {@link #declareAskUserUpdateTool(Class, IEntityOperationAccessService, boolean)}, for the UI's type alias entityName. */
	public static <T extends GBaseObject> ToolCallback declareAskUserUpdateTool(Class<T> type, String entityName,
			IEntityOperationAccessService access, boolean mandatory) {
		return declareOnExisting(type, entityName, access, mandatory, UserEntityEventOperation.UPDATE,
				ASK_USER_UPDATE_TOOL_PREFIX, "Asks the user to update the entry with the given code, of type: ");
	}

	/**************************************************************************************
	 * Declares a tool to let the user delete the entry of type passed whose code the
	 * model gives, the angular UI must have an editor for the type alias equivalent to
	 * the type simple type name
	 * 
	 * @param access    tells whether the entry exists and the user may change it
	 * @param mandatory whether the conversation waits for the user to do or skip it
	 */
	public static <T extends GBaseObject> ToolCallback declareAskUserDeleteTool(Class<T> type,
			IEntityOperationAccessService access, boolean mandatory) {
		return declareAskUserDeleteTool(type, type.getSimpleName(), access, mandatory);
	}

	/** As {@link #declareAskUserDeleteTool(Class, IEntityOperationAccessService, boolean)}, for the UI's type alias entityName. */
	public static <T extends GBaseObject> ToolCallback declareAskUserDeleteTool(Class<T> type, String entityName,
			IEntityOperationAccessService access, boolean mandatory) {
		return declareOnExisting(type, entityName, access, mandatory, UserEntityEventOperation.DELETE,
				ASK_USER_DELETE_TOOL_PREFIX, "Asks the user to delete the entry with the given code, of type: ");
	}

	private static <T extends GBaseObject> ToolCallback declareOnExisting(Class<T> type, String entityName,
			IEntityOperationAccessService access, boolean mandatory, UserEntityEventOperation operation,
			String toolPrefix, String description) {
		Objects.requireNonNull(access, "The access service is required: the code comes from the model");
		return ToolCallbackDeclarationUtil.declare(
				(ExistingEntityParam param, ToolContext toolContext) -> askOnExisting(type, entityName, access,
						mandatory, operation, param, toolContext),
				toolName(toolPrefix, entityName), description + entityName + "." + STOPS_THE_WORK,
				ExistingEntityParam.class, String.class);
	}

	private static String toolName(String prefix, String entityName) {
		return prefix + entityName.replaceAll(NOT_IN_A_TOOL_NAME, "_");
	}

	private static String askInsert(Class<?> type, String entityName, boolean mandatory, InsertEntityParam param,
			ToolContext toolContext) {
		return ask(type, entityName, mandatory, UserEntityEventOperation.INSERT, null, param, waitIn(toolContext));
	}

	private static String askOnExisting(Class<? extends GBaseObject> type, String entityName,
			IEntityOperationAccessService access, boolean mandatory, UserEntityEventOperation operation,
			ExistingEntityParam param, ToolContext toolContext) {
		final String code = param != null && param.getCode() != null ? param.getCode().strip() : "";
		if (code.isEmpty()) {
			return NO_CODE;
		}
		final IGWaitExternalCondition wait = waitIn(toolContext);
		if (wait != null && !access.isCanChange(type, code)) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug(operation + " of " + entityName + " code:" + code
						+ " not put to the user: no such entry they may change");
			}
			return NOT_ACCESSIBLE + code;
		}
		return ask(type, entityName, mandatory, operation, code, param, wait);
	}

	private static IGWaitExternalCondition waitIn(ToolContext toolContext) {
		return GeboToolCallingManagerFactory.control(toolContext, IGWaitExternalCondition.class);
	}

	/** Declares the operation to the loaded wait, which ends the call. */
	private static String ask(Class<?> type, String entityName, boolean mandatory, UserEntityEventOperation operation,
			String code, InsertEntityParam param, IGWaitExternalCondition wait) {
		if (wait == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug(operation + " of " + entityName + " called where nothing can wait for the user");
			}
			return NOT_AVAILABLE;
		}
		final WaitedEntityOperation waited = new WaitedEntityOperation(type.getName(), entityName, code, operation,
				param != null ? param.getDialog() : null);
		final AgentSuspendedWaitingCondition<UserPerformedEntityOperation, WaitedEntityOperation> condition = new AgentSuspendedWaitingCondition<UserPerformedEntityOperation, WaitedEntityOperation>(
				UserPerformedEntityOperation.class, statementOf(operation, entityName, code),
				param != null ? param.getWhyNeeded() : null, null, mandatory, WaitedEntityOperation.class, waited);
		condition.setConditionType(WaitedEntityOperation.CONDITION_TYPE);
		if (param != null && param.getNotesForLater() != null && !param.getNotesForLater().isBlank()) {
			condition.setNotesForLater(param.getNotesForLater().strip());
		}
		wait.waitFor(condition);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug(operation + " of " + entityName + (code != null ? " code:" + code : "") + " put to the user"
					+ (mandatory ? ", mandatory" : ", may be left undone")
					+ (condition.getNotesForLater() != null ? ", with notes for later" : "") + " (condition:"
					+ condition.getSuspendedConditionId() + ")");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Condition:" + condition.getSuspendedConditionId() + " asked with: " + param);
		}
		return WAITING;
	}

	/** Read by the user above the form, and by the model after "You were waiting for: ". */
	private static String statementOf(UserEntityEventOperation operation, String entityName, String code) {
		return switch (operation) {
		case INSERT -> "Insert of an entry of type " + entityName;
		case UPDATE -> "Update of the entry of type " + entityName + " with code " + code;
		case DELETE -> "Deletion of the entry of type " + entityName + " with code " + code;
		case SKIP -> throw new IllegalArgumentException("Skipping is an answer of the user, not an operation to ask");
		};
	}
}
