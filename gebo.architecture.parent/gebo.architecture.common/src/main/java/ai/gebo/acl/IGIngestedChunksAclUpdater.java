/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.acl;

import java.util.List;

/**
 * Changes the ACL written on the chunks of documents already ingested, in place:
 * nothing is chunked or embedded again. One bean per kind of store holding chunks,
 * given by the module that writes them.
 */
public interface IGIngestedChunksAclUpdater {
	/** The kinds of stores the chunks are in. */
	public enum StoreKind {
		VECTORS, FULL_TEXT
	}

	public StoreKind getStoreKind();

	/**
	 * Writes the ACL on every chunk of the documents, replacing the one they have. A
	 * document without chunks is no error.
	 *
	 * @param documentCodes the codes of the document references
	 * @param aclAliases    the alias numbers of the ACL; empty for none
	 * @throws Exception when a store could not write it on every chunk
	 */
	public void setAcl(List<String> documentCodes, List<Integer> aclAliases) throws Exception;

	/**
	 * How many chunks of the documents have an ACL other than the given one, whatever
	 * the order of its alias numbers.
	 */
	public long countWithOtherAcl(List<String> documentCodes, List<Integer> aclAliases) throws Exception;
}
