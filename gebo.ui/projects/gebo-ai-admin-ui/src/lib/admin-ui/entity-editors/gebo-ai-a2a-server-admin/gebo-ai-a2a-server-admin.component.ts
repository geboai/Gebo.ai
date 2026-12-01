/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Component, forwardRef, Injector, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup, Validators } from "@angular/forms";
import { A2AExportedAgent, A2AServerConfig, GBaseObject, GChatProfileConfiguration, GeboA2AServerAdminControllerService, GeboAdminChatProfilesConfigurationControllerService, GeboAgentsNetworkAdminControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { map, Observable, of } from "rxjs";

/**
 * Editor for a published A2A server (the "export" side): the relative URL, the
 * enable flag, the list of exported agents/networks (each advertised as an A2A
 * skill), and the ACLs. Mirrors the MCP server admin editor.
 */
@Component({
    selector: "gebo-ai-a2a-server-admin-component",
    templateUrl: "gebo-ai-a2a-server-admin.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIA2AServerAdminModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIA2AServerAdminComponent), multi: false }
    ]
})
export class GeboAIA2AServerAdminComponent extends BaseEntityEditingComponent<A2AServerConfig> {
    protected override entityName: string = "A2AServerConfig";

    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        userModified: new FormControl(),
        userCreated: new FormControl(),
        dateModified: new FormControl(),
        dateCreated: new FormControl(),
        exportedRelativeUrl: new FormControl('', Validators.required),
        enabled: new FormControl(false),
        exportedAgents: new FormControl([]),
        accessibleGroups: new FormControl(),
        accessibleUsers: new FormControl(),
        accessibleToAll: new FormControl(true),
        aclAliases: new FormControl()
    });

    /** Every kind there is; what is offered is whittled down to what this installation publishes. */
    private readonly allKinds = [
        { label: 'Whole network of agents', value: 'NETWORK' },
        { label: 'Single agent', value: 'AGENT' }
    ];

    /** The kinds this installation offers, which is what the screen shows. */
    public kinds = this.allKinds;

    /** Whether a single agent may be exported at all here. */
    public agentsExported: boolean = false;

    /** The exported agents/networks being edited. */
    public exportedAgents: A2AExportedAgent[] = [];

    /** New-entry form state. */
    public newEntry: A2AExportedAgent = this.blankEntry();

    /** The chat profiles an exported network can be given; with none chosen it works with the default one. */
    public chatProfiles: GChatProfileConfiguration[] = [];

    /** The agent configurations a single agent export can be, read by their description. */
    public agents: GBaseObject[] = [];

    /** The networks of agents a network export can be, read by their description. */
    public networks: GBaseObject[] = [];

    /** Whether the agents and the networks are listed: nothing is told gone before. */
    private agentsListed: boolean = false;
    private networksListed: boolean = false;

    public readonly: boolean = false;

    constructor(
        injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService: GeboUIOutputForwardingService,
        private service: GeboA2AServerAdminControllerService,
        private chatProfilesService: GeboAdminChatProfilesConfigurationControllerService,
        private agentsNetworkService: GeboAgentsNetworkAdminControllerService
    ) {
        super(injector, geboFormGroupsService, confirmationService, geboUIActionRoutingService, outputForwardingService);
        this.manageOperationStatus = true;
        this.readExportKinds();
        this.readChatProfiles();
        this.readAgentsAndNetworks();
    }

    /** Reads the agent configurations and the networks of agents the screen offers to export. */
    private readAgentsAndNetworks(): void {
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

    /** How an export is shown in the list: by the description of its network or agent, by its code when that no longer exists. */
    public exportDescription(entry: A2AExportedAgent): string {
        const code = this.isNetwork(entry) ? entry.networkCode : entry.agentConfigCode;
        const listed = this.isNetwork(entry) ? this.networks : this.agents;
        return listed.find((x) => x.code === code)?.description || code || "";
    }

    /** Whether the network or the agent of an export no longer exists. */
    public isGoneExport(entry: A2AExportedAgent): boolean {
        const code = this.isNetwork(entry) ? entry.networkCode : entry.agentConfigCode;
        const listed = this.isNetwork(entry) ? this.networksListed : this.agentsListed;
        const known = this.isNetwork(entry) ? this.networks : this.agents;
        return listed && !!code && !known.find((x) => x.code === code);
    }

    /** Reads the chat profiles the screen offers for an exported network. */
    private readChatProfiles(): void {
        this.chatProfilesService.getAllChatProfileConfiguration({ page: 0, pageSize: 1000 }).subscribe({
            next: (page) => { this.chatProfiles = page?.content || []; }
        });
    }

    /** How a chat profile is shown in the list of the exports: by its description. */
    public chatProfileDescription(code?: string): string {
        const profile = this.chatProfiles.find((x) => x.code === code);
        return profile?.description || code || "";
    }

    /**
     * Asks what this installation publishes, and offers only that. A network of
     * agents is the thing worth exporting; single agents are offered only where
     * they are wanted. What the screen offers is not what makes the rule - the
     * server refuses the rest anyway - but offering what would be refused is no
     * use to anybody.
     */
    private readExportKinds(): void {
        this.service.getExportKindsA2AServer().subscribe({
            next: (kinds) => {
                this.agentsExported = !!kinds?.agentsExported;
                this.kinds = this.allKinds.filter((kind) =>
                    kind.value === 'AGENT' ? this.agentsExported : !!kinds?.networksOfAgentsExported);
                if (this.kinds.length > 0 && !this.kinds.some((kind) => kind.value === this.newEntry.kind)) {
                    this.newEntry.kind = this.kinds[0].value as A2AExportedAgent.KindEnum;
                }
            },
            error: () => {
                // Nothing said means nothing changes: the screen keeps offering what it
                // always did, and the server still refuses what it will not publish.
            }
        });
    }

    protected override onLoadedPersistentData(actualValue: A2AServerConfig): void {
        this.initialize(actualValue);
    }

    protected override onNewData(actualValue: A2AServerConfig): void {
        this.initialize(actualValue);
    }

    private initialize(config: A2AServerConfig): void {
        this.exportedAgents = [...(config?.exportedAgents || [])];
        this.newEntry = this.blankEntry();
        this.formGroup.patchValue({ exportedAgents: this.exportedAgents }, { emitEvent: false });
    }

    private blankEntry(): A2AExportedAgent {
        return {
            kind: A2AExportedAgent.KindEnum.NETWORK,
            networkCode: '',
            agentConfigCode: '',
            skillName: ''
        };
    }

    public isNetwork(entry: A2AExportedAgent): boolean {
        return entry.kind === A2AExportedAgent.KindEnum.NETWORK;
    }

    /** Adds the new entry to the exported list after minimal validation. */
    public addEntry(): void {
        const entry = { ...this.newEntry };
        const code = this.isNetwork(entry) ? entry.networkCode : entry.agentConfigCode;
        if (!code || !code.trim()) {
            this.userMessages = [{ severity: "warn", summary: "Missing network or agent", detail: "Choose the network or the agent to export." }];
            return;
        }
        if (!entry.skillName || !entry.skillName.trim()) {
            entry.skillName = code;
        }
        // no chat profile chosen: the export works with the default one
        entry.chatProfileCode = entry.chatProfileCode ? entry.chatProfileCode : undefined;
        this.exportedAgents = [...this.exportedAgents, entry];
        this.formGroup.patchValue({ exportedAgents: this.exportedAgents });
        this.formGroup.markAsDirty();
        this.newEntry = this.blankEntry();
    }

    public removeEntry(index: number): void {
        this.exportedAgents = this.exportedAgents.filter((_, i) => i !== index);
        this.formGroup.patchValue({ exportedAgents: this.exportedAgents });
        this.formGroup.markAsDirty();
    }

    override findByCode(code: string): Observable<A2AServerConfig | null> {
        return this.service.findByCodeA2AServer(code).pipe(map(r => r.result || null));
    }

    override save(value: any): Observable<A2AServerConfig> {
        return this.service.updateA2AServer(value).pipe(map(r => {
            this.updateLastOperationStatus(r);
            return r.result ? r.result : value;
        }));
    }

    override insert(value: any): Observable<A2AServerConfig> {
        return this.service.insertA2AServer(value).pipe(map(r => {
            this.updateLastOperationStatus(r);
            return r.result ? r.result : value;
        }));
    }

    override delete(value: A2AServerConfig): Observable<boolean> {
        return this.service.deleteA2AServer(value.code as string).pipe(map(r => {
            this.assignBackendMessages(r.messages);
            return true;
        }));
    }

    override canBeDeleted(value: A2AServerConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }
}
