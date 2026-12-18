/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, signal } from "@angular/core";
import { TestBed } from "@angular/core/testing";
import { of } from "rxjs";
import { GeboAIDateComponent, geboDateText } from "./gebo-ai-date.component";
import { GeboAITranslationService } from "./gebo-translation.service";

/** Spaces as the browser writes them (a narrow no-break space before AM) made plain. */
function plain(text: string): string {
    return text.replace(/\s/g, " ");
}

/** The language chosen in the bar, as the bar chooses it. */
function choose(language: string): void {
    const translation = new GeboAITranslationService({} as any, { addLangs: () => { }, use: () => of({}) } as any, {} as any);
    translation.changeActualLanguage(language);
}

@Component({
    standalone: true,
    imports: [GeboAIDateComponent],
    template: `<p id="When"><gebo-ai-date [value]="when()" format="mediumDate"></gebo-ai-date></p>`
})
class GeboAIDateHostComponent {
    when = signal<Date | undefined>(new Date(2026, 11, 18, 10, 43));
}

describe("dates written in the language chosen in the bar", () => {
    const moment: Date = new Date(2026, 11, 18, 10, 43);

    afterEach(() => choose("en"));

    it("writes the named formats of Angular in the language given", () => {
        expect(plain(geboDateText(moment, "short", "en"))).toBe("12/18/26, 10:43 AM");
        expect(plain(geboDateText(moment, "short", "it"))).toBe("18/12/26, 10:43");
        expect(plain(geboDateText(moment, "mediumDate", "it"))).toBe("18 dic 2026");
        expect(plain(geboDateText(moment, "shortTime", "it"))).toBe("10:43");
    });

    it("writes in the language chosen in the bar when none is given, a medium date when no format is", () => {
        expect(plain(geboDateText(moment))).toBe("Dec 18, 2026");
        choose("it");
        expect(plain(geboDateText(moment, "short"))).toBe("18/12/26, 10:43");
        choose("de");
        expect(plain(geboDateText(moment, "short"))).toBe("18.12.26, 10:43");
    });

    it("reads a value as the date pipe of Angular does", () => {
        expect(geboDateText(null)).toBe("");
        expect(geboDateText(undefined)).toBe("");
        expect(geboDateText("")).toBe("");
        expect(plain(geboDateText(moment.getTime(), "short"))).toBe("12/18/26, 10:43 AM");
        expect(plain(geboDateText(String(moment.getTime()), "short"))).toBe("12/18/26, 10:43 AM");
        expect(plain(geboDateText("2026-12-18", "shortDate"))).toBe("12/18/26");
        expect(plain(geboDateText(moment.toISOString(), "short"))).toBe("12/18/26, 10:43 AM");
        expect(geboDateText("not a date", "short")).toBe("not a date");
    });

    it("writes a pattern of its own as Angular does", () => {
        expect(geboDateText(moment, "yyyy-MM-dd")).toBe("2026-12-18");
        choose("it");
        expect(geboDateText(moment, "yyyy-MM-dd")).toBe("2026-12-18");
    });

    it("writes a code the browser does not know as a language in English", () => {
        expect(plain(geboDateText(moment, "shortDate", "not-a-language!"))).toBe("12/18/26");
    });

    it("writes the date again when another language is chosen, and stops when it is gone", () => {
        const checks: string[] = [];
        const date = new GeboAIDateComponent({ markForCheck: () => checks.push("checked") } as any);
        date.value = moment;
        date.format = "short";
        date.ngOnChanges();
        expect(plain(date.text)).toBe("12/18/26, 10:43 AM");
        choose("it");
        expect(plain(date.text)).toBe("18/12/26, 10:43");
        expect(checks.length).toBe(1);
        date.ngOnDestroy();
        choose("en");
        expect(plain(date.text)).toBe("18/12/26, 10:43");
        expect(checks.length).toBe(1);
    });

    it("is drawn in a page, and drawn again in the language chosen", async () => {
        await TestBed.configureTestingModule({ imports: [GeboAIDateHostComponent] }).compileComponents();
        const fixture = TestBed.createComponent(GeboAIDateHostComponent);
        fixture.detectChanges();
        const when: HTMLElement = fixture.nativeElement.querySelector("#When");
        expect(plain(when.textContent || "").trim()).toBe("Dec 18, 2026");
        choose("it");
        fixture.detectChanges();
        expect(plain(when.textContent || "").trim()).toBe("18 dic 2026");
        fixture.componentInstance.when.set(undefined);
        fixture.detectChanges();
        expect((when.textContent || "").trim()).toBe("");
    });
});
