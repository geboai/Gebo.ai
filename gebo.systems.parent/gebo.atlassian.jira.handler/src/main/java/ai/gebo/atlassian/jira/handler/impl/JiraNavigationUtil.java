/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.atlassian.jira.handler.impl;

import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

import ai.gebo.atlassian.jira.handler.impl.model.JiraNativePositionObject;
import ai.gebo.atlassian.jira.handler.impl.model.JiraNavigationCoordinates;
import ai.gebo.atlassian.jira.handler.impl.model.JiraPathComponent;
import ai.gebo.atlassian.jira.handler.impl.model.JiraPathNodeType;
import ai.gebo.jira.cloud.client.model.IssueBean;
import ai.gebo.jira.cloud.client.model.Project;
import ai.gebo.model.virtualfs.BrowseParam;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.PathInfoMetaType;
import ai.gebo.model.virtualfs.VFilesystemReference;

/**
 * AI generated comments
 * 
 * Utility class for handling navigation and transformation between Jira
 * entities and virtual filesystem representations.
 */
public class JiraNavigationUtil {
	/** Field name constant for issue summary */
	public static final String ISSUE_FIELD_SUMMARY = "summary";
	/** Field name constant for issue name */
	public static final String ISSUE_FIELD_NAME = "name";
	/** Prefix used to identify project keys in paths */
	public static final String PROJECT_PREFIX = "PROJECT-KEY:";
	/** Prefix used to identify issue keys in paths */
	public static final String ISSUE_PREFIX = "ISSUE-KEY:";

	public static final String ATTACHMENT_PREFIX = "ATTACHMENT-KEY:";
	/** Separator used in path construction */
	public static final String PATH_SEPARATOR = "|";
	/** List of standard issue fields used for navigation */
	static final List<String> ISSUES_FIELDS = List.of(ISSUE_FIELD_SUMMARY, ISSUE_FIELD_NAME, "description", "issuetype",
			"status", "priority", "assignee", "reporter", "created", "updated", "attachment");
	/** Reference identifier for projects */
	public static final String PROJECT_REFERENCE = "PROJECT-REFERENCE";

	/**
	 * Converts a Jira Project to a GVirtualFilesystemRoot object.
	 * 
	 * @param project The Jira project to convert
	 * @return A virtual filesystem root representing the project
	 */
	static GVirtualFilesystemRoot toRoot(Project project) {
		GVirtualFilesystemRoot root = new GVirtualFilesystemRoot();
		root.setAbsolutePath(PROJECT_PREFIX + project.getKey());
		root.setCode(PROJECT_PREFIX + project.getKey());
		root.setDescription(project.getName());
		root.setDateModified(project.getArchivedDate());
		return root;
	}

	static String get(IssueBean issueBean, String f) {
		// a rich text field, as the description, is a structure: its text is the rendered one
		if (issueBean.getFields() != null && issueBean.getFields().get(f) instanceof String text)
			return text;
		else if (issueBean.getRenderedFields() != null && issueBean.getRenderedFields().get(f) instanceof String text)
			return text;
		return null;
	}

	/**
	 * The page of an issue in Jira, on the site its REST address ({@code self}) is
	 * of; the REST address itself when it is not one of the REST API.
	 */
	public static String toIssuePage(String self, String issueKey) {
		int rest = self != null ? self.indexOf("/rest/api/") : -1;
		return rest >= 0 && issueKey != null ? self.substring(0, rest) + "/browse/" + issueKey : self;
	}

	/**
	 * Determines if a filesystem root represents a Jira project.
	 * 
	 * @param root The filesystem root to check
	 * @return true if the root represents a Jira project, false otherwise
	 */
	public static boolean isProject(GVirtualFilesystemRoot root) {
		return root.getCode() != null && root.getCode().startsWith(PROJECT_PREFIX);
	}

	/**
	 * Extracts the project code from a filesystem root.
	 * 
	 * @param root The filesystem root containing a project code
	 * @return The project code, or null if not a project root
	 */
	public static String getProjectCode(GVirtualFilesystemRoot root) {
		return root != null && root.getCode().startsWith(PROJECT_PREFIX)
				? root.getCode().substring(PROJECT_PREFIX.length())
				: null;
	}

	public static PathInfo toPathInfo(GVirtualFilesystemRoot root, IssueBean x) {
		return toPathInfo(root, x, true);
	}

	/**
	 * Converts a Jira issue to a PathInfo object within a filesystem root.
	 * 
	 * @param root The filesystem root containing the issue
	 * @param x    The Jira issue to convert
	 * @return A PathInfo representation of the issue
	 */
	public static PathInfo toPathInfo(GVirtualFilesystemRoot root, IssueBean x, boolean asFolder) {
		PathInfo pathinfo = new PathInfo();
		pathinfo.name = getName(x);
		pathinfo.folder = asFolder;
		// an issue is a document with childs, opened here as a node
		pathinfo.hasChilds = asFolder;
		pathinfo.metaType = PathInfoMetaType.FOLDER;
		pathinfo.absolutePath = ISSUE_PREFIX + x.getKey();
		return pathinfo;
	}

	/**
	 * Extracts the last issue key from a path.
	 * 
	 * @param path The path containing issue keys
	 * @return The last issue key in the path, or null if none found
	 */
	public static String lastIssueKey(PathInfo path) {
		int index = path.absolutePath.lastIndexOf(ISSUE_PREFIX);
		if (index >= 0) {
			index += ISSUE_PREFIX.length();
			return path.absolutePath.substring(index);
		}
		return null;
	}

	/**
	 * Converts a Jira issue to a PathInfo object within the context of a browse
	 * parameter.
	 * 
	 * @param param The browse parameter providing context
	 * @param x     The Jira issue to convert
	 * @return A PathInfo representation of the issue
	 */
	public static PathInfo toPathInfo(BrowseParam param, IssueBean x) {
		if (param.path == null) {
			return toPathInfo(param.root, x);
		}
		PathInfo pathinfo = new PathInfo();
		pathinfo.name = getName(x);
		pathinfo.folder = true;
		pathinfo.hasChilds = true;
		pathinfo.metaType = PathInfoMetaType.FOLDER;
		pathinfo.absolutePath = param.path.absolutePath + PATH_SEPARATOR + ISSUE_PREFIX + x.getKey();
		return pathinfo;
	}

	/**
	 * Converts a filesystem reference to Jira navigation coordinates.
	 * 
	 * @param path The filesystem reference to convert
	 * @return Jira navigation coordinates corresponding to the path
	 */
	public static JiraNavigationCoordinates toJiraNavigationCoordinats(VFilesystemReference path) {
		JiraNavigationCoordinates coordinates = new JiraNavigationCoordinates();
		coordinates.setRoot(path.root);
		if (path.path != null) {
			StringTokenizer tokenizer = new StringTokenizer(path.path.absolutePath, PATH_SEPARATOR);
			while (tokenizer.hasMoreTokens()) {
				String token = tokenizer.nextToken();
				if (token.startsWith(ISSUE_PREFIX)) {
					String key = token.substring(ISSUE_PREFIX.length());
					PathInfo pathInfo = new PathInfo();
					pathInfo.absolutePath = ISSUE_PREFIX + key;
					pathInfo.folder = true;
					coordinates.getBrowsingSteps().add(pathInfo);
					JiraPathComponent jiraPathComponent = new JiraPathComponent();
					jiraPathComponent.id = key;
					jiraPathComponent.type = JiraPathNodeType.TICKET;
					coordinates.getBrowsingStepsCustom().add(jiraPathComponent);
				}
				if (token.startsWith(ATTACHMENT_PREFIX)) {
					String id = token.substring(ATTACHMENT_PREFIX.length());
					PathInfo pathInfo = new PathInfo();
					pathInfo.absolutePath = ATTACHMENT_PREFIX + id;
					pathInfo.name = path.path.name;
					pathInfo.folder = true;
					coordinates.getBrowsingSteps().add(pathInfo);
					JiraPathComponent jiraPathComponent = new JiraPathComponent();
					jiraPathComponent.id = id;
					jiraPathComponent.type = JiraPathNodeType.ATTACHMENT;
					coordinates.getBrowsingStepsCustom().add(jiraPathComponent);
				}
			}
		}
		return coordinates;
	}

	/**
	 * Converts a list of Jira native position objects to navigation coordinates. Each
	 * browsing step is the whole path from the project, as the navigation encodes it:
	 * the last one leads back to these objects, the issue an issue is under included.
	 * 
	 * @param childCoordinates The list of native position objects to convert
	 * @return Jira navigation coordinates, or null if the input list is empty
	 */
	public static JiraNavigationCoordinates toJiraNavigationCoordinates(
			List<JiraNativePositionObject> childCoordinates) {
		if (childCoordinates.isEmpty())
			return null;
		JiraNavigationCoordinates coordinates = new JiraNavigationCoordinates();
		JiraNativePositionObject first = childCoordinates.get(0);
		GVirtualFilesystemRoot root = new GVirtualFilesystemRoot();
		root.setCode(PROJECT_PREFIX + first.getCode());
		coordinates.setRoot(root);
		String above = "";
		for (int i = 1; i < childCoordinates.size(); i++) {
			JiraNativePositionObject step = childCoordinates.get(i);
			JiraPathComponent customPath = new JiraPathComponent();
			PathInfo path = new PathInfo();
			if (step.isAttachment()) {
				path.absolutePath = above + ATTACHMENT_PREFIX + step.getCode();
				coordinates.getBrowsingSteps().add(path);
				customPath.type = JiraPathNodeType.ATTACHMENT;
				customPath.id = step.getCode();
			} else {
				path.absolutePath = above + ISSUE_PREFIX + step.getCode();
				path.folder = true;
				coordinates.getBrowsingSteps().add(path);
				customPath.type = JiraPathNodeType.TICKET;
				customPath.id = step.getCode();
			}
			coordinates.getBrowsingStepsCustom().add(customPath);
			above = path.absolutePath + PATH_SEPARATOR;
		}
		return coordinates;
	}

	/**
	 * Extracts a displayable name from a Jira issue.
	 * 
	 * @param issue The Jira issue to get a name for
	 * @return The name or summary of the issue, or "unknown" if not available
	 */
	public static String getName(IssueBean issue) {
		if (issue.getFields() != null) {
			Object name = issue.getFields().get(ISSUE_FIELD_NAME);
			if (name == null)
				name = issue.getFields().get(ISSUE_FIELD_SUMMARY);
			if (name != null)
				return name.toString();
		}
		return "unknown";
	}

	public static VFilesystemReference toVirtualFilesystemReference(IssueBean issueBean, boolean asFolder) {
		VFilesystemReference out = new VFilesystemReference();
		Object data = issueBean.getFields() != null ? issueBean.getFields().get("project") : null;
		if (data != null && data instanceof Map attributes && !attributes.isEmpty()) {
			String key = (String) attributes.get("key");
			String name = (String) attributes.get("name");
			GVirtualFilesystemRoot root = new GVirtualFilesystemRoot();
			root.setAbsolutePath(PROJECT_PREFIX + key);
			root.setCode(PROJECT_PREFIX + key);
			root.setDescription(name);
			out.root = root;
		}
		out.path = toPathInfo(out.root, issueBean, asFolder);
		out.path.metaType = PathInfoMetaType.WEB_PAGE;
		return out;
	}

	public static VFilesystemReference toVirtualFilesystemReferenceFromAttachmentId(Object id, Object filename,
			Object self) {
		VFilesystemReference out = new VFilesystemReference();
		out.path = new PathInfo();
		out.path.metaType = PathInfoMetaType.FILE;
		out.path.name = filename != null ? filename.toString() : id.toString();
		out.path.absolutePath = ATTACHMENT_PREFIX + id;
		return out;
	}

	public static VFilesystemReference toVirtualFilesystemReferenceFromIssueLink(Object id, Object key, Object summary,
			Object description) {
		VFilesystemReference out = new VFilesystemReference();
		out.path = new PathInfo();
		out.path.metaType = PathInfoMetaType.FILE;
		out.path.name = summary != null ? summary.toString() : key != null ? key.toString() : id.toString();
		out.path.absolutePath = ISSUE_PREFIX + id;
		return out;
	}
}