/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, forwardRef, Injector, ChangeDetectionStrategy, inject, InjectionToken } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { GGitHubSystem, GitHubAddressCheck, GitHubSystemsControllerService, GUserMessage, SecretInfo, SecretsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService, ToastMessageOptions } from "@openng/optimus-ui/api";
import { map, Observable, of } from "rxjs";
import { newSecretActionRequest } from "../utils/gebo-ai-create-secret-action-request-factory";

/** The GitHub system type code, also the context code of its stored credentials. */
export const GITHUB_SYSTEM_TYPE: string = "GITHUB";

/**
 * The credential kinds a GitHub system accepts besides a personal access token
 * (multi provider, each value a list): a module whose backend signs in to
 * GitHub in other ways adds them, and the "new credentials" form offers them.
 */
export const GEBO_AI_GITHUB_SECRET_TYPES = new InjectionToken<SecretInfo.SecretTypeEnum[][]>("GEBO_AI_GITHUB_SECRET_TYPES");

/** The credential kinds of a GitHub system: a token, then the ones provided, without repetitions. */
export function githubSecretTypes(provided: SecretInfo.SecretTypeEnum[][] | null | undefined): SecretInfo.SecretTypeEnum[] {
    const types: SecretInfo.SecretTypeEnum[] = [SecretInfo.SecretTypeEnum.TOKEN];
    (provided ?? []).flat().forEach(type => {
        if (type && !types.includes(type)) {
            types.push(type);
        }
    });
    return types;
}

/**
 * The REST API address of a stored system's base URI, as the backend derives it:
 * empty is github.com, a *.ghe.com address has its api. subdomain, a GitHub
 * Enterprise Server address without /api/ gets /api/v3.
 */
export function githubApiBaseUri(baseUri: string | null | undefined): string {
    let uri = (baseUri ?? "").trim().replace(/\/+$/, "");
    if (!uri) {
        return "https://api.github.com";
    }
    const match = /^(https?:\/\/)([^/]+)(.*)$/i.exec(uri);
    if (!match) {
        return uri;
    }
    const scheme = match[1].toLowerCase(), host = match[2].toLowerCase(), path = match[3];
    if (host === "github.com" || host === "www.github.com" || host === "api.github.com") {
        return "https://api.github.com";
    }
    if (host.endsWith(".ghe.com")) {
        return scheme + (host.startsWith("api.") ? host : "api." + host);
    }
    return path.includes("/api/") || path.endsWith("/api") ? scheme + host + path : scheme + host + path + "/api/v3";
}

/** One owner login per line, as the owners textarea shows them. */
export function ownersToText(owners: string[] | null | undefined): string {
    return (owners ?? []).join("\n");
}

/** The owner logins of the owners textarea, one per line, blank lines dropped. */
export function textToOwners(text: string | null | undefined): string[] {
    return (text ?? "").split("\n").map(s => s.trim()).filter(s => s.length > 0);
}

/**
 * Editor of a GitHub system: the address of the user or organization it reads
 * (on github.com, GitHub Enterprise Cloud with data residency or a GitHub
 * Enterprise Server), checked on its server when left, and the identity it
 * reads with or public access. A system without an address keeps its API
 * address and owners, listed besides the token's own account and organizations.
 */
@Component({
    selector: "gebo-ai-github-admin-component",
    templateUrl: "gebo-ai-github-system-admin.component.html",
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIGitHubModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIGitHubAdminComponent), multi: false }
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false
})
export class GeboAIGitHubAdminComponent extends BaseEntityEditingComponent<GGitHubSystem> {
    protected override entityName: string = "GGitHubSystem";

    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        creationDate: new FormControl(),
        modificationDate: new FormControl(),
        version: new FormControl(),
        contentManagementSystemType: new FormControl(),
        readonly: new FormControl(),
        baseUri: new FormControl(),
        usedCapabilities: new FormControl(),
        secretCode: new FormControl(),
        publicAccess: new FormControl(),
        address: new FormControl(),
        owners: new FormControl(),
        ownersText: new FormControl("")
    });

    public identitiesObservable: Observable<SecretInfo[]> = this.secretControllerService.getSecretsByContextCode(GITHUB_SYSTEM_TYPE);

    public newSecretAction = newSecretActionRequest(GITHUB_SYSTEM_TYPE, this.entityName, this.entity,
        githubSecretTypes(inject(GEBO_AI_GITHUB_SECRET_TYPES, { optional: true })));

    public testing: boolean = false;

    /** Read without credentials: the public repositories of the listed owners only. */
    public publicAccess: boolean = false;

    /** The system reads the one owner of its address: server and owners come from it. */
    public addressed: boolean = false;

    /** What the address stands for, as last checked, and the findings of that check. */
    public check: GitHubAddressCheck | null = null;
    public checkMessages: GUserMessage[] = [];
    public checking: boolean = false;
    private lastCheckKey: string | null = null;

    constructor(injector: Injector, geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        private githubControllerService: GitHubSystemsControllerService,
        private secretControllerService: SecretsControllerService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService?: GeboUIOutputForwardingService) {
        super(injector, geboFormGroupsService, confirmationService, geboUIActionRoutingService, outputForwardingService);
        this.manageOperationStatus = true;
        this.formGroup.controls["ownersText"].valueChanges.subscribe(text => {
            this.formGroup.controls["owners"].setValue(textToOwners(text), { emitEvent: false });
        });
        this.formGroup.controls["address"].valueChanges.subscribe(value => {
            this.addressed = !!(value ?? "").trim();
        });
        this.formGroup.controls["publicAccess"].valueChanges.subscribe(value => {
            this.publicAccess = value === true;
            if (this.publicAccess && this.formGroup.controls["secretCode"].value) {
                // public access reads without credentials: none is kept
                this.formGroup.controls["secretCode"].setValue(null);
            }
            this.doCheckAddress();
        });
        this.formGroup.controls["secretCode"].valueChanges.subscribe(() => this.doCheckAddress());
        this.formGroup.controls["contentManagementSystemType"].valueChanges.subscribe(x => {
            if (x !== GITHUB_SYSTEM_TYPE) {
                this.formGroup.controls["contentManagementSystemType"].setValue(GITHUB_SYSTEM_TYPE);
            }
        });
    }

    protected override onNewData(actualValue: GGitHubSystem): void {
        this.publicAccess = actualValue?.publicAccess === true;
        this.addressed = !!actualValue?.address;
        this.formGroup.controls["contentManagementSystemType"].setValue(GITHUB_SYSTEM_TYPE);
        this.formGroup.controls["ownersText"].setValue(ownersToText(actualValue?.owners));
    }

    protected override onLoadedPersistentData(actualValue: GGitHubSystem): void {
        this.publicAccess = actualValue?.publicAccess === true;
        this.addressed = !!actualValue?.address;
        this.formGroup.controls["ownersText"].setValue(ownersToText(actualValue?.owners));
    }

    /** The system as the backend knows it: the owners list, without the textarea that edits it. */
    private toSystem(value: any): GGitHubSystem {
        const { ownersText, ...system } = value ?? {};
        return { ...system, owners: textToOwners(ownersText), contentManagementSystemType: GITHUB_SYSTEM_TYPE } as GGitHubSystem;
    }

    /**
     * Checks the address on its server with the access chosen so far: when the
     * address is left and when the access or the identity change. The same
     * inputs are not checked twice in a row.
     */
    doCheckAddress(): void {
        const value = this.formGroup.getRawValue();
        const address = (value.address ?? "").trim();
        if (!address) {
            this.check = null;
            this.checkMessages = [];
            this.lastCheckKey = null;
            return;
        }
        const request = {
            address: address,
            publicAccess: this.publicAccess ? true : undefined,
            secretCode: !this.publicAccess && value.secretCode ? value.secretCode : undefined,
            systemCode: value.code ? value.code : undefined
        };
        const key = JSON.stringify(request);
        if (key === this.lastCheckKey) {
            return;
        }
        this.lastCheckKey = key;
        this.checking = true;
        this.githubControllerService.checkGitHubAddress(request).subscribe({
            next: (status) => {
                this.check = status.result ?? null;
                this.checkMessages = (status.messages ?? []) as GUserMessage[];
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

    /** Checks the address and the token against the GitHub server, without saving. */
    doTest(): void {
        const value: GGitHubSystem = this.toSystem(this.formGroup.value);
        this.testing = true;
        this.githubControllerService.testGitHubSystem(value).subscribe({
            next: (status) => {
                this.userMessages = status.messages as ToastMessageOptions[];
            },
            error: () => {
                this.testing = false;
            },
            complete: () => {
                this.testing = false;
            }
        });
    }

    override findByCode(code: string): Observable<GGitHubSystem | null> {
        return this.githubControllerService.findGitHubSystemByCode(code);
    }

    override save(value: GGitHubSystem): Observable<GGitHubSystem> {
        return this.githubControllerService.updateGitHubSystem(this.toSystem(value)).pipe(map(r => {
            this.updateLastOperationStatus(r);
            return r.result ? r.result : {} as GGitHubSystem;
        }));
    }

    override insert(value: GGitHubSystem): Observable<GGitHubSystem> {
        return this.githubControllerService.insertGitHubSystem(this.toSystem(value)).pipe(map(r => {
            this.updateLastOperationStatus(r);
            return r.result ? r.result : {} as GGitHubSystem;
        }));
    }

    override delete(value: GGitHubSystem): Observable<boolean> {
        return this.githubControllerService.deleteGitHubSystem(this.toSystem(value)).pipe(map(() => true));
    }

    override canBeDeleted(value: GGitHubSystem): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }
}
