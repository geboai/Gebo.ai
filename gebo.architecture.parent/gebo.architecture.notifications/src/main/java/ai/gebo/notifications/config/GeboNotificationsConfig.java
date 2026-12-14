/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import ai.gebo.notifications.model.NotificationChannel;
import lombok.Data;

/** The notifications' configuration: the default until an administrator chooses one. */
@Configuration
@ConfigurationProperties(prefix = "ai.gebo.notifications")
@Data
public class GeboNotificationsConfig {
	/** How the people who did not choose are notified, until an administrator sets it. */
	private NotificationChannel defaultChannel = NotificationChannel.PLATFORM;
	/** The most notifications a person is shown at once, newest first. */
	private int mostShown = 200;
}
