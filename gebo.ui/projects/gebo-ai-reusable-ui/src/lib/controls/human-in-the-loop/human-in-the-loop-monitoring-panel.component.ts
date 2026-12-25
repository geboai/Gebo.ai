/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { AfterContentInit, ChangeDetectionStrategy, Component, ContentChildren, ElementRef, inject, Input, OnDestroy, OnInit, QueryList, ViewChild } from "@angular/core";
import { HumanInTheLoopAnswerAck, HumanInTheLoopRequestsControllerService, HumanInTheLoopRequestView, UserControllerService, WaitingBlockView, WaitingConditionsActionAck, WaitingConditionsAdminControllerService, WaitingConditionsControllerService, WaitingConditionView } from "@gebo.ai/gebo-ai-rest-api";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { catchError, Observable, of, Subscription, switchMap, timer } from "rxjs";
import { v4 as uuidv4 } from "uuid";
import { SuspensionAnswer } from "../chat-control/chat-suspension-answer.component";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { ExtendedConfirmation, GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { GEBO_AI_HUMAN_IN_THE_LOOP_SETTINGS, GeboAIHumanInTheLoopPanel, GeboAIHumanInTheLoopTemplateDirective } from "./human-in-the-loop-extensions";

const moduleId: string = "GeboAIHumanInTheLoopMonitoringPanelModule";
const entityId: string = "GeboAIHumanInTheLoopMonitoringPanelComponent";

/** The source of the action requests, as the backend names it (ActionRequestsSource). */
const ACTION_REQUESTS_SOURCE = "ACTION_REQUEST";

/** What the last action did, shown above the list. */
export interface HumanInTheLoopMonitoringMessage {
    severity: "success" | "info" | "warn" | "error";
    summary: string;
    detail?: string;
}

/** The answer being given to a run's requests, in the chat's answer form. */
interface HumanInTheLoopAnswering {
    blockCode: string;
    request: HumanInTheLoopRequestView;
    /** The answer's own id: sent again unchanged, it is told for the same answer. */
    requestId: string;
}

/**
 * What waits for a person's answer: the runs of networks of agents, and the requests
 * of whatever else of the platform asks people something. For a user, the runs
 * waiting for a human in the loop request: their own, the ones of conversations
 * shared with them, the ones waited from them (a clarification is the conversation's
 * alone, and is not listed), and the actions the agents asked for, which nobody waits
 * for and are performed only if allowed; for an administrator, every user's run, whatever
 * it waits for, each condition said for what it is. A user's run shows its
 * requests only, and counts the other conditions it waits for. Each run shows whose
 * conversation it is, since when it waits, what it waits for, from whom when it
 * is waited from someone in particular, what is already answered, and whether
 * it is stuck past an expiry. Whoever may answer a request answers it here, in
 * the chat's answer form; whoever may open the conversation opens it; its
 * owner, or an administrator, may go on without the conditions still waiting
 * (all of them, or the ones ticked), or abandon the run. The list is reloaded
 * every {@link refreshSeconds} seconds.
 * The page that embeds it can draw parts of it with templates
 * ({@link GeboAIHumanInTheLoopTemplateDirective}), and a module can add components to
 * it, wherever it is ({@link GEBO_AI_HUMAN_IN_THE_LOOP_EXTENSION}).
 */
@Component({
    selector: "gebo-ai-human-in-the-loop-monitoring-panel",
    templateUrl: "human-in-the-loop-monitoring-panel.component.html",
    styleUrls: ["human-in-the-loop-monitoring-panel.component.scss"],
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [{ provide: GEBO_AI_MODULE, useValue: moduleId, multi: false }, { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName(entityId), multi: false }]
})
export class GeboAIHumanInTheLoopMonitoringPanelComponent implements OnInit, AfterContentInit, OnDestroy, GeboAIHumanInTheLoopPanel {
    private readonly settings = inject(GEBO_AI_HUMAN_IN_THE_LOOP_SETTINGS, { optional: true });
    /** Every user's runs, with the administrators' actions; the user's own human in the loop requests otherwise. */
    @Input() administrator: boolean = false;
    /**
     * The requests processes make of people instead of the AI's: the notifications list
     * them, the "Human in the loop" panel being the AI's.
     */
    @Input() processRequests: boolean = false;
    /** How often the list is reloaded. */
    @Input() refreshSeconds: number = this.settings?.refreshSeconds ?? 60;
    /** The chat page: a conversation opens at {@code <chatRoute>/<conversationCode>/load}. */
    @Input() chatRoute: string = this.settings?.chatRoute ?? "/ui/chat";
    /** Whether the actions already decided on are shown, under what waits. */
    @Input() showDecidedActions: boolean = true;
    @ContentChildren(GeboAIHumanInTheLoopTemplateDirective) private givenTemplates?: QueryList<GeboAIHumanInTheLoopTemplateDirective>;
    /** The templates the page gives for the slots of the panel. */
    public templates: readonly GeboAIHumanInTheLoopTemplateDirective[] = [];
    public blocks: WaitingBlockView[] = [];
    public loading: boolean = false;
    @ViewChild("monitoringPanel", { static: true }) private panel?: ElementRef<HTMLElement>;
    /** What the mask of a reading covers: the panel, given to the mask as the element it can cover. */
    public readonly blockTarget = { getBlockableElement: (): HTMLElement => this.panel!.nativeElement };
    public lastMessages: HumanInTheLoopMonitoringMessage[] = [];
    /** Grows at each reload asked for, and at each decision sent from here: the decided actions are read again. */
    public decisions: number = 0;
    /** The user, on their own page; undefined until known, or when it cannot be told. */
    public currentUser?: string;
    /** The run whose requests are being answered, one at a time. */
    public answering?: HumanInTheLoopAnswering;
    /** The conditions ticked to go on without, by block. */
    private ticked: { [blockCode: string]: string[] } = {};
    private subscription?: Subscription;

    constructor(private usersService: WaitingConditionsControllerService,
        private adminsService: WaitingConditionsAdminControllerService,
        private requestsService: HumanInTheLoopRequestsControllerService,
        private userService: UserControllerService,
        private confirmService: ConfirmationService,
        private translationService: GeboAITranslationService) {
    }

    ngOnInit(): void {
        if (!this.administrator) {
            this.userService.getCurrentUser().subscribe({
                next: user => this.currentUser = user?.username ?? undefined,
                // not told, the owner's actions stay offered: the server decides
                error: error => console.error("Cannot read the current user", error)
            });
        }
        const periodMs = Math.max(this.refreshSeconds, 15) * 1000;
        this.subscription = timer(0, periodMs).pipe(
            switchMap(() => this.load().pipe(
                // a failed reload keeps the list shown: the next one tries again
                catchError(error => {
                    console.error("Cannot read the runs waiting for an answer", error);
                    return of(null);
                })))
        ).subscribe(blocks => {
            if (blocks) {
                this.show(blocks);
            }
        });
    }

    ngAfterContentInit(): void {
        const read = () => this.templates = this.givenTemplates?.toArray() ?? [];
        read();
        this.givenTemplates?.changes.subscribe(read);
    }

    ngOnDestroy(): void {
        this.subscription?.unsubscribe();
    }

    /** Reloads the list now. */
    reload(): void {
        this.loading = true;
        this.decisions++;
        this.load().subscribe({
            next: blocks => {
                this.show(blocks);
                this.loading = false;
            },
            error: error => {
                console.error("Cannot read the runs waiting for an answer", error);
                this.loading = false;
            }
        });
    }

    private load(): Observable<WaitingBlockView[]> {
        return this.administrator ? this.adminsService.allWaitingConditions(this.processRequests) : this.usersService.waitingConditions(this.processRequests);
    }

    private show(blocks: WaitingBlockView[]): void {
        this.blocks = blocks ?? [];
        // the ticks of the runs no longer listed are forgotten
        const listed = new Set(this.blocks.map(b => b.blockCode ?? ""));
        for (const code of Object.keys(this.ticked)) {
            if (!listed.has(code)) {
                delete this.ticked[code];
            }
        }
        // the answer of a run no longer waiting is given up
        if (this.answering && !listed.has(this.answering.blockCode)) {
            this.answering = undefined;
        }
    }

    /** An action performed once it is decided on, rather than a run of agents that stopped. */
    isActionRequest(block: WaitingBlockView): boolean {
        return block.source === ACTION_REQUESTS_SOURCE;
    }

    chatLinkOf(block: WaitingBlockView): string[] {
        return [this.chatRoute, block.conversationCode ?? "", "load"];
    }

    /** Whether the user may open the conversation: its owner, anyone it is shared with, an administrator. */
    conversationAccessibleOf(block: WaitingBlockView): boolean {
        return block.conversationAccessible !== false;
    }

    /**
     * Whether going on without and abandoning are offered: the owner's and the
     * administrators' actions. Offered while the user is not known, the server
     * deciding.
     */
    ownsOrAdministers(block: WaitingBlockView): boolean {
        return this.administrator || !this.currentUser || !block.owner || block.owner === this.currentUser;
    }

    /** Whether the request can be gone on without, or abandoned: one that is not of a run of agents may only be answered. */
    goesOnWithoutAnswers(block: WaitingBlockView): boolean {
        return block.onlyAnswered !== true && this.ownsOrAdministers(block);
    }

    /** Whether the owner is named: on the administrators' page, or for a run of someone else's. */
    showsOwner(block: WaitingBlockView): boolean {
        return !!block.owner && (this.administrator || (!!this.currentUser && block.owner !== this.currentUser));
    }

    /**
     * Who or what the condition is waited from, when only they may answer it (or an
     * administrator); undefined for the usual answerers.
     */
    waitedFromOf(condition: WaitingConditionView): string | undefined {
        const target = condition.target;
        if (!target) {
            return undefined;
        }
        const named: string[] = [...(target.users ?? []), ...(target.groups ?? []).map((g, i) => "group " + (target.groupNames?.[i] || g)),
            ...(target.systems ?? []).map(s => "system " + s)];
        return named.length > 0 ? named.join(", ") : undefined;
    }

    /** Whether the run waits for a human in the loop request handled as a process: it is answered here. */
    hasOpenRequests(block: WaitingBlockView): boolean {
        return this.openConditionsOf(block).some(c => c.humanInTheLoopProcessTreatment === true);
    }

    isAnswering(block: WaitingBlockView): boolean {
        return !!this.answering && this.answering.blockCode === block.blockCode;
    }

    /** Opens the chat's answer form on the run's requests the user may answer. */
    openAnswer(block: WaitingBlockView): void {
        const blockCode = block.blockCode ?? "";
        this.loading = true;
        this.requestsService.humanInTheLoopRequest(blockCode).subscribe({
            next: request => {
                this.answering = { blockCode, request, requestId: uuidv4() };
                this.loading = false;
            },
            error: error => {
                this.loading = false;
                this.lastMessages = [error?.status === 404
                    ? { severity: "warn", summary: "Nothing to answer", detail: "It no longer waits for an answer of yours." }
                    : { severity: "error", summary: "Cannot read the requests", detail: String(error?.message ?? error) }];
            }
        });
    }

    closeAnswer(): void {
        this.answering = undefined;
    }

    /** Sends the answers given in the form: the run resumes once nothing mandatory is left. */
    sendAnswer(answer: SuspensionAnswer): void {
        const answering = this.answering;
        if (!answering || !answer?.reaction) {
            return;
        }
        this.loading = true;
        this.requestsService.answer(answer.reaction, answering.blockCode, answering.requestId).subscribe({
            next: ack => {
                this.lastMessages = [this.answerMessageOf(ack)];
                if (ack?.outcome === "REFUSED") {
                    // the form stays, for another answer, told apart from this one
                    answering.requestId = uuidv4();
                } else {
                    this.answering = undefined;
                }
                this.reload();
            },
            error: error => {
                // sent again, the same id tells it for the same answer
                console.error("The answer was not sent", error);
                this.lastMessages = [{ severity: "error", summary: "The answer was not sent", detail: String(error?.message ?? error) }];
                this.loading = false;
            }
        });
    }

    private answerMessageOf(ack: HumanInTheLoopAnswerAck): HumanInTheLoopMonitoringMessage {
        const refused = (ack?.answers ?? []).filter(a => a?.outcome === "REFUSED" && a.reason).map(a => a.reason);
        switch (ack?.outcome) {
            case "ANSWERED": {
                const still = ack.stillWaitingFor ?? [];
                const others = ack.otherConditionsWaiting ?? 0;
                const waiting = [
                    ...(still.length > 0 ? ["Still waiting for: " + still.join("; ")] : []),
                    ...(others > 0 ? ["Other answers waited for, outside this area: " + others] : [])];
                const details = [waiting.length > 0 ? waiting.join(". ") + "." : ack.reason ?? "The agents resume with the answers.", ...refused];
                return { severity: refused.length > 0 ? "warn" : "success", summary: "Answered", detail: details.join(" ") };
            }
            case "NOT_FOUND":
                return { severity: "warn", summary: "It no longer waits", detail: "It was answered, dropped or abandoned meanwhile." };
            default:
                return { severity: "warn", summary: "Not answered", detail: [ack?.reason, ...refused].filter(r => !!r).join(" ") || undefined };
        }
    }

    /** The conditions of the run still waiting for an answer. */
    openConditionsOf(block: WaitingBlockView): WaitingConditionView[] {
        return (block.conditions ?? []).filter(c => c.solved !== true);
    }

    isTicked(block: WaitingBlockView, condition: WaitingConditionView): boolean {
        return this.tickedOf(block).includes(condition.conditionId ?? "");
    }

    tick(block: WaitingBlockView, condition: WaitingConditionView, ticked: boolean): void {
        const id = condition.conditionId ?? "";
        const current = this.tickedOf(block).filter(c => c !== id);
        if (ticked) {
            current.push(id);
        }
        this.ticked[block.blockCode ?? ""] = current;
    }

    tickedOf(block: WaitingBlockView): string[] {
        return this.ticked[block.blockCode ?? ""] ?? [];
    }

    /** Whether some, not all, of the open conditions are ticked: the action takes those only. */
    hasPartialTicks(block: WaitingBlockView): boolean {
        const ticked = this.tickedOf(block).length;
        return ticked > 0 && ticked < this.openConditionsOf(block).length;
    }

    trackByBlock(index: number, block: WaitingBlockView): string | undefined {
        return block.blockCode;
    }

    /**
     * Goes on without the conditions still waiting, mandatory or not: the ones ticked
     * when some are, every one shown otherwise. A person's panel shows the requests
     * only, so it never goes on without a condition it does not show, answered in the
     * conversation; the administrators' shows them all. The run resumes once nothing
     * mandatory is left.
     */
    goOnWithout(block: WaitingBlockView): void {
        const partial = this.hasPartialTicks(block);
        const shownOnly = !partial && !this.administrator;
        const others = (block.otherConditionsWaiting ?? 0) > 0;
        const confirmation: ExtendedConfirmation = {
            id: partial ? "GO_ON_WITHOUT_TICKED_ACTION"
                : !shownOnly ? "GO_ON_WITHOUT_ACTION"
                    : others ? "GO_ON_WITHOUT_SHOWN_OTHERS_WAITING_ACTION" : "GO_ON_WITHOUT_SHOWN_ACTION",
            header: "Go on without an answer",
            message: partial
                ? "The agents will go on without the answers you ticked, told that you chose so. Go on?"
                : !shownOnly ? "The agents will go on without every answer still missing, told that you chose so. Go on?"
                    : others ? "The agents will go on without every answer still missing here, told that you chose so; the run still waits for the other answers, outside this area. Go on?"
                        : "The agents will go on without every answer still missing here, told that you chose so. Go on?",
            accept: () => {
                const conditionIds = partial ? this.tickedOf(block)
                    : shownOnly ? this.openConditionsOf(block).map(c => c.conditionId ?? "").filter(id => id.length > 0)
                        : undefined;
                this.perform(block, this.administrator
                    ? this.adminsService.adminGoOnWithout(block.blockCode ?? "", conditionIds)
                    : this.usersService.goOnWithout(block.blockCode ?? "", conditionIds));
            }
        };
        this.confirm(confirmation);
    }

    /** Drops the run where it stands, never to be resumed: the conversation is free. */
    abandon(block: WaitingBlockView): void {
        const confirmation: ExtendedConfirmation = {
            id: "ABANDON_WAITING_RUN_ACTION",
            header: "Abandon the waiting run",
            message: "The run will be abandoned, its questions never answered, and the conversation will be free. Abandon it?",
            accept: () => {
                this.perform(block, this.administrator
                    ? this.adminsService.adminAbandon(block.blockCode ?? "")
                    : this.usersService.abandon(block.blockCode ?? ""));
            }
        };
        this.confirm(confirmation);
    }

    private confirm(confirmation: ExtendedConfirmation): void {
        const translation = this.translationService.translateConfirmation(moduleId, entityId, confirmation).subscribe({
            next: translated => {
                this.confirmService.confirm(translated ? translated : confirmation);
                try {
                    translation.unsubscribe();
                } catch (e) {
                    // already closed
                }
            }
        });
    }

    private perform(block: WaitingBlockView, action: Observable<WaitingConditionsActionAck>): void {
        this.loading = true;
        action.subscribe({
            next: ack => {
                this.lastMessages = [this.messageOf(block, ack)];
                this.reload();
            },
            error: error => {
                console.error("The action on the waiting run failed", error);
                this.lastMessages = [{ severity: "error", summary: "The action failed", detail: String(error?.message ?? error) }];
                this.loading = false;
            }
        });
    }

    private messageOf(block: WaitingBlockView, ack: WaitingConditionsActionAck): HumanInTheLoopMonitoringMessage {
        switch (ack?.outcome) {
            case "DONE":
                return { severity: "success", summary: "Done", detail: ack.reason ?? undefined };
            case "NOT_FOUND":
                return { severity: "warn", summary: "It no longer waits", detail: "It was answered, dropped or abandoned meanwhile." };
            default:
                return { severity: "warn", summary: "Not done", detail: ack?.reason ?? undefined };
        }
    }
}
