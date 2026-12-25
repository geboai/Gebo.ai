/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { Component, Input, OnDestroy, OnInit, ChangeDetectionStrategy } from "@angular/core";
import { GSystemMessage, SystemMessagesControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { catchError, of, Subscription, switchMap, timer } from "rxjs";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../controls/field-host-component-iface/field-host-component-iface";

/**
 * Accordion with the system messages of the logged-in user, as routed by the backend
 * (administrators receive the administrators' and everybody's messages, the other
 * users the users' and everybody's). It loads the messages at start and then every
 * {@link refreshSeconds} seconds, and lets the user hide the dismissible ones.
 * With no message it is hidden; when messages arrive it shows up opened, and the
 * user can close it.
 */
@Component({
    selector: "gebo-ai-system-messages",
    templateUrl: "system-messages.component.html",
    styleUrls: ["system-messages.component.scss"],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAINotificationsModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAISystemMessagesComponent"), multi: false }]
})
export class GeboAISystemMessagesComponent implements OnInit, OnDestroy {
    /** How often the messages are reloaded. */
    @Input() refreshSeconds: number = 300;
    /** The messages currently shown, most severe first. */
    messages: GSystemMessage[] = [];
    /** The opened accordion panel: {@link MESSAGES_PANEL} or none. */
    openedPanel?: string;
    readonly MESSAGES_PANEL = "systemMessages";
    private subscription?: Subscription;

    constructor(private systemMessagesService: SystemMessagesControllerService) {
    }

    ngOnInit(): void {
        const periodMs = Math.max(this.refreshSeconds, 30) * 1000;
        this.subscription = timer(0, periodMs).pipe(
            switchMap(() => this.systemMessagesService.getMySystemMessages().pipe(
                // A failed poll keeps the messages already shown: the next one retries.
                catchError(() => of(null))))
        ).subscribe(messages => {
            if (messages) {
                // Messages appearing where there were none open the accordion; while
                // some are already shown, the user's open or closed choice is kept.
                if (messages.length && !this.messages.length) {
                    this.openedPanel = this.MESSAGES_PANEL;
                }
                console.debug("[system-messages] loaded", messages.length, "messages, opened:", this.openedPanel === this.MESSAGES_PANEL);
                this.messages = messages;
            }
        });
    }

    ngOnDestroy(): void {
        this.subscription?.unsubscribe();
    }

    /**
     * Hides a message for the logged-in user until its content changes.
     *
     * @param message the message to hide
     */
    dismiss(message: GSystemMessage): void {
        if (!message.id || !message.dismissible) {
            return;
        }
        this.systemMessagesService.dismissSystemMessage({ messageId: message.id }).subscribe({
            next: (status) => {
                if (status?.result) {
                    this.messages = this.messages.filter(m => m.id !== message.id);
                }
            }
        });
    }

    trackById(index: number, message: GSystemMessage): string | undefined {
        return message.id;
    }
}
