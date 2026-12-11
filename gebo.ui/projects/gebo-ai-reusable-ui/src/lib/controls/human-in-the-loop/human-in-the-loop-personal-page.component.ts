/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, ChangeDetectionStrategy } from "@angular/core";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";

/**
 * The user's page of the human in the loop requests: what waits for their answer, and
 * their own runs of agents that wait for somebody's.
 */
@Component({
    selector: "gebo-ai-human-in-the-loop-personal-page",
    templateUrl: "human-in-the-loop-personal-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIHumanInTheLoopPersonalPageModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIHumanInTheLoopPersonalPageComponent"), multi: false }]
})
export class GeboAIHumanInTheLoopPersonalPageComponent {
}
