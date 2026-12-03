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
 * Asks a store holding the chunks of a content to set their ACL aliases in place,
 * because the content's source reports another ACL than the one the store holds
 * while the content itself may not have changed. Sent by the content consumer of a
 * crawl (see {@code GStoreAclUpdaters}); nothing is re-read, re-chunked or
 * re-indexed. The store answers with a {@link GContentAclHandshakePayload}.
 */
public class GContentAclChangePayload extends GBaseMessagePayload {

	/** The code of the content: its document reference's code. */
	private String contentCode = null;

	/** The ACL aliases the chunks must carry; empty or null removes the ACL. */
	private List<Integer> aclAliases = null;

	/** The crawl job that saw the change. */
	private String jobId = null;

	public GContentAclChangePayload() {
	}

	public GContentAclChangePayload(String contentCode, List<Integer> aclAliases, String jobId) {
		this.contentCode = contentCode;
		this.aclAliases = aclAliases;
		this.jobId = jobId;
	}

	public String getContentCode() {
		return contentCode;
	}

	public void setContentCode(String contentCode) {
		this.contentCode = contentCode;
	}

	public List<Integer> getAclAliases() {
		return aclAliases;
	}

	public void setAclAliases(List<Integer> aclAliases) {
		this.aclAliases = aclAliases;
	}

	public String getJobId() {
		return jobId;
	}

	public void setJobId(String jobId) {
		this.jobId = jobId;
	}
}
