/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component } from "@angular/core";
import { ContentsAclUpdateProgress } from "@gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { CONTENTS_ACL_UPDATE_ENTITY, CONTENTS_ACL_UPDATE_MODULE, ContentsAclUpdateService } from "./contents-acl-update.service";

/**
 * The dialog that shows how the update of the access rights of the contents already
 * ingested goes. One, in the shell of the application.
 */
@Component({
    selector: "gebo-ai-contents-acl-update-component",
    templateUrl: "contents-acl-update.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: CONTENTS_ACL_UPDATE_MODULE, multi: false },
    { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName(CONTENTS_ACL_UPDATE_ENTITY) }]
})
export class GeboAIContentsAclUpdateComponent {

    constructor(public update: ContentsAclUpdateService) {
    }

    /** The data sources left to their next publication. */
    public get beingIngested(): string {
        return (this.update.progress?.dataSourcesBeingIngested ?? []).join(", ");
    }

    public get restoring(): boolean {
        return this.update.progress?.state === "RESTORING";
    }

    /** The contents treated so far, of the total. */
    public get treated(): number {
        const progress: ContentsAclUpdateProgress | undefined = this.update.progress;
        return (progress?.done ?? 0) + (progress?.failed ?? 0);
    }

    /** From 0 to 100: going back while the access rights of before are restored. */
    public get percentage(): number {
        const total = this.update.progress?.total ?? 0;
        return total > 0 ? Math.min(100, Math.floor(this.treated * 100 / total)) : 0;
    }
}
