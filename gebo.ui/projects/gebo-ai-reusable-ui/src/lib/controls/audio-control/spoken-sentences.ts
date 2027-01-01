/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/** Shorter pieces are read together with what follows them: a voice reading single words sounds broken. */
const MIN_SPOKEN_CHARS = 25;
/** The end of a sentence: its closing mark, what closes with it, then a space; the full-width marks need none. */
const SENTENCE_END = /[.!?…]+["'”’»)\]*_]*\s+|[。！？]+/g;
const FENCE = /^\s*(```|~~~)/;

/** The text of a piece of an answer as it is said: no markdown, no addresses, no images. */
export function spokenText(markdown: string): string {
    return markdown
        .replace(/!\[[^\]]*\]\([^)]*\)/g, " ")
        .replace(/\[([^\]]*)\]\([^)]*\)/g, "$1")
        .replace(/<?\b(?:https?:\/\/|www\.)[^\s>)]*>?/g, " ")
        .replace(/<\/?[a-zA-Z][^>]*>/g, " ")
        .replace(/^\s*(?:#{1,6}\s+|>\s*|[-*+]\s+(?:\[[ xX]\]\s+)?)+/, "")
        .replace(/(\*\*|__|~~|`|\*)/g, "")
        .replace(/\s+/g, " ")
        .replace(/\s+([.,;:!?])/g, "$1")
        .trim();
}

/**
 * The sentences of an answer, in the order they are read aloud. Of an answer still being
 * written only the finished ones are given: they stay the same as the text grows. Code
 * blocks, tables and lines without words are left out.
 */
export function spokenSentences(answer: string, complete: boolean): string[] {
    const sentences: string[] = [];
    let waiting = "";
    const add = (piece: string) => {
        const text = spokenText(piece);
        if (/[\p{L}\p{N}]/u.test(text)) {
            waiting = waiting ? waiting + " " + text : text;
        }
        if (waiting.length >= MIN_SPOKEN_CHARS) {
            sentences.push(waiting);
            waiting = "";
        }
    };
    const lines = answer.split("\n");
    let inCode = false;
    lines.forEach((line, index) => {
        const finished = complete || index < lines.length - 1;
        if (FENCE.test(line)) {
            inCode = !inCode;
            return;
        }
        if (inCode || /^\s*\|/.test(line)) return;
        // the line being written may still turn out to open a code block
        if (!finished && /^\s*[`~]{0,2}$/.test(line)) return;
        // the number of a list item is not a sentence of its own
        SENTENCE_END.lastIndex = /^\s*\d+[.)]\s+/.exec(line)?.[0].length ?? 0;
        let start = 0;
        while (SENTENCE_END.exec(line)) {
            const end = SENTENCE_END.lastIndex;
            const next = line.charAt(end);
            if (!next && !finished) break;
            // "e.g. this": a sentence does not start with a small letter
            if (next && next === next.toLowerCase() && next !== next.toUpperCase()) continue;
            add(line.substring(start, end));
            start = end;
        }
        if (finished) {
            add(line.substring(start));
        }
    });
    if (complete && waiting) {
        sentences.push(waiting);
    }
    return sentences;
}
