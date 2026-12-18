/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */




import { ChangeDetectorRef, Component, Inject, OnDestroy, OnInit, Optional, ChangeDetectionStrategy } from "@angular/core";
import { ChatUIOptions, GeboUserChatsControllerService, GUserChatInfo } from "@Gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GEBO_AI_OPEN_CHAT_PIPELINE, UI_COMPANY_FILES_NOT_SELECTABLE } from "@Gebo.ai/reusable-ui";
import { ActivatedRoute, Router } from "@angular/router";
import { Subscription } from "rxjs";

/**
 * Re-exported from @Gebo.ai/reusable-ui, where the token now lives so that the office
 * assistant (used by the office plugins, which never load this library) can read it
 * too. Kept exported here for the hosts that already import it from @Gebo.ai/chat-ui.
 */
export { UI_COMPANY_FILES_NOT_SELECTABLE };

/**
 * The chat page: the chat its address names (/ui/chat/:id/load), or a chat started
 * by its address (/ui/chat/:chatProfile/newRagChat, /ui/chat/:modelCode/newChat).
 * With no chat it offers the ways to start one. The user's chats are listed under
 * the Chat entry of the side menu (gebo-ai-chats-menu-panel), not on this page.
 */
@Component({
    selector: "gebo-ai-chat-section-component",
    templateUrl: "gebo-ai-rag-chat-section.component.html",
    styleUrl: "gebo-ai-rag-chat-section.component.scss",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAiChatModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAiChatSectionComponent") }]
})
export class GeboAiChatSectionComponent implements OnInit, OnDestroy {

    /** Flag indicating if a RAG chat is currently open */
    protected openRagChat: boolean = false;
    /** Flag indicating if a regular chat is currently open */
    protected openChat: boolean = false;
    /** Flag indicating if an open-chat (no company-KB RAG) chat is currently open */
    protected openOpenChat: boolean = false;
    /** Pipeline code of the open-chat pipeline (no internal-KB RAG; external search + files). */
    protected readonly OPEN_CHAT_PIPELINE: string = GEBO_AI_OPEN_CHAT_PIPELINE;
    /** Stores the currently active chat information */
    protected currentChat: GUserChatInfo = {};
    /** The chat of the address is being read or started. */
    protected chatDataLoading: boolean = false;
    protected chatUIOptions?: ChatUIOptions;
    protected id?: string;
    /** Value passed to the chat control as [disableFilesBrowsers], derived from UI_COMPANY_FILES_NOT_SELECTABLE. */
    protected disableFilesBrowsers: boolean = false;
    private paramsSubscription?: Subscription;

    constructor(
        private cd: ChangeDetectorRef,
        private actualRouting: ActivatedRoute,
        private router: Router,
        private geboUserChatsControllerService: GeboUserChatsControllerService,
        @Optional() @Inject(UI_COMPANY_FILES_NOT_SELECTABLE) companyFilesNotSelectable?: boolean) {
        this.disableFilesBrowsers = companyFilesNotSelectable === true;
    }

    /** No chat is open: the page offers the ways to start one. */
    protected get noChatOpen(): boolean {
        return !this.openRagChat && !this.openChat && !this.openOpenChat;
    }

    /**
     * Opens the RAG chat interface and hides other chat views
     */
    protected doOpenRagChat(): void {
        this.openRagChat = true;
        this.openChat = false;
        this.openOpenChat = false;
    }

    /**
     * Opens the open-chat interface and hides other chat views
     */
    protected doOpenOpenChat(): void {
        this.openOpenChat = true;
        this.openRagChat = false;
        this.openChat = false;
    }

    /**
     * Opens the regular chat interface and hides other chat views
     */
    protected doOpenChat(): void {
        this.openChat = true;
        this.openRagChat = false;
        this.openOpenChat = false;
    }

    protected routeToChat(chat: GUserChatInfo): void {
        if (chat.code) {
            const route: string[] = ["/", "ui", "chat", chat.code, "load"];
            this.router.navigate(route).then(ok => console.debug('[chat-page] opened chat ' + chat.code + ': ' + ok)).catch(err => console.error('[chat-page] navigation error', err));
        }
    }

    /**
     * Opens the chat just branched from one of the current chat's answers
     */
    protected onBranchedChat(chatInfo: GUserChatInfo) {
        this.routeToChat(chatInfo);
    }

    /**
     * The chat open was deleted: the page goes back to the start of a chat
     * (the chat control already told the chats list).
     */
    protected onDeletedChat(): void {
        console.debug('[chat-page] chat ' + this.currentChat?.code + ' deleted');
        this.currentChat = {};
        this.openChat = false;
        this.openRagChat = false;
        this.openOpenChat = false;
        this.router.navigate(["/", "ui", "chat"]);
    }

    /**
     * Reads the chat of the address, or starts the chat the address asks for.
     */
    ngOnInit(): void {
        this.geboUserChatsControllerService.getUIConfig().subscribe({
            next: (options) => {
                this.chatUIOptions = options;
                this.cd.markForCheck();
            }
        });
        this.paramsSubscription = this.actualRouting.params.subscribe({
            next: (params) => {
                this.id = params["id"];
                if (this.id) {
                    this.chatDataLoading = true;
                    this.geboUserChatsControllerService.getChatInfosByCode(this.id).subscribe({
                        next: (chatInfo: GUserChatInfo) => {

                            this.activateChat(chatInfo);
                        },
                        error: () => {
                            this.chatDataLoading = false;
                        },
                        complete: () => {
                            this.chatDataLoading = false;
                        }
                    });
                }
                if (params["chatProfile"]) {
                    const chatProfileCode = params["chatProfile"];
                    this.chatDataLoading = true;

                    this.geboUserChatsControllerService.createCleanChatByChatProfileCode(chatProfileCode).subscribe({
                        next: (chatInfo: GUserChatInfo) => {

                            this.activateChat(chatInfo);
                        },
                        error: () => {
                            this.chatDataLoading = false;
                        },
                        complete: () => {
                            this.chatDataLoading = false;
                        }
                    });
                }
                if (params["modelCode"]) {
                    const modelCode = params["modelCode"];
                    this.chatDataLoading = true;
                    this.geboUserChatsControllerService.createCleanChatByModelCode(modelCode).subscribe({
                        next: (chatInfo: GUserChatInfo) => {

                            this.activateChat(chatInfo);
                        },
                        error: () => {
                            this.chatDataLoading = false;
                        },
                        complete: () => {
                            this.chatDataLoading = false;
                        }
                    });
                }
            }
        });

    }

    ngOnDestroy(): void {
        this.paramsSubscription?.unsubscribe();
    }

    /**
     * Sets the provided chat as the current chat and opens the appropriate interface
     * Opens RAG chat or regular chat based on the chat type
     * @param chat The chat information to activate
     */
    protected activateChat(chat: GUserChatInfo) {
        this.currentChat = chat;
        if (chat.pipelineCode === this.OPEN_CHAT_PIPELINE) {
            // A session pinned to the open-chat pipeline reopens in open-chat mode,
            // regardless of its ragChat flag.
            this.doOpenOpenChat();
        } else if (chat.ragChat === true) {
            this.doOpenRagChat();
        } else {
            this.doOpenChat();
        }
        console.debug('[chat-page] chat ' + chat.code + ' open');
    }
}
