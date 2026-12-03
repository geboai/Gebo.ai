/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.application.messaging.model;

import java.util.List;

/**
 * A store tells the content handler which ACL aliases the chunks of a content carry
 * now: after it indexed the content, or after it applied a
 * {@link GContentAclChangePayload}. The content handler records it, and at the next
 * crawl compares it with the ACL the source reports, to send a change only when
 * they differ. A change that failed is not acknowledged, so it is sent again.
 */
public class GContentAclHandshakePayload extends GBaseMessagePayload {

	/** The store holding the ACL on the full-text chunks. */
	public static final String FULLTEXT_STORE = "fulltext";

	/** The code of the content: its document reference's code. */
	private String contentCode = null;

	/** Which store answers (see {@link #FULLTEXT_STORE}). */
	private String store = null;

	/** The ACL aliases the store's chunks of the content carry; empty for none. */
	private List<Integer> aclAliases = null;

	/** How many chunks the store changed (0 when they carried it already). */
	private Long chunksChanged = null;

	public GContentAclHandshakePayload() {
	}

	public GContentAclHandshakePayload(String contentCode, String store, List<Integer> aclAliases,
			Long chunksChanged) {
		this.contentCode = contentCode;
		this.store = store;
		this.aclAliases = aclAliases;
		this.chunksChanged = chunksChanged;
	}

	public String getContentCode() {
		return contentCode;
	}

	public void setContentCode(String contentCode) {
		this.contentCode = contentCode;
	}

	public String getStore() {
		return store;
	}

	public void setStore(String store) {
		this.store = store;
	}

	public List<Integer> getAclAliases() {
		return aclAliases;
	}

	public void setAclAliases(List<Integer> aclAliases) {
		this.aclAliases = aclAliases;
	}

	public Long getChunksChanged() {
		return chunksChanged;
	}

	public void setChunksChanged(Long chunksChanged) {
		this.chunksChanged = chunksChanged;
	}
}
