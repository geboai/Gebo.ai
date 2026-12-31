/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.atlassian.confluence.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.atlassian.confluence.search.api.ConfluenceContentSearchFilter;

/** How the filter of a Confluence search becomes its query. */
class ConfluenceCqlTranslatorTest {

	@Test
	void theRestrictionsNarrowWhatIsLookedFor() {
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getContentAttributesFilter().setSpaceKeys(List.of("HR"));
		filter.getContentAttributesFilter().setContentTypes(List.of("page", "blogpost"));
		filter.getContentAttributesFilter().setTitleTerms(List.of("holidays", "leave"));
		filter.getContentAttributesFilter().setTextTerms(List.of("holidays"));
		filter.getPeopleFilter().setCreatorsList(List.of("currentUser()"));

		assertEquals("space in (\"HR\") AND type in (page,blogpost) AND creator = currentUser()"
				+ " AND ((title ~ \"holidays\" OR title ~ \"leave\") OR text ~ \"holidays\")"
				+ " ORDER BY lastmodified DESC", ConfluenceCqlTranslator.createCqlString(filter));
	}

	@Test
	void aSpaceAloneIsTheWholeSpace() {
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getContentAttributesFilter().setSpaceKeys(List.of("HR"));

		assertEquals("space in (\"HR\") ORDER BY lastmodified DESC", ConfluenceCqlTranslator.createCqlString(filter));
	}

	@Test
	void anEmptyFilterLooksForNothing() {
		assertEquals("", ConfluenceCqlTranslator.createCqlString(new ConfluenceContentSearchFilter()));
	}
}
