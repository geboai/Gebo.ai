/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Injectable } from "@angular/core";
import {
    ChatModelsControllerService,
    DecisionModelsControllerService,
    EmbeddingModelsControllersService,
    ImageModelsControllerService,
    RankerModelsControllerService,
    TextToSpeechModelsControllerService,
    TranscriptModelsControllerService
} from "@gebo.ai/gebo-ai-rest-api";
import { catchError, forkJoin, map, Observable, of, shareReplay, tap } from "rxjs";

/** A model type as far as its provider goes. */
type ProviderNamedType = { providerId?: string; providerName?: string };

/**
 * The readable names of the LLM providers, by providerId ("regolo.ai" -> "Regolo.ai"),
 * read from the model types of every kind the installation offers. Usage records, deals,
 * prices and currencies name a provider only by its id: the screens showing them look the
 * name up here. The model types are served to administrators only, so this is for the
 * administration screens; anywhere else, and for a provider no type names, the id stays.
 */
@Injectable({ providedIn: "root" })
export class GeboAIProviderNamesService {
    private names$?: Observable<Map<string, string>>;

    constructor(
        private chatModelsService: ChatModelsControllerService,
        private embeddingModelsService: EmbeddingModelsControllersService,
        private rankerModelsService: RankerModelsControllerService,
        private textToSpeechModelsService: TextToSpeechModelsControllerService,
        private transcriptModelsService: TranscriptModelsControllerService,
        private imageModelsService: ImageModelsControllerService,
        private decisionModelsService: DecisionModelsControllerService) {
    }

    /**
     * The names by providerId. Loaded once: the model types are declared by the
     * installation and do not change while it runs. A kind whose types cannot be read
     * adds no names; when none can be read, the next call tries again.
     */
    public providerNames(): Observable<Map<string, string>> {
        if (!this.names$) {
            let failures = 0;
            const read = (types: Observable<ProviderNamedType[]>, kind: string) => types.pipe(
                catchError(error => {
                    failures++;
                    console.debug("[provider-names] cannot read the " + kind + " model types", error);
                    return of([] as ProviderNamedType[]);
                }));
            this.names$ = forkJoin([
                read(this.chatModelsService.getChatModelTypes(), "chat"),
                read(this.embeddingModelsService.getEmbeddingModelTypes(), "embedding"),
                read(this.rankerModelsService.getRankerModelTypes(), "ranker"),
                read(this.textToSpeechModelsService.getTextToSpeechModelTypes(), "text to speech"),
                read(this.transcriptModelsService.getTranscriptModelTypes(), "transcript"),
                read(this.imageModelsService.getImageModelTypes(), "image"),
                read(this.decisionModelsService.getDecisionModelTypes(), "decision")
            ]).pipe(
                map(kinds => {
                    const names = new Map<string, string>();
                    kinds.forEach(types => (types ?? []).forEach(type => {
                        if (type.providerId && type.providerName && !names.has(type.providerId)) {
                            names.set(type.providerId, type.providerName);
                        }
                    }));
                    return names;
                }),
                tap(names => {
                    console.debug("[provider-names] " + names.size + " provider names read, " + failures + " kinds unreadable");
                    if (failures === 7) {
                        this.names$ = undefined;
                    }
                }),
                shareReplay(1));
        }
        return this.names$;
    }

    /** The name of a provider in the names given, else its id. */
    public static nameOf(names: Map<string, string> | undefined, providerId: string | undefined | null): string {
        return (providerId && names?.get(providerId)) || providerId || "";
    }
}
