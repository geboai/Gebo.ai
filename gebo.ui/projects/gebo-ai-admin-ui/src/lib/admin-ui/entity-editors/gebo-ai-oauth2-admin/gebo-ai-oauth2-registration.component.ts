import { Component, forwardRef, Inject, inject, Injector, Input, ChangeDetectionStrategy } from "@angular/core";
import { AbstractControl, FormControl, FormGroup, Validators } from "@angular/forms";
import { AuthProviderDto, BASE_PATH, OAuth2AdminControllerService, Oauth2ProviderModifiableData } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAITranslationService, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { map, Observable, of } from "rxjs";
const frontendRedirectRelativeUris: string[] = ["/ui/oauth2-land", "/ui/chat", "/"];
const frontendRefererUris: string[] = ["/ui/login"];
const backendRedirectRelativeUris: string[] = ["/login/oauth2/code/{registrationId}"];
const backendRefererUris: string[] = ["/oauth2/authorization/{registrationId}"];

@Component({
    selector: "gebo-ai-oauth2-registration-component",
    templateUrl: "gebo-ai-oauth2-registration.component.html",
    standalone: false, changeDetection: ChangeDetectionStrategy.Eager,
 providers: [ 
        { provide: GEBO_AI_MODULE, useValue: "GeboAIOauth2RegistrationModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIOauth2RegistrationComponent),
        multi: false  }
    ]
})
export class GeboAIOauth2RegistrationComponent extends BaseEntityEditingComponent<Oauth2ProviderModifiableData> {
    protected override entityName: string = "Oauth2ProviderRegistration";
    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        authProvider: new FormControl(),
        providerConfiguration: new FormGroup({
            provider: new FormControl(),
            authorizationUri: new FormControl(),
            tokenUri: new FormControl(),
            userInfoUri: new FormControl(),
            userNameAttribute: new FormControl(),
            introspectionUri: new FormControl(),
            issuerUri: new FormControl(),
            jwkSetUri: new FormControl(),
            revocationUri: new FormControl()
        }),
        oauth2ClientContent: new FormControl(),
        authClientMethod: new FormControl(),
        authGrantType: new FormControl(),
        configurationType: new FormControl(),
        userMatching: new FormControl(),
        resourceServerAudiences: new FormControl(),
        description: new FormControl(),
        readOnly: new FormControl()
    });
    protected redirectUrls: string[] = [];
    protected refererUrls: string[] = [];
    protected currentProvider?: AuthProviderDto.ProviderEnum;
    protected currentConfigurationType?: Oauth2ProviderModifiableData.ConfigurationTypeEnum;
    /** The accepted audiences as typed, one line of comma separated values. */
    protected audiencesText: string = "";
    @Input() oauth2ChoosableScopes: { code: string, description: string }[] = [];
    @Input() oauth2MandatoryScopes: { code: string, description: string }[] = [];
    protected providers: {
        code?: AuthProviderDto.ProviderEnum,
        description?: string
    }[] = [];
    protected authClientMethodData: { code: Oauth2ProviderModifiableData.AuthClientMethodEnum, description: string }[] = [];
    protected authGrantTypeData: { code: Oauth2ProviderModifiableData.AuthGrantTypeEnum, description: string }[] = [];
    private translationService = inject(GeboAITranslationService);
    private moduleId = inject(GEBO_AI_MODULE, { optional: true });
    /** The configuration purposes, built here rather than in the template, translated as the template's texts are. */
    private purposeTexts: { [id: string]: string } = {
        AuthenticationPurposeOption: "Authentication",
        IntegrationPurposeOption: "Integration client"
    };
    protected configurationTypesData: { code: Oauth2ProviderModifiableData.ConfigurationTypeEnum, description: string }[] = this.buildConfigurationTypesData();
    /** The providers as the backend describes them: it says which ones tell a login name. */
    private providersInfo: AuthProviderDto[] = [];
    /** How a login configuration matches its users, built here and translated as the purposes are; {count} is filled in. */
    private matchingTexts: { [id: string]: string } = {
        EmailMatchingOption: "E-mail",
        LoginNameMatchingOption: "Login name",
        UsersLockMessage: "Users of this configuration: {count}. How users are matched and the purpose can change, and the configuration can be deleted, only when no user references it.",
        UsesLockMessage: "Used by: {uses}. The purpose can change, and the configuration can be deleted, only when nothing uses it.",
        UsesDeletionLockMessage: "Used by: {uses}. The configuration can be deleted only when nothing uses it."
    };
    protected userMatchingData: { code: Oauth2ProviderModifiableData.UserMatchingEnum, description: string }[] = this.buildUserMatchingData();
    /** How many users reference this configuration: with any, its matching, its purpose and its deletion are locked. */
    protected userCount: number = 0;
    /** What uses this configuration, as the backend tells it: with anything, its deletion is locked, and the purpose of a login configuration. */
    protected usedBy: string[] = [];
    /** The purpose the configuration was loaded with: only the uses of a login configuration lock its purpose. */
    private loadedConfigurationType?: Oauth2ProviderModifiableData.ConfigurationTypeEnum;
    protected readonly: boolean = false;
    // 'facebook' | 'google' | 'github' | 'microsoft' | 'linkedin' | 'amazon' | 'twitter' | 'slack' | 'x' | 'apple' | 'oauth2_generic' 

    public constructor(
        @Inject(BASE_PATH) private basePath: string,
        injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService: GeboUIOutputForwardingService,
        private oauth2ControllerService: OAuth2AdminControllerService) {
        super(injector, geboFormGroupsService, confirmationService, geboUIActionRoutingService, outputForwardingService);
        this.formGroup.valueChanges.subscribe((value: Oauth2ProviderModifiableData) => {
            this.readonly = (value as any)["readOnly"] === true;
            if (this.currentProvider !== value.authProvider) {
                this.currentProvider = value.authProvider;
                this.modifyValidation(value, this.mode);
                this.userMatchingData = this.buildUserMatchingData();


            }
            // audiences are checked only when a token is presented to the API, which is
            // what an authentication configuration is for
            this.currentConfigurationType = value.configurationType;
            this.alignUserMatching();
        });
    }
    protected get hasUsers(): boolean {
        return this.userCount > 0;
    }
    /** The line that says why the matching, the purpose and the deletion are locked. */
    protected get usersLockText(): string {
        return this.matchingTexts["UsersLockMessage"].split("{count}").join(String(this.userCount));
    }
    protected get hasUses(): boolean {
        return this.usedBy.length > 0;
    }
    /** A login configuration stays one while it is used; another one may change purpose. */
    protected get purposeLockedByUses(): boolean {
        return this.hasUses && this.loadedConfigurationType === "AUTHENTICATION";
    }
    /** The line that says what uses the configuration, and so why the deletion, and the purpose of a login configuration, are locked. */
    protected get usesLockText(): string {
        const message = this.purposeLockedByUses ? "UsesLockMessage" : "UsesDeletionLockMessage";
        return this.matchingTexts[message].split("{uses}").join(this.usedBy.join("; "));
    }
    /**
     * By e-mail always, by login name only for a provider that tells one. Until the providers
     * are loaded both are offered, so that a stored choice is shown.
     */
    private buildUserMatchingData(): { code: Oauth2ProviderModifiableData.UserMatchingEnum, description: string }[] {
        const provider = this.providersInfo.find(x => x.provider === this.currentProvider);
        const data: { code: Oauth2ProviderModifiableData.UserMatchingEnum, description: string }[] = [
            { code: "EMAIL", description: this.matchingTexts["EmailMatchingOption"] }];
        if (!provider || provider.loginNameMatchingAvailable === true) {
            data.push({ code: "LOGIN_NAME", description: this.matchingTexts["LoginNameMatchingOption"] });
        }
        return data;
    }
    /**
     * A login configuration matches its users by e-mail unless it says otherwise, and by login
     * name only where the provider tells one: the backend refuses the rest without saying why.
     */
    private alignUserMatching(): void {
        if (this.currentConfigurationType !== "AUTHENTICATION" || this.hasUsers) {
            return;
        }
        const control = this.formGroup.controls["userMatching"];
        if (!control.value || !this.userMatchingData.find(x => x.code === control.value)) {
            control.setValue("EMAIL", { emitEvent: false });
        }
    }
    protected override onNewData(actualValue: Oauth2ProviderModifiableData): void {
        this.userMessages = [{
            summary: "Security warning",
            detail: "Oauth2 client registration data will be crypted inside the database, pay attention on handling it, a misconfiguration can leave your system on being unusable from some users",
            severity: "warning"
        }];
        this.audiencesText = "";
        this.userCount = 0;
        this.usedBy = [];
        this.loadedConfigurationType = undefined;
        actualValue.readOnly = false;
        this.formGroup.controls["readOnly"].setValue(false);
    }
    /** Keeps the control and the line the administrator types in step. */
    protected audiencesChanged(text: string): void {
        this.audiencesText = text;
        const audiences = (text ?? "").split(",").map(x => x.trim()).filter(x => x.length > 0);
        this.formGroup.controls["resourceServerAudiences"].setValue(audiences.length ? audiences : null);
    }

    protected cat(base: string, relative: string, id?: string): string {
        return base + (id ? relative.replaceAll("{registrationId}", id) : relative);
    }
    protected override onLoadedPersistentData(actualValue: Oauth2ProviderModifiableData): void {
        this.audiencesText = (actualValue.resourceServerAudiences ?? []).join(", ");
        this.userCount = actualValue.userCount ?? 0;
        this.usedBy = actualValue.usedBy ?? [];
        this.loadedConfigurationType = actualValue.configurationType;
        const registrationId = actualValue.code;
        const baseUIPath = window.document.location.origin;
        this.redirectUrls = [...frontendRedirectRelativeUris.map(x => this.cat(baseUIPath, x, registrationId)), ...backendRedirectRelativeUris.map(x => this.cat(this.basePath, x, registrationId))];
        this.refererUrls = [...frontendRefererUris.map(x => this.cat(baseUIPath, x, registrationId)), ...backendRefererUris.map(x => this.cat(this.basePath, x, registrationId))];
        this.readonly = actualValue?.readOnly === true;
        this.userMessages = [{
            summary: "Security warning",
            detail: "Oauth2 client registration data will be crypted inside the database, pay attention on handling it, a misconfiguration can leave your system on being unusable from some users",
            severity: "warning"
        }];
        if (this.readonly === true) {
            this.userMessages = [{
                summary: "Security warning",
                detail: "These oauth2 configurations are inserted in the configuration files of this software and not completely visible and manageable here for security reasons",
                severity: "warning"
            }];
        }
    }
    private modifyValidation(value: Oauth2ProviderModifiableData, mode: "NEW" | "EDIT" | "EDIT_OR_NEW") {
        if (mode === "NEW") {
            if ((value.authProvider === 'oauth2_generic')) {
                this.formGroup.controls["providerConfiguration"].enable();
                this.switchMandatory(this.formGroup.controls["providerConfiguration"], true);
                const providerConfiguration = this.formGroup.controls["providerConfiguration"] as FormGroup;
                // not in the form, so never filled: an OpenID Connect login names the user by
                // "sub" when it is empty
                providerConfiguration.controls["userNameAttribute"].clearValidators();
                providerConfiguration.controls["userNameAttribute"].updateValueAndValidity();
                providerConfiguration.controls["provider"].setValue(value.authProvider);
            } else {
                this.formGroup.controls["providerConfiguration"].disable();
                this.switchMandatory(this.formGroup.controls["providerConfiguration"], false);
            }
        } else {

        }
    }
    switchMandatory(ctrl: AbstractControl<any, any>, required: boolean) {
        ctrl.clearValidators();
        if (required === true) {
            ctrl.setValidators(Validators.required);
        }
        if (ctrl instanceof FormGroup) {
            const fg = ctrl as FormGroup;
            Object.values(fg.controls).forEach(_ctrl => {
                this.switchMandatory(_ctrl, required);
            });
        }
    }
    private buildConfigurationTypesData(): { code: Oauth2ProviderModifiableData.ConfigurationTypeEnum, description: string }[] {
        return [{ code: "AUTHENTICATION", description: this.purposeTexts["AuthenticationPurposeOption"] },
        { code: "INTEGRATION", description: this.purposeTexts["IntegrationPurposeOption"] }];
    }

    /** Translates the configuration purposes, then the options showing them. */
    private translatePurposeTexts(): void {
        const moduleId = Array.isArray(this.moduleId) ? this.moduleId[0] : this.moduleId;
        if (!moduleId) return;
        const items = Object.entries(this.purposeTexts).map(([id, label]) => ({ id, label }));
        this.translationService.translateMenuItems(moduleId, this.entityName, items).subscribe(translated => {
            const texts = { ...this.purposeTexts };
            translated.forEach(x => {
                if (x.id && x.label) texts[x.id] = x.label;
            });
            this.purposeTexts = texts;
            this.configurationTypesData = this.buildConfigurationTypesData();
        });
    }

    /** Translates the matching texts, then the options showing them. */
    private translateMatchingTexts(): void {
        const moduleId = Array.isArray(this.moduleId) ? this.moduleId[0] : this.moduleId;
        if (!moduleId) return;
        const items = Object.entries(this.matchingTexts).map(([id, label]) => ({ id, label }));
        this.translationService.translateMenuItems(moduleId, this.entityName, items).subscribe(translated => {
            const texts = { ...this.matchingTexts };
            translated.forEach(x => {
                if (x.id && x.label) texts[x.id] = x.label;
            });
            this.matchingTexts = texts;
            this.userMatchingData = this.buildUserMatchingData();
        });
    }

    override ngOnInit(): void {
        super.ngOnInit();
        this.translatePurposeTexts();
        this.translateMatchingTexts();
        this.loadingRelatedBackend = true;
        this.oauth2ControllerService.getProviders().subscribe({
            next: (providers) => {
                this.providers = providers.map(x => {
                    return { code: x.provider, description: x.description };
                });
                this.providersInfo = providers;
                this.userMatchingData = this.buildUserMatchingData();
                this.alignUserMatching();
            },
            complete: () => {
                this.loadingRelatedBackend = false;
            }
        })
    }
    override findByCode(code: string): Observable<Oauth2ProviderModifiableData | null> {
        return this.oauth2ControllerService.findOauth2ProviderRegistrationByRegistrationId(code);
    }
    override save(value: Oauth2ProviderModifiableData): Observable<Oauth2ProviderModifiableData> {
        if (value?.authProvider !== "oauth2_generic") {
            value.providerConfiguration = undefined;
        }
        if (!value.readOnly) {
            value.readOnly = false;
        }
        return this.oauth2ControllerService.updateOauth2ProviderRegistration(value);
    }
    override insert(value: Oauth2ProviderModifiableData): Observable<Oauth2ProviderModifiableData> {
        if (value?.authProvider !== "oauth2_generic") {
            value.providerConfiguration = undefined;
        }
        if (!value.readOnly) {
            value.readOnly = false;
        }
        return this.oauth2ControllerService.insertOauth2ProviderRegistration(value);
    }
    override delete(value: Oauth2ProviderModifiableData): Observable<boolean> {
        if (value?.authProvider !== "oauth2_generic") {
            value.providerConfiguration = undefined;
        }
        if (!value.readOnly) {
            value.readOnly = false;
        }
        return this.oauth2ControllerService.deleteOauth2ProviderRegistration(value).pipe(map(x => true));
    }
    override canBeDeleted(value: Oauth2ProviderModifiableData): Observable<{ canBeDeleted: boolean; message: string; messageId?: string; }> {
        if ((value?.userCount ?? 0) > 0) {
            // the backend refuses this deletion without saying why
            return of({ canBeDeleted: false, message: "This configuration has users: it can be deleted only when no user references it." });
        }
        if ((value?.usedBy?.length ?? 0) > 0) {
            // its own id: messages are translated by id, and the users one has the default
            return of({ canBeDeleted: false, message: "This configuration is in use: it can be deleted only when nothing uses it.", messageId: "CANNOT-DELETE-IN-USE" });
        }
        return of({ canBeDeleted: true, message: "" })
    }
}


