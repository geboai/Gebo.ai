/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { spokenSentences, spokenText } from "./spoken-sentences";

describe("the sentences of an answer read aloud", () => {
    it("are given once finished, and stay the same as the text grows", () => {
        const answer = "The group **Sales** is ready now. Open it from the [groups page](https://host/ui/groups). "
            + "You can also use e.g. the search of the people.\n\n1. First choose the members. 2 is enough.\n- Then save the whole form\n\nDone!";
        const whole = spokenSentences(answer, true);
        expect(whole).toEqual([
            "The group Sales is ready now.", "Open it from the groups page.", "You can also use e.g. the search of the people.",
            "1. First choose the members.", "2 is enough. Then save the whole form", "Done!"]);
        for (let length = 0; length <= answer.length; length++) {
            const soFar = spokenSentences(answer.substring(0, length), false);
            expect(soFar).toEqual(whole.slice(0, soFar.length));
        }
    });

    it("leave out code, tables, addresses and lines without words", () => {
        const answer = "Run this command in the server:\n```bash\nrm -v file. Then more.\n```\n| Name | Value |\n|---|---|\n| a. B | c |\n---\nSee https://host/a.b?c=d for the details of it.";
        expect(spokenSentences(answer, true)).toEqual(["Run this command in the server:", "See for the details of it."]);
        expect(spokenText("## Title with `code` and ![image](x.png)")).toBe("Title with code and");
    });

    it("end at the full-width marks too", () => {
        expect(spokenSentences("グループを追加しました。今すぐ管理ページで確認してください、お願いします。次に進みます。", true).length).toBe(2);
    });
});
