/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate;

import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;

/**
 * Keeps data sources out of the update of the ACL of contents already ingested. For
 * the modules that read the ACL of the contents from the source system: only a
 * publication knows it.
 */
public interface IGContentsAclUpdateVeto {
	/** Whether the contents of the data source change their ACL by publishing it only. */
	public boolean isAclChangedByPublicationOnly(GProjectEndpoint dataSource);
}
