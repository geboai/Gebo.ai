/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.systems.abstraction.layer;

import ai.gebo.acl.IGAclLifecycle;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.utils.MimeTypes;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GDocumentTreeRoot;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.projects.GVirtualFilesystemProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.systems.abstraction.layer.RemoteVirtualFileSystemContentConsumingSessionParam.OperationType;
import ai.gebo.systems.abstraction.layer.RemoteVirtualFileSystemContentConsumingSessionParam.VirtualFileSystemOperation;
import ai.gebo.systems.abstraction.layer.model.AbstractNativePositionObject;
import ai.gebo.systems.abstraction.layer.model.AbstractNavigationCoordinates;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError.ContentsAccessedObjectType;

/***********************************************************************************************************************************
 * Meta implementation for a publisher that will browse the remote system and
 * navigate it while publishing
 * 
 * @param <SystemType>                       Type of the content management
 *                                           system used
 * @param <EndpointType>                     Type of the project endpoint
 * @param <ImplementativePositionObjectType> Type of the position object
 * @param <PositionsCoordinateType>          position coordinates type
 * @param <ResourceReferenceType>            resources reference type to handle
 *                                           resources streaming
 * 
 *                                           AI generated comments
 */
public abstract class GAbstractRemoteVirtualFilesystemConsumingService<SystemType extends GContentManagementSystem, EndpointType extends GVirtualFilesystemProjectEndpoint, ImplementativePositionObjectType extends AbstractNativePositionObject, PositionsCoordinateType extends AbstractNavigationCoordinates, ResourceReferenceType extends IGRemoteVirtualFilesystemResourceReference>
		implements IGRemoteVirtualFilesystemConsumingService<SystemType, EndpointType, ResourceReferenceType> {

	/**
	 * Factory for creating document references.
	 */
	protected final IGDocumentReferenceFactory documentFactory;

	/**
	 * Logger for logging purposes.
	 */
	protected final Logger LOGGER = LoggerFactory.getLogger(getClass());

	/**
	 * Constructor initializing with a document reference factory.
	 * 
	 * @param documentFactory Factory for creating document references.
	 */
	public GAbstractRemoteVirtualFilesystemConsumingService(IGDocumentReferenceFactory documentFactory) {
		this.documentFactory = documentFactory;
	}

	/**
	 * Logs an informational step in the process.
	 * 
	 * @param summary          Summary of the log.
	 * @param detail           Detailed message.
	 * @param messagesConsumer Consumer for user messages.
	 */
	protected void logInfoStep(String summary, String detail, IGUserMessagesConsumer messagesConsumer) {
		messagesConsumer.accept(GUserMessage.infoMessage(summary, detail));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug(summary);
		}
	}

	@Override
	public final void consumeAll(SystemType system, EndpointType endpoint,
			RemoteVirtualFileSystemContentConsumingSessionParam sessionParam, GVirtualFolder root,
			IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer, String messageModuleId, String messageSystemId)
			throws GeboContentHandlerSystemException {
		logInfoStep("Accessing for listing resources " + describeSystem(system), "Start accessing remote system",
				messagesConsumer);
		Map<String, Object> environment = createEnvironment(system, endpoint, errorConsumer);
		logInfoStep(
				"System accessed, starting integrating data source:"
						+ describeProjectEndpoint(system, endpoint, environment),
				"Start listing resources", messagesConsumer);
		List<VFilesystemReference> paths = new ArrayList<>();
		List<VFilesystemReference> deleted = new ArrayList<>();
		if (endpoint.getPaths() != null) {
			paths.addAll(endpoint.getPaths());
		}
		if (sessionParam != null && sessionParam.getOperations() != null) {
			for (VirtualFileSystemOperation op : sessionParam.getOperations()) {
				if (op.getOperation() == null || op.getOperation() == OperationType.ADD) {
					paths.add(op.getReference());
				} else if (op.getOperation() == OperationType.REMOVE) {
					deleted.add(op.getReference());
				}
			}
		}

		for (VFilesystemReference path : paths) {
			// a handler can record the failure of resolving a path before throwing it: it
			// is recorded once
			final int recordedBeforeResolving = errorConsumer.getErrors().size();
			boolean resolved = false;
			try {
				PositionsCoordinateType position = toNavigationPosition(path, environment);
				List<ImplementativePositionObjectType> nativeCoordinates = toNativeCoordinates(position, system,
						endpoint, root, consumer, messagesConsumer, errorConsumer, environment);
				resolved = true;
				if (nativeCoordinates != null && !nativeCoordinates.isEmpty()) {
					ImplementativePositionObjectType resource = nativeCoordinates.get(nativeCoordinates.size() - 1);
					checkNavigationAttributes(resource);
					if (resource.isFolder()) {
						logInfoStep(
								"Listing resource(s) of "
										+ describeObject(nativeCoordinates, system, endpoint, environment),
								"Listing resources", messagesConsumer);
						GVirtualFolder parentNode = createAndConsumeVirtualFolderNodes(nativeCoordinates, position,
								system, endpoint, root, consumer, messagesConsumer, errorConsumer, environment);
						consumeChilds(nativeCoordinates, position, system, endpoint, parentNode, consumer,
								messagesConsumer, errorConsumer, environment, messageModuleId, messageSystemId);
					} else if (resource.isResource()) {
						logInfoStep(
								"Listing resource  " + describeObject(nativeCoordinates, system, endpoint, environment),
								"Listing resource", messagesConsumer);
						consumeSelectedDocument(path, nativeCoordinates, position, system, endpoint, root, consumer,
								messagesConsumer, errorConsumer, environment, messageModuleId, messageSystemId);
					} else
						throw new GeboContentHandlerSystemException(
								"The node=>" + resource.toString() + " is not a resource nor a folder");
				} else {
					LOGGER.error("The path: " + path.toString() + " does not lead to a native rappresentation");
				}
			} catch (GeboContentHandlerSystemException exc) {
				LOGGER.error("Exception while managing:" + path.toString(), exc);
				if (resolved || errorConsumer.getErrors().size() == recordedBeforeResolving) {
					errorConsumer.accept(ContentsAccessError.of(exc, null, path.toString()));
				}
			} catch (Throwable th) {
				LOGGER.error("Untrappable Exception while managing:" + path.toString(), th);
				if (resolved || errorConsumer.getErrors().size() == recordedBeforeResolving) {
					errorConsumer.accept(ContentsAccessError.of(th, null, getMessagingModuleId()));
				}
			}
		}

		clearEnvironment(environment, system, endpoint);
		logInfoStep("End of listing resources through " + describeSystem(system), "End of listing phase",
				messagesConsumer);

	}

	/**
	 * Checks that the navigation and the native object agree on a node being one to
	 * open or not.
	 */
	private void checkNavigationAttributes(ImplementativePositionObjectType resource)
			throws GeboContentHandlerSystemException {
		if (resource.getPath() == null) {
			LOGGER.warn("Node=>" + resource.toString() + " does not have an associated path");
			return;
		}
		// a document with childs (a ticket, a page) is still a node to open in the
		// navigation: a folder there, a resource with childs here
		final boolean expandable = resource.isFolder() || resource.isResourceWithChilds();
		if (resource.getPath().folder != expandable) {
			String msg = "Node=>" + resource.toString()
					+ " folder attributes differs from navigation to native implementation ";
			LOGGER.error(msg);
			throw new GeboContentHandlerSystemException(msg);
		}
		if (resource.getPath().folder && resource.isResource() && !resource.isResourceWithChilds()) {
			String msg = "Node=>" + resource.toString()
					+ " reported to be a folder in navigation but is a resource in implementative object ";
			LOGGER.error(msg);
			throw new GeboContentHandlerSystemException(msg);
		}
	}

	/**
	 * Consumes the document a path selects: the folders above it, the document, and
	 * its childs when it has some.
	 *
	 * @param path              the path that selects the document
	 * @param nativeCoordinates the native objects of the path, the document last
	 */
	private void consumeSelectedDocument(VFilesystemReference path,
			List<ImplementativePositionObjectType> nativeCoordinates, PositionsCoordinateType position,
			SystemType system, EndpointType endpoint, GVirtualFolder root, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			Map<String, Object> environment, String messageModuleId, String messageSystemId)
			throws GeboContentHandlerSystemException {
		final List<ImplementativePositionObjectType> previusFolderCoordinates = nativeCoordinates.subList(0,
				nativeCoordinates.size() - 1);
		final ImplementativePositionObjectType resource = nativeCoordinates.get(nativeCoordinates.size() - 1);
		// the ancestors after the last folder are documents with childs (the ticket
		// holding a selected attachment): they are not folders, the resource lives in
		// the same folder as they do
		int firstDocumentAncestor = 0;
		while (firstDocumentAncestor < previusFolderCoordinates.size()
				&& !previusFolderCoordinates.get(firstDocumentAncestor).isResource()) {
			firstDocumentAncestor++;
		}
		GVirtualFolder parentNode = createAndConsumeVirtualFolderNodes(
				previusFolderCoordinates.subList(0, firstDocumentAncestor), position, system, endpoint, root, consumer,
				messagesConsumer, errorConsumer, environment);
		GDocumentReference singleReference = createDocumentReference(previusFolderCoordinates, resource, system,
				endpoint, parentNode, consumer, messagesConsumer, errorConsumer, environment, messageModuleId,
				messageSystemId);
		singleReference.setHasChilds(resource.isResourceWithChilds());
		if (resource.isResourceWithChilds()) {
			singleReference.setTreeRoot(new GDocumentTreeRoot(singleReference.getCode(), path));
		}
		if (firstDocumentAncestor < previusFolderCoordinates.size()) {
			// the parent document is built only to know its code and ACL: it is not
			// consumed, the selection holds the child only
			final int parentIndex = previusFolderCoordinates.size() - 1;
			GDocumentReference parentDocument = createDocumentReference(previusFolderCoordinates.subList(0, parentIndex),
					previusFolderCoordinates.get(parentIndex), system, endpoint, parentNode, consumer, messagesConsumer,
					errorConsumer, environment, messageModuleId, messageSystemId);
			singleReference.setParentDocumentCode(parentDocument.getCode());
			inheritParentDocumentAcl(singleReference, resource, parentDocument, parentNode);
		}
		final List<RemoteZipFiles.Entry> zipped = zippedIn(singleReference, system, endpoint, messagesConsumer,
				errorConsumer, environment);
		if (!zipped.isEmpty()) {
			singleReference.setHasChilds(true);
			singleReference.setTreeRoot(new GDocumentTreeRoot(singleReference.getCode(), path));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Document reference generated=>" + singleReference.getCode() + " hasChilds="
					+ singleReference.getHasChilds());
		}
		consumer.accept(singleReference);
		consumeZipped(singleReference, zipped, endpoint, parentNode, consumer, messageModuleId, messageSystemId);
		if (resource.isResourceWithChilds()) {
			consumeDocumentChilds(previusFolderCoordinates, resource, system, endpoint, singleReference, parentNode,
					consumer, messagesConsumer, errorConsumer, environment, messageModuleId, messageSystemId);
		}
	}

	/**
	 * Tells, in the environment of a reading, that one tree is read: the childs that
	 * are the root of a tree of their own are left out.
	 */
	private static final String READING_ONE_TREE = "READING-ONE-DOCUMENT-TREE";

	/**
	 * Whether one tree of documents is being read: a child that has childs itself (a
	 * ticket under the ticket, a page under the page) is not consumed, so a handler
	 * that lists such childs with calls of their own can spare them.
	 */
	protected static boolean isReadingOneTree(Map<String, Object> environment) {
		return environment != null && Boolean.TRUE.equals(environment.get(READING_ONE_TREE));
	}

	@Override
	public final void consumeDocumentTree(SystemType system, EndpointType endpoint, VFilesystemReference path,
			GVirtualFolder root, IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer, String messageModuleId, String messageSystemId)
			throws GeboContentHandlerSystemException {
		final Map<String, Object> environment = createEnvironment(system, endpoint, errorConsumer);
		try {
			environment.put(READING_ONE_TREE, Boolean.TRUE);
			final PositionsCoordinateType position = toNavigationPosition(path, environment);
			final List<ImplementativePositionObjectType> nativeCoordinates = toNativeCoordinates(position, system,
					endpoint, root, consumer, messagesConsumer, errorConsumer, environment);
			if (nativeCoordinates == null || nativeCoordinates.isEmpty()
					|| nativeCoordinates.stream().anyMatch(Objects::isNull)) {
				LOGGER.info("The document at " + path + " is no more in " + describeSystem(system));
				return;
			}
			final ImplementativePositionObjectType resource = nativeCoordinates.get(nativeCoordinates.size() - 1);
			checkNavigationAttributes(resource);
			if (!resource.isResource()) {
				throw new GeboContentHandlerSystemException("The node=>" + resource.toString() + " is not a document");
			}
			consumeSelectedDocument(path, nativeCoordinates, position, system, endpoint, root, consumer,
					messagesConsumer, errorConsumer, environment, messageModuleId, messageSystemId);
		} finally {
			clearEnvironment(environment, system, endpoint);
		}
	}

	/**
	 * The root of the tree a document with childs opens: the document itself, where
	 * its coordinates are. A handler whose coordinates cannot be made a path leaves
	 * the root without its position: its tree cannot be read again.
	 */
	private GDocumentTreeRoot treeRootAt(GDocumentReference document,
			List<ImplementativePositionObjectType> coordinates, Map<String, Object> environment) {
		VFilesystemReference path = null;
		try {
			final PositionsCoordinateType position = getPositionCoordinate(coordinates, environment);
			final List<PathInfo> steps = position != null ? position.getBrowsingSteps() : null;
			if (position != null && position.getRoot() != null && steps != null && !steps.isEmpty()) {
				path = new VFilesystemReference();
				path.root = position.getRoot();
				path.path = steps.get(steps.size() - 1);
			}
		} catch (GeboContentHandlerSystemException | RuntimeException e) {
			LOGGER.warn("No position for the document " + document.getCode() + ": its tree cannot be read again", e);
		}
		return new GDocumentTreeRoot(document.getCode(), path);
	}

	/***************************************
	 * Creates and consumes a specific documentReference from native parent and
	 * resource references and all system parameters, the documentReference must be
	 * with detailed meta infos and urls etc. to let the driver reconstruct how to
	 * stream contents from it
	 * 
	 * @param previusFolderCoordinates List of previous folder coordinates
	 * @param resource                 The current resource
	 * @param system                   The current system
	 * @param endpoint                 The endpoint being used
	 * @param root                     The root virtual folder
	 * @param consumer                 The content consumer
	 * @param messagesConsumer         The user messages consumer
	 * @param errorConsumer            Consumer for access errors
	 * @param environment              The operating environment
	 * @param messageModuleId          TODO
	 * @param messageSystemId          TODO
	 * @return A GDocumentReference representing the built document reference, not
	 *         yet consumed
	 */
	// Builds the document reference and returns it WITHOUT consuming it - the
	// caller
	// now does consumer.accept(). Split out of the former
	// createAndConsumeDocumentReference so a subclass can override this, enrich the
	// returned reference (e.g. set ACL aliases transcoded from the remote object)
	// and
	// return it, before the parent hands it to the consumer. Folders already worked
	// this way (createVirtualFolder returns, the caller accepts); this makes
	// documents symmetric. Contract: must return a non-null reference (as it always
	// has) - a null would make the caller skip the consume.
	protected GDocumentReference createDocumentReference(
			List<ImplementativePositionObjectType> previusFolderCoordinates, ImplementativePositionObjectType resource,
			SystemType system, EndpointType endpoint, GVirtualFolder root, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			Map<String, Object> environment, String messageModuleId, String messageSystemId)
			throws GeboContentHandlerSystemException {
		GVirtualFolder spaceFolder = root;
		GProjectEndpoint projectEndpoint = endpoint;
		String code = resource.getDocumentCode();
		String name = resource.getDocumentName();
		String contentType = resource.getResourceContentType();
		String url = resource.getUrl();
		Date modificationTimestamp = resource.getResourceModificationTime();
		HashMap<String, Object> meta = resource.getResourceReferenceMetaInfos();
		Long size = resource.getResourceFileSize();

		GDocumentReference dr = this.documentFactory.createWebDocumentReference(spaceFolder, projectEndpoint, code,
				name, contentType, url, modificationTimestamp, meta, messageModuleId, messageSystemId);
		dr.setFileSize(size);
		return dr;
	}

	/**
	 * Inner class that points to a native coordinate.
	 */
	protected class NativeCoordinatePointer {
		/**
		 * Constructor.
		 */
		public NativeCoordinatePointer() {

		}

		/**
		 * List of parent coordinates.
		 */
		public List<ImplementativePositionObjectType> parentCoordinates = null;

		/**
		 * Child coordinate.
		 */
		public ImplementativePositionObjectType child = null;
	}

	/******************************************************************************
	 * Does a recursive listing and consume of all a virtual folder content in the
	 * native system
	 * 
	 * @param nativeCoordinates List of native position coordinates
	 * @param position          Current navigation coordinates position
	 * @param system            Current system
	 * @param endpoint          Current endpoint
	 * @param parentNode        Parent node in the virtual filesystem
	 * @param consumer          Content consumer
	 * @param messagesConsumer  User messages consumer
	 * @param errorConsumer     Consumer for access errors
	 * @param environment       Operating environment
	 * @param messageModuleId   TODO
	 * @param messageSystemId   TODO
	 */
	protected final void consumeChilds(List<ImplementativePositionObjectType> nativeCoordinates,
			PositionsCoordinateType position, SystemType system, EndpointType endpoint, GVirtualFolder parentNode,
			IGContentConsumer consumer, IGUserMessagesConsumer messagesConsumer,
			IGContentsAccessErrorConsumer errorConsumer, Map<String, Object> environment, String messageModuleId,
			String messageSystemId) throws GeboContentHandlerSystemException {
		List<NativeCoordinatePointer> childs = null;
		try {
			childs = this.retrieveChilds(nativeCoordinates, position, system, endpoint, messagesConsumer, environment);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Retrieved => " + (childs != null ? childs.size() : 0) + " childs");
			}
		} catch (Throwable th) {
			String msg = "Problem accessing remote system for "
					+ describeProjectEndpoint(system, endpoint, environment);
			LOGGER.error(msg, th);
			// the error consumer tells it to whoever follows the job
			errorConsumer.accept(ContentsAccessError.of(th, ContentsAccessedObjectType.FOLDER, position.toString()));
			return;
		}
		if (childs != null) {
			for (NativeCoordinatePointer nativeCoordinatePointer : childs) {
				List<ImplementativePositionObjectType> completeCoordinates = new ArrayList<ImplementativePositionObjectType>(
						nativeCoordinatePointer.parentCoordinates);
				completeCoordinates.add(nativeCoordinatePointer.child);
				childrenMapsEnrich(completeCoordinates);
				if (nativeCoordinatePointer.child.isResource()) {
					GDocumentReference docreference = createDocumentReference(nativeCoordinatePointer.parentCoordinates,
							nativeCoordinatePointer.child, system, endpoint, parentNode, consumer, messagesConsumer,
							errorConsumer, environment, messageModuleId, messageSystemId);
					// createDocumentReference never returns null (its contract)
					docreference.setHasChilds(nativeCoordinatePointer.child.isResourceWithChilds());
					final List<RemoteZipFiles.Entry> zipped = zippedIn(docreference, system, endpoint, messagesConsumer,
							errorConsumer, environment);
					if (!zipped.isEmpty()) {
						docreference.setHasChilds(true);
					}
					if (docreference.getHasChilds()) {
						docreference.setTreeRoot(treeRootAt(docreference, completeCoordinates, environment));
					}
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Document reference generated=>" + docreference.getCode() + " hasChilds="
								+ docreference.getHasChilds());
					}
					consumer.accept(docreference);
					consumeZipped(docreference, zipped, endpoint, parentNode, consumer, messageModuleId,
							messageSystemId);
					if (nativeCoordinatePointer.child.isResourceWithChilds()) {
						consumeDocumentChilds(nativeCoordinatePointer.parentCoordinates, nativeCoordinatePointer.child,
								system, endpoint, docreference, parentNode, consumer, messagesConsumer, errorConsumer,
								environment, messageModuleId, messageSystemId);
					}
				} else if (nativeCoordinatePointer.child.isFolder()) {
					GVirtualFolder childFolder = createVirtualFolder(nativeCoordinatePointer.child, parentNode, system,
							endpoint);
					consumer.accept(childFolder);
					if (LOGGER.isDebugEnabled() && childFolder != null) {
						final String msg = "VFolder reference generated=>" + childFolder.getCode();
						LOGGER.debug(msg);
					}
					PositionsCoordinateType childPosition = getPositionCoordinate(completeCoordinates, environment);
					consumeChilds(completeCoordinates, childPosition, system, endpoint, childFolder, consumer,
							messagesConsumer, errorConsumer, environment, messageModuleId, messageSystemId);
				} else {
					final String msg = "The node=>" + nativeCoordinatePointer.child.toString()
							+ " is not a resource nor a folder";
					ContentsAccessError error = new ContentsAccessError();
					error.setMsg(msg);
					errorConsumer.accept(error);
					throw new GeboContentHandlerSystemException(msg);
				}
			}
		}
	}

	/*****************************************************************************************************************************************************
	 * Recursively lists and consumes the child documents of a document that has
	 * childs (see {@link AbstractNativePositionObject#isResourceWithChilds()}). The
	 * childs are consumed in the same virtual folder as their parent document, the
	 * hierarchy is carried by {@link GDocumentReference#getParentDocumentCode()}.
	 * A child that has childs itself is consumed by recursion.
	 *
	 * @param parentCoordinates the native coordinates of the parent document's
	 *                          ancestors, the parent document excluded
	 * @param document          the native object of the parent document
	 * @param parentDocument    the parent document reference, already consumed
	 * @param parentNode        the virtual folder holding the parent document and
	 *                          its childs
	 */
	protected void consumeDocumentChilds(List<ImplementativePositionObjectType> parentCoordinates,
			ImplementativePositionObjectType document, SystemType system, EndpointType endpoint,
			GDocumentReference parentDocument, GVirtualFolder parentNode, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			Map<String, Object> environment, String messageModuleId, String messageSystemId)
			throws GeboContentHandlerSystemException {
		// the handler lists the childs of the document that ends the coordinates
		final List<ImplementativePositionObjectType> documentCoordinates = new ArrayList<ImplementativePositionObjectType>(
				parentCoordinates);
		documentCoordinates.add(document);
		List<NativeCoordinatePointer> childs = null;
		try {
			childs = retrieveDocumentChilds(documentCoordinates, system, endpoint, messagesConsumer, environment);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Retrieved => " + (childs != null ? childs.size() : 0) + " childs of document "
						+ parentDocument.getCode());
			}
		} catch (Throwable th) {
			String msg = "Problem accessing remote system for the childs of document " + parentDocument.getCode()
					+ " in " + describeProjectEndpoint(system, endpoint, environment);
			LOGGER.error(msg, th);
			// the error consumer tells it to whoever follows the job
			errorConsumer.accept(
					ContentsAccessError.of(th, ContentsAccessedObjectType.RESOURCE, parentDocument.getCode()));
			return;
		}
		if (childs != null) {
			for (NativeCoordinatePointer nativeCoordinatePointer : childs) {
				if (nativeCoordinatePointer.child.isResourceWithChilds() && isReadingOneTree(environment)) {
					// the root of a tree of its own
					continue;
				}
				List<ImplementativePositionObjectType> completeCoordinates = new ArrayList<ImplementativePositionObjectType>(
						nativeCoordinatePointer.parentCoordinates);
				completeCoordinates.add(nativeCoordinatePointer.child);
				childrenMapsEnrich(completeCoordinates);
				if (nativeCoordinatePointer.child.isResource()) {
					GDocumentReference docreference = createDocumentReference(nativeCoordinatePointer.parentCoordinates,
							nativeCoordinatePointer.child, system, endpoint, parentNode, consumer, messagesConsumer,
							errorConsumer, environment, messageModuleId, messageSystemId);
					// createDocumentReference never returns null (its contract)
					docreference.setHasChilds(nativeCoordinatePointer.child.isResourceWithChilds());
					docreference.setTreeRoot(nativeCoordinatePointer.child.isResourceWithChilds()
							? treeRootAt(docreference, completeCoordinates, environment)
							: parentDocument.getTreeRoot());
					// every child, with or without childs of its own, points to its parent
					docreference.setParentDocumentCode(parentDocument.getCode());
					inheritParentDocumentAcl(docreference, nativeCoordinatePointer.child, parentDocument, parentNode);
					final List<RemoteZipFiles.Entry> zipped = zippedIn(docreference, system, endpoint, messagesConsumer,
							errorConsumer, environment);
					if (!zipped.isEmpty()) {
						docreference.setHasChilds(true);
					}
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Child document reference generated=>" + docreference.getCode() + " parent="
								+ parentDocument.getCode() + " hasChilds=" + docreference.getHasChilds());
					}
					consumer.accept(docreference);
					consumeZipped(docreference, zipped, endpoint, parentNode, consumer, messageModuleId,
							messageSystemId);
					if (nativeCoordinatePointer.child.isResourceWithChilds()) {
						consumeDocumentChilds(nativeCoordinatePointer.parentCoordinates, nativeCoordinatePointer.child,
								system, endpoint, docreference, parentNode, consumer, messagesConsumer, errorConsumer,
								environment, messageModuleId, messageSystemId);
					}
				} else if (nativeCoordinatePointer.child.isFolder()) {
					LOGGER.warn("A virtual folder cannot be a child of a document: node=>"
							+ nativeCoordinatePointer.child.toString() + " skipped, parent document="
							+ parentDocument.getCode());
				} else {
					final String msg = "The node=>" + nativeCoordinatePointer.child.toString()
							+ " is not a resource nor a folder";
					ContentsAccessError error = new ContentsAccessError();
					error.setMsg(msg);
					errorConsumer.accept(error);
					throw new GeboContentHandlerSystemException(msg);
				}
			}
		}
	}

	/** The files of the zips met lately, by the zip as it was: an unchanged one is not taken again at each reading. */
	private final ZipListings zipListings = new ZipListings();

	private static final class ZipListings extends LinkedHashMap<String, List<RemoteZipFiles.Entry>> {
		private static final long serialVersionUID = 1L;
		private static final int MAX_FILES = 200_000;
		private int files = 0;

		ZipListings() {
			super(16, 0.75f, true);
		}

		synchronized List<RemoteZipFiles.Entry> of(String version) {
			return version != null ? get(version) : null;
		}

		synchronized void keep(String version, List<RemoteZipFiles.Entry> entries) {
			if (version == null || put(version, entries) != null) {
				return;
			}
			// a zip with nothing to read takes its place as well
			files += entries.size() + 1;
			final Iterator<List<RemoteZipFiles.Entry>> eldest = values().iterator();
			while (files > MAX_FILES && eldest.hasNext()) {
				files -= eldest.next().size() + 1;
				eldest.remove();
			}
		}
	}

	/**
	 * The files of a document that is a zip, when the data source opens them
	 * ({@link GProjectEndpoint#getOpenZips()}); empty for any other document, and for
	 * a zip that cannot be opened, which is read as the one file it is. A zip the
	 * source does not give is an error of the reading: what was in it is not gone.
	 */
	private List<RemoteZipFiles.Entry> zippedIn(GDocumentReference document, SystemType system, EndpointType endpoint,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			Map<String, Object> environment) {
		if (!Boolean.TRUE.equals(endpoint.getOpenZips()) || !RemoteZipFiles.isZip(document)) {
			return List.of();
		}
		final String version = RemoteZipFiles.versionOf(document.getCode(), document.getModificationDate());
		final List<RemoteZipFiles.Entry> known = zipListings.of(version);
		if (known != null) {
			return known;
		}
		try {
			if (document.getFileSize() != null && document.getFileSize() > RemoteZipFiles.LARGEST_BYTES) {
				throw RemoteZipFiles.tooLarge();
			}
			final List<RemoteZipFiles.Entry> entries = RemoteZipFiles.entriesOf(version, () -> {
				final ResourceReferenceType handle = getResourceHandle(system, endpoint, document, environment);
				return handle != null ? streamResource(system, endpoint, handle, environment) : null;
			});
			zipListings.keep(version, entries);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The zip " + document.getCode() + " holds " + entries.size() + " files");
			}
			return entries;
		} catch (RemoteZipFiles.NotOpenedException notAZip) {
			LOGGER.warn("The zip " + document.getCode() + " is kept as one document. " + notAZip.getMessage());
			messagesConsumer.accept(GUserMessage.warnMessage("Zip file not opened: " + document.getName(),
					"It is kept as one document. " + notAZip.getMessage()));
			zipListings.keep(version, List.of());
			return List.of();
		} catch (IOException | GeboContentHandlerSystemException | RuntimeException notRead) {
			LOGGER.error("The zip " + document.getCode() + " could not be read from its source", notRead);
			errorConsumer.accept(
					ContentsAccessError.of(notRead, ContentsAccessedObjectType.RESOURCE, document.getCode()));
			return List.of();
		}
	}

	/**
	 * Consumes the files of a zip, childs of it: each keeps what finds the zip in the
	 * source, and its own path in the zip
	 * ({@link GDocumentReference#getArchiveInternalPath()}), which is how its content
	 * is streamed. They change when the zip does, and who may read the zip reads them.
	 */
	private void consumeZipped(GDocumentReference zip, List<RemoteZipFiles.Entry> entries, EndpointType endpoint,
			GVirtualFolder folder, IGContentConsumer consumer, String messageModuleId, String messageSystemId)
			throws GeboContentHandlerSystemException {
		for (RemoteZipFiles.Entry entry : entries) {
			final String name = zippedName(entry.path());
			final GDocumentReference file = documentFactory.createWebDocumentReference(folder, endpoint, name, name,
					zippedContentType(name), zip.getUri(), zip.getModificationDate(),
					new HashMap<String, Object>(zip.getCustomMetaInfos() != null ? zip.getCustomMetaInfos() : Map.of()),
					messageModuleId, messageSystemId);
			file.setCode(zip.getCode() + "#" + entry.path());
			file.setRelativePath(zip.getRelativePath() + "/" + name);
			file.setFileSize(entry.size() >= 0 ? Long.valueOf(entry.size()) : null);
			file.setAuthor(zip.getAuthor());
			file.setArchiveInternalPath(entry.path());
			file.setParentDocumentCode(zip.getCode());
			file.setHasChilds(false);
			file.setTreeRoot(zip.getTreeRoot());
			if (zip.getAclAliases() != null) {
				file.setAclAliases(new ArrayList<Integer>(zip.getAclAliases()));
			}
			consumer.accept(file);
		}
	}

	/** The name of a file of a zip: its path in it, as the files of two of its folders may be named the same. */
	static String zippedName(String path) {
		final List<String> steps = new ArrayList<String>();
		for (String step : path.split("[/\\\\]+")) {
			final String clean = step.replaceAll("\\p{Cntrl}", "").strip();
			if (!clean.isEmpty() && !clean.equals(".") && !clean.equals("..")) {
				steps.add(clean);
			}
		}
		return steps.isEmpty() ? "file" : String.join("/", steps);
	}

	/** The content type the name of a file tells; null when it tells none. */
	private static String zippedContentType(String name) {
		String type = null;
		try {
			type = Files.probeContentType(Path.of(name));
		} catch (IOException | RuntimeException unknown) {
			// told by the extension, when it is
		}
		final int dot = name.lastIndexOf('.');
		return type != null || dot < 0 ? type : MimeTypes.lookupMimeType(name.substring(dot + 1));
	}

	/*****************************************************************************************************************************************************
	 * Retrieves the childs of a document that has childs, given its native
	 * coordinates
	 *
	 * @param documentCoordinates the native coordinates of the document, its last
	 *                            element is the document whose childs are listed;
	 *                            each returned pointer's parentCoordinates should be
	 *                            these coordinates, so that the document's meta
	 *                            infos are inherited by its childs
	 * @param system
	 * @param endpoint
	 * @param messagesConsumer
	 * @param environment
	 * @return the childs, resources (with or without childs of their own); a folder
	 *         is skipped. By default none: a handler whose native objects answer
	 *         true to {@link AbstractNativePositionObject#isResourceWithChilds()}
	 *         overrides it.
	 */
	protected List<GAbstractRemoteVirtualFilesystemConsumingService<SystemType, EndpointType, ImplementativePositionObjectType, PositionsCoordinateType, ResourceReferenceType>.NativeCoordinatePointer> retrieveDocumentChilds(
			List<ImplementativePositionObjectType> documentCoordinates, SystemType system, EndpointType endpoint,
			IGUserMessagesConsumer messagesConsumer, Map<String, Object> environment)
			throws GeboContentHandlerSystemException {
		LOGGER.warn("The document " + lastNode(documentCoordinates)
				+ " has childs but this handler does not list the childs of a document");
		return new ArrayList<NativeCoordinatePointer>();
	}

	/**
	 * A child document with no ACL read by the connector takes its parent
	 * document's, not the folder's: the factory gave it the folder's, and a
	 * ticket's attachments and notes share the ticket's ACL. An ACL the connector
	 * set on the child (on its native object, or in an override of
	 * createDocumentReference) is kept.
	 */
	protected void inheritParentDocumentAcl(GDocumentReference child, ImplementativePositionObjectType childNode,
			GDocumentReference parentDocument, GVirtualFolder folder) {
		final boolean own = childNode.getAclAliases() != null && !childNode.getAclAliases().isEmpty();
		final boolean fromFolder = IGAclLifecycle.sameAcl(child.getAclAliases(),
				folder != null ? folder.getAclAliases() : null);
		if (!own && fromFolder && parentDocument.getAclAliases() != null
				&& !parentDocument.getAclAliases().isEmpty()) {
			child.setAclAliases(new ArrayList<Integer>(parentDocument.getAclAliases()));
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Document " + child.getCode() + " ACL "
					+ (own ? "set by the connector" : "taken from its parent") + ": " + child.getAclAliases());
		}
	}

	/********************************************************************
	 * Translates from native position coordinates to an intermediate one used for
	 * UI navigation
	 * 
	 * @param childCoordinates List of child coordinates in native format
	 * @param environment      TODO
	 * @return PositionsCoordinateType result of the translation
	 * @throws GeboContentHandlerSystemException If a coordinate cannot be
	 *                                           translated
	 */
	protected abstract PositionsCoordinateType getPositionCoordinate(
			List<ImplementativePositionObjectType> childCoordinates, Map<String, Object> environment)
			throws GeboContentHandlerSystemException;

	/********************************************************************************************************************
	 * Retrieve the list of childs of a specific native navigation coordinates
	 * position
	 * 
	 * @param nativeCoordinates List of native coordinates
	 * @param position          PositionsCoordinateType
	 * @param system            SystemType
	 * @param endpoint          EndpointType
	 * @param messagesConsumer  IGUserMessagesConsumer
	 * @param environment       Operating environment map
	 * @return List of NativeCoordinatePointer for each child
	 * @throws GeboContentHandlerSystemException If an error occurs during retrieval
	 */
	protected abstract List<NativeCoordinatePointer> retrieveChilds(
			List<ImplementativePositionObjectType> nativeCoordinates, PositionsCoordinateType position,
			SystemType system, EndpointType endpoint, IGUserMessagesConsumer messagesConsumer,
			Map<String, Object> environment) throws GeboContentHandlerSystemException;

	/***********************************************************************************************
	 * When all nativeCoordinates indicate a virtual path folder in the native
	 * system it creates all intermediate virtual filesystem node contents and
	 * consume them with all detailed meta infos
	 * 
	 * @param nativeCoordinates List of native coordinates
	 * @param position          Position of the navigation
	 * @param system            Content management system
	 * @param endpoint          Project endpoint
	 * @param root              Root virtual folder
	 * @param consumer          Content consumer
	 * @param messagesConsumer  User messages consumer
	 * @param errorConsumer     Consumer for access errors
	 * @param environment       Operational environment
	 * @return GVirtualFolder representing the created nodes
	 */
	protected GVirtualFolder createAndConsumeVirtualFolderNodes(
			List<ImplementativePositionObjectType> nativeCoordinates, PositionsCoordinateType position,
			SystemType system, EndpointType endpoint, GVirtualFolder root, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {
		GVirtualFolder currentFolder = root;
		for (ImplementativePositionObjectType positionObject : nativeCoordinates) {
			currentFolder = createVirtualFolder(positionObject, currentFolder, system, endpoint);
			consumer.accept(currentFolder);
		}
		return currentFolder;
	}

	/*****************************************************************************************************
	 * Creates a virtual folder representing an implementative node of the
	 * navigation
	 * 
	 * @param node     Native position object
	 * @param root     Root virtual folder
	 * @param system   Content management system
	 * @param endpoint Endpoint used
	 * @return GVirtualFolder representing the virtual folder
	 */
	protected GVirtualFolder createVirtualFolder(ImplementativePositionObjectType node, GVirtualFolder parent,
			SystemType system, EndpointType endpoint) {
		String code = node.getCode();
		String name = node.getName();
		String url = node.getUrl();
		GVirtualFolder child = createChildItem(parent, endpoint, code, name, name, url,
				node.getResourceReferenceMetaInfos());
		// the entries the connector read on the source system are the folder's own ACL;
		// without them it keeps the one taken from its parent folder
		final boolean own = node.getAclAliases() != null && !node.getAclAliases().isEmpty();
		if (own) {
			child.setAclAliases(node.getAclAliases());
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Folder " + child.getCode() + " ACL "
					+ (own ? "set by the connector" : "taken from its parent") + ": " + child.getAclAliases());
		}
		return child;
	}

	/*************************************************************************
	 * Does a reconstruction from native coordinates metainfos in term of native
	 * objects reconstructed from "position" encoded navigation steps informations
	 * 
	 * @param position         Positions coordinate type
	 * @param system           Content management system used
	 * @param endpoint         Project endpoint
	 * @param root             Root virtual folder
	 * @param consumer         Content consumer
	 * @param messagesConsumer User messages consumer
	 * @param errorConsumer    Consumer for access errors
	 * @param environment      Operational environment
	 * @return List of ImplementativePositionObjectType representing native
	 *         coordinates
	 */
	protected abstract List<ImplementativePositionObjectType> toNativeCoordinates(PositionsCoordinateType position,
			SystemType system, EndpointType endpoint, GVirtualFolder root, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			Map<String, Object> environment) throws GeboContentHandlerSystemException;

	/********************************************************************************************************************
	 * Returning implementative specific path components for a logic position
	 * 
	 * @param position
	 * @param system
	 * @param environment
	 * @return
	 * @throws GeboContentHandlerSystemException
	 */
	protected abstract List<ImplementativePositionObjectType> toResourcesNativeCoordinates(
			PositionsCoordinateType position, SystemType system, Map<String, Object> environment)
			throws GeboContentHandlerSystemException;

	/****************************************************************************************************************
	 * Creates a runtime environment map that binds all required
	 * connections/resources required for the following interactions with the remote
	 * native system, the returned map will be available for all subsequent business
	 * methods.
	 * 
	 * @param system        Content management system
	 * @param endpoint      Project endpoint
	 * @param errorConsumer Consumer for access errors
	 * @return Map if string and object representing the environment context
	 */
	protected abstract Map<String, Object> createEnvironment(SystemType system, EndpointType endpoint,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException;

	/******************
	 * Creates a runtime environment map that binds all required
	 * connections/resources required for the following interactions with the remote
	 * native system, the returned map will be available for all subsequent business
	 * methods.
	 * 
	 * @param system
	 * @return
	 * @throws GeboContentHandlerSystemException
	 */
	protected abstract Map<String, Object> createEnvironment(SystemType system)
			throws GeboContentHandlerSystemException;

	/******************************************************************************************************************
	 * Releases eventually allocated resources
	 * 
	 * @param environment Map containing environment variables
	 * @param system      Content management system
	 * @param endpoint    Project endpoint
	 */
	protected abstract void clearEnvironment(Map<String, Object> environment, SystemType system, EndpointType endpoint)
			throws GeboContentHandlerSystemException;

	/*******************************************************
	 * Transforms a memorized VFilesystemReference to a root with navigation steps
	 * navigation coordinates infos
	 * 
	 * @param path        Filesystem reference path
	 * @param environment TODO
	 * @return PositionsCoordinateType representing navigation coordinates
	 */
	protected abstract PositionsCoordinateType toNavigationPosition(VFilesystemReference path,
			Map<String, Object> environment) throws GeboContentHandlerSystemException;

	/******************************************************************************************************************
	 * Utility method to create a child virtual folder
	 * 
	 * @param parent    Parent virtual folder
	 * @param endpoint  Project endpoint reference
	 * @param codePart  Code part for child item
	 * @param name      Name of the child item
	 * @param urlPart   URL part for the child item
	 * @param webUrl    Web URL for the child item
	 * @param customMap Map containing custom metadata
	 * @return GVirtualFolder representing the child item
	 */
	protected GVirtualFolder createChildItem(GVirtualFolder parent, EndpointType endpoint, String codePart, String name,
			String urlPart, String webUrl, Map<String, Object> customMap) {
		GVirtualFolder childItem = new GVirtualFolder();
		childItem.setCode(parent.getCode() + "/" + codePart);
		childItem.setDescription(name);
		childItem.setRootKnowledgebaseCode(parent.getRootKnowledgebaseCode());
		childItem.setParentProjectCode(parent.getParentProjectCode());
		childItem.setParentVirtualFolderCode(parent.getCode());
		childItem.setName(name);
		childItem.setRelativePath((parent.getRelativePath() != null ? (parent.getRelativePath() + "/") : "") + urlPart);
		childItem.setProjectEndpointReference(GObjectRef.of(endpoint));
		childItem.setMessagingModuleId(getMessagingModuleId());
		childItem.setUri(webUrl);
		childItem.setCustomMetaInfos(customMap != null ? customMap : new HashMap<String, Object>());
		// a folder with no ACL of its own takes its parent folder's
		IGAclLifecycle.inherit(childItem, parent);
		return childItem;

	}

	/***************************************************************************************************************
	 * Provides a user understandable description of a virtual folder or a resource
	 * remote node while trying to accessing it or listing it
	 * 
	 * @param references  List of implementative position objects
	 * @param system      The content management system
	 * @param endpoint    The project endpoint
	 * @param environment Environment context map
	 * @return String description of the remote object
	 */
	protected abstract String describeObject(List<ImplementativePositionObjectType> references, SystemType system,
			EndpointType endpoint, Map<String, Object> environment);

	/**************************************************************************************************************
	 * Provides a user understandable description of the system before accessing it
	 * or trying to do so
	 * 
	 * @param system Content management system
	 * @return String description of the system
	 */
	protected abstract String describeSystem(SystemType system);

	/********************************************************************************************
	 * Provides a user understandable description of the endpoint before accessing
	 * it or trying to do so
	 * 
	 * @param system      Content management system
	 * @param endpoint    Project endpoint
	 * @param environment Map with environment context
	 * @return String description of the project endpoint
	 */
	protected abstract String describeProjectEndpoint(SystemType system, EndpointType endpoint,
			Map<String, Object> environment);

	/**
	 * Retrieves the last node from a list of references.
	 * 
	 * @param references List of implementative position objects
	 * @return Last ImplementativePositionObjectType in the list
	 */
	protected ImplementativePositionObjectType lastNode(List<ImplementativePositionObjectType> references) {

		return references.get(references.size() - 1);
	}

	/**************************************************************************************************
	 * Goes thru the full path and adds missing parent item meta maps item in the
	 * following child
	 * 
	 * @param nativePath List of native position objects
	 */
	protected void childrenMapsEnrich(List<ImplementativePositionObjectType> nativePath) {
		Map<String, Object> inheritedAttributes = new HashMap<String, Object>();
		HashMap<String, Object> actualMap = null;
		for (ImplementativePositionObjectType implementativePositionObjectType : nativePath) {
			actualMap = implementativePositionObjectType.getResourceReferenceMetaInfos();
			if (actualMap != null && !actualMap.isEmpty()) {
				if (inheritedAttributes.isEmpty()) {
					// if inherited attributes are empty than fill with present map and no
					// modification to this II map
					inheritedAttributes.putAll(actualMap);
				} else {
					// copy inherited attributes not existing in the actual map in the actual map
					Set<String> keys = inheritedAttributes.keySet();
					for (String key : keys) {
						if (!actualMap.containsKey(key)) {
							Object value = inheritedAttributes.get(key);
							if (value != null) {
								actualMap.put(key, value);
							}
						}
					}
					// override inherited attributes for next steps with actual map values
					inheritedAttributes.putAll(actualMap);
				}
			}
		}
		if (LOGGER.isDebugEnabled() && actualMap != null) {
			LOGGER.debug("Most depth child customMap=>" + actualMap);
		}
	}

	@Override
	public Stream<GAbstractVirtualFilesystemObject> checkUpdatedOrDeleted(final SystemType system,
			final EndpointType endpoint, IGContentsAccessErrorConsumer errorConsumer,
			final Stream<GAbstractVirtualFilesystemObject> itemsToCheck) throws GeboContentHandlerSystemException {
		Map<String, Object> environment = createEnvironment(system, endpoint, errorConsumer);
		return itemsToCheck.map(x -> {
			return verifyRemoteExistence(system, endpoint, x, environment);
		});
	}

	/**
	 * Verifies the existence of a remote object.
	 * 
	 * @param system      Content management system
	 * @param endpoint    Project endpoint
	 * @param x           Abstract virtual filesystem object to verify
	 * @param environment Map representing the environment context
	 * @return The virtual filesystem object with updated existence info
	 */
	protected GAbstractVirtualFilesystemObject verifyRemoteExistence(SystemType system, EndpointType endpoint,
			GAbstractVirtualFilesystemObject x, Map<String, Object> environment) {
		try {
			ResourceReferenceType reference = getResourceHandle(system, endpoint, x, environment);
			x = verifyRemoteObjectExistence(system, endpoint, x, reference, environment);
		} catch (GeboContentHandlerSystemException e) {
			LOGGER.error("Exception in verify remote document", e);
			throw new RuntimeException("Unmanageable exception, safer stop checking for deletion", e);
		}
		return x;
	}

	/*******************************************************************************************************
	 * Checks if the remote referenced object is still alive or not
	 * 
	 * @param system      Content management system
	 * @param endpoint    Endpoint being used
	 * @param doc         Virtual filesystem object to check
	 * @param reference   Resource reference type
	 * @param environment The operation environment map
	 * @return Updated GAbstractVirtualFilesystemObject after verification
	 * @throws GeboContentHandlerSystemException if the object cannot be verified
	 */
	protected abstract GAbstractVirtualFilesystemObject verifyRemoteObjectExistence(SystemType system,
			EndpointType endpoint, GAbstractVirtualFilesystemObject doc, ResourceReferenceType reference,
			Map<String, Object> environment) throws GeboContentHandlerSystemException;

	/******************************************************************************************************
	 * Returns a reference to the passed native and navigationPositions
	 * 
	 * @param system
	 * @param navigationPosition
	 * @param nativeCoordinates
	 * @param environment
	 * @return
	 * @throws GeboContentHandlerSystemException
	 */
	protected abstract ResourceReferenceType getResourceHandle(SearchableSystemMetaData system,
			PositionsCoordinateType navigationPosition, List<ImplementativePositionObjectType> nativeCoordinates,
			Map<String, Object> environment) throws GeboContentHandlerSystemException;

	protected abstract InputStream streamResource(SystemType system, ResourceReferenceType remoteReference,
			Map<String, Object> environment) throws GeboContentHandlerSystemException, IOException;

}