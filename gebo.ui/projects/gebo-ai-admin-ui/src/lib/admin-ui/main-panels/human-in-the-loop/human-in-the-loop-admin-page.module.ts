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
import { GeboAIFieldTranslationContainerModule, GeboAIHumanInTheLoopMonitoringPanelModule } from "@Gebo.ai/reusable-ui";
import { PanelModule } from "@openng/optimus-ui/panel";
import { GeboAIHumanInTheLoopAdminPageComponent } from "./human-in-the-loop-admin-page.component";

const routes: Routes = [{ path: "", component: GeboAIHumanInTheLoopAdminPageComponent, pathMatch: "full" }];

/** The administrators' page of the human in the loop requests, to load as the children of a route. */
@NgModule({
    imports: [CommonModule, RouterModule.forChild(routes), PanelModule, GeboAIFieldTranslationContainerModule, GeboAIHumanInTheLoopMonitoringPanelModule],
    declarations: [GeboAIHumanInTheLoopAdminPageComponent],
    exports: [GeboAIHumanInTheLoopAdminPageComponent]
})
export class GeboAIHumanInTheLoopAdminPageModule { }
