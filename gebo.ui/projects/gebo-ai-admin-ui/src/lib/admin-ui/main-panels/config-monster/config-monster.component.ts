/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, computed, DestroyRef, inject, OnInit, signal } from "@angular/core";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { ActivatedRoute } from "@angular/router";
import { ConfigMonsterControllerService, ConfigMonsterPipelineInfo, GUserChatInfo } from "@gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@gebo.ai/reusable-ui";
import { finalize } from "rxjs";
import { GEBO_AI_CONFIG_MONSTER_PIPELINE_PARAM } from "./config-monster-menu";

/**
 * The config monster: the administrator chooses, by its title, one of the assistants
 * that help to configure the platform and talks to it in the chat control every chat
 * uses, locked to the pipeline of that assistant and with no way to the company's
 * files. The conversations listed here are the config monster's only, kept apart from
 * the chats of the user. Routed to one assistant (ui/config-monster/<pipelineId>, the menu's
 * entries) it shows that assistant and its conversations only.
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
    private readonly service = inject(ConfigMonsterControllerService);
    private readonly route = inject(ActivatedRoute);
    private readonly destroyRef = inject(DestroyRef);

    /** The assistant the page is routed to; undefined on the page of every assistant. */
    protected readonly pipelineId = signal<string | undefined>(undefined);

    /** The assistants to choose from; undefined until they are read. */
    protected readonly pipelines = signal<ConfigMonsterPipelineInfo[] | undefined>(undefined);
    protected readonly chats = signal<GUserChatInfo[]>([]);
    protected readonly currentChat = signal<GUserChatInfo | undefined>(undefined);
    protected readonly opening = signal<boolean>(false);
    protected readonly failed = signal<boolean>(false);
    /** The assistant routed to, once the assistants are read; undefined when it is not one of them. */
    protected readonly routedPipeline = computed(() => {
        const pipelineId = this.pipelineId();
        return pipelineId ? this.pipelines()?.find(x => x.pipelineId === pipelineId) : undefined;
    });
    /** The conversations listed: the routed assistant's only, when routed to one. */
    protected readonly shownChats = computed(() => {
        const pipelineId = this.pipelineId();
        return pipelineId ? this.chats().filter(x => x.pipelineCode === pipelineId) : this.chats();
    });

    ngOnInit(): void {
        this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe(params => {
            const pipelineId = params.get(GEBO_AI_CONFIG_MONSTER_PIPELINE_PARAM) ?? undefined;
            if (pipelineId === this.pipelineId()) return;
            console.debug("[config-monster] page of " + (pipelineId ? "the assistant " + pipelineId : "every assistant"));
            this.pipelineId.set(pipelineId);
            // another assistant: the conversation shown was held with the one left
            this.currentChat.set(undefined);
        });
        this.service.getConfigMonsterPipelines().subscribe({
            next: (pipelines) => this.pipelines.set(pipelines ?? []),
            error: (error) => this.fail("the assistants could not be read", error)
        });
        this.loadChats();
    }

    /** Opens a new conversation with the assistant. */
    protected startChat(pipeline: ConfigMonsterPipelineInfo): void {
        if (this.opening()) return;
        this.opening.set(true);
        this.failed.set(false);
        this.service.createConfigMonsterChat(pipeline.pipelineId).pipe(finalize(() => this.opening.set(false))).subscribe({
            next: (chat) => {
                console.debug("[config-monster] conversation " + chat.code + " opened with " + pipeline.pipelineId);
                this.currentChat.set(chat);
                this.loadChats();
            },
            error: (error) => this.fail("no conversation could be opened with " + pipeline.pipelineId, error)
        });
    }

    protected openChat(chat: GUserChatInfo): void {
        this.currentChat.set(chat);
    }

    protected closeChat(): void {
        this.currentChat.set(undefined);
        this.loadChats();
    }

    protected onBranchedChat(chat: GUserChatInfo): void {
        this.openChat(chat);
        this.loadChats();
    }

    protected loadChats(): void {
        this.service.getMyConfigMonsterChats().subscribe({
            next: (chats) => this.chats.set(chats ?? []),
            error: (error) => this.fail("the conversations could not be read", error)
        });
    }

    /** The title of the assistant a conversation is held with; undefined when it is no longer there. */
    protected titleOf(chat: GUserChatInfo): string | undefined {
        return this.pipelines()?.find(x => x.pipelineId === chat.pipelineCode)?.title;
    }

    private fail(what: string, error: unknown): void {
        console.error("[config-monster] " + what, error);
        this.failed.set(true);
    }
}
