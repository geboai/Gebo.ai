/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { DOCUMENT } from "@angular/common";
import { computed, inject, Injectable, Signal, signal } from "@angular/core";
import { Optimus } from "@openng/optimus-ui/config";

/** The class of the html element while the night mode is on: styles/_tokens.scss gives it the night colours. */
export const GEBO_AI_NIGHT_MODE_CLASS: string = "gebo-night-mode";
/**
 * The `darkModeSelector` an application gives to `provideOptimus` to offer the night mode: the
 * Optimus UI components then turn dark together with the Gebo.ai styles.
 */
export const GEBO_AI_NIGHT_MODE_SELECTOR: string = "." + GEBO_AI_NIGHT_MODE_CLASS;
/** Where the browser remembers the choice, "true" when on; assets/scripts/gebo-ai-night-mode.js reads it too. */
export const GEBO_AI_NIGHT_MODE_STORAGE_KEY: string = "gebo-ai-night-mode";

/**
 * The night mode of the user interface: off until the user turns it on, and then remembered in
 * this browser. An application whose Optimus UI theme does not follow GEBO_AI_NIGHT_MODE_SELECTOR
 * has no night mode at all: its components would stay light on dark pages.
 */
@Injectable({ providedIn: "root" })
export class GeboAINightModeService {
    private readonly document: Document = inject(DOCUMENT);
    private readonly optimus: Optimus = inject(Optimus);
    private readonly active = signal(false);

    /** True when the theme of the application follows the night mode. */
    public readonly supported: Signal<boolean> = computed(() =>
        this.optimus.theme()?.options?.darkModeSelector === GEBO_AI_NIGHT_MODE_SELECTOR);
    /** True while the night mode is on. */
    public readonly on: Signal<boolean> = computed(() => this.supported() && this.active());

    constructor() {
        this.active.set(this.remembered());
        this.show();
        console.debug("[night mode] supported " + this.supported() + ", on " + this.on());
    }

    public toggle(): void {
        this.active.set(!this.active());
        this.show();
        try {
            localStorage.setItem(GEBO_AI_NIGHT_MODE_STORAGE_KEY, String(this.active()));
        } catch (e) {
            console.debug("[night mode] the choice cannot be remembered", e);
        }
        console.debug("[night mode] turned " + (this.on() ? "on" : "off"));
    }

    private show(): void {
        const html = this.document.documentElement;
        html.classList.toggle(GEBO_AI_NIGHT_MODE_CLASS, this.on());
        // the diagrams (ng-diagram) have a dark theme of their own, asked for by this attribute
        if (this.on()) {
            html.setAttribute("data-theme", "dark");
        } else {
            html.removeAttribute("data-theme");
        }
    }

    private remembered(): boolean {
        try {
            return localStorage.getItem(GEBO_AI_NIGHT_MODE_STORAGE_KEY) === "true";
        } catch (e) {
            console.debug("[night mode] the choice of this browser cannot be read", e);
            return false;
        }
    }
}
