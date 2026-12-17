/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bson.BsonDocument;
import org.bson.BsonDocumentReader;
import org.bson.Document;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.configuration.CodecRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import com.mongodb.MongoClientSettings;

import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.model.ConditionSource;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.WaitingCondition;
import ai.gebo.architecture.agents.services.GWaitExternalConditionSink;
import ai.gebo.architecture.agents.services.IGWaitExternalCondition;
import ai.gebo.architecture.agents.services.ResolvedConditionText;
import ai.gebo.architecture.architect.agents.model.UserEntityEventOperation;
import ai.gebo.architecture.architect.agents.model.UserPerformedEntityOperation;
import ai.gebo.architecture.architect.agents.services.AskUserEntityOperationToolConditionTransportTranslator;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.architect.agents.tools.AskUserEntityOperationsToolFactory;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.model.base.GBaseObject;

/**
 * Pins the tools asking the user to work on an entity, from the model's call to
 * what the model is told: the condition declared, saved as MongoDB saves it and
 * read back, shown to the client, and resolved with what the form reported.
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
class AskUserEntityOperationsTest {
	public static class Customer extends GBaseObject {
	}

	private static final String DIALOG = "\"dialog\":{\"stepTitle\":\"The customer\",\"stepDetailedIndications\":\"Fill it\"}";
	private static final String INSERT = "{" + DIALOG
			+ ",\"whyNeeded\":\"the order needs it\",\"notesForLater\":\"order 12\"}";
	private static final String ON_C1 = "{\"code\":\" c1 \"," + DIALOG + ",\"whyNeeded\":\"the address is old\"}";
	/** Only c1 exists for the user. */
	private static final IEntityOperationAccessService ONLY_C1 = (type, code) -> "c1".equals(code);

	private final AskUserEntityOperationToolConditionTransportTranslator translator = new AskUserEntityOperationToolConditionTransportTranslator();
	private final GWaitExternalConditionSink wait = new GWaitExternalConditionSink();

	private String call(ToolCallback tool, String input) {
		final GeboToolCalling calling = GeboToolCalling.builder().provide(IGWaitExternalCondition.class, wait).build();
		return tool.call(input, new ToolContext(calling.toolsContext(Map.of())));
	}

	/** The condition as the respawn finds it: written to BSON by the driver's codecs and read back. */
	private AgentSuspendedWaitingCondition waitedAndSaved() {
		assertEquals(1, wait.waited().size());
		final MongoMappingContext mapping = new MongoMappingContext();
		final MappingMongoConverter converter = new MappingMongoConverter(NoOpDbRefResolver.INSTANCE, mapping);
		converter.afterPropertiesSet();
		final Document written = new Document();
		converter.write(WaitingCondition.of(wait.waited().get(0)), written);
		final CodecRegistry codecs = MongoClientSettings.getDefaultCodecRegistry();
		final BsonDocument bson = written.toBsonDocument(BsonDocument.class, codecs);
		final Document read = codecs.get(Document.class).decode(new BsonDocumentReader(bson),
				DecoderContext.builder().build());
		return converter.read(WaitingCondition.class, read).toCondition();
	}

	private AgentSuspendedWaitingCondition react(AgentSuspendedWaitingCondition saved, String action, String code) {
		final Map<String, Object> attributes = new HashMap<String, Object>();
		attributes.put("feedbackAction", action);
		attributes.put("code", code);
		attributes.put("description", "Rossi");
		final AgentSuspendedWaitingConditionReactionDto reaction = new AgentSuspendedWaitingConditionReactionDto();
		reaction.setConditionType(translator.getId());
		reaction.setConditionId(saved.getSuspendedConditionId());
		reaction.setAttributes(new LinkedHashMap<String, Object>(attributes));
		// as the respawn does: resolved, then told in the translator's words, kept with the block
		final AgentSuspendedWaitingCondition resolved = translator.translateReaction(reaction, saved);
		resolved.setResolutionText(translator.renderResolution(resolved));
		return WaitingCondition.of(resolved).toCondition();
	}

	private static UserPerformedEntityOperation valueOf(AgentSuspendedWaitingCondition condition) {
		return (UserPerformedEntityOperation) condition.getInstanceValue();
	}

	@Test
	void anInsertOpensANewFormAndTheModelIsToldTheCodeOfTheEntry() {
		final ToolCallback tool = AskUserEntityOperationsToolFactory.declareAskUserInsertTool(Customer.class, true);
		assertEquals("askUserInsertCustomer", tool.getToolDefinition().name());
		assertFalse(tool.getToolDefinition().inputSchema().contains("\"code\""), "there is no entry yet");

		call(tool, INSERT);

		final AgentSuspendedWaitingCondition saved = waitedAndSaved();
		assertTrue(translator.canTranslate(saved));
		assertTrue(saved.isMandatory(), "another message of the user does not drop the run");
		final Map<String, Object> shown = translator.translate(saved).getAttributes();
		assertEquals("INSERT", shown.get("operation"));
		assertEquals("NEW", shown.get("uiAction"));
		assertEquals("Customer", shown.get("entityName"));
		assertEquals("The customer", shown.get("stepTitle"));
		assertEquals("Fill it", shown.get("stepDetailedIndications"));
		assertEquals("the order needs it", shown.get("explanation"));
		assertFalse(shown.containsKey("code"));
		assertFalse(shown.containsValue("order 12"), "the notes are the model's own");

		final AgentSuspendedWaitingCondition resolved = react(saved, "INSERTED", "c9");

		final String done = "The user inserted the Customer with code: c9, description: Rossi";
		assertEquals("You were waiting for: " + saved.getWaitingConditionStatement() + "\n" + done
				+ "\nYour notes from before you stopped: order 12", ResolvedConditionText.render(resolved));
		final String toldToPeers = ResolvedConditionText.renderForPeers("buyer", resolved);
		assertTrue(toldToPeers.endsWith("\n" + done), toldToPeers);
	}

	@Test
	void anUpdateOpensTheEntryTheModelNamed() {
		call(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(Customer.class, ONLY_C1, true), ON_C1);

		final AgentSuspendedWaitingCondition saved = waitedAndSaved();
		final Map<String, Object> shown = translator.translate(saved).getAttributes();
		assertEquals("UPDATE", shown.get("operation"));
		assertEquals("OPEN", shown.get("uiAction"));
		assertEquals("c1", shown.get("code"));

		final UserPerformedEntityOperation done = valueOf(react(saved, "SAVED", "c1"));
		assertEquals(UserEntityEventOperation.UPDATE, done.getPerformedOperation());
		assertEquals("c1", done.getReference().getCode());
	}

	@Test
	void aDeletionIsToldApartFromAnUpdateAndReportedWithoutACode() {
		final ToolCallback tool = AskUserEntityOperationsToolFactory.declareAskUserDeleteTool(Customer.class, ONLY_C1, true);
		assertEquals("askUserDeleteCustomer", tool.getToolDefinition().name());
		call(tool, ON_C1);

		final AgentSuspendedWaitingCondition saved = waitedAndSaved();
		assertEquals("DELETE", translator.translate(saved).getAttributes().get("operation"));
		final UserPerformedEntityOperation done = valueOf(react(saved, "DELETED", null));
		assertEquals(UserEntityEventOperation.DELETE, done.getPerformedOperation());
		assertEquals("c1", done.getReference().getCode(), "the one asked for");
	}

	@Test
	void closingTheFormSkipsTheOperationEvenWhenMandatory() {
		call(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(Customer.class, ONLY_C1, true), ON_C1);

		final AgentSuspendedWaitingCondition resolved = react(waitedAndSaved(), "CLOSING_WINDOW", null);

		assertEquals(UserEntityEventOperation.SKIP, valueOf(resolved).getPerformedOperation());
		assertNull(valueOf(resolved).getReference());
		assertTrue(ResolvedConditionText.render(resolved).endsWith("\nThe user skipped it: the Customer was not updated"));
	}

	@Test
	void anAnswerFromAnotherSourceIsToldAsItsOwn() {
		call(AskUserEntityOperationsToolFactory.declareAskUserDeleteTool(Customer.class, ONLY_C1, true), ON_C1);
		final AgentSuspendedWaitingCondition resolved = react(waitedAndSaved(), "DELETED", null);
		final ConditionSource anna = ConditionSource.of(ConditionSource.Kind.PERSON, "ERP", "arossi", "Anna Rossi");
		anna.setVerified(true);
		resolved.setSolvedBy(anna);

		assertEquals("Anna Rossi (ERP) deleted the Customer with code: c1, description: Rossi",
				translator.renderResolution(resolved));
	}

	@Test
	void whoeverDeclaresTheToolSaysWhetherTheConversationWaits() {
		for (ToolCallback tool : List.of(AskUserEntityOperationsToolFactory.declareAskUserInsertTool(Customer.class, false),
				AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(Customer.class, ONLY_C1, false),
				AskUserEntityOperationsToolFactory.declareAskUserDeleteTool(Customer.class, ONLY_C1, false))) {
			call(tool, ON_C1);
		}

		assertEquals(3, wait.waited().size());
		for (AgentSuspendedWaitingCondition<?, ?> condition : wait.waited()) {
			assertFalse(condition.isMandatory());
			assertEquals(false, translator.translate(condition).getAttributes().get("mandatory"));
		}
	}

	@Test
	void anAnswerToSomethingElseIsRefused() {
		call(AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(Customer.class, ONLY_C1, true), ON_C1);
		final AgentSuspendedWaitingCondition saved = waitedAndSaved();

		assertThrows(IllegalArgumentException.class, () -> react(saved, "SAVED", "c2"), "another entry");
		assertThrows(IllegalArgumentException.class, () -> react(saved, "DELETED", "c1"), "another operation");
		assertThrows(IllegalArgumentException.class, () -> react(saved, null, "c1"), "nothing said");
		assertThrows(IllegalArgumentException.class, () -> react(saved, "0", "c1"), "the number of the UI's enum");
		assertNull(saved.getInstanceValue());
	}

	@Test
	void anInsertWithoutTheCodeOfTheEntryIsRefused() {
		call(AskUserEntityOperationsToolFactory.declareAskUserInsertTool(Customer.class, true), INSERT);
		final AgentSuspendedWaitingCondition saved = waitedAndSaved();

		assertThrows(IllegalArgumentException.class, () -> react(saved, "INSERTED", null));
	}

	@Test
	void anEntryTheUserMayNotChangeGoesBackToTheModel() {
		final ToolCallback tool = AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(Customer.class, ONLY_C1, true);

		assertTrue(call(tool, "{\"code\":\"c2\"," + DIALOG + "}").contains("no entry with this code"));
		assertTrue(call(tool, "{" + DIALOG + "}").contains("The code is missing"));
		assertTrue(wait.waited().isEmpty(), "nothing is asked to the user");
	}

	@Test
	void whereNothingCanWaitTheModelIsTold() {
		final String told = AskUserEntityOperationsToolFactory.declareAskUserInsertTool(Customer.class, true).call(INSERT,
				new ToolContext(GeboToolCalling.builder().build().toolsContext(Map.of())));

		assertTrue(told.contains("not available here"), told);
	}

	@Test
	void theToolNameTakesAClassNameAsAlias() {
		final ToolCallback tool = AskUserEntityOperationsToolFactory.declareAskUserInsertTool(Customer.class,
				"ai.gebo.Customer", true);

		assertEquals("askUserInsertai_gebo_Customer", tool.getToolDefinition().name());
		call(tool, INSERT);
		assertEquals("ai.gebo.Customer", translator.translate(waitedAndSaved()).getAttributes().get("entityName"));
	}
}
