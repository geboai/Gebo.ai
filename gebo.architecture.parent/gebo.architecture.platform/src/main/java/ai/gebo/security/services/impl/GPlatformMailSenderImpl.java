/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import ai.gebo.security.config.GeboUserWorkflowsConfig;
import ai.gebo.security.services.IGPlatformMailSender;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

/** The platform's mail settings ({@code ai.gebo.userflows}), as one sender. */
@Service
public class GPlatformMailSenderImpl implements IGPlatformMailSender {
	private final GeboUserWorkflowsConfig config;

	public GPlatformMailSenderImpl(GeboUserWorkflowsConfig config) {
		this.config = config;
	}

	@Override
	public boolean isConfigured() {
		return StringUtils.hasText(config.getMailServer()) && config.getMailPort() != null && config.getMailPort() > 0
				&& config.getMailPort() <= 65535 && StringUtils.hasText(config.getMailSender())
				&& StringUtils.hasText(config.getMailUserName()) == StringUtils.hasText(config.getMailPassword());
	}

	@Override
	public String reachableBaseAddress() {
		final String address = config.getGeboReachableBaseAddress();
		return StringUtils.hasText(address) ? address.trim().replaceAll("/+$", "") : null;
	}

	@Override
	public void send(String to, String subject, String text, String html) {
		if (!isConfigured()) {
			throw new IllegalStateException("The platform's mail settings cannot send: a server, a port and a sender are needed");
		}
		if (!StringUtils.hasText(to)) {
			throw new IllegalArgumentException("An e-mail is sent to an address");
		}
		try {
			final MimeMessage message = new MimeMessage(session());
			message.setFrom(new InternetAddress(config.getMailSender(), "Gebo.ai"));
			message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
			message.setSubject(subject != null ? subject : "", StandardCharsets.UTF_8.name());
			if (html == null) {
				message.setText(text != null ? text : "", StandardCharsets.UTF_8.name());
			} else if (text == null) {
				message.setContent(html, "text/html; charset=UTF-8");
			} else {
				final MimeMultipart alternatives = new MimeMultipart("alternative");
				final MimeBodyPart plain = new MimeBodyPart();
				plain.setText(text, StandardCharsets.UTF_8.name());
				final MimeBodyPart rich = new MimeBodyPart();
				rich.setContent(html, "text/html; charset=UTF-8");
				alternatives.addBodyPart(plain);
				alternatives.addBodyPart(rich);
				message.setContent(alternatives);
			}
			Transport.send(message);
		} catch (MessagingException | UnsupportedEncodingException refused) {
			throw new PlatformMailException("The e-mail to " + to + " could not be sent", refused);
		}
	}

	/** A session on the server of the mail settings, with their user when they name one. */
	Session session() {
		final Properties props = new Properties();
		props.put("mail.smtp.host", config.getMailServer());
		props.put("mail.smtp.port", String.valueOf(config.getMailPort()));
		final boolean authEnabled = StringUtils.hasText(config.getMailUserName());
		props.put("mail.smtp.auth", String.valueOf(authEnabled));
		props.put("mail.smtp.starttls.enable", String.valueOf(config.isMailStartTlsEnabled()));
		props.put("mail.smtp.starttls.required", "false");
		props.put("mail.smtp.connectiontimeout", String.valueOf(config.getConnectiontimeout()));
		props.put("mail.smtp.timeout", String.valueOf(config.getTimeout()));
		props.put("mail.smtp.writetimeout", String.valueOf(config.getWriteTimeout()));
		if (!authEnabled) {
			return Session.getInstance(props);
		}
		return Session.getInstance(props, new Authenticator() {
			@Override
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(config.getMailUserName(), config.getMailPassword());
			}
		});
	}
}
