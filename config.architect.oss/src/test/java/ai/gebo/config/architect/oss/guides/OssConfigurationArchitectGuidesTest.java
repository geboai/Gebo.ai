/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.guides;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;

import ai.gebo.config.architect.oss.guides.OssConfigurationArchitectGuides.Guide;

public class OssConfigurationArchitectGuidesTest {
	private static final List<String> CONNECTORS = List.of("SharePoint", "OneDrive", "Jira", "Confluence",
			"GoogleDrive", "AwsS3", "WebDav", "GitHub", "GitRepositories", "Redmine", "OpenProject", "Glpi", "Zammad");
	private static final List<String> SINGLE_SIGN_ONS = List.of("Keycloak", "Google", "Microsoft", "AwsCognito",
			"AwsIamIdentityCenter", "GenericOidc");

	@Test
	public void everyGuideHasItsToolAndItsText() {
		final List<Guide> guides = OssConfigurationArchitectGuides.guides();
		final List<String> names = guides.stream().map(Guide::toolName).toList();

		assertEquals(3 + CONNECTORS.size() + SINGLE_SIGN_ONS.size(), guides.size());
		assertEquals(guides.size(), new HashSet<>(names).size(), "a tool each");
		assertEquals("readUseCaseExamplesGuide", names.get(0));
		assertEquals("readAdminGuideMcpServerConnection", names.get(1));
		assertEquals("readAdminGuideSharedFilesystemsConnector", names.get(2));
		for (String product : CONNECTORS) {
			assertTrue(names.contains("readAdminGuide" + product + "Connector"), product);
		}
		for (String provider : SINGLE_SIGN_ONS) {
			assertTrue(names.contains("readAdminGuide" + provider + "SingleSignOn"), provider);
		}
		for (Guide guide : guides) {
			final String text = OssConfigurationArchitectGuides.read(guide);
			assertTrue(text.startsWith("# Gebo.ai"), guide.resource());
			assertTrue(text.length() > 5000, guide.resource() + " is a whole guide");
			assertFalse(text.contains("data:image"), guide.resource() + " carries no picture");
		}
	}

	@Test
	public void aGuideKeepsTheAddressesTheMenusAndTheCommandsOfTheThirdPartySystem() {
		final String glpi = OssConfigurationArchitectGuides.read(guideOf("readAdminGuideGlpiConnector"));

		assertTrue(glpi.contains("## Part A. In GLPI"), "the part in the external system");
		assertTrue(glpi.contains("`https://<your-glpi>/front/oauthclient.php`"), "the address of the page");
		assertTrue(glpi.contains("**Setup** > **OAuth clients**"), "the menu path that reaches it");
		assertTrue(glpi.contains("## Part B. In Gebo.ai") && glpi.contains("## Part C.")
				&& glpi.contains("## Part D. Troubleshooting") && glpi.contains("## URL references"));
		assertTrue(glpi.contains("```\n# open a shell in the Gebo.ai container"), "the commands, a line each");

		final String keycloak = OssConfigurationArchitectGuides.read(guideOf("readAdminGuideKeycloakSingleSignOn"));
		assertTrue(keycloak.contains("## Part A. In Keycloak") && keycloak.contains("## Part B. In Gebo.ai"));
		assertTrue(keycloak.contains("**Setup**") && keycloak.contains("**Single signon, oauth2 authentication**"));
	}

	@Test
	public void theGuideOfAnMcpServerNamesTheFieldsAndTheButtonsOfItsConnectionForm() {
		final String mcp = OssConfigurationArchitectGuides.read(guideOf("readAdminGuideMcpServerConnection"));

		assertTrue(mcp.contains("## Part A. In the product") && mcp.contains("## Part B. In Gebo.ai")
				&& mcp.contains("## Part C.") && mcp.contains("## Part D. Troubleshooting")
				&& mcp.contains("## URL references"));
		assertTrue(mcp.contains("**Setup > AI Models, agents & interoperability > Configure MCP Servers**"),
				"the menu path that reaches the connections");
		for (String label : List.of("**Add MCP Server**", "**Transport Type**", "**Exporting Prefix**", "**Base URL**",
				"**MCP Endpoint path**", "**SSE Endpoint path**", "**Authentication Mode**",
				"**Identity credential (secret)**", "**API key header**", "**Check MCP Server connectivity**",
				"**Refresh MCP Server exports**", "**Security access settings**", "**Edit Permissions**",
				"**Not automounted**")) {
			assertTrue(mcp.contains(label), label + " as the form shows it");
		}
		assertTrue(mcp.contains("`https://registry.modelcontextprotocol.io`"), "where the servers are looked for");
	}

	@Test
	public void theGuideOfTheServerFoldersNamesItsScreensAndHowToAddFoldersLater() {
		final String folders = OssConfigurationArchitectGuides
				.read(guideOf("readAdminGuideSharedFilesystemsConnector"));

		assertTrue(folders.contains("## Part A. On the server") && folders.contains("## Part B. In Gebo.ai")
				&& folders.contains("## Part C.") && folders.contains("## Part D. Troubleshooting")
				&& folders.contains("## URL references"));
		for (String label : List.of("**Shared filesystems paths setup**", "**Add folder**", "**+Add data source**",
				"**+filesystem**", "**Selected files or folders**", "**Sync on files modifications**",
				"**Security access settings**", "**Publish!**")) {
			assertTrue(folders.contains(label), label + " as the screens show it");
		}
		assertTrue(folders.contains("**To add folders**: they cannot be added to a data source already saved."));
	}

	@Test
	public void theToolOfAGuideTakesNothingAndReturnsItsFullText() {
		for (ToolCallback tool : OssConfigurationArchitectGuides.declareTools()) {
			final Guide guide = guideOf(tool.getToolDefinition().name());
			assertFalse(tool.getToolDefinition().inputSchema().contains("section"), tool.getToolDefinition().inputSchema());
			assertEquals(OssConfigurationArchitectGuides.read(guide), tool.call("{}"),
					guide.toolName() + " returns the full text, as Markdown");
		}
	}

	@Test
	public void theUseCaseExamplesGiveThePracticalUseCasesWithTheirConfiguration() {
		final String useCases = OssConfigurationArchitectGuides.read(guideOf("readUseCaseExamplesGuide"));

		assertTrue(useCases.startsWith("# Gebo.ai use cases: practical examples"), useCases.substring(0, 80));
		final long examples = useCases.lines().filter(x -> x.matches("### \\d+\\. .+")).count();
		assertTrue(examples >= 10, "at least ten practical use cases: " + examples);
		assertEquals(examples, useCases.lines().filter(x -> x.startsWith("- Situation:")).count());
		assertEquals(examples, useCases.lines().filter(x -> x.startsWith("- Ask:")).count());
		assertEquals(examples, useCases.lines().filter(x -> x.startsWith("- Configuration, in order:")).count(),
				"each with how it is configured");
		assertEquals(examples, useCases.lines().filter(x -> x.startsWith("- People ask:")).count());
		assertFalse(useCases.contains("## What Gebo.ai is"), "what the software offers is in the prompt of the agent");
	}

	private static Guide guideOf(String toolName) {
		return OssConfigurationArchitectGuides.guides().stream().filter(x -> x.toolName().equals(toolName))
				.findFirst().orElseThrow();
	}

	@Test
	public void theTextsAreTheOnesOfAllTheGuides() {
		final java.util.List<String> texts = OssConfigurationArchitectGuides.texts();
		assertEquals(OssConfigurationArchitectGuides.guides().size(), texts.size());
		assertTrue(texts.stream()
				.anyMatch(text -> text.contains("https://id.atlassian.com/manage-profile/security/api-tokens")));
	}
}
