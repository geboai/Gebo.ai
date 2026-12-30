/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.services;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.tools.GAbstractAskUserChoiceQuestionTool;
import ai.gebo.architecture.architect.agents.model.EntityDialogSettings;
import ai.gebo.architecture.architect.agents.model.EntityReference;
import ai.gebo.architecture.architect.agents.model.UserEntityEventOperation;
import ai.gebo.architecture.architect.agents.model.UserPerformedEntityOperation;
import ai.gebo.architecture.architect.agents.model.WaitedEntityOperation;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.llms.chat.pipelines.service.impl.GAbstractConditionTransportTranslator;

/**
 * Carries an operation the user is asked to do on an entity (see
 * {@link WaitedEntityOperation}): down, the form to open and the
 * texts to show beside it; up, what the form reported ({@value #FEEDBACK_ACTION},
 * the name of the UI's performed action) and the entity it was done on. An
 * operation or an entity other than the ones asked for is refused. The agents are
 * told which entity was worked on, by its code.
 */
@Service
public class AskUserEntityOperationToolConditionTransportTranslator extends GAbstractConditionTransportTranslator {
	private static final Logger LOGGER = LoggerFactory
			.getLogger(AskUserEntityOperationToolConditionTransportTranslator.class);
	public static final String STANDARD_USER_EDITED_HANDLER = WaitedEntityOperation.CONDITION_TYPE;
	/** The attributes of the DTO. */
	/** The name of the entity in the code, which the UI has the form of. */
	public static final String ENTITY_ALIAS = "entityAlias";
	/** The name of the entity the user reads. */
	public static final String ENTITY_DESCRIPTION = "entityDescription";
	/** What the user is asked to do: an {@link UserEntityEventOperation} but SKIP. */
	public static final String OPERATION = "operation";
	/** How the UI opens the form: {@value #NEW} or {@value #OPEN}, its names of the actions. */
	public static final String UI_ACTION = "uiAction";
	public static final String NEW = "NEW";
	public static final String OPEN = "OPEN";
	public static final String STEP_TITLE = "stepTitle";
	public static final String STEP_DETAILED_INDICATIONS = "stepDetailedIndications";
	/** The code of the entity: in the DTO, but for an insert, and in the reaction. */
	public static final String CODE = "code";
	/** The entity to insert as the agent drafted it, with no code: the form opens filled with it. */
	public static final String DRAFT = "draft";
	/** The attributes of the reaction. */
	public static final String DESCRIPTION = "description";
	/** {@value #INSERTED}, {@value #SAVED}, {@value #DELETED} or {@value #CLOSING_WINDOW}. */
	public static final String FEEDBACK_ACTION = "feedbackAction";
	public static final String INSERTED = "INSERTED";
	public static final String SAVED = "SAVED";
	public static final String DELETED = "DELETED";
	/** The form closed with nothing done: the user skipped the operation. */
	public static final String CLOSING_WINDOW = "CLOSING_WINDOW";
	/**
	 * Told after a skip: the agent is re-executed on the message it was working on, which
	 * follows the skip in its prompt and reads as if it asked for the form again.
	 */
	static final String REQUEST_BEFORE_THE_SKIP = "The request being worked on was written before this skip: it does "
			+ "not ask for the form again. Do not propose it again: go on without it, telling how to do it by hand.";
	private static final ObjectMapper JSON = new ObjectMapper();
	static final String DEFAULT_TITLE = "The agent is suggesting to complete this data";
	static final String DEFAULT_INDICATIONS = "The agent is suggesting to complete this data, if unsure simply close the window";
	static final String NOT_AN_ENTITY_OPERATION = "The condition does not wait for an operation on an entity: ";
	static final String NO_ACTION = "The reaction does not say what was done: " + FEEDBACK_ACTION + " is missing";
	static final String UNKNOWN_ACTION = "Unknown " + FEEDBACK_ACTION + ": ";
	static final String ANOTHER_OPERATION = "Another operation was asked for, not: ";
	static final String NO_CODE = "The reaction does not say which entity was inserted: " + CODE + " is missing";
	static final String ANOTHER_ENTITY = "Another entity was asked for, not: ";

	@Override
	public boolean canTranslate(AgentSuspendedWaitingCondition condition) {
		return condition != null && condition.getLlmChosenOptions() instanceof WaitedEntityOperation;
	}

	@Override
	public String getId() {
		return STANDARD_USER_EDITED_HANDLER;
	}

	@Override
	protected void describe(AgentSuspendedWaitingCondition condition, LinkedHashMap<String, Object> attributes) {
		final WaitedEntityOperation waited = waitedIn(condition);
		final EntityDialogSettings dialog = waited.getEntityDialog();
		attributes.put(STEP_TITLE, textOr(dialog != null ? dialog.getStepTitle() : null, DEFAULT_TITLE));
		attributes.put(STEP_DETAILED_INDICATIONS,
				textOr(dialog != null ? dialog.getStepDetailedIndications() : null, DEFAULT_INDICATIONS));
		attributes.put(ENTITY_ALIAS, waited.getEntityAlias());
		attributes.put(ENTITY_DESCRIPTION, waited.readableEntityName());
		attributes.put(OPERATION, waited.getOperation().name());
		attributes.put(UI_ACTION, waited.getOperation() == UserEntityEventOperation.INSERT ? NEW : OPEN);
		if (waited.getCode() != null && !waited.getCode().isBlank()) {
			attributes.put(CODE, waited.getCode());
		}
		final Map<String, Object> draft = draftOf(waited);
		if (!draft.isEmpty()) {
			attributes.put(DRAFT, draft);
		}
	}

	/** The draft of the entity to insert; empty when there is none, the form then opening empty. */
	private static Map<String, Object> draftOf(WaitedEntityOperation waited) {
		if (waited.getOperation() != UserEntityEventOperation.INSERT || waited.getDraft() == null) {
			return Map.of();
		}
		try {
			final Map<String, Object> draft = JSON.readValue(waited.getDraft(),
					new TypeReference<LinkedHashMap<String, Object>>() {
					});
			// a new entity: the platform writes its code
			draft.remove(CODE);
			return draft;
		} catch (JsonProcessingException e) {
			LOGGER.error("The draft of a new " + waited.getEntityAlias() + " cannot be read: the form opens empty", e);
			return Map.of();
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void resolve(AgentSuspendedWaitingConditionReactionDto reaction,
			AgentSuspendedWaitingCondition savedCondition) {
		final WaitedEntityOperation waited = waitedIn(savedCondition);
		final UserEntityEventOperation done = doneIn(reaction);
		EntityReference reference = null;
		if (done != UserEntityEventOperation.SKIP) {
			if (done != waited.getOperation()) {
				throw new IllegalArgumentException(ANOTHER_OPERATION + done);
			}
			reference = new EntityReference(codeIn(reaction, waited), text(reaction, DESCRIPTION));
		}
		savedCondition.setInstanceValue(new UserPerformedEntityOperation(reference, done));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Condition:" + savedCondition.getSuspendedConditionId() + " asked " + waited.getOperation()
					+ " of " + waited.getEntityAlias() + ", the user did " + done
					+ (reference != null ? " on code:" + reference.getCode() : ""));
		}
	}

	@Override
	public String renderResolution(AgentSuspendedWaitingCondition resolved) {
		final WaitedEntityOperation waited = waitedIn(resolved);
		if (!(resolved.getInstanceValue() instanceof UserPerformedEntityOperation performed)) {
			return null;
		}
		final String who = GAbstractAskUserChoiceQuestionTool.whoAnswered(resolved);
		final EntityReference reference = performed.getReference();
		if (reference == null) {
			return who + " skipped it: the " + waited.readableEntityName() + " was not " + pastOf(waited.getOperation())
					+ "\n" + REQUEST_BEFORE_THE_SKIP;
		}
		return who + " " + pastOf(performed.getPerformedOperation()) + " the " + waited.readableEntityName()
				+ " with code: " + reference.getCode()
				+ (reference.getDescription() != null ? ", description: " + reference.getDescription() : "");
	}

	private static String pastOf(UserEntityEventOperation operation) {
		return switch (operation) {
		case INSERT -> "inserted";
		case UPDATE -> "updated";
		case DELETE -> "deleted";
		case SKIP -> "done";
		};
	}

	private static UserEntityEventOperation doneIn(AgentSuspendedWaitingConditionReactionDto reaction) {
		final String action = text(reaction, FEEDBACK_ACTION);
		if (action == null) {
			throw new IllegalArgumentException(NO_ACTION);
		}
		return switch (action) {
		case INSERTED -> UserEntityEventOperation.INSERT;
		case SAVED -> UserEntityEventOperation.UPDATE;
		case DELETED -> UserEntityEventOperation.DELETE;
		case CLOSING_WINDOW -> UserEntityEventOperation.SKIP;
		default -> throw new IllegalArgumentException(UNKNOWN_ACTION + action);
		};
	}

	/** The entity worked on: the one asked for, which a deletion reports without its code, or the one inserted. */
	private static String codeIn(AgentSuspendedWaitingConditionReactionDto reaction, WaitedEntityOperation waited) {
		final String told = text(reaction, CODE);
		final String asked = waited.getCode();
		if (asked == null) {
			if (told == null) {
				throw new IllegalArgumentException(NO_CODE);
			}
			return told;
		}
		if (told != null && !told.equals(asked)) {
			throw new IllegalArgumentException(ANOTHER_ENTITY + told);
		}
		return asked;
	}

	private static WaitedEntityOperation waitedIn(AgentSuspendedWaitingCondition condition) {
		if (condition.getLlmChosenOptions() instanceof WaitedEntityOperation waited) {
			return waited;
		}
		throw new IllegalArgumentException(NOT_AN_ENTITY_OPERATION + condition.getWaitingConditionStatement());
	}

	private static String textOr(String text, String otherwise) {
		return text != null && !text.isBlank() ? text.strip() : otherwise;
	}
}
