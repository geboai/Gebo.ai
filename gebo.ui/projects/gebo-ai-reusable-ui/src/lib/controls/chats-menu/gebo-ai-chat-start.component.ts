/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { CommonModule } from "@angular/common";
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, Input, OnInit } from "@angular/core";
import { Router } from "@angular/router";
import { ChatUIOptions, GChatProfileConfiguration, GeboRagChatControllerService, GeboUserChatsControllerService, GUserChatInfo } from "@Gebo.ai/gebo-ai-rest-api";
import { MessageModule } from "@openng/optimus-ui/message";
import { Observable } from "rxjs";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { GeboAIFieldTranslationContainerModule } from "../field-translation-container/field-container.module";
import { GeboAIChatsListService } from "./gebo-ai-chats-list.service";

/** The pipeline of the free chat: no company knowledge base, external search and the user's files. */
export const GEBO_AI_OPEN_CHAT_PIPELINE = "open-chat";

/**
 * The two ways to start a chat: with the knowledge bases of a chat profile (the
 * profile is chosen in place when the user has more than one), and the free chat,
 * offered only when it is enabled and can run. A started chat is opened at once.
 */
@Component({
    selector: "gebo-ai-chat-start",
    templateUrl: "gebo-ai-chat-start.component.html",
    styleUrls: ["gebo-ai-chat-start.component.scss"],
    standalone: true,
    imports: [CommonModule, MessageModule, GeboAIFieldTranslationContainerModule],
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIChatsMenuModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIChatStartComponent"), multi: false }
    ]
})
export class GeboAIChatStartComponent implements OnInit {
    /** Laid out for the side menu (true) or for the chat page (false). */
    @Input() compact: boolean = false;

    protected profiles: GChatProfileConfiguration[] = [];
    protected uiOptions?: ChatUIOptions;
    /** Starts true, so the warning does not flash while the check runs. */
    protected llmsSetupDone: boolean = true;
    /** The list of the chat profiles is open (more than one profile). */
    protected profilesOpen: boolean = false;
    /** A chat is being started. */
    protected starting: boolean = false;

    constructor(private router: Router,
        private cd: ChangeDetectorRef,
        private userChatsService: GeboUserChatsControllerService,
        private ragChatService: GeboRagChatControllerService,
        private chatsList: GeboAIChatsListService) { }

    ngOnInit(): void {
        this.userChatsService.isMinimalLLMSSetupDone().subscribe({
            next: (done) => {
                this.llmsSetupDone = done === true;
                this.cd.markForCheck();
            }
        });
        this.userChatsService.getUIConfig().subscribe({
            next: (options) => {
                this.uiOptions = options;
                this.cd.markForCheck();
            }
        });
        this.ragChatService.getChatProfiles().subscribe({
            next: (profiles) => {
                this.profiles = profiles ?? [];
                console.debug("[chat-start] " + this.profiles.length + " chat profiles");
                this.cd.markForCheck();
            }
        });
    }

    /** The free chat is offered only when it is enabled and its network of agents can run. */
    protected get openChatShown(): boolean {
        return this.uiOptions?.enablePureModelChat === true && this.uiOptions?.openChatAvailable === true;
    }

    /** One profile starts its chat at once; with more, the list of the profiles opens. */
    protected startRagChat(): void {
        if (this.profiles.length > 1) {
            this.profilesOpen = !this.profilesOpen;
            return;
        }
        if (this.profiles.length === 1 && this.profiles[0].code) {
            this.startRagChatWith(this.profiles[0]);
        }
    }

    protected startRagChatWith(profile: GChatProfileConfiguration): void {
        if (!profile.code) return;
        console.debug("[chat-start] new chat with the knowledge bases of profile " + profile.code);
        this.open(this.userChatsService.createCleanChatByChatProfileCode(profile.code), "new chat with knowledge base");
    }

    protected startOpenChat(): void {
        console.debug("[chat-start] new free chat");
        this.open(this.userChatsService.createCleanChatByDefaultModel(GEBO_AI_OPEN_CHAT_PIPELINE), "new free chat");
    }

    private open(created: Observable<GUserChatInfo>, reason: string): void {
        this.starting = true;
        this.profilesOpen = false;
        created.subscribe({
            next: (chat) => {
                if (chat?.code) {
                    this.chatsList.changed(reason);
                    this.router.navigate(["/", "ui", "chat", chat.code, "load"]);
                }
            },
            error: (error) => {
                console.error("[chat-start] the chat was not started", error);
                this.starting = false;
                this.cd.markForCheck();
            },
            complete: () => {
                this.starting = false;
                this.cd.markForCheck();
            }
        });
    }
}
