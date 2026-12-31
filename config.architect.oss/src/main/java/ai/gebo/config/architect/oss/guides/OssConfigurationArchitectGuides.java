/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.guides;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.ai.tool.metadata.ToolMetadata;
import org.springframework.ai.util.json.schema.JsonSchemaGenerator;


/**
 * The guides the configuration architect reads through its tools: the practical examples
 * of use cases, and the administrator's guides of the content systems that can be
 * connected and of the single sign-on providers. What the software offers is no guide:
 * it is written in the prompt of the agent. Each guide is a Markdown text of the
 * classpath and has a tool of its own, with no parameter, which returns its full text.
 * <p>
 * The administrator's guides are the Word guides of docs/connection-guides and
 * docs/single-sign-on-guides, written as Markdown by
 * src/main/scripts/admin-guides-to-markdown.py: run it again when a guide changes.
 */
public final class OssConfigurationArchitectGuides {
	private static final Logger LOGGER = LoggerFactory.getLogger(OssConfigurationArchitectGuides.class);

	/** The classpath folder of the guides. */
	public static final String RESOURCES = "config-architect-oss-admin-guides/";

	/** The tool reading the practical examples of use cases. */
	public static final String USE_CASE_EXAMPLES_TOOL = "readUseCaseExamplesGuide";

	/** What the names of the tools reading an administrator's guide start with. */
	public static final String ADMIN_GUIDE_TOOL_PREFIX = "readAdminGuide";

	/** What the name of the tool reading the guide of a content system ends with. */
	public static final String CONNECTOR_TOOL_SUFFIX = "Connector";

	/** What the name of the tool reading the guide of a single sign-on provider ends with. */
	public static final String SINGLE_SIGN_ON_TOOL_SUFFIX = "SingleSignOn";

	private static final String USE_CASE_EXAMPLES_DESCRIPTION = "Reads the practical examples of use cases of Gebo.ai: "
			+ "situations of an organization to recognize (service technicians, customer support, IT help desk, "
			+ "onboarding, engineering, software development, quality, sales, projects, research, human resources, "
			+ "production, private AI chat, agents), each with who it serves, what to ask about it, its "
			+ "configuration steps in order and what people then ask. Read it before proposing use cases.";

	/** The tool reading the administrator's guide of the connection to an external MCP server. */
	public static final String MCP_SERVER_CONNECTION_TOOL = ADMIN_GUIDE_TOOL_PREFIX + "McpServerConnection";

	private static final String MCP_SERVER_CONNECTION_DESCRIPTION = "Reads the administrator's guide to connect an "
			+ "external MCP (Model Context Protocol) server to Gebo.ai, so that the agents and the chatbots get its "
			+ "tools, step by step: what an MCP server gives beside a content system, choosing a server and checking "
			+ "who publishes it, getting its key from the product, the connection form field by field (transport, "
			+ "address and endpoint, authentication, the secret holding the key, the header of the key, the prefix of "
			+ "the tools), checking the connection and reading its tools, who may use them, giving them to the "
			+ "agents, and troubleshooting. Read it before guiding the administrator to connect an MCP server or to "
			+ "solve a problem with one.";

	/** The tool reading the administrator's guide of the folders of the server. */
	public static final String SHARED_FILESYSTEMS_TOOL = ADMIN_GUIDE_TOOL_PREFIX + "SharedFilesystems"
			+ CONNECTOR_TOOL_SUFFIX;

	private static final String SHARED_FILESYSTEMS_DESCRIPTION = "Reads the administrator's guide to index the folders "
			+ "and files the Gebo.ai server reaches (company shared filesystems, file server, network share, a folder "
			+ "mounted in the container), step by step: making a folder reachable by the server, also with Docker, "
			+ "opening it to the data sources, adding a filesystem data source to a knowledge base and publishing it, "
			+ "following the changes of the files, adding folders later, and troubleshooting. Read it before guiding "
			+ "the administrator to index folders of the server, to change what is indexed of them or to solve a "
			+ "problem with them.";

	/** A guide: the tool that reads it, its text in the classpath, what the model is told of it. */
	public record Guide(String toolName, String resource, String description) {
	}

	/** The tools reading a guide take nothing: the guide is the one of the tool. */
	public record NoParameters() {
	}

	private static final List<Guide> GUIDES = List.of(
			new Guide(USE_CASE_EXAMPLES_TOOL, RESOURCES + "use-case-examples.md", USE_CASE_EXAMPLES_DESCRIPTION),
			new Guide(MCP_SERVER_CONNECTION_TOOL, RESOURCES + "mcp-server-connection.md",
					MCP_SERVER_CONNECTION_DESCRIPTION),
			new Guide(SHARED_FILESYSTEMS_TOOL, RESOURCES + "connection/shared-filesystems.md",
					SHARED_FILESYSTEMS_DESCRIPTION),
			connector("SharePoint", "sharepoint", "Microsoft SharePoint Online"),
			connector("OneDrive", "onedrive", "Microsoft OneDrive for Business"),
			connector("Jira", "jira", "Atlassian Jira Cloud"),
			connector("Confluence", "confluence", "Atlassian Confluence (Cloud and Data Center)"),
			connector("GoogleDrive", "google-drive", "Google Drive (Workspace shared drives)"),
			connector("AwsS3", "aws-s3", "Amazon S3 and S3-compatible buckets"),
			connector("WebDav", "webdav",
					"a WebDAV server (Nextcloud, ownCloud, OpenCloud, Pydio Cells, Seafile, ONLYOFFICE Workspace, Synology...)"),
			connector("GitHub", "github", "GitHub and GitHub Enterprise Server"),
			connector("GitRepositories", "git-repositories",
					"Git repositories (GitLab, Bitbucket, Azure DevOps, Gitea/Forgejo and other Git servers)"),
			connector("Redmine", "redmine", "Redmine"), connector("OpenProject", "openproject", "OpenProject"),
			connector("Glpi", "glpi", "GLPI"), connector("Zammad", "zammad", "Zammad"),
			singleSignOn("Keycloak", "keycloak", "Keycloak"), singleSignOn("Google", "google", "Google"),
			singleSignOn("Microsoft", "microsoft",
					"Microsoft Entra ID (Microsoft accounts and Microsoft Entra ID multitenant)"),
			singleSignOn("AwsCognito", "aws-cognito", "Amazon Cognito"),
			singleSignOn("AwsIamIdentityCenter", "aws-iam-identity-center",
					"AWS IAM Identity Center (through Amazon Cognito)"),
			singleSignOn("GenericOidc", "generic-oidc",
					"any standard OAuth2 / OpenID Connect provider through the generic one (for example Okta, Auth0)"));

	private static final Map<String, String> TEXTS = new ConcurrentHashMap<>();

	private OssConfigurationArchitectGuides() {
	}

	private static Guide connector(String product, String file, String system) {
		return new Guide(ADMIN_GUIDE_TOOL_PREFIX + product + CONNECTOR_TOOL_SUFFIX,
				RESOURCES + "connection/" + file + ".md",
				"Reads the administrator's guide to connect " + system + " to Gebo.ai, step by step: what to do in the "
						+ "external system (the exact addresses and menu paths, the account, the key, token or "
						+ "secret Gebo.ai needs), adding the system in the Setup of Gebo.ai with the connection test, "
						+ "adding a data source to a knowledge base and publishing it, troubleshooting, and the list "
						+ "of every address of the external system. Read it before guiding the administrator to "
						+ "connect this system or to solve a problem with it.");
	}

	private static Guide singleSignOn(String provider, String file, String system) {
		return new Guide(ADMIN_GUIDE_TOOL_PREFIX + provider + SINGLE_SIGN_ON_TOOL_SUFFIX,
				RESOURCES + "single-sign-on/" + file + ".md",
				"Reads the administrator's guide to configure the single sign-on of Gebo.ai with " + system
						+ ", step by step: creating the client at the provider (the exact console addresses, every "
						+ "setting, the client secret), the login configuration in Gebo.ai field by field, "
						+ "registering the redirect address, inviting the users and testing the login, "
						+ "troubleshooting, and the list of every address of the provider. Read it before guiding "
						+ "the administrator to configure this single sign-on or to solve a problem with it.");
	}

	/** The guides, the software capabilities first. */
	public static List<Guide> guides() {
		return GUIDES;
	}

	/** The tools reading the guides, one each, in the order of {@link #guides()}. */
	public static List<ToolCallback> declareTools() {
		final List<ToolCallback> tools = new ArrayList<>();
		for (Guide guide : GUIDES) {
			final ToolDefinition definition = ToolDefinition.builder().name(guide.toolName())
					.description(guide.description()).inputSchema(JsonSchemaGenerator.generateForType(NoParameters.class))
					.build();
			// the full text, as Markdown: the default conversion would quote it as a JSON string
			tools.add(new FunctionToolCallback<NoParameters, String>(definition, ToolMetadata.builder().build(),
					NoParameters.class, (none, context) -> read(guide),
					(result, type) -> result != null ? result.toString() : ""));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Declared " + tools.size() + " tool(s) reading the guides of the configuration architect");
		}
		return tools;
	}

	/** The full texts of all the guides, in the order of {@link #guides()}. */
	public static List<String> texts() {
		return GUIDES.stream().map(OssConfigurationArchitectGuides::textOf).toList();
	}

	private static String textOf(Guide guide) {
		return TEXTS.computeIfAbsent(guide.resource(), OssConfigurationArchitectGuides::load);
	}

	/** The full text of a guide, read once from the classpath. */
	public static String read(Guide guide) {
		final String text = textOf(guide);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The tool " + guide.toolName() + " returns the guide " + guide.resource() + ": "
					+ text.length() + " char(s)");
		}
		return text;
	}

	private static String load(String resource) {
		try (InputStream stream = OssConfigurationArchitectGuides.class.getClassLoader().getResourceAsStream(resource)) {
			if (stream == null) {
				throw new IllegalStateException("The guide is not in the classpath: " + resource);
			}
			return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			throw new IllegalStateException("The guide cannot be read: " + resource, e);
		}
	}
}
