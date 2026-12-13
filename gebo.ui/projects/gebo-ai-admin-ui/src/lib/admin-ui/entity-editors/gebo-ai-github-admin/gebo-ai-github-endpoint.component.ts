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
import { BrowseParam, GProject, GGitHubProjectEndpoint, GGitHubSystem, GitHubAddressCheck, GUserMessage, JobLauncherControllerService, ProjectsControllerService, GitHubBrowsingControllerService, GitHubSystemsControllerService, VFilesystemReference } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, browsePathObservableCallback, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboActionPerformedEvent, GeboActionType, GeboFormGroupsService, GeboUIActionRequest, GeboUIActionRoutingService, GeboUIOutputForwardingService, loadRootsObservableCallback, reconstructNavigationObservableCallback } from "@Gebo.ai/reusable-ui";
import { ConfirmationService, ToastMessageOptions } from "@openng/optimus-ui/api";
import { map, Observable, of } from "rxjs";
import { doSaveAndPublishCall } from '../utils/save-publish-callback';
import { GITHUB_SYSTEM_TYPE, githubApiBaseUri } from "./gebo-ai-github-system-admin.component";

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

    /** A repository address to add to the selection: not a field of the data source. */
    public repositoryAddress: FormControl<string | null> = new FormControl("");
    public addressCheck: GitHubAddressCheck | null = null;
    public addressMessages: GUserMessage[] = [];
    public addressChecking: boolean = false;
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

    /**
     * Adds the repository of a pasted address to the selected contents: the
     * address is recognized, the system reading its owner on its server is
     * chosen (the one already chosen when it does), and the repository is
     * checked with that system's access before it is added.
     */
    doAddRepositoryAddress(): void {
        const address = (this.repositoryAddress.value ?? "").trim();
        if (!address) {
            return;
        }
        this.addressChecking = true;
        this.githubControllerService.checkGitHubAddress({ address: address }).subscribe({
            next: (preview) => {
                const recognized = preview.result;
                if (!recognized?.owner || preview.hasErrorMessages === true) {
                    this.addressCheck = recognized ?? null;
                    this.addressMessages = (preview.messages ?? []) as GUserMessage[];
                    this.addressChecking = false;
                    return;
                }
                const system = this.systemReading(recognized);
                if (!system) {
                    this.addressCheck = recognized;
                    this.addressMessages = [{
                        severity: GUserMessage.SeverityEnum.Warn,
                        summary: "No GitHub system",
                        detail: "No GitHub system reads " + recognized.owner + " on " + recognized.webBaseUri
                            + ": create one for " + recognized.address + " with the + of the GitHub system field"
                    } as GUserMessage];
                    this.newGitHubSystemRequest = {
                        ...this.newGitHubSystemRequest,
                        target: { contentManagementSystemType: GITHUB_SYSTEM_TYPE, address: recognized.address } as GGitHubSystem
                    };
                    this.addressChecking = false;
                    return;
                }
                this.checkWithSystem(address, system);
            },
            error: () => {
                this.addressChecking = false;
            }
        });
    }

    /** The system reading the owner of a recognized address: the chosen one first. */
    private systemReading(recognized: GitHubAddressCheck): GGitHubSystem | undefined {
        const owner = (recognized.owner ?? "").toLowerCase();
        const sameServer = this.githubSystemsData.filter(s => githubApiBaseUri(s.baseUri) === recognized.apiBaseUri);
        const listing = sameServer.filter(s => (s.owners ?? []).some(o => o.toLowerCase() === owner));
        const chosenCode = this.formGroup.controls["githubSystemCode"].value;
        const chosen = sameServer.find(s => s.code === chosenCode);
        if (chosen && (listing.includes(chosen) || !chosen.address)) {
            // a system without an address may read the owner as one of its token's organizations
            return chosen;
        }
        return listing[0];
    }

    private checkWithSystem(address: string, system: GGitHubSystem): void {
        this.githubControllerService.checkGitHubAddress({
            address: address,
            publicAccess: system.publicAccess === true ? true : undefined,
            secretCode: system.publicAccess === true ? undefined : system.secretCode,
            systemCode: system.code
        }).subscribe({
            next: (status) => {
                this.addressCheck = status.result ?? null;
                // another system reading the same owner is a matter of the systems, not of this data source
                this.addressMessages = ((status.messages ?? []) as GUserMessage[])
                    .filter(m => m.summary !== "Owner already read");
                if (status.hasErrorMessages === true) {
                    return;
                }
                if (this.formGroup.controls["githubSystemCode"].value !== system.code) {
                    this.formGroup.controls["githubSystemCode"].setValue(system.code);
                }
                const reference = status.result?.repositoryReference;
                if (reference) {
                    const paths: VFilesystemReference[] = [...(this.formGroup.controls["paths"].value ?? [])];
                    const key = (r: VFilesystemReference) => r.root?.code + "|" + (r.path?.absolutePath ?? "");
                    if (!paths.some(p => key(p) === key(reference))) {
                        paths.push(reference);
                        this.formGroup.controls["paths"].setValue(paths);
                    }
                    this.repositoryAddress.setValue("");
                }
            },
            error: () => {
                this.addressChecking = false;
            },
            complete: () => {
                this.addressChecking = false;
            }
        });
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
