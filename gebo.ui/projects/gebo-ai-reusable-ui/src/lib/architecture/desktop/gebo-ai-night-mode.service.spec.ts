/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { signal } from "@angular/core";
import { TestBed } from "@angular/core/testing";
import { Optimus } from "@openng/optimus-ui/config";
import { GEBO_AI_NIGHT_MODE_CLASS, GEBO_AI_NIGHT_MODE_SELECTOR, GEBO_AI_NIGHT_MODE_STORAGE_KEY, GeboAINightModeService } from "./gebo-ai-night-mode.service";

describe("the night mode", () => {
    const shown = () => document.documentElement.classList.contains(GEBO_AI_NIGHT_MODE_CLASS)
        && document.documentElement.getAttribute("data-theme") === "dark";
    const service = (darkModeSelector: string = GEBO_AI_NIGHT_MODE_SELECTOR): GeboAINightModeService => {
        TestBed.configureTestingModule({
            providers: [{ provide: Optimus, useValue: { theme: signal({ options: { darkModeSelector } }) } }]
        });
        return TestBed.inject(GeboAINightModeService);
    };
    const clean = () => {
        localStorage.removeItem(GEBO_AI_NIGHT_MODE_STORAGE_KEY);
        document.documentElement.classList.remove(GEBO_AI_NIGHT_MODE_CLASS);
        document.documentElement.removeAttribute("data-theme");
    };

    beforeEach(clean);
    afterEach(clean);

    it("is off until the user turns it on", () => {
        const nightMode = service();
        expect(nightMode.supported()).toBeTrue();
        expect(nightMode.on()).toBeFalse();
        expect(shown()).toBeFalse();
    });

    it("is turned on and off, and remembered", () => {
        const nightMode = service();
        nightMode.toggle();
        expect(nightMode.on()).toBeTrue();
        expect(shown()).toBeTrue();
        expect(localStorage.getItem(GEBO_AI_NIGHT_MODE_STORAGE_KEY)).toBe("true");
        nightMode.toggle();
        expect(nightMode.on()).toBeFalse();
        expect(shown()).toBeFalse();
        expect(document.documentElement.hasAttribute("data-theme")).toBeFalse();
        expect(localStorage.getItem(GEBO_AI_NIGHT_MODE_STORAGE_KEY)).toBe("false");
    });

    it("comes back on when this browser remembers it", () => {
        localStorage.setItem(GEBO_AI_NIGHT_MODE_STORAGE_KEY, "true");
        expect(service().on()).toBeTrue();
        expect(shown()).toBeTrue();
    });

    it("is not offered by an application whose theme does not follow it", () => {
        localStorage.setItem(GEBO_AI_NIGHT_MODE_STORAGE_KEY, "true");
        const nightMode = service("none");
        expect(nightMode.supported()).toBeFalse();
        expect(nightMode.on()).toBeFalse();
        expect(shown()).toBeFalse();
    });
});
