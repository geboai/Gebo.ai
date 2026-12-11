/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { CommonModule } from "@angular/common";
import { NgModule } from "@angular/core";
import { RouterModule, Routes } from "@angular/router";
import { PanelModule } from "@openng/optimus-ui/panel";
import { GeboAIFieldTranslationContainerModule } from "../field-translation-container/field-container.module";
import { GeboAIHumanInTheLoopMonitoringPanelModule } from "./human-in-the-loop-monitoring-panel.module";
import { GeboAIHumanInTheLoopPersonalPageComponent } from "./human-in-the-loop-personal-page.component";

/** The user's page: the panel of their own human in the loop requests. */
const routes: Routes = [{ path: "", component: GeboAIHumanInTheLoopPersonalPageComponent, pathMatch: "full" }];

/**
 * The user's page of the human in the loop requests: an application lazy-loads it (at
 * {@code ui/human-in-the-loop}). The panel alone is in
 * {@link GeboAIHumanInTheLoopMonitoringPanelModule}.
 */
@NgModule({
    imports: [CommonModule, RouterModule.forChild(routes), PanelModule, GeboAIFieldTranslationContainerModule,
        GeboAIHumanInTheLoopMonitoringPanelModule],
    declarations: [GeboAIHumanInTheLoopPersonalPageComponent],
    exports: [GeboAIHumanInTheLoopPersonalPageComponent]
})
export class GeboAIHumanInTheLoopPersonalPageModule { }
