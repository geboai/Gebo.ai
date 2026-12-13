/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, EventEmitter, Output, ChangeDetectionStrategy, inject } from "@angular/core";
import { AbstractControl, FormControl, FormGroup, ValidationErrors, Validators } from "@angular/forms";
import { FastGitHubSystemInsertRequest, GGitHubSystem, GitHubAddressCheck, GitHubAddressCheckRequest, GitHubSystemsControllerService, GUserMessage, SecretInfo, SecretsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { ToastMessageOptions } from "@openng/optimus-ui/api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";
import { Observable } from "rxjs";
import { GEBO_AI_GITHUB_SECRET_TYPES, githubSecretTypes, GITHUB_SYSTEM_TYPE } from "./gebo-ai-github-system-admin.component";
import { newSecretActionRequest } from "../utils/gebo-ai-create-secret-action-request-factory";

/** With credentials, a typed token or a chosen identity is needed. */
function credentialsGiven(group: AbstractControl): ValidationErrors | null {
    const value = group.value ?? {};
    if (value.publicAccess === true) {
        return null;
    }
    const token = (value.token ?? "").trim();
    const identity = (value.secretCode ?? "").trim();
    return token.length > 0 || identity.length > 0 ? null : { credentials: true };
}

/**
 * Fast setup of a GitHub system from the address of the user or organization
 * it reads (github.com, GitHub Enterprise Cloud with data residency or a GitHub
 * Enterprise Server): public access, or credentials typed here (a personal
 * access token, stored as a secret) or chosen among the stored identities.
 * The address is recognized and checked on its server as soon as it is left,
 * and again with the credentials once they are given.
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
        publicAccess: new FormControl(false),
        address: new FormControl("", [Validators.required]),
        token: new FormControl(""),
        secretCode: new FormControl(null)
    }, { validators: credentialsGiven });

    /** Read without credentials: the public repositories of the owner only. */
    public publicAccess: boolean = false;

    /** What the address stands for, as last checked, and the findings of that check. */
    public check: GitHubAddressCheck | null = null;
    public checkMessages: GUserMessage[] = [];
    public checking: boolean = false;
    private lastCheckKey: string | null = null;

    userMessages: ToastMessageOptions[] = [];

    public identitiesObservable: Observable<SecretInfo[]>;
    public newSecretAction = newSecretActionRequest(GITHUB_SYSTEM_TYPE, "GeboAIGitHubSystemFastComponent", {},
        githubSecretTypes(inject(GEBO_AI_GITHUB_SECRET_TYPES, { optional: true })));

    @Output() newGitHubSystemEvent: EventEmitter<GGitHubSystem> = new EventEmitter();
    @Output() cancelAction: EventEmitter<boolean> = new EventEmitter();

    constructor(private githubSystemsService: GitHubSystemsControllerService, secretsService: SecretsControllerService) {
        this.identitiesObservable = secretsService.getSecretsByContextCode(GITHUB_SYSTEM_TYPE);
        this.formGroup.controls["publicAccess"].valueChanges.subscribe(value => {
            this.publicAccess = value === true;
            if (this.publicAccess) {
                this.formGroup.controls["token"].setValue("", { emitEvent: false });
                this.formGroup.controls["secretCode"].setValue(null, { emitEvent: false });
            }
            this.doCheck();
        });
        this.formGroup.controls["secretCode"].valueChanges.subscribe(() => this.doCheck());
    }

    /**
     * Checks the address with what is given so far: called when the address or
     * the token are left, and when the access or the identity change. The same
     * inputs are not checked twice in a row.
     */
    doCheck(): void {
        const value = this.formGroup.getRawValue();
        const address = (value.address ?? "").trim();
        if (!address) {
            this.check = null;
            this.checkMessages = [];
            this.lastCheckKey = null;
            return;
        }
        const request: GitHubAddressCheckRequest = {
            address: address,
            publicAccess: this.publicAccess ? true : undefined,
            token: !this.publicAccess && value.token ? value.token : undefined,
            secretCode: !this.publicAccess && value.secretCode ? value.secretCode : undefined
        };
        const key = JSON.stringify(request);
        if (key === this.lastCheckKey) {
            return;
        }
        this.lastCheckKey = key;
        this.checking = true;
        this.githubSystemsService.checkGitHubAddress(request).subscribe({
            next: (status) => {
                this.check = status.result ?? null;
                this.checkMessages = (status.messages ?? []) as GUserMessage[];
                const description = this.formGroup.controls["description"];
                if (this.check?.owner && !description.dirty) {
                    description.setValue("GitHub " + this.check.owner);
                }
            },
            error: () => {
                this.checking = false;
                this.lastCheckKey = null;
            },
            complete: () => {
                this.checking = false;
            }
        });
    }

    doInsert(): void {
        const value = this.formGroup.getRawValue();
        const data: FastGitHubSystemInsertRequest = {
            description: value.description,
            address: (value.address ?? "").trim(),
            publicAccess: this.publicAccess ? true : undefined,
            token: !this.publicAccess && value.token ? value.token : undefined,
            secretCode: !this.publicAccess && !value.token && value.secretCode ? value.secretCode : undefined
        };
        this.loading = true;
        this.githubSystemsService.fastGitHubConfig(data).subscribe({
            next: (result) => {
                this.userMessages = result.messages as ToastMessageOptions[];
                if (result.hasErrorMessages === true) {
                    this.checkMessages = (result.messages ?? []) as GUserMessage[];
                } else if (result.result) {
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
