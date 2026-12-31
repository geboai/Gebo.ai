/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateScope;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;

/**
 * The part of an update of the contents ACL that one service does on the data
 * sources it keeps, when they are divided among several services: who coordinates
 * the update asks each of them its part, follows them, and ends them together. A
 * part whose contents are done waits, still able to restore them, until it is
 * completed or stopped.
 */
public interface IGContentsAclUpdatePartService {
	/** Whether contents of the data sources kept here have to be updated. */
	public ContentsAclUpdateStatus getPartStatus(ContentsAclUpdateScope scope) throws GeboPersistenceException;

	/**
	 * Starts the part on the data sources kept here; also with none of them, it is
	 * then done at once.
	 *
	 * @throws IllegalStateException when an update is running on some of them
	 */
	public ContentsAclUpdatePartProgress startPart(ContentsAclUpdateScope scope) throws GeboPersistenceException;

	/**
	 * The progress of a part, null when it is not known. A part that is done and is
	 * not asked for its progress any more completes by itself.
	 */
	public ContentsAclUpdatePartProgress getPartProgress(String jobId);

	/** Stops a part, also one whose contents are done; null when it is not known. */
	public ContentsAclUpdatePartProgress stopPart(String jobId, boolean restore);

	/** Ends a part as soon as its contents are done; null when it is not known. */
	public ContentsAclUpdatePartProgress completePart(String jobId);
}
