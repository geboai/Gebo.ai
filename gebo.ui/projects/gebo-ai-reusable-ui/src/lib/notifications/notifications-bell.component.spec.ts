/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { ComponentFixture, fakeAsync, TestBed, tick, discardPeriodicTasks } from "@angular/core/testing";
import { provideRouter, Router } from "@angular/router";
import { NotificationsControllerService, WaitingConditionsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { of } from "rxjs";
import { GeboAINotificationsBellComponent } from "./notifications-bell.component";
import { GeboAINotificationsModule } from "./notifications.module";

describe("the bell of the notifications", () => {
    let fixture: ComponentFixture<GeboAINotificationsBellComponent>;
    let asked: (boolean | undefined)[];

    beforeEach(() => {
        asked = [];
        TestBed.configureTestingModule({
            imports: [GeboAINotificationsModule],
            providers: [provideRouter([]),
            { provide: NotificationsControllerService, useValue: { getMyUnreadNotificationsCount: () => of(3) } },
            { provide: WaitingConditionsControllerService, useValue: { waitingConditions: (processRequests?: boolean) => { asked.push(processRequests); return of([{}, {}]); } } }]
        });
        fixture = TestBed.createComponent(GeboAINotificationsBellComponent);
    });

    it("counts the unread notifications and the requests of the processes, and opens the notifications", fakeAsync(() => {
        fixture.detectChanges();
        tick();
        expect(asked).toEqual([true]);
        expect(fixture.componentInstance.badge).toBe("5");
        const router = TestBed.inject(Router);
        spyOn(router, "navigateByUrl");
        fixture.componentInstance.open();
        expect(router.navigateByUrl).toHaveBeenCalledWith("/ui/notifications");
        fixture.componentInstance.unread = 0;
        fixture.componentInstance.requests = 0;
        expect(fixture.componentInstance.badge).toBeUndefined();
        fixture.componentInstance.unread = 120;
        expect(fixture.componentInstance.badge).toBe("99+");
        fixture.destroy();
        discardPeriodicTasks();
    }));
});
