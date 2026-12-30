/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.agents.model.AgentInlineTools;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.agents.model.GAgentsNetwork.AgentNetworkParticipant;
import ai.gebo.architecture.agents.services.IAgentConfigDao;
import ai.gebo.architecture.agents.services.IAgentsNetworkDao;
import ai.gebo.architecture.ai.files.GConversationFile;
import ai.gebo.architecture.ai.files.GConversationFilesKeeper;
import ai.gebo.architecture.ai.files.IGConversationFilesKeeper;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import ai.gebo.llms.chat.abstraction.layer.repository.GUserChatSessionRepository;
import ai.gebo.security.services.PersonAllowedCall;
import ai.gebo.security.services.IdentityUtil;

/**
 * Performs an action request a person allowed: the tool is called as the owner of the
 * conversation it was asked in, with the rights they have now, and with the arguments
 * that were shown. Nothing is called when the tool is gone, when it is no longer theirs,
 * or when what it calls is not what was shown any more.
 */
@Component
public class ActionRequestPerformer {
	private static final Logger LOGGER = LoggerFactory.getLogger(ActionRequestPerformer.class);
	static final String NO_ACCOUNT = "It was not performed: the account of %s cannot be used";
	static final String NO_TOOL = "It was not performed: the tool %s is not there any more, or %s may not use it";
	static final String NOT_LATER = "It was not performed: the tool %s cannot be called outside its run";
	static final String CHANGED = "It was not performed: what the tool %s calls has changed since it was asked for."
			+ " Ask for it again";

	/** What performing a request gave: what the called system answered, or why it did not succeed. */
	record Outcome(boolean performed, String result, List<GConversationFile> files) {
		Outcome(boolean performed, String result) {
			this(performed, result, List.of());
		}
	}

	private final ObjectProvider<IGToolCallbackSourceRepositoryPattern> tools;
	// through the security directory: only the service owning the users stores them
	private final ObjectProvider<UserDetailsService> accounts;
	private final GUserChatSessionRepository sessions;
	private final ObjectProvider<IAgentsNetworkDao> networks;
	private final ObjectProvider<IAgentConfigDao> agentConfigs;

	public ActionRequestPerformer(ObjectProvider<IGToolCallbackSourceRepositoryPattern> tools,
			@Qualifier("directoryBackedUserDetailsService") ObjectProvider<UserDetailsService> accounts,
			GUserChatSessionRepository sessions,
			ObjectProvider<IAgentsNetworkDao> networks, ObjectProvider<IAgentConfigDao> agentConfigs) {
		this.tools = tools;
		this.accounts = accounts;
		this.sessions = sessions;
		this.networks = networks;
		this.agentConfigs = agentConfigs;
	}

	Outcome perform(GActionRequest request) {
		final UserDetails owner = accountOf(request.getOwner());
		if (owner == null || !owner.isEnabled()) {
			return new Outcome(false, NO_ACCOUNT.formatted(request.getOwner()));
		}
		try {
			// as the owner, and marked as the call a person allowed: a tool reaching its server with
			// the single sign-on of the person takes it from the owner's open session
			return IdentityUtil.create(owner).<Outcome, Exception>doRunAsWithReturnAndException(
					() -> PersonAllowedCall.during(request.getDecidedBy(), () -> call(request)));
		} catch (Exception | LinkageError failed) {
			LOGGER.warn("The action request " + request.getCode() + " could not be performed", failed);
			return new Outcome(false, "It did not succeed: "
					+ (failed.getMessage() != null ? failed.getMessage() : failed.getClass().getSimpleName()));
		}
	}

	/**
	 * Tells the tool of a request a person refused that its call is not made, so that a
	 * tool calling an outside system writes the refusal in the security log, as the
	 * owner of the conversation the call was asked in. Nothing is told when the tool or
	 * the account is gone.
	 */
	void refused(GActionRequest request) {
		final UserDetails owner = accountOf(request.getOwner());
		if (owner == null || !owner.isEnabled()) {
			return;
		}
		try {
			IdentityUtil.create(owner).<Void, Exception>doRunAsWithReturnAndException(() -> {
				if (toolOf(request) instanceof IGExternalToolCallback external) {
					external.refused(request.getToolInput(), contextOf(request, new GConversationFilesKeeper()),
							IGExternalToolCallback.REFUSED_BY_A_PERSON);
				}
				return null;
			});
		} catch (Exception | LinkageError failed) {
			LOGGER.error("The tool of the action request " + request.getCode() + " could not be told it was refused",
					failed);
		}
	}

	/**
	 * The tool the request asked for: the one declared in code for the agent that asked,
	 * which takes the place of a registered tool of its name there as it does in a run,
	 * else the registered one.
	 */
	private ToolCallback toolOf(GActionRequest request) {
		final ToolCallback declaredInCode = toolDeclaredInCodeFor(request);
		if (declaredInCode != null) {
			return declaredInCode;
		}
		final IGToolCallbackSourceRepositoryPattern repository = tools.getIfAvailable();
		return repository == null ? null
				: repository.getTools().stream()
						.filter(x -> request.getToolName().equals(x.getToolDefinition().name())).findFirst().orElse(null);
	}

	/**
	 * The tool of the request among the ones declared in code for the agent that asked
	 * ({@code GAgentConfig.inlineTools}), found from the network and the agent the
	 * request names: no tool source registers such a tool. Null when the request names
	 * no agent, when the network or the agent is gone, or when the agent declares no
	 * tool of that name.
	 */
	private ToolCallback toolDeclaredInCodeFor(GActionRequest request) {
		if (request.getNetworkCode() == null || request.getAgentName() == null || request.getToolName() == null) {
			return null;
		}
		final IAgentsNetworkDao networksDao = networks != null ? networks.getIfAvailable() : null;
		final IAgentConfigDao agentConfigsDao = agentConfigs != null ? agentConfigs.getIfAvailable() : null;
		if (networksDao == null || agentConfigsDao == null) {
			return null;
		}
		final GAgentsNetwork network = networksDao.findByCode(request.getNetworkCode());
		if (network == null || network.getAgents() == null) {
			return null;
		}
		for (AgentNetworkParticipant participant : network.getAgents()) {
			if (participant == null || !request.getAgentName().equals(participant.getNetworkAgentName())) {
				continue;
			}
			final GAgentConfig config = participant.getAgentConfigCode() != null
					? agentConfigsDao.findByCode(participant.getAgentConfigCode())
					: null;
			final ToolCallback tool = AgentInlineTools.declaredBy(config)
					? config.getInlineTools().find(request.getToolName())
					: null;
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Action request " + request.getCode() + ": the tool " + request.getToolName()
						+ (tool != null ? " is" : " is not") + " declared in code for the agent "
						+ request.getAgentName() + " of the network " + request.getNetworkCode());
			}
			return tool;
		}
		return null;
	}

	private Outcome call(GActionRequest request) {
		final ToolCallback tool = toolOf(request);
		if (tool == null) {
			return new Outcome(false, NO_TOOL.formatted(request.getToolName(), request.getOwner()));
		}
		if (!IGExternalToolCallback.isExternalTool(tool)) {
			return new Outcome(false, NOT_LATER.formatted(request.getToolName()));
		}
		final GConversationFilesKeeper files = new GConversationFilesKeeper();
		final ToolContext context = contextOf(request, files);
		final String result;
		if (tool instanceof IGConfirmableToolCallback confirmable) {
			if (!isWhatWasShown(request, confirmable.attributesOf(request.getToolInput()))) {
				return new Outcome(false, CHANGED.formatted(request.getToolName()));
			}
			result = confirmable.callConfirmed(request.getToolInput(), context);
		} else {
			result = tool.call(request.getToolInput(), context);
		}
		return new Outcome(!IGExternalToolCallback.isFailure(result), result, files.getWritten());
	}

	/** Whether the address and the operation that would be called are the ones the person read. */
	private static boolean isWhatWasShown(GActionRequest request, List<ToolCallAttribute> now) {
		return calledBy(request.getAttributes()).equals(calledBy(now));
	}

	private static Map<ToolCallAttribute.Kind, String> calledBy(List<ToolCallAttribute> attributes) {
		final Map<ToolCallAttribute.Kind, String> called = new HashMap<ToolCallAttribute.Kind, String>();
		for (ToolCallAttribute attribute : Objects.requireNonNullElse(attributes, List.<ToolCallAttribute>of())) {
			if (attribute.getKind() == ToolCallAttribute.Kind.ENDPOINT
					|| attribute.getKind() == ToolCallAttribute.Kind.OPERATION) {
				called.put(attribute.getKind(), attribute.getValue());
			}
		}
		return called;
	}

	/** The conversation, where the files the tool returns are kept, as long as it is there. */
	private ToolContext contextOf(GActionRequest request, GConversationFilesKeeper files) {
		final Map<String, Object> context = new HashMap<String, Object>();
		context.put(IGConversationFilesKeeper.TOOLS_CONTEXT_KEY, files);
		if (request.getConversationCode() != null && sessions.existsById(request.getConversationCode())) {
			context.put(ToolCallbackDeclarationUtil.CHAT_SESSION_CONTEXT_KEY, request.getConversationCode());
		}
		return new ToolContext(context);
	}

	private UserDetails accountOf(String username) {
		final UserDetailsService resolver = accounts.getIfAvailable();
		if (resolver == null || username == null) {
			return null;
		}
		try {
			return resolver.loadUserByUsername(username);
		} catch (RuntimeException notResolved) {
			LOGGER.warn("The account of " + username + " cannot be read: " + notResolved.getMessage());
			return null;
		}
	}
}
