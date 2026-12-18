/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */




import { Component, OnInit, ChangeDetectionStrategy } from "@angular/core";
import { MenuItem } from "@openng/optimus-ui/api";
import { ChatModelInputs, ChatModelsControllerService, ConfigurationEntryGBaseChatModelConfig, ConfigurationEntryGBaseDecisionModelConfig, ConfigurationEntryGBaseEmbeddingModelConfig, ConfigurationEntryGBaseImageModelConfig, ConfigurationEntryGBaseRankerModelConfig, ConfigurationEntryGBaseTextToSpeachModelConfig, ConfigurationEntryGBaseTranscriptModelConfig, DecisionModelsControllerService, EmbeddingModelsControllersService, GBaseChatModelConfig, GChatModelType, GDecisionModelType, GEmbeddingModelType, GImageModelType, GRankerModelType, GTextToSpeechModelType, GTranscriptModelType, ImageModelsControllerService, RankerModelsControllerService, TextToSpeechModelsControllerService, TranscriptModelsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboActionPerformedEvent, GeboActionType, GeboAIEntitiesSettingWizardConfiguration, GeboAITranslationService, GeboUIActionRequest, GeboUIActionRoutingService } from "@Gebo.ai/reusable-ui";
import { EMPTY, forkJoin, Observable } from "rxjs";
import { ChatModelRole, chatModelRoleOf } from "../../entity-editors/controls/chat-model-role/chat-model-role.component";
import { AncestorPanelComponent } from "../ancestor-panel/ancestor-admin-panel.component";

/** The kinds of model the add wizard offers, in the order it shows them. */
type LlmKind = "chat" | "embedding" | "rerank" | "textToSpeech" | "transcript" | "image" | "decision";
/** A provider of one kind: the backend's model type, whose configuration class names the editor. */
type LlmProviderType = { code?: string; description?: string; modelConfigurationClass?: string; providerId?: string; providerName?: string };
/** One kind in the add wizard: the id names its translations, the tooltip is its description. */
interface LlmKindChoice extends MenuItem {
    id: string;
    kind: LlmKind;
    icon: string;
    label: string;
    tooltip: string;
}
/** The module and entity of the wizard's programmatic texts: the ones of this component. */
const LLMS_PANEL_MODULE = "LlmsPanelModule";
const LLMS_PANEL_ENTITY = "LlmsSystemsComponent";
const LLM_KIND_CHOICES: readonly LlmKindChoice[] = [
    { id: "AddModelKindChat", kind: "chat", icon: "pi pi-comments", label: "Chat model", tooltip: "Chats with the users, runs the agents and the automations" },
    { id: "AddModelKindEmbedding", kind: "embedding", icon: "pi pi-database", label: "Embedding model", tooltip: "Turns the contents into vectors for the semantic search of the knowledge bases" },
    { id: "AddModelKindRerank", kind: "rerank", icon: "pi pi-sort-amount-down", label: "Rerank model", tooltip: "Orders the retrieved fragments by their relevance to the question" },
    { id: "AddModelKindTextToSpeech", kind: "textToSpeech", icon: "pi pi-volume-up", label: "Text to speech model", tooltip: "Reads the answers aloud" },
    { id: "AddModelKindTranscript", kind: "transcript", icon: "pi pi-microphone", label: "Transcript model", tooltip: "Turns speech and audio contents into text" },
    { id: "AddModelKindImage", kind: "image", icon: "pi pi-image", label: "Image model", tooltip: "Generates images" },
    { id: "AddModelKindDecision", kind: "decision", icon: "pi pi-check-square", label: "Decision model", tooltip: "A small model answering yes/no, choice and score questions, used to judge the relevance of the retrieved fragments" }
];
/** The wizard's steps: the dialog shows the first two, the model editor the three of them. */
const ADD_MODEL_KIND_STEP = "AddModelKindStep";
const ADD_MODEL_PROVIDER_STEP = "AddModelProviderStep";
const ADD_MODEL_CONFIGURATION_STEP = "AddModelConfigurationStep";
const ADD_MODEL_WIZARD_STEPS: readonly MenuItem[] = [
    { id: ADD_MODEL_KIND_STEP, label: "Kind of model" },
    { id: ADD_MODEL_PROVIDER_STEP, label: "Provider" },
    { id: ADD_MODEL_CONFIGURATION_STEP, label: "Model configuration" }
];
/** What a kind no installed provider offers shows in place of its description. */
const ADD_MODEL_NO_PROVIDER: MenuItem = { id: "AddModelNoProvider", label: "No provider available in this installation" };
/** The label of the model editor's button going back to the providers. */
const ADD_MODEL_BACK_TO_PROVIDERS: MenuItem = { id: "AddModelBackToProviders", label: "Back" };
/** The label of the model editor's button saving the new model: in wizard mode the editors hide their own Save. */
const ADD_MODEL_SAVE: MenuItem = { id: "AddModelSave", label: "Save the model" };

/**
 * AI generated comments
 * LlmsSystemsComponent handles the management of Language Learning Models (LLMs) systems
 * in the application. It provides functionality to view, create, and edit chat and embedding
 * model configurations. The component extends AncestorPanelComponent and uses Angular reactive forms
 * to manage user inputs for model selection.
 */
@Component({
    selector: "llms-systems-component",
    templateUrl: "llms-systems.component.html",
    standalone: false,
    styles: [`
        .gebo-code-cell { display: inline-block; max-width: 11rem; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; vertical-align: middle; }
        .gebo-code-cell--clickable { cursor: pointer; text-decoration: underline dotted; text-underline-offset: 2px; }
        .gebo-code-cell__full { font-family: monospace; word-break: break-all; max-width: 40rem; }
        .gebo-model-role { display: inline-block; padding: 0.125rem 0.5rem; border-radius: 999px; font-size: 0.75rem; font-weight: 600; white-space: nowrap; color: var(--gebo-text-muted); }
        .gebo-model-role--default { color: var(--gebo-success); background: var(--gebo-success-bg); }
        .gebo-model-role--service { color: var(--gebo-info); background: var(--gebo-info-bg); }
        .gebo-model-role--architect { color: var(--gebo-warning); background: var(--gebo-warning-bg); }
    `],
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "LlmsPanelModule", multi: false }, {
        provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("LlmsSystemsComponent")
    }]
})
export class LlmsSystemsComponent extends AncestorPanelComponent implements OnInit {
    // Full code of the cell the user clicked, shown in the shared #codePopover. The
    // model codes run well past what fits a table column at high resolutions - showing
    // them in full forced a horizontal scrollbar under every table - so the cell shows
    // the first 20 characters and reveals the rest on click.
    protected selectedCode?: string;
    chatModels: ConfigurationEntryGBaseChatModelConfig[] = [];
    embeddingModels: ConfigurationEntryGBaseEmbeddingModelConfig[] = [];
    rerankerModels: ConfigurationEntryGBaseRankerModelConfig[] = [];
    textToSpeechModels: ConfigurationEntryGBaseTextToSpeachModelConfig[] = [];
    transcriptModels: ConfigurationEntryGBaseTranscriptModelConfig[] = [];
    imageModels: ConfigurationEntryGBaseImageModelConfig[] = [];
    decisionModels: ConfigurationEntryGBaseDecisionModelConfig[] = [];
    chatModelsTypes: GChatModelType[] = [];

    embeddingModelsTypes: GEmbeddingModelType[] = [];
    rerankerModelsTypes: GRankerModelType[] = [];
    textToSpeechModelsTypes: GTextToSpeechModelType[] = [];
    transcriptModelsTypes: GTranscriptModelType[] = [];
    imageModelsTypes: GImageModelType[] = [];
    decisionModelsTypes: GDecisionModelType[] = [];
    /**
     * Overrides the parent method to reload data when the panel needs to refresh
     */
    public override reloadViewedData(): void {
        this.loadData();
    }
    public loading: boolean = false;
    //chatModels: [] = [];
    //embeddingModels: ConfigurationEntryGBaseEmbeddingModelConfigGBaseEmbeddingModelChoice[] = [];
    //chatModelsTypes: GChatModelType[] = [];
    //embeddingModelsTypes: GEmbeddingModelType[] = [];

    /** The add wizard: whether it shows, its step (0 the kind, 1 the provider) and the chosen kind. */
    protected addWizardVisible: boolean = false;
    protected addWizardStep: number = 0;
    protected addWizardKind?: LlmKindChoice;
    /** The provider chosen, named in the model editor's steps. */
    private addWizardProvider?: LlmProviderType;
    /** The options of a step come in pages: the first option shown and how many a page holds. */
    protected addWizardFirst: number = 0;
    protected readonly addWizardPageSize: number = 9;
    /** Its steps and kinds, translated in the actual language each time it opens. */
    protected addWizardSteps: MenuItem[] = ADD_MODEL_WIZARD_STEPS.map(x => ({ ...x }));
    protected addWizardKinds: LlmKindChoice[] = LLM_KIND_CHOICES.map(x => ({ ...x }));
    protected addWizardNoProviderText: string = ADD_MODEL_NO_PROVIDER.label!;

    /**
     * Initializes the component with required services
     * 
     * @param chatModelsControllerService Service for chat model operations
     * @param embeddingModelsControllerService Service for embedding model operations
     * @param geboUIActionRouter Service for routing UI actions
     */
    constructor(private chatModelsControllerService: ChatModelsControllerService,
        private embeddingModelsControllerService: EmbeddingModelsControllersService,
        private rankerModelsControllerService: RankerModelsControllerService,
        private textToSpeechModelsControllerService: TextToSpeechModelsControllerService,
        private transcriptModelsControllerService: TranscriptModelsControllerService,
        private imageModelsControllerService: ImageModelsControllerService,
        private decisionModelsControllerService: DecisionModelsControllerService,
        private geboUIActionRouter: GeboUIActionRoutingService,
        private translationService: GeboAITranslationService) {
        super()
    }

    /** The name a provider card shows: the provider's readable name, else its id, else the type code. */
    protected providerNameOf(provider: LlmProviderType): string {
        return provider.providerName || provider.providerId || provider.code || "";
    }

    /** The providers of one kind of model, as the backend lists them. */
    protected providersOf(kind: LlmKind): LlmProviderType[] {
        switch (kind) {
            case "chat": return this.chatModelsTypes;
            case "embedding": return this.embeddingModelsTypes;
            case "rerank": return this.rerankerModelsTypes;
            case "textToSpeech": return this.textToSpeechModelsTypes;
            case "transcript": return this.transcriptModelsTypes;
            case "image": return this.imageModelsTypes;
            case "decision": return this.decisionModelsTypes;
        }
    }

    /**
     * Opens the add wizard on its first step, the kind of model. Its texts are translated
     * each time, so the wizard follows a language changed meanwhile.
     */
    protected openAddModelWizard(): void {
        console.debug("[llms-admin] add model wizard opened");
        this.addWizardStep = 0;
        this.addWizardFirst = 0;
        this.addWizardKind = undefined;
        this.translateAddWizardTexts();
        this.addWizardVisible = true;
    }

    private translateAddWizardTexts(): void {
        const steps = ADD_MODEL_WIZARD_STEPS.map(x => ({ ...x }));
        const kinds = LLM_KIND_CHOICES.map(x => ({ ...x }));
        const others = [{ ...ADD_MODEL_NO_PROVIDER }, { ...ADD_MODEL_BACK_TO_PROVIDERS }, { ...ADD_MODEL_SAVE }];
        this.translationService.translateMenuItems(LLMS_PANEL_MODULE, LLMS_PANEL_ENTITY, [...steps, ...kinds, ...others]).subscribe({
            next: () => {
                this.addWizardSteps = steps;
                this.addWizardKinds = kinds;
                this.addWizardNoProviderText = others[0].label!;
                this.addWizardBackToProvidersText = others[1].label!;
                this.addWizardSaveText = others[2].label!;
            },
            error: (e) => console.debug("[llms-admin] add model wizard texts left untranslated", e)
        });
    }
    private addWizardBackToProvidersText: string = ADD_MODEL_BACK_TO_PROVIDERS.label!;
    private addWizardSaveText: string = ADD_MODEL_SAVE.label!;

    /** The kind chosen: the wizard goes on to its providers. */
    protected chooseModelKind(kind: LlmKindChoice): void {
        console.debug("[llms-admin] add model wizard: kind " + kind.kind + " with " + this.providersOf(kind.kind).length + " provider(s)");
        this.addWizardKind = kind;
        this.addWizardStep = 1;
        this.addWizardFirst = 0;
    }

    protected backToModelKinds(): void {
        console.debug("[llms-admin] add model wizard: back to the kinds");
        this.addWizardStep = 0;
        this.addWizardFirst = 0;
    }

    /**
     * The provider chosen: the wizard dialog closes and the editor of a new model of that
     * provider opens, in wizard mode on the last step, so it shows the three steps and a
     * button going back to the providers of the same kind.
     */
    protected chooseModelProvider(provider: LlmProviderType): void {
        this.addWizardProvider = provider;
        const kind = this.addWizardKind;
        if (!kind || !provider.code) {
            return;
        }
        const entityName = provider.modelConfigurationClass ? provider.modelConfigurationClass : "";
        console.debug("[llms-admin] add model wizard: provider " + provider.code + " opens the editor " + entityName);
        this.addWizardVisible = false;
        // the new configuration knows only its provider: the editor fills in the rest
        const newConfiguration: any = { modelTypeCode: provider.code };
        const action: GeboUIActionRequest = {
            actionType: GeboActionType.NEW,
            context: {},
            contextType: "LLMPage",
            target: newConfiguration,
            targetType: entityName,
            targetFormInputs: {
                wizardStepsConfigurations: this.modelEditorWizardSteps(kind),
                actualWizardStepConfigrationId: ADD_MODEL_CONFIGURATION_STEP
            },
            onActionPerformed: (event: GeboActionPerformedEvent) => {
                this.loadData();
            }
        };
        this.geboUIActionRouter.routeEvent(action);
    }

    /**
     * The steps the model editor shows. Going back closes the editor and reopens the
     * wizard on the providers of the kind: the dialog is no entity editor, so the step
     * reopens it itself and routes no action. Going on saves the model (the editor's
     * "next" saves first, and closes itself once the insert succeeded) and routes nothing
     * further: the NEW action's onActionPerformed reloads the lists.
     */
    private modelEditorWizardSteps(kind: LlmKindChoice): GeboAIEntitiesSettingWizardConfiguration[] {
        const label = (id: string) => this.addWizardSteps.find(x => x.id === id)?.label ?? "";
        // the steps already done say what was chosen: "Kind of model: Chat model", "Provider: OpenAI"
        const provider = this.addWizardProvider ? this.providerNameOf(this.addWizardProvider) : "";
        return [{
            id: ADD_MODEL_KIND_STEP,
            description: label(ADD_MODEL_KIND_STEP) + ": " + kind.label
        }, {
            id: ADD_MODEL_PROVIDER_STEP,
            description: provider ? label(ADD_MODEL_PROVIDER_STEP) + ": " + provider : label(ADD_MODEL_PROVIDER_STEP)
        }, {
            id: ADD_MODEL_CONFIGURATION_STEP,
            description: label(ADD_MODEL_CONFIGURATION_STEP),
            nextStepLabel: this.addWizardSaveText,
            nextStepIcon: "pi pi-save",
            nextStepNavigation: (): Observable<GeboUIActionRequest> => {
                console.debug("[llms-admin] add model wizard: new " + kind.kind + " model saved");
                return EMPTY;
            },
            previusStepConfigurationId: ADD_MODEL_PROVIDER_STEP,
            previusStepLabel: this.addWizardBackToProvidersText,
            previusStepNavigation: (editor: BaseEntityEditingComponent<any>): Observable<GeboUIActionRequest> => {
                console.debug("[llms-admin] add model wizard: back from the editor to the providers of " + kind.kind);
                editor.cancelAction.emit(true);
                // addWizardFirst is kept: the wizard shows again the page of the provider chosen
                this.addWizardKind = kind;
                this.addWizardStep = 1;
                this.addWizardVisible = true;
                return EMPTY;
            }
        }];
    }


    /**
     * Opens the edit interface for a chat model configuration
     * 
     * @param model The model configuration entry to edit
     */
    protected editModel(model: ConfigurationEntryGBaseChatModelConfig) {
        if (model.configuration && model.objectReference) {
            const entityName = model.objectReference?.className;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.OPEN,
                context: {},
                contextType: "LLMPage",
                target: model.configuration,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }

    /**
     * Opens the edit interface for an embedding model configuration
     * 
     * @param model The model configuration entry to edit
     */
    protected editEmbeddingModel(model: ConfigurationEntryGBaseEmbeddingModelConfig) {
        if (model.configuration && model.objectReference) {
            const entityName = model.objectReference?.className;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.OPEN,
                context: {},
                contextType: "LLMPage",
                target: model.configuration,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
    protected editRerankerModel(model: ConfigurationEntryGBaseRankerModelConfig) {
        if (model.configuration && model.objectReference) {
            const entityName = model.objectReference?.className;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.OPEN,
                context: {},
                contextType: "LLMPage",
                target: model.configuration,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
    protected editTextToSpeechModel(model: ConfigurationEntryGBaseTextToSpeachModelConfig) {
        if (model.configuration && model.objectReference) {
            const entityName = model.objectReference?.className;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.OPEN,
                context: {},
                contextType: "LLMPage",
                target: model.configuration,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
    protected editTranscriptModel(model: ConfigurationEntryGBaseTranscriptModelConfig) {
        if (model.configuration && model.objectReference) {
            const entityName = model.objectReference?.className;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.OPEN,
                context: {},
                contextType: "LLMPage",
                target: model.configuration,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
    protected editDecisionModel(model: ConfigurationEntryGBaseDecisionModelConfig) {
        if (model.configuration && model.objectReference) {
            const entityName = model.objectReference?.className;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.OPEN,
                context: {},
                contextType: "LLMPage",
                target: model.configuration,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
    protected editImageModel(model: ConfigurationEntryGBaseImageModelConfig) {
        if (model.configuration && model.objectReference) {
            const entityName = model.objectReference?.className;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.OPEN,
                context: {},
                contextType: "LLMPage",
                target: model.configuration,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
    /**
     * Loads all required data from the API services using forkJoin to combine multiple requests
     * Updates the component's state with the fetched data upon completion
     */
    protected loadData(): void {
        this.loading = true;
        forkJoin([
            this.chatModelsControllerService.getRuntimeConfiguredChatModels(),
            this.embeddingModelsControllerService.getRuntimeConfiguredEmbeddingModels(),
            this.chatModelsControllerService.getChatModelTypes(),
            this.embeddingModelsControllerService.getEmbeddingModelTypes(),
            this.rankerModelsControllerService.getRankerModelTypes(),
            this.rankerModelsControllerService.getRuntimeConfiguredRankerModels(),
            this.textToSpeechModelsControllerService.getTextToSpeechModelTypes(),
            this.textToSpeechModelsControllerService.getRuntimeConfiguredTextToSpeechModels(),
            this.transcriptModelsControllerService.getTranscriptModelTypes(),
            this.transcriptModelsControllerService.getRuntimeConfiguredTranscriptModels(),
            this.imageModelsControllerService.getImageModelTypes(),
            this.imageModelsControllerService.getRuntimeConfiguredImageModels(),
            this.decisionModelsControllerService.getDecisionModelTypes(),
            this.decisionModelsControllerService.getRuntimeConfiguredDecisionModels()
        ]).subscribe({
            next: (cfgs) => {
                this.chatModels = cfgs[0];
                this.loadChatModelsInputs();
                this.embeddingModels = cfgs[1];
                this.chatModelsTypes = cfgs[2];
                this.embeddingModelsTypes = cfgs[3];
                this.rerankerModelsTypes = cfgs[4];
                this.rerankerModels = cfgs[5];
                this.textToSpeechModelsTypes = cfgs[6];
                this.textToSpeechModels = cfgs[7];
                this.transcriptModelsTypes = cfgs[8];
                this.transcriptModels = cfgs[9];
                this.imageModelsTypes = cfgs[10];
                this.imageModels = cfgs[11];
                this.decisionModelsTypes = cfgs[12];
                this.decisionModels = cfgs[13];
            },
            complete: () => {
                this.loading = false;
            }
        });
    }

    /**
     * Angular lifecycle hook that initializes the component by loading data
     */
    ngOnInit(): void {
        this.loadData();
    }

    /**
     * The role column of the chat models table: the system default chat model, the
     * system default service model or a chat model, as the model editor's role panel
     * names them. The other model kinds only show whether they are the default.
     */
    /** What each configured chat model takes as input, by configuration code. */
    protected chatModelsInputs: { [code: string]: ChatModelInputs } = {};

    private loadChatModelsInputs(): void {
        this.chatModelsControllerService.getChatModelsInputs().subscribe({
            next: (inputs) => {
                const byCode: { [code: string]: ChatModelInputs } = {};
                (inputs ?? []).forEach(x => { if (x.code) byCode[x.code] = x; });
                this.chatModelsInputs = byCode;
            }
        });
    }

    /** What a configuration declares its model accepts; text only when it declares nothing. */
    protected declaredInputs(code?: string): string[] {
        const declared = code ? this.chatModelsInputs[code]?.inputModalities : undefined;
        return declared?.length ? declared : ["TEXT"];
    }

    /**
     * What the model's stored metadata know of a configuration that declares nothing:
     * such a model is text only until the administrator gives it its metadata's inputs.
     */
    protected undeclaredMetadataInputs(code?: string): string[] {
        const inputs = code ? this.chatModelsInputs[code] : undefined;
        if (!inputs || inputs.inputModalities != null) return [];
        return (inputs.metadataInputModalities ?? []).filter(x => x !== "TEXT");
    }

    /** Whether some configuration declares nothing while its model's metadata know more than text. */
    protected get someModelsCanTakeTheirMetadataInputs(): boolean {
        return Object.keys(this.chatModelsInputs).some(code => this.undeclaredMetadataInputs(code).length > 0);
    }

    /** Gives every configuration that declares nothing its model's metadata inputs. */
    protected applyModelsMetadataInputs(): void {
        this.loading = true;
        this.chatModelsControllerService.applyModelsMetadataInputModalities().subscribe({
            next: () => this.loadChatModelsInputs(),
            error: () => { this.loading = false; },
            complete: () => { this.loading = false; }
        });
    }

    protected chatModelRole(config?: GBaseChatModelConfig): ChatModelRole {
        return chatModelRoleOf(config?.forUses, config?.defaultModel);
    }

    protected showFullCode(event: Event, code: string | undefined, popover: { toggle: (e: Event) => void }): void {
        this.selectedCode = code;
        popover.toggle(event);
    }
}
