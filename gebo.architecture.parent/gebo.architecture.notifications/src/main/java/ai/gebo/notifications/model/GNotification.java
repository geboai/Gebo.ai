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
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.model.GUserMessage.MsgServerity;
import lombok.Data;

/**
 * What the platform, or one of its processes, tells one person. Published again by the
 * same source with the same key, it is the same notification, brought up to date: unread
 * again when what it says changed. Its type ({@link #notificationTypeId}) is what the
 * interface finds how to show it, and where a click on it goes, by: each edition and
 * each customization may add types, and aliases of them.
 * <p>
 * Kept {@value #KEPT_DAYS} days from when it last changed, then deleted by the database.
 */
@Data
@Document
@CompoundIndex(name = "of_the_user", def = "{'username': 1, 'updatedAt': -1}")
public class GNotification {
	public static final int KEPT_DAYS = 90;
	/** {@code username|source:key}. */
	@Id
	private String id = null;
	private String username = null;
	/** The type of notification: what shows it and opens it in the interface. */
	private String notificationTypeId = null;
	/** The part of the platform that publishes it. */
	private String source = null;
	/** What it is about, for its source: published again with the same key, it is updated. */
	private String key = null;
	private MsgServerity severity = MsgServerity.info;
	private String summary = null;
	private String detail = null;
	/** Where in the platform it takes, a path of the interface such as {@code /ui/...}; null when nowhere. */
	private String link = null;
	/** What its type needs to show or open it. */
	private Map<String, Object> data = new LinkedHashMap<String, Object>();
	private Date createdAt = null;
	@Indexed(expireAfter = "90d")
	private Date updatedAt = null;
	/** When the person read it; null while unread. */
	private Date readAt = null;
	/** When it was e-mailed to the person; null when it was not. */
	private Date emailedAt = null;
	/** Why it could not be e-mailed, when the person's preference said so. */
	private String emailFailure = null;

	public static String idOf(String username, String source, String key) {
		return username + "|" + source + ":" + key;
	}
}
