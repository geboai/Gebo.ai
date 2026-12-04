/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

/** A size in bytes as people read it (1.2 GB), or an empty string when it is unknown. */
export function formatJinferBytes(bytes?: number | null): string {
    if (bytes == null || bytes < 0) return "";
    const units = ["B", "KB", "MB", "GB", "TB"];
    let value = bytes;
    let unit = 0;
    while (value >= 1024 && unit < units.length - 1) {
        value = value / 1024;
        unit++;
    }
    return (unit === 0 ? value.toFixed(0) : value.toFixed(1)) + " " + units[unit];
}

/**
 * The secrets context of the optional Hugging Face tokens of the jinfer editors: the token belongs
 * to a Hugging Face account, not to a provider. The node refuses a secret of another context.
 */
export const JINFER_HF_TOKEN_SECRET_CONTEXT = "huggingface";
