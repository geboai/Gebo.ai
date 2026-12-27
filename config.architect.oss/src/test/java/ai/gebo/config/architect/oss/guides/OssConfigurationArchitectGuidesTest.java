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

		assertEquals(1 + CONNECTORS.size() + SINGLE_SIGN_ONS.size(), guides.size());
		assertEquals(guides.size(), new HashSet<>(names).size(), "a tool each");
		assertEquals("readSoftwareCapabilitiesGuide", names.get(0));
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
	public void theToolOfAGuideTakesNothingAndReturnsItsFullText() {
		for (ToolCallback tool : OssConfigurationArchitectGuides.declareTools()) {
			final Guide guide = guideOf(tool.getToolDefinition().name());
			assertFalse(tool.getToolDefinition().inputSchema().contains("section"), tool.getToolDefinition().inputSchema());
			assertEquals(OssConfigurationArchitectGuides.read(guide), tool.call("{}"),
					guide.toolName() + " returns the full text, as Markdown");
		}
	}

	@Test
	public void theSoftwareCapabilitiesGiveThePracticalUseCasesWithTheirConfiguration() {
		final Guide capabilities = guideOf("readSoftwareCapabilitiesGuide");
		final String text = OssConfigurationArchitectGuides.read(capabilities);

		assertTrue(text.startsWith("# Gebo.ai software capabilities"), text.substring(0, 80));
		assertTrue(text.contains("Enterprise integrations") && text.contains("GLPI connection guide"));
		final String useCases = text.substring(text.indexOf("## Use cases: practical examples"));
		final long examples = useCases.lines().filter(x -> x.matches("### \\d+\\. .+")).count();
		assertTrue(examples >= 10, "at least ten practical use cases: " + examples);
		assertEquals(examples, useCases.lines().filter(x -> x.startsWith("- Situation:")).count());
		assertEquals(examples, useCases.lines().filter(x -> x.startsWith("- Ask:")).count());
		assertEquals(examples, useCases.lines().filter(x -> x.startsWith("- Configuration, in order:")).count(),
				"each with how it is configured");
		assertEquals(examples, useCases.lines().filter(x -> x.startsWith("- People ask:")).count());
		assertTrue(text.contains("## How a use case is configured") && text.contains("**publish** each data source"));
	}

	private static Guide guideOf(String toolName) {
		return OssConfigurationArchitectGuides.guides().stream().filter(x -> x.toolName().equals(toolName))
				.findFirst().orElseThrow();
	}
}
