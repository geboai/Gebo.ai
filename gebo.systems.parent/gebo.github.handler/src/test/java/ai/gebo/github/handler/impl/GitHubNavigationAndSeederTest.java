/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import ai.gebo.github.handler.GitHubResourceReference;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubNavigationCoordinates;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.model.virtualfs.VFilesystemReference;

/**
 * The stored path encoding (a compatibility contract), the declared data
 * sources and the references rebuilt from the documents' meta infos.
 */
class GitHubNavigationAndSeederTest {

	@Test
	void aSourcePathWithTheSeparatorRoundTrips() {
		String path = GitHubNavigationUtil.childPath(GitHubNavigationUtil.childPath(null, GitHubPathNodeType.REPOSITORY,
				"app"), GitHubPathNodeType.SOURCE_FILE, "docs/a|b%c.md");
		assertEquals("REPOSITORY:app|SOURCE_FILE:docs/a%7Cb%25c.md", path);
		List<GitHubPathComponent> steps = GitHubNavigationUtil.parsePath(path);
		assertEquals(2, steps.size());
		assertEquals("docs/a|b%c.md", steps.get(1).id);
		assertEquals("app", GitHubNavigationUtil.repositoryOf(steps));
		assertEquals("REPOSITORY:app", GitHubNavigationUtil.parentPath(path));
	}

	@Test
	void declaredPaths() {
		VFilesystemReference owner = GitHubDeclaredDataSourcesSeeder.toReference("acme", true);
		assertEquals("OWNER:acme", owner.root.getAbsolutePath());
		assertNull(owner.path);
		assertEquals("SECTION:PROJECTS|PROJECT:3",
				GitHubDeclaredDataSourcesSeeder.toReference("acme/projects/3", false).path.absolutePath);
		assertEquals("REPOSITORY:app|SECTION:PULL_REQUESTS",
				GitHubDeclaredDataSourcesSeeder.toReference("/acme/app/pull_requests/", true).path.absolutePath);
		assertEquals("REPOSITORY:app|SECTION:SOURCES|SOURCE_FOLDER:src/main",
				GitHubDeclaredDataSourcesSeeder.toReference("acme/app/sources/src/main", true).path.absolutePath);
		assertEquals("REPOSITORY:app|SECTION:SOURCES|SOURCE_FILE:README.md",
				GitHubDeclaredDataSourcesSeeder.toReference("acme/app/sources/README.md", false).path.absolutePath);
		assertEquals("REPOSITORY:app|SECTION:ISSUES|ISSUE:12",
				GitHubDeclaredDataSourcesSeeder.toReference("acme/app/issues/#12", false).path.absolutePath);
		assertThrows(IllegalStateException.class,
				() -> GitHubDeclaredDataSourcesSeeder.toReference("acme/app/issues/12", true));
		assertThrows(IllegalStateException.class, () -> GitHubDeclaredDataSourcesSeeder.toReference("acme/app/wiki", true));
		assertThrows(IllegalStateException.class,
				() -> GitHubDeclaredDataSourcesSeeder.toReference("acme/app/projects", true));
	}

	@Test
	void coordinatesDescribeTheirItem() {
		VFilesystemReference reference = GitHubDeclaredDataSourcesSeeder.toReference("acme/app/issues/12", false);
		GitHubNavigationCoordinates coordinates = GitHubNavigationUtil.toCoordinates(reference);
		assertEquals("issue #12 of the GitHub repository acme/app", coordinates.describe());
	}

	@Test
	void referencesFromTheMetaInfos() {
		GitHubNativePositionObject run = new GitHubNativePositionObject();
		run.setType(GitHubPathNodeType.WORKFLOW_RUN);
		run.meta(GitHubNativePositionObject.GITHUB_OWNER, "acme").meta(GitHubNativePositionObject.GITHUB_REPOSITORY, "app")
				.meta(GitHubNativePositionObject.GITHUB_ID, 19876543210L);
		GitHubResourceReference reference = GGitHubRemoteVirtualFilesystemConsumingServiceImpl
				.toReference(run.getResourceReferenceMetaInfos());
		assertEquals(GitHubPathNodeType.WORKFLOW_RUN, reference.type);
		assertEquals("acme", reference.owner);
		assertEquals(19876543210L, reference.id);
		assertNull(GGitHubRemoteVirtualFilesystemConsumingServiceImpl.toReference(new HashMap<>()).type);
	}

	@Test
	void aSelectedRunSummaryIsTheRunWithoutItsLogs() {
		GitHubNativePositionObject run = new GitHubNativePositionObject();
		run.setType(GitHubPathNodeType.WORKFLOW_RUN);
		GitHubNativePositionObject content = new GitHubNativePositionObject();
		content.setType(GitHubPathNodeType.RUN_CONTENT);
		GitHubNativePositionObject owner = new GitHubNativePositionObject();
		owner.setType(GitHubPathNodeType.OWNER);
		List<GitHubNativePositionObject> collapsed = GGitHubRemoteVirtualFilesystemConsumingServiceImpl
				.contentAsDocument(List.of(owner, run, content));
		assertEquals(2, collapsed.size());
		assertTrue(run.isResource());
		assertFalse(run.isResourceWithChilds());
	}

	@Test
	void theNextCursorOfALinkHeader() {
		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.LINK,
				"<https://api.github.com/orgs/acme/projectsV2?per_page=100&before=X1>; rel=\"prev\", "
						+ "<https://api.github.com/orgs/acme/projectsV2?per_page=100&after=Y2>; rel=\"next\"");
		assertEquals("Y2", GitHubRemoteTree.nextAfter(headers));
		assertNull(GitHubRemoteTree.nextAfter(new HttpHeaders()));
	}

	@Test
	void baseUris() {
		assertEquals("https://api.github.com", GitHubApiClientFactory.normalizeBaseUri(null));
		assertEquals("https://api.github.com", GitHubApiClientFactory.normalizeBaseUri("https://github.com/"));
		assertEquals("https://ghe.example.com/api/v3", GitHubApiClientFactory.normalizeBaseUri("https://ghe.example.com"));
		assertEquals("https://ghe.example.com/api/v3",
				GitHubApiClientFactory.normalizeBaseUri("https://ghe.example.com/api/v3/"));
		assertEquals("https://github.com", GitHubConnection.webBaseUri("https://api.github.com"));
		assertEquals("https://ghe.example.com", GitHubConnection.webBaseUri("https://ghe.example.com/api/v3"));
	}
}
