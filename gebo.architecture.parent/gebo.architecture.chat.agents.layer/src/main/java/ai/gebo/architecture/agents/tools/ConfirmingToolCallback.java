/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.agents.tools;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

import ai.gebo.security.services.PersonAllowedCall;
import ai.gebo.architecture.agents.actions.ActionRequestDecisionTool;
import ai.gebo.architecture.agents.actions.ActionRequestsOfTheRun;
import ai.gebo.architecture.agents.actions.IActionRequestsRegistry.Filed;
import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.llms.abstraction.layer.services.RunAsToolCallback;
import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.model.ClarificationAnswer;
import ai.gebo.architecture.agents.model.ClarificationOption;
import ai.gebo.architecture.agents.model.ClarificationOptions;
import ai.gebo.architecture.agents.model.ToolCallConfirmationOptions;
import ai.gebo.architecture.agents.services.IGWaitExternalCondition;
import ai.gebo.architecture.agents.tools.ToolCallConfirmations.Decision;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.ai.service.ToolCallAttributes;
import ai.gebo.llms.abstraction.layer.model.RequestContextType;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCallingManagerFactory;
import ai.gebo.llms.abstraction.layer.services.toolcalling.IToolCallbacksDecorator;

/**
 * A tool an agent may run only once a person allows the call: the administrator lists
 * it in the agent's configuration ({@code toolsNeedingConfirmation}), whatever its source,
 * MCP tools included; or the tool says so by itself, for every agent that has it
 * ({@link IGConfirmableToolCallback}).
 * <p>
 * Called by the model, it does not run the tool: it puts the call - the tool and the
 * arguments the model gave - to a person as a question ({@link ToolCallConfirmationOptions},
 * {@value ToolCallConfirmationOptions#ALLOW} or {@value ToolCallConfirmationOptions#DENY},
 * with room for a message), declared to the loaded {@link IGWaitExternalCondition} as the
 * questions of the agents are, and the declaration ends the call: the network suspends
 * until the person answers. The agent is then executed again from the start, told the
 * answer ({@link #answered(AgentSuspendedWaitingCondition)}); when the model calls the
 * tool again with the same arguments, an allowed call runs and a refused one gets the
 * person's message as its result, without running. Only the option decides: a message
 * goes with either, and a message alone decides nothing. A call with other arguments, or
 * one nobody decided, is put to a person again.
 * <p>
 * A call that is an <b>action request</b> ({@link ToolCallConfirmation#ACTION_REQUEST})
 * stops nothing: it is filed ({@link ActionRequestsOfTheRun}), the model gets its
 * operation identifier and goes on, a person decides on it later in the human in the
 * loop panel, and the platform performs it once it is allowed. The agents of a
 * conversation that has action requests read what was decided on them with
 * {@link ActionRequestDecisionTool}. Where none can be filed such a call waits for the
 * person as the others.
 * <p>
 * Who is asked: a tool that says so by itself is confirmed in the conversation when a
 * person is in it, and by a human in the loop when a service asked (see
 * {@link RequestContextType}), each call on its own; one the agent's configuration
 * lists is put both in the conversation and among the human in the loop requests.
 * <p>
 * Where nothing can wait for a person the tool is not run: the model is told it needs a
 * confirmation that cannot be asked here.
 */
public class ConfirmingToolCallback implements ToolCallback {
	private static final Logger LOGGER = LoggerFactory.getLogger(ConfirmingToolCallback.class);
	/** What the person reads where the requests are listed; the table of the call goes with it. */
	static final String CONFIRM = "Allow the agent to make this call? ";
	/** What the model reads of the tool on top of its own description. */
	static final String NEEDS_CONFIRMATION = " Each call of this tool is put to a person, who allows or refuses it"
			+ " before it runs: the work stops until they answer.";
	static final String WAITING = "The call was put to a person, who allows or refuses it: the work stops here and"
			+ " goes on when they answer.";
	/** What the model reads of a tool whose calls are action requests. */
	static final String IS_AN_ACTION_REQUEST = " A call of this tool is an action request: it is not performed when you"
			+ " make it. A person decides on it later, and the platform performs it once it is allowed. The call gives"
			+ " you the operation identifier of the request: go on with your work without its result.";
	static final String REQUESTED = "The action is requested, and NOT performed: a person decides on it later in the"
			+ " human in the loop panel, and the platform performs it once it is allowed. Operation identifier: %s. Go"
			+ " on with your work without its result, do not request it again, and say in your answer that it was"
			+ " requested, with its operation identifier. What was decided is read later with the tool "
			+ ActionRequestDecisionTool.TOOL_NAME + ".";
	static final String REQUESTED_BEFORE = "This same action was already requested, it is not requested again. ";
	static final String NOT_AVAILABLE = IGConfirmableToolCallback.NOT_CONFIRMED;

	/**
	 * How a run can ask a person.
	 *
	 * @param context  whether a person is in the conversation
	 * @param possible whether an answer can ever reach the run
	 */
	public record Asking(RequestContextType context, boolean possible) {
		/** In the conversation, where somebody is. */
		public static final Asking IN_THE_CONVERSATION = new Asking(RequestContextType.CHAT, true);
	}

	private final ToolCallback delegate;
	private final ToolCallConfirmations confirmations;
	private final ToolDefinition definition;
	private final Asking asking;
	/** Whether the confirmation is the agent's configuration's, rather than what the tool says by itself. */
	private final boolean listedByTheAgent;
	/** Where the calls are filed as action requests; null when they wait for the person. */
	private final ActionRequestsOfTheRun actions;

	/** A tool the agent's configuration lists among the ones needing a confirmation. */
	public ConfirmingToolCallback(ToolCallback delegate, ToolCallConfirmations confirmations) {
		this(delegate, confirmations, true, Asking.IN_THE_CONVERSATION, null);
	}

	ConfirmingToolCallback(ToolCallback delegate, ToolCallConfirmations confirmations, boolean listedByTheAgent,
			Asking asking, ActionRequestsOfTheRun actions) {
		this.delegate = delegate;
		this.actions = actions;
		this.listedByTheAgent = listedByTheAgent;
		this.asking = asking;
		this.confirmations = confirmations != null ? confirmations : ToolCallConfirmations.NONE;
		final ToolDefinition own = delegate.getToolDefinition();
		this.definition = ToolDefinition.builder().name(own.name())
				.description((own.description() != null ? own.description() : "") 
						+ (actions != null ? IS_AN_ACTION_REQUEST : NEEDS_CONFIRMATION))
				.inputSchema(own.inputSchema()).build();
	}

	/** The decorator of an agent whose run has a person in its conversation. */
	public static IToolCallbacksDecorator decorator(Collection<String> toolsNeedingConfirmation,
			ToolCallConfirmations confirmations) {
		return decorator(toolsNeedingConfirmation, confirmations, Asking.IN_THE_CONVERSATION);
	}

	/**
	 * The decorator wrapping, among the tools of a model call, the ones that need a
	 * person's confirmation - the ones named, which are the agent's, and the ones that
	 * say so by themselves - with the decisions the agent's respawn was given.
	 */
	public static IToolCallbacksDecorator decorator(Collection<String> toolsNeedingConfirmation,
			ToolCallConfirmations confirmations, Asking asking) {
		return decorator(toolsNeedingConfirmation, List.of(), confirmations, asking, null);
	}

	/**
	 * The same, with the tools whose calls are action requests - the ones the agent's
	 * configuration names among its own, and the ones that say so by themselves, whatever
	 * the agent's configuration says - and, for the agents of a conversation that has
	 * action requests, the tool that reads what was decided on them.
	 *
	 * @param actions the action requests of the run; null where none can be filed
	 */
	public static IToolCallbacksDecorator decorator(Collection<String> toolsNeedingConfirmation,
			Collection<String> toolsRequestedAsActions, ToolCallConfirmations confirmations, Asking asking,
			ActionRequestsOfTheRun actions) {
		final Set<String> names = toolsNeedingConfirmation != null ? Set.copyOf(toolsNeedingConfirmation) : Set.of();
		final Set<String> later = toolsRequestedAsActions != null ? Set.copyOf(toolsRequestedAsActions) : Set.of();
		return tools -> {
			final List<ToolCallback> decorated = new ArrayList<ToolCallback>();
			for (ToolCallback tool : tools) {
				if (tool == null || tool.getToolDefinition() == null || tool instanceof ConfirmingToolCallback) {
					decorated.add(tool);
					continue;
				}
				final String name = tool.getToolDefinition().name();
				final ToolCallConfirmation own = IGConfirmableToolCallback.confirmationOf(tool);
				final boolean listed = names.contains(name);
				if (!listed && own == ToolCallConfirmation.NOT_NEEDED) {
					decorated.add(tool);
					continue;
				}
				final boolean requested = own != ToolCallConfirmation.NOT_NEEDED
						? own == ToolCallConfirmation.ACTION_REQUEST
						: later.contains(name) && isExternal(tool);
				decorated.add(new ConfirmingToolCallback(tool, confirmations, listed, asking,
						requested && actions != null && actions.canFile() ? actions : null));
			}
			if (!tools.isEmpty()) {
				final ToolCallback decisions = ActionRequestDecisionTool.of(actions);
				if (decisions != null) {
					decorated.add(decisions);
				}
			}
			return decorated;
		};
	}

	private static boolean isExternal(ToolCallback tool) {
		return tool instanceof RunAsToolCallback wrapped ? wrapped.isExternalTool()
				: IGExternalToolCallback.isExternalTool(tool);
	}

	@Override
	public ToolDefinition getToolDefinition() {
		return definition;
	}

	@Override
	public ToolMetadata getToolMetadata() {
		return delegate.getToolMetadata();
	}

	@Override
	public String call(String toolInput) {
		return call(toolInput, null);
	}

	private static String allowedCall(java.util.concurrent.Callable<String> call) {
		try {
			return PersonAllowedCall.during(null, call);
		} catch (RuntimeException failed) {
			throw failed;
		} catch (Exception failed) {
			throw new IllegalStateException(failed);
		}
	}

	@Override
	public String call(String toolInput, ToolContext toolContext) {
		final String name = definition.name();
		if (actions != null) {
			return requested(name, toolInput);
		}
		final boolean ofItsOwn = IGConfirmableToolCallback.needsConfirmation(delegate);
		final Decision decision = ofItsOwn ? confirmations.takeDecisionFor(name, toolInput)
				: confirmations.decisionFor(name, toolInput);
		if (decision != null) {
			if (decision.allowed()) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("The call to " + name + " was allowed by a person: it runs");
				}
				// marked as allowed by a person: answered with nobody connected, a tool reaching its
				// server with the single sign-on of the person takes it from their open session
				return allowedCall(() -> delegate instanceof IGConfirmableToolCallback confirmable
						? confirmable.callConfirmed(toolInput, toolContext)
						: delegate.call(toolInput, toolContext));
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The call to " + name + (decision.answered() ? " was refused by a person"
						: " was not answered by the person asked") + ": it does not run");
			}
			notRun(toolInput, toolContext, decision.answered() ? IGExternalToolCallback.REFUSED_BY_A_PERSON
					: IGExternalToolCallback.NOT_ANSWERED);
			return refused(name, decision.message());
		}
		final IGWaitExternalCondition wait = toolContext != null
				? GeboToolCallingManagerFactory.control(toolContext, IGWaitExternalCondition.class)
				: null;
		if (wait == null || !listedByTheAgent && !asking.possible()) {
			LOGGER.info("The call to " + name + " needs a person's confirmation where nobody can be asked: not run");
			notRun(toolInput, toolContext, IGExternalToolCallback.NOBODY_ASKED);
			return NOT_AVAILABLE;
		}
		final ToolCallConfirmationOptions options = new ToolCallConfirmationOptions();
		options.setToolName(name);
		options.setArguments(toolInput);
		final List<ToolCallAttribute> called = saidByTheTool(toolInput);
		options.setAttributes(new ArrayList<ToolCallAttribute>(attributesOf(name, called, toolInput)));
		options.setQuestion(questionOf(name, called, toolInput));
		options.setOptions(new ArrayList<ClarificationOption>(List.of(
				ClarificationOption.of(ToolCallConfirmationOptions.ALLOW, "The tool runs with these arguments"),
				ClarificationOption.of(ToolCallConfirmationOptions.DENY,
						"The tool does not run; you may tell the agent why or what to do instead"))));
		options.setMultipleChoice(false);
		options.setCustomAnswerAllowed(true);
		final AgentSuspendedWaitingCondition<ClarificationAnswer, ClarificationOptions> condition = new AgentSuspendedWaitingCondition<ClarificationAnswer, ClarificationOptions>(
				ClarificationAnswer.class, CONFIRM + ToolCallAttributes.lineOf(name, options.getAttributes()),
				delegate.getToolDefinition().description(), null, true,
				ClarificationOptions.class, options);
		condition.setHumanInTheLoopProcessTreatment(
				listedByTheAgent || asking.context() == RequestContextType.NON_INTERACTIVE_SERVICE);
		wait.waitFor(condition);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The call to " + name + " was put to a person (condition:" + condition.getSuspendedConditionId()
					+ ")");
		}
		return WAITING;
	}

	/**
	 * Tells a tool calling an outside system that a call was not made, so that it writes
	 * the refusal in the security log as the user of the run; other tools are not told.
	 */
	private void notRun(String toolInput, ToolContext toolContext, String reason) {
		try {
			if (delegate instanceof RunAsToolCallback wrapped) {
				wrapped.refused(toolInput, toolContext, reason);
			} else if (delegate instanceof IGExternalToolCallback external) {
				external.refused(toolInput, toolContext, reason);
			}
		} catch (RuntimeException notTold) {
			// the refusal stands all the same
			LOGGER.error("The tool " + definition.name() + " could not be told that a call was not made (" + reason
					+ ")", notTold);
		}
	}

	/** What the tool says of what it calls, null when it says nothing. */
	private List<ToolCallAttribute> saidByTheTool(String toolInput) {
		return delegate instanceof IGConfirmableToolCallback confirmable ? confirmable.attributesOf(toolInput) : null;
	}

	private List<ToolCallAttribute> attributesOf(String name, List<ToolCallAttribute> called, String toolInput) {
		return called != null ? called
				: ToolCallAttributes.of(name, delegate.getToolDefinition().description(),
						delegate.getToolDefinition().inputSchema(), toolInput);
	}

	/** The call filed as an action request: what the model is told of it. */
	private String requested(String name, String toolInput) {
		final Filed filed = actions.file(name, toolInput, attributesOf(name, saidByTheTool(toolInput), toolInput));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The call to " + name + " is the action request " + filed.request().operationId()
					+ (filed.alreadyFiled() ? ", filed before" : ""));
		}
		return filed.alreadyFiled() ? REQUESTED_BEFORE + ActionRequestDecisionTool.describe(filed.request())
				: REQUESTED.formatted(filed.request().operationId());
	}

	/**
	 * The question in words alone, for a client that does not draw the table: what is
	 * called, when the tool says it, and the arguments as the model wrote them.
	 */
	private static String questionOf(String name, List<ToolCallAttribute> called, String toolInput) {
		final StringBuilder question = new StringBuilder("Allow the agent to run the tool \"").append(name)
				.append("\" with these arguments?\n").append(toolInput != null ? toolInput : "{}");
		if (called != null) {
			for (ToolCallAttribute attribute : called) {
				if (attribute.getKind() != ToolCallAttribute.Kind.PARAMETER) {
					question.append('\n').append(attribute.getAttribute()).append(": ").append(attribute.getValue());
				}
			}
		}
		return question.toString();
	}

	private static String refused(String name, String message) {
		return "A person refused this call to " + name + ": it was not run."
				+ (message != null ? " Their message: " + message : "");
	}

	/**
	 * What a respawned agent is told of a call it put to a person: allowed, call the tool
	 * again with the same arguments to run it; refused, not run; either with the message
	 * the person left. Answered with a message alone, not run and not refused: the model
	 * follows the message, and a call made again on it is put to a person again. Left
	 * unanswered, not run. Null when the condition is not a tool call confirmation.
	 */
	public static String answered(AgentSuspendedWaitingCondition<?, ?> condition) {
		if (condition == null || !(condition.getLlmChosenOptions() instanceof ToolCallConfirmationOptions options)) {
			return null;
		}
		final String call = "the call to the tool " + options.getToolName() + " with the arguments "
				+ (options.getArguments() != null ? options.getArguments() : "{}");
		if (condition.getInstanceValue() == null) {
			return "Nobody confirmed " + call + ": it was not run. Go on without it.";
		}
		final Decision decision = ToolCallConfirmations.decisionOf(condition);
		if (decision == null) {
			final String message = condition.getInstanceValue() instanceof ClarificationAnswer answer
					? ToolCallConfirmations.messageOf(answer)
					: null;
			return "A person answered about " + call + " with a message, without allowing or refusing it: it was not"
					+ " run. Their message: " + (message != null ? message : "(empty)")
					+ ". Do what it asks; if it asks for this call, call the tool again: the person is asked to"
					+ " allow it.";
		}
		if (decision.allowed()) {
			return "A person allowed " + call
					+ ". Call the tool again with exactly these arguments: this time it runs."
					+ (decision.message() != null ? " Their message: " + decision.message() : "");
		}
		return "A person refused " + call + ": it was not run, do not call it again with these arguments."
				+ (decision.message() != null ? " Their message: " + decision.message() : "");
	}
}
