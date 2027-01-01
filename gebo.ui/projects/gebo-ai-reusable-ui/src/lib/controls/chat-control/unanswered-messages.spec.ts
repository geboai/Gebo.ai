/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */


import { GeboAIReusableChatComponent } from "./gebo-ai-reusable-chat.component";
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

    it("tells under the text streamed so far why the answer was interrupted", () => {
        expect(unansweredMessages({ queryResponse: "Now I create", backendMessages: [note, failure] } as GeboChatResponse, true)).toEqual([failure]);
        expect(unansweredMessages({ queryResponse: "Now I create", backendMessages: [] } as GeboChatResponse, true)).toEqual([]);
        expect(unansweredMessages({ queryResponse: "Which one?", backendMessages: [failure], networkOfAgentsSuspendedState: {} } as GeboChatResponse, true)).toEqual([]);
    });
});

describe("the answer a response closes", () => {
    const failure = { severity: "error", summary: "The model refused the request" } as GUserMessage;
    // the handling of a received response, over the little of the component it uses
    const receive = (interaction: any, response: Partial<GeboChatResponse>, lastMessage: boolean) => {
        const component = Object.create(GeboAIReusableChatComponent.prototype);
        component.chatsList = { changed: () => { } };
        component.outputAdditionalContents = { emit: () => { } };
        component.formGroup = { patchValue: () => { } };
        component.notifyChatResponse = () => { };
        component.userChatContextCode = "chat";
        component.handleGeboChatResponse(interaction, { userChatContextCode: "chat", ...response }, { userChatContextCode: "chat" }, false, false, lastMessage);
        return interaction;
    };
    const shown = (interaction: any) => unansweredMessages(interaction.response, interaction.interrupted);

    it("keeps the text streamed so far and tells why it stopped", () => {
        const interaction = receive({ response: { queryResponse: "Now I create" } }, { backendMessages: [failure] }, true);
        expect(interaction.response.queryResponse).toBe("Now I create");
        expect(interaction.interrupted).toBeTrue();
        expect(shown(interaction)).toEqual([failure]);
    });

    it("is not interrupted by a response without text before the closing one", () => {
        const interaction = receive({ response: { queryResponse: "Now I create" } }, { backendMessages: [failure] }, false);
        expect(interaction.response.queryResponse).toBe("Now I create");
        expect(shown(interaction)).toEqual([]);
        receive(interaction, { queryResponse: "Now I create it: done", backendMessages: [failure] }, true);
        expect(shown(interaction)).toEqual([]);
    });
});
