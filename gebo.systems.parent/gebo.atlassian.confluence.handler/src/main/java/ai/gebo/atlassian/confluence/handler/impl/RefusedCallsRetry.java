/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.atlassian.confluence.handler.impl;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

/**
 * Reads again what Confluence refused to give because it was asked too much (429),
 * after the time it says (Retry-After), or after 1, 2, 4... seconds when it says none.
 * The waits without an answer in between are {@link #MAX_WAIT_MILLIS} at most, then the
 * refusal is given as it is: a site that keeps refusing does not take the time of the
 * whole search.
 */
class RefusedCallsRetry implements ClientHttpRequestInterceptor {
	private static final Logger LOGGER = LoggerFactory.getLogger(RefusedCallsRetry.class);
	static final long MAX_WAIT_MILLIS = 20000L;

	/** The time waited since the last answer. */
	private final AtomicLong waited = new AtomicLong();

	@Override
	public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
			throws IOException {
		ClientHttpResponse response = execution.execute(request, body);
		for (long pause = 1000L; refused(response); pause *= 2) {
			final long wait = waitOf(response.getHeaders(), pause);
			if (!HttpMethod.GET.equals(request.getMethod()) || waited.addAndGet(wait) > MAX_WAIT_MILLIS) {
				return response;
			}
			LOGGER.warn("Confluence refused " + request.getURI().getPath() + ", asked too much: asking again in " + wait
					+ " ms");
			response.close();
			pause(wait);
			response = execution.execute(request, body);
		}
		waited.set(0L);
		return response;
	}

	private static boolean refused(ClientHttpResponse response) throws IOException {
		return response.getStatusCode().value() == HttpStatus.TOO_MANY_REQUESTS.value();
	}

	private static long waitOf(HttpHeaders headers, long otherwise) {
		final String seconds = headers.getFirst(HttpHeaders.RETRY_AFTER);
		return seconds != null && seconds.matches("[1-9]\\d{0,8}") ? Long.parseLong(seconds) * 1000L : otherwise;
	}

	private static void pause(long millis) throws IOException {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new InterruptedIOException("interrupted waiting to ask Confluence again");
		}
	}
}
