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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentLinks;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceListItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesListItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceVersion;
import ai.gebo.atlassian.confluence.handler.ConfluenceVersion;
import ai.gebo.atlassian.confluence.handler.impl.GConfluenceRemoteVirtualFilesystemConsumingServiceImpl.ListingBatch;
import ai.gebo.atlassian.confluence.handler.impl.GConfluenceRemoteVirtualFilesystemConsumingServiceImpl.SpacePagesTree;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluenceNativePositionObject;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluenceNavigationCoordinates;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluencePathNodeType;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceContent;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceListItem;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceVersion;
import ai.gebo.model.virtualfs.PathInfo;

/**
 * A Confluence page is ingested as one document (its body) with childs: its
 * attachments and its child pages.
 */
class ConfluencePageDocumentsTest {

	private static final String WHEN = "2026-11-20T10:15:30Z";

	private static CloudConfluenceListItem cloudItem(String id, String title) {
		CloudConfluenceListItem item = new CloudConfluenceListItem();
		item.setId(id);
		item.setTitle(title);
		CloudConfluenceVersion version = new CloudConfluenceVersion();
		version.setWhen(WHEN);
		item.setVersion(version);
		CloudConfluenceContentLinks links = new CloudConfluenceContentLinks();
		links.setWebui("https://example.atlassian.net/wiki/pages/viewpage.action?pageId=" + id);
		item.set_links(links);
		return item;
	}

	private static CloudConfluenceContent cloudContent(String id, String title) {
		CloudConfluenceContent content = new CloudConfluenceContent();
		content.setId(id);
		content.setTitle(title);
		CloudConfluenceVersion version = new CloudConfluenceVersion();
		version.setWhen(WHEN);
		content.setVersion(version);
		return content;
	}

	@Test
	void cloudPageWithSubpagesIsAnHtmlDocumentWithChilds() {
		ConfluenceNativePositionObject page = new ConfluenceNativePositionObject();
		page.setCloudConfluenceItemChildrens(cloudItem("42", "Release notes"));

		assertTrue(page.isResource());
		assertFalse(page.isFolder());
		assertTrue(page.isResourceWithChilds());
		assertTrue(page.isConfluenceSuperPage());
		assertEquals("42", page.getCode());
		assertEquals("42", page.getDocumentCode());
		assertEquals("Release notes", page.getName());
		assertEquals("Release notes.html", page.getDocumentName());
		assertEquals("text/html", page.getResourceContentType());
		assertNotNull(page.getResourceModificationTime());
		assertEquals("https://example.atlassian.net/wiki/pages/viewpage.action?pageId=42", page.getUrl());
		assertEquals(ConfluenceNativePositionObject.CONFLUENCE_RESOURCE_METAINFO_PAGE,
				page.getResourceReferenceMetaInfos().get(ConfluenceNativePositionObject.CONFLUENCE_RESOURCE_METAINFO));
		assertEquals("42",
				page.getResourceReferenceMetaInfos().get(ConfluenceNativePositionObject.CONFLUENCE_CONTENT_ID_METAINFO));
		// the attachments inherit it, to be streamed by their parent page id and title
		assertEquals("42", page.getResourceReferenceMetaInfos()
				.get(ConfluenceNativePositionObject.CONFLUENCE_CONTENT_PARENT_METAINFO));
		assertEquals(ConfluenceVersion.CLOUD.name(),
				page.getResourceReferenceMetaInfos().get(ConfluenceNativePositionObject.CONFLUENCE_VERSION_METAINFO));
	}

	@Test
	void onPremisePageWithSubpagesIsAnHtmlDocumentWithChilds() {
		OnPremiseConfluenceContent content = new OnPremiseConfluenceContent();
		content.setId("7");
		content.setTitle("Home");
		OnPremiseConfluenceVersion version = new OnPremiseConfluenceVersion();
		version.setWhen(WHEN);
		content.setVersion(version);
		ConfluenceNativePositionObject page = new ConfluenceNativePositionObject();
		page.setOnPremiseConfluenceContentAsContainer(content);

		assertTrue(page.isResourceWithChilds());
		assertFalse(page.isFolder());
		assertEquals("Home.html", page.getDocumentName());
		assertEquals("text/html", page.getResourceContentType());
		assertNotNull(page.getResourceModificationTime());
		assertEquals("7",
				page.getResourceReferenceMetaInfos().get(ConfluenceNativePositionObject.CONFLUENCE_CONTENT_ID_METAINFO));
		assertEquals(ConfluenceVersion.ONPREMISE7X.name(),
				page.getResourceReferenceMetaInfos().get(ConfluenceNativePositionObject.CONFLUENCE_VERSION_METAINFO));
	}

	@Test
	void onPremisePageAloneHasItsOwnContentId() {
		OnPremiseConfluenceListItem item = new OnPremiseConfluenceListItem();
		item.setId("8");
		item.setTitle("Alone");
		ConfluenceNativePositionObject page = new ConfluenceNativePositionObject();
		page.setOnPremiseConfluencePage(item);

		assertTrue(page.isResource());
		assertFalse(page.isResourceWithChilds());
		assertEquals("Alone.html", page.getDocumentName());
		assertEquals("8",
				page.getResourceReferenceMetaInfos().get(ConfluenceNativePositionObject.CONFLUENCE_CONTENT_ID_METAINFO));
	}

	@Test
	void cloudPageAloneIsTheSameDocumentWithoutChilds() {
		ConfluenceNativePositionObject page = new ConfluenceNativePositionObject();
		page.setCloudConfluenceContent(cloudContent("42", "Release notes"));

		assertTrue(page.isResource());
		assertFalse(page.isFolder());
		assertFalse(page.isResourceWithChilds());
		assertTrue(page.isConfluencePage());
		assertEquals("42", page.getDocumentCode());
		assertEquals("Release notes.html", page.getDocumentName());
		assertNotNull(page.getResourceModificationTime());
	}

	@Test
	void pageSelectedAloneUnderItsSubpagesIsThePageWithoutChilds() {
		ConfluenceNativePositionObject space = new ConfluenceNativePositionObject();
		ConfluenceNativePositionObject container = new ConfluenceNativePositionObject();
		container.setCloudConfluenceContentAsContainer(cloudContent("42", "Release notes"));
		ConfluenceNativePositionObject alone = new ConfluenceNativePositionObject();
		alone.setCloudConfluenceContent(cloudContent("42", "Release notes"));
		List<ConfluenceNativePositionObject> natives = new ArrayList<ConfluenceNativePositionObject>(
				List.of(space, container, alone));

		List<ConfluenceNativePositionObject> collapsed = GConfluenceRemoteVirtualFilesystemConsumingServiceImpl
				.pageAloneAsDocument(natives, null);

		assertEquals(2, collapsed.size());
		assertSame(container, collapsed.get(1));
		assertTrue(container.isResource());
		assertFalse(container.isResourceWithChilds());
	}

	@Test
	void childPageUnderItsParentIsLeftAsItIs() {
		ConfluenceNativePositionObject container = new ConfluenceNativePositionObject();
		container.setCloudConfluenceContentAsContainer(cloudContent("42", "Parent"));
		ConfluenceNativePositionObject child = new ConfluenceNativePositionObject();
		child.setCloudConfluenceContent(cloudContent("43", "Child"));
		List<ConfluenceNativePositionObject> natives = List.of(new ConfluenceNativePositionObject(), container,
				child);

		assertSame(natives, GConfluenceRemoteVirtualFilesystemConsumingServiceImpl.pageAloneAsDocument(natives, null));
		assertTrue(container.isResourceWithChilds());
	}

	@Test
	void pageWithSubpagesIsStillAFolderInTheNavigation() {
		ConfluenceNativePositionObject space = new ConfluenceNativePositionObject();
		CloudConfluenceSpacesListItem spaceItem = new CloudConfluenceSpacesListItem();
		spaceItem.setKey("DOC");
		spaceItem.setName("Docs");
		space.setCloudConfluenceSpace(spaceItem);
		ConfluenceNativePositionObject page = new ConfluenceNativePositionObject();
		page.setCloudConfluenceItemChildrens(cloudItem("42", "Release notes"));

		PathInfo path = ConfluenceNavigationUtil.toNavigationCoordinates(List.of(space, page)).getBrowsingSteps()
				.get(0);

		assertEquals(ConfluenceNavigationUtil.SUBPAGES_PREFIX + "42", path.absolutePath);
		assertTrue(path.folder);
	}

	/**
	 * Where a page is, kept with its documents to read them again, is the whole path
	 * from the space: it leads back to the page and to the pages it is under.
	 */
	@Test
	void thePositionOfAPageUnderAPageLeadsBackToBoth() {
		ConfluenceNativePositionObject space = new ConfluenceNativePositionObject();
		CloudConfluenceSpacesListItem spaceItem = new CloudConfluenceSpacesListItem();
		spaceItem.setKey("DOC");
		spaceItem.setName("Docs");
		space.setCloudConfluenceSpace(spaceItem);
		List<ConfluenceNativePositionObject> natives = new ArrayList<ConfluenceNativePositionObject>(List.of(space));
		for (String id : List.of("42", "43", "44")) {
			ConfluenceNativePositionObject page = new ConfluenceNativePositionObject();
			page.setCloudConfluenceItemChildrens(cloudItem(id, "Page " + id));
			natives.add(page);
		}

		ConfluenceNavigationCoordinates position = ConfluenceNavigationUtil.toNavigationCoordinates(natives);
		PathInfo path = position.getBrowsingSteps().get(2);
		List<PathInfo> steps = ConfluenceNavigationUtil.splitPath(path);

		assertEquals("DOC", ConfluenceNavigationUtil.decodeRoot(position.getRoot()));
		assertEquals("Page 44", path.name);
		assertTrue(path.folder);
		assertEquals(List.of("42", "43", "44"),
				ConfluenceNavigationUtil.toCustomSteps(steps).stream().map(x -> x.id).toList());
		assertTrue(ConfluenceNavigationUtil.toCustomSteps(steps).stream()
				.allMatch(x -> x.type == ConfluencePathNodeType.PAGE_CONTAINER));
	}

	@Test
	void rootPagesAreThePagesNoListedPageHasAsChild() {
		SpacePagesTree<String> tree = new SpacePagesTree<String>();
		tree.pagesById.put("home", "Home");
		tree.pagesById.put("a", "A");
		tree.pagesById.put("a1", "A1");
		tree.pagesById.put("orphan", "Orphan");
		tree.childIdsByParentId.put("home", List.of("a"));
		tree.childIdsByParentId.put("a", List.of("a1"));
		tree.childIdsByParentId.put("a1", List.of());
		tree.childIdsByParentId.put("orphan", List.of());

		assertEquals(List.of("Home", "Orphan"), tree.rootPages());
	}

	@Test
	void listingsAreReadFromZeroUntilAShortPageOfTheAppliedLimit() throws Exception {
		List<Integer> starts = new ArrayList<Integer>();
		// the server applies a limit of 2 whatever is requested
		List<String> all = GConfluenceRemoteVirtualFilesystemConsumingServiceImpl.fetchAll((start, limit) -> {
			starts.add(start);
			List<String> source = List.of("p0", "p1", "p2", "p3", "p4");
			int end = Math.min(source.size(), start + 2);
			return new ListingBatch<String>(start < end ? source.subList(start, end) : List.of(), 2);
		}, 400);

		assertEquals(List.of("p0", "p1", "p2", "p3", "p4"), all);
		assertEquals(List.of(0, 2, 4), starts);
	}

	@Test
	void listingsWithoutAppliedLimitEndOnAnEmptyPage() throws Exception {
		List<Integer> starts = new ArrayList<Integer>();
		List<String> all = GConfluenceRemoteVirtualFilesystemConsumingServiceImpl.fetchAll((start, limit) -> {
			starts.add(start);
			return new ListingBatch<String>(start == 0 ? List.of("a0", "a1") : List.of(), null);
		}, 100);

		assertEquals(List.of("a0", "a1"), all);
		assertEquals(List.of(0, 2), starts);
	}
}
