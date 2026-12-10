/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.content_changes_notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * How the data sources are polled for the changes of their documents
 * ({@code ai.gebo.content-changes-check.*}). The schedule of the service reads
 * {@code sweepPeriodMillis} (default 5 s) and {@code sweepInitialDelayMillis}
 * (default 30 s) there too: how often it looks for the polls that are due.
 */
@Configuration
@ConfigurationProperties(prefix = "ai.gebo.content-changes-check")
@Data
public class ContentChangesCheckConfig {
	/** The shortest polling period a subscription can ask for, in minutes. */
	private long minPollingPeriod = 10l;
}
