/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { of } from "rxjs";
import { ContentsAclUpdateProgress } from "@gebo.ai/gebo-ai-rest-api";
import en from "../../../assets/i18n/en.json";
import it_ from "../../../assets/i18n/it.json";
import { ContentsAclUpdateService } from "./contents-acl-update.service";

describe("ContentsAclUpdateService", () => {
    const changed = { className: "a.Project", code: "p" };
    let controller: jasmine.SpyObj<any>;
    let confirmations: jasmine.SpyObj<any>;
    let translation: jasmine.SpyObj<any>;
    let service: ContentsAclUpdateService;
    /** What the server tells while the update is followed. */
    let onMessage: (message: any) => void;
    let onError: (error: any) => void;
    let onComplete: () => void;
    let followed: number;

    beforeEach(() => {
        controller = jasmine.createSpyObj("controller", ["getContentsAclUpdateStatus", "startContentsAclUpdate", "stopContentsAclUpdate"]);
        confirmations = jasmine.createSpyObj("confirmations", ["confirm"]);
        translation = jasmine.createSpyObj("translation", ["translateConfirmation"]);
        translation.translateConfirmation.and.returnValue(of(undefined));
        service = new ContentsAclUpdateService("http://server", controller, confirmations, translation);
        followed = 0;
        (service as any).internalStreamChat = (url: string, request: any, message: any, error: any, complete: any) => {
            followed++; onMessage = message; onError = error; onComplete = complete;
        };
    });

    const status = (values: any) => controller.getContentsAclUpdateStatus.and.returnValue(of(values));
    const progress = (values: ContentsAclUpdateProgress): ContentsAclUpdateProgress => ({ jobId: "j", state: "RUNNING", ...values });

    /** The last question asked. */
    const question = () => confirmations.confirm.calls.mostRecent().args[0];

    function start(): void {
        status({ updateNeeded: true, dataSources: 1 });
        controller.startContentsAclUpdate.and.returnValue(of({ result: progress({}) }));
        service.askAfterChange(changed);
        question().accept();
    }

    it("tells a changed list whatever its order", () => {
        expect(ContentsAclUpdateService.aclChanged({ aclAliases: [1, 2] }, { aclAliases: [2, 1] })).toBeFalse();
        expect(ContentsAclUpdateService.aclChanged({ aclAliases: [1, 2] }, { aclAliases: [1] })).toBeTrue();
        expect(ContentsAclUpdateService.aclChanged({}, { aclAliases: [] })).toBeFalse();
        expect(ContentsAclUpdateService.aclChanged(undefined, { aclAliases: [10] })).toBeTrue();
    });

    it("asks only when some contents are behind", () => {
        status({ updateNeeded: false, dataSources: 0, dataSourcesBeingIngested: [] });
        service.askAfterChange(changed);
        // a failed call is handed over as a value
        status({ status: 500, message: "failed" });
        service.askAfterChange(changed);
        expect(confirmations.confirm).not.toHaveBeenCalled();

        status({ updateNeeded: true, dataSources: 2 });
        service.askAfterChange(changed);
        expect(confirmations.confirm).toHaveBeenCalledTimes(1);
        // yes and no are the ones of the application
        expect(question().acceptLabel).toBeUndefined();
        expect(question().rejectLabel).toBeUndefined();
        expect(service.visible).toBeFalse();
    });

    it("updates nothing when the answer is no", () => {
        status({ updateNeeded: true, dataSources: 1 });
        service.askAfterChange(changed);
        question().reject();
        expect(controller.startContentsAclUpdate).not.toHaveBeenCalled();
        expect(service.visible).toBeFalse();
    });

    it("asks in the language of the user", () => {
        translation.translateConfirmation.and.callFake((module: string, entity: string, asked: any) => of({ ...asked, message: "Vuoi aggiornarli?" }));
        status({ updateNeeded: true, dataSources: 1 });
        service.askAfterChange(changed);
        expect(question().message).toBe("Vuoi aggiornarli?");
    });

    it("has every question in the language resources", () => {
        const cases = [{ updateNeeded: true }, { runningJobId: "j" }, { updateNeeded: false, dataSourcesBeingIngested: ["d"] }];
        for (const answer of cases) {
            status(answer);
            service.askAfterChange(changed);
            const [module, entity, asked] = translation.translateConfirmation.calls.mostRecent().args;
            const english = (en as any)[module][entity][asked.id];
            const italian = (it_ as any)[module][entity][asked.id];
            for (const field of ["header", "message", "acceptLabel"]) {
                expect(english[field]).withContext(asked.id + "." + field).toBe(asked[field]);
                expect(!!italian[field]).withContext("it " + asked.id + "." + field).toBe(!!asked[field]);
            }
        }
    });

    it("goes on with its window closed and shows how it ended", () => {
        start();
        expect(service.step).toBe("UPDATING");
        onMessage(progress({ done: 5, total: 10 }));
        service.close();
        expect(service.visible).toBeFalse();
        expect(service.progress?.done).toBe(5);

        onMessage(progress({ state: "COMPLETED", done: 10, total: 10, lastMessage: true }));
        onComplete();
        expect(service.visible).toBeTrue();
        expect(service.step).toBe("ENDED");
    });

    it("tells that the server refused to start", () => {
        status({ updateNeeded: true, dataSources: 1 });
        controller.startContentsAclUpdate.and.returnValue(of({ messages: [{ summary: "Not now" }] }));
        service.askAfterChange(changed);
        question().accept();
        expect(service.step).toBe("REFUSED");
        expect(service.visible).toBeTrue();
        expect(service.waiting).toBeFalse();
    });

    it("follows again an update whose stream was cut", () => {
        jasmine.clock().install();
        try {
            start();
            onError(new Error("cut"));
            expect(service.reconnecting).toBeTrue();
            jasmine.clock().tick(3001);
            expect(followed).toBe(2);
            onMessage(progress({ done: 1 }));
            expect(service.reconnecting).toBeFalse();
        } finally {
            jasmine.clock().uninstall();
        }
    });

    it("asks again what is left when the server does not know the update any more", () => {
        start();
        onComplete();
        expect(confirmations.confirm).toHaveBeenCalledTimes(2);
        status({ updateNeeded: false });
        question().accept();
        onComplete();
        expect(service.visible).toBeFalse();
    });

    it("asks for a second change after the update of the first", () => {
        start();
        service.askAfterChange({ className: "a.Project", code: "other" });
        expect(service.step).toBe("UPDATING");
        onMessage(progress({ state: "COMPLETED", lastMessage: true }));
        expect(controller.getContentsAclUpdateStatus.calls.mostRecent().args[0].code).toBe("other");
        expect(confirmations.confirm).toHaveBeenCalledTimes(2);
    });
});
