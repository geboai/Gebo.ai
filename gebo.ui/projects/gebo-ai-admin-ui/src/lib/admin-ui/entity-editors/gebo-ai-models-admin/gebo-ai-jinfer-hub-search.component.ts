/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/**
 * The window choosing a Hugging Face repository for a jinfer model editor: a table of the
 * repositories jinfer runs as the editor's kind, the most downloaded first, by pages, with the
 * details that tell them apart (architecture, size, context, task declared, downloads, likes, last
 * change, licence, access). Typing filters them by name on Hugging Face itself. A repository that
 * declares no task is listed when its architecture fits the kind, marked as not declaring it. The
 * last row of the window takes an exact repository (owner/name[@revision]) the search does not
 * show, such as a private one. Choosing a repository closes the window and lists its files in the
 * models folder.
 */
import { ChangeDetectionStrategy, Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from "@angular/core";
import { GUserMessage, JinferHubModel, JinferHubSearchPage, JinferModelsHubControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";
import { TableLazyLoadEvent } from "@openng/optimus-ui/table";
import { debounceTime, distinctUntilChanged, Subject, Subscription } from "rxjs";

/** The repositories of one page: the page size the node serves. */
const PAGE_SIZE = 30;

@Component({
    selector: "gebo-ai-jinfer-hub-search",
    templateUrl: "gebo-ai-jinfer-hub-search.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAiLargeLanguageModelsModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIJinferHubSearchComponent"), multi: false }
    ]
})
export class GeboAIJinferHubSearchComponent implements OnInit, OnChanges, OnDestroy {
    /** The kind of the editor: only the repositories jinfer runs as this kind are listed. */
    @Input() kind?: string;
    /** The code of the optional Hugging Face token secret the editor chose: it shows private repositories too. */
    @Input() secretCode?: string;
    @Input() visible: boolean = false;
    @Output() visibleChange: EventEmitter<boolean> = new EventEmitter();
    /** Emits the repository chosen (owner/name[@revision]). */
    @Output() chosen: EventEmitter<string> = new EventEmitter();

    protected readonly pageSize = PAGE_SIZE;
    protected models: JinferHubModel[] = [];
    protected first: number = 0;
    protected totalRecords: number = 0;
    protected loading: boolean = false;
    protected filter: string = "";
    /** The exact repository typed, for one the search does not show. */
    protected repository: string = "";
    protected searchable: boolean = true;
    protected reachable: boolean = true;
    protected note?: string;
    protected messages: GUserMessage[] = [];

    private filterChanges = new Subject<string>();
    private subscriptions = new Subscription();
    private loaded = false;

    constructor(private hubService: JinferModelsHubControllerService) { }

    ngOnInit(): void {
        this.subscriptions.add(this.filterChanges.pipe(debounceTime(500), distinctUntilChanged()).subscribe(() => {
            this.first = 0;
            this.totalRecords = 0;
            this.load();
        }));
    }

    ngOnDestroy(): void {
        this.subscriptions.unsubscribe();
    }

    /** Another kind or another token is another search: it is read again when the window opens. */
    ngOnChanges(changes: SimpleChanges): void {
        if (changes["kind"] || changes["secretCode"]) {
            this.loaded = false;
            this.first = 0;
            this.totalRecords = 0;
            this.models = [];
            if (this.visible) {
                this.load();
            }
        }
    }

    /** The window opened: the first page is read once, then kept while the editor is open. */
    protected onShow(): void {
        if (!this.loaded) {
            this.load();
        }
    }

    protected close(): void {
        this.visible = false;
        this.visibleChange.emit(false);
    }

    protected onFilterChanged(text: string): void {
        this.filterChanges.next(text?.trim() ?? "");
    }

    protected onLazyLoad(event: TableLazyLoadEvent): void {
        const first = event.first ?? 0;
        if (first === this.first && this.loaded) return;
        this.first = first;
        this.load();
    }

    private load(): void {
        if (!this.kind) return;
        this.loading = true;
        this.messages = [];
        const page = Math.floor(this.first / PAGE_SIZE);
        this.hubService.searchJinferHubModels(this.kind, this.filter?.trim() || undefined, page, this.secretCode || undefined)
            .subscribe({
                next: (status) => {
                    this.loaded = true;
                    this.messages = (status?.messages ?? []).filter(m => m.severity !== "success") as GUserMessage[];
                    const result: JinferHubSearchPage | undefined = status?.result;
                    this.searchable = result?.searchable !== false;
                    this.reachable = result?.reachable !== false;
                    this.note = result?.note;
                    this.models = result?.models ?? [];
                    // Hugging Face gives no total: the paginator knows the pages read and whether one follows
                    const known = this.first + this.models.length + (result?.more ? 1 : 0);
                    this.totalRecords = page === 0 ? known : Math.max(this.totalRecords, known);
                },
                error: () => { this.loading = false; },
                complete: () => { this.loading = false; }
            });
    }

    protected choose(repository?: string): void {
        const chosen = repository?.trim();
        if (!chosen) return;
        this.chosen.emit(chosen);
        this.close();
    }

    /** A count of parameters as people read it (1.2 B, 596 M). */
    protected formatParameters(value?: number): string {
        if (value == null || value <= 0) return "";
        if (value >= 1e9) return (value / 1e9).toFixed(1) + " B";
        if (value >= 1e6) return (value / 1e6).toFixed(0) + " M";
        return (value / 1e3).toFixed(0) + " K";
    }

    protected hubUrl(repository?: string): string {
        return "https://huggingface.co/" + (repository ?? "");
    }
}
