/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ElementRef, NgZone } from "@angular/core";
import { TestBed } from "@angular/core/testing";
import { GeboAIAudioControlComponent } from "./audio-control.component";

describe("a recording that ends", () => {
    const record = async (mode?: "live") => {
        TestBed.resetTestingModule();
        TestBed.configureTestingModule({ providers: [{ provide: ElementRef, useValue: new ElementRef(document.createElement("div")) }] });
        const control: any = TestBed.runInInjectionContext(() => new GeboAIAudioControlComponent());
        const given: string[] = [];
        control.onAudioTrack.subscribe(() => given.push("walkie-talkie " + NgZone.isInAngularZone()));
        control.onLiveAudioTrack.subscribe(() => given.push("live " + NgZone.isInAngularZone()));
        const recorder: any = { stop: () => { }, state: "recording" };
        control.startRecording(mode);
        control.mediaRecorder = recorder;
        control.stopRecording();
        TestBed.inject(NgZone).runOutsideAngular(() => recorder.onstop());
        await new Promise(done => setTimeout(done));
        control.ngOnDestroy();
        return given;
    };

    beforeEach(() => spyOn(navigator.mediaDevices, "getUserMedia").and.returnValue(new Promise(() => { })));

    it("is given to the mode it was spoken in, inside the zone that refreshes the page", async () => {
        expect(await record()).toEqual(["walkie-talkie true"]);
        expect(await record("live")).toEqual(["live true"]);
    });
});

describe("a live conversation", () => {
    let control: any;
    let ended: number;
    let microphone: (stream: any) => void;
    let released: number;
    const later = () => new Promise(done => setTimeout(done, 20));
    const ready = async (listening: boolean) => {
        control.listening = listening;
        control.ngOnChanges({ listening: {} });
        await later();
    };

    beforeEach(() => {
        spyOn(navigator.mediaDevices, "getUserMedia").and.callFake(() => new Promise(given => microphone = given));
        const shown = document.createElement("div");
        shown.textContent = "shown";
        document.body.append(shown);
        TestBed.configureTestingModule({ providers: [{ provide: ElementRef, useValue: new ElementRef(shown) }] });
        control = TestBed.runInInjectionContext(() => new GeboAIAudioControlComponent());
        ended = released = 0;
        control.conversationEnded.subscribe(() => { ended++; control.conversation = false; });
        control.conversation = true;
    });
    afterEach(() => {
        control.ngOnDestroy();
        control.element.nativeElement.remove();
    });

    it("listens again when the chat is ready, and stops for a question that is written", async () => {
        await ready(true);
        expect(control.recording).toBeTrue();
        expect(control.recordingMode).toBe("live");
        await ready(false);
        expect(control.recording).toBeFalse();
        expect(ended).toBe(0);
        microphone({ getTracks: () => [{ stop: () => released++ }] });
        await later();
        expect(released).toBe(1);
        expect(control.mediaRecorder).toBeUndefined();
    });

    it("does not listen to an answer being played, nor once ended", async () => {
        control.playMode = true;
        await ready(true);
        expect(control.recording).toBeFalse();
        control.playMode = false;
        control.endConversation();
        await ready(true);
        expect(control.recording).toBeFalse();
        expect(ended).toBe(1);
    });

    it("gives the phrases as they end, then what is left, in their order and only once", async () => {
        const given: string[] = [];
        control.onLivePhrase.subscribe((data: Blob) => given.push("phrase " + (data instanceof Blob)));
        control.onLiveAudioTrack.subscribe((data?: Blob) => given.push("end " + (data instanceof Blob)));
        const speak = async (unsent: boolean) => {
            const silence = new AudioContext().createMediaStreamDestination().stream;
            await ready(true);
            microphone(silence);
            await later();
            control.pause = { unsent };
            control.givePhrase(silence);
        };
        await speak(false);
        control.stopRecording();
        await new Promise(done => setTimeout(done, 200));
        expect(given.splice(0)).toEqual(["phrase true", "end false"]);
        // the chat stayed ready: nothing was there to be sent
        expect(control.recording).toBeTrue();
        await ready(false);
        await speak(true);
        control.stopRecording();
        await new Promise(done => setTimeout(done, 200));
        expect(given.splice(0)).toEqual(["phrase true", "end true"]);
        await ready(false);
        await speak(true);
        control.endConversation();
        await new Promise(done => setTimeout(done, 200));
        expect(given).toEqual([]);
    });

    it("ends when its chat is no longer shown", async () => {
        control.element.nativeElement.style.display = "none";
        await ready(true);
        expect(control.recording).toBeFalse();
        expect(ended).toBe(1);
    });

    it("ends when another chat starts to listen", async () => {
        await ready(true);
        const other: any = TestBed.runInInjectionContext(() => new GeboAIAudioControlComponent());
        other.startRecording();
        expect(control.recording).toBeFalse();
        expect(ended).toBe(1);
        other.ngOnDestroy();
    });
});
