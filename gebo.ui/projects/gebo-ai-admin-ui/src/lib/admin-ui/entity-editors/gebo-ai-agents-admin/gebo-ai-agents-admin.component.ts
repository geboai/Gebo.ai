import { Component, forwardRef, inject, Injector, ChangeDetectionStrategy } from "@angular/core";
import { AbstractControl, FormControl, FormGroup } from "@angular/forms";
import { AgentServiceDescriptor, AIToolsAndResourcesLibraryType, LibraryToolCollision, ChatModelsControllerService, ConfigurationEntryGBaseChatModelConfig, FunctionsLookupControllerService, GAgentConfig, GAgentRole, GAgentsNetwork, GBaseChatModelConfig, GBaseObject, GeboAgentAdminControllerService, GeboAgentsNetworkAdminControllerService, GLookupEntry, GPromptTemplateConfig, ToolSourceInfo } from "@gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, ExtendedConfirmation, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAITranslationService, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@gebo.ai/reusable-ui";
import { ConfirmationService, ToastMessageOptions } from "@openng/optimus-ui/api";
import { catchError, debounceTime, forkJoin, map, merge, Observable, of, Subject, switchMap, take, tap } from "rxjs";
import { ChatModelParametersControls, ThinkingOptionItem } from "../controls/standard-chat-model-settings/chat-model-parameters-controls";
const systemAgentService:ToastMessageOptions={id:"systemAgentService",summary:"Default system agent",detail:"This is a default system generated agent, you cannot change its configuration",severity:"warn",life:5000};
@Component({
    selector: "gebo-ai-agent-admin-component",
    templateUrl: "gebo-ai-agents-admin.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIAgentsAdminModule", multi: false },
    {
        provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIAgentsAdminComponent),
        multi: false
    }]
})
export class GeboAIAgentsAdminComponent extends BaseEntityEditingComponent<GAgentConfig> {
    protected override entityName: string = "GAgentConfig";
    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        userModified: new FormControl(),
        userCreated: new FormControl(),
        dateModified: new FormControl(),
        dateCreated: new FormControl(),
        agentServiceId: new FormControl(),
        // required, as the main loop prompt, only when the service builds prompts: the
        // template binds it (isBuildingPrompts)
        agentRoleCode: new FormControl(),
        agentType: new FormControl(),
        adaptedAgentNetworkCode: new FormControl(),
        agentNetworkServiceCode: new FormControl(),
        mainLoopPromptUseCode: new FormControl(),
        customLoopPrompt: new FormControl(),
        completeEvaluationPromptUseCode: new FormControl(),
        completeEvaluationPrompt: new FormControl(),
        subscribeAllTools: new FormControl(),
        chatModelReference: new FormControl(),
        useDefaultChatModel: new FormControl(),
        topP: new FormControl(),
        accessibleGroups: new FormControl(),
        accessibleUsers: new FormControl(),
        accessibleToAll: new FormControl(),
        enabledFunctions: new FormControl(),
        excludedToolSources: new FormControl(),
        // the tools this agent runs only once a person allows each call
        toolsNeedingConfirmation: new FormControl(),
        // the ones of them whose calls are action requests: decided later, the agent going on
        toolsRequestedAsActions: new FormControl(),
        libraryTypeIds: new FormControl(),
        // every library the installation has, but the ones left out
        subscribeAllLibraries: new FormControl(),
        excludedLibraryTypeIds: new FormControl(),
        aclAliases: new FormControl(),
        defaultConfiguration: new FormControl(),
        temperature: new FormControl(),
        thinking: new FormControl(),
        readOnly: new FormControl(),
        // how long the conditions this agent waits for keep waiting, and whether the run goes on then
        conditionsExpiry: new FormGroup({
            expiryMinutes: new FormControl(),
            expiryUnblocks: new FormControl()
        })

    });
    protected chatModelsData: ConfigurationEntryGBaseChatModelConfig[] = [];
    protected agentTypes: GBaseObject[] = [];
    /** The roles an agent can take: one is needed when the agent's service builds prompts. */
    protected roles: GAgentRole[] = [];
    /** The services with their types and kinds, by service id. */
    protected serviceDescriptors: AgentServiceDescriptor[] = [];
    /** The networks an adapter service can run as one agent. */
    protected networks: GBaseObject[] = [];
    /** The registered tool sources, by description: the ones an auto-mounting agent may leave out. */
    protected toolSources: ToolSourceInfo[] = [];
    // every registered tool, to pick the ones a person confirms each call of
    protected toolChoices: GLookupEntry[] = [];
    /** The names of the tools that call outside the platform: the ones an action request can perform later. */
    private externalTools: Set<string> = new Set<string>();
    /** The confirmed tools that can be action requests, as the form stands. */
    protected actionRequestChoices: GLookupEntry[] = [];
    /** The library types of tools and resources this installation manages: the ones an agent works with, whole. */
    protected libraryTypes: AIToolsAndResourcesLibraryType[] = [];
    /** The tools of the libraries having the name of another tool this agent mounts, as the form stands. */
    protected toolCollisions: LibraryToolCollision[] = [];
    private readonly collisionsCheck = new Subject<void>();
    protected promptLoadingObservable: Observable<GPromptTemplateConfig[]> = of([]);
    protected defaultChatModel?: ConfigurationEntryGBaseChatModelConfig;
    protected isChooseChatModel: boolean = false;
    protected thinkingOptions: { code: GBaseChatModelConfig.ThinkingEnum, description: string }[] = [{ code: "NO_THINKING", description: "Disabled" }, { code: "AUTO", description: "Automatic" }, { code: "LOW_THINKING", description: "Low" }, { code: "MEDIUM_THINKING", description: "Medium" }, { code: "HIGH_THINKING", description: "High" }];
    /**
     * The agent's temperature, top_p and thinking controls as the integration of its
     * chat model - the chosen one, or the default one - tells.
     */
    protected parameters: ChatModelParametersControls;
    /** The thinking choices offered for the agent's chat model. */
    protected offeredThinkingOptions: ThinkingOptionItem[] = this.thinkingOptions;
    public constructor(injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        protected myConfirmationService: ConfirmationService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService: GeboUIOutputForwardingService,
        private agentsAdminService: GeboAgentAdminControllerService,
        private geboChatModelsService: ChatModelsControllerService,
        private networksService: GeboAgentsNetworkAdminControllerService,
        private functionsLookupService: FunctionsLookupControllerService) {
        super(injector, geboFormGroupsService, myConfirmationService, geboUIActionRoutingService, outputForwardingService);
        this.parameters = new ChatModelParametersControls(this.formGroup, this.geboChatModelsService,
            () => this.offeredThinkingOptions = this.parameters.thinkingOptions(this.thinkingOptions), undefined,
            () => this.agentChatModel()?.configuration?.thinking);
        merge(this.formGroup.controls["chatModelReference"].valueChanges, this.formGroup.controls["useDefaultChatModel"].valueChanges)
            .subscribe(() => this.agentChatModelChanged());
        this.formGroup.controls["toolsNeedingConfirmation"].valueChanges.subscribe(() => this.offerActionRequests());
        // every tool, or the tools chosen: the picker carries the switch and disables
        // the choice while every tool is mounted
        this.formGroup.controls["agentServiceId"].valueChanges.subscribe(agentServiceId => {
            if (agentServiceId) {
                // the templates of the service, kept whole: customizing copies the chosen one
                this.promptLoadingObservable = this.agentsAdminService.getPromptTemplatesByAgentId(agentServiceId).pipe(
                    tap(templates => this.promptTemplates = templates || []),
                    map(x => { return x?.map(y => { y.code = y.promptUse; y.description = y.description || y.promptUse; return y; }) }));
            }
            this.followServiceKind(agentServiceId);
        });
        // the adapted network tells the network service (its factory) that runs it
        this.formGroup.controls["adaptedAgentNetworkCode"].valueChanges.subscribe(code => {
            if (!code) {
                if (this.formGroup.controls["agentNetworkServiceCode"].value) {
                    this.formGroup.controls["agentNetworkServiceCode"].setValue(null);
                }
                return;
            }
            this.networksService.getAgentsNetworkByCode(code).subscribe({
                next: (network: GAgentsNetwork | null) => {
                    const factoryId = network?.agentsNetworkServiceFactoryId || null;
                    console.debug("[agents-admin] adapted network " + code + " runs on " + factoryId);
                    if (this.formGroup.controls["agentNetworkServiceCode"].value !== factoryId) {
                        this.formGroup.controls["agentNetworkServiceCode"].setValue(factoryId);
                    }
                },
                error: (error) => console.error("Cannot read the adapted network " + code, error)
            });
        });
        // a library's tool takes the place of a mounted tool of its name: the administrator
        // is told while editing what would be lost
        merge(this.collisionsCheck, ...["agentServiceId", "libraryTypeIds", "subscribeAllLibraries", "excludedLibraryTypeIds", "enabledFunctions", "subscribeAllTools", "excludedToolSources"]
            .map(name => this.formGroup.controls[name].valueChanges))
            .pipe(debounceTime(300), switchMap(() => this.checkToolCollisions()))
            .subscribe(collisions => this.toolCollisions = collisions);
        // the custom prompt is edited only while the agent has one: otherwise the editor
        // is disabled and the standard template is chosen
        this.formGroup.controls["customLoopPrompt"].valueChanges.subscribe(() => this.syncPromptControls());
        this.syncPromptControls();
        // the chat model is chosen while the default one is not used; the template makes
        // it required for the agents building prompts
        this.formGroup.controls["useDefaultChatModel"].valueChanges.subscribe(
            x => {
                this.isChooseChatModel = x === true;
                this.setControlEnabled("chatModelReference", !this.isChooseChatModel);
            }
        );
    }
    /**
     * A network adapter service runs a whole network as one agent: the configuration says
     * which network, and the agent type says so. Not known until the services are loaded: a
     * new agent opened with its values already there would lose the network it runs.
     */
    private followServiceKind(agentServiceId: string | null | undefined): void {
        if (!this.serviceDescriptors.length) {
            return;
        }
        const adapter = this.isNetworkAdapterService(agentServiceId);
        const agentType = adapter ? "AGENTS_NETWORK" : "AGENT";
        if (this.formGroup.controls["agentType"].value !== agentType) {
            console.debug("[agents-admin] service " + agentServiceId + " makes the agent type " + agentType);
            this.formGroup.controls["agentType"].setValue(agentType);
        }
        if (!adapter && (this.formGroup.controls["adaptedAgentNetworkCode"].value || this.formGroup.controls["agentNetworkServiceCode"].value)) {
            this.formGroup.controls["adaptedAgentNetworkCode"].setValue(null);
            this.formGroup.controls["agentNetworkServiceCode"].setValue(null);
        }
    }
    protected override onLoadedPersistentData(actualValue: GAgentConfig): void {
        if (actualValue?.readOnly===true) {
            this.userMessages=[systemAgentService];
        }
        super.onLoadedPersistentData(actualValue);
        this.collisionsCheck.next();
        this.agentChatModelChanged();
    }
    /** The chat model configuration the agent runs on: the default one, or the one chosen. */
    private agentChatModel(): ConfigurationEntryGBaseChatModelConfig | undefined {
        if (this.formGroup.controls["useDefaultChatModel"].value === true) {
            return this.defaultChatModel;
        }
        const reference = this.formGroup.controls["chatModelReference"].value;
        return reference ? this.chatModelsData.find(x => x.objectReference?.code === reference.code
            && x.objectReference?.className === reference.className) : undefined;
    }
    /** Asks what the agent's chat model takes of temperature, top_p and thinking. */
    private agentChatModelChanged(): void {
        const model = this.agentChatModel();
        this.parameters.chosen(model?.configuration?.modelTypeCode, model?.configuration?.choosedModel as any);
    }
    override ngOnDestroy(): void {
        super.ngOnDestroy();
        this.parameters.destroy();
    }
    /** The libraries mounting every library adds: the ones mounted only when named are not among them. */
    protected librariesMountedByEveryLibrary(): AIToolsAndResourcesLibraryType[] {
        return this.libraryTypes.filter(type => type.mountedOnlyWhenAsked !== true);
    }

    /** The libraries an agent gets only by naming them, for the hint of mounting every library. */
    protected librariesMountedOnlyWhenNamed(): string {
        return this.libraryTypes.filter(type => type.mountedOnlyWhenAsked === true)
            .map(type => type.description || type.id).join(", ");
    }

    /** The collisions of the agent as the form stands, saved or not; none with no library. */
    private checkToolCollisions(): Observable<LibraryToolCollision[]> {
        const agent: GAgentConfig = { ...this.entity, ...this.formGroup.getRawValue() };
        if ((!agent.libraryTypeIds?.length && agent.subscribeAllLibraries !== true) || !agent.agentServiceId) {
            return of([]);
        }
        return this.agentsAdminService.checkAgentToolCollisions(agent).pipe(
            tap(collisions => console.debug("[agents-admin] " + (collisions?.length || 0) + " tool collision(s)")),
            map(collisions => collisions || []),
            catchError(error => {
                console.error("Cannot check the tool collisions of the agent", error);
                return of([]);
            }));
    }
    /**
     * Enables or disables a form control. Whether it is required is bound in the
     * template: a disabled control is not validated.
     *
     * @param ctrlName Name of the form control
     * @param enabled Whether the control should be enabled
     */
    private setControlEnabled(ctrlName: string, enabled: boolean) {
        const ctrl = this.formGroup.controls[ctrlName];
        if (ctrl.enabled !== enabled) {
            if (enabled === true) {
                ctrl.enable();
            } else {
                ctrl.disable();
            }
        }
        this.formGroup.updateValueAndValidity();
    }
    /**
     * Offers as action requests the confirmed tools that call outside the platform; one
     * already chosen stays listed while it is confirmed, whatever is registered now.
     */
    private offerActionRequests(): void {
        const confirmed: string[] = this.formGroup.controls["toolsNeedingConfirmation"].value ?? [];
        const control = this.formGroup.controls["toolsRequestedAsActions"];
        const chosen: string[] = control.value ?? [];
        this.actionRequestChoices = confirmed.filter(x => this.externalTools.has(x) || chosen.includes(x))
            .map(x => this.toolChoices.find(y => y.code === x) ?? { code: x });
        const kept = chosen.filter(x => confirmed.includes(x));
        if (kept.length !== chosen.length) {
            control.setValue(kept);
        }
    }

    override ngOnInit(): void {
        super.ngOnInit();
        this.loadingRelatedBackend = true;
        const observables: [Observable<ConfigurationEntryGBaseChatModelConfig[]>, Observable<GBaseObject[]>, Observable<GAgentRole[]>, Observable<AgentServiceDescriptor[]>, Observable<GBaseObject[]>, Observable<ToolSourceInfo[]>, Observable<AIToolsAndResourcesLibraryType[]>, Observable<GLookupEntry[]>, Observable<GLookupEntry[]>] =
            [this.geboChatModelsService.getRuntimeConfiguredChatModels(), this.agentsAdminService.getAgentsChoices(), this.agentsAdminService.getAgentRoles(), this.networksService.getAgentServices(), this.networksService.getAgentsNetwork(), this.functionsLookupService.getToolSourceInfos(), this.functionsLookupService.getAIToolsAndResourcesLibraryType(), this.functionsLookupService.getAllFunctions(), this.functionsLookupService.getAllLocalFunctions()];
        forkJoin(observables).subscribe({
            next: (values) => {
                this.chatModelsData = values[0];
                if (values[0]) {
                    this.defaultChatModel = values[0].find(x => x.configuration?.defaultModel === true);
                }
                this.agentChatModelChanged();
                this.agentTypes = values[1];
                this.roles = values[2] || [];
                this.serviceDescriptors = values[3] || [];
                if (this.formGroup.controls["agentServiceId"].value) {
                    this.followServiceKind(this.formGroup.controls["agentServiceId"].value);
                }
                this.networks = values[4] || [];
                this.toolSources = [...(values[5] || [])].sort((a, b) => (a.description || a.id || "").localeCompare(b.description || b.id || ""));
                this.libraryTypes = [...(values[6] || [])].sort((a, b) => (a.description || a.id || "").localeCompare(b.description || b.id || ""));
                this.toolChoices = [...(values[7] || [])].sort((a, b) => (a.code || "").localeCompare(b.code || ""));
                const local = new Set((values[8] || []).map(x => x.code || ""));
                this.externalTools = new Set(this.toolChoices.map(x => x.code || "").filter(x => !local.has(x)));
                this.offerActionRequests();
                console.debug("[agents-admin] " + this.agentTypes.length + " service(s), " + this.roles.length + " role(s), "
                    + this.serviceDescriptors.length + " descriptor(s), " + this.networks.length + " network(s), "
                    + this.toolSources.length + " tool source(s), " + this.libraryTypes.length + " library type(s)");
            },
            complete: () => {
                this.loadingRelatedBackend = false;
            }

        });
    }
    /**
     * Copies the agent and goes on editing the copy in place of the original: this is
     * also how a read-only system agent becomes an agent that can be changed. Opened
     * from a network participant, the participant takes the copy.
     */
    protected copyAgent(): void {
        const code = this.entity?.code;
        if (!code) return;
        if (!this.formGroup.dirty) {
            this.doCopyAgent(code);
            return;
        }
        const confirmation: ExtendedConfirmation = {
            id: "CopyConfirmation",
            message: "The changes not saved are not copied and will be lost: copy the saved agent?",
            header: "Copy the agent",
            icon: "pi pi-exclamation-triangle",
            accept: () => this.doCopyAgent(code)
        };
        this.injector.get(GeboAITranslationService).translateConfirmation("GeboAIAgentsAdminModule", "GAgentConfig", confirmation)
            .pipe(take(1)).subscribe(translated => this.myConfirmationService.confirm(translated ?? confirmation));
    }

    private doCopyAgent(code: string): void {
        this.loadingRelatedBackend = true;
        this.agentsAdminService.copyAgent(code).subscribe({
            next: (status) => {
                this.assignBackendMessages(status?.messages);
                const copy = status?.result;
                if (copy?.code) {
                    // the copy takes the place of the original in this editor, and whoever
                    // opened the editor (a network participant) learns an agent was created
                    this.entity = copy;
                    this.formGroup.markAsPristine();
                    this.doReloadByCode();
                    this.createdNew.emit(copy);
                } else {
                    this.loadingRelatedBackend = false;
                }
            },
            error: (error) => {
                this.loadingRelatedBackend = false;
                this.userMessages = [{
                    id: "COPY-ERROR",
                    severity: "error",
                    summary: "Copy failed",
                    detail: "Server error copying the agent: " + (error?.message ?? error)
                }];
            }
        });
    }

    /** The templates of the chosen service, whole, as the listbox loaded them. */
    private promptTemplates: GPromptTemplateConfig[] = [];

    /**
     * Whether the agent runs a prompt of its own instead of the standard template:
     * a custom prompt is a copy of a template, so it carries the template's use code;
     * the prompt editor emits an empty value while it initializes, which is no prompt.
     */
    protected get promptCustomized(): boolean {
        const custom: GPromptTemplateConfig | null | undefined = this.formGroup.controls["customLoopPrompt"].value;
        return !!custom && !!custom.promptUse;
    }

    private syncPromptControls(): void {
        this.setEnabled(this.formGroup.controls["customLoopPrompt"], this.promptCustomized);
    }

    /**
     * Copies the chosen standard template into the agent, to be edited for it only,
     * once the admin confirms: it takes prompting skills.
     */
    protected customizePrompt(): void {
        const use = this.formGroup.controls["mainLoopPromptUseCode"].value;
        const template = this.promptTemplates.find(t => t.promptUse === use);
        if (!template) {
            console.debug("[agents-admin] no template loaded for the prompt use " + use + ": nothing to customize");
            return;
        }
        const confirmation: ExtendedConfirmation = {
            id: "CustomizePromptConfirmation",
            message: "Customizing the prompt requires advanced LLM prompting skills: do you want to go further?",
            header: "Customize the prompt",
            icon: "pi pi-exclamation-triangle",
            acceptLabel: "Yes",
            rejectLabel: "No",
            accept: () => {
                const copy: GPromptTemplateConfig = JSON.parse(JSON.stringify(template));
                console.debug("[agents-admin] the prompt " + use + " is copied into the agent to be customized");
                this.formGroup.controls["customLoopPrompt"].enable({ emitEvent: false });
                this.formGroup.controls["customLoopPrompt"].setValue(copy);
                this.formGroup.controls["customLoopPrompt"].markAsDirty();
            }
        };
        this.injector.get(GeboAITranslationService).translateConfirmation("GeboAIAgentsAdminModule", "GAgentConfig", confirmation)
            .pipe(take(1)).subscribe(translated => this.myConfirmationService.confirm(translated ?? confirmation));
    }

    /** Drops the agent's own prompt: the standard template chosen is followed again. */
    protected useStandardPrompt(): void {
        console.debug("[agents-admin] the customized prompt is dropped, the standard template is followed");
        this.formGroup.controls["customLoopPrompt"].setValue(null);
        this.formGroup.controls["customLoopPrompt"].markAsDirty();
    }

    private setEnabled(control: AbstractControl, enabled: boolean): void {
        if (enabled && control.disabled) {
            control.enable({ emitEvent: false });
        } else if (!enabled && control.enabled) {
            control.disable({ emitEvent: false });
        }
    }

    /** The descriptor of the service chosen in the form, with its types and kind. */
    protected selectedServiceDescriptor(): AgentServiceDescriptor | undefined {
        const serviceId = this.formGroup.controls["agentServiceId"].value;
        return serviceId ? this.serviceDescriptors.find(s => s.serviceId === serviceId) : undefined;
    }

    /**
     * Whether the agent builds its own prompts, so it needs a role and a main loop
     * prompt template (the backend checks the role on save): true for an unknown
     * service. The chat input adapter, the network adapters and the remote A2A agents
     * build none.
     */
    protected isBuildingPrompts(): boolean {
        return this.selectedServiceDescriptor()?.buildingPrompts !== false;
    }

    protected isNetworkAdapterService(serviceId: string | null | undefined): boolean {
        return !!serviceId && this.serviceDescriptors.some(s => s.serviceId === serviceId && s.networkAdapter === true);
    }

    /** The simple name of a type, what the hints show. */
    protected shortType(type: string | undefined): string {
        if (!type) {
            return "?";
        }
        const simple = type.substring(type.lastIndexOf(".") + 1);
        return simple === "List" ? "List<Document>" : simple;
    }

    override findByCode(code: string): Observable<GAgentConfig | null> {
        return this.agentsAdminService.getAgentByCode(code);
    }
    override save(value: GAgentConfig): Observable<GAgentConfig> {
        return this.agentsAdminService.updateAgent(value);
    }
    override insert(value: GAgentConfig): Observable<GAgentConfig> {
        return this.agentsAdminService.insertAgent(value);
    }
    override delete(value: GAgentConfig): Observable<boolean> {
        return this.agentsAdminService.deleteAgent(value).pipe(map(x => true));
    }
    override canBeDeleted(value: GAgentConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }

}