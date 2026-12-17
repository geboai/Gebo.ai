/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { of, throwError } from "rxjs";
import { GeboAIMainLanguageChoiceComponent } from "./main-language-choice.component";
import { GEBO_AI_LOCAL_STORAGE_LANG } from "./text-language-resources";

/** The language chosen in the bar of the application, kept on the profile of who is signed in. */
describe("the language of the bar and the profile of the user", () => {
    let translation: any;
    let users: any;
    let saved: string[];

    function bar(): GeboAIMainLanguageChoiceComponent {
        return new GeboAIMainLanguageChoiceComponent(translation, users);
    }

    beforeEach(() => {
        localStorage.removeItem(GEBO_AI_LOCAL_STORAGE_LANG);
        saved = [];
        let actual = "en";
        translation = {
            tryInit: () => Promise.resolve(),
            browserLanguage: "en-US",
            languagesList: [{ langCode: "en", description: "English" }, { langCode: "it", description: "Italiano" }],
            getActualLanguage: () => actual,
            changeActualLanguage: (code: string) => { actual = code; }
        };
        users = {
            setMyLanguage: (body: { langCode: string }) => {
                saved.push(body.langCode);
                return of({ username: "someone", langCode: body.langCode });
            }
        };
    });

    afterEach(() => localStorage.removeItem(GEBO_AI_LOCAL_STORAGE_LANG));

    it("shows, after sign-in, the language the profile keeps, and keeps it in this browser", async () => {
        const choice = bar();
        await choice.ngOnInit();
        choice.profile = { username: "someone", langCode: "it" };
        choice.ngOnChanges({ profile: {} as any });
        expect(translation.getActualLanguage()).toBe("it");
        expect(JSON.parse(localStorage.getItem(GEBO_AI_LOCAL_STORAGE_LANG) || "null")?.langCode).toBe("it");
        expect(saved).withContext("the profile keeps it already").toEqual([]);
    });

    it("gives a profile that keeps no language the one shown, and keeps each later choice once", async () => {
        const choice = bar();
        choice.profile = { username: "someone" };
        await choice.ngOnInit();
        expect(saved).toEqual(["en"]);
        choice.formGroup.setValue({ langCode: "it" });
        choice.formGroup.setValue({ langCode: "it" });
        expect(saved).toEqual(["en", "it"]);
        // a language the bar does not offer is not taken from the profile
        const other = bar();
        await other.ngOnInit();
        other.profile = { username: "another", langCode: "xx" };
        other.ngOnChanges({ profile: {} as any });
        expect(saved).toEqual(["en", "it", "it"]);
    });

    it("keeps nothing while nobody is signed in, and tries again after a refusal", async () => {
        const choice = bar();
        await choice.ngOnInit();
        choice.formGroup.setValue({ langCode: "it" });
        expect(saved).toEqual([]);
        users.setMyLanguage = (body: { langCode: string }) => {
            saved.push(body.langCode);
            return throwError(() => new Error("refused"));
        };
        choice.profile = { username: "someone" };
        choice.ngOnChanges({ profile: {} as any });
        expect(saved).toEqual(["it"]);
        users.setMyLanguage = (body: { langCode: string }) => {
            saved.push(body.langCode);
            return of({});
        };
        choice.formGroup.setValue({ langCode: "it" });
        expect(saved).withContext("not kept before: tried again").toEqual(["it", "it"]);
    });
});
