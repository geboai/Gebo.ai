/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/**
 * The companion files a jinfer model loads with its weights, by role: "media" (the multimodal
 * projector that lets a chat or embedding model read pictures, sound or video), "speculation" (a
 * draft head that speeds up a chat model), "lexicon" and "voice" (of a speech model). Each is a
 * file of the folder of the model's kind in the models area. The roles offered are those the model kind accepts; the
 * catalog's models bring their companions when chosen, any other model gets them here.
 * Edits the "companions" control (a map role -> file reference) of the editor's form.
 */
import { Component, Input, OnChanges, OnInit, SimpleChanges, ChangeDetectionStrategy } from "@angular/core";
import { FormGroup } from "@angular/forms";
import { JinferModelsHubControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";

interface CompanionRow {
    role?: string;
    ref?: string;
}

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
export class GeboAIJinferCompanionsComponent implements OnInit, OnChanges {
    /** The editor's form, holding the "companions" control. */
    @Input() form?: FormGroup;
    /** The kind of the model (CHAT, EMBEDDING, TEXT_TO_SPEECH...): its folder holds the files offered. */
    @Input() kind?: string;
    /** The roles this model kind accepts. */
    @Input() roles: string[] = [];
    /** Changed by the editor when a download completed, to read the downloaded files again. */
    @Input() filesVersion: number = 0;

    protected rows: CompanionRow[] = [];
    protected fileOptions: { label: string, value: string }[] = [];
    protected roleOptions: { label: string, value: string }[] = [];

    constructor(private hubService: JinferModelsHubControllerService) { }

    ngOnInit(): void {
        this.readControl();
        this.form?.controls["companions"]?.valueChanges.subscribe(() => this.readControl());
        this.loadFiles();
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (changes["roles"]) {
            this.roleOptions = (this.roles ?? []).map(r => ({ label: r, value: r }));
        }
        if (changes["filesVersion"] && !changes["filesVersion"].firstChange) {
            this.loadFiles();
        }
    }

    protected add(): void {
        const used = new Set(this.rows.map(r => r.role));
        this.rows = [...this.rows, { role: this.roles.find(r => !used.has(r)) }];
    }

    protected removeRow(index: number): void {
        this.rows = this.rows.filter((_, i) => i !== index);
        this.writeControl();
    }

    protected changed(): void {
        this.writeControl();
    }

    /** A role already taken by another row is not offered again. */
    protected rolesFor(row: CompanionRow): { label: string, value: string }[] {
        const taken = new Set(this.rows.filter(r => r !== row).map(r => r.role));
        return this.roleOptions.filter(o => !taken.has(o.value));
    }

    private loadFiles(): void {
        this.hubService.getJinferCachedModels(this.kind).subscribe({
            next: (files) => {
                this.fileOptions = (files ?? []).filter(f => f.ref).map(f => ({ label: f.ref as string, value: f.ref as string }));
                // a companion set to a file not listed (typed, or of another node) stays choosable
                this.rows.filter(r => r.ref && !this.fileOptions.some(o => o.value === r.ref))
                    .forEach(r => this.fileOptions.push({ label: r.ref as string, value: r.ref as string }));
            }
        });
    }

    private readControl(): void {
        const value: { [key: string]: string } = this.form?.controls["companions"]?.value ?? {};
        const current = this.toMap();
        if (JSON.stringify(current) === JSON.stringify(value)) return;
        this.rows = Object.keys(value).map(role => ({ role: role, ref: value[role] }));
        this.rows.filter(r => r.ref && !this.fileOptions.some(o => o.value === r.ref))
            .forEach(r => this.fileOptions.push({ label: r.ref as string, value: r.ref as string }));
    }

    private toMap(): { [key: string]: string } {
        const map: { [key: string]: string } = {};
        this.rows.filter(r => r.role && r.ref).forEach(r => map[r.role as string] = r.ref as string);
        return map;
    }

    private writeControl(): void {
        const control = this.form?.controls["companions"];
        if (!control) return;
        control.setValue(this.toMap());
        control.markAsDirty();
    }
}
