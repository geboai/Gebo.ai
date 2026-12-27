/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, EventEmitter, Input, Output, ChangeDetectionStrategy, Type, inject } from "@angular/core";
import { AgentSuspendedWaitingConditionDto, AgentSuspendedWaitingConditionReactionDto, NetworkOfAgentsSuspendedState, NetworkOfAgentsSuspendedStateReaction } from "@gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { GeboAIChatConditionEditor, GeboAIChatConditionEditorAnswer, GeboAIChatConditionEditorsRegistry } from "./chat-condition-editor";
import { ENTITY_OPERATION_CONDITION_TYPE, GeboAIEntityOperationEditorComponent } from "./entity-operation-editor.component";
import { GeboAISuspensionTextsService, isToolCallConfirmation, SuspensionTexts, TOOL_CALL_ALLOW, TOOL_CALL_DENY, ToolCallAttributeRow, toolCallAttributesOf, toolCallOptionLabel } from "./chat-suspension-texts";

/** What the user answered, as the request that respawns the network carries it, and as the chat shows it. */
export interface SuspensionAnswer {
    reaction: NetworkOfAgentsSuspendedStateReaction;
    text: string;
}

/** An option of a question: what the user chooses, and what choosing it means. */
interface QuestionOption {
    label: string;
    description?: string;
}

/** The user's answer to one condition, while they write it. */
interface ConditionAnswer {
    chosenOption?: string;
    chosenOptions?: string[];
    customExplanation?: string;
    value?: string;
    /** No answer: the agents go on without it, mandatory or not, told that the user chose so. */
    goOnWithout?: boolean;
    /** What the editor registered for the type of the condition wrote, when the type has one. */
    edited?: GeboAIChatConditionEditorAnswer;
}

/** The attribute of an answer asking to go on without the condition (read by the chat only). */
const GO_ON_WITHOUT = "goOnWithout";
/**
 * The editors of the platform's own types of condition. They are no providers of
 * GEBO_AI_CHAT_CONDITION_EDITOR: in the injector of a lazy module they would hide the ones
 * an application registers in its root.
 */
const PLATFORM_EDITORS: { [conditionType: string]: Type<GeboAIChatConditionEditor> } = {
    [ENTITY_OPERATION_CONDITION_TYPE]: GeboAIEntityOperationEditorComponent
};
/** The line shown in the chat for a condition the user goes on without. */
/**
 * The editors that are the whole answer of their conditions: when nothing else is asked,
 * the form shows them alone and sends what they write as they write it.
 */
const EDITORS_ANSWERING_ALONE: ReadonlySet<Type<GeboAIChatConditionEditor>> = new Set<Type<GeboAIChatConditionEditor>>([GeboAIEntityOperationEditorComponent]);
const GONE_ON_WITHOUT_TEXT = "(no answer: go on without it)";

/**
 * The questions a suspended network of agents asks the user, under the answer that
 * asked them: one block per condition, a single or multiple choice among the options
 * the agents chose with an explanation of the user's own when allowed, a value for any other
 * kind of condition. A tool call put to a person is asked in the user's language: Allow or
 * Deny, with a message for the agent going with either. Answering respawns the network
 * with the reaction; a block whose conditions may all be left unanswered can be skipped,
 * the conversation going on. A condition of a type with an editor of its own
 * ({@link GEBO_AI_CHAT_CONDITION_EDITOR}) is answered with that editor.
 * Where the conditions are answered one at a time (the state says so) those another
 * source already solved are shown as answered, and an answer may leave others open:
 * the agents resume once every mandatory one has an answer, from whichever source.
 */
@Component({
    selector: "gebo-ai-chat-suspension-answer",
    templateUrl: "chat-suspension-answer.component.html",
    styleUrls: ["chat-suspension-answer.component.scss"],
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIChatControlModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIChatSuspensionAnswerComponent"), multi: false }]
})
export class GeboAIChatSuspensionAnswerComponent {
    private suspensionTexts = inject(GeboAISuspensionTextsService);
    private conditionEditors = inject(GeboAIChatConditionEditorsRegistry);
    /** The inputs of the editors, kept so that an editor is given the same objects at every check. */
    private editorInputs: { [conditionId: string]: { [input: string]: any } } = {};
    readonly toolCallAllow = TOOL_CALL_ALLOW;
    readonly toolCallDeny = TOOL_CALL_DENY;
    private _state?: NetworkOfAgentsSuspendedState;
    @Input() disabled: boolean = false;
    /**
     * Whether the actions of the conversation are offered: skipping the block, going on
     * without a condition, abandoning the run. Off where the form answers away from the
     * conversation, in the agents processes area, which has actions of its own.
     */
    @Input() conversationActions: boolean = true;
    /**
     * Whether what is asked is a request of a process (a choice left to a person, an
     * action of a step to allow), answered among the notifications: the form speaks of
     * the process, not of agents, which a step of a process may not have.
     */
    @Input() ofAProcess: boolean = false;
    @Output() answer: EventEmitter<SuspensionAnswer> = new EventEmitter<SuspensionAnswer>();
    @Output() skip: EventEmitter<void> = new EventEmitter<void>();
    /** The user abandons the run of the block whose id is given. */
    @Output() abandon: EventEmitter<string> = new EventEmitter<string>();
    public answers: { [conditionId: string]: ConditionAnswer } = {};

    @Input()
    set state(state: NetworkOfAgentsSuspendedState | undefined) {
        if (this._state?.networkOfAgentsBlockId !== state?.networkOfAgentsBlockId) {
            this.answers = {};
            this.editorInputs = {};
        }
        this._state = state;
    }
    get state(): NetworkOfAgentsSuspendedState | undefined {
        return this._state;
    }

    get conditions(): AgentSuspendedWaitingConditionDto[] {
        return this._state?.conditions ?? [];
    }

    /** Whether a condition of the block is mandatory: the conversation waits for the block. */
    get mandatory(): boolean {
        return this.conditions.some(c => this.isMandatory(c));
    }

    /** Whether the conditions are answered one at a time, next to other sources. */
    get oneByOne(): boolean {
        return this._state?.answersOneByOne === true;
    }

    /** Whether an answer of some source already solves the condition: it is not asked again. */
    isSolved(condition: AgentSuspendedWaitingConditionDto): boolean {
        return this.oneByOne && condition.attributes?.["solved"] === true;
    }

    /** The source of the answer that solves the condition. */
    solvedByOf(condition: AgentSuspendedWaitingConditionDto): string | undefined {
        return condition.attributes?.["solvedBy"];
    }

    /** The conditions still asked. */
    get openConditions(): AgentSuspendedWaitingConditionDto[] {
        return this.conditions.filter(c => !this.isSolved(c));
    }

    /**
     * A condition answered as a question with options: a clarification, or a
     * human in the loop request, whose translator carries the same attributes.
     */
    isClarification(condition: AgentSuspendedWaitingConditionDto): boolean {
        return condition.conditionType === "clarification" || !!condition.clarificationAttributes;
    }

    /** The editor of the type of a condition, a registered one first; undefined for the types the form draws by itself. */
    editorOf(condition: AgentSuspendedWaitingConditionDto): Type<GeboAIChatConditionEditor> | undefined {
        return this.conditionEditors.editorOf(condition.conditionType)
            ?? (condition.conditionType ? PLATFORM_EDITORS[condition.conditionType] : undefined);
    }

    /** What the editor of a condition is given: the condition, the answer it fills, whether it can write. */
    editorInputsOf(condition: AgentSuspendedWaitingConditionDto): { [input: string]: any } {
        const id = condition.conditionId ?? "";
        const answer = this.answerOf(condition);
        if (!answer.edited) {
            answer.edited = { attributes: {}, complete: false };
        }
        const inputs = this.editorInputs[id];
        const alone = this.answersAlone(condition);
        const answersAlone = alone ? this.answeredByTheEditorsAlone : undefined;
        if (!inputs || inputs["condition"] !== condition || inputs["answer"] !== answer.edited
            || inputs["disabled"] !== this.disabled || inputs["answersAlone"] !== answersAlone) {
            this.editorInputs[id] = {
                condition: condition, answer: answer.edited, disabled: this.disabled,
                // only the editors that take them: an input a component has not is an error
                ...(alone ? { answersAlone: answersAlone, answered: () => this.sendWhatTheEditorsAnswered() } : {})
            };
        }
        return this.editorInputs[id];
    }

    private answersAlone(condition: AgentSuspendedWaitingConditionDto): boolean {
        const editor = this.editorOf(condition);
        return !!editor && EDITORS_ANSWERING_ALONE.has(editor);
    }

    /**
     * Whether every open condition is answered by its editor alone (an operation on an
     * entity: open its form, or skip it): the choices of the form and its buttons would
     * only repeat the editor's, so they are not shown, and the answer is sent as the
     * editor writes it.
     */
    get answeredByTheEditorsAlone(): boolean {
        const open = this.openConditions;
        return open.length > 0 && open.every(c => this.answersAlone(c));
    }

    /**
     * Whether the editors wrote every answer and it was not sent, as when nothing could
     * be sent then: the button that sends it is shown.
     */
    get editorsAnswerUnsent(): boolean {
        return this.answeredByTheEditorsAlone && this.openConditions.every(c => this.isAnswered(c));
    }

    private sendWhatTheEditorsAnswered(): void {
        if (this.editorsAnswerUnsent) {
            this.send();
        }
    }

    isMandatory(condition: AgentSuspendedWaitingConditionDto): boolean {
        return condition.attributes?.["mandatory"] !== false;
    }

    statementOf(condition: AgentSuspendedWaitingConditionDto): string {
        return condition.attributes?.["question"] ?? condition.attributes?.["statement"] ?? "";
    }

    /**
     * Who or what the condition is waited from, when only they may answer it (or an
     * administrator); undefined for the usual answerers.
     */
    waitedFromOf(condition: AgentSuspendedWaitingConditionDto): string | undefined {
        const target = condition.target;
        if (!target) {
            return undefined;
        }
        const named: string[] = [...(target.users ?? []), ...(target.groups ?? []).map((g, i) => "group " + (target.groupNames?.[i] || g)),
            ...(target.systems ?? []).map(s => "system " + s)];
        return named.length > 0 ? named.join(", ") : undefined;
    }

    /** Why it is asked; nothing when the table of the call says it already. */
    explanationOf(condition: AgentSuspendedWaitingConditionDto): string | undefined {
        const explanation: string | undefined = condition.attributes?.["explanation"];
        return toolCallAttributesOf(condition).some(row => row.value?.trim() === explanation?.trim()) ? undefined : explanation;
    }

    /** The options as labels and descriptions; an answer saved before descriptions existed has plain texts. */
    optionsOf(condition: AgentSuspendedWaitingConditionDto): QuestionOption[] {
        const options = condition.attributes?.["options"];
        if (!Array.isArray(options)) {
            return [];
        }
        return options.map(option => typeof option === "string" ? { label: option } : option);
    }

    isMultipleChoice(condition: AgentSuspendedWaitingConditionDto): boolean {
        return condition.attributes?.["multipleChoice"] === true;
    }

    customAllowed(condition: AgentSuspendedWaitingConditionDto): boolean {
        return condition.attributes?.["customAnswerAllowed"] === true;
    }

    answerOf(condition: AgentSuspendedWaitingConditionDto): ConditionAnswer {
        const id = condition.conditionId ?? "";
        if (!this.answers[id]) {
            this.answers[id] = {};
        }
        return this.answers[id];
    }

    /**
     * A tool call put to a person: Allow or Deny, and a message for the agent going with
     * either; choosing keeps the message.
     */
    isToolConfirmation(condition: AgentSuspendedWaitingConditionDto): boolean {
        return isToolCallConfirmation(condition);
    }

    /** What is called and with what, a row each: empty for a request kept before the rows existed. */
    toolCallRowsOf(condition: AgentSuspendedWaitingConditionDto): ToolCallAttributeRow[] {
        return toolCallAttributesOf(condition);
    }

    /** An action performed once it is decided on, rather than a call the agents wait for. */
    isActionRequest(condition: AgentSuspendedWaitingConditionDto): boolean {
        return condition.attributes?.["actionRequest"] === true;
    }

    /** Whether no agents wait for the answers of this form: they decide on requested actions. */
    get onlyActionRequests(): boolean {
        return this.conditions.length > 0 && this.conditions.every(c => this.isActionRequest(c));
    }

    /** Whether what asked for one of these actions goes on only with its outcome. */
    get awaited(): boolean {
        return this.conditions.some(c => c.attributes?.["awaited"] === true);
    }

    /** What choosing an option of a tool call does. */
    toolCallOptionDescription(condition: AgentSuspendedWaitingConditionDto, option: string): string {
        const allows = option === TOOL_CALL_ALLOW;
        if (this.isActionRequest(condition)) {
            return allows ? this.texts.ActionRequestAllowDescription : this.texts.ActionRequestDenyDescription;
        }
        return allows ? this.texts.ToolConfirmAllowDescription : this.texts.ToolConfirmDenyDescription;
    }

    toolNameOf(condition: AgentSuspendedWaitingConditionDto): string {
        return condition.attributes?.["toolName"] ?? "";
    }

    /** The arguments of the call as the model wrote them, laid out when they are JSON. */
    toolArgumentsOf(condition: AgentSuspendedWaitingConditionDto): string {
        const raw: string | undefined = condition.attributes?.["toolArguments"];
        if (!raw) {
            return "{}";
        }
        try {
            return JSON.stringify(JSON.parse(raw), null, 2);
        } catch (notJson) {
            return raw;
        }
    }

    chooseToolCallOption(condition: AgentSuspendedWaitingConditionDto, option: string): void {
        this.answerOf(condition).chosenOption = option;
    }

    /** The texts around the questions in the language the UI shows. */
    get texts(): SuspensionTexts {
        return this.suspensionTexts.texts;
    }

    /** An option chosen clears an explanation, and the other way round: one answer per condition. */
    chooseOption(condition: AgentSuspendedWaitingConditionDto, option: string): void {
        const answer = this.answerOf(condition);
        answer.chosenOption = option;
        answer.customExplanation = undefined;
    }

    isChosen(condition: AgentSuspendedWaitingConditionDto, option: string): boolean {
        return this.answerOf(condition).chosenOptions?.includes(option) === true;
    }

    /** On a multiple choice the options chosen stay in the order they are shown, beside any explanation. */
    toggleOption(condition: AgentSuspendedWaitingConditionDto, option: string, chosen: boolean): void {
        const answer = this.answerOf(condition);
        answer.chosenOptions = this.optionsOf(condition).map(o => o.label)
            .filter(label => label === option ? chosen : this.isChosen(condition, label));
    }

    onExplanationChange(condition: AgentSuspendedWaitingConditionDto): void {
        if (this.isMultipleChoice(condition)) {
            return;
        }
        const answer = this.answerOf(condition);
        if (answer.customExplanation && answer.customExplanation.trim() !== "") {
            answer.chosenOption = undefined;
        }
    }

    /** Whether the user chose to go on without this condition's answer. */
    goesOnWithout(condition: AgentSuspendedWaitingConditionDto): boolean {
        return this.answerOf(condition).goOnWithout === true;
    }

    /** Going on without a condition drops whatever was answered to it, and the other way round. */
    toggleGoOnWithout(condition: AgentSuspendedWaitingConditionDto, goOnWithout: boolean): void {
        const answer = this.answerOf(condition);
        answer.goOnWithout = goOnWithout;
        if (goOnWithout) {
            answer.chosenOption = undefined;
            answer.chosenOptions = undefined;
            answer.customExplanation = undefined;
            answer.value = undefined;
        }
    }

    isAnswered(condition: AgentSuspendedWaitingConditionDto): boolean {
        const answer = this.answerOf(condition);
        if (answer.goOnWithout === true) {
            return true;
        }
        if (this.editorOf(condition)) {
            // the editor of the type says when its answer can be sent
            return answer.edited?.complete === true;
        }
        if (this.isToolConfirmation(condition)) {
            // only Allow or Deny decide a tool call: a message alone is no answer
            return answer.chosenOption === TOOL_CALL_ALLOW || answer.chosenOption === TOOL_CALL_DENY;
        }
        if (this.isClarification(condition)) {
            return !!answer.chosenOption || !!answer.chosenOptions?.length
                || (this.customAllowed(condition) && !!answer.customExplanation?.trim());
        }
        return !!answer.value?.trim();
    }

    /**
     * At least one answer given, and every mandatory condition answered; one at a time,
     * any answer to a condition still asked.
     */
    canSend(): boolean {
        if (this.disabled || this.conditions.length === 0) {
            return false;
        }
        const answered = this.openConditions.filter(c => this.isAnswered(c));
        return answered.length > 0 && (this.oneByOne || this.completes());
    }

    /** Whether the answers leave no mandatory condition still asked unanswered. */
    private completes(): boolean {
        return this.openConditions.every(c => !this.isMandatory(c) || this.isAnswered(c));
    }

    send(): void {
        if (!this.canSend() || !this._state) {
            return;
        }
        const reactions: AgentSuspendedWaitingConditionReactionDto[] = [];
        const lines: string[] = [];
        // answers that leave a mandatory condition open leave the optional ones open too
        const completes = this.completes();
        for (const condition of this.openConditions) {
            const answer = this.answerOf(condition);
            const reaction: AgentSuspendedWaitingConditionReactionDto = {
                conditionType: condition.conditionType,
                conditionId: condition.conditionId,
                attributes: {}
            };
            if (!this.isAnswered(condition)) {
                if (completes && !this.isMandatory(condition)) {
                    // a condition that is not mandatory, left unanswered: declined
                    reaction.attributes!["declined"] = true;
                    reactions.push(reaction);
                }
                continue;
            }
            if (answer.goOnWithout === true) {
                reaction.attributes![GO_ON_WITHOUT] = true;
                lines.push(GONE_ON_WITHOUT_TEXT);
            } else if (this.editorOf(condition)) {
                // as the editor of the type wrote it, in the attributes its type reads
                Object.assign(reaction.attributes!, answer.edited?.attributes ?? {});
                lines.push(...(answer.edited?.text ? [answer.edited.text] : []));
            } else if (this.isToolConfirmation(condition)) {
                // the option as the backend offers it, the message beside it
                const message = answer.customExplanation?.trim();
                reaction.attributes!["chosenOption"] = answer.chosenOption;
                if (message) {
                    reaction.attributes!["customExplanation"] = message;
                }
                lines.push(toolCallOptionLabel(answer.chosenOption ?? "", this.texts), ...(message ? [message] : []));
            } else if (this.isMultipleChoice(condition)) {
                const chosen = answer.chosenOptions ?? [];
                const explanation = answer.customExplanation?.trim();
                reaction.attributes!["chosenOptions"] = chosen;
                if (explanation) {
                    reaction.attributes!["customExplanation"] = explanation;
                }
                lines.push(...chosen, ...(explanation ? [explanation] : []));
            } else if (this.isClarification(condition)) {
                if (answer.chosenOption) {
                    reaction.attributes!["chosenOption"] = answer.chosenOption;
                    lines.push(answer.chosenOption);
                } else {
                    reaction.attributes!["customExplanation"] = answer.customExplanation?.trim();
                    lines.push(answer.customExplanation?.trim() ?? "");
                }
            } else {
                reaction.attributes!["value"] = answer.value?.trim();
                lines.push(answer.value?.trim() ?? "");
            }
            reactions.push(reaction);
        }
        this.answer.emit({
            reaction: { networkOfAgentsBlockId: this._state.networkOfAgentsBlockId, reactions: reactions },
            text: lines.join("\n")
        });
    }

    doSkip(): void {
        if (!this.mandatory) {
            this.skip.emit();
        }
    }

    /** Whether some condition is still asked: the user may go on without every one, or abandon the run. */
    get hasOpenConditions(): boolean {
        return this.openConditions.length > 0;
    }

    /**
     * The user goes on without every answer still missing, mandatory or not: the agents
     * resume, told that the user chose so; what was already written is kept as answered.
     */
    goOnWithoutAll(): void {
        if (this.disabled || !this._state || !this.hasOpenConditions) {
            return;
        }
        for (const condition of this.openConditions) {
            if (!this.isAnswered(condition)) {
                this.toggleGoOnWithout(condition, true);
            }
        }
        this.send();
    }

    /** The user abandons the run: it is dropped where it stands, never to be resumed. */
    doAbandon(): void {
        if (!this.disabled && this._state?.networkOfAgentsBlockId) {
            this.abandon.emit(this._state.networkOfAgentsBlockId);
        }
    }
}
