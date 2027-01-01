/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */


import { GeboChatResponse, GUserMessage } from "@gebo.ai/gebo-ai-rest-api";

const NONE: GUserMessage[] = [];

/**
 * Why a question has no answer: the errors and the warnings saved with a response that
 * carries no text. None for an answer that came, or for a run waiting for the user.
 *
 * @param interrupted the text of the response is only what was streamed before the answer
 *                    stopped (the server gave none): the reason it stopped is told under it
 */
export function unansweredMessages(response: GeboChatResponse | undefined | null, interrupted?: boolean): GUserMessage[] {
    if (!response?.backendMessages?.length || response.networkOfAgentsSuspendedState) {
        return NONE;
    }
    const answer: unknown = response.queryResponse;
    if (!interrupted && (typeof answer === "string" ? answer.trim().length > 0 : answer)) {
        return NONE;
    }
    return response.backendMessages.filter(x => x?.severity === "error" || x?.severity === "warn");
}
