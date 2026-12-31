/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/** The update of the ACL of contents already ingested, when the one of their data source changes. */
@Configuration
@ConfigurationProperties(prefix = "ai.gebo.acl.contents-update")
@Data
public class ContentsAclUpdateConfig {
	/**
	 * Whether it is offered; when not, a changed ACL reaches the contents at the next
	 * publication only.
	 */
	private boolean enabled = true;
	/** How many documents are updated at once; an update is stopped between two of these. */
	private int pageSize = 500;
	/**
	 * With the data sources divided among several services, how long one of them
	 * waits for the service that coordinates the update, or is waited for by it,
	 * before it is taken as gone.
	 */
	private Duration otherServicePatience = Duration.ofMinutes(5);
}
