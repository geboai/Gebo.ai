/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.atlassian.jira.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import ai.gebo.atlassian.jira.search.api.JiraIssueAttributeFilter;
import ai.gebo.atlassian.jira.search.api.JiraIssueAttributeFilter.TextMatchMode;
import ai.gebo.atlassian.jira.search.api.JiraIssuesSearchFilter;

/** How the filter of a Jira search becomes its query. */
class JiraJsqlUtilTest {

	@Test
	void theWordsOfTheCommentsAreLookedForBesideTheOthers() {
		JiraIssuesSearchFilter filter = new JiraIssuesSearchFilter();
		filter.getIssuesAttributesFilter().setSummaryTerms(List.of("VPN"));
		filter.getIssuesAttributesFilter().setCommentTerms(List.of("workaround", "restart"));
		filter.getIssuesAttributesFilter().setCommentTermsMatchMode(TextMatchMode.ALL);

		assertEquals("(summary ~ \"VPN\" OR (comment ~ \"workaround\" AND comment ~ \"restart\")) ORDER BY updated DESC",
				JiraJsqlUtil.createJqlString(filter));
		assertEquals(Set.of("vpn", "workaround", "restart"), Set.copyOf(filter.relevantKeywords()));
	}

	@Test
	void theStateOfTheIssuesNarrowsTheResult() {
		JiraIssuesSearchFilter filter = new JiraIssuesSearchFilter();
		JiraIssueAttributeFilter issues = filter.getIssuesAttributesFilter();
		issues.setOpen(true);
		issues.setResolutions(List.of("Unresolved"));
		issues.setComponents(List.of("Mail server"));
		issues.setParentKeys(List.of("SUP-1"));
		issues.setSprints(List.of("openSprints()", "Sprint 7"));
		filter.getPeopleFilter().setAssigneesList(List.of("empty", "Ann Lee"));

		assertEquals("(statusCategory != Done AND resolution in (\"Unresolved\") AND component in (\"Mail server\")"
				+ " AND parent in (\"SUP-1\") AND sprint in (openSprints(),\"Sprint 7\")"
				+ " AND assignee in (EMPTY,\"Ann Lee\")) ORDER BY updated DESC", JiraJsqlUtil.createJqlString(filter));
	}

	@Test
	void theLastDayIsIncludedAndWhatIsNotADayIsNotAFilter() {
		JiraIssuesSearchFilter filter = new JiraIssuesSearchFilter();
		JiraIssueAttributeFilter issues = filter.getIssuesAttributesFilter();
		issues.setOpen(false);
		issues.setCreatedFrom("last week");
		issues.setResolvedFrom("2026-12-01");
		issues.setResolvedTo("2026-12-31");

		assertEquals("(statusCategory = Done AND resolved >= \"2026-12-01\" AND resolved < \"2027-01-01\")"
				+ " ORDER BY updated DESC", JiraJsqlUtil.createJqlString(filter));
	}
}
