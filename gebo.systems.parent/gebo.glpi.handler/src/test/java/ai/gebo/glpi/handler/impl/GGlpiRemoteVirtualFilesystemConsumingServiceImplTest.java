/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.glpi.handler.impl;

import static ai.gebo.glpi.handler.impl.GlpiTestModels.read;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.architecture.contenthandling.interfaces.impl.GDocumentReferenceFactoryImpl;
import ai.gebo.glpi.client.model.Document;
import ai.gebo.glpi.client.model.Entity;
import ai.gebo.glpi.client.model.Followup;
import ai.gebo.glpi.client.model.KBArticle;
import ai.gebo.glpi.client.model.Solution;
import ai.gebo.glpi.client.model.Ticket;
import ai.gebo.glpi.handler.GGlpiProjectEndpoint;
import ai.gebo.glpi.handler.GGlpiSystem;
import ai.gebo.glpi.handler.GlpiResourceReference;
import ai.gebo.glpi.handler.model.GlpiNativePositionObject;
import ai.gebo.glpi.handler.model.GlpiPathComponent;
import ai.gebo.glpi.handler.model.GlpiPathNodeType;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.systems.abstraction.layer.IGContentsAccessErrorConsumer;

class GGlpiRemoteVirtualFilesystemConsumingServiceImplTest {

	private final GlpiRemoteAccess access = mock(GlpiRemoteAccess.class);

	/** The service with its GLPI access replaced by the mock */
	private final GGlpiRemoteVirtualFilesystemConsumingServiceImpl service = new GGlpiRemoteVirtualFilesystemConsumingServiceImpl(
			new GDocumentReferenceFactoryImpl(), null) {
		@Override
		protected Map<String, Object> createEnvironment(GGlpiSystem system) {
			return environment();
		}
	};

	private final GGlpiSystem system = new GGlpiSystem();
	private final GGlpiProjectEndpoint endpoint = new GGlpiProjectEndpoint();
	private final List<GVirtualFolder> folders = new ArrayList<GVirtualFolder>();
	private final List<GDocumentReference> documents = new ArrayList<GDocumentReference>();

	private Map<String, Object> environment() {
		Map<String, Object> environment = new HashMap<String, Object>();
		environment.put(GGlpiRemoteVirtualFilesystemConsumingServiceImpl.GLPI_ACCESS, access);
		environment.put(GGlpiRemoteVirtualFilesystemConsumingServiceImpl.GLPI_ROOT_URL, "https://glpi.example.com");
		return environment;
	}

	private final IGContentConsumer consumer = new IGContentConsumer() {
		@Override
		public void accept(GBaseVersionableObject object) {
			if (object instanceof GDocumentReference document) {
				documents.add(document);
			} else if (object instanceof GVirtualFolder folder) {
				folders.add(folder);
			}
		}

		@Override
		public void endConsuming() {
		}
	};

	private static final String TICKET = "{'id':1042,'name':'Printer/offline','content':'<p>The printer is offline</p>',"
			+ "'date_mod':'2026-05-05T10:00:00+02:00','entity':{'id':3,'name':'Sales','completename':'Root > Sales'},"
			+ "'status':{'id':2,'name':'Processing (assigned)'},'priority':6}";

	@BeforeEach
	void setUp() {
		system.setCode("glpi1");
		system.setDescription("Company GLPI");
		system.setBaseUri("https://glpi.example.com");
		endpoint.setCode("glpi-source");
		endpoint.setDescription("Helpdesk");
		endpoint.setGlpiSystemCode("glpi1");
		when(access.entity(3)).thenReturn(
				read("{'id':3,'name':'Sales','completename':'Root > Sales'}", Entity.class));
		Ticket ticket = read(TICKET, Ticket.class);
		when(access.tickets(3)).thenReturn(List.of(ticket));
		when(access.ticket(1042)).thenReturn(ticket);
		when(access.followups(1042)).thenReturn(List.of(read(
				"{'id':881,'content':'<p>Restarted it</p>','is_private':true,'date_mod':'2026-05-05T11:00:00+02:00'}",
				Followup.class)));
		when(access.followup(1042, 881)).thenReturn(read("{'id':881,'content':'<p>Restarted it</p>'}", Followup.class));
		when(access.tasks(1042)).thenReturn(List.of());
		when(access.solutions(1042)).thenReturn(List.of(read("{'id':12,'content':'<p>New toner</p>'}", Solution.class)));
		when(access.ticketDocuments(1042)).thenReturn(List.of(
				read("{'id':9,'name':'Invoice','filename':'invoice.pdf','mime':'application/pdf'}", Document.class)));
		when(access.kbArticles(3)).thenReturn(List.of(read(
				"{'id':15,'name':'VPN setup','content':'<p>Steps</p>','entity':{'id':3,'name':'Sales'},'categories':[{'id':1,'name':'Network'}]}",
				KBArticle.class)));
	}

	private GVirtualFolder root() {
		GVirtualFolder root = new GVirtualFolder();
		root.setCode("glpi-source-root");
		root.setRelativePath("");
		root.setParentProjectCode("kb");
		return root;
	}

	private void consume(VFilesystemReference... selected) throws Exception {
		endpoint.setPaths(List.of(selected));
		service.consumeAll(system, endpoint, null, root(), consumer, new IGUserMessagesConsumer() {
			@Override
			public void accept(GUserMessage message) {
			}

			@Override
			public void endConsuming() {
			}
		}, IGContentsAccessErrorConsumer.defaultImplementation(), "glpi-module", "glpi");
	}

	private static VFilesystemReference entity(long id) {
		VFilesystemReference reference = new VFilesystemReference();
		reference.root = GlpiNavigationUtil.toRoot(id, "Root > Sales");
		return reference;
	}

	private GDocumentReference document(String codeEnd) {
		return documents.stream().filter(d -> d.getCode().endsWith(codeEnd)).findFirst().orElseThrow();
	}

	private static final String TICKET_DOCUMENT = "glpi-source-root/entity-3/tickets/ticket-1042-body";

	@Test
	void anEntityIsReadWithItsTicketsAndArticles() throws Exception {
		consume(entity(3));

		// a ticket is no folder: it is a document (its body) with childs, in the
		// tickets section
		assertThat(folders).extracting(GVirtualFolder::getCode).containsExactly("glpi-source-root/entity-3",
				"glpi-source-root/entity-3/tickets", "glpi-source-root/entity-3/knowledge-base");
		assertThat(documents).extracting(GDocumentReference::getCode).containsExactly(TICKET_DOCUMENT,
				"glpi-source-root/entity-3/tickets/followup-881", "glpi-source-root/entity-3/tickets/solution-12",
				"glpi-source-root/entity-3/tickets/document-9",
				"glpi-source-root/entity-3/knowledge-base/kbarticle-15");

		GDocumentReference body = document("ticket-1042-body");
		assertThat(body.getName()).isEqualTo("Ticket #1042 Printer-offline.html");
		assertThat(body.getExtension()).isEqualTo(".html");
		assertThat(body.getContentType()).isEqualTo("text/html");
		assertThat(body.getUri()).isEqualTo("https://glpi.example.com/front/ticket.form.php?id=1042");
		assertThat(body.getModificationDate())
				.isEqualTo(Date.from(OffsetDateTime.parse("2026-05-05T10:00:00+02:00").toInstant()));
		assertThat(body.getHasChilds()).isTrue();
		assertThat(body.getParentDocumentCode()).isNull();
		assertThat(body.getCustomMetaInfos()).containsEntry(GlpiNativePositionObject.GLPI_OBJECT_TYPE, "TICKET")
				.containsEntry(GlpiNativePositionObject.GLPI_ITEM_ID, 1042L)
				.containsEntry(GlpiNativePositionObject.GLPI_TICKET_ID, 1042L);
		assertThat(documents).filteredOn(d -> !d.getCode().startsWith("glpi-source-root/entity-3/knowledge-base")
				&& !d.getCode().equals(TICKET_DOCUMENT)).allSatisfy(child -> {
					assertThat(child.getParentDocumentCode()).isEqualTo(TICKET_DOCUMENT);
					assertThat(child.getHasChilds()).isFalse();
				});
		assertThat(document("kbarticle-15").getParentDocumentCode()).isNull();

		GDocumentReference followup = document("followup-881");
		assertThat(followup.getCustomMetaInfos()).containsEntry(GlpiNativePositionObject.GLPI_OBJECT_TYPE, "FOLLOWUP")
				.containsEntry(GlpiNativePositionObject.GLPI_ITEM_ID, 881L)
				.containsEntry(GlpiNativePositionObject.GLPI_TICKET_ID, 1042L)
				.containsEntry(GlpiNativePositionObject.GLPI_ENTITY_ID, 3L)
				.containsEntry(GlpiNativePositionObject.GLPI_TICKET_NAME, "Printer/offline")
				.containsEntry(GlpiNativePositionObject.GLPI_PRIVATE, true);

		GDocumentReference attachment = document("document-9");
		assertThat(attachment.getName()).isEqualTo("invoice.pdf");
		assertThat(attachment.getExtension()).isEqualTo(".pdf");
		assertThat(attachment.getContentType()).isEqualTo("application/pdf");

		GDocumentReference article = document("kbarticle-15");
		assertThat(article.getName()).isEqualTo("VPN setup.html");
		assertThat(article.getCustomMetaInfos()).containsEntry(GlpiNativePositionObject.GLPI_KB_CATEGORIES, "Network");
	}

	@Test
	void aSelectedTicketIsReadWithTheFoldersAboveIt() throws Exception {
		VFilesystemReference reference = entity(3);
		reference.path = new PathInfo();
		reference.path.absolutePath = "TICKETS|TICKET:1042";
		reference.path.folder = true;
		consume(reference);

		assertThat(folders).extracting(GVirtualFolder::getCode).containsExactly("glpi-source-root/entity-3",
				"glpi-source-root/entity-3/tickets");
		assertThat(documents).extracting(GDocumentReference::getCode).containsExactly(TICKET_DOCUMENT,
				"glpi-source-root/entity-3/tickets/followup-881", "glpi-source-root/entity-3/tickets/solution-12",
				"glpi-source-root/entity-3/tickets/document-9");
		assertThat(document("ticket-1042-body").getHasChilds()).isTrue();
		// the body is the ticket document, not one of its childs
		assertThat(documents).extracting(d -> d.getCustomMetaInfos().get(GlpiNativePositionObject.GLPI_OBJECT_TYPE))
				.doesNotContain("TICKET_BODY");
		assertThat(document("followup-881").getParentDocumentCode()).isEqualTo(TICKET_DOCUMENT);
	}

	@Test
	void aSelectedTicketBodyIsTheTicketDocumentWithoutItsChilds() throws Exception {
		VFilesystemReference reference = entity(3);
		reference.path = new PathInfo();
		reference.path.absolutePath = "TICKETS|TICKET:1042|TICKET-BODY:1042";
		reference.path.folder = false;
		consume(reference);

		assertThat(folders).extracting(GVirtualFolder::getCode).containsExactly("glpi-source-root/entity-3",
				"glpi-source-root/entity-3/tickets");
		assertThat(documents).extracting(GDocumentReference::getCode).containsExactly(TICKET_DOCUMENT);
		GDocumentReference ticket = document("ticket-1042-body");
		assertThat(ticket.getName()).isEqualTo("Ticket #1042 Printer-offline.html");
		assertThat(ticket.getHasChilds()).isFalse();
		assertThat(ticket.getCustomMetaInfos()).containsEntry(GlpiNativePositionObject.GLPI_OBJECT_TYPE, "TICKET");
	}

	@Test
	void aSelectedTicketItemPointsToItsTicketDocument() throws Exception {
		VFilesystemReference reference = entity(3);
		reference.path = new PathInfo();
		reference.path.absolutePath = "TICKETS|TICKET:1042|FOLLOWUP:881";
		reference.path.folder = false;
		consume(reference);

		assertThat(folders).extracting(GVirtualFolder::getCode).containsExactly("glpi-source-root/entity-3",
				"glpi-source-root/entity-3/tickets");
		assertThat(documents).extracting(GDocumentReference::getCode)
				.containsExactly("glpi-source-root/entity-3/tickets/followup-881");
		assertThat(document("followup-881").getParentDocumentCode()).isEqualTo(TICKET_DOCUMENT);
	}

	@Test
	void onlyATrailingTicketBodyCollapsesIntoItsTicket() {
		Ticket ticket = access.ticket(1042);
		GlpiNativePositionObject entity = GlpiNativeObjects.entity(3, "Sales", null);
		GlpiNativePositionObject section = GlpiNativeObjects.ticketsSection(3);
		GlpiNativePositionObject ticketNode = GlpiNativeObjects.ticket(ticket, null);
		GlpiNativePositionObject body = GlpiNativeObjects.ticketBody(ticket, null);
		PathInfo bodyPath = GlpiNavigationUtil.toPathInfo(null,
				new GlpiPathComponent(GlpiPathNodeType.TICKET_BODY, 1042L), body.getName());
		body.setPath(bodyPath);

		List<GlpiNativePositionObject> collapsed = service
				.bodyAsTicketDocument(new ArrayList<GlpiNativePositionObject>(List.of(entity, section, ticketNode, body)));
		assertThat(collapsed).containsExactly(entity, section, ticketNode);
		assertThat(ticketNode.isResource()).isTrue();
		assertThat(ticketNode.isFolder()).isFalse();
		assertThat(ticketNode.isResourceWithChilds()).isFalse();
		assertThat(ticketNode.getPath()).isSameAs(bodyPath);

		GlpiNativePositionObject otherTicket = GlpiNativeObjects.ticket(ticket, null);
		GlpiNativePositionObject followup = GlpiNativeObjects.followup(1042, access.followup(1042, 881), null);
		List<GlpiNativePositionObject> untouched = List.of(entity, section, otherTicket, followup);
		assertThat(service.bodyAsTicketDocument(untouched)).isSameAs(untouched);
		assertThat(otherTicket.isResourceWithChilds()).isTrue();
		List<GlpiNativePositionObject> ticketOnly = List.of(entity, section, otherTicket);
		assertThat(service.bodyAsTicketDocument(ticketOnly)).isSameAs(ticketOnly);
	}

	@Test
	void aTicketIsADocumentWithTheCodeAndNameOfItsBody() {
		Ticket ticket = access.ticket(1042);
		GlpiNativePositionObject node = GlpiNativeObjects.ticket(ticket, "https://glpi.example.com");
		GlpiNativePositionObject body = GlpiNativeObjects.ticketBody(ticket, "https://glpi.example.com");
		// navigation names and codes are unchanged
		assertThat(node.getCode()).isEqualTo("ticket-1042");
		assertThat(node.getName()).isEqualTo("#1042 Printer-offline");
		assertThat(node.getDocumentCode()).isEqualTo(body.getCode()).isEqualTo("ticket-1042-body");
		assertThat(node.getDocumentName()).isEqualTo(body.getName()).isEqualTo("Ticket #1042 Printer-offline.html");
		assertThat(node.getResourceContentType()).isEqualTo("text/html");
		assertThat(node.getResourceModificationTime()).isEqualTo(body.getResourceModificationTime())
				.isEqualTo(Date.from(OffsetDateTime.parse("2026-05-05T10:00:00+02:00").toInstant()));
		assertThat(node.isResource()).isTrue();
		assertThat(node.isFolder()).isFalse();
		assertThat(node.isResourceWithChilds()).isTrue();
		assertThat(GlpiPathNodeType.TICKET.isFolder()).isTrue();
		assertThat(body.getDocumentCode()).isEqualTo(body.getCode());
		assertThat(body.isResourceWithChilds()).isFalse();
		assertThat(GlpiNativeObjects.ticketsSection(3).isFolder()).isTrue();
		assertThat(GlpiNativeObjects.ticketsSection(3).isResource()).isFalse();
	}

	@Test
	void theTicketModificationTimeIsTheLatestOfUpdateAndCreation() {
		Ticket created = read("{'id':7,'name':'New','date_creation':'2026-06-01T08:00:00+02:00',"
				+ "'date_mod':'2026-05-01T08:00:00+02:00'}", Ticket.class);
		assertThat(GlpiNativeObjects.ticket(created, null).getResourceModificationTime())
				.isEqualTo(Date.from(OffsetDateTime.parse("2026-06-01T08:00:00+02:00").toInstant()));
	}

	@Test
	void aSelectedArticleIsReadAlone() throws Exception {
		KBArticle article = access.kbArticles(3).get(0);
		when(access.kbArticle(15)).thenReturn(article);
		VFilesystemReference reference = entity(3);
		reference.path = new PathInfo();
		reference.path.absolutePath = "KB|KBARTICLE:15";
		reference.path.folder = false;
		consume(reference);

		assertThat(folders).extracting(GVirtualFolder::getCode).containsExactly("glpi-source-root/entity-3",
				"glpi-source-root/entity-3/knowledge-base");
		assertThat(documents).extracting(GDocumentReference::getCode)
				.containsExactly("glpi-source-root/entity-3/knowledge-base/kbarticle-15");
	}

	@Test
	void aVanishedSelectionReadsNothing() throws Exception {
		VFilesystemReference reference = entity(3);
		reference.path = new PathInfo();
		reference.path.absolutePath = "TICKETS|TICKET:77";
		reference.path.folder = true;
		consume(reference);
		assertThat(folders).isEmpty();
		assertThat(documents).isEmpty();
	}

	@Test
	void aStoredDocumentIsStreamedBackFromItsMetaInfos() throws Exception {
		consume(entity(3));
		Map<String, Object> cache = environment();

		GlpiResourceReference followup = service.getResourceHandle(system, endpoint, document("followup-881"), cache);
		assertThat(followup.objectType).isEqualTo(GlpiPathNodeType.FOLLOWUP);
		assertThat(followup.ticketId).isEqualTo(1042L);
		assertThat(followup.itemId).isEqualTo(881L);
		try (InputStream stream = service.streamResource(system, endpoint, followup, cache)) {
			String html = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
			assertThat(html).contains("<p>Restarted it</p>").contains("#1042 Printer/offline")
					.contains("<meta charset=\"utf-8\">");
		}

		// the ticket document streams its body
		GlpiResourceReference body = service.getResourceHandle(system, endpoint, document("ticket-1042-body"), cache);
		assertThat(body.objectType).isEqualTo(GlpiPathNodeType.TICKET);
		assertThat(body.itemId).isEqualTo(1042L);
		try (InputStream stream = service.streamResource(system, endpoint, body, cache)) {
			String html = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
			assertThat(html).contains("<p>The printer is offline</p>").contains("Root &gt; Sales")
					.contains("Processing (assigned)");
		}
	}

	private GDocumentReference stored(GlpiPathNodeType type, long itemId) {
		GDocumentReference document = new GDocumentReference();
		document.setCode("stored-" + type + "-" + itemId);
		document.setDeleted(false);
		HashMap<String, Object> meta = new HashMap<String, Object>();
		meta.put(GlpiNativePositionObject.GLPI_OBJECT_TYPE, type.name());
		meta.put(GlpiNativePositionObject.GLPI_ITEM_ID, itemId);
		meta.put(GlpiNativePositionObject.GLPI_TICKET_ID, 1042L);
		meta.put(GlpiNativePositionObject.GLPI_ENTITY_ID, 3L);
		document.setCustomMetaInfos(meta);
		return document;
	}

	/** A ticket folder, as stored before tickets were documents */
	private GVirtualFolder storedTicketFolder() {
		GVirtualFolder folder = new GVirtualFolder();
		folder.setCode("stored-ticket-folder-1042");
		folder.setDeleted(false);
		HashMap<String, Object> meta = new HashMap<String, Object>();
		meta.put(GlpiNativePositionObject.GLPI_OBJECT_TYPE, GlpiPathNodeType.TICKET.name());
		meta.put(GlpiNativePositionObject.GLPI_ITEM_ID, 1042L);
		meta.put(GlpiNativePositionObject.GLPI_TICKET_ID, 1042L);
		meta.put(GlpiNativePositionObject.GLPI_ENTITY_ID, 3L);
		folder.setCustomMetaInfos(meta);
		return folder;
	}

	private Boolean checkDeleted(GAbstractVirtualFilesystemObject document) throws Exception {
		Map<String, Object> environment = environment();
		var checked = service.verifyRemoteObjectExistence(system, endpoint, document,
				service.getResourceHandle(system, endpoint, document, environment), environment);
		return checked == null ? null : checked.getDeleted();
	}

	@Test
	void anItemStillInGlpiIsKept() throws Exception {
		assertThat(checkDeleted(stored(GlpiPathNodeType.FOLLOWUP, 881))).isFalse();
		assertThat(checkDeleted(stored(GlpiPathNodeType.TICKET_BODY, 1042))).isFalse();
		assertThat(checkDeleted(stored(GlpiPathNodeType.TICKET, 1042))).isFalse();
		assertThat(checkDeleted(storedTicketFolder())).isFalse();
	}

	@Test
	void aTicketDocumentOrFolderIsDeletedWithItsTicket() throws Exception {
		when(access.ticket(1042)).thenReturn(read("{'id':1042,'is_deleted':true,'entity':{'id':3}}", Ticket.class));
		assertThat(checkDeleted(stored(GlpiPathNodeType.TICKET, 1042))).isTrue();
		assertThat(checkDeleted(storedTicketFolder())).isTrue();
	}

	@Test
	void anItemGoneFromGlpiIsDeleted() throws Exception {
		assertThat(checkDeleted(stored(GlpiPathNodeType.FOLLOWUP, 999))).isTrue();
		when(access.kbArticle(15)).thenReturn(null);
		assertThat(checkDeleted(stored(GlpiPathNodeType.KB_ARTICLE, 15))).isTrue();
	}

	@Test
	void theItemsOfADeletedTrashedOrMovedTicketAreDeleted() throws Exception {
		when(access.ticket(1042)).thenReturn(null);
		assertThat(checkDeleted(stored(GlpiPathNodeType.FOLLOWUP, 881))).isTrue();
		when(access.ticket(1042)).thenReturn(read("{'id':1042,'is_deleted':true,'entity':{'id':3}}", Ticket.class));
		assertThat(checkDeleted(stored(GlpiPathNodeType.TICKET_BODY, 1042))).isTrue();
		when(access.ticket(1042)).thenReturn(read("{'id':1042,'entity':{'id':4}}", Ticket.class));
		assertThat(checkDeleted(stored(GlpiPathNodeType.SOLUTION, 12))).isTrue();
	}

	@Test
	void aFailingCheckGivesNoInformation() throws Exception {
		when(access.ticket(1042)).thenThrow(new IllegalStateException("GLPI down"));
		assertThat(checkDeleted(stored(GlpiPathNodeType.FOLLOWUP, 881))).isNull();
	}
}
