/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { computed, effect, inject, Injectable, InjectionToken, signal } from "@angular/core";
import { ConfigMonsterControllerService, ConfigMonsterPipelineInfo, GUserChatInfo } from "@gebo.ai/gebo-ai-rest-api";
import { findMatchingTranlations, GeboAIDesktopDockService, GeboAITranslationService, UIExistingText } from "@gebo.ai/reusable-ui";
import { finalize } from "rxjs";
import { GEBO_AI_CONFIG_MONSTER_TEXTS_ENTITY, GEBO_AI_CONFIG_MONSTER_TEXTS_MODULE, geboAIConfigMonsterPipelineMenuItemId } from "./config-monster-menu";

/** How the dock of the config monster shows where it is at hand. */
export type GeboAIConfigMonsterDockMode = "iconified" | "open" | "maximized";

/**
 * The areas of the application the config monster is at hand in: the dock shows on the
 * routes starting with one of these paths. The default is the setup and administration
 * areas of the community application; an application with other areas provides its own.
 */
export const GEBO_AI_CONFIG_MONSTER_DOCK_AREAS = new InjectionToken<string[]>("GEBO_AI_CONFIG_MONSTER_DOCK_AREAS", {
    providedIn: "root",
    factory: () => ["ui/admin", "ui/setup", "ui/admin-setup", "ui/config-monster", "ui/human-in-the-loop-admin"]
});

/** Where the browser remembers the dock: the assistant selected, its conversations, how it shows. */
export const GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY = "gebo-ai-config-monster-dock";

interface Remembered {
    /** The assistant selected last. */
    pipelineId?: string;
    /** The conversation shown last with each assistant, by the assistant's id. */
    chats?: { [pipelineId: string]: string };
    mode?: GeboAIConfigMonsterDockMode;
    /** The width the administrator gave the open dock; none while it has the default one. */
    width?: number;
}

/** The fixed default width of the earlier versions, which remembered it as if it were chosen. */
const FORMER_DEFAULT_WIDTH = 480;

/**
 * The state of the config monster, one for the application: the assistants that help to
 * configure the platform, the one selected (one always is, the last used, remembered in
 * this browser), the conversation shown with each, and how the dock that holds them
 * shows (GeboAIConfigMonsterDockComponent, kept by the shell over every page). The
 * page of the config monster and the dock work on this same state: there is one
 * conversation control for each assistant, in the dock.
 */
@Injectable({ providedIn: "root" })
export class GeboAIConfigMonsterDockService {
    private readonly service = inject(ConfigMonsterControllerService);
    private readonly dock = inject(GeboAIDesktopDockService);
    private readonly translations = inject(GeboAITranslationService);

    /** The assistants to choose from; undefined until they are read. */
    readonly pipelines = signal<ConfigMonsterPipelineInfo[] | undefined>(undefined);
    /** The conversations of the person signed in with the assistants. */
    readonly chats = signal<GUserChatInfo[]>([]);
    /** The assistant selected: its conversation is the one shown. */
    readonly selectedPipelineId = signal<string | undefined>(undefined);
    /** The conversation shown with each assistant, by the assistant's id: each keeps its own control alive. */
    readonly currentChats = signal<{ [pipelineId: string]: GUserChatInfo }>({});
    readonly opening = signal<boolean>(false);
    readonly failed = signal<boolean>(false);
    /** How the dock shows where it is at hand. */
    readonly mode = signal<GeboAIConfigMonsterDockMode>("iconified");
    /** Whether the dock is at hand now: an administrator, in an area it serves. */
    readonly atHand = signal<boolean>(false);

    readonly selectedPipeline = computed(() => {
        const pipelineId = this.selectedPipelineId();
        return pipelineId ? this.pipelines()?.find(x => x.pipelineId === pipelineId) : undefined;
    });
    /** The conversation shown: the one of the assistant selected. */
    readonly currentChat = computed(() => {
        const pipelineId = this.selectedPipelineId();
        return pipelineId ? this.currentChats()[pipelineId] : undefined;
    });
    /** The conversations held with the assistant selected. */
    readonly selectedChats = computed(() => {
        const pipelineId = this.selectedPipelineId();
        return pipelineId ? this.chats().filter(x => x.pipelineCode === pipelineId) : [];
    });
    /** The conversations with a control of their own, the assistant of each. */
    readonly heldChats = computed(() => Object.entries(this.currentChats()).map(([pipelineId, chat]) => ({ pipelineId, chat })));

    /** The texts of the assistants in the language of the interface, by their text key; the ones not translated are not here. */
    private readonly translated = signal<{ [key: string]: string }>({});

    private started = false;
    private reading = false;
    private remembered: Remembered = {};

    constructor() {
        // the shell lays the dock out: hidden where it is not at hand or there is no assistant
        effect(() => {
            const shown = this.atHand() && !!this.pipelines()?.length;
            this.dock.mode.set(shown ? this.mode() : "hidden");
        });
        // the titles and the subtitles in the language of the interface, again at each change of it
        effect(onCleanup => {
            const texts = (this.pipelines() ?? []).flatMap(pipeline => this.textsOf(pipeline));
            if (!texts.length) {
                this.translated.set({});
                return;
            }
            const subscription = this.translations.translateOnActualLanguage(texts).subscribe(resources => {
                const found = resources ? findMatchingTranlations(texts, resources) ?? [] : [];
                console.debug("[config-monster] " + found.length + " of " + texts.length + " texts of the assistants translated");
                this.translated.set(Object.fromEntries(found.filter(x => !!x.translation)
                    .map(x => [this.textKey(x.componentId!, x.fieldId), x.translation!])));
            });
            onCleanup(() => subscription.unsubscribe());
        });
    }

    /**
     * Reads the assistants and the conversations of the administrator signed in, once per login.
     *
     * @returns true when they are read now, false when they were already
     */
    start(): boolean {
        if (this.started) return false;
        this.started = true;
        this.remembered = this.read();
        if (this.remembered.width && this.remembered.width !== FORMER_DEFAULT_WIDTH) {
            console.debug("[config-monster] width " + this.remembered.width + "px given back from this browser");
            this.dock.setWidth(this.remembered.width);
        }
        // a dock left maximized comes back open: the page asked for is the one shown. The page
        // of the config monster, opened before this, already has it maximized
        if (this.mode() !== "maximized") {
            this.mode.set(this.remembered.mode === "open" || this.remembered.mode === "maximized" ? "open" : "iconified");
        }
        console.debug("[config-monster] the dock starts " + this.mode() + ", last assistant " + (this.remembered.pipelineId ?? "none"));
        this.readPipelines();
        this.loadChats();
        return true;
    }

    /**
     * Reads the assistants again while none is offered: they come with the chat model they
     * run on, which the administrator may have configured since (the setup of the models).
     */
    refresh(): void {
        if (!this.started || this.reading || this.pipelines()?.length !== 0) return;
        this.readPipelines();
    }

    private readPipelines(): void {
        this.reading = true;
        this.service.getConfigMonsterPipelines().pipe(finalize(() => this.reading = false)).subscribe({
            next: (pipelines) => {
                console.debug("[config-monster] " + (pipelines?.length ?? 0) + " assistants offered");
                this.pipelines.set(pipelines ?? []);
                this.restore();
            },
            error: (error) => {
                this.pipelines.set([]);
                this.fail("the assistants could not be read", error);
            }
        });
    }

    /** Forgets the state of the person who signed out: the next login reads its own. */
    stop(): void {
        if (!this.started) return;
        this.started = false;
        this.pipelines.set(undefined);
        this.chats.set([]);
        this.selectedPipelineId.set(undefined);
        this.currentChats.set({});
        this.failed.set(false);
        this.atHand.set(false);
        this.mode.set("iconified");
        console.debug("[config-monster] the dock stops");
    }

    /** Selects the assistant: its conversation, the last shown with it, is the one shown. */
    select(pipelineId: string): void {
        if (!pipelineId || pipelineId === this.selectedPipelineId()) return;
        console.debug("[config-monster] assistant " + pipelineId + " selected");
        this.selectedPipelineId.set(pipelineId);
        this.remember();
    }

    /** Opens a new conversation with the assistant, which becomes the one selected. */
    startChat(pipeline: ConfigMonsterPipelineInfo): void {
        if (this.opening()) return;
        this.opening.set(true);
        this.failed.set(false);
        this.service.createConfigMonsterChat(pipeline.pipelineId).pipe(finalize(() => this.opening.set(false))).subscribe({
            next: (chat) => {
                console.debug("[config-monster] conversation " + chat.code + " opened with " + pipeline.pipelineId);
                this.show(pipeline.pipelineId, chat);
                this.loadChats();
            },
            error: (error) => this.fail("no conversation could be opened with " + pipeline.pipelineId, error)
        });
    }

    /** Shows a conversation held before: its assistant becomes the one selected. */
    openChat(chat: GUserChatInfo): void {
        if (!chat.pipelineCode) return;
        this.show(chat.pipelineCode, chat);
    }

    /** Closes the conversation shown with the assistant, as when it is deleted. */
    closeChat(pipelineId: string): void {
        const chats = { ...this.currentChats() };
        delete chats[pipelineId];
        this.currentChats.set(chats);
        this.remember();
        this.loadChats();
    }

    loadChats(): void {
        this.service.getMyConfigMonsterChats().subscribe({
            next: (chats) => {
                this.chats.set(chats ?? []);
                this.restore();
            },
            error: (error) => this.fail("the conversations could not be read", error)
        });
    }

    /** How the dock shows from now on, remembered in this browser. */
    setMode(mode: GeboAIConfigMonsterDockMode): void {
        if (mode === this.mode()) return;
        console.debug("[config-monster] the dock is " + mode);
        this.mode.set(mode);
        this.remember();
    }

    /** The width of the open dock, remembered in this browser. */
    setWidth(width: number): void {
        this.dock.setWidth(width);
        this.keepWidth();
    }

    /** The open dock takes its default width back. */
    resetWidth(): void {
        this.dock.resetWidth();
        this.keepWidth();
    }

    /** Remembers in this browser the width the dock has now, none when it is the default one. */
    keepWidth(): void {
        console.debug("[config-monster] width " + (this.dock.chosenWidth() ?? "default") + " remembered in this browser");
        this.remember();
    }

    /** The title of the assistant a conversation is held with; undefined when it is no longer there. */
    titleOf(chat: GUserChatInfo): string | undefined {
        return this.title(this.pipelines()?.find(x => x.pipelineId === chat.pipelineCode));
    }

    /** The title of the assistant in the language of the interface, else as the backend gives it. */
    title(pipeline: ConfigMonsterPipelineInfo | undefined): string | undefined {
        return pipeline ? this.translated()[this.textKey(geboAIConfigMonsterPipelineMenuItemId(pipeline.pipelineId), "label")] ?? pipeline.title : undefined;
    }

    /** The subtitle of the assistant in the language of the interface, else as the backend gives it; undefined when it has none. */
    subtitle(pipeline: ConfigMonsterPipelineInfo | undefined): string | undefined {
        return pipeline ? this.translated()[this.textKey(geboAIConfigMonsterPipelineMenuItemId(pipeline.pipelineId), "subtitle")]
            ?? pipeline.subtitle : undefined;
    }

    private textKey(componentId: string, fieldId: string): string {
        return componentId + "/" + fieldId;
    }

    /** The texts of an assistant as they are written, with the ids they are translated by: those of its menu entry. */
    private textsOf(pipeline: ConfigMonsterPipelineInfo): UIExistingText[] {
        const text = (fieldId: string, written: string): UIExistingText => ({
            moduleId: GEBO_AI_CONFIG_MONSTER_TEXTS_MODULE, entityId: GEBO_AI_CONFIG_MONSTER_TEXTS_ENTITY,
            componentId: geboAIConfigMonsterPipelineMenuItemId(pipeline.pipelineId), fieldId, key: fieldId, text: written
        });
        const title = text("label", pipeline.title);
        return pipeline.subtitle ? [title, text("subtitle", pipeline.subtitle)] : [title];
    }

    private show(pipelineId: string, chat: GUserChatInfo): void {
        this.currentChats.set({ ...this.currentChats(), [pipelineId]: chat });
        this.selectedPipelineId.set(pipelineId);
        this.remember();
    }

    /**
     * Once the assistants and the conversations are read: one assistant is always selected,
     * the last used when it is still there, and each assistant shows the conversation it
     * showed last, when it is still one of the person signed in.
     */
    private restore(): void {
        const pipelines = this.pipelines();
        if (!pipelines?.length) return;
        if (!this.selectedPipelineId()) {
            const last = pipelines.find(x => x.pipelineId === this.remembered.pipelineId) ?? pipelines[0];
            this.selectedPipelineId.set(last.pipelineId);
        }
        const chats = this.chats();
        const current = { ...this.currentChats() };
        let changed = false;
        for (const [pipelineId, code] of Object.entries(this.remembered.chats ?? {})) {
            const chat = !current[pipelineId] ? chats.find(x => x.code === code && x.pipelineCode === pipelineId) : undefined;
            if (chat) {
                current[pipelineId] = chat;
                changed = true;
            }
        }
        if (changed) {
            this.currentChats.set(current);
        }
    }

    private remember(): void {
        const chats: { [pipelineId: string]: string } = {};
        for (const [pipelineId, chat] of Object.entries(this.currentChats())) {
            if (chat.code) chats[pipelineId] = chat.code;
        }
        this.remembered = { pipelineId: this.selectedPipelineId(), chats, mode: this.mode(), width: this.dock.chosenWidth() };
        try {
            localStorage.setItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY, JSON.stringify(this.remembered));
        } catch (e) {
            console.debug("[config-monster] the dock cannot be remembered in this browser", e);
        }
    }

    private read(): Remembered {
        try {
            const kept = JSON.parse(localStorage.getItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY) ?? "{}");
            return kept && typeof kept === "object" ? kept as Remembered : {};
        } catch (e) {
            console.debug("[config-monster] nothing remembered of the dock in this browser", e);
            return {};
        }
    }

    private fail(what: string, error: unknown): void {
        console.error("[config-monster] " + what, error);
        this.failed.set(true);
    }
}
