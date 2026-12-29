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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import ai.gebo.bravesearch.handler.controllers.BraveSearchConfigurationController;
import ai.gebo.bravesearch.handler.model.BraveSearchConfig;
import ai.gebo.googlesearch.handler.controllers.GoogleSearchConfigurationController;
import ai.gebo.googlesearch.handler.model.GoogleSearchConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.nestdaddysearch.handler.controllers.NestdaddySearchConfigurationController;
import ai.gebo.nestdaddysearch.handler.model.NestdaddySearchConfig;
import ai.gebo.serpapisearch.handler.controllers.SerpapiSearchConfigurationController;
import ai.gebo.serpapisearch.handler.model.SerpapiSearchConfig;
import ai.gebo.tavilysearch.handler.controllers.TavilySearchConfigurationController;
import ai.gebo.tavilysearch.handler.model.TavilySearchConfig;

/**
 * The fast setup of every keyed web search provider against the real provider,
 * with a wrong key: it needs no account and costs no quota. The settings are
 * refused with the provider's reason, and nothing is stored. SearXNG is left out:
 * it needs an instance to call, not a key.
 */
public class WebSearchProvidersRefuseAWrongKeyIntegrationTest extends AbstractBaseIntegrationTest {
	private static final String WRONG_KEY = "gebo-test-invalid-key";
	@Autowired
	private GoogleSearchConfigurationController google;
	@Autowired
	private TavilySearchConfigurationController tavily;
	@Autowired
	private BraveSearchConfigurationController brave;
	@Autowired
	private SerpapiSearchConfigurationController serpapi;
	@Autowired
	private NestdaddySearchConfigurationController nestdaddy;

	private static void refused(OperationStatus<?> status, String summaryStart, int storedAfter) {
		assertTrue(status.isHasErrorMessages(), status.getMessages().toString());
		assertTrue(status.getMessages().get(0).getSummary().startsWith(summaryStart), status.getMessages().toString());
		assertEquals(0, storedAfter, "refused settings are not stored");
	}

	/** Tavily answers a wrong key 401 */
	@Test
	public void tavilyRefusesAWrongKey() throws Exception {
		TavilySearchConfig config = new TavilySearchConfig();
		config.setApiKey(WRONG_KEY);
		refused(tavily.fastInsertTavilySearchApiCredentials(config), "Tavily refused the settings",
				tavily.getTavilySearchApiCredentials().size());
	}

	/** SerpApi answers a wrong key 401 */
	@Test
	public void serpapiRefusesAWrongKey() throws Exception {
		SerpapiSearchConfig config = new SerpapiSearchConfig();
		config.setApiKey(WRONG_KEY);
		refused(serpapi.fastInsertSerpapiSearchApiCredentials(config), "SerpApi refused the settings",
				serpapi.getSerpapiSearchApiCredentials().size());
	}

	/**
	 * NestDaddy answers a wrong key 401 {"error":"Invalid API key"}. Skipped while its
	 * service is down (a 5xx, or not reached): nothing is told of the key then.
	 */
	@Test
	public void nestdaddyRefusesAWrongKey() throws Exception {
		NestdaddySearchConfig config = new NestdaddySearchConfig();
		config.setApiKey(WRONG_KEY);
		final OperationStatus<?> status = nestdaddy.fastInsertNestdaddySearchApiCredentials(config);
		assumeFalse(status.getMessages().stream().anyMatch(x -> "NestDaddy error".equals(x.getSummary())
				|| "Cannot reach NestDaddy".equals(x.getSummary())), "NestDaddy is out of service");
		refused(status, "NestDaddy refused the settings",
				nestdaddy.getNestdaddySearchApiCredentials().size());
	}

	/** Brave answers a wrong key 422 SUBSCRIPTION_TOKEN_INVALID, not 401: refused all the same */
	@Test
	public void braveRefusesAWrongKey() throws Exception {
		BraveSearchConfig config = new BraveSearchConfig();
		config.setApiKey(WRONG_KEY);
		refused(brave.fastInsertBraveSearchApiCredentials(config), "Brave Search",
				brave.getBraveSearchApiCredentials().size());
	}

	/** Google answers a wrong key 400 API_KEY_INVALID, not 401: refused all the same */
	@Test
	public void googleRefusesAWrongKey() throws Exception {
		GoogleSearchConfig config = new GoogleSearchConfig();
		config.setApiKey(WRONG_KEY);
		config.setCustomSearchEngineId("gebo-test-invalid-cx");
		refused(google.fastInsertGoogleSearchApiCredentials(config), "Google Search",
				google.getGoogleSearchApiCredentials().size());
	}
}
