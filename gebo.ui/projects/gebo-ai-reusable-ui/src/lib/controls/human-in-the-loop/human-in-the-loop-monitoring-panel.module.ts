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
import { FormsModule } from "@angular/forms";
import { RouterModule } from "@angular/router";
import { BlockUIModule } from "@openng/optimus-ui/blockui";
import { ButtonModule } from "@openng/optimus-ui/button";
import { CheckboxModule } from "@openng/optimus-ui/checkbox";
import { MessageModule } from "@openng/optimus-ui/message";
import { TagModule } from "@openng/optimus-ui/tag";
import { GeboAIChatSuspensionAnswerModule } from "../chat-control/chat-suspension-answer.module";
import { GeboAIFieldTranslationContainerModule } from "../field-translation-container/field-container.module";
import { GeboAIActionRequestsModule } from "./action-requests.module";
import { GeboAIHumanInTheLoopTemplateDirective } from "./human-in-the-loop-extensions";
import { GeboAIHumanInTheLoopMonitoringPanelComponent } from "./human-in-the-loop-monitoring-panel.component";
import { GeboAIHumanInTheLoopSlotComponent } from "./human-in-the-loop-slot.component";

/**
 * The panel of what waits for a human in the loop, to embed anywhere: the
 * administrators' page sets {@code administrator}. No routes: the user's page is
 * {@code GeboAIHumanInTheLoopPersonalPageModule}, the administrators' one is in the
 * administration library.
 */
@NgModule({
    imports: [CommonModule, FormsModule, RouterModule, BlockUIModule, ButtonModule, CheckboxModule, MessageModule, TagModule,
        GeboAIFieldTranslationContainerModule, GeboAIChatSuspensionAnswerModule, GeboAIActionRequestsModule],
    declarations: [GeboAIHumanInTheLoopMonitoringPanelComponent, GeboAIHumanInTheLoopSlotComponent, GeboAIHumanInTheLoopTemplateDirective],
    exports: [GeboAIHumanInTheLoopMonitoringPanelComponent, GeboAIHumanInTheLoopTemplateDirective]
})
export class GeboAIHumanInTheLoopMonitoringPanelModule { }
