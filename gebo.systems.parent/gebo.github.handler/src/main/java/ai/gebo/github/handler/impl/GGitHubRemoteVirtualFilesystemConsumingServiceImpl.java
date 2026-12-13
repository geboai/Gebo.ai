/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.github.client.graphql.GitHubDiscussion;
import ai.gebo.github.client.model.ProjectsV2;
import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.GitHubResourceReference;
import ai.gebo.github.handler.IGGitHubVirtualFilesystemConsumingService;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubNavigationCoordinates;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemConsumingService;
import ai.gebo.systems.abstraction.layer.IGContentsAccessErrorConsumer;
import ai.gebo.systems.abstraction.layer.IGLocalPersistentFolderDiscoveryService;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError;
import ai.gebo.systems.abstraction.layer.model.ContentsAccessError.ContentsAccessedObjectType;

/**
 * Reads the selected GitHub owners, repositories and contents into a
 * knowledge base. The sources are files of a local git copy of each
 * repository's default branch, kept in the data source's own folder; issues,
 * pull requests, discussions, projects, release notes and workflow run
 * summaries become markdown documents; release assets and job logs are
 * streamed as GitHub serves them. Only reading: nothing is ever written to
 * GitHub.
 */
public class GGitHubRemoteVirtualFilesystemConsumingServiceImpl extends
		GAbstractRemoteVirtualFilesystemConsumingService<GGitHubSystem, GGitHubProjectEndpoint, GitHubNativePositionObject, GitHubNavigationCoordinates, GitHubResourceReference>
		implements IGGitHubVirtualFilesystemConsumingService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GGitHubRemoteVirtualFilesystemConsumingServiceImpl.class);
	static final String GITHUB_TREE = "GITHUB-TREE";
	protected final GitHubApiClientFactory clientFactory;
	protected final IGLocalPersistentFolderDiscoveryService localFolderDiscoveryService;

	public GGitHubRemoteVirtualFilesystemConsumingServiceImpl(IGDocumentReferenceFactory documentFactory,
			GitHubApiClientFactory clientFactory, IGLocalPersistentFolderDiscoveryService localFolderDiscoveryService) {
		super(documentFactory);
		this.clientFactory = clientFactory;
		this.localFolderDiscoveryService = localFolderDiscoveryService;
	}

	static GitHubRemoteTree tree(Map<String, Object> environment) {
		return (GitHubRemoteTree) environment.get(GITHUB_TREE);
	}

	/** The folder the data source's repository copies are kept in. */
	protected File sourcesFolder(GGitHubSystem system, GGitHubProjectEndpoint endpoint)
			throws GeboContentHandlerSystemException {
		return new File(localFolderDiscoveryService.getLocalPersistentFolder(system, endpoint));
	}

	/**
	 * The environment over a new tree; a data source gives the tree its local
	 * copies of the sources.
	 */
	protected Map<String, Object> newEnvironment(GGitHubSystem system, GGitHubProjectEndpoint endpoint)
			throws GeboContentHandlerSystemException {
		Map<String, Object> environment = new HashMap<String, Object>();
		try {
			GitHubLocalSources sources = endpoint != null ? new GitHubLocalSources(sourcesFolder(system, endpoint))
					: null;
			environment.put(GITHUB_TREE,
					new GitHubRemoteTree(clientFactory.getConnection(system), system.getOwners(), sources)
							.listedOwnersOnly(GGitHubSystem.isOwnerAddressed(system)));
		} catch (GeboCryptSecretException | IllegalArgumentException e) {
			LOGGER.error("Cannot open the GitHub connection of the system " + system.getCode(), e);
			throw new GeboContentHandlerSystemException(e.getMessage(), e);
		}
		return environment;
	}

	@Override
	protected Map<String, Object> createEnvironment(GGitHubSystem system, GGitHubProjectEndpoint endpoint,
			IGContentsAccessErrorConsumer errorConsumer) throws GeboContentHandlerSystemException {
		return newEnvironment(system, endpoint);
	}

	@Override
	protected Map<String, Object> createEnvironment(GGitHubSystem system) throws GeboContentHandlerSystemException {
		return newEnvironment(system, null);
	}

	@Override
	protected void clearEnvironment(Map<String, Object> environment, GGitHubSystem system,
			GGitHubProjectEndpoint endpoint) throws GeboContentHandlerSystemException {
		if (environment != null) {
			environment.clear();
		}
	}

	@Override
	protected GitHubNavigationCoordinates toNavigationPosition(VFilesystemReference path,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {
		try {
			GitHubNavigationCoordinates coordinates = GitHubNavigationUtil.toCoordinates(path);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("GitHub reference decoded as {}", coordinates);
			}
			return coordinates;
		} catch (IllegalArgumentException e) {
			throw new GeboContentHandlerSystemException("Not a GitHub reference: " + path, e);
		}
	}

	/**
	 * Reads the owner and every step of the path; an empty list when one of
	 * them is gone from GitHub.
	 */
	private List<GitHubNativePositionObject> resolve(GitHubNavigationCoordinates position,
			Map<String, Object> environment) {
		GitHubRemoteTree tree = tree(environment);
		List<GitHubNativePositionObject> natives = new ArrayList<GitHubNativePositionObject>();
		String owner = GitHubNavigationUtil.ownerOf(position.getRoot());
		try {
			natives.add(tree.owner(owner));
			String repository = null;
			for (GitHubPathComponent step : position.getBrowsingStepsCustom()) {
				GitHubNativePositionObject node = tree.node(owner, repository, step);
				if (node == null) {
					LOGGER.warn("The GitHub item {} does not exist any more", position);
					return List.of();
				}
				if (step.type == GitHubPathNodeType.REPOSITORY) {
					repository = step.id;
				}
				natives.add(node);
			}
		} catch (RestClientException e) {
			if (GitHubRemoteTree.isNotFound(e)) {
				LOGGER.warn("The GitHub item {} does not exist any more", position);
				return List.of();
			}
			throw e;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub position {} resolved to {}", position, natives);
		}
		return natives;
	}

	@Override
	protected List<GitHubNativePositionObject> toNativeCoordinates(GitHubNavigationCoordinates position,
			GGitHubSystem system, GGitHubProjectEndpoint endpoint, GVirtualFolder root, IGContentConsumer consumer,
			IGUserMessagesConsumer messagesConsumer, IGContentsAccessErrorConsumer errorConsumer,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {
		try {
			return contentAsDocument(resolve(position, environment));
		} catch (RestClientException | IllegalArgumentException | GitHubSourcesException e) {
			LOGGER.error("Cannot read the GitHub item " + position, e);
			// recorded once, as the administrator reads it in the job messages
			final ContentsAccessError error = ContentsAccessError.of(e, ContentsAccessedObjectType.FOLDER,
					position.describe());
			error.setMsg(e instanceof GitHubSourcesException ? e.getMessage() + ": " + e.getCause().getMessage()
					: GitHubErrors.of(e, system.getBaseUri(), GGitHubSystem.isPublicAccess(system)));
			errorConsumer.accept(error);
			throw new GeboContentHandlerSystemException("Cannot read the GitHub item " + position, e);
		}
	}

	/**
	 * A selected release notes (or run summary) is its release (or run): the
	 * document holding the content, ingested without its childs, as only the
	 * content was selected. A path ending elsewhere is left as it is.
	 */
	static List<GitHubNativePositionObject> contentAsDocument(List<GitHubNativePositionObject> natives) {
		if (natives == null || natives.size() < 2) {
			return natives;
		}
		GitHubNativePositionObject last = natives.get(natives.size() - 1);
		GitHubNativePositionObject parent = natives.get(natives.size() - 2);
		if (parent.getType() == null || last.getType() == null || parent.getType().contentType() != last.getType()) {
			return natives;
		}
		List<GitHubNativePositionObject> collapsed = new ArrayList<GitHubNativePositionObject>(
				natives.subList(0, natives.size() - 1));
		parent.setChildsExcluded(true);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub {} {} selected: ingested as the document {} without its childs", last.getType(),
					last.getId(), parent.getDocumentCode());
		}
		return collapsed;
	}

	@Override
	protected List<GitHubNativePositionObject> toResourcesNativeCoordinates(GitHubNavigationCoordinates position,
			GGitHubSystem system, Map<String, Object> environment) throws GeboContentHandlerSystemException {
		try {
			return resolve(position, environment);
		} catch (RestClientException | IllegalArgumentException | GitHubSourcesException e) {
			throw new GeboContentHandlerSystemException("Cannot read the GitHub item " + position, e);
		}
	}

	private static String metaString(Map<String, Object> metas, String key) {
		Object value = metas != null ? metas.get(key) : null;
		return value != null ? value.toString() : null;
	}

	/** The repository a node is in, null at the owner level. */
	private static String repositoryOf(GitHubNativePositionObject node) {
		return metaString(node.getResourceReferenceMetaInfos(), GitHubNativePositionObject.GITHUB_REPOSITORY);
	}

	private List<NativeCoordinatePointer> pointers(List<GitHubNativePositionObject> parents,
			List<GitHubNativePositionObject> children, GitHubPathNodeType skipped) {
		List<NativeCoordinatePointer> pointers = new ArrayList<NativeCoordinatePointer>();
		for (GitHubNativePositionObject child : children) {
			if (skipped != null && child.getType() == skipped) {
				continue;
			}
			NativeCoordinatePointer pointer = new NativeCoordinatePointer();
			pointer.parentCoordinates = new ArrayList<GitHubNativePositionObject>(parents);
			pointer.child = child;
			pointers.add(pointer);
		}
		return pointers;
	}

	@Override
	protected List<NativeCoordinatePointer> retrieveChilds(List<GitHubNativePositionObject> nativeCoordinates,
			GitHubNavigationCoordinates position, GGitHubSystem system, GGitHubProjectEndpoint endpoint,
			IGUserMessagesConsumer messagesConsumer, Map<String, Object> environment)
			throws GeboContentHandlerSystemException {
		GitHubNativePositionObject last = nativeCoordinates.get(nativeCoordinates.size() - 1);
		String owner = nativeCoordinates.get(0).getId();
		try {
			return pointers(nativeCoordinates,
					tree(environment).children(owner, repositoryOf(last), last.getType(), last.getId()), null);
		} catch (RestClientException | IllegalArgumentException | GitHubSourcesException e) {
			throw new GeboContentHandlerSystemException("Cannot list the contents of the GitHub " + last, e);
		}
	}

	/**
	 * The childs of a release (its assets) or of a workflow run (its job logs):
	 * the children of the node but its content, which is the document itself.
	 */
	@Override
	protected List<NativeCoordinatePointer> retrieveDocumentChilds(List<GitHubNativePositionObject> documentCoordinates,
			GGitHubSystem system, GGitHubProjectEndpoint endpoint, IGUserMessagesConsumer messagesConsumer,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {
		GitHubNativePositionObject document = documentCoordinates.get(documentCoordinates.size() - 1);
		String owner = documentCoordinates.get(0).getId();
		try {
			List<NativeCoordinatePointer> childs = pointers(documentCoordinates, tree(environment).children(owner,
					repositoryOf(document), document.getType(), document.getId()), document.getType().contentType());
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("GitHub {} {} has {} child documents", document.getType(), document.getId(),
						childs.size());
			}
			return childs;
		} catch (RestClientException | IllegalArgumentException e) {
			throw new GeboContentHandlerSystemException("Cannot list the childs of the GitHub " + document, e);
		}
	}

	@Override
	protected GitHubNavigationCoordinates getPositionCoordinate(List<GitHubNativePositionObject> childCoordinates,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {
		return GitHubNavigationUtil.toCoordinates(childCoordinates);
	}

	private static Integer metaInteger(Map<String, Object> metas, String key) {
		String value = metaString(metas, key);
		try {
			return value != null ? Integer.valueOf(value) : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static Long metaLong(Map<String, Object> metas, String key) {
		String value = metaString(metas, key);
		try {
			return value != null ? Long.valueOf(value) : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * The reference of a stored item: never fails, also for folders, because
	 * the end of job deletion check asks it for every item not met.
	 */
	static GitHubResourceReference toReference(Map<String, Object> metas) {
		GitHubResourceReference reference = new GitHubResourceReference();
		if (metas == null) {
			return reference;
		}
		String type = metaString(metas, GitHubNativePositionObject.GITHUB_OBJECT_TYPE);
		try {
			reference.type = type != null ? GitHubPathNodeType.valueOf(type) : null;
		} catch (IllegalArgumentException e) {
			reference.type = null;
		}
		reference.owner = metaString(metas, GitHubNativePositionObject.GITHUB_OWNER);
		reference.repository = metaString(metas, GitHubNativePositionObject.GITHUB_REPOSITORY);
		reference.number = metaInteger(metas, GitHubNativePositionObject.GITHUB_NUMBER);
		reference.id = metaLong(metas, GitHubNativePositionObject.GITHUB_ID);
		reference.path = metaString(metas, GitHubNativePositionObject.GITHUB_PATH);
		reference.branch = metaString(metas, GitHubNativePositionObject.GITHUB_BRANCH);
		reference.contentType = metaString(metas, GitHubNativePositionObject.GITHUB_CONTENT_TYPE);
		return reference;
	}

	@Override
	public GitHubResourceReference getResourceHandle(GGitHubSystem system, GGitHubProjectEndpoint endpoint,
			GAbstractVirtualFilesystemObject reference, Map<String, Object> cache)
			throws GeboContentHandlerSystemException {
		return toReference(reference.getCustomMetaInfos());
	}

	@Override
	protected GitHubResourceReference getResourceHandle(SearchableSystemMetaData system,
			GitHubNavigationCoordinates navigationPosition, List<GitHubNativePositionObject> nativeCoordinates,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {
		if (nativeCoordinates.isEmpty()) {
			return null;
		}
		return toReference(nativeCoordinates.get(nativeCoordinates.size() - 1).getResourceReferenceMetaInfos());
	}

	/**
	 * Opens an item: sources from the local copy (from the contents API when
	 * the copy does not hold it), issues, pull requests, discussions, projects,
	 * release notes and run summaries as their markdown rendering, release
	 * assets and job logs as GitHub serves them.
	 */
	private InputStream open(GitHubResourceReference reference, GitHubRemoteTree tree)
			throws GeboContentHandlerSystemException, IOException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Streaming the GitHub item {}", reference);
		}
		if (reference.type == null || reference.owner == null) {
			throw new GeboContentHandlerSystemException("Not a GitHub item: " + reference);
		}
		String owner = reference.owner;
		String repository = reference.repository;
		String text;
		switch (reference.type) {
		case SOURCE_FILE: {
			File local = tree.localFile(owner, repository, reference.path);
			if (local != null) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("GitHub source {} read from the local copy {}", reference.path, local);
				}
				return new FileInputStream(local);
			}
			return tree.getConnection().rawFile(owner, repository, reference.path, reference.branch);
		}
		case ISSUE:
			text = GitHubMarkdownRenderer.renderIssue(owner, repository,
					tree.issue(owner, repository, reference.number),
					tree.issueComments(owner, repository, reference.number));
			break;
		case PULL_REQUEST:
			text = GitHubMarkdownRenderer.renderPullRequest(owner, repository,
					tree.pull(owner, repository, reference.number), tree.pullFiles(owner, repository, reference.number),
					tree.pullReviews(owner, repository, reference.number),
					tree.pullReviewComments(owner, repository, reference.number),
					tree.issueComments(owner, repository, reference.number));
			break;
		case DISCUSSION: {
			GitHubDiscussion discussion = tree.discussion(owner, repository, reference.number);
			if (discussion == null) {
				throw new GeboContentHandlerSystemException(
						"The GitHub discussion #" + reference.number + " of " + owner + "/" + repository + " is gone");
			}
			text = GitHubMarkdownRenderer.renderDiscussion(owner, repository, discussion,
					tree.discussionComments(owner, repository, reference.number));
		}
			break;
		case PROJECT: {
			ProjectsV2 project = tree.project(owner, reference.number);
			text = GitHubMarkdownRenderer.renderProject(owner, project, tree.projectItems(owner, reference.number),
					tree.projectsUrl(owner) + "/" + reference.number);
		}
			break;
		case RELEASE:
		case RELEASE_CONTENT:
			text = GitHubMarkdownRenderer.renderRelease(owner, repository,
					tree.release(owner, repository, reference.id));
			break;
		case WORKFLOW_RUN:
		case RUN_CONTENT:
			text = GitHubMarkdownRenderer.renderRun(owner, repository, tree.run(owner, repository, reference.id),
					tree.jobs(owner, repository, reference.id));
			break;
		case RELEASE_ASSET:
			return tree.getConnection().releaseAsset(owner, repository, reference.id);
		case JOB_LOG:
			return tree.getConnection().jobLog(owner, repository, reference.id);
		default:
			throw new GeboContentHandlerSystemException("The GitHub " + reference.type + " has no content");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("GitHub item {} rendered as:\n{}", reference, text);
		}
		return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
	}

	private GitHubRemoteTree cachedTree(GGitHubSystem system, GGitHubProjectEndpoint endpoint,
			Map<String, Object> cache) throws GeboContentHandlerSystemException {
		if (!cache.containsKey(GITHUB_TREE)) {
			cache.putAll(newEnvironment(system, endpoint));
		}
		return tree(cache);
	}

	@Override
	public InputStream streamResource(GGitHubSystem system, GGitHubProjectEndpoint endpoint,
			GitHubResourceReference reference, Map<String, Object> cache)
			throws GeboContentHandlerSystemException, IOException {
		try {
			return open(reference, cachedTree(system, endpoint, cache));
		} catch (RestClientException e) {
			throw new GeboContentHandlerSystemException("Cannot read the GitHub item " + reference, e);
		}
	}

	@Override
	protected InputStream streamResource(GGitHubSystem system, GitHubResourceReference reference,
			Map<String, Object> cache) throws GeboContentHandlerSystemException {
		try {
			return open(reference, cachedTree(system, null, cache));
		} catch (IOException | RestClientException e) {
			throw new GeboContentHandlerSystemException("Cannot read the GitHub item " + reference, e);
		}
	}

	@Override
	protected String describeObject(List<GitHubNativePositionObject> references, GGitHubSystem system,
			GGitHubProjectEndpoint endpoint, Map<String, Object> environment) {
		if (references.isEmpty()) {
			return "<<Incoherent hierarchy>>";
		}
		GitHubNativePositionObject last = references.get(references.size() - 1);
		return "GitHub " + last.getType() + " " + last.getName() + " (" + last.getUrl() + ")";
	}

	@Override
	protected String describeSystem(GGitHubSystem system) {
		return "GitHub " + system.getDescription();
	}

	@Override
	protected String describeProjectEndpoint(GGitHubSystem system, GGitHubProjectEndpoint endpoint,
			Map<String, Object> environment) {
		return "GitHub contents source " + endpoint.getDescription();
	}

	/**
	 * An item GitHub answers "not found" (or "gone": a job log past its
	 * retention) for is reported deleted; a source file is deleted when the
	 * job's copy of its repository no longer holds it. Anything else (found,
	 * folders, a repository this job did not copy, other errors) gives no
	 * information, so the item is left as it is.
	 */
	@Override
	protected GAbstractVirtualFilesystemObject verifyRemoteObjectExistence(GGitHubSystem system,
			GGitHubProjectEndpoint endpoint, GAbstractVirtualFilesystemObject doc, GitHubResourceReference reference,
			Map<String, Object> environment) throws GeboContentHandlerSystemException {
		// a release or a run is checked as the document it is; as a folder it gives no information
		if (reference == null || reference.type == null || reference.owner == null
				|| (reference.type.isFolder()
						&& !(reference.type.isDocumentWithChilds() && doc instanceof GDocumentReference))) {
			return null;
		}
		GitHubRemoteTree tree = tree(environment);
		String owner = reference.owner;
		String repository = reference.repository;
		try {
			switch (reference.type) {
			case SOURCE_FILE: {
				GitHubLocalSources sources = tree.getSources();
				if (sources == null || sources.synced(owner, repository) == null) {
					return null;
				}
				if (tree.localFile(owner, repository, reference.path) == null) {
					return deleted(doc, reference);
				}
			}
				break;
			case ISSUE:
				tree.issue(owner, repository, reference.number);
				break;
			case PULL_REQUEST:
				tree.pull(owner, repository, reference.number);
				break;
			case DISCUSSION:
				if (tree.discussion(owner, repository, reference.number) == null) {
					return deleted(doc, reference);
				}
				break;
			case PROJECT:
				tree.project(owner, reference.number);
				break;
			case RELEASE:
			case RELEASE_CONTENT:
				tree.release(owner, repository, reference.id);
				break;
			case RELEASE_ASSET:
				tree.getConnection().repos().reposGetReleaseAsset(owner, repository, reference.id);
				break;
			case WORKFLOW_RUN:
			case RUN_CONTENT:
				tree.run(owner, repository, reference.id);
				break;
			case JOB_LOG:
				tree.job(owner, repository, reference.id);
				break;
			default:
				return null;
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The GitHub item {} still exists", reference);
			}
			return null;
		} catch (RestClientException e) {
			if (GitHubRemoteTree.isNotFound(e)) {
				return deleted(doc, reference);
			}
			LOGGER.warn("Cannot verify the GitHub item " + reference + ", left as it is", e);
			return null;
		}
	}

	private static GAbstractVirtualFilesystemObject deleted(GAbstractVirtualFilesystemObject doc,
			GitHubResourceReference reference) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The GitHub item {} is gone, the document {} is deleted", reference, doc.getCode());
		}
		doc.setDeleted(true);
		return doc;
	}

	@Override
	public String getMessagingModuleId() {
		return GStandardModulesConstraints.GITHUB_MODULE;
	}
}
