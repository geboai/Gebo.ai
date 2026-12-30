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
import ai.gebo.model.annotations.GAgentDraftable;

@Data
@Document
@EntityDescription(description = "A remote MCP (Model Context Protocol) server Gebo.ai connects to as a client, over HTTP, SSE or stdio")
public class MCPClientConfig extends GBaseObject implements IAclInheritingResource, IGObjectWithSecurity {
	// Base MCP Server url for example http://localhost:8081 .
	// Required for the HTTP based transports (STREAMABLE_HTTP / SSE_LEGACY); it is
	// not used by the STDIO transport, which spawns a local process instead, so it
	// is no longer globally @NotNull. Per-transport requirements are enforced by
	// McpClientManagementService.
	@GAgentDraftable(description = "The address of the MCP server without the path of its endpoint, as https://mcp.example.com,"
			+ " exactly as the administrator or the documentation of the server gives it: never made up. Leave it out"
			+ " when you were not told it")
	private String baseUrl;
	// Main endpoint relative url for example /mcp
	@GAgentDraftable(description = "With the transport STREAMABLE_HTTP: the path of the endpoint after the address, as /mcp."
			+ " Left out: /mcp")
	private String mcpEndpoint;
	// SSE Version
	@GAgentDraftable(description = "With the transport SSE_LEGACY: the path of the events endpoint after the address, as"
			+ " /sse. Left out: /sse")
	private String sseEndpoint;
	// Points to a secret like api key or oauth2 token
	// This can be null and points to a GeboSecret by IGGeboSecretService that can
	// be an API_KEY or other type of credentials
	private String secretCode;
	// API_KEY / STATIC_BEARER_TOKEN modes only: the header the server reads its key
	// from (for example X-API-Key), the bare key sent in it and no Authorization
	// header. Blank: the key goes as Authorization: Bearer <key>. The MCP
	// specification has no way for a server to declare it, so it is configured here.
	@GAgentDraftable(description = "With the authentication API_KEY: the header the server reads its key from, as X-API-Key,"
			+ " when its documentation names one. Left out: the key is sent as Authorization: Bearer")
	private String apiKeyHeaderName = null;
	// Points to an oauth2 domain client the actual user can be autenticated to
	// Points to a oauth2 configuration that can be reached with:
	// IGOauth2RuntimeConfigurationDao
	private String oauth2AuthenticatorCode = null;
	// IDENTITY_ASSERTION_GRANT mode only: the login configuration (an OAuth2
	// configuration of type AUTHENTICATION) whose single sign-on sessions reach the
	// server. The ID token of the person's session starts the flow; in this mode
	// oauth2AuthenticatorCode names the client registered at the server's
	// authorization server, when the server has one of its own. Left empty, the
	// identity provider of the login is the authorization server of the server too
	// and the client of the login configuration asks the access token.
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
	// IDENTITY_ASSERTION_GRANT mode only: whether the connection check found that
	// the server has an authorization server of its own, other than the identity
	// provider of the login configuration. The form then shows the client Gebo.ai
	// has at that authorization server (oauth2AuthenticatorCode). Null until the
	// connection is checked.
	private Boolean oauth2SeparateAuthorizationServer = null;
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
	@GAgentDraftable(description = "How the server is reached, one of the two the form offers: STREAMABLE_HTTP for a server"
			+ " answering on one HTTP endpoint (the current transport of MCP, usually on /mcp), SSE_LEGACY for one"
			+ " answering on Server-Sent Events (usually on /sse). The form opens on SSE_LEGACY")
	private MCPTransportType transportType;
	@NotNull
	@GAgentDraftable(description = "How Gebo.ai signs in to the server, one of the three the form offers: NONE for a"
			+ " server asking no credential, API_KEY for one asking a key or a token, which the administrator chooses"
			+ " or writes in the form, IDENTITY_ASSERTION_GRANT (Single sign-on of the person) for a server of the"
			+ " organization that takes each person's own identity from the single sign-on Gebo.ai logs people in with:"
			+ " the administrator then chooses in the form the login configuration, whose client reaches a server"
			+ " relying on the same identity provider, and only for a server with an authorization server of its own"
			+ " also the client registered there; the connection check shows what the server announces. The form"
			+ " opens on NONE")
	private McpAuthMode authMode;
	@NotNull
	@GAgentDraftable(description = "What is written before the name of each tool of this server where the agents choose"
			+ " their tools, as github- : short, and different for each server. The form proposes mcp-")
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
