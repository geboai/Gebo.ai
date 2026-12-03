/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/**
 * The companion files the chosen jinfer model loads with its weights, as the node finds them: jinfer
 * declares them for the model's architecture ("media", the multimodal projector letting a model read
 * pictures, sound or video; "speculation", a draft head speeding up answers; "lexicon" and "voice"
 * of a speech model), they are downloaded from the model's repository with it and found next to it.
 * Nothing is to be set, except the voice of a speech model, one of the voices of its repository:
 * the choice goes in the "companions" control (a map capability -> file reference) of the editor's form.
 */
import { ChangeDetectionStrategy, Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges } from "@angular/core";
import { FormGroup } from "@angular/forms";
import { JinferModelCompanion, JinferModelsHubControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";
import { Subscription } from "rxjs";

@Component({
    selector: "gebo-ai-jinfer-companions",
    templateUrl: "gebo-ai-jinfer-companions.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAiLargeLanguageModelsModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIJinferCompanionsComponent"), multi: false }
    ]
})
export class GeboAIJinferCompanionsComponent implements OnInit, OnChanges, OnDestroy {
    /** The editor's form, holding the "choosedModel" and "companions" controls. */
    @Input() form?: FormGroup;
    /** The kind of the model (CHAT, EMBEDDING, TEXT_TO_SPEECH...): its folder holds the files. */
    @Input() kind?: string;
    /** Changed by the editor when a download completed, to read the files again. */
    @Input() filesVersion: number = 0;

    protected companions: JinferModelCompanion[] = [];
    private subscriptions = new Subscription();
    private lastAsked?: string;

    constructor(private hubService: JinferModelsHubControllerService) { }

    ngOnInit(): void {
        const choosed = this.form?.controls["choosedModel"];
        if (choosed) {
            this.subscriptions.add(choosed.valueChanges.subscribe(() => this.load()));
        }
        this.load();
    }

    ngOnDestroy(): void {
        this.subscriptions.unsubscribe();
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (changes["filesVersion"] && !changes["filesVersion"].firstChange) {
            this.lastAsked = undefined;
            this.load();
        }
    }

    /** The file name of a reference, as people read it. */
    protected fileName(ref?: string): string {
        return ref ? ref.substring(ref.lastIndexOf("/") + 1) : "";
    }

    protected voiceOptions(companion: JinferModelCompanion): { label: string, value: string }[] {
        return (companion.candidates ?? []).map(c => ({ label: this.fileName(c), value: c }));
    }

    /** The voice chosen goes in the configuration; the other companions are found by the node. */
    protected voiceChosen(companion: JinferModelCompanion, ref: string): void {
        const control = this.form?.controls["companions"];
        if (!control || !companion.capability) return;
        const value: { [key: string]: string } = { ...(control.value ?? {}) };
        value[companion.capability] = ref;
        control.setValue(value);
        control.markAsDirty();
        companion.ref = ref;
        companion.declared = true;
    }

    private load(): void {
        const ref: string | undefined = this.form?.controls["choosedModel"]?.value?.code;
        const named: { [key: string]: string } = this.form?.controls["companions"]?.value ?? {};
        const asked = JSON.stringify([this.kind, ref, named]);
        if (asked === this.lastAsked) return;
        this.lastAsked = asked;
        if (!this.kind || !ref) {
            this.companions = [];
            return;
        }
        this.hubService.describeJinferModelCompanions({ kind: this.kind as any, ref: ref, companions: named })
            .subscribe({
                next: (status) => { this.companions = status?.result ?? []; },
                error: () => { this.companions = []; }
            });
    }
}
