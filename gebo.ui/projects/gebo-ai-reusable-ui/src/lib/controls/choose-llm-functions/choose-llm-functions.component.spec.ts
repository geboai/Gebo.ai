/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { FunctionsLookupControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { of } from "rxjs";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { textOf, untranslated } from "../human-in-the-loop/human-in-the-loop-testing";
import { GeboAIChooseLLMFunctionscomponent } from "./choose-llm-functions.component";
import { GeboAIChooseLLMFunctionsModule } from "./choose-llm-functions.module";

describe("the chooser of the tools", () => {
    let fixture: ComponentFixture<GeboAIChooseLLMFunctionscomponent>;

    beforeEach(() => {
        const functions = jasmine.createSpyObj("functions", ["getAllFunctionsTree", "getAllLocalFunctionsTree"]);
        functions.getAllFunctionsTree.and.returnValue(of([{
            category: { code: "WEB_SERVICES", description: "Web services" }, toolsReference: [
                { name: "erp_getOrder", description: "Reads an order", confirmation: "NOT_NEEDED" },
                { name: "erp_createOrder", description: "Creates an order", confirmation: "AGENTS_WAIT" },
                { name: "erp_requestMovement", description: "Moves goods", confirmation: "ACTION_REQUEST" }]
        }]));
        TestBed.configureTestingModule({
            imports: [GeboAIChooseLLMFunctionsModule],
            providers: [{ provide: FunctionsLookupControllerService, useValue: functions }, { provide: GeboAITranslationService, useValue: untranslated() }]
        });
        fixture = TestBed.createComponent(GeboAIChooseLLMFunctionscomponent);
        fixture.componentRef.setInput("knowledgeBaseContext", true);
        fixture.detectChanges();
    });

    it("says which tools a person has to allow", () => {
        const said = (name: string) => textOf([...fixture.nativeElement.querySelectorAll("label") as NodeListOf<HTMLElement>].find(x => textOf(x).includes(name)));
        expect(said("erp_getOrder")).not.toContain("a person");
        expect(said("erp_createOrder")).toContain("a person allows each call, and who calls it waits");
        expect(said("erp_requestMovement")).toContain("each call is requested, and a person decides on it later");
    });
});
