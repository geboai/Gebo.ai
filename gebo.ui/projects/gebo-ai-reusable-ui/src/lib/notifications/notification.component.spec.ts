/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { SimpleChange } from "@angular/core";
import { GeboAINotificationComponent } from "./notification.component";

describe("the messages a page gives to the display", () => {
    function display() {
        const shown: any[][] = [];
        const service: any = { addMessages: (moduleId: string, entityId: string, messages: any[]) => shown.push(messages) };
        const host: any = { getEntityName: () => "Page" };
        const component = new GeboAINotificationComponent(service, "Module", host);
        const give = (messages: any[]) => {
            component.messages = messages;
            component.ngOnChanges({ messages: new SimpleChange(null, messages, false) });
        };
        return { shown, give };
    }

    it("shows a message that follows another, both without an id", () => {
        const { shown, give } = display();
        give([{ severity: "success", summary: "Version 1 is published and runs", detail: "It is the version new instances start on." }]);
        give([{ severity: "success", summary: "The process was exported", detail: "claim.zip" }]);
        expect(shown.map(messages => messages.map(m => m.summary))).toEqual([["Version 1 is published and runs"], ["The process was exported"]]);
    });

    it("does not show again what it shows, by its id or by its texts", () => {
        const { shown, give } = display();
        give([{ id: "a", summary: "Saved", detail: "one" }]);
        give([{ id: "a", summary: "Saved again", detail: "two" }]);
        give([{ summary: "Saved again", detail: "two" }]);
        expect(shown.map(messages => messages.length)).toEqual([1, 0, 0]);
    });
});
