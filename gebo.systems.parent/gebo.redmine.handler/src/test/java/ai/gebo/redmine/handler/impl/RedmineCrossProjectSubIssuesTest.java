/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.redmine.handler.impl;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.between;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.hamcrest.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.redmine.client.invoker.ApiClient;
import ai.gebo.redmine.handler.GRedmineProjectEndpoint;
import ai.gebo.redmine.handler.GRedmineSystem;
import ai.gebo.redmine.handler.model.RedmineNativePositionObject;
import ai.gebo.redmine.handler.model.RedmineNavigationCoordinates;
import ai.gebo.redmine.handler.model.RedminePathComponent;
import ai.gebo.redmine.handler.model.RedminePathNodeType;
import ai.gebo.redmine.handler.model.RedmineSection;
import ai.gebo.systems.abstraction.layer.IGContentsAccessErrorConsumer;

/**
 * A sub-issue of another project's issue: issue #10 of project alpha has the
 * sub-issues #11 (alpha) and #20 (beta); #20 has an attachment, a private note
 * and the sub-issue #21 (beta); #30 is beta's top level issue. #20 is read once,
 * with beta's project: under #10 when beta is in the data source, at beta's top
 * level when alpha is not. Browsing shows it in both places. Redmine is played
 * by a mock server answering the generated client's calls; an unexpected call
 * fails the test.
 */
class RedmineCrossProjectSubIssuesTest {
	static final String BASE = "http://redmine.test";
	static final String ACCOUNT = """
			{"user":{"id":1,"login":"admin","admin":true,"firstname":"Redmine","lastname":"Admin",
			 "mail":"admin@redmine.test","created_on":"2026-01-01T10:00:00Z","status":1}}""";
	static final String ISSUE_10 = """
			{"issue":{"id":10,"project":{"id":1,"name":"Alpha"},"subject":"Release 2.0",
			 "updated_on":"2026-01-03T10:00:00Z",
			 "children":[{"id":11,"subject":"Alpha task"},{"id":20,"subject":"Beta task"}],
			 "attachments":[],"journals":[]}}""";
	static final String ISSUE_20 = """
			{"issue":{"id":20,"project":{"id":2,"name":"Beta"},"parent":{"id":10},"subject":"Beta task",
			 "updated_on":"2026-01-03T10:00:00Z",
			 "attachments":[{"id":77,"filename":"beta.log","filesize":10,"content_type":"text/plain",
			  "created_on":"2026-01-02T10:00:00Z"}],
			 "journals":[{"id":102,"user":{"id":11,"name":"Bob Builder"},"notes":"Internal only",
			  "created_on":"2026-01-03T10:00:00Z","private_notes":true,"details":[]}],
			 "children":[{"id":21,"subject":"Beta detail"}]}}""";
	static final String SUB_ISSUES_OF_10 = """
			{"issues":[{"id":11,"project":{"id":1,"name":"Alpha"},"parent":{"id":10},"subject":"Alpha task"},
			 {"id":20,"project":{"id":2,"name":"Beta"},"parent":{"id":10},"subject":"Beta task"}],
			 "total_count":2,"offset":0,"limit":100}""";
	static final String SUB_ISSUES_OF_20 = """
			{"issues":[{"id":21,"project":{"id":2,"name":"Beta"},"parent":{"id":20},"subject":"Beta detail"}],
			 "total_count":1,"offset":0,"limit":100}""";
	static final String BETA_TOP_LEVEL = """
			{"issues":[{"id":30,"project":{"id":2,"name":"Beta"},"subject":"Beta own"}],
			 "total_count":1,"offset":0,"limit":100}""";
	static final String BETA_SUB_ISSUES = """
			{"issues":[{"id":20,"project":{"id":2,"name":"Beta"},"parent":{"id":10},"subject":"Beta task"},
			 {"id":21,"project":{"id":2,"name":"Beta"},"parent":{"id":20},"subject":"Beta detail"}],
			 "total_count":2,"offset":0,"limit":100}""";

	MockRestServiceServer server;
	RedmineConnection connection;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = ApiClient.buildRestClientBuilder(RedmineApiClientFactory.MAPPER);
		server = MockRestServiceServer.bindTo(builder).ignoreExpectOrder(true).build();
		RestClient restClient = builder.build();
		ApiClient apiClient = new ApiClient(restClient);
		apiClient.setBasePath(BASE);
		connection = new RedmineConnection(apiClient, restClient, BASE);
		expect(startsWith(BASE + "/my/account.json"), ACCOUNT);
		expect(startsWith(BASE + "/projects/alpha.json"), project(1, "alpha", "Alpha"));
		expect(startsWith(BASE + "/projects/1.json"), project(1, "alpha", "Alpha"));
		expect(startsWith(BASE + "/projects/beta.json"), project(2, "beta", "Beta"));
		expect(startsWith(BASE + "/projects/2.json"), project(2, "beta", "Beta"));
		expect(startsWith(BASE + "/issues/20.json"), ISSUE_20);
		expect(allOf(startsWith(BASE + "/issues.json"), containsString("parent_id=10")), SUB_ISSUES_OF_10);
		expect(allOf(startsWith(BASE + "/issues.json"), containsString("parent_id=20")), SUB_ISSUES_OF_20);
	}

	static String project(int id, String identifier, String name) {
		return """
				{"project":{"id":%d,"identifier":"%s","name":"%s",
				 "enabled_modules":[{"id":1,"name":"issue_tracking"}]}}""".formatted(id, identifier, name);
	}

	/** An answer Redmine may be asked for any number of times; a request none matches fails the test. */
	void expect(Matcher<String> request, String answer) {
		server.expect(between(0, Integer.MAX_VALUE), requestTo(request))
				.andRespond(withSuccess(answer, MediaType.APPLICATION_JSON));
	}

	/** Issue #10 as its own read (its parent check) and as the children read. */
	void expectIssue10() {
		expect(startsWith(BASE + "/issues/10.json"), ISSUE_10);
	}

	/**
	 * Beta's Issues section: its top level issues ({@code parent_id=!*}) and its
	 * sub-issues ({@code parent_id=*}), as the client encodes them.
	 */
	void expectBetaIssues() {
		expect(allOf(startsWith(BASE + "/issues.json"), containsString("project_id=beta"),
				containsString("parent_id=%21%2A")), BETA_TOP_LEVEL);
		expect(allOf(startsWith(BASE + "/issues.json"), containsString("project_id=beta"),
				containsString("parent_id=%2A")), BETA_SUB_ISSUES);
	}

	static List<VFilesystemReference> selection(String... projects) {
		List<VFilesystemReference> selection = new ArrayList<VFilesystemReference>();
		for (String project : projects) {
			VFilesystemReference reference = new VFilesystemReference();
			reference.root = RedmineNavigationUtil.toRoot(project, project, BASE + "/projects/" + project);
			selection.add(reference);
		}
		return selection;
	}

	static RedmineNativePositionObject child(List<RedmineNativePositionObject> children, RedminePathNodeType type,
			String id) {
		return children.stream().filter(c -> c.getType() == type && c.getId().equals(id)).findFirst().orElse(null);
	}

	static List<String> ids(List<RedmineNativePositionObject> children, RedminePathNodeType type) {
		return children.stream().filter(c -> c.getType() == type).map(RedmineNativePositionObject::getId).toList();
	}

	static String projectOf(RedmineNativePositionObject node) {
		return (String) node.getResourceReferenceMetaInfos().get(RedmineNativePositionObject.REDMINE_PROJECT_ID);
	}

	@Test
	void withBothProjectsSelectedItIsUnderItsParentWithItsOwnProjectAndNotAtItsTopLevel() {
		expectIssue10();
		expectBetaIssues();
		RedmineRemoteTree tree = new RedmineRemoteTree(connection, selection("alpha", "beta"));
		tree.project("alpha");

		List<RedmineNativePositionObject> underParent = tree.children("alpha", RedminePathNodeType.ISSUE, "10");
		List<RedmineNativePositionObject> underSubIssue = tree.children("alpha", RedminePathNodeType.ISSUE, "20");
		List<RedmineNativePositionObject> betaTopLevel = tree.children("beta", RedminePathNodeType.SECTION,
				RedmineSection.ISSUES.name());

		assertEquals(List.of("11", "20"), ids(underParent, RedminePathNodeType.ISSUE));
		assertEquals("alpha", projectOf(child(underParent, RedminePathNodeType.ISSUE, "11")));
		RedmineNativePositionObject subIssue = child(underParent, RedminePathNodeType.ISSUE, "20");
		assertEquals("beta", projectOf(subIssue));
		assertEquals("beta",
				subIssue.getResourceReferenceMetaInfos().get(RedmineNativePositionObject.REDMINE_PROJECT_IDENTIFIER));
		// its code does not depend on the project it is listed in
		assertEquals("issue-20", subIssue.getCode());
		// what is under it carries its own project too
		assertEquals(List.of(RedminePathNodeType.ISSUE_CONTENT, RedminePathNodeType.ATTACHMENT,
				RedminePathNodeType.PRIVATE_NOTE, RedminePathNodeType.ISSUE),
				underSubIssue.stream().map(RedmineNativePositionObject::getType).toList());
		for (RedmineNativePositionObject node : underSubIssue) {
			assertEquals("beta", projectOf(node), node.toString());
		}
		// read under its parent, it is not at the top level of its own project
		assertEquals(List.of("30"), ids(betaTopLevel, RedminePathNodeType.ISSUE));
	}

	@Test
	void withOnlyTheParentsProjectSelectedItIsNotUnderItsParent() {
		expectIssue10();
		RedmineRemoteTree tree = new RedmineRemoteTree(connection, selection("alpha"));
		tree.project("alpha");

		List<RedmineNativePositionObject> underParent = tree.children("alpha", RedminePathNodeType.ISSUE, "10");

		// the sub-issue of its own project is listed as before
		assertEquals(List.of("11"), ids(underParent, RedminePathNodeType.ISSUE));
		assertEquals("alpha", projectOf(child(underParent, RedminePathNodeType.ISSUE, "11")));
		assertEquals(List.of("alpha"), underParent.stream().map(RedmineCrossProjectSubIssuesTest::projectOf)
				.distinct().toList());
	}

	@Test
	void withOnlyItsOwnProjectSelectedItIsAtItsTopLevel() {
		expectIssue10();
		expectBetaIssues();
		RedmineRemoteTree tree = new RedmineRemoteTree(connection, selection("beta"));
		tree.project("beta");

		List<RedmineNativePositionObject> betaTopLevel = tree.children("beta", RedminePathNodeType.SECTION,
				RedmineSection.ISSUES.name());

		// #21's parent is a beta issue: it is under #20
		assertEquals(List.of("30", "20"), ids(betaTopLevel, RedminePathNodeType.ISSUE));
		assertEquals("beta", projectOf(child(betaTopLevel, RedminePathNodeType.ISSUE, "20")));
		List<RedmineNativePositionObject> underSubIssue = tree.children("beta", RedminePathNodeType.ISSUE, "20");
		assertEquals(List.of("21"), ids(underSubIssue, RedminePathNodeType.ISSUE));
		for (RedmineNativePositionObject node : underSubIssue) {
			assertEquals("beta", projectOf(node), node.toString());
		}
	}

	/** A selected path of a project: its steps encoded as the browsing gives them. */
	static VFilesystemReference selected(String project, String absolutePath) {
		VFilesystemReference reference = selection(project).get(0);
		reference.path = new PathInfo();
		reference.path.absolutePath = absolutePath;
		return reference;
	}

	@Test
	void withAnotherPartOfTheParentsProjectSelectedItIsAtItsTopLevel() {
		expectIssue10();
		expectBetaIssues();
		// alpha's Wiki is in the data source: the crawl never walks alpha's issues
		RedmineRemoteTree tree = new RedmineRemoteTree(connection,
				List.of(selected("alpha", "SECTION:WIKI"), selection("beta").get(0)));

		List<RedmineNativePositionObject> betaTopLevel = tree.children("beta", RedminePathNodeType.SECTION,
				RedmineSection.ISSUES.name());

		assertEquals(List.of("30", "20"), ids(betaTopLevel, RedminePathNodeType.ISSUE));
	}

	@Test
	void withTheParentsIssuesWalkedItIsNotAtItsTopLevel() {
		expectIssue10();
		expectBetaIssues();
		// the parent selected itself, or its project's Issues section
		for (VFilesystemReference parentSide : List.of(selected("alpha", "SECTION:ISSUES|ISSUE:10"),
				selected("alpha", "SECTION:ISSUES"))) {
			RedmineRemoteTree tree = new RedmineRemoteTree(connection, List.of(parentSide, selection("beta").get(0)));

			List<RedmineNativePositionObject> betaTopLevel = tree.children("beta", RedminePathNodeType.SECTION,
					RedmineSection.ISSUES.name());

			assertEquals(List.of("30"), ids(betaTopLevel, RedminePathNodeType.ISSUE), parentSide.path.absolutePath);
		}
	}

	@Test
	void aSelectedProjectNamedByItsNumericIdCountsToo() {
		expectIssue10();
		expectBetaIssues();
		RedmineRemoteTree tree = new RedmineRemoteTree(connection, selection("1", "beta"));

		List<RedmineNativePositionObject> betaTopLevel = tree.children("beta", RedminePathNodeType.SECTION,
				RedmineSection.ISSUES.name());

		assertEquals(List.of("30"), ids(betaTopLevel, RedminePathNodeType.ISSUE));
	}

	@Test
	void browsingShowsItUnderItsParentAndAtItsTopLevel() {
		// no parent is read while browsing: issue #10 is only asked for its children
		expect(allOf(startsWith(BASE + "/issues/10.json"), containsString("children")), ISSUE_10);
		expectBetaIssues();
		RedmineRemoteTree tree = new RedmineRemoteTree(connection);

		List<RedmineNativePositionObject> underParent = tree.children("alpha", RedminePathNodeType.ISSUE, "10");
		List<RedmineNativePositionObject> betaTopLevel = tree.children("beta", RedminePathNodeType.SECTION,
				RedmineSection.ISSUES.name());

		assertEquals(List.of("11", "20"), ids(underParent, RedminePathNodeType.ISSUE));
		assertEquals("alpha", projectOf(child(underParent, RedminePathNodeType.ISSUE, "11")));
		assertEquals("beta", projectOf(child(underParent, RedminePathNodeType.ISSUE, "20")));
		assertEquals(List.of("30", "20"), ids(betaTopLevel, RedminePathNodeType.ISSUE));
	}

	@Test
	void aSelectedPathThroughItResolvesWithItsOwnProject() throws Exception {
		expectIssue10();
		GRedmineRemoteVirtualFilesystemConsumingServiceImpl service = new GRedmineRemoteVirtualFilesystemConsumingServiceImpl(
				mock(IGDocumentReferenceFactory.class), mock(RedmineApiClientFactory.class));
		RedmineNavigationCoordinates position = new RedmineNavigationCoordinates();
		position.setRoot(RedmineNavigationUtil.toRoot("alpha", "Alpha", null));
		position.getBrowsingStepsCustom()
				.addAll(List.of(new RedminePathComponent(RedminePathNodeType.SECTION, RedmineSection.ISSUES.name()),
						new RedminePathComponent(RedminePathNodeType.ISSUE, "10"),
						new RedminePathComponent(RedminePathNodeType.ISSUE, "20"),
						new RedminePathComponent(RedminePathNodeType.ATTACHMENT, "77")));
		expect(startsWith(BASE + "/attachments/77.json"), """
				{"attachment":{"id":77,"filename":"beta.log","filesize":10,"content_type":"text/plain",
				 "created_on":"2026-01-02T10:00:00Z"}}""");

		List<RedmineNativePositionObject> natives = service.toResourcesNativeCoordinates(position, null,
				Map.of(GRedmineRemoteVirtualFilesystemConsumingServiceImpl.REDMINE_TREE,
						new RedmineRemoteTree(connection, selection("alpha"))));

		assertEquals(List.of("alpha", "alpha", "alpha", "beta", "beta"),
				natives.stream().map(RedmineCrossProjectSubIssuesTest::projectOf).toList());
	}

	@Test
	void anIngestionReadsItsDataSourceFromTheSelectedPaths() throws Exception {
		expectIssue10();
		expectBetaIssues();
		RedmineApiClientFactory clientFactory = mock(RedmineApiClientFactory.class);
		GRedmineSystem system = new GRedmineSystem();
		when(clientFactory.getConnection(system)).thenReturn(connection);
		GRedmineRemoteVirtualFilesystemConsumingServiceImpl service = new GRedmineRemoteVirtualFilesystemConsumingServiceImpl(
				mock(IGDocumentReferenceFactory.class), clientFactory);
		GRedmineProjectEndpoint endpoint = new GRedmineProjectEndpoint();
		endpoint.setPaths(selection("beta"));

		RedmineRemoteTree tree = (RedmineRemoteTree) service
				.createEnvironment(system, endpoint, mock(IGContentsAccessErrorConsumer.class))
				.get(GRedmineRemoteVirtualFilesystemConsumingServiceImpl.REDMINE_TREE);

		assertEquals(List.of("30", "20"), ids(
				tree.children("beta", RedminePathNodeType.SECTION, RedmineSection.ISSUES.name()),
				RedminePathNodeType.ISSUE));
	}
}
