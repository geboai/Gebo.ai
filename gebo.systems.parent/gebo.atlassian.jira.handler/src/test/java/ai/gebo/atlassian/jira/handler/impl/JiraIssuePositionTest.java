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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import ai.gebo.jira.cloud.client.model.IssueBean;
import ai.gebo.jira.cloud.client.model.Project;
import ai.gebo.atlassian.jira.handler.impl.model.JiraNativePositionObject;
import ai.gebo.atlassian.jira.handler.impl.model.JiraNavigationCoordinates;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;

/**
 * Where an issue is, kept with its documents to read them again, is the whole
 * path from the project: it leads back to the issue and to the issues it is under.
 */
class JiraIssuePositionTest {

	@Test
	void thePositionOfAnIssueUnderAnIssueLeadsBackToBoth() {
		Project project = new Project();
		// the client of Jira reads the keys, it does not set them
		ReflectionTestUtils.setField(project, "key", "DEMO");
		JiraNativePositionObject root = new JiraNativePositionObject();
		root.setProject(project);
		List<JiraNativePositionObject> natives = new ArrayList<JiraNativePositionObject>(List.of(root));
		for (String key : List.of("DEMO-1", "DEMO-2", "DEMO-3")) {
			IssueBean issue = new IssueBean();
			ReflectionTestUtils.setField(issue, "key", key);
			issue.setFields(new LinkedHashMap<String, Object>(Map.of(JiraNavigationUtil.ISSUE_FIELD_SUMMARY, "Issue " + key)));
			JiraNativePositionObject node = new JiraNativePositionObject();
			node.setIssueAsDocument(issue);
			natives.add(node);
		}

		JiraNavigationCoordinates position = JiraNavigationUtil.toJiraNavigationCoordinates(natives);
		PathInfo path = position.getBrowsingSteps().get(2);
		VFilesystemReference reference = new VFilesystemReference();
		reference.root = position.getRoot();
		reference.path = path;
		JiraNavigationCoordinates again = JiraNavigationUtil.toJiraNavigationCoordinats(reference);

		assertEquals("DEMO", JiraNavigationUtil.getProjectCode(again.getRoot()));
		assertTrue(path.folder);
		assertEquals("DEMO-3", JiraNavigationUtil.lastIssueKey(path));
		assertEquals(List.of("DEMO-1", "DEMO-2", "DEMO-3"),
				again.getBrowsingStepsCustom().stream().map(x -> x.id).toList());
	}
}
