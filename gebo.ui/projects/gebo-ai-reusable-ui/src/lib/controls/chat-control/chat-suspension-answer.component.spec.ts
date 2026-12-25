/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ComponentFixture, TestBed } from "@angular/core/testing";
import { AgentSuspendedWaitingConditionDto } from "@gebo.ai/gebo-ai-rest-api";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { textOf, untranslated } from "../human-in-the-loop/human-in-the-loop-testing";
import { GeboAIChatSuspensionAnswerComponent, SuspensionAnswer } from "./chat-suspension-answer.component";
import { GeboAIChatSuspensionAnswerModule } from "./chat-suspension-answer.module";
import { DEFAULT_SUSPENSION_TEXTS, localizedSuspendedAnswer, renderSuspendedState } from "./chat-suspension-texts";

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

    it("speaks of the process, not of agents, for a request of a process", () => {
        fixture.componentRef.setInput("ofAProcess", true);
        const form = ask(call());
        expect(textOf(form)).toContain("The process needs your answer before going on");
        expect(textOf(form)).not.toContain("The agents need your answer");
    });

    it("shows the arguments of a call kept before the rows existed", () => {
        const form = ask(call({ toolCallAttributes: undefined }));
        expect(form.querySelector("tbody")).toBeNull();
        expect(textOf(form.querySelector("pre"))).toBe('{ "customer": "C-1" }');
    });

    it("does not say twice what the operation does", () => {
        const rows = [{ kind: "DESCRIPTION", attribute: "What it does", value: "Creates an order" }];
        expect(textOf(ask(call({ toolCallAttributes: rows, explanation: "Creates an order" }))).match(/Creates an order/g)!.length).toBe(1);
        expect(textOf(ask(call({ toolCallAttributes: rows, explanation: "The stock is low" })))).toContain("The stock is low");
    });

    it("is a table in the conversation, written as the backend writes it, and in the user's language", () => {
        // the text of NetworkOfAgentsSuspensionTransportTest.theTableOfAToolCallShowsWhatTheModelGaveAsItIs
        const state = { networkOfAgentsBlockId: "block-1",
            conditions: [call({
                statement: "Allow?", toolCallAttributes: [{ kind: "SERVICE", attribute: "Web service", value: "Mail | posts" },
                    { kind: "PARAMETER", attribute: "text", value: "![a](https://example.com/x)\nor `this` | that" },
                    { kind: "PARAMETER", attribute: "copy", value: "" }]
            })]
        };
        const english = "Allow?\n\n| Attribute | Value |\n| --- | --- |\n| Web service | Mail \\| posts |\n"
            + "| `text` | `` ![a](https://example.com/x) or `this` \\| that `` |\n| `copy` |  |\n";
        expect(renderSuspendedState(state)).toBe(english);
        const texts = { ...DEFAULT_SUSPENSION_TEXTS, ToolConfirmCallQuestion: "Consentire?", ToolCallAttributeColumn: "Attributo", ToolCallKindService: "Servizio web" };
        const italian = localizedSuspendedAnswer("I looked. " + english, state, texts)!;
        expect(italian.startsWith("I looked. Consentire?\n\n| Attributo | Value |\n| --- | --- |\n| Servizio web | Mail")).toBeTrue();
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
