/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import ai.gebo.architecture.agents.actions.ActionRequestDecisionTool;
import ai.gebo.architecture.agents.actions.ActionRequestFiling;
import ai.gebo.architecture.agents.actions.ActionRequestState;
import ai.gebo.architecture.agents.actions.ActionRequestStatus;
import ai.gebo.architecture.agents.actions.ActionRequestsOfTheRun;
import ai.gebo.architecture.agents.actions.IActionRequestsRegistry;
import ai.gebo.architecture.agents.services.GWaitExternalConditionSink;
import ai.gebo.architecture.agents.tools.ConfirmingToolCallback.Asking;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;

/**
 * Pins the calls that are action requests: filed and not made, the model given the
 * operation identifier and going on; which tools can be; and the tool with which the
 * agents of the conversation read later what was decided, by the identifier.
 */
class ActionRequestToolCallsTest {
	private static final String CONVERSATION = "conversation-1";

	/** Keeps the requests in memory. */
	private static class Registry implements IActionRequestsRegistry {
		final List<ActionRequestFiling> filings = new ArrayList<ActionRequestFiling>();
		final List<ActionRequestState> states = new ArrayList<ActionRequestState>();
		boolean accepts = true;

		@Override
		public boolean canFile(String conversationCode) {
			return accepts;
		}

		@Override
		public Filed file(ActionRequestFiling filing) {
			final int before = filings.indexOf(filing);
			if (before >= 0) {
				return new Filed(states.get(before), true);
			}
			filings.add(filing);
			states.add(state("OP-" + filings.size(), ActionRequestStatus.WAITING, null, null, null));
			return new Filed(states.get(states.size() - 1), false);
		}

		@Override
		public boolean withdraw(String conversationCode, String operationId) {
			return states.removeIf(x -> x.operationId().equals(operationId));
		}

		@Override
		public List<ActionRequestState> ofConversation(String conversationCode) {
			return CONVERSATION.equals(conversationCode) ? states.reversed() : List.of();
		}

		@Override
		public List<ActionRequestState> read(String conversationCode, Collection<String> operationIds) {
			return states.stream().filter(x -> operationIds.contains(x.operationId())).toList();
		}
	}

	static ActionRequestState state(String id, ActionRequestStatus status, String decidedBy, String message,
			String result) {
		return new ActionRequestState(id, "POST /orders of ERP", status, new Date(0), decidedBy,
				decidedBy != null ? new Date(0) : null, message, result, List.of());
	}

	private final AtomicInteger calls = new AtomicInteger();
	private final Registry registry = new Registry();
	private final ActionRequestsOfTheRun actions = new ActionRequestsOfTheRun(registry, CONVERSATION, "run-1",
			"the-network", "the-buyer");

	/** A web service's operation. */
	private class Operation implements IGConfirmableToolCallback, IGExternalToolCallback {
		private final ToolCallConfirmation confirmation;

		Operation(ToolCallConfirmation confirmation) {
			this.confirmation = confirmation;
		}

		@Override
		public ToolDefinition getToolDefinition() {
			return ToolDefinition.builder().name("createOrder").description("Creates an order.").inputSchema("{}")
					.build();
		}

		@Override
		public String call(String toolInput) {
			calls.incrementAndGet();
			return "created";
		}

		@Override
		public ToolCallConfirmation getConfirmation() {
			return confirmation;
		}

		@Override
		public List<ToolCallAttribute> attributesOf(String toolInput) {
			return List.of(ToolCallAttribute.of(ToolCallAttribute.Kind.OPERATION, "Operation", "POST /orders"));
		}

		@Override
		public String callConfirmed(String toolInput, ToolContext toolContext) {
			return call(toolInput);
		}
	}

	/** A tool that says nothing of confirmations: one of an MCP server, or one of the platform. */
	private ToolCallback plain(boolean external) {
		final ToolDefinition definition = ToolDefinition.builder().name("createOrder").description("Creates an order.")
				.inputSchema("{}").build();
		return external ? new IGExternalToolCallback() {
			@Override
			public ToolDefinition getToolDefinition() {
				return definition;
			}

			@Override
			public String call(String toolInput) {
				calls.incrementAndGet();
				return "created";
			}
		} : new ToolCallback() {
			@Override
			public ToolDefinition getToolDefinition() {
				return definition;
			}

			@Override
			public String call(String toolInput) {
				calls.incrementAndGet();
				return "created";
			}
		};
	}

	private List<ToolCallback> decorated(ToolCallback tool, List<String> confirmed, List<String> requested,
			ActionRequestsOfTheRun actions) {
		return ConfirmingToolCallback
				.decorator(confirmed, requested, ToolCallConfirmations.NONE, Asking.IN_THE_CONVERSATION, actions)
				.decorate(List.of(tool));
	}

	@Test
	void theCallIsRequestedAndNotMadeAndTheAgentGoesOnWithItsIdentifier() {
		final ToolCallback tool = decorated(new Operation(ToolCallConfirmation.ACTION_REQUEST), List.of(), List.of(),
				actions).get(0);
		final GWaitExternalConditionSink wait = new GWaitExternalConditionSink();

		final String result = tool.call("{\"customer\":\"C-1\"}", ConfirmingToolCallbackTest.contextWaitingIn(wait));

		assertTrue(result.contains("OP-1"), result);
		assertTrue(result.contains("NOT performed"), result);
		assertTrue(result.contains(ActionRequestDecisionTool.TOOL_NAME), result);
		assertEquals(0, calls.get(), "nothing is called");
		assertFalse(wait.endsTheCall(), "the agents do not stop");
		assertTrue(wait.waited().isEmpty());
		final ActionRequestFiling filed = registry.filings.get(0);
		assertEquals(CONVERSATION, filed.conversationCode());
		assertEquals("run-1", filed.runCode());
		assertEquals("the-network", filed.networkCode());
		assertEquals("the-buyer", filed.agentName());
		assertEquals("createOrder", filed.toolName());
		assertEquals("{\"customer\":\"C-1\"}", filed.toolInput());
		assertEquals("POST /orders", filed.attributes().get(0).getValue());
		assertTrue(tool.getToolDefinition().description().endsWith(ConfirmingToolCallback.IS_AN_ACTION_REQUEST),
				"the model knows before calling");
	}

	@Test
	void theSameCallAgainIsTheSameRequest() {
		final ToolCallback tool = decorated(new Operation(ToolCallConfirmation.ACTION_REQUEST), List.of(), List.of(),
				actions).get(0);
		tool.call("{}", null);

		final String again = tool.call("{}", null);

		assertEquals(1, registry.filings.size());
		assertTrue(again.startsWith(ConfirmingToolCallback.REQUESTED_BEFORE), again);
		assertTrue(again.contains("OP-1"), again);
		assertTrue(again.contains("nobody decided on it yet"), again);
	}

	@Test
	void whatTheToolSaysWinsOverTheAgentsList() {
		final ToolCallback waiting = decorated(new Operation(ToolCallConfirmation.AGENTS_WAIT), List.of("createOrder"),
				List.of("createOrder"), actions).get(0);

		assertEquals(ConfirmingToolCallback.WAITING,
				waiting.call("{}", ConfirmingToolCallbackTest.contextWaitingIn(new GWaitExternalConditionSink())));
		assertTrue(registry.filings.isEmpty());
	}

	@Test
	void theAgentsListChoosesForAToolThatSaysNothingWhenItCallsOutside() {
		decorated(plain(true), List.of("createOrder"), List.of("createOrder"), actions).get(0).call("{}", null);
		assertEquals(1, registry.filings.size(), "a tool of an MCP server can be performed later");

		final ToolCallback ofThePlatform = decorated(plain(false), List.of("createOrder"), List.of("createOrder"),
				actions).get(0);
		assertEquals(ConfirmingToolCallback.WAITING, ofThePlatform.call("{}",
				ConfirmingToolCallbackTest.contextWaitingIn(new GWaitExternalConditionSink())),
				"it needs the run: the agents wait");
		assertEquals(1, registry.filings.size());

		final ToolCallback notListed = plain(true);
		assertEquals(notListed, decorated(notListed, List.of(), List.of("createOrder"), actions).get(0),
				"only among the ones that need a confirmation");
		assertEquals(0, calls.get());
	}

	@Test
	void whereNoneCanBeFiledTheAgentsWait() {
		registry.accepts = false;
		for (ActionRequestsOfTheRun none : new ActionRequestsOfTheRun[] { null, actions }) {
			final ToolCallback tool = decorated(new Operation(ToolCallConfirmation.ACTION_REQUEST), List.of(),
					List.of(), none).get(0);
			assertEquals(ConfirmingToolCallback.WAITING,
					tool.call("{}", ConfirmingToolCallbackTest.contextWaitingIn(new GWaitExternalConditionSink())));
		}
		assertTrue(registry.filings.isEmpty());
		assertEquals(0, calls.get());
	}

	@Test
	void theAgentsOfAConversationWithRequestsReadWhatWasDecidedByIdentifier() {
		final ToolCallback any = plain(false);
		assertEquals(List.of(any), decorated(any, List.of(), List.of(), actions), "no request: no tool more");

		registry.states.add(state("OP-A", ActionRequestStatus.PERFORMED, "cneri", "Fine", "order 17"));
		registry.states.add(state("OP-B", ActionRequestStatus.REFUSED, "cneri", "Not this month", null));
		registry.states.add(state("OP-C", ActionRequestStatus.WAITING, null, null, null));
		final List<ToolCallback> tools = decorated(any, List.of(), List.of(), actions);
		assertEquals(2, tools.size());
		final ToolCallback decisions = tools.get(1);
		assertEquals(ActionRequestDecisionTool.TOOL_NAME, decisions.getToolDefinition().name());
		final String description = decisions.getToolDefinition().description();
		assertTrue(description.contains("OP-A: POST /orders of ERP"), description);
		assertFalse(description.contains("order 17"), "what came of it is read, not told by itself: " + description);

		final String performed = assertInstanceOf(String.class, decisions.call("{\"operationIds\":[\"OP-A\"]}", null));
		assertTrue(performed.contains("allowed by cneri"), performed);
		assertTrue(performed.contains("and performed"), performed);
		assertTrue(performed.contains("Their message: Fine"), performed);
		assertTrue(performed.contains("order 17"), performed);
		assertFalse(performed.contains("OP-B"), performed);

		final String all = decisions.call("{}", null);
		assertTrue(all.contains("refused by cneri"), all);
		assertTrue(all.contains("Not this month"), all);
		assertTrue(all.contains("nobody decided on it yet"), all);

		final String unknown = decisions.call("{\"operationIds\":[\"OP-Z\"]}", null);
		assertTrue(unknown.contains("OP-Z: no action request"), unknown);
	}

	@Test
	void anAgentWithoutToolsStaysWithoutTools() {
		registry.states.add(state("OP-A", ActionRequestStatus.WAITING, null, null, null));
		assertTrue(ConfirmingToolCallback
				.decorator(List.of(), List.of(), ToolCallConfirmations.NONE, Asking.IN_THE_CONVERSATION, actions)
				.decorate(List.of()).isEmpty());
	}
}
