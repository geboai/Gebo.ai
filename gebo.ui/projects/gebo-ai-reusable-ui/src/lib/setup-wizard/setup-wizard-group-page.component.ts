/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { ChangeDetectionStrategy, Component, DestroyRef, inject, OnInit } from "@angular/core";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { ActivatedRoute } from "@angular/router";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../controls/field-host-component-iface/field-host-component-iface";

/** The route parameter holding the setup group shown (ui/setup/<groupId>). */
export const GEBO_AI_SETUP_GROUP_PARAM = "groupId";

/**
 * The page of one setup group, routed at ui/setup/<groupId> (GEBO_AI_SETUP_ROUTES): the
 * setup panel showing the sections of the group of the route. Moving to another group of
 * the menu keeps this page and changes the group of its panel.
 */
@Component({
    selector: "gebo-ai-setup-wizard-group-page",
    templateUrl: "setup-wizard-group-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "SetupWizardPanelModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("SetupWizardGroupPageComponent") }
    ]
})
export class SetupWizardGroupPageComponent implements OnInit {
    /** The setup group of the route. */
    public groupId?: string;
    private activatedRoute = inject(ActivatedRoute);
    private destroyRef = inject(DestroyRef);

    ngOnInit(): void {
        this.activatedRoute.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(params => {
            this.groupId = params.get(GEBO_AI_SETUP_GROUP_PARAM) ?? undefined;
            console.debug("[setup] setup page on group " + this.groupId);
        });
    }
}
