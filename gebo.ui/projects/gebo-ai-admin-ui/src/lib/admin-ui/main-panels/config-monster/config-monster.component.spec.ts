/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { CommonModule } from "@angular/common";
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { ConfigMonsterControllerService, GUserChatInfo } from "@gebo.ai/gebo-ai-rest-api";
import { GeboAIDesktopDockService, GeboAIFieldTranslationContainerModule, GeboAITranslationService } from "@gebo.ai/reusable-ui";
import { ButtonModule } from "@openng/optimus-ui/button";
import { MessageModule } from "@openng/optimus-ui/message";
import { ActivatedRoute, convertToParamMap, ParamMap } from "@angular/router";
import { BehaviorSubject, of, Subject, throwError } from "rxjs";
import { GeboAIConfigMonsterComponent } from "./config-monster.component";
import { GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY, GeboAIConfigMonsterDockService } from "./config-monster-dock.service";

describe("the config monster page", () => {
    const held: GUserChatInfo = { code: "chat-1", description: "Models of the test", pipelineCode: "models" };
    const orphan: GUserChatInfo = { code: "chat-2", description: "Of one removed", pipelineCode: "gone" };
    let service: jasmine.SpyObj<ConfigMonsterControllerService>;
    let fixture: ComponentFixture<GeboAIConfigMonsterComponent>;
    let params: BehaviorSubject<ParamMap>;
    let dock: GeboAIConfigMonsterDockService;

    beforeEach(() => {
        localStorage.removeItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY);
        params = new BehaviorSubject<ParamMap>(convertToParamMap({}));
        service = jasmine.createSpyObj("service", ["getConfigMonsterPipelines", "getMyConfigMonsterChats", "createConfigMonsterChat"]);
        service.getConfigMonsterPipelines.and.returnValue(of([{ pipelineId: "models", title: "Set up the models" }]) as any);
        service.getMyConfigMonsterChats.and.returnValue(of([held, orphan]) as any);
        service.createConfigMonsterChat.and.returnValue(of({ code: "chat-3", pipelineCode: "models" }) as any);
        TestBed.configureTestingModule({
            imports: [CommonModule, ButtonModule, MessageModule, GeboAIFieldTranslationContainerModule],
            declarations: [GeboAIConfigMonsterComponent],
            providers: [{ provide: ConfigMonsterControllerService, useValue: service }, { provide: ActivatedRoute, useValue: { paramMap: params } }, {
                provide: GeboAITranslationService, useValue: {
                    languageChanges: new Subject<undefined>(), tryInit: async () => undefined, translateOnActualLanguage: () => of(undefined)
                }
            }]
        });
        fixture = TestBed.createComponent(GeboAIConfigMonsterComponent);
        dock = TestBed.inject(GeboAIConfigMonsterDockService);
    });

    afterEach(() => localStorage.removeItem(GEBO_AI_CONFIG_MONSTER_DOCK_STORAGE_KEY));

    const element = (): HTMLElement => fixture.nativeElement;
    const click = (selector: string): void => {
        element().querySelector<HTMLElement>(selector)!.click();
        fixture.detectChanges();
    };

    it("holds no conversation of its own: they are in the dock", () => {
        fixture.detectChanges();
        click("[data-chat='chat-1']");
        expect(fixture.debugElement.query(x => x.name === "gebo-ai-reusable-chat-component")).toBeNull();
    });

    it("routed to an assistant, selects it, brings the dock out of its icon as a window and lists its conversations only", () => {
        params.next(convertToParamMap({ pipelineId: "models" }));
        fixture.detectChanges();
        expect(element().textContent).toContain("Set up the models");
        expect(element().querySelector("[data-chat='chat-1']")).not.toBeNull();
        expect(element().querySelector("[data-chat='chat-2']")).withContext("held with another assistant").toBeNull();
        expect(dock.selectedPipelineId()).toBe("models");
        expect(dock.mode()).withContext("a window over the page, which keeps its room").toBe("open");

        click("[data-pipeline='models'] button");

        expect(service.createConfigMonsterChat).toHaveBeenCalledOnceWith("models");
        expect(dock.currentChat()?.code).toBe("chat-3");
    });

    it("routed to an assistant that is not there, says so and leaves the dock as it is", () => {
        params.next(convertToParamMap({ pipelineId: "removed" }));
        fixture.detectChanges();
        expect(element().querySelector("#ConfigMonsterUnknown")).not.toBeNull();
        expect(element().querySelector("[data-pipeline]")).toBeNull();
        expect(dock.mode()).toBe("iconified");
        expect(dock.selectedPipelineId()).withContext("one is always selected").toBe("models");
    });

    it("offers the assistants by title and opens a conversation with the one chosen, in the dock", () => {
        fixture.detectChanges();
        expect(element().textContent).toContain("Set up the models");
        expect(dock.currentChat()).toBeUndefined();

        click("[data-pipeline='models'] button");

        expect(service.createConfigMonsterChat).toHaveBeenCalledOnceWith("models");
        expect(dock.currentChat()?.code).toBe("chat-3");
        expect(dock.selectedPipeline()?.title).toBe("Set up the models");
    });

    it("opens a conversation held before in the dock, which shows when it was reduced to its icon", () => {
        fixture.detectChanges();
        dock.setMode("iconified");

        click("[data-chat='chat-1']");

        expect(dock.currentChat()).toEqual(held);
        expect(dock.mode()).toBe("open");
        expect(TestBed.inject(GeboAIDesktopDockService).mode()).withContext("where the dock is not at hand the shell hides it").toBe("hidden");
    });

    it("takes all the width of the page, its texts ending before the dock only while it is a window", () => {
        element().style.cssText = "display: block; width: 1600px";
        TestBed.inject(GeboAIDesktopDockService).chosenWidth.set(400);
        fixture.detectChanges();
        const rows = () => element().querySelector<HTMLElement>("[data-chat='chat-1']")!;
        const clear = () => parseFloat(getComputedStyle(rows()).paddingInlineEnd);

        dock.setMode("open");
        fixture.detectChanges();
        expect(rows().offsetWidth).toBeGreaterThan(1500);
        expect(clear()).toBe(Math.min(TestBed.inject(GeboAIDesktopDockService).width(), 800));

        for (const mode of ["iconified", "maximized"] as const) {
            dock.setMode(mode);
            fixture.detectChanges();
            expect(rows().offsetWidth).withContext(mode).toBeGreaterThan(1500);
            expect(clear()).withContext(mode).toBeLessThan(20);
        }
    });

    it("opens the conversation of an assistant no longer there, which the dock lets read only", () => {
        fixture.detectChanges();
        click("[data-chat='chat-2']");
        expect(dock.currentChat()).toEqual(orphan);
        expect(dock.selectedPipeline()).toBeUndefined();
        expect(dock.titleOf(orphan)).toBeUndefined();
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
