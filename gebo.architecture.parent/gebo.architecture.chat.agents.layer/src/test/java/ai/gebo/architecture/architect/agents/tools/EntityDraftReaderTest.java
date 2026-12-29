/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.tools;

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
}
