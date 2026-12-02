/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/**
 * The editor of a speech recognition model Gebo.ai runs itself through jinfer. WAV, AIFF and AU
 * recordings are decoded by the JVM; the recordings browsers make (webm) need ffmpeg on the node.
 * The model is saved only once its files are in the local models folder of this node: the
 * folder tab downloads them.
 */
import { Component, forwardRef, Injector, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { GJinferTranscriptModelConfig, GJinferTranscriptModelChoice, JinferTranscriptModelsConfigurationControllerService, SecretsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponentAutoDeleteCheck, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { map, Observable } from "rxjs";
import { alignChoosedModel } from "../utils/choosed-model-alignment";
import { formatJinferBytes, JINFER_HF_TOKEN_SECRET_CONTEXT } from "./gebo-ai-jinfer-bytes";
import { newSecretActionRequest } from "../utils/gebo-ai-create-secret-action-request-factory";

@Component({
    selector: "gebo-ai-jinfer-transcript-model-admin-component",
    templateUrl: "gebo-ai-jinfer-transcript-model-admin.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAiLargeLanguageModelsModule", multi: false }, {
        provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIJinferTranscriptModelAdminComponent),
        multi: false
    }]
})
export class GeboAIJinferTranscriptModelAdminComponent extends BaseEntityEditingComponentAutoDeleteCheck<GJinferTranscriptModelConfig> {
    protected override entityName: string = "GJinferTranscriptModelConfig";
    protected readonly catalogKinds: string[] = ["TRANSCRIPT"];
    /** The companion roles this kind of model accepts. */
    protected readonly companionRoles: string[] = [];
    protected readonly formatBytes = formatJinferBytes;

    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        modelTypeCode: new FormControl(),
        apiSecretCode: new FormControl(),
        choosedModel: new FormControl(),
        defaultModel: new FormControl(),
        companions: new FormControl()
    });

    /** The models of this kind: the catalog's, then the other files of the local folder. */
    modelChoicesData: GJinferTranscriptModelChoice[] = [];

    /** The Hugging Face tokens (optional): needed only for gated or private repositories. */
    identitiesObservable = this.secretControllerService.getSecretsByContextCode(JINFER_HF_TOKEN_SECRET_CONTEXT);
    /** Creates a Hugging Face token secret. */
    public newSecretAction = newSecretActionRequest(JINFER_HF_TOKEN_SECRET_CONTEXT, this.entityName, this.entity);

    constructor(injector: Injector, geboFormGroupsService: GeboFormGroupsService,
        private modelConfigService: JinferTranscriptModelsConfigurationControllerService,
        private secretControllerService: SecretsControllerService,
        confirmService: ConfirmationService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService?: GeboUIOutputForwardingService) {
        super(injector, geboFormGroupsService, confirmService, geboUIActionRoutingService, outputForwardingService);
        this.manageOperationStatus = true;
    }

    /**
     * A model the user chooses brings its catalog companion files (a multimodal projector, a speech
     * lexicon...) and drops the previous model's; loading a saved configuration keeps its own.
     */
    protected onModelChosen(choice: GJinferTranscriptModelChoice | null): void {
        this.formGroup.controls["companions"].setValue(choice?.companions ? { ...choice.companions } : {});
    }

    /** Bumped when a download completes, so that the lists of downloaded files are read again. */
    protected filesVersion: number = 0;

    protected onDownloaded(): void {
        this.filesVersion++;
        this.loadModels();
    }

    /** The models offered, each saying whether its files are already downloaded on this node. */
    loadModels(): void {
        this.loadingRelatedBackend = true;
        this.modelConfigService.getJinferTranscriptModels(this.formGroup.getRawValue()).subscribe({
            next: (r) => {
                this.updateLastOperationStatus(r as any);
                this.modelChoicesData = alignChoosedModel(this.formGroup, r.result);
            },
            error: () => { this.loadingRelatedBackend = false; },
            complete: () => { this.loadingRelatedBackend = false; }
        });
    }

    /** The chosen model as the list of choices knows it (with its downloaded state). */
    protected get chosen(): GJinferTranscriptModelChoice | undefined {
        const code = this.formGroup.controls["choosedModel"].value?.code;
        return code ? this.modelChoicesData.find(c => c.code === code) : undefined;
    }

    /** A model is saved only once its files are on this node. */
    protected get chosenDownloaded(): boolean {
        return this.chosen?.cached === true;
    }

    protected override onLoadedPersistentData(actualValue: GJinferTranscriptModelConfig): void {
        this.formGroup.controls["modelTypeCode"].setValue("transcript-jinfer");
        this.loadModels();
    }

    protected override onNewData(actualValue: GJinferTranscriptModelConfig): void {
        this.formGroup.controls["modelTypeCode"].setValue("transcript-jinfer");
        this.loadModels();
    }

    override findByCode(code: string): Observable<GJinferTranscriptModelConfig | null> {
        return this.modelConfigService.findJinferTranscriptModelConfigByCode(code);
    }

    override save(value: GJinferTranscriptModelConfig): Observable<GJinferTranscriptModelConfig> {
        return this.modelConfigService.updateJinferTranscriptModelConfig(value).pipe(map(result => {
            this.updateLastOperationStatus(result);
            if (!result?.result) return value;
            return result.result;
        }));
    }

    override insert(value: GJinferTranscriptModelConfig): Observable<GJinferTranscriptModelConfig> {
        return this.modelConfigService.insertJinferTranscriptModelConfig(value).pipe(map(result => {
            this.updateLastOperationStatus(result);
            if (!result?.result) return value;
            return result.result;
        }));
    }

    override delete(value: GJinferTranscriptModelConfig): Observable<boolean> {
        return this.modelConfigService.deleteJinferTranscriptModelConfig(value).pipe(map(result => {
            this.updateLastOperationStatus(result as any);
            return result.result === true;
        }));
    }
}
