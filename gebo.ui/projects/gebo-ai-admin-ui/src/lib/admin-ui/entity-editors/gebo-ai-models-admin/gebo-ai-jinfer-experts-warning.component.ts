/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/**
 * The warning every configuration of a model Gebo.ai runs itself (jinfer) shows: those models run
 * inside the Gebo.ai process, on its memory and processors, so they are an expert's choice.
 */
import { Component, ChangeDetectionStrategy } from "@angular/core";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";

@Component({
    selector: "gebo-ai-jinfer-experts-warning",
    templateUrl: "gebo-ai-jinfer-experts-warning.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAiLargeLanguageModelsModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIJinferExpertsWarningComponent"), multi: false }
    ]
})
export class GeboAIJinferExpertsWarningComponent { }
