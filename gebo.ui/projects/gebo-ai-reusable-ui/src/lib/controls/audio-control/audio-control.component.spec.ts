/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { NgZone } from "@angular/core";
import { TestBed } from "@angular/core/testing";
import { GeboAIAudioControlComponent } from "./audio-control.component";

describe("a recording that ends", () => {
    const record = (mode?: "live") => {
        const control: any = TestBed.runInInjectionContext(() => new GeboAIAudioControlComponent());
        const given: string[] = [];
        control.onAudioTrack.subscribe(() => given.push("walkie-talkie " + NgZone.isInAngularZone()));
        control.onLiveAudioTrack.subscribe(() => given.push("live " + NgZone.isInAngularZone()));
        const recorder: any = { stop: () => { }, state: "recording" };
        control.startRecording(mode);
        control.mediaRecorder = recorder;
        control.stopRecording();
        TestBed.inject(NgZone).runOutsideAngular(() => recorder.onstop());
        return given;
    };

    beforeEach(() => spyOn(navigator.mediaDevices, "getUserMedia").and.returnValue(new Promise(() => { })));

    it("is given to the mode it was spoken in, inside the zone that refreshes the page", () => {
        expect(record()).toEqual(["walkie-talkie true"]);
        expect(record("live")).toEqual(["live true"]);
    });
});
