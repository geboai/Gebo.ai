/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Input, OnChanges, OnDestroy } from "@angular/core";
import { formatDate } from "@angular/common";
import { Subscription } from "rxjs";
import { GeboAITranslationService } from "./gebo-translation.service";

/**
 * The named formats of the date pipe of Angular, written by the browser (Intl) in the language
 * chosen in the bar of the application: "short" is "18/12/26, 10:43" in Italian and
 * "12/18/26, 10:43 AM" in English. The date pipe of Angular writes in the locale the application
 * starts with (no other is registered), whatever language is chosen.
 */
const NAMED_FORMATS: { [format: string]: Intl.DateTimeFormatOptions } = {
    short: { dateStyle: "short", timeStyle: "short" },
    medium: { dateStyle: "medium", timeStyle: "medium" },
    long: { dateStyle: "long", timeStyle: "long" },
    full: { dateStyle: "full", timeStyle: "full" },
    shortDate: { dateStyle: "short" },
    mediumDate: { dateStyle: "medium" },
    longDate: { dateStyle: "long" },
    fullDate: { dateStyle: "full" },
    shortTime: { timeStyle: "short" },
    mediumTime: { timeStyle: "medium" },
    longTime: { timeStyle: "long" },
    fullTime: { timeStyle: "full" }
};

/** A named format of the date pipe of Angular, or a pattern of its own ("yyyy-MM-dd"). */
export type GeboAIDateFormat = "short" | "medium" | "long" | "full" | "shortDate" | "mediumDate" | "longDate" | "fullDate"
    | "shortTime" | "mediumTime" | "longTime" | "fullTime" | string;

/** The formatters made so far, one per language and named format. */
const formatters: Map<string, Intl.DateTimeFormat> = new Map();

function formatterOf(language: string, format: string): Intl.DateTimeFormat {
    const key: string = language + "|" + format;
    let found: Intl.DateTimeFormat | undefined = formatters.get(key);
    if (!found) {
        try {
            found = new Intl.DateTimeFormat(language, NAMED_FORMATS[format]);
        } catch (e) {
            // a code the browser does not know as a language: English
            found = new Intl.DateTimeFormat("en", NAMED_FORMATS[format]);
        }
        formatters.set(key, found);
    }
    return found;
}

/**
 * The moment a value means, read as the date pipe of Angular reads it: a Date, a number of
 * milliseconds, a text of digits, a day "2026-12-18" (in the time zone of the browser) or an ISO text.
 */
function dateOf(value: Date | string | number): Date {
    if (value instanceof Date) return value;
    if (typeof value === "number") return new Date(value);
    const text: string = value.trim();
    if (/^-?\d+(\.\d+)?$/.test(text)) return new Date(parseFloat(text));
    const day = /^(\d{4})-(\d{1,2})-(\d{1,2})$/.exec(text);
    if (day) return new Date(Number(day[1]), Number(day[2]) - 1, Number(day[3]));
    return new Date(text);
}

/**
 * A date written in the language chosen in the bar of the application (or in the language given),
 * for code that writes a date in a text of its own; a template writes it with <gebo-ai-date>.
 * The format is one of the named formats of the date pipe of Angular ("short", "medium",
 * "mediumDate", "shortTime" and the others), "mediumDate" when none is given; a pattern of its own
 * ("yyyy-MM-dd") is written as the date pipe of Angular writes it.
 */
export function geboDateText(value: Date | string | number | null | undefined, format: GeboAIDateFormat = "mediumDate", language?: string): string {
    if (value === null || value === undefined || value === "") return "";
    const date: Date = dateOf(value);
    if (isNaN(date.getTime())) return String(value);
    if (NAMED_FORMATS[format]) {
        return formatterOf(language || GeboAITranslationService.currentLanguageCode || "en", format).format(date);
    }
    return formatDate(date, format, "en-US");
}

/**
 * A date of the UI: <gebo-ai-date [value]="run.startedAt" format="short"></gebo-ai-date> writes it in
 * the language chosen in the bar of the application, and writes it again when that language changes.
 * The format is one of the named formats of the date pipe of Angular ("mediumDate" when none is given).
 * Nothing is written for no value.
 */
@Component({
    selector: "gebo-ai-date",
    standalone: true,
    template: "{{ text }}",
    changeDetection: ChangeDetectionStrategy.OnPush
})
export class GeboAIDateComponent implements OnChanges, OnDestroy {
    /** The date: a Date, milliseconds, or a text the date pipe of Angular reads. */
    @Input() value: Date | string | number | null | undefined = undefined;
    @Input() format: GeboAIDateFormat = "mediumDate";
    /** What is written. */
    public text: string = "";
    private readonly languageChanges: Subscription;

    constructor(private changeDetector: ChangeDetectorRef) {
        this.languageChanges = GeboAITranslationService.languageCodeChanges.subscribe(() => {
            this.write();
            this.changeDetector.markForCheck();
        });
    }

    ngOnChanges(): void {
        this.write();
    }

    private write(): void {
        this.text = geboDateText(this.value, this.format || "mediumDate");
    }

    ngOnDestroy(): void {
        this.languageChanges.unsubscribe();
    }
}
