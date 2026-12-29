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
import { GeboAIFieldTranslationContainerModule } from "@gebo.ai/reusable-ui";
import { ButtonModule } from "@openng/optimus-ui/button";
import { MessageModule } from "@openng/optimus-ui/message";
import { GeboAIConfigMonsterComponent } from "./config-monster.component";
import { GEBO_AI_CONFIG_MONSTER_PIPELINE_PARAM } from "./config-monster-menu";

// the page of every assistant, and the page of one (ui/config-monster/<pipelineId>), the menu's
const routes: Routes = [
    { path: "", component: GeboAIConfigMonsterComponent, pathMatch: "full" },
    { path: ":" + GEBO_AI_CONFIG_MONSTER_PIPELINE_PARAM, component: GeboAIConfigMonsterComponent }
];

/**
 * The administrators' page of the config monster, to load as the children of a route. The
 * conversations are in the dock of the shell (GeboAIConfigMonsterDockComponent, provided by
 * GeboAiAdminModule.forRoot()): the page chooses among them.
 */
@NgModule({
    imports: [CommonModule, RouterModule.forChild(routes), ButtonModule, MessageModule, GeboAIFieldTranslationContainerModule],
    declarations: [GeboAIConfigMonsterComponent],
    exports: [GeboAIConfigMonsterComponent]
})
export class GeboAIConfigMonsterModule { }
