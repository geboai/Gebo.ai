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
import { FormsModule, ReactiveFormsModule } from "@angular/forms";
import { ButtonModule } from "@openng/optimus-ui/button";
import { CheckboxModule } from "@openng/optimus-ui/checkbox";
import { SelectModule } from "@openng/optimus-ui/select";
import { TableModule } from "@openng/optimus-ui/table";
import { TagModule } from "@openng/optimus-ui/tag";
import { GeboAIFieldTranslationContainerModule } from "../field-translation-container/field-container.module";
import { GeboAIAclSettingsComponent } from "./acl-settings.component";

@NgModule({
    imports: [CommonModule, ReactiveFormsModule, FormsModule, ButtonModule, CheckboxModule, SelectModule, TableModule, TagModule, GeboAIFieldTranslationContainerModule],
    declarations: [GeboAIAclSettingsComponent],
    exports: [GeboAIAclSettingsComponent]
})
export class GeboAIAclSettingsModule { }
