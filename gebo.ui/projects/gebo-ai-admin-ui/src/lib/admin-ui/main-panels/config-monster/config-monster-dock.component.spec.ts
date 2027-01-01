/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { CommonModule } from "@angular/common";
import { Component, EventEmitter, Input, NgModule, Output } from "@angular/core";
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { NavigationEnd, Router } from "@angular/router";
import { ConfigMonsterControllerService, GUserChatInfo, UserInfo } from "@gebo.ai/gebo-ai-rest-api";
import { GEBO_AI_CHAT_SCROLL_HOST_ATTRIBUTE, GeboAIDesktopDockService, GeboAIFieldTranslationContainerModule, GeboAITranslationService, UILanguageResources } from "@gebo.ai/reusable-ui";
import { ButtonModule } from "@openng/optimus-ui/button";
import { MessageModule } from "@openng/optimus-ui/message";
import { BehaviorSubject, of, Subject } from "rxjs";
import { GeboAIConfigMonsterDockComponent } from "./config-monster-dock.component";
import { GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY, GeboAIConfigMonsterDockService } from "./config-monster-dock.service";

/** Stands for the chat control, to read what the dock gives it. */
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
    @Output() userInterfaceNavigationAction = new EventEmitter<string>();
}

@NgModule({ declarations: [ChatControlStubComponent], exports: [ChatControlStubComponent] })
class ChatControlStubModule { }

describe("the config monster dock", () => {
    const administrator: UserInfo = { username: "admin@example.com", roles: ["ADMIN", "USER"] } as UserInfo;
    const user: UserInfo = { username: "user@example.com", roles: ["USER"] } as UserInfo;
    const held: GUserChatInfo = { code: "chat-1", description: "Models of the test", pipelineCode: "models" };
    const other: GUserChatInfo = { code: "chat-5", description: "Contents of the test", pipelineCode: "contents" };
    let service: jasmine.SpyObj<ConfigMonsterControllerService>;
    let fixture: ComponentFixture<GeboAIConfigMonsterDockComponent>;
    let router: { events: Subject<unknown>, url: string, navigateByUrl: jasmine.Spy };
    let state: GeboAIConfigMonsterDockService;
    let shell: GeboAIDesktopDockService;
    /** The texts of the language the interface is shown in; undefined until they are read. */
    let languages: BehaviorSubject<UILanguageResources | undefined>;

    beforeEach(() => {
        languages = new BehaviorSubject<UILanguageResources | undefined>(undefined);
        localStorage.removeItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY);
        router = { events: new Subject<unknown>(), url: "/ui/admin/llms", navigateByUrl: jasmine.createSpy("navigateByUrl").and.returnValue(Promise.resolve(true)) };
        service = jasmine.createSpyObj("service", ["getConfigMonsterPipelines", "getMyConfigMonsterChats", "createConfigMonsterChat"]);
        service.getConfigMonsterPipelines.and.returnValue(of([{ pipelineId: "models", title: "Set up the models" }, { pipelineId: "contents", title: "Connect the contents" }]) as any);
        service.getMyConfigMonsterChats.and.returnValue(of([held, other]) as any);
        service.createConfigMonsterChat.and.callFake(((pipelineId: string) => of({ code: "new-" + pipelineId, pipelineCode: pipelineId })) as any);
        TestBed.configureTestingModule({
            imports: [GeboAIConfigMonsterDockComponent],
            providers: [{ provide: ConfigMonsterControllerService, useValue: service }, { provide: Router, useValue: router }, {
                provide: GeboAITranslationService, useValue: {
                    languageChanges: new Subject<undefined>(), tryInit: async () => undefined, translateOnActualLanguage: () => languages
                }
            }]
        });
        TestBed.overrideComponent(GeboAIConfigMonsterDockComponent, {
            set: { imports: [CommonModule, ButtonModule, MessageModule, GeboAIFieldTranslationContainerModule, ChatControlStubModule] }
        });
        fixture = TestBed.createComponent(GeboAIConfigMonsterDockComponent);
        state = TestBed.inject(GeboAIConfigMonsterDockService);
        shell = TestBed.inject(GeboAIDesktopDockService);
    });

    afterEach(() => localStorage.removeItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY));

    const element = (): HTMLElement => fixture.nativeElement;
    /** The state of the dock reaches the shell in the cycle after the one that changed it. */
    const settle = (): void => {
        fixture.detectChanges();
        TestBed.tick();
        fixture.detectChanges();
    };
    const signIn = (who: UserInfo): void => {
        fixture.componentRef.setInput("userInfo", who);
        settle();
    };
    const moveTo = (url: string): void => {
        router.url = url;
        router.events.next(new NavigationEnd(1, url, url));
        settle();
    };
    const click = (selector: string): void => {
        element().querySelector<HTMLElement>(selector)!.click();
        settle();
    };
    const chatControls = (): ChatControlStubComponent[] =>
        fixture.debugElement.queryAll(x => x.name === "gebo-ai-reusable-chat-component").map(x => x.componentInstance);
    const remembered = (): any => JSON.parse(localStorage.getItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY) ?? "{}");

    it("is for the administrators: for anyone else nothing is read and nothing shows", () => {
        signIn(user);
        expect(service.getConfigMonsterPipelines).not.toHaveBeenCalled();
        expect(shell.mode()).toBe("hidden");
    });

    it("is at hand in the setup and administration areas, reduced to its icon, with an assistant selected", () => {
        signIn(administrator);
        expect(shell.mode()).toBe("iconified");
        expect(state.selectedPipelineId()).withContext("one is always selected: the first, when none was used").toBe("models");
        expect(element().querySelector("#ConfigMonsterDockOpen")?.getAttribute("title")).toBe("Set up the models");

        moveTo("/ui/setup/securitySetupGroup");
        expect(shell.mode()).toBe("iconified");
        moveTo("/ui/chat");
        expect(shell.mode()).withContext("the chats of the users are not its area").toBe("hidden");
        moveTo("/ui/admin/users-groups");
        expect(shell.mode()).toBe("iconified");
    });

    it("shows the title and the subtitle of the assistant as the backend gives them, in the language of the interface once it has them", () => {
        service.getConfigMonsterPipelines.and.returnValue(of([{ pipelineId: "models", title: "Set up the models", subtitle: "Say what you need." }]) as any);
        signIn(administrator);
        const title = () => element().querySelector(".gebo-ai-config-monster-dock__title")?.textContent;
        const subtitle = () => element().querySelector(".gebo-ai-config-monster-dock__assistant-subtitle")?.textContent;
        expect([title(), subtitle()]).toEqual(["Set up the models", "Say what you need."]);

        languages.next({ AppModule: { AppComponent: { configMonsterPipeline_models: { label: "Configura i modelli", subtitle: "Di' cosa ti serve." } } } });
        settle();
        expect([title(), subtitle()]).toEqual(["Configura i modelli", "Di' cosa ti serve."]);
        expect(element().querySelector("#ConfigMonsterDockOpen")?.getAttribute("title")).toBe("Configura i modelli");

        languages.next({ AppModule: { AppComponent: {} } });
        settle();
        expect([title(), subtitle()]).withContext("a language with no text of the assistant").toEqual(["Set up the models", "Say what you need."]);
    });

    it("shows no subtitle for an assistant that has none", () => {
        signIn(administrator);
        expect(element().querySelector(".gebo-ai-config-monster-dock__assistant-subtitle")).toBeNull();
    });

    it("opens as a window over the page, takes its place maximized, and goes back to its icon", () => {
        signIn(administrator);
        click("#ConfigMonsterDockOpen");
        expect(shell.mode()).toBe("open");
        click("#ConfigMonsterDockMaximize");
        expect(shell.mode()).toBe("maximized");
        click("#ConfigMonsterDockRestore");
        expect(shell.mode()).toBe("open");
        click("#ConfigMonsterDockIconify");
        expect(shell.mode()).toBe("iconified");
        expect(remembered().mode).toBe("iconified");
    });

    it("scrolls its conversations by itself: the page under it stays where the administrator left it", () => {
        signIn(administrator);
        click("#ConfigMonsterDockOpen");
        const body = element().querySelector(".gebo-ai-config-monster-dock__body")!;
        expect(body.hasAttribute(GEBO_AI_CHAT_SCROLL_HOST_ATTRIBUTE))
            .withContext("the chat control scrolls the element that declares itself its scroller, never the window").toBeTrue();
    });

    it("shows the group of the assistants over its icon and opens on the one chosen", () => {
        signIn(administrator);
        click("#ConfigMonsterDockGroup");
        expect(element().querySelectorAll(".gebo-ai-config-monster-dock__group-item").length).toBe(2);

        click(".gebo-ai-config-monster-dock__group-item[data-pipeline='contents']");

        expect(state.selectedPipelineId()).toBe("contents");
        expect(shell.mode()).toBe("open");
        expect(remembered().pipelineId).toBe("contents");
    });

    it("keeps the conversation of each assistant alive in a chat control of its own, whatever it shows", () => {
        signIn(administrator);
        click("#ConfigMonsterDockOpen");
        click("#ConfigMonsterDockNewChat");
        expect(service.createConfigMonsterChat).toHaveBeenCalledOnceWith("models");
        const first = chatControls()[0];
        expect(first.chatInfo?.code).toBe("new-models");
        expect(first.pipelineId).toBe("models");
        expect(first.ragsystem).withContext("the pipelines path of the chat").toBeTrue();
        expect(first.disableFilesBrowsers).withContext("no company's files").toBeTrue();
        expect(first.title).toBe("Set up the models");

        state.openChat(other);
        fixture.detectChanges();
        expect(chatControls().length).toBe(2);
        expect(chatControls()[0]).withContext("the conversation left is not made again").toBe(first);
        const shown = Array.from(element().querySelectorAll<HTMLElement>(".gebo-ai-config-monster-dock__conversation")).filter(x => !x.hidden);
        expect(shown.map(x => x.getAttribute("data-pipeline"))).toEqual(["contents"]);

        click("#ConfigMonsterDockIconify");
        moveTo("/ui/chat");
        expect(chatControls()[0]).withContext("iconified or out of its areas, the conversations stay").toBe(first);
        expect(chatControls().length).toBe(2);
    });

    it("comes back as it was left: the assistant, its conversation, how it showed", () => {
        localStorage.setItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY, JSON.stringify({ pipelineId: "contents", chats: { contents: "chat-5", models: "of-another-person" }, mode: "open", width: 600 }));
        signIn(administrator);
        expect(state.selectedPipelineId()).toBe("contents");
        expect(state.currentChat()).toEqual(other);
        expect(state.currentChats()["models"]).withContext("a conversation that is not of the person signed in").toBeUndefined();
        expect(shell.mode()).toBe("open");
        expect(shell.width()).toBe(600);
    });

    it("takes 30% of the window until the administrator gives it another width, which is remembered", () => {
        const share = Math.max(360, Math.round(window.innerWidth * 0.3));
        // the earlier versions remembered their fixed default as if it were chosen
        localStorage.setItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY, JSON.stringify({ mode: "iconified", width: 480 }));
        signIn(administrator);
        expect(shell.width()).toBe(share);
        click("#ConfigMonsterDockOpen");
        expect(remembered().width).withContext("the default is not a choice: it follows the window").toBeUndefined();

        const edge = element().querySelector<HTMLElement>("#ConfigMonsterDockResize")!;
        spyOn(edge, "setPointerCapture");
        spyOn(edge, "releasePointerCapture");
        const pointer = (type: string, clientX: number): void => {
            edge.dispatchEvent(new PointerEvent(type, { button: 0, clientX }));
        };
        pointer("pointerdown", 500);
        pointer("pointermove", 500);
        pointer("pointerup", 500);
        expect(remembered().width).withContext("a click on the edge moves nothing").toBeUndefined();

        pointer("pointerdown", 500);
        pointer("pointermove", 470);
        pointer("pointerup", 470);
        expect(shell.chosenWidth()).toBe(share + 30);
        expect(remembered().width).toBe(share + 30);

        click("#ConfigMonsterDockIconify");
        expect(remembered().width).withContext("kept whatever else is remembered").toBe(share + 30);
        click("#ConfigMonsterDockOpen");
        element().querySelector("#ConfigMonsterDockResize")!.dispatchEvent(new MouseEvent("dblclick"));
        expect(shell.width()).toBe(share);
        expect(remembered().width).toBeUndefined();
    });

    it("widens up to the room of the window, whatever the screen", () => {
        const inner = spyOnProperty(window, "innerWidth").and.returnValue(3200);
        window.dispatchEvent(new Event("resize"));
        signIn(administrator);
        expect(shell.width()).toBe(960);
        state.setWidth(2000);
        expect(shell.width()).toBe(2000);
        state.setWidth(9000);
        expect(shell.width()).withContext("all the window but its margins").toBe(3160);

        state.setWidth(2000);
        inner.and.returnValue(1200);
        window.dispatchEvent(new Event("resize"));
        expect(shell.width()).withContext("a narrower window shows it narrower").toBe(1160);
        expect(remembered().width).withContext("the width chosen is not lost").toBe(2000);
    });

    it("moves the application to the page an answer asks to show, staying open over it", () => {
        signIn(administrator);
        state.openChat(held);
        state.setMode("maximized");
        fixture.detectChanges();

        chatControls()[0].userInterfaceNavigationAction.emit("ui/admin/users-groups");
        TestBed.tick();

        expect(router.navigateByUrl).toHaveBeenCalledOnceWith("/ui/admin/users-groups");
        expect(shell.mode()).withContext("the page is shown, the dock a window over it").toBe("open");
    });

    it("follows only the routes of the application", () => {
        spyOn(console, "warn");
        signIn(administrator);
        state.openChat(held);
        fixture.detectChanges();
        for (const route of ["https://example.com/ui/admin", "//example.com", "ui/admin/../logout", "ui/admin?x=1", "javascript:alert(1)", ""]) {
            chatControls()[0].userInterfaceNavigationAction.emit(route);
        }
        expect(router.navigateByUrl).not.toHaveBeenCalled();
    });

    it("maximized, gives its place back to the page the administrator moves to", () => {
        signIn(administrator);
        state.setMode("maximized");
        moveTo("/ui/admin/logs");
        expect(shell.mode()).toBe("open");

        state.setMode("maximized");
        moveTo("/ui/config-monster/models");
        expect(shell.mode()).withContext("its own page keeps it maximized").toBe("maximized");
    });

    it("does not show while no assistant is offered, and shows once the models they run on are configured", () => {
        service.getConfigMonsterPipelines.and.returnValue(of([]) as any);
        signIn(administrator);
        expect(shell.mode()).withContext("no model is configured for the assistants yet: the shell shows no dock").toBe("hidden");

        service.getConfigMonsterPipelines.and.returnValue(of([{ pipelineId: "models", title: "Set up the models" }]) as any);
        moveTo("/ui/setup/aiModelsAgentsSetupGroup");

        expect(service.getConfigMonsterPipelines).withContext("asked again on the page the administrator moves to").toHaveBeenCalledTimes(2);
        expect(shell.mode()).toBe("iconified");
        expect(state.selectedPipelineId()).toBe("models");

        moveTo("/ui/admin/users-groups");
        expect(service.getConfigMonsterPipelines).withContext("once offered they are not asked again").toHaveBeenCalledTimes(2);
    });

    it("forgets the administrator who signs out", () => {
        signIn(administrator);
        state.openChat(held);
        fixture.destroy();
        TestBed.tick();
        expect(state.pipelines()).toBeUndefined();
        expect(state.currentChat()).toBeUndefined();
        expect(shell.mode()).toBe("hidden");
    });
});
