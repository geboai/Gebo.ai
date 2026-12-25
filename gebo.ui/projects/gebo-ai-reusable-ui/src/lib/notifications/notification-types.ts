/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { Inject, Injectable, InjectionToken, Injector, Optional, Type } from "@angular/core";
import { GNotification } from "@gebo.ai/gebo-ai-rest-api";

/**
 * A component that shows a notification of a type in the notifications panel, in place
 * of its summary and detail.
 */
export interface GeboAINotificationView {
    notification?: GNotification;
}

/**
 * What the interface does with the notifications of a type: how it shows them, where a
 * click on one goes. Registered with {@link GEBO_AI_NOTIFICATION_TYPE} by any module (an
 * edition, the customization of a reseller), as the editors of the entities are: looked
 * up by the type or one of its aliases; the last registration for a type or an alias wins,
 * so a module can show or open differently a type another defines.
 */
export interface GeboAINotificationTypeConfig {
    /** The type: what the notifications say in {@code notificationTypeId}. */
    notificationTypeId: string;
    /** Other types this registration handles too. */
    notificationTypeAliases?: string[];
    /** Shows a notification in the panel; with none, its summary and detail are shown. */
    component?: Type<GeboAINotificationView>;
    /**
     * Where a click on a notification goes: a path of the interface, or nothing when the
     * click does not navigate (it may do something else itself). With none, the
     * notification's own link.
     */
    open?: (notification: GNotification, injector: Injector) => string | undefined | null;
}

export const GEBO_AI_NOTIFICATION_TYPE = new InjectionToken<GeboAINotificationTypeConfig[]>("GeboAINotificationTypeConfig");

/** The types of notification of this installation, by their codes and aliases. */
@Injectable({ providedIn: "root" })
export class GeboAINotificationTypesService {
    private readonly registered: GeboAINotificationTypeConfig[];

    constructor(@Optional() @Inject(GEBO_AI_NOTIFICATION_TYPE) registered: GeboAINotificationTypeConfig[] | GeboAINotificationTypeConfig | null,
        private injector: Injector) {
        this.registered = !registered ? [] : Array.isArray(registered) ? registered : [registered];
    }

    /** The registration of a type, or of one of its aliases: the last that names it. */
    public typeOf(notificationTypeId?: string): GeboAINotificationTypeConfig | undefined {
        if (!notificationTypeId) {
            return undefined;
        }
        for (let i = this.registered.length - 1; i >= 0; i--) {
            const one = this.registered[i];
            if (one?.notificationTypeId === notificationTypeId || (one?.notificationTypeAliases || []).includes(notificationTypeId)) {
                return one;
            }
        }
        return undefined;
    }

    /** Where a click on a notification goes: what its type says, else its link, else nowhere. */
    public routeOf(notification?: GNotification): string | undefined {
        if (!notification) {
            return undefined;
        }
        const type = this.typeOf(notification.notificationTypeId);
        if (type?.open) {
            return type.open(notification, this.injector) || undefined;
        }
        return geboAIInternalLink(notification.link);
    }
}

/** A link of a notification the interface follows: a path of the platform, never another site. */
export function geboAIInternalLink(link?: string): string | undefined {
    const path = (link || "").trim();
    return path.startsWith("/") && !path.startsWith("//") ? path : undefined;
}
