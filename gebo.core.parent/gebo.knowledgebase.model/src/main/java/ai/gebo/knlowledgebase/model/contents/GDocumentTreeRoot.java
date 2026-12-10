/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.knlowledgebase.model.contents;

import ai.gebo.model.virtualfs.VFilesystemReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The root of the tree of documents a document is part of: the ticket of a note or
 * of an attachment, the page of an attachment, the e-mail of a file inside an
 * attached archive. A ticket under another ticket, or a page under another page, is
 * the root of its own tree.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GDocumentTreeRoot {
	/** The code of the root document. */
	private String documentCode = null;
	/**
	 * Where the root is in the source, as a data source selects it; null when the
	 * handler finds it in another way.
	 */
	private VFilesystemReference position = null;
}
