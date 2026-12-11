/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ComponentFixture, TestBed } from "@angular/core/testing";
import { AgentSuspendedWaitingConditionDto } from "@Gebo.ai/gebo-ai-rest-api";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { textOf, untranslated } from "../human-in-the-loop/human-in-the-loop-testing";
import { GeboAIChatSuspensionAnswerComponent, SuspensionAnswer } from "./chat-suspension-answer.component";
import { GeboAIChatSuspensionAnswerModule } from "./chat-suspension-answer.module";

describe("the answer to a call of the agents put to a person", () => {
    const call = (attributes: { [name: string]: unknown } = {}): AgentSuspendedWaitingConditionDto => ({
        conditionId: "c-1", conditionType: "clarification", attributes: {
            toolCallConfirmation: true, toolName: "erp_createOrder", toolArguments: "{\"customer\":\"C-1\"}",
            toolCallAttributes: [{ kind: "ENDPOINT", attribute: "Address", value: "https://erp.example.com/orders" },
                { kind: "PARAMETER", attribute: "customer", description: "Its code", value: "C-1" }], ...attributes
        }
    });
    let fixture: ComponentFixture<GeboAIChatSuspensionAnswerComponent>;

    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [GeboAIChatSuspensionAnswerModule],
            providers: [{ provide: GeboAITranslationService, useValue: untranslated() }]
        });
        fixture = TestBed.createComponent(GeboAIChatSuspensionAnswerComponent);
    });

    const ask = (condition: AgentSuspendedWaitingConditionDto): HTMLElement => {
        fixture.componentRef.setInput("state", { networkOfAgentsBlockId: "block-1", conditions: [condition] });
        fixture.detectChanges();
        return fixture.nativeElement;
    };

    it("shows where the call goes and every parameter, a row each", () => {
        const form = ask(call());
        expect(Array.from(form.querySelectorAll("tbody tr")).map(textOf)).toEqual(["Address https://erp.example.com/orders", "customer Its codeC-1"]);
        expect(form.querySelector("pre")).withContext("not the arguments as the model wrote them").toBeNull();
        expect(textOf(form)).toContain("The agents need your answer before going on");
    });

    it("shows the arguments of a call kept before the rows existed", () => {
        const form = ask(call({ toolCallAttributes: undefined }));
        expect(form.querySelector("tbody")).toBeNull();
        expect(textOf(form.querySelector("pre"))).toBe('{ "customer": "C-1" }');
    });

    it("says that nobody waits for an action request", () => {
        const form = ask(call({ actionRequest: true }));
        expect(textOf(form)).not.toContain("need your answer before going on");
        expect(textOf(form)).toContain("Nothing waits for this action");
    });

    it("says that what asked for an action waits for it", () => {
        const form = ask(call({ actionRequest: true, awaited: true }));
        expect(textOf(form)).toContain("What asked for this action waits for it");
    });

    it("is sent once allowed or denied, with the message when there is one", () => {
        const condition = call();
        ask(condition);
        const answers: SuspensionAnswer[] = [];
        fixture.componentInstance.answer.subscribe(x => answers.push(x));
        fixture.componentInstance.answerOf(condition).customExplanation = " The customer is another ";
        expect(fixture.componentInstance.canSend()).withContext("a message alone decides nothing").toBeFalse();
        fixture.componentInstance.chooseToolCallOption(condition, fixture.componentInstance.toolCallDeny);
        fixture.componentInstance.send();
        expect(answers.length).toBe(1);
        expect(answers[0].reaction.reactions![0].attributes).toEqual({ chosenOption: "Deny", customExplanation: "The customer is another" });
    });
});
