/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.systems.abstraction.layer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.application.messaging.IGMessageBroker;
import ai.gebo.architecture.buildsystems.abstraction.layer.IGBuildSystemHandlerRepositoryPattern;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GVirtualFilesystemProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.system.ingestion.IGDocumentReferenceIngestionHandler;
import ai.gebo.systems.abstraction.layer.model.AbstractNativePositionObject;
import ai.gebo.systems.abstraction.layer.model.AbstractNavigationCoordinates;

/**
 * The trees of documents of a source whose tickets and pages have notes, files and
 * other tickets and pages under them, on more levels: the root of each document is
 * its nearest ticket or page, and the tree of any document is read again from that
 * root, whole and alone, as the reading of the whole data source gave it.
 */
class DocumentTreesOfARemoteSourceTest {

	/** What a node of the source is. */
	private enum Kind {
		FOLDER, TICKET, FILE
	}

	/** A node of the source: the tickets hold notes, files and other tickets. */
	private static class Node {
		final String id;
		final Kind kind;
		final Node parent;
		final List<Node> childs = new ArrayList<>();
		Date modified = new Date(1_000_000L);

		Node(String id, Kind kind, Node parent) {
			this.id = id;
			this.kind = kind;
			this.parent = parent;
			if (parent != null) {
				parent.childs.add(this);
			}
		}

		String path() {
			return parent != null ? parent.path() + "/" + id : "";
		}
	}

	private static class NativeNode extends AbstractNativePositionObject {
		final Node node;

		NativeNode(Node node) {
			this.node = node;
		}

		@Override
		public String getCode() {
			return node.id;
		}

		@Override
		public String getName() {
			return "name of " + node.id;
		}

		@Override
		public String getUrl() {
			return "https://tracker.example.com" + node.path();
		}

		@Override
		public boolean isResource() {
			return node.kind != Kind.FOLDER;
		}

		@Override
		public boolean isResourceWithChilds() {
			return node.kind == Kind.TICKET;
		}

		@Override
		public boolean isFolder() {
			return node.kind == Kind.FOLDER;
		}

		@Override
		public HashMap<String, Object> getResourceReferenceMetaInfos() {
			return new HashMap<>(Map.of("id", node.id));
		}

		@Override
		public String getResourceContentType() {
			return "text/plain";
		}

		@Override
		public Date getResourceModificationTime() {
			return node.modified;
		}

		@Override
		public Long getResourceFileSize() {
			return 10L;
		}
	}

	private static class Coordinates extends AbstractNavigationCoordinates<String> {
		private static final long serialVersionUID = 1L;
	}

	private static class Handle implements IGRemoteVirtualFilesystemResourceReference {
	}

	/** The source: it counts what is asked of it and refuses what it is told to. */
	private class Tracker extends
			GAbstractRemoteVirtualFilesystemConsumingService<GContentManagementSystem, GVirtualFilesystemProjectEndpoint, NativeNode, Coordinates, Handle> {
		final List<String> listed = new ArrayList<>();
		final Set<String> refused = new HashSet<>();

		Tracker(IGDocumentReferenceFactory documentFactory) {
			super(documentFactory);
		}

		private List<NativeCoordinatePointer> pointers(List<NativeNode> coordinates) throws GeboContentHandlerSystemException {
			final Node last = coordinates.get(coordinates.size() - 1).node;
			listed.add(last.id);
			if (refused.contains(last.id)) {
				throw new GeboContentHandlerSystemException("Listing of " + last.id + " refused");
			}
			final List<NativeCoordinatePointer> pointers = new ArrayList<>();
			for (Node child : last.childs) {
				final NativeCoordinatePointer pointer = new NativeCoordinatePointer();
				pointer.parentCoordinates = new ArrayList<>(coordinates);
				pointer.child = new NativeNode(child);
				pointers.add(pointer);
			}
			return pointers;
		}

		@Override
		protected List<NativeCoordinatePointer> retrieveChilds(List<NativeNode> nativeCoordinates, Coordinates position,
				GContentManagementSystem system, GVirtualFilesystemProjectEndpoint endpoint,
				IGUserMessagesConsumer messagesConsumer, Map<String, Object> environment)
				throws GeboContentHandlerSystemException {
			return pointers(nativeCoordinates);
		}

		@Override
		protected List<NativeCoordinatePointer> retrieveDocumentChilds(List<NativeNode> documentCoordinates,
				GContentManagementSystem system, GVirtualFilesystemProjectEndpoint endpoint,
				IGUserMessagesConsumer messagesConsumer, Map<String, Object> environment)
				throws GeboContentHandlerSystemException {
			return pointers(documentCoordinates);
		}

		@Override
		protected Coordinates getPositionCoordinate(List<NativeNode> coordinates, Map<String, Object> environment) {
			final Coordinates position = new Coordinates();
			position.setRoot(root());
			for (NativeNode node : coordinates) {
				position.getBrowsingSteps().add(step(node.node));
			}
			return position;
		}

		@Override
		protected Coordinates toNavigationPosition(VFilesystemReference path, Map<String, Object> environment) {
			final Coordinates position = new Coordinates();
			position.setRoot(path.root);
			position.getBrowsingSteps().add(path.path);
			return position;
		}

		@Override
		protected List<NativeNode> toNativeCoordinates(Coordinates position, GContentManagementSystem system,
				GVirtualFilesystemProjectEndpoint endpoint, GVirtualFolder folder, IGContentConsumer consumer,
				IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
				Map<String, Object> environment) {
			final String path = position.getBrowsingSteps().get(0).absolutePath;
			final List<NativeNode> coordinates = new ArrayList<>();
			Node current = source;
			for (String id : path.substring(1).split("/")) {
				current = current.childs.stream().filter(child -> child.id.equals(id)).findFirst().orElse(null);
				if (current == null) {
					return List.of();
				}
				final NativeNode node = new NativeNode(current);
				node.setPath(step(current));
				coordinates.add(node);
			}
			return coordinates;
		}

		@Override
		protected Map<String, Object> createEnvironment(GContentManagementSystem system,
				GVirtualFilesystemProjectEndpoint endpoint, IGContentsAccessErrorConsumer errorConsumer) {
			return new HashMap<>();
		}

		@Override
		protected void clearEnvironment(Map<String, Object> environment, GContentManagementSystem system,
				GVirtualFilesystemProjectEndpoint endpoint) {
			environment.clear();
		}

		@Override
		protected String describeObject(List<NativeNode> references, GContentManagementSystem system,
				GVirtualFilesystemProjectEndpoint endpoint, Map<String, Object> environment) {
			return lastNode(references).getName();
		}

		@Override
		protected String describeSystem(GContentManagementSystem system) {
			return "the tracker";
		}

		@Override
		protected String describeProjectEndpoint(GContentManagementSystem system,
				GVirtualFilesystemProjectEndpoint endpoint, Map<String, Object> environment) {
			return "the data source";
		}

		// ---- what the reading of the trees does not use

		@Override
		protected List<NativeNode> toResourcesNativeCoordinates(Coordinates position, GContentManagementSystem system,
				Map<String, Object> environment) {
			throw new UnsupportedOperationException();
		}

		@Override
		protected Map<String, Object> createEnvironment(GContentManagementSystem system) {
			throw new UnsupportedOperationException();
		}

		@Override
		protected GAbstractVirtualFilesystemObject verifyRemoteObjectExistence(GContentManagementSystem system,
				GVirtualFilesystemProjectEndpoint endpoint, GAbstractVirtualFilesystemObject doc, Handle reference,
				Map<String, Object> environment) {
			throw new UnsupportedOperationException();
		}

		@Override
		public Handle getResourceHandle(GContentManagementSystem system, GVirtualFilesystemProjectEndpoint endpoint,
				GAbstractVirtualFilesystemObject reference, Map<String, Object> cache) {
			throw new UnsupportedOperationException();
		}

		@Override
		protected Handle getResourceHandle(SearchableSystemMetaData system, Coordinates navigationPosition,
				List<NativeNode> nativeCoordinates, Map<String, Object> environment) {
			throw new UnsupportedOperationException();
		}

		@Override
		public InputStream streamResource(GContentManagementSystem system, GVirtualFilesystemProjectEndpoint endpoint,
				Handle reference, Map<String, Object> cache) {
			throw new UnsupportedOperationException();
		}

		@Override
		protected InputStream streamResource(GContentManagementSystem system, Handle remoteReference,
				Map<String, Object> environment) {
			throw new UnsupportedOperationException();
		}

		@Override
		public String getMessagingModuleId() {
			return "tracker-module";
		}
	}

	private final Node source = new Node("", Kind.FOLDER, null);
	private final GVirtualFilesystemProjectEndpoint endpoint = new GVirtualFilesystemProjectEndpoint();
	private Tracker tracker;
	private GAbstractRemoteVirtualFilesystemContentManagementSystemHandler<GContentManagementSystem, GVirtualFilesystemProjectEndpoint, Handle, Tracker> handler;

	private static GVirtualFilesystemRoot root() {
		final GVirtualFilesystemRoot root = new GVirtualFilesystemRoot();
		root.setCode("tracker");
		root.setAbsolutePath("/");
		return root;
	}

	private static PathInfo step(Node node) {
		final PathInfo step = new PathInfo();
		step.absolutePath = node.path();
		step.name = node.id;
		step.folder = node.kind != Kind.FILE;
		return step;
	}

	private static VFilesystemReference selected(Node node) {
		final VFilesystemReference reference = new VFilesystemReference();
		reference.root = root();
		reference.path = step(node);
		return reference;
	}

	/** A node by its id, wherever it is. */
	private Node node(String id) {
		return node(source, id);
	}

	private static Node node(Node from, String id) {
		if (from.id.equals(id)) {
			return from;
		}
		for (Node child : from.childs) {
			final Node found = node(child, id);
			if (found != null) {
				return found;
			}
		}
		return null;
	}

	private static Node ticket(Node parent, String id, String... files) {
		final Node ticket = new Node(id, Kind.TICKET, parent);
		for (String file : files) {
			new Node(id + "-" + file, Kind.FILE, ticket);
		}
		return ticket;
	}

	/**
	 * A factory with an epic of four levels of tickets, a ticket of its own with
	 * nothing under it, a file alone, and a folder in the folder with pages under pages.
	 */
	@BeforeEach
	@SuppressWarnings("unchecked")
	void aSourceWithTicketsUnderTickets() throws Exception {
		final Node factory = new Node("factory", Kind.FOLDER, source);
		final Node epic = ticket(factory, "EPIC", "note-1", "note-2", "plan.pdf");
		final Node story = ticket(epic, "STORY-A", "note-1", "photo.jpg");
		final Node task = ticket(story, "TASK-A1", "note-1", "log.txt", "trace.txt");
		ticket(task, "CHECK-A1a", "note-1");
		ticket(task, "CHECK-A1b");
		ticket(story, "TASK-A2", "report.pdf");
		ticket(epic, "STORY-B", "spec.pdf");
		ticket(factory, "BUG");
		new Node("readme.txt", Kind.FILE, factory);
		final Node manuals = new Node("manuals", Kind.FOLDER, factory);
		final Node page = ticket(manuals, "PAGE", "drawing.png");
		ticket(page, "SUBPAGE", "table.xlsx", "drawing.png");

		final IGDocumentReferenceFactory documents = mock(IGDocumentReferenceFactory.class);
		when(documents.createWebDocumentReference(any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
				.thenAnswer(call -> {
					final GVirtualFolder folder = call.getArgument(0);
					final GDocumentReference document = new GDocumentReference();
					document.setCode(folder.getCode() + "/" + call.getArgument(2));
					document.setName(call.getArgument(3));
					document.setModificationDate(call.getArgument(6));
					document.setParentVirtualFolderCode(folder.getCode());
					document.setAclAliases(folder.getAclAliases());
					return document;
				});
		tracker = new Tracker(documents);
		handler = mock(GAbstractRemoteVirtualFilesystemContentManagementSystemHandler.class,
				withSettings().useConstructor(mock(IGBuildSystemHandlerRepositoryPattern.class), documents,
						mock(IGContentManagementSystemConfigurationDao.class),
						mock(IGProjectEndpointRuntimeConfigurationDao.class),
						mock(IGLocalPersistentFolderDiscoveryService.class), mock(IGPersistentObjectManager.class),
						mock(IGMessageBroker.class), tracker, mock(IGDocumentReferenceIngestionHandler.class))
						.defaultAnswer(CALLS_REAL_METHODS));
		doReturn("tracker-module").when(handler).getMessagingModuleId();
		doReturn("tracker-handler").when(handler).getMessagingSystemId();
		doReturn(new GContentManagementSystem()).when(handler).getSystem(any());
		final GProject project = new GProject();
		project.setCode("project");
		project.setRootKnowledgeBaseCode("knowledge");
		final IGKnowledgeBaseHierarchyLookupService lookup = mock(IGKnowledgeBaseHierarchyLookupService.class);
		when(lookup.findProjectByCode("project")).thenReturn(project);
		handler.knowledgeBaseHierarchyLookupService = lookup;
		handler.securityAuditLoggerService = mock(IGSecurityAuditLoggerService.class);
		when(handler.securityAuditLoggerService.newSecurityEvent()).thenReturn(mock(SecurityEvent.class));
		endpoint.setCode("tracker-source");
		endpoint.setParentProjectCode("project");
		endpoint.setAclAliases(List.of(7));
		select("factory");
	}

	private void select(String... ids) {
		endpoint.setPaths(new ArrayList<>());
		for (String id : ids) {
			endpoint.getPaths().add(selected(node(id)));
		}
	}

	/** The documents of the whole data source, by the id of their node, in the order they are read. */
	private Map<String, GDocumentReference> wholeReading() throws Exception {
		final Map<String, GDocumentReference> documents = new LinkedHashMap<>();
		final IGContentConsumer consumer = mock(IGContentConsumer.class);
		doAnswer(call -> {
			final GBaseVersionableObject content = call.getArgument(0);
			if (content instanceof GDocumentReference document) {
				assertNull(documents.put(id(document), document), document.getCode() + " is read once");
			}
			return null;
		}).when(consumer).accept(any());
		final IGContentsAccessErrorConsumer errors = IGContentsAccessErrorConsumer.defaultImplementation();
		handler.consume(endpoint, null, consumer, mock(IGUserMessagesConsumer.class), errors);
		assertTrue(errors.getErrors().isEmpty() || !tracker.refused.isEmpty(), String.valueOf(errors.getErrors()));
		tracker.listed.clear();
		return documents;
	}

	private static String id(GDocumentReference document) {
		return document.getCode().substring(document.getCode().lastIndexOf('/') + 1);
	}

	private static String rootOf(GDocumentReference document) {
		return document.getTreeRoot() != null
				? document.getTreeRoot().getDocumentCode().substring(document.getTreeRoot().getDocumentCode().lastIndexOf('/') + 1)
				: null;
	}

	private List<String> treeOf(GDocumentReference document) throws Exception {
		return handler.readDocumentTree(endpoint, document).stream().map(DocumentTreesOfARemoteSourceTest::id).toList();
	}

	private static String described(GDocumentReference document) {
		return document.getCode() + " " + document.getName() + " " + document.getModificationDate() + " "
				+ document.getParentDocumentCode() + " " + document.getParentVirtualFolderCode() + " "
				+ document.getHasChilds() + " " + document.getAclAliases() + " " + document.getTreeRoot();
	}

	@Test
	void theRootOfADocumentIsItsNearestTicketOrPage() throws Exception {
		final Map<String, String> roots = new LinkedHashMap<>();
		wholeReading().forEach((id, document) -> roots.put(id, String.valueOf(rootOf(document))));

		final Map<String, String> expected = new LinkedHashMap<>();
		for (String ticket : List.of("EPIC", "STORY-A", "TASK-A1", "CHECK-A1a", "CHECK-A1b", "TASK-A2", "STORY-B", "BUG",
				"PAGE", "SUBPAGE")) {
			expected.put(ticket, ticket);
			for (Node child : node(ticket).childs) {
				if (child.kind == Kind.FILE) {
					expected.put(child.id, ticket);
				}
			}
		}
		// a file in a folder is of no tree
		expected.put("readme.txt", "null");
		assertEquals(expected, roots);
	}

	@Test
	void theTreeOfEachDocumentIsReadAgainWholeAndAlone() throws Exception {
		final Map<String, GDocumentReference> whole = wholeReading();
		assertEquals(25, whole.size());
		for (GDocumentReference document : whole.values()) {
			final String root = rootOf(document);
			final List<GDocumentReference> tree = handler.readDocumentTree(endpoint, document);
			final List<String> expected = whole.values().stream()
					.filter(other -> root != null ? root.equals(rootOf(other)) : other == document)
					.map(DocumentTreesOfARemoteSourceTest::described).toList();
			assertEquals(expected, tree.stream().map(DocumentTreesOfARemoteSourceTest::described).toList(),
					"the tree of " + document.getCode());
			if (root != null) {
				// what the registration of a document gives it
				assertTrue(tree.stream().allMatch(part -> "knowledge".equals(part.getRootKnowledgebaseCode())
						&& "project".equals(part.getParentProjectCode())
						&& "tracker-source".equals(part.getProjectEndpointReference().getCode())));
			}
		}
	}

	@Test
	void aTreeIsReadWithOneListingHoweverManyTicketsAreUnderIt() throws Exception {
		final Map<String, GDocumentReference> whole = wholeReading();

		assertEquals(List.of("EPIC", "EPIC-note-1", "EPIC-note-2", "EPIC-plan.pdf"), treeOf(whole.get("EPIC-note-2")));
		assertEquals(List.of("EPIC"), tracker.listed, "the tickets under it are not opened");
		tracker.listed.clear();
		assertEquals(List.of("TASK-A1", "TASK-A1-note-1", "TASK-A1-log.txt", "TASK-A1-trace.txt"),
				treeOf(whole.get("TASK-A1-trace.txt")));
		assertEquals(List.of("TASK-A1"), tracker.listed, "nor those above it");
		tracker.listed.clear();
		assertEquals(List.of("readme.txt"), treeOf(whole.get("readme.txt")));
		assertEquals(List.of(), tracker.listed, "a document alone is not read again");
	}

	@Test
	void aTicketUnderATicketStillNamesTheOneAboveIt() throws Exception {
		final Map<String, GDocumentReference> whole = wholeReading();

		final GDocumentReference check = handler.readDocumentTree(endpoint, whole.get("CHECK-A1a-note-1")).get(0);

		assertEquals("CHECK-A1a", id(check));
		assertEquals(whole.get("TASK-A1").getCode(), check.getParentDocumentCode());
		final GDocumentReference epic = handler.readDocumentTree(endpoint, whole.get("EPIC")).get(0);
		assertNull(epic.getParentDocumentCode());
	}

	@Test
	void aTreeIsReadAsTheSourceIsNow() throws Exception {
		final Map<String, GDocumentReference> whole = wholeReading();
		final Node task = node("TASK-A1");
		// a note is added, a file removed, a ticket opened under it, and another note changed
		new Node("TASK-A1-note-2", Kind.FILE, task);
		task.childs.remove(node("TASK-A1-log.txt"));
		ticket(task, "CHECK-A1c", "note-1");
		node("TASK-A1-note-1").modified = new Date(2_000_000L);

		final List<GDocumentReference> tree = handler.readDocumentTree(endpoint, whole.get("TASK-A1-log.txt"));

		assertEquals(List.of("TASK-A1", "TASK-A1-note-1", "TASK-A1-trace.txt", "TASK-A1-note-2"),
				tree.stream().map(DocumentTreesOfARemoteSourceTest::id).toList());
		assertEquals(new Date(2_000_000L), tree.get(1).getModificationDate());
		// the trees around it are as they were
		assertEquals(List.of("STORY-A", "STORY-A-note-1", "STORY-A-photo.jpg"), treeOf(whole.get("STORY-A")));
		assertEquals(List.of("CHECK-A1a", "CHECK-A1a-note-1"), treeOf(whole.get("CHECK-A1a")));
	}

	@Test
	void theTreeOfARootThatIsGoneIsEmpty() throws Exception {
		final Map<String, GDocumentReference> whole = wholeReading();
		node("STORY-A").childs.remove(node("TASK-A1"));

		assertEquals(List.of(), treeOf(whole.get("TASK-A1-note-1")));
		assertEquals(List.of(), treeOf(whole.get("CHECK-A1a")), "what was under it is gone with it");
		assertEquals(List.of("TASK-A2", "TASK-A2-report.pdf"), treeOf(whole.get("TASK-A2")));
	}

	@Test
	void aTreeThatCannotBeReadWholeIsNotGivenInPart() throws Exception {
		final Map<String, GDocumentReference> whole = wholeReading();
		tracker.refused.add("STORY-A");

		final GeboContentHandlerSystemException refused = assertThrows(GeboContentHandlerSystemException.class,
				() -> handler.readDocumentTree(endpoint, whole.get("STORY-A-photo.jpg")));

		assertTrue(refused.getMessage().contains("cannot be read whole"), refused.getMessage());
		// what is above and under it is read all the same
		assertEquals(4, treeOf(whole.get("EPIC")).size());
		assertEquals(4, treeOf(whole.get("TASK-A1")).size());
	}

	@Test
	void theTicketsOfADataSourceAreRootsWhereverItsSelectionStarts() throws Exception {
		// a ticket in the middle of the hierarchy, and a page under a page
		select("TASK-A1", "SUBPAGE");
		final Map<String, GDocumentReference> whole = wholeReading();

		assertEquals(List.of("TASK-A1", "TASK-A1-note-1", "TASK-A1-log.txt", "TASK-A1-trace.txt", "CHECK-A1a",
				"CHECK-A1a-note-1", "CHECK-A1b", "SUBPAGE", "SUBPAGE-table.xlsx", "SUBPAGE-drawing.png"),
				List.copyOf(whole.keySet()));
		assertEquals(4, treeOf(whole.get("TASK-A1-log.txt")).size());
		assertEquals(List.of("CHECK-A1a", "CHECK-A1a-note-1"), treeOf(whole.get("CHECK-A1a-note-1")));
		assertEquals(List.of("SUBPAGE", "SUBPAGE-table.xlsx", "SUBPAGE-drawing.png"), treeOf(whole.get("SUBPAGE")));
		// the ticket above it is out of the data source: named, not read
		assertTrue(whole.get("TASK-A1").getParentDocumentCode().endsWith("/STORY-A"));
	}

	@Test
	void aNoteSelectedAloneIsOfNoTree() throws Exception {
		select("STORY-A-photo.jpg");
		final Map<String, GDocumentReference> whole = wholeReading();

		assertEquals(Set.of("STORY-A-photo.jpg"), whole.keySet());
		assertNull(whole.get("STORY-A-photo.jpg").getTreeRoot(), "its ticket is out of the data source");
		assertEquals(List.of("STORY-A-photo.jpg"), treeOf(whole.get("STORY-A-photo.jpg")));
	}
}
