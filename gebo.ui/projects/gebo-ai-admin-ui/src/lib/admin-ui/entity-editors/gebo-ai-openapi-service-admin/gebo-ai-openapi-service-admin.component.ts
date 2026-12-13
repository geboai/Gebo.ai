/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { ChangeDetectionStrategy, Component, forwardRef, Injector, OnInit } from "@angular/core";
import { FormControl, FormGroup, ValidatorFn, Validators } from "@angular/forms";
import { GUserMessage, OpenApiDescribedAuthentication, OpenApiOperation, OpenApiServiceConfig, OpenApiServiceConfigControllerService, SecretInfo, SecretsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAITranslationService, GeboFormGroupsService, GeboUIActionRequest, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { Observable, of } from "rxjs";
import { map } from "rxjs/operators";
import { newSecretActionRequest } from "../utils/gebo-ai-create-secret-action-request-factory";
import { descriptionAsks, showAsked, WebServiceDescriptionAsks } from "../utils/web-service-description-asks";

/** A choice of a list, whose label is translated by its id. */
interface Choice<T> {
    id: string;
    label: string;
    value: T;
}

/** The operations shown in the table. */
export type OpenApiOperationsShown = "ALL" | "CHOSEN" | "NEW" | "GONE";

const MODULE = "GeboAIOpenApiServiceAdminModule";
const ENTITY = "OpenApiServiceConfig";
/** The secrets of the web services are kept, and offered, under this context. */
export const OPENAPI_SECRETS_CONTEXT = "openapi-tools";

/** The kinds of secret each way to authenticate takes: the server refuses the others too. */
export const SECRETS_OF_AUTHENTICATION: { [type: string]: SecretInfo.SecretTypeEnum[] } = {
    BASIC: [SecretInfo.SecretTypeEnum.USERNAMEPASSWORD, SecretInfo.SecretTypeEnum.TOKEN],
    BEARER: [SecretInfo.SecretTypeEnum.TOKEN, SecretInfo.SecretTypeEnum.OAUTH2GOOGLE, SecretInfo.SecretTypeEnum.CUSTOMSECRET],
    API_KEY: [SecretInfo.SecretTypeEnum.TOKEN, SecretInfo.SecretTypeEnum.CUSTOMSECRET],
    OAUTH2_CLIENT_CREDENTIALS: [SecretInfo.SecretTypeEnum.OAUTH2STANDARD],
    GOOGLE_SERVICE_ACCOUNT: [SecretInfo.SecretTypeEnum.GOOGLECLOUDJSONCREDENTIALS],
    AWS_SIGNATURE: [SecretInfo.SecretTypeEnum.AWSCONNECTION]
};

/**
 * The registration of a web service from its OpenAPI description: where the description
 * is, where and with which credentials the service is called, which of its operations are
 * tools, and who may use them.
 *
 * The description is read by the server. The operations it has are listed, none of them
 * chosen; the ones chosen are exported as tools when the registration is saved. Reading
 * it again keeps what was chosen, and marks what is new and what is gone.
 */
@Component({
    selector: "gebo-ai-openapi-service-admin-component",
    templateUrl: "gebo-ai-openapi-service-admin.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: MODULE, multi: false },
        { provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIOpenApiServiceAdminComponent), multi: false }
    ]
})
export class GeboAIOpenApiServiceAdminComponent extends BaseEntityEditingComponent<OpenApiServiceConfig> implements OnInit {
    protected override entityName: string = ENTITY;

    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        userModified: new FormControl(),
        userCreated: new FormControl(),
        dateModified: new FormControl(),
        dateCreated: new FormControl(),
        descriptionSource: new FormControl("ADDRESS", Validators.required),
        descriptionUrl: new FormControl(),
        descriptionContent: new FormControl(),
        baseUrl: new FormControl(null, Validators.required),
        describedAddresses: new FormControl(),
        describedTitle: new FormControl(),
        describedVersion: new FormControl(),
        describedAuthentications: new FormControl(),
        authenticationType: new FormControl(null, Validators.required),
        secretCode: new FormControl(),
        apiKeyName: new FormControl(),
        apiKeyLocation: new FormControl(),
        oauth2TokenUrl: new FormControl(),
        oauth2Scopes: new FormControl(),
        awsServiceName: new FormControl(),
        exportingPrefix: new FormControl(null, [Validators.required, Validators.pattern(/^[A-Za-z0-9_-]{1,16}$/)]),
        requestTimeoutSeconds: new FormControl(),
        operations: new FormControl([]),
        accessibleGroups: new FormControl(),
        accessibleUsers: new FormControl(),
        accessibleToAll: new FormControl(),
        aclAliases: new FormControl(),
        aclInherited: new FormControl()
    });

    public descriptionSources: Choice<string>[] = [
        { id: "SourceAddressOption", label: "At an address", value: "ADDRESS" },
        { id: "SourceDocumentOption", label: "In a document", value: "DOCUMENT" }
    ];
    public authenticationTypes: Choice<string>[] = [
        { id: "AuthNoneOption", label: "None, the web service is open", value: "NONE" },
        { id: "AuthBasicOption", label: "User name and password (Basic)", value: "BASIC" },
        { id: "AuthBearerOption", label: "Token (Bearer)", value: "BEARER" },
        { id: "AuthApiKeyOption", label: "API key", value: "API_KEY" },
        { id: "AuthOauth2Option", label: "OAuth2 client credentials", value: "OAUTH2_CLIENT_CREDENTIALS" },
        { id: "AuthGoogleOption", label: "Google service account", value: "GOOGLE_SERVICE_ACCOUNT" },
        { id: "AuthAwsOption", label: "AWS signature (Signature Version 4)", value: "AWS_SIGNATURE" }
    ];
    public apiKeyLocations: Choice<string>[] = [
        { id: "KeyHeaderOption", label: "Header", value: "HEADER" },
        { id: "KeyQueryOption", label: "Query parameter", value: "QUERY" },
        { id: "KeyCookieOption", label: "Cookie", value: "COOKIE" }
    ];
    public shownChoices: Choice<OpenApiOperationsShown>[] = [
        { id: "ShownAllOption", label: "All the operations", value: "ALL" },
        { id: "ShownChosenOption", label: "Only the chosen ones", value: "CHOSEN" },
        { id: "ShownNewOption", label: "Only the new ones", value: "NEW" },
        { id: "ShownGoneOption", label: "Only the ones that are gone", value: "GONE" }
    ];

    /** What comes before each call of an operation. */
    public confirmations: Choice<OpenApiOperation.ConfirmationEnum>[] = [
        { id: "ConfirmationNotNeededOption", label: "Called directly", value: "NOT_NEEDED" },
        { id: "ConfirmationAgentsWaitOption", label: "Confirmed: the agents wait for a person", value: "AGENTS_WAIT" },
        { id: "ConfirmationActionRequestOption", label: "Action request: the agents go on, a person decides later", value: "ACTION_REQUEST" }
    ];

    public tab: string = "service";
    /** What the address of the description asked for when it refused it: the authentication is highlighted until it is read. */
    public asks?: WebServiceDescriptionAsks;
    /** Every operation of the registration, as the form holds it. */
    public operations: OpenApiOperation[] = [];
    /** The operations of the table: the filter and the choice of what is shown applied. */
    public shownOperations: OpenApiOperation[] = [];
    public filter: string = "";
    public confirmationOfShown: OpenApiOperation.ConfirmationEnum | null = null;
    public shown: OpenApiOperationsShown = "ALL";

    /** The stored secret that is not among the ones offered, if any: kept until another is chosen. */
    public goneSecretCode?: string;
    public secretsObservable: Observable<SecretInfo[]> = of([]);
    public newSecretAction?: GeboUIActionRequest;
    /** The time of the installation for a call, shown where the web service's own time is asked. */
    public defaultRequestTimeoutSeconds: string = "";

    /** The operation whose words and access are being edited, undefined when the dialog is closed. */
    public editedOperation?: OpenApiOperation;
    public operationFormGroup: FormGroup = new FormGroup({ ownDescription: new FormControl(), aclAliases: new FormControl(), aclInherited: new FormControl() });

    constructor(
        injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        private service: OpenApiServiceConfigControllerService,
        private secretsService: SecretsControllerService,
        private translations: GeboAITranslationService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService?: GeboUIOutputForwardingService
    ) {
        super(injector, geboFormGroupsService, confirmationService, geboUIActionRoutingService, outputForwardingService);
        this.manageOperationStatus = true;
    }

    override ngOnInit(): void {
        super.ngOnInit();
        this.translate(this.descriptionSources, x => this.descriptionSources = x);
        this.translate(this.authenticationTypes, x => this.authenticationTypes = x);
        this.translate(this.apiKeyLocations, x => this.apiKeyLocations = x);
        this.translate(this.shownChoices, x => this.shownChoices = x);
        this.translate(this.confirmations, x => this.confirmations = x);
        this.service.getOpenApiDefaultRequestTimeoutSeconds().subscribe(seconds => this.defaultRequestTimeoutSeconds = "" + seconds);
    }

    private translate<T>(choices: Choice<T>[], take: (translated: Choice<T>[]) => void): void {
        this.translations.translateMenuItems(MODULE, ENTITY, choices).subscribe(items => take([...items] as Choice<T>[]));
    }

    override onLoadedPersistentData(actualValue: OpenApiServiceConfig): void {
        this.showRegistration(actualValue);
    }

    override onNewData(actualValue: OpenApiServiceConfig): void {
        this.showRegistration(actualValue);
    }

    private showRegistration(value: OpenApiServiceConfig): void {
        this.setOperations(value.operations || [], false);
        this.alignSecret();
    }

    // ------------------------------------------------------------- the description

    public get isDocument(): boolean {
        return this.formGroup.controls["descriptionSource"].value === "DOCUMENT";
    }

    /** Whether there is something to read: the address, or the document (a saved one is kept by the server). */
    public get canRead(): boolean {
        const given = this.formGroup.controls[this.isDocument ? "descriptionContent" : "descriptionUrl"].value;
        return !this.loading && !!(given && ("" + given).trim());
    }

    /** The document chosen is put in its field, and read at once. */
    public onDocumentChosen(event: Event): void {
        const input = event.target as HTMLInputElement;
        const file = input.files?.item(0);
        if (!file) {
            return;
        }
        file.text().then(text => {
            this.formGroup.controls["descriptionContent"].setValue(text);
            this.formGroup.markAsDirty();
            // the same file can be chosen again after it was changed
            input.value = "";
            this.readDescription();
        });
    }

    /** The server reads the description and gives the registration back with what it says; nothing is saved. */
    public readDescription(): void {
        this.loadingRelatedBackend = true;
        this.service.readOpenApiDescription({ ...this.entity, ...this.formGroup.value }).subscribe({
            next: (status) => {
                this.updateLastOperationStatus(status);
                this.noteAsked(status?.messages);
                if (status && status.hasErrorMessages !== true && status.result) {
                    this.formGroup.patchValue(status.result);
                    this.filter = "";
                    this.shown = "ALL";
                    this.setOperations(status.result.operations || [], true);
                    this.alignSecret();
                }
            },
            error: () => { this.loadingRelatedBackend = false; },
            complete: () => { this.loadingRelatedBackend = false; }
        });
    }

    /**
     * When the address of the description asked for credentials, the authentication is highlighted
     * and brought into view: with a way and its secret chosen, the description is read with them.
     */
    private noteAsked(messages: GUserMessage[] | undefined): void {
        this.asks = descriptionAsks(messages);
        if (this.asks) {
            this.tab = "service";
            showAsked("AuthenticationAskedMessage");
        }
    }

    public get asksCredentials(): boolean {
        return !!this.asks;
    }

    /** The other addresses the description declares for the web service. */
    public get otherAddresses(): string[] {
        const actual = this.formGroup.controls["baseUrl"].value;
        return (this.formGroup.controls["describedAddresses"].value || []).filter((x: string) => x !== actual);
    }

    public useAddress(address: string): void {
        this.formGroup.controls["baseUrl"].setValue(address);
        this.formGroup.markAsDirty();
    }

    // ------------------------------------------------------------- the credentials

    public get authenticationType(): string | undefined {
        return this.formGroup.controls["authenticationType"].value || undefined;
    }

    public get takesSecret(): boolean {
        return !!this.authenticationType && this.authenticationType !== "NONE";
    }

    /** The ways to authenticate the description declares and the platform has, when there is a choice. */
    public get describedAuthentications(): OpenApiDescribedAuthentication[] {
        const usable = (this.formGroup.controls["describedAuthentications"].value || []).filter((x: OpenApiDescribedAuthentication) => !!x.type);
        return usable.length > 1 ? usable : [];
    }

    /** The ways the description declares, when the platform has none of them. */
    public get otherAuthentications(): string {
        const declared: OpenApiDescribedAuthentication[] = this.formGroup.controls["describedAuthentications"].value || [];
        return declared.some(x => !!x.type) ? "" : declared.map(x => x.name).filter(x => !!x).join(", ");
    }

    public useAuthentication(way: OpenApiDescribedAuthentication): void {
        this.formGroup.patchValue({
            authenticationType: way.type,
            apiKeyName: way.apiKeyName ?? null,
            apiKeyLocation: way.apiKeyLocation ?? null,
            oauth2TokenUrl: way.tokenUrl ?? null,
            oauth2Scopes: way.scopes?.length ? way.scopes.join(" ") : null
        });
        this.onAuthenticationChosen();
    }

    /** Another way takes other kinds of secret: the one chosen for the way before is left. */
    public onAuthenticationChosen(): void {
        this.formGroup.controls["secretCode"].setValue(null);
        if (this.authenticationType === "API_KEY" && !this.formGroup.controls["apiKeyLocation"].value) {
            this.formGroup.controls["apiKeyLocation"].setValue("HEADER");
        }
        this.formGroup.markAsDirty();
        this.alignSecret();
    }

    /**
     * Required, as a validator of its own rather than Validators.required: the field reads that one once,
     * when it is built, for its mark, while here the mark follows the way to authenticate through [required].
     */
    private required: ValidatorFn = control => Validators.required(control);

    /** The fields each way to authenticate needs are required, and the secrets offered are the ones it takes. */
    private alignSecret(): void {
        const needed: { [name: string]: boolean } = {
            secretCode: this.takesSecret,
            apiKeyName: this.authenticationType === "API_KEY",
            apiKeyLocation: this.authenticationType === "API_KEY",
            oauth2TokenUrl: this.authenticationType === "OAUTH2_CLIENT_CREDENTIALS"
        };
        Object.keys(needed).forEach(name => {
            const control = this.formGroup.controls[name];
            control.setValidators(needed[name] ? this.required : null);
            control.updateValueAndValidity({ emitEvent: false });
        });
        this.formGroup.updateValueAndValidity({ emitEvent: false });
        const kinds = this.authenticationType ? SECRETS_OF_AUTHENTICATION[this.authenticationType] ?? [] : [];
        this.goneSecretCode = undefined;
        this.secretsObservable = kinds.length ? this.secretsOf(kinds) : of([]);
        // a custom secret is written by the installation and by no page
        const creatable = kinds.filter(x => x !== SecretInfo.SecretTypeEnum.CUSTOMSECRET);
        this.newSecretAction = creatable.length ? newSecretActionRequest(OPENAPI_SECRETS_CONTEXT, this.entityName, this.entity, creatable) : undefined;
    }

    /** The secrets of the web services of the kinds given, plus the stored one when it is not among them. */
    private secretsOf(kinds: SecretInfo.SecretTypeEnum[]): Observable<SecretInfo[]> {
        return this.secretsService.getSecretsByContextCode(OPENAPI_SECRETS_CONTEXT).pipe(map(secrets => {
            const offered = (secrets || []).filter(x => !!x.secretType && kinds.includes(x.secretType));
            const stored: string | undefined = this.formGroup.controls["secretCode"].value || undefined;
            this.goneSecretCode = stored && !offered.find(x => x.code === stored) ? stored : undefined;
            return this.goneSecretCode ? [...offered, { code: this.goneSecretCode, description: this.goneSecretCode }] : offered;
        }));
    }

    // ------------------------------------------------------------- the operations

    private setOperations(operations: OpenApiOperation[], changed: boolean): void {
        this.operations = operations.map(x => ({ ...x }));
        this.formGroup.controls["operations"].setValue(this.operations);
        if (changed) {
            this.formGroup.markAsDirty();
        }
        this.showOperations();
    }

    /** Applies the filter: each word of it is in the name, the call, the group or the words of the operation. */
    public showOperations(): void {
        const words = this.filter.toLowerCase().split(/\s+/).filter(x => !!x);
        this.shownOperations = this.operations.filter(x => {
            if ((this.shown === "CHOSEN" && !x.exported) || (this.shown === "NEW" && !x.added) || (this.shown === "GONE" && !x.removed)) {
                return false;
            }
            const text = [x.name, x.method, x.path, x.group, x.description, x.ownDescription].filter(y => !!y).join(" ").toLowerCase();
            return words.every(word => text.includes(word));
        });
    }

    public get chosenCount(): number {
        return this.operations.filter(x => x.exported).length;
    }

    public canBeChosen(operation: OpenApiOperation): boolean {
        return !operation.notUsableWhy && !operation.removed;
    }

    /** One that cannot be chosen can still be left. */
    public canBeTicked(operation: OpenApiOperation): boolean {
        return operation.exported === true || this.canBeChosen(operation);
    }

    public choose(operation: OpenApiOperation, chosen: boolean): void {
        operation.exported = chosen && this.canBeChosen(operation);
        this.operationsChanged();
    }

    /** Chooses, or leaves, the operations shown: all of them when nothing is filtered. */
    public chooseShown(chosen: boolean): void {
        this.shownOperations.filter(x => !chosen || this.canBeChosen(x)).forEach(x => x.exported = chosen);
        this.operationsChanged();
    }

    /** Sets what comes before each call of an operation. */
    public confirm(operation: OpenApiOperation, confirmation: OpenApiOperation.ConfirmationEnum): void {
        operation.confirmation = confirmation;
        this.operationsChanged();
    }

    /** The same for the chosen ones among the operations shown: all the chosen ones when nothing is filtered. */
    public confirmShown(confirmation: OpenApiOperation.ConfirmationEnum | null): void {
        // the list that sets them all keeps no value of its own
        setTimeout(() => this.confirmationOfShown = null);
        if (confirmation) {
            this.shownOperations.filter(x => x.exported).forEach(x => x.confirmation = confirmation);
            this.operationsChanged();
        }
    }

    /**
     * The table keeps the rows it shows until the filter is changed: one that is left does
     * not disappear from under the pointer.
     */
    private operationsChanged(): void {
        this.formGroup.controls["operations"].setValue([...this.operations]);
        this.formGroup.markAsDirty();
    }

    /** A kind of confirmation in the closed list of a row: its name, without what follows of it. */
    public shortOf(confirmation: Choice<OpenApiOperation.ConfirmationEnum> | undefined): string {
        return (confirmation?.label ?? "").split(":")[0];
    }

    /** The name the tool has for the agents. */
    public toolName(operation: OpenApiOperation): string {
        return (this.formGroup.controls["exportingPrefix"].value || "") + (operation.name || "");
    }

    /** The ACL of the web service, as the form holds it: what its operations take when they have no list of their own. */
    public get serviceAclAliases(): number[] {
        return this.formGroup.controls["aclAliases"].value ?? [];
    }

    public editOperation(operation: OpenApiOperation): void {
        const own = operation.aclInherited === false;
        this.operationFormGroup = new FormGroup({
            ownDescription: new FormControl(operation.ownDescription ?? null),
            aclAliases: new FormControl(own ? [...(operation.aclAliases ?? [])] : [...this.serviceAclAliases]),
            aclInherited: new FormControl(!own)
        });
        this.editedOperation = operation;
    }

    public closeOperation(): void {
        this.editedOperation = undefined;
    }

    public applyOperation(): void {
        if (!this.editedOperation) {
            return;
        }
        const value = this.operationFormGroup.value;
        this.editedOperation.ownDescription = value.ownDescription?.trim() || undefined;
        this.editedOperation.aclAliases = value.aclAliases ?? [];
        this.editedOperation.aclInherited = value.aclInherited === true;
        this.operationsChanged();
        this.closeOperation();
    }

    // ------------------------------------------------------------- the registration

    override findByCode(code: string): Observable<OpenApiServiceConfig | null> {
        return this.service.findOpenApiServiceConfigByCode(code).pipe(map(r => r.result || null));
    }

    override save(value: OpenApiServiceConfig): Observable<OpenApiServiceConfig> {
        return this.service.updateOpenApiServiceConfig(value).pipe(map(r => {
            this.updateLastOperationStatus(r);
            this.noteAsked(r.messages);
            return r.result || value;
        }));
    }

    override insert(value: OpenApiServiceConfig): Observable<OpenApiServiceConfig> {
        return this.service.insertOpenApiServiceConfig(value).pipe(map(r => {
            this.updateLastOperationStatus(r);
            this.noteAsked(r.messages);
            return r.result || value;
        }));
    }

    override delete(value: OpenApiServiceConfig): Observable<boolean> {
        return this.service.deleteOpenApiServiceConfig(value).pipe(map(r => {
            this.assignBackendMessages(r.messages);
            return r.result === true;
        }));
    }

    override canBeDeleted(value: OpenApiServiceConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }
}
