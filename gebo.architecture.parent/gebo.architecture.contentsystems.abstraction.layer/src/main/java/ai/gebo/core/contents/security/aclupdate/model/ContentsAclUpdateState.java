/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate.model;

/** Where an update of the ACL of ingested contents is. */
public enum ContentsAclUpdateState {
	RUNNING(false),
	/** Asked to stop: the documents being written are finished first. */
	STOPPING(false),
	/** Giving the contents updated so far the ACL they had. */
	RESTORING(false), COMPLETED(true),
	/** Stopped, the contents updated so far keep the new ACL. */
	STOPPED(true),
	/** Stopped, the contents updated so far have the ACL they had, but for the failed ones. */
	RESTORED(true),
	/** Ended by an error. */
	FAILED(true);

	private final boolean ended;

	private ContentsAclUpdateState(boolean ended) {
		this.ended = ended;
	}

	public boolean isEnded() {
		return ended;
	}
}
