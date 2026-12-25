/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { Component, Injector } from "@angular/core";
import { TestBed } from "@angular/core/testing";
import { GNotification } from "@gebo.ai/gebo-ai-rest-api";
import { GEBO_AI_NOTIFICATION_TYPE, geboAIInternalLink, GeboAINotificationTypesService, GeboAINotificationView } from "./notification-types";

@Component({ selector: "test-run-notification", template: "run", standalone: true })
class RunNotificationComponent implements GeboAINotificationView {
    notification?: GNotification;
}

describe("the types of notification", () => {
    const run: GNotification = { id: "anna|BPMN:run-1", notificationTypeId: "bpmn-notify", link: "/ui/bpmn-instance?id=run-1", summary: "Late" };

    function registered(...types: any[]): GeboAINotificationTypesService {
        TestBed.configureTestingModule({
            providers: types.map(type => ({ provide: GEBO_AI_NOTIFICATION_TYPE, useValue: type, multi: true }))
        });
        return TestBed.inject(GeboAINotificationTypesService);
    }

    it("finds a type by its code or one of its aliases, the last registration winning", () => {
        const types = registered(
            { notificationTypeId: "bpmn-notify", notificationTypeAliases: ["bpmn-reminder"] },
            { notificationTypeId: "reseller-notify", notificationTypeAliases: ["bpmn-notify"], component: RunNotificationComponent });
        expect(types.typeOf("bpmn-reminder")?.notificationTypeId).toBe("bpmn-notify");
        expect(types.typeOf("bpmn-notify")?.notificationTypeId).toBe("reseller-notify");
        expect(types.typeOf("bpmn-notify")?.component).toBe(RunNotificationComponent);
        expect(types.typeOf("nobody-knows")).toBeUndefined();
        expect(types.typeOf(undefined)).toBeUndefined();
    });

    it("opens what the type says, else the notification's own link, and never another site", () => {
        const types = registered({ notificationTypeId: "opens-elsewhere", open: (n: GNotification, injector: Injector) => "/ui/elsewhere/" + n.id });
        expect(types.routeOf({ ...run, notificationTypeId: "opens-elsewhere" })).toBe("/ui/elsewhere/anna|BPMN:run-1");
        expect(types.routeOf(run)).toBe("/ui/bpmn-instance?id=run-1");
        expect(types.routeOf({ ...run, link: "https://example.com/x" })).toBeUndefined();
        expect(types.routeOf({ ...run, link: "//example.com/x" })).toBeUndefined();
        expect(types.routeOf({ ...run, link: undefined })).toBeUndefined();
        expect(types.routeOf(undefined)).toBeUndefined();
    });

    it("with no registration, every notification opens its own link", () => {
        const types = registered();
        expect(types.typeOf("bpmn-notify")).toBeUndefined();
        expect(types.routeOf(run)).toBe("/ui/bpmn-instance?id=run-1");
        expect(geboAIInternalLink(" /ui/notifications ")).toBe("/ui/notifications");
    });
});
