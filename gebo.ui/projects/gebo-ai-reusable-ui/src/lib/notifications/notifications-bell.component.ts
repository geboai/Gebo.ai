/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { ChangeDetectionStrategy, Component, Input, OnDestroy, OnInit } from "@angular/core";
import { Router } from "@angular/router";
import { NotificationsControllerService, WaitingConditionsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { catchError, forkJoin, map, of, Subscription, switchMap, timer } from "rxjs";

/**
 * The bell of the header: how many notifications of the signed-in user are unread, and
 * how many requests processes make of them wait; a click opens their notifications.
 */
@Component({
    selector: "gebo-ai-notifications-bell",
    templateUrl: "notifications-bell.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAINotificationsBellComponent implements OnInit, OnDestroy {
    /** How often the counts are read again. */
    @Input() refreshSeconds: number = 60;
    /** Where the notifications are. */
    @Input() notificationsRoute: string = "/ui/notifications";
    unread: number = 0;
    requests: number = 0;
    private subscription?: Subscription;

    constructor(private notifications: NotificationsControllerService,
        private waiting: WaitingConditionsControllerService, private router: Router) {
    }

    ngOnInit(): void {
        const periodMs = Math.max(this.refreshSeconds, 15) * 1000;
        this.subscription = timer(0, periodMs).pipe(
            switchMap(() => forkJoin({
                // a count that cannot be read keeps the one shown: the next look tries again
                unread: this.notifications.getMyUnreadNotificationsCount().pipe(catchError(() => of(null))),
                requests: this.waiting.waitingConditions(true).pipe(map(blocks => (blocks || []).length), catchError(() => of(null)))
            }))
        ).subscribe(counts => {
            if (counts.unread !== null) {
                this.unread = counts.unread;
            }
            if (counts.requests !== null) {
                this.requests = counts.requests;
            }
        });
    }

    ngOnDestroy(): void {
        this.subscription?.unsubscribe();
    }

    /** What the bell says: nothing when there is nothing. */
    get badge(): string | undefined {
        const count = this.unread + this.requests;
        return count > 0 ? (count > 99 ? "99+" : String(count)) : undefined;
    }

    open(): void {
        this.router.navigateByUrl(this.notificationsRoute);
    }
}
