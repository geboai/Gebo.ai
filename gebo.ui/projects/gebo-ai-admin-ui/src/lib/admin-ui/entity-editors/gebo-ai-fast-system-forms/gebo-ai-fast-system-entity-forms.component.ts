/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { AfterViewInit, ChangeDetectionStrategy, Component, Injector, ViewChild } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { BaseEntityEditingComponent, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIEntityFormConfig, GeboUIOutputForwardingService } from "@gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { Observable, of, throwError } from "rxjs";

/** A content system as the entity forms name an entity, with the address a draft of it may carry. */
export type FastSystemEntity = { code?: string, description?: string, baseUri?: string };

/**
 * The fast setup form of a type of content system as an entity form: what opens the
 * entity forms by their name (an agent asking the administrator to connect a system)
 * opens the fast setup form through it, in its dialog.
 *
 * It hosts the fast setup form, which keeps inserting the system by itself with the
 * credentials the administrator writes in it, and tells what was done as an entity form
 * does: the system inserted, named by its code. A new system opens with the name and
 * the address of the entity given, its draft; every other field is the administrator's.
 *
 * Each type registers its own by the name of the class of its systems after "Fast", as
 * FastGGlpiSystem (see GEBO_AI_FAST_SYSTEM_ENTITY_FORMS).
 */
@Component({
    selector: "gebo-ai-fast-system-entity-form-component",
    template: "",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export abstract class GeboAIFastSystemEntityFormComponent extends BaseEntityEditingComponent<FastSystemEntity> implements AfterViewInit {
    /** The hosted fast setup form: its form group is the one the administrator fills. */
    @ViewChild("fastForm") protected fastForm?: { formGroup: FormGroup };
    /** The control of the hosted form holding the address of the system; undefined when it asks for none. */
    protected addressControl?: string = "baseUri";

    /** The form is the hosted one: this group only holds what names the entity. */
    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl()
    });

    constructor(injector: Injector, geboFormGroupsService: GeboFormGroupsService, confirmService: ConfirmationService, geboUIActionRoutingService: GeboUIActionRoutingService, outputForwardingService?: GeboUIOutputForwardingService) {
        super(injector, geboFormGroupsService, confirmService, geboUIActionRoutingService, outputForwardingService);
    }

    ngAfterViewInit(): void {
        // after the hosted form wrote its own starting values, and out of this check of the view
        Promise.resolve().then(() => this.fillWithTheDraft());
    }

    /** Writes the name and the address of the draft in the hosted form, where it has their controls. */
    private fillWithTheDraft(): void {
        const controls = this.fastForm?.formGroup?.controls;
        if (this.mode !== "NEW" || !this.entity || !controls) {
            return;
        }
        if (this.entity.description && controls["description"]) {
            controls["description"].setValue(this.entity.description);
        }
        if (this.entity.baseUri && this.addressControl && controls[this.addressControl]) {
            controls[this.addressControl].setValue(this.entity.baseUri);
        }
    }

    /** The hosted form inserted the system: told as an entity form tells it, then the form closes. */
    protected systemInserted(system: FastSystemEntity | undefined): void {
        if (system) {
            this.createdNew.emit(system);
        }
        this.cancelAction.emit(true);
    }

    /** The hosted form was closed with nothing inserted. */
    protected closed(): void {
        this.cancelAction.emit(true);
    }

    override findByCode(code: string): Observable<FastSystemEntity | null> {
        return of(null);
    }

    override save(value: FastSystemEntity): Observable<FastSystemEntity> {
        return throwError(() => new Error("A fast setup form only inserts a system"));
    }

    override insert(value: FastSystemEntity): Observable<FastSystemEntity> {
        return throwError(() => new Error("A system is inserted by its fast setup form, with its credentials"));
    }

    override delete(value: FastSystemEntity): Observable<boolean> {
        return throwError(() => new Error("A fast setup form only inserts a system"));
    }

    override canBeDeleted(value: FastSystemEntity): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: false, message: "" });
    }
}

@Component({
    selector: "gebo-ai-aws-s3-system-fast-entity-form-component",
    template: `<gebo-ai-aws-s3-system-fast-component #fastForm (cancelAction)="closed()" (newAwsS3SystemEvent)="systemInserted($event)"></gebo-ai-aws-s3-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIAwsS3SystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGAwsS3System";
    protected override addressControl?: string = "awsEndpoint";
}

@Component({
    selector: "gebo-ai-confluence-system-fast-entity-form-component",
    template: `<gebo-ai-confluence-system-fast-component #fastForm (cancelAction)="closed()" (newConfluenceSystemEvent)="systemInserted($event)"></gebo-ai-confluence-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIConfluenceSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGConfluenceSystem";
}

@Component({
    selector: "gebo-ai-github-system-fast-entity-form-component",
    template: `<gebo-ai-github-system-fast-component #fastForm (cancelAction)="closed()" (newGitHubSystemEvent)="systemInserted($event)"></gebo-ai-github-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIGitHubSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGGitHubSystem";
    protected override addressControl?: string = "address";
}

@Component({
    selector: "gebo-ai-glpi-system-fast-entity-form-component",
    template: `<gebo-ai-glpi-system-fast-component #fastForm (cancelAction)="closed()" (newGlpiSystemEvent)="systemInserted($event)"></gebo-ai-glpi-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIGlpiSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGGlpiSystem";
}

@Component({
    selector: "gebo-ai-google-drive-system-fast-entity-form-component",
    template: `<gebo-ai-google-drive-fast-component #fastForm (cancelAction)="closed()" (insertedGoogleDriveSystemEvent)="systemInserted($event)"></gebo-ai-google-drive-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIGoogleDriveSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGGoogleDriveSystem";
    /** This form asks for no address. */
    protected override addressControl?: string = undefined;
}

@Component({
    selector: "gebo-ai-jira-system-fast-entity-form-component",
    template: `<gebo-ai-jira-system-fast-component #fastForm (cancelAction)="closed()" (newJiraSystemEvent)="systemInserted($event)"></gebo-ai-jira-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIJiraSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGJiraSystem";
}

@Component({
    selector: "gebo-ai-openproject-system-fast-entity-form-component",
    template: `<gebo-ai-openproject-system-fast-component #fastForm (cancelAction)="closed()" (newOpenProjectSystemEvent)="systemInserted($event)"></gebo-ai-openproject-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIOpenProjectSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGOpenProjectSystem";
}

@Component({
    selector: "gebo-ai-redmine-system-fast-entity-form-component",
    template: `<gebo-ai-redmine-system-fast-component #fastForm (cancelAction)="closed()" (newRedmineSystemEvent)="systemInserted($event)"></gebo-ai-redmine-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIRedmineSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGRedmineSystem";
}

@Component({
    selector: "gebo-ai-sharepoint-system-fast-entity-form-component",
    template: `<gebo-ai-sharepoint-system-fast-component #fastForm (cancelAction)="closed()" (newSharepointSystemEvent)="systemInserted($event)"></gebo-ai-sharepoint-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAISharepointSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGSharepointContentManagementSystem";
}

@Component({
    selector: "gebo-ai-webdav-system-fast-entity-form-component",
    template: `<gebo-ai-webdav-system-fast-component #fastForm (cancelAction)="closed()" (newWebdavSystemEvent)="systemInserted($event)"></gebo-ai-webdav-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIWebdavSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGWebdavContentManagementSystem";
}

@Component({
    selector: "gebo-ai-zammad-system-fast-entity-form-component",
    template: `<gebo-ai-zammad-system-fast-component #fastForm (cancelAction)="closed()" (newZammadSystemEvent)="systemInserted($event)"></gebo-ai-zammad-system-fast-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIZammadSystemFastEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = "FastGZammadSystem";
}

/** The names the fast setup forms are opened by: "Fast" and the name of the class of the systems of the type. */
export const GEBO_AI_FAST_SYSTEM_ENTITY_FORMS: GeboUIEntityFormConfig[] = [
    { entityName: "FastGAwsS3System", entityUI: GeboAIAwsS3SystemFastEntityFormComponent },
    { entityName: "FastGConfluenceSystem", entityUI: GeboAIConfluenceSystemFastEntityFormComponent },
    { entityName: "FastGGitHubSystem", entityUI: GeboAIGitHubSystemFastEntityFormComponent },
    { entityName: "FastGGlpiSystem", entityUI: GeboAIGlpiSystemFastEntityFormComponent },
    { entityName: "FastGGoogleDriveSystem", entityUI: GeboAIGoogleDriveSystemFastEntityFormComponent },
    { entityName: "FastGJiraSystem", entityUI: GeboAIJiraSystemFastEntityFormComponent },
    { entityName: "FastGOpenProjectSystem", entityUI: GeboAIOpenProjectSystemFastEntityFormComponent },
    { entityName: "FastGRedmineSystem", entityUI: GeboAIRedmineSystemFastEntityFormComponent },
    { entityName: "FastGSharepointContentManagementSystem", entityUI: GeboAISharepointSystemFastEntityFormComponent },
    { entityName: "FastGWebdavContentManagementSystem", entityUI: GeboAIWebdavSystemFastEntityFormComponent },
    { entityName: "FastGZammadSystem", entityUI: GeboAIZammadSystemFastEntityFormComponent }
];
