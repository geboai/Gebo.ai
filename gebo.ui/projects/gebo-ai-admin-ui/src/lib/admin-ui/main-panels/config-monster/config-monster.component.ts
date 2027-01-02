/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, computed, DestroyRef, effect, inject, OnInit, signal, untracked } from "@angular/core";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { ActivatedRoute } from "@angular/router";
import { ConfigMonsterPipelineInfo, GUserChatInfo } from "@gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAIDesktopDockService } from "@gebo.ai/reusable-ui";
import { GeboAIConfigMonsterDockService } from "./config-monster-dock.service";
import { GEBO_AI_CONFIG_MONSTER_PIPELINE_PARAM } from "./config-monster-menu";

/**
 * The page of the config monster: the assistants that help to configure the platform and
 * the conversations the administrator held with them. The conversations themselves are
 * in the dock the shell keeps over every page (GeboAIConfigMonsterDockComponent): this
 * page works on its state (GeboAIConfigMonsterDockService) and, when it is opened, brings
 * the dock out of its icon, a window in the foreground over this page. Routed to one assistant (ui/config-monster/<pipelineId>,
 * the menu's entries) it selects that assistant and lists its conversations only.
 */
@Component({
    selector: "gebo-ai-config-monster",
    templateUrl: "config-monster.component.html",
    styleUrl: "config-monster.component.scss",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIConfigMonsterModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIConfigMonsterComponent"), multi: false }]
})
export class GeboAIConfigMonsterComponent implements OnInit {
    protected readonly service = inject(GeboAIConfigMonsterDockService);
    private readonly desktopDock = inject(GeboAIDesktopDockService);
    private readonly route = inject(ActivatedRoute);
    private readonly destroyRef = inject(DestroyRef);

    /** The assistant the page is routed to; undefined on the page of every assistant. */
    protected readonly pipelineId = signal<string | undefined>(undefined);
    /** The route the page is on, counted: the dock is brought out of its icon once for each. */
    private readonly routed = signal<number>(0);
    private shownFor: number = 0;

    /** The assistant routed to, once the assistants are read; undefined when it is not one of them. */
    protected readonly routedPipeline = computed(() => {
        const pipelineId = this.pipelineId();
        return pipelineId ? this.service.pipelines()?.find(x => x.pipelineId === pipelineId) : undefined;
    });
    /** The conversations listed: the routed assistant's only, when routed to one. */
    protected readonly shownChats = computed(() => {
        const pipelineId = this.pipelineId();
        return pipelineId ? this.service.chats().filter(x => x.pipelineCode === pipelineId) : this.service.chats();
    });

    /** The room the dock covers at the right of this page while it is a window over it; none as an icon or maximized. */
    protected readonly windowRoom = computed(() => this.service.mode() === "open" ? this.desktopDock.width() + "px" : undefined);

    constructor() {
        // once the assistants are read, each route the page is opened on brings the dock out
        // of its icon, on the assistant routed to when it is one of them
        effect(() => {
            const routed = this.routed();
            const pipelines = this.service.pipelines();
            if (!routed || routed === this.shownFor || !pipelines?.length) return;
            const pipelineId = this.pipelineId();
            this.shownFor = routed;
            untracked(() => {
                if (pipelineId && !pipelines.some(x => x.pipelineId === pipelineId)) {
                    console.debug("[config-monster] the assistant " + pipelineId + " is not one of this installation");
                    return;
                }
                if (pipelineId) {
                    this.service.select(pipelineId);
                }
                this.showDock();
            });
        });
    }

    ngOnInit(): void {
        this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(params => {
            const pipelineId = params.get(GEBO_AI_CONFIG_MONSTER_PIPELINE_PARAM) ?? undefined;
            console.debug("[config-monster] page of " + (pipelineId ? "the assistant " + pipelineId : "every assistant"));
            this.pipelineId.set(pipelineId);
            this.routed.update(x => x + 1);
        });
        // the page may open before the shell made the dock (a reload): the administrator's
        // route was checked by its guard, the assistants are read all the same
        if (!this.service.start()) {
            this.service.loadChats();
        }
    }

    /** Opens a new conversation with the assistant, in the dock. */
    protected startChat(pipeline: ConfigMonsterPipelineInfo): void {
        this.service.startChat(pipeline);
        this.showDock();
    }

    /** Shows a conversation held before, in the dock. */
    protected openChat(chat: GUserChatInfo): void {
        this.service.openChat(chat);
        this.showDock();
    }

    /** A dock reduced to its icon opens as a window over this page; one already shown stays as it is. */
    private showDock(): void {
        if (this.service.mode() === "iconified") {
            this.service.setMode("open");
        }
    }
}
