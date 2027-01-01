/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/** The rate the recordings are converted to: plenty for speech, a third of what microphones give. */
const SAMPLE_RATE = 16000;

/** A recording, in any format this browser plays, as WAV: one channel, 16 kHz, 16 bit. */
export async function recordingToWav(recording: Blob): Promise<Blob> {
    // decoding mixes nothing but brings the recording to the rate of its context
    const decoded = await new OfflineAudioContext(1, SAMPLE_RATE, SAMPLE_RATE).decodeAudioData(await recording.arrayBuffer());
    const channels = Array.from({ length: decoded.numberOfChannels }, (_, i) => decoded.getChannelData(i));
    const samples = new Float32Array(decoded.length);
    for (let i = 0; i < samples.length; i++) {
        samples[i] = channels.reduce((sum, channel) => sum + channel[i], 0) / channels.length;
    }
    return new Blob([wavOf(samples)], { type: "audio/wav" });
}

/** The WAV file of the samples of one channel. */
export function wavOf(samples: Float32Array, sampleRate: number = SAMPLE_RATE): ArrayBuffer {
    const buffer = new ArrayBuffer(44 + samples.length * 2);
    const view = new DataView(buffer);
    const text = (at: number, value: string) => [...value].forEach((c, i) => view.setUint8(at + i, c.charCodeAt(0)));
    text(0, "RIFF");
    view.setUint32(4, 36 + samples.length * 2, true);
    text(8, "WAVEfmt ");
    view.setUint32(16, 16, true);
    view.setUint16(20, 1, true);
    view.setUint16(22, 1, true);
    view.setUint32(24, sampleRate, true);
    view.setUint32(28, sampleRate * 2, true);
    view.setUint16(32, 2, true);
    view.setUint16(34, 16, true);
    text(36, "data");
    view.setUint32(40, samples.length * 2, true);
    samples.forEach((sample, i) => view.setInt16(44 + i * 2, Math.max(-1, Math.min(1, sample)) * 0x7FFF, true));
    return buffer;
}
