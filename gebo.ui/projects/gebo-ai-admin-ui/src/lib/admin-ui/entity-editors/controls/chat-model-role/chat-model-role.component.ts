/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, Input, OnChanges, OnDestroy, SimpleChanges, ChangeDetectionStrategy } from "@angular/core";
import { AbstractControl, FormGroup, ValidationErrors, ValidatorFn } from "@angular/forms";
import { ChatModelsControllerService, GBaseChatModelConfig } from "@Gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";
import { Subscription } from "rxjs";

/**
 * The role of a chat model in the platform: the system default service model, the
 * system default chat model, the system architect model (the interactive configuration
 * of the platform works with it) or a chat model used where it is explicitly configured.
 */
export type ChatModelRole = "SERVICE" | "DEFAULT_CHAT" | "ARCHITECT" | "CHAT";

/** The model uses and default flag a role stands for. */
export function chatModelRoleValues(role: ChatModelRole): { forUses: GBaseChatModelConfig.ForUsesEnum[], defaultModel: boolean } {
    switch (role) {
        case "SERVICE": return { forUses: ["INTERNAL_SERVICES"], defaultModel: false };
        case "DEFAULT_CHAT": return { forUses: ["CHAT"], defaultModel: true };
        case "ARCHITECT": return { forUses: ["ARCHITECT"], defaultModel: false };
        default: return { forUses: ["CHAT"], defaultModel: false };
    }
}

/** The role a chat model configuration holds, from its model uses and default flag. */
export function chatModelRoleOf(forUses?: GBaseChatModelConfig.ForUsesEnum[] | null, defaultModel?: boolean | null): ChatModelRole {
    if (defaultModel === true) {
        return "DEFAULT_CHAT";
    }
    if (forUses && forUses.some(use => use === "INTERNAL_SERVICES")) {
        return "SERVICE";
    }
    if (forUses && forUses.some(use => use === "ARCHITECT")) {
        return "ARCHITECT";
    }
    return "CHAT";
}

/**
 * Chooses the role of a chat model in a radio panel: (A) system default service model,
 * (B) system default chat model, (C) system architect model, (D) chat model. It edits
 * the forUses and defaultModel controls of the chat model configuration form it is
 * given; the platform keeps one model for each of the three system roles, the model
 * losing a role becoming a chat model.
 * <p>
 * The architect role is for the models the models library flags as fit for it only
 * (frontier models with a context of about a million tokens): the component asks the
 * backend about the model chosen in the form (its modelTypeCode and choosedModel
 * controls), offers the role only for a fit model and makes the form invalid while the
 * role is held by a model that is not. The backend refuses such a configuration too.
 */
@Component({
    selector: "gebo-ai-chat-model-role-component",
    templateUrl: "chat-model-role.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIChatModelRoleModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAIChatModelRoleComponent") }
    ]
})
export class GeboAIChatModelRoleComponent implements OnChanges, OnDestroy {
    /** The chat model configuration form, holding the forUses and defaultModel controls. */
    @Input() formGroup?: FormGroup;
    protected role: ChatModelRole = "CHAT";
    protected disabled: boolean = false;
    /**
     * Whether the model chosen in the form may be the system architect model: true or
     * false as the models library tells, undefined while it is asked or when it could
     * not be asked.
     */
    protected architectFit?: boolean;
    /** The model type and model the last answer (or the running question) is about. */
    private architectAskedFor?: string;
    private architectQuestion?: Subscription;
    private subscription?: Subscription;
    /** The form the validation rule of the architect role was put on. */
    private validatedForm?: FormGroup;
    /** A configuration holding the architect role with a model not fit for it is not valid. */
    private readonly architectRule: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
        const uses: GBaseChatModelConfig.ForUsesEnum[] = control.value ?? [];
        return uses.some(use => use === "ARCHITECT") && this.architectFit === false ? { architectModelNotFit: true } : null;
    };

    constructor(private chatModelsControllerService: ChatModelsControllerService) {
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (changes["formGroup"]) {
            this.subscription?.unsubscribe();
            this.removeArchitectRule();
            this.architectAskedFor = undefined;
            this.architectFit = undefined;
            if (this.formGroup) {
                this.validatedForm = this.formGroup;
                this.formGroup.get("forUses")?.addValidators(this.architectRule);
            }
            this.readRole();
            if (this.formGroup) {
                // the configuration is loaded after the form is built: its role follows it
                this.subscription = this.formGroup.valueChanges.subscribe(() => this.readRole());
                const statusSubscription = this.formGroup.statusChanges.subscribe(() => this.readRole());
                this.subscription.add(statusSubscription);
            }
        }
    }

    ngOnDestroy(): void {
        this.subscription?.unsubscribe();
        this.architectQuestion?.unsubscribe();
        this.removeArchitectRule();
    }

    private removeArchitectRule(): void {
        const control = this.validatedForm?.get("forUses");
        if (control) {
            control.removeValidators(this.architectRule);
            control.updateValueAndValidity({ emitEvent: false });
        }
        this.validatedForm = undefined;
    }

    /** The architect role is shown as an error while a model not fit for it holds it. */
    protected get architectRefused(): boolean {
        return this.role === "ARCHITECT" && this.architectFit === false;
    }

    /**
     * Asks whether the model now chosen in the form may be the system architect model,
     * once for each model type and model, and validates the form again on the answer.
     */
    private askArchitectFit(): void {
        const modelTypeCode: string | undefined = this.formGroup?.get("modelTypeCode")?.value || undefined;
        const chosen = this.formGroup?.get("choosedModel")?.value;
        const modelCode: string | undefined = (typeof chosen === "string" ? chosen : chosen?.code) || undefined;
        const askedFor = (modelTypeCode ?? "") + "|" + (modelCode ?? "");
        if (askedFor === this.architectAskedFor) {
            return;
        }
        this.architectAskedFor = askedFor;
        this.architectQuestion?.unsubscribe();
        if (!modelTypeCode || !modelCode) {
            // no model chosen yet: nothing can hold the role
            this.architectAnswered(false);
            return;
        }
        this.architectFit = undefined;
        this.architectQuestion = this.chatModelsControllerService.getChatModelRolesSupport({ modelTypeCode: modelTypeCode, modelCodes: [modelCode] }).subscribe({
            next: (support) => this.architectAnswered((support?.architectModels ?? []).some(code => code === modelCode)),
            // not asked: the role is not offered, and the backend refuses a model not fit for it
            error: () => this.architectAnswered(undefined)
        });
    }

    private architectAnswered(fit: boolean | undefined): void {
        this.architectFit = fit;
        this.formGroup?.get("forUses")?.updateValueAndValidity();
    }

    private readRole(): void {
        const forUses = this.formGroup?.get("forUses");
        const defaultModel = this.formGroup?.get("defaultModel");
        this.role = chatModelRoleOf(forUses?.value, defaultModel?.value);
        this.disabled = !this.formGroup || this.formGroup.disabled || !!forUses?.disabled;
        this.askArchitectFit();
    }

    protected chooseRole(role: ChatModelRole): void {
        if (!this.formGroup || this.disabled) {
            return;
        }
        if (role === "ARCHITECT" && this.architectFit !== true) {
            // only a model the models library flags as fit takes the role
            return;
        }
        this.role = role;
        const values = chatModelRoleValues(role);
        this.formGroup.patchValue(values);
        this.formGroup.get("forUses")?.markAsDirty();
        this.formGroup.get("defaultModel")?.markAsDirty();
    }
}
