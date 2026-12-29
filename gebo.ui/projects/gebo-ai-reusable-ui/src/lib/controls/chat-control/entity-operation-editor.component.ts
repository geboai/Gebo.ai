/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, inject, Input } from "@angular/core";
import { AgentSuspendedWaitingConditionDto } from "@gebo.ai/gebo-ai-rest-api";
import { GeboActionPerformedEvent, GeboActionPerformedType, GeboActionType } from "../../architecture/actions.model";
import { GeboUIActionRoutingService } from "../../architecture/gebo-ui-action-routing.service";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { GeboAIChatConditionEditor, GeboAIChatConditionEditorAnswer } from "./chat-condition-editor";
import { GeboAISuspensionTextsService } from "./chat-suspension-texts";

/** The type of the conditions an agent asks the user to work on an entity with, as the backend names it. */
export const ENTITY_OPERATION_CONDITION_TYPE = "standard-platform-user-editing-operation";

/** What the user is asked to do with the entity. */
type EntityOperation = "INSERT" | "UPDATE" | "DELETE";
/** What the form reports: the names, which is how the backend reads them, not the numbers of the enumeration. */
type PerformedAction = keyof typeof GeboActionPerformedType;

/** What the form of the entity reports once the operation asked for is done. */
const DONE_WHEN: { [operation in EntityOperation]: PerformedAction } = {
    INSERT: "INSERTED", UPDATE: "SAVED", DELETE: "DELETED"
};
const SKIPPED: PerformedAction = "CLOSING_WINDOW";

/** A form opened for an answer: what it was asked, and whether it did something that was not asked. */
interface OpenedForm {
    answer?: GeboAIChatConditionEditorAnswer;
    operation?: EntityOperation;
    didSomethingElse: boolean;
}

/**
 * An agent asks the user to insert, update or delete an entity: the form of the entity
 * is opened through the action routing, with the agent's title and indications above it,
 * and what the user did there is the answer. Closing the form without doing it, by its
 * window or by its cancel button, skips the operation as the skip button does.
 */
@Component({
    selector: "gebo-ai-entity-operation-editor",
    templateUrl: "entity-operation-editor.component.html",
    styleUrls: ["entity-operation-editor.component.scss"],
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIChatControlModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIEntityOperationEditorComponent"), multi: false }]
})
export class GeboAIEntityOperationEditorComponent implements GeboAIChatConditionEditor {
    private actionRouting = inject(GeboUIActionRoutingService);
    private suspensionTexts = inject(GeboAISuspensionTextsService);
    @Input() condition?: AgentSuspendedWaitingConditionDto;
    @Input() answer?: GeboAIChatConditionEditorAnswer;
    @Input() disabled: boolean = false;
    /**
     * Whether the operations on entities are all the user is asked: opening the form
     * and skipping are then the only choices shown, and what is done is sent as it is
     * done, as is the skip of a form closed with nothing done.
     */
    @Input() answersAlone: boolean = false;
    /** Told when the answer is written, so that whoever hosts the editor sends it. */
    @Input() answered?: () => void;
    /** Whether this application has no form for the entity: the user can only skip. */
    noForm: boolean = false;

    get operation(): EntityOperation | undefined {
        return this.condition?.attributes?.["operation"];
    }

    /** How the entity is called for the user; its alias, which opens the form, is for the code only. */
    get entityDescription(): string | undefined {
        return this.condition?.attributes?.["entityDescription"];
    }

    get stepTitle(): string | undefined {
        return this.condition?.attributes?.["stepTitle"];
    }

    get stepDetailedIndications(): string | undefined {
        return this.condition?.attributes?.["stepDetailedIndications"];
    }

    /** Whether the agent drafted the entity to insert: the form opens filled with it. */
    get drafted(): boolean {
        return this.operation === "INSERT" && !!this.condition?.attributes?.["draft"];
    }

    /** Whether the user did what was asked: the form is not opened again, an insert would be done twice. */
    get done(): boolean {
        return !!this.operation && this.answer?.attributes["feedbackAction"] === DONE_WHEN[this.operation];
    }

    get skipped(): boolean {
        return this.answer?.attributes["feedbackAction"] === SKIPPED;
    }

    open(): void {
        const attributes = this.condition?.attributes;
        if (this.disabled || this.done || !attributes) {
            return;
        }
        // the form reports to the answer it was opened for
        const opened: OpenedForm = { answer: this.answer, operation: this.operation, didSomethingElse: false };
        this.noForm = !this.actionRouting.routeEvent({
            contextType: ENTITY_OPERATION_CONDITION_TYPE,
            context: { code: this.condition?.conditionId },
            actionType: attributes["uiAction"] === "NEW" ? GeboActionType.NEW : GeboActionType.OPEN,
            targetType: attributes["entityAlias"],
            target: this.drafted ? this.newEntityOf(attributes["draft"]) : attributes["code"] ? { code: attributes["code"] } : {},
            ...(this.drafted ? { targetFormInputs: { draftedEntity: true } } : {}),
            stepTitle: this.stepTitle,
            stepDetailedIndications: this.stepDetailedIndications,
            onActionPerformed: event => this.performed(opened, event)
        });
        if (this.noForm) {
            console.warn("No form is registered for the entity an agent asks to work on: " + attributes["entityAlias"]);
        }
    }

    /**
     * The new entity the form edits: a copy, so that opening the form again starts from
     * the agent's draft, and with no code, which the platform writes when it is inserted.
     */
    private newEntityOf(draft: object): { code?: string, description?: string } {
        return { ...structuredClone(draft), code: undefined };
    }

    /** The user does not do it: an answer, the agents go on told so. */
    skip(): void {
        if (!this.disabled && !this.done) {
            this.write(this.answer, SKIPPED);
            this.answered?.();
        }
    }

    /**
     * A form always closes after it saved, inserted or deleted, and may say twice that it
     * closes. The user closing it with nothing done, by its window or by its cancel button,
     * skips the operation exactly as the skip button does, once: not when the operation was
     * done, nor when an answer is already written. Anything else than what was asked, as a
     * save where a deletion was, is not its answer, and the form that closes after it was
     * not left by the user: the choice stays open.
     */
    private performed(opened: OpenedForm, event: GeboActionPerformedEvent): void {
        const action = GeboActionPerformedType[event.actionType] as PerformedAction;
        const expected = opened.operation ? DONE_WHEN[opened.operation] : undefined;
        if (action === expected) {
            this.write(opened.answer, action, event.target);
            this.answered?.();
        } else if (action !== SKIPPED) {
            opened.didSomethingElse = true;
        } else if (!opened.didSomethingElse && !opened.answer?.attributes["feedbackAction"]) {
            this.write(opened.answer, SKIPPED);
            this.answered?.();
        }
    }

    private write(answer: GeboAIChatConditionEditorAnswer | undefined, action: PerformedAction, target?: { code?: string, description?: string }): void {
        if (!answer) {
            return;
        }
        // a deletion is reported without its entity: it is the one asked for
        const code = action === SKIPPED ? undefined : target?.code ?? this.condition?.attributes?.["code"];
        answer.attributes = { feedbackAction: action, ...(code ? { code: code } : {}), ...(target?.description ? { description: target.description } : {}) };
        answer.text = [this.outcomeOf(action), target?.description || code].filter(text => !!text).join(" ");
        answer.complete = true;
    }

    private outcomeOf(action: PerformedAction): string {
        const texts = this.suspensionTexts.texts;
        switch (action) {
            case "INSERTED": return texts.EntityInserted;
            case "SAVED": return texts.EntityUpdated;
            case "DELETED": return texts.EntityDeleted;
            case "CLOSING_WINDOW": return texts.EntityOperationSkipped;
        }
    }
}
