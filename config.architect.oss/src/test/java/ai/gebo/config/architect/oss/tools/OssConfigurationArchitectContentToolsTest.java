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

	/** A type whose systems have no fast setup form. */
	public static class GFilesystemContentManagementSystem extends GContentManagementSystem {
		private static final long serialVersionUID = 1L;
	}

	public static class GFilesystemProjectEndpoint extends GProjectEndpoint {
		private static final long serialVersionUID = 1L;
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
				handler(GlpiHandler.class, "glpi", "GLPI service management"),
				handler(FilesystemHandler.class, "filesystem", "Generical filesystem handler"));
	}

	private static List<String> names(List<ToolCallback> tools) {
		return tools.stream().map(x -> x.getToolDefinition().name()).toList();
	}

	@Test
	public void everyTypeOfAHandlerHasItsToolsAfterTheKnowledgeBaseAndTheProject() {
		assertEquals(List.of("askUserInsertGKnowledgeBase", "askUserInsertGProject", "askUserInsertFastGGlpiSystem",
				"askUserInsertGFilesystemProjectEndpoint", "askUserInsertGGlpiProjectEndpoint"), names(tools()),
				"the systems that have a fast setup form, then the data sources an administrator inserts, by type");
		assertEquals(List.of("askUserInsertGKnowledgeBase", "askUserInsertGProject"),
				names(OssConfigurationArchitectContentTools.declareInsertTools(NOTHING_NAMED, ACL, null)));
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
	public void aSystemIsDraftedByItsNameAndItsAddressOnly() {
		final ToolCallback system = tools().get(2);
		final String schema = system.getToolDefinition().inputSchema();

		assertTrue(schema.contains("\"description\"") && schema.contains("\"baseUri\""), schema);
		for (String secret : List.of("assword", "ecret", "oken", "apiKey", "username")) {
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
}
