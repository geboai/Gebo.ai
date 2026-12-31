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

/** Whether contents already ingested have to take a changed ACL. */
@Data
public class ContentsAclUpdateStatus {
	/** Whether some contents still have the ACL their data source had before, and can be updated now. */
	private boolean updateNeeded = false;
	/** How many data sources these contents are of. */
	private int dataSources = 0;
	/**
	 * The data sources whose contents are being ingested, maybe with the ACL of
	 * before: they take the new one at their next publication.
	 */
	private List<String> dataSourcesBeingIngested = new ArrayList<>();
	/** The update running on some of these data sources, null when none is. */
	private String runningJobId = null;
}
