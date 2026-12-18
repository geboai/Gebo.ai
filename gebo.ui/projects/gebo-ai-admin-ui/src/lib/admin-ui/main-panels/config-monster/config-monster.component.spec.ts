/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { CommonModule } from "@angular/common";
import { Component, EventEmitter, Input, Output } from "@angular/core";
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { ConfigMonsterControllerService, GUserChatInfo } from "@Gebo.ai/gebo-ai-rest-api";
import { GeboAIFieldTranslationContainerModule, GeboAITranslationService } from "@Gebo.ai/reusable-ui";
import { ButtonModule } from "@openng/optimus-ui/button";
import { MessageModule } from "@openng/optimus-ui/message";
import { ActivatedRoute, convertToParamMap, ParamMap } from "@angular/router";
import { BehaviorSubject, of, Subject, throwError } from "rxjs";
import { GeboAIConfigMonsterComponent } from "./config-monster.component";

/** Stands for the chat control, to read what the panel gives it. */
@Component({ selector: "gebo-ai-reusable-chat-component", template: "", standalone: false })
class ChatControlStubComponent {
    @Input() ragsystem?: boolean;
    @Input() pipelineId?: string;
    @Input() readOnly?: boolean;
    @Input() chatInfo?: GUserChatInfo;
    @Input() disableFilesBrowsers?: boolean;
    @Input() chatWithExternalFiles?: boolean;
    @Input() title?: string;
    @Output() deleteChatAction = new EventEmitter<unknown>();
    @Output() updatedChatAction = new EventEmitter<unknown>();
    @Output() branchedChatAction = new EventEmitter<GUserChatInfo>();
}

describe("the config monster panel", () => {
    const held: GUserChatInfo = { code: "chat-1", description: "Models of the test", pipelineCode: "models" };
    const orphan: GUserChatInfo = { code: "chat-2", description: "Of one removed", pipelineCode: "gone" };
    let service: jasmine.SpyObj<ConfigMonsterControllerService>;
    let fixture: ComponentFixture<GeboAIConfigMonsterComponent>;
    let params: BehaviorSubject<ParamMap>;

    beforeEach(() => {
        params = new BehaviorSubject<ParamMap>(convertToParamMap({}));
        service = jasmine.createSpyObj("service", ["getConfigMonsterPipelines", "getMyConfigMonsterChats", "createConfigMonsterChat"]);
        service.getConfigMonsterPipelines.and.returnValue(of([{ pipelineId: "models", title: "Set up the models" }]) as any);
        service.getMyConfigMonsterChats.and.returnValue(of([held, orphan]) as any);
        service.createConfigMonsterChat.and.returnValue(of({ code: "chat-3", pipelineCode: "models" }) as any);
        TestBed.configureTestingModule({
            imports: [CommonModule, ButtonModule, MessageModule, GeboAIFieldTranslationContainerModule],
            declarations: [GeboAIConfigMonsterComponent, ChatControlStubComponent],
            providers: [{ provide: ConfigMonsterControllerService, useValue: service }, { provide: ActivatedRoute, useValue: { paramMap: params } }, {
                provide: GeboAITranslationService, useValue: {
                    languageChanges: new Subject<undefined>(), tryInit: async () => undefined, translateOnActualLanguage: () => of(undefined)
                }
            }]
        });
        fixture = TestBed.createComponent(GeboAIConfigMonsterComponent);
    });

    const element = (): HTMLElement => fixture.nativeElement;
    const chatControl = (): ChatControlStubComponent | undefined =>
        fixture.debugElement.query(x => x.name === "gebo-ai-reusable-chat-component")?.componentInstance;
    const click = (selector: string): void => {
        element().querySelector<HTMLElement>(selector)!.click();
        fixture.detectChanges();
    };

    it("routed to an assistant, offers a new conversation with it and lists its conversations only", () => {
        params.next(convertToParamMap({ pipelineId: "models" }));
        fixture.detectChanges();
        expect(element().textContent).toContain("Set up the models");
        expect(element().querySelector("[data-chat='chat-1']")).not.toBeNull();
        expect(element().querySelector("[data-chat='chat-2']")).withContext("held with another assistant").toBeNull();

        click("[data-pipeline='models'] button");

        expect(service.createConfigMonsterChat).toHaveBeenCalledOnceWith("models");
        expect(chatControl()?.pipelineId).toBe("models");
    });

    it("routed to an assistant that is not there, says so", () => {
        params.next(convertToParamMap({ pipelineId: "removed" }));
        fixture.detectChanges();
        expect(element().querySelector("#ConfigMonsterUnknown")).not.toBeNull();
        expect(element().querySelector("[data-pipeline]")).toBeNull();
    });

    it("offers the assistants by title and opens the chat locked to the one chosen", () => {
        fixture.detectChanges();
        expect(element().textContent).toContain("Set up the models");
        expect(chatControl()).toBeUndefined();

        click("[data-pipeline='models'] button");

        expect(service.createConfigMonsterChat).toHaveBeenCalledOnceWith("models");
        const chat = chatControl()!;
        expect(chat.chatInfo?.code).toBe("chat-3");
        expect(chat.pipelineId).toBe("models");
        expect(chat.ragsystem).withContext("the pipelines path of the chat").toBeTrue();
        expect(chat.disableFilesBrowsers).withContext("no company's files").toBeTrue();
        expect(chat.readOnly).toBeFalse();
        expect(chat.title).toBe("Set up the models");
    });

    it("opens a conversation again, each in a chat control of its own", () => {
        fixture.detectChanges();
        click("[data-chat='chat-1']");
        const first = chatControl();
        expect(first?.chatInfo).toEqual(held);

        first!.branchedChatAction.emit({ code: "chat-4", pipelineCode: "models" });
        fixture.detectChanges();

        expect(chatControl()).not.toBe(first);
        expect(chatControl()?.chatInfo?.code).toBe("chat-4");
    });

    it("lets the conversation of an assistant no longer there be read only", () => {
        fixture.detectChanges();
        click("[data-chat='chat-2']");
        expect(chatControl()?.readOnly).toBeTrue();
    });

    it("closes the conversation deleted and reads the list again", () => {
        fixture.detectChanges();
        click("[data-chat='chat-1']");
        service.getMyConfigMonsterChats.calls.reset();
        chatControl()!.deleteChatAction.emit();
        fixture.detectChanges();
        expect(chatControl()).toBeUndefined();
        expect(service.getMyConfigMonsterChats).toHaveBeenCalledTimes(1);
    });

    it("says when there is no assistant, and when a request fails", () => {
        service.getConfigMonsterPipelines.and.returnValue(of([]) as any);
        service.getMyConfigMonsterChats.and.returnValue(throwError(() => new Error("down")) as any);
        spyOn(console, "error");
        fixture.detectChanges();
        expect(element().querySelector("#ConfigMonsterNone")).not.toBeNull();
        expect(element().querySelector("#ConfigMonsterFailed")).not.toBeNull();
    });
});
