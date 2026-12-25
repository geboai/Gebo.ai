/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { ChangeDetectionStrategy, Component } from "@angular/core";
import { NotificationsAdminControllerService, NotificationsDefaultView } from "@gebo.ai/gebo-ai-rest-api";
import { BaseWizardSectionComponent, fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, SetupWizardComunicationService } from "@gebo.ai/reusable-ui";
import { Observable } from "rxjs";

type Channel = NotificationsDefaultView.EffectiveEnum;

/**
 * Setup section choosing how the platform notifies the people who did not choose on
 * their own page: in the platform only, or by e-mail too, through the platform's mail
 * settings. The configuration's default holds until an administrator chooses.
 */
@Component({
    selector: "gebo-ai-notifications-default-wizard-component",
    templateUrl: "notifications-default-wizard.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "NotificationsDefaultWizardModule", multi: false }, {
        provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("NotificationsDefaultWizardComponent")
    }]
})
export class NotificationsDefaultWizardComponent extends BaseWizardSectionComponent {
    protected view?: NotificationsDefaultView;
    protected chosen?: Channel;
    protected failed: boolean = false;

    constructor(setupWizardComunicationService: SetupWizardComunicationService,
        private service: NotificationsAdminControllerService) {
        super(setupWizardComunicationService);
    }

    public override reloadData(): void {
        this.loading = true;
        this.service.getNotificationsDefault().subscribe({
            next: view => this.shown(view),
            error: () => {
                this.loading = false;
                this.failed = true;
            }
        });
    }

    private shown(view: NotificationsDefaultView): void {
        this.view = view;
        this.chosen = view.effective;
        this.loading = false;
        this.failed = false;
    }

    protected save(): void {
        if (!this.chosen) {
            return;
        }
        this.run(this.service.setNotificationsDefault({ channel: this.chosen }));
    }

    /** Goes back to the configuration's default. */
    protected reset(): void {
        this.run(this.service.resetNotificationsDefault());
    }

    private run(operation: Observable<NotificationsDefaultView>): void {
        this.loading = true;
        operation.subscribe({
            next: view => this.shown(view),
            error: () => {
                this.loading = false;
                this.failed = true;
            }
        });
    }
}
