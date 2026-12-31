/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

/** How far an update of the ACL of ingested contents is; folders and documents are counted together. */
@Data
public class ContentsAclUpdateProgress {
	private String jobId = null;
	private ContentsAclUpdateState state = ContentsAclUpdateState.RUNNING;
	/** The contents to update. */
	private long total = 0;
	/** Those that have the new ACL. */
	private long done = 0;
	/** Those some store could not write: they take the new ACL at the next publication. */
	private long failed = 0;
	/** Those with an ACL of their own, that keep it. */
	private long kept = 0;
	/** Those given back the ACL they had. */
	private long restored = 0;
	private int dataSources = 0;
	private int dataSourcesDone = 0;
	/** The data sources left to their next publication, being ingested now. */
	private List<String> dataSourcesBeingIngested = new ArrayList<>();
	/** The last error met, null when there was none. */
	private String errorMessage = null;
	/** True in the last progress of an update. */
	private boolean lastMessage = false;

	public ContentsAclUpdateProgress copy() {
		final ContentsAclUpdateProgress copy = new ContentsAclUpdateProgress();
		copy.jobId = jobId;
		copy.state = state;
		copy.total = total;
		copy.done = done;
		copy.failed = failed;
		copy.kept = kept;
		copy.restored = restored;
		copy.dataSources = dataSources;
		copy.dataSourcesDone = dataSourcesDone;
		copy.dataSourcesBeingIngested = new ArrayList<>(dataSourcesBeingIngested);
		copy.errorMessage = errorMessage;
		copy.lastMessage = lastMessage;
		return copy;
	}
}
