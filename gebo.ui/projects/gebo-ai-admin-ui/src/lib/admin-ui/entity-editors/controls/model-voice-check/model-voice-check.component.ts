/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Input } from "@angular/core";
import { ChatModelsControllerService, GModelVoiceCheck, GUserMessage, TextToSpeechModelsControllerService, TranscriptModelsControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@gebo.ai/reusable-ui";

/**
 * What a model did when Gebo.ai tried its voice (a chat or a transcription model hearing
 * a recording, a text to speech model speaking), and the button to try it again.
 */
@Component({
    selector: "gebo-ai-model-voice-check-component",
    templateUrl: "model-voice-check.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIStandardChatModelModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAIModelVoiceCheckComponent") }
    ]
})
export class GeboAIModelVoiceCheckComponent {
    /** What kind of model it is */
    @Input() kind: "chat" | "speech" | "transcript" = "chat";
    /** The code of the saved configuration: nothing to show without one */
    @Input() code?: string | null;
    /** What came out last, from the configuration */
    @Input() voiceCheck?: GModelVoiceCheck;
    protected checking: boolean = false;
    protected failure?: string;

    constructor(private chatModels: ChatModelsControllerService, private speechModels: TextToSpeechModelsControllerService,
        private transcriptModels: TranscriptModelsControllerService, private changeDetector: ChangeDetectorRef) {
    }

    protected get outcome(): GModelVoiceCheck.OutcomeEnum {
        return this.voiceCheck?.outcome ?? "NOT_CHECKED";
    }

    protected get color(): string {
        switch (this.outcome) {
            case "PASSED": return "text-green-600";
            case "FAILED": return "text-orange-600";
            default: return "text-muted-color";
        }
    }

    protected checkAgain(): void {
        const code = this.code;
        if (!code || this.checking) return;
        this.checking = true;
        this.failure = undefined;
        const asked = this.kind === "speech" ? this.speechModels.checkTextToSpeechModelVoice(code)
            : this.kind === "transcript" ? this.transcriptModels.checkTranscriptModelHearing(code)
                : this.chatModels.checkChatModelHearing(code);
        asked.subscribe({
            next: (answer: { result?: GModelVoiceCheck, messages?: GUserMessage[] }) => {
                if (answer?.result) {
                    this.voiceCheck = answer.result;
                } else {
                    this.failure = answer?.messages?.map(m => m.detail ?? m.summary).filter(Boolean).join(" ") || "-";
                }
                this.ended();
            },
            error: (error: { message?: string }) => {
                this.failure = error?.message ?? "-";
                this.ended();
            }
        });
    }

    private ended(): void {
        this.checking = false;
        this.changeDetector.markForCheck();
    }
}
