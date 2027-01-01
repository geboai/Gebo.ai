/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.knowledgebase.repositories.access;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** What a service asks another one that keeps documents: which of these may the reader read. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentsReadAccessQuery {
	private List<String> documentCodes = new ArrayList<>();
	/** The ACL alias numbers the reader holds. */
	private List<Integer> readerAliases = new ArrayList<>();
}
