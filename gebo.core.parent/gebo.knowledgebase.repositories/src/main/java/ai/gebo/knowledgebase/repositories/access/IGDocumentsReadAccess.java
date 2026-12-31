/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.knowledgebase.repositories.access;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Which documents a reader may read, given their codes. It is answered by who keeps the
 * documents: the application itself, or in the microservices the content services.
 */
public interface IGDocumentsReadAccess {
	/**
	 * The documents whose ACL, and that of each of their parents, gives a read to one of
	 * the reader's alias numbers. A document that is not found is not readable.
	 */
	public Set<String> readable(Collection<String> documentCodes, List<Integer> readerAliases);

	/**
	 * The documents to take out of what a search found: the stores know the ACL of each
	 * document only, these are hidden by one of its parents.
	 */
	public Set<String> hiddenFromSearch(Collection<String> documentCodes, List<Integer> readerAliases);
}
