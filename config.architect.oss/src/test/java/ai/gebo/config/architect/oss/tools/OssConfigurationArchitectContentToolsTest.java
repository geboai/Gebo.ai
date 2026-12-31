/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.tool.ToolCallback;

import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystemType;
import ai.gebo.model.annotations.GAgentDraftable;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.security.services.IGAclSupport;
import ai.gebo.systems.abstraction.layer.IGContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.NoContentConsumingSessionParam;

/**
 * The tools inserting the systems and the data sources are the ones of the content
 * handlers of the installation, read from the classes each handler is declared for.
 */
public class OssConfigurationArchitectContentToolsTest {
	/** As the GLPI handler names its classes: the angular UI has a fast setup form of this system. */
	public static class GGlpiSystem extends GContentManagementSystem {
		private static final long serialVersionUID = 1L;
	}

	public static class GGlpiProjectEndpoint extends GProjectEndpoint {
		private static final long serialVersionUID = 1L;
		private String glpiSystemCode = null;

		public String getGlpiSystemCode() {
			return glpiSystemCode;
		}

		public void setGlpiSystemCode(String glpiSystemCode) {
			this.glpiSystemCode = glpiSystemCode;
		}
	}

	/** How a GLPI is signed in to: a choice of the fast setup that is no credential. */
	public enum GlpiSignIn {
		OAUTH_PASSWORD, USER_TOKEN
	}

	/** The request of the fast setup of a GLPI, as the controller of the handler takes it. */
	public static class FastGlpiSystemInsertRequest {
		@GAgentDraftable(description = IGContentManagementSystemHandler.DRAFTED_SYSTEM_ADDRESS)
		public String baseUri = null;
		@GAgentDraftable(description = IGContentManagementSystemHandler.DRAFTED_SYSTEM_NAME)
		public String description = null;
		@GAgentDraftable(description = "How Gebo.ai signs in: OAUTH_PASSWORD or USER_TOKEN")
		public GlpiSignIn signIn = null;
		public String clientId = null;
		public String clientSecret = null;
		public String username = null;
		public String password = null;
	}

	/** A type whose systems have no fast setup form. */
	public static class GFilesystemContentManagementSystem extends GContentManagementSystem {
		private static final long serialVersionUID = 1L;
	}

	/** Its contents are chosen in a tree, as the ones of the most part of the types. */
	public static class GFilesystemProjectEndpoint extends GProjectEndpoint {
		private static final long serialVersionUID = 1L;
		private List<VFilesystemReference> path = null;

		public List<VFilesystemReference> getPath() {
			return path;
		}

		public void setPath(List<VFilesystemReference> path) {
			this.path = path;
		}
	}

	/** A type whose data sources the platform writes by itself. */
	public static class GUserspaceContentManagementSystem extends GContentManagementSystem {
		private static final long serialVersionUID = 1L;
	}

	public static class GUserspaceProjectEndpoint extends GProjectEndpoint {
		private static final long serialVersionUID = 1L;
	}

	static abstract class GlpiHandler implements
			IGContentManagementSystemHandler<GGlpiSystem, GGlpiProjectEndpoint, NoContentConsumingSessionParam> {
	}

	static abstract class FilesystemHandler implements
			IGContentManagementSystemHandler<GFilesystemContentManagementSystem, GFilesystemProjectEndpoint, NoContentConsumingSessionParam> {
	}

	static abstract class UserspaceHandler implements
			IGContentManagementSystemHandler<GUserspaceContentManagementSystem, GUserspaceProjectEndpoint, NoContentConsumingSessionParam> {
	}

	private static final IEntityOperationAccessService NOTHING_NAMED = (type, code) -> false;
	private static final IGAclSupport ACL = Mockito.mock(IGAclSupport.class);

	private static <T extends IGContentManagementSystemHandler<?, ?, ?>> T handler(Class<T> type, String code,
			String description) {
		final GContentManagementSystemType handled = new GContentManagementSystemType();
		handled.setCode(code);
		handled.setDescription(description);
		final T handler = Mockito.mock(type);
		Mockito.when(handler.getHandledSystemType()).thenReturn(handled);
		return handler;
	}

	private static List<ToolCallback> tools() {
		return OssConfigurationArchitectContentTools.declareInsertTools(NOTHING_NAMED, ACL, handlers());
	}

	private static List<IGContentManagementSystemHandler<?, ?, ?>> handlers() {
		return List.of(handler(UserspaceHandler.class, "userspace", "Userspace contents system"),
				withFastSetup(handler(GlpiHandler.class, "glpi", "GLPI service management"),
						FastGlpiSystemInsertRequest.class),
				handler(FilesystemHandler.class, "filesystem", "Generical filesystem handler"));
	}

	/** The handler telling the request of its fast setup, as the ones with a fast setup form do. */
	private static <T extends IGContentManagementSystemHandler<?, ?, ?>> T withFastSetup(T handler, Class<?> request) {
		Mockito.doReturn(request).when(handler).getFastSetupRequestType();
		return handler;
	}

	private static List<String> names(List<ToolCallback> tools) {
		return tools.stream().map(x -> x.getToolDefinition().name()).toList();
	}

	@Test
	public void everyTypeOfAHandlerHasItsToolsAfterTheKnowledgeBaseAndTheProject() {
		assertEquals(List.of("askUserInsertGKnowledgeBase", "askUserInsertGProject", "askUserInsertFastGGlpiSystem",
				"askUserInsertGFilesystemProjectEndpoint", "askUserInsertGGlpiProjectEndpoint"), names(tools()),
				"the systems whose handler tells a fast setup, then the data sources an administrator inserts, by type");
		assertEquals(List.of("askUserInsertGKnowledgeBase", "askUserInsertGProject"),
				names(OssConfigurationArchitectContentTools.declareInsertTools(NOTHING_NAMED, ACL, null)));
	}

	@Test
	public void theModelIsToldThatTheContentsOfASavedDataSourceAreFixed() {
		final List<ToolCallback> tools = OssConfigurationArchitectContentTools.declareUpdateTools(NOTHING_NAMED,
				handlers());
		final List<String> told = tools.stream()
				.filter(x -> x.getToolDefinition().description()
						.contains(OssConfigurationArchitectContentTools.CONTENTS_FIXED_ONCE_SAVED))
				.map(x -> x.getToolDefinition().name()).toList();

		assertEquals(List.of("askUserUpdateGFilesystemProjectEndpoint"), told,
				"only of a data source whose contents are chosen in a tree");
	}

	@Test
	public void everyEntryThatHasAFormCanBePutToTheAdministratorToBeChanged() {
		final List<ToolCallback> tools = OssConfigurationArchitectContentTools.declareUpdateTools(NOTHING_NAMED,
				handlers());

		assertEquals(List.of("askUserUpdateGKnowledgeBase", "askUserUpdateGProject", "askUserUpdateGGlpiSystem",
				"askUserUpdateGFilesystemProjectEndpoint", "askUserUpdateGGlpiProjectEndpoint"), names(tools),
				"a system by its whole form, where the angular UI has one");
		for (ToolCallback tool : tools) {
			final String schema = tool.getToolDefinition().inputSchema();
			assertTrue(schema.contains("\"code\""), schema);
			assertFalse(schema.contains("\"draft\"") || schema.contains("readerGroupCodes"),
					"the administrator alone changes the data: " + schema);
		}
	}

	@Test
	public void aSystemIsDraftedByTheFieldsTheRequestOfItsFastSetupMarks() {
		final ToolCallback system = tools().get(2);
		final String schema = system.getToolDefinition().inputSchema();

		assertTrue(schema.contains("\"description\"") && schema.contains("\"baseUri\""), schema);
		assertTrue(schema.contains("\"signIn\"") && schema.contains("\"OAUTH_PASSWORD\"")
				&& schema.contains("\"USER_TOKEN\""), "a choice of the form with the values it takes: " + schema);
		assertTrue(schema.contains(IGContentManagementSystemHandler.DRAFTED_SYSTEM_ADDRESS)
				&& schema.contains("How Gebo.ai signs in: OAUTH_PASSWORD or USER_TOKEN"),
				"the model is told what each field is: " + schema);
		for (String secret : List.of("assword\"", "ecret", "oken\"", "apiKey", "username", "clientId")) {
			assertFalse(schema.contains(secret), "the credentials are written by the administrator: " + schema);
		}
		assertFalse(schema.contains("readerGroupCodes"), schema);
		assertTrue(system.getToolDefinition().description().contains("system of type glpi (GLPI service management)"));
	}

	@Test
	public void aDataSourceIsDraftedWithTheFieldsOfItsTypeAndWhoReadsIt() {
		final ToolCallback dataSource = tools().get(4);
		final String schema = dataSource.getToolDefinition().inputSchema();

		assertTrue(schema.contains("\"glpiSystemCode\"") && schema.contains("\"parentProjectCode\""), schema);
		assertTrue(schema.contains("\"readerGroupCodes\""), schema);
		assertFalse(schema.contains("aclAliases"), schema);
		assertTrue(dataSource.getToolDefinition().description()
				.contains("data source of the system type glpi (GLPI service management)"));
	}

	public static class GRepositorySystem extends GContentManagementSystem {
		private static final long serialVersionUID = 1L;
	}

	/** A data source naming its system and a credential by their codes, as the Git one does. */
	public static class GRepositoryProjectEndpoint extends GProjectEndpoint {
		private static final long serialVersionUID = 1L;
		public String repositoryUri = null;
		public String identityCode = null;
		@ai.gebo.model.annotations.GObjectReference(referencedType = GRepositorySystem.class, guardsDeletion = false)
		public String contentManagementSystem = null;
	}

	static abstract class RepositoryHandler implements
			IGContentManagementSystemHandler<GRepositorySystem, GRepositoryProjectEndpoint, NoContentConsumingSessionParam> {
	}

	/** What the model is told of the draft of a repository, where only the system "declared" is, in the configuration. */
	private static String repositoryDrafted(String draft) {
		final RepositoryHandler handler = handler(RepositoryHandler.class, "git", "Git repositories");
		Mockito.when(handler.isDeclaredInConfiguration("declared")).thenReturn(true);
		Mockito.when(handler.findConfiguration("declared")).thenReturn(new GRepositorySystem());
		final ToolCallback tool = OssConfigurationArchitectContentTools
				.declareInsertTools(NOTHING_NAMED, ACL, List.of(handler)).stream()
				.filter(x -> x.getToolDefinition().name().equals("askUserInsertGRepositoryProjectEndpoint")).findFirst()
				.orElseThrow();
		final ai.gebo.architecture.agents.services.GWaitExternalConditionSink wait = new ai.gebo.architecture.agents.services.GWaitExternalConditionSink();
		return tool.call("{\"draft\":" + draft + "}", new org.springframework.ai.chat.model.ToolContext(
				ai.gebo.llms.abstraction.layer.services.toolcalling.GeboToolCalling.builder()
						.provide(ai.gebo.architecture.agents.services.IGWaitExternalCondition.class, wait).build()
						.toolsContext(java.util.Map.of())));
	}

	@Test
	public void aDataSourceNamesASystemOfTheConfigurationAndAnAddressIsNotACode() {
		final String accepted = repositoryDrafted(
				"{\"repositoryUri\":\"https://git.example.com/a.git\",\"contentManagementSystem\":\"declared\"}");
		assertFalse(accepted.contains("wrong code"), accepted);
		final String refused = repositoryDrafted(
				"{\"contentManagementSystem\":\"elsewhere\",\"identityCode\":\"my-token\"}");
		assertTrue(refused.contains("Field: contentManagementSystem, code: elsewhere. There is no repository system"), refused);
		assertTrue(refused.contains("Field: identityCode, code: my-token. There is no credential"), refused);
	}
}
