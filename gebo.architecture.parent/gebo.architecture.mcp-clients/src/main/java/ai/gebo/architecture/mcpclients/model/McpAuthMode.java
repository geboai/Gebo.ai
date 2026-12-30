package ai.gebo.architecture.mcpclients.model;

public enum McpAuthMode {
	NONE, API_KEY, STATIC_BEARER_TOKEN, OAUTH2_CLIENT_CREDENTIALS, OAUTH2_AUTHORIZATION_CODE_PER_USER, USER_TOKEN_RELAY,
	TOKEN_EXCHANGE,
	/**
	 * The single sign-on of the person: an access token of the server's own
	 * authorization server, obtained in the name of the person from their single
	 * sign-on session with an identity assertion authorization grant (the MCP
	 * extension "enterprise-managed authorization").
	 */
	IDENTITY_ASSERTION_GRANT
}
