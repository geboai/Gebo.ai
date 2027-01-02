/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Subject } from "rxjs";
import { SpeechPlayer, SpokenAnswer } from "./spoken-answer";

describe("an answer read aloud while it is written", () => {
    const first = "The first sentence of the answer.", second = "The second sentence of the answer.", third = "The third sentence of the answer.";
    let asked: { text: string, audio: Subject<Blob> }[];
    let played: string[];
    let end: (played: boolean) => void;
    let stops: number;
    let failures: number;
    let answer: SpokenAnswer;

    beforeEach(() => {
        asked = [];
        played = [];
        stops = 0;
        failures = 0;
        const player: SpeechPlayer = {
            play: (audio: Blob, ended) => { played.push((audio as any).text); end = ended; },
            stop: () => stops++
        };
        answer = new SpokenAnswer(text => {
            const audio = new Subject<Blob>();
            asked.push({ text, audio });
            return audio;
        }, player, () => failures++);
    });
    const give = (index: number) => {
        asked[index].audio.next({ text: asked[index].text } as any);
        asked[index].audio.complete();
    };

    it("is read from its first finished sentence, one after the other in their order", () => {
        answer.update(first + " " + second.substring(0, 10));
        expect(asked.map(x => x.text)).toEqual([first]);
        answer.update(first + " " + second + " " + third);
        expect(asked.map(x => x.text)).toEqual([first, second]);
        give(1);
        expect(played).toEqual([]);
        give(0);
        expect(played).toEqual([first]);
        expect(answer.speaking).toBeTrue();
        answer.update(first + " " + second + " " + third, true);
        end(true);
        expect(played).toEqual([first, second]);
        give(2);
        end(true);
        end(true);
        expect(played).toEqual([first, second, third]);
        expect(answer.active).toBeFalse();
        expect(asked.length).toBe(3);
        expect(failures).toBe(0);
    });

    it("is read again from its beginning when it is written again", () => {
        answer.update(first + " " + second + " T");
        give(0);
        answer.restart();
        expect(stops).toBe(1);
        answer.update(third + " " + first, true);
        end(true);
        expect(played).toEqual([first]);
        give(2);
        expect(played).toEqual([first, third]);
    });

    it("is read again when it ends different from what was read, and only then", () => {
        answer.update(first + " " + second + " T");
        give(0);
        answer.update(first + " " + third, true);
        expect(stops).toBe(0);
        end(true);
        expect(asked.map(x => x.text)).toEqual([first, second, third]);
        give(2);
        expect(played).toEqual([first, third]);
        answer.update(second + " " + third, true);
        expect(stops).toBe(1);
        expect(asked[3].text).toBe(second);
    });

    it("is silenced for good, its requests dropped", () => {
        answer.update(first + " " + second + " T");
        give(0);
        answer.stop();
        expect(stops).toBe(1);
        expect(asked[1].audio.observed).toBeFalse();
        answer.update(first + " " + second + " " + third, true);
        expect(asked.length).toBe(2);
        expect(answer.active).toBeFalse();
        expect(failures).toBe(0);
    });

    it("stops at a sentence without audio, telling it once", () => {
        answer.update(first + " " + second, true);
        asked[0].audio.complete();
        expect(played).toEqual([]);
        expect(answer.active).toBeFalse();
        answer.update(first + " " + second + " " + third, true);
        expect(failures).toBe(1);
    });

    it("stops at a sentence that cannot be played, telling it once", () => {
        answer.update(first + " " + second, true);
        give(0);
        give(1);
        end(false);
        expect(played).toEqual([first]);
        expect(answer.active).toBeFalse();
        expect(failures).toBe(1);
    });
});
