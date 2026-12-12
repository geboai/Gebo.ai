/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.search.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.ConnectException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import ai.gebo.architecture.search.config.SearchCallsConfig;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.model.SystemSearchOutcome;
import ai.gebo.architecture.search.model.SystemSearchOutcome.Unavailability;
import ai.gebo.architecture.search.service.impl.SearchServiceRepositoryPatternImpl;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.system.messages.model.SystemMessageAudience;
import ai.gebo.system.messages.services.IGSystemMessagesService;
import ai.gebo.system.messages.services.SystemMessagePublication;

/**
 * Pins what the administrators are told of the searchers of the open network that
 * cannot be searched at runtime: the key refused, out of service, not responding,
 * another error answered by the provider, an unmanaged error told with the error
 * itself; once per problem, withdrawn when the searcher
 * answers again; nothing for the platform's own systems; never failing the search.
 */
class OpenNetworkSearchFailuresNotifierTest {
	private static final String WEB = "nestdaddy-web-search-service";
	private static final String WEB_NAME = "NestDaddy web search";
	private static final String PLATFORM = "sharepoint-system";

	private IGSystemMessagesService messages;
	private OpenNetworkSearchFailuresNotifier notifier;
	private BestEffortSearchCalls calls;

	@SuppressWarnings("unchecked")
	@BeforeEach
	void setUp() throws Exception {
		messages = mock(IGSystemMessagesService.class);
		final AbstractOpenNetworkSearchServiceImpl<?> web = mock(AbstractOpenNetworkSearchServiceImpl.class);
		when(web.getId()).thenReturn(WEB);
		final ISearchService platform = mock(ISearchService.class);
		when(platform.getId()).thenReturn("sharepoint-search-service");
		when(platform.findSystemById(PLATFORM)).thenReturn(new SearchableSystemMetaData<>());
		final ObjectProvider<IGSystemMessagesService> messagesProvider = mock(ObjectProvider.class);
		when(messagesProvider.getIfAvailable()).thenAnswer(x -> messages);
		final ObjectProvider<ISearchServiceRepositoryPattern> services = mock(ObjectProvider.class);
		when(services.getIfAvailable())
				.thenReturn(new SearchServiceRepositoryPatternImpl(List.<ISearchService>of(platform, web)));
		notifier = new OpenNetworkSearchFailuresNotifier(messagesProvider, services);
	}

	@AfterEach
	void tearDown() {
		if (calls != null) {
			calls.shutdown();
		}
	}

	private static SystemSearchOutcome failed(String code, String name, Unavailability unavailability, String detail) {
		return SystemSearchOutcome.unavailable(code, name, unavailability, detail);
	}

	private static SystemSearchOutcome found(String code) {
		return SystemSearchOutcome.found(code, null, List.of(new SearchResult()));
	}

	private SystemMessagePublication published() {
		final ArgumentCaptor<SystemMessagePublication> captor = ArgumentCaptor.forClass(SystemMessagePublication.class);
		verify(messages).publish(captor.capture());
		return captor.getValue();
	}

	@Test
	void aRefusedKeyIsToldToTheAdministratorsOnceAndWithdrawnWhenTheSearcherAnswersAgain() {
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.ACCESS_REFUSED, "401 UNAUTHORIZED"), null, "searchWeb");

		final SystemMessagePublication told = published();
		assertEquals(OpenNetworkSearchFailuresNotifier.MESSAGES_SOURCE, told.source());
		assertEquals(WEB, told.key());
		assertEquals(MsgServerity.error, told.severity());
		assertEquals(SystemMessageAudience.ADMINS, told.audience());
		assertEquals(WEB_NAME + " refused the access", told.summary());
		assertTrue(told.detail().contains("API key"), told.detail());
		assertTrue(told.dismissible());

		// the same problem met again tells nobody twice
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.ACCESS_REFUSED, "401 UNAUTHORIZED"), null, "deepSearch");
		verify(messages, times(1)).publish(any());

		notifier.searched(found(WEB), null, "searchWeb");
		verify(messages, times(1)).retract(OpenNetworkSearchFailuresNotifier.MESSAGES_SOURCE, WEB);
		notifier.searched(found(WEB), null, "searchWeb");
		verify(messages, times(1)).retract(anyString(), anyString());
	}

	@Test
	void aChangedProblemReplacesTheMessage() {
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.ACCESS_REFUSED, null), null, "searchWeb");
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.OUT_OF_SERVICE, "java.net.ConnectException"), null,
				"searchWeb");
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.NOT_RESPONDING, "no answer within 30 s"), null, "searchWeb");

		final ArgumentCaptor<SystemMessagePublication> captor = ArgumentCaptor.forClass(SystemMessagePublication.class);
		verify(messages, times(3)).publish(captor.capture());
		final List<SystemMessagePublication> told = captor.getAllValues();
		assertEquals(WEB_NAME + " is out of service", told.get(1).summary());
		assertEquals(MsgServerity.warn, told.get(1).severity());
		assertEquals(WEB_NAME + " is not responding", told.get(2).summary());
		// one message for the searcher, replaced
		assertTrue(told.stream().allMatch(x -> WEB.equals(x.key())));
	}

	@Test
	void thePlatformSystemsAreNotTold() {
		notifier.searched(failed(PLATFORM, "SharePoint", Unavailability.ACCESS_REFUSED, null), null, "spSearch");
		notifier.searched(failed("unknown-system", null, Unavailability.OUT_OF_SERVICE, null), null, "searchWeb");
		notifier.searched(found(PLATFORM), null, "spSearch");

		verify(messages, never()).publish(any());
		verify(messages, never()).retract(anyString(), anyString());
	}

	/** Brave refuses a key with 422, Google with 400, a used up quota is 429: told as well */
	@Test
	void anotherErrorOfTheProviderIsToldWithTheKeyAndItsQuotaToCheck() {
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.FAILED, "422 SUBSCRIPTION_TOKEN_INVALID"),
				new SearchServiceException("Error accessing brave searches",
						new GeboRestIntegrationException("422 SUBSCRIPTION_TOKEN_INVALID")),
				"searchWeb");

		final SystemMessagePublication told = published();
		assertEquals(WEB_NAME + " refused the searches", told.summary());
		assertEquals(MsgServerity.warn, told.severity());
		assertTrue(told.detail().contains("quota"), told.detail());
		assertTrue(told.detail().contains("422 SUBSCRIPTION_TOKEN_INVALID"), told.detail());
	}

	/**
	 * An error the platform cannot tell apart, no answer of the provider: told as any
	 * unexpected error, "Cannot search using" the searcher and the error, its key masked
	 */
	@Test
	void anUnmanagedFailureIsToldWithItsError() {
		final Throwable error = new SearchServiceException("Error accessing nestdaddy searches",
				new IllegalStateException("Unrecognized token 'html' from https://p.example/search?api_key=SECRET9"));
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.FAILED, BestEffortSearchCalls.detailOf(error)), error,
				"searchWeb");

		final SystemMessagePublication told = published();
		final GUserMessage expected = GUserMessage.errorMessage("Cannot search using " + WEB_NAME,
				error.getCause());
		assertEquals(expected.getSummary(), told.summary());
		assertEquals(MsgServerity.error, told.severity());
		assertEquals(SystemMessageAudience.ADMINS, told.audience());
		assertTrue(told.detail().startsWith("Server error: Unrecognized token 'html'"), told.detail());
		assertFalse(told.detail().contains("SECRET9"), told.detail());
	}

	/** A search interrupted or not started is the platform's, not the searcher's: not told */
	@Test
	void aFailureWithNoErrorOfTheSearcherIsNotTold() {
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.FAILED, "interrupted"), null, "searchWeb");

		verify(messages, never()).publish(any());
	}

	@Test
	void theFirstSearchAnsweredAfterARestartWithdrawsAMessageToldBeforeIt() {
		notifier.searched(found(WEB), null, "searchWeb");
		notifier.searched(found(WEB), null, "searchWeb");

		verify(messages, times(1)).retract(OpenNetworkSearchFailuresNotifier.MESSAGES_SOURCE, WEB);
	}

	@Test
	void aKeyInTheDetailIsMasked() {
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.ACCESS_REFUSED,
				"403 FORBIDDEN on https://provider.example/search?q=x&api_key=SECRET123"), null, "searchWeb");

		final String detail = published().detail();
		assertFalse(detail.contains("SECRET123"), detail);
		assertTrue(detail.contains("api_key=***"), detail);
	}

	@Test
	void theNoticeNeverFailsTheSearch() {
		when(messages.publish(any())).thenThrow(new IllegalStateException("store down"));
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.ACCESS_REFUSED, null), null, "searchWeb");

		messages = null;
		notifier.searched(failed(WEB, WEB_NAME, Unavailability.OUT_OF_SERVICE, null), null, "searchWeb");
	}

	@Test
	void theBestEffortCallsTellTheNotifierWhatTheSearchGave() {
		final SearchCallsConfig config = new SearchCallsConfig();
		config.setRetries(0);
		config.setTimeoutSeconds(60);
		calls = new BestEffortSearchCalls(config);
		calls.setFailuresNotifier(notifier);
		final SearchableSystemMetaData<?, ?> system = new SearchableSystemMetaData<>();
		system.setCode(WEB);
		system.setDescription(WEB_NAME);

		final SystemSearchOutcome refused = calls.search(system, "searchWeb", false, parameters -> {
			throw new SearchServiceException("refused",
					HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "Unauthorized", null, null, null));
		});
		assertEquals(Unavailability.ACCESS_REFUSED, refused.unavailability());
		assertEquals(WEB_NAME + " refused the access", published().summary());

		final SystemSearchOutcome down = calls.search(system, "searchWeb", false, parameters -> {
			throw new SearchServiceException("down", new ConnectException("refused"));
		});
		assertEquals(Unavailability.OUT_OF_SERVICE, down.unavailability());
		verify(messages, times(2)).publish(any());

		// the error itself reaches the notifier: an unmanaged one is told with it
		calls.search(system, "searchWeb", false, parameters -> {
			throw new SearchServiceException("Error accessing nestdaddy searches",
					new IllegalStateException("Unexpected end of JSON input"));
		});
		final ArgumentCaptor<SystemMessagePublication> captor = ArgumentCaptor.forClass(SystemMessagePublication.class);
		verify(messages, times(3)).publish(captor.capture());
		assertEquals("Cannot search using " + WEB_NAME, captor.getValue().summary());
		assertEquals("Server error: Unexpected end of JSON input", captor.getValue().detail());

		assertTrue(calls.search(system, "searchWeb", false, parameters -> List.of(new SearchResult())).available());
		verify(messages).retract(OpenNetworkSearchFailuresNotifier.MESSAGES_SOURCE, WEB);
	}
}
