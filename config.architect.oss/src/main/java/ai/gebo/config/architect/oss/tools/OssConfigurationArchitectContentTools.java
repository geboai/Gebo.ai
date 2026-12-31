/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.tools;

import java.beans.PropertyDescriptor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.BeanUtils;
import org.springframework.core.ResolvableType;
import org.springframework.util.ClassUtils;

import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.architect.agents.tools.AskUserEntityOperationsToolFactory;
import ai.gebo.architecture.architect.agents.tools.DraftedCode;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystemType;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.security.services.IGAclSupport;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;

/**
 * The tools of the configuration architect asking the administrator to insert what
 * the contents of the platform are made of: a knowledge base, a project, a content
 * system and a data source, the last two of each type of system the installation has
 * a content handler of.
 * <p>
 * Every tool opens the form the angular UI registers by the name of the entity, filled
 * with the draft of the agent. For a knowledge base, a project and a data source the
 * agent also says who may read the new entry, by the codes of the users groups and by
 * the usernames: the form opens with that access list, so that the entry is kept to
 * the people it is meant for.
 * <p>
 * The types of system and of data source are the ones of the content handlers, read
 * from the classes each handler is declared for: a handler added to the installation
 * has its tools with no change here. A system is inserted by the fast setup form of
 * its type, which asks only what is needed to connect: the handler tells the request of
 * its fast setup ({@link IGContentManagementSystemHandler#getFastSetupRequestType()}),
 * and the agent drafts the fields that request marks as its to propose, as the name of
 * the system, its address and which variant of the product it is. The administrator
 * writes the credentials.
 * <p>
 * Every entry there is can also be put to the administrator to be changed
 * ({@link #declareUpdateTools}): the tool opens its form, the whole one for a system,
 * and the administrator alone changes the data.
 */
public final class OssConfigurationArchitectContentTools {
	private static final Logger LOGGER = LoggerFactory.getLogger(OssConfigurationArchitectContentTools.class);
	/** The knowledge base as the angular UI names its form: the tool is askUserInsertGKnowledgeBase. */
	public static final String KNOWLEDGE_BASE_ENTITY = "GKnowledgeBase";
	/** The project as the angular UI names its form: the tool is askUserInsertGProject. */
	public static final String PROJECT_ENTITY = "GProject";
	/**
	 * What comes before the name of the class of a system in the name the angular UI
	 * gives its fast setup form, as FastGGlpiSystem: the tool is askUserInsertFastGGlpiSystem.
	 */
	public static final String FAST_SYSTEM_FORM_PREFIX = "Fast";
	/**
	 * The classes of the systems the angular UI has a form of, by their simple name: the
	 * ones with a fast setup form, and the Git servers.
	 */
	static final Set<String> SYSTEM_FORMS = Set.of("GAwsS3System", "GConfluenceSystem", "GGitHubSystem",
			"GGlpiSystem", "GGoogleDriveSystem", "GJiraSystem", "GOpenProjectSystem", "GRedmineSystem",
			"GSharepointContentManagementSystem", "GWebdavContentManagementSystem", "GZammadSystem",
			"GGitContentManagementSystem");
	/**
	 * The classes of the data sources the platform writes by itself, which an
	 * administrator inserts in no form: the space of each user and the ones of the
	 * integration modules.
	 */
	static final Set<String> DATA_SOURCES_OF_THE_PLATFORM = Set.of("GUserspaceProjectEndpoint",
			"GIntegrationProjectEndpoint");
	/**
	 * The field of a data source naming the credential it reads with: no tool tells the
	 * agent which there are, the administrator chooses it in the form.
	 */
	private static final List<DraftedCode> DATA_SOURCE_CODES = List
			.of(DraftedCode.chosenByTheUser("identityCode", "credential"));
	/**
	 * What the form of a saved data source does not change, for the ones whose contents are
	 * chosen in a tree: told to the model, which would send the administrator to change them.
	 */
	static final String CONTENTS_FIXED_ONCE_SAVED = "The form changes its description, its schedule, who reads it and"
			+ " its other options. It does not change the system it reads nor the contents selected in it (folders,"
			+ " sites, spaces, projects): they are fixed at the first save, and the form only shows them. To read"
			+ " other contents ask to insert another data source in the same project instead of calling this tool.";
	private static final String KNOWLEDGE_BASE_DESCRIPTION = "knowledge base";
	private static final String PROJECT_DESCRIPTION = "project of a knowledge base";

	private OssConfigurationArchitectContentTools() {
	}

	/**
	 * The tools asking to insert, in the order the entries are inserted in: the knowledge base and the
	 * project, then the systems and the data sources of the types of the handlers given,
	 * by the code of their type.
	 *
	 * @param access   tells whether the entries a draft names by their code exist and the
	 *                 administrator may work on them
	 * @param acl      turns who the agent names into the access list of the new entry
	 * @param handlers the content handlers of the installation; null counts as none
	 */
	public static List<ToolCallback> declareInsertTools(IEntityOperationAccessService access, IGAclSupport acl,
			Collection<? extends IGContentManagementSystemHandler> handlers) {
		final List<ToolCallback> tools = new ArrayList<>();
		tools.add(AskUserEntityOperationsToolFactory.declareAskUserInsertTool(GKnowledgeBase.class,
				KNOWLEDGE_BASE_ENTITY, KNOWLEDGE_BASE_DESCRIPTION, access, false, acl));
		tools.add(AskUserEntityOperationsToolFactory.declareAskUserInsertTool(GProject.class, PROJECT_ENTITY,
				PROJECT_DESCRIPTION, access, false, acl));
		final List<HandledTypes> types = typesOf(handlers);
		for (HandledTypes type : types) {
			if (type.system() != null && type.fastSetupRequest() != null) {
				tools.add(AskUserEntityOperationsToolFactory.declareAskUserInsertTool(type.fastSetupRequest(),
						FAST_SYSTEM_FORM_PREFIX + type.system().getSimpleName(), "system of type " + type.name(),
						access, false));
			}
		}
		for (HandledTypes type : types) {
			if (type.dataSource() != null
					&& !DATA_SOURCES_OF_THE_PLATFORM.contains(type.dataSource().getSimpleName())) {
				tools.add(AskUserEntityOperationsToolFactory.declareAskUserInsertTool(type.dataSource(),
						type.dataSource().getSimpleName(), "data source of the system type " + type.name(),
						namingDeclaredSystems(access, handlers), false, acl, DATA_SOURCE_CODES));
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Content tools of the configuration architect, from " + types.size() + " content handler(s): "
					+ tools.stream().map(x -> x.getToolDefinition().name()).toList());
		}
		return tools;
	}

	/**
	 * What a data source may name: also a system declared in the configuration of the
	 * installation, which is not among the stored entities the access service looks in.
	 */
	private static IEntityOperationAccessService namingDeclaredSystems(IEntityOperationAccessService access,
			Collection<? extends IGContentManagementSystemHandler> handlers) {
		return (type, code) -> access.isCanChange(type, code)
				|| GContentManagementSystem.class.isAssignableFrom(type) && isDeclaredSystem(type, code, handlers);
	}

	private static boolean isDeclaredSystem(Class<?> type, String code,
			Collection<? extends IGContentManagementSystemHandler> handlers) {
		for (IGContentManagementSystemHandler<?, ?, ?> handler : handlers) {
			if (handler != null && handler.isDeclaredInConfiguration(code)
					&& type.isInstance(handler.findConfiguration(code))) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("The system " + code + " a data source names is declared in the configuration");
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * The tools asking to change an entry there is, named by its code, in the order of
	 * {@link #declareInsertTools}: the knowledge base and the project, then the systems
	 * that have a form and the data sources of the types of the handlers given.
	 *
	 * @param access   tells whether the entry named exists and the administrator may change it
	 * @param handlers the content handlers of the installation; null counts as none
	 */
	public static List<ToolCallback> declareUpdateTools(IEntityOperationAccessService access,
			Collection<? extends IGContentManagementSystemHandler> handlers) {
		final List<ToolCallback> tools = new ArrayList<>();
		tools.add(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(GKnowledgeBase.class,
				KNOWLEDGE_BASE_ENTITY, KNOWLEDGE_BASE_DESCRIPTION, access, false));
		tools.add(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(GProject.class, PROJECT_ENTITY,
				PROJECT_DESCRIPTION, access, false));
		final List<HandledTypes> types = typesOf(handlers);
		for (HandledTypes type : types) {
			if (type.system() != null && SYSTEM_FORMS.contains(type.system().getSimpleName())) {
				tools.add(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(type.system(),
						type.system().getSimpleName(), "system of type " + type.name(), access, false));
			}
		}
		for (HandledTypes type : types) {
			if (type.dataSource() != null
					&& !DATA_SOURCES_OF_THE_PLATFORM.contains(type.dataSource().getSimpleName())) {
				tools.add(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(type.dataSource(),
						type.dataSource().getSimpleName(), "data source of the system type " + type.name(), access,
						false, isContentsChosenInATree(type.dataSource()) ? CONTENTS_FIXED_ONCE_SAVED : null));
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Content update tools of the configuration architect, from " + types.size()
					+ " content handler(s): " + tools.stream().map(x -> x.getToolDefinition().name()).toList());
		}
		return tools;
	}

	/**
	 * Whether the contents of a data source are chosen in the tree of its system: it then
	 * has the list of the elements chosen, whatever the name of the field.
	 */
	static boolean isContentsChosenInATree(Class<? extends GProjectEndpoint> dataSource) {
		for (PropertyDescriptor property : BeanUtils.getPropertyDescriptors(dataSource)) {
			if (property.getReadMethod() != null
					&& VFilesystemReference.class.equals(ResolvableType.forMethodReturnType(property.getReadMethod(), dataSource)
							.asCollection().resolveGeneric(0))) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("The contents of a " + dataSource.getSimpleName() + " are chosen in a tree, in its field "
							+ property.getName() + ": fixed once it is saved");
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * What a content handler is declared for: the type it handles, its systems, its data
	 * sources and the request of the fast setup of a system, null when the type has none.
	 */
	private record HandledTypes(String code, String description, Class<? extends GContentManagementSystem> system,
			Class<? extends GProjectEndpoint> dataSource, Class<?> fastSetupRequest) {
		/** How the type is called for the model, which reads its code in the catalog, and for the people. */
		private String name() {
			return description != null && !description.isBlank() ? code + " (" + description.strip() + ")" : code;
		}
	}

	private static List<HandledTypes> typesOf(Collection<? extends IGContentManagementSystemHandler> handlers) {
		final List<HandledTypes> types = new ArrayList<>();
		if (handlers == null) {
			return types;
		}
		for (IGContentManagementSystemHandler<?, ?, ?> handler : handlers) {
			final GContentManagementSystemType type = handler != null ? handler.getHandledSystemType() : null;
			if (type == null || type.getCode() == null || type.getCode().isBlank()) {
				continue;
			}
			final ResolvableType declared = ResolvableType.forClass(ClassUtils.getUserClass(handler))
					.as(IGContentManagementSystemHandler.class);
			final Class<?> system = declared.getGeneric(0).resolve();
			final Class<?> dataSource = declared.getGeneric(1).resolve();
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Content handler " + handler.getClass().getName() + " of type " + type.getCode()
						+ ": systems " + (system != null ? system.getName() : null) + ", data sources "
						+ (dataSource != null ? dataSource.getName() : null) + ", fast setup request "
						+ (handler.getFastSetupRequestType() != null ? handler.getFastSetupRequestType().getName()
								: null));
			}
			types.add(new HandledTypes(type.getCode(), type.getDescription(),
					system != null && GContentManagementSystem.class.isAssignableFrom(system)
							? system.asSubclass(GContentManagementSystem.class)
							: null,
					dataSource != null && GProjectEndpoint.class.isAssignableFrom(dataSource)
							? dataSource.asSubclass(GProjectEndpoint.class)
							: null,
					handler.getFastSetupRequestType()));
		}
		types.sort(Comparator.comparing(HandledTypes::code));
		return types;
	}
}
