/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, inject, Input, OnChanges, OnDestroy } from "@angular/core";
import { ActionRequestsAdminControllerService, ActionRequestsControllerService, ActionRequestView } from "@Gebo.ai/gebo-ai-rest-api";
import { Observable, Subscription } from "rxjs";
import { ToolCallAttributeRow } from "../chat-control/chat-suspension-texts";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { GEBO_AI_HUMAN_IN_THE_LOOP_SETTINGS } from "./human-in-the-loop-extensions";

/** The texts of the states, by id: each is a label of its own in the language resources. */
type ActionRequestStatus = NonNullable<ActionRequestView["status"]>;

/** How long after a reading the requests are read again, while one of them can still change. */
const FOLLOW_PERIOD_MS = 20 * 1000;
/** The same for one being performed, most often done in a moment: longer at each reading, up to the period above. */
const PERFORMING_PERIOD_MS = 1000;

/**
 * The action requests of the agents: the calls that were not made when an agent made
 * them, decided on by a person in the human in the loop panel and performed by the
 * platform. Given a conversation, the ones of the conversation, decided or not; without
 * one, the decided ones the user follows, or, for an administrator, every user's. Each
 * shows what is called and with what, who decided, what they wrote and what came of it.
 */
@Component({
    selector: "gebo-ai-action-requests",
    templateUrl: "action-requests.component.html",
    styleUrls: ["action-requests.component.scss"],
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIActionRequestsModule", multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIActionRequestsComponent"), multi: false }]
})
export class GeboAIActionRequestsComponent implements OnChanges, OnDestroy {
    private readonly settings = inject(GEBO_AI_HUMAN_IN_THE_LOOP_SETTINGS, { optional: true });
    private readonly usersService = inject(ActionRequestsControllerService);
    private readonly adminsService = inject(ActionRequestsAdminControllerService);
    /** The conversation whose requests are shown; the decided ones of the user when not given. */
    @Input() conversationCode?: string;
    /** Every user's decided requests. */
    @Input() administrator: boolean = false;
    /** Read again each time it changes: an answer that ended, a decision just taken. */
    @Input() revision: unknown = undefined;
    /** Whether the list of a conversation starts folded, as a line that counts them. */
    @Input() folded: boolean = false;
    /** The page of the human in the loop panel, where the waiting ones are decided. */
    @Input() panelRoute: string = this.settings?.panelRoute ?? "/ui/human-in-the-loop";
    public requests: ActionRequestView[] = [];
    /** The request whose details are open. */
    public opened?: string;
    private reading?: Subscription;
    private following?: ReturnType<typeof setTimeout>;
    private performingPeriod: number = PERFORMING_PERIOD_MS;

    ngOnChanges(): void {
        this.performingPeriod = PERFORMING_PERIOD_MS;
        this.read();
    }

    ngOnDestroy(): void {
        this.stop();
    }

    private stop(): void {
        this.reading?.unsubscribe();
        clearTimeout(this.following);
    }

    private source(): Observable<ActionRequestView[]> {
        return this.conversationCode ? this.usersService.conversationActionRequests(this.conversationCode)
            : this.administrator ? this.adminsService.allDecidedActionRequests() : this.usersService.decidedActionRequests();
    }

    private read(): void {
        this.stop();
        this.reading = this.source().subscribe({
            next: requests => {
                this.requests = requests ?? [];
                // one that waits for a decision, or is being performed, is followed to its end
                if (this.requests.some(x => x.status === "PERFORMING")) {
                    this.following = setTimeout(() => this.read(), this.performingPeriod);
                    this.performingPeriod = Math.min(this.performingPeriod * 2, FOLLOW_PERIOD_MS);
                } else if (this.requests.some(x => x.status === "WAITING")) {
                    this.performingPeriod = PERFORMING_PERIOD_MS;
                    this.following = setTimeout(() => this.read(), FOLLOW_PERIOD_MS);
                }
            },
            error: error => console.error("Cannot read the action requests", error)
        });
    }

    get waitingCount(): number {
        return this.requests.filter(x => x.status === "WAITING").length;
    }

    severityOf(status: ActionRequestStatus | undefined): "success" | "info" | "warn" | "danger" | "secondary" {
        switch (status) {
            case "PERFORMED": return "success";
            case "PERFORMING": return "info";
            case "FAILED": return "danger";
            case "WAITING": return "warn";
            default: return "secondary";
        }
    }

    rowsOf(request: ActionRequestView): ToolCallAttributeRow[] {
        return (request.attributes ?? []) as ToolCallAttributeRow[];
    }

    isOpened(request: ActionRequestView): boolean {
        return !!request.operationId && request.operationId === this.opened;
    }

    toggle(request: ActionRequestView): void {
        this.opened = this.isOpened(request) ? undefined : request.operationId;
    }
}
