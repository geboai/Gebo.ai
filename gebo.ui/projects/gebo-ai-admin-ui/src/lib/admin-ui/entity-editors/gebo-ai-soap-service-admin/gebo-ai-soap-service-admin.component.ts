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
import { GUserMessage, SecretInfo, SecretsControllerService, SoapDescribedPort, SoapOperation, SoapServiceConfig, SoapServiceConfigControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAITranslationService, GeboFormGroupsService, GeboUIActionRequest, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { Observable, of } from "rxjs";
import { map } from "rxjs/operators";
import { newSecretActionRequest } from "../utils/gebo-ai-create-secret-action-request-factory";
import { descriptionAsks, showAsked, WebServiceDescriptionAsks } from "../utils/web-service-description-asks";
import { SECRETS_OF_AUTHENTICATION } from "../gebo-ai-openapi-service-admin/gebo-ai-openapi-service-admin.component";

/** A choice of a list, whose label is translated by its id. */
interface Choice<T> {
    id: string;
    label: string;
    value: T;
}

/** The operations shown in the table. */
export type SoapOperationsShown = "ALL" | "CHOSEN" | "NEW" | "GONE";

const MODULE = "GeboAISoapServiceAdminModule";
const ENTITY = "SoapServiceConfig";
/** The secrets of the SOAP web services are kept, and offered, under this context. */
export const SOAP_SECRETS_CONTEXT = "soap-tools";
/** The kinds of secret the UsernameToken takes: its user name and its password. */
const USERNAME_SECRETS: SecretInfo.SecretTypeEnum[] = [SecretInfo.SecretTypeEnum.USERNAMEPASSWORD, SecretInfo.SecretTypeEnum.TOKEN];
/** The kind of secret of the client certificate and of the signature. */
const CERTIFICATE_SECRETS: SecretInfo.SecretTypeEnum[] = [SecretInfo.SecretTypeEnum.X509CERTIFICATE];

/** The secrets offered in one of the fields of the editor, and the one that is not among them. */
class SecretField {
    public goneCode?: string;
    public observable: Observable<SecretInfo[]> = of([]);
    public newAction?: GeboUIActionRequest;
}

/**
 * The registration of a SOAP web service from its WSDL: where the WSDL is, which of its
 * ports is called, where and how securely, which of its operations are tools, and who may
 * use them.
 *
 * The WSDL is read by the server. The operations of the port chosen are listed, none of them
 * chosen; the ones chosen are exported as tools when the registration is saved. Reading it
 * again keeps what was chosen, and marks what is new and what is gone.
 *
 * The security has three layers, each optional: the HTTP authentication (the same ways as
 * the web services with an OpenAPI description), the client certificate of the TLS
 * connection (mutual TLS), and the WS-Security header of the message (UsernameToken,
 * X.509 signature, timestamp).
 */
@Component({
    selector: "gebo-ai-soap-service-admin-component",
    templateUrl: "gebo-ai-soap-service-admin.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: MODULE, multi: false },
        { provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAISoapServiceAdminComponent), multi: false }
    ]
})
export class GeboAISoapServiceAdminComponent extends BaseEntityEditingComponent<SoapServiceConfig> implements OnInit {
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
        describedTitle: new FormControl(),
        describedNamespace: new FormControl(),
        describedPorts: new FormControl(),
        serviceName: new FormControl(),
        portName: new FormControl(),
        soapVersion: new FormControl(),
        endpointUrl: new FormControl(null, Validators.required),
        authenticationType: new FormControl("NONE", Validators.required),
        secretCode: new FormControl(),
        apiKeyName: new FormControl(),
        apiKeyLocation: new FormControl(),
        oauth2TokenUrl: new FormControl(),
        oauth2Scopes: new FormControl(),
        awsServiceName: new FormControl(),
        clientCertificateSecretCode: new FormControl(),
        wssUsernameToken: new FormControl(),
        wssUsernameSecretCode: new FormControl(),
        wssPasswordType: new FormControl(),
        wssSignature: new FormControl(),
        wssSignatureSecretCode: new FormControl(),
        wssSignatureAlgorithm: new FormControl(),
        wssKeyReference: new FormControl(),
        wssTimestamp: new FormControl(),
        wssTimestampTtlSeconds: new FormControl(),
        wsAddressing: new FormControl(),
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
        { id: "AuthNoneOption", label: "None", value: "NONE" },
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
    public passwordTypes: Choice<string>[] = [
        { id: "PasswordDigestOption", label: "Digest (the password is not sent)", value: "DIGEST" },
        { id: "PasswordTextOption", label: "Text (the password is sent as it is)", value: "TEXT" }
    ];
    public signatureAlgorithms: Choice<string>[] = [
        { id: "RsaSha256Option", label: "RSA with SHA-256", value: "RSA_SHA256" },
        { id: "RsaSha1Option", label: "RSA with SHA-1 (old services only)", value: "RSA_SHA1" },
        { id: "EcdsaSha256Option", label: "ECDSA with SHA-256", value: "ECDSA_SHA256" }
    ];
    public keyReferences: Choice<string>[] = [
        { id: "BinaryTokenOption", label: "The certificate, in the message", value: "BINARY_SECURITY_TOKEN" },
        { id: "IssuerSerialOption", label: "Its issuer and serial number", value: "ISSUER_SERIAL" }
    ];
    public shownChoices: Choice<SoapOperationsShown>[] = [
        { id: "ShownAllOption", label: "All the operations", value: "ALL" },
        { id: "ShownChosenOption", label: "Only the chosen ones", value: "CHOSEN" },
        { id: "ShownNewOption", label: "Only the new ones", value: "NEW" },
        { id: "ShownGoneOption", label: "Only the ones that are gone", value: "GONE" }
    ];

    /** What comes before each call of an operation. */
    public confirmations: Choice<SoapOperation.ConfirmationEnum>[] = [
        { id: "ConfirmationNotNeededOption", label: "Called directly", value: "NOT_NEEDED" },
        { id: "ConfirmationAgentsWaitOption", label: "Confirmed: the agents wait for a person", value: "AGENTS_WAIT" },
        { id: "ConfirmationActionRequestOption", label: "Action request: the agents go on, a person decides later", value: "ACTION_REQUEST" }
    ];

    public tab: string = "service";
    /** What the address of the WSDL asked for when it refused it: highlighted, on its tab, until it is read. */
    public asks?: WebServiceDescriptionAsks;
    /** Every operation of the registration, as the form holds it. */
    public operations: SoapOperation[] = [];
    /** The operations of the table: the filter and the choice of what is shown applied. */
    public shownOperations: SoapOperation[] = [];
    public filter: string = "";
    public confirmationOfShown: SoapOperation.ConfirmationEnum | null = null;
    public shown: SoapOperationsShown = "ALL";

    /** The secret of the HTTP authentication. */
    public httpSecret = new SecretField();
    /** The certificate presented to the TLS connections. */
    public clientCertificate = new SecretField();
    /** The user of the UsernameToken. */
    public usernameSecret = new SecretField();
    /** The certificate whose key signs the messages. */
    public signatureSecret = new SecretField();
    /** The time of the installation for a call, shown where the web service's own time is asked. */
    public defaultRequestTimeoutSeconds: string = "";

    /** The operation whose words and access are being edited, undefined when the dialog is closed. */
    public editedOperation?: SoapOperation;
    public operationFormGroup: FormGroup = new FormGroup({ ownDescription: new FormControl(), aclAliases: new FormControl(), aclInherited: new FormControl() });

    constructor(
        injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        private service: SoapServiceConfigControllerService,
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
        this.translate(this.passwordTypes, x => this.passwordTypes = x);
        this.translate(this.signatureAlgorithms, x => this.signatureAlgorithms = x);
        this.translate(this.keyReferences, x => this.keyReferences = x);
        this.translate(this.shownChoices, x => this.shownChoices = x);
        this.translate(this.confirmations, x => this.confirmations = x);
        this.service.getSoapDefaultRequestTimeoutSeconds().subscribe(seconds => this.defaultRequestTimeoutSeconds = "" + seconds);
    }

    private translate<T>(choices: Choice<T>[], take: (translated: Choice<T>[]) => void): void {
        this.translations.translateMenuItems(MODULE, ENTITY, choices).subscribe(items => take([...items] as Choice<T>[]));
    }

    override onLoadedPersistentData(actualValue: SoapServiceConfig): void {
        this.showRegistration(actualValue);
    }

    override onNewData(actualValue: SoapServiceConfig): void {
        this.showRegistration(actualValue);
    }

    private showRegistration(value: SoapServiceConfig): void {
        this.setOperations(value.operations || [], false);
        this.alignPorts();
        this.alignTimestamp();
        this.alignSecrets();
    }

    // ------------------------------------------------------------- the WSDL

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

    /** The server reads the WSDL and gives the registration back with what it says; nothing is saved. */
    public readDescription(): void {
        this.loadingRelatedBackend = true;
        this.service.readSoapDescription({ ...this.entity, ...this.formGroup.value }).subscribe({
            next: (status) => {
                this.updateLastOperationStatus(status);
                this.noteAsked(status?.messages);
                if (status && status.hasErrorMessages !== true && status.result) {
                    this.formGroup.patchValue(status.result);
                    this.filter = "";
                    this.shown = "ALL";
                    this.setOperations(status.result.operations || [], true);
                    this.alignPorts();
                    this.alignTimestamp();
                    this.alignSecrets();
                }
            },
            error: () => { this.loadingRelatedBackend = false; },
            complete: () => { this.loadingRelatedBackend = false; }
        });
    }

    /** The ports of the WSDL, each with its service and its version of SOAP. */
    public ports: Choice<string>[] = [];
    /** The port chosen, as the key of its choice. */
    public portKey?: string;

    private static keyOf(serviceName?: string, portName?: string): string {
        return (serviceName ?? "") + "|" + (portName ?? "");
    }

    private alignPorts(): void {
        const described: SoapDescribedPort[] = this.formGroup.controls["describedPorts"].value || [];
        this.ports = described.map((x, i) => ({
            id: "Port" + i,
            label: x.serviceName + " / " + x.portName + " (" + (x.soapVersion === "SOAP_12" ? "SOAP 1.2" : "SOAP 1.1") + ")",
            value: GeboAISoapServiceAdminComponent.keyOf(x.serviceName, x.portName)
        }));
        this.portKey = GeboAISoapServiceAdminComponent.keyOf(this.formGroup.controls["serviceName"].value, this.formGroup.controls["portName"].value);
    }

    public get chosenPort(): SoapDescribedPort | undefined {
        return (this.formGroup.controls["describedPorts"].value || [])
            .find((x: SoapDescribedPort) => GeboAISoapServiceAdminComponent.keyOf(x.serviceName, x.portName) === this.portKey);
    }

    /** Another port has other operations, at another address: the WSDL is read again for it. */
    public onPortChosen(key: string): void {
        const port: SoapDescribedPort | undefined = (this.formGroup.controls["describedPorts"].value || [])
            .find((x: SoapDescribedPort) => GeboAISoapServiceAdminComponent.keyOf(x.serviceName, x.portName) === key);
        if (!port || (port.serviceName === this.formGroup.controls["serviceName"].value && port.portName === this.formGroup.controls["portName"].value)) {
            return;
        }
        this.portKey = key;
        this.formGroup.patchValue({ serviceName: port.serviceName, portName: port.portName });
        this.formGroup.markAsDirty();
        this.readDescription();
    }

    /** The address of the port chosen, when another is called. */
    public get portAddress(): string | undefined {
        const address = this.chosenPort?.address;
        return address && address !== this.formGroup.controls["endpointUrl"].value ? address : undefined;
    }

    public useAddress(address: string): void {
        this.formGroup.controls["endpointUrl"].setValue(address);
        this.formGroup.markAsDirty();
    }

    /**
     * When the address of the WSDL asked for credentials or for a client certificate, the
     * tab of the security is opened with them highlighted: once chosen, the WSDL is read with them.
     */
    private noteAsked(messages: GUserMessage[] | undefined): void {
        this.asks = descriptionAsks(messages);
        if (this.asks) {
            this.tab = "security";
            showAsked(this.asks === "CLIENT_CERTIFICATE" ? "CertificateAskedMessage" : "AuthenticationAskedMessage");
        }
    }

    public get asksCredentials(): boolean {
        return this.asks === "CREDENTIALS";
    }

    public get asksCertificate(): boolean {
        return this.asks === "CLIENT_CERTIFICATE";
    }

    public get soapVersionLabel(): string {
        const version = this.formGroup.controls["soapVersion"].value;
        return version === "SOAP_12" ? "SOAP 1.2" : version === "SOAP_11" ? "SOAP 1.1" : "";
    }

    /** the name, the target namespace and the SOAP version the WSDL gives, empty until it is read */
    public get describedAs(): string {
        return [this.formGroup.controls["describedTitle"].value, this.formGroup.controls["describedNamespace"].value, this.soapVersionLabel]
            .filter(x => !!x && `${x}`.trim().length > 0).join(" · ");
    }

    // ------------------------------------------------------------- the security

    public get authenticationType(): string | undefined {
        return this.formGroup.controls["authenticationType"].value || undefined;
    }

    public get takesSecret(): boolean {
        return !!this.authenticationType && this.authenticationType !== "NONE";
    }

    public get usernameToken(): boolean {
        return this.formGroup.controls["wssUsernameToken"].value === true;
    }

    public get signature(): boolean {
        return this.formGroup.controls["wssSignature"].value === true;
    }

    /** Another way takes other kinds of secret: the one chosen for the way before is left. */
    public onAuthenticationChosen(): void {
        this.formGroup.controls["secretCode"].setValue(null);
        if (this.authenticationType === "API_KEY" && !this.formGroup.controls["apiKeyLocation"].value) {
            this.formGroup.controls["apiKeyLocation"].setValue("HEADER");
        }
        this.formGroup.markAsDirty();
        this.alignSecrets();
    }

    /** A part of WS-Security switched on gets its usual settings. */
    public onWsSecurityChanged(): void {
        if (this.usernameToken && !this.formGroup.controls["wssPasswordType"].value) {
            this.formGroup.controls["wssPasswordType"].setValue("DIGEST");
        }
        if (this.signature) {
            if (!this.formGroup.controls["wssSignatureAlgorithm"].value) {
                this.formGroup.controls["wssSignatureAlgorithm"].setValue("RSA_SHA256");
            }
            if (!this.formGroup.controls["wssKeyReference"].value) {
                this.formGroup.controls["wssKeyReference"].setValue("BINARY_SECURITY_TOKEN");
            }
        }
        this.alignTimestamp();
        this.formGroup.markAsDirty();
        this.alignSecrets();
    }

    /**
     * Left unset, the server puts the timestamp in the header when a UsernameToken or a signature is
     * there: the box shows it ticked then, and unticking it leaves it out.
     */
    private alignTimestamp(): void {
        const control = this.formGroup.controls["wssTimestamp"];
        if ((control.value === null || control.value === undefined) && (this.usernameToken || this.signature)) {
            control.setValue(true, { emitEvent: false });
        }
    }

    public get timestampShown(): boolean {
        return this.formGroup.controls["wssTimestamp"].value === true;
    }

    /**
     * Required, as a validator of its own rather than Validators.required: the field reads that one once,
     * when it is built, for its mark, while here the mark follows the choices through [required].
     */
    private required: ValidatorFn = control => Validators.required(control);

    /** The fields each choice needs are required, and the secrets offered are the ones it takes. */
    private alignSecrets(): void {
        const needed: { [name: string]: boolean } = {
            secretCode: this.takesSecret,
            apiKeyName: this.authenticationType === "API_KEY",
            apiKeyLocation: this.authenticationType === "API_KEY",
            oauth2TokenUrl: this.authenticationType === "OAUTH2_CLIENT_CREDENTIALS",
            wssUsernameSecretCode: this.usernameToken,
            wssSignatureSecretCode: this.signature
        };
        Object.keys(needed).forEach(name => {
            const control = this.formGroup.controls[name];
            control.setValidators(needed[name] ? this.required : null);
            control.updateValueAndValidity({ emitEvent: false });
        });
        this.formGroup.updateValueAndValidity({ emitEvent: false });
        const httpKinds = this.authenticationType ? SECRETS_OF_AUTHENTICATION[this.authenticationType] ?? [] : [];
        this.httpSecret = this.secretField("secretCode", httpKinds);
        this.clientCertificate = this.secretField("clientCertificateSecretCode", CERTIFICATE_SECRETS);
        this.usernameSecret = this.secretField("wssUsernameSecretCode", USERNAME_SECRETS);
        this.signatureSecret = this.secretField("wssSignatureSecretCode", CERTIFICATE_SECRETS);
    }

    private secretField(control: string, kinds: SecretInfo.SecretTypeEnum[]): SecretField {
        const field = new SecretField();
        field.observable = kinds.length ? this.secretsOf(control, kinds, field) : of([]);
        // a custom secret is written by the installation and by no page
        const creatable = kinds.filter(x => x !== SecretInfo.SecretTypeEnum.CUSTOMSECRET);
        field.newAction = creatable.length ? newSecretActionRequest(SOAP_SECRETS_CONTEXT, this.entityName, this.entity, creatable) : undefined;
        return field;
    }

    /** The secrets of the SOAP web services of the kinds given, plus the stored one when it is not among them. */
    private secretsOf(control: string, kinds: SecretInfo.SecretTypeEnum[], field: SecretField): Observable<SecretInfo[]> {
        return this.secretsService.getSecretsByContextCode(SOAP_SECRETS_CONTEXT).pipe(map(secrets => {
            const offered = (secrets || []).filter(x => !!x.secretType && kinds.includes(x.secretType));
            const stored: string | undefined = this.formGroup.controls[control].value || undefined;
            field.goneCode = stored && !offered.find(x => x.code === stored) ? stored : undefined;
            return field.goneCode ? [...offered, { code: field.goneCode, description: field.goneCode }] : offered;
        }));
    }

    /** Whether the secret stored in the field is not among the ones offered. */
    public isGone(field: SecretField, control: string): boolean {
        return !!field.goneCode && this.formGroup.controls[control].value === field.goneCode;
    }

    // ------------------------------------------------------------- the operations

    private setOperations(operations: SoapOperation[], changed: boolean): void {
        this.operations = operations.map(x => ({ ...x }));
        this.formGroup.controls["operations"].setValue(this.operations);
        if (changed) {
            this.formGroup.markAsDirty();
        }
        this.showOperations();
    }

    /** Applies the filter: each word of it is in the name, the action or the words of the operation. */
    public showOperations(): void {
        const words = this.filter.toLowerCase().split(/\s+/).filter(x => !!x);
        this.shownOperations = this.operations.filter(x => {
            if ((this.shown === "CHOSEN" && !x.exported) || (this.shown === "NEW" && !x.added) || (this.shown === "GONE" && !x.removed)) {
                return false;
            }
            const text = [x.name, x.operationName, x.soapAction, x.description, x.ownDescription].filter(y => !!y).join(" ").toLowerCase();
            return words.every(word => text.includes(word));
        });
    }

    public get chosenCount(): number {
        return this.operations.filter(x => x.exported).length;
    }

    public canBeChosen(operation: SoapOperation): boolean {
        return !operation.notUsableWhy && !operation.removed;
    }

    /** One that cannot be chosen can still be left. */
    public canBeTicked(operation: SoapOperation): boolean {
        return operation.exported === true || this.canBeChosen(operation);
    }

    public choose(operation: SoapOperation, chosen: boolean): void {
        operation.exported = chosen && this.canBeChosen(operation);
        this.operationsChanged();
    }

    /** Chooses, or leaves, the operations shown: all of them when nothing is filtered. */
    public chooseShown(chosen: boolean): void {
        this.shownOperations.filter(x => !chosen || this.canBeChosen(x)).forEach(x => x.exported = chosen);
        this.operationsChanged();
    }

    /** Sets what comes before each call of an operation. */
    public confirm(operation: SoapOperation, confirmation: SoapOperation.ConfirmationEnum): void {
        operation.confirmation = confirmation;
        this.operationsChanged();
    }

    /** The same for the chosen ones among the operations shown: all the chosen ones when nothing is filtered. */
    public confirmShown(confirmation: SoapOperation.ConfirmationEnum | null): void {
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
    public shortOf(confirmation: Choice<SoapOperation.ConfirmationEnum> | undefined): string {
        return (confirmation?.label ?? "").split(":")[0];
    }

    /** The name the tool has for the agents. */
    public toolName(operation: SoapOperation): string {
        return (this.formGroup.controls["exportingPrefix"].value || "") + (operation.name || "");
    }

    /** How the operation is called: its style and its SOAP action. */
    public callOf(operation: SoapOperation): string {
        return [operation.style === "RPC" ? "rpc" : "document", operation.soapAction].filter(x => !!x).join(" · ");
    }

    /** The ACL of the web service, as the form holds it: what its operations take when they have no list of their own. */
    public get serviceAclAliases(): number[] {
        return this.formGroup.controls["aclAliases"].value ?? [];
    }

    public editOperation(operation: SoapOperation): void {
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

    override findByCode(code: string): Observable<SoapServiceConfig | null> {
        return this.service.findSoapServiceConfigByCode(code).pipe(map(r => r.result || null));
    }

    override save(value: SoapServiceConfig): Observable<SoapServiceConfig> {
        return this.service.updateSoapServiceConfig(value).pipe(map(r => {
            this.updateLastOperationStatus(r);
            this.noteAsked(r.messages);
            return r.result || value;
        }));
    }

    override insert(value: SoapServiceConfig): Observable<SoapServiceConfig> {
        return this.service.insertSoapServiceConfig(value).pipe(map(r => {
            this.updateLastOperationStatus(r);
            this.noteAsked(r.messages);
            return r.result || value;
        }));
    }

    override delete(value: SoapServiceConfig): Observable<boolean> {
        return this.service.deleteSoapServiceConfig(value).pipe(map(r => {
            this.assignBackendMessages(r.messages);
            return r.result === true;
        }));
    }

    override canBeDeleted(value: SoapServiceConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }
}
