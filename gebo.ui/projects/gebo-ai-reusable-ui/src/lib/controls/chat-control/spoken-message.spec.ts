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
import { wavOf } from "../audio-control/recording-wav";
import { GeboAIReusableChatComponent } from "./gebo-ai-reusable-chat.component";

describe("a spoken message", () => {
    let component: any;
    let transcription: Subject<{ text?: string }>;
    let sent: { query: string, voice?: string }[];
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
        component.speechPlayer = { allow: () => { }, play: () => { }, stop: () => { } };
        component.chatInputShell = { onSendClick: () => waiting++ };
        component.sendMessage = (voice?: string) => sent.push({ query: component.formGroup.value.query, voice });
    });
    const record = async (mode: string = "walkie-talkie") => {
        component.onSpeechEvent({ data: new Blob(["audio"]), url: "noUrl", mode });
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
        expect(sent).toEqual([{ query: "Add a group", voice: "walkie-talkie" }]);
    });

    it("leaves the chat free when the transcription fails", async () => {
        await record();
        transcription.error(new Error("refused"));
        expect(component.loading).toBeFalse();
        expect(sent).toEqual([]);
        expect(messages.filter(id => id === "SPEECH_NOT_WRITTEN").length).toBe(1);
    });

    it("goes after what is written in the input", async () => {
        component.formGroup.controls.query.setValue("The group is Sales.");
        await record();
        transcribed(" Add Anna to it ");
        expect(sent).toEqual([{ query: "The group is Sales. Add Anna to it", voice: "walkie-talkie" }]);
    });

    it("is not sent when no words are recognized, and the draft stays", async () => {
        component.formGroup.controls.query.setValue("My draft");
        await record();
        transcribed(" ");
        expect(sent).toEqual([]);
        expect(component.formGroup.value.query).toBe("My draft");
        expect(messages).toContain("NO_SPEECH_RECOGNIZED");
        expect(messages).not.toContain("SPEECH_NOT_WRITTEN");
    });

    it("waits for the answer streaming now, then is sent as a spoken one", async () => {
        component.chatStreaming = true;
        await record();
        transcribed("Add a group");
        expect(sent).toEqual([]);
        expect(waiting).toBe(1);
        component.chatStreaming = false;
        component.onSumbit();
        expect(sent).toEqual([{ query: "Add a group", voice: "walkie-talkie" }]);
        component.onSumbit();
        expect(sent[1].voice).toBeUndefined();
    });

    it("keeps the mode it was spoken in, also when it waits, and tells what is being done", async () => {
        component.chatStreaming = true;
        await record("live");
        expect(component.voicePhase).toBe("transcribing");
        transcribed("Add a group");
        expect(component.voicePhase).toBe("waiting");
        component.chatStreaming = false;
        component.onSumbit();
        expect(sent).toEqual([{ query: "Add a group", voice: "live" }]);
        component.chatStreaming = true;
        expect(component.voicePhase).toBe("answering");
        component.liveVoice = { speaking: true, active: true };
        expect(component.voicePhase).toBe("speaking");
    });

    it("leaves no mode in use when the transcription fails", async () => {
        component.chatStreaming = true;
        await record("live");
        // as a refused request ends, after the interceptor
        transcription.complete();
        expect(component.voicePhase).toBeUndefined();
        expect(messages).toContain("SPEECH_NOT_WRITTEN");
    });

    describe("phrase by phrase", () => {
        let answers: Subject<{ text?: string }>[];
        const say = async (words: boolean, last: boolean) => {
            component.onSpeechEvent({ data: words ? new Blob(["audio"]) : undefined, url: "noUrl", mode: "live", last });
            await new Promise(done => setTimeout(done, 20));
        };
        const hear = (index: number, text?: string) => {
            if (text !== undefined) answers[index].next({ text });
            answers[index].complete();
        };
        beforeEach(() => {
            answers = [];
            component.httpClient = { post: () => { answers.push(new Subject()); return answers[answers.length - 1]; } };
            component.onVoiceStarted("live");
            component.formGroup.controls.query.setValue("Please");
        });
        const written = () => component.formGroup.value.query;

        it("shows its words in their order while it is spoken, then is sent once", async () => {
            await say(true, false);
            await say(true, false);
            expect(component.voiceListening).toBeTrue();
            hear(1, "to the group Sales");
            expect(written()).toBe("Please");
            hear(0, "add Anna");
            expect(written()).toBe("Please add Anna to the group Sales");
            expect(sent).toEqual([]);
            await say(false, true);
            expect(sent).toEqual([{ query: "Please add Anna to the group Sales", voice: "live" }]);
            expect(component.loading).toBeFalse();
        });

        it("waits at its end for what is still being written down", async () => {
            await say(true, false);
            await say(true, true);
            hear(1, "to Sales");
            expect(component.voicePhase).toBe("transcribing");
            expect(sent).toEqual([]);
            hear(0, "add Anna");
            expect(sent.map(x => x.query)).toEqual(["Please add Anna to Sales"]);
        });

        it("is not sent when the person ends the conversation: its words leave the input, what was written stays", async () => {
            await say(true, false);
            await say(true, false);
            hear(0, "add Anna");
            component.dropVoiceConversation();
            expect(written()).toBe("Please");
            hear(1, "to Sales");
            expect(written()).toBe("Please");
            expect(sent).toEqual([]);
            expect(component.voiceListening).toBeFalse();
        });

        it("is not sent with a phrase missing: the words heard stay in the input", async () => {
            await say(true, false);
            await say(true, false);
            hear(0, "add Anna");
            hear(1);
            expect(messages).toEqual(["SPEECH_NOT_WRITTEN"]);
            expect(written()).toBe("Please add Anna");
            expect(component.voiceListening).toBeFalse();
        });
    });

    it("of a live conversation is followed by the next one, once its answer is ended and read", async () => {
        component.onVoiceStarted("live");
        expect(component.voiceListening).toBeTrue();
        await record("live");
        expect(component.voiceListening).toBeFalse();
        transcribed("Add a group");
        component.chatStreaming = true;
        component.liveVoice = { active: true, stop: () => { } };
        expect(component.voiceListening).toBeFalse();
        component.chatStreaming = false;
        expect(component.voiceListening).toBeFalse();
        component.liveVoice.active = false;
        expect(component.voiceListening).toBeTrue();
        component.pendingSuspension = { conditions: [] };
        expect(component.voiceListening).toBeFalse();
    });

    it("of a live conversation ends it when nothing can be written down, or at the second one without words", async () => {
        component.onVoiceStarted("live");
        await record("live");
        transcribed("");
        expect(component.voiceListening).toBeTrue();
        transcription = new Subject();
        await record("live");
        transcribed("");
        expect(component.voiceListening).toBeFalse();
        component.onVoiceStarted("live");
        transcription = new Subject();
        await record("live");
        transcription.complete();
        expect(component.voiceListening).toBeFalse();
    });

    it("of a live conversation has its answer written, where no voice reads it or the voice failed", () => {
        component.interactions = [];
        component.reactiveChatService = { streamChat: () => { } };
        const voice = new Subject<Blob>();
        component.textToSpeechService = { speechText: () => voice };
        component.onVoiceStarted("live");
        const readAloud = () => {
            component.callReactiveChat({}, false, false, true);
            return component.liveVoice !== undefined;
        };
        expect(readAloud()).toBeFalse();
        component.capabilities.supportsSpeech = true;
        expect(readAloud()).toBeTrue();
        component.liveVoice.update("The answer of the model.", true);
        voice.complete();
        expect(messages).toEqual(["ANSWER_NOT_READ"]);
        expect(readAloud()).toBeFalse();
    });

    it("goes to the transcription as the browser made it, or as WAV when its model needs that", async () => {
        const posted: ArrayBuffer[] = [];
        component.httpClient = { post: (url: string, body: ArrayBuffer) => { posted.push(body); return transcription; } };
        // a tenth of a second the browser can decode
        const recorded = wavOf(new Float32Array(4800), 48000);
        component.onSpeechEvent({ data: new Blob([recorded]), url: "noUrl", mode: "live" });
        await new Promise(done => setTimeout(done, 50));
        component.capabilities.recordingMimeType = "audio/wav";
        component.onSpeechEvent({ data: new Blob([recorded]), url: "noUrl", mode: "live" });
        await new Promise(done => setTimeout(done, 300));
        expect(posted[0].byteLength).toBe(recorded.byteLength);
        expect(new DataView(posted[1]).getUint32(24, true)).toBe(16000);
    });

    it("leaves the chat free when the recording cannot be converted", async () => {
        component.capabilities.recordingMimeType = "audio/wav";
        spyOn(console, "error");
        await record("live");
        await new Promise(done => setTimeout(done, 200));
        expect(component.waitingForTranscript).toBeFalse();
        expect(component.voiceMode).toBeUndefined();
        expect(messages).toContain("SPEECH_NOT_WRITTEN");
    });

    it("is told when its answer cannot be read aloud, and only then", () => {
        component.capabilities.supportsSpeech = true;
        for (const end of ["complete", "error"] as const) {
            const voice = new Subject<Blob>();
            component.textToSpeechService = { speechText: () => voice };
            messages.length = 0;
            component.speechPlay("The answer");
            expect(component.waitingForAudiocontent).toBeTrue();
            voice[end](undefined);
            expect(component.waitingForAudiocontent).toBeFalse();
            expect(messages).toEqual(["LOADING_VOCAL_ANSWER", "ANSWER_NOT_READ"]);
        }
        const voice = new Subject<Blob>();
        component.textToSpeechService = { speechText: () => voice };
        component.speechPlay("The answer");
        voice.next(new Blob(["audio"]));
        voice.complete();
        expect(messages.filter(id => id === "ANSWER_NOT_READ").length).toBe(1);
        expect(component.waitingForAudiocontent).toBeFalse();
    });
});
