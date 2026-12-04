import { Component, forwardRef, Injector, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { GBaseObject, GChatProfileConfiguration, GeboAdminChatProfilesConfigurationControllerService, GeboAgentsNetworkAdminControllerService, GeboMcpServerAdminControllerService, GeboMCPAgentsNetworkTool, GeboMCPAgentTool, GeboMCPServerConfig, GObjectRefGProjectEndpoint } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAIPluggableKnowledgeAdminBaseTreeSearchService, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService, TreeNode } from "@openng/optimus-ui/api";
import { TreeNodeExpandEvent } from "@openng/optimus-ui/tree";
import { map, Observable, of } from "rxjs";

@Component({
    selector: "gebo-ai-mcp-server-admin-component",
    templateUrl: "gebo-ai-mcp-server-admin.component.html",
    standalone: false, changeDetection: ChangeDetectionStrategy.Eager,
 providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIMcpServerAdminModule", multi: false },
        {
            provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIMCPServerAdminComponent),
            multi: false
        }
    ]
})
export class GeboAIMCPServerAdminComponent extends BaseEntityEditingComponent<GeboMCPServerConfig> {
    protected override entityName: string = "GeboMCPServerConfig";
    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        userModified: new FormControl(),
        userCreated: new FormControl(),
        dateModified: new FormControl(),
        dateCreated: new FormControl(),
        exportedUniqueRelativeUrl: new FormControl(),
        enabled: new FormControl(),
        accessibleGroups: new FormControl(),
        accessibleUsers: new FormControl(),
        accessibleToAll: new FormControl(),
        aclAliases: new FormControl(),
        enabledTools: new FormControl(),
        exportedKnowledgeBasesAsResources: new FormControl(),
        exportedProjectsAsResources: new FormControl(),
        exportedProjectEndpoints: new FormControl(),
        exportedPrompts: new FormControl(),
        agentAsTools: new FormControl(),
        agentNetworkAsTools: new FormControl()
    });

    selectedKbs: string[] = [];
    selectedProjs: string[] = [];
    selectedEndpoints: GObjectRefGProjectEndpoint[] = [];

    resourceTreeRoots: TreeNode[] = [];
    selectedResourceNodes: TreeNode[] = [];

    /** Single agents exported as tools: each answers a request in natural language. */
    agentTools: GeboMCPAgentTool[] = [];
    /** Networks of agents exported as tools. */
    networkTools: GeboMCPAgentsNetworkTool[] = [];
    newAgentTool: GeboMCPAgentTool = this.blankAgentTool();
    newNetworkTool: GeboMCPAgentsNetworkTool = this.blankNetworkTool();
    /** The chat profiles an exported network can be given; with none chosen it works with the default one. */
    chatProfiles: GChatProfileConfiguration[] = [];
    /** The agent configurations an agent tool exports, read by their description. */
    agents: GBaseObject[] = [];
    /** The networks of agents a network tool exports, read by their description. */
    networks: GBaseObject[] = [];
    /** Whether the agents and the networks are listed: nothing is told gone before. */
    private agentsListed: boolean = false;
    private networksListed: boolean = false;

    constructor(injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService: GeboUIOutputForwardingService,
        private service: GeboMcpServerAdminControllerService,
        private browsingService:GeboAIPluggableKnowledgeAdminBaseTreeSearchService,
        private chatProfilesService: GeboAdminChatProfilesConfigurationControllerService,
        private agentsNetworkService: GeboAgentsNetworkAdminControllerService) {
        super(injector, geboFormGroupsService, confirmationService, geboUIActionRoutingService, outputForwardingService);
        this.chatProfilesService.getAllChatProfileConfiguration({ page: 0, pageSize: 1000 }).subscribe({
            next: (page) => { this.chatProfiles = page?.content || []; }
        });
        this.agentsNetworkService.getAgentConfigs().subscribe({
            next: (agents) => {
                this.agents = (agents || []).map(x => ({ code: x.code, description: x.description || x.code }));
                this.agentsListed = true;
            }
        });
        this.agentsNetworkService.getAgentsNetwork().subscribe({
            next: (networks) => {
                this.networks = (networks || []).map(x => ({ code: x.code, description: x.description || x.code }));
                this.networksListed = true;
            }
        });
    }

    /** How an exported agent is shown in the list: by its description, by its code when it no longer exists. */
    agentDescription(code?: string): string {
        return this.agents.find((x) => x.code === code)?.description || code || "";
    }

    /** Whether an exported agent no longer exists. */
    isGoneAgent(code?: string): boolean {
        return this.agentsListed && !!code && !this.agents.find((x) => x.code === code);
    }

    /** How an exported network is shown in the list: by its description, by its code when it no longer exists. */
    networkDescription(code?: string): string {
        return this.networks.find((x) => x.code === code)?.description || code || "";
    }

    /** Whether an exported network no longer exists. */
    isGoneNetwork(code?: string): boolean {
        return this.networksListed && !!code && !this.networks.find((x) => x.code === code);
    }

    /** How a chat profile is shown in the list of the exported networks: by its description. */
    chatProfileDescription(code?: string): string {
        const profile = this.chatProfiles.find((x) => x.code === code);
        return profile?.description || code || "";
    }

    protected override onLoadedPersistentData(actualValue: GeboMCPServerConfig): void {
        this.initializeData(actualValue);
    }

    protected override onNewData(actualValue: GeboMCPServerConfig): void {
        this.initializeData(actualValue);
    }

    private initializeData(config: GeboMCPServerConfig) {
        this.agentTools = [...(config?.agentAsTools || [])];
        this.networkTools = [...(config?.agentNetworkAsTools || [])];
        this.newAgentTool = this.blankAgentTool();
        this.newNetworkTool = this.blankNetworkTool();
        this.formGroup.patchValue({ agentAsTools: this.agentTools, agentNetworkAsTools: this.networkTools }, { emitEvent: false });
        this.selectedKbs = [...(config?.exportedKnowledgeBasesAsResources || [])];
        this.selectedProjs = [...(config?.exportedProjectsAsResources || [])];
        this.selectedEndpoints = [...(config?.exportedProjectEndpoints || [])];
        this.selectedResourceNodes = [];
        this.resourceTreeRoots = [];
        this.loadResourceTree();
    }

    private blankAgentTool(): GeboMCPAgentTool {
        return { agentConfigCode: '', networkConfigCode: '', toolName: '' };
    }

    private blankNetworkTool(): GeboMCPAgentsNetworkTool {
        return { agentsNetworkCode: '', toolName: '' };
    }

    /** Exports an agent as a tool; the tool is named after the agent when no name is given. */
    addAgentTool(): void {
        const entry = { ...this.newAgentTool };
        if (!entry.agentConfigCode || !entry.agentConfigCode.trim()) {
            this.userMessages = [{ severity: "warn", summary: "Missing agent", detail: "Choose the agent to export as a tool." }];
            return;
        }
        if (!entry.toolName || !entry.toolName.trim()) {
            entry.toolName = entry.agentConfigCode;
        }
        this.agentTools = [...this.agentTools, entry];
        this.formGroup.patchValue({ agentAsTools: this.agentTools });
        this.formGroup.markAsDirty();
        this.newAgentTool = this.blankAgentTool();
    }

    removeAgentTool(index: number): void {
        this.agentTools = this.agentTools.filter((_, i) => i !== index);
        this.formGroup.patchValue({ agentAsTools: this.agentTools });
        this.formGroup.markAsDirty();
    }

    /** Exports a network of agents as a tool; the tool is named after the network when no name is given. */
    addNetworkTool(): void {
        const entry = { ...this.newNetworkTool };
        if (!entry.agentsNetworkCode || !entry.agentsNetworkCode.trim()) {
            this.userMessages = [{ severity: "warn", summary: "Missing network", detail: "Choose the network of agents to export as a tool." }];
            return;
        }
        if (!entry.toolName || !entry.toolName.trim()) {
            entry.toolName = entry.agentsNetworkCode;
        }
        // no chat profile chosen: the network works with the default one
        entry.chatProfileCode = entry.chatProfileCode ? entry.chatProfileCode : undefined;
        this.networkTools = [...this.networkTools, entry];
        this.formGroup.patchValue({ agentNetworkAsTools: this.networkTools });
        this.formGroup.markAsDirty();
        this.newNetworkTool = this.blankNetworkTool();
    }

    removeNetworkTool(index: number): void {
        this.networkTools = this.networkTools.filter((_, i) => i !== index);
        this.formGroup.patchValue({ agentNetworkAsTools: this.networkTools });
        this.formGroup.markAsDirty();
    }

    private loadResourceTree() {
        this.loadingRelatedBackend = true;
        this.browsingService.loadKnowledgeBases().subscribe({
            next: (enricheds) => {
                const roots: TreeNode[] = [];
                if (enricheds) {
                    enricheds.forEach(entry => {
                        const isSelected = this.selectedKbs.includes(entry.info.code || "");
                        const node: TreeNode = {
                            label: entry.info.description,
                            icon: entry.icon || "pi pi-sitemap",
                            leaf: entry.isLeaf,
                            data: entry
                        };
                        roots.push(node);
                        if (isSelected) {
                            this.selectedResourceNodes.push(node);
                        }
                    });
                }
                this.resourceTreeRoots = roots;
            },
            error: (err) => {
                console.error("Error loading knowledge bases", err);
            },
            complete: () => {
                this.loadingRelatedBackend = false;
            }
        });
    }

    expandResourceNode(event: TreeNodeExpandEvent) {
        const node = event.node;
        const data = node.data;
        if (!data) return;

        node.loading = true;
        if (data.isKnowledgeBase === true) {
            this.browsingService.loadKnowledgeChilds(data.info).subscribe({
                next: (projects) => {
                    if (projects) {
                        const items: TreeNode[] = [];
                        projects.forEach(entry => {
                            const isSelected = this.selectedProjs.includes(entry.info.code || "");
                            const childNode: TreeNode = {
                                label: entry.info.description,
                                icon: entry.icon || "pi pi-list-check",
                                leaf: entry.isLeaf,
                                data: entry,
                                parent: node
                            };
                            items.push(childNode);
                            if (isSelected) {
                                this.selectedResourceNodes.push(childNode);
                            }
                        });
                        node.children = items;
                    }
                },
                complete: () => {
                    node.loading = false;
                }
            });
        } else if (data.isProject === true) {
            this.browsingService.loadProjectChilds(data.info).subscribe({
                next: (childs) => {
                    if (childs) {
                        const items: TreeNode[] = [];
                        childs.forEach(entry => {
                            let isSelected = false;
                            let icon = entry.icon || "pi pi-file";

                            if (entry.isProject) {
                                isSelected = this.selectedProjs.includes(entry.info.code || "");
                                icon = entry.icon || "pi pi-list-check";
                            } else if (entry.isProjectEndpoint) {
                                isSelected = !!this.selectedEndpoints.find(e => e.code === entry.info.code && e.className === entry.className);
                                icon = entry.icon || "pi pi-globe";
                            }

                            const childNode: TreeNode = {
                                label: entry.info.description,
                                icon: icon,
                                leaf: entry.isLeaf,
                                data: entry,
                                parent: node
                            };
                            items.push(childNode);
                            if (isSelected) {
                                this.selectedResourceNodes.push(childNode);
                            }
                        });
                        node.children = items;
                    }
                },
                complete: () => {
                    node.loading = false;
                }
            });
        } else {
            node.loading = false;
        }
    }

    nodeSelect(event: { node: TreeNode }) {
        const node = event.node;
        const data = node.data;
        if (!data) return;

        if (data.isKnowledgeBase) {
            const code = data.info.code;
            if (code && !this.selectedKbs.includes(code)) {
                this.selectedKbs.push(code);
                this.formGroup.controls['exportedKnowledgeBasesAsResources'].setValue([...this.selectedKbs]);
                this.formGroup.controls['exportedKnowledgeBasesAsResources'].markAsDirty();
            }
        } else if (data.isProject) {
            const code = data.info.code;
            if (code && !this.selectedProjs.includes(code)) {
                this.selectedProjs.push(code);
                this.formGroup.controls['exportedProjectsAsResources'].setValue([...this.selectedProjs]);
                this.formGroup.controls['exportedProjectsAsResources'].markAsDirty();
            }
        } else if (data.isProjectEndpoint) {
            const code = data.info.code;
            const className = data.className;
            const description = data.info.description;
            if (code) {
                const found = this.selectedEndpoints.find(e => e.code === code && e.className === className);
                if (!found) {
                    this.selectedEndpoints.push({ code, className, description });
                    this.formGroup.controls['exportedProjectEndpoints'].setValue([...this.selectedEndpoints]);
                    this.formGroup.controls['exportedProjectEndpoints'].markAsDirty();
                }
            }
        }
    }

    nodeUnselect(event: { node: TreeNode }) {
        const node = event.node;
        const data = node.data;
        if (!data) return;

        if (data.isKnowledgeBase) {
            const code = data.info.code;
            if (code) {
                this.selectedKbs = this.selectedKbs.filter(c => c !== code);
                this.formGroup.controls['exportedKnowledgeBasesAsResources'].setValue([...this.selectedKbs]);
                this.formGroup.controls['exportedKnowledgeBasesAsResources'].markAsDirty();
            }
        } else if (data.isProject) {
            const code = data.info.code;
            if (code) {
                this.selectedProjs = this.selectedProjs.filter(c => c !== code);
                this.formGroup.controls['exportedProjectsAsResources'].setValue([...this.selectedProjs]);
                this.formGroup.controls['exportedProjectsAsResources'].markAsDirty();
            }
        } else if (data.isProjectEndpoint) {
            const code = data.info.code;
            const className = data.className;
            if (code) {
                this.selectedEndpoints = this.selectedEndpoints.filter(e => !(e.code === code && e.className === className));
                this.formGroup.controls['exportedProjectEndpoints'].setValue([...this.selectedEndpoints]);
                this.formGroup.controls['exportedProjectEndpoints'].markAsDirty();
            }
        }
    }

    override findByCode(code: string): Observable<GeboMCPServerConfig | null> {
        return this.service.findMcpServerByCode(code);
    }
    override save(value: GeboMCPServerConfig): Observable<GeboMCPServerConfig> {
        return this.service.updateMcpServer(value);
    }
    override insert(value: GeboMCPServerConfig): Observable<GeboMCPServerConfig> {
        return this.service.insertMcpServer(value);
    }
    override delete(value: GeboMCPServerConfig): Observable<boolean> {
        if (value?.code)
            return this.service.deleteMcpServer(value.code).pipe(map(d => true));
        return of(false);
    }
    override canBeDeleted(value: GeboMCPServerConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }

}