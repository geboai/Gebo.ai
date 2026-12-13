/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, forwardRef, Injector, Input, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { BrowseParam, GProject, GGitHubProjectEndpoint, GGitHubSystem, JobLauncherControllerService, ProjectsControllerService, GitHubBrowsingControllerService, GitHubSystemsControllerService, VFilesystemReference } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, browsePathObservableCallback, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboActionPerformedEvent, GeboActionType, GeboFormGroupsService, GeboUIActionRequest, GeboUIActionRoutingService, GeboUIOutputForwardingService, loadRootsObservableCallback, reconstructNavigationObservableCallback } from "@Gebo.ai/reusable-ui";
import { ConfirmationService, ToastMessageOptions } from "@openng/optimus-ui/api";
import { map, Observable, of } from "rxjs";
import { doSaveAndPublishCall } from '../utils/save-publish-callback';
import { GITHUB_SYSTEM_TYPE } from "./gebo-ai-github-system-admin.component";

/**
 * Editor of a GitHub data source: the GitHub system and the selected owners,
 * repositories and the parts of each (sources, issues, pull requests,
 * discussions, releases, action logs), down to single items, browsed as a tree.
 */
@Component({
    selector: "gebo-ai-github-endpoint-component",
    templateUrl: "gebo-ai-github-endpoint.component.html",
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIGitHubModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIGitHubEndpointComponent), multi: false }
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false
})
export class GeboAIGitHubEndpointComponent extends BaseEntityEditingComponent<GGitHubProjectEndpoint> {
    protected override entityName: string = "GGitHubProjectEndpoint";

    @Input() cantModifyProject: boolean = true;

    projectsObservable: Observable<GProject[]> = this.projectsController.getProjects();

    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        personalData: new FormControl(),
        parentProjectCode: new FormControl(),
        readonly: new FormControl(),
        published: new FormControl(),
        synchPeriodically: new FormControl(),
        vectorizeOnlyExtensions: new FormControl(),
        buildSystemsRefs: new FormControl(),
        catalogingCriteria: new FormControl(),
        programmedTables: new FormControl(),
        synchroStrategy: new FormControl(),
        openZips: new FormControl(),
        githubSystemCode: new FormControl(),
        paths: new FormControl()
    });

    githubSystemsData: GGitHubSystem[] = [];
    private lastGitHubSystemCode: string = "";

    public loadRootsObservable: loadRootsObservableCallback = () => of({});
    public browsePathObservable: browsePathObservableCallback = (param: BrowseParam) => of({});
    /** Rebuilds the tree of a saved selection, from the owners down to each selected item. */
    public reconstructNavigationObservableCallback: reconstructNavigationObservableCallback = (navigationPoints: VFilesystemReference[]) => {
        return this.githubBrowsing.getGitHubNavigationStatus(navigationPoints, this.lastGitHubSystemCode);
    };

    newGitHubSystemRequest: GeboUIActionRequest = {
        actionType: GeboActionType.NEW,
        context: {},
        contextType: this.entityName,
        targetType: "GGitHubSystem",
        target: { contentManagementSystemType: GITHUB_SYSTEM_TYPE } as GGitHubSystem
    };

    constructor(injector: Injector, geboFormGroupsService: GeboFormGroupsService,
        private githubControllerService: GitHubSystemsControllerService,
        private githubBrowsing: GitHubBrowsingControllerService,
        private projectsController: ProjectsControllerService,
        private JobLauncherControllerService: JobLauncherControllerService,
        private actionsRouter: GeboUIActionRoutingService,
        confirmService: ConfirmationService,
        outputForwardingService?: GeboUIOutputForwardingService
    ) {
        super(injector, geboFormGroupsService, confirmService, actionsRouter, outputForwardingService);
        this.doPeriodicBackendProcessingCheck = true;
        this.formGroup.controls["githubSystemCode"].valueChanges.subscribe(code => {
            if (code && this.lastGitHubSystemCode !== code) {
                this.lastGitHubSystemCode = code;
                this.loadRootsObservable = () => {
                    return this.githubBrowsing.getGitHubRoots(code);
                };
                this.browsePathObservable = (param: BrowseParam) => {
                    return this.githubBrowsing.browseGitHubPath(param, code);
                };
            }
        });
    }

    protected override checkBackendProcessing(reference: { className?: string; code?: string; }): Observable<boolean> {
        return this.JobLauncherControllerService.getHasRunningJobs(reference).pipe(map(r => r?.hasRunningJobs === true));
    }

    override ngOnInit(): void {
        super.ngOnInit();
        this.loadGitHubSystems();
    }

    public loadGitHubSystems(): void {
        this.loadingRelatedBackend = true;
        this.githubControllerService.getGitHubSystems().subscribe({
            next: (systems) => {
                this.githubSystemsData = systems;
            },
            error: () => {
                this.loadingRelatedBackend = false;
            },
            complete: () => {
                this.loadingRelatedBackend = false;
            }
        });
    }

    protected override onNewData(actualValue: GGitHubProjectEndpoint): void {
    }

    protected override onLoadedPersistentData(actualValue: GGitHubProjectEndpoint): void {
    }

    override findByCode(code: string): Observable<GGitHubProjectEndpoint | null> {
        return this.githubControllerService.findGitHubEndpointByCode(code);
    }

    override save(value: GGitHubProjectEndpoint): Observable<GGitHubProjectEndpoint> {
        return this.githubControllerService.updateGitHubEndpoint(value);
    }

    override insert(value: GGitHubProjectEndpoint): Observable<GGitHubProjectEndpoint> {
        return this.githubControllerService.insertGitHubEndpoint(value);
    }

    override delete(value: GGitHubProjectEndpoint): Observable<boolean> {
        return this.githubControllerService.deleteGitHubEndpoint(value).pipe(map(() => true));
    }

    override canBeDeleted(value: GGitHubProjectEndpoint): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }

    doSaveAndPublish() {
        doSaveAndPublishCall(this);
    }

    doPublish(): void {
        const callback: (d: any) => void = (d: any) => {
            const objectReference = this.createBackendObjectReference();
            this.loadingRelatedBackend = true;
            this.JobLauncherControllerService.createJob(objectReference).subscribe({
                next: (jobStatus) => {
                    if (jobStatus.result) {
                        this.periodicBackendProcessingCheck();
                        const action: GeboUIActionRequest = {
                            actionType: GeboActionType.OPEN,
                            context: this.entity ? this.entity : {},
                            contextType: "GGitHubProjectEndpoint",
                            target: jobStatus.result,
                            targetType: "GJobStatus",
                            onActionPerformed: (event: GeboActionPerformedEvent) => {
                            }
                        };
                        this.actionsRouter.routeEvent(action);
                        this.cancelAction.emit(true);
                    } else {
                        this.userMessages = jobStatus.messages as ToastMessageOptions[];
                    }
                },
                error: () => {
                    this.loadingRelatedBackend = false;
                },
                complete: () => {
                    this.loadingRelatedBackend = false;
                }
            });
        }
        this.saveUnlessReadonly(callback);
    }
}
