/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.HashIndexed;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

/**
 * The contents a running update has written together, kept until it ends to give them
 * back their ACL if asked to: after the change nothing else tells them from those
 * that had the new ACL already.
 */
@Document
@Data
public class ContentsAclUpdatePage {
	@Id
	private String id = null;
	@HashIndexed
	private String jobId = null;
	private boolean documents = false;
	private List<String> codes = null;
	private List<Integer> formerAcl = null;
	private List<Integer> acl = null;
	/** An update interrupted by a stop of the server leaves its pages: they expire. */
	@Indexed(expireAfter = "7d")
	private Date created = new Date();
}
