/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.services;

import java.util.Collection;
import java.util.List;

import ai.gebo.notifications.model.GNotification;
import ai.gebo.notifications.model.NotificationChannel;

/**
 * Notifications to people: always in their notifications panel, and by e-mail too when
 * their preference, or the platform's default, says so.
 */
public interface IGNotificationsService {
	/**
	 * Notifies people. A person who has this notification already (the same source and
	 * key) has it brought up to date, unread again when what it says changed; only then
	 * is it e-mailed again. Unknown or empty names are left out.
	 *
	 * @return the notifications as each person has them now
	 */
	public List<GNotification> notify(Collection<String> usernames, GNotificationPublication publication);

	/** Takes a notification back from everybody who has it: what it told is over. */
	public void retract(String source, String key);

	/** A person's notifications, newest first. */
	public List<GNotification> notificationsOf(String username);

	public long unreadCountOf(String username);

	/** Marks a person's notifications read; the codes of other people's are left alone. @return how many */
	public int markRead(String username, Collection<String> ids);

	public int markAllRead(String username);

	/** How the people who did not choose are notified. */
	public NotificationChannel defaultChannel();

	/** What the configuration says, before an administrator chose. */
	public NotificationChannel configuredDefaultChannel();

	/** Whether an administrator chose the default, over the configuration's. */
	public boolean isDefaultChosen();

	public void setDefaultChannel(NotificationChannel channel, String by);

	/** Goes back to the configuration's default. */
	public void resetDefaultChannel();

	/** What a person chose; null when they did not, and the default holds. */
	public NotificationChannel preferenceOf(String username);

	/** Sets what a person chose; null goes back to the platform's default. */
	public void setPreference(String username, NotificationChannel channel);

	/** How a person is notified now: their choice, else the default. */
	public NotificationChannel channelOf(String username);

	/** Whether notifications can be e-mailed: the platform's mail settings can send. */
	public boolean canEmail();
}
