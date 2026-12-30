/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { CommonModule } from "@angular/common";
import { ChangeDetectionStrategy, Component, DestroyRef, inject, Input, OnChanges, OnDestroy, OnInit, QueryList, signal, SimpleChanges, ViewChildren } from "@angular/core";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { NavigationEnd, Router } from "@angular/router";
import { ConfigMonsterPipelineInfo, GUserChatInfo, UserInfo } from "@gebo.ai/gebo-ai-rest-api";
import { ADMIN_ROLE, fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAIDesktopDockService, GeboAIFieldTranslationContainerModule, GeboAIReusableChatComponent, GeboAIReusableChatModule } from "@gebo.ai/reusable-ui";
import { ButtonModule } from "@openng/optimus-ui/button";
import { MessageModule } from "@openng/optimus-ui/message";
import { filter } from "rxjs";
import { GEBO_AI_CONFIG_MONSTER_DOCK_AREAS, GeboAIConfigMonsterDockService } from "./config-monster-dock.service";
import { GEBO_AI_CONFIG_MONSTER_PATH } from "./config-monster-menu";

/** The routes an answer may ask to show: pages of this application, by their path. */
const APPLICATION_ROUTE = /^ui(\/[A-Za-z0-9_\-]+)+$/;

/**
 * The dock of the config monster: the assistants that help to configure the platform,
 * kept by the shell over every page of the setup and administration areas
 * (GEBO_AI_DESKTOP_DOCK), so that the administrator has them at hand wherever they work
 * and a conversation goes on while they move between the pages.
 *
 * It shows in three ways, as the administrator chooses, remembered in the browser:
 * iconified, a button at the bottom right over the page, taking no room; open, a window
 * in the foreground over the page, which keeps all its room; maximized, in place of the page. One assistant is always selected,
 * the last used; each assistant keeps the conversation it showed last, in a chat control
 * of its own that stays alive however the dock shows.
 *
 * An answer that asks to show a page of the application (the chat's
 * userInterfaceNavigationAction) moves the application to it, the dock staying open
 * over the page.
 */
@Component({
    selector: "gebo-ai-config-monster-dock",
    templateUrl: "config-monster-dock.component.html",
    styleUrl: "config-monster-dock.component.scss",
    standalone: true,
    imports: [CommonModule, ButtonModule, MessageModule, GeboAIFieldTranslationContainerModule, GeboAIReusableChatModule],
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIConfigMonsterModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIConfigMonsterDockComponent"), multi: false }]
})
export class GeboAIConfigMonsterDockComponent implements OnInit, OnChanges, OnDestroy {
    /** The profile of the person signed in, given by the shell. */
    @Input() userInfo?: UserInfo;
    /** Phone width, given by the shell: the open dock takes the place of the page. */
    @Input() mobile: boolean = false;

    protected readonly service = inject(GeboAIConfigMonsterDockService);
    protected readonly dock = inject(GeboAIDesktopDockService);
    private readonly router = inject(Router);
    private readonly areas = inject(GEBO_AI_CONFIG_MONSTER_DOCK_AREAS);
    private readonly destroyRef = inject(DestroyRef);

    @ViewChildren(GeboAIReusableChatComponent) private chatControls?: QueryList<GeboAIReusableChatComponent>;

    /** The list of the assistants over the button of the iconified dock. */
    protected readonly groupShown = signal<boolean>(false);
    /** The list of the conversations held with the assistant selected. */
    protected readonly chatsShown = signal<boolean>(false);
    protected resizing: boolean = false;

    private administrator: boolean = false;
    private path?: string;
    private dragStartX: number = 0;
    private dragStartWidth: number = 0;

    ngOnInit(): void {
        this.router.events.pipe(filter(e => e instanceof NavigationEnd), takeUntilDestroyed(this.destroyRef))
            .subscribe(e => this.onNavigated((e as NavigationEnd).urlAfterRedirects));
        this.onNavigated(this.router.url);
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (changes["userInfo"]) {
            const administrator = !!this.userInfo?.roles?.find(role => role === ADMIN_ROLE);
            if (administrator !== this.administrator) {
                this.administrator = administrator;
                console.debug("[config-monster] the dock is " + (administrator ? "of an administrator" : "not shown: no administrator is signed in"));
                if (administrator) {
                    this.service.start();
                } else {
                    this.service.stop();
                }
            }
            this.atHand();
        }
    }

    ngOnDestroy(): void {
        // the person signed out: the next one reads their own assistants and conversations
        this.service.stop();
    }

    /** Whether a conversation is being answered: the iconified dock shows it. */
    protected get busy(): boolean {
        return !!this.chatControls?.some(chat => chat.chatStreaming === true);
    }

    /** Whether a conversation waits for the administrator (a form to open, a question): the iconified dock shows it. */
    protected get waiting(): boolean {
        return !!this.chatControls?.some(chat => !!chat.pendingSuspension);
    }

    protected get covering(): boolean {
        return this.service.mode() === "maximized" || (this.mobile && this.service.mode() === "open");
    }

    protected open(): void {
        this.groupShown.set(false);
        this.service.setMode("open");
        // what was answered while the dock was an icon is at the end of the conversation
        setTimeout(() => this.chatControls?.forEach(chat => chat.scrollToBottom()));
    }

    protected iconify(): void {
        this.chatsShown.set(false);
        this.service.setMode("iconified");
    }

    protected toggleMaximized(): void {
        this.service.setMode(this.service.mode() === "maximized" ? "open" : "maximized");
    }

    /** Chooses an assistant of the group: it becomes the one selected and the dock opens on it. */
    protected choose(pipeline: ConfigMonsterPipelineInfo): void {
        this.service.select(pipeline.pipelineId);
        this.chatsShown.set(false);
        this.open();
    }

    protected selectById(pipelineId: string): void {
        this.chatsShown.set(false);
        this.service.select(pipelineId);
    }

    protected newChat(): void {
        const pipeline = this.service.selectedPipeline();
        if (pipeline) {
            this.chatsShown.set(false);
            this.service.startChat(pipeline);
        }
    }

    protected openChat(chat: GUserChatInfo): void {
        this.chatsShown.set(false);
        this.service.openChat(chat);
    }

    protected onBranchedChat(chat: GUserChatInfo): void {
        this.service.openChat(chat);
        this.service.loadChats();
    }

    /**
     * An answer asks to show a page of the application: the application moves to it and
     * the dock stays open as a window over the page (iconified on a phone, where it would cover the page).
     * Only a route of this application is followed; the guards of the route decide, as for
     * any navigation, whether the person signed in may open it.
     */
    protected showPage(route: string): void {
        const path = (route ?? "").trim().replace(/^\/+/, "");
        if (!APPLICATION_ROUTE.test(path)) {
            console.warn("[config-monster] an answer asked to show what is not a page of the application: " + route);
            return;
        }
        console.debug("[config-monster] an answer shows the page " + path);
        if (this.mobile) {
            this.service.setMode("iconified");
        } else if (this.service.mode() !== "open") {
            this.service.setMode("open");
        }
        this.router.navigateByUrl("/" + path).then(
            done => console.debug("[config-monster] page " + path + (done === false ? " not opened" : " opened")),
            error => console.warn("[config-monster] the page " + path + " could not be opened", error));
    }

    protected startResize(event: PointerEvent): void {
        if (event.button !== 0) return;
        event.preventDefault();
        (event.currentTarget as HTMLElement).setPointerCapture(event.pointerId);
        this.dragStartX = event.clientX;
        this.dragStartWidth = this.dock.width();
        this.resizing = true;
    }

    /** The dock is on the right: dragging its left edge to the left widens it. */
    protected moveResize(event: PointerEvent): void {
        if (!this.resizing) return;
        const width = this.dragStartWidth + this.dragStartX - event.clientX;
        // a click on the edge, that moves nothing, chooses no width
        if (width !== this.dock.width()) {
            this.dock.setWidth(width);
        }
    }

    protected endResize(event: PointerEvent): void {
        if (!this.resizing) return;
        this.resizing = false;
        (event.currentTarget as HTMLElement).releasePointerCapture?.(event.pointerId);
        this.service.keepWidth();
    }

    /** The arrow keys move the edge of the open dock. */
    protected resizeByKey(event: KeyboardEvent): void {
        const step = event.key === "ArrowLeft" ? 24 : event.key === "ArrowRight" ? -24 : 0;
        if (step) {
            event.preventDefault();
            this.service.setWidth(this.dock.width() + step);
        }
    }

    /** A double click on the edge gives the open dock its default width back. */
    protected resetWidth(): void {
        this.service.resetWidth();
    }

    private onNavigated(url: string): void {
        const path = (url ?? "").split(/[?#]/)[0].replace(/^\/+/, "");
        const moved = this.path !== undefined && path !== this.path;
        this.path = path;
        this.atHand();
        if (moved) {
            // no assistant is offered until the models are configured: each page asks again
            this.service.refresh();
        }
        // a maximized dock is in place of the page: moving to another page shows that page,
        // the dock a window over it; the page of the config monster keeps it maximized
        if (moved && this.service.mode() === "maximized" && !this.within(path, GEBO_AI_CONFIG_MONSTER_PATH)) {
            this.service.setMode("open");
        }
    }

    /** The dock is at hand for an administrator in one of the areas it serves. */
    private atHand(): void {
        const path = this.path ?? "";
        this.service.atHand.set(this.administrator && this.areas.some(area => this.within(path, area)));
    }

    private within(path: string, area: string): boolean {
        return path === area || path.startsWith(area + "/");
    }
}
