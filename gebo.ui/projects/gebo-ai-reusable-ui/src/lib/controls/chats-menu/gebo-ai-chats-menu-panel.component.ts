/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { CommonModule } from "@angular/common";
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnDestroy, OnInit } from "@angular/core";
import { NavigationEnd, Router, RouterModule } from "@angular/router";
import { GeboUserChatsControllerService, GUserChatInfo } from "@gebo.ai/gebo-ai-rest-api";
import { Subject, Subscription, debounceTime, filter, map, switchMap } from "rxjs";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { GeboAIFieldTranslationContainerModule } from "../field-translation-container/field-container.module";
import { GeboAIChatStartComponent } from "./gebo-ai-chat-start.component";
import { GeboAIChatsListService } from "./gebo-ai-chats-list.service";

/** One chat of the list, with the time it was last used as it is shown. */
interface GeboAIChatsMenuRow {
    code: string;
    title?: string;
    /** The last use, or the creation for the chats saved before the last use was kept. */
    lastUsed?: Date;
    shortTime: string;
    fullTime: string;
}

/** A request of a page of the list. */
interface GeboAIChatsMenuQuery {
    text: string;
    page: number;
    pageSize: number;
    append: boolean;
}

/** The chats asked to the server at a time. */
const GEBO_AI_CHATS_MENU_PAGE_SIZE = 20;

/**
 * The user's chats under the Chat entry of the side menu: the two ways to start a
 * chat, the search over the titles and the questions of the chats, and the chats the
 * last used first, a page at a time. The server sorts and searches; the list is read
 * again when a chat changes (GeboAIChatsListService) or a chat not listed is opened.
 */
@Component({
    selector: "gebo-ai-chats-menu-panel",
    templateUrl: "gebo-ai-chats-menu-panel.component.html",
    styleUrls: ["gebo-ai-chats-menu-panel.component.scss"],
    standalone: true,
    imports: [CommonModule, RouterModule, GeboAIFieldTranslationContainerModule, GeboAIChatStartComponent],
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIChatsMenuModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIChatsMenuPanelComponent"), multi: false }
    ]
})
export class GeboAIChatsMenuPanelComponent implements OnInit, OnDestroy {
    protected rows: GeboAIChatsMenuRow[] = [];
    protected total: number = 0;
    protected text: string = "";
    protected loading: boolean = false;
    /** The code of the chat open, from the address. */
    protected activeCode?: string;
    private readonly queries = new Subject<GeboAIChatsMenuQuery>();
    private readonly typed = new Subject<string>();
    private subscriptions: Subscription[] = [];

    constructor(private router: Router,
        private cd: ChangeDetectorRef,
        private userChatsService: GeboUserChatsControllerService,
        private chatsList: GeboAIChatsListService) { }

    ngOnInit(): void {
        this.activeCode = this.chatCodeOf(this.router.url);
        // a later query drops the answer of an earlier one still on its way
        this.subscriptions.push(this.queries.pipe(
            switchMap(query => this.userChatsService.searchMyChats(query.page, query.pageSize, query.text || undefined)
                .pipe(map(found => ({ query, found }))))
        ).subscribe({
            next: ({ query, found }) => {
                const content = (found?.content ?? []).filter(chat => !!chat.code).map(chat => this.rowOf(chat));
                // a page read after a change can hold chats already listed
                this.rows = query.append
                    ? this.rows.concat(content.filter(row => !this.rows.some(listed => listed.code === row.code)))
                    : content;
                this.total = found?.page?.totalElements ?? this.rows.length;
                console.debug("[chats-menu] " + (query.text ? "search" : "list") + " page " + query.page + ": "
                    + content.length + " chats, " + this.rows.length + " of " + this.total + " shown");
                this.loading = false;
                this.cd.markForCheck();
            },
            error: (error) => {
                console.error("[chats-menu] the chats were not read", error);
                this.loading = false;
                this.cd.markForCheck();
            }
        }));
        this.subscriptions.push(this.typed.pipe(debounceTime(300)).subscribe(text => {
            this.text = text;
            this.reload(false);
        }));
        this.subscriptions.push(this.chatsList.changes$.subscribe(() => this.reload(true)));
        this.subscriptions.push(this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(e => {
            this.activeCode = this.chatCodeOf((e as NavigationEnd).urlAfterRedirects);
            // a chat opened from elsewhere (a new one, a branch) joins the list
            if (this.activeCode && !this.text && !this.rows.some(r => r.code === this.activeCode)) {
                console.debug("[chats-menu] chat " + this.activeCode + " is not listed: reading the list again");
                this.reload(true);
            }
            this.cd.markForCheck();
        }));
        this.reload(false);
    }

    ngOnDestroy(): void {
        this.subscriptions.forEach(s => s.unsubscribe());
    }

    /** The code of the chat in a /ui/chat/:code/load address. */
    private chatCodeOf(url: string): string | undefined {
        const found = /\/ui\/chat\/([^/?#]+)\/load/.exec(url ?? "");
        return found ? decodeURIComponent(found[1]) : undefined;
    }

    /**
     * Reads the list again from its first page. Keeping what is shown reads as many
     * chats as are listed now, so a change does not shorten the list being scrolled.
     */
    private reload(keepShown: boolean): void {
        const pageSize = keepShown ? Math.max(GEBO_AI_CHATS_MENU_PAGE_SIZE, this.rows.length) : GEBO_AI_CHATS_MENU_PAGE_SIZE;
        this.loading = true;
        this.queries.next({ text: this.text.trim(), page: 0, pageSize, append: false });
    }

    protected onSearch(text: string): void {
        this.typed.next(text ?? "");
    }

    protected clearSearch(input: HTMLInputElement): void {
        input.value = "";
        this.text = "";
        this.reload(false);
        input.focus();
    }

    protected get more(): boolean {
        return this.rows.length < this.total;
    }

    protected showMore(): void {
        // the page after the chats listed; a page read again after a change is filtered out
        const page = Math.floor(this.rows.length / GEBO_AI_CHATS_MENU_PAGE_SIZE);
        this.loading = true;
        this.queries.next({ text: this.text.trim(), page, pageSize: GEBO_AI_CHATS_MENU_PAGE_SIZE, append: true });
    }

    private rowOf(chat: GUserChatInfo): GeboAIChatsMenuRow {
        const when = chat.lastInteractionDateTime ?? chat.dateCreated;
        const lastUsed = when ? new Date(when) : undefined;
        return {
            code: chat.code!,
            title: chat.description,
            lastUsed,
            shortTime: this.shortTime(lastUsed),
            fullTime: lastUsed ? lastUsed.toLocaleString() : ""
        };
    }

    /** The time of today, the day of this year, the date of an older year: in the browser's language. */
    private shortTime(date?: Date): string {
        if (!date || isNaN(date.getTime())) return "";
        const now = new Date();
        if (date.toDateString() === now.toDateString()) {
            return date.toLocaleTimeString(undefined, { hour: "2-digit", minute: "2-digit" });
        }
        if (date.getFullYear() === now.getFullYear()) {
            return date.toLocaleDateString(undefined, { day: "numeric", month: "short" });
        }
        return date.toLocaleDateString(undefined, { day: "numeric", month: "short", year: "numeric" });
    }
}
