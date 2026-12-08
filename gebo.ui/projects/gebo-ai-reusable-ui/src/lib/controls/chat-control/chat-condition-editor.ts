/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Inject, Injectable, InjectionToken, Optional, Type } from "@angular/core";
import { AgentSuspendedWaitingConditionDto } from "@Gebo.ai/gebo-ai-rest-api";

/**
 * The answer to a condition while its editor writes it: the editor fills it, and the
 * form that hosts the editor sends it.
 */
export interface GeboAIChatConditionEditorAnswer {
    /** The attributes of the reaction, as the type of the condition reads them. */
    attributes: { [key: string]: any };
    /** Whether the answer can be sent as it is. */
    complete: boolean;
    /** The answer in a line, as the conversation shows it once sent. */
    text?: string;
}

/**
 * The component that answers the conditions of a type. It is given three inputs:
 * `condition`, the condition as the platform shows it; `answer`, the
 * {@link GeboAIChatConditionEditorAnswer} it fills; `disabled`, whether nothing can be
 * written now.
 */
export interface GeboAIChatConditionEditor {
    condition?: AgentSuspendedWaitingConditionDto;
    answer?: GeboAIChatConditionEditorAnswer;
    disabled?: boolean;
}

/** The editor of a type of condition: which component answers the conditions of which type. */
export interface GeboAIChatConditionEditorConfig {
    /** The type of the conditions, as the platform names it in `conditionType`. */
    conditionType: string;
    editor: Type<GeboAIChatConditionEditor>;
}

/**
 * The editors of the types of condition a suspended run can wait for, beside the ones
 * the chat draws by itself: provided with `multi: true` by the module that brings a type
 * of its own, one entry for each type.
 */
export const GEBO_AI_CHAT_CONDITION_EDITOR = new InjectionToken<GeboAIChatConditionEditorConfig[]>("GEBO_AI_CHAT_CONDITION_EDITOR");

/** The editors registered for the types of condition. */
@Injectable({ providedIn: "any" })
export class GeboAIChatConditionEditorsRegistry {
    private readonly editors: GeboAIChatConditionEditorConfig[];

    constructor(@Optional() @Inject(GEBO_AI_CHAT_CONDITION_EDITOR) editors: GeboAIChatConditionEditorConfig[] | GeboAIChatConditionEditorConfig | null) {
        this.editors = !editors ? [] : Array.isArray(editors) ? editors : [editors];
    }

    /** The editor of a type of condition, undefined when the type has none of its own: the last one registered. */
    editorOf(conditionType: string | undefined): Type<GeboAIChatConditionEditor> | undefined {
        if (!conditionType) {
            return undefined;
        }
        for (let i = this.editors.length - 1; i >= 0; i--) {
            if (this.editors[i]?.conditionType === conditionType && this.editors[i].editor) {
                return this.editors[i].editor;
            }
        }
        return undefined;
    }
}
