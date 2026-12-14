/*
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
import { ButtonModule } from "@openng/optimus-ui/button";
import { PanelModule } from "@openng/optimus-ui/panel";
import { TagModule } from "@openng/optimus-ui/tag";
import { GeboAIHumanInTheLoopMonitoringPanelModule } from "../controls/human-in-the-loop/human-in-the-loop-monitoring-panel.module";
import { GeboAIFieldTranslationContainerModule } from "../controls/field-translation-container/field-container.module";
import { GeboAINotificationsPageComponent } from "./notifications-page.component";

const routes: Routes = [{ path: "", component: GeboAINotificationsPageComponent, pathMatch: "full" }];

/** The user's notifications: an application lazy-loads it (at {@code ui/notifications}). */
@NgModule({
    imports: [CommonModule, RouterModule.forChild(routes), PanelModule, ButtonModule, TagModule,
        GeboAIFieldTranslationContainerModule, GeboAIHumanInTheLoopMonitoringPanelModule],
    declarations: [GeboAINotificationsPageComponent],
    exports: [GeboAINotificationsPageComponent]
})
export class GeboAINotificationsPageModule { }
