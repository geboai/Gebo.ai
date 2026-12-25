/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, Input, ChangeDetectionStrategy } from "@angular/core";
import { GitHubAddressCheck, GUserMessage } from "@gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@gebo.ai/reusable-ui";

/**
 * What a GitHub address stands for, as the backend recognized and checked it:
 * the server, the owner, the repository and what the credentials read, with
 * the findings (errors, warnings, notes) shown in place.
 */
@Component({
    selector: "gebo-ai-github-address-check-component",
    templateUrl: "gebo-ai-github-address-check.component.html",
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIGitHubModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAIGitHubAddressCheckComponent") }
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false
})
export class GeboAIGitHubAddressCheckComponent {
    @Input() check?: GitHubAddressCheck | null;
    @Input() messages?: GUserMessage[] | null;
    @Input() checking: boolean = false;

    /** The findings to read: everything but the success summary, which the panel itself shows. */
    get findings(): GUserMessage[] {
        return (this.messages ?? []).filter(m => m.severity !== "success");
    }

    /** Whether GitHub confirmed the owner. */
    get confirmed(): boolean {
        return !!this.check?.ownerType;
    }

    severityOf(message: GUserMessage): "error" | "warn" | "info" | "success" {
        switch (message.severity) {
            case "error": return "error";
            case "warn": return "warn";
            case "success": return "success";
            default: return "info";
        }
    }
}
