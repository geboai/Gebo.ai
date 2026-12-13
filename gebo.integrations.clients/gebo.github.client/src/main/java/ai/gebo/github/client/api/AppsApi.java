package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.Authorization;
import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.ClientIdGrantBody;
import ai.gebo.github.client.model.ClientIdTokenBody;
import ai.gebo.github.client.model.ClientIdTokenBody1;
import ai.gebo.github.client.model.ClientIdTokenBody2;
import java.util.Date;
import ai.gebo.github.client.model.HookConfigBody;
import ai.gebo.github.client.model.HookDelivery;
import ai.gebo.github.client.model.HookDeliveryItem;
import ai.gebo.github.client.model.InlineResponse200;
import ai.gebo.github.client.model.InlineResponse20029;
import ai.gebo.github.client.model.InlineResponse20053;
import ai.gebo.github.client.model.InlineResponse201;
import ai.gebo.github.client.model.Installation;
import ai.gebo.github.client.model.InstallationIdAccessTokensBody;
import ai.gebo.github.client.model.InstallationToken;
import ai.gebo.github.client.model.Integration;
import ai.gebo.github.client.model.IntegrationInstallationRequest;
import ai.gebo.github.client.model.MarketplaceListingPlan;
import ai.gebo.github.client.model.MarketplacePurchase;
import ai.gebo.github.client.model.TokenScopedBody;
import ai.gebo.github.client.model.UserMarketplacePurchase;
import ai.gebo.github.client.model.ValidationError;
import ai.gebo.github.client.model.ValidationErrorSimple;
import ai.gebo.github.client.model.WebhookConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@javax.annotation.Generated(value = "io.swagger.codegen.v3.generators.java.JavaClientCodegen", date = "2026-12-13T11:41:05.937728600+01:00[Europe/Rome]")

public class AppsApi {
    private ApiClient apiClient;

     public AppsApi() {
        this(new ApiClient());
    }
    public AppsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Add a repository to an app installation
     * Add a single repository to an installation. The authenticated user must have admin access to the repository.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#add-a-repository-to-an-app-installation">Add a repository to an app installation Documentation</a>
     */
    public void appsAddRepoToInstallationForAuthenticatedUser(Integer installationId, Integer repositoryId) throws RestClientException {
        appsAddRepoToInstallationForAuthenticatedUserWithHttpInfo(installationId, repositoryId);
    }

    /**
     * Add a repository to an app installation
     * Add a single repository to an installation. The authenticated user must have admin access to the repository.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#add-a-repository-to-an-app-installation">Add a repository to an app installation Documentation</a>
     */
    public ResponseEntity<Void> appsAddRepoToInstallationForAuthenticatedUserWithHttpInfo(Integer installationId, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'installationId' is set
        if (installationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'installationId' when calling appsAddRepoToInstallationForAuthenticatedUser");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling appsAddRepoToInstallationForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("installation_id", installationId);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/installations/{installation_id}/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Check a token
     * OAuth applications and GitHub applications with OAuth authorizations can use this API method for checking OAuth token validity without exceeding the normal rate limits for failed login attempts. Authentication works differently with this particular endpoint. Invalid tokens will return &#x60;404 NOT FOUND&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @return Authorization
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/oauth-applications#check-a-token">Check a token Documentation</a>
     */
    public Authorization appsCheckToken(ClientIdTokenBody body, String clientId) throws RestClientException {
        return appsCheckTokenWithHttpInfo(body, clientId).getBody();
    }

    /**
     * Check a token
     * OAuth applications and GitHub applications with OAuth authorizations can use this API method for checking OAuth token validity without exceeding the normal rate limits for failed login attempts. Authentication works differently with this particular endpoint. Invalid tokens will return &#x60;404 NOT FOUND&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @return ResponseEntity&lt;Authorization&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/oauth-applications#check-a-token">Check a token Documentation</a>
     */
    public ResponseEntity<Authorization> appsCheckTokenWithHttpInfo(ClientIdTokenBody body, String clientId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling appsCheckToken");
        }
        // verify the required parameter 'clientId' is set
        if (clientId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'clientId' when calling appsCheckToken");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("client_id", clientId);
        String localVarPath = UriComponentsBuilder.fromPath("/applications/{client_id}/token").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Authorization> returnType = new ParameterizedTypeReference<Authorization>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a GitHub App from a manifest
     * Use this endpoint to complete the handshake necessary when implementing the [GitHub App Manifest flow](https://docs.github.com/apps/building-github-apps/creating-github-apps-from-a-manifest/). When you create a GitHub App with the manifest flow, you receive a temporary &#x60;code&#x60; used to retrieve the GitHub App&#x27;s &#x60;id&#x60;, &#x60;pem&#x60; (private key), and &#x60;webhook_secret&#x60;.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param code  (required)
     * @return InlineResponse201
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#create-a-github-app-from-a-manifest">Create a GitHub App from a manifest Documentation</a>
     */
    public InlineResponse201 appsCreateFromManifest(String code) throws RestClientException {
        return appsCreateFromManifestWithHttpInfo(code).getBody();
    }

    /**
     * Create a GitHub App from a manifest
     * Use this endpoint to complete the handshake necessary when implementing the [GitHub App Manifest flow](https://docs.github.com/apps/building-github-apps/creating-github-apps-from-a-manifest/). When you create a GitHub App with the manifest flow, you receive a temporary &#x60;code&#x60; used to retrieve the GitHub App&#x27;s &#x60;id&#x60;, &#x60;pem&#x60; (private key), and &#x60;webhook_secret&#x60;.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param code  (required)
     * @return ResponseEntity&lt;InlineResponse201&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#create-a-github-app-from-a-manifest">Create a GitHub App from a manifest Documentation</a>
     */
    public ResponseEntity<InlineResponse201> appsCreateFromManifestWithHttpInfo(String code) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'code' is set
        if (code == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'code' when calling appsCreateFromManifest");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("code", code);
        String localVarPath = UriComponentsBuilder.fromPath("/app-manifests/{code}/conversions").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse201> returnType = new ParameterizedTypeReference<InlineResponse201>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an installation access token for an app
     * Creates an installation access token that enables a GitHub App to make authenticated API requests for the app&#x27;s installation on an organization or individual account. Installation tokens expire one hour from the time you create them. Using an expired token produces a status code of &#x60;401 - Unauthorized&#x60;, and requires creating a new installation token. By default the installation token has access to all repositories that the installation can access.  &gt; [!NOTE] &gt; Starting April 27, 2026, GitHub began a staged rollout of a stateless format (&#x60;ghs_APPID_JWT&#x60;) to all newly minted GitHub App installation tokens, making them more performant and improving the reliability of our API surface. If your application expects or relies on installation tokens being exactly 40 characters long, it may not handle this new token format correctly. You can now validate your apps and workflows using a temporary request header that lets you enable the token format on demand. For more information about the temporary header, see [the GitHub blog](https://github.blog/changelog/2026-05-15-github-app-installation-tokens-per-request-override-header).  Optionally, you can use the &#x60;repositories&#x60; or &#x60;repository_ids&#x60; body parameters to specify individual repositories that the installation access token can access. If you don&#x27;t use &#x60;repositories&#x60; or &#x60;repository_ids&#x60; to grant access to specific repositories, the installation access token will have access to all repositories that the installation was granted access to. The installation access token cannot be granted access to repositories that the installation was not granted access to. Up to 500 repositories can be listed in this manner.  Optionally, use the &#x60;permissions&#x60; body parameter to specify the permissions that the installation access token should have. If &#x60;permissions&#x60; is not specified, the installation access token will have all of the permissions that were granted to the app. The installation access token cannot be granted permissions that the app was not granted.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param installationId The unique identifier of the installation. (required)
     * @param body  (optional)
     * @return InstallationToken
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#create-an-installation-access-token-for-an-app">Create an installation access token for an app Documentation</a>
     */
    public InstallationToken appsCreateInstallationAccessToken(Integer installationId, InstallationIdAccessTokensBody body) throws RestClientException {
        return appsCreateInstallationAccessTokenWithHttpInfo(installationId, body).getBody();
    }

    /**
     * Create an installation access token for an app
     * Creates an installation access token that enables a GitHub App to make authenticated API requests for the app&#x27;s installation on an organization or individual account. Installation tokens expire one hour from the time you create them. Using an expired token produces a status code of &#x60;401 - Unauthorized&#x60;, and requires creating a new installation token. By default the installation token has access to all repositories that the installation can access.  &gt; [!NOTE] &gt; Starting April 27, 2026, GitHub began a staged rollout of a stateless format (&#x60;ghs_APPID_JWT&#x60;) to all newly minted GitHub App installation tokens, making them more performant and improving the reliability of our API surface. If your application expects or relies on installation tokens being exactly 40 characters long, it may not handle this new token format correctly. You can now validate your apps and workflows using a temporary request header that lets you enable the token format on demand. For more information about the temporary header, see [the GitHub blog](https://github.blog/changelog/2026-05-15-github-app-installation-tokens-per-request-override-header).  Optionally, you can use the &#x60;repositories&#x60; or &#x60;repository_ids&#x60; body parameters to specify individual repositories that the installation access token can access. If you don&#x27;t use &#x60;repositories&#x60; or &#x60;repository_ids&#x60; to grant access to specific repositories, the installation access token will have access to all repositories that the installation was granted access to. The installation access token cannot be granted access to repositories that the installation was not granted access to. Up to 500 repositories can be listed in this manner.  Optionally, use the &#x60;permissions&#x60; body parameter to specify the permissions that the installation access token should have. If &#x60;permissions&#x60; is not specified, the installation access token will have all of the permissions that were granted to the app. The installation access token cannot be granted permissions that the app was not granted.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param installationId The unique identifier of the installation. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;InstallationToken&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#create-an-installation-access-token-for-an-app">Create an installation access token for an app Documentation</a>
     */
    public ResponseEntity<InstallationToken> appsCreateInstallationAccessTokenWithHttpInfo(Integer installationId, InstallationIdAccessTokensBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'installationId' is set
        if (installationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'installationId' when calling appsCreateInstallationAccessToken");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("installation_id", installationId);
        String localVarPath = UriComponentsBuilder.fromPath("/app/installations/{installation_id}/access_tokens").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InstallationToken> returnType = new ParameterizedTypeReference<InstallationToken>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete an app authorization
     * OAuth and GitHub application owners can revoke a grant for their application and a specific user. You must provide a valid OAuth &#x60;access_token&#x60; as an input parameter and the grant for the token&#x27;s owner will be deleted. Deleting an application&#x27;s grant will also delete all OAuth tokens associated with the application for the user. Once deleted, the application will have no access to the user&#x27;s account and will no longer be listed on [the application authorizations settings screen within GitHub](https://github.com/settings/applications#authorized).
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/oauth-applications#delete-an-app-authorization">Delete an app authorization Documentation</a>
     */
    public void appsDeleteAuthorization(ClientIdGrantBody body, String clientId) throws RestClientException {
        appsDeleteAuthorizationWithHttpInfo(body, clientId);
    }

    /**
     * Delete an app authorization
     * OAuth and GitHub application owners can revoke a grant for their application and a specific user. You must provide a valid OAuth &#x60;access_token&#x60; as an input parameter and the grant for the token&#x27;s owner will be deleted. Deleting an application&#x27;s grant will also delete all OAuth tokens associated with the application for the user. Once deleted, the application will have no access to the user&#x27;s account and will no longer be listed on [the application authorizations settings screen within GitHub](https://github.com/settings/applications#authorized).
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/oauth-applications#delete-an-app-authorization">Delete an app authorization Documentation</a>
     */
    public ResponseEntity<Void> appsDeleteAuthorizationWithHttpInfo(ClientIdGrantBody body, String clientId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling appsDeleteAuthorization");
        }
        // verify the required parameter 'clientId' is set
        if (clientId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'clientId' when calling appsDeleteAuthorization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("client_id", clientId);
        String localVarPath = UriComponentsBuilder.fromPath("/applications/{client_id}/grant").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete an installation for the authenticated app
     * Uninstalls a GitHub App on a user, organization, or enterprise account. If you prefer to temporarily suspend an app&#x27;s access to your account&#x27;s resources, then we recommend the \&quot;[Suspend an app installation](https://docs.github.com/rest/apps/apps#suspend-an-app-installation)\&quot; endpoint.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#delete-an-installation-for-the-authenticated-app">Delete an installation for the authenticated app Documentation</a>
     */
    public void appsDeleteInstallation(Integer installationId) throws RestClientException {
        appsDeleteInstallationWithHttpInfo(installationId);
    }

    /**
     * Delete an installation for the authenticated app
     * Uninstalls a GitHub App on a user, organization, or enterprise account. If you prefer to temporarily suspend an app&#x27;s access to your account&#x27;s resources, then we recommend the \&quot;[Suspend an app installation](https://docs.github.com/rest/apps/apps#suspend-an-app-installation)\&quot; endpoint.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#delete-an-installation-for-the-authenticated-app">Delete an installation for the authenticated app Documentation</a>
     */
    public ResponseEntity<Void> appsDeleteInstallationWithHttpInfo(Integer installationId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'installationId' is set
        if (installationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'installationId' when calling appsDeleteInstallation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("installation_id", installationId);
        String localVarPath = UriComponentsBuilder.fromPath("/app/installations/{installation_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete an app token
     * OAuth  or GitHub application owners can revoke a single token for an OAuth application or a GitHub application with an OAuth authorization.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/oauth-applications#delete-an-app-token">Delete an app token Documentation</a>
     */
    public void appsDeleteToken(ClientIdTokenBody1 body, String clientId) throws RestClientException {
        appsDeleteTokenWithHttpInfo(body, clientId);
    }

    /**
     * Delete an app token
     * OAuth  or GitHub application owners can revoke a single token for an OAuth application or a GitHub application with an OAuth authorization.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/oauth-applications#delete-an-app-token">Delete an app token Documentation</a>
     */
    public ResponseEntity<Void> appsDeleteTokenWithHttpInfo(ClientIdTokenBody1 body, String clientId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling appsDeleteToken");
        }
        // verify the required parameter 'clientId' is set
        if (clientId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'clientId' when calling appsDeleteToken");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("client_id", clientId);
        String localVarPath = UriComponentsBuilder.fromPath("/applications/{client_id}/token").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get the authenticated app
     * Returns the GitHub App associated with the authentication credentials used. To see how many app installations are associated with this GitHub App, see the &#x60;installations_count&#x60; in the response. For more details about your app&#x27;s installations, see the \&quot;[List installations for the authenticated app](https://docs.github.com/rest/apps/apps#list-installations-for-the-authenticated-app)\&quot; endpoint.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @return Integration
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-the-authenticated-app">Get the authenticated app Documentation</a>
     */
    public Integration appsGetAuthenticated() throws RestClientException {
        return appsGetAuthenticatedWithHttpInfo().getBody();
    }

    /**
     * Get the authenticated app
     * Returns the GitHub App associated with the authentication credentials used. To see how many app installations are associated with this GitHub App, see the &#x60;installations_count&#x60; in the response. For more details about your app&#x27;s installations, see the \&quot;[List installations for the authenticated app](https://docs.github.com/rest/apps/apps#list-installations-for-the-authenticated-app)\&quot; endpoint.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @return ResponseEntity&lt;Integration&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-the-authenticated-app">Get the authenticated app Documentation</a>
     */
    public ResponseEntity<Integration> appsGetAuthenticatedWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/app").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Integration> returnType = new ParameterizedTypeReference<Integration>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an app
     * &gt; [!NOTE] &gt; The &#x60;:app_slug&#x60; is just the URL-friendly name of your GitHub App. You can find this on the settings page for your GitHub App (e.g., &#x60;https://github.com/settings/apps/:app_slug&#x60;).
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param appSlug  (required)
     * @return Integration
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-an-app">Get an app Documentation</a>
     */
    public Integration appsGetBySlug(String appSlug) throws RestClientException {
        return appsGetBySlugWithHttpInfo(appSlug).getBody();
    }

    /**
     * Get an app
     * &gt; [!NOTE] &gt; The &#x60;:app_slug&#x60; is just the URL-friendly name of your GitHub App. You can find this on the settings page for your GitHub App (e.g., &#x60;https://github.com/settings/apps/:app_slug&#x60;).
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param appSlug  (required)
     * @return ResponseEntity&lt;Integration&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-an-app">Get an app Documentation</a>
     */
    public ResponseEntity<Integration> appsGetBySlugWithHttpInfo(String appSlug) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'appSlug' is set
        if (appSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'appSlug' when calling appsGetBySlug");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("app_slug", appSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/apps/{app_slug}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Integration> returnType = new ParameterizedTypeReference<Integration>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an installation for the authenticated app
     * Enables an authenticated GitHub App to find an installation&#x27;s information using the installation id.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @return Installation
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-an-installation-for-the-authenticated-app">Get an installation for the authenticated app Documentation</a>
     */
    public Installation appsGetInstallation(Integer installationId) throws RestClientException {
        return appsGetInstallationWithHttpInfo(installationId).getBody();
    }

    /**
     * Get an installation for the authenticated app
     * Enables an authenticated GitHub App to find an installation&#x27;s information using the installation id.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @return ResponseEntity&lt;Installation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-an-installation-for-the-authenticated-app">Get an installation for the authenticated app Documentation</a>
     */
    public ResponseEntity<Installation> appsGetInstallationWithHttpInfo(Integer installationId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'installationId' is set
        if (installationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'installationId' when calling appsGetInstallation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("installation_id", installationId);
        String localVarPath = UriComponentsBuilder.fromPath("/app/installations/{installation_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Installation> returnType = new ParameterizedTypeReference<Installation>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization installation for the authenticated app
     * Enables an authenticated GitHub App to find the organization&#x27;s installation information.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return Installation
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-an-organization-installation-for-the-authenticated-app">Get an organization installation for the authenticated app Documentation</a>
     */
    public Installation appsGetOrgInstallation(String org) throws RestClientException {
        return appsGetOrgInstallationWithHttpInfo(org).getBody();
    }

    /**
     * Get an organization installation for the authenticated app
     * Enables an authenticated GitHub App to find the organization&#x27;s installation information.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Installation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-an-organization-installation-for-the-authenticated-app">Get an organization installation for the authenticated app Documentation</a>
     */
    public ResponseEntity<Installation> appsGetOrgInstallationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling appsGetOrgInstallation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/installation").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Installation> returnType = new ParameterizedTypeReference<Installation>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a repository installation for the authenticated app
     * Enables an authenticated GitHub App to find the repository&#x27;s installation information. The installation&#x27;s account type will be either an organization or a user account, depending which account the repository belongs to.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return Installation
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-a-repository-installation-for-the-authenticated-app">Get a repository installation for the authenticated app Documentation</a>
     */
    public Installation appsGetRepoInstallation(String owner, String repo) throws RestClientException {
        return appsGetRepoInstallationWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get a repository installation for the authenticated app
     * Enables an authenticated GitHub App to find the repository&#x27;s installation information. The installation&#x27;s account type will be either an organization or a user account, depending which account the repository belongs to.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Installation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-a-repository-installation-for-the-authenticated-app">Get a repository installation for the authenticated app Documentation</a>
     */
    public ResponseEntity<Installation> appsGetRepoInstallationWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling appsGetRepoInstallation");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling appsGetRepoInstallation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/installation").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Installation> returnType = new ParameterizedTypeReference<Installation>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a subscription plan for an account
     * Shows whether the user or organization account actively subscribes to a plan listed by the authenticated GitHub App. When someone submits a plan change that won&#x27;t be processed until the end of their billing cycle, you will also see the upcoming pending change.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Not Found when the account has not purchased the listing
     * <p><b>401</b> - Requires authentication
     * @param accountId account_id parameter (required)
     * @return MarketplacePurchase
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#get-a-subscription-plan-for-an-account">Get a subscription plan for an account Documentation</a>
     */
    public MarketplacePurchase appsGetSubscriptionPlanForAccount(Integer accountId) throws RestClientException {
        return appsGetSubscriptionPlanForAccountWithHttpInfo(accountId).getBody();
    }

    /**
     * Get a subscription plan for an account
     * Shows whether the user or organization account actively subscribes to a plan listed by the authenticated GitHub App. When someone submits a plan change that won&#x27;t be processed until the end of their billing cycle, you will also see the upcoming pending change.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Not Found when the account has not purchased the listing
     * <p><b>401</b> - Requires authentication
     * @param accountId account_id parameter (required)
     * @return ResponseEntity&lt;MarketplacePurchase&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#get-a-subscription-plan-for-an-account">Get a subscription plan for an account Documentation</a>
     */
    public ResponseEntity<MarketplacePurchase> appsGetSubscriptionPlanForAccountWithHttpInfo(Integer accountId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'accountId' is set
        if (accountId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'accountId' when calling appsGetSubscriptionPlanForAccount");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("account_id", accountId);
        String localVarPath = UriComponentsBuilder.fromPath("/marketplace_listing/accounts/{account_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<MarketplacePurchase> returnType = new ParameterizedTypeReference<MarketplacePurchase>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a subscription plan for an account (stubbed)
     * Shows whether the user or organization account actively subscribes to a plan listed by the authenticated GitHub App. When someone submits a plan change that won&#x27;t be processed until the end of their billing cycle, you will also see the upcoming pending change.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Not Found when the account has not purchased the listing
     * <p><b>401</b> - Requires authentication
     * @param accountId account_id parameter (required)
     * @return MarketplacePurchase
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#get-a-subscription-plan-for-an-account-stubbed">Get a subscription plan for an account (stubbed) Documentation</a>
     */
    public MarketplacePurchase appsGetSubscriptionPlanForAccountStubbed(Integer accountId) throws RestClientException {
        return appsGetSubscriptionPlanForAccountStubbedWithHttpInfo(accountId).getBody();
    }

    /**
     * Get a subscription plan for an account (stubbed)
     * Shows whether the user or organization account actively subscribes to a plan listed by the authenticated GitHub App. When someone submits a plan change that won&#x27;t be processed until the end of their billing cycle, you will also see the upcoming pending change.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Not Found when the account has not purchased the listing
     * <p><b>401</b> - Requires authentication
     * @param accountId account_id parameter (required)
     * @return ResponseEntity&lt;MarketplacePurchase&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#get-a-subscription-plan-for-an-account-stubbed">Get a subscription plan for an account (stubbed) Documentation</a>
     */
    public ResponseEntity<MarketplacePurchase> appsGetSubscriptionPlanForAccountStubbedWithHttpInfo(Integer accountId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'accountId' is set
        if (accountId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'accountId' when calling appsGetSubscriptionPlanForAccountStubbed");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("account_id", accountId);
        String localVarPath = UriComponentsBuilder.fromPath("/marketplace_listing/stubbed/accounts/{account_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<MarketplacePurchase> returnType = new ParameterizedTypeReference<MarketplacePurchase>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a user installation for the authenticated app
     * Enables an authenticated GitHub App to find the user’s installation information.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @return Installation
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-a-user-installation-for-the-authenticated-app">Get a user installation for the authenticated app Documentation</a>
     */
    public Installation appsGetUserInstallation(String username) throws RestClientException {
        return appsGetUserInstallationWithHttpInfo(username).getBody();
    }

    /**
     * Get a user installation for the authenticated app
     * Enables an authenticated GitHub App to find the user’s installation information.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Installation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#get-a-user-installation-for-the-authenticated-app">Get a user installation for the authenticated app Documentation</a>
     */
    public ResponseEntity<Installation> appsGetUserInstallationWithHttpInfo(String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling appsGetUserInstallation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/installation").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Installation> returnType = new ParameterizedTypeReference<Installation>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a webhook configuration for an app
     * Returns the webhook configuration for a GitHub App. For more information about configuring a webhook for your app, see \&quot;[Creating a GitHub App](/developers/apps/creating-a-github-app).\&quot;  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @return WebhookConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#get-a-webhook-configuration-for-an-app">Get a webhook configuration for an app Documentation</a>
     */
    public WebhookConfig appsGetWebhookConfigForApp() throws RestClientException {
        return appsGetWebhookConfigForAppWithHttpInfo().getBody();
    }

    /**
     * Get a webhook configuration for an app
     * Returns the webhook configuration for a GitHub App. For more information about configuring a webhook for your app, see \&quot;[Creating a GitHub App](/developers/apps/creating-a-github-app).\&quot;  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @return ResponseEntity&lt;WebhookConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#get-a-webhook-configuration-for-an-app">Get a webhook configuration for an app Documentation</a>
     */
    public ResponseEntity<WebhookConfig> appsGetWebhookConfigForAppWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/app/hook/config").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<WebhookConfig> returnType = new ParameterizedTypeReference<WebhookConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a delivery for an app webhook
     * Returns a delivery for the webhook configured for a GitHub App.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param deliveryId  (required)
     * @return HookDelivery
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#get-a-delivery-for-an-app-webhook">Get a delivery for an app webhook Documentation</a>
     */
    public HookDelivery appsGetWebhookDelivery(Integer deliveryId) throws RestClientException {
        return appsGetWebhookDeliveryWithHttpInfo(deliveryId).getBody();
    }

    /**
     * Get a delivery for an app webhook
     * Returns a delivery for the webhook configured for a GitHub App.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param deliveryId  (required)
     * @return ResponseEntity&lt;HookDelivery&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#get-a-delivery-for-an-app-webhook">Get a delivery for an app webhook Documentation</a>
     */
    public ResponseEntity<HookDelivery> appsGetWebhookDeliveryWithHttpInfo(Integer deliveryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'deliveryId' is set
        if (deliveryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'deliveryId' when calling appsGetWebhookDelivery");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("delivery_id", deliveryId);
        String localVarPath = UriComponentsBuilder.fromPath("/app/hook/deliveries/{delivery_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<HookDelivery> returnType = new ParameterizedTypeReference<HookDelivery>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List accounts for a plan
     * Returns user and organization accounts associated with the specified plan, including free plans. For per-seat pricing, you see the list of accounts that have purchased the plan, including the number of seats purchased. When someone submits a plan change that won&#x27;t be processed until the end of their billing cycle, you will also see the upcoming pending change.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>401</b> - Requires authentication
     * @param planId The unique identifier of the plan. (required)
     * @param sort The property to sort the results by. (optional, default to created)
     * @param direction To return the oldest accounts first, set to &#x60;asc&#x60;. Ignored without the &#x60;sort&#x60; parameter. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;MarketplacePurchase&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-accounts-for-a-plan">List accounts for a plan Documentation</a>
     */
    public List<MarketplacePurchase> appsListAccountsForPlan(Integer planId, String sort, String direction, Integer perPage, Integer page) throws RestClientException {
        return appsListAccountsForPlanWithHttpInfo(planId, sort, direction, perPage, page).getBody();
    }

    /**
     * List accounts for a plan
     * Returns user and organization accounts associated with the specified plan, including free plans. For per-seat pricing, you see the list of accounts that have purchased the plan, including the number of seats purchased. When someone submits a plan change that won&#x27;t be processed until the end of their billing cycle, you will also see the upcoming pending change.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>401</b> - Requires authentication
     * @param planId The unique identifier of the plan. (required)
     * @param sort The property to sort the results by. (optional, default to created)
     * @param direction To return the oldest accounts first, set to &#x60;asc&#x60;. Ignored without the &#x60;sort&#x60; parameter. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;MarketplacePurchase&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-accounts-for-a-plan">List accounts for a plan Documentation</a>
     */
    public ResponseEntity<List<MarketplacePurchase>> appsListAccountsForPlanWithHttpInfo(Integer planId, String sort, String direction, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'planId' is set
        if (planId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'planId' when calling appsListAccountsForPlan");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("plan_id", planId);
        String localVarPath = UriComponentsBuilder.fromPath("/marketplace_listing/plans/{plan_id}/accounts").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<MarketplacePurchase>> returnType = new ParameterizedTypeReference<List<MarketplacePurchase>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List accounts for a plan (stubbed)
     * Returns repository and organization accounts associated with the specified plan, including free plans. For per-seat pricing, you see the list of accounts that have purchased the plan, including the number of seats purchased. When someone submits a plan change that won&#x27;t be processed until the end of their billing cycle, you will also see the upcoming pending change.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * @param planId The unique identifier of the plan. (required)
     * @param sort The property to sort the results by. (optional, default to created)
     * @param direction To return the oldest accounts first, set to &#x60;asc&#x60;. Ignored without the &#x60;sort&#x60; parameter. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;MarketplacePurchase&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-accounts-for-a-plan-stubbed">List accounts for a plan (stubbed) Documentation</a>
     */
    public List<MarketplacePurchase> appsListAccountsForPlanStubbed(Integer planId, String sort, String direction, Integer perPage, Integer page) throws RestClientException {
        return appsListAccountsForPlanStubbedWithHttpInfo(planId, sort, direction, perPage, page).getBody();
    }

    /**
     * List accounts for a plan (stubbed)
     * Returns repository and organization accounts associated with the specified plan, including free plans. For per-seat pricing, you see the list of accounts that have purchased the plan, including the number of seats purchased. When someone submits a plan change that won&#x27;t be processed until the end of their billing cycle, you will also see the upcoming pending change.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * @param planId The unique identifier of the plan. (required)
     * @param sort The property to sort the results by. (optional, default to created)
     * @param direction To return the oldest accounts first, set to &#x60;asc&#x60;. Ignored without the &#x60;sort&#x60; parameter. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;MarketplacePurchase&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-accounts-for-a-plan-stubbed">List accounts for a plan (stubbed) Documentation</a>
     */
    public ResponseEntity<List<MarketplacePurchase>> appsListAccountsForPlanStubbedWithHttpInfo(Integer planId, String sort, String direction, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'planId' is set
        if (planId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'planId' when calling appsListAccountsForPlanStubbed");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("plan_id", planId);
        String localVarPath = UriComponentsBuilder.fromPath("/marketplace_listing/stubbed/plans/{plan_id}/accounts").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<MarketplacePurchase>> returnType = new ParameterizedTypeReference<List<MarketplacePurchase>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repositories accessible to the user access token
     * List repositories that the authenticated user has explicit permission (&#x60;:read&#x60;, &#x60;:write&#x60;, or &#x60;:admin&#x60;) to access for an installation.  The authenticated user has explicit permission to access repositories they own, repositories where they are a collaborator, and repositories that they can access through an organization membership.  The access the user has to each repository is included in the hash under the &#x60;permissions&#x60; key.
     * <p><b>200</b> - The access the user has to each repository is included in the hash under the &#x60;permissions&#x60; key.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>304</b> - Not modified
     * @param installationId The unique identifier of the installation. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20053
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#list-repositories-accessible-to-the-user-access-token">List repositories accessible to the user access token Documentation</a>
     */
    public InlineResponse20053 appsListInstallationReposForAuthenticatedUser(Integer installationId, Integer perPage, Integer page) throws RestClientException {
        return appsListInstallationReposForAuthenticatedUserWithHttpInfo(installationId, perPage, page).getBody();
    }

    /**
     * List repositories accessible to the user access token
     * List repositories that the authenticated user has explicit permission (&#x60;:read&#x60;, &#x60;:write&#x60;, or &#x60;:admin&#x60;) to access for an installation.  The authenticated user has explicit permission to access repositories they own, repositories where they are a collaborator, and repositories that they can access through an organization membership.  The access the user has to each repository is included in the hash under the &#x60;permissions&#x60; key.
     * <p><b>200</b> - The access the user has to each repository is included in the hash under the &#x60;permissions&#x60; key.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>304</b> - Not modified
     * @param installationId The unique identifier of the installation. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20053&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#list-repositories-accessible-to-the-user-access-token">List repositories accessible to the user access token Documentation</a>
     */
    public ResponseEntity<InlineResponse20053> appsListInstallationReposForAuthenticatedUserWithHttpInfo(Integer installationId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'installationId' is set
        if (installationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'installationId' when calling appsListInstallationReposForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("installation_id", installationId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/installations/{installation_id}/repositories").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20053> returnType = new ParameterizedTypeReference<InlineResponse20053>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List installation requests for the authenticated app
     * Lists all the pending installation requests for the authenticated GitHub App.
     * <p><b>200</b> - List of integration installation requests
     * <p><b>304</b> - Not modified
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;IntegrationInstallationRequest&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#list-installation-requests-for-the-authenticated-app">List installation requests for the authenticated app Documentation</a>
     */
    public List<IntegrationInstallationRequest> appsListInstallationRequestsForAuthenticatedApp(Integer perPage, Integer page) throws RestClientException {
        return appsListInstallationRequestsForAuthenticatedAppWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List installation requests for the authenticated app
     * Lists all the pending installation requests for the authenticated GitHub App.
     * <p><b>200</b> - List of integration installation requests
     * <p><b>304</b> - Not modified
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;IntegrationInstallationRequest&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#list-installation-requests-for-the-authenticated-app">List installation requests for the authenticated app Documentation</a>
     */
    public ResponseEntity<List<IntegrationInstallationRequest>> appsListInstallationRequestsForAuthenticatedAppWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/app/installation-requests").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<IntegrationInstallationRequest>> returnType = new ParameterizedTypeReference<List<IntegrationInstallationRequest>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List installations for the authenticated app
     * The permissions the installation has are included under the &#x60;permissions&#x60; key.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - The permissions the installation has are included under the &#x60;permissions&#x60; key.
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param outdated  (optional)
     * @return List&lt;Installation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#list-installations-for-the-authenticated-app">List installations for the authenticated app Documentation</a>
     */
    public List<Installation> appsListInstallations(Integer perPage, Integer page, Date since, String outdated) throws RestClientException {
        return appsListInstallationsWithHttpInfo(perPage, page, since, outdated).getBody();
    }

    /**
     * List installations for the authenticated app
     * The permissions the installation has are included under the &#x60;permissions&#x60; key.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - The permissions the installation has are included under the &#x60;permissions&#x60; key.
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param outdated  (optional)
     * @return ResponseEntity&lt;List&lt;Installation&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#list-installations-for-the-authenticated-app">List installations for the authenticated app Documentation</a>
     */
    public ResponseEntity<List<Installation>> appsListInstallationsWithHttpInfo(Integer perPage, Integer page, Date since, String outdated) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/app/installations").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "since", since));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "outdated", outdated));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<Installation>> returnType = new ParameterizedTypeReference<List<Installation>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List app installations accessible to the user access token
     * Lists installations of your GitHub App that the authenticated user has explicit permission (&#x60;:read&#x60;, &#x60;:write&#x60;, or &#x60;:admin&#x60;) to access.  The authenticated user has explicit permission to access repositories they own, repositories where they are a collaborator, and repositories that they can access through an organization membership.  You can find the permissions for the installation under the &#x60;permissions&#x60; key.
     * <p><b>200</b> - You can find the permissions for the installation under the &#x60;permissions&#x60; key.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20029
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#list-app-installations-accessible-to-the-user-access-token">List app installations accessible to the user access token Documentation</a>
     */
    public InlineResponse20029 appsListInstallationsForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return appsListInstallationsForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List app installations accessible to the user access token
     * Lists installations of your GitHub App that the authenticated user has explicit permission (&#x60;:read&#x60;, &#x60;:write&#x60;, or &#x60;:admin&#x60;) to access.  The authenticated user has explicit permission to access repositories they own, repositories where they are a collaborator, and repositories that they can access through an organization membership.  You can find the permissions for the installation under the &#x60;permissions&#x60; key.
     * <p><b>200</b> - You can find the permissions for the installation under the &#x60;permissions&#x60; key.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20029&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#list-app-installations-accessible-to-the-user-access-token">List app installations accessible to the user access token Documentation</a>
     */
    public ResponseEntity<InlineResponse20029> appsListInstallationsForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/installations").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20029> returnType = new ParameterizedTypeReference<InlineResponse20029>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List plans
     * Lists all plans that are part of your GitHub Marketplace listing.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;MarketplaceListingPlan&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-plans">List plans Documentation</a>
     */
    public List<MarketplaceListingPlan> appsListPlans(Integer perPage, Integer page) throws RestClientException {
        return appsListPlansWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List plans
     * Lists all plans that are part of your GitHub Marketplace listing.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;MarketplaceListingPlan&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-plans">List plans Documentation</a>
     */
    public ResponseEntity<List<MarketplaceListingPlan>> appsListPlansWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/marketplace_listing/plans").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<MarketplaceListingPlan>> returnType = new ParameterizedTypeReference<List<MarketplaceListingPlan>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List plans (stubbed)
     * Lists all plans that are part of your GitHub Marketplace listing.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;MarketplaceListingPlan&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-plans-stubbed">List plans (stubbed) Documentation</a>
     */
    public List<MarketplaceListingPlan> appsListPlansStubbed(Integer perPage, Integer page) throws RestClientException {
        return appsListPlansStubbedWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List plans (stubbed)
     * Lists all plans that are part of your GitHub Marketplace listing.  GitHub Apps must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint. OAuth apps must use [basic authentication](https://docs.github.com/rest/authentication/authenticating-to-the-rest-api#using-basic-authentication) with their client ID and client secret to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;MarketplaceListingPlan&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-plans-stubbed">List plans (stubbed) Documentation</a>
     */
    public ResponseEntity<List<MarketplaceListingPlan>> appsListPlansStubbedWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/marketplace_listing/stubbed/plans").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<MarketplaceListingPlan>> returnType = new ParameterizedTypeReference<List<MarketplaceListingPlan>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repositories accessible to the app installation
     * List repositories that an app installation can access.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>304</b> - Not modified
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse200
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#list-repositories-accessible-to-the-app-installation">List repositories accessible to the app installation Documentation</a>
     */
    public InlineResponse200 appsListReposAccessibleToInstallation(Integer perPage, Integer page) throws RestClientException {
        return appsListReposAccessibleToInstallationWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List repositories accessible to the app installation
     * List repositories that an app installation can access.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>304</b> - Not modified
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse200&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#list-repositories-accessible-to-the-app-installation">List repositories accessible to the app installation Documentation</a>
     */
    public ResponseEntity<InlineResponse200> appsListReposAccessibleToInstallationWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/installation/repositories").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse200> returnType = new ParameterizedTypeReference<InlineResponse200>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List subscriptions for the authenticated user
     * Lists the active subscriptions for the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;UserMarketplacePurchase&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-subscriptions-for-the-authenticated-user">List subscriptions for the authenticated user Documentation</a>
     */
    public List<UserMarketplacePurchase> appsListSubscriptionsForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return appsListSubscriptionsForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List subscriptions for the authenticated user
     * Lists the active subscriptions for the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;UserMarketplacePurchase&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-subscriptions-for-the-authenticated-user">List subscriptions for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<UserMarketplacePurchase>> appsListSubscriptionsForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/marketplace_purchases").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<UserMarketplacePurchase>> returnType = new ParameterizedTypeReference<List<UserMarketplacePurchase>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List subscriptions for the authenticated user (stubbed)
     * Lists the active subscriptions for the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;UserMarketplacePurchase&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-subscriptions-for-the-authenticated-user-stubbed">List subscriptions for the authenticated user (stubbed) Documentation</a>
     */
    public List<UserMarketplacePurchase> appsListSubscriptionsForAuthenticatedUserStubbed(Integer perPage, Integer page) throws RestClientException {
        return appsListSubscriptionsForAuthenticatedUserStubbedWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List subscriptions for the authenticated user (stubbed)
     * Lists the active subscriptions for the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;UserMarketplacePurchase&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/marketplace#list-subscriptions-for-the-authenticated-user-stubbed">List subscriptions for the authenticated user (stubbed) Documentation</a>
     */
    public ResponseEntity<List<UserMarketplacePurchase>> appsListSubscriptionsForAuthenticatedUserStubbedWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/marketplace_purchases/stubbed").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<UserMarketplacePurchase>> returnType = new ParameterizedTypeReference<List<UserMarketplacePurchase>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List deliveries for an app webhook
     * Returns a list of webhook deliveries for the webhook configured for a GitHub App.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param cursor Used for pagination: the starting delivery from which the page of deliveries is fetched. Refer to the &#x60;link&#x60; header for the next and previous page cursors. (optional)
     * @param status Returns webhook deliveries filtered by delivery outcome classification based on &#x60;status_code&#x60; range. A &#x60;status&#x60; of &#x60;success&#x60; returns deliveries with a &#x60;status_code&#x60; in the 200-399 range (inclusive). A &#x60;status&#x60; of &#x60;failure&#x60; returns deliveries with a &#x60;status_code&#x60; in the 400-599 range (inclusive). (optional)
     * @return List&lt;HookDeliveryItem&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#list-deliveries-for-an-app-webhook">List deliveries for an app webhook Documentation</a>
     */
    public List<HookDeliveryItem> appsListWebhookDeliveries(Integer perPage, String cursor, String status) throws RestClientException {
        return appsListWebhookDeliveriesWithHttpInfo(perPage, cursor, status).getBody();
    }

    /**
     * List deliveries for an app webhook
     * Returns a list of webhook deliveries for the webhook configured for a GitHub App.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param cursor Used for pagination: the starting delivery from which the page of deliveries is fetched. Refer to the &#x60;link&#x60; header for the next and previous page cursors. (optional)
     * @param status Returns webhook deliveries filtered by delivery outcome classification based on &#x60;status_code&#x60; range. A &#x60;status&#x60; of &#x60;success&#x60; returns deliveries with a &#x60;status_code&#x60; in the 200-399 range (inclusive). A &#x60;status&#x60; of &#x60;failure&#x60; returns deliveries with a &#x60;status_code&#x60; in the 400-599 range (inclusive). (optional)
     * @return ResponseEntity&lt;List&lt;HookDeliveryItem&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#list-deliveries-for-an-app-webhook">List deliveries for an app webhook Documentation</a>
     */
    public ResponseEntity<List<HookDeliveryItem>> appsListWebhookDeliveriesWithHttpInfo(Integer perPage, String cursor, String status) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/app/hook/deliveries").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "status", status));

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<HookDeliveryItem>> returnType = new ParameterizedTypeReference<List<HookDeliveryItem>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Redeliver a delivery for an app webhook
     * Redeliver a delivery for the webhook configured for a GitHub App.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>202</b> - Accepted
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param deliveryId  (required)
     * @return Object
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#redeliver-a-delivery-for-an-app-webhook">Redeliver a delivery for an app webhook Documentation</a>
     */
    public Object appsRedeliverWebhookDelivery(Integer deliveryId) throws RestClientException {
        return appsRedeliverWebhookDeliveryWithHttpInfo(deliveryId).getBody();
    }

    /**
     * Redeliver a delivery for an app webhook
     * Redeliver a delivery for the webhook configured for a GitHub App.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>202</b> - Accepted
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param deliveryId  (required)
     * @return ResponseEntity&lt;Object&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#redeliver-a-delivery-for-an-app-webhook">Redeliver a delivery for an app webhook Documentation</a>
     */
    public ResponseEntity<Object> appsRedeliverWebhookDeliveryWithHttpInfo(Integer deliveryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'deliveryId' is set
        if (deliveryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'deliveryId' when calling appsRedeliverWebhookDelivery");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("delivery_id", deliveryId);
        String localVarPath = UriComponentsBuilder.fromPath("/app/hook/deliveries/{delivery_id}/attempts").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Object> returnType = new ParameterizedTypeReference<Object>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove a repository from an app installation
     * Remove a single repository from an installation. The authenticated user must have admin access to the repository. The installation must have the &#x60;repository_selection&#x60; of &#x60;selected&#x60;.  To use a PAT (classic) with this endpoint, the &#x60;repo&#x60; scope is required
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Returned when the application is installed on &#x60;all&#x60; repositories in the organization, or if this request would remove the last repository that the application has access to in the organization.
     * @param installationId The unique identifier of the installation. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#remove-a-repository-from-an-app-installation">Remove a repository from an app installation Documentation</a>
     */
    public void appsRemoveRepoFromInstallationForAuthenticatedUser(Integer installationId, Integer repositoryId) throws RestClientException {
        appsRemoveRepoFromInstallationForAuthenticatedUserWithHttpInfo(installationId, repositoryId);
    }

    /**
     * Remove a repository from an app installation
     * Remove a single repository from an installation. The authenticated user must have admin access to the repository. The installation must have the &#x60;repository_selection&#x60; of &#x60;selected&#x60;.  To use a PAT (classic) with this endpoint, the &#x60;repo&#x60; scope is required
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Returned when the application is installed on &#x60;all&#x60; repositories in the organization, or if this request would remove the last repository that the application has access to in the organization.
     * @param installationId The unique identifier of the installation. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#remove-a-repository-from-an-app-installation">Remove a repository from an app installation Documentation</a>
     */
    public ResponseEntity<Void> appsRemoveRepoFromInstallationForAuthenticatedUserWithHttpInfo(Integer installationId, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'installationId' is set
        if (installationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'installationId' when calling appsRemoveRepoFromInstallationForAuthenticatedUser");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling appsRemoveRepoFromInstallationForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("installation_id", installationId);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/installations/{installation_id}/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Reset a token
     * OAuth applications and GitHub applications with OAuth authorizations can use this API method to reset a valid OAuth token without end-user involvement. Applications must save the \&quot;token\&quot; property in the response because changes take effect immediately. Invalid tokens will return &#x60;404 NOT FOUND&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @return Authorization
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/oauth-applications#reset-a-token">Reset a token Documentation</a>
     */
    public Authorization appsResetToken(ClientIdTokenBody2 body, String clientId) throws RestClientException {
        return appsResetTokenWithHttpInfo(body, clientId).getBody();
    }

    /**
     * Reset a token
     * OAuth applications and GitHub applications with OAuth authorizations can use this API method to reset a valid OAuth token without end-user involvement. Applications must save the \&quot;token\&quot; property in the response because changes take effect immediately. Invalid tokens will return &#x60;404 NOT FOUND&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @return ResponseEntity&lt;Authorization&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/oauth-applications#reset-a-token">Reset a token Documentation</a>
     */
    public ResponseEntity<Authorization> appsResetTokenWithHttpInfo(ClientIdTokenBody2 body, String clientId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling appsResetToken");
        }
        // verify the required parameter 'clientId' is set
        if (clientId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'clientId' when calling appsResetToken");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("client_id", clientId);
        String localVarPath = UriComponentsBuilder.fromPath("/applications/{client_id}/token").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Authorization> returnType = new ParameterizedTypeReference<Authorization>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Revoke an installation access token
     * Revokes the installation token you&#x27;re using to authenticate as an installation and access this endpoint.  Once an installation token is revoked, the token is invalidated and cannot be used. Other endpoints that require the revoked installation token must have a new installation token to work. You can create a new token using the \&quot;[Create an installation access token for an app](https://docs.github.com/rest/apps/apps#create-an-installation-access-token-for-an-app)\&quot; endpoint.
     * <p><b>204</b> - Response
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#revoke-an-installation-access-token">Revoke an installation access token Documentation</a>
     */
    public void appsRevokeInstallationAccessToken() throws RestClientException {
        appsRevokeInstallationAccessTokenWithHttpInfo();
    }

    /**
     * Revoke an installation access token
     * Revokes the installation token you&#x27;re using to authenticate as an installation and access this endpoint.  Once an installation token is revoked, the token is invalidated and cannot be used. Other endpoints that require the revoked installation token must have a new installation token to work. You can create a new token using the \&quot;[Create an installation access token for an app](https://docs.github.com/rest/apps/apps#create-an-installation-access-token-for-an-app)\&quot; endpoint.
     * <p><b>204</b> - Response
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/installations#revoke-an-installation-access-token">Revoke an installation access token Documentation</a>
     */
    public ResponseEntity<Void> appsRevokeInstallationAccessTokenWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/installation/token").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a scoped access token
     * Use a non-scoped user access token to create a repository-scoped and/or permission-scoped user access token. You can specify which repositories the token can access and which permissions are granted to the token.  Invalid tokens will return &#x60;404 NOT FOUND&#x60;.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @return Authorization
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#create-a-scoped-access-token">Create a scoped access token Documentation</a>
     */
    public Authorization appsScopeToken(TokenScopedBody body, String clientId) throws RestClientException {
        return appsScopeTokenWithHttpInfo(body, clientId).getBody();
    }

    /**
     * Create a scoped access token
     * Use a non-scoped user access token to create a repository-scoped and/or permission-scoped user access token. You can specify which repositories the token can access and which permissions are granted to the token.  Invalid tokens will return &#x60;404 NOT FOUND&#x60;.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param clientId The client ID of the GitHub app. (required)
     * @return ResponseEntity&lt;Authorization&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#create-a-scoped-access-token">Create a scoped access token Documentation</a>
     */
    public ResponseEntity<Authorization> appsScopeTokenWithHttpInfo(TokenScopedBody body, String clientId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling appsScopeToken");
        }
        // verify the required parameter 'clientId' is set
        if (clientId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'clientId' when calling appsScopeToken");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("client_id", clientId);
        String localVarPath = UriComponentsBuilder.fromPath("/applications/{client_id}/token/scoped").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Authorization> returnType = new ParameterizedTypeReference<Authorization>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Suspend an app installation
     * Suspends a GitHub App on a user, organization, or enterprise account, which blocks the app from accessing the account&#x27;s resources. When a GitHub App is suspended, the app&#x27;s access to the GitHub API or webhook events is blocked for that account.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#suspend-an-app-installation">Suspend an app installation Documentation</a>
     */
    public void appsSuspendInstallation(Integer installationId) throws RestClientException {
        appsSuspendInstallationWithHttpInfo(installationId);
    }

    /**
     * Suspend an app installation
     * Suspends a GitHub App on a user, organization, or enterprise account, which blocks the app from accessing the account&#x27;s resources. When a GitHub App is suspended, the app&#x27;s access to the GitHub API or webhook events is blocked for that account.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#suspend-an-app-installation">Suspend an app installation Documentation</a>
     */
    public ResponseEntity<Void> appsSuspendInstallationWithHttpInfo(Integer installationId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'installationId' is set
        if (installationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'installationId' when calling appsSuspendInstallation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("installation_id", installationId);
        String localVarPath = UriComponentsBuilder.fromPath("/app/installations/{installation_id}/suspended").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Unsuspend an app installation
     * Removes a GitHub App installation suspension.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#unsuspend-an-app-installation">Unsuspend an app installation Documentation</a>
     */
    public void appsUnsuspendInstallation(Integer installationId) throws RestClientException {
        appsUnsuspendInstallationWithHttpInfo(installationId);
    }

    /**
     * Unsuspend an app installation
     * Removes a GitHub App installation suspension.  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param installationId The unique identifier of the installation. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/apps#unsuspend-an-app-installation">Unsuspend an app installation Documentation</a>
     */
    public ResponseEntity<Void> appsUnsuspendInstallationWithHttpInfo(Integer installationId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'installationId' is set
        if (installationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'installationId' when calling appsUnsuspendInstallation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("installation_id", installationId);
        String localVarPath = UriComponentsBuilder.fromPath("/app/installations/{installation_id}/suspended").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a webhook configuration for an app
     * Updates the webhook configuration for a GitHub App. For more information about configuring a webhook for your app, see \&quot;[Creating a GitHub App](/developers/apps/creating-a-github-app).\&quot;  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @return WebhookConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#update-a-webhook-configuration-for-an-app">Update a webhook configuration for an app Documentation</a>
     */
    public WebhookConfig appsUpdateWebhookConfigForApp(HookConfigBody body) throws RestClientException {
        return appsUpdateWebhookConfigForAppWithHttpInfo(body).getBody();
    }

    /**
     * Update a webhook configuration for an app
     * Updates the webhook configuration for a GitHub App. For more information about configuring a webhook for your app, see \&quot;[Creating a GitHub App](/developers/apps/creating-a-github-app).\&quot;  You must use a [JWT](https://docs.github.com/apps/building-github-apps/authenticating-with-github-apps/#authenticating-as-a-github-app) to access this endpoint.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @return ResponseEntity&lt;WebhookConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/apps/webhooks#update-a-webhook-configuration-for-an-app">Update a webhook configuration for an app Documentation</a>
     */
    public ResponseEntity<WebhookConfig> appsUpdateWebhookConfigForAppWithHttpInfo(HookConfigBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling appsUpdateWebhookConfigForApp");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/app/hook/config").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<WebhookConfig> returnType = new ParameterizedTypeReference<WebhookConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
