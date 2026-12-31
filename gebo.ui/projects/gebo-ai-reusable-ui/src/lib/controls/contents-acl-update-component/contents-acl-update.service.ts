/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Inject, Injectable } from "@angular/core";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { take } from "rxjs";
import { BASE_PATH, ContentsAclUpdateControllerService, ContentsAclUpdateProgress, ContentsAclUpdateStatus, GObjectRef } from "@gebo.ai/gebo-ai-rest-api";
import { GeboAIBaseStreamingService } from "../../services/base-streaming.service";
import { ExtendedConfirmation, GeboAITranslationService } from "../field-translation-container/gebo-translation.service";

/** What the dialog shows: why the update did not start, the update going on or how it ended. */
export type ContentsAclUpdateStep = "NONE" | "REFUSED" | "UPDATING" | "ENDED";

/** Where the texts of the update are, in the language resources. */
export const CONTENTS_ACL_UPDATE_MODULE = "GeboAIContentsAclUpdateModule";
export const CONTENTS_ACL_UPDATE_ENTITY = "GeboAIContentsAclUpdateComponent";

/** How long to wait before following again an update whose stream was cut. */
const FOLLOW_AGAIN_MS = 3000;

/**
 * Brings the contents already ingested to the access list of the knowledge base,
 * project or data source above them, just changed: asks whether to do it now, starts it
 * on the server and follows it. The object itself is saved already, whatever the answer.
 *
 * It outlives the editor that saved the object: the question and the dialog showing the
 * update are in the shell of the application.
 */
@Injectable({
    providedIn: "root"
})
export class ContentsAclUpdateService extends GeboAIBaseStreamingService {
    public step: ContentsAclUpdateStep = "NONE";
    /** False while an update goes on with its dialog closed. */
    public visible: boolean = false;
    /** While an answer of the server is awaited. */
    public waiting: boolean = false;
    /** The stream was cut: the update goes on at the server. */
    public reconnecting: boolean = false;
    public status?: ContentsAclUpdateStatus;
    public progress?: ContentsAclUpdateProgress;
    private changed?: GObjectRef;
    /** The update followed is of another change: what it leaves out is asked again. */
    private startedByOthers: boolean = false;

    constructor(@Inject(BASE_PATH) private basePath: string, private controller: ContentsAclUpdateControllerService,
        private confirmationService: ConfirmationService, private translationService: GeboAITranslationService) {
        super();
    }

    /**
     * Whether the access list of an object is another one after saving it.
     */
    public static aclChanged(before: unknown, after: unknown): boolean {
        const acl = (object: unknown): string => {
            const aliases = (object as { aclAliases?: number[] } | undefined)?.aclAliases;
            return JSON.stringify(Array.isArray(aliases) ? [...aliases].sort((a, b) => a - b) : []);
        };
        return acl(before) !== acl(after);
    }

    /**
     * Asks whether to update the contents below an object whose access list was
     * changed, when there are any to update.
     */
    public askAfterChange(changed: GObjectRef): void {
        if (!changed.className || !changed.code) {
            return;
        }
        if (this.step === "UPDATING") {
            // the update going on is of a change before this one
            this.startedByOthers = true;
            this.changed = changed;
            this.visible = true;
            return;
        }
        this.changed = changed;
        this.check(false);
    }

    /** @param afterAnUpdate whether to close the dialog when nothing is left to update */
    private check(afterAnUpdate: boolean): void {
        const changed = this.changed;
        if (!changed) {
            return;
        }
        this.controller.getContentsAclUpdateStatus(changed).subscribe({
            next: status => {
                // a failed call comes here too, as the error it met
                const ingesting = Array.isArray(status?.dataSourcesBeingIngested) && status.dataSourcesBeingIngested.length > 0;
                if (status?.updateNeeded === true || status?.runningJobId || (ingesting && !afterAnUpdate)) {
                    this.status = status;
                    this.progress = undefined;
                    this.step = "NONE";
                    this.visible = false;
                    this.ask(status);
                } else if (afterAnUpdate && !this.progress?.lastMessage) {
                    this.close();
                }
            },
            error: error => console.error("Cannot tell whether contents need the new access list", error)
        });
    }

    /** Asks yes or no, in the language of the user. */
    private ask(status: ContentsAclUpdateStatus): void {
        const confirmation: ExtendedConfirmation = {
            id: "UpdateNowConfirmation",
            header: "Access rights of the contents already ingested",
            message: "The change is saved, but the folders and documents already ingested still have the access rights of before. Do you want to update them now? If not, they change at the next publication of their data source.",
            icon: "pi pi-exclamation-triangle",
            accept: () => this.updateNow(),
            reject: () => this.close()
        };
        if (status.runningJobId) {
            confirmation.id = "FollowUpdateConfirmation";
            confirmation.message = "The access rights of these contents are already being updated after an earlier change. Do you want to follow that update? What it leaves out will be asked when it ends.";
        } else if (!status.updateNeeded) {
            confirmation.id = "BeingIngestedInformation";
            confirmation.message = "The change is saved. The contents are being ingested now: they take it at the next publication of their data source.";
            confirmation.icon = "pi pi-info-circle";
            confirmation.acceptLabel = "Close";
            confirmation.rejectVisible = false;
            confirmation.accept = () => this.close();
        }
        this.translationService.translateConfirmation(CONTENTS_ACL_UPDATE_MODULE, CONTENTS_ACL_UPDATE_ENTITY, confirmation)
            .pipe(take(1)).subscribe(translated => this.confirmationService.confirm(translated ?? confirmation));
    }

    /** Starts the update, or follows the one going on. */
    private updateNow(): void {
        if (!this.changed || this.waiting) {
            return;
        }
        if (this.status?.runningJobId) {
            this.startedByOthers = true;
            this.step = "UPDATING";
            this.visible = true;
            this.follow(this.status.runningJobId);
            return;
        }
        this.waiting = true;
        this.controller.startContentsAclUpdate(this.changed).subscribe({
            next: started => {
                this.waiting = false;
                if (started?.result?.jobId) {
                    this.startedByOthers = false;
                    this.progress = started.result;
                    this.step = "UPDATING";
                    this.visible = true;
                    this.follow(started.result.jobId);
                } else {
                    console.warn("The update of the contents did not start", started);
                    this.step = "REFUSED";
                    this.visible = true;
                }
            },
            error: error => {
                this.waiting = false;
                console.error("The update of the contents did not start", error);
            }
        });
    }

    /**
     * Stops the update going on.
     *
     * @param restore whether the contents updated so far get back the access list they had
     */
    public stop(restore: boolean): void {
        const jobId = this.progress?.jobId;
        if (!jobId || this.waiting) {
            return;
        }
        this.waiting = true;
        this.controller.stopContentsAclUpdate({ jobId: jobId, restore: restore }).subscribe({
            next: progress => {
                this.waiting = false;
                // the stream may have told the end already
                if (progress?.jobId && this.step === "UPDATING") {
                    this.progress = progress;
                }
            },
            error: error => {
                this.waiting = false;
                console.error("The update of the contents was not stopped", error);
            }
        });
    }

    /** Closes the dialog: an update going on is still followed, and its end is shown. */
    public close(): void {
        this.visible = false;
        if (this.step !== "UPDATING") {
            this.step = "NONE";
            this.status = undefined;
            this.progress = undefined;
        }
    }

    private follow(jobId: string): void {
        let known = false;
        const again = () => {
            this.reconnecting = true;
            setTimeout(() => this.follow(jobId), FOLLOW_AGAIN_MS);
        };
        this.internalStreamChat(this.basePath + "/api/admin/ContentsAclUpdateController/streamContentsAclUpdateProgress",
            { jobId: jobId },
            message => {
                const progress = message as ContentsAclUpdateProgress;
                if (progress?.jobId !== jobId) {
                    return;
                }
                known = true;
                this.reconnecting = false;
                this.progress = progress;
                if (progress.lastMessage) {
                    this.ended();
                }
            },
            error => {
                console.error("The update of the contents is not followed any more", error);
                if (error?.status === 401 || error?.status === 403) {
                    this.step = "NONE";
                    this.close();
                } else {
                    again();
                }
            },
            () => {
                if (this.progress?.lastMessage) {
                    return;
                }
                if (known) {
                    again();
                } else {
                    // the server does not know it any more, as after a restart: what is left is asked again
                    this.reconnecting = false;
                    this.step = "NONE";
                    this.check(true);
                }
            });
    }

    private ended(): void {
        this.step = "ENDED";
        this.visible = true;
        if (this.startedByOthers) {
            this.startedByOthers = false;
            this.check(true);
        }
    }
}
