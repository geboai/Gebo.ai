/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.controllers;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.notifications.model.NotificationChannel;
import ai.gebo.notifications.services.IGNotificationsService;
import ai.gebo.security.services.IGSecurityService;
import lombok.Data;

/** How the platform notifies the people who did not choose: the setup of the administrators. */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/admin/NotificationsAdminController")
public class NotificationsAdminController {
	private final IGNotificationsService notifications;
	private final IGSecurityService securityService;

	public NotificationsAdminController(IGNotificationsService notifications, IGSecurityService securityService) {
		this.notifications = notifications;
		this.securityService = securityService;
	}

	/** The default: what the configuration says, what an administrator chose, what holds. */
	@Data
	public static class NotificationsDefaultView {
		private NotificationChannel configured = null;
		/** Null when no administrator chose. */
		private NotificationChannel chosen = null;
		private NotificationChannel effective = null;
		/** Whether the platform's mail settings can send. */
		private boolean canEmail = false;
	}

	@Data
	public static class NotificationsDefaultChoice {
		private NotificationChannel channel = null;
	}

	@GetMapping(value = "getNotificationsDefault", produces = MediaType.APPLICATION_JSON_VALUE)
	public NotificationsDefaultView getNotificationsDefault() {
		final NotificationsDefaultView view = new NotificationsDefaultView();
		view.setConfigured(notifications.configuredDefaultChannel());
		view.setChosen(notifications.isDefaultChosen() ? notifications.defaultChannel() : null);
		view.setEffective(notifications.defaultChannel());
		view.setCanEmail(notifications.canEmail());
		return view;
	}

	@PostMapping(value = "setNotificationsDefault", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public NotificationsDefaultView setNotificationsDefault(@RequestBody NotificationsDefaultChoice choice) {
		if (choice == null || choice.getChannel() == null) {
			throw new IllegalArgumentException("The default is PLATFORM or USER_EMAIL");
		}
		notifications.setDefaultChannel(choice.getChannel(), securityService.getCurrentUser().getUsername());
		return getNotificationsDefault();
	}

	@PostMapping(value = "resetNotificationsDefault", produces = MediaType.APPLICATION_JSON_VALUE)
	public NotificationsDefaultView resetNotificationsDefault() {
		notifications.resetDefaultChannel();
		return getNotificationsDefault();
	}
}
