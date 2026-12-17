package ai.gebo.architecture.agents.tools;

import java.util.function.BiFunction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.services.IGWaitExternalCondition;
import ai.gebo.architecture.agents.tools.GAbstractAskUserChoiceQuestionTool.Param;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCallingManagerFactory;
import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**********************************************************************************************************************************************************
 * This tool factory creates tools that let user interact with editing entities
 * on the UI
 */
public final class AskUserEntityOperationsToolFactory {
	static final String NOT_AVAILABLE = "Asking the user is not available here: decide by yourself, choosing the most likely option, and say which you assumed.";
	static final String NO_QUESTION = "The question is missing: say plainly what you need the user to answer.";
	static final String TOO_FEW_OPTIONS = "Give the user at least two options to choose from, or one option with an explanation of their own allowed.";
	static final String WAITING = "The question was put to the user: the work stops here and goes on when they answer.";
	/**
	 * How every question tool's description ends: what calling it does to the
	 * model's work.
	 */
	static final String STOPS_THE_WORK = " Ask only what you really need, once, with everything in one question."
			+ " You will not see what this tool returns: your work stops here, and when the user answers"
			+ " you are executed again from the start on the same message, told the question and the answer."
			+ " Do not count on what you worked out up to now being there then: write in notesForLater"
			+ " the very values and results you will need, not just that you have them.";
	private static final Logger LOGGER = LoggerFactory.getLogger(AskUserEntityOperationsToolFactory.class);

	public static enum UserEntityEventOperation {
		UPDATE, INSERT, DELETE, SKIP
	}

	@Data
	@JsonClassDescription("Texts the user will see in the UI")
	public static final class EntityDialogSettings {
		@JsonPropertyDescription("dialog title")
		private String stepTitle;
		@JsonPropertyDescription("dialog detailed indications")
		private String stepDetailedIndications;
	}

	@Data
	@JsonClassDescription("Code of the entity to be edited and UI settings")
	public static final class UpdateDialogSettings {
		@JsonPropertyDescription("Report here a copy of the code of the entry the user must update")
		@NotNull
		private String code;
		@JsonPropertyDescription("UI settings")
		@NotNull
		private EntityDialogSettings dialog = new EntityDialogSettings();

	}

	@AllArgsConstructor
	@Data
	public static final class WaitedEntityOperation<T> {
		private final Class<T> waitedType;
		private final String entityAlias;
		private final String code;
		private final T entity;
		private final UserEntityEventOperation operation;
		private final EntityDialogSettings entityDialog;
	}

	public static <T> WaitedEntityOperation<T> waitForEntityInsert(Class<T> type, String entityAlias,
			EntityDialogSettings dialog) {
		return new WaitedEntityOperation<T>(type, entityAlias, null, null, UserEntityEventOperation.INSERT, dialog);
	}

	public static <T> WaitedEntityOperation<T> waitForEntityInsert(Class<T> type, EntityDialogSettings dialog) {
		return new WaitedEntityOperation<T>(type, type.getSimpleName(), null, null, UserEntityEventOperation.INSERT,
				dialog);
	}

	public static <T> WaitedEntityOperation<T> waitForEntityUpdate(Class<T> type, T entity, String entityAlias,
			String code, EntityDialogSettings dialog) {
		return new WaitedEntityOperation<T>(type, entityAlias, code, entity, UserEntityEventOperation.UPDATE, dialog);
	}

	public static <T> WaitedEntityOperation<T> waitForEntityUpdate(Class<T> type, T entity, String code,
			EntityDialogSettings dialog) {
		return new WaitedEntityOperation<T>(type, type.getSimpleName(), code, entity, UserEntityEventOperation.UPDATE,
				dialog);
	}

	public static <T> WaitedEntityOperation<T> waitForEntityUpdate(T entity, String entityAlias, String code,
			EntityDialogSettings dialog) {
		return new WaitedEntityOperation(entity.getClass(), entityAlias, code, entity, UserEntityEventOperation.UPDATE,
				dialog);
	}

	public static <T> WaitedEntityOperation<T> waitForEntityUpdate(T entity, String code, EntityDialogSettings dialog) {
		return new WaitedEntityOperation(entity.getClass(), entity.getClass().getSimpleName(), code, entity,
				UserEntityEventOperation.UPDATE, dialog);
	}

	public static <T extends GBaseObject> WaitedEntityOperation<T> waitForEntityUpdate(T entity,
			EntityDialogSettings dialog) {
		return new WaitedEntityOperation(entity.getClass(), entity.getClass().getSimpleName(), entity.getCode(), entity,
				UserEntityEventOperation.UPDATE, dialog);
	}

	public static <T extends GBaseObject> WaitedEntityOperation<T> waitForEntityUpdate(Class<T> entityType, String code,
			EntityDialogSettings dialog) {
		return new WaitedEntityOperation(entityType, entityType.getSimpleName(), code, null,
				UserEntityEventOperation.UPDATE, dialog);
	}

	public static <T extends GBaseObject> WaitedEntityOperation<T> waitForEntityDelete(T entity,
			EntityDialogSettings dialog) {
		return new WaitedEntityOperation(entity.getClass(), entity.getClass().getSimpleName(), entity.getCode(), entity,
				UserEntityEventOperation.DELETE, dialog);
	}

	@AllArgsConstructor
	@Data
	@NoArgsConstructor
	public static final class UserPerformedEntityOperation<T> {
		private T entity;
		private UserEntityEventOperation performedOperation;
	}

	/**************************************************************************************
	 * Declares a tool to let the user insert an entry of type passed, the angular
	 * UI must have an editor for the type alias equivalent to the type simple type
	 * name
	 * 
	 * @param <T>
	 * @param type
	 * @return
	 */
	public static <T> ToolCallback declareAskUserInsertTool(Class<T> type) {
		return declareAskUserInsertTool(type, type.getSimpleName());
	}

	/******************************************************************************************
	 * Declares a tool to let the user insert an entry of type passed, the angular
	 * UI must have an editor for the type alias equivalent to the type alias
	 * entityName
	 * 
	 * @param <T>
	 * @param type
	 * @param entityName
	 * @return
	 */
	public static <T> ToolCallback declareAskUserInsertTool(Class<T> type, String entityName) {
		final BiFunction<UpdateDialogSettings, ToolContext, String> function2call = (dialogSet, toolContext) -> {
			return callUserUpdateEditorTool(dialogSet.getDialog(), type, entityName, dialogSet.getCode(), toolContext);
		};
		return ToolCallbackDeclarationUtil.declare(function2call, "askUserInsert" + entityName,
				"Asks user to insert an entry of type: " + entityName, UpdateDialogSettings.class, String.class);
	}

	public static <T> ToolCallback declareAskUserUpdateTool(Class<T> type, String code) {
		return declareAskUserUpdateTool(type, type.getSimpleName(), code);
	}

	public static <T> ToolCallback declareAskUserUpdateTool(Class<T> type, String entityName, String code) {
		final BiFunction<EntityDialogSettings, ToolContext, String> function2call = (text, toolContext) -> {
			return callUserInsertEditorTool(text, type, entityName, toolContext);
		};
		return ToolCallbackDeclarationUtil.declare(function2call, "askUserUpdate" + entityName,
				"Asks user to insert an entry of type: " + entityName, EntityDialogSettings.class, String.class);
	}

	static <T> String callUserInsertEditorTool(EntityDialogSettings dialogSettings, Class<T> type, String entityName,
			ToolContext toolContext) {
		IGWaitExternalCondition wait = GeboToolCallingManagerFactory.control(toolContext,
				IGWaitExternalCondition.class);
		if (wait == null) {
			return "Waiting is not available here: this operation cannot be performed.";
		}
		WaitedEntityOperation waited = waitForEntityInsert(type, entityName, dialogSettings);
		wait.waitFor(new AgentSuspendedWaitingCondition<UserPerformedEntityOperation, WaitedEntityOperation>(
				UserPerformedEntityOperation.class, // type of the value waited for
				"Waiting for the user inserting an entry of type: " + entityName, // statement
				"The user will insert an entity of type: " + entityName
						+ " and you'll receive its reference, or the user can skip the operation", // the model's
																									// explanation
				null, false, WaitedEntityOperation.class, waited));
		return "The user intervention to insert an entity of type " + entityName
				+ " is requested, the work stops here and goes on when it comes";
	}

	static <T> String callUserUpdateEditorTool(EntityDialogSettings dialogSettings, Class<T> type, String entityName,
			String code, ToolContext toolContext) {
		IGWaitExternalCondition wait = GeboToolCallingManagerFactory.control(toolContext,
				IGWaitExternalCondition.class);
		if (wait == null) {
			return "Waiting is not available here:  this operation cannot be performed.";
		}
		WaitedEntityOperation waited = waitForEntityUpdate(type, entityName, code, dialogSettings);
		wait.waitFor(new AgentSuspendedWaitingCondition<UserPerformedEntityOperation, WaitedEntityOperation>(
				UserPerformedEntityOperation.class, // type of the value waited for
				"Waiting for the user updating an entry of type: " + entityName, // statement
				"The user will update an entity of type: " + entityName + " with code: " + code
						+ " and you'll receive its reference, or the user can skip the operation", // the model's
				// explanation
				null, false, WaitedEntityOperation.class, waited));
		return "The user intervention to update an entity of type " + entityName + " with code: " + code
				+ "  is requested, the work stops here and goes on when it comes";
	}

}
