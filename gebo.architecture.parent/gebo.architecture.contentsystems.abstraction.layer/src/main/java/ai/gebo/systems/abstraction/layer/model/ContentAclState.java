/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.systems.abstraction.layer.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

/**
 * The ACL a store confirmed it holds on the chunks of a content, one record per
 * content (its id is the content code). The content consumer compares it, at each
 * crawl, with the ACL the source reports, and asks the store to change its chunks
 * only when they differ (see {@code GStoreAclUpdaters}).
 *
 * <p>
 * Kept apart from {@link ContentHandshakeData}: that one records what was ingested
 * (dates, hash, size), one record per acknowledgement, and decides whether a content
 * is read again; this one is changed in place by the stores' answers and decides
 * nothing about the ingestion.
 * </p>
 */
@Document
@Data
public class ContentAclState {

	/** The code of the content: its document reference's code. */
	@Id
	private String contentCode = null;

	/**
	 * The ACL aliases the full-text chunks of the content carry, as the full-text
	 * store last confirmed them: distinct and sorted, empty for none; null when the
	 * store never confirmed one.
	 */
	private List<Integer> fullTextAclAliases = null;

	/** When the full-text store confirmed it. */
	private Date fullTextConfirmedDate = null;
}
