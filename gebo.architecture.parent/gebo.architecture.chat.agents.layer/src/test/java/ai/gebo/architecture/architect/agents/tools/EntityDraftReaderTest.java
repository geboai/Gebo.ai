/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.tools;

import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.model.GAgentsNetwork;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.architecture.architect.agents.tools.EntityDraftReader.DraftRefusedException;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import ai.gebo.model.annotations.GAgentDraftable;
import ai.gebo.model.base.GBaseObject;

/** The entities of the platform an administrator configures, as a model drafts them. */
class EntityDraftReaderTest {
	/** Only the knowledge base kb-1 is there. */
	private static final IEntityOperationAccessService ONLY_KB_1 = (type, code) -> type == GKnowledgeBase.class
			&& "kb-1".equals(code);
	private final ObjectMapper json = new ObjectMapper();

	/** Which variant of a product a system is. */
	public enum WikiVariant {
		ONPREMISE, CLOUD
	}

	/** The request of the fast setup of a system as a controller takes it: what to connect with, credentials included. */
	public static class FastWikiSystemInsertRequest {
		@GAgentDraftable(description = "The name of the system")
		public String description = null;
		@GAgentDraftable
		public String baseUri = null;
		@GAgentDraftable(description = "CLOUD for the hosted product, ONPREMISE for a server of the company")
		public WikiVariant variant = null;
		public String username = null;
		public String password = null;
		public String token = null;
	}

	/** An entity the platform stores that marks what a model may propose of it: its name is declared by its base class. */
	public static class StoredConnection extends GBaseObject {
		@GAgentDraftable(description = "Where it answers")
		private String address = null;
		private String secretCode = null;

		public String getAddress() {
			return address;
		}

		public void setAddress(String address) {
			this.address = address;
		}

		public String getSecretCode() {
			return secretCode;
		}

		public void setSecretCode(String secretCode) {
			this.secretCode = secretCode;
		}
	}

	@Test
	void aStoredEntityMarkingItsFieldsIsDraftedWithItsNameToo() throws Exception {
		final EntityDraftReader connections = new EntityDraftReader(StoredConnection.class, ONLY_KB_1);
		final JsonNode fields = json.readTree(connections.parameterSchema()).path("properties").path("draft")
				.path("properties");

		final List<String> offered = new java.util.ArrayList<>();
		fields.fieldNames().forEachRemaining(offered::add);
		assertEquals(List.of("address", "description"), offered.stream().sorted().toList(), fields.toString());
		assertEquals(EntityDraftReader.NAME_OF_THE_ENTRY, fields.path("description").path("description").asText());
		assertEquals("{\"description\":\"Tickets\",\"address\":\"https://tickets.example.com\"}", connections
				.read(new java.util.LinkedHashMap<>(Map.of("description", "Tickets", "address", "https://tickets.example.com", "code", "made-up"))));
		final DraftRefusedException credential = assertThrows(DraftRefusedException.class,
				() -> connections.read(Map.of("description", "Tickets", "secretCode", "abc")));
		assertEquals(EntityDraftReader.NO_SUCH_FIELD + "secretCode. The fields are: [address, description]",
				credential.getMessage());
	}

	@Test
	void theModelReadsTheFieldsOfEveryEntityButNotTheOnesOfThePlatform() throws Exception {
		for (Class<?> type : List.of(GKnowledgeBase.class, GProject.class, GChatProfileConfiguration.class,
				GAgentConfig.class, GAgentsNetwork.class)) {
			final String schema = new EntityDraftReader(type, ONLY_KB_1).parameterSchema();
			final JsonNode draft = json.readTree(schema).path("properties").path("draft");
			assertTrue(draft.path("properties").has("description"), type + ": " + schema);
			for (String field : List.of("code", "userCreated", "dateCreated", "version", "readonly", "readOnly",
					"hidden", "objectSpaceType", "aclAliases", "aclInherited", "accessibleToAll")) {
				assertFalse(draft.path("properties").has(field), type + " " + field);
			}
			assertTrue(draft.findValues("required").isEmpty(), type + ": " + schema);
		}
	}

	@Test
	void aProjectIsDraftedInAKnowledgeBaseThatIsThere() throws Exception {
		final EntityDraftReader projects = new EntityDraftReader(GProject.class, ONLY_KB_1);

		assertEquals("{\"description\":\"Contracts\",\"rootKnowledgeBaseCode\":\"kb-1\"}", projects.read(Map.of("code",
				"mine", "description", "Contracts", "rootKnowledgeBaseCode", "kb-1", "readonly", true)));
		final DraftRefusedException refused = assertThrows(DraftRefusedException.class,
				() -> projects.read(Map.of("description", "Contracts", "rootKnowledgeBaseCode", "kb-9")));
		assertTrue(refused.getMessage().contains("rootKnowledgeBaseCode, code: kb-9"), refused.getMessage());
	}

	@Test
	void aTypeMarkingItsFieldsIsOfferedThoseAloneEachWithWhatItIs() throws Exception {
		final String schema = new EntityDraftReader(FastWikiSystemInsertRequest.class, ONLY_KB_1).parameterSchema();
		final JsonNode fields = json.readTree(schema).path("properties").path("draft").path("properties");

		final List<String> offered = new java.util.ArrayList<>();
		fields.fieldNames().forEachRemaining(offered::add);
		assertEquals(List.of("baseUri", "description", "variant"), offered.stream().sorted().toList(), schema);
		assertEquals("The name of the system", fields.path("description").path("description").asText());
		assertEquals("CLOUD for the hosted product, ONPREMISE for a server of the company",
				fields.path("variant").path("description").asText());
		assertTrue(schema.contains("\"ONPREMISE\"") && schema.contains("\"CLOUD\""),
				"the model reads the values it may choose: " + schema);
		assertFalse(fields.path("baseUri").has("description"), "nothing is told of a field marked with no words");
		for (String credential : List.of("username", "password", "token")) {
			assertFalse(schema.contains(credential), "the credentials are not the model's: " + schema);
		}
	}

	@Test
	void aDraftOfATypeMarkingItsFieldsKeepsThoseAndIsRefusedWithACredential() throws Exception {
		final EntityDraftReader systems = new EntityDraftReader(FastWikiSystemInsertRequest.class, ONLY_KB_1);

		assertEquals("{\"description\":\"Company wiki\",\"variant\":\"CLOUD\"}",
				systems.read(Map.of("description", "Company wiki", "variant", "CLOUD", "baseUri", " ")));
		final DraftRefusedException credential = assertThrows(DraftRefusedException.class,
				() -> systems.read(Map.of("description", "Company wiki", "token", "abc")));
		assertEquals(EntityDraftReader.NO_SUCH_FIELD + "token. The fields are: [baseUri, description, variant]",
				credential.getMessage());
		assertFalse(credential.getMessage().contains("abc"), "what the model wrote there goes nowhere");
		final DraftRefusedException variant = assertThrows(DraftRefusedException.class,
				() -> systems.read(Map.of("variant", "SAAS")));
		assertTrue(variant.getMessage().startsWith(EntityDraftReader.NOT_READABLE)
				&& variant.getMessage().contains("CLOUD"), variant.getMessage());
	}

	/** There are the knowledge base kb-1 and the project prj-1. */
	private static final IEntityOperationAccessService KB_1_AND_PRJ_1 = (type, code) -> type == GKnowledgeBase.class
			&& "kb-1".equals(code) || type == GProject.class && "prj-1".equals(code);

	private static String refusal(EntityDraftReader reader, Map<String, ?> draft) {
		return assertThrows(DraftRefusedException.class, () -> reader.read(draft)).getMessage();
	}

	@Test
	void aKnowledgeBaseGivenAsTheParentProjectIsToldWithTheFieldThatTakesIt() throws Exception {
		final EntityDraftReader projects = new EntityDraftReader(GProject.class, KB_1_AND_PRJ_1);

		final String told = refusal(projects,
				Map.of("description", "Drawings", "rootKnowledgeBaseCode", "kb-1", "parentProjectCode", "kb-1"));

		assertEquals(EntityDraftReader.NO_SUCH_REFERENCE + " Field: parentProjectCode, code: kb-1. There is no project"
				+ " with this code the user may work on. It is the code of a knowledge base, which the field"
				+ " rootKnowledgeBaseCode takes.", told);
		assertTrue(projects.read(Map.of("rootKnowledgeBaseCode", "kb-1", "parentProjectCode", "prj-1"))
				.contains("prj-1"), "a project under another one");
	}

	@Test
	void aDataSourcePutUnderAKnowledgeBaseIsToldWhatTheCodeIs() {
		final String told = refusal(new EntityDraftReader(GProjectEndpoint.class, KB_1_AND_PRJ_1),
				Map.of("description", "Manuals", "parentProjectCode", "kb-1"));

		assertTrue(told.contains("Field: parentProjectCode, code: kb-1. There is no project with this code")
				&& told.endsWith("It is the code of a knowledge base."), told);
	}

	@Test
	void everyWrongCodeIsToldAtOnceTheOnesInAListToo() {
		final String told = refusal(new EntityDraftReader(GKnowledgeBase.class, KB_1_AND_PRJ_1),
				Map.of("description", "Manuals", "parentKnowledgebaseCode", "made-up", "projectsReferences",
						List.of("prj-1", "prj-9"), "knowledgeBaseReferences", List.of("kb-1")));

		assertTrue(told.contains("Field: parentKnowledgebaseCode, code: made-up. There is no knowledge base"), told);
		assertTrue(told.contains("Field: projectsReferences, code: prj-9. There is no project"), told);
		assertFalse(told.contains("code: prj-1") || told.contains("code: kb-1"), "only the wrong ones: " + told);
	}

	@Test
	void aReferenceCarryingItsClassIsLookedForToo() {
		final EntityDraftReader profiles = new EntityDraftReader(GChatProfileConfiguration.class, ONLY_KB_1);

		final String otherKind = refusal(profiles, Map.of("description", "Sales", "chatModelReference",
				Map.of("className", GKnowledgeBase.class.getName(), "code", "kb-1")));
		assertTrue(otherKind.contains("Field: chatModelReference, code: kb-1")
				&& otherKind.contains("This className is not the one of a base chat model config"), otherKind);
		final String noClass = refusal(profiles,
				Map.of("description", "Sales", "chatModelReference", Map.of("code", "gpt")));
		assertTrue(noClass.contains("Field: chatModelReference, code: gpt"), noClass);
	}

	@Test
	void theCodesWhoeverDeclaresTheToolTellsAreLookedFor() throws Exception {
		final EntityDraftReader connections = new EntityDraftReader(FastWikiSystemInsertRequest.class, ONLY_KB_1,
				List.of(new DraftedCode("description", "user", "anna"::equals)));

		final String told = refusal(connections, Map.of("description", "bob"));
		assertTrue(told.contains("Field: description, code: bob. There is no user with this code"), told);
		assertEquals("{\"description\":\"anna\"}", connections.read(Map.of("description", "anna")));
	}
}
