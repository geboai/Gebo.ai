/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.GitHubBrowsingContext;
import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.model.virtualfs.BrowseParam;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.systems.abstraction.layer.IGVirtualFilesystemBrowsingService;
import ai.gebo.systems.abstraction.layer.VirtualFilesystemBrowsingException;

/**
 * Browses a GitHub system for the data source editor tree: the owners are the
 * roots, then the Projects section and the repositories, the sections of a
 * repository and their items, with the same encoding the ingestion decodes.
 * The sources are read from the contents API (no local copy while browsing).
 * It rebuilds the tree of a saved selection too, since the parent of a path is
 * the path without its last step.
 */
@Service
public class GitHubBrowsingService implements IGVirtualFilesystemBrowsingService<GitHubBrowsingContext> {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubBrowsingService.class);
	private final GitHubApiClientFactory clientFactory;
	private final GitHubSystemsConfigurationDao systemsDao;

	public GitHubBrowsingService(GitHubApiClientFactory clientFactory, GitHubSystemsConfigurationDao systemsDao) {
		this.clientFactory = clientFactory;
		this.systemsDao = systemsDao;
	}

	private GitHubRemoteTree tree(GitHubBrowsingContext context) throws VirtualFilesystemBrowsingException {
		GGitHubSystem system = systemsDao.findByCode(context.getSystemCode());
		if (system == null) {
			throw new VirtualFilesystemBrowsingException("No GitHub system found: " + context.getSystemCode());
		}
		try {
			return new GitHubRemoteTree(clientFactory.getConnection(system), system.getOwners())
					.listedOwnersOnly(GGitHubSystem.isOwnerAddressed(system));
		} catch (GeboCryptSecretException e) {
			throw new VirtualFilesystemBrowsingException(
					"Cannot read the credentials of the GitHub system " + context.getSystemCode(), e);
		}
	}

	private <T> OperationStatus<List<T>> failure(String what, Throwable e, GitHubBrowsingContext context) {
		OperationStatus<List<T>> status = OperationStatus.of(new ArrayList<T>());
		status.getMessages().clear();
		GGitHubSystem system = systemsDao.findByCode(context.getSystemCode());
		status.getMessages().add(GUserMessage.errorMessage("Cannot read the GitHub " + what,
				GitHubErrors.of(e, null, GGitHubSystem.isPublicAccess(system))));
		return status;
	}

	@Override
	public OperationStatus<List<GVirtualFilesystemRoot>> getRoots(GitHubBrowsingContext context)
			throws VirtualFilesystemBrowsingException {
		try {
			List<GVirtualFilesystemRoot> roots = new ArrayList<GVirtualFilesystemRoot>();
			for (GitHubNativePositionObject owner : tree(context).owners()) {
				roots.add(GitHubNavigationUtil.toRoot(owner));
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("GitHub system {} has {} owners", context.getSystemCode(), roots.size());
			}
			return OperationStatus.of(roots);
		} catch (RestClientException | IllegalArgumentException e) {
			LOGGER.error("Cannot list the owners of the GitHub system " + context.getSystemCode(), e);
			return failure("owners", e, context);
		}
	}

	@Override
	public OperationStatus<List<PathInfo>> browse(BrowseParam param, GitHubBrowsingContext context)
			throws VirtualFilesystemBrowsingException {
		try {
			GitHubRemoteTree tree = tree(context);
			String owner = GitHubNavigationUtil.ownerOf(param.root);
			String parentPath = param.path != null ? param.path.absolutePath : null;
			List<GitHubPathComponent> steps = GitHubNavigationUtil.parsePath(parentPath);
			GitHubPathNodeType type = GitHubPathNodeType.OWNER;
			String id = owner;
			if (!steps.isEmpty()) {
				GitHubPathComponent last = steps.get(steps.size() - 1);
				type = last.type;
				id = last.id;
			}
			String repository = GitHubNavigationUtil.repositoryOf(steps);
			List<PathInfo> paths = new ArrayList<PathInfo>();
			for (GitHubNativePositionObject child : tree.children(owner, repository, type, id)) {
				paths.add(GitHubNavigationUtil.toPathInfo(parentPath, child));
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("GitHub browse of {} {} in {}/{}: {} items", type, id, owner, repository, paths.size());
			}
			return OperationStatus.of(paths);
		} catch (RestClientException | IllegalArgumentException e) {
			LOGGER.error("Cannot browse the GitHub path " + param.path + " of the system " + context.getSystemCode(),
					e);
			return failure("contents", e, context);
		}
	}

	@Override
	public boolean isSupportsNavigationStatus() {
		return true;
	}

	@Override
	public VFilesystemReference getParent(VFilesystemReference reference, GitHubBrowsingContext context)
			throws VirtualFilesystemBrowsingException {
		VFilesystemReference parent = new VFilesystemReference();
		parent.root = reference.root;
		String parentPath = reference.path != null ? GitHubNavigationUtil.parentPath(reference.path.absolutePath)
				: null;
		if (parentPath == null) {
			return parent;
		}
		List<GitHubPathComponent> steps = GitHubNavigationUtil.parsePath(parentPath);
		GitHubPathComponent last = steps.get(steps.size() - 1);
		String name = last.id;
		try {
			GitHubNativePositionObject node = tree(context).node(GitHubNavigationUtil.ownerOf(reference.root),
					GitHubNavigationUtil.repositoryOf(steps), last);
			if (node != null) {
				name = node.getName();
			}
		} catch (RestClientException | IllegalArgumentException e) {
			LOGGER.warn("Cannot read the name of the GitHub " + last + ", shown by its id", e);
		}
		PathInfo info = new PathInfo();
		info.absolutePath = parentPath;
		info.name = name;
		info.folder = true;
		info.metaType = GitHubNavigationUtil.metaTypeOf(last.type);
		parent.path = info;
		return parent;
	}
}
