/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/** The silence after the words that ends a question. */
const PAUSE_MILLIS = 2000;
/** The silence that ends a phrase of a question: longer than the breaks between its words. */
const PHRASE_PAUSE_MILLIS = 700;
/** A shorter phrase goes together with the next one: few words alone are written down worse. */
const MIN_PHRASE_MILLIS = 1500;
/** The shortest sound after a phrase that is a word more. */
const MIN_WORD_MILLIS = 100;
/** How long the person is waited for when nothing is said. */
const NOTHING_SAID_MILLIS = 30000;
/** A question has a sound at least this long in it: the noise of a key or a knock is shorter. */
const MIN_SPEECH_MILLIS = 200;
/** How much louder than the room a voice is. */
const OVER_THE_ROOM_DB = 10;
/** How much lower than the person who speaks the sounds not theirs are: typing, people further away. */
const UNDER_THE_VOICE_DB = 12;
/** The quietest room considered: microphones that clean their sound give no noise at all between the words. */
const QUIETEST_ROOM_DB = -65;
/** The room is as loud as the quietest moment of this time: who speaks has shorter breaks between the words. */
const ROOM_MILLIS = 3000;
/** The loudness is measured over this time. */
const MEASURE_MILLIS = 50;
/** How long the browser is waited for to start measuring. */
const START_MILLIS = 1000;

/** What the loudness of a recording tells: a phrase ended, the whole question ended, or nothing was said. */
export type SpeechEnd = "phrase" | "said" | "nothing-said";

/** Tells when a person ended a phrase and a question, by how louder than the room the recording is. */
export class SpeechPause {
    /** The quietest levels of the last moments, as [time, level], from the quietest to the newest. */
    private quietest: [number, number][] = [];
    private start?: number;
    private last = 0;
    /** How long the sound heard now lasts. */
    private spoken = 0;
    /** The person began to speak. */
    private begun = false;
    private lastVoice = 0;
    /** The loudest levels heard, as many as the shortest voice has: the lowest of them is no single knock. */
    private loudest: number[] = [];
    /** Whether something was said after the last phrase that ended. */
    unsent = true;
    private phraseStart?: number;

    /** The loudness measured at a moment, in milliseconds and decibels; gives what it tells, if anything. */
    heard(now: number, level: number): SpeechEnd | undefined {
        this.start ??= now;
        const elapsed = this.last ? now - this.last : 0;
        this.last = now;
        level = Math.max(level, QUIETEST_ROOM_DB);
        while (this.quietest.length && this.quietest[this.quietest.length - 1][1] >= level) {
            this.quietest.pop();
        }
        this.quietest.push([now, level]);
        while (this.quietest[0][0] < now - ROOM_MILLIS) {
            this.quietest.shift();
        }
        this.loudest = [...this.loudest, level].sort((a, b) => b - a).slice(0, MIN_SPEECH_MILLIS / MEASURE_MILLIS);
        if (level > Math.max(this.quietest[0][1] + OVER_THE_ROOM_DB, this.loudest[this.loudest.length - 1] - UNDER_THE_VOICE_DB)) {
            this.spoken += elapsed;
            this.lastVoice = now;
            if (this.spoken >= (this.begun ? MIN_WORD_MILLIS : MIN_SPEECH_MILLIS)) {
                this.begun = this.unsent = true;
                this.phraseStart ??= now - this.spoken;
            }
        } else {
            this.spoken = 0;
        }
        if (this.begun) {
            if (now - this.lastVoice >= PAUSE_MILLIS) return "said";
            if (this.phraseStart !== undefined && now - this.lastVoice >= PHRASE_PAUSE_MILLIS
                && this.lastVoice - this.phraseStart >= MIN_PHRASE_MILLIS) {
                this.unsent = false;
                this.phraseStart = undefined;
                return "phrase";
            }
            return undefined;
        }
        return now - this.start >= NOTHING_SAID_MILLIS ? "nothing-said" : undefined;
    }
}

/** Measures in the audio thread: the timers of a page that is not in front are slowed down. */
const METER = `registerProcessor("gebo-ai-loudness", class extends AudioWorkletProcessor {
    constructor() { super(); this.sum = 0; this.count = 0; }
    process(inputs) {
        const channel = inputs[0][0];
        if (channel) {
            for (const sample of channel) this.sum += sample * sample;
            this.count += channel.length;
            if (this.count >= sampleRate * ${MEASURE_MILLIS / 1000}) {
                this.port.postMessage(10 * Math.log10(this.sum / this.count + 1e-12));
                this.sum = 0; this.count = 0;
            }
        }
        return true;
    }
});`;

/**
 * Gives the loudness of a microphone, in decibels, many times a second.
 *
 * @returns how to stop it; rejected where the browser cannot measure it
 */
export async function measureLoudness(microphone: MediaStream, loudness: (level: number) => void): Promise<() => void> {
    const context = new AudioContext();
    const meter = URL.createObjectURL(new Blob([METER], { type: "text/javascript" }));
    try {
        // a browser that wants a click first leaves it waiting
        await Promise.race([context.resume(), new Promise(done => setTimeout(done, START_MILLIS))]);
        if (context.state !== "running") {
            throw new Error("The sound of the microphone cannot be measured: " + context.state);
        }
        await context.audioWorklet.addModule(meter);
        const node = new AudioWorkletNode(context, "gebo-ai-loudness", { numberOfOutputs: 0 });
        node.port.onmessage = (event) => loudness(event.data);
        context.createMediaStreamSource(microphone).connect(node);
        return () => {
            node.port.onmessage = null;
            context.close();
        };
    } catch (error) {
        context.close();
        throw error;
    } finally {
        URL.revokeObjectURL(meter);
    }
}
