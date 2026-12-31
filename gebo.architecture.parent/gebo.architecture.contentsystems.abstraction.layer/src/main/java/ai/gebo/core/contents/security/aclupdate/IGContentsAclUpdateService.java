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
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import reactor.core.publisher.Flux;

/**
 * Brings the contents already ingested to the ACL of their data source, after it
 * changed (on the data source, or on a project or knowledge base it takes it from),
 * without waiting for the next publication and without ingesting them again.
 */
public interface IGContentsAclUpdateService {
	/** Whether contents below the knowledge base, project or data source have to be updated. */
	public ContentsAclUpdateStatus getStatus(GObjectRef<? extends GBaseObject> changed) throws GeboPersistenceException;

	/**
	 * Starts the update of the contents below the knowledge base, project or data
	 * source.
	 *
	 * @throws IllegalStateException when another one is running on some of them
	 */
	public ContentsAclUpdateProgress start(GObjectRef<? extends GBaseObject> changed) throws GeboPersistenceException;

	/**
	 * Stops an update, once the documents being written are finished.
	 *
	 * @param restore whether the contents updated so far get back the ACL they had, as
	 *                far as possible
	 * @return its progress, null when the update is not known
	 */
	public ContentsAclUpdateProgress stop(String jobId, boolean restore);

	/**
	 * The progress of an update, from the present one to the last; empty when it is
	 * not known.
	 */
	public Flux<ContentsAclUpdateProgress> getProgress(String jobId);
}
