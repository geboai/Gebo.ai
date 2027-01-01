/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { recordingToWav, wavOf } from "./recording-wav";

describe("a recording converted to WAV", () => {
    it("has the header of one channel of 16 bit samples and its samples in range", () => {
        const view = new DataView(wavOf(new Float32Array([0, 1, -1, 2]), 16000));
        const text = (at: number, length: number) => String.fromCharCode(...new Uint8Array(view.buffer, at, length));
        expect(text(0, 4) + text(8, 8) + text(36, 4)).toBe("RIFFWAVEfmt data");
        expect([view.getUint16(22, true), view.getUint32(24, true), view.getUint16(34, true), view.getUint32(40, true)])
            .toEqual([1, 16000, 16, 8]);
        expect([0, 1, 2, 3].map(i => view.getInt16(44 + i * 2, true))).toEqual([0, 32767, -32767, 32767]);
    });

    it("keeps how long it lasts, whatever its rate and channels", async () => {
        // a second of two channels at 48 kHz, as a WAV this browser decodes
        const context = new OfflineAudioContext(1, 48000, 48000);
        const tone = context.createOscillator();
        tone.connect(context.destination);
        tone.start();
        const second = (await context.startRendering()).getChannelData(0);
        const wav = await recordingToWav(new Blob([wavOf(second, 48000)]));
        expect(wav.type).toBe("audio/wav");
        expect(Math.abs(wav.size - 44 - 32000)).toBeLessThan(200);
        const samples = new Int16Array(await wav.slice(44).arrayBuffer());
        expect(Math.max(...samples)).toBeGreaterThan(20000);
    });

    it("fails on what is no recording", async () => {
        await expectAsync(recordingToWav(new Blob(["no sound"]))).toBeRejected();
    });
});
