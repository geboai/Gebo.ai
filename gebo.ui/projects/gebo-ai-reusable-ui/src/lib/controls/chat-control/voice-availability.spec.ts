/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { GeboAIChatInputShellComponent } from "./chat-input-shell.component";

describe("the voice buttons of a chat", () => {
    const missing = (capabilities: any) => {
        const shell: any = Object.create(GeboAIChatInputShellComponent.prototype, { capabilities: { value: capabilities } });
        return [shell.recordUnavailable, shell.liveUnavailable, shell.liveWrittenOnly];
    };

    it("are both usable when a model listens and one speaks, whatever model listens", () => {
        expect(missing({ supportsTranscript: true, listeningModel: "a chat model", supportsSpeech: true, speakingModel: "a voice" }))
            .toEqual([undefined, undefined, undefined]);
    });

    it("are both usable also without a voice, telling one that failed its test from none", () => {
        expect(missing({ supportsTranscript: true, supportsSpeech: false, speakingModel: "a voice" })).toEqual([undefined, undefined, "speech-model-failed"]);
        expect(missing({ supportsTranscript: true, supportsSpeech: false })).toEqual([undefined, undefined, "no-speech-model"]);
    });

    it("need a model that listens first", () => {
        expect(missing({ supportsTranscript: false, supportsSpeech: true, speakingModel: "a voice" }))
            .toEqual(["no-transcript-model", "no-transcript-model", undefined]);
    });
});
