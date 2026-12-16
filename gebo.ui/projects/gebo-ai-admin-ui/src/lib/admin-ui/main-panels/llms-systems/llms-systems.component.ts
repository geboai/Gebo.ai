/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */




import { Component, OnInit, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { ChatModelInputs, ChatModelsControllerService, ConfigurationEntryGBaseChatModelConfig, ConfigurationEntryGBaseDecisionModelConfig, ConfigurationEntryGBaseEmbeddingModelConfig, ConfigurationEntryGBaseImageModelConfig, ConfigurationEntryGBaseRankerModelConfig, ConfigurationEntryGBaseTextToSpeachModelConfig, ConfigurationEntryGBaseTranscriptModelConfig, DecisionModelsControllerService, EmbeddingModelsControllersService, GBaseChatModelConfig, GChatModelType, GDecisionModelType, GEmbeddingModelType, GImageModelType, GRankerModelType, GTextToSpeechModelType, GTranscriptModelType, ImageModelsControllerService, RankerModelsControllerService, TextToSpeechModelsControllerService, TranscriptModelsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboActionPerformedEvent, GeboActionType, GeboUIActionRequest, GeboUIActionRoutingService } from "@Gebo.ai/reusable-ui";
import { forkJoin } from "rxjs";
import { ChatModelRole, chatModelRoleOf } from "../../entity-editors/controls/chat-model-role/chat-model-role.component";
import { AncestorPanelComponent } from "../ancestor-panel/ancestor-admin-panel.component";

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

    /**
     * Form group to manage the user's model type selections for chat and embedding models
     */
    createChoices: FormGroup = new FormGroup({
        chat: new FormControl(),
        embed: new FormControl(),
        rerank: new FormControl(),
        tts: new FormControl(),
        transcript: new FormControl(),
        image: new FormControl(),
        decision: new FormControl()
    });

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
        private geboUIActionRouter: GeboUIActionRoutingService) {
        super()
    }

    /**
     * Configures a new chat model based on the user's selection
     * Creates a new model configuration and routes a NEW action request
     */
    protected configureChatModel() {
        const formValue = this.createChoices.value;
        const choosedType = this.chatModelsTypes.find(x => x.code === formValue.chat);
        const chatModelConfig: GBaseChatModelConfig = {
            modelTypeCode: choosedType?.code
        };
        if (choosedType) {
            const entityName = choosedType.modelConfigurationClass;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.NEW,
                context: {},
                contextType: "LLMPage",
                target: chatModelConfig,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }

    /**
     * Configures a new embedding model based on the user's selection
     * Creates a new model configuration and routes a NEW action request
     */
    protected configureEmbeddingModel() {
        const formValue = this.createChoices.value;
        const choosedType = this.embeddingModelsTypes.find(x => x.code === formValue.embed);
        const modelConfig: GBaseChatModelConfig = {
            modelTypeCode: choosedType?.code
        };
        if (choosedType) {
            const entityName = choosedType.modelConfigurationClass;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.NEW,
                context: {},
                contextType: "LLMPage",
                target: modelConfig,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
   protected configureRerankerModel() {
        const formValue = this.createChoices.value;
        const choosedType = this.rerankerModelsTypes.find(x => x.code === formValue.rerank);
        if (choosedType) {
            const config: any = { modelTypeCode: choosedType.code };
            const entityName = choosedType.modelConfigurationClass;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.NEW,
                context: {},
                contextType: "LLMPage",
                target: config,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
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
    protected configureTextToSpeechModel() {
        const formValue = this.createChoices.value;
        const choosedType = this.textToSpeechModelsTypes.find(x => x.code === formValue.tts);
        if (choosedType) {
            const config: any = { modelTypeCode: choosedType.code };
            const entityName = choosedType.modelConfigurationClass;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.NEW,
                context: {},
                contextType: "LLMPage",
                target: config,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
    protected configureTranscriptModel() {
        const formValue = this.createChoices.value;
        const choosedType = this.transcriptModelsTypes.find(x => x.code === formValue.transcript);
        if (choosedType) {
            const config: any = { modelTypeCode: choosedType.code };
            const entityName = choosedType.modelConfigurationClass;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.NEW,
                context: {},
                contextType: "LLMPage",
                target: config,
                targetType: entityName ? entityName : "",
                onActionPerformed: (event: GeboActionPerformedEvent) => {
                    this.loadData();
                }
            };
            this.geboUIActionRouter.routeEvent(action);
        }
    }
    protected configureImageModel() {
        const formValue = this.createChoices.value;
        const choosedType = this.imageModelsTypes.find(x => x.code === formValue.image);
        if (choosedType) {
            const config: any = { modelTypeCode: choosedType.code };
            const entityName = choosedType.modelConfigurationClass;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.NEW,
                context: {},
                contextType: "LLMPage",
                target: config,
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
    /** A new decision model of the chosen provider: its editor opens on an empty configuration. */
    protected configureDecisionModel() {
        const formValue = this.createChoices.value;
        const choosedType = this.decisionModelsTypes.find(x => x.code === formValue.decision);
        if (choosedType) {
            const config: any = { modelTypeCode: choosedType.code };
            const entityName = choosedType.modelConfigurationClass;
            const action: GeboUIActionRequest = {
                actionType: GeboActionType.NEW,
                context: {},
                contextType: "LLMPage",
                target: config,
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
