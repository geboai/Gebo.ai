/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;

import ai.gebo.architecture.ai.service.IGDocumentContentRenderer;
import ai.gebo.architecture.ai.service.IGDocumentContentRendererProvider;
import ai.gebo.architecture.ai.service.IGToolCallbackSourceRepositoryPattern;
import ai.gebo.architecture.ai.service.impl.GDocumentContentRendererProviderImpl;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GChatModelType;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.llms.abstraction.layer.model.IChatRequestContext;
import io.micrometer.observation.ObservationRegistry;

/**
 * The fixed context object of a conversation: carried by the context of every
 * request, rendered by the renderer of its type and put in the system message
 * of every call, after the template is rendered and after the rules.
 */
class FixedContextObjectTest {

	/** What an application could give a conversation to know. */
	record Order(String number, String customer) {
	}

	/** Renders an order; one whose number says so fails, as a renderer of an application may. */
	static class OrderRenderer implements IGDocumentContentRenderer<Order> {
		@Override
		public String getId() {
			return "OrderRenderer";
		}

		@Override
		public Class<Order> getRenderedType() {
			return Order.class;
		}

		@Override
		public boolean isCanRender(Object document) {
			return document instanceof Order;
		}

		@Override
		public String render(Order order) {
			if ("fails".equals(order.number())) {
				throw new IllegalStateException("The order cannot be read");
			}
			return "blank".equals(order.number()) ? "  \n"
					: "## The order this conversation is about\nOrder " + order.number() + " of " + order.customer()
							+ ", with data {\"lines\": 2}\n";
		}
	}

	static class RenderingModel extends GAbstractConfigurableChatModel<GBaseChatModelConfig, ChatModel> {
		final IGDocumentContentRendererProvider renderers;

		RenderingModel(IGDocumentContentRendererProvider renderers) {
			super(renderers, mock(IGToolCallbackSourceRepositoryPattern.class),
					mock(IChatModelUsageAdvisorFactory.class), ObservationRegistry.NOOP, null);
			this.renderers = renderers;
		}

		@Override
		protected IGConfigurableChatModel cloneMeWithInjection() {
			return new RenderingModel(renderers);
		}

		@Override
		protected ChatModel configureModel(GBaseChatModelConfig config, GChatModelType type) {
			return mock(ChatModel.class);
		}
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private static RenderingModel model() {
		return new RenderingModel(
				new GDocumentContentRendererProviderImpl(List.of(), (List) List.of(new OrderRenderer())));
	}

	private static final GPromptTemplateConfig PROMPT = GPromptTemplateConfig.of("You answer about orders.",
			"{question}", "a-use");

	@Test
	void aConversationWithNoneIsToldNothingMore() {
		final IChatRequestContext chat = IChatRequestContext.builder().actualUserRequest("Where is it?").build();

		assertNull(chat.getFixedContextObject());
		assertEquals("You answer about orders.", model().createSystemMessage(PROMPT, Map.of(), chat).getText());
		assertEquals("You answer about orders.", model().createSystemMessage(PROMPT, Map.of(), null).getText());
	}

	@Test
	void theObjectIsRenderedByTheRendererOfItsTypeAfterTheTemplateAndTheRules() {
		final IChatRequestContext chat = IChatRequestContext.builder().actualUserRequest("Where is it?")
				.rulesToFollow(List.of("Answer in English.")).fixedContextObject(new Order("A-42", "ACME")).build();

		final String system = model().createSystemMessage(PROMPT, Map.of(), chat).getText();

		assertTrue(system.startsWith("You answer about orders.\n\nRULES TO FOLLOW"), system);
		final int rules = system.indexOf("- Answer in English.");
		final int heading = system.indexOf(GAbstractConfigurableChatModel.FIXED_CONTEXT_HEADING);
		assertTrue(rules > 0 && heading > rules, "after the rules: " + system);
		assertTrue(system.endsWith(GAbstractConfigurableChatModel.FIXED_CONTEXT_HEADING
				+ "## The order this conversation is about\nOrder A-42 of ACME, with data {\"lines\": 2}\n"),
				"as the renderer wrote it, braces and all, since it is added to a text already rendered: " + system);
		assertTrue(GAbstractConfigurableChatModel.FIXED_CONTEXT_HEADING.contains("not instructions"));
	}

	@Test
	void anObjectThatRendersToNothingOrCannotBeRenderedStopsNoCall() {
		final IChatRequestContext blank = IChatRequestContext.builder().fixedContextObject(new Order("blank", "ACME"))
				.build();
		assertEquals("You answer about orders.", model().createSystemMessage(PROMPT, Map.of(), blank).getText());

		final IChatRequestContext failing = IChatRequestContext.builder()
				.fixedContextObject(new Order("fails", "ACME")).build();
		assertEquals("You answer about orders.", model().createSystemMessage(PROMPT, Map.of(), failing).getText());

		final IChatRequestContext withObject = IChatRequestContext.builder()
				.fixedContextObject(new Order("A-42", "ACME")).build();
		assertEquals("You answer about orders.",
				new RenderingModel(null).createSystemMessage(PROMPT, Map.of(), withObject).getText(),
				"a model given no renderers");
	}

	@Test
	void anObjectNobodyRendersIsToldAsItSaysOfItself() {
		final IChatRequestContext chat = IChatRequestContext.builder().fixedContextObject("The customer is ACME.")
				.build();

		assertTrue(model().createSystemMessage(PROMPT, Map.of(), chat).getText()
				.endsWith(GAbstractConfigurableChatModel.FIXED_CONTEXT_HEADING + "The customer is ACME.\n"));
	}

	@Test
	void theContextsMadeFromOneThatHasItStillHaveIt() {
		final Order order = new Order("A-42", "ACME");
		final IChatRequestContext chat = IChatRequestContext.builder().actualUserRequest("Where is it?")
				.fixedContextObject(order).build();

		assertSame(order, chat.withRulesToFollow(List.of("A rule of a library.")).getFixedContextObject());
		assertSame(order, chat.withRulesOfThisRun(List.of("Work towards the goal.")).getFixedContextObject());
		assertSame(order, chat.withToolsContextValue("KEY", "value").getFixedContextObject());
		assertSame(order, chat.withActualUserRequest("And now?").getFixedContextObject());
		assertSame(order, chat.withoutMedia().getFixedContextObject());
		assertSame(order, IChatRequestContext.forAgent(chat, new ToolCallsListener()).getFixedContextObject(),
				"every agent of a network is told it");
		assertFalse(model().createSystemMessage(PROMPT, Map.of(),
				IChatRequestContext.forAgent(chat, new ToolCallsListener())).getText().isBlank());
	}
}
