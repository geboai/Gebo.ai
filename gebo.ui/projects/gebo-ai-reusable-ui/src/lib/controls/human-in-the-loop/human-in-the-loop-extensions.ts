/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Directive, inject, InjectionToken, Input, TemplateRef, Type } from "@angular/core";
import { WaitingBlockView, WaitingConditionView } from "@Gebo.ai/gebo-ai-rest-api";

/**
 * The places of the human in the loop panel where something else can be drawn.
 * Where the panel draws something of its own, what is given takes its place:
 * - `empty`: what is said when nothing waits;
 * - `title`: who or what waits, at the head of a request;
 * - `statement`: what is asked, for each thing waited for.
 *
 * Where it draws nothing, what is given is added:
 * - `toolbar`: beside the button that reloads the list;
 * - `blockDetails`: under what a request waits for;
 * - `conditionDetails`: after what is asked;
 * - `blockActions`: before the buttons of a request.
 */
export type GeboAIHumanInTheLoopSlot = "empty" | "title" | "statement" | "toolbar" | "blockDetails" | "conditionDetails" | "blockActions";

/** What the panel lets be done from what is drawn in it. */
export interface GeboAIHumanInTheLoopPanel {
    /** Whether the panel is reading or sending something: nothing else can be asked meanwhile. */
    readonly loading: boolean;
    /** Reads the list again. */
    reload(): void;
    /** Opens the answer form on a request. */
    openAnswer(block: WaitingBlockView): void;
}

/** What is given to a template or to a component drawn in the panel. */
export interface GeboAIHumanInTheLoopContext {
    /** The request, where the slot is of one. */
    block?: WaitingBlockView;
    /** What is waited for, in the slots of a condition. */
    condition?: WaitingConditionView;
    /** Whether the panel is the administrators' one, with the requests of every user. */
    administrator: boolean;
    panel: GeboAIHumanInTheLoopPanel;
}

/** A component drawn in the panel: it has one input, the context. */
export interface GeboAIHumanInTheLoopExtensionComponent {
    context?: GeboAIHumanInTheLoopContext;
}

/** A component a module draws in a slot of the panel, wherever the panel is. */
export interface GeboAIHumanInTheLoopExtension {
    id: string;
    slot: GeboAIHumanInTheLoopSlot;
    component: Type<GeboAIHumanInTheLoopExtensionComponent>;
    /** Where it comes among the others of its slot: the lower first, 100 when not said. */
    order?: number;
    /** Whether it is drawn for a request; always, when not said. */
    accepts?: (context: GeboAIHumanInTheLoopContext) => boolean;
}

/** What the panel does where its inputs do not say: how often it reloads, where a conversation opens. */
export interface GeboAIHumanInTheLoopSettings {
    refreshSeconds?: number;
    /** The chat page: a conversation opens at `<chatRoute>/<conversationCode>/load`. */
    chatRoute?: string;
    /** The user's page of the panel, where the chat sends to decide on a requested action. */
    panelRoute?: string;
}

/**
 * The components drawn in the human in the loop panel by other modules: provided with
 * `multi: true`, one entry for each. The editors of the requests are registered with
 * `GEBO_AI_CHAT_CONDITION_EDITOR`, as for the chat.
 */
export const GEBO_AI_HUMAN_IN_THE_LOOP_EXTENSION = new InjectionToken<GeboAIHumanInTheLoopExtension[]>("GEBO_AI_HUMAN_IN_THE_LOOP_EXTENSION");

/** The settings of the human in the loop panel of an application. */
export const GEBO_AI_HUMAN_IN_THE_LOOP_SETTINGS = new InjectionToken<GeboAIHumanInTheLoopSettings>("GEBO_AI_HUMAN_IN_THE_LOOP_SETTINGS");

/**
 * A template for a slot of the panel, written inside it by the page that embeds it:
 *
 * ```html
 * <gebo-ai-human-in-the-loop-monitoring-panel>
 *   <ng-template geboAIHumanInTheLoopTemplate="title" let-block="block">{{block.title}}</ng-template>
 * </gebo-ai-human-in-the-loop-monitoring-panel>
 * ```
 *
 * The context is the one of the extensions ({@link GeboAIHumanInTheLoopContext}). A
 * template comes before the components registered for the same slot.
 */
@Directive({ selector: "ng-template[geboAIHumanInTheLoopTemplate]", standalone: false })
export class GeboAIHumanInTheLoopTemplateDirective {
    readonly template = inject<TemplateRef<GeboAIHumanInTheLoopContext>>(TemplateRef);
    @Input("geboAIHumanInTheLoopTemplate") slot?: GeboAIHumanInTheLoopSlot;

    static ngTemplateContextGuard(_directive: GeboAIHumanInTheLoopTemplateDirective, _context: unknown): _context is GeboAIHumanInTheLoopContext {
        return true;
    }
}

/** The extensions drawn in a slot for a context, in their order. */
export function humanInTheLoopExtensionsOf(extensions: GeboAIHumanInTheLoopExtension[], slot: GeboAIHumanInTheLoopSlot,
    context: GeboAIHumanInTheLoopContext): GeboAIHumanInTheLoopExtension[] {
    return extensions.filter(x => x.slot === slot && (!x.accepts || x.accepts(context)))
        .sort((a, b) => (a.order ?? 100) - (b.order ?? 100));
}
