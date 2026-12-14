/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { ChangeDetectionStrategy, Component, OnDestroy, OnInit, Type } from "@angular/core";
import { Router } from "@angular/router";
import { GNotification, NotificationsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { catchError, of, Subscription, switchMap, timer } from "rxjs";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../controls/field-host-component-iface/field-host-component-iface";
import { GeboAINotificationTypesService, GeboAINotificationView } from "./notification-types";

/**
 * The notifications of the signed-in user: first what processes ask of them, answered
 * here as in the "Human in the loop" panel, then what they were told, newest first. A
 * click on one marks it read and opens what its type says.
 */
@Component({
    selector: "gebo-ai-notifications-page",
    templateUrl: "notifications-page.component.html",
    styleUrls: ["notifications-page.component.scss"],
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAINotificationsPageModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAINotificationsPageComponent"), multi: false }]
})
export class GeboAINotificationsPageComponent implements OnInit, OnDestroy {
    notifications: GNotification[] = [];
    loaded: boolean = false;
    private subscription?: Subscription;

    constructor(private service: NotificationsControllerService, private types: GeboAINotificationTypesService,
        private router: Router) {
    }

    ngOnInit(): void {
        this.subscription = timer(0, 60000).pipe(
            switchMap(() => this.service.getMyNotifications().pipe(catchError(() => of(null))))
        ).subscribe(notifications => {
            if (notifications) {
                this.notifications = notifications;
            }
            this.loaded = true;
        });
    }

    ngOnDestroy(): void {
        this.subscription?.unsubscribe();
    }

    get unread(): number {
        return this.notifications.filter(n => !n.readAt).length;
    }

    /** The component its type shows it with, if its type has one. */
    componentOf(notification: GNotification): Type<GeboAINotificationView> | undefined {
        return this.types.typeOf(notification.notificationTypeId)?.component;
    }

    /** Whether a click on it goes somewhere. */
    opens(notification: GNotification): boolean {
        return !!this.types.routeOf(notification);
    }

    tagOf(notification: GNotification): "info" | "warn" | "danger" | "success" {
        return notification.severity === "error" ? "danger" : notification.severity === "warn" ? "warn"
            : notification.severity === "success" ? "success" : "info";
    }

    /** Marks it read, then goes where its type says. */
    open(notification: GNotification): void {
        if (!notification.readAt && notification.id) {
            notification.readAt = new Date();
            this.service.markMyNotificationsRead({ ids: [notification.id] }).subscribe({ error: () => notification.readAt = undefined });
        }
        const route = this.types.routeOf(notification);
        if (route) {
            this.router.navigateByUrl(route);
        }
    }

    markAllRead(): void {
        this.service.markAllMyNotificationsRead().subscribe(() => {
            const now = new Date();
            this.notifications.forEach(n => n.readAt = n.readAt || now);
        });
    }

    trackById(index: number, notification: GNotification): string | undefined {
        return notification.id;
    }
}
