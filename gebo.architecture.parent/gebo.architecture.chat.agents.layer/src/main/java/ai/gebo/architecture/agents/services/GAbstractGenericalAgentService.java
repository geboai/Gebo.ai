package ai.gebo.architecture.agents.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Vector;
import java.util.function.Consumer;

import ai.gebo.architecture.agents.config.AgentsToolsAutoMountingConfig;
import ai.gebo.architecture.agents.services.AgentPromptTemplateParams;
import ai.gebo.architecture.agents.services.INotificationSink.NotificationObject;
import ai.gebo.architecture.ai.service.IGToolCallbackSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.tool.ToolCallback;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import ai.gebo.acl.AclGrantType;
import ai.gebo.architecture.agents.model.AgentCapabilities;
import ai.gebo.architecture.agents.model.AgentCapabilityResource;
import ai.gebo.architecture.agents.model.AgentInlineTools;
import ai.gebo.architecture.agents.model.AgentMountedTools;
import ai.gebo.architecture.agents.model.AgentPrivateSessionContext;
import ai.gebo.architecture.agents.model.AgentProducedSessionContribution;
import ai.gebo.architecture.agents.model.AgentsCollaborationSessionContext;
import ai.gebo.architecture.agents.model.AgentsExchangeMessage;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentRole;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.model.RuntimeAgentInfos;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.ToolsCategory;
import ai.gebo.architecture.ai.model.ITokensCountable;
import ai.gebo.architecture.ai.model.AIToolsAndResourcesLibraryInstance;
import ai.gebo.architecture.ai.model.ToolReference;
import ai.gebo.architecture.ai.model.LibraryToolCollision;
import ai.gebo.architecture.ai.model.AIToolsAndResourcesLibraryType;
import ai.gebo.architecture.ai.service.IGAIToolsLibraryInstancesService;
import ai.gebo.architecture.ai.service.LibraryToolCollisions;
import ai.gebo.architecture.ai.service.IGDocumentContentRenderer;
import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import ai.gebo.llms.abstraction.layer.services.BaseLLMSInvokingService;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGChatModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableChatModel.ChatModelConfigOptions;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ToolCallsListener;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.ReactiveIdentityUtil;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@AllArgsConstructor
public abstract class GAbstractGenericalAgentService extends BaseLLMSInvokingService implements IGGenericAgentService {
	public static final String NOTIFY_USER_TOOL_DESCRIPTION = "Tool to interactively notify user of your actual decisions or actions, use short notifications message";
	public static final String NOTIFY_USER_TOOL = "notifyUser";
	public static final String USE_NOTIFY_USER_TOOL_PROMPT_PART = "You are allowed to call the tool: "
			+ NOTIFY_USER_TOOL
			+ " to notify user regarding your actions and decision, be concise and do it from 1 to 4 times.";
	protected final Logger LOGGER = LoggerFactory.getLogger(getClass());
	/**
	 * Logger used by the {@code static} helpers of this class, which have no
	 * instance and therefore cannot use the per-instance {@link #LOGGER}.
	 */
	protected static final Logger STATIC_LOGGER = LoggerFactory.getLogger(GAbstractGenericalAgentService.class);
	protected final IGChatModelRuntimeConfigurationDao chatModelsDao;
	protected final IGToolCallbackSourceRepositoryPattern toolsRepositoryPattern;
	protected final IGPromptConfigDao promptsDao;
	protected final IGRuntimeBinder runtimeBinder;
	protected final IGSecurityService securityService;
	protected final IAgentRoleDao agentRoleDao;
	protected final IGDocumentContentRendererProvider rendererFactory;

	@Override
	public List<GAgentConfig> getAccessibleConfigurations() {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin getAccessibleConfigurations() agent service id:" + getId());
		}
		IAgentConfigDao configsDao = runtimeBinder.getImplementationOf(IAgentConfigDao.class);
		List<GAgentConfig> configs = configsDao.findByAgentServiceId(getId());
		List<GAgentConfig> accessible = securityService.filterCanDoAction(configs, true, AclGrantType.EXECUTE);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End getAccessibleConfigurations() agent service id:" + getId() + " found:"
					+ (configs != null ? configs.size() : 0) + " accessible:"
					+ (accessible != null ? accessible.size() : 0));
		}
		if (LOGGER.isTraceEnabled() && accessible != null) {
			for (GAgentConfig config : accessible) {
				LOGGER.trace("Accessible agent configuration: " + (config != null ? config.getCode() : null));
			}
		}
		return accessible;
	}

	/**
	 * Base capabilities descriptor shared by every concrete agent: the agent
	 * description as the summary plus the tools the configuration enables (the
	 * explicitly enabled functions, or every registered tool when the configuration
	 * subscribes to all of them). Concrete agents call {@code super} and enrich the
	 * returned descriptor with their specific capabilities and catalogs.
	 */
	/**
	 * A tool-call listener that reports each executed tool to the user as it happens.
	 * <p>
	 * The framework records tool calls after they return, so the notification is
	 * necessarily past tense ("used tool: X") rather than "calling..."; there is no
	 * pre-call seam to hook. The {@code notifyUser} tool is skipped: it is the model
	 * talking to the user directly, and announcing "used tool: notifyUser" around that
	 * would be noise about the notification mechanism itself. When the persona may not
	 * notify, or there is no sink, the listener is the plain collecting one.
	 */
	protected ToolCallsListener notifyingToolCallsListener(AgentNetworkParticipant contextAgentPersona,
			INotificationSink notificationSink) {
		return notifyingToolCallsListener(contextAgentPersona, notificationSink, null);
	}

	/**
	 * The same notifying listener, forwarding every call it records to the given
	 * request level listener (see {@link #agentToolCallsListener(IChatRequestContext)}).
	 */
	protected ToolCallsListener notifyingToolCallsListener(AgentNetworkParticipant contextAgentPersona,
			INotificationSink notificationSink, ToolCallsListener requestListener) {
		if (notificationSink == null || contextAgentPersona == null || !contextAgentPersona.isAllowedToNotifyUser()) {
			return ToolCallsListener.childOf(requestListener, null);
		}
		final String agentName = contextAgentPersona.getNetworkAgentName();
		return ToolCallsListener.childOf(requestListener, executed -> {
			if (executed == null || GAbstractGenericalAgentService.NOTIFY_USER_TOOL.equals(executed.getName())) {
				return;
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Notifying tool use to the user: agent:" + agentName + " tool:" + executed.getName());
			}
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("<TOOL_USE agent=" + agentName + " tool=" + executed.getName() + ">");
				LOGGER.trace("input:" + executed.getToolInput());
				LOGGER.trace("</TOOL_USE>");
			}
			notificationSink.next("Agent: " + agentName + " used tool: " + executed.getName(),
					INotificationSink.NotificationObject.NotificationType.INFO);
		});
	}

	/**
	 * The listener of this agent's own tool calls (its loop history, its notifications),
	 * forwarding each call to the listener of the user request the context carries, so
	 * the request collects the calls of every agent of the network. The agent must call
	 * its model with {@code IChatRequestContext.forAgent(context, listener)}: the model
	 * wraps the tools with the listener of the context it is called with.
	 */
	protected ToolCallsListener agentToolCallsListener(IChatRequestContext chatRequestContext) {
		final ToolCallsListener requestListener = chatRequestContext != null
				? chatRequestContext.getToolCallListener()
				: null;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Agent service id:" + getId() + " records its tool calls"
					+ (requestListener != null ? " for the user request" : " without a request level recorder"));
		}
		return ToolCallsListener.childOf(requestListener, null);
	}

	@Override
	public AgentCapabilities getAgentCapabilities(GAgentConfig agentConfig) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Building base agent capabilities for service id:" + getId() + " agentConfig code:"
					+ (agentConfig != null ? agentConfig.getCode() : null));
		}
		AgentCapabilities capabilities = new AgentCapabilities(getDescription());
		appendConfiguredTools(capabilities, agentConfig);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Base agent capabilities for service id:" + getId() + " advertise "
					+ capabilities.getTools().size() + " tool(s)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_CAPABILITIES service=" + getId() + ">");
			LOGGER.trace(renderAgentCapabilities(capabilities, true));
			LOGGER.trace("</AGENT_CAPABILITIES>");
		}
		return capabilities;
	}

	/**
	 * Adds the tools/functions reachable with the given configuration to the
	 * capabilities descriptor. Mirrors the tool selection performed in
	 * {@link #getAgentModel(GAgentConfig, ToolCallsListener, INotificationSink, ReactiveIdentityUtil, List)}:
	 * when {@code subscribeAllTools} is set every registered tool is advertised
	 * (with its description), otherwise the explicitly enabled functions are, in
	 * both cases together with the tools of the sources the configuration mounts on
	 * top ({@link GAgentConfig#getAdditionalToolSources()}), the ones its libraries
	 * declare ({@link GAgentConfig#getLibraryTypeIds()}) and the ones declared in code
	 * for it ({@link GAgentConfig#getInlineTools()}).
	 */
	protected void appendConfiguredTools(AgentCapabilities capabilities, GAgentConfig agentConfig) {
		if (agentConfig == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("appendConfiguredTools(...) skipped: no agent configuration");
			}
			return;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin appendConfiguredTools(...) agentConfig code:" + agentConfig.getCode()
					+ " subscribeAllTools:" + agentConfig.getSubscribeAllTools() + " enabledFunctions:"
					+ (agentConfig.getEnabledFunctions() != null ? agentConfig.getEnabledFunctions().size() : 0));
		}
		if (Boolean.TRUE.equals(agentConfig.getSubscribeAllTools())) {
			List<ToolCallback> toolsList = toolsRepositoryPattern.getTools();
			if (toolsList != null) {
				// Auto-mounting advertises the tools the agent mounts: every registered tool
				// but the ones this agent keeps out of automatic mounting.
				Set<String> mountedNames = new HashSet<>(resolveMountedToolNames(agentConfig, toolsList));
				for (ToolCallback tool : toolsList) {
					if (tool == null || tool.getToolDefinition() == null
							|| !mountedNames.contains(tool.getToolDefinition().name())) {
						continue;
					}
					if (LOGGER.isTraceEnabled()) {
						LOGGER.trace("Auto mounted tool: " + tool.getToolDefinition().name() + " description: "
								+ tool.getToolDefinition().description());
					}
					capabilities.addTool(AgentCapabilityResource.of(tool.getToolDefinition().name(),
							tool.getToolDefinition().name(), tool.getToolDefinition().description()));
				}
			}
		} else {
			for (String functionName : resolveMountedToolNames(agentConfig, null)) {
				if (functionName != null && !functionName.isBlank()) {
					if (LOGGER.isTraceEnabled()) {
						LOGGER.trace("Explicitly enabled tool: " + functionName);
					}
					capabilities.addTool(AgentCapabilityResource.of(functionName, functionName, null));
				}
			}
		}
		final Set<String> advertised = new HashSet<>(
				capabilities.getTools().stream().map(AgentCapabilityResource::getCode).toList());
		for (AIToolsAndResourcesLibraryType library : configuredLibraryTypes(agentConfig)) {
			for (ToolReference tool : library.getTools() != null ? library.getTools() : List.<ToolReference>of()) {
				if (tool != null && tool.getName() != null && advertised.add(tool.getName())) {
					capabilities.addTool(AgentCapabilityResource.of(tool.getName(), tool.getName(), tool.getDescription()));
				}
			}
		}
		if (AgentInlineTools.declaredBy(agentConfig)) {
			for (AgentInlineTools.InlineTool tool : agentConfig.getInlineTools().getTools()) {
				if (advertised.add(tool.name())) {
					if (LOGGER.isTraceEnabled()) {
						LOGGER.trace("Tool declared in code: " + tool.name() + " description: " + tool.description());
					}
					capabilities.addTool(AgentCapabilityResource.of(tool.name(), tool.name(), tool.description()));
				}
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End appendConfiguredTools(...) agentConfig code:" + agentConfig.getCode()
					+ " advertised tools:" + capabilities.getTools().size());
		}
	}

	/**
	 * Removes from an auto-mounted tool-name list every tool configured to be kept
	 * out of automatic mounting. Used wherever an agent that enables tools auto
	 * mounting ({@code subscribeAllTools == true}) expands its tool set to all
	 * registered tools.
	 */
	protected List<String> filterAutoMountedTools(List<String> toolNames) {
		if (toolNames == null || toolNames.isEmpty()) {
			return toolNames;
		}
		Set<String> excluded = autoMountExcludedToolNames();
		if (excluded.isEmpty()) {
			return toolNames;
		}
		List<String> filtered = new ArrayList<String>(toolNames.size());
		for (String name : toolNames) {
			if (!excluded.contains(name)) {
				filtered.add(name);
			}
		}
		if (LOGGER.isDebugEnabled() && filtered.size() != toolNames.size()) {
			LOGGER.debug("Auto tool mounting excluded " + (toolNames.size() - filtered.size())
					+ " tool(s) for agent service id:" + getId());
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Auto mounted tool names for agent service id:" + getId() + " : " + filtered);
		}
		return filtered;
	}

	/**
	 * Removes from an auto-mounted tool-name list every tool of the sources the agent
	 * configuration itself leaves out ({@link GAgentConfig#getExcludedToolSources()}).
	 * Unlike the system-wide exclusions, these are the configuration's own choice, so
	 * they apply to every agent service, the ones mounting the system-wide exclusions
	 * anyway included.
	 */
	protected List<String> withoutConfiguredExcludedSources(GAgentConfig agentConfig, List<String> toolNames) {
		if (toolNames == null || toolNames.isEmpty() || agentConfig == null
				|| agentConfig.getExcludedToolSources() == null || agentConfig.getExcludedToolSources().isEmpty()) {
			return toolNames;
		}
		Set<String> excluded = toolNamesOfSources(agentConfig.getExcludedToolSources());
		if (excluded.isEmpty()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Agent config code:" + agentConfig.getCode() + " excludes the tool sources "
						+ agentConfig.getExcludedToolSources() + " but none of them exports a tool");
			}
			return toolNames;
		}
		List<String> filtered = new ArrayList<String>(toolNames.size());
		for (String name : toolNames) {
			if (!excluded.contains(name)) {
				filtered.add(name);
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Agent config code:" + agentConfig.getCode() + " leaves out " + (toolNames.size() - filtered.size())
					+ " tool(s) of its excluded tool sources " + agentConfig.getExcludedToolSources()
					+ " for agent service id:" + getId());
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Tool names left out by the excluded tool sources of agent config code:"
					+ agentConfig.getCode() + " : " + excluded);
		}
		return filtered;
	}

	/**
	 * The names of the tools the configuration mounts on this agent's model, the one
	 * rule every mounting path of the agent follows: with {@code subscribeAllTools}
	 * every registered tool but the ones this agent keeps out of automatic mounting
	 * (see {@link #filterAutoMountedTools(List)}) and without the tools of the
	 * sources the configuration leaves out (see
	 * {@link #withoutConfiguredExcludedSources(GAgentConfig, List)}), otherwise
	 * exactly the enabled functions. With no registered tools to subscribe the
	 * enabled functions are kept. The tools of the libraries are not among them: they
	 * are not registered, a run binds them (see
	 * {@link #reclaimTheLibrariesOfTheConversation(IChatRequestContext, GAgentConfig)}),
	 * and neither are the ones declared in code for the agent (see
	 * {@link #withTheInlineTools(GAgentConfig, List)}).
	 *
	 * @param registeredTools the registered tools, read only when the configuration
	 *                        subscribes all of them
	 */
	protected List<String> resolveMountedToolNames(GAgentConfig agentConfig, List<ToolCallback> registeredTools) {
		List<String> names = agentConfig.getEnabledFunctions() != null
				? new ArrayList<String>(agentConfig.getEnabledFunctions())
				: new ArrayList<String>();
		if (Boolean.TRUE.equals(agentConfig.getSubscribeAllTools()) && registeredTools != null) {
			names = new ArrayList<String>(filterAutoMountedTools(registeredTools.stream()
					.filter(x -> x != null && x.getToolDefinition() != null)
					.map(x -> x.getToolDefinition().name()).toList()));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Agent service id:" + getId() + " subscribes ALL tools, resolved " + names.size()
						+ " functions after auto-mount exclusions");
			}
			names = new ArrayList<String>(withoutConfiguredExcludedSources(agentConfig, names));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Agent service id:" + getId() + " agent config code:" + agentConfig.getCode()
						+ " mounts " + names.size() + " function(s) after its own excluded tool sources");
			}
		}
		names = new ArrayList<String>(withTheConfiguredAdditionalSources(agentConfig, names));
		return names;
	}

	/**
	 * What an agent entering its execution has from the libraries its configuration
	 * names: the context it works in, told what each library holds, and the tools of
	 * the instances it holds, to mount on its model, and what they add to its prompt
	 * (see {@link AgentAdditionalRules}).
	 */
	public record AgentLibraries(IChatRequestContext context, List<ToolCallback> tools, String rules) {
		public AgentLibraries(IChatRequestContext context, List<ToolCallback> tools) {
			this(context, tools, "");
		}
	}

	/**
	 * The prompt the agent works on in this turn, given the one it resolved: what the
	 * libraries it holds add to the prompt goes where {@code createAgentTemplateParams}
	 * finds it, and a prompt that does not name the slot gets it in a copy.
	 */
	protected GPromptTemplateConfig promptOfTheTurn(GPromptTemplateConfig prompt, AgentLibraries libraries,
			AgentPrivateSessionContext<?, ?> mySessionContext) {
		final String rules = libraries != null ? libraries.rules() : "";
		// an agent holding libraries is told of the files their tools wrote in the conversation
		final boolean holdsLibraries = libraries != null && libraries.tools() != null && !libraries.tools().isEmpty();
		if (mySessionContext != null) {
			mySessionContext.setAdditionalRules(rules);
			mySessionContext.setConversationFilesContext(holdsLibraries ? libraries.context() : null);
		}
		// where the prompt names no place for those files, the additional rules slot takes them
		final boolean filesInTheSlot = holdsLibraries && prompt != null
				&& !prompt.getPlaceholders().containsKey(AgentPromptTemplateParams.CONVERSATION_FILES_TEMPLATE_PARAM);
		return AgentAdditionalRules.withSlot(prompt, rules, filesInTheSlot);
	}

	/** Who tells the agents of the files of their conversation; null in an installation without it. */
	protected ConversationFilesRenderer conversationFilesRenderer() {
		try {
			return runtimeBinder != null ? runtimeBinder.getImplementationOf(ConversationFilesRenderer.class) : null;
		} catch (RuntimeException none) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The agents are not told of the files of their conversation: " + none);
			}
			return null;
		}
	}

	/**
	 * The files the tools of the conversation wrote, as the agent of this private
	 * context is told of them within its budget of tokens; null when it holds no
	 * library or there are none.
	 */
	protected String conversationFilesText(AgentPrivateSessionContext<?, ?> mySessionContext, int tokenBudget) {
		final IChatRequestContext context = mySessionContext != null ? mySessionContext.getConversationFilesContext()
				: null;
		final ConversationFilesRenderer renderer = context != null ? conversationFilesRenderer() : null;
		return renderer != null ? renderer.render(context, tokenBudget) : null;
	}

	/** Who keeps the library instances; null in an installation keeping none. */
	private IGAIToolsLibraryInstancesService libraryInstances() {
		try {
			return runtimeBinder != null ? runtimeBinder.getImplementationOf(IGAIToolsLibraryInstancesService.class)
					: null;
		} catch (RuntimeException none) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("No library instances are kept in this installation: " + none);
			}
			return null;
		}
	}

	/**
	 * Reserves for the conversation the handles of the libraries the configuration
	 * mounts, as the network starts a run: the agents of the run then reclaim what is
	 * recorded already, whatever the order they work in. No instance is allocated.
	 */
	@Override
	public void initializeForRun(IChatRequestContext chatRequestContext, GAgentConfig agentConfig) {
		final List<String> libraryTypeIds = libraryTypeIdsOf(agentConfig);
		if (chatRequestContext == null || chatRequestContext.getSessionID() == null || agentConfig == null
				|| libraryTypeIds.isEmpty()) {
			return;
		}
		final IGAIToolsLibraryInstancesService instances = libraryInstances();
		if (instances == null) {
			return;
		}
		instances.reserve(chatRequestContext.getSessionID(), libraryTypeIds);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Agent config code:" + agentConfig.getCode() + " initialized for a run of conversation:"
					+ chatRequestContext.getSessionID() + ": the handles of its library types " + libraryTypeIds
					+ " are reserved, for agent service id:" + getId());
		}
	}

	/**
	 * Reclaims from the conversation the libraries the configuration names: the
	 * instances the conversation holds of those types, created for it when it holds
	 * none yet. Their tools, bound to the resources of the instances, are the only
	 * way a tool of a library reaches a model; what each instance holds is added to
	 * the rules the agent follows. No tools and the same context when the agent names
	 * no library and its service implies none ({@link #libraryTypeIdsOf(GAgentConfig)}),
	 * when there is no conversation to hold them or when this installation keeps no
	 * library instances.
	 */
	protected AgentLibraries reclaimTheLibrariesOfTheConversation(IChatRequestContext chatRequestContext,
			GAgentConfig agentConfig) {
		final AgentLibraries none = new AgentLibraries(chatRequestContext, List.of());
		final List<String> libraryTypeIds = libraryTypeIdsOf(agentConfig);
		if (chatRequestContext == null || agentConfig == null || libraryTypeIds.isEmpty()) {
			return none;
		}
		final IGAIToolsLibraryInstancesService instances = libraryInstances();
		if (instances == null) {
			LOGGER.warn("Agent config code:" + agentConfig.getCode() + " mounts the library types "
					+ libraryTypeIds + " but this installation keeps no library instances: it works"
					+ " without their tools");
			return none;
		}
		final Map<String, AIToolsAndResourcesLibraryInstance> held = instances.reclaim(chatRequestContext.getSessionID(),
				libraryTypeIds);
		if (held == null || held.isEmpty()) {
			LOGGER.warn("Agent config code:" + agentConfig.getCode() + " mounts the library types " + libraryTypeIds
					+ " but conversation:" + chatRequestContext.getSessionID()
					+ " holds no instance of them: it works without their tools");
			return none;
		}
		final List<ToolCallback> tools = instances.toolsOf(held);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Agent config code:" + agentConfig.getCode() + " enters its execution in conversation:"
					+ chatRequestContext.getSessionID() + " with " + held.size() + " library instance(s): " + held.keySet()
					+ " and " + tools.size() + " tool(s) of them, for agent service id:" + getId());
		}
		return new AgentLibraries(chatRequestContext.withRulesToFollow(instances.describe(held)), tools,
				AgentAdditionalRules.of(instances.typesOf(held.keySet())));
	}

	/**
	 * The library types the agent mounts that this installation has, for whoever
	 * shows what an agent mounts with no run: a library comes in block, so what its
	 * type declares is what the agent gets.
	 */
	protected List<AIToolsAndResourcesLibraryType> configuredLibraryTypes(GAgentConfig agentConfig) {
		final List<String> libraryTypeIds = libraryTypeIdsOf(agentConfig);
		if (agentConfig == null || libraryTypeIds.isEmpty()) {
			return List.of();
		}
		final IGAIToolsLibraryInstancesService instances = libraryInstances();
		return instances != null ? instances.typesOf(libraryTypeIds) : List.of();
	}

	/**
	 * The library types an agent mounts ({@link GAgentLibraryTypes#mountedBy}): the
	 * ones its configuration names, every one the installation has when it mounts
	 * every library, then the ones this service implies for every agent running on it
	 * ({@link #getImpliedLibraryTypeIds()}), each once; empty when there are none.
	 */
	protected List<String> libraryTypeIdsOf(GAgentConfig agentConfig) {
		final IGAIToolsLibraryInstancesService instances = agentConfig != null
				&& Boolean.TRUE.equals(agentConfig.getSubscribeAllLibraries()) ? libraryInstances() : null;
		final List<String> ids = libraryTypeIdsOf(agentConfig, instances != null ? instances.installedTypes() : null);
		if (LOGGER.isDebugEnabled() && instances != null) {
			LOGGER.debug("Agent config code:" + agentConfig.getCode() + " mounts every library but "
					+ agentConfig.getExcludedLibraryTypeIds() + ": " + ids);
		}
		return ids;
	}

	/**
	 * The tools no tool source registers that a run of the agent mounts: the tools of
	 * the libraries it holds in the run, then the ones declared in code for it
	 * ({@link GAgentConfig#getInlineTools()}), the only way such a tool reaches a
	 * model. A tool declared in code having the name of a library tool is left out,
	 * the library's being bound to the resources of the run: an error of the
	 * declaration, logged as such.
	 *
	 * @param libraryTools the tools of the libraries the agent holds in this run, as
	 *                     {@link #reclaimTheLibrariesOfTheConversation(IChatRequestContext, GAgentConfig)}
	 *                     gives them
	 */
	protected List<ToolCallback> withTheInlineTools(GAgentConfig agentConfig, List<ToolCallback> libraryTools) {
		final List<ToolCallback> bound = new ArrayList<ToolCallback>(
				libraryTools != null ? libraryTools : List.<ToolCallback>of());
		if (!AgentInlineTools.declaredBy(agentConfig)) {
			return bound;
		}
		final Set<String> taken = new HashSet<String>();
		for (ToolCallback tool : bound) {
			taken.add(tool.getToolDefinition().name());
		}
		int added = 0;
		for (ToolCallback tool : agentConfig.getInlineTools().getToolCallbacks()) {
			final String name = tool.getToolDefinition().name();
			if (!taken.add(name)) {
				LOGGER.error("Tool name collision on agent config code:" + agentConfig.getCode() + ": the tool:" + name
						+ " declared in code is left out, a library tool of the run has its name");
				continue;
			}
			bound.add(tool);
			added++;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Agent config code:" + agentConfig.getCode() + " mounts " + added + " of its "
					+ agentConfig.getInlineTools().getToolNames().size() + " tool(s) declared in code, for agent service id:"
					+ getId());
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Tools declared in code of agent config code:" + agentConfig.getCode() + " : "
					+ agentConfig.getInlineTools().getToolNames());
		}
		return bound;
	}

	/**
	 * The names the model of a run declares: the ones the configuration mounts and the
	 * ones of the tools the run bound, the library tools and the ones declared in code
	 * (see {@link #withTheInlineTools(GAgentConfig, List)}). A bound tool having the
	 * name of a tool the configuration mounts takes its place, which is an error of the
	 * configuration and is logged as such.
	 */
	protected List<String> withTheBoundLibraryTools(GAgentConfig agentConfig, List<String> toolNames,
			List<ToolCallback> boundTools) {
		if (boundTools == null || boundTools.isEmpty()) {
			return toolNames;
		}
		final AgentInlineTools inlineTools = agentConfig != null ? agentConfig.getInlineTools() : null;
		final List<String> mounted = new ArrayList<String>(toolNames != null ? toolNames : List.of());
		boolean collision = false;
		for (ToolCallback tool : boundTools) {
			final String name = tool.getToolDefinition().name();
			if (!mounted.contains(name)) {
				mounted.add(name);
			} else if (inlineTools != null && inlineTools.find(name) == tool) {
				LOGGER.error("Tool name collision on agent config code:" + agentConfig.getCode() + ": the tool:" + name
						+ " declared in code takes the place of the mounted tool of its name");
			} else {
				collision = true;
			}
		}
		if (collision) {
			logToolCollisions(agentConfig);
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Tool names with the bound tools of agent config code:" + agentConfig.getCode() + " : "
					+ mounted);
		}
		return mounted;
	}

	/** The collisions with the tool sources; the ones between libraries are logged where the tools are bound. */
	private void logToolCollisions(GAgentConfig agentConfig) {
		try {
			for (LibraryToolCollision collision : getMountedTools(agentConfig).getCollisions()) {
				if (collision.getShadowedSourceId() != null) {
					LOGGER.error("Tool name collision on agent config code:" + agentConfig.getCode() + ": "
							+ collision.written());
				}
			}
		} catch (RuntimeException unreadable) {
			LOGGER.error("Tool name collision on agent config code:" + agentConfig.getCode()
					+ ": a library tool takes the place of a mounted tool, which could not be told", unreadable);
		}
	}

	/**
	 * Adds back the tools of the sources the configuration mounts on top of what it
	 * would otherwise reach ({@link GAgentConfig#getAdditionalToolSources()}): the
	 * families of tools an installation keeps out of automatic mounting because only
	 * some agents are meant to operate them. It is the last word on the tool set,
	 * since an agent mounting every registered tool has no other way to an excluded
	 * one - the automatic mounting replaces the tools selected by name. What the
	 * configuration itself excludes is not added back: an agent does not contradict
	 * itself.
	 */
	protected List<String> withTheConfiguredAdditionalSources(GAgentConfig agentConfig, List<String> toolNames) {
		if (agentConfig == null || agentConfig.getAdditionalToolSources() == null
				|| agentConfig.getAdditionalToolSources().isEmpty()) {
			return toolNames;
		}
		Set<String> added = toolNamesOfSources(agentConfig.getAdditionalToolSources());
		if (added.isEmpty()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Agent config code:" + agentConfig.getCode() + " mounts the tool sources "
						+ agentConfig.getAdditionalToolSources() + " but none of them exports a tool");
			}
			return toolNames;
		}
		added.removeAll(toolNamesOfSources(agentConfig.getExcludedToolSources()));
		List<String> mounted = new ArrayList<String>(toolNames != null ? toolNames : List.of());
		int before = mounted.size();
		for (String name : added) {
			if (!mounted.contains(name)) {
				mounted.add(name);
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Agent config code:" + agentConfig.getCode() + " mounts " + (mounted.size() - before)
					+ " tool(s) of its additional tool sources " + agentConfig.getAdditionalToolSources()
					+ " for agent service id:" + getId());
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Tool names added by the additional tool sources of agent config code:"
					+ agentConfig.getCode() + " : " + added);
		}
		return mounted;
	}

	@Override
	public AgentMountedTools getMountedTools(GAgentConfig agentConfig) {
		AgentMountedTools mounted = IGGenericAgentService.super.getMountedTools(agentConfig);
		if (agentConfig == null) {
			return mounted;
		}
		final boolean auto = Boolean.TRUE.equals(agentConfig.getSubscribeAllTools());
		mounted.setMountMode(auto ? AgentMountedTools.MountMode.AUTO : AgentMountedTools.MountMode.SELECTED);
		// every registered tool, with the category of the source exporting it
		Map<String, AgentMountedTools.MountedTool> registered = new LinkedHashMap<>();
		List<IGToolCallbackSource> sources = toolsRepositoryPattern.getImplementations();
		if (sources != null) {
			for (IGToolCallbackSource source : sources) {
				List<ToolCallback> callbacks;
				try {
					callbacks = source.getToolCallbacks();
				} catch (Throwable th) {
					LOGGER.warn("Cannot read the tools of source '" + source.getId() + "'", th);
					continue;
				}
				if (callbacks == null) {
					continue;
				}
				ToolsCategory category = source.getToolCategory();
				for (ToolCallback callback : callbacks) {
					if (callback != null && callback.getToolDefinition() != null) {
						registered.putIfAbsent(callback.getToolDefinition().name(),
								new AgentMountedTools.MountedTool(callback.getToolDefinition().name(),
										callback.getToolDefinition().description(),
										category != null ? category.getCode() : null,
										category != null ? category.getDescription() : null, source.getId(),
										source.getDescription(), null));
					}
				}
			}
		}
		List<String> names = resolveMountedToolNames(agentConfig, auto ? toolsRepositoryPattern.getTools() : null);
		Set<String> mountedNames = new HashSet<>();
		for (String name : names) {
			if (name == null || name.isBlank() || !mountedNames.add(name)) {
				continue;
			}
			AgentMountedTools.MountedTool tool = registered.get(name);
			mounted.getTools().add(tool != null ? tool : new AgentMountedTools.MountedTool(name, null, null, null));
		}
		if (auto) {
			// why each tool is left out: the agent configuration's own excluded sources, the
			// tool's source, the system settings, else the agent service's own rule
			final Set<String> configurationExcluded = toolNamesOfSources(agentConfig.getExcludedToolSources());
			final Set<String> sourceExcluded = new HashSet<>(toolNamesOfSourcesMountedOnlyWhenAsked());
			sourceExcluded.addAll(toolNamesSkippingAutomounting());
			final Set<String> systemExcluded = autoMountExcludedToolNames();
			for (AgentMountedTools.MountedTool tool : registered.values()) {
				if (!mountedNames.contains(tool.getName())) {
					tool.setExclusion(configurationExcluded.contains(tool.getName())
							? AgentMountedTools.Exclusion.AGENT_CONFIGURATION
							: sourceExcluded.contains(tool.getName()) ? AgentMountedTools.Exclusion.TOOL_SOURCE
									: systemExcluded.contains(tool.getName())
											? AgentMountedTools.Exclusion.SYSTEM_SETTINGS
											: AgentMountedTools.Exclusion.AGENT_SERVICE);
					mounted.getExcludedTools().add(tool);
				}
			}
			if (LOGGER.isTraceEnabled()) {
				for (AgentMountedTools.MountedTool tool : mounted.getExcludedTools()) {
					LOGGER.trace("Excluded tool:" + tool.getName() + " source:" + tool.getSourceId() + " exclusion:"
							+ tool.getExclusion());
				}
			}
		}
		addTheToolsOfTheLibraries(mounted, agentConfig);
		addTheToolsDeclaredInCode(mounted, agentConfig);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("getMountedTools(...) agent service id:" + getId() + " agentConfig code:"
					+ agentConfig.getCode() + " mode:" + mounted.getMountMode() + " mounted:"
					+ mounted.getTools().size() + " excluded:" + mounted.getExcludedTools().size());
		}
		return mounted;
	}

	/**
	 * Adds what the libraries of the configuration declare to the tools mounted from
	 * the sources: a tool of a library takes the place of the mounted tool of its name,
	 * as it does when the agent runs, and the collision is told.
	 */
	private void addTheToolsOfTheLibraries(AgentMountedTools mounted, GAgentConfig agentConfig) {
		final List<AIToolsAndResourcesLibraryType> libraries = configuredLibraryTypes(agentConfig);
		if (libraries.isEmpty()) {
			return;
		}
		mounted.getCollisions().addAll(LibraryToolCollisions.find(libraries,
				mounted.getTools().stream().filter(tool -> tool.getSourceId() != null)
						.map(tool -> new LibraryToolCollisions.MountedSourceTool(tool.getName(), tool.getSourceId(),
								tool.getSourceDescription()))
						.toList()));
		final ToolsCategory category = IGAIToolsLibraryInstancesService.LIBRARY_CATEGORY;
		final Set<String> taken = new HashSet<>();
		for (AIToolsAndResourcesLibraryType library : libraries) {
			for (ToolReference tool : library.getTools() != null ? library.getTools() : List.<ToolReference>of()) {
				if (tool == null || tool.getName() == null || !taken.add(tool.getName())) {
					continue;
				}
				mounted.getTools().removeIf(other -> tool.getName().equals(other.getName()));
				mounted.getTools().add(new AgentMountedTools.MountedTool(tool.getName(), tool.getDescription(),
						category.getCode(), category.getDescription(), library.getId(),
						"Library: " + (library.getDescription() != null ? library.getDescription() : library.getId()),
						null));
			}
		}
	}

	/**
	 * Adds the tools declared in code for the agent ({@link GAgentConfig#getInlineTools()})
	 * to the ones it mounts, under their own category, as the agent mounts them when it
	 * runs: one takes the place of the mounted tool of its name, and is left out when a
	 * library tool has its name (see {@link #withTheInlineTools(GAgentConfig, List)}).
	 */
	private void addTheToolsDeclaredInCode(AgentMountedTools mounted, GAgentConfig agentConfig) {
		if (!AgentInlineTools.declaredBy(agentConfig)) {
			return;
		}
		final String libraryCategory = IGAIToolsLibraryInstancesService.LIBRARY_CATEGORY.getCode();
		for (AgentInlineTools.InlineTool tool : agentConfig.getInlineTools().getTools()) {
			final String name = tool.name();
			if (mounted.getTools().stream().anyMatch(
					other -> name.equals(other.getName()) && libraryCategory.equals(other.getCategoryCode()))) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Agent config code:" + agentConfig.getCode() + ": the tool:" + name
							+ " declared in code is left out, a library tool has its name");
				}
				continue;
			}
			if (mounted.getTools().removeIf(other -> name.equals(other.getName())) && LOGGER.isDebugEnabled()) {
				LOGGER.debug("Agent config code:" + agentConfig.getCode() + ": the tool:" + name
						+ " declared in code takes the place of the mounted tool of its name");
			}
			mounted.getTools().add(new AgentMountedTools.MountedTool(name, tool.description(),
					AgentInlineTools.CATEGORY.getCode(), AgentInlineTools.CATEGORY.getDescription(),
					AgentInlineTools.SOURCE_ID, AgentInlineTools.SOURCE_DESCRIPTION, null));
		}
	}

	/**
	 * Resolves the set of tool names to keep out of automatic mounting: the tools of
	 * the sources that are mounted only on the agents asking for them
	 * ({@link #toolNamesOfSourcesMountedOnlyWhenAsked()}) and the tools their source
	 * declares skipping automatic mounting ({@link #toolNamesSkippingAutomounting()}),
	 * which always hold, plus what the installation itself excludes - the tool names it lists and every tool
	 * of a source it lists (see {@link AgentsToolsAutoMountingConfig}). The
	 * installation's part is resolved lazily through the runtime binder so
	 * subclasses do not need the config injected; a missing config leaves only the
	 * sources' own.
	 */
	protected Set<String> autoMountExcludedToolNames() {
		Set<String> excluded = new HashSet<>(toolNamesOfSourcesMountedOnlyWhenAsked());
		excluded.addAll(toolNamesSkippingAutomounting());
		AgentsToolsAutoMountingConfig config;
		try {
			config = runtimeBinder.getImplementationOf(AgentsToolsAutoMountingConfig.class);
		} catch (Throwable th) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Auto tool mounting exclusion config not available: " + th.getMessage());
			}
			return excluded;
		}
		if (config == null) {
			return excluded;
		}
		if (config.getExcludedTools() != null) {
			excluded.addAll(config.getExcludedTools());
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Auto tool mounting configuration declares " + excluded.size()
					+ " explicitly excluded tool(s) and "
					+ (config.getExcludedToolSources() != null ? config.getExcludedToolSources().size() : 0)
					+ " excluded tool source(s)");
		}
		List<String> excludedSources = config.getExcludedToolSources();
		if (excludedSources != null && !excludedSources.isEmpty()) {
			excluded.addAll(toolNamesOfSources(excludedSources));
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Auto mount excluded tool names: " + excluded);
		}
		return excluded;
	}

	/**
	 * The names of the tools of the sources that are mounted only on the agents
	 * asking for them ({@link IGToolCallbackSource#isMountedOnlyWhenAsked()}): they
	 * reach an agent only when its configuration, or the network participant it runs
	 * as, names the source. Unlike the installation's exclusions these always hold,
	 * so a deployment cannot put them in front of every chat by forgetting a setting.
	 */
	protected Set<String> toolNamesOfSourcesMountedOnlyWhenAsked() {
		Set<String> names = new HashSet<>();
		if (toolsRepositoryPattern == null) {
			return names;
		}
		List<IGToolCallbackSource> sources = toolsRepositoryPattern.getImplementations();
		if (sources == null) {
			return names;
		}
		for (IGToolCallbackSource source : sources) {
			if (source == null || !source.isMountedOnlyWhenAsked()) {
				continue;
			}
			names.addAll(toolNamesOfSources(List.of(source.getId())));
		}
		if (!names.isEmpty() && LOGGER.isDebugEnabled()) {
			LOGGER.debug(names.size() + " tool(s) are mounted only on the agents asking for their source");
		}
		return names;
	}

	/**
	 * The names of the tools their source declares skipping automatic mounting
	 * ({@link ToolReference#isAutomountingSkipped()} in
	 * {@link IGToolCallbackSource#getFullToolReferences()}), usually because they are
	 * dangerous: an agent in automounting mode does not mount them, whatever it is.
	 * Like the sources mounted only when asked, this is the tools' own nature and
	 * always holds; an agent reaches them by naming their source
	 * ({@link GAgentConfig#getAdditionalToolSources()}), or by selecting them by name
	 * when it does not automount. A source whose references cannot be read
	 * contributes nothing and is logged.
	 */
	protected Set<String> toolNamesSkippingAutomounting() {
		Set<String> names = new HashSet<>();
		if (toolsRepositoryPattern == null) {
			return names;
		}
		List<IGToolCallbackSource> sources = toolsRepositoryPattern.getImplementations();
		if (sources == null) {
			return names;
		}
		for (IGToolCallbackSource source : sources) {
			if (source == null) {
				continue;
			}
			final List<ToolReference> references;
			try {
				references = source.getFullToolReferences();
			} catch (Throwable th) {
				LOGGER.warn("Cannot read the tool references of source '" + source.getId()
						+ "' while computing the tools skipping automatic mounting", th);
				continue;
			}
			if (references == null) {
				continue;
			}
			for (ToolReference reference : references) {
				if (reference != null && reference.getName() != null && reference.isAutomountingSkipped()) {
					names.add(reference.getName());
				}
			}
		}
		if (!names.isEmpty() && LOGGER.isDebugEnabled()) {
			LOGGER.debug(names.size() + " tool(s) skip automatic mounting, as their source declares: " + names);
		}
		return names;
	}

	/**
	 * The names of every tool exported by the registered tool sources with the given
	 * ids: a source that cannot be read contributes nothing and is logged.
	 */
	protected Set<String> toolNamesOfSources(List<String> sourceIds) {
		Set<String> names = new HashSet<>();
		if (sourceIds == null || sourceIds.isEmpty() || toolsRepositoryPattern == null) {
			return names;
		}
		List<IGToolCallbackSource> sources = toolsRepositoryPattern.getImplementations();
		if (sources != null) {
			for (IGToolCallbackSource source : sources) {
				if (source == null || source.getId() == null || !sourceIds.contains(source.getId())) {
					continue;
				}
				try {
					List<ToolCallback> callbacks = source.getToolCallbacks();
					if (callbacks != null) {
						for (ToolCallback callback : callbacks) {
							if (callback != null && callback.getToolDefinition() != null) {
								names.add(callback.getToolDefinition().name());
							}
						}
					}
				} catch (Throwable th) {
					LOGGER.warn("Cannot resolve tool callbacks for excluded tool source '" + source.getId()
							+ "' while computing auto-mount exclusions", th);
				}
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("toolNamesOfSources(" + sourceIds + ") resolved " + names.size() + " tool name(s)");
		}
		return names;
	}

	/**
	 * The chat model an agent configuration names: the model referenced, else the one
	 * configured for the use given, else the default one when the configuration asks
	 * for it; null when it names none, the agent then running on the default model.
	 * The one rule {@link #getAgentModel} runs with and the compliance data-flow
	 * register reports with.
	 */
	public static IGConfigurableChatModel configuredChatModel(GAgentConfig agentConfig,
			IGChatModelRuntimeConfigurationDao chatModelsDao) {
		if (agentConfig == null || chatModelsDao == null) {
			return null;
		}
		if (agentConfig.getChatModelReference() != null) {
			return chatModelsDao.findByModelReference(agentConfig.getChatModelReference());
		} else if (agentConfig.getUseChatModelWithUse() != null) {
			return chatModelsDao.findByUsesOrGetDefault(agentConfig.getUseChatModelWithUse());
		} else if (agentConfig.getUseDefaultChatModel() != null && agentConfig.getUseDefaultChatModel()) {
			return chatModelsDao.defaultHandler();
		}
		return null;
	}

	/** The model {@link #getAgentModel} runs: the one the configuration names, else the default one. */
	@Override
	public IGConfigurableChatModel resolveAgentChatModel(GAgentConfig agentConfig) {
		final IGConfigurableChatModel model = configuredChatModel(agentConfig, chatModelsDao);
		return model != null ? model : chatModelsDao.defaultHandler();
	}

	/**
	 * @param libraryTools the tools of the libraries the agent holds in this run, as
	 *                     {@link #reclaimTheLibrariesOfTheConversation(IChatRequestContext, GAgentConfig)}
	 *                     gives them
	 */
	protected IGConfigurableChatModel getAgentModel(GAgentConfig agentConfig, ToolCallsListener callBacksListener,
			INotificationSink notificationSink, ReactiveIdentityUtil runAs, List<ToolCallback> libraryTools)
			throws LLMConfigException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin getAgentModel(...) for agent service id:" + getId() + " agentConfig code:"
					+ (agentConfig != null ? agentConfig.getCode() : null) + " useDefaultChatModel:"
					+ (agentConfig != null ? agentConfig.getUseDefaultChatModel() : null) + " chatModelReference:"
					+ (agentConfig != null ? agentConfig.getChatModelReference() : null));
		}
		IGConfigurableChatModel copiedModel = configuredChatModel(agentConfig, chatModelsDao);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Resolved base chat model for agent service id:" + getId() + " : "
					+ (copiedModel != null ? copiedModel.getCode() : null));
		}
		if (copiedModel == null) {
			LOGGER.warn("Setting backup default chat model for actual Agent");
			copiedModel = chatModelsDao.defaultHandler();
			if (copiedModel == null)
				throw new LLMConfigException("Default chat model not set in the system");
		}

		// the tools no tool source registers: the libraries' and the ones declared in code
		final List<ToolCallback> boundTools = withTheInlineTools(agentConfig, libraryTools);
		List<String> allFunctions = new ArrayList<String>(withTheBoundLibraryTools(agentConfig,
				resolveMountedToolNames(agentConfig,
						Boolean.TRUE.equals(agentConfig.getSubscribeAllTools()) ? toolsRepositoryPattern.getTools() : null),
				boundTools));
		List<ToolCallback> additionalFunctions = new ArrayList<ToolCallback>(boundTools);
		if (notificationSink != null) {
			ToolCallback userMessageTool = createUserMessageTool(notificationSink);
			additionalFunctions.add(userMessageTool);
			allFunctions.add(userMessageTool.getToolDefinition().name());
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Cloning chat model with temperature:" + agentConfig.getTemperature() + " topP:"
					+ agentConfig.getTopP() + " thinking:" + agentConfig.getThinking() + " enabledFunctions:"
					+ (allFunctions != null ? allFunctions.size() : 0));
		}

		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Enabled function names for agent service id:" + getId() + " : " + allFunctions);
		}

		ChatModelConfigOptions configOptions = new ChatModelConfigOptions(agentConfig.getTemperature(),
				agentConfig.getTopP(), agentConfig.getThinking(), allFunctions, additionalFunctions);
		IGConfigurableChatModel agentModel = copiedModel.cloneWithOptions(getId(), configOptions);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End getAgentModel(...) for agent service id:" + getId());
		}
		return agentModel;
	}

	@Data
	@JsonClassDescription("Data structure that rappresents a meaningfull message to be notified to the user")
	public static class UserMessageToolParam {
		@NotNull
		@JsonPropertyDescription("Message showed to the actual user, please be kind, short and user understable")
		String message;
		@NotNull
		@JsonPropertyDescription("INFO for user informations, DEBUG for debug informations")
		INotificationSink.NotificationObject.NotificationType notificationType;
	}

	protected ToolCallback createUserMessageTool(INotificationSink notificationSink) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("createUserMessageTool(...) declaring tool:" + NOTIFY_USER_TOOL + " for agent service id:"
					+ getId());
		}
		Consumer<UserMessageToolParam> activeConsumer = (param) -> {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Tool " + NOTIFY_USER_TOOL + " invoked by agent service id:" + getId()
						+ " notificationType:" + (param != null ? param.getNotificationType() : null));
			}
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("<NOTIFY_USER_MESSAGE>");
				LOGGER.trace(param != null ? param.getMessage() : null);
				LOGGER.trace("</NOTIFY_USER_MESSAGE>");
			}
			NotificationObject state = new NotificationObject(UUID.randomUUID().toString(), param.getMessage(),
					"pi pi-microchip-ai", param.getNotificationType());
			notificationSink.next(state);
		};
		ToolCallback callBack = ToolCallbackDeclarationUtil.declare(activeConsumer, NOTIFY_USER_TOOL,
				NOTIFY_USER_TOOL_DESCRIPTION, UserMessageToolParam.class);
		return callBack;
	}

	protected static String extractContent(ChatResponse chatResponse) {
		if (chatResponse == null) {
			return "";
		}

		Generation result = chatResponse.getResult();
		if (result == null || result.getOutput() == null) {
			return "";
		}

		AssistantMessage output = result.getOutput();

		String text = output.getText();
		if (STATIC_LOGGER.isDebugEnabled()) {
			STATIC_LOGGER.debug("extractContent(...) extracted " + (text != null ? text.length() : 0)
					+ " character(s) from the chat response");
		}
		if (STATIC_LOGGER.isTraceEnabled()) {
			STATIC_LOGGER.trace("<CHAT_RESPONSE_CONTENT>");
			STATIC_LOGGER.trace(text);
			STATIC_LOGGER.trace("</CHAT_RESPONSE_CONTENT>");
		}
		return text != null ? text : "";
	}

	protected static void inspectMetadata(ChatResponse chatResponse, Logger logger) {
		if (chatResponse == null) {
			return;
		}

		ChatResponseMetadata metadata = chatResponse.getMetadata();

		if (metadata != null) {
			Usage usage = metadata.getUsage();

			if (usage != null) {
				logger.debug("LLM token usage: promptTokens={}, completionTokens={}, totalTokens={}",
						usage.getPromptTokens(), usage.getCompletionTokens(), usage.getTotalTokens());
			}

			Object model = metadata.get("model");
			if (model != null) {
				logger.debug("LLM model: {}", model);
			}

			Object id = metadata.get("id");
			if (id != null) {
				logger.debug("LLM response id: {}", id);
			}
		}

		Generation result = chatResponse.getResult();
		if (result != null) {
			ChatGenerationMetadata generationMetadata = result.getMetadata();

			if (generationMetadata != null) {
				String finishReason = generationMetadata.getFinishReason();

				if (finishReason == null) {
					Object rawFinishReason = generationMetadata.get("FINISH_REASON");
					finishReason = Objects.toString(rawFinishReason, null);
				}

				if (finishReason != null) {
					logger.debug("LLM finish reason: {}", finishReason);
				}
			}
		}
	}

	protected static void inspectToolCalls(ChatResponse chatResponse, Vector<Object> rawToolCallsCumulator) {
		if (chatResponse == null) {
			return;
		}

		Generation result = chatResponse.getResult();
		if (result == null || result.getOutput() == null) {
			return;
		}

		AssistantMessage output = result.getOutput();

		/*
		 * Nota: con tool execution gestita internamente da Spring AI, spesso le
		 * tool-call intermedie non sono esposte nello stream applicativo. Spring AI
		 * documenta che, nel framework-controlled tool execution, i messaggi interni di
		 * tool execution non sono esposti all’utente.
		 */
		List<AssistantMessage.ToolCall> toolCalls = output.getToolCalls();

		if (!org.springframework.util.CollectionUtils.isEmpty(toolCalls)) {
			if (STATIC_LOGGER.isDebugEnabled()) {
				STATIC_LOGGER.debug(
						"inspectToolCalls(...) collected " + toolCalls.size() + " tool call(s) from the chat response");
			}
			for (AssistantMessage.ToolCall toolCall : toolCalls) {
				if (STATIC_LOGGER.isTraceEnabled()) {
					STATIC_LOGGER.trace("<TOOL_CALL name=" + toolCall.name() + " id=" + toolCall.id() + ">");
					STATIC_LOGGER.trace(toolCall.arguments());
					STATIC_LOGGER.trace("</TOOL_CALL>");
				}
				rawToolCallsCumulator.add(toolCall);
			}
		}

		Map<String, Object> metadata = output.getMetadata();
		if (metadata != null && !metadata.isEmpty()) {
			Object rawToolCalls = metadata.get("tool_calls");
			if (rawToolCalls == null) {
				rawToolCalls = metadata.get("toolCalls");
			}
			if (rawToolCalls != null) {
				if (STATIC_LOGGER.isDebugEnabled()) {
					STATIC_LOGGER.debug("inspectToolCalls(...) collected raw tool calls from the response metadata");
				}
				if (STATIC_LOGGER.isTraceEnabled()) {
					STATIC_LOGGER.trace("<RAW_TOOL_CALLS>");
					STATIC_LOGGER.trace(String.valueOf(rawToolCalls));
					STATIC_LOGGER.trace("</RAW_TOOL_CALLS>");
				}
				rawToolCallsCumulator.add(rawToolCalls);
			}

		}
	}

	protected GPromptTemplateConfig resolvePrompt(GPromptTemplateConfig prompt, String useCode, boolean nullable)
			throws AgentException {
		GPromptTemplateConfig resolved = prompt != null ? prompt
				: useCode != null ? promptsDao.findByPromptUse(useCode) : null;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("resolvePrompt(...) inlinePromptProvided:" + (prompt != null) + " useCode:" + useCode
					+ " nullable:" + nullable + " resolved:" + (resolved != null));
		}
		if (LOGGER.isTraceEnabled() && resolved != null) {
			LOGGER.trace("<RESOLVED_PROMPT use=" + resolved.getPromptUse() + ">");
			LOGGER.trace(String.valueOf(resolved.getSystemPromptTemplate()));
			LOGGER.trace(String.valueOf(resolved.getUserPromptTemplate()));
			LOGGER.trace("</RESOLVED_PROMPT>");
		}
		if (resolved == null && !nullable)
			throw new AgentException("Mandatory prompt not present");
		return resolved;
	}

	private static final String END_AGENT_TURN_ITEM = "END AGENT TURN ITEM ";
	private static final String TURN_OUTPUT = "TURN OUTPUT:";
	private static final String TURN_INPUT = "TURN INPUT:";
	private static final String BEGIN_AGENT_TURN_ITEM = "BEGIN AGENT TURN ITEM ";
	private static final String BEGIN_SOLVED_CONDITIONS = "BEGIN WHAT YOU WAITED FOR AND WAS SOLVED";
	private static final String END_SOLVED_CONDITIONS = "END WHAT YOU WAITED FOR AND WAS SOLVED";
	private static final String END_ACTUAL_AGENT_CALL_HISTORY = "END ACTUAL AGENT CALL HISTORY";
	private static final String BEGIN_ACTUAL_AGENT_CALL_HISTORY = "BEGIN ACTUAL AGENT CALL HISTORY";
	private static final String END_SHARED_CONTEXT_DELTA = "END SHARED CONTEXT DELTA";
	private static final String BEGIN_SHARED_CONTEXT_DELTA = "BEGIN SHARED CONTEXT DELTA";
	private static final String END_AGENT_CONTEXT_CONTRIBUTION = "END AGENT CONTEXT CONTRIBUTION";
	private static final String CONTRIBUTION_STATUS = "STATUS: ";
	private static final String BEGIN_CONTEXT_CONTRIBUTION_FROM_AGENT = "BEGIN CONTEXT CONTRIBUTION FROM AGENT:";
	private static final String DESCRIPTION_OF_YOUR_ROLE = "Description of your role: ";
	private static final String NEWLINE = "\r\n";
	private static final String YOU_ARE_AN_AGENT_WITH_ROLE = "Your agent role is: ";
	private static final String THE_DESCRIPTION_OF_THE_NETWORK_SCENARIO_IS = "The description of the network scenario is: ";
	private static final String ACTING_AS_PERSONA = "You are acting as: ";
	private static final String CAN_COMMUNICATE_WITH_AGENTS = "You can communicate with the following agents:";
	private static final String CANNOT_COMMUNICATE_WITH_AGENTS = "You cannot directly communicate with other agents.";
	private static final String ALLOWED_TO_CALL_TOOLS = "You are allowed to call tools.";
	private static final String NOT_ALLOWED_TO_CALL_TOOLS = "You are not allowed to call tools.";
	private static final String ALLOWED_TO_DELEGATE = "You are allowed to delegate tasks to other agents.";
	private static final String NOT_ALLOWED_TO_DELEGATE = "You are not allowed to delegate tasks to other agents.";
	private static final String AGENT_LIST_ITEM_PREFIX = "- ";
	private static final String AGENT_DESCRIPTION_SEPARATOR = ": ";
	private static final String CAPABILITY_INDENT = "    ";
	private static final String CAPABILITIES_BLOCK_BEGIN = "AGENT_CAPABILITIES_BEGIN";
	private static final String CAPABILITIES_BLOCK_END = "AGENT_CAPABILITIES_END";
	private static final String CAPABILITIES_SUMMARY_PREFIX = "summary: ";
	private static final String CAPABILITIES_LABEL = "what this agent can do:";
	private static final String CATALOGS_LABEL = "catalogs/collections it can search:";
	private static final String RESOURCES_LABEL = "systems and resources it can access:";
	private static final String TOOLS_LABEL = "tools it can call:";
	private static final String TRUNCATED_CONTENT_SUFFIX = "...(truncated content)";
	private static final int INPUT_SAMPLE_TOKEN_SIZE = 512;
	/**
	 * Tokens the shared context always keeps, even when the constant placeholders
	 * already spent the budget: the budget is 2/3 of what the prompt leaves of the
	 * context, so the remaining third absorbs them, and a window without evidence
	 * would be a wasted call.
	 */
	protected static final int MIN_SHARED_CONTEXT_TOKENS = 256;
	protected static final ObjectMapper objectMapper = new ObjectMapper();

	protected String buildRootJsonSchema(Map<String, Class<?>> typesMap) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin buildRootJsonSchema(...) with " + (typesMap != null ? typesMap.size() : 0)
					+ " root propert(ies)");
		}
		ObjectNode root = objectMapper.createObjectNode();

		root.put("$schema", "https://json-schema.org/draft/2020-12/schema");
		root.put("type", "object");
		root.put("additionalProperties", false);

		ObjectNode properties = root.putObject("properties");
		ArrayNode required = root.putArray("required");

		for (Map.Entry<String, Class<?>> entry : typesMap.entrySet()) {
			String key = entry.getKey();
			Class<?> type = entry.getValue();

			BeanOutputConverter<?> converter = new BeanOutputConverter<>(type);

			String classSchemaAsString = converter.getJsonSchema();

			try {
				JsonNode classSchema = objectMapper.readTree(classSchemaAsString);
				properties.set(key, classSchema);
				required.add(key);
			} catch (Exception e) {
				throw new IllegalStateException(
						"Cannot generate JSON schema for key=" + key + ", type=" + type.getName(), e);
			}
		}

		try {
			String schema = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End buildRootJsonSchema(...) schema length:" + schema.length() + " character(s)");
			}
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("<ROOT_JSON_SCHEMA>");
				LOGGER.trace(schema);
				LOGGER.trace("</ROOT_JSON_SCHEMA>");
			}
			return schema;
		} catch (Exception e) {
			throw new IllegalStateException("Cannot serialize root JSON schema", e);
		}
	}

	protected <InputType, OutputType> Map<String, Object> createAgentTemplateParams(GPromptTemplateConfig prompt,
			GAgentsNetwork network, GAgentRole agentRole, AgentNetworkParticipant contextAgentPersona,
			AgentsCollaborationSessionContext session,
			AgentPrivateSessionContext<InputType, OutputType> mySessionContext, Object input,
			IGAgentsNetworkRuntimeDao agentsDao, int actualContributionNr, int tokenBudget) {
		return createAgentTemplateParams(prompt, network, agentRole, contextAgentPersona, session, mySessionContext,
				input, agentsDao, actualContributionNr, tokenBudget, false).get(0);
	}

	protected <InputType, OutputType> List<Map<String, Object>> createAgentTemplateParams(GPromptTemplateConfig prompt,
			GAgentsNetwork network, GAgentRole agentRole, AgentNetworkParticipant contextAgentPersona,
			AgentsCollaborationSessionContext session,
			AgentPrivateSessionContext<InputType, OutputType> mySessionContext, Object input,
			IGAgentsNetworkRuntimeDao agentsDao, int actualContributionNr, int tokenBudget, boolean splitByBudget) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin createAgentTemplateParams(...) agentRole:"
					+ (agentRole != null ? agentRole.getCode() : null) + " contributionNr:" + actualContributionNr
					+ " tokenBudget:" + tokenBudget + " splitByBudget:" + splitByBudget);
		}
		Map<String, Object> constantParams = new HashMap<>();
		List<Map<String, Object>> vectorized = new ArrayList<Map<String, Object>>();
		final Map<String, Boolean> placeholders = prompt != null ? prompt.getPlaceholders() : Map.of();
		int remainingBudget = tokenBudget;

		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Prompt declares " + placeholders.size() + " placeholder(s): " + placeholders.keySet());
		}
		if (placeholders.containsKey(AgentPromptTemplateParams.NETWORK_SCENARY_TEMPLATE_PARAM)) {
			String networkScenary = nullToEmpty(createNetworkScenaryDescription(network));
			constantParams.put(AgentPromptTemplateParams.NETWORK_SCENARY_TEMPLATE_PARAM, networkScenary);
			remainingBudget -= ITokensCountable.stringsTokensSize(networkScenary);
			tracePlaceholder(AgentPromptTemplateParams.NETWORK_SCENARY_TEMPLATE_PARAM, networkScenary, remainingBudget);
		}
		if (placeholders.containsKey(AgentPromptTemplateParams.AGENT_IDENTITY_TEMPLATE_PARAM)) {
			String agentIdentity = nullToEmpty(createAgentIdentityDescription(agentRole, contextAgentPersona));
			constantParams.put(AgentPromptTemplateParams.AGENT_IDENTITY_TEMPLATE_PARAM, agentIdentity);
			remainingBudget -= ITokensCountable.stringsTokensSize(agentIdentity);
			tracePlaceholder(AgentPromptTemplateParams.AGENT_IDENTITY_TEMPLATE_PARAM, agentIdentity, remainingBudget);
		}
		if (placeholders.containsKey(AgentPromptTemplateParams.AGENT_COMUNICATION_CAPABILITY_TEMPLATE_PARAM)) {
			String comunicationCapabilities = nullToEmpty(
					createAgentCommunicationCapabilityDescription(agentRole, contextAgentPersona, network, agentsDao));
			constantParams.put(AgentPromptTemplateParams.AGENT_COMUNICATION_CAPABILITY_TEMPLATE_PARAM,
					comunicationCapabilities);
			remainingBudget -= ITokensCountable.stringsTokensSize(comunicationCapabilities);
			tracePlaceholder(AgentPromptTemplateParams.AGENT_COMUNICATION_CAPABILITY_TEMPLATE_PARAM,
					comunicationCapabilities, remainingBudget);
		}
		if (placeholders.containsKey(AgentPromptTemplateParams.NETWORK_AGENTS_CAPABILITIES_TEMPLATE_PARAM)) {
			String networkAgentsCapabilities = nullToEmpty(
					createNetworkAgentsCapabilitiesDescription(network, agentsDao));
			constantParams.put(AgentPromptTemplateParams.NETWORK_AGENTS_CAPABILITIES_TEMPLATE_PARAM,
					networkAgentsCapabilities);
			remainingBudget -= ITokensCountable.stringsTokensSize(networkAgentsCapabilities);
			tracePlaceholder(AgentPromptTemplateParams.NETWORK_AGENTS_CAPABILITIES_TEMPLATE_PARAM,
					networkAgentsCapabilities, remainingBudget);
		}
		if (placeholders.containsKey(AgentPromptTemplateParams.INPUT_TEMPLATE_PARAM)) {
			String renderedInput = nullToEmpty(renderContributionData(input));
			constantParams.put(AgentPromptTemplateParams.INPUT_TEMPLATE_PARAM, renderedInput);
			remainingBudget -= ITokensCountable.stringsTokensSize(renderedInput);
			tracePlaceholder(AgentPromptTemplateParams.INPUT_TEMPLATE_PARAM, renderedInput, remainingBudget);
		}
		// the files the conversation's tools wrote: where the prompt names them, else in the rules slot
		final String conversationFiles = placeholders
				.containsKey(AgentPromptTemplateParams.CONVERSATION_FILES_TEMPLATE_PARAM)
				|| placeholders.containsKey(AgentPromptTemplateParams.ADDITIONAL_RULES_SLOT_TEMPLATE_PARAM)
						? conversationFilesText(mySessionContext, tokenBudget)
						: null;
		if (placeholders.containsKey(AgentPromptTemplateParams.CONVERSATION_FILES_TEMPLATE_PARAM)) {
			final String files = conversationFiles != null ? conversationFiles : "none";
			constantParams.put(AgentPromptTemplateParams.CONVERSATION_FILES_TEMPLATE_PARAM, files);
			remainingBudget -= ITokensCountable.stringsTokensSize(files);
			tracePlaceholder(AgentPromptTemplateParams.CONVERSATION_FILES_TEMPLATE_PARAM, files, remainingBudget);
		}
		if (placeholders.containsKey(AgentPromptTemplateParams.ADDITIONAL_RULES_SLOT_TEMPLATE_PARAM)) {
			// always filled: an empty text when nothing is added to the prompt
			String additionalRules = mySessionContext != null ? nullToEmpty(mySessionContext.getAdditionalRules()) : "";
			if (conversationFiles != null
					&& !placeholders.containsKey(AgentPromptTemplateParams.CONVERSATION_FILES_TEMPLATE_PARAM)) {
				additionalRules = additionalRules.isBlank() ? conversationFiles
						: additionalRules + "\n\n" + conversationFiles;
			}
			constantParams.put(AgentPromptTemplateParams.ADDITIONAL_RULES_SLOT_TEMPLATE_PARAM, additionalRules);
			remainingBudget -= ITokensCountable.stringsTokensSize(additionalRules);
			tracePlaceholder(AgentPromptTemplateParams.ADDITIONAL_RULES_SLOT_TEMPLATE_PARAM, additionalRules,
					remainingBudget);
		}

		if (placeholders.containsKey(AgentPromptTemplateParams.PRIVATE_CONTEXT_TEMPLATE_PARAM)) {
			String privateContext = nullToEmpty(render(mySessionContext, actualContributionNr, remainingBudget));
			constantParams.put(AgentPromptTemplateParams.PRIVATE_CONTEXT_TEMPLATE_PARAM, privateContext);
			// The private context travels with every window: what it takes is not left to
			// the shared context.
			remainingBudget -= ITokensCountable.stringsTokensSize(privateContext);
			tracePlaceholder(AgentPromptTemplateParams.PRIVATE_CONTEXT_TEMPLATE_PARAM, privateContext, remainingBudget);
		}
		final int fixedBudget = remainingBudget;
		if (placeholders.containsKey(AgentPromptTemplateParams.SHARED_CONTEXT_TEMPLATE_PARAM)) {
			// Only the contributions after this agent's last turn: what came before is
			// already absorbed in its previous output.
			int startedContribution = mySessionContext.getLastContributionTurn() == null ? 0
					: mySessionContext.getLastContributionTurn();
			if (splitByBudget) {
				// Each shared-context window must still carry the constant agent placeholders
				// (identity, scenario, communication, input, private context); otherwise the
				// system/user templates that declare them render with missing variables.
				final List<String> windows = windowSharedContext(session, startedContribution, fixedBudget);
				for (String sharedContext : windows) {
					Map<String, Object> params = new HashMap<String, Object>(constantParams);
					params.put(AgentPromptTemplateParams.SHARED_CONTEXT_TEMPLATE_PARAM, sharedContext);
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Shared context window " + (vectorized.size() + 1) + " of " + windows.size()
								+ " after contribution:" + startedContribution + " size:"
								+ ITokensCountable.stringsTokensSize(sharedContext) + " (tok) budget:" + fixedBudget
								+ " (tok)");
					}
					tracePlaceholder(AgentPromptTemplateParams.SHARED_CONTEXT_TEMPLATE_PARAM, sharedContext, fixedBudget);
					vectorized.add(params);
				}
				if (vectorized.isEmpty()) {
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Shared context windowing found no contribution after:" + startedContribution
								+ ", a single window with an empty shared context");
					}
					Map<String, Object> params = new HashMap<String, Object>(constantParams);
					params.put(AgentPromptTemplateParams.SHARED_CONTEXT_TEMPLATE_PARAM, "");
					vectorized.add(params);
				}
			} else {
				Map<String, Object> params = new HashMap<String, Object>(constantParams);
				RenderedRange single = render(session, startedContribution, actualContributionNr, fixedBudget, false,
						new HashMap<Integer, RenderedContribution>());
				String sharedContext = nullToEmpty(single.getContext());
				params.put(AgentPromptTemplateParams.SHARED_CONTEXT_TEMPLATE_PARAM, sharedContext);
				tracePlaceholder(AgentPromptTemplateParams.SHARED_CONTEXT_TEMPLATE_PARAM, sharedContext, fixedBudget);
				vectorized.add(params);
			}
		} else {
			vectorized.add(constantParams);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End createAgentTemplateParams(...) produced " + vectorized.size()
					+ " parameter window(s), remainingBudget:" + remainingBudget);
		}
		return vectorized;
	}

	private static String nullToEmpty(String value) {
		return value != null ? value : "";
	}

	/**
	 * Dumps a resolved prompt placeholder. The size of the rendered value is
	 * reported at DEBUG, the value itself only at TRACE: a placeholder such as the
	 * shared context routinely carries tens of thousands of characters.
	 */
	private void tracePlaceholder(String placeholder, String value, int remainingBudget) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Resolved prompt placeholder:" + placeholder + " size:"
					+ ITokensCountable.stringsTokensSize(value) + " (tok) remainingBudget:" + remainingBudget + " (tok)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<" + placeholder + ">");
			LOGGER.trace(value);
			LOGGER.trace("</" + placeholder + ">");
		}
	}

	/**
	 * Backup rendering strategy for a parameter that has no dedicated
	 * {@link IGDocumentContentRenderer}: falls back to {@link Object#toString()}.
	 * If the actual runtime class of the parameter does not directly implement
	 * {@code toString()}, a warning is logged so such cases can be spotted.
	 */
	protected String genericRender(Object object) {
		if (object == null) {
			return "";
		}
		Class<?> actualClass = object.getClass();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("genericRender(...) falling back to toString() for class:" + actualClass.getName());
		}
		if (!directlyImplementsToString(actualClass)) {
			LOGGER.warn("The class {} does not directy implement the toString() method", actualClass.getName());
		}
		return object.toString();
	}

	private static boolean directlyImplementsToString(Class<?> type) {
		try {
			type.getDeclaredMethod("toString");
			return true;
		} catch (NoSuchMethodException e) {
			return false;
		}
	}

	/**
	 * Tells whether the given prompt declares the supplied {placeholder} token.
	 */
	protected boolean isPlaceholderDeclared(GPromptTemplateConfig prompt, String placeholder) {
		return prompt != null && prompt.getPlaceholders().containsKey(placeholder);
	}

	protected String createAgentCommunicationCapabilityDescription(GAgentRole agentRole,
			AgentNetworkParticipant contextAgentPersona, GAgentsNetwork network, IGAgentsNetworkRuntimeDao agentsDao) {
		if (contextAgentPersona == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("createAgentCommunicationCapabilityDescription(...) skipped: no agent persona in context");
			}
			return "";
		}
		StringBuffer buffer = new StringBuffer();
		List<String> peers = contextAgentPersona.getCommunicationList();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin createAgentCommunicationCapabilityDescription(...) persona:"
					+ contextAgentPersona.getAgentContextualName() + " reachablePeers:"
					+ (peers != null ? peers.size() : 0) + " canCallTools:" + contextAgentPersona.isCanCallTools()
					+ " canCallOtherAgents:" + contextAgentPersona.isCanCallOtherAgents() + " canNotifyUser:"
					+ contextAgentPersona.isAllowedToNotifyUser());
		}
		if (peers != null && !peers.isEmpty()) {
			buffer.append(CAN_COMMUNICATE_WITH_AGENTS);
			buffer.append(NEWLINE);
			for (String peerCode : peers) {
				RuntimeAgentInfos peer = resolvePeer(peerCode, agentsDao);
				buffer.append(AGENT_LIST_ITEM_PREFIX);
				buffer.append(peerCode);
				String peerDescription = resolvePeerDescription(peer);
				if (peerDescription != null && !peerDescription.isBlank()) {
					buffer.append(AGENT_DESCRIPTION_SEPARATOR);
					buffer.append(peerDescription);
				}
				buffer.append(NEWLINE);
				// The peer's exported capabilities/catalogs/resources/tools are rendered
				// (indented) under each reachable agent so the coordinator can reason about
				// what every peer can actually do. The summary is omitted because it would
				// duplicate the peer description rendered on the line above.
				String peerCapabilities = resolvePeerCapabilities(peer);
				if (!peerCapabilities.isEmpty()) {
					buffer.append(peerCapabilities);
				}
			}
		} else {
			buffer.append(CANNOT_COMMUNICATE_WITH_AGENTS);
			buffer.append(NEWLINE);
		}
		if (contextAgentPersona.isAllowedToNotifyUser()) {
			buffer.append(USE_NOTIFY_USER_TOOL_PROMPT_PART);
			buffer.append(NEWLINE);
		}
		buffer.append(contextAgentPersona.isCanCallTools() ? ALLOWED_TO_CALL_TOOLS : NOT_ALLOWED_TO_CALL_TOOLS);
		buffer.append(NEWLINE);
		buffer.append(contextAgentPersona.isCanCallOtherAgents() ? ALLOWED_TO_DELEGATE : NOT_ALLOWED_TO_DELEGATE);
		buffer.append(NEWLINE);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End createAgentCommunicationCapabilityDescription(...) rendered " + buffer.length()
					+ " character(s)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_COMMUNICATION_CAPABILITIES>");
			LOGGER.trace(buffer.toString());
			LOGGER.trace("</AGENT_COMMUNICATION_CAPABILITIES>");
		}
		return buffer.toString();
	}

	private RuntimeAgentInfos resolvePeer(String peerCode, IGAgentsNetworkRuntimeDao agentsDao) {
		if (agentsDao == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("resolvePeer(" + peerCode + ") skipped: no runtime agents DAO available");
			}
			return null;
		}
		try {
			RuntimeAgentInfos peer = agentsDao.findAgentByCode(peerCode);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("resolvePeer(" + peerCode + ") resolved:" + (peer != null));
			}
			return peer;
		} catch (AgentException e) {
			LOGGER.warn("Cannot resolve peer agent '{}' while building communication capability description", peerCode,
					e);
			return null;
		}
	}

	private String resolvePeerDescription(RuntimeAgentInfos peer) {
		if (peer == null) {
			return null;
		}
		if (peer.getConfig() != null && peer.getConfig().getDescription() != null) {
			return peer.getConfig().getDescription();
		}
		return peer.getService() != null ? peer.getService().getDescription() : null;
	}

	private String resolvePeerCapabilities(RuntimeAgentInfos peer) {
		if (peer == null || peer.getService() == null) {
			return "";
		}
		try {
			AgentCapabilities capabilities = peer.getService().getAgentCapabilities(peer.getConfig());
			return renderAgentCapabilities(capabilities, false);
		} catch (Throwable th) {
			LOGGER.warn("Cannot resolve capabilities for peer agent '{}' while building communication description",
					peer.getConfig() != null ? peer.getConfig().getCode() : peer.getService().getId(), th);
			return "";
		}
	}

	/**
	 * Renders an {@link AgentCapabilities} descriptor into the indented text shared
	 * in the network-of-agents description.
	 *
	 * @param includeSummary whether to render the {@code summary} line (omitted
	 *                       when the summary is already shown elsewhere, e.g. as
	 *                       the peer description)
	 */
	protected String renderAgentCapabilities(AgentCapabilities capabilities, boolean includeSummary) {
		if (capabilities == null || capabilities.isEmpty()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("renderAgentCapabilities(...) skipped: no capability to render");
			}
			return "";
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin renderAgentCapabilities(...) includeSummary:" + includeSummary + " capabilities:"
					+ capabilities.getCapabilities().size() + " catalogs:" + capabilities.getCatalogs().size()
					+ " resources:" + capabilities.getResources().size() + " tools:" + capabilities.getTools().size());
		}
		// The body is rendered first so a capabilities block that ends up carrying no
		// renderable content (e.g. only a suppressed summary) is dropped entirely
		// instead of emitting an empty BEGIN/END envelope.
		StringBuffer body = new StringBuffer();
		if (includeSummary && capabilities.getSummary() != null && !capabilities.getSummary().isBlank()) {
			appendCapabilityLine(body, 1, CAPABILITIES_SUMMARY_PREFIX + capabilities.getSummary());
		}
		if (!capabilities.getCapabilities().isEmpty()) {
			appendCapabilityLine(body, 1, CAPABILITIES_LABEL);
			for (String capability : capabilities.getCapabilities()) {
				appendCapabilityBullet(body, 2, capability, null);
			}
		}
		appendCapabilityResourceList(body, capabilities.getCatalogs(), CATALOGS_LABEL);
		appendCapabilityResourceList(body, capabilities.getResources(), RESOURCES_LABEL);
		appendCapabilityResourceList(body, capabilities.getTools(), TOOLS_LABEL);
		if (body.length() == 0) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End renderAgentCapabilities(...) dropped: the capability block carries no content");
			}
			return "";
		}
		StringBuffer buffer = new StringBuffer();
		appendCapabilityLine(buffer, 1, CAPABILITIES_BLOCK_BEGIN);
		buffer.append(body);
		appendCapabilityLine(buffer, 1, CAPABILITIES_BLOCK_END);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End renderAgentCapabilities(...) rendered " + buffer.length() + " character(s)");
		}
		return buffer.toString();
	}

	private void appendCapabilityLine(StringBuffer buffer, int depth, String text) {
		buffer.append(CAPABILITY_INDENT.repeat(Math.max(1, depth)));
		buffer.append(text);
		buffer.append(NEWLINE);
	}

	private void appendCapabilityBullet(StringBuffer buffer, int depth, String name, String description) {
		StringBuilder line = new StringBuilder();
		line.append(AGENT_LIST_ITEM_PREFIX);
		if (name != null) {
			line.append(name);
		}
		if (description != null && !description.isBlank()) {
			line.append(AGENT_DESCRIPTION_SEPARATOR);
			line.append(description);
		}
		appendCapabilityLine(buffer, depth, line.toString());
	}

	private void appendCapabilityResourceList(StringBuffer buffer, List<AgentCapabilityResource> resources,
			String label) {
		if (resources == null || resources.isEmpty()) {
			return;
		}
		appendCapabilityLine(buffer, 1, label);
		for (AgentCapabilityResource resource : resources) {
			if (resource == null) {
				continue;
			}
			String name = resource.getName() != null ? resource.getName() : resource.getCode();
			appendCapabilityBullet(buffer, 2, name, resource.getDescription());
		}
	}

	protected String createAgentIdentityDescription(GAgentRole agentRole, AgentNetworkParticipant contextAgentPersona) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin createAgentIdentityDescription(...) agentRole:"
					+ (agentRole != null ? agentRole.getCode() : null) + " persona:"
					+ (contextAgentPersona != null ? contextAgentPersona.getAgentContextualName() : null));
		}
		StringBuffer buffer = new StringBuffer();
		if (contextAgentPersona != null && contextAgentPersona.getAgentContextualName() != null
				&& !contextAgentPersona.getAgentContextualName().isBlank()) {
			buffer.append(ACTING_AS_PERSONA);
			buffer.append(contextAgentPersona.getAgentContextualName());
			buffer.append(NEWLINE);
		}
		if (agentRole != null) {
			if (agentRole.getCode() != null) {
				buffer.append(YOU_ARE_AN_AGENT_WITH_ROLE);
				buffer.append(agentRole.getCode());
				buffer.append(NEWLINE);
			}
			String roleExplanation = agentRole.getLongExplanation() != null ? agentRole.getLongExplanation()
					: agentRole.getDescription();
			if (roleExplanation != null && !roleExplanation.isBlank()) {
				buffer.append(DESCRIPTION_OF_YOUR_ROLE);
				buffer.append(roleExplanation);
				buffer.append(NEWLINE);
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End createAgentIdentityDescription(...) rendered " + buffer.length() + " character(s)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_IDENTITY>");
			LOGGER.trace(buffer.toString());
			LOGGER.trace("</AGENT_IDENTITY>");
		}
		return buffer.toString();
	}

	protected String createNetworkScenaryDescription(GAgentsNetwork network) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("createNetworkScenaryDescription(...) network:" + (network != null ? network.getCode() : null)
					+ " scenarioDescriptionProvided:"
					+ (network != null && network.getScenarioDescription() != null));
		}
		StringBuffer buffer = new StringBuffer();
		if (network.getScenarioDescription() != null) {
			buffer.append(THE_DESCRIPTION_OF_THE_NETWORK_SCENARIO_IS + network.getScenarioDescription());
			buffer.append(NEWLINE);
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<NETWORK_SCENARIO>");
			LOGGER.trace(buffer.toString());
			LOGGER.trace("</NETWORK_SCENARIO>");
		}
		return buffer.toString();
	}

	/**
	 * Builds a network-wide roster of every participating agent's exported
	 * capabilities, catalogs, resources and tools, regardless of which agents the
	 * current agent can reach. Each participant is resolved through the runtime DAO
	 * (so its concrete service and configuration drive the exported capabilities)
	 * and rendered with the same indented capability block used for reachable
	 * peers. Returns an empty string when the roster cannot be resolved (e.g. no
	 * runtime DAO available), keeping the descriptor best-effort.
	 */
	protected String createNetworkAgentsCapabilitiesDescription(GAgentsNetwork network,
			IGAgentsNetworkRuntimeDao agentsDao) {
		if (network == null || network.getAgents() == null || agentsDao == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("createNetworkAgentsCapabilitiesDescription(...) skipped: network:" + (network != null)
						+ " participants:" + (network != null && network.getAgents() != null) + " runtimeDao:"
						+ (agentsDao != null));
			}
			return "";
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin createNetworkAgentsCapabilitiesDescription(...) network:" + network.getCode()
					+ " participants:" + network.getAgents().size());
		}
		StringBuffer buffer = new StringBuffer();
		for (AgentNetworkParticipant participant : network.getAgents()) {
			if (participant == null || participant.getAgentConfigCode() == null) {
				continue;
			}
			// The runtime agents, like the communication lists, are keyed by network agent
			// name (the configuration code plus the contextual name): the name the agents
			// are addressed with.
			final String networkAgentName = participant.getNetworkAgentName();
			RuntimeAgentInfos agent = resolvePeer(networkAgentName, agentsDao);
			if (agent == null || agent.getService() == null) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("createNetworkAgentsCapabilitiesDescription(...) participant:" + networkAgentName
							+ " has no runtime agent, left out of the roster");
				}
				continue;
			}
			buffer.append(AGENT_LIST_ITEM_PREFIX);
			buffer.append(networkAgentName);
			String description = resolvePeerDescription(agent);
			if (description != null && !description.isBlank()) {
				buffer.append(AGENT_DESCRIPTION_SEPARATOR);
				buffer.append(description);
			}
			buffer.append(NEWLINE);
			String capabilities = resolvePeerCapabilities(agent);
			if (!capabilities.isEmpty()) {
				buffer.append(capabilities);
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End createNetworkAgentsCapabilitiesDescription(...) rendered " + buffer.length()
					+ " character(s)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<NETWORK_AGENTS_CAPABILITIES>");
			LOGGER.trace(buffer.toString());
			LOGGER.trace("</NETWORK_AGENTS_CAPABILITIES>");
		}
		return buffer.toString();
	}

	/**
	 * A contribution's rendered form together with its token size, memoised for the
	 * duration of one windowing pass. Paging N contributions into W windows revisits
	 * the tail of the list on every window, so rendering and tokenising the same
	 * contribution again each time is pure waste: nothing it depends on can change
	 * while the pass runs. Tokenising is the expensive half - see
	 * ITokensCountable.stringsTokensSize.
	 */
	private record RenderedContribution(String text, int tokens) {
	}

	/**
	 * Renders a contribution once per windowing pass, reusing the memo on later
	 * windows. The cache is per pass, never shared between calls, so a contribution
	 * whose data changes between passes is still re-rendered.
	 */
	private RenderedContribution renderOnce(AgentProducedSessionContribution contribution,
			Map<Integer, RenderedContribution> renderedCache) {
		return renderedCache.computeIfAbsent(contribution.getContributionUniqueNr(), nr -> {
			final String rendered = renderContribution(contribution);
			return new RenderedContribution(rendered, ITokensCountable.stringsTokensSize(rendered));
		});
	}

	@AllArgsConstructor
	@Getter
	protected static class RenderedRange {
		final int startContribution;
		final int lastContribution;
		final String context;
		final boolean finishedContributions;
	}

	protected RenderedRange render(AgentsCollaborationSessionContext session, Integer lastTurn,
			int actualContributionNr, int remainingBudget, boolean split,
			Map<Integer, RenderedContribution> renderedCache) {
		final int lastKnowledge = lastTurn == null ? 0 : lastTurn;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin render(sharedContext) after contribution:" + lastKnowledge + " actualContributionNr:"
					+ actualContributionNr + " remainingBudget:" + remainingBudget + " (tok) split:" + split);
		}
		List<AgentProducedSessionContribution> newGeneratedKnowledge = session
				.getSampledContributionsAfter(lastKnowledge);
		if (newGeneratedKnowledge.isEmpty()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End render(sharedContext): no new contribution after " + lastKnowledge);
			}
			return new RenderedRange(0, 0, "", true);
		}
		// Group by agent, preserving first-appearance (chronological) order.
		List<AgentProducedSessionContribution> remainingContributions = session
				.getSampledContributionsAfter(lastKnowledge);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Rendering " + remainingContributions.size() + " shared context contribution(s) in "
					+ (split ? "budget batched" : "single block") + " mode");
		}
		if (split) {
			return renderBatchedContributions(remainingContributions, remainingBudget, renderedCache);
		} else {
			return renderAllContributions(remainingContributions, remainingBudget);
		}

	}

	protected String renderContribution(AgentProducedSessionContribution agentProducedSessionContribution) {
		return wrapContribution(agentProducedSessionContribution,
				renderSharedContributionData(agentProducedSessionContribution.getData()));
	}

	/**
	 * Renders the data of a contribution for the shared context. Subclasses may
	 * render it differently, e.g. as a digest, when the agent needs less than the
	 * whole of it.
	 */
	protected String renderSharedContributionData(Object data) {
		return renderContributionData(data);
	}

	private static boolean hasStatusNotices(AgentProducedSessionContribution contribution) {
		return contribution.getStatusNotices() != null && !contribution.getStatusNotices().isEmpty();
	}

	/**
	 * Frames the rendered data of a contribution with its agent's markers and its
	 * status notices, if any (see {@link AgentsExchangeMessage#getStatusNotices()}).
	 */
	private String wrapContribution(AgentProducedSessionContribution agentProducedSessionContribution,
			String contributionAsString) {
		StringBuffer inner = new StringBuffer();
		final List<String> statusNotices = agentProducedSessionContribution.getStatusNotices();
		final boolean hasData = contributionAsString != null && !contributionAsString.isBlank();
		final boolean hasStatus = statusNotices != null && !statusNotices.isEmpty();
		// a contribution with no data still tells its status (e.g. no source could be searched)
		if (hasData || hasStatus) {
			inner.append(BEGIN_CONTEXT_CONTRIBUTION_FROM_AGENT);
			inner.append(agentProducedSessionContribution.getAgentName());
			inner.append(NEWLINE);
			if (hasStatus) {
				for (String notice : statusNotices) {
					inner.append(CONTRIBUTION_STATUS).append(notice).append(NEWLINE);
				}
			}
			if (hasData) {
				inner.append(contributionAsString);
			}
			inner.append(END_AGENT_CONTEXT_CONTRIBUTION);
			inner.append(NEWLINE);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("renderContribution(...) contributionNr:"
					+ agentProducedSessionContribution.getContributionUniqueNr() + " agent:"
					+ agentProducedSessionContribution.getAgentName() + " rendered " + inner.length() + " character(s)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_CONTRIBUTION nr=" + agentProducedSessionContribution.getContributionUniqueNr()
					+ " agent=" + agentProducedSessionContribution.getAgentName() + ">");
			LOGGER.trace(inner.toString());
			LOGGER.trace("</AGENT_CONTRIBUTION>");
		}
		return inner.toString();
	}

	/**
	 * Renders all the contributions in one block, whatever their size.
	 *
	 * @deprecated unbounded: {@link #render(AgentsCollaborationSessionContext, Integer, int, int, boolean, Map)}
	 *             renders the single block through
	 *             {@link #renderAllContributions(List, int)}, which fits it in the
	 *             token budget
	 */
	@Deprecated
	protected RenderedRange renderAllContributions(List<AgentProducedSessionContribution> remainingContributions) {
		StringBuffer inner = new StringBuffer();
		int minContribution = Integer.MAX_VALUE;
		int maxContribution = 0;
		for (AgentProducedSessionContribution agentProducedSessionContribution : remainingContributions) {
			minContribution = Math.min(agentProducedSessionContribution.getContributionUniqueNr(), minContribution);
			maxContribution = Math.max(agentProducedSessionContribution.getContributionUniqueNr(), maxContribution);
			inner.append(renderContribution(agentProducedSessionContribution));
		}
		StringBuffer buffer = new StringBuffer();
		if (!inner.isEmpty()) {
			buffer.append(BEGIN_SHARED_CONTEXT_DELTA);
			buffer.append(NEWLINE);
			buffer.append(inner.toString());
			buffer.append(END_SHARED_CONTEXT_DELTA);
			buffer.append(NEWLINE);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("renderAllContributions(...) rendered " + remainingContributions.size()
					+ " contribution(s) in range [" + minContribution + ".." + maxContribution + "] size:"
					+ ITokensCountable.stringsTokensSize(buffer.toString()) + " (tok)");
		}
		return new RenderedRange(minContribution, maxContribution, buffer.toString(), true);
	}

	/**
	 * Renders all the contributions in one block fitted in the token budget. When
	 * they do not fit, the budget is shared equally among them: a contribution
	 * smaller than its share goes in whole and leaves the rest of its share to the
	 * larger ones, which are cut to their share and marked as truncated. Within the
	 * budget the block is the same as the unbounded one.
	 *
	 * @param remainingContributions the contributions to render
	 * @param remainingBudget        the tokens the block may take
	 */
	protected RenderedRange renderAllContributions(List<AgentProducedSessionContribution> remainingContributions,
			int remainingBudget) {
		int minContribution = Integer.MAX_VALUE;
		int maxContribution = 0;
		List<AgentProducedSessionContribution> rendered = new ArrayList<>();
		List<String> data = new ArrayList<>();
		int framingTokens = ITokensCountable.stringsTokensSize(BEGIN_SHARED_CONTEXT_DELTA + NEWLINE + END_SHARED_CONTEXT_DELTA + NEWLINE);
		for (AgentProducedSessionContribution contribution : remainingContributions) {
			String contributionData = renderSharedContributionData(contribution.getData());
			if (contributionData == null || contributionData.isBlank()) {
				if (!hasStatusNotices(contribution)) {
					continue;
				}
				// no data, but how it was produced is still told (e.g. no source could be searched)
				contributionData = "";
			}
			minContribution = Math.min(contribution.getContributionUniqueNr(), minContribution);
			maxContribution = Math.max(contribution.getContributionUniqueNr(), maxContribution);
			rendered.add(contribution);
			data.add(contributionData);
			framingTokens += ITokensCountable.stringsTokensSize(wrapContribution(contribution, "-"));
		}
		List<String> fitted = fitEqually(data, Math.max(remainingBudget - framingTokens, MIN_SHARED_CONTEXT_TOKENS));
		StringBuffer inner = new StringBuffer();
		for (int i = 0; i < rendered.size(); i++) {
			inner.append(wrapContribution(rendered.get(i), fitted.get(i)));
		}
		StringBuffer buffer = new StringBuffer();
		if (!inner.isEmpty()) {
			buffer.append(BEGIN_SHARED_CONTEXT_DELTA);
			buffer.append(NEWLINE);
			buffer.append(inner.toString());
			buffer.append(END_SHARED_CONTEXT_DELTA);
			buffer.append(NEWLINE);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("renderAllContributions(...) rendered " + rendered.size() + " contribution(s) in range ["
					+ minContribution + ".." + maxContribution + "] size:"
					+ ITokensCountable.stringsTokensSize(buffer.toString()) + " (tok) budget:" + remainingBudget
					+ " (tok)");
		}
		return new RenderedRange(rendered.isEmpty() ? 0 : minContribution, maxContribution, buffer.toString(), true);
	}

	/**
	 * Pages the contributions after the given one into shared-context windows of at
	 * most the budget each, in order and without losing any content: the
	 * contributions are packed together while they fit, and a contribution larger
	 * than a window is split into consecutive parts, each in a window of its own.
	 *
	 * @param session             the collaboration session
	 * @param startedContribution the first contribution to render
	 * @param budget              the tokens a window may take
	 * @return the windows' shared context, empty when there is no contribution
	 */
	protected List<String> windowSharedContext(AgentsCollaborationSessionContext session, int startedContribution,
			int budget) {
		List<AgentProducedSessionContribution> contributions = session.getSampledContributionsAfter(startedContribution);
		int windowFraming = ITokensCountable
				.stringsTokensSize(BEGIN_SHARED_CONTEXT_DELTA + NEWLINE + END_SHARED_CONTEXT_DELTA + NEWLINE);
		int windowBudget = Math.max(budget - windowFraming, MIN_SHARED_CONTEXT_TOKENS);
		List<String> pieces = new ArrayList<>();
		List<Integer> sizes = new ArrayList<>();
		for (AgentProducedSessionContribution contribution : contributions) {
			String data = renderSharedContributionData(contribution.getData());
			if (data == null || data.isBlank()) {
				if (!hasStatusNotices(contribution)) {
					continue;
				}
				// no data, but how it was produced is still told (e.g. no source could be searched)
				data = "";
			}
			String whole = wrapContribution(contribution, data);
			int wholeTokens = ITokensCountable.stringsTokensSize(whole);
			if (wholeTokens <= windowBudget) {
				pieces.add(whole);
				sizes.add(wholeTokens);
				continue;
			}
			int partFraming = ITokensCountable.stringsTokensSize(wrapContribution(contribution, "(part 99 of 99)" + NEWLINE));
			List<String> parts = splitToTokens(data, Math.max(windowBudget - partFraming, MIN_SHARED_CONTEXT_TOKENS));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Contribution:" + contribution.getContributionUniqueNr() + " of " + wholeTokens
						+ " (tok) over the window budget:" + windowBudget + " (tok) split into " + parts.size()
						+ " part(s)");
			}
			for (int i = 0; i < parts.size(); i++) {
				String part = wrapContribution(contribution,
						"(part " + (i + 1) + " of " + parts.size() + ")" + NEWLINE + parts.get(i));
				pieces.add(part);
				sizes.add(ITokensCountable.stringsTokensSize(part));
			}
		}
		List<String> windows = new ArrayList<>();
		StringBuilder current = new StringBuilder();
		int used = 0;
		for (int i = 0; i < pieces.size(); i++) {
			if (current.length() > 0 && used + sizes.get(i) > windowBudget) {
				windows.add(BEGIN_SHARED_CONTEXT_DELTA + NEWLINE + current + END_SHARED_CONTEXT_DELTA + NEWLINE);
				current.setLength(0);
				used = 0;
			}
			current.append(pieces.get(i));
			used += sizes.get(i);
		}
		if (current.length() > 0) {
			windows.add(BEGIN_SHARED_CONTEXT_DELTA + NEWLINE + current + END_SHARED_CONTEXT_DELTA + NEWLINE);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("windowSharedContext(...) paged " + contributions.size() + " contribution(s) after:"
					+ startedContribution + " as " + pieces.size() + " piece(s) into " + windows.size()
					+ " window(s) of at most " + windowBudget + " (tok)");
		}
		return windows;
	}

	/**
	 * Splits the text into consecutive chunks of about the given tokens each, cutting
	 * at a line end or else at a blank where one is close to the limit.
	 */
	protected static List<String> splitToTokens(String text, int maxTokens) {
		int total = ITokensCountable.stringsTokensSize(text);
		if (text == null || text.isEmpty() || total <= maxTokens) {
			return List.of(text != null ? text : "");
		}
		double charsPerToken = ((double) text.length()) / total;
		int chunkChars = Math.max(1, (int) (Math.max(maxTokens, 1) * charsPerToken));
		List<String> chunks = new ArrayList<>();
		int start = 0;
		while (start < text.length()) {
			int size = chunkChars;
			int end = chunkEnd(text, start, size);
			// The average characters per token of the whole text is only an estimate for
			// a chunk: measure it, and shrink it until it fits.
			for (int attempt = 0; attempt < 8 && end - start > 1; attempt++) {
				int tokens = ITokensCountable.stringsTokensSize(text.substring(start, end));
				if (tokens <= maxTokens) {
					break;
				}
				size = Math.max(1, (int) (((double) (end - start)) * maxTokens / tokens * 0.95));
				end = chunkEnd(text, start, size);
			}
			chunks.add(text.substring(start, end));
			start = end;
		}
		if (STATIC_LOGGER.isDebugEnabled()) {
			STATIC_LOGGER.debug("splitToTokens(...) split " + total + " (tok) into " + chunks.size()
					+ " chunk(s) of at most " + maxTokens + " (tok)");
		}
		return chunks;
	}

	/**
	 * The end of the chunk of about the given characters from start, moved back to a
	 * line end or else to a blank when one is in its second half.
	 */
	private static int chunkEnd(String text, int start, int chars) {
		int end = Math.min(text.length(), start + chars);
		if (end < text.length()) {
			int lowest = start + chars / 2;
			int newline = text.lastIndexOf('\n', end - 1);
			int blank = text.lastIndexOf(' ', end - 1);
			if (newline >= lowest) {
				end = newline + 1;
			} else if (blank >= lowest) {
				end = blank + 1;
			}
		}
		return Math.max(end, start + 1);
	}

	/**
	 * The token budget of an agent's placeholders: two thirds of what the model's
	 * context leaves after the prompt template and, when the prompt asks for them, the
	 * chat history the model call adds as messages of its own and the request's
	 * documents it renders.
	 */
	protected int agentTokenBudget(IGConfigurableChatModel agentModel, GPromptTemplateConfig prompt,
			IChatRequestContext chatRequestContext) {
		final int history = chatHistoryTokens(prompt, chatRequestContext);
		final int documents = contextDocumentsTokens(prompt, chatRequestContext);
		// the tokens budget's share of what the context leaves (ai.gebo.llms.tokens-budget.factor)
		final int budget = (int) ((agentModel.getContextLength() - prompt.getTokensSize() - history - documents)
				* BaseLLMSInvokingService.ERRONEUS_TOKEN_LENGTH_ERROR_COEFF);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("agentTokenBudget(...) agent:" + getId() + " contextLength:" + agentModel.getContextLength()
					+ " prompt:" + prompt.getTokensSize() + " (tok) chat history:" + history
					+ " (tok) context documents:" + documents + " (tok) budget:" + budget + " (tok)");
		}
		return budget;
	}

	/**
	 * The tokens of the request's documents a model call renders for the prompt: when
	 * the prompt requires the context documents and one of its templates has the
	 * documents placeholder.
	 */
	public static int contextDocumentsTokens(GPromptTemplateConfig prompt, IChatRequestContext chatRequestContext) {
		if (prompt == null || chatRequestContext == null || (prompt.getContextDocuments() != null
				&& prompt.getContextDocuments() != ai.gebo.architecture.ai.model.ContextContentRequired.REQUIRED)) {
			return 0;
		}
		final String placeholder = "{" + IChatRequestContext.DOCUMENTS_PROMPT_PARAM + "}";
		final boolean rendered = (prompt.getSystemPromptTemplate() != null
				&& prompt.getSystemPromptTemplate().contains(placeholder))
				|| (prompt.getUserPromptTemplate() != null && prompt.getUserPromptTemplate().contains(placeholder));
		final List<Document> documents = rendered ? chatRequestContext.getDocuments() : null;
		if (documents == null || documents.isEmpty()) {
			return 0;
		}
		return (int) Math.min(Integer.MAX_VALUE, BaseLLMSInvokingService.weight(documents));
	}

	/**
	 * The tokens of the chat history a model call adds for the prompt: the
	 * consolidated history and the interactions, when the prompt requires the history.
	 */
	public static int chatHistoryTokens(GPromptTemplateConfig prompt, IChatRequestContext chatRequestContext) {
		if (prompt == null || chatRequestContext == null || (prompt.getChatHistory() != null
				&& prompt.getChatHistory() != ai.gebo.architecture.ai.model.ContextContentRequired.REQUIRED)) {
			return 0;
		}
		int tokens = 0;
		if (chatRequestContext.getConsolidatedHistory() != null) {
			tokens += ITokensCountable.stringsTokensSize(chatRequestContext.getConsolidatedHistory());
		}
		if (chatRequestContext.getInteractions() != null) {
			for (ai.gebo.llms.abstraction.layer.model.IChatSessionEntry entry : chatRequestContext.getInteractions()) {
				tokens += ITokensCountable.stringsTokensSize(entry.getUser(), entry.getAssistant());
			}
		}
		return tokens;
	}

	/**
	 * Fits the pieces in the budget sharing it equally ("water filling"): the pieces
	 * are visited from the smallest, each gets an equal share of the budget left, a
	 * piece smaller than its share keeps its whole size and leaves the difference to
	 * the following, larger, ones. The pieces over their share are cut to it and
	 * marked with their original size.
	 *
	 * @param pieces the rendered pieces, null for empty
	 * @param budget the tokens all the pieces may take
	 * @return the fitted pieces, in the same order
	 */
	public static List<String> fitEqually(List<String> pieces, int budget) {
		int n = pieces.size();
		int[] sizes = new int[n];
		long total = 0;
		for (int i = 0; i < n; i++) {
			sizes[i] = pieces.get(i) == null ? 0 : ITokensCountable.stringsTokensSize(pieces.get(i));
			total += sizes[i];
		}
		if (total <= budget) {
			return new ArrayList<>(pieces);
		}
		Integer[] bySize = new Integer[n];
		for (int i = 0; i < n; i++) {
			bySize[i] = i;
		}
		java.util.Arrays.sort(bySize, (a, b) -> Integer.compare(sizes[a], sizes[b]));
		int[] allowances = new int[n];
		long left = Math.max(budget, 0);
		for (int k = 0; k < n; k++) {
			int index = bySize[k];
			long share = left / (n - k);
			allowances[index] = (int) Math.min(sizes[index], share);
			left -= allowances[index];
		}
		List<String> out = new ArrayList<>(n);
		for (int i = 0; i < n; i++) {
			out.add(sizes[i] <= allowances[i] ? pieces.get(i) : truncateMarkingSize(pieces.get(i), allowances[i], sizes[i]));
		}
		if (STATIC_LOGGER.isDebugEnabled()) {
			STATIC_LOGGER.debug("fitEqually(...) fitted " + n + " piece(s) of " + total + " (tok) in a budget of "
					+ budget + " (tok)");
		}
		return out;
	}

	/**
	 * Cuts the text to about the allowance, marking that it was truncated and how
	 * large it was.
	 */
	protected static String truncateMarkingSize(String text, int allowanceTokens, int originalTokens) {
		String marker = "...(truncated content: about " + Math.max(allowanceTokens, 0) + " of " + originalTokens
				+ " tokens shown)";
		if (text == null || text.isEmpty() || allowanceTokens <= 0) {
			return marker;
		}
		// The characters per token of this text, so the cut lands near the allowance
		// whatever the estimator.
		double charsPerToken = originalTokens > 0 ? ((double) text.length()) / originalTokens : 4.2;
		int cut = Math.min(text.length(), (int) (allowanceTokens * charsPerToken));
		return text.substring(0, cut) + marker;
	}

	/**
	 * Renders one window with a memo of its own. A single window gains nothing from
	 * caching; the paging loop in createAgentTemplateParams(...) passes its own memo
	 * so the windows of one pass share it.
	 */
	protected RenderedRange renderBatchedContributions(List<AgentProducedSessionContribution> remainingContributions,
			int remainingBudget) {
		return renderBatchedContributions(remainingContributions, remainingBudget,
				new HashMap<Integer, RenderedContribution>());
	}

	protected RenderedRange renderBatchedContributions(List<AgentProducedSessionContribution> remainingContributions,
			int remainingBudget, Map<Integer, RenderedContribution> renderedCache) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin renderBatchedContributions(...) candidates:"
					+ (remainingContributions != null ? remainingContributions.size() : 0) + " budget:" + remainingBudget
					+ " (tok)");
		}
		StringBuffer inner = new StringBuffer();
		int minContribution = Integer.MAX_VALUE;
		int maxContribution = 0;
		int insertedSlots = 0;
		for (AgentProducedSessionContribution agentProducedSessionContribution : remainingContributions) {
			final RenderedContribution memo = renderOnce(agentProducedSessionContribution, renderedCache);
			final String rendered = memo.text();
			final int renderedTokens = memo.tokens();
			// The first contribution of a window always goes in, even when it alone is
			// over budget. A window that renders nothing cannot move the caller's cursor,
			// so the do/while in createAgentTemplateParams(...) would re-render the same
			// contribution for ever. This mirrors the coordinator's own batching
			// (TokensBudgetFluxCoordinator.emitQueueWhenPredicateTrue), which likewise
			// never drops an oversized element - it just lets it travel on its own.
			if (insertedSlots > 0 && renderedTokens > remainingBudget) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Window closed at contribution:"
							+ agentProducedSessionContribution.getContributionUniqueNr() + " size:" + renderedTokens
							+ " (tok) exceeds the remaining budget:" + remainingBudget + " (tok)");
				}
				// Stop at the first contribution that does not fit rather than scanning on:
				// the cursor below is the LAST included contribution, so the window has to
				// stay a contiguous range or the skipped ones would never be rendered.
				break;
			}
			remainingBudget -= renderedTokens;
			minContribution = Math.min(agentProducedSessionContribution.getContributionUniqueNr(), minContribution);
			maxContribution = Math.max(agentProducedSessionContribution.getContributionUniqueNr(), maxContribution);
			inner.append(rendered);
			insertedSlots++;
		}
		StringBuffer buffer = new StringBuffer();
		if (!inner.isEmpty()) {
			buffer.append(BEGIN_SHARED_CONTEXT_DELTA);
			buffer.append(NEWLINE);
			buffer.append(inner.toString());
			buffer.append(END_SHARED_CONTEXT_DELTA);
			buffer.append(NEWLINE);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End renderBatchedContributions(...) inserted:" + insertedSlots + " of "
					+ remainingContributions.size() + " contribution(s) range [" + minContribution + ".."
					+ maxContribution + "] leftBudget:" + remainingBudget + " (tok)");
		}
		return new RenderedRange(minContribution, maxContribution, buffer.toString(),
				insertedSlots >= remainingContributions.size());
	}

	private String renderContributionData(Object data) {
		if (data == null) {
			return "";
		}
		IGDocumentContentRenderer<Object> renderer = rendererFactory.get(data);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("renderContributionData(...) dataClass:" + data.getClass().getName() + " dedicatedRenderer:"
					+ (renderer != null));
		}
		String rendered = renderer == null ? genericRender(data) : renderer.render(data);
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<CONTRIBUTION_DATA class=" + data.getClass().getName() + ">");
			LOGGER.trace(rendered);
			LOGGER.trace("</CONTRIBUTION_DATA>");
		}
		return rendered;
	}

	protected <InputType, OutputType> String render(AgentPrivateSessionContext<InputType, OutputType> mySessionContext,
			int actualContributionNr, int remainingBudget) {
		Vector<AgentPrivateSessionContext<InputType, OutputType>.AgentInteraction> interactions = mySessionContext
				.getInteractions();
		final String solved = ResolvedConditionText.prepend(List.copyOf(mySessionContext.getSolvedConditions()), null);
		final boolean anySolved = solved != null && !solved.isBlank();
		if (interactions.isEmpty() && !anySolved) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("render(privateContext) skipped: the private session context holds no interaction");
			}
			return "";
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin render(privateContext) turns:" + interactions.size() + " actualContributionNr:"
					+ actualContributionNr + " remainingBudget:" + remainingBudget + " (tok)");
		}
		// Render the input and output of every turn, then share the budget
		// proportionally
		// across all rendered pieces (two pieces - input and output - per turn).
		List<String> pieces = new ArrayList<>(interactions.size() * 2);
		for (AgentPrivateSessionContext<InputType, OutputType>.AgentInteraction agentInteraction : interactions) {
			pieces.add(renderHandlingTruncate(agentInteraction.getInputMessage()));
			pieces.add(renderOutput(agentInteraction.getOutput()));
		}
		if (anySolved) {
			pieces.add(solved);
		}
		List<String> fitted = allocateProportional(pieces, remainingBudget);
		StringBuffer buffer = new StringBuffer();
		if (anySolved) {
			buffer.append(BEGIN_SOLVED_CONDITIONS);
			buffer.append(NEWLINE);
			buffer.append(fitted.get(fitted.size() - 1));
			buffer.append(NEWLINE);
			buffer.append(END_SOLVED_CONDITIONS);
			buffer.append(NEWLINE);
		}
		buffer.append(BEGIN_ACTUAL_AGENT_CALL_HISTORY);
		buffer.append(NEWLINE);
		int index = 1;
		for (int turn = 0; turn < interactions.size(); turn++) {
			String renderedInput = fitted.get(turn * 2);
			String renderedOutput = fitted.get(turn * 2 + 1);
			buffer.append(BEGIN_AGENT_TURN_ITEM + index);
			buffer.append(NEWLINE);
			buffer.append(TURN_INPUT);
			buffer.append(NEWLINE);
			buffer.append(renderedInput);
			buffer.append(NEWLINE);
			buffer.append(TURN_OUTPUT);
			buffer.append(NEWLINE);
			buffer.append(renderedOutput);
			buffer.append(NEWLINE);
			buffer.append(END_AGENT_TURN_ITEM + index);
			buffer.append(NEWLINE);
			index++;
		}
		buffer.append(END_ACTUAL_AGENT_CALL_HISTORY);
		buffer.append(NEWLINE);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End render(privateContext) rendered " + interactions.size() + " turn(s) size:"
					+ ITokensCountable.stringsTokensSize(buffer.toString()) + " (tok)");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_PRIVATE_CONTEXT>");
			LOGGER.trace(buffer.toString());
			LOGGER.trace("</AGENT_PRIVATE_CONTEXT>");
		}
		return buffer.toString();
	}

	protected <OutputType> String renderOutput(OutputType output) {
		if (output == null) {
			return "";
		}
		IGDocumentContentRenderer<Object> renderer = rendererFactory.get(output);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("renderOutput(...) outputClass:" + output.getClass().getName() + " dedicatedRenderer:"
					+ (renderer != null));
		}
		String rendered = renderer == null ? genericRender(output) : renderer.render(output);
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_OUTPUT class=" + output.getClass().getName() + ">");
			LOGGER.trace(rendered);
			LOGGER.trace("</AGENT_OUTPUT>");
		}
		return rendered;
	}

	protected <InputType> String renderHandlingTruncate(AgentsExchangeMessage<InputType> input) {
		return truncateToTokens(render(input), INPUT_SAMPLE_TOKEN_SIZE);
	}

	/**
	 * Shares a token budget across the given rendered pieces proportionally to
	 * their individual token sizes.
	 */
	private static List<String> allocateProportional(List<String> pieces, int budget) {
		int n = pieces.size();
		int[] sizes = new int[n];
		long total = 0;
		for (int i = 0; i < n; i++) {
			sizes[i] = pieces.get(i) == null ? 0 : ITokensCountable.stringsTokensSize(pieces.get(i));
			total += sizes[i];
		}
		if (total == 0 || total <= budget) {
			return new ArrayList<>(pieces);
		}
		List<String> out = new ArrayList<>(n);
		for (int i = 0; i < n; i++) {
			int allowance = (int) ((long) budget * sizes[i] / total);
			out.add(truncateToTokens(pieces.get(i), allowance));
		}
		return out;
	}

	/**
	 * Truncates the given text to (approximately) the supplied token allowance.
	 */
	protected static String truncateToTokens(String text, int allowanceTokens) {
		if (text == null || text.isEmpty()) {
			return "";
		}
		if (allowanceTokens <= 0) {
			return TRUNCATED_CONTENT_SUFFIX;
		}
		int howManyTokens = ITokensCountable.stringsTokensSize(text);
		if (howManyTokens <= allowanceTokens) {
			return text;
		}
		int approximatedIndex = (int) (((double) allowanceTokens) * 4.2);
		int maxIndex = Math.min(approximatedIndex, text.length());
		if (STATIC_LOGGER.isDebugEnabled()) {
			STATIC_LOGGER.debug("truncateToTokens(...) truncating from " + howManyTokens + " (tok) to the allowance of "
					+ allowanceTokens + " (tok)");
		}
		return text.substring(0, maxIndex) + TRUNCATED_CONTENT_SUFFIX;
	}

	protected <InputType> String render(AgentsExchangeMessage<InputType> input) {
		Object payload = input.getPayload();
		if (payload == null)
			return "";
		String inputAsString = null;
		IGDocumentContentRenderer<Object> renderer = rendererFactory.get(payload);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("render(exchangeMessage) payloadClass:" + payload.getClass().getName() + " dedicatedRenderer:"
					+ (renderer != null));
		}
		if (renderer == null) {
			inputAsString = genericRender(payload);
		} else {
			inputAsString = renderer.render(payload);
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_EXCHANGE_MESSAGE class=" + payload.getClass().getName() + ">");
			LOGGER.trace(inputAsString);
			LOGGER.trace("</AGENT_EXCHANGE_MESSAGE>");
		}
		return inputAsString;
	}

}
