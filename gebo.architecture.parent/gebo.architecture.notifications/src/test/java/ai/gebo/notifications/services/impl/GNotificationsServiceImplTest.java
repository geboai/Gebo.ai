/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.mongodb.core.MongoTemplate;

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
import ai.gebo.security.model.User;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.services.IGPlatformMailSender;
import ai.gebo.system.messages.services.IGSystemMessagesService;
import ai.gebo.system.messages.services.SystemMessagePublication;

/** What a person is notified of, how, and what becomes of it. */
public class GNotificationsServiceImplTest {
	private final Map<String, GNotification> kept = new LinkedHashMap<String, GNotification>();
	private final Map<String, GNotificationPreference> chosen = new LinkedHashMap<String, GNotificationPreference>();
	private final Map<String, GNotificationsDefault> defaultsKept = new LinkedHashMap<String, GNotificationsDefault>();
	private final List<String> sent = new ArrayList<String>();
	private IGPlatformMailSender mail;
	private IGSystemMessagesService messages;
	private GeboNotificationsConfig config;
	private GNotificationsServiceImpl service;

	@SuppressWarnings("unchecked")
	private static <T> ObjectProvider<T> providing(T value) {
		final ObjectProvider<T> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(value);
		return provider;
	}

	private static User user(String username, String email) {
		final User user = new User();
		user.setUsername(username);
		user.setEmail(email);
		return user;
	}

	@BeforeEach
	public void aPlatformWithTwoPeople() {
		final NotificationRepository notifications = mock(NotificationRepository.class);
		when(notifications.save(any(GNotification.class))).thenAnswer(call -> {
			final GNotification notification = call.getArgument(0);
			kept.put(notification.getId(), notification);
			return notification;
		});
		when(notifications.findById(anyString())).thenAnswer(call -> Optional.ofNullable(kept.get(call.<String>getArgument(0))));
		when(notifications.findByUsernameOrderByUpdatedAtDesc(anyString(), any())).thenAnswer(call -> kept.values().stream()
				.filter(x -> x.getUsername().equals(call.getArgument(0)))
				.sorted(Comparator.comparing(GNotification::getUpdatedAt).reversed()).toList());
		when(notifications.countByUsernameAndReadAtIsNull(anyString())).thenAnswer(call -> kept.values().stream()
				.filter(x -> x.getUsername().equals(call.getArgument(0)) && x.getReadAt() == null).count());
		when(notifications.findByUsernameAndReadAtIsNull(anyString())).thenAnswer(call -> kept.values().stream()
				.filter(x -> x.getUsername().equals(call.getArgument(0)) && x.getReadAt() == null).toList());
		when(notifications.findBySourceAndKey(anyString(), anyString())).thenAnswer(call -> kept.values().stream()
				.filter(x -> x.getSource().equals(call.getArgument(0)) && x.getKey().equals(call.getArgument(1)))
				.toList());
		org.mockito.Mockito.doAnswer(call -> {
			for (GNotification gone : new ArrayList<GNotification>(call.<List<GNotification>>getArgument(0))) {
				kept.remove(gone.getId());
			}
			return null;
		}).when(notifications).deleteAll(any());
		final NotificationPreferenceRepository preferences = mock(NotificationPreferenceRepository.class);
		when(preferences.save(any(GNotificationPreference.class))).thenAnswer(call -> {
			final GNotificationPreference preference = call.getArgument(0);
			chosen.put(preference.getUsername(), preference);
			return preference;
		});
		when(preferences.findById(anyString())).thenAnswer(call -> Optional.ofNullable(chosen.get(call.<String>getArgument(0))));
		org.mockito.Mockito.doAnswer(call -> chosen.remove(call.<String>getArgument(0))).when(preferences).deleteById(anyString());
		final NotificationsDefaultRepository defaults = mock(NotificationsDefaultRepository.class);
		when(defaults.save(any(GNotificationsDefault.class))).thenAnswer(call -> {
			final GNotificationsDefault value = call.getArgument(0);
			defaultsKept.put(value.getId(), value);
			return value;
		});
		when(defaults.findById(anyString())).thenAnswer(call -> Optional.ofNullable(defaultsKept.get(call.<String>getArgument(0))));
		org.mockito.Mockito.doAnswer(call -> defaultsKept.remove(call.<String>getArgument(0))).when(defaults).deleteById(anyString());
		final UserRepository users = mock(UserRepository.class);
		when(users.findById(anyString())).thenReturn(Optional.empty());
		when(users.findById("anna")).thenReturn(Optional.of(user("anna", "anna@example.com")));
		when(users.findById("bruno")).thenReturn(Optional.of(user("bruno", null)));
		mail = mock(IGPlatformMailSender.class);
		when(mail.isConfigured()).thenReturn(true);
		when(mail.reachableBaseAddress()).thenReturn("https://gebo.example.com");
		org.mockito.Mockito.doAnswer(call -> {
			sent.add(call.getArgument(0) + "|" + call.getArgument(1) + "|" + call.getArgument(2));
			return null;
		}).when(mail).send(anyString(), anyString(), anyString(), any());
		messages = mock(IGSystemMessagesService.class);
		config = new GeboNotificationsConfig();
		// no thread manager: the e-mail is sent by the caller, as the test reads it at once
		service = new GNotificationsServiceImpl(notifications, preferences, defaults, users, mail, config,
				providing((MongoTemplate) null), providing((IGeboThreadManager) null), providing(messages));
	}

	private static GNotificationPublication theRun(String summary) {
		return GNotificationPublication.of("bpmn-notify", "BPMN", "run-1:tell", summary).setDetail("Invoice 7")
				.setLink("/ui/bpmn-instance?id=run-1").setSeverity(MsgServerity.warn);
	}

	@Test
	public void eachPersonHasTheNotificationInThePanelAndNobodyUnknown() {
		final List<GNotification> notified = service.notify(List.of("anna", " bruno ", "anna", "ghost", " "),
				theRun("The invoice is late"));
		assertThat(notified).extracting(GNotification::getUsername).containsExactly("anna", "bruno");
		final GNotification anna = service.notificationsOf("anna").get(0);
		assertThat(anna.getId()).isEqualTo("anna|BPMN:run-1:tell");
		assertThat(anna.getNotificationTypeId()).isEqualTo("bpmn-notify");
		assertThat(anna.getSeverity()).isEqualTo(MsgServerity.warn);
		assertThat(anna.getLink()).isEqualTo("/ui/bpmn-instance?id=run-1");
		assertThat(anna.getCreatedAt()).isNotNull();
		assertThat(anna.getReadAt()).isNull();
		assertThat(service.unreadCountOf("anna")).isEqualTo(1L);
		// the platform only, by default: nothing e-mailed
		assertThat(sent).isEmpty();
		assertThatThrownBy(() -> service.notify(List.of("anna"), GNotificationPublication.of(null, "BPMN", "k", "s")))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	public void publishedAgainItIsTheSameNotificationUnreadAgainOnlyWhenItChanged() {
		service.notify(List.of("anna"), theRun("The invoice is late"));
		service.markAllRead("anna");
		assertThat(service.unreadCountOf("anna")).isZero();
		service.notify(List.of("anna"), theRun("The invoice is late"));
		assertThat(kept).hasSize(1);
		assertThat(service.unreadCountOf("anna")).as("nothing changed").isZero();
		service.notify(List.of("anna"), theRun("The invoice is very late"));
		assertThat(kept).hasSize(1);
		assertThat(service.unreadCountOf("anna")).isEqualTo(1L);
		assertThat(service.notificationsOf("anna").get(0).getSummary()).isEqualTo("The invoice is very late");
	}

	@Test
	public void byEmailTooWhenThePersonOrThePlatformSaysSo() {
		service.setPreference("anna", NotificationChannel.USER_EMAIL);
		service.notify(List.of("anna"), theRun("The invoice is late"));
		assertThat(sent).containsExactly("anna@example.com|The invoice is late|The invoice is late\n\nInvoice 7"
				+ "\n\nhttps://gebo.example.com/ui/bpmn-instance?id=run-1");
		// unchanged, it is not e-mailed again
		service.notify(List.of("anna"), theRun("The invoice is late"));
		assertThat(sent).hasSize(1);
		// the platform's default: bruno has no address, so he has it in the panel only, saying why
		service.setDefaultChannel(NotificationChannel.USER_EMAIL, "admin");
		assertThat(service.defaultChannel()).isEqualTo(NotificationChannel.USER_EMAIL);
		assertThat(service.isDefaultChosen()).isTrue();
		service.notify(List.of("bruno"), theRun("The invoice is late"));
		assertThat(sent).hasSize(1);
		assertThat(kept.get("bruno|BPMN:run-1:tell").getEmailFailure()).isEqualTo(GNotificationsServiceImpl.NO_ADDRESS);
		// a person who chose the platform only is not e-mailed, whatever the default
		service.setPreference("anna", NotificationChannel.PLATFORM);
		service.notify(List.of("anna"), theRun("Paid"));
		assertThat(sent).hasSize(1);
		// back to the default
		service.setPreference("anna", null);
		assertThat(service.preferenceOf("anna")).isNull();
		assertThat(service.channelOf("anna")).isEqualTo(NotificationChannel.USER_EMAIL);
		service.resetDefaultChannel();
		assertThat(service.defaultChannel()).isEqualTo(NotificationChannel.PLATFORM);
		assertThat(service.isDefaultChosen()).isFalse();
		config.setDefaultChannel(NotificationChannel.USER_EMAIL);
		assertThat(service.channelOf("anna")).isEqualTo(NotificationChannel.USER_EMAIL);
	}

	@Test
	public void withNoMailServerItIsInThePanelOnlyAndTheAdministratorsAreToldOnce() {
		when(mail.isConfigured()).thenReturn(false);
		service.setPreference("anna", NotificationChannel.USER_EMAIL);
		service.notify(List.of("anna"), theRun("The invoice is late"));
		service.notify(List.of("anna"), theRun("The invoice is very late"));
		verify(mail, never()).send(anyString(), anyString(), anyString(), any());
		assertThat(kept.get("anna|BPMN:run-1:tell").getEmailFailure()).isEqualTo(GNotificationsServiceImpl.NO_MAIL);
		verify(messages, times(1)).publish(any(SystemMessagePublication.class));
		assertThat(service.canEmail()).isFalse();
	}

	@Test
	public void aServerThatRefusesLeavesItInThePanelSayingWhy() {
		org.mockito.Mockito.doThrow(new IGPlatformMailSender.PlatformMailException("refused", null)).when(mail)
				.send(anyString(), anyString(), anyString(), any());
		service.setPreference("anna", NotificationChannel.USER_EMAIL);
		service.notify(List.of("anna"), theRun("The invoice is late"));
		assertThat(kept.get("anna|BPMN:run-1:tell").getEmailFailure()).isEqualTo("refused");
		assertThat(kept.get("anna|BPMN:run-1:tell").getEmailedAt()).isNull();
	}

	@Test
	public void aPersonMarksOnlyTheirOwnReadAndWhatIsOverIsTakenBack() {
		service.notify(List.of("anna", "bruno"), theRun("The invoice is late"));
		assertThat(service.markRead("anna", List.of("bruno|BPMN:run-1:tell", "anna|BPMN:run-1:tell", "nothing")))
				.isEqualTo(1);
		assertThat(service.unreadCountOf("anna")).isZero();
		assertThat(service.unreadCountOf("bruno")).isEqualTo(1L);
		service.retract("BPMN", "run-1:tell");
		assertThat(kept).isEmpty();
		assertThat(service.notificationsOf("anna")).isEmpty();
	}

	@Test
	public void theDefaultIsOneOfTheTwo() {
		assertThatThrownBy(() -> service.setDefaultChannel(null, "admin")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> service.setPreference(" ", NotificationChannel.PLATFORM))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
