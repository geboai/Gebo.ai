/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { NO_ERRORS_SCHEMA } from "@angular/core";
import { ComponentFixture, fakeAsync, TestBed, tick } from "@angular/core/testing";
import { OpenApiOperation, OpenApiServiceConfig, OpenApiServiceConfigControllerService, SecretInfo, SecretsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { GeboAITranslationService, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { firstValueFrom, of } from "rxjs";
import { GeboAIOpenApiServiceAdminComponent, OPENAPI_SECRETS_CONTEXT } from "./gebo-ai-openapi-service-admin.component";

describe("the registration of a web service from its OpenAPI description", () => {
    const read = (): OpenApiServiceConfig => ({
        descriptionSource: "ADDRESS", describedTitle: "Orders", baseUrl: "https://erp.example.com/v1",
        describedAddresses: ["https://erp.example.com/v1", "https://test.erp.example.com/v1"],
        exportingPrefix: "orders_", authenticationType: "API_KEY", apiKeyName: "X-Key", apiKeyLocation: "HEADER",
        describedAuthentications: [{ name: "key", type: "API_KEY", apiKeyName: "X-Key", apiKeyLocation: "HEADER" },
            { name: "machine", type: "OAUTH2_CLIENT_CREDENTIALS", tokenUrl: "https://login.example.com/token", scopes: ["orders.read", "orders.write"] }],
        operations: [
            { name: "listOrders", method: "GET", path: "/orders", group: "Orders", confirmation: "NOT_NEEDED" },
            { name: "createOrder", method: "POST", path: "/orders", group: "Orders", confirmation: "AGENTS_WAIT", added: true },
            { name: "oldOrder", method: "GET", path: "/old", exported: true, removed: true },
            { name: "upload", method: "POST", path: "/files", notUsableWhy: "It takes a body the platform does not write." }]
    });
    const secrets: SecretInfo[] = [
        { code: "key-1", description: "The key", secretType: "TOKEN" },
        { code: "aws-1", description: "The account", secretType: "AWS_CONNECTION" },
        { code: "client-1", description: "The client", secretType: "OAUTH2_STANDARD" }];
    let service: jasmine.SpyObj<OpenApiServiceConfigControllerService>;
    let secretsService: jasmine.SpyObj<SecretsControllerService>;
    let fixture: ComponentFixture<GeboAIOpenApiServiceAdminComponent>;
    let page: GeboAIOpenApiServiceAdminComponent;

    beforeEach(() => {
        service = jasmine.createSpyObj("service", ["getOpenApiDefaultRequestTimeoutSeconds", "readOpenApiDescription"]);
        service.getOpenApiDefaultRequestTimeoutSeconds.and.returnValue(of(60) as any);
        service.readOpenApiDescription.and.returnValue(of({ result: read(), messages: [], hasErrorMessages: false }) as any);
        secretsService = jasmine.createSpyObj("secrets", ["getSecretsByContextCode"]);
        secretsService.getSecretsByContextCode.and.returnValue(of(secrets) as any);
        TestBed.configureTestingModule({
            declarations: [GeboAIOpenApiServiceAdminComponent], schemas: [NO_ERRORS_SCHEMA],
            providers: [ConfirmationService,
                { provide: OpenApiServiceConfigControllerService, useValue: service },
                { provide: SecretsControllerService, useValue: secretsService },
                { provide: GeboFormGroupsService, useValue: { addFormGroupMissingControls: () => of({ createdControls: [] }) } },
                { provide: GeboUIActionRoutingService, useValue: {} },
                { provide: GeboUIOutputForwardingService, useValue: jasmine.createSpyObj("forwarding", ["registerGuest", "unregisterGuest"]) },
                { provide: GeboAITranslationService, useValue: { translateMenuItems: (_m: string, _e: string, items: unknown) => of(items) } }]
        });
        // what the page does, not how it is drawn
        TestBed.overrideComponent(GeboAIOpenApiServiceAdminComponent, { set: { template: "", templateUrl: undefined } });
        fixture = TestBed.createComponent(GeboAIOpenApiServiceAdminComponent);
        page = fixture.componentInstance;
        page.ngOnInit();
        page.formGroup.controls["descriptionUrl"].setValue("https://erp.example.com/openapi.json");
        page.readDescription();
    });

    const named = (name: string): OpenApiOperation => page.operations.find(x => x.name === name)!;
    const sent = (name: string): OpenApiOperation => page.formGroup.value.operations.find((x: OpenApiOperation) => x.name === name);

    it("is filled with what the description says, and nothing of it is a tool until it is chosen", () => {
        expect(service.readOpenApiDescription.calls.mostRecent().args[0]).toEqual(jasmine.objectContaining({ descriptionUrl: "https://erp.example.com/openapi.json" }));
        expect(page.formGroup.value.baseUrl).toBe("https://erp.example.com/v1");
        expect(page.otherAddresses).toEqual(["https://test.erp.example.com/v1"]);
        expect(page.operations.filter(x => x.exported).map(x => x.name)).withContext("only the one chosen before").toEqual(["oldOrder"]);
        expect(page.toolName(named("listOrders"))).toBe("orders_listOrders");
        expect(page.formGroup.dirty).toBeTrue();
    });

    it("lets one or all of the operations be chosen, but not the ones that cannot be called", () => {
        page.choose(named("createOrder"), true);
        expect(sent("createOrder").exported).toBeTrue();
        page.chooseShown(true);
        expect(page.formGroup.value.operations.filter((x: OpenApiOperation) => x.exported).map((x: OpenApiOperation) => x.name))
            .toEqual(["listOrders", "createOrder", "oldOrder"]);
        expect(page.canBeTicked(named("upload"))).toBeFalse();
        expect(page.canBeTicked(named("oldOrder"))).withContext("one that is gone can still be left").toBeTrue();
        page.choose(named("oldOrder"), false);
        expect(page.canBeTicked(named("oldOrder"))).toBeFalse();
        expect(page.chosenCount).toBe(2);
    });

    it("finds the operations by their words, and by what changed", () => {
        page.filter = "post order";
        page.showOperations();
        expect(page.shownOperations.map(x => x.name)).toEqual(["createOrder"]);
        page.filter = "";
        page.shown = "GONE";
        page.showOperations();
        expect(page.shownOperations.map(x => x.name)).toEqual(["oldOrder"]);
        page.shown = "NEW";
        page.showOperations();
        expect(page.shownOperations.map(x => x.name)).toEqual(["createOrder"]);
    });

    it("says for each operation, or for all the chosen ones shown, what comes before a call", fakeAsync(() => {
        page.confirm(named("createOrder"), "ACTION_REQUEST");
        expect(sent("createOrder").confirmation).toBe("ACTION_REQUEST");
        page.choose(named("listOrders"), true);
        page.choose(named("createOrder"), true);
        page.filter = "orders";
        page.showOperations();
        page.confirmationOfShown = "AGENTS_WAIT";
        page.confirmShown("AGENTS_WAIT");
        expect(["listOrders", "createOrder"].map(x => sent(x).confirmation)).toEqual(["AGENTS_WAIT", "AGENTS_WAIT"]);
        expect(sent("upload").confirmation).withContext("not chosen").toBeUndefined();
        expect(sent("oldOrder").confirmation).withContext("not shown").toBeUndefined();
        tick();
        expect(page.confirmationOfShown).withContext("ready for another choice").toBeNull();
    }));

    it("offers the secrets the way to authenticate takes, and asks for what it needs", async () => {
        expect(secretsService.getSecretsByContextCode).toHaveBeenCalledWith(OPENAPI_SECRETS_CONTEXT);
        expect((await firstValueFrom(page.secretsObservable)).map(x => x.code)).toEqual(["key-1"]);
        expect(page.formGroup.controls["secretCode"].valid).toBeFalse();
        page.formGroup.controls["secretCode"].setValue("key-1");
        expect(page.formGroup.valid).toBeTrue();

        page.useAuthentication(page.describedAuthentications[1]);
        expect(page.formGroup.value).toEqual(jasmine.objectContaining({
            authenticationType: "OAUTH2_CLIENT_CREDENTIALS", oauth2TokenUrl: "https://login.example.com/token",
            oauth2Scopes: "orders.read orders.write", secretCode: null, apiKeyName: null }));
        expect((await firstValueFrom(page.secretsObservable)).map(x => x.code)).toEqual(["client-1"]);
        expect(page.formGroup.valid).withContext("another way takes another secret").toBeFalse();

        page.formGroup.controls["authenticationType"].setValue("NONE");
        page.onAuthenticationChosen();
        expect(page.newSecretAction).toBeUndefined();
        expect(page.formGroup.valid).toBeTrue();
    });

    it("keeps the secret it has when it is no longer offered", async () => {
        page.formGroup.controls["secretCode"].setValue("gone-1");
        page.onLoadedPersistentData({ ...read(), secretCode: "gone-1" });
        expect((await firstValueFrom(page.secretsObservable)).map(x => x.code)).toEqual(["key-1", "gone-1"]);
        expect(page.goneSecretCode).toBe("gone-1");
    });

    it("gives an operation words and an access of its own, or the ones of the web service", () => {
        page.formGroup.controls["aclAliases"].setValue([1, 2]);
        page.editOperation(named("createOrder"));
        expect(page.operationFormGroup.value).toEqual({ ownDescription: null, aclAliases: [1, 2], aclInherited: true });
        page.operationFormGroup.setValue({ ownDescription: "  Creates an order of a customer ", aclAliases: [7], aclInherited: false });
        page.applyOperation();
        expect(page.editedOperation).toBeUndefined();
        expect(sent("createOrder")).toEqual(jasmine.objectContaining({ ownDescription: "Creates an order of a customer", aclAliases: [7], aclInherited: false }));
    });

    it("stays as it is when the description cannot be read", () => {
        service.readOpenApiDescription.and.returnValue(of({ result: undefined, hasErrorMessages: true, messages: [] }) as any);
        page.choose(named("listOrders"), true);
        page.readDescription();
        expect(page.operations.length).toBe(4);
        expect(sent("listOrders").exported).toBeTrue();
    });
});
