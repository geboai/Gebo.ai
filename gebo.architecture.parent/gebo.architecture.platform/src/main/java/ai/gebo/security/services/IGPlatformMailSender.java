/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services;

/**
 * Sends an e-mail from the platform, through its own mail settings: the SMTP server
 * the community edition uses for the activation of accounts and the forgotten
 * passwords ({@code ai.gebo.userflows}). Any part of the platform may send with it
 * (the notifications do); whether it can is asked first.
 */
public interface IGPlatformMailSender {
	/**
	 * Whether the platform's mail settings can send: a server, a port and a sender
	 * are set, and a user name has its password.
	 */
	public boolean isConfigured();

	/** The address the platform is reached at by its users, for the links in an e-mail; null when unknown. */
	public String reachableBaseAddress();

	/**
	 * Sends an e-mail to one address.
	 *
	 * @param to      the address
	 * @param subject the subject
	 * @param text    the text, plain
	 * @param html    the same text as HTML, or null for plain text only
	 * @throws IllegalStateException when the mail settings cannot send
	 *                               ({@link #isConfigured()})
	 * @throws PlatformMailException when the server refused it
	 */
	public void send(String to, String subject, String text, String html);

	/** An e-mail the mail server did not take. */
	public static class PlatformMailException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		public PlatformMailException(String message, Throwable cause) {
			super(message, cause);
		}
	}
}
