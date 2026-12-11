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
import { RouterModule } from "@angular/router";
import { TagModule } from "@openng/optimus-ui/tag";
import { GeboAIChatSuspensionAnswerModule } from "../chat-control/chat-suspension-answer.module";
import { GeboAIFieldTranslationContainerModule } from "../field-translation-container/field-container.module";
import { GeboAIActionRequestsComponent } from "./action-requests.component";

/** The action requests of the agents, shown by the human in the loop panel and by the chat. */
@NgModule({
    imports: [CommonModule, RouterModule, TagModule, GeboAIFieldTranslationContainerModule, GeboAIChatSuspensionAnswerModule],
    declarations: [GeboAIActionRequestsComponent],
    exports: [GeboAIActionRequestsComponent]
})
export class GeboAIActionRequestsModule { }
