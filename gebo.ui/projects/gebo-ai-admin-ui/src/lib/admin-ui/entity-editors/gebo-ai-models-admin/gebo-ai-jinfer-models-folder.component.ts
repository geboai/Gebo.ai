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
 * uses. Every kind of model has its own folder in the area (GEBO_WORK_DIRECTORY/jinfer/models), and
 * this folder is the one of the editor's kind: a download goes there, unless the header of the
 * downloaded model proves it is another kind, and then the node moves it to that kind's folder and
 * the download says so. A repository is chosen in a window listing the Hugging Face repositories
 * jinfer runs as the kind, or typed there when the search does not show it. An optional Hugging Face token (the editor's secret) opens gated or private
 * repositories. A model configuration is saved only once its files are in the folder of its kind,
 * so the model editors download from here first.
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
    /** The kind of the editor (CHAT, EMBEDDING, RANKER, DECISION, TEXT_TO_SPEECH, TRANSCRIPT): its folder is shown. */
    @Input() kind?: string;
    /** The code of the optional Hugging Face token secret the editor chose. */
    @Input() secretCode?: string;
    /** Emits the reference of every model whose download completed while this folder was shown. */
    @Output() downloaded: EventEmitter<string> = new EventEmitter();

    protected runtime?: JinferRuntimeInfo;
    protected catalogRows: JinferCatalogRow[] = [];
    /** The downloaded files that are not a catalog model or one of its companions. */
    protected otherFiles: JinferCachedModel[] = [];
    protected messages: GUserMessage[] = [];
    /** The repository chosen on Hugging Face, or typed, to download a model that is not in the catalog (owner/name[@revision]). */
    protected repository: string = "";
    /** Whether the window choosing a repository on Hugging Face is open. */
    protected hubSearchVisible: boolean = false;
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
        this.reload();
    }

    /** The folder of a kind, as the models area names it. */
    protected folderOf(kind?: string): string {
        return kind ? kind.toLowerCase().replace(/_/g, "-") + "-models" : "";
    }

    /** A completed download whose model the node moved to the folder of another kind, its header proving it is one. */
    protected isMoved(download?: JinferDownloadStatus): boolean {
        return download?.state === JinferDownloadStatus.StateEnum.COMPLETED && !!download.storedKind
            && download.storedKind !== download.kind;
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
        if (!row.model.ref || !this.kind) return;
        this.messages = [];
        this.hubService.startJinferDownload({
            kind: this.kind as any, ref: row.model.ref, companions: row.model.companions ?? {},
            secretCode: this.secretCode || undefined
        }).subscribe({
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

    /** A repository chosen in the Hugging Face window: its files are listed. */
    protected onRepositoryChosen(repository: string): void {
        this.repository = repository;
        this.repositoryFiles = null;
        this.listRepository();
    }

    /** Lists the model files (GGUF, and .bin companions) of the top folder of the repository chosen. */
    protected listRepository(): void {
        const repository = this.repository?.trim();
        if (!repository || !this.kind) return;
        this.messages = [];
        this.listingRepository = true;
        this.hubService.getJinferRepositoryFiles(this.kind, repository, this.secretCode || undefined).subscribe({
            next: (status) => {
                this.messages = (status?.messages ?? []).filter(m => m.severity !== "success") as GUserMessage[];
                this.repositoryFiles = status?.result ?? [];
            },
            error: () => { this.listingRepository = false; },
            complete: () => { this.listingRepository = false; }
        });
    }

    /** Downloads one file of the repository listed (a model, or a companion such as a projector) into the folder of this kind. */
    protected downloadFile(file: JinferRemoteFile): void {
        if (!file.ref || !this.kind) return;
        this.messages = [];
        this.hubService.startJinferDownload({
            kind: this.kind as any, ref: file.ref, companions: {}, secretCode: this.secretCode || undefined
        }).subscribe({
            next: (status) => {
                this.messages = (status?.messages ?? []).filter(m => m.severity !== "success") as GUserMessage[];
                if (status?.result) {
                    this.downloads = [...this.downloads.filter(d => !this.same(d, status.result)), status.result];
                    this.pollWhileDownloading();
                }
            }
        });
    }

    /** The download of a listed file into the folder of this kind, when one was started. */
    protected downloadOf(ref?: string): JinferDownloadStatus | undefined {
        return ref ? this.downloads.find(d => d.ref === ref && d.kind === this.kind) : undefined;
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

    /** The downloaded files of a catalog model, in the folder of this kind. */
    private filesOf(model: JinferCatalogModel): JinferCachedModel[] {
        return this.cached.filter(c => c.catalogRef === model.ref && c.ref && c.kind === this.kind);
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
        const shown = this.catalog.filter(e => !this.kind || (e.kinds ?? []).some(k => k === this.kind));
        this.catalogRows = shown.map(model => ({
            model: model,
            download: this.downloads.find(d => d.ref === model.ref && d.kind === this.kind)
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
