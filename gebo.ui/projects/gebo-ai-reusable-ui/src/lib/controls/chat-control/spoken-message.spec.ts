/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */


import { FormControl, FormGroup } from "@angular/forms";
import { Subject } from "rxjs";
import { GeboAIReusableChatComponent } from "./gebo-ai-reusable-chat.component";

describe("a spoken message", () => {
    let component: any;
    let transcription: Subject<{ text?: string }>;
    let sent: { query: string, spoken: boolean }[];
    let waiting: number;
    let messages: string[];

    // the handling of a recording, over the little of the component it uses
    beforeEach(() => {
        transcription = new Subject();
        sent = [];
        waiting = 0;
        messages = [];
        component = Object.create(GeboAIReusableChatComponent.prototype);
        component.basePath = "";
        component.capabilities = { supportsTranscript: true };
        component.formGroup = new FormGroup({ query: new FormControl() });
        component.messageService = { addMessage: (module: string, entity: string, message: { id: string }) => messages.push(message.id) };
        component.httpClient = { post: () => transcription };
        component.chatInputShell = { onSendClick: () => waiting++ };
        component.sendMessage = (spoken?: boolean) => sent.push({ query: component.formGroup.value.query, spoken: spoken === true });
    });
    const record = async () => {
        component.onSpeechEvent({ data: new Blob(["audio"]), url: "noUrl" });
        await new Promise(done => setTimeout(done, 20));
    };
    const transcribed = (text?: string) => {
        transcription.next({ text });
        transcription.complete();
    };

    it("holds the chat until the transcription arrives, then is sent", async () => {
        await record();
        expect(component.loading).toBeTrue();
        transcribed("Add a group");
        expect(component.loading).toBeFalse();
        expect(sent).toEqual([{ query: "Add a group", spoken: true }]);
    });

    it("leaves the chat free when the transcription fails", async () => {
        await record();
        transcription.error(new Error("refused"));
        expect(component.loading).toBeFalse();
        expect(sent).toEqual([]);
    });

    it("goes after what is written in the input", async () => {
        component.formGroup.controls.query.setValue("The group is Sales.");
        await record();
        transcribed(" Add Anna to it ");
        expect(sent).toEqual([{ query: "The group is Sales. Add Anna to it", spoken: true }]);
    });

    it("is not sent when no words are recognized, and the draft stays", async () => {
        component.formGroup.controls.query.setValue("My draft");
        await record();
        transcribed(" ");
        expect(sent).toEqual([]);
        expect(component.formGroup.value.query).toBe("My draft");
        expect(messages).toContain("NO_SPEECH_RECOGNIZED");
    });

    it("waits for the answer streaming now, then is sent as a spoken one", async () => {
        component.chatStreaming = true;
        await record();
        transcribed("Add a group");
        expect(sent).toEqual([]);
        expect(waiting).toBe(1);
        component.chatStreaming = false;
        component.onSumbit();
        expect(sent).toEqual([{ query: "Add a group", spoken: true }]);
        component.onSumbit();
        expect(sent[1].spoken).toBeFalse();
    });
});
