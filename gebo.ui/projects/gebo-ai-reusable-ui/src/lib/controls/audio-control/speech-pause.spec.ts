/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { SpeechEnd, SpeechPause } from "./speech-pause";

describe("the pause that ends a question", () => {
    /** The seconds the phrases ended at. */
    let phrases: [number, boolean][];
    /** Hears parts of [seconds, decibels] and gives what ended it, with its second. */
    const hear = (...parts: [number, number | ((millis: number) => number)][]): [SpeechEnd, number] | undefined => {
        const pause = new SpeechPause();
        let now = 1000;
        phrases = [];
        for (const [seconds, level] of parts) {
            for (let millis = 0; millis < seconds * 1000; millis += 50, now += 50) {
                const end = pause.heard(now, typeof level === "number" ? level : level(millis));
                if (end === "phrase") phrases.push([Math.round((now - 1000) / 100) / 10, pause.unsent]);
                else if (end) return [end, Math.round((now - 1000) / 100) / 10];
            }
        }
        return undefined;
    };
    /** Words of a third of a second with a short break between them, over a room. */
    const words = (voice: number, room: number) => (millis: number) => millis % 450 < 350 ? voice : room;

    it("comes two seconds after the last word, in a silent room and in a noisy one", () => {
        for (const [voice, room] of [[-25, -120], [-25, -60], [-20, -38], [-45, -65]]) {
            expect(hear([1, room], [4, words(voice, room)], [5, room])).withContext(voice + " over " + room).toEqual(["said", 6.9]);
        }
    });

    it("is not a break between two sentences", () => {
        expect(hear([1, -60], [2, words(-25, -60)], [1.5, -60], [2, words(-25, -60)], [1, -60])).toBeUndefined();
    });

    it("follows the shorter ones that end the phrases, when they are long enough", () => {
        expect(hear([1, -60], [3, words(-25, -60)], [1, -60], [0.5, words(-25, -60)], [1, -60], [2, words(-25, -60)], [5, -60])?.[0]).toBe("said");
        expect(phrases).toEqual([[4.7, false], [9.2, false]]);
        hear([1, -60], [0.5, words(-25, -60)], [5, -60]);
        expect(phrases).toEqual([]);
    });

    it("is heard also when who speaks begins at once", () => {
        expect(hear([3, words(-25, -60)], [5, -60])?.[0]).toBe("said");
    });

    it("is heard also when a noise begins while speaking and stays", () => {
        expect(hear([1, -65], [3, words(-20, -65)], [10, -40])?.[0]).toBe("said");
    });

    it("is heard over somebody typing or speaking further away", () => {
        const typing = (millis: number) => millis % 200 < 50 ? -42 : -60;
        expect(hear([1, typing], [4, words(-25, -60)], [10, typing])).toEqual(["said", 6.9]);
        expect(hear([1, words(-45, -60)], [4, words(-25, -45)], [10, words(-45, -60)])).toEqual(["said", 6.9]);
        expect(hear([29, typing])).toBeUndefined();
    });

    it("is not looked for before the words: a knock is no question, and nobody is waited for forever", () => {
        expect(hear([2, -60], [0.1, -10], [10, -60])).toBeUndefined();
        expect(hear([40, -60])).toEqual(["nothing-said", 30]);
        expect(hear([40, -30])).toEqual(["nothing-said", 30]);
    });
});
