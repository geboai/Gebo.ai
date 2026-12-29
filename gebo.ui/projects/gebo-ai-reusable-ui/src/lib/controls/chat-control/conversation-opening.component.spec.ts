/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { CommonModule } from "@angular/common";
import { ChangeDetectionStrategy, Component } from "@angular/core";
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { ConversationOpening, GeboChatPipelinesControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { ProgressSpinnerModule } from "@openng/optimus-ui/progressspinner";
import { of, Subject, throwError } from "rxjs";
import { GeboAIFieldTranslationContainerModule } from "../field-translation-container/field-container.module";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { textOf, untranslated } from "../human-in-the-loop/human-in-the-loop-testing";
import { ConversationOpeningChoice, englishLanguageName, GeboAIConversationOpeningComponent } from "./conversation-opening.component";

@Component({
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    template: `<gebo-ai-conversation-opening [pipelineId]="pipelineId" [enabled]="enabled" [disabled]="disabled"
        (choose)="chosen = $event"><div id="Nothing">Nothing yet</div></gebo-ai-conversation-opening>`
})
class HostComponent {
    pipelineId: string | undefined = "architect";
    enabled = true;
    disabled = false;
    chosen?: ConversationOpeningChoice;
}

describe("the opening of a conversation nobody wrote in yet", () => {
    const fixed = (mode: ConversationOpening.ModeEnum = "FIXED"): ConversationOpening => ({
        pipelineId: "architect", mode, openingId: "empty", generated: false, introduction: "What it is for.",
        suggestions: [{ id: "company", label: "Start from my company", question: "Ask me about my company." },
            { id: "state", label: "What is configured", question: "Tell me what is configured." }]
    });
    let pipelines: jasmine.SpyObj<GeboChatPipelinesControllerService>;
    let translation: ReturnType<typeof untranslated> & { actualLanguageCode: string };
    let fixture: ComponentFixture<HostComponent>;

    beforeEach(() => {
        pipelines = jasmine.createSpyObj("GeboChatPipelinesControllerService", ["getConversationOpening", "generateConversationOpening"]);
        translation = { ...untranslated(), actualLanguageCode: "it" };
        TestBed.configureTestingModule({
            imports: [CommonModule, ProgressSpinnerModule, GeboAIFieldTranslationContainerModule],
            declarations: [GeboAIConversationOpeningComponent, HostComponent],
            providers: [{ provide: GeboAITranslationService, useValue: translation },
                { provide: GeboChatPipelinesControllerService, useValue: pipelines }]
        });
        fixture = TestBed.createComponent(HostComponent);
    });

    const shown = (): HTMLElement => {
        fixture.detectChanges();
        return fixture.nativeElement;
    };
    const suggestions = (page: HTMLElement): string[] =>
        Array.from(page.querySelectorAll(".gebo-ai-conversation-opening__suggestion-label")).map(textOf);

    it("shows the introduction and the suggestions of a pipeline with a fixed opening, without a model", () => {
        pipelines.getConversationOpening.and.returnValue(of(fixed()) as any);
        const page = shown();
        expect(pipelines.getConversationOpening).toHaveBeenCalledOnceWith(undefined, "architect");
        expect(textOf(page.querySelector(".gebo-ai-conversation-opening__introduction"))).toBe("What it is for.");
        expect(suggestions(page)).toEqual(["Start from my company", "What is configured"]);
        expect(textOf(page)).not.toContain("Nothing yet");
        expect(pipelines.generateConversationOpening).not.toHaveBeenCalled();
    });

    it("leaves the place to what the chat always showed when the pipeline opens with nothing", () => {
        pipelines.getConversationOpening.and.returnValue(of({ pipelineId: "architect", mode: "NONE", suggestions: [] }) as any);
        expect(textOf(shown())).toBe("Nothing yet");
        expect(fixture.nativeElement.querySelector(".gebo-ai-conversation-opening")).toBeNull();
    });

    it("leaves the place to what the chat always showed when the opening cannot be read", () => {
        pipelines.getConversationOpening.and.returnValue(throwError(() => new Error("down")) as any);
        expect(textOf(shown())).toBe("Nothing yet");
    });

    it("asks nothing until it is enabled, and once for a pipeline", () => {
        pipelines.getConversationOpening.and.returnValue(of(fixed()) as any);
        fixture.componentInstance.enabled = false;
        expect(textOf(shown())).toBe("Nothing yet");
        expect(pipelines.getConversationOpening).not.toHaveBeenCalled();
        fixture.componentInstance.enabled = true;
        shown();
        fixture.componentInstance.disabled = true;
        shown();
        fixture.componentInstance.disabled = false;
        shown();
        expect(pipelines.getConversationOpening).toHaveBeenCalledTimes(1);
    });

    it("sends the chosen suggestion as the first message, in the language of the interface", () => {
        pipelines.getConversationOpening.and.returnValue(of(fixed()) as any);
        const page = shown();
        (page.querySelectorAll(".gebo-ai-conversation-opening__suggestion")[0] as HTMLButtonElement).click();
        expect(fixture.componentInstance.chosen).toEqual({ question: "Ask me about my company.", languageCode: "it" });
        expect(englishLanguageName("it")).toBe("Italian");
        expect(englishLanguageName(undefined)).toBeUndefined();
    });

    it("lets nothing be chosen while the chat is busy", () => {
        pipelines.getConversationOpening.and.returnValue(of(fixed()) as any);
        fixture.componentInstance.disabled = true;
        const button = shown().querySelector(".gebo-ai-conversation-opening__suggestion") as HTMLButtonElement;
        expect(button.disabled).toBeTrue();
        button.click();
        expect(fixture.componentInstance.chosen).toBeUndefined();
    });

    it("shows the fixed texts in the language of the interface, found by the ids of the opening", () => {
        pipelines.getConversationOpening.and.returnValue(of(fixed()) as any);
        translation.translateOnActualLanguage = () => of({
            GeboAIChatControlModule: {
                ConversationOpening: {
                    "architect.empty": { introduction: "A che cosa serve." },
                    "architect.empty.company": { label: "Parti dalla mia azienda", question: "Chiedimi della mia azienda." }
                }
            }
        }) as any;
        const page = shown();
        expect(textOf(page.querySelector(".gebo-ai-conversation-opening__introduction"))).toBe("A che cosa serve.");
        // a text with no translation stays as the backend wrote it
        expect(suggestions(page)).toEqual(["Parti dalla mia azienda", "What is configured"]);
        (page.querySelectorAll(".gebo-ai-conversation-opening__suggestion")[0] as HTMLButtonElement).click();
        expect(fixture.componentInstance.chosen?.question).toBe("Chiedimi della mia azienda.");
    });

    it("shows the introduction while a model writes the suggestions, then what it wrote as it is", () => {
        const writing = new Subject<ConversationOpening>();
        pipelines.getConversationOpening.and.returnValue(of(fixed("GENERATED")) as any);
        pipelines.generateConversationOpening.and.returnValue(writing as any);
        let page = shown();
        expect(pipelines.generateConversationOpening).toHaveBeenCalledOnceWith(undefined, "architect", "it");
        expect(textOf(page.querySelector(".gebo-ai-conversation-opening__introduction"))).toBe("What it is for.");
        expect(textOf(page.querySelector(".gebo-ai-conversation-opening__writing"))).toBe("Preparing some first questions for you...");
        expect(suggestions(page)).toEqual([]);

        writing.next({
            pipelineId: "architect", mode: "GENERATED", openingId: "empty", generated: true, introduction: "Scritta dal modello.",
            suggestions: [{ label: "Dal modello", question: "Una domanda scritta dal modello?" }]
        });
        page = shown();
        expect(page.querySelector(".gebo-ai-conversation-opening__writing")).toBeNull();
        expect(textOf(page.querySelector(".gebo-ai-conversation-opening__introduction"))).toBe("Scritta dal modello.");
        expect(suggestions(page)).toEqual(["Dal modello"]);
    });

    it("keeps the fixed suggestions when the model gives none", () => {
        pipelines.getConversationOpening.and.returnValue(of(fixed("GENERATED")) as any);
        pipelines.generateConversationOpening.and.returnValue(of(fixed("GENERATED")) as any);
        expect(suggestions(shown())).toEqual(["Start from my company", "What is configured"]);

        pipelines.generateConversationOpening.and.returnValue(throwError(() => new Error("down")) as any);
        fixture.componentInstance.pipelineId = "another";
        const page = shown();
        expect(page.querySelector(".gebo-ai-conversation-opening__writing")).toBeNull();
        expect(suggestions(page)).toEqual(["Start from my company", "What is configured"]);
    });
});
