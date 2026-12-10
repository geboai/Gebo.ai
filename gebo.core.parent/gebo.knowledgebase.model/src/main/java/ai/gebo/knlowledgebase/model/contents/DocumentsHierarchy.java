/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.knlowledgebase.model.contents;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * How documents with childs are listed. The child documents of a document (the
 * attachments of a ticket, of a page, of an e-mail) live in its folder: a listing of
 * the folder shows the document alone, and its childs are found under it.
 */
public final class DocumentsHierarchy {

	private DocumentsHierarchy() {
	}

	/**
	 * The documents of a listing with no child of another of them. A child stays when
	 * its parent is not there to be opened: deleted, never ingested (only the child was
	 * chosen), or not telling it has childs. The childs of a parent the user may not
	 * read are not readable either: they are out of the listing given here.
	 */
	public static List<GDocumentReference> topLevel(List<GDocumentReference> listed) {
		final Set<String> parents = listed.stream()
				.filter(x -> Boolean.TRUE.equals(x.getHasChilds()) && !Boolean.TRUE.equals(x.getDeleted()))
				.map(GDocumentReference::getCode).collect(Collectors.toSet());
		return listed.stream()
				.filter(x -> x.getParentDocumentCode() == null || !parents.contains(x.getParentDocumentCode())).toList();
	}
}
