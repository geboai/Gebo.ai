/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ComponentFixture, TestBed } from "@angular/core/testing";
import { FormGroup } from "@angular/forms";
import { By } from "@angular/platform-browser";
import { ConfluenceSystemsControllerService, UserControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { of } from "rxjs";
import { GeboAIConfluenceSystemFastComponent } from "../gebo-ai-atlassian-admin/gebo-ai-confluence-system-fast.component";
import { FastSystemEntity, GeboAIConfluenceSystemFastEntityFormComponent } from "./gebo-ai-fast-system-entity-forms.component";

describe("the fast setup form of a content system opened as an entity form", () => {
    let fixture: ComponentFixture<GeboAIConfluenceSystemFastEntityFormComponent>;

    beforeEach(() => {
        TestBed.configureTestingModule({
            declarations: [GeboAIConfluenceSystemFastEntityFormComponent, GeboAIConfluenceSystemFastComponent],
            providers: [
                { provide: GeboFormGroupsService, useValue: { addFormGroupMissingControls: () => of(undefined) } },
                { provide: ConfirmationService, useValue: {} },
                { provide: GeboUIActionRoutingService, useValue: {} },
                { provide: GeboUIOutputForwardingService, useValue: null },
                { provide: ConfluenceSystemsControllerService, useValue: {} },
                { provide: UserControllerService, useValue: { getCurrentUser: () => of({ username: "admin@gebo.test" }) } }
            ]
        });
        // the fields of the hosted form are drawn by controls of the whole application: what is
        // tried here is the form itself, its controls and what a choice asks for
        TestBed.overrideComponent(GeboAIConfluenceSystemFastComponent, { set: { template: "" } });
        fixture = TestBed.createComponent(GeboAIConfluenceSystemFastEntityFormComponent);
    });

    afterEach(() => {
        // the entity forms check their validity again and again while they are open
        clearTimeout((fixture.componentInstance as any).programmed);
        fixture.destroy();
    });

    /** Opens the form on the draft of an agent and gives the form the administrator then fills. */
    const openOn = async (draft: FastSystemEntity): Promise<FormGroup> => {
        fixture.componentRef.setInput("mode", "NEW");
        fixture.componentRef.setInput("draftedEntity", true);
        fixture.componentRef.setInput("entity", draft);
        fixture.detectChanges();
        // the draft is written once the hosted form set its own starting values
        await Promise.resolve();
        await Promise.resolve();
        fixture.detectChanges();
        const hosted: GeboAIConfluenceSystemFastComponent = fixture.debugElement.query(By.directive(GeboAIConfluenceSystemFastComponent)).componentInstance;
        return hosted.formGroup;
    };

    it("opens on the cloud Confluence when the draft says so, asking the token and not the password", async () => {
        const form = await openOn({ description: "Company wiki", baseUri: "https://acme.atlassian.net", confluenceVersion: "CLOUD" });

        expect(form.controls["description"].value).toBe("Company wiki");
        expect(form.controls["baseUri"].value).toBe("https://acme.atlassian.net");
        expect(form.controls["confluenceVersion"].value).toBe("CLOUD");
        expect(form.controls["token"].enabled).withContext("the cloud one signs in with an API token").toBeTrue();
        expect(form.controls["password"].disabled).toBeTrue();
        expect(form.controls["username"].value).withContext("the credentials stay the administrator's").toBe("admin@gebo.test");
        expect(form.controls["token"].value).toBeNull();
    });

    it("keeps what the form starts with for the fields the draft leaves out", async () => {
        const form = await openOn({ baseUri: "https://confluence.acme.example" });

        expect(form.controls["description"].value).toBe("Confluence system");
        expect(form.controls["baseUri"].value).toBe("https://confluence.acme.example");
        expect(form.controls["confluenceVersion"].value).toBe("ONPREMISE7X");
        expect(form.controls["password"].enabled).toBeTrue();
        expect(form.controls["token"].disabled).toBeTrue();
    });

    it("writes nothing for a field the form has no control of", async () => {
        const form = await openOn({ description: "Company wiki", region: "eu-south-1" });

        expect(form.controls["description"].value).toBe("Company wiki");
        expect(form.contains("region")).toBeFalse();
    });
});
