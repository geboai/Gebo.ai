/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { computed, Injectable, InjectionToken, signal, Type } from "@angular/core";

/**
 * How the dock of the shell is shown:
 * - hidden: not shown, its component stays alive;
 * - iconified: a floating element at the bottom right of the window, over the page, taking no room;
 * - open: a window in the foreground at the bottom right, over the routed page, which keeps all its room;
 * - maximized: in place of the routed page, which stays alive behind it.
 */
export type GeboAIDesktopDockMode = "hidden" | "iconified" | "open" | "maximized";

/**
 * The component the shell keeps over the routed pages (GeboAIDesktopComponent): one for
 * the application, created at the login and alive across every route, so that what it
 * holds (a conversation being answered) goes on while the person moves between the pages.
 * The shell gives it the inputs userInfo (the profile of the person signed in) and mobile
 * (phone width), and lays it out as GeboAIDesktopDockService.mode says.
 */
export const GEBO_AI_DESKTOP_DOCK = new InjectionToken<Type<any>>("GEBO_AI_DESKTOP_DOCK");

/** The widths of the open dock, in pixels. */
export const GEBO_AI_DESKTOP_DOCK_MIN_WIDTH = 360;
export const GEBO_AI_DESKTOP_DOCK_MAX_WIDTH = 960;
/** The room of the window the open dock takes until the person gives it another width. */
export const GEBO_AI_DESKTOP_DOCK_DEFAULT_SHARE = 0.3;
/** What the open dock always leaves of the window, in pixels: its margins, 1.25rem on each side. */
const DOCK_MARGINS = 40;

/** The layout of the dock: written by the docked component, read by the shell. */
@Injectable({ providedIn: "root" })
export class GeboAIDesktopDockService {
    readonly mode = signal<GeboAIDesktopDockMode>("hidden");
    /** The width the person gave the open dock, in pixels; none means the default share of the window. */
    readonly chosenWidth = signal<number | undefined>(undefined);
    private readonly windowWidth = signal<number>(window.innerWidth);
    private readonly defaultWidth = computed(() =>
        Math.max(GEBO_AI_DESKTOP_DOCK_MIN_WIDTH, Math.round(this.windowWidth() * GEBO_AI_DESKTOP_DOCK_DEFAULT_SHARE)));
    /** The largest is never below the default one, which on a very wide window is over it. */
    private readonly maxWidth = computed(() => Math.max(GEBO_AI_DESKTOP_DOCK_MAX_WIDTH, this.defaultWidth()));
    /** The width of the open dock, in pixels: a narrower window shows it narrower, the chosen one is not lost. */
    readonly width = computed(() => Math.max(GEBO_AI_DESKTOP_DOCK_MIN_WIDTH,
        Math.min(this.chosenWidth() ?? this.defaultWidth(), this.maxWidth(), this.windowWidth() - DOCK_MARGINS)));

    constructor() {
        // the service lives as long as the application: the listener is never removed
        window.addEventListener("resize", () => this.windowWidth.set(window.innerWidth));
    }

    /** Sets the width of the open dock, kept between its smallest and its largest. */
    setWidth(width: number): void {
        const kept = Math.round(Math.min(this.maxWidth(), Math.max(GEBO_AI_DESKTOP_DOCK_MIN_WIDTH, width)));
        if (Number.isFinite(kept)) {
            this.chosenWidth.set(kept);
        }
    }

    /** Gives the open dock its default width back. */
    resetWidth(): void {
        this.chosenWidth.set(undefined);
    }
}
