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
import { ReactiveFormsModule } from "@angular/forms";
import { FieldsetModule } from "@openng/optimus-ui/fieldset";
import { GeboAIAclSettingsModule } from "../acl-settings-component/acl-settings.module";
import { GeboAIFieldTranslationContainerModule } from "../field-translation-container/field-container.module";
import { GeboAIDataSourceAclComponent } from "./data-source-acl.component";

/**
 * The access list of a data source, shown beside the one of its project: for
 * every editor of a data source, of this application and of the ones built on it.
 */
@NgModule({
    imports: [CommonModule, ReactiveFormsModule, FieldsetModule, GeboAIAclSettingsModule, GeboAIFieldTranslationContainerModule],
    declarations: [GeboAIDataSourceAclComponent],
    exports: [GeboAIDataSourceAclComponent]
})
export class GeboAIDataSourceAclModule { }
