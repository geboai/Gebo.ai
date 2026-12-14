/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.services;

import java.util.LinkedHashMap;
import java.util.Map;

import ai.gebo.model.GUserMessage.MsgServerity;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * A notification to publish: of a type, from a source, about a key. Publishing again
 * with the same source and key updates what each person has.
 */
@Data
@Accessors(chain = true)
public class GNotificationPublication {
	private String notificationTypeId = null;
	private String source = null;
	private String key = null;
	private MsgServerity severity = MsgServerity.info;
	private String summary = null;
	private String detail = null;
	private String link = null;
	private Map<String, Object> data = new LinkedHashMap<String, Object>();

	public static GNotificationPublication of(String notificationTypeId, String source, String key, String summary) {
		return new GNotificationPublication().setNotificationTypeId(notificationTypeId).setSource(source).setKey(key)
				.setSummary(summary);
	}
}
