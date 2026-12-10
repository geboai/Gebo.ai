/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

/**
 * AI generated comments
 * This service manages interactions with Confluence systems by providing virtual filesystem support.
 * It allows navigating and accessing Confluence content (spaces, pages, attachments) through
 * a filesystem-like interface.
 */
package ai.gebo.atlassian.confluence.handler.impl;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.atlassian.confluence.cloud.client.CloudConfluenceAttachmentApi;
import ai.gebo.atlassian.confluence.cloud.client.CloudConfluenceConnection;
import ai.gebo.atlassian.confluence.cloud.client.CloudConfluenceContentApi;
import ai.gebo.atlassian.confluence.cloud.client.CloudConfluenceSpaceApi;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentsList;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContent;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceContentsList;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceListItem;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesList;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesListItem;
import ai.gebo.atlassian.confluence.handler.GConfluenceProjectEndpoint;
import ai.gebo.atlassian.confluence.handler.GConfluenceSystem;
import ai.gebo.atlassian.confluence.handler.IGConfluenceVirtualFilesystemConsumingService;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluenceNativePositionObject;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluenceNavigationCoordinates;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluencePathComponent;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluencePathNodeType;
import ai.gebo.atlassian.confluence.handler.impl.model.ConfluenceResourceReference;
import ai.gebo.atlassian.confluence.onpremise.client.OnPremiseConfluenceAttachmentApi;
import ai.gebo.atlassian.confluence.onpremise.client.OnPremiseConfluenceConnection;
import ai.gebo.atlassian.confluence.onpremise.client.OnPremiseConfluenceContentApi;
import ai.gebo.atlassian.confluence.onpremise.client.OnPremiseConfluenceSpaceApi;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceAttachmentItem;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceAttachmentsList;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceContent;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceContentItem;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceContentsList;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceListItem;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceSpacesList;
import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceSpacesListItem;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.restintegration.abstraction.layer.GeboNotFoundException;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemConsumingService;
import ai.gebo.systems.abstraction.layer.IGContentsAccessErrorConsumer;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError.ContentsAccessedObjectType;

/**
 * Implementation of the Confluence virtual filesystem service. Provides access
 * to Confluence content through a virtual filesystem interface, supporting both
 * cloud and on-premise Confluence instances.
 * <p>
 * A space is a virtual folder holding its root pages. A page is ingested as one
 * document (its body, "&lt;title&gt;.html") with childs: its attachments and its
 * child pages, documents with childs themselves, all in the space virtual
 * folder and pointing to their parent page with their parentDocumentCode.
 */
public class GConfluenceRemoteVirtualFilesystemConsumingServiceImpl extends
		GAbstractRemoteVirtualFilesystemConsumingService<GConfluenceSystem, GConfluenceProjectEndpoint, ConfluenceNativePositionObject, ConfluenceNavigationCoordinates, ConfluenceResourceReference>
		implements IGConfluenceVirtualFilesystemConsumingService {
	protected final ConfluenceConnectionFactory connectionFactory;

	/**
	 * Constructor for the service.
	 * 
	 * @param documentFactory   Factory for creating document references
	 * @param connectionFactory Factory for creating Confluence connections
	 */
	public GConfluenceRemoteVirtualFilesystemConsumingServiceImpl(IGDocumentReferenceFactory documentFactory,
			ConfluenceConnectionFactory connectionFactory) {
		super(documentFactory);

		this.connectionFactory = connectionFactory;

	}

	/**
	 * Helper method to safely retrieve a value from the cache.
	 * 
	 * @param constant The key to look up in the cache
	 * @param cache    The cache to search
	 * @return The value as a string, or null if not found
	 */
	private String getId(String constant, Map<String, Object> cache) {
		return cache.containsKey(constant) ? cache.get(constant).toString() : null;
	}

	/**
	 * Creates a resource handle from a virtual filesystem object.
	 * 
	 * @param system    The Confluence system
	 * @param endpoint  The project endpoint
	 * @param reference The virtual filesystem object
	 * @param cache     A cache for storing metadata
	 * @return A Confluence resource reference
	 * @throws GeboContentHandlerSystemException If metadata is missing or invalid
	 */
	@Override
	public ConfluenceResourceReference getResourceHandle(GConfluenceSystem system, GConfluenceProjectEndpoint endpoint,
			GAbstractVirtualFilesystemObject reference, Map<String, Object> cache)
			throws GeboContentHandlerSystemException {
		ConfluenceResourceReference obj = new ConfluenceResourceReference();
		Map<String, Object> metainfos = reference.getCustomMetaInfos();
		if (metainfos == null)
			throw new GeboContentHandlerSystemException("customMetaInfos not present in document reference");
		if (metainfos.isEmpty()) {
			LOGGER.error("Reference :" + reference.getCode() + " with empty customMetaInfos");
		}
		obj.resourceType = getId(ConfluenceNativePositionObject.CONFLUENCE_RESOURCE_METAINFO, metainfos);
		obj.confluenceVersion = getId(ConfluenceNativePositionObject.CONFLUENCE_VERSION_METAINFO, metainfos);
		obj.spaceId = getId(ConfluenceNativePositionObject.CONFLUENCE_SPACE_ID_METAINFO, metainfos);
		obj.pageId = getId(ConfluenceNativePositionObject.CONFLUENCE_CONTENT_ID_METAINFO, metainfos);
		obj.attachmentTitle = getId(ConfluenceNativePositionObject.CONFLUENCE_ATTACHMENT_TITLE_METAINFO, metainfos);
		obj.parentPageId = getId(ConfluenceNativePositionObject.CONFLUENCE_CONTENT_PARENT_METAINFO, metainfos);
		obj.attachmentId = getId(ConfluenceNativePositionObject.CONFLUENCE_ATTACHMENT_ID_METAINFO, metainfos);
		obj.downloadUrl = getId(ConfluenceNativePositionObject.CONFLUENCE_DOWNLOAD_RELATIVE_URL, metainfos);
		return obj;
	}

	/****************************************************************************************************************
	 * Streams a page or an attachment content
	 * 
	 * @param system    The Confluence system
	 * @param endpoint  The project endpoint
	 * @param reference The resource reference
	 * @param cache     A cache for storing metadata
	 * @return An input stream containing the content
	 * @throws GeboContentHandlerSystemException If the resource cannot be accessed
	 * @throws IOException                       If there is an I/O error
	 */
	@Override
	public InputStream streamResource(GConfluenceSystem system, GConfluenceProjectEndpoint endpoint,
			ConfluenceResourceReference reference, Map<String, Object> cache)
			throws GeboContentHandlerSystemException, IOException {
		String resourceType = reference.resourceType;
		String pageId = reference.pageId;
		String attachmentId = reference.attachmentId;
		String attachmentTitle = reference.attachmentTitle;
		String parentPageId = reference.parentPageId;
		String downloadUrl = reference.downloadUrl;
		if (resourceType == null) {
			final String msg = "Reference=>" + reference + " has no resource type";
			LOGGER.error(msg);
			throw new GeboContentHandlerSystemException(msg);
		}
		ConfluencePathNodeType type = ConfluencePathNodeType.valueOf(resourceType);
		if (!cache.containsKey(CONFLUENCE_CONNECTION)) {

			Map<String, Object> environment = createEnvironment(system, endpoint,
					IGContentsAccessErrorConsumer.defaultImplementation());
			cache.putAll(environment);
		}
		Object confluenceBrowser = null;
		switch (system.getConfluenceVersion()) {
		case CLOUD: {
			confluenceBrowser = getCloudConnection(cache);
		}
			break;
		case ONPREMISE7X: {
			confluenceBrowser = getOnPremiseConnection(cache);
		}
			break;
		}
		try {
			switch (type) {
			case PAGE: {

				if (pageId == null) {
					throw new GeboContentHandlerSystemException(
							"Resource=>" + reference + " is a PAGE but has no pageId");
				}
				if (confluenceBrowser instanceof CloudConfluenceConnection) {
					CloudConfluenceConnection connection = (CloudConfluenceConnection) confluenceBrowser;
					CloudConfluenceContentApi contentApi = new CloudConfluenceContentApi(connection);
					CloudConfluenceContent content = contentApi.getContent(pageId);
					if (content.getBody() != null && content.getBody().getView() != null
							&& content.getBody().getView().getValue() != null) {
						return new ByteArrayInputStream(content.getBody().getView().getValue().getBytes());
					}
				} else if (confluenceBrowser instanceof OnPremiseConfluenceConnection) {
					OnPremiseConfluenceConnection connection = (OnPremiseConfluenceConnection) confluenceBrowser;
					OnPremiseConfluenceContentApi browser = new OnPremiseConfluenceContentApi(connection);
					OnPremiseConfluenceContent content = browser.getContent(pageId);
					if (content.getBody() != null && content.getBody().getView() != null
							&& content.getBody().getView().getValue() != null) {
						return new ByteArrayInputStream(content.getBody().getView().getValue().getBytes());
					}
				}

			}
				;
				break;
			case ATTACHMENT: {

				if (confluenceBrowser instanceof CloudConfluenceConnection) {
					CloudConfluenceConnection connection = (CloudConfluenceConnection) confluenceBrowser;
					CloudConfluenceAttachmentApi attachmentApi = new CloudConfluenceAttachmentApi(connection);
					if (downloadUrl != null) {
						return attachmentApi.getAttachmentContentByDownloadUrl(downloadUrl);
					}
					if (parentPageId == null || attachmentTitle == null) {
						throw new GeboContentHandlerSystemException("Resource=>" + reference
								+ " is an ATTACHMENT but has no parentPageId or attachmentTitle");
					}
					return attachmentApi.getAttachmentContent(parentPageId, attachmentTitle);
				} else if (confluenceBrowser instanceof OnPremiseConfluenceConnection) {
					OnPremiseConfluenceConnection connection = (OnPremiseConfluenceConnection) confluenceBrowser;
					OnPremiseConfluenceAttachmentApi attachmentApi = new OnPremiseConfluenceAttachmentApi(connection);
					if (downloadUrl != null) {
						return attachmentApi.getAttachmentContentByDownloadUrl(downloadUrl);
					}
					if (parentPageId == null || attachmentTitle == null) {
						throw new GeboContentHandlerSystemException("Resource=>" + reference
								+ " is an ATTACHMENT but has no parentPageId or attachmentTitle");
					}
					return attachmentApi.getAttachmentContent(parentPageId, attachmentTitle);
				}
			}

			}

		} catch (GeboRestIntegrationException e) {
			throw new GeboContentHandlerSystemException("Rest Confluence comunication exception", e);
		}
		LOGGER.warn("Content:" + reference.toString() + " returning nullInputStream()");
		return InputStream.nullInputStream();
	}

	/**
	 * Returns the ID of the messaging module used by this service.
	 * 
	 * @return The module ID string
	 */
	@Override
	public String getMessagingModuleId() {
		return GStandardModulesConstraints.ATLASSIAN_CONFLUENCE_MODULE;
	}

	/**
	 * Converts a list of native position objects to navigation coordinates.
	 * 
	 * @param childCoordinates The list of native position objects
	 * @return Navigation coordinates
	 * @throws GeboContentHandlerSystemException If conversion fails
	 */
	@Override
	protected ConfluenceNavigationCoordinates getPositionCoordinate(
			List<ConfluenceNativePositionObject> childCoordinates, Map<String, Object> environment) throws GeboContentHandlerSystemException {

		return ConfluenceNavigationUtil.toNavigationCoordinates(childCoordinates);
	}

	/********************************************************************************************************************
	 * Retrieves the childs of a folder: the childs of a space are its root pages,
	 * each a page with its subpages (a document with childs, see
	 * {@link #retrieveDocumentChilds}). The pages of the space are listed flat, the
	 * parent of each one is known from the child pages of every page: a root page
	 * is a page that no listed page has among its child pages, so that every page
	 * is ingested once, under its parent. The tree is kept in the environment, for
	 * retrieveDocumentChilds to give the child pages with their version.
	 *
	 * @param nativeCoordinates The native coordinates
	 * @param position          The navigation position
	 * @param system            The Confluence system
	 * @param endpoint          The project endpoint
	 * @param messagesConsumer  The message consumer
	 * @param environment       The environment map
	 * @return A list of native coordinate pointers
	 * @throws GeboContentHandlerSystemException If retrieval fails
	 */
	@Override
	protected List<NativeCoordinatePointer> retrieveChilds(List<ConfluenceNativePositionObject> nativeCoordinates,
			ConfluenceNavigationCoordinates position, GConfluenceSystem system, GConfluenceProjectEndpoint endpoint,
			IGUserMessagesConsumer messagesConsumer, Map<String, Object> environment)
			throws GeboContentHandlerSystemException {
		List<NativeCoordinatePointer> childs = new ArrayList<NativeCoordinatePointer>();
		ConfluenceNativePositionObject last = nativeCoordinates.get(nativeCoordinates.size() - 1);
		try {
			if (!last.isConfluenceSpace()) {
				// pages are documents with childs (retrieveDocumentChilds), attachments have
				// no childs
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Confluence " + last.getName() + " (" + last.getCode()
							+ ") is not a space: no folder childs");
				}
				return childs;
			}
			switch (system.getConfluenceVersion()) {
			case CLOUD: {
				CloudConfluenceConnection connection = getCloudConnection(environment);
				CloudConfluenceContentApi contentApi = new CloudConfluenceContentApi(connection);
				SpacePagesTree<CloudConfluenceListItem> tree = cloudSpacePagesTree(contentApi, last.getCode());
				environment.put(pagesTreeKey(last.getCode()), tree);
				for (CloudConfluenceListItem item : tree.rootPages()) {
					ConfluenceNativePositionObject page = new ConfluenceNativePositionObject();
					page.setCloudConfluenceItemChildrens(item);
					childs.add(pointer(nativeCoordinates, page));
				}
			}
				break;
			case ONPREMISE7X: {
				OnPremiseConfluenceConnection connection = getOnPremiseConnection(environment);
				OnPremiseConfluenceContentApi browser = new OnPremiseConfluenceContentApi(connection);
				SpacePagesTree<OnPremiseConfluenceListItem> tree = onPremiseSpacePagesTree(browser, last.getCode());
				environment.put(pagesTreeKey(last.getCode()), tree);
				for (OnPremiseConfluenceListItem item : tree.rootPages()) {
					ConfluenceNativePositionObject page = new ConfluenceNativePositionObject();
					page.setOnPremiseConfluenceListItemChildrens(item);
					childs.add(pointer(nativeCoordinates, page));
				}
			}
				break;
			}
		} catch (GeboNotFoundException exc) {
			LOGGER.warn("Opening of " + (last != null ? last.getName() : " NULL ") + " with code: "
					+ (last != null ? last.getCode() : " NULL ") + " returns 404");
			return childs;
		} catch (GeboRestIntegrationException exc) {
			throw new GeboContentHandlerSystemException("Exception accessing confluence system", exc);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Confluence space " + last.getCode() + " has " + childs.size() + " root pages");
		}
		return childs;
	}

	/**
	 * The childs of a page with its subpages: its attachments and its child pages
	 * (pages with their subpages themselves), but its body, which is the document
	 * itself. The child pages come from the space pages tree when the space was
	 * listed in this environment, else they are listed and read one by one (for
	 * their version time). They are not when the page alone is read with what is its
	 * own: each child page opens a tree of its own.
	 */
	@Override
	protected List<NativeCoordinatePointer> retrieveDocumentChilds(
			List<ConfluenceNativePositionObject> documentCoordinates, GConfluenceSystem system,
			GConfluenceProjectEndpoint endpoint, IGUserMessagesConsumer messagesConsumer,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {
		List<NativeCoordinatePointer> childs = new ArrayList<NativeCoordinatePointer>();
		ConfluenceNativePositionObject document = documentCoordinates.get(documentCoordinates.size() - 1);
		if (!document.isConfluenceSuperPage()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Confluence " + document.getName() + " (" + document.getCode()
						+ ") is not a page with subpages: no child documents");
			}
			return childs;
		}
		final String pageId = document.getCode();
		final ConfluenceNativePositionObject space = documentCoordinates.get(0);
		final SpacePagesTree<?> tree = space.isConfluenceSpace()
				? (SpacePagesTree<?>) environment.get(pagesTreeKey(space.getCode()))
				: null;
		final boolean fromTree = tree != null && tree.childIdsByParentId.containsKey(pageId);
		int attachments = 0;
		try {
			switch (system.getConfluenceVersion()) {
			case CLOUD: {
				CloudConfluenceConnection connection = getCloudConnection(environment);
				CloudConfluenceContentApi contentApi = new CloudConfluenceContentApi(connection);
				for (CloudConfluenceAttachmentItem attach : fetchAll(
						(start, limit) -> cloudAttachments(contentApi, pageId, start, limit), CHILDS_LIMIT)) {
					ConfluenceNativePositionObject child = new ConfluenceNativePositionObject();
					child.setCloudConfluenceAttachment(attach);
					childs.add(pointer(documentCoordinates, child));
					attachments++;
				}
				List<String> childPageIds = fromTree ? tree.childIdsByParentId.get(pageId)
						: isReadingOneTree(environment) ? List.of() : cloudChildPageIds(contentApi, pageId);
				for (String childPageId : childPageIds) {
					Object known = fromTree ? tree.pagesById.get(childPageId) : null;
					CloudConfluenceListItem item = known instanceof CloudConfluenceListItem
							? (CloudConfluenceListItem) known
							: readCloudPage(contentApi, childPageId);
					if (item != null) {
						ConfluenceNativePositionObject child = new ConfluenceNativePositionObject();
						child.setCloudConfluenceItemChildrens(item);
						childs.add(pointer(documentCoordinates, child));
					}
				}
			}
				break;
			case ONPREMISE7X: {
				OnPremiseConfluenceConnection connection = getOnPremiseConnection(environment);
				OnPremiseConfluenceContentApi browser = new OnPremiseConfluenceContentApi(connection);
				for (OnPremiseConfluenceAttachmentItem attach : fetchAll(
						(start, limit) -> onPremiseAttachments(browser, pageId, start, limit), CHILDS_LIMIT)) {
					ConfluenceNativePositionObject child = new ConfluenceNativePositionObject();
					child.setOnPremiseConfluenceAttachment(attach);
					childs.add(pointer(documentCoordinates, child));
					attachments++;
				}
				List<String> childPageIds = fromTree ? tree.childIdsByParentId.get(pageId)
						: isReadingOneTree(environment) ? List.of() : onPremiseChildPageIds(browser, pageId);
				for (String childPageId : childPageIds) {
					Object known = fromTree ? tree.pagesById.get(childPageId) : null;
					OnPremiseConfluenceListItem item = known instanceof OnPremiseConfluenceListItem
							? (OnPremiseConfluenceListItem) known
							: readOnPremisePage(browser, childPageId);
					if (item != null) {
						ConfluenceNativePositionObject child = new ConfluenceNativePositionObject();
						child.setOnPremiseConfluenceListItemChildrens(item);
						childs.add(pointer(documentCoordinates, child));
					}
				}
			}
				break;
			}
		} catch (GeboNotFoundException exc) {
			LOGGER.warn("Listing the childs of the Confluence page " + document.getName() + " with code: " + pageId
					+ " returns 404");
			return childs;
		} catch (GeboRestIntegrationException exc) {
			throw new GeboContentHandlerSystemException(
					"Exception listing the childs of the Confluence page " + pageId, exc);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Confluence page " + pageId + " has " + attachments + " attachments and "
					+ (childs.size() - attachments) + " child pages as child documents (child pages "
					+ (fromTree ? "from the space pages tree" : "listed") + ")");
		}
		return childs;
	}

	/**
	 * A pointer to a child, under a copy of the given coordinates
	 */
	private NativeCoordinatePointer pointer(List<ConfluenceNativePositionObject> parentCoordinates,
			ConfluenceNativePositionObject child) {
		NativeCoordinatePointer pointer = new NativeCoordinatePointer();
		pointer.parentCoordinates = new ArrayList<ConfluenceNativePositionObject>(parentCoordinates);
		pointer.child = child;
		return pointer;
	}

	/** Page size of the listings of a space pages, of child pages, of attachments */
	private static final int SPACE_PAGES_LIMIT = 400;
	private static final int CHILDS_LIMIT = 100;
	/** Prefix of the environment key of a space pages tree */
	private static final String PAGES_TREE_PREFIX = "CONFLUENCE_PAGES_TREE:";

	private static String pagesTreeKey(String spaceKey) {
		return PAGES_TREE_PREFIX + spaceKey;
	}

	/**
	 * The pages of a space and the child pages of each one, by id
	 *
	 * @param <T> the listed page type
	 */
	static final class SpacePagesTree<T> {
		/** The listed pages, by id, in the listing order */
		final Map<String, T> pagesById = new LinkedHashMap<String, T>();
		/** The ids of the child pages of each listed page */
		final Map<String, List<String>> childIdsByParentId = new HashMap<String, List<String>>();

		/**
		 * The root pages: the listed pages that no listed page has among its child
		 * pages, in the listing order
		 */
		List<T> rootPages() {
			Set<String> childIds = new HashSet<String>();
			for (List<String> ids : childIdsByParentId.values()) {
				childIds.addAll(ids);
			}
			List<T> roots = new ArrayList<T>();
			for (Map.Entry<String, T> entry : pagesById.entrySet()) {
				if (!childIds.contains(entry.getKey())) {
					roots.add(entry.getValue());
				}
			}
			return roots;
		}
	}

	/**
	 * One page of a listing: its results and the limit the server applied, when it
	 * tells it
	 */
	static final class ListingBatch<T> {
		final List<T> results;
		final Integer appliedLimit;

		ListingBatch(List<T> results, Integer appliedLimit) {
			this.results = results != null ? results : new ArrayList<T>();
			this.appliedLimit = appliedLimit;
		}
	}

	@FunctionalInterface
	interface ListingFetcher<T> {
		ListingBatch<T> fetch(int start, int limit) throws GeboRestIntegrationException;
	}

	/**
	 * Reads a whole listing, from index 0 (the Confluence listings start from 0):
	 * the next start is after the results received, it ends on an empty page or
	 * on a page shorter than the limit the server applied (which can be lower than
	 * the requested one)
	 */
	static <T> List<T> fetchAll(ListingFetcher<T> fetcher, int limit) throws GeboRestIntegrationException {
		List<T> all = new ArrayList<T>();
		int start = 0;
		while (true) {
			ListingBatch<T> batch = fetcher.fetch(start, limit);
			if (batch == null || batch.results.isEmpty()) {
				break;
			}
			all.addAll(batch.results);
			start += batch.results.size();
			if (batch.appliedLimit != null && batch.results.size() < batch.appliedLimit) {
				break;
			}
		}
		return all;
	}

	private SpacePagesTree<CloudConfluenceListItem> cloudSpacePagesTree(CloudConfluenceContentApi contentApi,
			String spaceKey) throws GeboRestIntegrationException {
		SpacePagesTree<CloudConfluenceListItem> tree = new SpacePagesTree<CloudConfluenceListItem>();
		for (CloudConfluenceListItem item : fetchAll((start, limit) -> {
			CloudConfluenceContentsList contents = contentApi.getContents(spaceKey, start, limit);
			return contents != null
					? new ListingBatch<CloudConfluenceListItem>(
							new ArrayList<CloudConfluenceListItem>(contents.getResults()), contents.getLimit())
					: null;
		}, SPACE_PAGES_LIMIT)) {
			tree.pagesById.put(item.getId(), item);
		}
		for (String pageId : tree.pagesById.keySet()) {
			tree.childIdsByParentId.put(pageId, cloudChildPageIds(contentApi, pageId));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Confluence space " + spaceKey + " lists " + tree.pagesById.size() + " pages");
		}
		return tree;
	}

	private SpacePagesTree<OnPremiseConfluenceListItem> onPremiseSpacePagesTree(OnPremiseConfluenceContentApi browser,
			String spaceKey) throws GeboRestIntegrationException {
		SpacePagesTree<OnPremiseConfluenceListItem> tree = new SpacePagesTree<OnPremiseConfluenceListItem>();
		for (OnPremiseConfluenceListItem item : fetchAll((start, limit) -> {
			OnPremiseConfluenceContentsList contents = browser.getContents(spaceKey, start, limit);
			return contents != null
					? new ListingBatch<OnPremiseConfluenceListItem>(
							new ArrayList<OnPremiseConfluenceListItem>(contents.getResults()), contents.getLimit())
					: null;
		}, SPACE_PAGES_LIMIT)) {
			tree.pagesById.put(item.getId(), item);
		}
		for (String pageId : tree.pagesById.keySet()) {
			tree.childIdsByParentId.put(pageId, onPremiseChildPageIds(browser, pageId));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Confluence space " + spaceKey + " lists " + tree.pagesById.size() + " pages");
		}
		return tree;
	}

	private List<String> cloudChildPageIds(CloudConfluenceContentApi contentApi, String pageId)
			throws GeboRestIntegrationException {
		List<String> ids = new ArrayList<String>();
		for (CloudConfluenceContentItem child : fetchAll((start, limit) -> {
			CloudConfluenceContentsList contents = contentApi.getChildContents(pageId, start, limit);
			return contents != null ? new ListingBatch<CloudConfluenceContentItem>(contents.getResults(),
					contents.getLimit()) : null;
		}, CHILDS_LIMIT)) {
			ids.add(child.getId());
		}
		return ids;
	}

	private List<String> onPremiseChildPageIds(OnPremiseConfluenceContentApi browser, String pageId)
			throws GeboRestIntegrationException {
		List<String> ids = new ArrayList<String>();
		for (OnPremiseConfluenceContentItem child : fetchAll((start, limit) -> {
			OnPremiseConfluenceContentsList contents = browser.getChildContents(pageId, start, limit);
			return contents != null ? new ListingBatch<OnPremiseConfluenceContentItem>(contents.getResults(),
					contents.getLimit()) : null;
		}, CHILDS_LIMIT)) {
			ids.add(child.getId());
		}
		return ids;
	}

	private static ListingBatch<CloudConfluenceAttachmentItem> cloudAttachments(CloudConfluenceContentApi contentApi,
			String pageId, int start, int limit) throws GeboRestIntegrationException {
		CloudConfluenceAttachmentsList list = contentApi.getContentAttachments(pageId, start, limit);
		// the attachments listing does not tell the limit applied: it ends on an empty
		// page
		return list != null ? new ListingBatch<CloudConfluenceAttachmentItem>(list.getResults(), null) : null;
	}

	private static ListingBatch<OnPremiseConfluenceAttachmentItem> onPremiseAttachments(
			OnPremiseConfluenceContentApi browser, String pageId, int start, int limit)
			throws GeboRestIntegrationException {
		OnPremiseConfluenceAttachmentsList list = browser.getContentAttachments(pageId, start, limit);
		return list != null ? new ListingBatch<OnPremiseConfluenceAttachmentItem>(list.getResults(), null) : null;
	}

	/**
	 * Reads a child page (the child pages listing gives no version): null when it
	 * no longer exists
	 */
	private CloudConfluenceListItem readCloudPage(CloudConfluenceContentApi contentApi, String pageId)
			throws GeboRestIntegrationException {
		try {
			CloudConfluenceContent content = contentApi.getContent(pageId);
			if (content == null) {
				return null;
			}
			// the body is not kept: it is streamed when the document is read
			CloudConfluenceListItem item = new CloudConfluenceListItem();
			item.setId(content.getId());
			item.setTitle(content.getTitle());
			item.setType(content.getType());
			item.setStatus(content.getStatus());
			item.setVersion(content.getVersion());
			item.set_links(content.get_links());
			return item;
		} catch (GeboNotFoundException exc) {
			LOGGER.warn("Confluence child page " + pageId + " returns 404: skipped");
			return null;
		}
	}

	/**
	 * Reads a child page (the child pages listing gives no version): null when it
	 * no longer exists
	 */
	private OnPremiseConfluenceListItem readOnPremisePage(OnPremiseConfluenceContentApi browser, String pageId)
			throws GeboRestIntegrationException {
		try {
			OnPremiseConfluenceContent content = browser.getContent(pageId);
			if (content == null) {
				return null;
			}
			// the body is not kept: it is streamed when the document is read
			OnPremiseConfluenceListItem item = new OnPremiseConfluenceListItem();
			item.setId(content.getId());
			item.setTitle(content.getTitle());
			item.setType(content.getType());
			item.setStatus(content.getStatus());
			item.setVersion(content.getVersion());
			item.set_links(content.get_links());
			return item;
		} catch (GeboNotFoundException exc) {
			LOGGER.warn("Confluence child page " + pageId + " returns 404: skipped");
			return null;
		}
	}

	/**
	 * A page selected alone right under its own page with subpages (CONFLUENCE-
	 * SUBPAGES:x|CONFLUENCE-PAGE:x) is that page document without its childs: the
	 * page with subpages ends the coordinates, its childs excluded. Any other
	 * coordinates are left as they are.
	 */
	static List<ConfluenceNativePositionObject> pageAloneAsDocument(List<ConfluenceNativePositionObject> natives,
			Logger logger) {
		if (natives == null || natives.size() < 2) {
			return natives;
		}
		ConfluenceNativePositionObject last = natives.get(natives.size() - 1);
		ConfluenceNativePositionObject parent = natives.get(natives.size() - 2);
		if (last == null || parent == null || !last.isConfluencePage() || !parent.isConfluenceSuperPage()
				|| last.getCode() == null || !last.getCode().equals(parent.getCode())) {
			return natives;
		}
		List<ConfluenceNativePositionObject> collapsed = new ArrayList<ConfluenceNativePositionObject>(
				natives.subList(0, natives.size() - 1));
		parent.setChildsExcluded(true);
		if (logger != null && logger.isDebugEnabled()) {
			logger.debug("Confluence page " + last.getCode()
					+ " selected alone under its subpages: ingested as the page document without its childs");
		}
		return collapsed;
	}

	/**
	 * Converts navigation coordinates to native coordinates. A path ending with
	 * CONFLUENCE-SUBPAGES:id ends with the page document with its childs, a path
	 * ending with CONFLUENCE-PAGE:id with the page document alone, an attachment
	 * path with the attachment.
	 *
	 * @param position         The navigation position
	 * @param system           The Confluence system
	 * @param endpoint         The project endpoint
	 * @param root             The virtual folder root
	 * @param consumer         The content consumer
	 * @param messagesConsumer The message consumer
	 * @param errorConsumer    The error consumer
	 * @param environment      The environment map
	 * @return A list of native position objects
	 * @throws GeboContentHandlerSystemException If conversion fails
	 */
	@Override
	protected List<ConfluenceNativePositionObject> toNativeCoordinates(ConfluenceNavigationCoordinates position,
			GConfluenceSystem system, GConfluenceProjectEndpoint endpoint, GVirtualFolder root,
			IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer, Map<String, Object> environment)
			throws GeboContentHandlerSystemException {
		List<ConfluenceNativePositionObject> natives = new ArrayList<ConfluenceNativePositionObject>();
		try {
			ConfluenceNativePositionObject _root = loadRoot(position.getRoot(), system, environment);
			if (_root == null)
				return natives;
			natives.add(_root);
		} catch (GeboRestIntegrationException e) {
			errorConsumer.accept(ContentsAccessError.of(e, ContentsAccessedObjectType.FOLDER, position.toString()));
			throw new GeboContentHandlerSystemException("Cannot load this item", e);
		}
		try {
			if (position.getBrowsingStepsCustom() != null) {
				for (ConfluencePathComponent customitem : position.getBrowsingStepsCustom()) {
					ConfluenceNativePositionObject thisPathEntry = loadPathComponent(customitem, natives, system,
							environment);
					if (thisPathEntry == null) {
						LOGGER.error("The path item:" + customitem.type + " id=" + customitem.id
								+ " does not lead to a loadable entity");
					}
					natives.add(thisPathEntry);
				}
			}
		} catch (GeboRestIntegrationException e) {
			errorConsumer.accept(ContentsAccessError.of(e, ContentsAccessedObjectType.FOLDER, position.toString()));
			throw new GeboContentHandlerSystemException("Cannot load this item", e);
		}
		if (LOGGER.isDebugEnabled() && natives.size() > 1 && natives.get(natives.size() - 1) != null) {
			ConfluenceNativePositionObject last = natives.get(natives.size() - 1);
			LOGGER.debug("Confluence path " + position + " ends with " + last.getCode() + ": "
					+ (last.isResourceWithChilds() ? "a page document with its childs"
							: last.isConfluencePage() ? "a page document without childs"
									: last.isConfluenceAttachment() ? "an attachment" : "a folder"));
		}
		return pageAloneAsDocument(natives, LOGGER);
	}

	/**
	 * Gets an on-premise Confluence connection from the environment.
	 * 
	 * @param environment The environment map
	 * @return The Confluence connection
	 */
	private OnPremiseConfluenceConnection getOnPremiseConnection(Map<String, Object> environment) {
		return (OnPremiseConfluenceConnection) environment.get(CONFLUENCE_CONNECTION);
	}

	/**
	 * Gets a cloud Confluence connection from the environment.
	 * 
	 * @param environment The environment map
	 * @return The Confluence connection
	 */
	private CloudConfluenceConnection getCloudConnection(Map<String, Object> environment) {
		return (CloudConfluenceConnection) environment.get(CONFLUENCE_CONNECTION);
	}

	/**
	 * Loads the root object from the Confluence system.
	 * 
	 * @param root        The virtual filesystem root
	 * @param system      The Confluence system
	 * @param environment The environment map
	 * @return A native position object for the root
	 * @throws GeboRestIntegrationException If loading fails
	 */
	private ConfluenceNativePositionObject loadRoot(GVirtualFilesystemRoot root, GConfluenceSystem system,

			Map<String, Object> environment) throws GeboRestIntegrationException {
		ConfluenceNativePositionObject nativeObject = new ConfluenceNativePositionObject();
		if (system.getConfluenceVersion() != null) {
			switch (system.getConfluenceVersion()) {
			case CLOUD: {
				CloudConfluenceConnection connection = getCloudConnection(environment);
				CloudConfluenceSpaceApi spaceApi = new CloudConfluenceSpaceApi(connection);
				CloudConfluenceSpacesList spaces = spaceApi.getSpace(root.getCode());
				if (!spaces.getResults().isEmpty()) {
					CloudConfluenceSpacesListItem space = spaces.getResults().get(0);
					nativeObject.setCloudConfluenceSpace(space);
				} else
					return null;
			}
				break;
			case ONPREMISE7X: {
				OnPremiseConfluenceConnection connection = getOnPremiseConnection(environment);
				OnPremiseConfluenceSpaceApi browser = new OnPremiseConfluenceSpaceApi(connection);
				OnPremiseConfluenceSpacesList spaces = browser.getSpace(root.getCode());
				if (!spaces.getResults().isEmpty()) {
					OnPremiseConfluenceSpacesListItem space = spaces.getResults().get(0);
					nativeObject.setOnPremiseConfluenceSpace(space);
				} else
					return null;
			}
				break;
			}
		}
		return nativeObject;
	}

	/**
	 * Constants used in the environment map.
	 */
	private static final String VERSION_ID = "VERSION_ID";
	private static final String CONFLUENCE_CONNECTION = "CONFLUENCE_CONNECTION";

	/**
	 * Creates an environment for interacting with the Confluence system.
	 * 
	 * @param system        The Confluence system
	 * @param endpoint      The project endpoint
	 * @param errorConsumer The error consumer
	 * @return A map containing environment variables
	 * @throws GeboContentHandlerSystemException If environment creation fails
	 */
	@Override
	protected Map<String, Object> createEnvironment(GConfluenceSystem system, GConfluenceProjectEndpoint endpoint,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException {
		Map<String, Object> environment = new HashMap<String, Object>();
		environment.put(VERSION_ID, system.getConfluenceVersion());
		try {
			switch (system.getConfluenceVersion()) {
			case CLOUD: {
				environment.put(CONFLUENCE_CONNECTION, connectionFactory.getCloudConnection(system));

			}
				break;
			case ONPREMISE7X: {
				environment.put(CONFLUENCE_CONNECTION, connectionFactory.getOnPremiseConnection(system));
			}
				break;
			}
		} catch (Throwable th) {
			LOGGER.error("Cannot allocate confluence connection", th);
			throw new GeboContentHandlerSystemException(th.getMessage(), th);
		}
		return environment;
	}

	protected Map<String, Object> createEnvironment(GConfluenceSystem system,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException {
		Map<String, Object> environment = new HashMap<String, Object>();
		environment.put(VERSION_ID, system.getConfluenceVersion());
		try {
			switch (system.getConfluenceVersion()) {
			case CLOUD: {
				environment.put(CONFLUENCE_CONNECTION, connectionFactory.getCloudConnection(system));

			}
				break;
			case ONPREMISE7X: {
				environment.put(CONFLUENCE_CONNECTION, connectionFactory.getOnPremiseConnection(system));
			}
				break;
			}
		} catch (Throwable th) {
			LOGGER.error("Cannot allocate confluence connection", th);
			throw new GeboContentHandlerSystemException(th.getMessage(), th);
		}
		return environment;
	}

	/**
	 * Clears the environment map.
	 * 
	 * @param environment The environment map to clear
	 * @param system      The Confluence system
	 * @param endpoint    The project endpoint
	 * @throws GeboContentHandlerSystemException If clearing fails
	 */
	@Override
	protected void clearEnvironment(Map<String, Object> environment, GConfluenceSystem system,
			GConfluenceProjectEndpoint endpoint) throws GeboContentHandlerSystemException {
		environment.clear();

	}

	/**
	 * Converts a filesystem reference to navigation coordinates.
	 * 
	 * @param path The filesystem reference
	 * @return Navigation coordinates
	 * @throws GeboContentHandlerSystemException If conversion fails
	 */
	@Override
	protected ConfluenceNavigationCoordinates toNavigationPosition(VFilesystemReference path, Map<String, Object> environment)
			throws GeboContentHandlerSystemException {
		ConfluenceNavigationCoordinates coordinates = new ConfluenceNavigationCoordinates();
		coordinates.setRoot(path.root);
		if (path.path != null) {
			coordinates.setBrowsingSteps(ConfluenceNavigationUtil.splitPath(path.path));
			coordinates.setBrowsingStepsCustom(ConfluenceNavigationUtil.toCustomSteps(coordinates.getBrowsingSteps()));
		}
		return coordinates;
	}

	/**
	 * Provides a human-readable description of a Confluence object.
	 * 
	 * @param references  The list of native position objects
	 * @param system      The Confluence system
	 * @param endpoint    The project endpoint
	 * @param environment The environment map
	 * @return A string describing the object
	 */
	@Override
	protected String describeObject(List<ConfluenceNativePositionObject> references, GConfluenceSystem system,
			GConfluenceProjectEndpoint endpoint, Map<String, Object> environment) {
		if (references.isEmpty())
			return "<<Incoherent hierarchy>>";
		ConfluenceNativePositionObject last = references.get(references.size() - 1);
		String objectType = last.isConfluenceAttachment() ? "Page attachment"
				: last.isConfluencePage() ? "Page"
						: last.isConfluenceSuperPage() ? (last.isResourceWithChilds() ? "Page with subpages" : "Page") : last.isConfluenceSpace() ? "Space" : "";
		return objectType + " " + last.getName() + " (" + last.getCode() + ")";
	}

	/**
	 * Provides a human-readable description of a Confluence system.
	 * 
	 * @param system The Confluence system
	 * @return A string describing the system
	 */
	@Override
	protected String describeSystem(GConfluenceSystem system) {

		return "Atlassian Confluence (version "
				+ (system.getConfluenceVersion() != null ? system.getConfluenceVersion().name() : "") + ") "
				+ system.getDescription();
	}

	/**
	 * Provides a human-readable description of a Confluence project endpoint.
	 * 
	 * @param system      The Confluence system
	 * @param endpoint    The project endpoint
	 * @param environment The environment map
	 * @return A string describing the endpoint
	 */
	@Override
	protected String describeProjectEndpoint(GConfluenceSystem system, GConfluenceProjectEndpoint endpoint,
			Map<String, Object> environment) {

		return "Atlassian Confluence contents source " + endpoint.getDescription();
	}

	/**
	 * Verifies that a remote object exists.
	 * 
	 * @param system      The Confluence system
	 * @param endpoint    The project endpoint
	 * @param doc         The virtual filesystem object
	 * @param reference   The resource reference
	 * @param environment The environment map
	 * @return The virtual filesystem object if it exists
	 * @throws GeboContentHandlerSystemException If verification fails
	 */
	@Override
	protected GAbstractVirtualFilesystemObject verifyRemoteObjectExistence(GConfluenceSystem system,
			GConfluenceProjectEndpoint endpoint, GAbstractVirtualFilesystemObject doc,
			ConfluenceResourceReference reference, Map<String, Object> environment)
			throws GeboContentHandlerSystemException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected List<ConfluenceNativePositionObject> toResourcesNativeCoordinates(ConfluenceNavigationCoordinates position,
			GConfluenceSystem system, Map<String, Object> environment) throws GeboContentHandlerSystemException {
		List<ConfluenceNativePositionObject> natives = new ArrayList<ConfluenceNativePositionObject>();
		if (position.getRoot() != null) {
			try {
				ConfluenceNativePositionObject _root = loadRoot(position.getRoot(), system, environment);
				if (_root == null)
					return natives;
				natives.add(_root);
			} catch (GeboRestIntegrationException e) {
				throw new GeboContentHandlerSystemException("Cannot load this item", e);
			}
		}
		try {
			if (position.getBrowsingStepsCustom() != null) {
				for (ConfluencePathComponent customitem : position.getBrowsingStepsCustom()) {
					ConfluenceNativePositionObject thisPathEntry = loadPathComponent(customitem, natives, system,
							environment);
					if (thisPathEntry == null) {
						LOGGER.error("The path item:" + customitem.type + " id=" + customitem.id
								+ " does not lead to a loadable entity");
					}
					natives.add(thisPathEntry);
				}
			}
		} catch (GeboRestIntegrationException e) {
			throw new GeboContentHandlerSystemException("Cannot load this item", e);
		}
		return natives;
	}

	/**
	 * Loads one step of a path: PAGE is the page document alone (without childs),
	 * PAGE_CONTAINER the page document with its childs (attachments, child pages),
	 * ATTACHMENT an attachment, SPACE a space folder
	 */
	private ConfluenceNativePositionObject loadPathComponent(ConfluencePathComponent customitem,
			List<ConfluenceNativePositionObject> natives, GConfluenceSystem system, Map<String, Object> environment)
			throws GeboRestIntegrationException {
		ConfluenceNativePositionObject nativeObject = new ConfluenceNativePositionObject();
		switch (system.getConfluenceVersion()) {

		case CLOUD: {
			CloudConfluenceConnection connection = getCloudConnection(environment);
			CloudConfluenceContentApi contentApi = new CloudConfluenceContentApi(connection);
			switch (customitem.type) {
			case PAGE: {
				CloudConfluenceContent page = contentApi.getContent(customitem.id);
				nativeObject.setCloudConfluenceContent(page);
			}
				break;
			case PAGE_CONTAINER: {
				CloudConfluenceContent page = contentApi.getContent(customitem.id);
				nativeObject.setCloudConfluenceContentAsContainer(page);
			}
				break;
			case ATTACHMENT: {
				CloudConfluenceAttachmentApi attachmentApi = new CloudConfluenceAttachmentApi(connection);
				CloudConfluenceAttachmentItem attachent = attachmentApi.getAttachment(customitem.id);
				nativeObject.setCloudConfluenceAttachment(attachent);
			}
				break;

			case SPACE: {
				CloudConfluenceSpaceApi spaceApi = new CloudConfluenceSpaceApi(connection);
				CloudConfluenceSpacesList space = spaceApi.getSpace(customitem.id);
				if (space != null && !space.getResults().isEmpty())
					nativeObject.setCloudConfluenceSpace(space.getResults().get(0));
				else
					throw new GeboRestIntegrationException(
							"Space " + customitem.id + " does not exist in the remote system");
			}
				break;
			}
		}
			break;
		case ONPREMISE7X: {
			OnPremiseConfluenceConnection connection = getOnPremiseConnection(environment);
			OnPremiseConfluenceContentApi browser = new OnPremiseConfluenceContentApi(connection);
			OnPremiseConfluenceSpaceApi spaceApi = new OnPremiseConfluenceSpaceApi(connection);
			switch (customitem.type) {
			case PAGE: {

				OnPremiseConfluenceContent page = browser.getContent(customitem.id);
				nativeObject.setOnPremiseConfluenceContent(page);
			}
				break;
			case PAGE_CONTAINER: {
				OnPremiseConfluenceContent page = browser.getContent(customitem.id);
				nativeObject.setOnPremiseConfluenceContentAsContainer(page);
			}
				break;
			case ATTACHMENT: {
				OnPremiseConfluenceAttachmentApi attachApi = new OnPremiseConfluenceAttachmentApi(connection);
				OnPremiseConfluenceAttachmentItem attachment = attachApi.getAttachment(customitem.id);
				nativeObject.setOnPremiseConfluenceAttachment(attachment);
			}
				break;
			case SPACE: {
				OnPremiseConfluenceSpacesList space = spaceApi.getSpace(customitem.id);
				if (space != null && !space.getResults().isEmpty())
					nativeObject.setOnPremiseConfluenceSpace(space.getResults().get(0));
				else
					throw new GeboRestIntegrationException(
							"Space " + customitem.id + " does not exist in the remote system");
			}
				break;
			}
		}
			break;
		}

		return nativeObject;
	}

	@Override
	protected Map<String, Object> createEnvironment(GConfluenceSystem system) throws GeboContentHandlerSystemException {

		Map<String, Object> environment = new HashMap<String, Object>();
		environment.put(VERSION_ID, system.getConfluenceVersion());
		try {
			switch (system.getConfluenceVersion()) {
			case CLOUD: {
				environment.put(CONFLUENCE_CONNECTION, connectionFactory.getCloudConnection(system));

			}
				break;
			case ONPREMISE7X: {
				environment.put(CONFLUENCE_CONNECTION, connectionFactory.getOnPremiseConnection(system));
			}
				break;
			}
		} catch (Throwable th) {
			LOGGER.error("Cannot allocate confluence connection", th);
			throw new GeboContentHandlerSystemException(th.getMessage(), th);
		}
		return environment;
	}

	@Override
	protected ConfluenceResourceReference getResourceHandle(SearchableSystemMetaData system,
			ConfluenceNavigationCoordinates navigationPosition, List<ConfluenceNativePositionObject> nativeCoordinates,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {

		Map<String, Object> metainfos = !nativeCoordinates.isEmpty()
				? nativeCoordinates.get(nativeCoordinates.size() - 1).getResourceReferenceMetaInfos()
				: null;
		if (metainfos == null)
			throw new GeboContentHandlerSystemException("customMetaInfos not present in document reference");

		ConfluenceResourceReference obj = new ConfluenceResourceReference();
		obj.resourceType = getId(ConfluenceNativePositionObject.CONFLUENCE_RESOURCE_METAINFO, metainfos);
		obj.confluenceVersion = getId(ConfluenceNativePositionObject.CONFLUENCE_VERSION_METAINFO, metainfos);
		obj.spaceId = getId(ConfluenceNativePositionObject.CONFLUENCE_SPACE_ID_METAINFO, metainfos);
		obj.pageId = getId(ConfluenceNativePositionObject.CONFLUENCE_CONTENT_ID_METAINFO, metainfos);
		obj.attachmentTitle = getId(ConfluenceNativePositionObject.CONFLUENCE_ATTACHMENT_TITLE_METAINFO, metainfos);
		obj.parentPageId = getId(ConfluenceNativePositionObject.CONFLUENCE_CONTENT_PARENT_METAINFO, metainfos);
		obj.attachmentId = getId(ConfluenceNativePositionObject.CONFLUENCE_ATTACHMENT_ID_METAINFO, metainfos);
		obj.downloadUrl = getId(ConfluenceNativePositionObject.CONFLUENCE_DOWNLOAD_RELATIVE_URL, metainfos);
		return obj;

	}

	@Override
	protected InputStream streamResource(GConfluenceSystem system, ConfluenceResourceReference reference,
			Map<String, Object> cache) throws GeboContentHandlerSystemException {

		String resourceType = reference.resourceType;
		String pageId = reference.pageId;
		String attachmentId = reference.attachmentId;
		String attachmentTitle = reference.attachmentTitle;
		String parentPageId = reference.parentPageId;
		String downloadUrl = reference.downloadUrl;
		if (resourceType == null) {
			final String msg = "Reference=>" + reference + " has no resource type";
			LOGGER.error(msg);
			throw new GeboContentHandlerSystemException(msg);
		}
		ConfluencePathNodeType type = ConfluencePathNodeType.valueOf(resourceType);
		if (!cache.containsKey(CONFLUENCE_CONNECTION)) {

			Map<String, Object> environment = createEnvironment(system,
					IGContentsAccessErrorConsumer.defaultImplementation());
			cache.putAll(environment);
		}
		Object confluenceBrowser = null;
		switch (system.getConfluenceVersion()) {
		case CLOUD: {
			confluenceBrowser = getCloudConnection(cache);
		}
			break;
		case ONPREMISE7X: {
			confluenceBrowser = getOnPremiseConnection(cache);
		}
			break;
		}
		try {
			switch (type) {
			case PAGE_CONTAINER: {
				// no document carries this resource type: a page with its subpages is
				// streamed as a PAGE (its body). Kept harmless: an empty stream
			}
				break;
			case PAGE: {
				if (pageId == null) {
					throw new GeboContentHandlerSystemException(
							"Resource=>" + reference + " is a PAGE but has no pageId");
				}
				if (confluenceBrowser instanceof CloudConfluenceConnection) {
					CloudConfluenceConnection connection = (CloudConfluenceConnection) confluenceBrowser;
					CloudConfluenceContentApi contentApi = new CloudConfluenceContentApi(connection);
					CloudConfluenceContent content = contentApi.getContent(pageId);
					if (content.getBody() != null && content.getBody().getView() != null
							&& content.getBody().getView().getValue() != null) {
						return new ByteArrayInputStream(content.getBody().getView().getValue().getBytes());
					}
				} else if (confluenceBrowser instanceof OnPremiseConfluenceConnection) {
					OnPremiseConfluenceConnection connection = (OnPremiseConfluenceConnection) confluenceBrowser;
					OnPremiseConfluenceContentApi browser = new OnPremiseConfluenceContentApi(connection);
					OnPremiseConfluenceContent content = browser.getContent(pageId);
					if (content.getBody() != null && content.getBody().getView() != null
							&& content.getBody().getView().getValue() != null) {
						return new ByteArrayInputStream(content.getBody().getView().getValue().getBytes());
					}
				}

			}
				;
				break;
			case ATTACHMENT: {

				if (confluenceBrowser instanceof CloudConfluenceConnection) {
					CloudConfluenceConnection connection = (CloudConfluenceConnection) confluenceBrowser;
					CloudConfluenceAttachmentApi attachmentApi = new CloudConfluenceAttachmentApi(connection);
					if (downloadUrl != null) {
						return attachmentApi.getAttachmentContentByDownloadUrl(downloadUrl);
					}
					if (parentPageId == null || attachmentTitle == null) {

						throw new GeboContentHandlerSystemException("Resource=>" + reference
								+ " is an ATTACHMENT but has no parentPageId or attachmentTitle");
					}
					return attachmentApi.getAttachmentContent(parentPageId, attachmentTitle);
				} else if (confluenceBrowser instanceof OnPremiseConfluenceConnection) {
					OnPremiseConfluenceConnection connection = (OnPremiseConfluenceConnection) confluenceBrowser;
					OnPremiseConfluenceAttachmentApi attachmentApi = new OnPremiseConfluenceAttachmentApi(connection);
					if (downloadUrl != null) {
						return attachmentApi.getAttachmentContentByDownloadUrl(downloadUrl);
					}
					if (parentPageId == null || attachmentTitle == null) {

						throw new GeboContentHandlerSystemException("Resource=>" + reference
								+ " is an ATTACHMENT but has no parentPageId or attachmentTitle");
					}
					return attachmentApi.getAttachmentContent(parentPageId, attachmentTitle);
				}
			}

			}

		} catch (GeboRestIntegrationException e) {
			throw new GeboContentHandlerSystemException("Rest Confluence comunication exception", e);
		}
		LOGGER.warn("Content:" + reference.toString() + " returning nullInputStream()");
		return InputStream.nullInputStream();
	}

}