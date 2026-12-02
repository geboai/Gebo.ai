/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/**
 * The models area of the node answering, for the models Gebo.ai runs itself (jinfer): whether this
 * node can run them, the models of the bundled catalog with their state (downloaded, downloading,
 * to download), the other files already downloaded, and the removal of a file no configuration
 * uses. Every kind of model has its own folder in the area (GEBO_WORK_DIRECTORY/jinfer/models):
 * a model editor shows the folder of its kind, the guided setup every kind, and asks the kind only
 * for a file downloaded from a repository. A model configuration is saved only once its files are
 * in the folder of its kind, so the guided setup and the model editors download from here first.
 */
import { Component, EventEmitter, Input, OnDestroy, OnInit, Output, ChangeDetectionStrategy } from "@angular/core";
import {
    GUserMessage, JinferCachedModel, JinferCatalogModel, JinferDownloadStatus, JinferModelsHubControllerService, JinferRemoteFile,
    JinferRuntimeInfo
} from "@Gebo.ai/gebo-ai-rest-api";
import { ExtendedConfirmation, fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAITranslationService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { concat, forkJoin, Subscription, take, timer } from "rxjs";
import { formatJinferBytes } from "./gebo-ai-jinfer-bytes";

/** One catalog model as the folder shows it. */
interface JinferCatalogRow {
    model: JinferCatalogModel;
    download?: JinferDownloadStatus;
}

@Component({
    selector: "gebo-ai-jinfer-models-folder",
    templateUrl: "gebo-ai-jinfer-models-folder.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAiLargeLanguageModelsModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIJinferModelsFolderComponent"), multi: false }
    ]
})
export class GeboAIJinferModelsFolderComponent implements OnInit, OnDestroy {
    /** The kinds shown (CHAT, EMBEDDING, RANKER, DECISION, TEXT_TO_SPEECH, TRANSCRIPT); every kind when empty. */
    @Input() kinds: string[] = [];
    /** Emits the reference of every model whose download completed while this folder was shown. */
    @Output() downloaded: EventEmitter<string> = new EventEmitter();

    protected runtime?: JinferRuntimeInfo;
    protected catalogRows: JinferCatalogRow[] = [];
    /** The downloaded files that are not a catalog model or one of its companions. */
    protected otherFiles: JinferCachedModel[] = [];
    protected messages: GUserMessage[] = [];
    /** The repository typed to download a model that is not in the catalog (owner/name[@revision]). */
    protected repository: string = "";
    /** The kind whose folder receives a file downloaded from a repository, asked when several kinds are shown. */
    protected repositoryKind: string = "CHAT";
    protected readonly kindOptions: { label: string, value: string }[] = [
        { label: "Chat", value: "CHAT" },
        { label: "Embedding", value: "EMBEDDING" },
        { label: "Ranker", value: "RANKER" },
        { label: "Decision", value: "DECISION" },
        { label: "Text to speech", value: "TEXT_TO_SPEECH" },
        { label: "Speech recognition", value: "TRANSCRIPT" }
    ];
    /** The model files of the repository last listed, null before any listing. */
    protected repositoryFiles: JinferRemoteFile[] | null = null;
    protected listingRepository: boolean = false;
    protected loading: boolean = false;
    protected readonly formatBytes = formatJinferBytes;

    private catalog: JinferCatalogModel[] = [];
    private cached: JinferCachedModel[] = [];
    private downloads: JinferDownloadStatus[] = [];
    private polling?: Subscription;

    constructor(private hubService: JinferModelsHubControllerService, private confirmService: ConfirmationService,
        private translationService: GeboAITranslationService) { }

    ngOnInit(): void {
        if (this.kind) {
            this.repositoryKind = this.kind;
        }
        this.reload();
    }

    /** The one kind shown, when this folder belongs to a model editor. */
    protected get kind(): string | undefined {
        return this.kinds?.length === 1 ? this.kinds[0] : undefined;
    }

    /** The kind a catalog model is downloaded as here: the editor's, else the model's first. */
    protected kindOf(model: JinferCatalogModel): string | undefined {
        const kinds = (model.kinds ?? []) as string[];
        return this.kind && kinds.indexOf(this.kind) >= 0 ? this.kind : kinds[0];
    }

    /** The folder of a kind, as the models area names it. */
    protected folderOf(kind?: string): string {
        return kind ? kind.toLowerCase().replace(/_/g, "-") + "-models" : "";
    }

    protected repositoryKindChanged(): void {
        this.repositoryFiles = null;
    }

    ngOnDestroy(): void {
        this.polling?.unsubscribe();
    }

    /** Reads again the node's readiness, the catalog, the downloaded files and the downloads. */
    reload(): void {
        this.loading = true;
        forkJoin({
            runtime: this.hubService.getJinferRuntimeInfo(),
            catalog: this.hubService.getJinferCatalogModels(this.kind),
            cached: this.hubService.getJinferCachedModels(this.kind),
            downloads: this.hubService.getJinferDownloads()
        }).subscribe({
            next: (r) => {
                this.runtime = r.runtime;
                this.catalog = r.catalog ?? [];
                this.cached = r.cached ?? [];
                this.downloads = r.downloads ?? [];
                this.rebuild();
                this.pollWhileDownloading();
            },
            error: () => { this.loading = false; },
            complete: () => { this.loading = false; }
        });
    }

    protected download(row: JinferCatalogRow): void {
        const kind = this.kindOf(row.model);
        if (!row.model.ref || !kind) return;
        this.messages = [];
        this.hubService.startJinferDownload({ kind: kind as any, ref: row.model.ref, companions: row.model.companions ?? {} }).subscribe({
            next: (status) => {
                this.messages = (status?.messages ?? []) as GUserMessage[];
                if (status?.result) {
                    this.downloads = [...this.downloads.filter(d => !this.same(d, status.result)), status.result];
                    this.rebuild();
                    this.pollWhileDownloading();
                }
            }
        });
    }

    private same(a?: JinferDownloadStatus, b?: JinferDownloadStatus): boolean {
        return !!a && !!b && a.ref === b.ref && a.kind === b.kind;
    }

    /** Lists the model files (GGUF, and .bin companions) of the top folder of the repository typed. */
    protected listRepository(): void {
        const repository = this.repository?.trim();
        if (!repository) return;
        this.messages = [];
        this.listingRepository = true;
        this.hubService.getJinferRepositoryFiles(this.repositoryKind, repository).subscribe({
            next: (status) => {
                this.messages = (status?.messages ?? []).filter(m => m.severity !== "success") as GUserMessage[];
                this.repositoryFiles = status?.result ?? [];
            },
            error: () => { this.listingRepository = false; },
            complete: () => { this.listingRepository = false; }
        });
    }

    /** Downloads one file of the repository listed (a model, or a companion such as a projector) into the folder of the kind chosen. */
    protected downloadFile(file: JinferRemoteFile): void {
        if (!file.ref) return;
        this.messages = [];
        this.hubService.startJinferDownload({ kind: this.repositoryKind as any, ref: file.ref, companions: {} }).subscribe({
            next: (status) => {
                this.messages = (status?.messages ?? []).filter(m => m.severity !== "success") as GUserMessage[];
                if (status?.result) {
                    this.downloads = [...this.downloads.filter(d => !this.same(d, status.result)), status.result];
                    this.pollWhileDownloading();
                }
            }
        });
    }

    /** The download of a listed file into the folder of the kind chosen, when one was started. */
    protected downloadOf(ref?: string): JinferDownloadStatus | undefined {
        return ref ? this.downloads.find(d => d.ref === ref && d.kind === this.repositoryKind) : undefined;
    }

    /** Removes one downloaded file that is not part of a catalog model. */
    protected remove(file: JinferCachedModel): void {
        if (!file.ref) return;
        this.confirmRemoval([file]);
    }

    /** Removes every downloaded file of a catalog model (the model and its companions). */
    protected removeCatalogModel(model: JinferCatalogModel): void {
        const files = this.filesOf(model);
        if (!model.ref || !files.length) return;
        this.confirmRemoval(files);
    }

    /** The downloaded files of a catalog model, in the folder of the kind it is shown as. */
    private filesOf(model: JinferCatalogModel): JinferCachedModel[] {
        const kind = this.kindOf(model);
        return this.cached.filter(c => c.catalogRef === model.ref && c.ref && c.kind === kind);
    }

    private confirmRemoval(files: JinferCachedModel[]): void {
        const confirmation: ExtendedConfirmation = {
            id: "JinferRemoveConfirmation",
            header: "Remove the model files",
            message: "Remove this model from the models area of this node? It can be downloaded again later.",
            icon: "pi pi-exclamation-triangle",
            accept: () => {
                this.messages = [];
                concat(...files.map(file => this.hubService.removeJinferCachedModel({ kind: file.kind, ref: file.ref }))).subscribe({
                    next: (status) => {
                        this.messages = [...this.messages, ...((status?.messages ?? []) as GUserMessage[])];
                    },
                    complete: () => this.reload(),
                    error: () => this.reload()
                });
            }
        };
        this.translationService.translateConfirmation("GeboAiLargeLanguageModelsModule", "GeboAIJinferModelsFolderComponent", confirmation)
            .pipe(take(1)).subscribe(translated => this.confirmService.confirm(translated ?? confirmation));
    }

    protected isRunning(download?: JinferDownloadStatus): boolean {
        return download?.state === JinferDownloadStatus.StateEnum.RUNNING;
    }

    protected isFailed(download?: JinferDownloadStatus): boolean {
        return download?.state === JinferDownloadStatus.StateEnum.FAILED;
    }

    private rebuild(): void {
        const shown = this.kinds?.length ? this.catalog.filter(e => (e.kinds ?? []).some(k => this.kinds.indexOf(k as string) >= 0)) : this.catalog;
        this.catalogRows = shown.map(model => ({
            model: model,
            download: this.downloads.find(d => d.ref === model.ref && d.kind === this.kindOf(model))
        }));
        // the files of a catalog model are shown on its row; the folder lists the others
        this.otherFiles = this.cached.filter(c => !c.catalogRef);
    }

    /** The configurations loading the files of a catalog model. */
    protected usedByOf(model: JinferCatalogModel): string[] {
        const codes = new Set<string>();
        this.filesOf(model).forEach(c => (c.usedBy ?? []).forEach(u => codes.add(u)));
        return [...codes];
    }

    /** One downloaded file of a catalog model, to remove them by the model's own reference. */
    protected hasFiles(model: JinferCatalogModel): boolean {
        return this.filesOf(model).length > 0;
    }

    /** While a download runs, its state is read again every few seconds; a completed one reloads the folder. */
    private pollWhileDownloading(): void {
        if (this.polling && !this.polling.closed) return;
        if (!this.downloads.some(d => this.isRunning(d))) return;
        this.polling = timer(3000, 3000).subscribe(() => {
            this.hubService.getJinferDownloads().subscribe({
                next: (downloads) => {
                    const before = this.downloads;
                    this.downloads = downloads ?? [];
                    const completed = this.downloads.filter(d => d.state === JinferDownloadStatus.StateEnum.COMPLETED
                        && before.some(b => this.same(b, d) && this.isRunning(b)));
                    if (!this.downloads.some(d => this.isRunning(d))) {
                        this.polling?.unsubscribe();
                    }
                    if (completed.length) {
                        completed.forEach(d => { if (d.ref) this.downloaded.emit(d.ref); });
                        this.reload();
                        if (this.repositoryFiles) {
                            this.listRepository();
                        }
                    } else {
                        this.rebuild();
                    }
                }
            });
        });
    }
}
