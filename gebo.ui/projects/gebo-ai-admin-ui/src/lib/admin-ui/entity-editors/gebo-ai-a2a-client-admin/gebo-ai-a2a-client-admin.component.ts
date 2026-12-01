/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, forwardRef, inject, Injector, OnInit, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup, Validators } from "@angular/forms";
import { A2AClientConfigControllerService, A2ARemoteAgentConfig, A2ARemoteSkill, OAuth2AdminControllerService, SecretInfo, SecretsControllerService, UsersAdminControllerService, UserInfos, UsersGroup } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GeboAITranslationService, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { Observable, of } from "rxjs";
import { map } from "rxjs/operators";
import { newSecretActionRequest } from "../utils/gebo-ai-create-secret-action-request-factory";
import { Oauth2ConfigurationChoices } from "../utils/oauth2-configuration-choices";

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
        secretCode: new FormControl(),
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

    public authModes = [
        { label: 'None', value: 'NONE' },
        { label: 'API Key', value: 'API_KEY' },
        { label: 'Static Bearer Token', value: 'STATIC_BEARER_TOKEN' },
        { label: 'OAuth2 Client Credentials', value: 'OAUTH2_CLIENT_CREDENTIALS' },
        { label: 'OAuth2 Authorization Code per User', value: 'OAUTH2_AUTHORIZATION_CODE_PER_USER' },
        { label: 'User Token Relay', value: 'USER_TOKEN_RELAY' },
        { label: 'Token Exchange', value: 'TOKEN_EXCHANGE' }
    ];

    private actualIdentityContext: string = "a2a-client";
    /**
     * The secret types the connector presents as the API key or the bearer token
     * (A2AClientConnector.resolveStaticSecretToken): token, custom secret, OAuth2 token.
     */
    private staticSecretTypes: SecretInfo.SecretTypeEnum[] = [SecretInfo.SecretTypeEnum.TOKEN, SecretInfo.SecretTypeEnum.CUSTOMSECRET, SecretInfo.SecretTypeEnum.OAUTH2AUTHORIZEDCLIENT];
    /** The stored secret that is not among the ones offered, if any: offered by itself and kept until another is chosen. */
    public goneSecretCode?: string;
    /**
     * The secrets of the A2A agents the static credential can be: those of a type the connector
     * reads (a secret whose type is not told is offered too), plus the stored one when it is not
     * among them, shown by its description when it is a secret of another type, else by its code.
     */
    identitiesObservable: Observable<SecretInfo[]> = this.secretControllerService.getSecretsByContextCode(this.actualIdentityContext).pipe(map(secrets => {
        const offered = (secrets || []).filter(x => !x.secretType || this.staticSecretTypes.includes(x.secretType));
        const stored: string | undefined = this.formGroup.controls["secretCode"].value || undefined;
        this.goneSecretCode = stored && !offered.find(x => x.code === stored) ? stored : undefined;
        if (!this.goneSecretCode) {
            return offered;
        }
        const other = (secrets || []).find(x => x.code === stored);
        return [...offered, { code: this.goneSecretCode, description: other?.description || this.goneSecretCode }];
    }));
    public newSecretAction = newSecretActionRequest(this.actualIdentityContext, this.entityName, this.entity, ['TOKEN']);

    public users: UserInfos[] = [];
    public groups: UsersGroup[] = [];
    public skills: A2ARemoteSkill[] = [];
    public readonly: boolean = false;
    /** The OAuth2 configurations the client-credentials grant can get its token through: every one, whatever its purpose. */
    public oauth2Configurations = new Oauth2ConfigurationChoices(this.formGroup.controls["oauth2AuthenticatorCode"]);
    private oauth2AdminControllerService = inject(OAuth2AdminControllerService);
    private translationService = inject(GeboAITranslationService);

    // Auth-mode helpers driving the conditional credential UI.
    get authModeValue(): string { return this.formGroup.get('authMode')?.value; }
    /** Modes that use a stored secret (API key / bearer): the secret is required. */
    get isStaticSecretMode(): boolean {
        return this.authModeValue === 'API_KEY' || this.authModeValue === 'STATIC_BEARER_TOKEN';
    }
    /** Per-user delegation modes: a stored secret is optional (empty ⇒ token exchange). */
    get isPerUserRelayMode(): boolean {
        return this.authModeValue === 'OAUTH2_AUTHORIZATION_CODE_PER_USER' || this.authModeValue === 'USER_TOKEN_RELAY';
    }
    /** Token exchange always relays the caller's own identity: no secret is used. */
    get isTokenExchangeMode(): boolean {
        return this.authModeValue === 'TOKEN_EXCHANGE';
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

        this.formGroup.controls["authMode"].valueChanges.subscribe({
            next: (authMode) => {
                if (!authMode) { return; }
                switch (authMode) {
                    case 'OAUTH2_CLIENT_CREDENTIALS':
                        this.newSecretAction = newSecretActionRequest(this.actualIdentityContext, this.entityName, this.entity, [SecretInfo.SecretTypeEnum.OAUTH2STANDARD]);
                        break;
                    default:
                        this.newSecretAction = newSecretActionRequest(this.actualIdentityContext, this.entityName, this.entity, ['TOKEN']);
                        break;
                }
            }
        });
    }

    override ngOnInit(): void {
        super.ngOnInit();
        this.userAdminControllerService.getAllUsers().subscribe(u => this.users = u || []);
        this.userAdminControllerService.getAllGroups().subscribe(g => this.groups = g || []);
        this.oauth2Configurations.load(this.oauth2AdminControllerService, this.translationService);
    }

    override onLoadedPersistentData(actualValue: A2ARemoteAgentConfig): void {
        this.skills = actualValue.skills || [];
        this.formGroup.patchValue({ skills: this.skills }, { emitEvent: false });
        this.oauth2Configurations.align();
    }

    override onNewData(actualValue: A2ARemoteAgentConfig): void {
        this.skills = actualValue.skills || [];
        this.formGroup.patchValue({ skills: this.skills }, { emitEvent: false });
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
                    this.userMessages = [{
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
