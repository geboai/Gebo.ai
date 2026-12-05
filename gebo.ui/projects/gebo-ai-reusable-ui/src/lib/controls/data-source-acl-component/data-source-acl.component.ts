/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, Input, OnChanges, OnDestroy, SimpleChanges } from "@angular/core";
import { FormGroup } from "@angular/forms";
import { ProjectsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { Subscription } from "rxjs";

/**
 * Who can read the contents of a data source: the access list of the data
 * source, proposed as the one of the project it is put in (the form control
 * `parentProjectCode`) and following it until it is changed here. The folders
 * and the documents it publishes take this list.
 */
@Component({
    selector: "gebo-ai-data-source-acl-component",
    templateUrl: "data-source-acl.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIDataSourceAclModule", multi: false },
    { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAIDataSourceAclComponent") }]
})
export class GeboAIDataSourceAclComponent implements OnChanges, OnDestroy {
    /** The form group of the data source being edited. */
    @Input() formGroup?: FormGroup;
    /** Whether the data source is being created. */
    @Input() isNew: boolean = false;
    /** The access list of the project; undefined until a project is chosen and read. */
    public projectAclAliases?: number[];
    public projectDescription?: string;
    private subscription?: Subscription;
    private loadedProjectCode?: string;

    constructor(private projectsControllerService: ProjectsControllerService) {
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (this.formGroup && changes["formGroup"]) {
            this.subscription?.unsubscribe();
            const project = this.formGroup.controls["parentProjectCode"];
            if (project) {
                this.subscription = project.valueChanges.subscribe(code => this.loadProject(code));
                this.loadProject(project.value);
            }
        }
    }

    ngOnDestroy(): void {
        this.subscription?.unsubscribe();
    }

    private loadProject(code?: string): void {
        if (!code || code === this.loadedProjectCode) {
            return;
        }
        this.loadedProjectCode = code;
        this.projectsControllerService.findProjectByCode(code).subscribe(project => {
            if (this.loadedProjectCode === code) {
                this.projectAclAliases = project?.aclAliases ?? [];
                this.projectDescription = project?.description;
            }
        });
    }
}
