/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { NotificationPreferenceChoice, NotificationPreferenceView, NotificationsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { of } from "rxjs";
import { GeboAINotificationPreferenceComponent } from "./notification-preference.component";
import { GeboAINotificationsModule } from "./notifications.module";
import { GeboAITranslationService } from "../controls/field-translation-container/gebo-translation.service";
import { untranslated } from "../controls/human-in-the-loop/human-in-the-loop-testing";

describe("how a person chooses to be notified", () => {
    let fixture: ComponentFixture<GeboAINotificationPreferenceComponent>;
    let view: NotificationPreferenceView;
    let sent: NotificationPreferenceChoice[];

    beforeEach(() => {
        view = { chosen: undefined, platformDefault: "USER_EMAIL", effective: "USER_EMAIL", canEmail: true, hasEmail: false };
        sent = [];
        TestBed.configureTestingModule({
            imports: [GeboAINotificationsModule],
            providers: [{ provide: GeboAITranslationService, useValue: untranslated() }, {
                provide: NotificationsControllerService, useValue: {
                    getMyNotificationPreference: () => of(view),
                    setMyNotificationPreference: (choice: NotificationPreferenceChoice) => {
                        sent.push(choice);
                        return of({ ...view, chosen: choice.channel, effective: choice.channel ?? view.platformDefault });
                    }
                }
            }]
        });
        fixture = TestBed.createComponent(GeboAINotificationPreferenceComponent);
        fixture.detectChanges();
    });

    it("shows the platform's default until the person chooses, and says why they are not e-mailed", () => {
        const preference = fixture.componentInstance;
        expect(preference.choice).toBe("DEFAULT");
        expect(preference.platformDefaultText).toBe("by e-mail too");
        expect(preference.notEmailedWhy).toBe("noAddress");
        view.hasEmail = true;
        view.canEmail = false;
        preference.ngOnInit();
        expect(preference.notEmailedWhy).toBe("noMail");
    });

    it("keeps the choice, and the default again sends no channel", () => {
        const preference = fixture.componentInstance;
        preference.choose("PLATFORM");
        expect(sent).toEqual([{ channel: "PLATFORM" }]);
        expect(preference.choice).toBe("PLATFORM");
        expect(preference.notEmailedWhy).toBeUndefined();
        preference.choose("DEFAULT");
        expect(sent[1]).toEqual({ channel: undefined });
        expect(preference.choice).toBe("DEFAULT");
    });
});
