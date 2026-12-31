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

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.MongoClientSettings;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.architecture.agents.model.AgentSuspendedWaitingCondition;
import ai.gebo.architecture.agents.model.ConditionSource;
import ai.gebo.architecture.agents.model.GNetworkOfAgentsSuspension.WaitingCondition;
import ai.gebo.architecture.agents.services.GWaitExternalConditionSink;
import ai.gebo.architecture.agents.services.IGWaitExternalCondition;
import ai.gebo.architecture.agents.services.ResolvedConditionText;
import ai.gebo.architecture.architect.agents.model.UserEntityEventOperation;
import ai.gebo.architecture.architect.agents.model.UserPerformedEntityOperation;
import ai.gebo.architecture.architect.agents.model.WaitedEntityOperation;
import ai.gebo.architecture.architect.agents.services.AskUserEntityOperationToolConditionTransportTranslator;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.architect.agents.tools.AskUserEntityOperationsToolFactory;
import ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.AgentSuspendedWaitingConditionReactionDto;
import ai.gebo.model.annotations.GObjectReference;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.security.services.IGAclSupport;

/**
 * Pins the tools asking the user to work on an entity, from the model's call to
 * what the model is told: the condition declared, saved as MongoDB saves it and
 * read back, shown to the client, and resolved with what the form reported.
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
class AskUserEntityOperationsTest {
	public static class Customer extends GBaseObject {
		private String city = null;
		private Integer discount = null;
		private Boolean accessibleToAll = null;
		@GObjectReference(referencedType = Customer.class)
		private String parentCode = null;
		private List<GObjectRef<Customer>> partners = null;

		public String getCity() {
			return city;
		}

		public void setCity(String city) {
			this.city = city;
		}

		public Integer getDiscount() {
			return discount;
		}

		public void setDiscount(Integer discount) {
			this.discount = discount;
		}

		public Boolean getAccessibleToAll() {
			return accessibleToAll;
		}

		public void setAccessibleToAll(Boolean accessibleToAll) {
			this.accessibleToAll = accessibleToAll;
		}

		public String getParentCode() {
			return parentCode;
		}

		public void setParentCode(String parentCode) {
			this.parentCode = parentCode;
		}

		public List<GObjectRef<Customer>> getPartners() {
			return partners;
		}

		public void setPartners(List<GObjectRef<Customer>> partners) {
			this.partners = partners;
		}
	}

	private static final String DIALOG = "\"dialog\":{\"stepTitle\":\"The customer\",\"stepDetailedIndications\":\"Fill it\"}";
	private static final String INSERT = "{" + DIALOG
			+ ",\"whyNeeded\":\"the order needs it\",\"notesForLater\":\"order 12\"}";
	private static final String ON_C1 = "{\"code\":\" c1 \"," + DIALOG + ",\"whyNeeded\":\"the address is old\"}";
	/** How the user and the model read the type, whose alias in the code is Customer. */
	private static final String CUSTOMER = "client of the shop";
	/** Only c1 exists for the user. */
	private static final IEntityOperationAccessService ONLY_C1 = (type, code) -> "c1".equals(code);

	private final AskUserEntityOperationToolConditionTransportTranslator translator = new AskUserEntityOperationToolConditionTransportTranslator();
	private final GWaitExternalConditionSink wait = new GWaitExternalConditionSink();

	private static ToolCallback askInsert(boolean mandatory) {
		return AskUserEntityOperationsToolFactory.declareAskUserInsertTool(Customer.class, "Customer", CUSTOMER,
				ONLY_C1, mandatory);
	}

	private static ToolCallback askUpdate(boolean mandatory) {
		return AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(Customer.class, "Customer", CUSTOMER,
				ONLY_C1, mandatory);
	}

	private static ToolCallback askDelete(boolean mandatory) {
		return AskUserEntityOperationsToolFactory.declareAskUserDeleteTool(Customer.class, "Customer", CUSTOMER,
				ONLY_C1, mandatory);
	}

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
	void whatTheFormDoesNotChangeIsToldToTheModelAlone() {
		final ToolCallback tool = AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(Customer.class, "Customer",
				CUSTOMER, ONLY_C1, false, "The form does not change the country.");

		final String description = tool.getToolDefinition().description();
		assertTrue(description.contains("of type: " + CUSTOMER + ". The form does not change the country. "), description);
		assertEquals(askUpdate(false).getToolDefinition().description(),
				description.replace(" The form does not change the country.", ""), "nothing else is said differently");

		call(tool, "{\"code\":\"c1\"}");

		assertEquals("Update the client of the shop with code c1",
				translator.translate(waitedAndSaved()).getAttributes().get("statement"), "the user is not told it");
	}

	@Test
	void anInsertOpensANewFormAndTheModelIsToldTheCodeOfTheEntry() {
		final ToolCallback tool = askInsert(true);
		assertEquals("askUserInsertCustomer", tool.getToolDefinition().name());

		call(tool, INSERT);

		final AgentSuspendedWaitingCondition saved = waitedAndSaved();
		assertTrue(translator.canTranslate(saved));
		assertTrue(saved.isMandatory(), "another message of the user does not drop the run");
		final Map<String, Object> shown = translator.translate(saved).getAttributes();
		assertEquals("INSERT", shown.get("operation"));
		assertEquals("NEW", shown.get("uiAction"));
		assertEquals("Customer", shown.get("entityAlias"));
		assertEquals(CUSTOMER, shown.get("entityDescription"));
		assertEquals("Insert a new client of the shop", shown.get("statement"));
		assertEquals("The customer", shown.get("stepTitle"));
		assertEquals("Fill it", shown.get("stepDetailedIndications"));
		assertEquals("the order needs it", shown.get("explanation"));
		assertFalse(shown.containsKey("code"));
		assertFalse(shown.containsKey("draft"), "none was drafted");
		assertFalse(shown.containsValue("order 12"), "the notes are the model's own");

		final AgentSuspendedWaitingCondition resolved = react(saved, "INSERTED", "c9");

		final String done = "The user inserted the client of the shop with code: c9, description: Rossi";
		assertEquals("You were waiting for: " + saved.getWaitingConditionStatement() + "\n" + done
				+ "\nYour notes from before you stopped: order 12", ResolvedConditionText.render(resolved));
		final String toldToPeers = ResolvedConditionText.renderForPeers("buyer", resolved);
		assertTrue(toldToPeers.endsWith("\n" + done), toldToPeers);
	}

	private static String inserting(String draft) {
		return "{" + DIALOG + ",\"draft\":" + draft + "}";
	}

	private Map<String, Object> draftShown() {
		return (Map<String, Object>) translator.translate(waitedAndSaved()).getAttributes().get("draft");
	}

	@Test
	void theModelIsOfferedTheFieldsOfTheEntryButNotTheOnesOfThePlatform() throws Exception {
		final JsonNode schema = new ObjectMapper()
				.readTree(askInsert(true).getToolDefinition().inputSchema());
		final JsonNode draft = schema.path("properties").path("draft");

		final List<String> fields = new ArrayList<>();
		draft.path("properties").fieldNames().forEachRemaining(fields::add);
		assertEquals(Set.of("description", "city", "discount", "parentCode", "partners"), Set.copyOf(fields));
		assertTrue(draft.findValues("required").isEmpty(), "or the model makes a value up for each: " + draft);
		assertFalse(schema.path("required").toString().contains("draft"), "it may ask without drafting");
		assertFalse(askUpdate(true).getToolDefinition().inputSchema().contains("\"draft\""), "only a new entry is drafted");
	}

	@Test
	void theFormOpensOnTheDraftWithItsCodeReset() {
		call(askInsert(true), inserting("{\"code\":\"made-up\",\"description\":\"Rossi\",\"city\":\"Rome\",\"discount\":\"5\","
				+ "\"parentCode\":\"c1\",\"accessibleToAll\":true,\"userCreated\":\"me\","
				+ "\"partners\":[{\"className\":\"" + Customer.class.getName() + "\",\"code\":\"c1\"}]}"));

		final Map<String, Object> draft = draftShown();

		assertEquals(Map.of("description", "Rossi", "city", "Rome", "discount", 5, "parentCode", "c1", "partners",
				List.of(Map.of("className", Customer.class.getName(), "code", "c1"))), draft,
				"typed as the entry is, without what is the platform's; the code of another entry stays");
	}

	@Test
	void aDraftWrittenAsTextOrFilledWithBlanksIsReadAsWell() {
		call(askInsert(true), inserting("\"{\\\"description\\\":\\\"Rossi\\\",\\\"city\\\":\\\"\\\",\\\"discount\\\":null}\""));

		assertEquals(Map.of("description", "Rossi"), draftShown());
	}

	@Test
	void anEmptyDraftIsNone() {
		call(askInsert(true), inserting("{\"code\":\"made-up\",\"city\":\" \"}"));

		assertFalse(translator.translate(waitedAndSaved()).getAttributes().containsKey("draft"));
	}

	@Test
	void aWrongDraftGoesBackToTheModel() {
		final ToolCallback tool = askInsert(true);

		final String unknownField = call(tool, inserting("{\"description\":\"Rossi\",\"notes\":\"good\"}"));
		assertTrue(unknownField.contains("Not a field: notes") && unknownField.contains("city"), unknownField);
		assertFalse(unknownField.contains("userCreated"), unknownField);
		final String wrongValue = call(tool, inserting("{\"discount\":\"a lot\"}"));
		assertTrue(wrongValue.contains("cannot be read"), wrongValue);
		final String madeUpCode = call(tool, inserting("{\"description\":\"Rossi\",\"parentCode\":\"c2\"}"));
		assertTrue(madeUpCode.contains("parentCode, code: c2"), madeUpCode);
		final String madeUpPartner = call(tool, inserting("{\"partners\":[{\"className\":\"" + Customer.class.getName()
				+ "\",\"code\":\"c7\"},{\"className\":\"Customer\",\"code\":\"c1\"}]}"));
		assertTrue(madeUpPartner.contains("partners, code: c7. There is no customer")
				&& madeUpPartner.contains("className: Customer. This className is not the one of a customer"), madeUpPartner);
		assertTrue(call(tool, inserting("[1]")).contains("not an object"));
		assertTrue(wait.waited().isEmpty(), "nothing is asked to the user");
	}

	@Test
	void anUpdateOpensTheEntryTheModelNamed() {
		call(askUpdate(true), ON_C1);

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
		final ToolCallback tool = askDelete(true);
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
		call(askUpdate(true), ON_C1);

		final AgentSuspendedWaitingCondition resolved = react(waitedAndSaved(), "CLOSING_WINDOW", null);

		assertEquals(UserEntityEventOperation.SKIP, valueOf(resolved).getPerformedOperation());
		assertNull(valueOf(resolved).getReference());
		assertTrue(ResolvedConditionText.render(resolved)
				.endsWith("\nThe user skipped it: the client of the shop was not updated\n"
						+ "The request being worked on was written before this skip: it does not ask for the form again. "
						+ "Do not propose it again: go on without it, telling how to do it by hand."));
	}

	@Test
	void anAnswerFromAnotherSourceIsToldAsItsOwn() {
		call(askDelete(true), ON_C1);
		final AgentSuspendedWaitingCondition resolved = react(waitedAndSaved(), "DELETED", null);
		final ConditionSource anna = ConditionSource.of(ConditionSource.Kind.PERSON, "ERP", "arossi", "Anna Rossi");
		anna.setVerified(true);
		resolved.setSolvedBy(anna);

		assertEquals("Anna Rossi (ERP) deleted the client of the shop with code: c1, description: Rossi",
				translator.renderResolution(resolved));
	}

	@Test
	void whoeverDeclaresTheToolSaysWhetherTheConversationWaits() {
		for (ToolCallback tool : List.of(askInsert(false), askUpdate(false), askDelete(false))) {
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
		call(askUpdate(true), ON_C1);
		final AgentSuspendedWaitingCondition saved = waitedAndSaved();

		assertThrows(IllegalArgumentException.class, () -> react(saved, "SAVED", "c2"), "another entry");
		assertThrows(IllegalArgumentException.class, () -> react(saved, "DELETED", "c1"), "another operation");
		assertThrows(IllegalArgumentException.class, () -> react(saved, null, "c1"), "nothing said");
		assertThrows(IllegalArgumentException.class, () -> react(saved, "0", "c1"), "the number of the UI's enum");
		assertNull(saved.getInstanceValue());
	}

	@Test
	void anInsertWithoutTheCodeOfTheEntryIsRefused() {
		call(askInsert(true), INSERT);
		final AgentSuspendedWaitingCondition saved = waitedAndSaved();

		assertThrows(IllegalArgumentException.class, () -> react(saved, "INSERTED", null));
	}

	@Test
	void anEntryTheUserMayNotChangeGoesBackToTheModel() {
		final ToolCallback tool = askUpdate(true);

		assertTrue(call(tool, "{\"code\":\"c2\"," + DIALOG + "}").contains("no entry with this code"));
		assertTrue(call(tool, "{\"code\":\"c2\"," + DIALOG + "}").contains("the code of an entry of type: client of the shop"));
		assertTrue(call(tool, "{" + DIALOG + "}").contains("The code is missing"));
		assertTrue(wait.waited().isEmpty(), "nothing is asked to the user");
	}

	@Test
	void whatWasSavedWithoutTheDescriptionIsReadByItsAlias() {
		final WaitedEntityOperation before = new WaitedEntityOperation();
		before.setEntityAlias("Customer");

		assertEquals("Customer", before.readableEntityName());
	}

	@Test
	void theAliasAndTheDescriptionAreRequired() {
		assertThrows(IllegalArgumentException.class, () -> AskUserEntityOperationsToolFactory
				.declareAskUserInsertTool(Customer.class, "Customer", " ", ONLY_C1, true));
		assertThrows(IllegalArgumentException.class, () -> AskUserEntityOperationsToolFactory
				.declareAskUserDeleteTool(Customer.class, null, CUSTOMER, ONLY_C1, true));
	}

	@Test
	void whereNothingCanWaitTheModelIsTold() {
		final String told = askInsert(true).call(INSERT,
				new ToolContext(GeboToolCalling.builder().build().toolsContext(Map.of())));

		assertTrue(told.contains("not available here"), told);
	}

	@Test
	void theToolNameTakesAClassNameAsAlias() {
		final ToolCallback tool = AskUserEntityOperationsToolFactory.declareAskUserInsertTool(Customer.class,
				"ai.gebo.Customer", CUSTOMER, ONLY_C1, true);

		assertEquals("askUserInsertai_gebo_Customer", tool.getToolDefinition().name());
		call(tool, INSERT);
		assertEquals("ai.gebo.Customer", translator.translate(waitedAndSaved()).getAttributes().get("entityAlias"));
	}

	/** An entity with an access list of its own or of its parent, as a project is. */
	public static class Archive extends GBaseObject implements IAclInheritingResource {
		private List<Integer> aclAliases = null;
		private Boolean aclInherited = null;

		@Override
		public List<Integer> getAclAliases() {
			return aclAliases;
		}

		@Override
		public void setAclAliases(List<Integer> acl) {
			this.aclAliases = acl;
		}

		@Override
		public Boolean getAclInherited() {
			return aclInherited;
		}

		@Override
		public void setAclInherited(Boolean aclInherited) {
			this.aclInherited = aclInherited;
		}
	}

	/**
	 * The directory has the group sales and the user anna: READ is alias 1 for everyone, 11 and
	 * 21 for them, and still 12 for the group retired, removed since.
	 */
	private static final IGAclSupport SALES_AND_ANNA = new IGAclSupport() {
		@Override
		public List<Integer> aliasesFor(boolean everyone, Collection<String> usernames, Collection<String> groupCodes,
				AclGrantType... grants) {
			final List<Integer> aliases = new ArrayList<Integer>();
			if (everyone) {
				aliases.add(1);
			}
			if (groupCodes != null && groupCodes.contains("sales")) {
				aliases.add(11);
			}
			if (groupCodes != null && groupCodes.contains("retired")) {
				aliases.add(12);
			}
			if (usernames != null && usernames.contains("anna")) {
				aliases.add(21);
			}
			return aliases;
		}

		@Override
		public AclDescription existing(Collection<String> usernames, Collection<String> groupCodes) {
			return new AclDescription(false, usernames.stream().filter("anna"::equals).toList(),
					groupCodes.stream().filter("sales"::equals).toList(), false);
		}

		@Override
		public AclDescription describe(List<Integer> aliases, AclGrantType grant) {
			return new AclDescription(aliases.contains(1), aliases.contains(21) ? List.of("anna") : List.of(),
					aliases.contains(11) ? List.of("sales") : List.of(), false);
		}

		@Override
		public AclDescription describe(IAclGrantedResource resource, AclGrantType grant) {
			return describe(resource.getAclAliases(), grant);
		}

		@Override
		public void applyCreationRule(IAclGrantedResource resource) {
			throw new UnsupportedOperationException();
		}

		@Override
		public List<Integer> merge(List<Integer> acl, List<Integer> more) {
			throw new UnsupportedOperationException();
		}

		@Override
		public boolean isGranted(String username, IAclGrantedResource resource, AclGrantType... grants) {
			throw new UnsupportedOperationException();
		}

		@Override
		public List<AclGrantDescription> grantsFor(IAclGrantedResource resource) {
			throw new UnsupportedOperationException();
		}
	};

	/** A type the platform finds by a service of its own, as a user: it is no stored entity of the others. */
	public static class Clerk {
		public String username = null;
	}

	@Test
	void anEntryFoundByAServiceOfItsOwnIsOpenedByItsCode() {
		final ToolCallback tool = AskUserEntityOperationsToolFactory.declareAskUserUpdateTool(Clerk.class, "Clerk",
				"clerk of the shop", code -> "anna".equals(code), false);
		assertEquals("askUserUpdateClerk", tool.getToolDefinition().name());

		assertTrue(call(tool, "{\"code\":\"bob\"}").contains("Code: bob"), "no such clerk: the model is told");
		assertTrue(wait.waited().isEmpty());
		call(tool, "{\"code\":\" anna \"}");

		final Map<String, Object> shown = translator.translate(waitedAndSaved()).getAttributes();
		assertEquals("UPDATE", shown.get("operation"));
		assertEquals("OPEN", shown.get("uiAction"));
		assertEquals("Clerk", shown.get("entityAlias"));
		assertEquals("anna", shown.get("code"));
		assertEquals("Update the clerk of the shop with code anna", shown.get("statement"));
	}

	private static ToolCallback askInsertArchive() {
		return AskUserEntityOperationsToolFactory.declareAskUserInsertTool(Archive.class, "Archive", "archive", ONLY_C1,
				false, SALES_AND_ANNA);
	}

	@Test
	void theModelIsOfferedWhoMayReadTheEntryButNotItsStoredAccessList() throws Exception {
		final String schema = askInsertArchive().getToolDefinition().inputSchema();
		final JsonNode properties = new ObjectMapper().readTree(schema).path("properties");

		for (String field : List.of("draft", "readerGroupCodes", "readerUsernames", "readableByEveryone")) {
			assertTrue(properties.has(field), field + " in " + schema);
		}
		assertFalse(schema.contains("aclAliases") || schema.contains("aclInherited"), schema);
		assertTrue(askInsertArchive().getToolDefinition().description().contains("readerGroupCodes"));
		assertFalse(askInsert(true).getToolDefinition().inputSchema().contains("readerGroupCodes"),
				"only where who declares the tool gives the ACL support");
	}

	@Test
	void theFormOpensOnTheAccessListOfWhoTheModelNamed() {
		call(askInsertArchive(), "{\"draft\":{\"description\":\"Offers\",\"aclAliases\":[99]},"
				+ "\"readerGroupCodes\":[\" sales \",\"sales\"],\"readerUsernames\":[\"anna\"]}");

		assertEquals(Map.of("description", "Offers", "aclAliases", List.of(11, 21), "aclInherited", false),
				draftShown(), "its own list, as the platform stores it: not the numbers the model gave");
	}

	@Test
	void anEntryForEveryoneNeedsNoDraftedField() {
		call(askInsertArchive(), "{\"readableByEveryone\":true}");

		assertEquals(Map.of("aclAliases", List.of(1), "aclInherited", false), draftShown());
	}

	@Test
	void whenNobodyIsNamedTheFormProposesItsUsualList() {
		call(askInsertArchive(), "{\"draft\":{\"description\":\"Offers\"},\"readerGroupCodes\":[\" \"],"
				+ "\"readableByEveryone\":false}");

		assertEquals(Map.of("description", "Offers"), draftShown());
	}

	@Test
	void aGroupOrAUserThatIsNotThereGoesBackToTheModel() {
		final String told = call(askInsertArchive(), "{\"draft\":{\"description\":\"Offers\"},"
				+ "\"readerGroupCodes\":[\"sales\",\"After-sales pilot\",\"retired\"],\"readerUsernames\":[\"bob\"]}");

		assertTrue(told.contains("Not found: group After-sales pilot, group retired, user bob"), told);
		assertTrue(wait.waited().isEmpty(), "nothing is put to the user with a list that lost who it was for");
	}
}
