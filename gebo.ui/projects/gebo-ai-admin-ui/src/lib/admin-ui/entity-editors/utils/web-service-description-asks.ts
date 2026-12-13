/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { GUserMessage } from "@Gebo.ai/gebo-ai-rest-api";

/**
 * What the address of a description (an OpenAPI document, a WSDL) asked for when it refused
 * to give it: HTTP credentials (it answered 401 or 403), or a client certificate (it refused
 * the TLS handshake). The server says it in the key of its message.
 */
export type WebServiceDescriptionAsks = "CREDENTIALS" | "CLIENT_CERTIFICATE";

const KEY_PREFIX = "WEB_SERVICE_DESCRIPTION_ASKS_";

/** What the messages of a reading (or of a saving, which reads again) say was asked for, if anything. */
export function descriptionAsks(messages: GUserMessage[] | undefined): WebServiceDescriptionAsks | undefined {
    const key = (messages || []).map(x => x.key).find(x => !!x && x.startsWith(KEY_PREFIX));
    const asked = key ? key.substring(KEY_PREFIX.length) : undefined;
    return asked === "CREDENTIALS" || asked === "CLIENT_CERTIFICATE" ? asked : undefined;
}

/** Brings the highlighted fields into view, once they are drawn. */
export function showAsked(elementId: string): void {
    setTimeout(() => document.getElementById(elementId)?.scrollIntoView({ block: "center", behavior: "smooth" }));
}
