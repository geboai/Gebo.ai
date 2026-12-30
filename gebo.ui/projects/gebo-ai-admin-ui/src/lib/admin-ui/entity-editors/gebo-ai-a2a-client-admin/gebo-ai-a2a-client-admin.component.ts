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
import { A2AClientConfigControllerService, A2ARemoteAgentConfig, A2ARemoteSkill, OAuth2AdminControllerService, OperationStatusA2ARemoteAgentConfig, SecretInfo, SecretsControllerService, UsersAdminControllerService, UserInfos, UsersGroup } from "@gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GeboActionType, GeboAITranslationService, GeboFormGroupsService, GeboUIActionRequest, GeboUIActionRoutingService, GeboUIOutputForwardingService, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@gebo.ai/reusable-ui";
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
        // a field in the single sign-on mode, when the agent has an authorization server of its own; with no field
        // it is kept so that a stored legacy OAuth2 client-credentials mode is saved back as it was
        oauth2AuthenticatorCode: new FormControl(),
        // the single sign-on of the person: the login configuration, the scopes, and what the check finds
        oauth2LoginConfigurationCode: new FormControl(),
        oauth2Scopes: new FormControl(),
        oauth2AuthorizationServer: new FormControl(),
        oauth2Resource: new FormControl(),
        oauth2SeparateAuthorizationServer: new FormControl(),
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
        { label: 'API Key', value: 'API_KEY' },
        { label: 'Single sign-on of the person', value: 'IDENTITY_ASSERTION_GRANT' }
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
    /** The mode where each person reaches the agent with a token issued in their own name. */
    get isSingleSignOnMode(): boolean {
        return this.authModeValue === 'IDENTITY_ASSERTION_GRANT';
    }
    /**
     * The client Gebo.ai has at the agent's authorization server is shown when the connectivity check found
     * that the agent has an authorization server of its own, and for an agent that already names one.
     * With one identity provider for both sides the client of the login configuration is the client.
     */
    get showAgentClient(): boolean {
        return this.formGroup.controls["oauth2SeparateAuthorizationServer"].value === true
            || !!this.formGroup.controls["oauth2AuthenticatorCode"].value;
    }
    /** A stored mode that is no longer offered: kept, with its OAuth2 configuration, until another one is chosen. */
    get isLegacyAuthMode(): boolean {
        return !!this.authModeValue && !this.offeredAuthModes.find(x => x.value === this.authModeValue);
    }

    /** The login configurations, as the user editor offers them. */
    public loginConfigurationsData: { code?: string; description?: string }[] = [];
    /** The OAuth2 configurations of purpose Integration client: the clients registered at other authorization servers. */
    public agentClientConfigurationsData: { code?: string; description?: string }[] = [];
    /** A new OAuth2 configuration, opened as an integration client. */
    public newAgentClientAction: GeboUIActionRequest = {
        actionType: GeboActionType.NEW,
        contextType: this.entityName,
        context: this.entity as any,
        targetType: "Oauth2ProviderRegistration",
        target: { configurationType: "INTEGRATION" } as any
    };

    constructor(
        injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        private service: A2AClientConfigControllerService,
        private secretControllerService: SecretsControllerService,
        private userAdminControllerService: UsersAdminControllerService,
        private oauth2AdminControllerService: OAuth2AdminControllerService,
        private translationService: GeboAITranslationService,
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
        const named = (x: { registrationId: string, description?: string }) => {
            return { code: x.registrationId, description: x.description ? x.description + " (" + x.registrationId + ")" : x.registrationId };
        };
        this.oauth2AdminControllerService.getOauth2LoginConfigurations().subscribe(configurations => {
            this.loginConfigurationsData = (configurations ?? []).map(named);
        });
        this.oauth2AdminControllerService.getOauth2Configurations().subscribe(configurations => {
            this.agentClientConfigurationsData = (configurations ?? []).filter(x => x.configurationType === "INTEGRATION").map(named);
        });
        // the mode whose name is a sentence is shown in the language of the UI
        this.translationService.translateMenuItems("GeboAIA2AClientAdminModule", this.entityName,
            [{ id: "SingleSignOnAuthModeOption", label: "Single sign-on of the person" }]).subscribe(translated => {
                const label = translated?.find(x => x.id === "SingleSignOnAuthModeOption")?.label;
                const offered = this.offeredAuthModes.find(x => x.value === 'IDENTITY_ASSERTION_GRANT');
                if (label && offered) {
                    offered.label = label;
                    this.authModes = this.authModes.map(x => x.value === offered.value ? { ...offered } : x);
                }
            });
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
        // the single sign-on mode needs its login configuration; with no other client chosen, the client of
        // the login configuration asks the token of the agent too
        const login = this.formGroup.controls["oauth2LoginConfigurationCode"];
        if (this.isSingleSignOnMode) {
            login.setValidators(this.secretRequired);
        } else {
            login.clearValidators();
        }
        login.updateValueAndValidity({ emitEvent: false });
        this.formGroup.updateValueAndValidity({ emitEvent: false });
    }

    /**
     * A mode the administrator picks is an offered one. None and API Key use no OAuth2 configuration:
     * the stored ones are dropped, with what a check found for them. The single sign-on of the person
     * keeps them.
     */
    public onAuthModeChosen(mode: string): void {
        if (mode !== 'IDENTITY_ASSERTION_GRANT' && this.offeredAuthModes.find(x => x.value === mode)) {
            ["oauth2AuthenticatorCode", "oauth2LoginConfigurationCode", "oauth2Scopes", "oauth2AuthorizationServer",
                "oauth2Resource", "oauth2SeparateAuthorizationServer"].forEach(name => this.formGroup.controls[name].setValue(null));
        }
    }

    /**
     * What a check answered is taken into the form: the skills, and in the single sign-on mode what the
     * check found of the agent and of its authorization server, which is saved with the agent.
     * @returns whether the backend said that the agent was reached
     */
    private applyCheck(status: OperationStatusA2ARemoteAgentConfig): boolean {
        if (this.isSingleSignOnMode && status?.result?.oauth2SeparateAuthorizationServer === true) {
            // the agent has an authorization server of its own: the client Gebo.ai has there is shown,
            // also when the steps after the discovery did not go through
            this.formGroup.patchValue({ oauth2SeparateAuthorizationServer: true });
        }
        if (!status || status.hasErrorMessages === true || !status.result) {
            return false;
        }
        const res = status.result;
        this.skills = res.skills || [];
        this.formGroup.patchValue({ skills: this.skills });
        if (this.isSingleSignOnMode) {
            this.formGroup.patchValue({
                oauth2AuthorizationServer: res.oauth2AuthorizationServer ?? null,
                oauth2Resource: res.oauth2Resource ?? null,
                oauth2SeparateAuthorizationServer: res.oauth2SeparateAuthorizationServer ?? null,
                oauth2Scopes: res.oauth2Scopes ?? null
            });
        }
        this.formGroup.markAsDirty();
        // in the single sign-on mode the agent is reached only when who checks is signed in through the
        // login configuration: the backend says so with its own success message
        return !this.isSingleSignOnMode || (status.messages || []).some(x => x.severity === "success");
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
                if (this.applyCheck(status)) {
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
                this.applyCheck(status);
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
