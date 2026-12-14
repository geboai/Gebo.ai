/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

/**
 * How the platform notifies the people who did not choose, as an administrator set it;
 * with none, the configuration's default ({@code ai.gebo.notifications.default-channel}).
 */
@Data
@Document
public class GNotificationsDefault {
	public static final String THE_DEFAULT = "default";
	@Id
	private String id = THE_DEFAULT;
	private NotificationChannel channel = null;
	private String updatedBy = null;
	private Date updatedAt = null;
}
