/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, EventEmitter, Injectable, Input, Output, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup, Validators } from "@angular/forms";
import {
    BraveSearchConfigurationControllerService,
    GoogleSearchConfigurationControllerService,
    NestdaddySearchConfigurationControllerService,
    SearxngSearchConfigurationControllerService,
    SerpapiSearchConfigurationControllerService,
    TavilySearchConfigurationControllerService
} from "@gebo.ai/gebo-ai-rest-api";
import { AbstractStatusService, BaseWizardSectionComponent, fieldHostComponentName, GEBO_AI_FIELD_HOST, SetupWizardComunicationService } from "@gebo.ai/reusable-ui";
import { ToastMessageOptions } from "@openng/optimus-ui/api";
import { forkJoin, map, Observable, of, switchMap } from "rxjs";

/** Provider ids match each handler's getProductId() on the backend. */
export type WebSearchProviderId = "google" | "tavily" | "brave" | "searxng" | "serpapi" | "nestdaddy";

const ALL_PROVIDERS: WebSearchProviderId[] = ["google", "tavily", "brave", "searxng", "serpapi", "nestdaddy"];

/** The provider activated, as an entity form names an entry: the code of its settings and its name. */
export interface WebSearchProviderActivated {
    code?: string;
    description: string;
    provider: WebSearchProviderId;
}

/** What a provider's fast insert answers: the settings saved, or the connection test's errors */
interface ProviderSaveStatus {
    result?: { code?: string };
    messages?: unknown[];
    hasErrorMessages?: boolean;
}

/**
 * Setup status for the whole "web search" section: setup when ANY provider is
 * configured (only one can be active at a time - see the wizard).
 */
@Injectable()
export class WebSearchStatusService extends AbstractStatusService {
    constructor(
        private google: GoogleSearchConfigurationControllerService,
        private tavily: TavilySearchConfigurationControllerService,
        private brave: BraveSearchConfigurationControllerService,
        private searxng: SearxngSearchConfigurationControllerService,
        private serpapi: SerpapiSearchConfigurationControllerService,
        private nestdaddy: NestdaddySearchConfigurationControllerService) {
        super();
    }
    public override getBooleanStatus(): Observable<boolean> {
        return forkJoin([
            this.google.getGoogleSearchStatus(),
            this.tavily.getTavilySearchStatus(),
            this.brave.getBraveSearchStatus(),
            this.searxng.getSearxngSearchStatus(),
            this.serpapi.getSerpapiSearchStatus(),
            this.nestdaddy.getNestdaddySearchStatus()
        ]).pipe(map(statuses => statuses.some(s => s?.isSetup === true)));
    }
}

@Component({
    selector: "gebo-ai-web-search-wizard-component",
    templateUrl: "web-search-wizard.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAIWebSearchWizardComponent") }]
})
export class GeboAIWebSearchWizardComponent extends BaseWizardSectionComponent {

    /** Which provider is currently active (has stored credentials), if any. */
    protected activeProvider?: WebSearchProviderId;
    /** The provider the admin is currently editing in the form. */
    protected selectedProvider: WebSearchProviderId = "tavily";
    protected editing = false;

    /**
     * The section shown as the form of the web search provider (an agent asking the
     * administrator to activate one): it opens on the choice of the provider.
     */
    @Input() asEntityForm = false;
    /** The provider the form opens on, when the one who opens it proposes one. */
    @Input() proposedProvider?: string;
    /** A provider was activated: its settings were checked with one search and saved. */
    @Output() providerActivated = new EventEmitter<WebSearchProviderActivated>();
    /** The choice of the provider was left with nothing saved. */
    @Output() cancelAction = new EventEmitter<boolean>();
    /** The form opened on a proposed provider: the active one does not take its place. */
    private opensOnProposed = false;

    protected readonly providers: { id: WebSearchProviderId; label: string; needsEngineId?: boolean; needsBaseUrl?: boolean; keyOptional?: boolean; hint: string }[] = [
        { id: "google", label: "Google Programmable Search", needsEngineId: true, hint: "Legacy Google Custom Search JSON API (API key + Programmable Search Engine id)." },
        { id: "tavily", label: "Tavily", hint: "LLM-oriented search API returning extracted content. API key only." },
        { id: "brave", label: "Brave Search", hint: "Independent web index. Subscription token only." },
        { id: "searxng", label: "SearXNG (self-hosted)", needsBaseUrl: true, keyOptional: true, hint: "Self-hosted meta-search. Instance URL required; API key only if your instance is protected." },
        { id: "serpapi", label: "SerpApi", hint: "Real Google/Bing/DuckDuckGo SERP via SerpApi. API key only (paid)." },
        { id: "nestdaddy", label: "NestDaddy", hint: "Independent web index (not Google results), plus its news search and world, financial and tech news feeds as search sources of their own. API key only (paid)." }
    ];

    protected formGroup: FormGroup = new FormGroup({
        apiKey: new FormControl(""),
        customSearchEngineId: new FormControl(""),
        baseUrl: new FormControl("")
    });

    constructor(
        setupWizardComunicationService: SetupWizardComunicationService,
        private google: GoogleSearchConfigurationControllerService,
        private tavily: TavilySearchConfigurationControllerService,
        private brave: BraveSearchConfigurationControllerService,
        private searxng: SearxngSearchConfigurationControllerService,
        private serpapi: SerpapiSearchConfigurationControllerService,
        private nestdaddy: NestdaddySearchConfigurationControllerService) {
        super(setupWizardComunicationService);
    }

    protected get selectedMeta() {
        return this.providers.find(p => p.id === this.selectedProvider)!;
    }

    protected providerLabel(id?: WebSearchProviderId): string {
        return this.providers.find(p => p.id === id)?.label ?? "none";
    }

    override ngOnInit(): void {
        if (this.asEntityForm) {
            const proposed = this.providers.find(p => p.id === String(this.proposedProvider ?? "").toLowerCase());
            if (proposed) {
                this.selectedProvider = proposed.id;
                this.opensOnProposed = true;
            }
            this.startEditing();
        }
        super.ngOnInit();
    }

    public override reloadData(): void {
        this.loading = true;
        forkJoin([
            this.google.getGoogleSearchStatus(),
            this.tavily.getTavilySearchStatus(),
            this.brave.getBraveSearchStatus(),
            this.searxng.getSearxngSearchStatus(),
            this.serpapi.getSerpapiSearchStatus(),
            this.nestdaddy.getNestdaddySearchStatus()
        ]).subscribe({
            next: ([g, t, b, s, sp, nd]) => {
                this.activeProvider = g?.isSetup ? "google" : t?.isSetup ? "tavily" : b?.isSetup ? "brave" : s?.isSetup ? "searxng" : sp?.isSetup ? "serpapi" : nd?.isSetup ? "nestdaddy" : undefined;
                if (this.activeProvider && !this.opensOnProposed) {
                    this.selectedProvider = this.activeProvider;
                    this.applyValidators();
                }
            },
            complete: () => { this.loading = false; }
        });
    }

    protected startEditing(): void {
        this.editing = true;
        this.applyValidators();
    }

    protected onProviderChange(): void {
        this.applyValidators();
    }

    private applyValidators(): void {
        const meta = this.selectedMeta;
        this.formGroup.get("apiKey")!.setValidators(meta.keyOptional ? [] : [Validators.required]);
        this.formGroup.get("customSearchEngineId")!.setValidators(meta.needsEngineId ? [Validators.required] : []);
        this.formGroup.get("baseUrl")!.setValidators(meta.needsBaseUrl ? [Validators.required] : []);
        this.formGroup.get("apiKey")!.updateValueAndValidity();
        this.formGroup.get("customSearchEngineId")!.updateValueAndValidity();
        this.formGroup.get("baseUrl")!.updateValueAndValidity();
    }

    /**
     * Deletes the stored credentials of one provider (single-active enforcement),
     * but the one just saved when its code is given.
     */
    private clearProvider(id: WebSearchProviderId, keepCode?: string): Observable<unknown> {
        const others = <T extends { code?: string }>(list: T[]) => list.filter(c => !keepCode || c.code !== keepCode);
        switch (id) {
            case "google":
                return this.google.getGoogleSearchApiCredentials().pipe(map(others), switchMap(list => list.length
                    ? forkJoin(list.map(c => this.google.deleteGGoogleSearchApiCredentials(c))) : of([])));
            case "tavily":
                return this.tavily.getTavilySearchApiCredentials().pipe(map(others), switchMap(list => list.length
                    ? forkJoin(list.map(c => this.tavily.deleteGTavilySearchApiCredentials(c))) : of([])));
            case "brave":
                return this.brave.getBraveSearchApiCredentials().pipe(map(others), switchMap(list => list.length
                    ? forkJoin(list.map(c => this.brave.deleteGBraveSearchApiCredentials(c))) : of([])));
            case "searxng":
                return this.searxng.getSearxngSearchApiCredentials().pipe(map(others), switchMap(list => list.length
                    ? forkJoin(list.map(c => this.searxng.deleteGSearxngSearchApiCredentials(c))) : of([])));
            case "serpapi":
                return this.serpapi.getSerpapiSearchApiCredentials().pipe(map(others), switchMap(list => list.length
                    ? forkJoin(list.map(c => this.serpapi.deleteGSerpapiSearchApiCredentials(c))) : of([])));
            case "nestdaddy":
                return this.nestdaddy.getNestdaddySearchApiCredentials().pipe(map(others), switchMap(list => list.length
                    ? forkJoin(list.map(c => this.nestdaddy.deleteGNestdaddySearchApiCredentials(c))) : of([])));
        }
    }

    private insertSelected(): Observable<ProviderSaveStatus> {
        const v = this.formGroup.value;
        switch (this.selectedProvider) {
            case "google":
                return this.google.fastInsertGoogleSearchApiCredentials({ apiKey: v.apiKey, customSearchEngineId: v.customSearchEngineId, enabled: true });
            case "tavily":
                return this.tavily.fastInsertTavilySearchApiCredentials({ apiKey: v.apiKey, enabled: true });
            case "brave":
                return this.brave.fastInsertBraveSearchApiCredentials({ apiKey: v.apiKey, enabled: true });
            case "searxng":
                return this.searxng.fastInsertSearxngSearchApiCredentials({ baseUrl: v.baseUrl, apiKey: v.apiKey, enabled: true });
            case "serpapi":
                return this.serpapi.fastInsertSerpapiSearchApiCredentials({ apiKey: v.apiKey, enabled: true });
            case "nestdaddy":
                return this.nestdaddy.fastInsertNestdaddySearchApiCredentials({ apiKey: v.apiKey, enabled: true });
        }
    }

    /**
     * Enforce single active: store the selected one first - the backend tests it
     * with one search and refuses it, telling why, when it does not work - and only
     * once it is stored clear every other provider and the selected one's previous
     * settings, so exactly one web-search provider (and therefore one LLM tool) is
     * active and a refused key never leaves web search switched off.
     */
    protected save(): void {
        this.loading = true;
        this.userMessages = [];
        let savedCode: string | undefined;
        // what tells this provider from another of its kind, read before the form is emptied
        const named = this.selectedMeta.needsBaseUrl ? this.formGroup.value.baseUrl
            : this.selectedMeta.needsEngineId ? this.formGroup.value.customSearchEngineId : undefined;
        this.insertSelected().pipe(switchMap(status => {
            this.userMessages = (status?.messages ?? []) as ToastMessageOptions[];
            if (status?.hasErrorMessages === true || !status?.result) {
                return of(false);
            }
            const saved = status.result.code;
            savedCode = saved;
            return forkJoin(ALL_PROVIDERS.map(id => this.clearProvider(id, id === this.selectedProvider ? saved : undefined)))
                .pipe(map(() => true));
        })).subscribe({
            next: (saved) => {
                if (!saved) {
                    return;
                }
                this.editing = false;
                this.opensOnProposed = false;
                this.formGroup.reset();
                this.providerActivated.emit({
                    code: savedCode,
                    description: this.providerLabel(this.selectedProvider) + (named ? " - " + String(named).trim() : ""),
                    provider: this.selectedProvider
                });
                this.reloadData();
            },
            error: () => { this.loading = false; },
            complete: () => { this.loading = false; }
        });
    }

    /** Deactivate web search entirely (clears every provider). */
    protected clearAll(): void {
        this.loading = true;
        forkJoin(ALL_PROVIDERS.map(id => this.clearProvider(id))).subscribe({
            next: () => { this.activeProvider = undefined; this.reloadData(); },
            complete: () => { this.loading = false; }
        });
    }

    protected cancel(): void {
        this.editing = false;
        this.formGroup.reset();
        this.cancelAction.emit(true);
    }
}
