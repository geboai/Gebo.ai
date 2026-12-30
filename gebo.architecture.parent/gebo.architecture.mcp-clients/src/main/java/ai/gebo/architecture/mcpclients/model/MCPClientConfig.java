package ai.gebo.architecture.mcpclients.model;

import ai.gebo.acl.IAclInheritingResource;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Map;

import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.model.IGObjectWithSecurity;
import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@Document
@EntityDescription(description = "A remote MCP (Model Context Protocol) server Gebo.ai connects to as a client, over HTTP, SSE or stdio")
public class MCPClientConfig extends GBaseObject implements IAclInheritingResource, IGObjectWithSecurity {
	// Base MCP Server url for example http://localhost:8081 .
	// Required for the HTTP based transports (STREAMABLE_HTTP / SSE_LEGACY); it is
	// not used by the STDIO transport, which spawns a local process instead, so it
	// is no longer globally @NotNull. Per-transport requirements are enforced by
	// McpClientManagementService.
	private String baseUrl;
	// Main endpoint relative url for example /mcp
	private String mcpEndpoint;
	// SSE Version
	private String sseEndpoint;
	// Points to a secret like api key or oauth2 token
	// This can be null and points to a GeboSecret by IGGeboSecretService that can
	// be an API_KEY or other type of credentials
	private String secretCode;
	// API_KEY / STATIC_BEARER_TOKEN modes only: the header the server reads its key
	// from (for example X-API-Key), the bare key sent in it and no Authorization
	// header. Blank: the key goes as Authorization: Bearer <key>. The MCP
	// specification has no way for a server to declare it, so it is configured here.
	private String apiKeyHeaderName = null;
	// Points to an oauth2 domain client the actual user can be autenticated to
	// Points to a oauth2 configuration that can be reached with:
	// IGOauth2RuntimeConfigurationDao
	private String oauth2AuthenticatorCode = null;
	// IDENTITY_ASSERTION_GRANT mode only: the login configuration (an OAuth2
	// configuration of type AUTHENTICATION) whose single sign-on sessions reach the
	// server. The ID token of the person's session starts the flow; in this mode
	// oauth2AuthenticatorCode names the client registered at the server's
	// authorization server.
	private String oauth2LoginConfigurationCode = null;
	// IDENTITY_ASSERTION_GRANT mode only: the scopes asked, space separated. Left
	// empty, the connection check fills it with the scopes the server names.
	private String oauth2Scopes = null;
	// IDENTITY_ASSERTION_GRANT mode only: the issuer of the server's authorization
	// server, found by the connection check and stored: the grants are addressed to
	// it.
	private String oauth2AuthorizationServer = null;
	// IDENTITY_ASSERTION_GRANT mode only: the resource identifier of the server,
	// found by the connection check and stored.
	private String oauth2Resource = null;
	// STDIO transport only: the executable/command to spawn the local MCP server
	// process (for example "npx" or an absolute path to a binary).
	private String stdioCommand = null;
	// STDIO transport only: arguments passed to the stdioCommand.
	private List<String> stdioArgs = null;
	// STDIO transport only: extra environment variables for the spawned process.
	private Map<String, String> stdioEnvironment = null;
	// How long, in seconds, a request to this server waits for its answer (the call
	// of a tool, the reading of a resource). Not set: the time of the installation,
	// ai.gebo.mcp.clients.request-timeout-seconds.
	@Min(1)
	private Integer requestTimeoutSeconds = null;

	@NotNull
	private MCPTransportType transportType;
	@NotNull
	private McpAuthMode authMode;
	@NotNull
	private String exportingPrefix = null;
	// List of group IDs or names that have access to this project.
	private List<String> accessibleGroups = null;

	// List of user IDs or usernames that have access to this project.
	private List<String> accessibleUsers = null;

	// Indicates whether the project is accessible to all users.
	private Boolean accessibleToAll = null;

	private List<Integer> aclAliases = null;
	/** Whether the ACL was taken from the parent and follows it; null or false: its own. */
	private Boolean aclInherited = null;
	private List<MCPTool> tools = null;
	private List<MCPResource> resources = null;
	private List<MCPPrompt> prompts = null;

	@Override
	public String owner() {

		return getUserCreated();
	}
}
