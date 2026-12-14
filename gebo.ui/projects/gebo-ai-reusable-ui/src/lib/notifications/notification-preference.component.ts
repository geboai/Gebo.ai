/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { ChangeDetectionStrategy, Component, OnInit } from "@angular/core";
import { NotificationPreferenceView, NotificationsControllerService } from "@Gebo.ai/gebo-ai-rest-api";

/** What the user chooses on their page: how they are notified, besides the notifications panel. */
export type GeboAINotificationChoice = "DEFAULT" | "USER_EMAIL" | "PLATFORM";

/**
 * How the signed-in user wants to be notified: as the platform does for everybody, by
 * e-mail too, or in the platform only. Every notification is in the panel whatever they
 * choose.
 */
@Component({
    selector: "gebo-ai-notification-preference",
    templateUrl: "notification-preference.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAINotificationPreferenceComponent implements OnInit {
    view?: NotificationPreferenceView;
    choice: GeboAINotificationChoice = "DEFAULT";
    saving: boolean = false;
    failed: boolean = false;

    constructor(private service: NotificationsControllerService) {
    }

    ngOnInit(): void {
        this.service.getMyNotificationPreference().subscribe({
            next: view => this.shown(view),
            error: () => this.failed = true
        });
    }

    private shown(view: NotificationPreferenceView): void {
        this.view = view;
        this.choice = (view.chosen as GeboAINotificationChoice) || "DEFAULT";
    }

    /** What the platform does for who did not choose, in words. */
    get platformDefaultText(): string {
        return this.view?.platformDefault === "USER_EMAIL" ? "by e-mail too" : "in the platform only";
    }

    /** Whether the user is to be e-mailed and cannot be. */
    get notEmailedWhy(): "noAddress" | "noMail" | undefined {
        if (this.view?.effective !== "USER_EMAIL") {
            return undefined;
        }
        return !this.view.hasEmail ? "noAddress" : !this.view.canEmail ? "noMail" : undefined;
    }

    choose(choice: GeboAINotificationChoice): void {
        this.choice = choice;
        this.saving = true;
        this.failed = false;
        this.service.setMyNotificationPreference({ channel: choice === "DEFAULT" ? undefined : choice }).subscribe({
            next: view => {
                this.saving = false;
                this.shown(view);
            },
            error: () => {
                this.saving = false;
                this.failed = true;
            }
        });
    }
}
