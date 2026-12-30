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
import { McpClientConfigControllerService, MCPClientConfig, OAuth2AdminControllerService, SecretInfo, SecretsControllerService, UsersAdminControllerService, UserInfos, UsersGroup, MCPTool, MCPResource, MCPPrompt } from "@gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GeboActionType, GeboAITranslationService, GeboFormGroupsService, GeboUIActionRequest, GeboUIActionRoutingService, GeboUIOutputForwardingService, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@gebo.ai/reusable-ui";
import { ConfirmationService, ToastMessageOptions } from "@openng/optimus-ui/api";
import { Observable, of } from "rxjs";
import { map } from "rxjs/operators";
import { newSecretActionRequest } from "../utils/gebo-ai-create-secret-action-request-factory";

/**
 * Component for creating and editing MCP Client configurations.
 * Supports STREAMABLE_HTTP, SSE_LEGACY, and STDIO transport mechanisms, 
 * validates connectivity via testAndDiscovery, and manages access controls 
 * for the server configuration and its individual tools, resources, and prompts.
 */
@Component({
    selector: "gebo-ai-mcp-client-admin-component",
    templateUrl: "gebo-ai-mcp-client-admin.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIMcpClientAdminModule", multi: false },
        {
            provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIMcpClientAdminComponent),
            multi: false
        }
    ]
})
export class GeboAIMcpClientAdminComponent extends BaseEntityEditingComponent<MCPClientConfig> implements OnInit {
    protected override entityName: string = "MCPClientConfig";

    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        userModified: new FormControl(),
        userCreated: new FormControl(),
        dateModified: new FormControl(),
        dateCreated: new FormControl(),
        baseUrl: new FormControl(),
        mcpEndpoint: new FormControl(),
        sseEndpoint: new FormControl(),
        // enabled (and required) only in the API key mode: a disabled control is not saved
        secretCode: new FormControl({ value: null, disabled: true }),
        // RFC 9110 header token; the server refuses anything else too
        apiKeyHeaderName: new FormControl({ value: null, disabled: true }, Validators.pattern(/^[!#$%&'*+\-.^_`|~0-9A-Za-z]+$/)),
        // the client at the server's authorization server, in the single sign-on mode; with no field in a
        // stored legacy OAuth2 mode, where it is saved back as it was
        oauth2AuthenticatorCode: new FormControl(),
        // the single sign-on mode: the login configuration, the scopes, and what the check finds of the server
        oauth2LoginConfigurationCode: new FormControl(),
        oauth2Scopes: new FormControl(),
        oauth2AuthorizationServer: new FormControl(),
        oauth2Resource: new FormControl(),
        oauth2SeparateAuthorizationServer: new FormControl(),
        stdioCommand: new FormControl(),
        stdioArgsRaw: new FormControl(''),
        stdioEnvironmentRaw: new FormControl(''),
        requestTimeoutSeconds: new FormControl(),
        transportType: new FormControl('SSE_LEGACY', Validators.required),
        authMode: new FormControl('NONE', Validators.required),
        exportingPrefix: new FormControl('mcp-', Validators.required),
        accessibleGroups: new FormControl(),
        accessibleUsers: new FormControl(),
        accessibleToAll: new FormControl(true),
        aclAliases: new FormControl(),
        tools: new FormControl([]),
        resources: new FormControl([]),
        prompts: new FormControl([])
    });

    // Transport Types and Auth Modes options
    /** The transports offered. */
    private offeredTransportTypes = [
        { label: 'Streamable HTTP', value: 'STREAMABLE_HTTP' },
        { label: 'SSE Legacy', value: 'SSE_LEGACY' }
    ];
    /** The transports no longer offered, by the label a record still holding one shows. */
    private legacyTransportTypeLabels: { [transport: string]: string } = {
        STDIO: 'STDIO'
    };
    /** The transports offered, plus the stored one when it is no longer offered. */
    public transportTypes = [...this.offeredTransportTypes];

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

    // Secret Management
    private actualIdentityContext: string = "mcp-client";
    /** The stored secret that is not among the ones offered, if any: offered by itself and kept until another is chosen. */
    public goneSecretCode?: string;
    /** The tokens of the MCP clients, plus the stored secret when it is not among them. */
    identitiesObservable: Observable<SecretInfo[]> = this.identities();
    public newSecretAction = newSecretActionRequest(this.actualIdentityContext, this.entityName, this.entity, [SecretInfo.SecretTypeEnum.TOKEN]);

    get authModeValue(): string { return this.formGroup.get('authMode')?.value; }
    /** The mode that sends a stored secret: the secret is required. */
    get isApiKeyMode(): boolean {
        return this.authModeValue === 'API_KEY';
    }
    /** The mode where each person reaches the server with a token issued in their own name. */
    get isSingleSignOnMode(): boolean {
        return this.authModeValue === 'IDENTITY_ASSERTION_GRANT';
    }
    /**
     * The client Gebo.ai has at the server's authorization server is shown when the connectivity check found
     * that the server has an authorization server of its own, and for a connection that already names one.
     * With one identity provider for both sides the client of the login configuration is the client.
     */
    get showServerClient(): boolean {
        return this.formGroup.controls["oauth2SeparateAuthorizationServer"].value === true
            || !!this.formGroup.controls["oauth2AuthenticatorCode"].value;
    }
    /** A stored mode that is no longer offered: kept, with its OAuth2 configuration, until another one is chosen. */
    get isLegacyAuthMode(): boolean {
        return !!this.authModeValue && !this.offeredAuthModes.find(x => x.value === this.authModeValue);
    }
    /** A stored transport that is no longer offered: kept, with its process settings, until another one is chosen. */
    get isLegacyTransportType(): boolean {
        const transport = this.formGroup.get('transportType')?.value;
        return !!transport && !this.offeredTransportTypes.find(x => x.value === transport);
    }

    /** The login configurations, as the user editor offers them. */
    public loginConfigurationsData: { code?: string; description?: string }[] = [];
    /** The OAuth2 configurations of purpose Integration client: the clients registered at other authorization servers. */
    public serverClientConfigurationsData: { code?: string; description?: string }[] = [];
    /** A new OAuth2 configuration, opened as an integration client. */
    public newServerClientAction: GeboUIActionRequest = {
        actionType: GeboActionType.NEW,
        contextType: this.entityName,
        context: this.entity as any,
        targetType: "Oauth2ProviderRegistration",
        target: { configurationType: "INTEGRATION" } as any
    };

    // Access control options
    public users: UserInfos[] = [];
    public groups: UsersGroup[] = [];

    // Exports collections
    public tools: MCPTool[] = [];
    public resources: MCPResource[] = [];
    public prompts: MCPPrompt[] = [];

    // The time of the installation for a request, shown where the server's own time is asked
    public defaultRequestTimeoutSeconds: string = "";

    // Readonly property for the editor template
    public readonly: boolean = false;

    // Permissions Dialog variables
    public showPermissionsDialog: boolean = false;
    public permissionsDialogHeader: string = '';
    public editingItemType: 'tool' | 'resource' | 'prompt' = 'tool';
    public editingItemIndex: number = -1;
    /** The ACL of the tool, resource or prompt being edited: alias numbers, own or the client's. */
    public itemAclFormGroup: FormGroup = new FormGroup({ aclAliases: new FormControl(), aclInherited: new FormControl() });

    constructor(
        injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        private service: McpClientConfigControllerService,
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
        this.service.getDefaultRequestTimeoutSeconds().subscribe(seconds => this.defaultRequestTimeoutSeconds = "" + seconds);
        const named = (x: { registrationId: string, description?: string }) => {
            return { code: x.registrationId, description: x.description ? x.description + " (" + x.registrationId + ")" : x.registrationId };
        };
        this.oauth2AdminControllerService.getOauth2LoginConfigurations().subscribe(configurations => {
            this.loginConfigurationsData = (configurations ?? []).map(named);
        });
        this.oauth2AdminControllerService.getOauth2Configurations().subscribe(configurations => {
            this.serverClientConfigurationsData = (configurations ?? []).filter(x => x.configurationType === "INTEGRATION").map(named);
        });
        // the mode whose name is a sentence is shown in the language of the UI
        this.translationService.translateMenuItems("GeboAIMcpClientAdminModule", this.entityName,
            [{ id: "SingleSignOnAuthModeOption", label: "Single sign-on of the person" }]).subscribe(translated => {
                const label = translated?.find(x => x.id === "SingleSignOnAuthModeOption")?.label;
                const offered = this.offeredAuthModes.find(x => x.value === 'IDENTITY_ASSERTION_GRANT');
                if (label && offered) {
                    offered.label = label;
                    this.authModes = this.authModes.map(x => x.value === offered.value ? { ...offered } : x);
                }
            });
    }

    /**
     * A stored static bearer token becomes an API key, which sends the secret the same way; the modes
     * and the transports offered get the stored one when it is no longer offered, the secret field
     * follows the mode, and the secrets are listed again so that a stored secret not among them is
     * told apart.
     */
    private alignToStoredRecord(actualValue: MCPClientConfig): void {
        if (actualValue.authMode === 'STATIC_BEARER_TOKEN') {
            this.formGroup.controls["authMode"].setValue('API_KEY');
        }
        const storedMode = this.authModeValue;
        this.authModes = storedMode && !this.offeredAuthModes.find(x => x.value === storedMode)
            ? [...this.offeredAuthModes, { label: this.legacyAuthModeLabels[storedMode] || storedMode, value: storedMode }]
            : [...this.offeredAuthModes];
        const storedTransport = actualValue.transportType;
        this.transportTypes = storedTransport && !this.offeredTransportTypes.find(x => x.value === storedTransport)
            ? [...this.offeredTransportTypes, { label: this.legacyTransportTypeLabels[storedTransport] || storedTransport, value: storedTransport }]
            : [...this.offeredTransportTypes];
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
        const header = this.formGroup.controls["apiKeyHeaderName"];
        if (this.isApiKeyMode) {
            secret.setValidators(this.secretRequired);
            secret.enable({ emitEvent: false });
            header.enable({ emitEvent: false });
        } else {
            secret.clearValidators();
            secret.disable({ emitEvent: false });
            header.disable({ emitEvent: false });
        }
        secret.updateValueAndValidity({ emitEvent: false });
        header.updateValueAndValidity({ emitEvent: false });
        // the single sign-on mode needs its login configuration; with no other client chosen, the client of
        // the login configuration asks the token of the server too
        ["oauth2LoginConfigurationCode", "oauth2AuthenticatorCode"].forEach(name => {
            const control = this.formGroup.controls[name];
            if (this.isSingleSignOnMode && name === "oauth2LoginConfigurationCode") {
                control.setValidators(this.secretRequired);
            } else {
                control.clearValidators();
            }
            control.updateValueAndValidity({ emitEvent: false });
        });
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

    /** The tokens of the MCP clients, plus the stored secret when it is not among them, shown by its description when it is known here. */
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

    override onLoadedPersistentData(actualValue: MCPClientConfig): void {
        this.tools = actualValue.tools || [];
        this.resources = actualValue.resources || [];
        this.prompts = actualValue.prompts || [];

        this.formGroup.patchValue({
            stdioArgsRaw: this.stringifyStdioArgs(actualValue.stdioArgs),
            stdioEnvironmentRaw: this.stringifyStdioEnv(actualValue.stdioEnvironment),
            tools: actualValue.tools || [],
            resources: actualValue.resources || [],
            prompts: actualValue.prompts || []
        }, { emitEvent: false });
        this.alignToStoredRecord(actualValue);
    }

    override onNewData(actualValue: MCPClientConfig): void {
        this.tools = actualValue.tools || [];
        this.resources = actualValue.resources || [];
        this.prompts = actualValue.prompts || [];

        this.formGroup.patchValue({
            stdioArgsRaw: this.stringifyStdioArgs(actualValue.stdioArgs),
            stdioEnvironmentRaw: this.stringifyStdioEnv(actualValue.stdioEnvironment),
            tools: actualValue.tools || [],
            resources: actualValue.resources || [],
            prompts: actualValue.prompts || []
        }, { emitEvent: false });
        this.alignToStoredRecord(actualValue);
    }

    // Parsing helpers for raw STDIO textareas
    private parseStdioArgs(raw: string | null | undefined): string[] {
        if (!raw) return [];
        return raw.split('\n').map(s => s.trim()).filter(s => s.length > 0);
    }

    private stringifyStdioArgs(args: string[] | null | undefined): string {
        if (!args) return '';
        return args.join('\n');
    }

    private parseStdioEnv(raw: string | null | undefined): { [key: string]: string } {
        if (!raw) return {};
        const env: { [key: string]: string } = {};
        raw.split('\n').forEach(line => {
            const index = line.indexOf('=');
            if (index !== -1) {
                const key = line.substring(0, index).trim();
                const value = line.substring(index + 1).trim();
                if (key) {
                    env[key] = value;
                }
            }
        });
        return env;
    }

    private stringifyStdioEnv(env: { [key: string]: string } | null | undefined): string {
        if (!env) return '';
        return Object.entries(env).map(([k, v]) => `${k}=${v}`).join('\n');
    }

    /**
     * Triggers the testAndDiscovery service call.
     * Merges current form parameters, connects to the MCP Server, 
     * retrieves exported elements, and displays success or error notifications.
     */
    public testAndDiscoveryConnection(): void {
        const config: MCPClientConfig = {
            ...this.entity,
            ...this.formGroup.value,
            stdioArgs: this.parseStdioArgs(this.formGroup.value.stdioArgsRaw),
            stdioEnvironment: this.parseStdioEnv(this.formGroup.value.stdioEnvironmentRaw)
        };

        // Remove temp UI properties
        delete (config as any).stdioArgsRaw;
        delete (config as any).stdioEnvironmentRaw;

        this.loadingRelatedBackend = true;
        this.service.testAndDiscovery(config).subscribe({
            next: (status) => {
                this.updateLastOperationStatus(status);
                if (this.isSingleSignOnMode && status?.result?.oauth2SeparateAuthorizationServer === true) {
                    // the server has an authorization server of its own: the client Gebo.ai has there is shown,
                    // also when the steps after the discovery did not go through
                    this.formGroup.patchValue({ oauth2SeparateAuthorizationServer: true });
                }
                if (status && status.hasErrorMessages !== true && status.result) {
                    const res = status.result;
                    this.formGroup.patchValue({
                        tools: res.tools || [],
                        resources: res.resources || [],
                        prompts: res.prompts || []
                    });
                    if (this.isSingleSignOnMode) {
                        // what the check found of the server and of its authorization server is saved with the connection
                        this.formGroup.patchValue({
                            oauth2AuthorizationServer: res.oauth2AuthorizationServer ?? null,
                            oauth2Resource: res.oauth2Resource ?? null,
                            oauth2SeparateAuthorizationServer: res.oauth2SeparateAuthorizationServer ?? null,
                            oauth2Scopes: res.oauth2Scopes ?? null
                        });
                    }
                    this.tools = res.tools || [];
                    this.resources = res.resources || [];
                    this.prompts = res.prompts || [];
                    this.formGroup.markAsDirty();
                    // in the single sign-on mode the server is reached only when who checks is signed in through
                    // the login configuration: the backend says so with its own success message
                    const reached = !this.isSingleSignOnMode || (status.messages || []).some(x => x.severity === "success");
                    if (reached) {
                        // after what the backend said, which the test's own result must not hide
                        this.userMessages = [...(this.userMessages || []), {
                            severity: "success",
                            summary: "Connected",
                            detail: "MCP Server connection verified. Exported tools, resources, and prompts successfully discovered."
                        }];
                    }
                }
            },
            error: (err) => {
                this.loadingRelatedBackend = false;
            },
            complete: () => {
                this.loadingRelatedBackend = false;
            }
        });
    }

    /** The ACL of the client itself, as the form holds it: what its items take when they have no list of their own. */
    public get clientAclAliases(): number[] {
        return this.formGroup.controls["aclAliases"]?.value ?? [];
    }

    /** Keeps the tool out of the tools an agent mounting every tool mounts, or puts it back. */
    public setToolAutomountingSkipped(index: number, skipped: boolean): void {
        if (!this.tools[index]) return;
        this.tools[index].automountingSkipped = skipped;
        this.formGroup.controls["tools"].setValue([...this.tools]);
        this.formGroup.markAsDirty();
    }

    // Export permissions editing
    public editItemPermissions(type: 'tool' | 'resource' | 'prompt', index: number, item: any): void {
        this.editingItemType = type;
        this.editingItemIndex = index;
        this.permissionsDialogHeader = `Edit Permissions for ${type}: ${item.name}`;
        // an item without a list of its own shows the client's, which it follows
        const own: boolean = item.aclInherited === false;
        this.itemAclFormGroup = new FormGroup({
            aclAliases: new FormControl(own ? [...(item.aclAliases ?? [])] : [...this.clientAclAliases]),
            aclInherited: new FormControl(!own)
        });
        this.showPermissionsDialog = true;
    }

    public savePermissions(): void {
        if (this.editingItemIndex === -1) return;

        const targetList = this.editingItemType === 'tool' ? this.tools :
                           this.editingItemType === 'resource' ? this.resources :
                           this.prompts;

        if (targetList[this.editingItemIndex]) {
            targetList[this.editingItemIndex].aclAliases = this.itemAclFormGroup.controls["aclAliases"].value ?? [];
            targetList[this.editingItemIndex].aclInherited = this.itemAclFormGroup.controls["aclInherited"].value === true;
        }

        const controlName = this.editingItemType === 'tool' ? 'tools' : 
                            this.editingItemType === 'resource' ? 'resources' : 'prompts';
        
        this.formGroup.controls[controlName].setValue([...targetList]);
        this.formGroup.markAsDirty();
        this.showPermissionsDialog = false;
    }

    // BaseEntityEditingComponent overrides
    override findByCode(code: string): Observable<MCPClientConfig | null> {
        return this.service.findMCPClientConfigByCode(code).pipe(map(r => r.result || null));
    }

    override save(value: any): Observable<MCPClientConfig> {
        const payload: MCPClientConfig = {
            ...value,
            stdioArgs: this.parseStdioArgs(value.stdioArgsRaw),
            stdioEnvironment: this.parseStdioEnv(value.stdioEnvironmentRaw)
        };
        delete (payload as any).stdioArgsRaw;
        delete (payload as any).stdioEnvironmentRaw;

        return this.service.updateMCPClientConfig(payload).pipe(map(r => {
            this.updateLastOperationStatus(r);
            return r.result ? r.result : value;
        }));
    }

    override insert(value: any): Observable<MCPClientConfig> {
        const payload: MCPClientConfig = {
            ...value,
            stdioArgs: this.parseStdioArgs(value.stdioArgsRaw),
            stdioEnvironment: this.parseStdioEnv(value.stdioEnvironmentRaw)
        };
        delete (payload as any).stdioArgsRaw;
        delete (payload as any).stdioEnvironmentRaw;

        return this.service.insertMCPClientConfig(payload).pipe(map(r => {
            this.updateLastOperationStatus(r);
            return r.result ? r.result : value;
        }));
    }

    override delete(value: MCPClientConfig): Observable<boolean> {
        return this.service.deleteMCPClientConfig(value).pipe(map(r => {
            this.assignBackendMessages(r.messages);
            return true;
        }));
    }

    override canBeDeleted(value: MCPClientConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }
}
