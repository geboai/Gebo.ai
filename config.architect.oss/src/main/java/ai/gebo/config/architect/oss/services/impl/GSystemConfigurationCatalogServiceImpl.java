/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.services.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.architecture.mcpclients.model.MCPClientConfig;
import ai.gebo.architecture.mcpclients.model.MCPTool;
import ai.gebo.architecture.mcpclients.model.MCPTransportType;
import ai.gebo.architecture.mcpclients.service.McpClientManagementService;
import ai.gebo.architecture.search.service.AbstractWebSearchServiceImpl;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.architecture.search.service.ISearchServiceRepositoryPattern;
import ai.gebo.config.architect.oss.services.IGSystemConfigurationCatalogService;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.contents.ObjectSpaceType;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystemType;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatProfileManagementService;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGAclSupport.AclDescription;
import ai.gebo.security.services.IGAclSupport.AclGrantDescription;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandlerRepositoryPattern;

/**
 * The photograph of the configuration of the community version, written for the
 * configuration architect agent: plain text, an entry a line, each with its code
 * (what the agent names an entry by), its description and who its ACL gives it to.
 * <p>
 * Every catalog is read as the person asking, by the platform's usual rule: an
 * administrator reads everything, anybody else what the ACLs let them read
 * ({@link AclGrantType#READ}), and of the directory only themselves and their own
 * groups.
 * <p>
 * Only what the base classes of the entries carry is written: the fields a content
 * handler adds to its systems and data sources (the secrets they sign in with among
 * them) never get here.
 */
@Service
public class GSystemConfigurationCatalogServiceImpl implements IGSystemConfigurationCatalogService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GSystemConfigurationCatalogServiceImpl.class);
	private static final String INDENT = "  ";
	private static final String NOT_READABLE = "cannot be read now";
	/** How many tools of an MCP server are named: the others are counted. */
	private static final int MCP_TOOLS_NAMED = 40;
	private final IGContentManagementSystemHandlerRepositoryPattern contentHandlers;
	private final IGKnowledgebaseVisibilityService knowledgeBases;
	private final IGChatProfileManagementService chatProfiles;
	private final IGUsersAdminService usersAdmin;
	private final IGSecurityService securityService;
	private final McpClientManagementService mcpClients;
	private final ISearchServiceRepositoryPattern searchServices;

	public GSystemConfigurationCatalogServiceImpl(IGContentManagementSystemHandlerRepositoryPattern contentHandlers,
			IGKnowledgebaseVisibilityService knowledgeBases, IGChatProfileManagementService chatProfiles,
			IGUsersAdminService usersAdmin, IGSecurityService securityService, McpClientManagementService mcpClients,
			ISearchServiceRepositoryPattern searchServices) {
		this.mcpClients = mcpClients;
		this.searchServices = searchServices;
		this.contentHandlers = contentHandlers;
		this.knowledgeBases = knowledgeBases;
		this.chatProfiles = chatProfiles;
		this.usersAdmin = usersAdmin;
		this.securityService = securityService;
	}

	/**
	 * The content handlers of the installation, each with the systems it is
	 * configured with.
	 */
	@Override
	public String getSystemsCatalog() {
		final StringBuilder out = new StringBuilder();
		out.append("# Content systems\n");
		out.append("The types of systems the platform reads contents from, each with the systems configured for it."
				+ " A data source of a knowledge base reads from one of these systems.\n");
		final List<IGContentManagementSystemHandler> handlers = handlersByType();
		if (handlers.isEmpty()) {
			out.append("(no type of system is available)\n");
		}
		int systemsCount = 0;
		for (IGContentManagementSystemHandler handler : handlers) {
			final GContentManagementSystemType type = handler.getHandledSystemType();
			final Line typeLine = new Line(0, "system type").code(type.getCode()).text("description",
					type.getDescription());
			typeLine.list("capabilities", type.getCapabilities());
			out.append(typeLine);
			final List<GContentManagementSystem> systems;
			try {
				systems = readable(systemsOf(handler));
			} catch (RuntimeException e) {
				LOGGER.error("The systems of the content handler " + type.getCode() + " cannot be read", e);
				out.append(note(1, "its systems " + NOT_READABLE));
				continue;
			}
			if (systems.isEmpty()) {
				out.append(note(1, "no system configured"));
			}
			for (GContentManagementSystem system : byCode(systems)) {
				final Line line = new Line(1, "system").code(system.getCode()).text("description",
						system.getDescription());
				line.text("address", system.getBaseUri());
				if (system.getContentManagementSystemType() != null
						&& !system.getContentManagementSystemType().equals(type.getCode())) {
					line.text("declared type", system.getContentManagementSystemType());
				}
				line.flag("read only", system.getReadonly());
				line.flag("declared in the installation's configuration files: the screens cannot change it",
						handler.isDeclaredInConfiguration(system.getCode()));
				line.text("access", access(system));
				out.append(line);
				systemsCount++;
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Content systems catalog: " + handlers.size() + " content handler(s), " + systemsCount
					+ " system(s) readable by the user asking");
		}
		return out.toString();
	}

	/**
	 * The users and their groups: the whole directory for an administrator, only the
	 * person asking and their own groups for anybody else.
	 */
	@Override
	public String getUsersGroupsCatalog() {
		final StringBuilder out = new StringBuilder();
		out.append("# Users and groups\n");
		out.append("Who an entry can be given to: an access names the users by their username and the groups by"
				+ " their code.\n");
		final boolean administrator = securityService.isCurrentUserAdmin();
		final List<UsersGroup> groups;
		final List<UserInfos> users;
		if (administrator) {
			groups = nullSafe(usersAdmin.getAllGroups());
			users = nullSafe(usersAdmin.getAllUsers());
		} else {
			out.append("(only the user asking and their own groups are listed: the whole directory is for the"
					+ " administrators)\n");
			groups = nullSafe(securityService.getCurrentUserGroups());
			users = List.of(securityService.getCurrentUser());
		}
		final Map<String, Set<String>> groupsOfUser = new TreeMap<>();
		final List<UsersGroup> sortedGroups = new ArrayList<>(groups);
		sortedGroups.sort(Comparator.comparing(UsersGroup::getCode, Comparator.nullsLast(Comparator.naturalOrder())));
		out.append("## Groups\n");
		if (sortedGroups.isEmpty()) {
			out.append(note(0, "no group"));
		}
		for (UsersGroup group : sortedGroups) {
			final List<String> members = administrator ? nullSafe(group.getUserIds()) : List.of();
			for (String member : members) {
				groupsOfUser.computeIfAbsent(member, x -> new TreeSet<>()).add(group.getCode());
			}
			final Line line = new Line(0, "group").code(group.getCode()).text("description", group.getDescription());
			if (administrator) {
				line.text("members", members.isEmpty() ? "none" : String.join(", ", new TreeSet<>(members)));
			}
			out.append(line);
		}
		final List<UserInfos> sortedUsers = new ArrayList<>(users);
		sortedUsers.sort(Comparator.comparing(UserInfos::getUsername, Comparator.nullsLast(Comparator.naturalOrder())));
		out.append("## Users\n");
		for (UserInfos user : sortedUsers) {
			final Line line = new Line(0, "user").text("username", user.getUsername()).text("name",
					join(" ", user.getName(), user.getSourname()));
			line.text("e-mail", user.getEmail());
			line.text("authentication provider", authenticationProviderOf(user.getUsername()));
			line.list("roles", user.getRoles());
			line.flag("disabled", user.getDisabled());
			final Collection<String> itsGroups = administrator ? groupsOfUser.get(user.getUsername())
					: sortedGroups.stream().map(UsersGroup::getCode).toList();
			line.list("groups", itsGroups);
			out.append(line);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Users and groups catalog: " + sortedGroups.size() + " group(s), " + sortedUsers.size()
					+ " user(s), whole directory:" + administrator);
		}
		return out.toString();
	}

	/**
	 * The provider a user signs in through, by its name in the user's form; null when it
	 * cannot be read, the line of the user then going without it. The directory lists the
	 * users without it, so each user is read.
	 */
	private String authenticationProviderOf(String username) {
		if (username == null) {
			return null;
		}
		try {
			final EditableUser user = usersAdmin.findUserByUsername(username);
			return user != null && user.getAuthProvider() != null ? user.getAuthProvider().name() : null;
		} catch (RuntimeException e) {
			LOGGER.warn("The authentication provider of user:" + username + " cannot be read", e);
			return null;
		}
	}

	/**
	 * The knowledge bases the person asking may read, each with its child knowledge
	 * bases, its projects and the data sources of each project, whatever content
	 * handler they belong to.
	 */
	@Override
	public String getKnowledgeBasesCatalog() {
		final StringBuilder out = new StringBuilder();
		out.append("# Knowledge bases\n");
		out.append("Each knowledge base with its child knowledge bases, its projects and, under each project, the"
				+ " data sources feeding it. A data source reads from one system of the content systems.\n");
		final List<GKnowledgeBase> all = byCode(nullSafe(knowledgeBases.allVisibleKnowledgebases()));
		if (all.isEmpty()) {
			out.append(note(0, "no knowledge base"));
		}
		final Set<String> codes = new HashSet<>();
		all.forEach(x -> codes.add(x.getCode()));
		final Map<String, List<GKnowledgeBase>> childs = new LinkedHashMap<>();
		final List<GKnowledgeBase> roots = new ArrayList<>();
		for (GKnowledgeBase knowledgeBase : all) {
			final String parent = knowledgeBase.getParentKnowledgebaseCode();
			// a child whose parent is not readable is listed at the first level
			if (parent == null || !codes.contains(parent) || parent.equals(knowledgeBase.getCode())) {
				roots.add(knowledgeBase);
			} else {
				childs.computeIfAbsent(parent, x -> new ArrayList<>()).add(knowledgeBase);
			}
		}
		final List<IGContentManagementSystemHandler> handlers = handlersByType();
		final Set<String> written = new HashSet<>();
		for (GKnowledgeBase root : roots) {
			writeKnowledgeBase(out, 0, root, childs, handlers, written);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Knowledge bases catalog: " + all.size() + " knowledge base(s) readable by the user asking, "
					+ roots.size() + " at the first level");
		}
		return out.toString();
	}

	/** The chat profiles the person asking may read. */
	@Override
	public String getChatProfilesCatalog() {
		final StringBuilder out = new StringBuilder();
		out.append("# Chat profiles\n");
		out.append("A chat profile is what the users choose to chat with: its models, the knowledge bases it"
				+ " searches and who may choose it.\n");
		final List<GChatProfileConfiguration> profiles;
		try {
			profiles = byCode(nullSafe(chatProfiles.getAccessibleChatprofiles()));
		} catch (LLMConfigException | RuntimeException e) {
			LOGGER.error("The chat profiles cannot be read", e);
			out.append(note(0, "the chat profiles " + NOT_READABLE));
			return out.toString();
		}
		if (profiles.isEmpty()) {
			out.append(note(0, "no chat profile"));
		}
		for (GChatProfileConfiguration profile : profiles) {
			final Line line = new Line(0, "chat profile").code(profile.getCode()).text("description",
					profile.getDescription());
			line.text("chat model", model(profile.getChatModelReference()));
			line.text("embedding model", model(profile.getEmbeddingModelReference()));
			if (Boolean.TRUE.equals(profile.getUserChoosesKnowledgeBases())) {
				line.text("knowledge bases", "the user chooses them");
			} else {
				final List<String> codes = nullSafe(profile.getKnowledgeBaseCodes());
				line.text("knowledge bases", codes.isEmpty() ? "none" : String.join(", ", codes));
			}
			line.text("default network of agents", profile.getDefaultChatNetworkOfAgents());
			line.text("access", access(profile));
			out.append(line);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Chat profiles catalog: " + profiles.size() + " chat profile(s) readable by the user asking");
		}
		return out.toString();
	}

	/**
	 * The external MCP servers the platform imports the tools of, the ones the person
	 * asking may read: where each is reached, how it is signed in to (never with what),
	 * and the tools read from it, by the names the agents choose them with.
	 */
	@Override
	public String getMcpServersCatalog() {
		final StringBuilder out = new StringBuilder();
		out.append("# MCP servers\n");
		out.append("The external MCP servers the platform imports the tools of. The agents choose these tools among"
				+ " theirs, each by the name written here: the prefix of its server, then its name on the server.\n");
		final List<MCPClientConfig> servers;
		try {
			servers = byCode(readable(nullSafe(mcpClients.list(null).getContent())));
		} catch (RuntimeException e) {
			LOGGER.error("The MCP servers cannot be read", e);
			out.append(note(0, "the MCP servers " + NOT_READABLE));
			return out.toString();
		}
		if (servers.isEmpty()) {
			out.append(note(0, "no MCP server"));
		}
		for (MCPClientConfig server : servers) {
			final Line line = new Line(0, "MCP server").code(server.getCode()).text("description",
					server.getDescription());
			line.text("address", addressOf(server));
			line.text("transport", server.getTransportType() != null ? server.getTransportType().name() : null);
			line.text("authentication", server.getAuthMode() != null ? server.getAuthMode().name() : null);
			final String prefix = server.getExportingPrefix() != null ? server.getExportingPrefix() : "";
			line.text("tools prefix", prefix);
			final List<String> tools = new ArrayList<>();
			for (MCPTool tool : nullSafe(server.getTools())) {
				if (tool != null && tool.getName() != null && !Boolean.TRUE.equals(tool.getDeletedOnMCPServer())) {
					tools.add(prefix + tool.getName());
				}
			}
			if (tools.isEmpty()) {
				line.text("tools", "none read yet: the administrator reads them in the form, checking the connection");
			} else if (tools.size() > MCP_TOOLS_NAMED) {
				line.text("tools", String.join(", ", tools.subList(0, MCP_TOOLS_NAMED)) + " and "
						+ (tools.size() - MCP_TOOLS_NAMED) + " more");
			} else {
				line.list("tools", tools);
			}
			line.text("access", access(server));
			out.append(line);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("MCP servers catalog: " + servers.size() + " MCP server(s) readable by the user asking");
		}
		return out.toString();
	}

	/**
	 * The provider the platform searches the web with, by the name the tool that asks to
	 * activate one gives it: the one with settings saved, never its key. It is the
	 * administrators' to read, as the settings of the providers are.
	 */
	@Override
	public String getWebSearchCatalog() {
		final StringBuilder out = new StringBuilder();
		out.append("# Web search\n");
		out.append("The provider the platform searches the web with, for the chats, the deep search and the searching"
				+ " agents. One is active at a time.\n");
		if (!securityService.isCurrentUserAdmin()) {
			out.append(note(0, "the web search provider is read by the administrators"));
			return out.toString();
		}
		final List<String> active = new ArrayList<>();
		try {
			for (ISearchService<?> service : nullSafe(searchServices.getImplementations())) {
				if (service instanceof AbstractWebSearchServiceImpl && service.getProductId() != null
						&& service.isEnabled()) {
					active.add(service.getProductId().toUpperCase(Locale.ROOT));
				}
			}
		} catch (Exception e) {
			LOGGER.error("The web search provider cannot be read", e);
			out.append(note(0, "the web search provider " + NOT_READABLE));
			return out.toString();
		}
		if (active.isEmpty()) {
			out.append(note(0, "no web search provider: the web is not searched yet"));
		}
		for (String provider : active) {
			out.append(new Line(0, "web search").text("provider", provider));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Web search catalog: active provider(s) " + active);
		}
		return out.toString();
	}

	/** Where the server is reached: its address and the path of its endpoint; null for one run as a local process. */
	private static String addressOf(MCPClientConfig server) {
		if (server.getBaseUrl() == null || server.getBaseUrl().isBlank()) {
			return null;
		}
		final String path = server.getTransportType() == MCPTransportType.SSE_LEGACY ? server.getSseEndpoint()
				: server.getMcpEndpoint();
		return path != null && !path.isBlank() ? server.getBaseUrl().strip() + path.strip() : server.getBaseUrl();
	}

	private void writeKnowledgeBase(StringBuilder out, int level, GKnowledgeBase knowledgeBase,
			Map<String, List<GKnowledgeBase>> childs, List<IGContentManagementSystemHandler> handlers,
			Set<String> written) {
		if (!written.add(knowledgeBase.getCode())) {
			// a loop of parents in the stored data: each knowledge base is written once
			return;
		}
		final Line line = new Line(level, "knowledge base").code(knowledgeBase.getCode()).text("description",
				knowledgeBase.getDescription());
		if (knowledgeBase.getObjectSpaceType() == ObjectSpaceType.USERSPACE) {
			line.text("personal space of", knowledgeBase.getUsername() != null ? knowledgeBase.getUsername() : "a user");
		}
		line.flag("read only", knowledgeBase.getReadonly());
		line.text("access", access(knowledgeBase));
		out.append(line);
		final List<GProject> projects;
		try {
			projects = byCode(nullSafe(knowledgeBases.getVisibleProjectsByKnowledgeBaseCode(knowledgeBase.getCode())));
		} catch (RuntimeException e) {
			LOGGER.error("The projects of the knowledge base " + knowledgeBase.getCode() + " cannot be read", e);
			out.append(note(level + 1, "its projects " + NOT_READABLE));
			return;
		}
		final Set<String> projectCodes = new HashSet<>();
		projects.forEach(x -> projectCodes.add(x.getCode()));
		final Map<String, List<GProject>> childProjects = new LinkedHashMap<>();
		final List<GProject> rootProjects = new ArrayList<>();
		for (GProject project : projects) {
			final String parent = project.getParentProjectCode();
			if (parent == null || !projectCodes.contains(parent) || parent.equals(project.getCode())) {
				rootProjects.add(project);
			} else {
				childProjects.computeIfAbsent(parent, x -> new ArrayList<>()).add(project);
			}
		}
		if (projects.isEmpty()) {
			out.append(note(level + 1, "no project"));
		}
		final Set<String> writtenProjects = new HashSet<>();
		for (GProject project : rootProjects) {
			writeProject(out, level + 1, project, childProjects, handlers, writtenProjects);
		}
		for (GKnowledgeBase child : childs.getOrDefault(knowledgeBase.getCode(), List.of())) {
			writeKnowledgeBase(out, level + 1, child, childs, handlers, written);
		}
	}

	private void writeProject(StringBuilder out, int level, GProject project, Map<String, List<GProject>> childs,
			List<IGContentManagementSystemHandler> handlers, Set<String> written) {
		if (!written.add(project.getCode())) {
			return;
		}
		final Line line = new Line(level, "project").code(project.getCode()).text("description",
				project.getDescription());
		line.flag("read only", project.getReadonly());
		line.text("access", access(project));
		out.append(line);
		int dataSources = 0;
		for (IGContentManagementSystemHandler handler : handlers) {
			final String typeCode = handler.getHandledSystemType().getCode();
			final List<GProjectEndpoint> endpoints;
			try {
				endpoints = byCode(readable(dataSourcesOf(handler, project.getCode())));
			} catch (RuntimeException e) {
				LOGGER.error("The data sources of the project " + project.getCode() + " cannot be read from the"
						+ " content handler " + typeCode, e);
				out.append(note(level + 1, "its data sources of system type " + typeCode + " " + NOT_READABLE));
				continue;
			}
			for (GProjectEndpoint endpoint : endpoints) {
				final Line source = new Line(level + 1, "data source").code(endpoint.getCode()).text("description",
						endpoint.getDescription());
				source.text("system type", typeCode);
				source.text("system", systemCodeOf(handler, endpoint));
				source.flag("published", endpoint.getPublished());
				source.flag("read again periodically", endpoint.getSynchPeriodically());
				source.flag("holds personal data", endpoint.getPersonalData());
				source.flag("read only", endpoint.getReadonly());
				source.text("access", access(endpoint));
				out.append(source);
				dataSources++;
			}
		}
		if (dataSources == 0) {
			out.append(note(level + 1, "no data source"));
		}
		for (GProject child : childs.getOrDefault(project.getCode(), List.of())) {
			writeProject(out, level + 1, child, childs, handlers, written);
		}
	}

	/** The content handlers that tell their type, by the code of the type. */
	private List<IGContentManagementSystemHandler> handlersByType() {
		final List<IGContentManagementSystemHandler> handlers = new ArrayList<>();
		for (IGContentManagementSystemHandler handler : nullSafe(contentHandlers.getImplementations())) {
			final GContentManagementSystemType type = handler.getHandledSystemType();
			if (type != null && type.getCode() != null) {
				handlers.add(handler);
			} else {
				LOGGER.warn("Content handler " + handler.getClass().getName() + " left out of the catalog: it tells"
						+ " no type of system");
			}
		}
		handlers.sort(Comparator.comparing(x -> x.getHandledSystemType().getCode()));
		return handlers;
	}

	@SuppressWarnings("unchecked")
	private static List<GContentManagementSystem> systemsOf(IGContentManagementSystemHandler handler) {
		return nullSafe((List<GContentManagementSystem>) handler.getConfigurations());
	}

	/** Declared and stored alike: the handler reads its data sources through their DAO. */
	@SuppressWarnings("unchecked")
	private static List<GProjectEndpoint> dataSourcesOf(IGContentManagementSystemHandler handler, String projectCode) {
		return nullSafe((List<GProjectEndpoint>) handler.findDataSourcesByProject(projectCode));
	}

	@SuppressWarnings("unchecked")
	private static String systemCodeOf(IGContentManagementSystemHandler handler, GProjectEndpoint endpoint) {
		try {
			final GContentManagementSystem system = handler.getSystem(endpoint);
			return system != null ? system.getCode() : null;
		} catch (Exception e) {
			LOGGER.warn("The system of the data source " + endpoint.getCode() + " cannot be told: " + e.getMessage());
			return null;
		}
	}

	/** What the person asking may read: everything for an administrator. */
	private <T extends IAclGrantedResource> List<T> readable(Collection<T> resources) {
		return nullSafe(securityService.filterAclCanDoAction(resources, true, AclGrantType.READ));
	}

	/** Who the ACL of the entry gives it to, grant by grant. */
	private String access(IAclGrantedResource resource) {
		final List<AclGrantDescription> grants;
		try {
			grants = nullSafe(securityService.acl().grantsFor(resource));
		} catch (RuntimeException e) {
			LOGGER.warn("The ACL of an entry of type " + resource.getClass().getSimpleName() + " cannot be described: "
					+ e.getMessage());
			return null;
		}
		final List<String> parts = new ArrayList<>();
		for (AclGrantDescription grant : grants) {
			final AclDescription who = grant.aclDescription();
			final List<String> names = new ArrayList<>();
			if (who.everyone()) {
				names.add("everyone");
			}
			if (who.nobody()) {
				names.add("nobody");
			}
			if (!who.users().isEmpty()) {
				names.add("users " + String.join(", ", who.users()));
			}
			if (!who.groups().isEmpty()) {
				names.add("groups " + String.join(", ", who.groups()));
			}
			parts.add(grant.grant() + " to " + String.join(" and ", names));
		}
		// an entry with no ACL is for the administrators and whoever created it
		String text = parts.isEmpty() ? "the administrators and its creator only" : String.join("; ", parts);
		if (resource instanceof IAclInheritingResource inheriting && Boolean.TRUE.equals(inheriting.getAclInherited())) {
			text += " (taken from its parent)";
		}
		return text;
	}

	private static String model(GObjectRef<?> reference) {
		if (reference == null || reference.getCode() == null) {
			return "the default one";
		}
		return reference.getDescription() != null ? reference.getCode() + " (" + clean(reference.getDescription()) + ")"
				: reference.getCode();
	}

	private static <T extends GBaseObject> List<T> byCode(Collection<T> entries) {
		final List<T> sorted = new ArrayList<>(entries);
		sorted.sort(Comparator.comparing(GBaseObject::getCode, Comparator.nullsLast(Comparator.naturalOrder())));
		return sorted;
	}

	private static <T> List<T> nullSafe(List<T> list) {
		return list != null ? list : List.of();
	}

	private static String join(String separator, String... parts) {
		final List<String> present = new ArrayList<>();
		for (String part : parts) {
			if (part != null && !part.isBlank()) {
				present.add(part.trim());
			}
		}
		return String.join(separator, present);
	}

	/** One line whatever the text holds, so that an entry stays a line. */
	private static String clean(String text) {
		return text.replaceAll("\\s+", " ").trim();
	}

	private static String note(int level, String text) {
		return INDENT.repeat(level) + "(" + text + ")\n";
	}

	/** An entry of a catalog: its kind, then its fields, the empty ones left out. */
	private static final class Line {
		private final StringBuilder text = new StringBuilder();
		private boolean first = true;

		private Line(int level, String kind) {
			text.append(INDENT.repeat(level)).append("- ").append(kind);
		}

		private Line code(String code) {
			return text("code", code);
		}

		private Line text(String name, String value) {
			if (value != null && !value.isBlank()) {
				separator().append(name).append(": ").append(clean(value));
			}
			return this;
		}

		private Line list(String name, Collection<?> values) {
			if (values != null && !values.isEmpty()) {
				final List<String> texts = new ArrayList<>();
				values.forEach(x -> texts.add(String.valueOf(x)));
				text(name, String.join(", ", texts));
			}
			return this;
		}

		/** Written only when true: a flag that is not set says nothing. */
		private Line flag(String name, Boolean value) {
			if (Boolean.TRUE.equals(value)) {
				separator().append(name);
			}
			return this;
		}

		private StringBuilder separator() {
			text.append(first ? " " : " | ");
			first = false;
			return text;
		}

		@Override
		public String toString() {
			return text + "\n";
		}
	}
}
