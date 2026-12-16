/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { Component, input, Inject, forwardRef, ChangeDetectionStrategy } from "@angular/core";

import { ButtonModule } from "@openng/optimus-ui/button";
import { PopoverModule } from "@openng/optimus-ui/popover";
import { TooltipModule } from "@openng/optimus-ui/tooltip";
import { SimpleNode, NgDiagramNodeTemplate, NgDiagramNodeSelectedDirective, NgDiagramPortComponent } from "ng-diagram";
import { GeboAIAgentsNetworkAdminComponent } from "./gebo-ai-agents-network-admin.component";
import { AgentMountedTools, AgentNetworkParticipant, AgentServiceDescriptor, MountedTool } from "@Gebo.ai/gebo-ai-rest-api";
import { GeboAIFieldTranslationContainerModule } from "@Gebo.ai/reusable-ui";

/**
 * A participant of the network on the graph: its name, the service it runs with
 * the input it accepts and what it produces, its roles and flags, the tools its
 * configuration mounts. The left port is its input, typed; the right port is its
 * output: a router sends commands, a responder replies to whoever asked, a
 * forwarder delivers its output. A node with an error of the checks is outlined.
 */
@Component({
    selector: "gebo-ai-agent-node-component",
    standalone: true,
    imports: [ButtonModule, PopoverModule, TooltipModule, NgDiagramNodeSelectedDirective, NgDiagramPortComponent, GeboAIFieldTranslationContainerModule],
    hostDirectives: [{ directive: NgDiagramNodeSelectedDirective, inputs: ["node"] }],
    changeDetection: ChangeDetectionStrategy.Eager,
    template: `
        @let participant = node().data;
        @let service = parent.serviceOf(participant);
        @let name = parent.participantName(participant);
        <div class="node-card p-3 border-round shadow-2 bg-paper flex flex-column gap-2 text-left relative cursor-pointer"
          style="min-width: 220px; max-width: 300px; border-top: 4px solid var(--primary-color); background-color: var(--surface-card, #ffffff);"
          [style.outline]="parent.nodeHasError(name) ? '2px solid var(--red-500, #ef4444)' : (parent.isSelected(participant) ? '2px solid var(--primary-color)' : 'none')"
          [style.border-top-color]="service?.reactive ? 'var(--purple-500, #a855f7)' : (parent.isRouter(service) ? 'var(--orange-500, #f97316)' : 'var(--primary-color)')"
          [title]="parent.text(parent.readonly ? 'NodeViewTitle' : 'NodeEditTitle')"
          (pointerdown)="onPointerDown($event)"
          (pointerup)="onPointerUp($event)">

          <!-- Left input port, typed -->
          <ng-diagram-port [side]="'left'" [type]="'target'" [id]="'port-left'"
          [style.pointer-events]="parent.readonly ? 'none' : 'auto'"></ng-diagram-port>

          <!-- Right output port: a router sends commands, a responder replies -->
          <ng-diagram-port [side]="'right'" [type]="'source'" [id]="'port-right'"
          [style.pointer-events]="parent.readonly ? 'none' : 'auto'"></ng-diagram-port>

          <div class="flex justify-content-between align-items-center gap-1">
            <span class="font-bold text-lg text-primary white-space-nowrap overflow-hidden text-overflow-ellipsis"
              style="min-width: 0;" [title]="name">{{name}}</span>
            <div class="flex gap-1 flex-shrink-0">
              @if (participant.inputNode) {
                <span class="p-1 border-round bg-green-100 text-green-700 text-xs font-semibold flex align-items-center gap-1" id="NodeInputBadge" gebo-ai-label title="Network input node">
                  <i class="pi pi-sign-in"></i> <span id="InputNodeBadge" gebo-ai-text>IN</span>
                </span>
              }
              @if (participant.outputNode) {
                <span class="p-1 border-round bg-blue-100 text-blue-700 text-xs font-semibold flex align-items-center gap-1" id="NodeOutputBadge" gebo-ai-label title="Network output node">
                  <i class="pi pi-sign-out"></i> <span id="OutputNodeBadge" gebo-ai-text>OUT</span>
                </span>
              }
              @if (participant.controller) {
                <span class="p-1 border-round bg-orange-100 text-orange-700 text-xs font-semibold flex align-items-center gap-1" id="NodeControllerBadge" gebo-ai-label title="Controller: the network's loop is counted on it">
                  <i class="pi pi-sync"></i> <span id="ControllerBadge" gebo-ai-text>CTRL</span>
                </span>
              }
            </div>
          </div>

          <div class="text-sm flex align-items-center justify-content-between gap-1">
            <div class="text-overflow-ellipsis overflow-hidden" style="max-width: 190px;">
              <span [title]="parent.getAgentDescription(participant.agentConfigCode)">
                {{parent.getAgentDescription(participant.agentConfigCode)}}
              </span>
            </div>
            <button pButton icon="pi pi-cog" class="p-button-rounded p-button-text p-button-sm p-0 w-2rem h-2rem"
              (click)="$event.stopPropagation(); parent.editAgentConfig(participant.agentConfigCode)"
            id="NodeEditConfigBtn" gebo-ai-label title="Edit the agent configuration"></button>
          </div>

          <div class="text-xs flex align-items-center gap-1 flex-wrap" style="font-family: monospace;">
            @if (service) {
              <span class="px-1 border-round bg-blue-50 text-blue-700" [pTooltip]="service.inputType" tooltipPosition="top" appendTo="body">{{parent.shortType(service.inputType)}}</span>
              <i class="pi pi-arrow-right text-muted-color" style="font-size: 0.6rem"></i>
              @if (parent.isRouter(service)) {
                <span id="CommandsLabel" gebo-ai-text class="px-1 border-round bg-orange-50 text-orange-700" [pTooltip]="parent.text('NodeCommandsTooltip')" tooltipPosition="top" appendTo="body">commands</span>
              } @else {
                <span class="px-1 border-round bg-purple-50 text-purple-700" [pTooltip]="service.outputType" tooltipPosition="top" appendTo="body">{{parent.shortType(service.outputType)}}</span>
              }
              @if (parent.isResponder(service)) {
                <span id="RepliesLabel" gebo-ai-text class="px-1 border-round bg-teal-50 text-teal-700" [pTooltip]="parent.text('NodeRepliesTooltip')" tooltipPosition="top" appendTo="body">replies</span>
              }
              @if (service.reactive) {
                <span id="StreamsLabel" gebo-ai-text class="px-1 border-round bg-purple-100 text-purple-800" [pTooltip]="parent.text('NodeStreamsTooltip')" tooltipPosition="top" appendTo="body">streams</span>
              }
            } @else {
              <span id="NodeUnknownService" gebo-ai-text class="px-1 border-round bg-red-100 text-red-700">unknown service</span>
            }
          </div>

          <div class="text-xs text-muted-color">
            @if (participant.allowedToNotifyUser === false) { <span id="NodeSilent" gebo-ai-text>silent</span> } @else { <span id="NodeNotifies" gebo-ai-text>notifies</span> }
            · @if (participant.canCallTools === false) { <span id="NodeNoTools" gebo-ai-text>no tools</span> } @else { <span id="NodeTools" gebo-ai-text>tools</span> }
            @if (participant.canCallOtherAgents) { · <span id="NodeDelegates" gebo-ai-text>delegates</span> }
            @if (participant.controller) { · <span id="NodeControllerRole" gebo-ai-text>controller</span> }
          </div>

          @if (parent.getMountedTools(participant.agentConfigCode); as mounted) {
            <div class="flex flex-column gap-1 border-top-1 surface-border pt-2" style="max-width: 280px;"
              [class.opacity-50]="participant.canCallTools === false"
              [pTooltip]="participant.canCallTools === false ? parent.text('NodeToolsNotCalledTooltip') : undefined"
              tooltipPosition="top" appendTo="body">
              <div class="flex align-items-center gap-1 text-xs">
                <i class="pi pi-wrench text-muted-color"></i>
                <span class="font-semibold text-muted-color"><span id="NodeToolsTitle" gebo-ai-text>Tools</span> ({{mounted.tools?.length || 0}})</span>
                @if (mounted.mountMode === 'AUTO') {
                  <span id="NodeAutoBadge" gebo-ai-text class="px-1 border-round bg-primary-50 text-primary-700 font-semibold"
                    [pTooltip]="mounted.excludedTools?.length ? parent.text('NodeAutoMountingExcludedTooltip') : parent.text('NodeAutoMountingTooltip')"
                    tooltipPosition="top" appendTo="body">AUTO</span>
                } @else {
                  <span id="NodeSelectedBadge" gebo-ai-text class="px-1 border-round surface-200 font-semibold"
                    [pTooltip]="parent.text('NodeSelectedToolsTooltip')" tooltipPosition="top" appendTo="body">SELECTED</span>
                }
              </div>
              @if (mounted.collisions?.length) {
                <span class="flex align-items-center gap-1 text-xs text-red-500" [pTooltip]="collisionsTooltip(mounted)"
                  tooltipPosition="top" appendTo="body">
                  <i class="pi pi-exclamation-triangle"></i>
                  <span id="NodeToolCollisions" gebo-ai-text>Tool name collisions</span> ({{mounted.collisions?.length}})
                </span>
              }
              @if (mounted.tools?.length) {
                <div class="flex flex-wrap gap-1">
                  @for (tool of visibleTools(mounted); track tool.name) {
                    <span class="px-1 border-round text-xs flex align-items-center gap-1 white-space-nowrap overflow-hidden text-overflow-ellipsis"
                      style="max-width: 130px;" [class]="categoryClass(tool)"
                      [pTooltip]="toolTooltip(tool)" tooltipPosition="top" appendTo="body">
                      <i class="pi pi-wrench" style="font-size: 0.6rem"></i>{{tool.name}}
                    </span>
                  }
                  @if (hiddenToolsCount(mounted) > 0 || mounted.excludedTools?.length) {
                    <button type="button" class="px-1 border-round text-xs border-1 surface-border surface-card cursor-pointer"
                      [title]="parent.text('NodeShowAllToolsTitle')"
                      (click)="$event.stopPropagation(); toolsPopover.toggle($event)">
                      {{hiddenToolsCount(mounted) > 0 ? '+' + hiddenToolsCount(mounted) : '…'}}
                    </button>
                  }
                </div>
              } @else {
                <span id="NodeNoToolsMounted" gebo-ai-text class="text-xs text-muted-color">No tools mounted</span>
              }
              <p-popover #toolsPopover appendTo="body">
                <div class="flex flex-column gap-2 text-sm" style="max-width: 420px; max-height: 360px; overflow: auto;">
                  <span class="font-semibold"><span id="NodeToolsMountedBy" gebo-ai-text>Tools mounted by</span> {{name}} (@if (mounted.mountMode === 'AUTO') {<span id="NodeAutoMounting" gebo-ai-text>auto mounting</span>} @else {<span id="NodeSelectedMounting" gebo-ai-text>selected</span>})</span>
                  @for (tool of sortedTools(mounted.tools); track tool.name) {
                    <div class="flex flex-column">
                      <span class="flex align-items-center gap-1">
                        <span class="px-1 border-round text-xs" [class]="categoryClass(tool)">{{tool.categoryDescription || tool.categoryCode || parent.text('NodeToolFallback')}}</span>
                        <span class="font-semibold">{{tool.name}}</span>
                      </span>
                      @if (tool.description) {
                        <span class="text-xs text-muted-color">{{tool.description}}</span>
                      }
                    </div>
                  }
                  @if (mounted.excludedTools?.length) {
                    <span class="font-semibold border-top-1 surface-border pt-2"><span id="NodeLeftOutTitle" gebo-ai-text>Left out of auto mounting</span> ({{mounted.excludedTools!.length}})</span>
                    @for (group of excludedGroups(mounted); track group.reason) {
                      <span class="text-xs font-semibold text-muted-color">{{group.title}} ({{group.tools.length}})</span>
                      @for (tool of group.tools; track tool.name) {
                        <span class="text-xs text-muted-color" [title]="tool.description || ''">
                          <span class="line-through">{{tool.name}}</span> · {{tool.sourceDescription || tool.categoryDescription || tool.categoryCode}}
                        </span>
                      }
                    }
                  }
                </div>
              </p-popover>
            </div>
          }

          @if (!parent.readonly) {
            <div class="flex justify-content-end gap-1 mt-1 border-top-1 surface-border pt-1">
              <button pButton icon="pi pi-trash" class="p-button-rounded p-button-text p-button-danger p-button-sm p-0 w-2rem h-2rem"
              id="NodeRemoveBtn" gebo-ai-label title="Remove from the network" (click)="$event.stopPropagation(); parent.deleteParticipant(participant)"></button>
            </div>
          }
        </div>
        `
})
export class AgentNodeComponent implements NgDiagramNodeTemplate<AgentNetworkParticipant, SimpleNode<AgentNetworkParticipant>> {
    node = input.required<SimpleNode<AgentNetworkParticipant>>();

    private pointerDownPos: { x: number; y: number } | null = null;

    /** The chips shown on the node; the rest open in the popover. */
    private static readonly VISIBLE_TOOLS = 6;

    constructor(@Inject(forwardRef(() => GeboAIAgentsNetworkAdminComponent)) protected parent: GeboAIAgentsNetworkAdminComponent) {}

    protected onPointerDown(event: PointerEvent): void {
        this.pointerDownPos = this.isInteractiveTarget(event.target) ? null : { x: event.clientX, y: event.clientY };
    }

    // Select the participant in the inspector only on a genuine click, not at the
    // end of a drag that repositions the node (nodes are draggable while editable)
    // and not when the interaction started on an inner button or connection port.
    protected onPointerUp(event: PointerEvent): void {
        const start = this.pointerDownPos;
        this.pointerDownPos = null;
        if (!start || this.isInteractiveTarget(event.target)) {
            return;
        }
        const moved = Math.abs(event.clientX - start.x) + Math.abs(event.clientY - start.y);
        if (moved <= 4) {
            this.parent.select(this.node().data);
        }
    }

    protected serviceOf(participant: AgentNetworkParticipant): AgentServiceDescriptor | undefined {
        return this.parent.serviceOf(participant);
    }

    protected sortedTools(tools: MountedTool[] | undefined): MountedTool[] {
        return [...(tools || [])].sort((a, b) =>
            (a.categoryCode || "").localeCompare(b.categoryCode || "") || (a.name || "").localeCompare(b.name || ""));
    }

    protected visibleTools(mounted: AgentMountedTools): MountedTool[] {
        return this.sortedTools(mounted.tools).slice(0, AgentNodeComponent.VISIBLE_TOOLS);
    }

    protected hiddenToolsCount(mounted: AgentMountedTools): number {
        return Math.max((mounted.tools?.length || 0) - AgentNodeComponent.VISIBLE_TOOLS, 0);
    }

    protected categoryClass(tool: MountedTool): string {
        return this.parent.getToolCategoryClass(tool.categoryCode);
    }

    /** What the administrator is told for each reason a tool is left out, as composer texts of the parent. */
    private static readonly EXCLUSION_TITLES: { reason: MountedTool.ExclusionEnum, textId: string }[] = [
        { reason: "AGENT_CONFIGURATION", textId: "NodeExcludedByConfiguration" },
        { reason: "TOOL_SOURCE", textId: "NodeExcludedBySource" },
        { reason: "SYSTEM_SETTINGS", textId: "NodeExcludedBySystem" },
        { reason: "AGENT_SERVICE", textId: "NodeExcludedByService" }
    ];

    /** The tools left out, grouped by why, each with its source: the administrator knows where to act. */
    protected excludedGroups(mounted: AgentMountedTools): { reason: string, title: string, tools: MountedTool[] }[] {
        const excluded = this.sortedTools(mounted.excludedTools);
        const groups = AgentNodeComponent.EXCLUSION_TITLES.map(x => ({
            reason: x.reason as string, title: this.parent.text(x.textId), tools: excluded.filter(tool => tool.exclusion === x.reason)
        }));
        const untold = excluded.filter(tool => !tool.exclusion);
        if (untold.length) {
            groups.push({ reason: "UNKNOWN", title: this.parent.text("NodeExcludedUnknown"), tools: untold });
        }
        return groups.filter(group => group.tools.length > 0);
    }

    /** What the administrator is told of the tools replaced by the ones of a library: the name, who wins, who loses. */
    protected collisionsTooltip(mounted: AgentMountedTools): string {
        const collisions = (mounted.collisions || []).map(x => x.toolName + ": " + (x.libraryDescription || x.libraryTypeId)
            + " > " + (x.shadowedDescription || x.shadowedSourceId || x.shadowedLibraryTypeId));
        return [this.parent.text("NodeToolCollisionsTooltip"), ...collisions].join(" - ");
    }

    protected toolTooltip(tool: MountedTool): string {
        return [tool.name, tool.categoryDescription || tool.categoryCode, tool.description].filter(x => !!x).join(" - ");
    }

    private isInteractiveTarget(target: EventTarget | null): boolean {
        return target instanceof Element && !!target.closest("button, ng-diagram-port");
    }
}
