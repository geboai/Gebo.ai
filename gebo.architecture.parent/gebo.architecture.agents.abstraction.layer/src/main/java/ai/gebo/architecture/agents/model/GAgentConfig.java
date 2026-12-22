package ai.gebo.architecture.agents.model;

import ai.gebo.acl.IAclInheritingResource;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

import org.springframework.data.annotation.Transient;

import com.fasterxml.jackson.annotation.JsonIgnore;

import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig.ChatModelThinkingOption;
import ai.gebo.model.IGObjectWithSecurity;
import ai.gebo.model.IJsonClonable;
import ai.gebo.model.annotations.GObjectReference;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@Document
@EntityDescription(description = "An agent configuration: its role, its agent service, its prompts, its chat model and its tools")
public class GAgentConfig extends GBaseObject
		implements IGObjectWithSecurity, IAclInheritingResource, IJsonClonable<GAgentConfig>, IGCopiedEntity {
	public static enum AgentType {
		AGENT, AGENTS_NETWORK
	}

	private AgentType agentType = AgentType.AGENT;
	@GObjectReference(referencedType = GAgentsNetwork.class)
	private String adaptedAgentNetworkCode;
	private String agentNetworkServiceCode;
	@NotNull
	private String agentServiceId = null;
	private String mainLoopPromptUseCode = null;
	private GPromptTemplateConfig customLoopPrompt = null;
	private Boolean subscribeAllTools = null;
	/**
	 * The role the agent plays, from the role library its prompts are built with:
	 * needed when its service builds prompts ({@code IGGenericAgentService#isBuildingPrompts()}),
	 * which the agents admin controller checks on save.
	 */
	private String agentRoleCode = null;

	private Boolean useDefaultChatModel = null;
	private ChatModelsUses useChatModelWithUse = null;
	@GObjectReference(referencedType = GBaseChatModelConfig.class, referencesExtensions = true)
	private GObjectRef<GBaseChatModelConfig> chatModelReference = null;
	private List<Integer> aclAliases = null;
	/** Whether the ACL was taken from the parent and follows it; null or false: its own. */
	private Boolean aclInherited = null;
	private Boolean defaultConfiguration = null;
	/**
	 * The probability threshold used for sampling, null by default.
	 */
	private Double topP = null;

	private Double temperature = null;
	private ChatModelThinkingOption thinking = null;
	private Boolean readOnly = null;
	/**
	 * How long the conditions this agent waits for keep waiting, and whether the run
	 * goes on when they stop; null, or none set, leaves it to the platform's default.
	 * A tool that sets its own expiry is not overridden by it.
	 */
	private AgentConditionsExpiry conditionsExpiry = null;
	/**
	 * A list of group identifiers that have access to the model configuration.
	 */
	protected List<String> accessibleGroups = null;

	/**
	 * A list of user identifiers that have access to the model configuration.
	 */
	protected List<String> accessibleUsers = null;

	/**
	 * A boolean flag indicating if access is granted to all users.
	 */
	protected Boolean accessibleToAll = null;

	/**
	 * A list of functions that are enabled for direct chat interaction.
	 */
	protected List<String> enabledFunctions = null;

	/**
	 * The ids of the tool sources whose tools this agent leaves out when it mounts
	 * every registered tool ({@link #subscribeAllTools}), on top of the system-wide
	 * exclusions of the automatic mounting: how the tool-calling agent of a network
	 * with search agents is kept off the search tools those agents already run, while
	 * it still operates the other tools (MCP tools, the basic tools of the system).
	 * Null or empty when the agent leaves out only the system-wide exclusions; the
	 * tools selected by name ({@link #enabledFunctions}) are never affected.
	 */
	protected List<String> excludedToolSources = null;

	/**
	 * The ids of the tool sources whose tools this agent mounts even when the
	 * installation keeps them out of automatic mounting
	 * ({@code ai.gebo.agents.tools.auto-mounting.excluded-tool-sources}): the
	 * counterpart of {@link #excludedToolSources}, for a family of tools that only
	 * some agents are meant to operate. An agent that mounts every registered tool
	 * ({@link #subscribeAllTools}) has no other way back to an excluded tool, its
	 * automatic mounting replacing the tools selected by name
	 * ({@link #enabledFunctions}) outright. Null or empty when the agent mounts
	 * nothing the installation excludes; what the configuration itself excludes
	 * stays excluded.
	 */
	protected List<String> additionalToolSources = null;

	/**
	 * The ids of the library types this agent works with: bundles of tools and the
	 * resources those tools work on - a working directory with its file tools, a
	 * sandbox with its code tools - which an agent is given whole. A library is
	 * named by its type and comes in block: every tool of it is mounted, none is
	 * chosen one by one, and the resources are whichever instance of the type the
	 * conversation holds. The tools are not registered: they are bound to the instance
	 * when the agent enters its execution, so a run with no conversation has none of
	 * them. Null or empty when the agent works with no library.
	 */
	protected List<String> libraryTypeIds = null;

	/**
	 * Whether this agent mounts every library type the installation has, on top of the
	 * ones it names ({@link #libraryTypeIds}): a library added to the installation
	 * reaches it with no change to its configuration. The ones it leaves out
	 * ({@link #excludedLibraryTypeIds}) and the ones mounted only on the agents naming
	 * them ({@code AIToolsAndResourcesLibraryType.mountedOnlyWhenAsked}) are not
	 * mounted: the counterpart of {@link #subscribeAllTools} for the libraries. Null
	 * or false when the agent mounts only the libraries it names.
	 */
	private Boolean subscribeAllLibraries = null;

	/**
	 * The ids of the library types this agent leaves out when it mounts every library
	 * ({@link #subscribeAllLibraries}); the ones it names ({@link #libraryTypeIds}) are
	 * never affected. Null or empty when it leaves out none.
	 */
	protected List<String> excludedLibraryTypeIds = null;

	/**
	 * The names of the tools this agent runs only once a person allows each call: the
	 * call, the tool and its arguments, is put to the conversation's user (or answered in
	 * the processes area), the work waiting for the answer; a refused call is not run and
	 * the model gets the person's message instead. Any tool the agent mounts can be listed,
	 * MCP tools included. Null or empty when every call runs as the model makes it.
	 */
	protected List<String> toolsNeedingConfirmation = null;

	/**
	 * The ones of {@link #toolsNeedingConfirmation} whose calls are action requests: the
	 * agent goes on, told the operation identifier of the request, a person decides on it
	 * later and the platform performs it once it is allowed. Only a tool that calls an
	 * outside system - an MCP server's, a web service's - can be performed when the run is
	 * over: any other listed here keeps the agent waiting. Null or empty for none.
	 */
	protected List<String> toolsRequestedAsActions = null;

	/**
	 * The code of the agent configuration this one is a copy of, only while the copy
	 * is being inserted: its code is made from it. Neither stored nor exchanged.
	 */
	@Transient
	@JsonIgnore
	private String copiedFromCode = null;

	/**
	 * The tools the code declaring this agent gives it, on top of the ones it mounts by
	 * name or from the tool sources: tools written inline where the configuration is
	 * built, called as any other tool (as the user, recorded, sized, confirmed by a
	 * person when listed in {@link #toolsNeedingConfirmation}) but registered by no tool
	 * source, so that the catalogue of the tools does not list them, no tool chooser
	 * offers them and no other agent mounts them. Volatile: set by code only, neither
	 * stored nor exchanged, so only an agent declared by a configuration bean
	 * ({@code IGDynamicAgentConfigDataSource}) keeps them; a stored agent, the copy of a
	 * declared one included, has none. Null for an agent with none.
	 */
	@Transient
	@JsonIgnore
	private AgentInlineTools inlineTools = null;

	/**
	 * The copy through JSON, carrying what JSON does not: the tools declared in code
	 * ({@link #inlineTools}), the same instance, which cannot be changed.
	 */
	@Override
	public GAgentConfig jsonClone(Class<GAgentConfig> type) {
		final GAgentConfig clone = IJsonClonable.super.jsonClone(type);
		clone.setInlineTools(inlineTools);
		return clone;
	}
}
