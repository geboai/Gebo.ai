/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.search.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;

/**
 * The connection test of a web search provider's settings, run before they are
 * saved, as the content systems test theirs: one search with the settings, its
 * failure told to the administrator in the {@link OperationStatus} returned, so the
 * settings are fixed in the form and nothing wrong is stored.
 * <p>
 * The provider's own client makes the call ({@link Probe}); this class turns what
 * went wrong into messages: a refused API key (401, 403), no search API at the
 * address (404), the quota used up (429), an error of the provider (5xx), a server
 * that cannot be reached, a value missing.
 */
public final class WebSearchConnectionCheck {
	private static final Logger LOGGER = LoggerFactory.getLogger(WebSearchConnectionCheck.class);
	/** The text searched by the connection test: one search per save */
	public static final String TEST_QUERY = "Gebo.ai";

	/** One search with the settings being saved, made by the provider's client */
	@FunctionalInterface
	public interface Probe {
		void search() throws Exception;
	}

	private WebSearchConnectionCheck() {
	}

	/**
	 * Runs the probe and tells its outcome.
	 *
	 * @param provider    the provider's name, as the administrator knows it
	 * @param subject     what is being saved, the result of the status returned
	 * @param probe       the test search
	 * @param refusedHint what to check when the provider refuses the call (401-403)
	 * @return the status, with a success message or the error messages
	 */
	public static <T> OperationStatus<T> check(String provider, T subject, Probe probe, String refusedHint) {
		final OperationStatus<T> status = new OperationStatus<T>();
		status.setResult(subject);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Testing the " + provider + " web search settings with one search");
		}
		try {
			probe.search();
			LOGGER.debug("The " + provider + " web search settings answered the test search");
			status.getMessages().add(GUserMessage.successMessage(provider + " connected",
					provider + " answered a test search with these settings"));
		} catch (IllegalArgumentException e) {
			LOGGER.debug("The " + provider + " web search settings miss a value: " + e.getMessage());
			status.getMessages().add(GUserMessage.errorMessage("Missing value", e.getMessage()));
		} catch (Exception e) {
			// some providers take the key in the url, which the HTTP errors quote: the
			// log line and the message keep it masked, the stack trace only at DEBUG
			LOGGER.warn("The " + provider + " web search settings test failed: " + masked(describe(e)));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The " + provider + " web search settings test failure", e);
			}
			status.getMessages().add(failure(provider, e, refusedHint));
		}
		return status;
	}

	/** A status refusing the settings before any search, for one error message */
	public static <T> OperationStatus<T> refused(T subject, String summary, String detail) {
		final OperationStatus<T> status = new OperationStatus<T>();
		status.setResult(subject);
		status.getMessages().add(GUserMessage.errorMessage(summary, detail));
		return status;
	}

	/** The status of settings saved after the test: what was saved, with the test's messages */
	public static <T> OperationStatus<T> saved(OperationStatus<?> tested, T saved) {
		final OperationStatus<T> status = new OperationStatus<T>();
		status.setResult(saved);
		status.getMessages().addAll(tested.getMessages());
		return status;
	}

	/** The message of a failed test search */
	static GUserMessage failure(String provider, Throwable error, String refusedHint) {
		final Integer code = statusCodeOf(error);
		if (code != null) {
			if (code == 401 || code == 403) {
				return GUserMessage.errorMessage(provider + " refused the settings",
						provider + " answered " + code + ": " + refusedHint);
			}
			if (code == 404) {
				return GUserMessage.errorMessage("No " + provider + " search API there",
						provider + " answered 404: check the address of the search service");
			}
			if (code == 429) {
				return GUserMessage.errorMessage(provider + " quota used up", provider
						+ " answered 429, too many requests: the quota of this API key is used up, or try again later");
			}
			if (code >= 500) {
				return GUserMessage.errorMessage(provider + " error",
						provider + " answered " + code + ": its service has a problem, try again later");
			}
			return GUserMessage.errorMessage(provider + " refused the test search",
					provider + " answered " + code + " to the test search");
		}
		if (causedBy(error, ResourceAccessException.class) || causedBy(error, java.io.IOException.class)) {
			return GUserMessage.errorMessage("Cannot reach " + provider,
					"The Gebo.ai server cannot reach " + provider + ": check the address and the network");
		}
		return GUserMessage.errorMessage("Cannot test " + provider, masked(describe(rootCause(error))));
	}

	/** The url query parameters that carry a key, as some providers take it (api_key=..., key=...) */
	private static final java.util.regex.Pattern KEY_PARAMETER = java.util.regex.Pattern
			.compile("(?i)([?&](?:api_key|apikey|key|token|access_token)=)[^&\\s\"']+");

	/** The text with the value of every key-carrying url parameter masked */
	static String masked(String text) {
		return text == null ? null : KEY_PARAMETER.matcher(text).replaceAll("$1***");
	}

	private static String describe(Throwable error) {
		return error.getClass().getSimpleName() + (error.getMessage() != null ? ": " + error.getMessage() : "");
	}

	/**
	 * The HTTP status of the failure: from the HTTP client's exception in the
	 * causes, or the "401 UNAUTHORIZED" kind of message the REST wrapper's own
	 * exceptions carry.
	 */
	static Integer statusCodeOf(Throwable error) {
		for (Throwable t = error; t != null; t = t.getCause() == t ? null : t.getCause()) {
			if (t instanceof RestClientResponseException response) {
				return response.getStatusCode().value();
			}
		}
		for (Throwable t = error; t != null; t = t.getCause() == t ? null : t.getCause()) {
			final String message = t.getMessage();
			if (message != null && message.length() >= 3 && message.substring(0, 3).chars().allMatch(Character::isDigit)
					&& (message.length() == 3 || message.charAt(3) == ' ')) {
				final int code = Integer.parseInt(message.substring(0, 3));
				if (code >= 400 && code <= 599) {
					return code;
				}
			}
		}
		return null;
	}

	private static boolean causedBy(Throwable error, Class<? extends Throwable> type) {
		for (Throwable t = error; t != null; t = t.getCause() == t ? null : t.getCause()) {
			if (type.isInstance(t)) {
				return true;
			}
		}
		return false;
	}

	private static Throwable rootCause(Throwable error) {
		Throwable t = error;
		while (t.getCause() != null && t.getCause() != t) {
			t = t.getCause();
		}
		return t;
	}
}
