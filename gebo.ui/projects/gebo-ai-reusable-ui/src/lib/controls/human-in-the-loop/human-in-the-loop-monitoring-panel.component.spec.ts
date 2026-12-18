/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, Input, NgModule } from "@angular/core";
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { provideRouter } from "@angular/router";
import { ActionRequestsAdminControllerService, ActionRequestsControllerService, HumanInTheLoopRequestsControllerService, HumanInTheLoopRequestView, UserControllerService, WaitingBlockView, WaitingConditionsAdminControllerService, WaitingConditionsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { of } from "rxjs";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { GEBO_AI_HUMAN_IN_THE_LOOP_EXTENSION, GeboAIHumanInTheLoopContext } from "./human-in-the-loop-extensions";
import { GeboAIHumanInTheLoopMonitoringPanelModule } from "./human-in-the-loop-monitoring-panel.module";
import { textOf, untranslated } from "./human-in-the-loop-testing";

@Component({
    selector: "test-details", standalone: false, changeDetection: ChangeDetectionStrategy.Eager,
    template: "<b class='details'>{{context?.block?.blockCode}}</b>"
})
class DetailsComponent {
    @Input() context?: GeboAIHumanInTheLoopContext;
}

@Component({
    selector: "test-page", standalone: false, changeDetection: ChangeDetectionStrategy.Eager,
    template: `<gebo-ai-human-in-the-loop-monitoring-panel [processRequests]="processRequests">
        @if (titled) {
          <ng-template geboAIHumanInTheLoopTemplate="title" let-block="block"><i class="own-title">{{block.networkCode}}!</i></ng-template>
        }
      </gebo-ai-human-in-the-loop-monitoring-panel>`
})
class PageComponent {
    titled = false;
    processRequests = false;
}

@NgModule({ imports: [GeboAIHumanInTheLoopMonitoringPanelModule], declarations: [PageComponent, DetailsComponent] })
class PageModule { }

describe("the human in the loop panel", () => {
    const run: WaitingBlockView = {
        blockCode: "block-1", networkCode: "refunds", owner: "arossi", conversationCode: "conversation-1", mandatory: true,
        conversationAccessible: true, conditions: [{ conditionId: "c-1", statement: "Approve the refund?", humanInTheLoopProcessTreatment: true }]
    };
    const action: WaitingBlockView = {
        blockCode: "OP-AAAAAAAAAA", source: "ACTION_REQUEST", title: "POST /orders of ERP", onlyAnswered: true, owner: "arossi",
        conversationAccessible: true, conditions: [{ conditionId: "OP-AAAAAAAAAA", statement: "Action requested", humanInTheLoopProcessTreatment: true }]
    };
    const question: HumanInTheLoopRequestView = {
        blockCode: "OP-AAAAAAAAAA", state: {
            networkOfAgentsBlockId: "OP-AAAAAAAAAA", conditions: [{
                conditionId: "OP-AAAAAAAAAA", conditionType: "clarification", attributes: {
                    toolCallConfirmation: true, actionRequest: true, toolName: "erp_createOrder",
                    toolCallAttributes: [{ kind: "ENDPOINT", attribute: "Address", value: "https://erp.example.com/orders" },
                        { kind: "PARAMETER", attribute: "customer", value: "C-1" }]
                }
            }]
        }
    };
    let requests: jasmine.SpyObj<HumanInTheLoopRequestsControllerService>;
    let actions: jasmine.SpyObj<ActionRequestsControllerService>;
    let fixture: ComponentFixture<PageComponent>;

    beforeEach(() => {
        requests = jasmine.createSpyObj("requests", ["humanInTheLoopRequest", "answer"]);
        requests.humanInTheLoopRequest.and.returnValue(of(question) as any);
        requests.answer.and.returnValue(of({ outcome: "ANSWERED", reason: "The action is being performed." }) as any);
        actions = jasmine.createSpyObj("actions", ["decidedActionRequests"]);
        actions.decidedActionRequests.and.returnValue(of([]) as any);
        TestBed.configureTestingModule({
            imports: [PageModule],
            providers: [provideRouter([]), ConfirmationService,
                { provide: WaitingConditionsControllerService, useValue: { waitingConditions: () => of([run, action]) } },
                { provide: WaitingConditionsAdminControllerService, useValue: {} },
                { provide: HumanInTheLoopRequestsControllerService, useValue: requests },
                { provide: UserControllerService, useValue: { getCurrentUser: () => of({ username: "arossi" }) } },
                { provide: ActionRequestsControllerService, useValue: actions },
                { provide: ActionRequestsAdminControllerService, useValue: {} },
                { provide: GeboAITranslationService, useValue: untranslated() },
                {
                    provide: GEBO_AI_HUMAN_IN_THE_LOOP_EXTENSION, multi: true,
                    useValue: [{ id: "details", slot: "blockDetails", component: DetailsComponent,
                        accepts: (context: GeboAIHumanInTheLoopContext) => context.block?.source === "ACTION_REQUEST" }]
                }]
        });
        fixture = TestBed.createComponent(PageComponent);
    });

    const shown = async (): Promise<HTMLElement[]> => {
        fixture.detectChanges();
        // the list is read by a timer
        await new Promise(done => setTimeout(done, 25));
        fixture.detectChanges();
        return Array.from((fixture.nativeElement as HTMLElement).querySelectorAll(".gebo-ai-human-in-the-loop-monitoring__block"));
    };
    const buttonsOf = (block: HTMLElement): string[] => Array.from(block.querySelectorAll("p-button")).map(textOf);

    it("offers for a run of agents what it offers for nothing else", async () => {
        const [ofTheRun, ofTheAction] = await shown();
        expect(buttonsOf(ofTheRun)).toEqual(["Answer", "Go on without the answers", "Abandon the run"]);
        expect(buttonsOf(ofTheAction)).withContext("nobody waits for it: it is decided on, and nothing else").toEqual(["Answer"]);
        expect(textOf(ofTheAction)).toContain("action requested, nothing waits for it");
        expect(textOf(ofTheAction)).toContain("POST /orders of ERP");
        expect(textOf(ofTheRun)).not.toContain("action requested");
    });

    it("says when what asked for an action waits for it", async () => {
        action.mandatory = true;
        const [, ofTheAction] = await shown();
        action.mandatory = undefined;
        expect(textOf(ofTheAction)).toContain("action requested, waited for");
        expect(buttonsOf(ofTheAction)).toEqual(["Answer"]);
    });

    it("says of a request of a process that its run waits for it, not that it holds a conversation", async () => {
        expect(textOf((await shown())[0])).toContain("holds the conversation");
        fixture = TestBed.createComponent(PageComponent);
        fixture.componentInstance.processRequests = true;
        const [ofTheRun] = await shown();
        expect(textOf(ofTheRun)).toContain("the run waits for it");
        expect(textOf(ofTheRun)).not.toContain("holds the conversation");
    });

    it("says by name what asks and the group a request is waited from, by code when nobody knows it", async () => {
        const condition = run.conditions![0];
        expect(textOf((await shown())[0])).toContain("refunds");
        run.title = "The refunds desk";
        condition.target = { users: ["arossi"], groups: ["6b16", "gone"], systems: [], groupNames: ["Managers", "gone"] };
        fixture = TestBed.createComponent(PageComponent);
        const [ofTheRun] = await shown();
        run.title = undefined; condition.target = undefined;
        expect(textOf(ofTheRun)).toContain("The refunds desk");
        expect(textOf(ofTheRun)).toContain("waited from arossi, group Managers, group gone");
    });

    it("shows the call as a table and sends the decision", async () => {
        const [, ofTheAction] = await shown();
        ofTheAction.querySelector("p-button button")!.dispatchEvent(new Event("click"));
        fixture.detectChanges();
        const form = ofTheAction.querySelector("gebo-ai-chat-suspension-answer")!;
        expect(Array.from(form.querySelectorAll("tbody tr")).map(textOf)).toEqual(["Address https://erp.example.com/orders", "customer C-1"]);
        expect(textOf(form)).toContain("Allow this action?");
        expect(textOf(form)).toContain("The platform performs it now, with these values");
        expect(textOf(form)).not.toContain("need your answer before going on");

        const before = actions.decidedActionRequests.calls.count();
        const panel = fixture.debugElement.children[0].componentInstance;
        panel.sendAnswer({ reaction: { networkOfAgentsBlockId: "OP-AAAAAAAAAA", reactions: [] } });
        fixture.detectChanges();
        expect(requests.answer).toHaveBeenCalledWith(jasmine.anything(), "OP-AAAAAAAAAA", jasmine.any(String));
        expect(actions.decidedActionRequests.calls.count()).withContext("the decided ones are read again").toBe(before + 1);
        expect(textOf(fixture.nativeElement)).toContain("The action is being performed.");
    });

    it("draws the components registered for a slot, where they are for", async () => {
        const [ofTheRun, ofTheAction] = await shown();
        expect(ofTheRun.querySelector(".details")).toBeNull();
        expect(textOf(ofTheAction.querySelector(".details"))).toBe("OP-AAAAAAAAAA");
    });

    it("draws the template of the page in place of its own", async () => {
        fixture.componentInstance.titled = true;
        const [ofTheRun] = await shown();
        expect(textOf(ofTheRun.querySelector(".own-title"))).toBe("refunds!");
        expect(ofTheRun.querySelector(".gebo-ai-human-in-the-loop-monitoring__network")).toBeNull();
    });
});
