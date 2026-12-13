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

import ai.gebo.github.handler.model.GitHubNativePositionObject;
import ai.gebo.github.handler.model.GitHubNavigationCoordinates;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.PathInfoMetaType;
import ai.gebo.model.virtualfs.VFilesystemReference;

/**
 * The encoding of the GitHub virtual filesystem, shared by browsing, ingestion
 * and the declared data sources.
 * <ul>
 * <li>a root is an owner, a user or an organization: code and absolute path
 * {@code OWNER:<login>}</li>
 * <li>a path is the cumulative list of typed steps below the root, separated
 * by {@code |}: {@code REPOSITORY:app|SECTION:ISSUES|ISSUE:12},
 * {@code REPOSITORY:app|SECTION:SOURCES|SOURCE_FOLDER:src|SOURCE_FILE:src/Main.java},
 * {@code SECTION:PROJECTS|PROJECT:3},
 * {@code REPOSITORY:app|SECTION:ACTIONS|WORKFLOW:161335|WORKFLOW_RUN:19876543210|JOB_LOG:5432}.
 * A source step holds the path from the repository root, so a step alone
 * names its file. In an id {@code %} is written {@code %25} and {@code |}
 * {@code %7C}: a file name may hold a {@code |}.</li>
 * </ul>
 * Once data sources are saved this encoding is a compatibility contract: the
 * stored paths are decoded with it.
 */
public final class GitHubNavigationUtil {
	public static final String OWNER_PREFIX = "OWNER:";
	public static final String STEPS_SEPARATOR = "|";
	public static final String TYPE_SEPARATOR = ":";

	private GitHubNavigationUtil() {
	}

	public static GVirtualFilesystemRoot toRoot(String owner, String description, String uri) {
		GVirtualFilesystemRoot root = new GVirtualFilesystemRoot();
		root.setCode(OWNER_PREFIX + owner);
		root.setAbsolutePath(OWNER_PREFIX + owner);
		root.setDescription(description != null && !description.isBlank() && !description.equals(owner)
				? description + " (" + owner + ")"
				: owner);
		root.setUri(uri);
		return root;
	}

	public static GVirtualFilesystemRoot toRoot(GitHubNativePositionObject owner) {
		return toRoot(owner.getId(), owner.getName(), owner.getUrl());
	}

	/** The owner login a root stands for. */
	public static String ownerOf(GVirtualFilesystemRoot root) {
		if (root == null) {
			throw new IllegalArgumentException("A GitHub reference needs its owner root");
		}
		String code = root.getAbsolutePath() != null ? root.getAbsolutePath() : root.getCode();
		if (code == null) {
			throw new IllegalArgumentException("A GitHub root needs its owner code");
		}
		return code.startsWith(OWNER_PREFIX) ? code.substring(OWNER_PREFIX.length()) : code;
	}

	static String escape(String id) {
		return id.replace("%", "%25").replace("|", "%7C");
	}

	static String unescape(String id) {
		return id.replace("%7C", "|").replace("%7c", "|").replace("%25", "%");
	}

	public static String segment(GitHubPathNodeType type, String id) {
		return type.name() + TYPE_SEPARATOR + escape(id);
	}

	public static String childPath(String parentAbsolutePath, GitHubPathNodeType type, String id) {
		String segment = segment(type, id);
		return parentAbsolutePath == null || parentAbsolutePath.isEmpty() ? segment
				: parentAbsolutePath + STEPS_SEPARATOR + segment;
	}

	public static GitHubPathComponent parseSegment(String segment) {
		int idx = segment.indexOf(TYPE_SEPARATOR);
		if (idx <= 0) {
			throw new IllegalArgumentException("Not a GitHub path step: " + segment);
		}
		GitHubPathNodeType type = GitHubPathNodeType.valueOf(segment.substring(0, idx));
		return new GitHubPathComponent(type, unescape(segment.substring(idx + 1)));
	}

	public static List<GitHubPathComponent> parsePath(String absolutePath) {
		List<GitHubPathComponent> steps = new ArrayList<GitHubPathComponent>();
		if (absolutePath == null || absolutePath.isEmpty()) {
			return steps;
		}
		for (String segment : absolutePath.split("\\" + STEPS_SEPARATOR)) {
			if (!segment.isEmpty()) {
				steps.add(parseSegment(segment));
			}
		}
		return steps;
	}

	/**
	 * The path one step up, or null when the path is a single step (its parent
	 * is the root itself).
	 */
	public static String parentPath(String absolutePath) {
		if (absolutePath == null) {
			return null;
		}
		int idx = absolutePath.lastIndexOf(STEPS_SEPARATOR);
		return idx < 0 ? null : absolutePath.substring(0, idx);
	}

	/** The repository a path is in, null for a path at the owner level. */
	public static String repositoryOf(List<GitHubPathComponent> steps) {
		for (GitHubPathComponent step : steps) {
			if (step.type == GitHubPathNodeType.REPOSITORY) {
				return step.id;
			}
		}
		return null;
	}

	public static PathInfoMetaType metaTypeOf(GitHubPathNodeType type) {
		switch (type) {
		case ISSUE:
		case PULL_REQUEST:
		case DISCUSSION:
		case PROJECT:
		case RELEASE_CONTENT:
		case RUN_CONTENT:
			return PathInfoMetaType.WEB_PAGE;
		case SOURCE_FILE:
		case RELEASE_ASSET:
		case JOB_LOG:
			return PathInfoMetaType.FILE;
		default:
			return PathInfoMetaType.FOLDER;
		}
	}

	public static PathInfo toPathInfo(String parentAbsolutePath, GitHubNativePositionObject node) {
		PathInfo info = new PathInfo();
		info.absolutePath = childPath(parentAbsolutePath, node.getType(), node.getId());
		info.name = node.getName();
		// releases and workflow runs are documents with childs, still nodes to open here
		info.folder = node.getType() != null && node.getType().isFolder();
		info.hasChilds = node.isResourceWithChilds();
		info.metaType = metaTypeOf(node.getType());
		return info;
	}

	public static GitHubNavigationCoordinates toCoordinates(VFilesystemReference reference) {
		GitHubNavigationCoordinates coordinates = new GitHubNavigationCoordinates();
		coordinates.setRoot(reference.root);
		if (reference.path != null && reference.path.absolutePath != null) {
			List<GitHubPathComponent> steps = parsePath(reference.path.absolutePath);
			String cumulative = null;
			for (int i = 0; i < steps.size(); i++) {
				GitHubPathComponent step = steps.get(i);
				cumulative = childPath(cumulative, step.type, step.id);
				PathInfo info = new PathInfo();
				info.absolutePath = cumulative;
				info.name = i == steps.size() - 1 && reference.path.name != null ? reference.path.name : step.id;
				info.folder = step.type.isFolder();
				info.metaType = metaTypeOf(step.type);
				coordinates.getBrowsingSteps().add(info);
				coordinates.getBrowsingStepsCustom().add(step);
			}
		}
		return coordinates;
	}

	/** Coordinates of a native path, the owner first. */
	public static GitHubNavigationCoordinates toCoordinates(List<GitHubNativePositionObject> natives) {
		GitHubNavigationCoordinates coordinates = new GitHubNavigationCoordinates();
		if (natives.isEmpty()) {
			return coordinates;
		}
		coordinates.setRoot(toRoot(natives.get(0)));
		String cumulative = null;
		for (int i = 1; i < natives.size(); i++) {
			GitHubNativePositionObject node = natives.get(i);
			PathInfo info = toPathInfo(cumulative, node);
			cumulative = info.absolutePath;
			coordinates.getBrowsingSteps().add(info);
			coordinates.getBrowsingStepsCustom().add(new GitHubPathComponent(node.getType(), node.getId()));
		}
		return coordinates;
	}

	/** A reference to an item, as the declared data sources carry. */
	public static VFilesystemReference toReference(String owner, List<GitHubPathComponent> steps, String name) {
		VFilesystemReference reference = new VFilesystemReference();
		reference.root = toRoot(owner, owner, null);
		if (steps != null && !steps.isEmpty()) {
			String cumulative = null;
			for (GitHubPathComponent step : steps) {
				cumulative = childPath(cumulative, step.type, step.id);
			}
			GitHubPathComponent last = steps.get(steps.size() - 1);
			PathInfo info = new PathInfo();
			info.absolutePath = cumulative;
			info.name = name != null ? name : last.id;
			info.folder = last.type.isFolder();
			info.metaType = metaTypeOf(last.type);
			reference.path = info;
		}
		return reference;
	}

	/** A document or folder name: the characters a file name cannot hold become dashes. */
	public static String sanitizeName(String name) {
		if (name == null) {
			return "";
		}
		return name.replaceAll("[\\\\/:*?\"<>|\\r\\n\\t]", "-").trim();
	}
}
