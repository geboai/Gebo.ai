/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.search.service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.search.model.SystemSearchOutcome;
import ai.gebo.architecture.search.model.SystemSearchOutcome.Unavailability;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.system.messages.model.SystemMessageAudience;
import ai.gebo.system.messages.services.IGSystemMessagesService;
import ai.gebo.system.messages.services.SystemMessagePublication;

/**
 * Tells the administrators, through the system messages, of a searcher of the open
 * network (a web search provider, a news search, a news feed: a third party reached
 * with an API key) that cannot be searched while the platform uses it: its API key
 * refused (401, 403), the provider out of service or not reachable, not answering, or
 * answering with another error (the quota of the key used up, a key some providers
 * refuse with 400 or 422). When the settings are saved the same problems are told in
 * the form (see {@link WebSearchConnectionCheck}); this notifier tells the ones that
 * come after, when a key is revoked or expires, its quota ends, or the provider or the
 * network fails. A failure the platform cannot tell apart (no HTTP answer of the
 * provider, an error of its client) is told as any unexpected error of the platform
 * ({@link GUserMessage#errorMessage(String, Throwable)}): "Cannot search using" the
 * provider, with the error.
 * <p>
 * One message for each searcher, replaced when the problem changes and withdrawn
 * as soon as the searcher answers again: the same problem met again tells nobody
 * twice. The searchers of the platform's own systems are not told here. Best
 * effort: a deployment without the system messages tells nobody, and a failure of
 * the notice is logged and never affects the search.
 */
@Component
public class OpenNetworkSearchFailuresNotifier {
	private static final Logger LOGGER = LoggerFactory.getLogger(OpenNetworkSearchFailuresNotifier.class);
	/** The source of the system messages published by this notifier. */
	public static final String MESSAGES_SOURCE = "open-network-searches";
	/** The most of the technical detail the administrators are shown. */
	private static final int DETAIL_MAX_LENGTH = 600;

	private final ObjectProvider<IGSystemMessagesService> messagesProvider;
	private final ObjectProvider<ISearchServiceRepositoryPattern> searchServices;
	/** What was told for each searcher, by system code, on this node. */
	private final Map<String, Problem> told = new ConcurrentHashMap<>();
	/**
	 * The searchers whose message was withdrawn once on this node: a message told
	 * before a restart is withdrawn by the first search that succeeds after it.
	 */
	private final Set<String> withdrawn = ConcurrentHashMap.newKeySet();

	public OpenNetworkSearchFailuresNotifier(ObjectProvider<IGSystemMessagesService> messagesProvider,
			ObjectProvider<ISearchServiceRepositoryPattern> searchServices) {
		this.messagesProvider = messagesProvider;
		this.searchServices = searchServices;
	}

	/**
	 * What a best effort search on a system gave: told to the administrators when the
	 * system is a searcher of the open network that cannot be searched, its message
	 * withdrawn when it answers again.
	 *
	 * @param outcome  the outcome of the search
	 * @param failure  the error the search failed with, null when it did not fail or
	 *                 failed with none (not answering in time)
	 * @param callerId who searched, for the logs
	 */
	public void searched(SystemSearchOutcome outcome, Throwable failure, String callerId) {
		if (outcome == null || outcome.systemCode() == null) {
			return;
		}
		final String code = outcome.systemCode();
		try {
			if (outcome.available()) {
				answeredAgain(code);
				return;
			}
			final Unavailability unavailability = outcome.unavailability();
			final Problem problem = Problem.of(unavailability, failure);
			if (problem == null) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("System:" + code + " " + unavailability.said()
							+ " with no error of its own (the search interrupted or not started): not told");
				}
				return;
			}
			if (problem == told.get(code)) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("System:" + code + " " + problem + " already told on this node");
				}
				return;
			}
			final ISearchService searcher = openNetworkSearcherOf(code);
			if (searcher == null) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("System:" + code + " " + unavailability.said()
							+ ": not a searcher of the open network, not told");
				}
				return;
			}
			final IGSystemMessagesService messages = messagesProvider.getIfAvailable();
			if (messages == null) {
				LOGGER.debug("System:" + code + " " + unavailability.said() + " told to nobody: no system messages");
				return;
			}
			final String name = outcome.systemName() != null && !outcome.systemName().isBlank() ? outcome.systemName()
					: code;
			final SystemMessagePublication publication = problem == Problem.UNMANAGED
					? unmanaged(code, GUserMessage.errorMessage("Cannot search using " + name, mostSpecific(failure)))
					: new SystemMessagePublication(MESSAGES_SOURCE, code,
							problem == Problem.ACCESS_REFUSED ? MsgServerity.error : MsgServerity.warn,
							summaryOf(name, problem), detailOf(name, problem, outcome.detail()),
							SystemMessageAudience.ADMINS, true, null);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Telling the administrators that system:" + code + " (searcher:" + searcher.getId() + ") "
						+ problem + ", met by caller:" + callerId);
			}
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("System message for system:" + code + ": " + publication);
			}
			messages.publish(publication);
			told.put(code, problem);
			withdrawn.remove(code);
		} catch (Throwable e) {
			LOGGER.error("Cannot tell the administrators what the search on system:" + code + " gave", e);
		}
	}

	/**
	 * What went wrong, as told: the access refused, out of service, not responding, an
	 * error answered by the provider (an HTTP status), or an error the platform cannot
	 * tell apart.
	 */
	enum Problem {
		ACCESS_REFUSED, OUT_OF_SERVICE, NOT_RESPONDING, PROVIDER_ERROR, UNMANAGED;

		/** The problem told, null for a failure that is not the searcher's (no error of its own). */
		static Problem of(Unavailability unavailability, Throwable failure) {
			switch (unavailability) {
			case ACCESS_REFUSED:
				return ACCESS_REFUSED;
			case OUT_OF_SERVICE:
				return OUT_OF_SERVICE;
			case NOT_RESPONDING:
				return NOT_RESPONDING;
			default:
				if (failure == null) {
					return null;
				}
				return WebSearchConnectionCheck.statusCodeOf(failure) != null ? PROVIDER_ERROR : UNMANAGED;
			}
		}
	}

	/**
	 * The message of an error the platform cannot tell apart, as built for any
	 * unexpected error, the value of a key the error quotes in a url masked.
	 */
	private static SystemMessagePublication unmanaged(String code, GUserMessage error) {
		return new SystemMessagePublication(MESSAGES_SOURCE, code, error.getSeverity(), error.getSummary(),
				WebSearchConnectionCheck.masked(error.getDetail()), SystemMessageAudience.ADMINS, true, null);
	}

	/**
	 * The error that says what went wrong: the innermost one with a message (the
	 * client's own, under the searcher's "Error accessing..."), or the failure itself.
	 */
	static Throwable mostSpecific(Throwable failure) {
		Throwable found = failure;
		Throwable cause = failure;
		for (int depth = 0; cause != null && depth < 10; depth++) {
			if (cause.getMessage() != null && !cause.getMessage().isBlank()) {
				found = cause;
			}
			cause = cause.getCause() != cause ? cause.getCause() : null;
		}
		return found;
	}

	private void answeredAgain(String code) {
		final boolean wasTold = told.remove(code) != null;
		if (!wasTold && withdrawn.contains(code)) {
			return;
		}
		final IGSystemMessagesService messages = messagesProvider.getIfAvailable();
		if (messages == null) {
			return;
		}
		if (!wasTold && openNetworkSearcherOf(code) == null) {
			// a system of the platform: nothing of this notifier to withdraw
			withdrawn.add(code);
			return;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("System:" + code + " answered" + (wasTold ? " again" : " a first search on this node")
					+ ", withdrawing its message if any");
		}
		messages.retract(MESSAGES_SOURCE, code);
		withdrawn.add(code);
	}

	/** The searcher of the open network the system belongs to, null when it is none. */
	private ISearchService openNetworkSearcherOf(String code) {
		final ISearchServiceRepositoryPattern services = searchServices.getIfAvailable();
		if (services == null) {
			return null;
		}
		return services.findImplementation(service -> {
			if (!(service instanceof AbstractOpenNetworkSearchServiceImpl<?>)) {
				return false;
			}
			if (code.equals(service.getId())) {
				return true;
			}
			try {
				return service.findSystemById(code) != null;
			} catch (Throwable e) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Searcher:" + service.getId() + " cannot tell whether it owns system:" + code + ": "
							+ e);
				}
				return false;
			}
		});
	}

	static String summaryOf(String name, Problem problem) {
		switch (problem) {
		case ACCESS_REFUSED:
			return name + " refused the access";
		case NOT_RESPONDING:
			return name + " is not responding";
		case OUT_OF_SERVICE:
			return name + " is out of service";
		default:
			return name + " refused the searches";
		}
	}

	static String detailOf(String name, Problem problem, String technical) {
		final String what;
		switch (problem) {
		case ACCESS_REFUSED:
			what = name + " refused the searches of the platform: its API key may be revoked or expired."
					+ " Check the key in the settings of the search provider.";
			break;
		case NOT_RESPONDING:
			what = name + " does not answer the searches of the platform in time: the provider or the network"
					+ " may be slow or down.";
			break;
		case OUT_OF_SERVICE:
			what = name + " cannot be reached or answers with an error of its own: the provider may be down,"
					+ " or the Gebo.ai server cannot reach it. Check the network and the address of the provider.";
			break;
		default:
			what = name + " answers the searches of the platform with an error: its API key may be invalid,"
					+ " revoked or out of quota. Check the key and its quota in the settings of the search provider.";
			break;
		}
		final String detail = technical != null ? WebSearchConnectionCheck.masked(technical) : null;
		if (detail == null || detail.isBlank()) {
			return what + " The searches go on without it until it answers again.";
		}
		return what + " The searches go on without it until it answers again. Detail: "
				+ (detail.length() > DETAIL_MAX_LENGTH ? detail.substring(0, DETAIL_MAX_LENGTH) + "..." : detail);
	}
}
