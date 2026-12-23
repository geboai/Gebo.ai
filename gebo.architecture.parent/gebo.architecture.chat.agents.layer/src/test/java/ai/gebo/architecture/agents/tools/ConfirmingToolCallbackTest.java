/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.agents.tools;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.llms.abstraction.layer.model.RequestContextType;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.agents.tools.ConfirmingToolCallback.Asking;
import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.model.ClarificationAnswer;
import ai.gebo.architecture.agents.model.ClarificationOptions;
import ai.gebo.architecture.agents.model.ToolCallConfirmationOptions;
import ai.gebo.architecture.agents.services.GWaitExternalConditionSink;
import ai.gebo.architecture.agents.services.IGWaitExternalCondition;
import ai.gebo.architecture.agents.services.ResolvedConditionText;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;

/**
 * Pins the tools an agent runs only once a person allows the call: put to a person as a
 * question with the tool and its arguments, not run; on the respawn an allowed call with
 * the same arguments (whatever the order of their keys) runs, a refused one returns the
 * person's message, other arguments are asked again; a message goes with either option
 * and alone decides nothing; where nobody can be asked nothing runs; the model is told
 * the outcome.
 */
class ConfirmingToolCallbackTest {

	final AtomicInteger runs = new AtomicInteger();

	final ToolCallback deleteDocument = new ToolCallback() {
		@Override
		public ToolDefinition getToolDefinition() {
			return ToolDefinition.builder().name("deleteDocument").description("Deletes a document.")
					.inputSchema("{}").build();
		}

		@Override
		public String call(String toolInput) {
			runs.incrementAndGet();
			return "deleted";
		}
	};

	static ToolContext contextWaitingIn(GWaitExternalConditionSink wait) {
		return new ToolContext(GeboToolCalling.builder().provide(IGWaitExternalCondition.class, wait).build()
				.toolsContext(Map.of()));
	}

	static AgentSuspendedWaitingCondition<ClarificationAnswer, ClarificationOptions> answered(String arguments,
			ClarificationAnswer answer) {
		ToolCallConfirmationOptions options = new ToolCallConfirmationOptions();
		options.setToolName("deleteDocument");
		options.setArguments(arguments);
		return new AgentSuspendedWaitingCondition<ClarificationAnswer, ClarificationOptions>(ClarificationAnswer.class,
				"Allow?", null, answer, true, ClarificationOptions.class, options);
	}

	@Test
	void aCallNobodyDecidedIsPutToAPersonAndDoesNotRun() {
		GWaitExternalConditionSink wait = new GWaitExternalConditionSink();
		ConfirmingToolCallback gated = new ConfirmingToolCallback(deleteDocument, ToolCallConfirmations.NONE);

		String result = gated.call("{\"id\":\"doc-1\"}", contextWaitingIn(wait));

		assertEquals(ConfirmingToolCallback.WAITING, result);
		assertEquals(0, runs.get(), "nothing runs before a person allows it");
		assertTrue(wait.endsTheCall(), "the call ends: the network suspends");
		AgentSuspendedWaitingCondition<?, ?> condition = wait.waited().get(0);
		ToolCallConfirmationOptions options = assertInstanceOf(ToolCallConfirmationOptions.class,
				condition.getLlmChosenOptions(), "asked as any question of the agents");
		assertEquals("deleteDocument", options.getToolName());
		assertEquals("{\"id\":\"doc-1\"}", options.getArguments());
		assertEquals(List.of(ToolCallConfirmationOptions.ALLOW, ToolCallConfirmationOptions.DENY), options.labels());
		assertTrue(options.isCustomAnswerAllowed(), "room for a message to the model");
		assertTrue(options.getQuestion().contains("{\"id\":\"doc-1\"}"),
				"the person sees the arguments");
		assertTrue(condition.isMandatory());
		assertTrue(condition.isHumanInTheLoopProcessTreatment());
		assertSame(ClarificationAnswer.class, condition.getType());
		assertTrue(gated.getToolDefinition().description().endsWith(ConfirmingToolCallback.NEEDS_CONFIRMATION),
				"the model knows before calling");
	}

	@Test
	void anAllowedCallRunsWithTheSameArgumentsInAnyKeyOrder() {
		ToolCallConfirmations decided = ToolCallConfirmations.of(List
				.of(answered("{\"id\":\"doc-1\",\"force\":true}", ClarificationAnswer.option(ToolCallConfirmationOptions.ALLOW))));
		GWaitExternalConditionSink wait = new GWaitExternalConditionSink();

		String result = new ConfirmingToolCallback(deleteDocument, decided).call("{\"force\":true, \"id\":\"doc-1\"}",
				contextWaitingIn(wait));

		assertEquals("deleted", result);
		assertEquals(1, runs.get());
		assertTrue(wait.waited().isEmpty(), "nothing asked again");
	}

	@Test
	void aRefusedCallReturnsThePersonsMessageAndDoesNotRun() {
		ClarificationAnswer deny = ClarificationAnswer.option(ToolCallConfirmationOptions.DENY);
		deny.setCustomExplanation("Archive it instead");
		ToolCallConfirmations decided = ToolCallConfirmations.of(List.of(answered("{\"id\":\"doc-1\"}", deny)));

		String result = new ConfirmingToolCallback(deleteDocument, decided).call("{\"id\":\"doc-1\"}",
				contextWaitingIn(new GWaitExternalConditionSink()));

		assertEquals(0, runs.get());
		assertTrue(result.contains("refused"), result);
		assertTrue(result.contains("Archive it instead"), result);
	}

	@Test
	void aCallWithOtherArgumentsIsAskedAgain() {
		ToolCallConfirmations decided = ToolCallConfirmations.of(
				List.of(answered("{\"id\":\"doc-1\"}", ClarificationAnswer.option(ToolCallConfirmationOptions.ALLOW))));
		GWaitExternalConditionSink wait = new GWaitExternalConditionSink();

		assertEquals(ConfirmingToolCallback.WAITING,
				new ConfirmingToolCallback(deleteDocument, decided).call("{\"id\":\"doc-2\"}", contextWaitingIn(wait)));
		assertEquals(0, runs.get());
		assertEquals(1, wait.waited().size());
	}

	@Test
	void aMessageAloneDecidesNothingTheCallIsAskedAgain() {
		// "yes, go ahead" written instead of choosing Allow: only the option runs the tool
		ToolCallConfirmations decided = ToolCallConfirmations
				.of(List.of(answered("{\"id\":\"doc-1\"}", ClarificationAnswer.explanation("yes, go ahead"))));
		GWaitExternalConditionSink wait = new GWaitExternalConditionSink();

		String result = new ConfirmingToolCallback(deleteDocument, decided).call("{\"id\":\"doc-1\"}",
				contextWaitingIn(wait));

		assertEquals(ConfirmingToolCallback.WAITING, result, "neither run nor refused: put to the person again");
		assertEquals(0, runs.get());
		assertEquals(1, wait.waited().size());
		assertNull(ToolCallConfirmations.decisionOf(answered("{\"id\":\"doc-1\"}", ClarificationAnswer.explanation("no"))));
	}

	@Test
	void aMessageGoesWithEitherOption() {
		ClarificationAnswer allow = ClarificationAnswer.option(ToolCallConfirmationOptions.ALLOW);
		allow.setCustomExplanation("  only this one  ");

		ToolCallConfirmations.Decision decision = ToolCallConfirmations.decisionOf(answered("{\"id\":\"doc-1\"}", allow));

		assertTrue(decision.allowed());
		assertEquals("only this one", decision.message());
		String told = ResolvedConditionText.render(answered("{\"id\":\"doc-1\"}", allow));
		assertTrue(told.startsWith("A person allowed"), told);
		assertTrue(told.endsWith("Their message: only this one"), told);
	}

	@Test
	void aConfirmationLeftUnansweredRefusesTheCall() {
		ToolCallConfirmations decided = ToolCallConfirmations.of(List.of(answered("{\"id\":\"doc-1\"}", null)));

		new ConfirmingToolCallback(deleteDocument, decided).call("{\"id\":\"doc-1\"}",
				contextWaitingIn(new GWaitExternalConditionSink()));

		assertEquals(0, runs.get());
	}

	@Test
	void whereNobodyCanBeAskedNothingRuns() {
		ConfirmingToolCallback gated = new ConfirmingToolCallback(deleteDocument, ToolCallConfirmations.NONE);

		assertEquals(ConfirmingToolCallback.NOT_AVAILABLE, gated.call("{\"id\":\"doc-1\"}", null));
		assertEquals(ConfirmingToolCallback.NOT_AVAILABLE,
				gated.call("{\"id\":\"doc-1\"}", new ToolContext(Map.of())));
		assertEquals(0, runs.get());
	}

	@Test
	void theDecoratorWrapsOnlyTheListedTools() {
		ToolCallback other = new ToolCallback() {
			@Override
			public ToolDefinition getToolDefinition() {
				return ToolDefinition.builder().name("readDocument").description("Reads.").inputSchema("{}").build();
			}

			@Override
			public String call(String toolInput) {
				return "text";
			}
		};

		List<ToolCallback> decorated = ConfirmingToolCallback
				.decorator(List.of("deleteDocument"), ToolCallConfirmations.NONE).decorate(List.of(deleteDocument, other));

		assertInstanceOf(ConfirmingToolCallback.class, decorated.get(0));
		assertSame(other, decorated.get(1));
	}

	@Test
	void theRespawnedModelIsToldTheOutcome() {
		String allowed = ResolvedConditionText.render(
				answered("{\"id\":\"doc-1\"}", ClarificationAnswer.option(ToolCallConfirmationOptions.ALLOW)));
		assertTrue(allowed.startsWith("A person allowed the call to the tool deleteDocument"), allowed);
		assertTrue(allowed.contains("Call the tool again with exactly these arguments"), allowed);

		ClarificationAnswer deny = ClarificationAnswer.option(ToolCallConfirmationOptions.DENY);
		deny.setCustomExplanation("Archive it instead");
		String refused = ResolvedConditionText.render(answered("{\"id\":\"doc-1\"}", deny));
		assertTrue(refused.startsWith("A person refused the call to the tool deleteDocument"), refused);
		assertTrue(refused.endsWith("Their message: Archive it instead"), refused);

		String unanswered = ResolvedConditionText.render(answered("{\"id\":\"doc-1\"}", null));
		assertTrue(unanswered.startsWith("Nobody confirmed the call to the tool deleteDocument"), unanswered);

		String messageOnly = ResolvedConditionText
				.render(answered("{\"id\":\"doc-1\"}", ClarificationAnswer.explanation("yes, go ahead")));
		assertTrue(messageOnly.startsWith("A person answered about the call to the tool deleteDocument"), messageOnly);
		assertTrue(messageOnly.contains("without allowing or refusing it: it was not run"), messageOnly);
		assertTrue(messageOnly.contains("Their message: yes, go ahead"), messageOnly);
		assertTrue(messageOnly.contains("call the tool again: the person is asked to allow it"), messageOnly);

		assertNull(ConfirmingToolCallback.answered(null));
	}

	/** A tool that says by itself that its calls are confirmed. */
	final IGConfirmableToolCallback createOrder = new IGConfirmableToolCallback() {
		@Override
		public ToolDefinition getToolDefinition() {
			return ToolDefinition.builder().name("createOrder").description("Creates an order.").inputSchema("{}")
					.build();
		}

		@Override
		public String call(String toolInput) {
			return NOT_CONFIRMED;
		}

		@Override
		public ToolCallConfirmation getConfirmation() {
			return ToolCallConfirmation.AGENTS_WAIT;
		}

		@Override
		public List<ToolCallAttribute> attributesOf(String toolInput) {
			return List.of(ToolCallAttribute.of(ToolCallAttribute.Kind.OPERATION, "Operation", "POST /orders"),
					ToolCallAttribute.of(ToolCallAttribute.Kind.PARAMETER, "customer", "C-1"));
		}

		@Override
		public String callConfirmed(String toolInput, ToolContext toolContext) {
			runs.incrementAndGet();
			return "created";
		}
	};

	private ToolCallback decorated(ToolCallConfirmations decided, Asking asking, String... listed) {
		return ConfirmingToolCallback.decorator(List.of(listed), decided, asking).decorate(List.of(createOrder)).get(0);
	}

	private static AgentSuspendedWaitingCondition<?, ?> asked(ToolCallback gated) {
		final GWaitExternalConditionSink wait = new GWaitExternalConditionSink();
		assertEquals(ConfirmingToolCallback.WAITING, gated.call("{\"customer\":\"C-1\"}", contextWaitingIn(wait)));
		return wait.waited().get(0);
	}

	@Test
	void aToolThatSaysSoIsConfirmedForEveryAgentAndWhoAsksDecidesWhere() {
		final AgentSuspendedWaitingCondition<?, ?> inTheChat = asked(
				decorated(ToolCallConfirmations.NONE, Asking.IN_THE_CONVERSATION));
		assertFalse(inTheChat.isHumanInTheLoopProcessTreatment(), "a person is there: asked in the conversation");

		final AgentSuspendedWaitingCondition<?, ?> ofAService = asked(decorated(ToolCallConfirmations.NONE,
				new Asking(RequestContextType.NON_INTERACTIVE_SERVICE, true)));
		assertTrue(ofAService.isHumanInTheLoopProcessTreatment(), "nobody is there: a human in the loop");

		assertTrue(asked(decorated(ToolCallConfirmations.NONE, Asking.IN_THE_CONVERSATION, "createOrder"))
				.isHumanInTheLoopProcessTreatment(), "listed by the agent too: both, as the agent's tools are");
		assertEquals(0, runs.get());
	}

	@Test
	void thePersonReadsWhatTheToolSaysOfTheCall() {
		final ToolCallConfirmationOptions options = assertInstanceOf(ToolCallConfirmationOptions.class,
				asked(decorated(ToolCallConfirmations.NONE, Asking.IN_THE_CONVERSATION)).getLlmChosenOptions());
		assertEquals(List.of("POST /orders", "C-1"),
				options.getAttributes().stream().map(ToolCallAttribute::getValue).toList());
		assertTrue(options.getQuestion().contains("Operation: POST /orders"), options.getQuestion());
		assertTrue(options.getQuestion().contains("{\"customer\":\"C-1\"}"), options.getQuestion());

		final ToolCallConfirmationOptions ofAnother = assertInstanceOf(ToolCallConfirmationOptions.class,
				asked(new ConfirmingToolCallback(deleteDocument, ToolCallConfirmations.NONE)).getLlmChosenOptions());
		assertEquals(List.of("deleteDocument", "Deletes a document.", "C-1"),
				ofAnother.getAttributes().stream().map(ToolCallAttribute::getValue).toList());
		assertEquals("Allow the agent to make this call? Deletes a document (deleteDocument)",
				asked(new ConfirmingToolCallback(deleteDocument, ToolCallConfirmations.NONE)).getWaitingConditionStatement(),
				"where the requests are listed: a line, not the whole call");
	}

	@Test
	void oneAnswerAllowsOneCall() {
		final AgentSuspendedWaitingCondition<ClarificationAnswer, ClarificationOptions> allowed = answered(
				"{\"customer\":\"C-1\"}", ClarificationAnswer.option(ToolCallConfirmationOptions.ALLOW));
		((ToolCallConfirmationOptions) allowed.getLlmChosenOptions()).setToolName("createOrder");
		final ToolCallback gated = decorated(ToolCallConfirmations.of(List.of(allowed)), Asking.IN_THE_CONVERSATION);

		assertEquals("created", gated.call("{\"customer\":\"C-1\"}", contextWaitingIn(new GWaitExternalConditionSink())));
		assertEquals(1, runs.get());
		asked(gated);
		assertEquals(1, runs.get(), "the same call made again is put to the person again");
	}

	/** An external tool that records why its calls were not made. */
	final List<String> notMade = new java.util.ArrayList<String>();

	final IGExternalToolCallback externalDelete = new IGExternalToolCallback() {
		@Override
		public ToolDefinition getToolDefinition() {
			return deleteDocument.getToolDefinition();
		}

		@Override
		public String call(String toolInput) {
			return deleteDocument.call(toolInput);
		}

		@Override
		public void refused(String toolInput, ToolContext toolContext, String reason) {
			notMade.add(reason);
		}
	};

	@Test
	void anExternalToolIsToldWhyACallWasNotMadeSoThatItIsAudited() {
		ClarificationAnswer deny = ClarificationAnswer.option(ToolCallConfirmationOptions.DENY);
		new ConfirmingToolCallback(externalDelete,
				ToolCallConfirmations.of(List.of(answered("{\"id\":\"doc-1\"}", deny))))
				.call("{\"id\":\"doc-1\"}", contextWaitingIn(new GWaitExternalConditionSink()));
		new ConfirmingToolCallback(externalDelete,
				ToolCallConfirmations.of(List.of(answered("{\"id\":\"doc-1\"}", null))))
				.call("{\"id\":\"doc-1\"}", contextWaitingIn(new GWaitExternalConditionSink()));
		new ConfirmingToolCallback(externalDelete, ToolCallConfirmations.NONE).call("{\"id\":\"doc-1\"}", null);

		assertEquals(List.of(IGExternalToolCallback.REFUSED_BY_A_PERSON, IGExternalToolCallback.NOT_ANSWERED,
				IGExternalToolCallback.NOBODY_ASKED), notMade);
		assertEquals(0, runs.get());

		// put to a person or allowed, nothing is told
		new ConfirmingToolCallback(externalDelete, ToolCallConfirmations.NONE).call("{\"id\":\"doc-2\"}",
				contextWaitingIn(new GWaitExternalConditionSink()));
		new ConfirmingToolCallback(externalDelete,
				ToolCallConfirmations.of(List.of(answered("{\"id\":\"doc-1\"}",
						ClarificationAnswer.option(ToolCallConfirmationOptions.ALLOW)))))
				.call("{\"id\":\"doc-1\"}", contextWaitingIn(new GWaitExternalConditionSink()));
		assertEquals(3, notMade.size());
		assertEquals(1, runs.get());
	}

	@Test
	void whereNoAnswerCanEverComeTheModelIsToldInsteadOfWaiting() {
		final GWaitExternalConditionSink wait = new GWaitExternalConditionSink();
		assertEquals(ConfirmingToolCallback.NOT_AVAILABLE,
				decorated(ToolCallConfirmations.NONE, new Asking(RequestContextType.NON_INTERACTIVE_SERVICE, false))
						.call("{}", contextWaitingIn(wait)));
		assertTrue(wait.waited().isEmpty());
		assertEquals(0, runs.get());
	}
}
