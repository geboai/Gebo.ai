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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.architecture.documents.cache.service.IDocumentsChunkService;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.jobs.GJobStatus;
import ai.gebo.knlowledgebase.model.systems.GSystemRole;
import ai.gebo.knowledgebase.repositories.UserMessageRepository;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.redmine.handler.GRedmineProjectEndpoint;
import ai.gebo.redmine.handler.GRedmineSystem;
import ai.gebo.redmine.handler.impl.RedmineContentManagementHandlerImpl;
import ai.gebo.redmine.handler.impl.RedmineNavigationUtil;
import ai.gebo.redmine.handler.impl.RedmineSearchService;
import ai.gebo.redmine.search.api.RedmineIssuesSearchFilter;
import ai.gebo.redmine.handler.model.RedmineNativePositionObject;
import ai.gebo.redmine.handler.repositories.RedmineSystemRepository;
import ai.gebo.secrets.model.GeboTokenContent;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Full integration test of the Redmine ingestion through the
 * {@code gebo.redmine.handler} module: the LLMs are the fake ones of the base
 * class, the ingestion, chunking and embedding pipeline is the real one.
 * <p>
 * The data source is a real Redmine ({@code redmine} image on its default
 * SQLite database) started as a container, once per supported release line, bootstrapped with a rails runner
 * script (default data, REST API on, the admin API key) and filled through its
 * REST API: two projects, a parent with a sub-issue, a closed issue, issue notes
 * (one of them private) and attachments, a wiki tree with an attachment and a
 * project file, and a sub-issue in the subproject of an issue of the parent
 * project. A data source selecting both projects must ingest every one of
 * them as its own document, with the issue history and the attachments' text in
 * the vectors, and the private note as a document of its own that the issue
 * content does not hold. The subproject's sub-issue is read once, under its
 * parent, with its own project; a data source selecting the subproject alone
 * reads it at the subproject's top level.
 */
public class RedmineIngestionIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String SECRET_KEY_BASE = "gebo-redmine-it-only-secret-key-base-0123456789abcdef";

	/**
	 * Every Redmine release line the handler supports: the 7.0 line the client
	 * spec describes and the 6.1 line still widely installed.
	 */
	static final String[] REDMINE_IMAGES = { "redmine:6.1.6", "redmine:7.0.3" };

	private static GenericContainer<?> redmineContainer(String image) {
		return new GenericContainer<>(DockerImageName.parse(image)).withExposedPorts(3000)
				.withEnv("REDMINE_SECRET_KEY_BASE", SECRET_KEY_BASE).withStartupAttempts(2)
				.waitingFor(Wait.forHttp("/").forStatusCode(200).withStartupTimeout(Duration.ofMinutes(5)));
	}

	private GenericContainer<?> redmine = null;

	private static final JsonMapper JSON = JsonMapper.builder().build();
	private final HttpClient http = HttpClient.newHttpClient();
	private String baseUri = null;
	private String apiKey = null;

	@Autowired
	RedmineSystemRepository redmineSystemsRepository;
	@Autowired
	UserMessageRepository userMessageRepository;
	@Autowired
	RedmineSearchService redmineSearchService;
	@Autowired
	IDocumentsChunkService chunkingService;

	/**
	 * The documents of the seeded data: issues #1 (with its attachment and its
	 * private note), #2 (sub-issue of #1) and #3 (closed) of gebo-demo, #4 and #5
	 * (sub-issue of #1) of gebo-demo-sub, the wiki pages Wiki, Install_guide (with
	 * its attachment) and Linux_setup, and the project file; besides them the files of
	 * the zip of issue #1.
	 */
	static final int EXPECTED_DOCUMENTS = 12 + EVIDENCE_FILES;
	static final String PUBLIC_NOTE = "Reproduced on version 6.0";
	static final String PRIVATE_NOTE = "Internal only: Contoso Pharma reported this crash under its support contract.";
	/** The issue the notes are on and the journal of its private note, as seeded. */
	private int crashIssue = 0;
	private int privateNoteJournal = 0;
	/** The sub-issue of the subproject whose parent is the crash issue, as seeded. */
	private int crossProjectSubIssue = 0;

	@ParameterizedTest(name = "{0}")
	@FieldSource("REDMINE_IMAGES")
	public void testRedmineIngestion(String image) throws Exception {
		try (GenericContainer<?> container = redmineContainer(image)) {
			container.start();
			redmine = container;
			ingest(image);
		} finally {
			redmine = null;
		}
	}

	private void ingest(String image) throws Exception {
		baseUri = "http://" + redmine.getHost() + ":" + redmine.getMappedPort(3000);
		LOGGER.info(image + " reachable at " + baseUri);
		apiKey = bootstrap();
		seed();

		// the credentials as the fast setup stores them: a TOKEN secret with the API key
		GeboTokenContent token = new GeboTokenContent();
		token.setToken(apiKey);
		String secretId = secretsAccessService.storeSecret(token, "Redmine integration test account",
				RedmineContentManagementHandlerImpl.REDMINE);

		GRedmineSystem system = new GRedmineSystem();
		system.setDescription("Test Redmine system " + image);
		system.setBaseUri(baseUri);
		system.setSecretCode(secretId);
		system.setUsedCapabilities(List.of(GSystemRole.DOCUMENTS_MANAGEMENT));
		system.setCreationDate(new Date());
		system.setModificationDate(new Date());
		system.setContentManagementSystemType(RedmineContentManagementHandlerImpl.REDMINE);
		system = persistentObjectManager.insert(system);

		GRedmineProjectEndpoint endpoint = createAndPersist("Redmine ingestion test " + image.replace(':', ' '), GRedmineProjectEndpoint.class);
		endpoint.setRedmineSystemCode(system.getCode());
		List<VFilesystemReference> paths = new ArrayList<VFilesystemReference>();
		for (String project : List.of("gebo-demo", "gebo-demo-sub")) {
			VFilesystemReference reference = new VFilesystemReference();
			reference.root = RedmineNavigationUtil.toRoot(project, project, baseUri + "/projects/" + project);
			paths.add(reference);
		}
		endpoint.setPaths(paths);
		endpoint.setOpenZips(true);
		endpoint = persistentObjectManager.update(endpoint);

		runAndWaitDoneCheckingResults(endpoint, EXPECTED_DOCUMENTS, true);

		List<Document> stored = awaitSettledVectorStoreContent(getTestVectorStore(), x -> false);
		assertContains(stored, PUBLIC_NOTE, "the notes of issue #1");
		assertPrivateNoteIsADocumentOfItsOwn(stored);
		assertContains(stored, "NullPointerException at Exporter.save", "the attachment of issue #1");
		assertContains(stored, "configure the mail server", "the Install_guide wiki page");
		assertContains(stored, "first public release with the PDF export", "the project file");
		assertContains(stored, "How do we share the wiki", "the issue of the subproject");
		assertNotNull(redmineSystemsRepository.findById(system.getCode()).orElse(null),
				"The Redmine system must still be resolvable after ingestion");
		// both projects selected: a child document of its parent of the other project
		assertCrossProjectSubIssueReadOnce(endpoint, "/issue-" + crashIssue + ".md");
		assertTheEvidenceIsOpened(endpoint, stored);
		// the crash issue with its attachments and its private note, and not its sub-issues;
		// the guide with its attachment, and not the page under it
		assertEveryTreeIsReadAgain(endpoint, List.of(2, 3 + EVIDENCE_DOCUMENTS));
		assertTheLiveSearchesFindTheSeededContents(system);

		// the subproject alone: at its top level, its parent's project not being selected
		GRedmineProjectEndpoint subprojectOnly = createAndPersist(
				"Redmine subproject test " + image.replace(':', ' '), GRedmineProjectEndpoint.class);
		subprojectOnly.setRedmineSystemCode(system.getCode());
		VFilesystemReference subproject = new VFilesystemReference();
		subproject.root = RedmineNavigationUtil.toRoot("gebo-demo-sub", "gebo-demo-sub",
				baseUri + "/projects/gebo-demo-sub");
		subprojectOnly.setPaths(new ArrayList<VFilesystemReference>(List.of(subproject)));
		subprojectOnly = persistentObjectManager.update(subprojectOnly);
		// issues #4 and #5, besides the documents of the first data source
		runAndWaitDoneCheckingResults(subprojectOnly, EXPECTED_DOCUMENTS + 2, true);
		assertCrossProjectSubIssueReadOnce(subprojectOnly, null);
		assertEveryTreeIsReadAgain(subprojectOnly, List.of());

		cleanPersistent(subprojectOnly);
		cleanPersistent(endpoint);
		persistentObjectManager.delete(system);
		secretsAccessService.deleteSecret(secretId);
	}

	/**
	 * The live searches the chat agents use, on the same Redmine: a text search over
	 * issues and wiki pages, a native search by tracker and state (through the
	 * issues queries) and a native text search scoped to one project (through the
	 * Redmine full text search), each result streamed back as the ingestion reads it.
	 */
	private void assertTheLiveSearchesFindTheSeededContents(GRedmineSystem system) throws Exception {
		final String systemCode = system.getCode();
		SearchableSystemMetaData searchable = LiveSearchChecks.searchable(redmineSearchService,
				c -> c instanceof GRedmineSystem s && systemCode.equals(s.getCode()));

		SearchQuery text = new SearchQuery();
		text.setQueryText("exporter NullPointerException");
		SearchResult crash = LiveSearchChecks.withTitle(redmineSearchService.search(text, searchable, 10),
				"Crash on save when the title contains a slash");
		assertTrue(LiveSearchChecks.load(redmineSearchService, LiveSearchChecks.childWithId(crash, "issue-content-"))
				.contains("throws a NullPointerException in the exporter"), "The issue result streams the issue");
		SearchResult crashLog = crash.getChilds().stream().filter(c -> c.getResultReference() != null
				&& "crash-log.txt".equals(c.getResultReference().getName())).findFirst()
				.orElseThrow(() -> new AssertionError("The crash issue result holds its attachment: "
						+ LiveSearchChecks.ids(crash.getChilds())));
		assertTrue(LiveSearchChecks.load(redmineSearchService, crashLog)
				.contains("NullPointerException at Exporter.save"), "The attachment result streams the attachment");
		LiveSearchChecks.assertReadAlongWith(chunkingService, crash, crashLog, "NullPointerException at Exporter.save");
		// what the chat agents read of it: the result itself, chunked
		String read = LiveSearchChecks.chunked(chunkingService, crash);
		assertTrue(read.contains("NullPointerException in the exporter"),
				"The chat reads the issue of the result: \"" + read + "\"");

		text.setQueryText("mail server");
		SearchResult guide = LiveSearchChecks.withTitle(redmineSearchService.search(text, searchable, 10),
				"Install_guide");
		assertTrue(LiveSearchChecks.load(redmineSearchService, LiveSearchChecks.childWithId(guide, "wiki-content-"))
				.contains("configure the mail server"), "The wiki page result streams the page");

		// the issues queries: a closed Feature is the PDF export only
		RedmineIssuesSearchFilter closedFeatures = new RedmineIssuesSearchFilter();
		closedFeatures.setTrackers(List.of("Feature"));
		closedFeatures.setOpen(false);
		List<SearchResult> found = redmineSearchService.nativeSearch(closedFeatures, searchable, 10);
		assertEquals(List.of("Export issues to PDF"), found.stream()
				.map(r -> r.getResultReference().getTitle().replaceFirst("^#\\d+ ", "")).toList(),
				"One closed Feature: " + LiveSearchChecks.titles(found));
		assertTrue(LiveSearchChecks.load(redmineSearchService, LiveSearchChecks.childWithId(found.get(0),
				"issue-content-")).contains("Users want a PDF export"), "The native result streams the issue");

		// the full text search scoped to the subproject: the wiki question, not the
		// issues of the parent project
		RedmineIssuesSearchFilter inTheSubproject = new RedmineIssuesSearchFilter();
		inTheSubproject.setProjects(List.of("gebo-demo-sub"));
		inTheSubproject.setTextTerms(List.of("wiki"));
		found = redmineSearchService.nativeSearch(inTheSubproject, searchable, 10);
		assertEquals(1, found.size(), "One issue of the subproject speaks of the wiki: "
				+ LiveSearchChecks.titles(found));
		LiveSearchChecks.withTitle(found, "Question about the subproject setup");
	}

	/**
	 * A selected project of a Redmine that cannot be reached is one failure: the
	 * handler records it, with what the administrator can do, and the shared walk
	 * does not record it a second time; it used to be told three times (the
	 * handler's error, its own message and the walk's error).
	 */
	@Test
	public void aRedmineThatCannotBeReachedIsToldOnce() throws Exception {
		GeboTokenContent token = new GeboTokenContent();
		token.setToken("not-a-key");
		String secretId = secretsAccessService.storeSecret(token, "Unreachable Redmine test account",
				RedmineContentManagementHandlerImpl.REDMINE);
		String unreachable = "http://localhost:1";
		GRedmineSystem system = new GRedmineSystem();
		system.setDescription("Unreachable Redmine system");
		system.setBaseUri(unreachable);
		system.setSecretCode(secretId);
		system.setUsedCapabilities(List.of(GSystemRole.DOCUMENTS_MANAGEMENT));
		system.setCreationDate(new Date());
		system.setModificationDate(new Date());
		system.setContentManagementSystemType(RedmineContentManagementHandlerImpl.REDMINE);
		system = persistentObjectManager.insert(system);
		GRedmineProjectEndpoint endpoint = createAndPersist("Unreachable Redmine data source",
				GRedmineProjectEndpoint.class);
		endpoint.setRedmineSystemCode(system.getCode());
		VFilesystemReference reference = new VFilesystemReference();
		reference.root = RedmineNavigationUtil.toRoot("gebo-demo", "gebo-demo", unreachable + "/projects/gebo-demo");
		endpoint.setPaths(new ArrayList<VFilesystemReference>(List.of(reference)));
		endpoint = persistentObjectManager.update(endpoint);

		GJobStatus job = ingestionJobService.executeSyncJob(endpoint, null, GWorkflowType.STANDARD.name(),
				GStandardWorkflow.INGESTION.name(), null);
		List<GUserMessage> errors = awaitErrorMessages(job.getCode());

		assertEquals(1, errors.size(), "one failure, one error message: " + errors.stream()
				.map(m -> m.getSummary() + " / " + m.getDetail()).collect(Collectors.joining(" | ")));
		assertTrue(errors.get(0).getSummary().contains("the Redmine project gebo-demo"),
				"it names the project as the administrator reads it: " + errors.get(0).getSummary());
		assertTrue(errors.get(0).getDetail().contains("Cannot connect to " + unreachable),
				"it tells what to check: " + errors.get(0).getDetail());

		cleanPersistent(endpoint);
		persistentObjectManager.delete(system);
		secretsAccessService.deleteSecret(secretId);
	}

	private List<GUserMessage> awaitErrorMessages(String jobCode) throws InterruptedException {
		List<GUserMessage> errors = List.of();
		// the jobs master stores the user messages in batches, flushed when its queue
		// waits for a while: a message can take some tens of seconds to be stored
		for (int i = 0; i < 60 && errors.isEmpty(); i++) {
			errors = errorMessagesOf(jobCode);
			if (errors.isEmpty()) {
				Thread.sleep(1000);
			}
		}
		// a few more seconds for a second message, if one were sent
		Thread.sleep(5000);
		return errorMessagesOf(jobCode);
	}

	private List<GUserMessage> errorMessagesOf(String jobCode) {
		try (var messages = userMessageRepository.findByJobId(jobCode)) {
			return messages.filter(m -> m.getSeverity() == GUserMessage.MsgServerity.error)
					.collect(Collectors.toList());
		}
	}

	/**
	 * The private note is in one document only, its own, and the issue content
	 * keeps the public note without it.
	 */
	private void assertPrivateNoteIsADocumentOfItsOwn(List<Document> stored) {
		Map<String, String> textByDocument = new LinkedHashMap<String, String>();
		for (Document vector : stored) {
			Object code = vector.getMetadata() != null ? vector.getMetadata().get(DocumentMetaInfos.CONTENT_CODE)
					: null;
			if (code != null && vector.getText() != null) {
				textByDocument.merge(code.toString(), vector.getText(), (a, b) -> a + "\n" + b);
			}
		}
		List<String> holdingThePrivateNote = textByDocument.entrySet().stream()
				.filter(e -> e.getValue().contains(PRIVATE_NOTE)).map(Map.Entry::getKey).toList();
		assertEquals(1, holdingThePrivateNote.size(),
				"The private note must be in one document only: " + holdingThePrivateNote);
		assertTrue(holdingThePrivateNote.get(0).endsWith("/private-note-" + privateNoteJournal),
				"The private note must be its own document: " + holdingThePrivateNote.get(0));
		List<String> issueContents = textByDocument.keySet().stream()
				.filter(code -> code.endsWith("/issue-" + crashIssue + ".md")).toList();
		assertEquals(1, issueContents.size(), "One content document of issue #" + crashIssue + ": "
				+ textByDocument.keySet());
		String issueContent = textByDocument.get(issueContents.get(0));
		assertTrue(issueContent.contains(PUBLIC_NOTE), "The issue content keeps its public note");
		assertFalse(issueContent.contains(PRIVATE_NOTE), "The issue content must not hold the private note");
		assertFalse(issueContent.contains("private note"), "The issue content must not tell of the private note");
	}

	/**
	 * The subproject's sub-issue is one document of the data source, in the
	 * issues folder, child of the expected parent document (none at the top
	 * level), scoped to its own project.
	 */
	private void assertCrossProjectSubIssueReadOnce(GRedmineProjectEndpoint endpoint, String parentDocumentSuffix) {
		List<GDocumentReference> contents;
		try (Stream<GDocumentReference> all = documentReferenceRepository
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCode(endpoint.getClass().getName(),
						endpoint.getCode())) {
			contents = all.filter(d -> d.getCode() != null
					&& d.getCode().endsWith("/issue-" + crossProjectSubIssue + ".md")).toList();
		}
		assertEquals(1, contents.size(), "The sub-issue #" + crossProjectSubIssue + " must be read once: "
				+ contents.stream().map(GDocumentReference::getCode).toList());
		assertTrue(contents.get(0).getCode().endsWith("/issues/issue-" + crossProjectSubIssue + ".md"),
				"The sub-issue #" + crossProjectSubIssue + " must be in the issues folder: " + contents.get(0).getCode());
		String parent = contents.get(0).getParentDocumentCode();
		if (parentDocumentSuffix == null) {
			assertNull(parent, "The sub-issue #" + crossProjectSubIssue + " must have no parent document: " + parent);
		} else {
			assertTrue(parent != null && parent.endsWith(parentDocumentSuffix), "The sub-issue #"
					+ crossProjectSubIssue + " must be a child of " + parentDocumentSuffix + ": " + parent);
		}
		assertEquals("gebo-demo-sub",
				contents.get(0).getCustomMetaInfos().get(RedmineNativePositionObject.REDMINE_PROJECT_ID),
				"The sub-issue #" + crossProjectSubIssue + " carries its own project");
	}

	private static void assertContains(List<Document> stored, String text, String what) {
		assertTrue(stored.stream().anyMatch(d -> d.getText() != null && d.getText().contains(text)),
				"The vectors must hold " + what + " (\"" + text + "\")");
	}

	/**
	 * Runs the bootstrap script inside the container and returns the admin API key
	 * it prints.
	 */
	private String bootstrap() throws Exception {
		redmine.copyFileToContainer(MountableFile.forClasspathResource("REDMINE-IT/redmine-bootstrap.rb"),
				"/tmp/redmine-bootstrap.rb");
		ExecResult result = redmine.execInContainer("bash", "-c", "cd /usr/src/redmine && SECRET_KEY_BASE="
				+ SECRET_KEY_BASE + " bin/rails runner -e production /tmp/redmine-bootstrap.rb");
		Matcher m = Pattern.compile("ADMIN_KEY=(\\w+)").matcher(result.getStdout());
		assertTrue(m.find(), "The Redmine bootstrap must print the admin API key, stderr: " + result.getStderr());
		return m.group(1);
	}

	private JsonNode call(String method, String path, Object body) throws Exception {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUri + path))
				.header("X-Redmine-API-Key", apiKey).header("Content-Type", "application/json");
		request.method(method, body != null ? HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body))
				: HttpRequest.BodyPublishers.noBody());
		HttpResponse<String> response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
		assertTrue(response.statusCode() < 300,
				method + " " + path + " answered " + response.statusCode() + ": " + response.body());
		return response.body() == null || response.body().isBlank() ? null : JSON.readTree(response.body());
	}

	private Map<String, Object> upload(String name, String text) throws Exception {
		return upload(name, text.getBytes(StandardCharsets.UTF_8), "text/plain");
	}

	private Map<String, Object> upload(String name, byte[] content, String contentType) throws Exception {
		HttpRequest request = HttpRequest
				.newBuilder(URI.create(
						baseUri + "/uploads.json?filename=" + URLEncoder.encode(name, StandardCharsets.UTF_8)))
				.header("X-Redmine-API-Key", apiKey).header("Content-Type", "application/octet-stream")
				.POST(HttpRequest.BodyPublishers.ofByteArray(content)).build();
		HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
		assertEquals(201, response.statusCode(), "upload of " + name + ": " + response.body());
		return Map.of("token", JSON.readTree(response.body()).path("upload").path("token").asString(), "filename",
				name, "content_type", contentType);
	}

	private int project(String identifier, String name, Integer parent) throws Exception {
		Map<String, Object> project = new LinkedHashMap<String, Object>();
		project.put("name", name);
		project.put("identifier", identifier);
		project.put("is_public", false);
		project.put("enabled_module_names", List.of("issue_tracking", "wiki", "files"));
		project.put("tracker_ids", List.of(1, 2, 3));
		if (parent != null) {
			project.put("parent_id", parent);
		}
		return call("POST", "/projects.json", Map.of("project", project)).path("project").path("id").asInt();
	}

	private int issue(int projectId, int tracker, String subject, String description, Integer parent,
			List<Map<String, Object>> uploads, Integer status) throws Exception {
		Map<String, Object> issue = new LinkedHashMap<String, Object>();
		issue.put("project_id", projectId);
		issue.put("tracker_id", tracker);
		issue.put("subject", subject);
		issue.put("description", description);
		if (parent != null) {
			issue.put("parent_issue_id", parent);
		}
		if (uploads != null) {
			issue.put("uploads", uploads);
		}
		int id = call("POST", "/issues.json", Map.of("issue", issue)).path("issue").path("id").asInt();
		if (status != null) {
			call("PUT", "/issues/" + id + ".json", Map.of("issue", Map.of("status_id", status)));
		}
		return id;
	}

	private void wiki(String project, String title, String text, String parent, List<Map<String, Object>> uploads)
			throws Exception {
		Map<String, Object> page = new LinkedHashMap<String, Object>();
		page.put("text", text);
		if (parent != null) {
			page.put("parent_title", parent);
		}
		if (uploads != null) {
			page.put("uploads", uploads);
		}
		call("PUT", "/projects/" + project + "/wiki/" + title + ".json", Map.of("wiki_page", page));
	}

	/**
	 * The contents of the test, through the Redmine REST API: trackers 1 to 3 are
	 * the default Bug, Feature and Support, status 5 is Closed.
	 */
	private void seed() throws Exception {
		int demo = project("gebo-demo", "Gebo demo", null);
		int sub = project("gebo-demo-sub", "Gebo demo subproject", demo);
		project("gebo-secret", "Gebo secret", null);
		int crash = issue(demo, 1, "Crash on save when the title contains a slash",
				"Saving a document whose title contains '/' throws a NullPointerException in the exporter.", null,
				List.of(upload("crash-log.txt", "java.lang.NullPointerException at Exporter.save(Exporter.java:42)\n"),
						upload(EVIDENCE_ZIP, evidenceZip(), "application/zip")),
				null);
		call("PUT", "/issues/" + crash + ".json",
				Map.of("issue", Map.of("notes", PUBLIC_NOTE + " with the title 'Q1/Q2 report'.")));
		call("PUT", "/issues/" + crash + ".json",
				Map.of("issue", Map.of("notes", PRIVATE_NOTE, "private_notes", true)));
		crashIssue = crash;
		for (JsonNode journal : call("GET", "/issues/" + crash + ".json?include=journals", null).path("issue")
				.path("journals")) {
			if (journal.path("private_notes").asBoolean() && PRIVATE_NOTE.equals(journal.path("notes").asString())) {
				privateNoteJournal = journal.path("id").asInt();
			}
		}
		assertTrue(privateNoteJournal > 0, "The private note of issue #" + crash + " must be seeded");
		issue(demo, 2, "Add a regression test for slashes in titles",
				"Cover titles with '/', '\\' and ':' in the exporter test suite.", crash, null, null);
		issue(demo, 2, "Export issues to PDF", "Users want a PDF export of the issue list.", null, null, 5);
		issue(sub, 3, "Question about the subproject setup", "How do we share the wiki with the parent project?",
				null, null, null);
		// Redmine allows sub-issues across a project tree by default
		crossProjectSubIssue = issue(sub, 2, "Check the slash fix in the subproject exports",
				"Export a subproject document titled 'A/B' once the crash is fixed.", crash, null, null);
		wiki("gebo-demo", "Wiki", "h1. Gebo demo\n\nStart page of the demo project. See [[Install_guide]].", null,
				null);
		wiki("gebo-demo", "Install_guide", "h1. Install guide\n\nRun the installer, then configure the mail server.",
				"Wiki", List.of(upload("install-checklist.txt", "1. download\n2. install\n3. configure mail\n")));
		wiki("gebo-demo", "Linux_setup", "h1. Linux setup\n\nUse the tarball and systemd unit.", "Install_guide",
				null);
		Map<String, Object> file = new LinkedHashMap<String, Object>(
				upload("release-notes.txt", "Release 1.0: first public release with the PDF export.\n"));
		file.remove("content_type");
		file.put("description", "Release notes of version 1.0");
		call("POST", "/projects/gebo-demo/files.json", Map.of("file", file));
		LOGGER.info("Redmine seeded: projects gebo-demo, gebo-demo-sub and gebo-secret");
	}
}
