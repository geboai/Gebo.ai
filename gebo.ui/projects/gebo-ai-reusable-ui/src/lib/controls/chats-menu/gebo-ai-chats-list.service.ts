/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { Injectable } from "@angular/core";
import { Observable, Subject } from "rxjs";

/**
 * Tells the lists of the user's chats that one of them changed: a chat started,
 * answered, renamed, given its title or deleted. The chats are listed the last used
 * first, so an answer moves its chat to the top: whoever shows the list reads it again.
 */
@Injectable({ providedIn: "root" })
export class GeboAIChatsListService {
    private readonly changes = new Subject<string>();
    /** The changes, each with the reason it happened. */
    public readonly changes$: Observable<string> = this.changes.asObservable();

    /** A chat of the user changed. */
    public changed(reason: string): void {
        console.debug("[chats-list] changed: " + reason);
        this.changes.next(reason);
    }
}
