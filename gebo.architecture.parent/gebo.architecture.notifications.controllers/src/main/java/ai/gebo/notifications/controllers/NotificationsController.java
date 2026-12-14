/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.controllers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.notifications.model.GNotification;
import ai.gebo.notifications.model.NotificationChannel;
import ai.gebo.notifications.services.IGNotificationsService;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.services.IGSecurityService;
import lombok.Data;

/** The notifications of the signed-in user, and how they want to be notified. */
@RestController
@PreAuthorize("hasAnyRole('USER','ADMIN')")
@RequestMapping("/api/users/NotificationsController")
public class NotificationsController {
	private final IGNotificationsService notifications;
	private final IGSecurityService securityService;
	private final UserRepository users;

	public NotificationsController(IGNotificationsService notifications, IGSecurityService securityService,
			UserRepository users) {
		this.notifications = notifications;
		this.securityService = securityService;
		this.users = users;
	}

	/** The notifications to mark read, by their codes. */
	@Data
	public static class NotificationsToMark {
		private List<String> ids = new ArrayList<String>();
	}

	/** How the user is notified: what they chose, what the platform does for who did not, and whether it can e-mail. */
	@Data
	public static class NotificationPreferenceView {
		/** What the user chose; null when they did not, and the platform's default holds. */
		private NotificationChannel chosen = null;
		/** What the platform does for who did not choose. */
		private NotificationChannel platformDefault = null;
		/** How the user is notified now. */
		private NotificationChannel effective = null;
		/** Whether the platform's mail settings can send. */
		private boolean canEmail = false;
		/** Whether the user has an e-mail address. */
		private boolean hasEmail = false;
	}

	/** The user's choice; an empty channel goes back to the platform's default. */
	@Data
	public static class NotificationPreferenceChoice {
		private NotificationChannel channel = null;
	}

	private String username() {
		return securityService.getCurrentUser().getUsername();
	}

	/** The user's notifications, newest first. */
	@GetMapping(value = "getMyNotifications", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GNotification> getMyNotifications() {
		return notifications.notificationsOf(username());
	}

	@GetMapping(value = "getMyUnreadNotificationsCount", produces = MediaType.APPLICATION_JSON_VALUE)
	public long getMyUnreadNotificationsCount() {
		return notifications.unreadCountOf(username());
	}

	/** @return how many were marked read: notifications of other people are left alone */
	@PostMapping(value = "markMyNotificationsRead", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public int markMyNotificationsRead(@RequestBody NotificationsToMark marking) {
		return notifications.markRead(username(), marking != null ? marking.getIds() : List.of());
	}

	@PostMapping(value = "markAllMyNotificationsRead", produces = MediaType.APPLICATION_JSON_VALUE)
	public int markAllMyNotificationsRead() {
		return notifications.markAllRead(username());
	}

	@GetMapping(value = "getMyNotificationPreference", produces = MediaType.APPLICATION_JSON_VALUE)
	public NotificationPreferenceView getMyNotificationPreference() {
		final String username = username();
		final NotificationPreferenceView view = new NotificationPreferenceView();
		view.setChosen(notifications.preferenceOf(username));
		view.setPlatformDefault(notifications.defaultChannel());
		view.setEffective(notifications.channelOf(username));
		view.setCanEmail(notifications.canEmail());
		view.setHasEmail(users.findById(username).map(user -> user.getEmail() != null && !user.getEmail().isBlank())
				.orElse(false));
		return view;
	}

	@PostMapping(value = "setMyNotificationPreference", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public NotificationPreferenceView setMyNotificationPreference(@RequestBody NotificationPreferenceChoice choice) {
		notifications.setPreference(username(), choice != null ? choice.getChannel() : null);
		return getMyNotificationPreference();
	}
}
