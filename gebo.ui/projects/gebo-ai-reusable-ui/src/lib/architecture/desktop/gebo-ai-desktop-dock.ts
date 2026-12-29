/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Injectable, InjectionToken, signal, Type } from "@angular/core";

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
export const GEBO_AI_DESKTOP_DOCK_DEFAULT_WIDTH = 480;

/** The layout of the dock: written by the docked component, read by the shell. */
@Injectable({ providedIn: "root" })
export class GeboAIDesktopDockService {
    readonly mode = signal<GeboAIDesktopDockMode>("hidden");
    /** The width of the open dock, in pixels. */
    readonly width = signal<number>(GEBO_AI_DESKTOP_DOCK_DEFAULT_WIDTH);

    /** Sets the width of the open dock, kept between its smallest and its largest. */
    setWidth(width: number): void {
        const kept = Math.round(Math.min(GEBO_AI_DESKTOP_DOCK_MAX_WIDTH, Math.max(GEBO_AI_DESKTOP_DOCK_MIN_WIDTH, width)));
        if (Number.isFinite(kept) && kept !== this.width()) {
            this.width.set(kept);
        }
    }
}
