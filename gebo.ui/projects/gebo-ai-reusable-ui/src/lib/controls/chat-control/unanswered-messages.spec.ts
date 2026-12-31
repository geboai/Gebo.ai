/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */


import { GeboChatResponse, GUserMessage } from "@gebo.ai/gebo-ai-rest-api";
import { unansweredMessages } from "./unanswered-messages";

describe("unansweredMessages", () => {
    const failure = { severity: "error", summary: "Agent failed", detail: "What the provider said" } as GUserMessage;
    const note = { severity: "info", summary: "Note", detail: "" } as GUserMessage;

    it("tells the errors saved with a question that has no answer", () => {
        expect(unansweredMessages({ backendMessages: [note, failure] } as GeboChatResponse)).toEqual([failure]);
        expect(unansweredMessages({ queryResponse: " ", backendMessages: [failure] } as GeboChatResponse)).toEqual([failure]);
    });

    it("tells none for an answer, a run waiting for the user, or nothing saved", () => {
        expect(unansweredMessages({ queryResponse: "Here", backendMessages: [failure] } as GeboChatResponse)).toEqual([]);
        expect(unansweredMessages({ backendMessages: [failure], networkOfAgentsSuspendedState: {} } as GeboChatResponse)).toEqual([]);
        expect(unansweredMessages({ backendMessages: [] } as GeboChatResponse)).toEqual([]);
        expect(unansweredMessages(undefined)).toEqual([]);
    });
});
