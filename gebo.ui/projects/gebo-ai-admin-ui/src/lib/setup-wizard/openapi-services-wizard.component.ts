/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { ChangeDetectionStrategy, Component, Injectable } from "@angular/core";
import { OpenApiServiceConfig, OpenApiServiceConfigControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { AbstractStatusService, BaseWizardSectionComponent, fieldHostComponentName, GEBO_AI_FIELD_HOST, GeboActionType, GeboUIActionRoutingService, SetupWizardComunicationService } from "@Gebo.ai/reusable-ui";
import { map, Observable } from "rxjs";

/** Tells whether a web service is registered. */
@Injectable()
export class OpenApiServicesWizardStatusService extends AbstractStatusService {
    constructor(private service: OpenApiServiceConfigControllerService) {
        super();
    }

    public override getBooleanStatus(): Observable<boolean> {
        return this.service.listOpenApiServiceConfig({ page: 0, pageSize: 1 }).pipe(map(r => !!r?.content?.length));
    }
}

/**
 * The page of the setup where the web services with an OpenAPI description are
 * registered: the list of the registered ones, each opened in its editor.
 */
@Component({
    selector: "gebo-openapi-services-wizard-component",
    templateUrl: "openapi-services-wizard.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("OpenApiServicesWizardComponent") }]
})
export class OpenApiServicesWizardComponent extends BaseWizardSectionComponent {
    public services: OpenApiServiceConfig[] = [];

    constructor(
        setupWizardComunicationService: SetupWizardComunicationService,
        private service: OpenApiServiceConfigControllerService,
        private geboUIRoutingService: GeboUIActionRoutingService
    ) {
        super(setupWizardComunicationService);
    }

    public override reloadData(): void {
        this.loading = true;
        this.service.listOpenApiServiceConfig({ page: 0, pageSize: 100 }).subscribe({
            next: (value) => {
                this.services = value.content || [];
                this.isSetupCompleted = this.services.length > 0;
            },
            error: () => { this.loading = false; },
            complete: () => { this.loading = false; }
        });
    }

    /** How many of its operations are tools. */
    protected toolsOf(service: OpenApiServiceConfig): number {
        return (service.operations || []).filter(x => x.exported && !x.removed && !x.notUsableWhy).length;
    }

    protected addService(): void {
        this.open(GeboActionType.NEW, { descriptionSource: "ADDRESS", operations: [] });
    }

    protected editService(service: OpenApiServiceConfig): void {
        this.open(GeboActionType.OPEN, service);
    }

    private open(actionType: GeboActionType, target: OpenApiServiceConfig): void {
        this.geboUIRoutingService.routeEvent({
            actionType: actionType,
            context: {},
            contextType: "OpenApiServicesWizardComponent",
            targetType: "OpenApiServiceConfig",
            target: target,
            onActionPerformed: () => {
                this.reloadData();
            }
        });
    }
}
