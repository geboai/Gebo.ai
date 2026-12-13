/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, EventEmitter, Output, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup, Validators } from "@angular/forms";
import { FastGitHubSystemInsertRequest, GGitHubSystem, GitHubSystemsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { ToastMessageOptions } from "@openng/optimus-ui/api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";
import { textToOwners } from "./gebo-ai-github-system-admin.component";

/**
 * Fast setup of a GitHub system: github.com or an Enterprise Server, a
 * description, a personal access token (stored as a secret and checked against
 * the server before the system is saved) and the owners to list besides the
 * token's own ones.
 */
@Component({
    selector: "gebo-ai-github-system-fast-component",
    templateUrl: "gebo-ai-github-system-fast.component.html",
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIGitHubModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAIGitHubSystemFastComponent") }
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false
})
export class GeboAIGitHubSystemFastComponent {
    public loading: boolean = false;

    public formGroup: FormGroup = new FormGroup({
        description: new FormControl("GitHub system", [Validators.required]),
        baseUri: new FormControl(""),
        token: new FormControl("", [Validators.required]),
        ownersText: new FormControl(""),
        publicAccess: new FormControl(false)
    });

    /** Read without credentials: no token, the listed owners required instead. */
    public publicAccess: boolean = false;

    userMessages: ToastMessageOptions[] = [];

    @Output() newGitHubSystemEvent: EventEmitter<GGitHubSystem> = new EventEmitter();
    @Output() cancelAction: EventEmitter<boolean> = new EventEmitter();

    constructor(private githubSystemsService: GitHubSystemsControllerService) {
        this.formGroup.controls["publicAccess"].valueChanges.subscribe(value => {
            this.publicAccess = value === true;
            const token = this.formGroup.controls["token"];
            const owners = this.formGroup.controls["ownersText"];
            token.setValidators(this.publicAccess ? [] : [Validators.required]);
            owners.setValidators(this.publicAccess ? [Validators.required] : []);
            if (this.publicAccess) {
                token.setValue("");
            }
            token.updateValueAndValidity();
            owners.updateValueAndValidity();
        });
    }

    doInsert(): void {
        const value = this.formGroup.value;
        const data: FastGitHubSystemInsertRequest = {
            description: value.description,
            baseUri: value.baseUri ? value.baseUri : undefined,
            token: this.publicAccess ? undefined : value.token,
            owners: textToOwners(value.ownersText),
            publicAccess: this.publicAccess ? true : undefined
        };
        this.loading = true;
        this.githubSystemsService.fastGitHubConfig(data).subscribe({
            next: (result) => {
                this.userMessages = result.messages as ToastMessageOptions[];
                if (result.result && result.hasErrorMessages !== true) {
                    this.newGitHubSystemEvent.emit(result.result);
                }
            },
            error: () => {
                this.loading = false;
            },
            complete: () => {
                this.loading = false;
            }
        });
    }
}
