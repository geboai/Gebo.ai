/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */




/**
 * AI generated comments
 * Entity editor for a GPromptTemplateConfig. The whole template is edited by a
 * single embedded prompt-editing control (one form control), and the backend
 * lifecycle honours the prompt-templates rules:
 *  - editing (save/delete) is globally gated by the server flag
 *    ai.gebo.prompt-templates.editingEnabled;
 *  - a template declared in the .yml library (configDeclarated) is never mutated
 *    in place: saving it creates a mongo override (insert with the static flag
 *    cleared), which then resolves ahead of the static one;
 *  - only mongo templates can be deleted; static ones cannot.
 */
import { Component, forwardRef, Injector, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup, Validators } from "@angular/forms";
import { GeboAdminPromptsControllerService, GPromptTemplateConfig, KnownPromptPlaceholders } from "@gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { map, Observable, of } from "rxjs";

/**
 * Admin editor for prompt template configurations.
 */
@Component({
    selector: "gebo-ai-prompt-admin-component",
    templateUrl: "gebo-ai-prompt-admin.component.html",
    standalone: false, changeDetection: ChangeDetectionStrategy.Eager,
 providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIPromptAdminModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIPromptAdminComponent), multi: false }
    ]
})
export class GeboAIPromptAdminComponent extends BaseEntityEditingComponent<GPromptTemplateConfig> {
    /** Name of the entity being managed by this component */
    protected override entityName: string = "GPromptConfig";

    /** Single control holding the whole template, edited by the prompt-editing control. */
    override formGroup: FormGroup<any> = new FormGroup({
        promptTemplate: new FormControl<GPromptTemplateConfig | null>(null)
    });

    /** Whether prompt template editing is enabled for this deployment (server flag). */
    public editingEnabled: boolean = false;

    /** What any prompt may name and be sure somebody fills, beside the placeholders of its own use. */
    public knownPlaceholders: KnownPromptPlaceholders = { builtIn: [], onDemand: [] };

    /** ConfirmationService kept for the delete confirmation dialog. */
    private confirmSvc: ConfirmationService;

    /** Whether the dialog asking the prompt use of a copy is shown. */
    public copyDialogVisible: boolean = false;

    /** The prompt use of the copy: one not yet in the system, the backend checks it. */
    public copyPromptUse: FormControl<string | null> = new FormControl<string | null>(null, [Validators.required, Validators.pattern(/\S/)]);

    constructor(injector: Injector, geboFormGroupsService: GeboFormGroupsService,
        private geboPromptConfigurationService: GeboAdminPromptsControllerService,
        confirmService: ConfirmationService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService?: GeboUIOutputForwardingService) {
        super(injector, geboFormGroupsService, confirmService, geboUIActionRoutingService, outputForwardingService);
        this.confirmSvc = confirmService;
    }

    /**
     * Loads the deployment editing flag on top of the base initialization.
     */
    override ngOnInit(): void {
        super.ngOnInit();
        this.geboPromptConfigurationService.isPromptTemplateEditingEnabled().subscribe({
            next: (enabled) => {
                this.editingEnabled = enabled === true;
            }
        });
        this.geboPromptConfigurationService.getKnownPromptPlaceholders().subscribe({
            next: (known) => {
                this.knownPlaceholders = known || { builtIn: [], onDemand: [] };
            },
            error: () => {
                this.knownPlaceholders = { builtIn: [], onDemand: [] };
            }
        });
    }

    /** The placeholders as a prompt names them. */
    public braced(names?: string[]): string {
        return (names || []).map(name => "{" + name + "}").join(", ");
    }

    /**
     * What the backend said of a failed save: a refused prompt answers a bad
     * request whose body carries the reason as a message; anything else is a
     * server error.
     */
    private static reasonOf(error: any): string {
        const messages = error?.error?.messages;
        if (Array.isArray(messages) && messages.length > 0) {
            return messages.map((m: any) => (m?.summary ? m.summary + ": " : "") + (m?.detail || "")).join(" ");
        }
        return error?.error?.message || error?.message || String(error);
    }

    /** The template currently held by the form. */
    public get template(): GPromptTemplateConfig | null {
        return this.formGroup.controls["promptTemplate"].value ?? null;
    }

    /** Whether the current template is a static (.yml) one that cannot be mutated/deleted in place. */
    public get isStaticTemplate(): boolean {
        return this.template?.configDeclarated === true;
    }

    /** Save is possible only when editing is enabled and the template is valid. */
    public get saveDisabled(): boolean {
        return this.formGroup.invalid || !this.editingEnabled;
    }

    /** Copy is possible on a saved template that is not hidden, when editing is enabled. */
    public get copyDisabled(): boolean {
        return !this.entity?.code || !this.editingEnabled || this.entity?.hidden === true;
    }

    /** Opens the dialog asking the prompt use of the copy. */
    public openCopyDialog(): void {
        if (this.copyDisabled) {
            return;
        }
        this.copyPromptUse.reset(null);
        this.copyDialogVisible = true;
    }

    /**
     * Copies the saved template under the prompt use chosen, which must not be in
     * the system yet; the copy then takes the place of the original in this editor.
     */
    public doCopy(): void {
        const code = this.entity?.code;
        const promptUse = (this.copyPromptUse.value ?? "").trim();
        if (!code || !promptUse || this.copyDisabled) {
            return;
        }
        this.loadingRelatedBackend = true;
        this.geboPromptConfigurationService.copyPromptConfig(code, promptUse).subscribe({
            next: (status) => {
                this.loadingRelatedBackend = false;
                this.assignBackendMessages(status?.messages);
                const copy = status?.result;
                if (copy?.code) {
                    // whoever opened the editor (the prompt templates list) learns a template was created
                    this.copyDialogVisible = false;
                    this.mode = "EDIT";
                    this.entity = copy;
                    this.formGroup.controls["promptTemplate"].setValue(copy);
                    this.formGroup.markAsPristine();
                    this.refreshCanDelete(copy);
                    this.createdNew.emit(copy);
                }
            },
            error: (error) => {
                this.loadingRelatedBackend = false;
                this.userMessages = [{
                    id: "COPY-ERROR", severity: "error", summary: "Copy failed",
                    detail: "Server error copying the prompt template: " + GeboAIPromptAdminComponent.reasonOf(error)
                }];
            }
        });
    }

    /** Delete is possible only when editing is enabled, the template is a mongo one, and the backend allows it. */
    public get deleteDisabled(): boolean {
        return !this.editingEnabled || this.isStaticTemplate || !this.canDelete;
    }

    /** Populate the editing control when an existing template is loaded. */
    protected override onLoadedPersistentData(actualValue: GPromptTemplateConfig): void {
        this.formGroup.controls["promptTemplate"].setValue(actualValue);
    }

    /** Populate the editing control for a new template. */
    protected override onNewData(actualValue: GPromptTemplateConfig): void {
        this.formGroup.controls["promptTemplate"].setValue(actualValue);
    }

    /**
     * Saves the edited template following the prompt-template rules: a static
     * template is overridden by inserting a mongo copy, a mongo template is
     * updated, and a brand new one is inserted.
     */
    override doSave(successfulActionCallback?: (data: GPromptTemplateConfig) => void): void {
        const value = this.template;
        if (!value || this.saveDisabled) {
            return;
        }
        const persist$: Observable<GPromptTemplateConfig> = (this.isStaticTemplate || !value.code)
            ? this.insert(value)
            : this.save(value);
        this.loadingRelatedBackend = true;
        persist$.subscribe({
            next: (returned) => {
                this.mode = "EDIT";
                this.entity = returned;
                this.formGroup.controls["promptTemplate"].setValue(returned);
                this.refreshCanDelete(returned);
                this.userMessages = [{
                    id: "OK", severity: "success", summary: "Saved with success",
                    detail: "Prompt template saved successfully"
                }];
                this.updated.emit(returned);
                if (successfulActionCallback) {
                    try {
                        successfulActionCallback(returned);
                    } catch (e) {
                        console.error(e);
                    }
                }
                this.cancelAction.emit(true);
            },
            error: (error) => {
                this.userMessages = [{ id: "SERVERERROR", severity: "error", detail: "Server error saving: " + GeboAIPromptAdminComponent.reasonOf(error) }];
            },
            complete: () => {
                this.loadingRelatedBackend = false;
            }
        });
    }

    /**
     * Deletes the current mongo template after confirmation.
     */
    override doDelete(successfulActionCallback?: (data: GPromptTemplateConfig) => void): void {
        const value = this.template;
        if (!value || this.deleteDisabled) {
            return;
        }
        this.confirmSvc.confirm({
            icon: "pi pi-exclamation-triangle",
            header: "Delete confirm",
            message: "Are you sure you want to delete this prompt template?",
            closeOnEscape: true,
            accept: () => {
                this.loadingRelatedBackend = true;
                this.delete(value).subscribe({
                    next: (ok) => {
                        if (ok) {
                            if (successfulActionCallback) {
                                try {
                                    successfulActionCallback(value);
                                } catch (e) {
                                    console.error(e);
                                }
                            }
                            this.deleted.emit(true);
                            this.cancelAction.emit(true);
                        } else {
                            this.userMessages = [{ id: "CANNOT_DELETE", severity: "error", detail: "Cannot delete this prompt template" }];
                        }
                    },
                    error: (error) => {
                        this.userMessages = [{ id: "SERVERERROR", severity: "error", detail: "Server error deleting: " + error }];
                    },
                    complete: () => {
                        this.loadingRelatedBackend = false;
                    }
                });
            }
        });
    }

    /** Refreshes the delete-enabled flag for the given template. */
    private refreshCanDelete(value: GPromptTemplateConfig): void {
        this.canBeDeleted(value).subscribe({
            next: (returned) => {
                this.canDelete = returned.canBeDeleted;
            }
        });
    }

    /**
     * Finds a prompt configuration by its code (mongo override preferred over the static one).
     */
    override findByCode(code: string): Observable<GPromptTemplateConfig | null> {
        return this.geboPromptConfigurationService.findPromptConfigByCode(code);
    }

    /**
     * Updates an existing (mongo) prompt configuration.
     */
    override save(value: GPromptTemplateConfig): Observable<GPromptTemplateConfig> {
        return this.geboPromptConfigurationService.updatePromptConfig(value);
    }

    /**
     * Inserts a mongo prompt configuration. When overriding a static template the
     * configDeclarated flag is cleared so the backend accepts the persistence and
     * the override resolves ahead of the static one.
     */
    override insert(value: GPromptTemplateConfig): Observable<GPromptTemplateConfig> {
        const persistable: GPromptTemplateConfig = { ...value, configDeclarated: false };
        return this.geboPromptConfigurationService.insertPromptConfig(persistable);
    }

    /**
     * Deletes a (mongo) prompt configuration.
     */
    override delete(value: GPromptTemplateConfig): Observable<boolean> {
        return this.geboPromptConfigurationService.deletePromptConfig(value).pipe(map(() => true));
    }

    /**
     * Only mongo templates can be deleted; static (.yml) ones cannot.
     */
    override canBeDeleted(value: GPromptTemplateConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        const isMongo = value?.configDeclarated !== true;
        return of({
            canBeDeleted: isMongo,
            message: isMongo ? "can delete"
                : "This prompt template is declared in the server configuration and cannot be deleted; only a mongo override can."
        });
    }
}
