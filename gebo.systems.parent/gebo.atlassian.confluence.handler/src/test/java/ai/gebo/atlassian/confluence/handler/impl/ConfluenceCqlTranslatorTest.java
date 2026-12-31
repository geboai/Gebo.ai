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

import ai.gebo.atlassian.confluence.handler.ConfluenceVersion;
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

		assertEquals("space in (\"HR\") AND creator = currentUser() AND type in (page,blogpost)"
				+ " AND ((title ~ \"holidays\" OR title ~ \"leave\") OR text ~ \"holidays\")"
				+ " ORDER BY lastmodified DESC", ConfluenceCqlTranslator.createCqlString(filter, ConfluenceVersion.CLOUD));
	}

	@Test
	void aSpaceAloneIsTheWholeSpace() {
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getContentAttributesFilter().setSpaceKeys(List.of("HR"));

		assertEquals("space in (\"HR\") AND type in (page,blogpost,attachment) ORDER BY lastmodified DESC", ConfluenceCqlTranslator.createCqlString(filter, ConfluenceVersion.CLOUD));
	}

	@Test
	void anEmptyFilterLooksForNothing() {
		assertEquals("", ConfluenceCqlTranslator.createCqlString(new ConfluenceContentSearchFilter(), ConfluenceVersion.CLOUD));
	}

	/** The comments are contents of their own: the type is the one of the others. */
	@Test
	void theWordsOfTheCommentsAreLookedForBesideTheOthers() {
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getContentAttributesFilter().setSpaceKeys(List.of("HR"));
		filter.getContentAttributesFilter().setContentTypes(List.of("page"));
		filter.getContentAttributesFilter().setCommentTerms(List.of("approved", "agreed"));
		String comments = "(type = comment AND (text ~ \"approved\" OR text ~ \"agreed\"))";

		assertEquals("space in (\"HR\") AND " + comments + " ORDER BY lastmodified DESC",
				ConfluenceCqlTranslator.createCqlString(filter, ConfluenceVersion.CLOUD));

		filter.getContentAttributesFilter().setTextTerms(List.of("holidays"));

		assertEquals("space in (\"HR\") AND ((type in (page) AND (text ~ \"holidays\")) OR " + comments
				+ ") ORDER BY lastmodified DESC", ConfluenceCqlTranslator.createCqlString(filter, ConfluenceVersion.CLOUD));
	}

	/** On Cloud the name of a person is not what the field compares. */
	@Test
	void aPersonIsFoundByNameToo() {
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getPeopleFilter().setCreatorsList(List.of("Ann Lee"));

		assertEquals("(creator = \"Ann Lee\" OR creator.fullname ~ \"Ann Lee\") AND type in (page,blogpost,attachment)"
				+ " ORDER BY lastmodified DESC", ConfluenceCqlTranslator.createCqlString(filter, ConfluenceVersion.CLOUD));
		assertEquals("creator = \"Ann Lee\" AND type in (page,blogpost,attachment) ORDER BY lastmodified DESC",
				ConfluenceCqlTranslator.createCqlString(filter, ConfluenceVersion.ONPREMISE7X));
	}

	@Test
	void theLastDayIsIncludedAndWhatIsNotADayIsNotAFilter() {
		ConfluenceContentSearchFilter filter = new ConfluenceContentSearchFilter();
		filter.getContentAttributesFilter().setCreatedFrom("last week");
		filter.getContentAttributesFilter().setUpdatedFrom("2026-12-01");
		filter.getContentAttributesFilter().setUpdatedTo("2026-12-31");

		assertEquals("lastmodified >= \"2026-12-01\" AND lastmodified < \"2027-01-01\""
				+ " AND type in (page,blogpost,attachment) ORDER BY lastmodified DESC",
				ConfluenceCqlTranslator.createCqlString(filter, ConfluenceVersion.CLOUD));
	}
}
