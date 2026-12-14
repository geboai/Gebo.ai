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

import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.startupcheck.OneShotStartupCheckStrategy;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.MountableFile;

import ai.gebo.architecture.documents.cache.service.IDocumentsChunkService;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.zammad.handler.impl.ZammadSearchService;
import ai.gebo.zammad.search.api.ZammadTicketsSearchFilter;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.systems.GSystemRole;
import ai.gebo.model.DocumentMetaInfos;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.systems.abstraction.layer.impl.repository.ContentHandshakeDataRepository;
import ai.gebo.zammad.handler.GZammadProjectEndpoint;
import ai.gebo.zammad.handler.GZammadSystem;
import ai.gebo.zammad.handler.controllers.ZammadSystemsController;
import ai.gebo.zammad.handler.impl.ZammadContentManagementHandlerImpl;
import ai.gebo.zammad.handler.impl.ZammadNavigationUtil;
import ai.gebo.zammad.handler.model.ZammadPathNodeType;
import ai.gebo.zammad.handler.repositories.ZammadSystemRepository;

/**
 * Full integration test of the Zammad ingestion through the
 * {@code gebo.zammad.handler} module: the LLMs are the fake ones of the base
 * class, the ingestion, chunking and embedding pipeline is the real one.
 * <p>
 * The data source is a real Zammad 7.3 (its PostgreSQL, Redis and Memcached,
 * the one-shot database init and the rails server, without Elasticsearch)
 * seeded by a rails runner script:
 * <ul>
 * <li>the group "Gebo Support", in the data source, with an open ticket holding
 * a customer message (carrying relay.log), an internal note (carrying
 * relay-config.txt) and a phone reply, and a closed ticket;</li>
 * <li>the group "Gebo Secret", out of the data source, with its ticket;</li>
 * <li>a knowledge base with a category and a sub-category, a published answer
 * with an attachment, a second published answer, an internal answer, a draft
 * and an archived answer.</li>
 * </ul>
 * A data source selecting the support group and the knowledge base must ingest
 * every ticket conversation, internal note, attachment and listed answer as its
 * own document, and nothing of the secret group, of the draft or of the
 * archived answer. The internal note is a document of its own, flagged internal
 * with its author, as the attachment of its article is: the conversation of its
 * ticket, which the ticket's customer may see in Zammad, does not hold it.
 */
public class ZammadIngestionIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String ZAMMAD_IMAGE = "ghcr.io/zammad/zammad:7.3.0-0001";
	private static final Network NETWORK = Network.newNetwork();

	static final GenericContainer<?> POSTGRES = new GenericContainer<>(DockerImageName.parse("postgres:17.12-alpine"))
			.withNetwork(NETWORK).withNetworkAliases("zammad-postgresql").withEnv("POSTGRES_USER", "zammad")
			.withEnv("POSTGRES_PASSWORD", "zammad").withEnv("POSTGRES_DB", "zammad_production")
			// the init of the image restarts the server once: ready twice
			.waitingFor(Wait.forLogMessage(".*database system is ready to accept connections.*", 2)
					.withStartupTimeout(Duration.ofMinutes(3)));
	static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:8.12-alpine"))
			.withNetwork(NETWORK).withNetworkAliases("zammad-redis");
	static final GenericContainer<?> MEMCACHED = new GenericContainer<>(
			DockerImageName.parse("memcached:1.6.45-alpine")).withNetwork(NETWORK)
			.withNetworkAliases("zammad-memcached").withCommand("memcached", "-m", "128M");

	private static GenericContainer<?> zammad(String command) {
		return new GenericContainer<>(DockerImageName.parse(ZAMMAD_IMAGE)).withNetwork(NETWORK)
				.withEnv("MEMCACHE_SERVERS", "zammad-memcached:11211").withEnv("POSTGRESQL_DB", "zammad_production")
				.withEnv("POSTGRESQL_HOST", "zammad-postgresql").withEnv("POSTGRESQL_USER", "zammad")
				.withEnv("POSTGRESQL_PASS", "zammad").withEnv("POSTGRESQL_PORT", "5432")
				.withEnv("POSTGRESQL_DB_CREATE", "false").withEnv("REDIS_URL", "redis://zammad-redis:6379")
				.withEnv("ELASTICSEARCH_ENABLED", "false").withCommand(command);
	}

	/** Creates and migrates the database, then exits. */
	static final GenericContainer<?> ZAMMAD_INIT = zammad("zammad-init").dependsOn(POSTGRES, REDIS, MEMCACHED)
			.withCreateContainerCmdModifier(cmd -> cmd.withUser("0:0"))
			.withStartupCheckStrategy(new OneShotStartupCheckStrategy().withTimeout(Duration.ofMinutes(15)));

	static final GenericContainer<?> ZAMMAD = zammad("zammad-railsserver").dependsOn(ZAMMAD_INIT)
			.withExposedPorts(3000)
			.waitingFor(Wait.forHttp("/api/v1/getting_started").forPort(3000)
					.forStatusCodeMatching(code -> code == 200 || code == 401 || code == 403)
					.withStartupTimeout(Duration.ofMinutes(10)));

	@Autowired
	ZammadSystemRepository zammadSystemsRepository;
	@Autowired
	ZammadSearchService zammadSearchService;
	@Autowired
	IDocumentsChunkService chunkingService;

	@Autowired
	ZammadSystemsController zammadSystemsController;

	@Autowired
	ContentHandshakeDataRepository acknowledgements;

	/**
	 * The documents of the seeded data: in the support group the open ticket's
	 * conversation, relay.log, its internal note and relay-config.txt, the closed
	 * ticket's conversation; in the knowledge base the install guide and its
	 * checklist, the proxy settings and the internal answer; besides them the files of
	 * the zip of the open ticket.
	 */
	static final int EXPECTED_DOCUMENTS = 9 + EVIDENCE_FILES;

	@Test
	public void testZammadIngestion() throws Exception {
		if (!ZAMMAD.isRunning()) {
			ZAMMAD.start();
		}
		try {
			String baseUri = "http://localhost:" + ZAMMAD.getMappedPort(3000);
			LOGGER.info("Zammad reachable at " + baseUri);
			Seeded seeded = seed();

			// the credentials as the fast setup stores them: a TOKEN secret with the access token
			GeboTokenContent token = new GeboTokenContent();
			token.setToken(seeded.token);
			String secretId = secretsAccessService.storeSecret(token, "Zammad integration test account",
					ZammadContentManagementHandlerImpl.ZAMMAD);

			GZammadSystem system = new GZammadSystem();
			system.setDescription("Test Zammad system");
			system.setBaseUri(baseUri);
			system.setSecretCode(secretId);
			system.setUsedCapabilities(List.of(GSystemRole.DOCUMENTS_MANAGEMENT));
			system.setCreationDate(new Date());
			system.setModificationDate(new Date());
			system.setContentManagementSystemType(ZammadContentManagementHandlerImpl.ZAMMAD);
			system = persistentObjectManager.insert(system);

			GZammadProjectEndpoint endpoint = createAndPersist("Zammad ingestion test", GZammadProjectEndpoint.class);
			endpoint.setZammadSystemCode(system.getCode());
			VFilesystemReference group = new VFilesystemReference();
			group.root = ZammadNavigationUtil.toRoot(ZammadPathNodeType.GROUP, seeded.supportGroup,
					"Tickets of Gebo Support", null);
			VFilesystemReference knowledgeBase = new VFilesystemReference();
			knowledgeBase.root = ZammadNavigationUtil.toRoot(ZammadPathNodeType.KNOWLEDGE_BASE, seeded.knowledgeBase,
					"Gebo help center", null);
			endpoint.setPaths(List.of(group, knowledgeBase));
			endpoint.setOpenZips(true);
			endpoint = persistentObjectManager.update(endpoint);

			runAndWaitDoneCheckingResults(endpoint, EXPECTED_DOCUMENTS, true);

			List<Document> stored = awaitSettledVectorStoreContent(getTestVectorStore(), x -> false);
			assertContains(stored, "Mails over 10MB bounce since Monday", "the customer message of the open ticket");
			assertContains(stored, "Confirmed on production too", "the internal note of the open ticket");
			assertContains(stored, "a fix is planned for", "the phone reply of the open ticket");
			assertContains(stored, "message too large (12MB)", "the attachment of the open ticket");
			assertContains(stored, "smtpd_message_size_limit", "the attachment of the internal note");
			assertContains(stored, "Write the mail limits page", "the closed ticket");
			assertContains(stored, "open the port 8080", "the published install guide");
			assertContains(stored, "open the browser on the gebo host", "the attachment of the install guide");
			assertContains(stored, "Set the proxy for the relay", "the answer of the sub-category");
			assertContains(stored, "The relay credentials are in the vault", "the internal answer");
			assertAbsent(stored, "nobody outside the secret group", "The group outside the data source");
			assertAbsent(stored, "Draft text never published", "The draft answer");
			assertAbsent(stored, "Archived text of an old release", "The archived answer");
			assertNotNull(zammadSystemsRepository.findById(system.getCode()).orElse(null),
					"The Zammad system must still be resolvable after ingestion");
			assertInternalNoteApart(endpoint);

			assertTheEvidenceIsOpened(endpoint, stored);
			// the install guide with its checklist; the open ticket with its attachments, its
			// internal note and the attachment of the note
			assertEveryTreeIsReadAgain(endpoint, List.of(2, 4 + EVIDENCE_DOCUMENTS));
			assertTheLiveSearchesFindTheSeededContents(system);

			// deleted through its controller, as the admin UI does: the data source, its
			// documents, their vectors and the acknowledgements of their ingestion all go
			final List<String> codes;
			try (Stream<GDocumentReference> documents = documentReferenceRepository
					.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCode(
							endpoint.getClass().getName(), endpoint.getCode())) {
				codes = documents.map(GDocumentReference::getCode).toList();
			}
			assertFalse(codes.isEmpty(), "the data source's documents");
			zammadSystemsController.deleteZammadEndpoint(endpoint);
			awaitDataSourceDeleted(endpoint, codes);
			for (String code : codes) {
				try (Stream<?> left = acknowledgements.findByContentCode(code)) {
					assertEquals(0, left.count(), "no acknowledgement of " + code + " left");
				}
			}

			// made again under the same name in the same project: the same code, and its
			// contents, unchanged since, ingested again as never seen
			GZammadProjectEndpoint again = new GZammadProjectEndpoint();
			again.setDescription(endpoint.getDescription());
			again.setParentProjectCode(endpoint.getParentProjectCode());
			again.setZammadSystemCode(system.getCode());
			again.setPaths(endpoint.getPaths());
			again.setOpenZips(true);
			again = persistentObjectManager.insert(again);
			final GProject project = getProject(again);
			enableWorkflowSteps(persistentObjectManager.findById(GKnowledgeBase.class,
					project.getRootKnowledgeBaseCode()), project, again);
			assertEquals(endpoint.getCode(), again.getCode(), "the data source made again has the same code");
			// the deletion above erased the vectors on purpose (awaitDataSourceDeleted
			// checked it): the test store keeps their ids, so no check that none was deleted
			runAndWaitDoneCheckingResults(again, EXPECTED_DOCUMENTS, false);
			assertContains(awaitSettledVectorStoreContent(getTestVectorStore(), x -> false),
					"Mails over 10MB bounce since Monday", "the open ticket, indexed again");

			cleanPersistent(again);
			persistentObjectManager.delete(system);
			secretsAccessService.deleteSecret(secretId);
		} finally {
			ZAMMAD.stop();
			ZAMMAD_INIT.stop();
			MEMCACHED.stop();
			REDIS.stop();
			POSTGRES.stop();
		}
	}

	/**
	 * The live searches the chat agents use, on the same Zammad (without
	 * Elasticsearch, so on its database): a text search, a native search by state
	 * in one group, a native search of a word of a message body, and a native
	 * search of the knowledge base, each result streamed back as the ingestion
	 * reads it.
	 */
	private void assertTheLiveSearchesFindTheSeededContents(GZammadSystem system) throws Exception {
		final String systemCode = system.getCode();
		SearchableSystemMetaData searchable = LiveSearchChecks.searchable(zammadSearchService,
				c -> c instanceof GZammadSystem s && systemCode.equals(s.getCode()));

		SearchQuery text = new SearchQuery();
		text.setQueryText("SMTP relay");
		SearchResult smtp = LiveSearchChecks.withTitle(zammadSearchService.search(text, searchable, 10),
				"SMTP relay rejects large mails");
		assertTrue(LiveSearchChecks.load(zammadSearchService, LiveSearchChecks.childWithId(smtp, "ticket-content-"))
				.contains("Mails over 10MB bounce since Monday"), "The ticket result streams the conversation");
		// what the chat agents read of it: the result itself, chunked
		String read = LiveSearchChecks.chunked(chunkingService, smtp);
		assertTrue(read.contains("Mails over 10MB bounce since Monday"),
				"The chat reads the conversation of the result: \"" + read + "\"");
		SearchResult relayLog = smtp.getChilds().stream().filter(c -> c.getResultReference() != null
				&& "relay.log".equals(c.getResultReference().getName())).findFirst()
				.orElseThrow(() -> new AssertionError("The SMTP ticket result holds its attachment: "
						+ LiveSearchChecks.ids(smtp.getChilds())));
		assertTrue(LiveSearchChecks.load(zammadSearchService, relayLog).contains("message too large (12MB)"),
				"The attachment result streams the attachment");
		LiveSearchChecks.assertReadAlongWith(chunkingService, smtp, relayLog, "message too large (12MB)");

		// the closed tickets of the support group: the mail limits page
		ZammadTicketsSearchFilter closedInSupport = new ZammadTicketsSearchFilter();
		closedInSupport.setGroups(List.of("Gebo Support"));
		closedInSupport.setStates(List.of("closed"));
		List<SearchResult> found = zammadSearchService.nativeSearch(closedInSupport, searchable, 10);
		assertEquals(List.of("Document the mail limits"), titlesWithoutNumber(found),
				"One closed ticket in the support group: " + LiveSearchChecks.titles(found));
		assertTrue(LiveSearchChecks.load(zammadSearchService, LiveSearchChecks.childWithId(found.get(0),
				"ticket-content-")).contains("Write the mail limits page"), "The native result streams the ticket");

		// a word of a message body, not of any title, tickets only
		ZammadTicketsSearchFilter bounced = new ZammadTicketsSearchFilter();
		bounced.setTextTerms(List.of("bounce"));
		bounced.setSearchKnowledgeBase(false);
		found = zammadSearchService.nativeSearch(bounced, searchable, 10);
		assertEquals(List.of("SMTP relay rejects large mails"), titlesWithoutNumber(found),
				"One ticket speaks of bounces: " + LiveSearchChecks.titles(found));

		// the knowledge base: the published install guide
		ZammadTicketsSearchFilter port = new ZammadTicketsSearchFilter();
		port.setTextTerms(List.of("port 8080"));
		found = zammadSearchService.nativeSearch(port, searchable, 10);
		SearchResult guide = LiveSearchChecks.withTitle(found, "Install guide");
		assertTrue(guide.getId().startsWith("answer-"), "The install guide is a knowledge base answer: " + guide.getId());
		assertTrue(LiveSearchChecks.load(zammadSearchService, LiveSearchChecks.childWithId(guide, "answer-content-"))
				.contains("open the port 8080"), "The answer result streams the answer");
	}

	/** The titles of the ticket results, without their "#number " label prefix. */
	private static List<String> titlesWithoutNumber(List<SearchResult> results) {
		return results.stream().map(r -> r.getResultReference().getTitle().replaceFirst("^#\\d+ ", "")).toList();
	}

	/**
	 * Waits for the deletion messages to have removed the data source, its documents
	 * and their vectors.
	 */
	private void awaitDataSourceDeleted(GZammadProjectEndpoint endpoint, List<String> codes) throws Exception {
		final long deadline = System.currentTimeMillis() + 60_000l;
		boolean gone = false;
		while (!gone && System.currentTimeMillis() < deadline) {
			Thread.sleep(1000);
			try (Stream<GDocumentReference> documents = documentReferenceRepository
					.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCode(
							endpoint.getClass().getName(), endpoint.getCode())) {
				gone = persistentObjectManager.findById(GZammadProjectEndpoint.class, endpoint.getCode()) == null
						&& documents.findAny().isEmpty()
						&& getTestVectorStore().getAllData().stream().noneMatch(x -> x.getMetadata() != null
								&& codes.contains(x.getMetadata().get(DocumentMetaInfos.CONTENT_CODE)));
			}
		}
		assertTrue(gone, "the data source, its documents and their vectors have to be deleted");
	}

	private static String meta(GDocumentReference document, String key) {
		Map<String, Object> metas = document.getCustomMetaInfos();
		Object value = metas != null ? metas.get(key) : null;
		return value != null ? value.toString() : null;
	}

	private static GDocumentReference single(List<GDocumentReference> documents, String what,
			Predicate<GDocumentReference> which) {
		List<GDocumentReference> found = documents.stream().filter(which).toList();
		assertEquals(1, found.size(), "one document for " + what + " among "
				+ documents.stream().map(GDocumentReference::getName).toList());
		return found.get(0);
	}

	/** The vectors of one document, read from the store's data (not its index). */
	private List<Document> vectorsOf(GDocumentReference document) {
		return getTestVectorStore().getAllData().stream().filter(x -> x.getMetadata() != null
				&& document.getCode().equals(x.getMetadata().get(DocumentMetaInfos.CONTENT_CODE))).toList();
	}

	/**
	 * The internal note of the open ticket is a document of its own, flagged
	 * internal with its author, and the ticket's conversation does not hold it;
	 * the attachment of the note is flagged internal too, the customer's is not.
	 */
	private void assertInternalNoteApart(GZammadProjectEndpoint endpoint) {
		final List<GDocumentReference> documents;
		try (Stream<GDocumentReference> found = documentReferenceRepository
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCode(endpoint.getClass().getName(),
						endpoint.getCode())) {
			documents = found.toList();
		}
		final String objectType = "ZAMMAD-OBJECT-TYPE";
		final String internal = "ZAMMAD-INTERNAL-NOTE";
		GDocumentReference note = single(documents, "the internal note",
				d -> ZammadPathNodeType.INTERNAL_NOTE.name().equals(meta(d, objectType)));
		assertTrue(note.getName().matches("#\\d+ internal note \\d+\\.html"), "the note's name: " + note.getName());
		assertEquals("true", meta(note, internal), "the note is flagged internal");
		assertNotNull(meta(note, "ZAMMAD-NOTE-AUTHOR-ID"), "the note names its author");
		GDocumentReference conversation = single(documents, "the open ticket's conversation",
				d -> ZammadPathNodeType.TICKET.name().equals(meta(d, objectType))
						&& d.getName().contains("SMTP relay rejects large mails"));
		assertNull(meta(conversation, internal), "the conversation is not internal");
		assertEquals(Boolean.TRUE, conversation.getHasChilds(), "the ticket is a document with child documents");
		assertEquals(conversation.getCode(), note.getParentDocumentCode(), "the note is a child of its ticket");
		assertEquals("true", meta(single(documents, "relay-config.txt", d -> "relay-config.txt".equals(d.getName())),
				internal), "the attachment of the internal note is flagged internal");
		assertNull(meta(single(documents, "relay.log", d -> "relay.log".equals(d.getName())), internal),
				"the attachment of the customer message is not internal");

		List<Document> noteVectors = vectorsOf(note);
		List<Document> conversationVectors = vectorsOf(conversation);
		assertContains(noteVectors, "Confirmed on production too", "the internal note, in its own document");
		assertContains(conversationVectors, "Mails over 10MB bounce since Monday", "the conversation");
		assertContains(conversationVectors, "a fix is planned for", "the conversation");
		assertAbsent(conversationVectors, "Confirmed on production too", "The internal note in the conversation");
		assertAbsent(conversationVectors, "relay-config.txt", "The attachment of the internal note in the conversation");
	}

	private static void assertContains(List<Document> stored, String text, String what) {
		assertTrue(stored.stream().anyMatch(d -> d.getText() != null && d.getText().contains(text)),
				"The vectors must hold " + what + " (\"" + text + "\")");
	}

	private static void assertAbsent(List<Document> stored, String text, String what) {
		assertFalse(stored.stream().anyMatch(d -> d.getText() != null && d.getText().contains(text)),
				what + " must not be ingested (\"" + text + "\")");
	}

	private record Seeded(String token, String supportGroup, String knowledgeBase) {
	}

	/**
	 * Runs the seed script inside the rails server and reads the access token and
	 * the ids it prints.
	 */
	private Seeded seed() throws Exception {
		ZAMMAD.copyFileToContainer(MountableFile.forClasspathResource("ZAMMAD-IT/zammad-seed.rb"),
				"/tmp/zammad-seed.rb");
		ZAMMAD.copyFileToContainer(Transferable.of(evidenceZip(), 0644), "/tmp/" + EVIDENCE_ZIP);
		ExecResult result = ZAMMAD.execInContainer("bash", "-lc",
				"cd /opt/zammad && bundle exec rails runner /tmp/zammad-seed.rb");
		Matcher token = Pattern.compile("ADMIN_KEY=(\\S+)").matcher(result.getStdout());
		assertTrue(token.find(), "The Zammad seed must print the access token, stderr: " + result.getStderr());
		Matcher ids = Pattern.compile("IDS support=(\\d+) secret=\\d+ kb=(\\d+)").matcher(result.getStdout());
		assertTrue(ids.find(), "The Zammad seed must print the ids, stdout: " + result.getStdout());
		LOGGER.info("Zammad seeded: groups Gebo Support (" + ids.group(1) + ") and Gebo Secret, knowledge base "
				+ ids.group(2));
		return new Seeded(token.group(1), ids.group(1), ids.group(2));
	}
}
