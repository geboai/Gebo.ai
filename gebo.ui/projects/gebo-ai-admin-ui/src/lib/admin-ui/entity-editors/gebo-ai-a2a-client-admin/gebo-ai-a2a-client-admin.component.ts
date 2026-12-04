/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, forwardRef, Injector, OnInit, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup, ValidatorFn, Validators } from "@angular/forms";
import { A2AClientConfigControllerService, A2ARemoteAgentConfig, A2ARemoteSkill, SecretInfo, SecretsControllerService, UsersAdminControllerService, UserInfos, UsersGroup } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { Observable, of } from "rxjs";
import { map } from "rxjs/operators";
import { newSecretActionRequest } from "../utils/gebo-ai-create-secret-action-request-factory";

/**
 * Editor for a registered external A2A agent (the "import" side): connection,
 * transport, outbound authentication, and the skills discovered from the remote
 * Agent Card via testAndDiscovery. Mirrors the MCP client admin editor.
 */
@Component({
    selector: "gebo-ai-a2a-client-admin-component",
    templateUrl: "gebo-ai-a2a-client-admin.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIA2AClientAdminModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIA2AClientAdminComponent), multi: false }
    ]
})
export class GeboAIA2AClientAdminComponent extends BaseEntityEditingComponent<A2ARemoteAgentConfig> implements OnInit {
    protected override entityName: string = "A2ARemoteAgentConfig";

    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        userModified: new FormControl(),
        userCreated: new FormControl(),
        dateModified: new FormControl(),
        dateCreated: new FormControl(),
        agentCardUrl: new FormControl('', Validators.required),
        rpcEndpoint: new FormControl(''),
        transportType: new FormControl('JSONRPC', Validators.required),
        authMode: new FormControl('NONE', Validators.required),
        // enabled (and required) only in the API key mode: a disabled control is not saved
        secretCode: new FormControl({ value: null, disabled: true }),
        // no field: kept so that a stored legacy OAuth2 client-credentials mode is saved back as it was
        oauth2AuthenticatorCode: new FormControl(),
        exportingPrefix: new FormControl('a2a-', Validators.required),
        enabled: new FormControl(false),
        accessibleGroups: new FormControl(),
        accessibleUsers: new FormControl(),
        accessibleToAll: new FormControl(true),
        aclAliases: new FormControl(),
        skills: new FormControl([])
    });

    /** The client speaks JSON-RPC only: REST and gRPC are refused by the backend until wired. */
    public transportTypes = [
        { label: 'JSON-RPC', value: 'JSONRPC' }
    ];

    /** The modes offered. A stored static bearer token opens as an API key: the two send the secret the same way. */
    private offeredAuthModes = [
        { label: 'None', value: 'NONE' },
        { label: 'API Key', value: 'API_KEY' }
    ];
    /** The modes no longer offered, by the label a record still holding one shows. */
    private legacyAuthModeLabels: { [mode: string]: string } = {
        OAUTH2_CLIENT_CREDENTIALS: 'OAuth2 Client Credentials',
        OAUTH2_AUTHORIZATION_CODE_PER_USER: 'OAuth2 Authorization Code per User',
        USER_TOKEN_RELAY: 'User Token Relay',
        TOKEN_EXCHANGE: 'Token Exchange'
    };
    /** The modes offered, plus the stored one when it is no longer offered. */
    public authModes = [...this.offeredAuthModes];

    private actualIdentityContext: string = "a2a-client";
    /** The stored secret that is not among the ones offered, if any: offered by itself and kept until another is chosen. */
    public goneSecretCode?: string;
    /** The tokens of the A2A agents, plus the stored secret when it is not among them. */
    identitiesObservable: Observable<SecretInfo[]> = this.identities();
    public newSecretAction = newSecretActionRequest(this.actualIdentityContext, this.entityName, this.entity, [SecretInfo.SecretTypeEnum.TOKEN]);

    public users: UserInfos[] = [];
    public groups: UsersGroup[] = [];
    public skills: A2ARemoteSkill[] = [];
    public readonly: boolean = false;

    // Auth-mode helpers driving the conditional credential UI.
    get authModeValue(): string { return this.formGroup.get('authMode')?.value; }
    /** The mode that sends a stored secret: the secret is required. */
    get isApiKeyMode(): boolean {
        return this.authModeValue === 'API_KEY';
    }
    /** A stored mode that is no longer offered: kept, with its OAuth2 configuration, until another one is chosen. */
    get isLegacyAuthMode(): boolean {
        return !!this.authModeValue && !this.offeredAuthModes.find(x => x.value === this.authModeValue);
    }

    constructor(
        injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        private service: A2AClientConfigControllerService,
        private secretControllerService: SecretsControllerService,
        private userAdminControllerService: UsersAdminControllerService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService?: GeboUIOutputForwardingService
    ) {
        super(injector, geboFormGroupsService, confirmationService, geboUIActionRoutingService, outputForwardingService);
        this.manageOperationStatus = true;

        this.formGroup.controls["authMode"].valueChanges.subscribe(() => this.alignSecretControl());
    }

    override ngOnInit(): void {
        super.ngOnInit();
        this.userAdminControllerService.getAllUsers().subscribe(u => this.users = u || []);
        this.userAdminControllerService.getAllGroups().subscribe(g => this.groups = g || []);
    }

    override onLoadedPersistentData(actualValue: A2ARemoteAgentConfig): void {
        this.skills = actualValue.skills || [];
        this.formGroup.patchValue({ skills: this.skills }, { emitEvent: false });
        this.alignToStoredRecord(actualValue);
    }

    override onNewData(actualValue: A2ARemoteAgentConfig): void {
        this.skills = actualValue.skills || [];
        this.formGroup.patchValue({ skills: this.skills }, { emitEvent: false });
        this.alignToStoredRecord(actualValue);
    }

    /**
     * A stored static bearer token becomes an API key, which sends the secret the same way; the modes
     * offered get the stored one when it is no longer offered, the secret field follows the mode, and
     * the secrets are listed again so that a stored secret not among them is told apart.
     */
    private alignToStoredRecord(actualValue: A2ARemoteAgentConfig): void {
        if (actualValue.authMode === 'STATIC_BEARER_TOKEN') {
            this.formGroup.controls["authMode"].setValue('API_KEY');
        }
        const stored = this.authModeValue;
        this.authModes = stored && !this.offeredAuthModes.find(x => x.value === stored)
            ? [...this.offeredAuthModes, { label: this.legacyAuthModeLabels[stored] || stored, value: stored }]
            : [...this.offeredAuthModes];
        this.alignSecretControl();
        this.identitiesObservable = this.identities();
    }

    /**
     * Required, as a validator of its own rather than Validators.required: the field reads that one once,
     * when it is built, for its mark, while here the mark follows the mode through [required].
     */
    private secretRequired: ValidatorFn = control => Validators.required(control);

    /** The secret is enabled and required in the API key mode, disabled (so not saved) in every other. */
    private alignSecretControl(): void {
        const secret = this.formGroup.controls["secretCode"];
        if (this.isApiKeyMode) {
            secret.setValidators(this.secretRequired);
            secret.enable({ emitEvent: false });
        } else {
            secret.clearValidators();
            secret.disable({ emitEvent: false });
        }
        secret.updateValueAndValidity({ emitEvent: false });
        this.formGroup.updateValueAndValidity({ emitEvent: false });
    }

    /** A mode the administrator picks is an offered one, which uses no OAuth2 configuration: the stored one is dropped. */
    public onAuthModeChosen(mode: string): void {
        if (this.offeredAuthModes.find(x => x.value === mode)) {
            this.formGroup.controls["oauth2AuthenticatorCode"].setValue(null);
        }
    }

    /** The tokens of the A2A agents, plus the stored secret when it is not among them, shown by its description when it is known here. */
    private identities(): Observable<SecretInfo[]> {
        return this.secretControllerService.getSecretsByContextCode(this.actualIdentityContext).pipe(map(secrets => {
            const offered = (secrets || []).filter(x => x.secretType === SecretInfo.SecretTypeEnum.TOKEN);
            const stored: string | undefined = this.formGroup.controls["secretCode"].value || undefined;
            this.goneSecretCode = stored && !offered.find(x => x.code === stored) ? stored : undefined;
            if (!this.goneSecretCode) {
                return offered;
            }
            const other = (secrets || []).find(x => x.code === stored);
            return [...offered, { code: this.goneSecretCode, description: other?.description || this.goneSecretCode }];
        }));
    }

    /** Fetches the remote Agent Card and reconciles the discovered skills. */
    public testAndDiscoveryConnection(): void {
        const config: A2ARemoteAgentConfig = { ...this.entity, ...this.formGroup.value };
        this.loadingRelatedBackend = true;
        this.service.testAndDiscoveryA2AClientConfig(config).subscribe({
            next: (status) => {
                this.updateLastOperationStatus(status);
                if (status && status.hasErrorMessages !== true && status.result) {
                    this.skills = status.result.skills || [];
                    this.formGroup.patchValue({ skills: this.skills });
                    this.formGroup.markAsDirty();
                    // after what the backend said (where the API key goes, as the agent card declares), which must not be hidden
                    this.userMessages = [...(this.userMessages || []), {
                        severity: "success",
                        summary: "Connected",
                        detail: "A2A agent reachable. Discovered " + this.skills.length + " skill(s)."
                    }];
                }
            },
            error: () => { this.loadingRelatedBackend = false; },
            complete: () => { this.loadingRelatedBackend = false; }
        });
    }

    /**
     * Reads the remote Agent Card again: the calls use it at once instead of the one they hold,
     * and its skills are reconciled as by the test. The backend says what the calls now use.
     */
    public refreshAgentCard(): void {
        const config: A2ARemoteAgentConfig = { ...this.entity, ...this.formGroup.value };
        this.loadingRelatedBackend = true;
        this.service.refreshAgentCardA2AClientConfig(config).subscribe({
            next: (status) => {
                this.updateLastOperationStatus(status);
                if (status && status.hasErrorMessages !== true && status.result) {
                    this.skills = status.result.skills || [];
                    this.formGroup.patchValue({ skills: this.skills });
                    this.formGroup.markAsDirty();
                }
            },
            error: () => { this.loadingRelatedBackend = false; },
            complete: () => { this.loadingRelatedBackend = false; }
        });
    }

    override findByCode(code: string): Observable<A2ARemoteAgentConfig | null> {
        return this.service.findByCodeA2AClientConfig(code).pipe(map(r => r.result || null));
    }

    override save(value: any): Observable<A2ARemoteAgentConfig> {
        return this.service.updateA2AClientConfig(value).pipe(map(r => {
            this.updateLastOperationStatus(r);
            return r.result ? r.result : value;
        }));
    }

    override insert(value: any): Observable<A2ARemoteAgentConfig> {
        return this.service.insertA2AClientConfig(value).pipe(map(r => {
            this.updateLastOperationStatus(r);
            return r.result ? r.result : value;
        }));
    }

    override delete(value: A2ARemoteAgentConfig): Observable<boolean> {
        return this.service.deleteA2AClientConfig(value).pipe(map(r => {
            this.assignBackendMessages(r.messages);
            return true;
        }));
    }

    override canBeDeleted(value: A2ARemoteAgentConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }
}
