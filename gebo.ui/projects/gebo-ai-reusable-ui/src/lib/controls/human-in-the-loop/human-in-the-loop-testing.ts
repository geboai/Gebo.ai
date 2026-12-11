/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { of, Subject } from "rxjs";

/** A translation service that leaves every text as it is written, for the tests. */
export const untranslated = () => ({
    languageChanges: new Subject<undefined>(),
    tryInit: async () => undefined,
    translateOnActualLanguage: () => of(undefined),
    translateMenuItems: (_module: string, _entity: string, items: unknown) => of(items),
    translateConfirmation: (_module: string, _entity: string, confirmation: unknown) => of(confirmation)
});

/** The text of an element as it is read: the spaces of the template are not. */
export function textOf(element: Element | null | undefined): string {
    return (element?.textContent ?? "").replace(/\s+/g, " ").trim();
}
