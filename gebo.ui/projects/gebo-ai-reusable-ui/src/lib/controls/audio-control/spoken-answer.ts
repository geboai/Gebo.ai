/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Observable, Subscription } from "rxjs";
import { spokenSentences } from "./spoken-sentences";

/** How many sentences are asked for ahead of the one being read, so that none is waited for. */
const SENTENCES_AHEAD = 1;

/** Plays one piece of audio at a time. */
export interface SpeechPlayer {
    /** Plays it, telling when it ended or could not be played. */
    play(audio: Blob, ended: (played: boolean) => void): void;
    stop(): void;
}

/** An empty sound: played while the person clicks, it lets the browser play the answer later. */
const SILENCE = "data:audio/wav;base64,UklGRiQAAABXQVZFZm10IBAAAAABAAEAQB8AAEAfAAABAAgAZGF0YQAAAAA=";

/** Plays in the page, on one element only: the one the person's click allowed to sound. */
export class AudioElementPlayer implements SpeechPlayer {
    private readonly element = new Audio();
    private url?: string;

    /** To be called from the click of the person. */
    allow(): void {
        this.element.src = SILENCE;
        this.element.play().catch(() => { });
    }

    play(audio: Blob, ended: (played: boolean) => void): void {
        this.stop();
        this.url = URL.createObjectURL(audio);
        this.element.onended = () => ended(true);
        this.element.onerror = () => ended(false);
        this.element.src = this.url;
        this.element.play().catch((error) => {
            // stopped while it was starting: nobody waits for it any more
            if (error?.name !== "AbortError") {
                console.error("The answer cannot be read aloud", error);
                ended(false);
            }
        });
    }

    stop(): void {
        this.element.onended = null;
        this.element.onerror = null;
        this.element.pause();
        if (this.url) {
            URL.revokeObjectURL(this.url);
            this.url = undefined;
        }
    }
}

interface Sentence {
    text: string;
    request?: Subscription;
    audio?: Blob;
    /** Its request ended, with its audio or without. */
    answered?: boolean;
}

/**
 * An answer read aloud while it is written: each finished sentence becomes audio and is
 * played in its order. When what was already read is written again differently, the voice
 * stops and reads the new text from its beginning.
 */
export class SpokenAnswer {
    private sentences: Sentence[] = [];
    /** The sentences read, or being read. */
    private started = 0;
    private playing = false;
    private complete = false;
    private stopped = false;
    /** Tells the sentence being read from one that was stopped. */
    private turn = 0;

    /** `failed` is called when the reading stops because a sentence could not be read, not when the person silences it. */
    constructor(private readonly toAudio: (text: string) => Observable<Blob>, private readonly player: SpeechPlayer,
        private readonly failed: () => void) { }

    /** Whether the voice is heard now. */
    get speaking(): boolean {
        return this.playing;
    }

    /** Whether something of the answer is still to be read. */
    get active(): boolean {
        return !this.stopped && (!this.complete || this.playing || this.started < this.sentences.length);
    }

    /** The answer as it is written now, or as it ended. */
    update(answer: string, complete: boolean = false): void {
        if (this.stopped) return;
        const texts = spokenSentences(answer, complete);
        let same = 0;
        while (same < texts.length && same < this.sentences.length && texts[same] === this.sentences[same].text) {
            same++;
        }
        if (complete || same < texts.length) {
            if (same < this.started) {
                this.restart();
                same = 0;
            }
            this.drop(same);
            texts.slice(same).forEach(text => this.sentences.push({ text }));
        }
        this.complete = complete;
        this.advance();
    }

    /** The answer is written again: what was read of it no longer counts. */
    restart(): void {
        this.drop(0);
        this.started = 0;
        this.turn++;
        if (this.playing) {
            this.playing = false;
            this.player.stop();
        }
    }

    /** Silences the voice for the rest of the answer. */
    stop(): void {
        if (this.stopped) return;
        this.restart();
        this.stopped = true;
    }

    private drop(from: number): void {
        this.sentences.splice(from).forEach(sentence => sentence.request?.unsubscribe());
    }

    private advance(): void {
        if (this.stopped) return;
        const ahead = this.started + (this.playing ? 0 : 1) + SENTENCES_AHEAD;
        this.sentences.slice(this.started, ahead).filter(sentence => !sentence.request).forEach(sentence => this.ask(sentence));
        const next = this.sentences[this.started];
        if (this.playing || !next?.answered) return;
        if (!next.audio) {
            console.error("A sentence of the answer has no audio: the reading stops");
            this.stop();
            this.failed();
            return;
        }
        const turn = ++this.turn;
        this.playing = true;
        this.started++;
        this.player.play(next.audio, (played) => {
            if (turn !== this.turn) return;
            this.playing = false;
            next.audio = undefined;
            if (played) {
                this.advance();
            } else {
                this.stop();
                this.failed();
            }
        });
        // the sentence after it, while this one is read
        this.advance();
    }

    private ask(sentence: Sentence): void {
        // set before the answer arrives: a request answered at once must not be made again
        sentence.request = new Subscription();
        sentence.request.add(this.toAudio(sentence.text).subscribe({
            next: (audio) => sentence.audio = audio,
            error: () => this.answered(sentence),
            complete: () => this.answered(sentence)
        }));
    }

    private answered(sentence: Sentence): void {
        sentence.answered = true;
        this.advance();
    }
}
