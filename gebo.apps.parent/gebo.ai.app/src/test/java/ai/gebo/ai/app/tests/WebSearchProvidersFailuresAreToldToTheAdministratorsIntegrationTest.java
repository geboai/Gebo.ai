/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.model.SystemSearchOutcome;
import ai.gebo.architecture.search.model.SystemSearchOutcome.Unavailability;
import ai.gebo.architecture.search.service.BestEffortSearchCalls;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.architecture.search.service.ISearchServiceRepositoryPattern;
import ai.gebo.architecture.search.service.OpenNetworkSearchFailuresNotifier;
import ai.gebo.architecture.search.service.WebSearchConnectionCheck;
import ai.gebo.bravesearch.handler.controllers.BraveSearchConfigurationController;
import ai.gebo.bravesearch.handler.impl.BraveSearchServiceImpl;
import ai.gebo.bravesearch.handler.impl.BraveSearchTestService;
import ai.gebo.bravesearch.handler.model.BraveSearchConfig;
import ai.gebo.bravesearch.handler.model.GBraveSearchApiCredentials;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.model.OperationStatus;
import ai.gebo.nestdaddysearch.handler.controllers.NestdaddySearchConfigurationController;
import ai.gebo.nestdaddysearch.handler.impl.NestdaddySearchServiceImpl;
import ai.gebo.nestdaddysearch.handler.impl.NestdaddySearchTestService;
import ai.gebo.nestdaddysearch.handler.model.GNestdaddySearchApiCredentials;
import ai.gebo.nestdaddysearch.handler.model.NestdaddySearchConfig;
import ai.gebo.system.messages.model.GSystemMessage;
import ai.gebo.system.messages.model.SystemMessageAudience;
import ai.gebo.system.messages.services.IGSystemMessagesService;

/**
 * A web search provider whose key stops working after its settings were saved (revoked,
 * expired), searched by the platform as its tools, agents and deep search do: the real
 * provider is called with a key it refuses, which needs no account and costs no
 * quota, and the administrators are told in the system messages, the API key to check.
 * The settings are stored as if their test search had passed when they were saved.
 */
public class WebSearchProvidersFailuresAreToldToTheAdministratorsIntegrationTest extends AbstractBaseIntegrationTest {
	private static final String REVOKED_KEY = "gebo-test-revoked-key";
	/** The provider's own outage: answered 5xx, or not reached; never a refused key */
	private static final Pattern OUTAGE = Pattern.compile("GeboRemoteBackendErrorException: 5\\d\\d"
			+ "|UnknownHostException|ConnectException|TimeoutException");
	@Autowired
	private NestdaddySearchConfigurationController nestdaddy;
	@Autowired
	private BraveSearchConfigurationController brave;
	/** The test search of the settings, made when the key still worked */
	@MockitoBean
	private NestdaddySearchTestService nestdaddyTest;
	@MockitoBean
	private BraveSearchTestService braveTest;
	@Autowired
	private ISearchServiceRepositoryPattern searchServices;
	@Autowired
	private BestEffortSearchCalls searchCalls;
	@Autowired
	private IGSystemMessagesService systemMessages;

	@AfterEach
	public void removeTheSettingsAndTheMessages() {
		for (GNestdaddySearchApiCredentials stored : nestdaddy.getNestdaddySearchApiCredentials()) {
			nestdaddy.deleteGNestdaddySearchApiCredentials(stored);
		}
		for (GBraveSearchApiCredentials stored : brave.getBraveSearchApiCredentials()) {
			brave.deleteGBraveSearchApiCredentials(stored);
		}
		for (GSystemMessage message : systemMessages.findAll()) {
			if (OpenNetworkSearchFailuresNotifier.MESSAGES_SOURCE.equals(message.getSource())) {
				systemMessages.retract(message.getSource(), message.getKey());
			}
		}
	}

	private static <T> OperationStatus<T> passed(T subject) {
		return WebSearchConnectionCheck.check("test", subject, () -> {
		}, "");
	}

	/** One search of the provider as the platform makes it, best effort */
	private SystemSearchOutcome searchWith(String searcherId) throws Exception {
		final ISearchService searcher = searchServices.findByCode(searcherId);
		assertNotNull(searcher, searcherId);
		assertTrue(searcher.isEnabled(), searcherId + " switched on by its settings");
		final List<SearchableSystemMetaData> systems = searcher.getSearchableSystems();
		final SearchableSystemMetaData system = systems.get(0);
		final SearchQuery query = new SearchQuery();
		query.setQueryText(WebSearchConnectionCheck.TEST_QUERY);
		return searchCalls.search(system, "searchWeb", searcher.appliesRetries(),
				parameters -> searcher.search(query, system, 1, parameters));
	}

	private GSystemMessage toldFor(String systemCode) {
		final List<GSystemMessage> told = systemMessages.findAll().stream()
				.filter(m -> OpenNetworkSearchFailuresNotifier.MESSAGES_SOURCE.equals(m.getSource())
						&& systemCode.equals(m.getKey()))
				.toList();
		assertEquals(1, told.size(), "one message for the searcher: " + told);
		return told.get(0);
	}

	/**
	 * NestDaddy refuses a key with 401: the access refused, an error for the
	 * administrators. Skipped while its service is down: nothing is told of the key then.
	 */
	@Test
	public void aNestdaddyKeyRefusedAtRuntimeIsToldToTheAdministrators() throws Exception {
		when(nestdaddyTest.test(anyString(), any())).thenAnswer(invocation -> passed(invocation.getArgument(1)));
		final NestdaddySearchConfig config = new NestdaddySearchConfig();
		config.setApiKey(REVOKED_KEY);
		config.setEnabled(true);
		assertFalse(nestdaddy.fastInsertNestdaddySearchApiCredentials(config).isHasErrorMessages());

		final SystemSearchOutcome outcome = searchWith(NestdaddySearchServiceImpl.NESTDADDY_SEARCH_SERVICE);

		assumeFalse(OUTAGE.matcher(String.valueOf(outcome.detail())).find(), "NestDaddy is out of service: " + outcome);
		assertEquals(Unavailability.ACCESS_REFUSED, outcome.unavailability(), outcome.toString());
		final GSystemMessage told = toldFor(outcome.systemCode());
		assertEquals(MsgServerity.error, told.getSeverity());
		assertEquals(SystemMessageAudience.ADMINS, told.getAudience());
		assertTrue(told.getSummary().endsWith("refused the access"), told.getSummary());
		assertTrue(told.getDetail().contains("API key"), told.getDetail());
		// the provider's own answer
		assertTrue(told.getDetail().contains("401"), told.getDetail());
		assertFalse(told.getDetail().contains(REVOKED_KEY), told.getDetail());
		// shown to the administrators, not to the other users
		assertTrue(systemMessages.findVisibleFor("an-administrator", true).stream()
				.anyMatch(m -> told.getId().equals(m.getId())));
		assertFalse(systemMessages.findVisibleFor("a-user", false).stream()
				.anyMatch(m -> told.getId().equals(m.getId())));

		// the same problem met again tells nobody twice
		searchWith(NestdaddySearchServiceImpl.NESTDADDY_SEARCH_SERVICE);
		assertEquals(told.getRevision(), toldFor(outcome.systemCode()).getRevision());
	}

	/** Brave refuses a key with 422, not 401: told all the same, the key and its quota to check */
	@Test
	public void aBraveKeyRefusedAtRuntimeIsToldToTheAdministrators() throws Exception {
		when(braveTest.test(anyString(), any())).thenAnswer(invocation -> passed(invocation.getArgument(1)));
		final BraveSearchConfig config = new BraveSearchConfig();
		config.setApiKey(REVOKED_KEY);
		config.setEnabled(true);
		assertFalse(brave.fastInsertBraveSearchApiCredentials(config).isHasErrorMessages());

		final SystemSearchOutcome outcome = searchWith(BraveSearchServiceImpl.BRAVE_SEARCH_SERVICE);

		assertFalse(outcome.available(), outcome.toString());
		final GSystemMessage told = toldFor(outcome.systemCode());
		assertEquals(SystemMessageAudience.ADMINS, told.getAudience());
		assertTrue(told.getDetail().contains("API key"), told.getDetail());
		// the provider's own answer
		assertTrue(told.getDetail().contains("422"), told.getDetail());
		assertFalse(told.getDetail().contains(REVOKED_KEY), told.getDetail());
	}
}
