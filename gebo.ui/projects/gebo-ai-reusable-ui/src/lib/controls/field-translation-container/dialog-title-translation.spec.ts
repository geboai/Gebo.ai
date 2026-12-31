/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { Component, provideZonelessChangeDetection, signal } from "@angular/core";
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { provideNoopAnimations } from "@angular/platform-browser/animations";
import { ButtonModule } from "@openng/optimus-ui/button";
import { DialogModule } from "@openng/optimus-ui/dialog";
import { PanelModule } from "@openng/optimus-ui/panel";
import { ReplaySubject } from "rxjs";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { GeboAIFieldTranslationContainerModule } from "./field-container.module";
import { GeboAITranslationService } from "./gebo-translation.service";
import { UILanguageResources } from "./text-language-resources";

@Component({
    template: `
        <p-dialog id="ChooseDialog" gebo-ai-label header="Choose elements" [(visible)]="opened" [modal]="true">
            <span id="content">the folders</span>
        </p-dialog>
        <p-panel id="FoldersPanel" gebo-ai-label header="Folders"></p-panel>
        <p-button id="ChooseBtn" gebo-ai-label label="Choose"></p-button>`,
    imports: [DialogModule, PanelModule, ButtonModule, GeboAIFieldTranslationContainerModule],
    providers: [{ provide: GEBO_AI_MODULE, useValue: "TestModule" },
    { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("Test") }]
})
class TranslatedDialogComponent {
    readonly opened = signal(false);
}

function resources(dialog: string, panel: string, button: string): UILanguageResources {
    return {
        TestModule: {
            Test: { ChooseDialog: { label: dialog }, FoldersPanel: { label: panel }, ChooseBtn: { label: button } }
        }
    };
}

/** The title of a dialog is a signal of the UI library: the translation is its value, never in its place. */
describe("the translated title of a dialog", () => {
    let languages: ReplaySubject<UILanguageResources | undefined>;
    let fixture: ComponentFixture<TranslatedDialogComponent>;

    beforeEach(() => {
        languages = new ReplaySubject(1);
        TestBed.configureTestingModule({
            imports: [TranslatedDialogComponent],
            providers: [provideZonelessChangeDetection(), provideNoopAnimations(), {
                provide: GeboAITranslationService,
                useValue: { tryInit: () => Promise.resolve(), translateOnActualLanguage: () => languages }
            }]
        });
        fixture = TestBed.createComponent(TranslatedDialogComponent);
    });

    afterEach(() => fixture.destroy());

    async function open(): Promise<void> {
        fixture.componentInstance.opened.set(true);
        await fixture.whenStable();
        fixture.detectChanges();
        // the dialog renders its content one round after it is made visible
        await fixture.whenStable();
        fixture.detectChanges();
    }

    const title = () => document.querySelector(".p-dialog-title")?.textContent?.trim();
    const content = () => document.querySelector(".p-dialog #content")?.textContent;

    it("opens with its translated title when a language is chosen", async () => {
        languages.next(resources("Scegli gli elementi", "Cartelle", "Scegli"));
        fixture.detectChanges();
        await open();
        expect(title()).toBe("Scegli gli elementi");
        expect(content()).toBe("the folders");
    });

    it("opens with its own title when no translation is there", async () => {
        languages.next(undefined);
        fixture.detectChanges();
        await open();
        expect(title()).toBe("Choose elements");
        expect(content()).toBe("the folders");
    });

    it("changes its title when the language changes while it is open", async () => {
        languages.next(resources("Scegli gli elementi", "Cartelle", "Scegli"));
        fixture.detectChanges();
        await open();
        languages.next(resources("Elemente auswählen", "Ordner", "Auswählen"));
        await fixture.whenStable();
        fixture.detectChanges();
        expect(title()).toBe("Elemente auswählen");
        expect(content()).toBe("the folders");
    });

    it("leaves the texts that are no signals translated as before", async () => {
        languages.next(resources("Scegli gli elementi", "Cartelle", "Scegli"));
        fixture.detectChanges();
        await fixture.whenStable();
        fixture.detectChanges();
        expect(fixture.nativeElement.querySelector("p-panel").textContent).toContain("Cartelle");
        expect(fixture.nativeElement.querySelector("p-button").textContent).toContain("Scegli");
    });
});
