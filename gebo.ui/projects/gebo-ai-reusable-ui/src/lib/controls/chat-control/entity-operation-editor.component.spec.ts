/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, EventEmitter, inject, Input } from "@angular/core";
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { provideNoopAnimations } from "@angular/platform-browser/animations";
import { AgentSuspendedWaitingConditionDto } from "@gebo.ai/gebo-ai-rest-api";
import { Subject } from "rxjs";
import { GeboUIArchitectureModule } from "../../architecture/gebo-ui-architecture.module";
import { GeboUIModalOpenerComponent } from "../../architecture/gebo-ui-modal-opener.component";
import { GeboUIOutputForwardingService } from "../../architecture/gebo-ui-output-forwarding.service";
import { GeboAIRootNotificationService } from "../../notifications/root-notification.service";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { textOf, untranslated } from "../human-in-the-loop/human-in-the-loop-testing";
import { GeboAIChatSuspensionAnswerComponent, SuspensionAnswer } from "./chat-suspension-answer.component";
import { GeboAIChatSuspensionAnswerModule } from "./chat-suspension-answer.module";
import { ENTITY_OPERATION_CONDITION_TYPE } from "./entity-operation-editor.component";

/** The form of an entity, telling what it did as every entity form does: the event, then that it closes. */
@Component({ selector: "test-customer-form", template: "<div class='customer-form'>{{mode}} {{entity?.code}}{{entity?.description}}</div>", standalone: true })
class CustomerFormComponent {
    static opened?: CustomerFormComponent;
    @Input() entity?: { code?: string, description?: string, city?: { name?: string } };
    @Input() draftedEntity: boolean = false;
    @Input() mode?: string;
    createdNew = new EventEmitter<any>();
    updated = new EventEmitter<any>();
    deleted = new EventEmitter<boolean>();
    cancelAction = new EventEmitter<boolean>();
    formInvalid = new Subject<boolean>();
    constructor() {
        inject(GeboUIOutputForwardingService).registerGuest(this);
        CustomerFormComponent.opened = this;
    }
}

describe("an agent asking the user to work on an entity", () => {
    let chat: ComponentFixture<GeboAIChatSuspensionAnswerComponent>;
    let opener: ComponentFixture<GeboUIModalOpenerComponent>;
    let sent: SuspensionAnswer[];

    beforeEach(() => {
        CustomerFormComponent.opened = undefined;
        TestBed.configureTestingModule({
            imports: [GeboAIChatSuspensionAnswerModule, GeboUIArchitectureModule, CustomerFormComponent],
            providers: [provideNoopAnimations(), { provide: GeboAITranslationService, useValue: untranslated() },
                { provide: GeboAIRootNotificationService, useValue: { layersComputing: () => undefined } }]
        });
        opener = TestBed.createComponent(GeboUIModalOpenerComponent);
        opener.componentRef.setInput("componentType", CustomerFormComponent);
        opener.componentRef.setInput("targetType", "Customer");
        opener.detectChanges();
        chat = TestBed.createComponent(GeboAIChatSuspensionAnswerComponent);
        sent = [];
        chat.componentInstance.answer.subscribe(answer => sent.push(answer));
    });

    afterEach(() => opener.destroy());

    const asked = (operation: string, attributes: { [name: string]: unknown } = {}): void => {
        const condition: AgentSuspendedWaitingConditionDto = {
            conditionId: "c-1", conditionType: ENTITY_OPERATION_CONDITION_TYPE, attributes: {
                statement: "The customer", mandatory: true, entityAlias: "Customer", entityDescription: "client of the shop", operation: operation,
                uiAction: operation === "INSERT" ? "NEW" : "OPEN", stepTitle: "Register Rossi",
                stepDetailedIndications: "Use the <b>VAT</b> number", ...(operation === "INSERT" ? {} : { code: "c1" }), ...attributes
            }
        };
        chat.componentRef.setInput("state", { networkOfAgentsBlockId: "block-1", conditions: [condition] });
        chat.detectChanges();
    };
    const click = (id: string): void => {
        (chat.nativeElement as HTMLElement).querySelector<HTMLButtonElement>("#" + id + " button")!.click();
        chat.detectChanges();
        opener.detectChanges();
    };
    const button = (id: string): Element | null => (chat.nativeElement as HTMLElement).querySelector("#" + id);
    const form = (): CustomerFormComponent => CustomerFormComponent.opened!;
    /** The dialog as the user sees it, null when it is closed. */
    const layout = (): Element | null => (opener.nativeElement as HTMLElement).querySelector(".gebo-modal-layout");
    const refresh = (): void => { opener.detectChanges(); chat.detectChanges(); };

    it("opens a new form with the agent's indications above it, and sends the entry inserted", () => {
        asked("INSERT");
        expect(chat.componentInstance.canSend()).toBeFalse();

        click("openEntityFormBtn");

        expect(textOf(layout()!.querySelector(".gebo-modal-indications__title"))).toBe("Register Rossi");
        expect(textOf(layout()!.querySelector(".gebo-modal-indications__details"))).withContext("as text, never as HTML").toBe("Use the <b>VAT</b> number");
        expect(textOf(layout()!.querySelector(".customer-form"))).toBe("NEW");
        expect(form().entity).withContext("nothing drafted").toEqual({});
        expect(form().draftedEntity).toBeFalse();
        expect(button("DraftedEntity")).toBeNull();
        expect(layout()!.firstElementChild!.querySelector(".gebo-modal-indications")).withContext("above the form").not.toBeNull();

        form().createdNew.emit({ code: "c9", description: "Rossi", other: "not sent" });
        form().cancelAction.emit(true);
        refresh();

        expect(layout()).withContext("the form closed").toBeNull();
        expect(button("openEntityFormBtn")).withContext("it would be inserted twice").toBeNull();
        expect(sent.length).withContext("sent as the form saves, by no button").toBe(1);
        expect(sent[0].reaction.reactions![0]).toEqual({ conditionType: ENTITY_OPERATION_CONDITION_TYPE, conditionId: "c-1",
            attributes: { feedbackAction: "INSERTED", code: "c9", description: "Rossi" } });
        expect(sent[0].text).toBe("Inserted: Rossi");
    });

    it("opens the new form filled with the draft of the agent, never with a code", () => {
        asked("INSERT", { draft: { code: "made-up", description: "Rossi", city: { name: "Rome" } } });
        expect(textOf(button("DraftedEntity"))).toContain("check it before saving");

        click("openEntityFormBtn");
        expect(textOf(layout()!.querySelector(".customer-form"))).toBe("NEW Rossi");
        expect(form().entity?.code).withContext("the platform writes it").toBeUndefined();
        expect(form().draftedEntity).toBeTrue();

        form().entity!.city!.name = "Milan";
        form().cancelAction.emit(true);
        refresh();
        expect(sent.length).withContext("the form left with nothing inserted: skipped").toBe(1);
        // still asked, as when the skip could not be sent: the form opens again
        click("openEntityFormBtn");
        expect(form().entity?.city?.name).withContext("the draft again, not what was left in the form").toBe("Rome");

        form().createdNew.emit({ code: "c9", description: "Rossi" });
        form().cancelAction.emit(true);
        refresh();
        expect(sent.length).toBe(2);
        expect(sent[1].reaction.reactions![0].attributes).toEqual({ feedbackAction: "INSERTED", code: "c9", description: "Rossi" });
    });

    it("opens the entry to update", () => {
        asked("UPDATE");
        click("openEntityFormBtn");
        expect(textOf(layout()!.querySelector(".customer-form"))).toBe("EDIT c1");

        form().updated.emit({ code: "c1" });
        form().cancelAction.emit(true);
        refresh();

        expect(sent[0].reaction.reactions![0].attributes).toEqual({ feedbackAction: "SAVED", code: "c1" });
    });

    it("sends the entry asked for when it is deleted", () => {
        asked("DELETE");
        click("openEntityFormBtn");
        form().deleted.emit(true);
        form().cancelAction.emit(true);
        refresh();

        expect(sent[0].reaction.reactions![0].attributes).toEqual({ feedbackAction: "DELETED", code: "c1" });
    });

    it("shows only the form to open and the skip, nothing else to choose or to send", () => {
        asked("INSERT", { mandatory: false });

        expect(button("openEntityFormBtn")).not.toBeNull();
        expect(button("skipEntityOperationBtn")).not.toBeNull();
        for (const redundant of ["GoOnWithoutCondition", "skipSuspensionBtn", "abandonSuspensionBtn", "goOnWithoutSuspensionBtn", "answerSuspensionBtn"]) {
            expect(button(redundant)).withContext(redundant).toBeNull();
        }

        click("skipEntityOperationBtn");
        expect(sent.length).withContext("skipping is the answer, sent as it is given").toBe(1);
        expect(sent[0].reaction.reactions![0].attributes).toEqual({ feedbackAction: "CLOSING_WINDOW" });
        expect(sent[0].text).toBe("Not done: skipped");
    });

    it("skips the operation when the form is cancelled with nothing done, as the skip button does", () => {
        asked("UPDATE");
        click("openEntityFormBtn");
        form().cancelAction.emit(true);
        refresh();

        expect(layout()).withContext("the form closed").toBeNull();
        expect(sent.length).withContext("sent as the form is left, once, by no button").toBe(1);
        expect(sent[0].reaction.reactions![0]).toEqual({ conditionType: ENTITY_OPERATION_CONDITION_TYPE, conditionId: "c-1",
            attributes: { feedbackAction: "CLOSING_WINDOW" } });
        expect(sent[0].text).toBe("Not done: skipped");
    });

    it("skips the operation when the window of the form is closed with nothing done", () => {
        asked("INSERT", { draft: { description: "Rossi" } });
        click("openEntityFormBtn");
        (opener.nativeElement as HTMLElement).querySelector<HTMLButtonElement>("button[aria-label='Close']")!.click();
        refresh();

        expect(layout()).withContext("the form closed").toBeNull();
        expect(sent.length).withContext("once, however many times the window says that it closes").toBe(1);
        expect(sent[0].reaction.reactions![0].attributes).toEqual({ feedbackAction: "CLOSING_WINDOW" });
        expect(sent[0].text).toBe("Not done: skipped");
    });

    it("keeps the choices and the buttons of the form when something else is asked with it", () => {
        const operation: AgentSuspendedWaitingConditionDto = {
            conditionId: "c-1", conditionType: ENTITY_OPERATION_CONDITION_TYPE, attributes: {
                statement: "The customer", mandatory: false, entityAlias: "Customer", entityDescription: "client of the shop",
                operation: "UPDATE", uiAction: "OPEN", code: "c1"
            }
        };
        const question: AgentSuspendedWaitingConditionDto = {
            conditionId: "c-2", conditionType: "clarification", attributes: { question: "Which shop?", mandatory: false, options: ["Rome", "Milan"] }
        };
        chat.componentRef.setInput("state", { networkOfAgentsBlockId: "block-1", conditions: [operation, question] });
        chat.detectChanges();
        for (const kept of ["skipSuspensionBtn", "abandonSuspensionBtn", "goOnWithoutSuspensionBtn", "answerSuspensionBtn"]) {
            expect(button(kept)).withContext(kept).not.toBeNull();
        }

        // closing the form is skipping the operation, sent with the rest by the button
        click("openEntityFormBtn");
        form().cancelAction.emit(true);
        refresh();
        expect(sent.length).toBe(0);
        expect(chat.componentInstance.answerOf(operation).edited?.attributes).toEqual({ feedbackAction: "CLOSING_WINDOW" });

        click("openEntityFormBtn");
        form().updated.emit({ code: "c1", description: "Rossi" });
        form().cancelAction.emit(true);
        refresh();
        expect(sent.length).withContext("the question is still to answer").toBe(0);
        click("answerSuspensionBtn");

        expect(sent[0].reaction.reactions![0].attributes).toEqual({ feedbackAction: "SAVED", code: "c1", description: "Rossi" });
    });

    it("does not take a save for the deletion asked for", () => {
        asked("DELETE");
        click("openEntityFormBtn");
        form().updated.emit({ code: "c1" });
        form().cancelAction.emit(true);
        refresh();
        expect(sent.length).withContext("a save is not the deletion asked for, and the form closed by itself: nothing is sent").toBe(0);

        click("skipEntityOperationBtn");
        expect(sent[0].reaction.reactions![0].attributes).toEqual({ feedbackAction: "CLOSING_WINDOW" });
    });

    it("says when there is no form for the entity, which can be skipped", () => {
        asked("INSERT", { entityAlias: "Unknown" });
        click("openEntityFormBtn");
        expect(textOf(chat.nativeElement)).toContain("There is no form for this entity here");
        expect(textOf(chat.nativeElement)).toContain("client of the shop");
        expect(textOf(chat.nativeElement)).not.toContain("Unknown");
        expect(chat.componentInstance.canSend()).toBeFalse();

        click("skipEntityOperationBtn");

        expect(sent[0].reaction.reactions![0].attributes).toEqual({ feedbackAction: "CLOSING_WINDOW" });
        expect(sent[0].text).toBe("Not done: skipped");
    });

    it("writes nothing above a form nobody gave indications for", () => {
        asked("INSERT", { stepTitle: undefined, stepDetailedIndications: undefined });
        click("openEntityFormBtn");
        expect(layout()!.querySelector(".customer-form")).not.toBeNull();
        expect(layout()!.querySelector(".gebo-modal-indications")).toBeNull();
    });
});
