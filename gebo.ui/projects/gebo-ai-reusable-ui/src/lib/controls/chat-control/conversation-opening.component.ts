/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, EventEmitter, Input, OnChanges, OnDestroy, Output } from "@angular/core";
import { ConversationOpening, ConversationOpeningSuggestion, GeboChatPipelinesControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { Subscription } from "rxjs";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { findMatchingTranlations, UIExistingText } from "../field-translation-container/text-language-resources";

/** The module and the entity the texts of a fixed opening are translated by. */
export const CONVERSATION_OPENING_TEXTS_MODULE = "GeboAIChatControlModule";
export const CONVERSATION_OPENING_TEXTS_ENTITY = "ConversationOpening";

/** A suggested first question the person chose: sent as their first message. */
export interface ConversationOpeningChoice {
    question: string;
    /** The language of the interface, the one the first message is taken to be written in. */
    languageCode: string;
}

/**
 * The English name of a language code ("it" gives "Italian"), as the backend names the
 * language of a request; undefined when the browser cannot tell.
 */
export function englishLanguageName(languageCode: string | undefined | null): string | undefined {
    if (!languageCode) {
        return undefined;
    }
    try {
        const names = new (Intl as any).DisplayNames(["en"], { type: "language" });
        const name: string | undefined = names.of(languageCode);
        return name && name !== languageCode ? name : undefined;
    } catch (e) {
        return undefined;
    }
}

/**
 * What a conversation nobody wrote in yet opens with: the introduction and the first
 * questions its pipeline suggests, in the language of the interface. A pipeline
 * configured with a fixed opening gives texts translated here by their ids; one
 * configured with a generated opening shows its introduction while a model writes the
 * suggestions, in the language of the interface, and its fixed ones when the model
 * gives none. Choosing a suggestion sends it as the first message.
 *
 * A pipeline that opens with nothing leaves the place to the projected content.
 */
@Component({
    selector: "gebo-ai-conversation-opening",
    templateUrl: "conversation-opening.component.html",
    styleUrls: ["conversation-opening.component.scss"],
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    // of its own view only: the projected content keeps the texts of who projects it
    viewProviders: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIChatControlModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIConversationOpeningComponent"), multi: false }]
})
export class GeboAIConversationOpeningComponent implements OnChanges, OnDestroy {
    /** The pipeline of the conversation; the default one when undefined. */
    @Input() pipelineId?: string;
    @Input() chatProfileCode?: string;
    /** Nothing is asked to the backend, and the projected content is shown, until it is true. */
    @Input() enabled: boolean = true;
    /** The suggestions cannot be chosen while it is true. */
    @Input() disabled: boolean = false;
    @Output() choose: EventEmitter<ConversationOpeningChoice> = new EventEmitter<ConversationOpeningChoice>();
    /** The opening as it is shown: translated, or as the model wrote it. */
    protected shown?: ConversationOpening;
    /** Whether a model is writing the suggestions. */
    protected writing: boolean = false;
    private loadedFor?: string;
    private loadSubscription?: Subscription;
    private translationSubscription?: Subscription;

    constructor(private pipelinesService: GeboChatPipelinesControllerService,
        private translationService: GeboAITranslationService) {
    }

    ngOnChanges(): void {
        if (!this.enabled) {
            return;
        }
        const asked = `${this.pipelineId ?? ""}|${this.chatProfileCode ?? ""}`;
        if (asked !== this.loadedFor) {
            this.loadedFor = asked;
            this.load();
        }
    }

    ngOnDestroy(): void {
        this.loadSubscription?.unsubscribe();
        this.translationSubscription?.unsubscribe();
    }

    private load(): void {
        this.loadSubscription?.unsubscribe();
        this.shown = undefined;
        this.writing = false;
        this.loadSubscription = this.pipelinesService.getConversationOpening(this.chatProfileCode, this.pipelineId).subscribe({
            next: (opening) => {
                if (!this.hasSomethingToShow(opening)) {
                    return;
                }
                this.show(opening);
                if (opening.mode === "GENERATED") {
                    this.generate(opening);
                }
            },
            // an opening is an help to start: without it the conversation opens as it always did
            error: () => { this.shown = undefined; }
        });
    }

    /** The suggestions a model writes take the place of the fixed ones, which stay when it gives none. */
    private generate(fixed: ConversationOpening): void {
        this.writing = true;
        this.loadSubscription = this.pipelinesService.generateConversationOpening(this.chatProfileCode, this.pipelineId,
            this.translationService.actualLanguageCode).subscribe({
                next: (generated) => {
                    this.writing = false;
                    if (generated?.generated === true && this.hasSomethingToShow(generated)) {
                        this.show(generated);
                    }
                },
                error: () => { this.writing = false; }
            });
    }

    private hasSomethingToShow(opening: ConversationOpening | undefined | null): opening is ConversationOpening {
        return !!opening && opening.mode !== "NONE" && (!!opening.introduction || !!opening.suggestions?.length);
    }

    /** What a model wrote is shown as it is; the fixed texts in the language of the interface. */
    private show(opening: ConversationOpening): void {
        this.translationSubscription?.unsubscribe();
        this.shown = opening;
        if (opening.generated === true || !opening.openingId) {
            return;
        }
        const base = `${opening.pipelineId ?? ""}.${opening.openingId}`;
        const texts: UIExistingText[] = [];
        if (opening.introduction) {
            texts.push(this.text(base, "introduction", opening.introduction));
        }
        (opening.suggestions ?? []).filter(x => !!x.id).forEach(x => {
            if (x.label) {
                texts.push(this.text(`${base}.${x.id}`, "label", x.label));
            }
            texts.push(this.text(`${base}.${x.id}`, "question", x.question));
        });
        // again at each change of language, from the texts as the backend wrote them
        this.translationSubscription = this.translationService.translateOnActualLanguage(texts).subscribe(resources => {
            const found = resources ? (findMatchingTranlations(texts, resources) ?? []) : [];
            const translated = (componentId: string, fieldId: string, text: string | undefined): string | undefined =>
                found.find(x => x.componentId === componentId && x.fieldId === fieldId)?.translation || text;
            this.shown = {
                ...opening,
                introduction: translated(base, "introduction", opening.introduction),
                suggestions: (opening.suggestions ?? []).map(x => x.id ? {
                    ...x,
                    label: translated(`${base}.${x.id}`, "label", x.label),
                    question: translated(`${base}.${x.id}`, "question", x.question) ?? x.question
                } : x)
            };
        });
    }

    private text(componentId: string, fieldId: string, text: string): UIExistingText {
        return { moduleId: CONVERSATION_OPENING_TEXTS_MODULE, entityId: CONVERSATION_OPENING_TEXTS_ENTITY, componentId, fieldId, key: fieldId, text };
    }

    protected onChoose(suggestion: ConversationOpeningSuggestion): void {
        if (this.disabled || !suggestion.question) {
            return;
        }
        this.choose.emit({ question: suggestion.question, languageCode: this.translationService.actualLanguageCode });
    }
}
