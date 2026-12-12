/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.search.service;

import java.io.IOException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import ai.gebo.architecture.search.config.SearchCallsConfig;
import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.model.SystemSearchOutcome;
import ai.gebo.architecture.search.model.SystemSearchOutcome.Unavailability;
import ai.gebo.restintegration.abstraction.layer.GeboInvalidAccessException;
import ai.gebo.restintegration.abstraction.layer.GeboRemoteBackendErrorException;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.security.services.ReactiveIdentityUtil;
import jakarta.annotation.PreDestroy;

/**
 * Calls a search service on one system best effort, for every caller of the search
 * services (the agents' tools and search agents, the deep search, the search
 * controllers): the search runs as the calling user, waits at most the configured
 * timeout (coherent with a sloppy network), is tried again only when configured and
 * only for a failure that can pass, and never throws: what it gives is the results,
 * or why the system could not be searched, for the caller to tell the model or the
 * user.
 *
 * <p>
 * A search that does not answer within the timeout is left running on its own thread
 * (a blocking call cannot be interrupted): the web search providers' HTTP clients have
 * their own timeouts (see {@link SearchCallsConfig}), so their threads end.
 * </p>
 */
@Service
public class BestEffortSearchCalls {
	private static final Logger LOGGER = LoggerFactory.getLogger(BestEffortSearchCalls.class);
	/** Most causes looked through to tell why a search failed. */
	static final int MAX_CAUSES = 10;
	/** The HTTP status a REST integration error without cause starts its message with. */
	private static final Pattern LEADING_STATUS = Pattern.compile("^\\s*(\\d{3})\\b");

	private final SearchCallsConfig config;
	private final ExecutorService executor;
	/** Tells the administrators of the searchers of the open network that cannot be searched. */
	private OpenNetworkSearchFailuresNotifier failuresNotifier = null;

	@Autowired(required = false)
	public void setFailuresNotifier(OpenNetworkSearchFailuresNotifier failuresNotifier) {
		this.failuresNotifier = failuresNotifier;
	}

	public BestEffortSearchCalls(SearchCallsConfig config) {
		this.config = config;
		final AtomicInteger threads = new AtomicInteger();
		final ThreadFactory factory = runnable -> {
			final Thread thread = new Thread(runnable, "gebo-search-call-" + threads.incrementAndGet());
			thread.setDaemon(true);
			return thread;
		};
		this.executor = Executors.newCachedThreadPool(factory);
	}

	@PreDestroy
	void shutdown() {
		executor.shutdownNow();
	}

	/** A search on a system, given the parameters its client software applies. */
	@FunctionalInterface
	public interface SearchCall {
		List<SearchResult> run(SearchCallParameters parameters) throws Exception;
	}

	/** The parameters the search calls are made with (see {@link SearchCallsConfig}). */
	public SearchCallParameters parameters() {
		return SearchCallParameters.of(config);
	}

	/**
	 * Runs the search on the system as the current user, best effort, giving it the
	 * call parameters: tried again here only when the service does not apply the
	 * retries itself.
	 *
	 * @param system                the system searched
	 * @param callerId              who searches, for the logs
	 * @param serviceAppliesRetries whether the service retries itself (see
	 *                              {@link ISearchService#appliesRetries()})
	 * @param search                the search on the system
	 */
	public SystemSearchOutcome search(SearchableSystemMetaData<?, ?> system, String callerId,
			boolean serviceAppliesRetries, SearchCall search) {
		final SearchCallParameters parameters = parameters();
		final String code = system != null ? system.getCode() : null;
		final String name = system != null && system.getDescription() != null && !system.getDescription().isBlank()
				? system.getDescription()
				: code;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("search(...) caller:" + callerId + " system:" + code + " parameters:" + parameters
					+ (serviceAppliesRetries ? " (the service retries itself)" : ""));
		}
		return search(code, name, callerId, serviceAppliesRetries ? 0 : parameters.retries(),
				() -> search.run(parameters));
	}

	/**
	 * Runs the search on the system as the current user, best effort.
	 *
	 * @param system   the system searched
	 * @param callerId who searches, for the logs
	 * @param search   the search on the system
	 */
	public SystemSearchOutcome search(SearchableSystemMetaData<?, ?> system, String callerId,
			Callable<List<SearchResult>> search) {
		final String code = system != null ? system.getCode() : null;
		final String name = system != null && system.getDescription() != null && !system.getDescription().isBlank()
				? system.getDescription()
				: code;
		return search(code, name, callerId, search);
	}

	/** Runs the search, the system given by its code and name, retried as configured. */
	public SystemSearchOutcome search(String systemCode, String systemName, String callerId,
			Callable<List<SearchResult>> search) {
		return search(systemCode, systemName, callerId, config.effectiveRetries(), search);
	}

	private SystemSearchOutcome search(String systemCode, String systemName, String callerId, int retries,
			Callable<List<SearchResult>> search) {
		final Duration timeout = config.timeout();
		final int attempts = 1 + Math.max(0, retries);
		final ReactiveIdentityUtil asTheUser = ReactiveIdentityUtil.create();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin search(...) caller:" + callerId + " system:" + systemCode + " timeout:"
					+ timeout.toSeconds() + " s attempts:" + attempts);
		}
		SystemSearchOutcome outcome = null;
		// the error the search failed with, as thrown by the client of the system
		final AtomicReference<Throwable> failure = new AtomicReference<>();
		for (int attempt = 1; attempt <= attempts; attempt++) {
			failure.set(null);
			outcome = attempt(systemCode, systemName, callerId, asTheUser.wrap(search), timeout, failure);
			if (outcome.available() || !canPass(outcome.unavailability()) || attempt == attempts) {
				break;
			}
			LOGGER.warn("Caller:" + callerId + " search on system:" + systemCode + " " + outcome.unavailability().said()
					+ " (attempt " + attempt + " of " + attempts + "), trying it again");
			if (!pause()) {
				break;
			}
		}
		if (outcome.available()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End search(...) caller:" + callerId + " system:" + systemCode + " "
						+ outcome.results().size() + " result(s)");
			}
		} else {
			LOGGER.warn("Caller:" + callerId + " could not search system:" + systemCode + ": "
					+ outcome.unavailability().said() + " - " + outcome.detail());
		}
		if (failuresNotifier != null) {
			// never throws: a failing notice does not change the search
			failuresNotifier.searched(outcome, failure.get(), callerId);
		}
		return outcome;
	}

	private SystemSearchOutcome attempt(String systemCode, String systemName, String callerId,
			Callable<List<SearchResult>> search, Duration timeout, AtomicReference<Throwable> failed) {
		final Future<List<SearchResult>> running;
		try {
			running = executor.submit(search);
		} catch (RuntimeException e) {
			return SystemSearchOutcome.unavailable(systemCode, systemName, Unavailability.FAILED,
					"the search could not be started: " + e);
		}
		try {
			return SystemSearchOutcome.found(systemCode, systemName,
					running.get(timeout.toMillis(), TimeUnit.MILLISECONDS));
		} catch (TimeoutException e) {
			running.cancel(true);
			return SystemSearchOutcome.unavailable(systemCode, systemName, Unavailability.NOT_RESPONDING,
					"no answer within " + timeout.toSeconds() + " s");
		} catch (ExecutionException e) {
			final Throwable failure = e.getCause() != null ? e.getCause() : e;
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Caller:" + callerId + " search on system:" + systemCode + " failed", failure);
			}
			failed.set(failure);
			return SystemSearchOutcome.unavailable(systemCode, systemName, unavailabilityOf(failure),
					detailOf(failure));
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			running.cancel(true);
			return SystemSearchOutcome.unavailable(systemCode, systemName, Unavailability.FAILED, "interrupted");
		}
	}

	/**
	 * The failure, and what is at its root when it wraps another error (the provider's
	 * own answer, under the search service's "Error accessing..."), with the value of
	 * every key-carrying url parameter masked: the detail goes to the logs and to the
	 * administrators.
	 */
	static String detailOf(Throwable failure) {
		Throwable root = failure;
		for (int depth = 0; root.getCause() != null && root.getCause() != root && depth < MAX_CAUSES; depth++) {
			root = root.getCause();
		}
		return WebSearchConnectionCheck.masked(String.valueOf(failure) + (root != failure ? " <- " + root : ""));
	}

	private boolean pause() {
		try {
			Thread.sleep(Math.max(0L, config.getRetryPauseMillis()));
			return true;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		}
	}

	/** Whether a search failing so can succeed when tried again: not responding, out of service. */
	public static boolean canPass(Unavailability unavailability) {
		return unavailability == Unavailability.NOT_RESPONDING || unavailability == Unavailability.OUT_OF_SERVICE;
	}

	/**
	 * Why a search failed, from its causes as the search providers report them (their
	 * REST integration errors wrapped in a search service error, or the error answers
	 * of a search service on another node): not responding (a timeout), out of service (not reachable, a server error), access refused (401,
	 * 403), failed otherwise (quota or rate limit exceeded, a bad request, a failure
	 * that cannot be told).
	 */
	public static Unavailability unavailabilityOf(Throwable failure) {
		Throwable cause = failure;
		for (int depth = 0; cause != null && depth < MAX_CAUSES; depth++) {
			if (cause instanceof RestClientResponseException response) {
				return ofStatus(response.getStatusCode().value());
			}
			if (cause instanceof WebClientResponseException response) {
				// a search service on another node answering with an error
				return ofStatus(response.getStatusCode().value());
			}
			if (cause instanceof GeboInvalidAccessException) {
				return Unavailability.ACCESS_REFUSED;
			}
			if (cause instanceof GeboRemoteBackendErrorException) {
				return Unavailability.OUT_OF_SERVICE;
			}
			if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException
					|| cause instanceof TimeoutException) {
				return Unavailability.NOT_RESPONDING;
			}
			if (cause instanceof ConnectException || cause instanceof UnknownHostException
					|| cause instanceof NoRouteToHostException) {
				return Unavailability.OUT_OF_SERVICE;
			}
			if (cause instanceof GeboRestIntegrationException && cause.getCause() == null) {
				// a provider's error answer, its status leading the message
				final Integer status = leadingStatus(cause.getMessage());
				return status != null ? ofStatus(status) : Unavailability.FAILED;
			}
			if (cause.getCause() == null || cause.getCause() == cause) {
				// the innermost cause: an I/O failure not told apart above
				return cause instanceof IOException || cause instanceof ResourceAccessException
						? Unavailability.OUT_OF_SERVICE
						: Unavailability.FAILED;
			}
			cause = cause.getCause();
		}
		return Unavailability.FAILED;
	}

	private static Unavailability ofStatus(int status) {
		if (status >= 500) {
			return Unavailability.OUT_OF_SERVICE;
		}
		if (status == 401 || status == 403) {
			return Unavailability.ACCESS_REFUSED;
		}
		return Unavailability.FAILED;
	}

	private static Integer leadingStatus(String message) {
		if (message == null) {
			return null;
		}
		final Matcher matcher = LEADING_STATUS.matcher(message);
		return matcher.find() ? Integer.valueOf(matcher.group(1)) : null;
	}
}
