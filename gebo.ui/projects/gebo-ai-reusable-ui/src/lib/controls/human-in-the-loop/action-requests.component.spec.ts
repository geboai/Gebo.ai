/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ComponentFixture, fakeAsync, TestBed, tick } from "@angular/core/testing";
import { provideRouter } from "@angular/router";
import { ActionRequestsAdminControllerService, ActionRequestsControllerService, ActionRequestView } from "@Gebo.ai/gebo-ai-rest-api";
import { of } from "rxjs";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { GeboAIActionRequestsComponent } from "./action-requests.component";
import { GeboAIActionRequestsModule } from "./action-requests.module";
import { textOf, untranslated } from "./human-in-the-loop-testing";

describe("the action requests of the agents", () => {
    const waiting: ActionRequestView = {
        operationId: "OP-AAAAAAAAAA", status: "WAITING", action: "POST /orders of ERP", decidable: true,
        attributes: [{ kind: "OPERATION", attribute: "Operation", value: "POST /orders" },
            { kind: "PARAMETER", attribute: "customer", description: "Its code", value: "C-1" }]
    };
    const performed: ActionRequestView = {
        operationId: "OP-BBBBBBBBBB", status: "PERFORMED", action: "POST /movements of Stock", decidedBy: "cneri",
        message: "Fine", result: "{\"movement\":\"M-77\"}", owner: "arossi", askedBy: "The job Nightly orders", attributes: []
    };
    let users: jasmine.SpyObj<ActionRequestsControllerService>;
    let admins: jasmine.SpyObj<ActionRequestsAdminControllerService>;
    let fixture: ComponentFixture<GeboAIActionRequestsComponent>;

    beforeEach(() => {
        users = jasmine.createSpyObj("users", ["conversationActionRequests", "decidedActionRequests"]);
        admins = jasmine.createSpyObj("admins", ["allDecidedActionRequests"]);
        users.conversationActionRequests.and.returnValue(of([waiting, performed]) as any);
        users.decidedActionRequests.and.returnValue(of([performed]) as any);
        admins.allDecidedActionRequests.and.returnValue(of([performed]) as any);
        TestBed.configureTestingModule({
            imports: [GeboAIActionRequestsModule],
            providers: [provideRouter([]), { provide: ActionRequestsControllerService, useValue: users },
                { provide: ActionRequestsAdminControllerService, useValue: admins },
                { provide: GeboAITranslationService, useValue: untranslated() }]
        });
        fixture = TestBed.createComponent(GeboAIActionRequestsComponent);
    });

    const element = (): HTMLElement => fixture.nativeElement;
    const show = (inputs: { [input: string]: unknown }): void => {
        Object.entries(inputs).forEach(([input, value]) => fixture.componentRef.setInput(input, value));
        fixture.detectChanges();
    };

    it("are counted in a line of the conversation, and open when asked", () => {
        show({ conversationCode: "conversation-1", folded: true });
        expect(users.conversationActionRequests).toHaveBeenCalledWith("conversation-1");
        expect(textOf(element())).toBe("Actions requested in this conversation: 2waiting for a decision: 1");
        element().querySelector("button")!.click();
        fixture.detectChanges();
        expect(element().querySelectorAll("li").length).toBe(2);
    });

    it("show what is called and with what, and where the waiting one is decided", () => {
        show({ conversationCode: "conversation-1" });
        element().querySelector<HTMLElement>("[data-operation='OP-AAAAAAAAAA'] button")!.click();
        fixture.detectChanges();
        const rows = Array.from(element().querySelectorAll("tbody tr")).map(textOf);
        expect(rows).toEqual(["Operation POST /orders", "customer Its codeC-1"]);
        expect(element().querySelector("a")!.getAttribute("href")).toBe("/ui/human-in-the-loop");
    });

    it("show who decided, what they wrote and what came of it", () => {
        show({ administrator: true });
        expect(admins.allDecidedActionRequests).toHaveBeenCalled();
        expect(users.decidedActionRequests).not.toHaveBeenCalled();
        element().querySelector("button")!.click();
        fixture.detectChanges();
        const text = textOf(element());
        for (const said of ["performed", "OP-BBBBBBBBBB", "cneri", "Fine", "M-77", "arossi", "The job Nightly orders"]) {
            expect(text).toContain(said);
        }
        expect(element().querySelector("a")).withContext("nothing left to decide").toBeNull();
    });

    it("say nothing in a conversation that has none", () => {
        users.conversationActionRequests.and.returnValue(of([]) as any);
        show({ conversationCode: "conversation-1" });
        expect(textOf(element())).toBe("");
    });

    it("are read again at once while one is being performed, then at a longer pace", fakeAsync(() => {
        users.conversationActionRequests.and.returnValue(of([{ ...performed, status: "PERFORMING" }]) as any);
        show({ conversationCode: "conversation-1" });
        tick(1000);
        expect(users.conversationActionRequests).toHaveBeenCalledTimes(2);
        tick(1000);
        expect(users.conversationActionRequests).withContext("two seconds the second time").toHaveBeenCalledTimes(2);
        users.conversationActionRequests.and.returnValue(of([performed]) as any);
        tick(1000);
        expect(users.conversationActionRequests).toHaveBeenCalledTimes(3);
        fixture.detectChanges();
        expect(textOf(element())).toContain("performed");
        tick(60000);
        expect(users.conversationActionRequests).toHaveBeenCalledTimes(3);
        fixture.destroy();
    }));

    it("are read again while one can still change, and not when all ended", fakeAsync(() => {
        show({ conversationCode: "conversation-1" });
        expect(users.conversationActionRequests).toHaveBeenCalledTimes(1);
        users.conversationActionRequests.and.returnValue(of([performed]) as any);
        tick(20000);
        expect(users.conversationActionRequests).toHaveBeenCalledTimes(2);
        tick(60000);
        expect(users.conversationActionRequests).toHaveBeenCalledTimes(2);
        show({ revision: 1 });
        expect(users.conversationActionRequests).withContext("an answer ended").toHaveBeenCalledTimes(3);
        fixture.destroy();
    }));
});
