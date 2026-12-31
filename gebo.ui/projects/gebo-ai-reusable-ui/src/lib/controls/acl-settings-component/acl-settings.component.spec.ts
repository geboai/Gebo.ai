/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { provideZonelessChangeDetection } from "@angular/core";
import { ComponentFixture, TestBed } from "@angular/core/testing";
import { FormControl, FormGroup } from "@angular/forms";
import { provideNoopAnimations } from "@angular/platform-browser/animations";
import { AclEntriesControllerService, UsersAdminControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { of } from "rxjs";
import { GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { GeboAIAclSettingsComponent } from "./acl-settings.component";
import { GeboAIAclSettingsModule } from "./acl-settings.module";

/** A record that follows its parent is given the same list as its own with one button. */
describe("the access list of a record under a parent", () => {
    let fixture: ComponentFixture<GeboAIAclSettingsComponent>;
    let form: FormGroup;
    let encode: jasmine.Spy;

    async function open(aliases: number[] | null, inherited: boolean, readonly: boolean = false): Promise<void> {
        encode = jasmine.createSpy("encodeAclEntries").and.returnValue(of([13, 16]));
        TestBed.configureTestingModule({
            imports: [GeboAIAclSettingsModule],
            providers: [provideZonelessChangeDetection(), provideNoopAnimations(),
            {
                provide: AclEntriesControllerService, useValue: {
                    encodeAclEntries: encode,
                    decodeAclAliases: () => of({
                        entries: [{ kind: "GROUP", name: "quality", grant: "READ" }, { kind: "GROUP", name: "office", grant: "READ" }],
                        unresolvedAliases: []
                    })
                }
            },
            { provide: UsersAdminControllerService, useValue: { getAllUsers: () => of([]), getAllGroups: () => of([]) } },
            {
                provide: GeboAITranslationService,
                useValue: { tryInit: () => Promise.resolve(), translateOnActualLanguage: () => of(undefined) }
            }]
        });
        form = new FormGroup({ aclAliases: new FormControl(aliases), aclInherited: new FormControl(inherited) });
        fixture = TestBed.createComponent(GeboAIAclSettingsComponent);
        fixture.componentRef.setInput("formGroup", form);
        fixture.componentRef.setInput("parentAclAliases", [13, 16]);
        fixture.componentRef.setInput("readonly", readonly);
        await settle();
    }

    async function settle(): Promise<void> {
        fixture.detectChanges();
        await fixture.whenStable();
        fixture.detectChanges();
    }

    const button = (id: string) => fixture.nativeElement.querySelector(`#${id} button`) as HTMLButtonElement | null;
    const readers = () => [...fixture.nativeElement.querySelectorAll("tbody tr")].map((x: any) => x.innerText.trim());

    afterEach(() => fixture.destroy());

    it("keeps the readers and stops following the parent", async () => {
        await open([13, 16], true);
        const before = readers();
        button("AclKeepAsOwnBtn")!.click();
        await settle();
        expect(form.value).toEqual({ aclAliases: [13, 16], aclInherited: false });
        expect(form.dirty).toBeTrue();
        expect(readers()).toEqual(before);
        expect(encode).not.toHaveBeenCalled();
        expect(button("AclKeepAsOwnBtn")).toBeNull();
        expect(button("AclAsTheParentBtn")).not.toBeNull();
    });

    it("follows the parent again with the other button", async () => {
        await open([13, 16], true);
        button("AclKeepAsOwnBtn")!.click();
        await settle();
        button("AclAsTheParentBtn")!.click();
        await settle();
        expect(form.value).toEqual({ aclAliases: [13, 16], aclInherited: true });
        expect(button("AclKeepAsOwnBtn")).not.toBeNull();
    });

    it("is not offered to a record that has its own list", async () => {
        await open([13], false);
        expect(button("AclKeepAsOwnBtn")).toBeNull();
    });

    it("cannot be pressed without a list to keep, or on a record only shown", async () => {
        await open(null, true);
        expect(button("AclKeepAsOwnBtn")!.disabled).toBeTrue();
        fixture.destroy();
        TestBed.resetTestingModule();
        await open([13, 16], true, true);
        expect(button("AclKeepAsOwnBtn")!.disabled).toBeTrue();
    });
});
