/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.services.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.multithreading.IGeboThreadManager;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.notifications.config.GeboNotificationsConfig;
import ai.gebo.notifications.model.GNotification;
import ai.gebo.notifications.model.GNotificationPreference;
import ai.gebo.notifications.model.GNotificationsDefault;
import ai.gebo.notifications.model.NotificationChannel;
import ai.gebo.notifications.repositories.NotificationPreferenceRepository;
import ai.gebo.notifications.repositories.NotificationRepository;
import ai.gebo.notifications.repositories.NotificationsDefaultRepository;
import ai.gebo.notifications.services.GNotificationPublication;
import ai.gebo.notifications.services.IGNotificationsService;
import ai.gebo.security.model.User;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.services.IGPlatformMailSender;
import ai.gebo.system.messages.model.SystemMessageAudience;
import ai.gebo.system.messages.services.IGSystemMessagesService;
import ai.gebo.system.messages.services.SystemMessagePublication;

/**
 * The notifications, kept per person and e-mailed after they are kept, on a thread of
 * the platform: who publishes is never held up by a mail server. A notification that
 * could not be e-mailed says why, and is in the panel all the same.
 */
@Service
public class GNotificationsServiceImpl implements IGNotificationsService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GNotificationsServiceImpl.class);
	/** What the administrators are told by, when notifications cannot be e-mailed. */
	public static final String SOURCE = "NOTIFICATIONS";
	static final String NO_MAIL_KEY = "mail-not-configured";
	static final String NO_MAIL = "The platform's mail settings cannot send";
	static final String NO_ADDRESS = "The person has no e-mail address";

	private final NotificationRepository notifications;
	private final NotificationPreferenceRepository preferences;
	private final NotificationsDefaultRepository defaults;
	private final UserRepository users;
	private final IGPlatformMailSender mail;
	private final GeboNotificationsConfig config;
	private final ObjectProvider<MongoTemplate> mongoTemplate;
	private final ObjectProvider<IGeboThreadManager> threads;
	private final ObjectProvider<IGSystemMessagesService> systemMessages;
	/** Whether the administrators were told this run that notifications cannot be e-mailed. */
	private final AtomicBoolean toldOfNoMail = new AtomicBoolean(false);

	public GNotificationsServiceImpl(NotificationRepository notifications,
			NotificationPreferenceRepository preferences, NotificationsDefaultRepository defaults,
			UserRepository users, IGPlatformMailSender mail, GeboNotificationsConfig config,
			ObjectProvider<MongoTemplate> mongoTemplate, ObjectProvider<IGeboThreadManager> threads,
			ObjectProvider<IGSystemMessagesService> systemMessages) {
		this.notifications = notifications;
		this.preferences = preferences;
		this.defaults = defaults;
		this.users = users;
		this.mail = mail;
		this.config = config;
		this.mongoTemplate = mongoTemplate;
		this.threads = threads;
		this.systemMessages = systemMessages;
	}

	@Override
	public List<GNotification> notify(Collection<String> usernames, GNotificationPublication publication) {
		if (publication == null || blank(publication.getSource()) || blank(publication.getKey())
				|| blank(publication.getNotificationTypeId()) || blank(publication.getSummary())) {
			throw new IllegalArgumentException("A notification has a type, a source, a key and a summary");
		}
		final List<GNotification> kept = new ArrayList<GNotification>();
		final Set<String> named = new LinkedHashSet<String>();
		if (usernames != null) {
			for (String username : usernames) {
				if (!blank(username)) {
					named.add(username.strip());
				}
			}
		}
		final Date now = new Date();
		for (String username : named) {
			final User user = users.findById(username).orElse(null);
			if (user == null) {
				LOGGER.warn("A notification of " + publication.getSource() + " about " + publication.getKey()
						+ " is for nobody known as " + username + ": left out");
				continue;
			}
			final String id = GNotification.idOf(username, publication.getSource(), publication.getKey());
			final GNotification had = notifications.findById(id).orElse(null);
			final boolean changed = had == null || !sameAs(had, publication);
			final GNotification notification = had != null ? had : new GNotification();
			notification.setId(id);
			notification.setUsername(username);
			notification.setSource(publication.getSource());
			notification.setKey(publication.getKey());
			if (changed) {
				notification.setNotificationTypeId(publication.getNotificationTypeId());
				notification.setSeverity(publication.getSeverity() != null ? publication.getSeverity() : MsgServerity.info);
				notification.setSummary(publication.getSummary());
				notification.setDetail(publication.getDetail());
				notification.setLink(publication.getLink());
				notification.setData(publication.getData() != null
						? new LinkedHashMap<String, Object>(publication.getData())
						: new LinkedHashMap<String, Object>());
				if (notification.getCreatedAt() == null) {
					notification.setCreatedAt(now);
				}
				notification.setUpdatedAt(now);
				notification.setReadAt(null);
				notification.setEmailedAt(null);
				notification.setEmailFailure(null);
			}
			final GNotification saved = notifications.save(notification);
			kept.add(saved);
			if (changed && channelOf(username) == NotificationChannel.USER_EMAIL) {
				emailed(saved, user);
			}
		}
		return kept;
	}

	private static boolean sameAs(GNotification had, GNotificationPublication publication) {
		return Objects.equals(had.getNotificationTypeId(), publication.getNotificationTypeId())
				&& had.getSeverity() == (publication.getSeverity() != null ? publication.getSeverity() : MsgServerity.info)
				&& Objects.equals(had.getSummary(), publication.getSummary())
				&& Objects.equals(had.getDetail(), publication.getDetail())
				&& Objects.equals(had.getLink(), publication.getLink())
				&& Objects.equals(had.getData() != null ? had.getData() : new LinkedHashMap<String, Object>(),
						publication.getData() != null ? publication.getData() : new LinkedHashMap<String, Object>());
	}

	/** E-mails a notification kept, or says on it why it is not. */
	private void emailed(GNotification notification, User user) {
		if (!mail.isConfigured()) {
			markEmail(notification.getId(), null, NO_MAIL);
			tellOfNoMail();
			return;
		}
		final String address = user.getEmail();
		if (blank(address)) {
			markEmail(notification.getId(), null, NO_ADDRESS);
			return;
		}
		final String subject = notification.getSummary();
		final String text = textOf(notification);
		final Runnable send = () -> {
			try {
				mail.send(address.strip(), subject, text, null);
				markEmail(notification.getId(), new Date(), null);
			} catch (RuntimeException refused) {
				LOGGER.warn("The notification " + notification.getId() + " could not be e-mailed: "
						+ refused.getMessage());
				markEmail(notification.getId(), null, refused.getMessage());
			}
		};
		final IGeboThreadManager manager = threads.getIfAvailable();
		final ExecutorService executor = manager != null ? manager.getExecutorService() : null;
		if (executor != null) {
			executor.submit(send);
		} else {
			send.run();
		}
	}

	/** The text of the e-mail: what the notification says, and where to read it. */
	String textOf(GNotification notification) {
		final StringBuilder text = new StringBuilder(notification.getSummary());
		if (!blank(notification.getDetail())) {
			text.append("\n\n").append(notification.getDetail().strip());
		}
		final String base = mail.reachableBaseAddress();
		if (base != null) {
			final String link = !blank(notification.getLink()) ? notification.getLink().strip() : "/ui/notifications";
			text.append("\n\n").append(link.startsWith("http") ? link : base + (link.startsWith("/") ? "" : "/") + link);
		}
		return text.toString();
	}

	private void markEmail(String id, Date emailedAt, String failure) {
		final MongoTemplate mongo = mongoTemplate.getIfAvailable();
		if (mongo != null) {
			mongo.updateFirst(Query.query(Criteria.where("_id").is(id)),
					new Update().set("emailedAt", emailedAt).set("emailFailure", failure), GNotification.class);
			return;
		}
		notifications.findById(id).ifPresent(notification -> {
			notification.setEmailedAt(emailedAt);
			notification.setEmailFailure(failure);
			notifications.save(notification);
		});
	}

	/** The administrators are told, once each time the platform starts, that the mail settings cannot send. */
	private void tellOfNoMail() {
		final IGSystemMessagesService messages = systemMessages.getIfAvailable();
		if (messages == null || !toldOfNoMail.compareAndSet(false, true)) {
			return;
		}
		try {
			messages.publish(new SystemMessagePublication(SOURCE, NO_MAIL_KEY, MsgServerity.warn,
					"Notifications are not e-mailed",
					"Some people are to be notified by e-mail, but the platform's mail settings (ai.gebo.userflows: the"
							+ " mail server, its port and the sender) cannot send. They find their notifications in the"
							+ " platform only.",
					SystemMessageAudience.ADMINS, true, null));
		} catch (RuntimeException failed) {
			LOGGER.warn("The administrators could not be told that notifications are not e-mailed: "
					+ failed.getMessage());
		}
	}

	@Override
	public void retract(String source, String key) {
		if (blank(source) || blank(key)) {
			return;
		}
		notifications.deleteAll(notifications.findBySourceAndKey(source, key));
	}

	@Override
	public List<GNotification> notificationsOf(String username) {
		if (blank(username)) {
			return List.of();
		}
		return notifications.findByUsernameOrderByUpdatedAtDesc(username.strip(),
				PageRequest.of(0, Math.max(1, config.getMostShown())));
	}

	@Override
	public long unreadCountOf(String username) {
		return blank(username) ? 0L : notifications.countByUsernameAndReadAtIsNull(username.strip());
	}

	@Override
	public int markRead(String username, Collection<String> ids) {
		if (blank(username) || ids == null) {
			return 0;
		}
		int marked = 0;
		final Date now = new Date();
		for (String id : new LinkedHashSet<String>(ids)) {
			final GNotification notification = id != null ? notifications.findById(id).orElse(null) : null;
			if (notification == null || !username.strip().equals(notification.getUsername())
					|| notification.getReadAt() != null) {
				continue;
			}
			notification.setReadAt(now);
			notifications.save(notification);
			marked++;
		}
		return marked;
	}

	@Override
	public int markAllRead(String username) {
		if (blank(username)) {
			return 0;
		}
		final Date now = new Date();
		final List<GNotification> unread = notifications.findByUsernameAndReadAtIsNull(username.strip());
		for (GNotification notification : unread) {
			notification.setReadAt(now);
		}
		notifications.saveAll(unread);
		return unread.size();
	}

	@Override
	public NotificationChannel defaultChannel() {
		final GNotificationsDefault chosen = defaults.findById(GNotificationsDefault.THE_DEFAULT).orElse(null);
		return chosen != null && chosen.getChannel() != null ? chosen.getChannel() : configuredDefaultChannel();
	}

	@Override
	public NotificationChannel configuredDefaultChannel() {
		return config.getDefaultChannel() != null ? config.getDefaultChannel() : NotificationChannel.PLATFORM;
	}

	@Override
	public boolean isDefaultChosen() {
		final GNotificationsDefault chosen = defaults.findById(GNotificationsDefault.THE_DEFAULT).orElse(null);
		return chosen != null && chosen.getChannel() != null;
	}

	@Override
	public void setDefaultChannel(NotificationChannel channel, String by) {
		if (channel == null) {
			throw new IllegalArgumentException("The default is PLATFORM or USER_EMAIL");
		}
		final GNotificationsDefault chosen = new GNotificationsDefault();
		chosen.setChannel(channel);
		chosen.setUpdatedBy(by);
		chosen.setUpdatedAt(new Date());
		defaults.save(chosen);
		LOGGER.info("The default of the notifications is " + channel + ", as " + by + " chose");
	}

	@Override
	public void resetDefaultChannel() {
		defaults.deleteById(GNotificationsDefault.THE_DEFAULT);
	}

	@Override
	public NotificationChannel preferenceOf(String username) {
		if (blank(username)) {
			return null;
		}
		final GNotificationPreference preference = preferences.findById(username.strip()).orElse(null);
		return preference != null ? preference.getChannel() : null;
	}

	@Override
	public void setPreference(String username, NotificationChannel channel) {
		if (blank(username)) {
			throw new IllegalArgumentException("A preference is of a person");
		}
		if (channel == null) {
			preferences.deleteById(username.strip());
			return;
		}
		final GNotificationPreference preference = new GNotificationPreference();
		preference.setUsername(username.strip());
		preference.setChannel(channel);
		preference.setUpdatedAt(new Date());
		preferences.save(preference);
	}

	@Override
	public NotificationChannel channelOf(String username) {
		final NotificationChannel chosen = preferenceOf(username);
		return chosen != null ? chosen : defaultChannel();
	}

	@Override
	public boolean canEmail() {
		return mail.isConfigured();
	}

	private static boolean blank(String value) {
		return value == null || value.isBlank();
	}
}
