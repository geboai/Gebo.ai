package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.AttestationsBulklistBody1;
import ai.gebo.github.client.model.AttestationsDeleterequestBody1;
import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.Email;
import ai.gebo.github.client.model.EmailVisibilityBody;
import ai.gebo.github.client.model.EmptyObject;
import ai.gebo.github.client.model.GpgKey;
import ai.gebo.github.client.model.Hovercard;
import ai.gebo.github.client.model.InlineResponse20026;
import ai.gebo.github.client.model.InlineResponse20037;
import ai.gebo.github.client.model.InlineResponse20052;
import ai.gebo.github.client.model.IssueType;
import ai.gebo.github.client.model.IssueTypeRequest;
import ai.gebo.github.client.model.Key;
import ai.gebo.github.client.model.KeySimple;
import ai.gebo.github.client.model.PrivateUser;
import ai.gebo.github.client.model.SimpleUser;
import ai.gebo.github.client.model.SocialAccount;
import ai.gebo.github.client.model.SshSigningKey;
import ai.gebo.github.client.model.UserBody;
import ai.gebo.github.client.model.UserCreateIssueField;
import ai.gebo.github.client.model.UserGpgKeysBody;
import ai.gebo.github.client.model.UserIssueField;
import ai.gebo.github.client.model.UserKeysBody;
import ai.gebo.github.client.model.UserSocialAccountsBody;
import ai.gebo.github.client.model.UserSocialAccountsBody1;
import ai.gebo.github.client.model.UserSshSigningKeysBody;
import ai.gebo.github.client.model.UserUpdateIssueField;
import ai.gebo.github.client.model.ValidationError;
import ai.gebo.github.client.model.ValidationErrorSimple;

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

public class UsersApi {
    private ApiClient apiClient;

     public UsersApi() {
        this(new ApiClient());
    }
    public UsersApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Add an email address for the authenticated user
     * OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (optional)
     * @return List&lt;Email&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#add-an-email-address-for-the-authenticated-user">Add an email address for the authenticated user Documentation</a>
     */
    public List<Email> usersAddEmailForAuthenticatedUser(Object body) throws RestClientException {
        return usersAddEmailForAuthenticatedUserWithHttpInfo(body).getBody();
    }

    /**
     * Add an email address for the authenticated user
     * OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (optional)
     * @return ResponseEntity&lt;List&lt;Email&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#add-an-email-address-for-the-authenticated-user">Add an email address for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<Email>> usersAddEmailForAuthenticatedUserWithHttpInfo(Object body) throws RestClientException {
        Object postBody = body;
        String localVarPath = UriComponentsBuilder.fromPath("/user/emails").build().toUriString();
        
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

        ParameterizedTypeReference<List<Email>> returnType = new ParameterizedTypeReference<List<Email>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add social accounts for the authenticated user
     * Add one or more social accounts to the authenticated user&#x27;s profile.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return List&lt;SocialAccount&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/social-accounts#add-social-accounts-for-the-authenticated-user">Add social accounts for the authenticated user Documentation</a>
     */
    public List<SocialAccount> usersAddSocialAccountForAuthenticatedUser(UserSocialAccountsBody body) throws RestClientException {
        return usersAddSocialAccountForAuthenticatedUserWithHttpInfo(body).getBody();
    }

    /**
     * Add social accounts for the authenticated user
     * Add one or more social accounts to the authenticated user&#x27;s profile.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return ResponseEntity&lt;List&lt;SocialAccount&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/social-accounts#add-social-accounts-for-the-authenticated-user">Add social accounts for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<SocialAccount>> usersAddSocialAccountForAuthenticatedUserWithHttpInfo(UserSocialAccountsBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersAddSocialAccountForAuthenticatedUser");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/user/social_accounts").build().toUriString();
        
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

        ParameterizedTypeReference<List<SocialAccount>> returnType = new ParameterizedTypeReference<List<SocialAccount>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Block a user
     * Blocks the given user and returns a 204. If the authenticated user cannot block the given user a 422 is returned.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/blocking#block-a-user">Block a user Documentation</a>
     */
    public void usersBlock(String username) throws RestClientException {
        usersBlockWithHttpInfo(username);
    }

    /**
     * Block a user
     * Blocks the given user and returns a 204. If the authenticated user cannot block the given user a 422 is returned.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/blocking#block-a-user">Block a user Documentation</a>
     */
    public ResponseEntity<Void> usersBlockWithHttpInfo(String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersBlock");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/user/blocks/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Check if a user is blocked by the authenticated user
     * Returns a 204 if the given user is blocked by the authenticated user. Returns a 404 if the given user is not blocked by the authenticated user, or if the given user account has been identified as spam by GitHub.
     * <p><b>204</b> - If the user is blocked
     * <p><b>404</b> - If the user is not blocked
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/blocking#check-if-a-user-is-blocked-by-the-authenticated-user">Check if a user is blocked by the authenticated user Documentation</a>
     */
    public void usersCheckBlocked(String username) throws RestClientException {
        usersCheckBlockedWithHttpInfo(username);
    }

    /**
     * Check if a user is blocked by the authenticated user
     * Returns a 204 if the given user is blocked by the authenticated user. Returns a 404 if the given user is not blocked by the authenticated user, or if the given user account has been identified as spam by GitHub.
     * <p><b>204</b> - If the user is blocked
     * <p><b>404</b> - If the user is not blocked
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/blocking#check-if-a-user-is-blocked-by-the-authenticated-user">Check if a user is blocked by the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> usersCheckBlockedWithHttpInfo(String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersCheckBlocked");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/user/blocks/{username}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Check if a user follows another user
     * 
     * <p><b>204</b> - if the user follows the target user
     * <p><b>404</b> - if the user does not follow the target user
     * @param username The handle for the GitHub user account. (required)
     * @param targetUser  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#check-if-a-user-follows-another-user">Check if a user follows another user Documentation</a>
     */
    public void usersCheckFollowingForUser(String username, String targetUser) throws RestClientException {
        usersCheckFollowingForUserWithHttpInfo(username, targetUser);
    }

    /**
     * Check if a user follows another user
     * 
     * <p><b>204</b> - if the user follows the target user
     * <p><b>404</b> - if the user does not follow the target user
     * @param username The handle for the GitHub user account. (required)
     * @param targetUser  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#check-if-a-user-follows-another-user">Check if a user follows another user Documentation</a>
     */
    public ResponseEntity<Void> usersCheckFollowingForUserWithHttpInfo(String username, String targetUser) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersCheckFollowingForUser");
        }
        // verify the required parameter 'targetUser' is set
        if (targetUser == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'targetUser' when calling usersCheckFollowingForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        uriVariables.put("target_user", targetUser);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/following/{target_user}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Check if a person is followed by the authenticated user
     * 
     * <p><b>204</b> - if the person is followed by the authenticated user
     * <p><b>404</b> - if the person is not followed by the authenticated user
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#check-if-a-person-is-followed-by-the-authenticated-user">Check if a person is followed by the authenticated user Documentation</a>
     */
    public void usersCheckPersonIsFollowedByAuthenticated(String username) throws RestClientException {
        usersCheckPersonIsFollowedByAuthenticatedWithHttpInfo(username);
    }

    /**
     * Check if a person is followed by the authenticated user
     * 
     * <p><b>204</b> - if the person is followed by the authenticated user
     * <p><b>404</b> - if the person is not followed by the authenticated user
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#check-if-a-person-is-followed-by-the-authenticated-user">Check if a person is followed by the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> usersCheckPersonIsFollowedByAuthenticatedWithHttpInfo(String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersCheckPersonIsFollowedByAuthenticated");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/user/following/{username}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a GPG key for the authenticated user
     * Adds a GPG key to the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;write:gpg_key&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return GpgKey
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#create-a-gpg-key-for-the-authenticated-user">Create a GPG key for the authenticated user Documentation</a>
     */
    public GpgKey usersCreateGpgKeyForAuthenticatedUser(UserGpgKeysBody body) throws RestClientException {
        return usersCreateGpgKeyForAuthenticatedUserWithHttpInfo(body).getBody();
    }

    /**
     * Create a GPG key for the authenticated user
     * Adds a GPG key to the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;write:gpg_key&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return ResponseEntity&lt;GpgKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#create-a-gpg-key-for-the-authenticated-user">Create a GPG key for the authenticated user Documentation</a>
     */
    public ResponseEntity<GpgKey> usersCreateGpgKeyForAuthenticatedUserWithHttpInfo(UserGpgKeysBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersCreateGpgKeyForAuthenticatedUser");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/user/gpg_keys").build().toUriString();
        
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

        ParameterizedTypeReference<GpgKey> returnType = new ParameterizedTypeReference<GpgKey>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an issue field
     * Creates a new issue field for the authenticated user&#x27;s personal account.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @return UserIssueField
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-fields#create-an-issue-field">Create an issue field Documentation</a>
     */
    public UserIssueField usersCreateIssueFieldForAuthenticatedUser(UserCreateIssueField body) throws RestClientException {
        return usersCreateIssueFieldForAuthenticatedUserWithHttpInfo(body).getBody();
    }

    /**
     * Create an issue field
     * Creates a new issue field for the authenticated user&#x27;s personal account.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @return ResponseEntity&lt;UserIssueField&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-fields#create-an-issue-field">Create an issue field Documentation</a>
     */
    public ResponseEntity<UserIssueField> usersCreateIssueFieldForAuthenticatedUserWithHttpInfo(UserCreateIssueField body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersCreateIssueFieldForAuthenticatedUser");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/user/issue-fields").build().toUriString();
        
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

        ParameterizedTypeReference<UserIssueField> returnType = new ParameterizedTypeReference<UserIssueField>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an issue type
     * Creates a new issue type for the authenticated user&#x27;s personal account.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @return IssueType
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-types#create-an-issue-type">Create an issue type Documentation</a>
     */
    public IssueType usersCreateIssueTypeForAuthenticatedUser(IssueTypeRequest body) throws RestClientException {
        return usersCreateIssueTypeForAuthenticatedUserWithHttpInfo(body).getBody();
    }

    /**
     * Create an issue type
     * Creates a new issue type for the authenticated user&#x27;s personal account.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @return ResponseEntity&lt;IssueType&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-types#create-an-issue-type">Create an issue type Documentation</a>
     */
    public ResponseEntity<IssueType> usersCreateIssueTypeForAuthenticatedUserWithHttpInfo(IssueTypeRequest body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersCreateIssueTypeForAuthenticatedUser");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/user/issue-types").build().toUriString();
        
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

        ParameterizedTypeReference<IssueType> returnType = new ParameterizedTypeReference<IssueType>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a public SSH key for the authenticated user
     * Adds a public SSH key to the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;write:public_key&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return Key
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#create-a-public-ssh-key-for-the-authenticated-user">Create a public SSH key for the authenticated user Documentation</a>
     */
    public Key usersCreatePublicSshKeyForAuthenticatedUser(UserKeysBody body) throws RestClientException {
        return usersCreatePublicSshKeyForAuthenticatedUserWithHttpInfo(body).getBody();
    }

    /**
     * Create a public SSH key for the authenticated user
     * Adds a public SSH key to the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;write:public_key&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return ResponseEntity&lt;Key&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#create-a-public-ssh-key-for-the-authenticated-user">Create a public SSH key for the authenticated user Documentation</a>
     */
    public ResponseEntity<Key> usersCreatePublicSshKeyForAuthenticatedUserWithHttpInfo(UserKeysBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersCreatePublicSshKeyForAuthenticatedUser");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/user/keys").build().toUriString();
        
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

        ParameterizedTypeReference<Key> returnType = new ParameterizedTypeReference<Key>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a SSH signing key for the authenticated user
     * Creates an SSH signing key for the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;write:ssh_signing_key&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return SshSigningKey
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#create-a-ssh-signing-key-for-the-authenticated-user">Create a SSH signing key for the authenticated user Documentation</a>
     */
    public SshSigningKey usersCreateSshSigningKeyForAuthenticatedUser(UserSshSigningKeysBody body) throws RestClientException {
        return usersCreateSshSigningKeyForAuthenticatedUserWithHttpInfo(body).getBody();
    }

    /**
     * Create a SSH signing key for the authenticated user
     * Creates an SSH signing key for the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;write:ssh_signing_key&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return ResponseEntity&lt;SshSigningKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#create-a-ssh-signing-key-for-the-authenticated-user">Create a SSH signing key for the authenticated user Documentation</a>
     */
    public ResponseEntity<SshSigningKey> usersCreateSshSigningKeyForAuthenticatedUserWithHttpInfo(UserSshSigningKeysBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersCreateSshSigningKeyForAuthenticatedUser");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/user/ssh_signing_keys").build().toUriString();
        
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

        ParameterizedTypeReference<SshSigningKey> returnType = new ParameterizedTypeReference<SshSigningKey>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete attestations in bulk
     * Delete artifact attestations in bulk by either subject digests or unique ID.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#delete-attestations-in-bulk">Delete attestations in bulk Documentation</a>
     */
    public void usersDeleteAttestationsBulk(AttestationsDeleterequestBody1 body, String username) throws RestClientException {
        usersDeleteAttestationsBulkWithHttpInfo(body, username);
    }

    /**
     * Delete attestations in bulk
     * Delete artifact attestations in bulk by either subject digests or unique ID.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#delete-attestations-in-bulk">Delete attestations in bulk Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteAttestationsBulkWithHttpInfo(AttestationsDeleterequestBody1 body, String username) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersDeleteAttestationsBulk");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersDeleteAttestationsBulk");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/attestations/delete-request").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete attestations by ID
     * Delete an artifact attestation by unique ID that is associated with a repository owned by a user.
     * <p><b>200</b> - Response
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @param attestationId Attestation ID (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#delete-attestations-by-id">Delete attestations by ID Documentation</a>
     */
    public void usersDeleteAttestationsById(String username, Integer attestationId) throws RestClientException {
        usersDeleteAttestationsByIdWithHttpInfo(username, attestationId);
    }

    /**
     * Delete attestations by ID
     * Delete an artifact attestation by unique ID that is associated with a repository owned by a user.
     * <p><b>200</b> - Response
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @param attestationId Attestation ID (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#delete-attestations-by-id">Delete attestations by ID Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteAttestationsByIdWithHttpInfo(String username, Integer attestationId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersDeleteAttestationsById");
        }
        // verify the required parameter 'attestationId' is set
        if (attestationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'attestationId' when calling usersDeleteAttestationsById");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        uriVariables.put("attestation_id", attestationId);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/attestations/{attestation_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete attestations by subject digest
     * Delete an artifact attestation by subject digest.
     * <p><b>200</b> - Response
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @param subjectDigest Subject Digest (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#delete-attestations-by-subject-digest">Delete attestations by subject digest Documentation</a>
     */
    public void usersDeleteAttestationsBySubjectDigest(String username, String subjectDigest) throws RestClientException {
        usersDeleteAttestationsBySubjectDigestWithHttpInfo(username, subjectDigest);
    }

    /**
     * Delete attestations by subject digest
     * Delete an artifact attestation by subject digest.
     * <p><b>200</b> - Response
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @param subjectDigest Subject Digest (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#delete-attestations-by-subject-digest">Delete attestations by subject digest Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteAttestationsBySubjectDigestWithHttpInfo(String username, String subjectDigest) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersDeleteAttestationsBySubjectDigest");
        }
        // verify the required parameter 'subjectDigest' is set
        if (subjectDigest == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'subjectDigest' when calling usersDeleteAttestationsBySubjectDigest");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        uriVariables.put("subject_digest", subjectDigest);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/attestations/digest/{subject_digest}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an email address for the authenticated user
     * OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (optional)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#delete-an-email-address-for-the-authenticated-user">Delete an email address for the authenticated user Documentation</a>
     */
    public void usersDeleteEmailForAuthenticatedUser(Object body) throws RestClientException {
        usersDeleteEmailForAuthenticatedUserWithHttpInfo(body);
    }

    /**
     * Delete an email address for the authenticated user
     * OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (optional)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#delete-an-email-address-for-the-authenticated-user">Delete an email address for the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteEmailForAuthenticatedUserWithHttpInfo(Object body) throws RestClientException {
        Object postBody = body;
        String localVarPath = UriComponentsBuilder.fromPath("/user/emails").build().toUriString();
        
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
     * Delete a GPG key for the authenticated user
     * Removes a GPG key from the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:gpg_key&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param gpgKeyId The unique identifier of the GPG key. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#delete-a-gpg-key-for-the-authenticated-user">Delete a GPG key for the authenticated user Documentation</a>
     */
    public void usersDeleteGpgKeyForAuthenticatedUser(Integer gpgKeyId) throws RestClientException {
        usersDeleteGpgKeyForAuthenticatedUserWithHttpInfo(gpgKeyId);
    }

    /**
     * Delete a GPG key for the authenticated user
     * Removes a GPG key from the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:gpg_key&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param gpgKeyId The unique identifier of the GPG key. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#delete-a-gpg-key-for-the-authenticated-user">Delete a GPG key for the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteGpgKeyForAuthenticatedUserWithHttpInfo(Integer gpgKeyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'gpgKeyId' is set
        if (gpgKeyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'gpgKeyId' when calling usersDeleteGpgKeyForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("gpg_key_id", gpgKeyId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/gpg_keys/{gpg_key_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an issue field
     * Deletes an issue field for the authenticated user.  The authenticated user must own the issue field. OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-fields#delete-an-issue-field">Delete an issue field Documentation</a>
     */
    public void usersDeleteIssueFieldForAuthenticatedUser(Integer issueFieldId) throws RestClientException {
        usersDeleteIssueFieldForAuthenticatedUserWithHttpInfo(issueFieldId);
    }

    /**
     * Delete an issue field
     * Deletes an issue field for the authenticated user.  The authenticated user must own the issue field. OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-fields#delete-an-issue-field">Delete an issue field Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteIssueFieldForAuthenticatedUserWithHttpInfo(Integer issueFieldId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'issueFieldId' is set
        if (issueFieldId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueFieldId' when calling usersDeleteIssueFieldForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("issue_field_id", issueFieldId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/issue-fields/{issue_field_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an issue type
     * Deletes an issue type for the authenticated user.  The authenticated user must own the issue type. OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param issueTypeId The unique identifier of the issue type. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-types#delete-an-issue-type">Delete an issue type Documentation</a>
     */
    public void usersDeleteIssueTypeForAuthenticatedUser(Integer issueTypeId) throws RestClientException {
        usersDeleteIssueTypeForAuthenticatedUserWithHttpInfo(issueTypeId);
    }

    /**
     * Delete an issue type
     * Deletes an issue type for the authenticated user.  The authenticated user must own the issue type. OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param issueTypeId The unique identifier of the issue type. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-types#delete-an-issue-type">Delete an issue type Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteIssueTypeForAuthenticatedUserWithHttpInfo(Integer issueTypeId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'issueTypeId' is set
        if (issueTypeId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueTypeId' when calling usersDeleteIssueTypeForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("issue_type_id", issueTypeId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/issue-types/{issue_type_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a public SSH key for the authenticated user
     * Removes a public SSH key from the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:public_key&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param keyId The unique identifier of the key. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#delete-a-public-ssh-key-for-the-authenticated-user">Delete a public SSH key for the authenticated user Documentation</a>
     */
    public void usersDeletePublicSshKeyForAuthenticatedUser(Integer keyId) throws RestClientException {
        usersDeletePublicSshKeyForAuthenticatedUserWithHttpInfo(keyId);
    }

    /**
     * Delete a public SSH key for the authenticated user
     * Removes a public SSH key from the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:public_key&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param keyId The unique identifier of the key. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#delete-a-public-ssh-key-for-the-authenticated-user">Delete a public SSH key for the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> usersDeletePublicSshKeyForAuthenticatedUserWithHttpInfo(Integer keyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'keyId' is set
        if (keyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'keyId' when calling usersDeletePublicSshKeyForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("key_id", keyId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/keys/{key_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete social accounts for the authenticated user
     * Deletes one or more social accounts from the authenticated user&#x27;s profile.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/social-accounts#delete-social-accounts-for-the-authenticated-user">Delete social accounts for the authenticated user Documentation</a>
     */
    public void usersDeleteSocialAccountForAuthenticatedUser(UserSocialAccountsBody1 body) throws RestClientException {
        usersDeleteSocialAccountForAuthenticatedUserWithHttpInfo(body);
    }

    /**
     * Delete social accounts for the authenticated user
     * Deletes one or more social accounts from the authenticated user&#x27;s profile.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/social-accounts#delete-social-accounts-for-the-authenticated-user">Delete social accounts for the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteSocialAccountForAuthenticatedUserWithHttpInfo(UserSocialAccountsBody1 body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersDeleteSocialAccountForAuthenticatedUser");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/user/social_accounts").build().toUriString();
        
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
     * Delete an SSH signing key for the authenticated user
     * Deletes an SSH signing key from the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:ssh_signing_key&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param sshSigningKeyId The unique identifier of the SSH signing key. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#delete-an-ssh-signing-key-for-the-authenticated-user">Delete an SSH signing key for the authenticated user Documentation</a>
     */
    public void usersDeleteSshSigningKeyForAuthenticatedUser(Integer sshSigningKeyId) throws RestClientException {
        usersDeleteSshSigningKeyForAuthenticatedUserWithHttpInfo(sshSigningKeyId);
    }

    /**
     * Delete an SSH signing key for the authenticated user
     * Deletes an SSH signing key from the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:ssh_signing_key&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param sshSigningKeyId The unique identifier of the SSH signing key. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#delete-an-ssh-signing-key-for-the-authenticated-user">Delete an SSH signing key for the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> usersDeleteSshSigningKeyForAuthenticatedUserWithHttpInfo(Integer sshSigningKeyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'sshSigningKeyId' is set
        if (sshSigningKeyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'sshSigningKeyId' when calling usersDeleteSshSigningKeyForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("ssh_signing_key_id", sshSigningKeyId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/ssh_signing_keys/{ssh_signing_key_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Follow a user
     * Note that you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP verbs](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;user:follow&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#follow-a-user">Follow a user Documentation</a>
     */
    public void usersFollow(String username) throws RestClientException {
        usersFollowWithHttpInfo(username);
    }

    /**
     * Follow a user
     * Note that you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP verbs](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;user:follow&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#follow-a-user">Follow a user Documentation</a>
     */
    public ResponseEntity<Void> usersFollowWithHttpInfo(String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersFollow");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/user/following/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Get the authenticated user
     * OAuth app tokens and personal access tokens (classic) need the &#x60;read:user&#x60; scope, or the broader &#x60;user&#x60; scope, for this endpoint to return the private user response. The private user response includes additional fields such as &#x60;private_gists&#x60;, &#x60;total_private_repos&#x60;, &#x60;owned_private_repos&#x60;, &#x60;disk_usage&#x60;, &#x60;collaborators&#x60;, and &#x60;two_factor_authentication&#x60;. Tokens without these scopes receive the public user response.  The private and public user response types are unrelated to the [private profile](https://docs.github.com/account-and-profile/concepts/personal-profile#private-profiles) setting. A token without scopes still authenticates as the token&#x27;s owner, so values subject to private profile visibility, such as &#x60;followers&#x60; and &#x60;following&#x60;, may differ from an unauthenticated response.  For enterprise-managed users, if their email is unverified, this endpoint will return a placeholder email in the format &#x60;email+shortcode@domain.com&#x60; instead of their actual email. This placeholder email [may cause issues with some third-party apps](https://github.blog/changelog/2024-08-01-enterprise-managed-user-accounts-now-require-email-verification/). Once the user has [verified their email address](https://docs.github.com/account-and-profile/how-tos/email-preferences/verifying-your-email-address), the endpoint will return their real email.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @return InlineResponse20052
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#get-the-authenticated-user">Get the authenticated user Documentation</a>
     */
    public InlineResponse20052 usersGetAuthenticated() throws RestClientException {
        return usersGetAuthenticatedWithHttpInfo().getBody();
    }

    /**
     * Get the authenticated user
     * OAuth app tokens and personal access tokens (classic) need the &#x60;read:user&#x60; scope, or the broader &#x60;user&#x60; scope, for this endpoint to return the private user response. The private user response includes additional fields such as &#x60;private_gists&#x60;, &#x60;total_private_repos&#x60;, &#x60;owned_private_repos&#x60;, &#x60;disk_usage&#x60;, &#x60;collaborators&#x60;, and &#x60;two_factor_authentication&#x60;. Tokens without these scopes receive the public user response.  The private and public user response types are unrelated to the [private profile](https://docs.github.com/account-and-profile/concepts/personal-profile#private-profiles) setting. A token without scopes still authenticates as the token&#x27;s owner, so values subject to private profile visibility, such as &#x60;followers&#x60; and &#x60;following&#x60;, may differ from an unauthenticated response.  For enterprise-managed users, if their email is unverified, this endpoint will return a placeholder email in the format &#x60;email+shortcode@domain.com&#x60; instead of their actual email. This placeholder email [may cause issues with some third-party apps](https://github.blog/changelog/2024-08-01-enterprise-managed-user-accounts-now-require-email-verification/). Once the user has [verified their email address](https://docs.github.com/account-and-profile/how-tos/email-preferences/verifying-your-email-address), the endpoint will return their real email.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @return ResponseEntity&lt;InlineResponse20052&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#get-the-authenticated-user">Get the authenticated user Documentation</a>
     */
    public ResponseEntity<InlineResponse20052> usersGetAuthenticatedWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user").build().toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20052> returnType = new ParameterizedTypeReference<InlineResponse20052>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a user using their ID
     * Provides publicly available information about someone with a GitHub account. This method takes their durable user &#x60;ID&#x60; instead of their &#x60;login&#x60;, which can change over time.  If you are requesting information about an [Enterprise Managed User](https://docs.github.com/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/about-enterprise-managed-users), or a GitHub App bot that is installed in an organization that uses Enterprise Managed Users, your requests must be authenticated as a user or GitHub App that has access to the organization to view that account&#x27;s information. If you are not authorized, the request will return a &#x60;404 Not Found&#x60; status.  The &#x60;email&#x60; key in the following response is the publicly visible email address from your GitHub [profile page](https://github.com/settings/profile). When setting up your profile, you can select a primary email address to be public which provides an email entry for this endpoint. If you do not set a public email address for &#x60;email&#x60;, then it will have a value of &#x60;null&#x60;. You only see publicly visible email addresses when authenticated with GitHub. For more information, see [Authentication](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#authentication).  The Emails API enables you to list all of your email addresses, and toggle a primary email to be visible publicly. For more information, see [Emails API](https://docs.github.com/rest/users/emails).
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param accountId account_id parameter (required)
     * @return InlineResponse20052
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#get-a-user-using-their-id">Get a user using their ID Documentation</a>
     */
    public InlineResponse20052 usersGetById(Integer accountId) throws RestClientException {
        return usersGetByIdWithHttpInfo(accountId).getBody();
    }

    /**
     * Get a user using their ID
     * Provides publicly available information about someone with a GitHub account. This method takes their durable user &#x60;ID&#x60; instead of their &#x60;login&#x60;, which can change over time.  If you are requesting information about an [Enterprise Managed User](https://docs.github.com/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/about-enterprise-managed-users), or a GitHub App bot that is installed in an organization that uses Enterprise Managed Users, your requests must be authenticated as a user or GitHub App that has access to the organization to view that account&#x27;s information. If you are not authorized, the request will return a &#x60;404 Not Found&#x60; status.  The &#x60;email&#x60; key in the following response is the publicly visible email address from your GitHub [profile page](https://github.com/settings/profile). When setting up your profile, you can select a primary email address to be public which provides an email entry for this endpoint. If you do not set a public email address for &#x60;email&#x60;, then it will have a value of &#x60;null&#x60;. You only see publicly visible email addresses when authenticated with GitHub. For more information, see [Authentication](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#authentication).  The Emails API enables you to list all of your email addresses, and toggle a primary email to be visible publicly. For more information, see [Emails API](https://docs.github.com/rest/users/emails).
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param accountId account_id parameter (required)
     * @return ResponseEntity&lt;InlineResponse20052&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#get-a-user-using-their-id">Get a user using their ID Documentation</a>
     */
    public ResponseEntity<InlineResponse20052> usersGetByIdWithHttpInfo(Integer accountId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'accountId' is set
        if (accountId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'accountId' when calling usersGetById");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("account_id", accountId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/{account_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20052> returnType = new ParameterizedTypeReference<InlineResponse20052>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a user
     * Provides publicly available information about someone with a GitHub account.  If the specified user has a [private profile](https://docs.github.com/account-and-profile/concepts/personal-profile#private-profiles), the &#x60;followers&#x60; and &#x60;following&#x60; values are &#x60;0&#x60; unless the request is authenticated as that user. A request authenticated as the specified user returns the actual values even if the token has no OAuth scopes.  The &#x60;events_url&#x60; value is a URI template. Replace &#x60;{/privacy}&#x60; with &#x60;/public&#x60; to retrieve only public events. Omit it to retrieve public events and, when authenticated as the user, private events. For more information, see \&quot;[List events for the authenticated user](https://docs.github.com/rest/activity/events#list-events-for-the-authenticated-user).\&quot;  If you are requesting information about an [Enterprise Managed User](https://docs.github.com/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/about-enterprise-managed-users), or a GitHub App bot that is installed in an organization that uses Enterprise Managed Users, your requests must be authenticated as a user or GitHub App that has access to the organization to view that account&#x27;s information. If you are not authorized, the request will return a &#x60;404 Not Found&#x60; status.  The &#x60;email&#x60; key in the following response is the publicly visible email address from your GitHub [profile page](https://github.com/settings/profile). When setting up your profile, you can select a primary email address to be public which provides an email entry for this endpoint. If you do not set a public email address for &#x60;email&#x60;, then it will have a value of &#x60;null&#x60;. You only see publicly visible email addresses when authenticated with GitHub. For more information, see [Authentication](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#authentication).  The Emails API enables you to list all of your email addresses, and toggle a primary email to be visible publicly. For more information, see [Emails API](https://docs.github.com/rest/users/emails).
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @return InlineResponse20052
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#get-a-user">Get a user Documentation</a>
     */
    public InlineResponse20052 usersGetByUsername(String username) throws RestClientException {
        return usersGetByUsernameWithHttpInfo(username).getBody();
    }

    /**
     * Get a user
     * Provides publicly available information about someone with a GitHub account.  If the specified user has a [private profile](https://docs.github.com/account-and-profile/concepts/personal-profile#private-profiles), the &#x60;followers&#x60; and &#x60;following&#x60; values are &#x60;0&#x60; unless the request is authenticated as that user. A request authenticated as the specified user returns the actual values even if the token has no OAuth scopes.  The &#x60;events_url&#x60; value is a URI template. Replace &#x60;{/privacy}&#x60; with &#x60;/public&#x60; to retrieve only public events. Omit it to retrieve public events and, when authenticated as the user, private events. For more information, see \&quot;[List events for the authenticated user](https://docs.github.com/rest/activity/events#list-events-for-the-authenticated-user).\&quot;  If you are requesting information about an [Enterprise Managed User](https://docs.github.com/enterprise-cloud@latest/admin/managing-iam/understanding-iam-for-enterprises/about-enterprise-managed-users), or a GitHub App bot that is installed in an organization that uses Enterprise Managed Users, your requests must be authenticated as a user or GitHub App that has access to the organization to view that account&#x27;s information. If you are not authorized, the request will return a &#x60;404 Not Found&#x60; status.  The &#x60;email&#x60; key in the following response is the publicly visible email address from your GitHub [profile page](https://github.com/settings/profile). When setting up your profile, you can select a primary email address to be public which provides an email entry for this endpoint. If you do not set a public email address for &#x60;email&#x60;, then it will have a value of &#x60;null&#x60;. You only see publicly visible email addresses when authenticated with GitHub. For more information, see [Authentication](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#authentication).  The Emails API enables you to list all of your email addresses, and toggle a primary email to be visible publicly. For more information, see [Emails API](https://docs.github.com/rest/users/emails).
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;InlineResponse20052&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#get-a-user">Get a user Documentation</a>
     */
    public ResponseEntity<InlineResponse20052> usersGetByUsernameWithHttpInfo(String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersGetByUsername");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20052> returnType = new ParameterizedTypeReference<InlineResponse20052>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get contextual information for a user
     * Provides hovercard information. You can find out more about someone in relation to their pull requests, issues, repositories, and organizations.    The &#x60;subject_type&#x60; and &#x60;subject_id&#x60; parameters provide context for the person&#x27;s hovercard, which returns more information than without the parameters. For example, if you wanted to find out more about &#x60;octocat&#x60; who owns the &#x60;Spoon-Knife&#x60; repository, you would use a &#x60;subject_type&#x60; value of &#x60;repository&#x60; and a &#x60;subject_id&#x60; value of &#x60;1300192&#x60; (the ID of the &#x60;Spoon-Knife&#x60; repository).  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param username The handle for the GitHub user account. (required)
     * @param subjectType Identifies which additional information you&#x27;d like to receive about the person&#x27;s hovercard. Can be &#x60;organization&#x60;, &#x60;repository&#x60;, &#x60;issue&#x60;, &#x60;pull_request&#x60;. **Required** when using &#x60;subject_id&#x60;. (optional)
     * @param subjectId Uses the ID for the &#x60;subject_type&#x60; you specified. **Required** when using &#x60;subject_type&#x60;. (optional)
     * @return Hovercard
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#get-contextual-information-for-a-user">Get contextual information for a user Documentation</a>
     */
    public Hovercard usersGetContextForUser(String username, String subjectType, String subjectId) throws RestClientException {
        return usersGetContextForUserWithHttpInfo(username, subjectType, subjectId).getBody();
    }

    /**
     * Get contextual information for a user
     * Provides hovercard information. You can find out more about someone in relation to their pull requests, issues, repositories, and organizations.    The &#x60;subject_type&#x60; and &#x60;subject_id&#x60; parameters provide context for the person&#x27;s hovercard, which returns more information than without the parameters. For example, if you wanted to find out more about &#x60;octocat&#x60; who owns the &#x60;Spoon-Knife&#x60; repository, you would use a &#x60;subject_type&#x60; value of &#x60;repository&#x60; and a &#x60;subject_id&#x60; value of &#x60;1300192&#x60; (the ID of the &#x60;Spoon-Knife&#x60; repository).  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param username The handle for the GitHub user account. (required)
     * @param subjectType Identifies which additional information you&#x27;d like to receive about the person&#x27;s hovercard. Can be &#x60;organization&#x60;, &#x60;repository&#x60;, &#x60;issue&#x60;, &#x60;pull_request&#x60;. **Required** when using &#x60;subject_id&#x60;. (optional)
     * @param subjectId Uses the ID for the &#x60;subject_type&#x60; you specified. **Required** when using &#x60;subject_type&#x60;. (optional)
     * @return ResponseEntity&lt;Hovercard&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#get-contextual-information-for-a-user">Get contextual information for a user Documentation</a>
     */
    public ResponseEntity<Hovercard> usersGetContextForUserWithHttpInfo(String username, String subjectType, String subjectId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersGetContextForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/hovercard").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "subject_type", subjectType));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "subject_id", subjectId));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Hovercard> returnType = new ParameterizedTypeReference<Hovercard>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a GPG key for the authenticated user
     * View extended details for a single GPG key.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:gpg_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param gpgKeyId The unique identifier of the GPG key. (required)
     * @return GpgKey
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#get-a-gpg-key-for-the-authenticated-user">Get a GPG key for the authenticated user Documentation</a>
     */
    public GpgKey usersGetGpgKeyForAuthenticatedUser(Integer gpgKeyId) throws RestClientException {
        return usersGetGpgKeyForAuthenticatedUserWithHttpInfo(gpgKeyId).getBody();
    }

    /**
     * Get a GPG key for the authenticated user
     * View extended details for a single GPG key.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:gpg_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param gpgKeyId The unique identifier of the GPG key. (required)
     * @return ResponseEntity&lt;GpgKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#get-a-gpg-key-for-the-authenticated-user">Get a GPG key for the authenticated user Documentation</a>
     */
    public ResponseEntity<GpgKey> usersGetGpgKeyForAuthenticatedUserWithHttpInfo(Integer gpgKeyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'gpgKeyId' is set
        if (gpgKeyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'gpgKeyId' when calling usersGetGpgKeyForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("gpg_key_id", gpgKeyId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/gpg_keys/{gpg_key_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GpgKey> returnType = new ParameterizedTypeReference<GpgKey>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a public SSH key for the authenticated user
     * View extended details for a single public SSH key.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:public_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param keyId The unique identifier of the key. (required)
     * @return Key
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#get-a-public-ssh-key-for-the-authenticated-user">Get a public SSH key for the authenticated user Documentation</a>
     */
    public Key usersGetPublicSshKeyForAuthenticatedUser(Integer keyId) throws RestClientException {
        return usersGetPublicSshKeyForAuthenticatedUserWithHttpInfo(keyId).getBody();
    }

    /**
     * Get a public SSH key for the authenticated user
     * View extended details for a single public SSH key.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:public_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param keyId The unique identifier of the key. (required)
     * @return ResponseEntity&lt;Key&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#get-a-public-ssh-key-for-the-authenticated-user">Get a public SSH key for the authenticated user Documentation</a>
     */
    public ResponseEntity<Key> usersGetPublicSshKeyForAuthenticatedUserWithHttpInfo(Integer keyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'keyId' is set
        if (keyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'keyId' when calling usersGetPublicSshKeyForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("key_id", keyId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/keys/{key_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Key> returnType = new ParameterizedTypeReference<Key>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an SSH signing key for the authenticated user
     * Gets extended details for an SSH signing key.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:ssh_signing_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param sshSigningKeyId The unique identifier of the SSH signing key. (required)
     * @return SshSigningKey
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#get-an-ssh-signing-key-for-the-authenticated-user">Get an SSH signing key for the authenticated user Documentation</a>
     */
    public SshSigningKey usersGetSshSigningKeyForAuthenticatedUser(Integer sshSigningKeyId) throws RestClientException {
        return usersGetSshSigningKeyForAuthenticatedUserWithHttpInfo(sshSigningKeyId).getBody();
    }

    /**
     * Get an SSH signing key for the authenticated user
     * Gets extended details for an SSH signing key.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:ssh_signing_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param sshSigningKeyId The unique identifier of the SSH signing key. (required)
     * @return ResponseEntity&lt;SshSigningKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#get-an-ssh-signing-key-for-the-authenticated-user">Get an SSH signing key for the authenticated user Documentation</a>
     */
    public ResponseEntity<SshSigningKey> usersGetSshSigningKeyForAuthenticatedUserWithHttpInfo(Integer sshSigningKeyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'sshSigningKeyId' is set
        if (sshSigningKeyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'sshSigningKeyId' when calling usersGetSshSigningKeyForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("ssh_signing_key_id", sshSigningKeyId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/ssh_signing_keys/{ssh_signing_key_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<SshSigningKey> returnType = new ParameterizedTypeReference<SshSigningKey>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List users
     * Lists all users, in the order that they signed up on GitHub. This list includes personal user accounts and organization accounts.  Note: Pagination is powered exclusively by the &#x60;since&#x60; parameter. Use the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers) to get the URL for the next page of users.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * @param since A user ID. Only return users with an ID greater than this ID. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#list-users">List users Documentation</a>
     */
    public List<SimpleUser> usersList(Integer since, Integer perPage) throws RestClientException {
        return usersListWithHttpInfo(since, perPage).getBody();
    }

    /**
     * List users
     * Lists all users, in the order that they signed up on GitHub. This list includes personal user accounts and organization accounts.  Note: Pagination is powered exclusively by the &#x60;since&#x60; parameter. Use the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers) to get the URL for the next page of users.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * @param since A user ID. Only return users with an ID greater than this ID. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#list-users">List users Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> usersListWithHttpInfo(Integer since, Integer perPage) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/users").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "since", since));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<SimpleUser>> returnType = new ParameterizedTypeReference<List<SimpleUser>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List attestations
     * List a collection of artifact attestations with a given subject digest that are associated with repositories owned by a user.  The collection of attestations returned by this endpoint is filtered according to the authenticated user&#x27;s permissions; if the authenticated user cannot read a repository, the attestations associated with that repository will not be included in the response. In addition, when using a fine-grained access token the &#x60;attestations:read&#x60; permission is required.  **Please note:** in order to offer meaningful security benefits, an attestation&#x27;s signature and timestamps **must** be cryptographically verified, and the identity of the attestation signer **must** be validated. Attestations can be verified using the [GitHub CLI &#x60;attestation verify&#x60; command](https://cli.github.com/manual/gh_attestation_verify). For more information, see [our guide on how to use artifact attestations to establish a build&#x27;s provenance](https://docs.github.com/actions/security-guides/using-artifact-attestations-to-establish-provenance-for-builds).
     * <p><b>200</b> - Response
     * <p><b>201</b> - Response
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @param subjectDigest Subject Digest (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param predicateType Optional filter for fetching attestations with a given predicate type. This option accepts &#x60;provenance&#x60;, &#x60;sbom&#x60;, &#x60;release&#x60;, or freeform text for custom predicate types. (optional)
     * @return InlineResponse20037
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#list-attestations">List attestations Documentation</a>
     */
    public InlineResponse20037 usersListAttestations(String username, String subjectDigest, Integer perPage, String before, String after, String predicateType) throws RestClientException {
        return usersListAttestationsWithHttpInfo(username, subjectDigest, perPage, before, after, predicateType).getBody();
    }

    /**
     * List attestations
     * List a collection of artifact attestations with a given subject digest that are associated with repositories owned by a user.  The collection of attestations returned by this endpoint is filtered according to the authenticated user&#x27;s permissions; if the authenticated user cannot read a repository, the attestations associated with that repository will not be included in the response. In addition, when using a fine-grained access token the &#x60;attestations:read&#x60; permission is required.  **Please note:** in order to offer meaningful security benefits, an attestation&#x27;s signature and timestamps **must** be cryptographically verified, and the identity of the attestation signer **must** be validated. Attestations can be verified using the [GitHub CLI &#x60;attestation verify&#x60; command](https://cli.github.com/manual/gh_attestation_verify). For more information, see [our guide on how to use artifact attestations to establish a build&#x27;s provenance](https://docs.github.com/actions/security-guides/using-artifact-attestations-to-establish-provenance-for-builds).
     * <p><b>200</b> - Response
     * <p><b>201</b> - Response
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @param subjectDigest Subject Digest (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param predicateType Optional filter for fetching attestations with a given predicate type. This option accepts &#x60;provenance&#x60;, &#x60;sbom&#x60;, &#x60;release&#x60;, or freeform text for custom predicate types. (optional)
     * @return ResponseEntity&lt;InlineResponse20037&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#list-attestations">List attestations Documentation</a>
     */
    public ResponseEntity<InlineResponse20037> usersListAttestationsWithHttpInfo(String username, String subjectDigest, Integer perPage, String before, String after, String predicateType) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersListAttestations");
        }
        // verify the required parameter 'subjectDigest' is set
        if (subjectDigest == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'subjectDigest' when calling usersListAttestations");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        uriVariables.put("subject_digest", subjectDigest);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/attestations/{subject_digest}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "predicate_type", predicateType));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20037> returnType = new ParameterizedTypeReference<InlineResponse20037>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List attestations by bulk subject digests
     * List a collection of artifact attestations associated with any entry in a list of subject digests owned by a user.  The collection of attestations returned by this endpoint is filtered according to the authenticated user&#x27;s permissions; if the authenticated user cannot read a repository, the attestations associated with that repository will not be included in the response. In addition, when using a fine-grained access token the &#x60;attestations:read&#x60; permission is required.  **Please note:** in order to offer meaningful security benefits, an attestation&#x27;s signature and timestamps **must** be cryptographically verified, and the identity of the attestation signer **must** be validated. Attestations can be verified using the [GitHub CLI &#x60;attestation verify&#x60; command](https://cli.github.com/manual/gh_attestation_verify). For more information, see [our guide on how to use artifact attestations to establish a build&#x27;s provenance](https://docs.github.com/actions/security-guides/using-artifact-attestations-to-establish-provenance-for-builds).
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return InlineResponse20026
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#list-attestations-by-bulk-subject-digests">List attestations by bulk subject digests Documentation</a>
     */
    public InlineResponse20026 usersListAttestationsBulk(AttestationsBulklistBody1 body, String username, Integer perPage, String before, String after) throws RestClientException {
        return usersListAttestationsBulkWithHttpInfo(body, username, perPage, before, after).getBody();
    }

    /**
     * List attestations by bulk subject digests
     * List a collection of artifact attestations associated with any entry in a list of subject digests owned by a user.  The collection of attestations returned by this endpoint is filtered according to the authenticated user&#x27;s permissions; if the authenticated user cannot read a repository, the attestations associated with that repository will not be included in the response. In addition, when using a fine-grained access token the &#x60;attestations:read&#x60; permission is required.  **Please note:** in order to offer meaningful security benefits, an attestation&#x27;s signature and timestamps **must** be cryptographically verified, and the identity of the attestation signer **must** be validated. Attestations can be verified using the [GitHub CLI &#x60;attestation verify&#x60; command](https://cli.github.com/manual/gh_attestation_verify). For more information, see [our guide on how to use artifact attestations to establish a build&#x27;s provenance](https://docs.github.com/actions/security-guides/using-artifact-attestations-to-establish-provenance-for-builds).
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return ResponseEntity&lt;InlineResponse20026&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/attestations#list-attestations-by-bulk-subject-digests">List attestations by bulk subject digests Documentation</a>
     */
    public ResponseEntity<InlineResponse20026> usersListAttestationsBulkWithHttpInfo(AttestationsBulklistBody1 body, String username, Integer perPage, String before, String after) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersListAttestationsBulk");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersListAttestationsBulk");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/attestations/bulk-list").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20026> returnType = new ParameterizedTypeReference<InlineResponse20026>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List users blocked by the authenticated user
     * List the users you&#x27;ve blocked on your personal account.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/blocking#list-users-blocked-by-the-authenticated-user">List users blocked by the authenticated user Documentation</a>
     */
    public List<SimpleUser> usersListBlockedByAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListBlockedByAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List users blocked by the authenticated user
     * List the users you&#x27;ve blocked on your personal account.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/blocking#list-users-blocked-by-the-authenticated-user">List users blocked by the authenticated user Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> usersListBlockedByAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/blocks").build().toUriString();
        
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

        ParameterizedTypeReference<List<SimpleUser>> returnType = new ParameterizedTypeReference<List<SimpleUser>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List email addresses for the authenticated user
     * Lists all of your email addresses, and specifies which one is visible to the public.  OAuth app tokens and personal access tokens (classic) need the &#x60;user:email&#x60; scope to use this endpoint.  For enterprise-managed users, if their email is unverified, this endpoint will return a placeholder email in the format &#x60;email+shortcode@domain.com&#x60; instead of their actual email. This placeholder email [may cause issues with some third-party apps](https://github.blog/changelog/2024-08-01-enterprise-managed-user-accounts-now-require-email-verification/). Once the user has [verified their email address](https://docs.github.com/account-and-profile/how-tos/email-preferences/verifying-your-email-address), the endpoint will return their real email.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Email&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#list-email-addresses-for-the-authenticated-user">List email addresses for the authenticated user Documentation</a>
     */
    public List<Email> usersListEmailsForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListEmailsForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List email addresses for the authenticated user
     * Lists all of your email addresses, and specifies which one is visible to the public.  OAuth app tokens and personal access tokens (classic) need the &#x60;user:email&#x60; scope to use this endpoint.  For enterprise-managed users, if their email is unverified, this endpoint will return a placeholder email in the format &#x60;email+shortcode@domain.com&#x60; instead of their actual email. This placeholder email [may cause issues with some third-party apps](https://github.blog/changelog/2024-08-01-enterprise-managed-user-accounts-now-require-email-verification/). Once the user has [verified their email address](https://docs.github.com/account-and-profile/how-tos/email-preferences/verifying-your-email-address), the endpoint will return their real email.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Email&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#list-email-addresses-for-the-authenticated-user">List email addresses for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<Email>> usersListEmailsForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/emails").build().toUriString();
        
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

        ParameterizedTypeReference<List<Email>> returnType = new ParameterizedTypeReference<List<Email>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List the people the authenticated user follows
     * Lists the people who the authenticated user follows.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#list-the-people-the-authenticated-user-follows">List the people the authenticated user follows Documentation</a>
     */
    public List<SimpleUser> usersListFollowedByAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListFollowedByAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List the people the authenticated user follows
     * Lists the people who the authenticated user follows.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#list-the-people-the-authenticated-user-follows">List the people the authenticated user follows Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> usersListFollowedByAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/following").build().toUriString();
        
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

        ParameterizedTypeReference<List<SimpleUser>> returnType = new ParameterizedTypeReference<List<SimpleUser>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List followers of the authenticated user
     * Lists the people following the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#list-followers-of-the-authenticated-user">List followers of the authenticated user Documentation</a>
     */
    public List<SimpleUser> usersListFollowersForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListFollowersForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List followers of the authenticated user
     * Lists the people following the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#list-followers-of-the-authenticated-user">List followers of the authenticated user Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> usersListFollowersForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/followers").build().toUriString();
        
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

        ParameterizedTypeReference<List<SimpleUser>> returnType = new ParameterizedTypeReference<List<SimpleUser>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List followers of a user
     * Lists the people following the specified user.  If the specified user has a [private profile](https://docs.github.com/account-and-profile/concepts/personal-profile#private-profiles), this endpoint returns an empty list unless the request is authenticated as that user. A request authenticated as the specified user returns the list even if the token has no OAuth scopes.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#list-followers-of-a-user">List followers of a user Documentation</a>
     */
    public List<SimpleUser> usersListFollowersForUser(String username, Integer perPage, Integer page) throws RestClientException {
        return usersListFollowersForUserWithHttpInfo(username, perPage, page).getBody();
    }

    /**
     * List followers of a user
     * Lists the people following the specified user.  If the specified user has a [private profile](https://docs.github.com/account-and-profile/concepts/personal-profile#private-profiles), this endpoint returns an empty list unless the request is authenticated as that user. A request authenticated as the specified user returns the list even if the token has no OAuth scopes.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#list-followers-of-a-user">List followers of a user Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> usersListFollowersForUserWithHttpInfo(String username, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersListFollowersForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/followers").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<SimpleUser>> returnType = new ParameterizedTypeReference<List<SimpleUser>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List the people a user follows
     * Lists the people who the specified user follows.  If the specified user has a [private profile](https://docs.github.com/account-and-profile/concepts/personal-profile#private-profiles), this endpoint returns an empty list unless the request is authenticated as that user. A request authenticated as the specified user returns the list even if the token has no OAuth scopes.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#list-the-people-a-user-follows">List the people a user follows Documentation</a>
     */
    public List<SimpleUser> usersListFollowingForUser(String username, Integer perPage, Integer page) throws RestClientException {
        return usersListFollowingForUserWithHttpInfo(username, perPage, page).getBody();
    }

    /**
     * List the people a user follows
     * Lists the people who the specified user follows.  If the specified user has a [private profile](https://docs.github.com/account-and-profile/concepts/personal-profile#private-profiles), this endpoint returns an empty list unless the request is authenticated as that user. A request authenticated as the specified user returns the list even if the token has no OAuth scopes.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#list-the-people-a-user-follows">List the people a user follows Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> usersListFollowingForUserWithHttpInfo(String username, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersListFollowingForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/following").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<SimpleUser>> returnType = new ParameterizedTypeReference<List<SimpleUser>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List GPG keys for the authenticated user
     * Lists the current user&#x27;s GPG keys.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:gpg_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;GpgKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#list-gpg-keys-for-the-authenticated-user">List GPG keys for the authenticated user Documentation</a>
     */
    public List<GpgKey> usersListGpgKeysForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListGpgKeysForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List GPG keys for the authenticated user
     * Lists the current user&#x27;s GPG keys.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:gpg_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;GpgKey&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#list-gpg-keys-for-the-authenticated-user">List GPG keys for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<GpgKey>> usersListGpgKeysForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/gpg_keys").build().toUriString();
        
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

        ParameterizedTypeReference<List<GpgKey>> returnType = new ParameterizedTypeReference<List<GpgKey>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List GPG keys for a user
     * Lists the GPG keys for a user. This information is accessible by anyone.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;GpgKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#list-gpg-keys-for-a-user">List GPG keys for a user Documentation</a>
     */
    public List<GpgKey> usersListGpgKeysForUser(String username, Integer perPage, Integer page) throws RestClientException {
        return usersListGpgKeysForUserWithHttpInfo(username, perPage, page).getBody();
    }

    /**
     * List GPG keys for a user
     * Lists the GPG keys for a user. This information is accessible by anyone.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;GpgKey&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/gpg-keys#list-gpg-keys-for-a-user">List GPG keys for a user Documentation</a>
     */
    public ResponseEntity<List<GpgKey>> usersListGpgKeysForUserWithHttpInfo(String username, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersListGpgKeysForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/gpg_keys").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<GpgKey>> returnType = new ParameterizedTypeReference<List<GpgKey>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue fields
     * Lists all issue fields for the authenticated user. OAuth app tokens and personal access tokens (classic) need the &#x60;read:user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @return List&lt;UserIssueField&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-fields#list-issue-fields">List issue fields Documentation</a>
     */
    public List<UserIssueField> usersListIssueFieldsForAuthenticatedUser() throws RestClientException {
        return usersListIssueFieldsForAuthenticatedUserWithHttpInfo().getBody();
    }

    /**
     * List issue fields
     * Lists all issue fields for the authenticated user. OAuth app tokens and personal access tokens (classic) need the &#x60;read:user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @return ResponseEntity&lt;List&lt;UserIssueField&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-fields#list-issue-fields">List issue fields Documentation</a>
     */
    public ResponseEntity<List<UserIssueField>> usersListIssueFieldsForAuthenticatedUserWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/issue-fields").build().toUriString();
        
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

        ParameterizedTypeReference<List<UserIssueField>> returnType = new ParameterizedTypeReference<List<UserIssueField>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue types
     * Lists all issue types for the authenticated user. OAuth app tokens and personal access tokens (classic) need the &#x60;read:user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @return List&lt;IssueType&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-types#list-issue-types">List issue types Documentation</a>
     */
    public List<IssueType> usersListIssueTypesForAuthenticatedUser() throws RestClientException {
        return usersListIssueTypesForAuthenticatedUserWithHttpInfo().getBody();
    }

    /**
     * List issue types
     * Lists all issue types for the authenticated user. OAuth app tokens and personal access tokens (classic) need the &#x60;read:user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @return ResponseEntity&lt;List&lt;IssueType&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-types#list-issue-types">List issue types Documentation</a>
     */
    public ResponseEntity<List<IssueType>> usersListIssueTypesForAuthenticatedUserWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/issue-types").build().toUriString();
        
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

        ParameterizedTypeReference<List<IssueType>> returnType = new ParameterizedTypeReference<List<IssueType>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List public email addresses for the authenticated user
     * Lists your publicly visible email address, which you can set with the [Set primary email visibility for the authenticated user](https://docs.github.com/rest/users/emails#set-primary-email-visibility-for-the-authenticated-user) endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;user:email&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Email&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#list-public-email-addresses-for-the-authenticated-user">List public email addresses for the authenticated user Documentation</a>
     */
    public List<Email> usersListPublicEmailsForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListPublicEmailsForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List public email addresses for the authenticated user
     * Lists your publicly visible email address, which you can set with the [Set primary email visibility for the authenticated user](https://docs.github.com/rest/users/emails#set-primary-email-visibility-for-the-authenticated-user) endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;user:email&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Email&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#list-public-email-addresses-for-the-authenticated-user">List public email addresses for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<Email>> usersListPublicEmailsForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/public_emails").build().toUriString();
        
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

        ParameterizedTypeReference<List<Email>> returnType = new ParameterizedTypeReference<List<Email>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List public keys for a user
     * Lists the _verified_ public SSH keys for a user. This is accessible by anyone.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;KeySimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#list-public-keys-for-a-user">List public keys for a user Documentation</a>
     */
    public List<KeySimple> usersListPublicKeysForUser(String username, Integer perPage, Integer page) throws RestClientException {
        return usersListPublicKeysForUserWithHttpInfo(username, perPage, page).getBody();
    }

    /**
     * List public keys for a user
     * Lists the _verified_ public SSH keys for a user. This is accessible by anyone.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;KeySimple&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#list-public-keys-for-a-user">List public keys for a user Documentation</a>
     */
    public ResponseEntity<List<KeySimple>> usersListPublicKeysForUserWithHttpInfo(String username, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersListPublicKeysForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/keys").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<KeySimple>> returnType = new ParameterizedTypeReference<List<KeySimple>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List public SSH keys for the authenticated user
     * Lists the public SSH keys for the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:public_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Key&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#list-public-ssh-keys-for-the-authenticated-user">List public SSH keys for the authenticated user Documentation</a>
     */
    public List<Key> usersListPublicSshKeysForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListPublicSshKeysForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List public SSH keys for the authenticated user
     * Lists the public SSH keys for the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:public_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Key&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/keys#list-public-ssh-keys-for-the-authenticated-user">List public SSH keys for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<Key>> usersListPublicSshKeysForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/keys").build().toUriString();
        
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

        ParameterizedTypeReference<List<Key>> returnType = new ParameterizedTypeReference<List<Key>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List social accounts for the authenticated user
     * Lists all of your social accounts.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SocialAccount&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/social-accounts#list-social-accounts-for-the-authenticated-user">List social accounts for the authenticated user Documentation</a>
     */
    public List<SocialAccount> usersListSocialAccountsForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListSocialAccountsForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List social accounts for the authenticated user
     * Lists all of your social accounts.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SocialAccount&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/social-accounts#list-social-accounts-for-the-authenticated-user">List social accounts for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<SocialAccount>> usersListSocialAccountsForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/social_accounts").build().toUriString();
        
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

        ParameterizedTypeReference<List<SocialAccount>> returnType = new ParameterizedTypeReference<List<SocialAccount>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List social accounts for a user
     * Lists social media accounts for a user. This endpoint is accessible by anyone.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SocialAccount&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/social-accounts#list-social-accounts-for-a-user">List social accounts for a user Documentation</a>
     */
    public List<SocialAccount> usersListSocialAccountsForUser(String username, Integer perPage, Integer page) throws RestClientException {
        return usersListSocialAccountsForUserWithHttpInfo(username, perPage, page).getBody();
    }

    /**
     * List social accounts for a user
     * Lists social media accounts for a user. This endpoint is accessible by anyone.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SocialAccount&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/social-accounts#list-social-accounts-for-a-user">List social accounts for a user Documentation</a>
     */
    public ResponseEntity<List<SocialAccount>> usersListSocialAccountsForUserWithHttpInfo(String username, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersListSocialAccountsForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/social_accounts").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<SocialAccount>> returnType = new ParameterizedTypeReference<List<SocialAccount>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List SSH signing keys for the authenticated user
     * Lists the SSH signing keys for the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:ssh_signing_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SshSigningKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#list-ssh-signing-keys-for-the-authenticated-user">List SSH signing keys for the authenticated user Documentation</a>
     */
    public List<SshSigningKey> usersListSshSigningKeysForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return usersListSshSigningKeysForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List SSH signing keys for the authenticated user
     * Lists the SSH signing keys for the authenticated user&#x27;s GitHub account.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:ssh_signing_key&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SshSigningKey&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#list-ssh-signing-keys-for-the-authenticated-user">List SSH signing keys for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<SshSigningKey>> usersListSshSigningKeysForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/ssh_signing_keys").build().toUriString();
        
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

        ParameterizedTypeReference<List<SshSigningKey>> returnType = new ParameterizedTypeReference<List<SshSigningKey>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List SSH signing keys for a user
     * Lists the SSH signing keys for a user. This operation is accessible by anyone.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SshSigningKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#list-ssh-signing-keys-for-a-user">List SSH signing keys for a user Documentation</a>
     */
    public List<SshSigningKey> usersListSshSigningKeysForUser(String username, Integer perPage, Integer page) throws RestClientException {
        return usersListSshSigningKeysForUserWithHttpInfo(username, perPage, page).getBody();
    }

    /**
     * List SSH signing keys for a user
     * Lists the SSH signing keys for a user. This operation is accessible by anyone.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SshSigningKey&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/ssh-signing-keys#list-ssh-signing-keys-for-a-user">List SSH signing keys for a user Documentation</a>
     */
    public ResponseEntity<List<SshSigningKey>> usersListSshSigningKeysForUserWithHttpInfo(String username, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersListSshSigningKeysForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/ssh_signing_keys").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<SshSigningKey>> returnType = new ParameterizedTypeReference<List<SshSigningKey>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set primary email visibility for the authenticated user
     * Sets the visibility for your primary email addresses.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @return List&lt;Email&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#set-primary-email-visibility-for-the-authenticated-user">Set primary email visibility for the authenticated user Documentation</a>
     */
    public List<Email> usersSetPrimaryEmailVisibilityForAuthenticatedUser(EmailVisibilityBody body) throws RestClientException {
        return usersSetPrimaryEmailVisibilityForAuthenticatedUserWithHttpInfo(body).getBody();
    }

    /**
     * Set primary email visibility for the authenticated user
     * Sets the visibility for your primary email addresses.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @return ResponseEntity&lt;List&lt;Email&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/emails#set-primary-email-visibility-for-the-authenticated-user">Set primary email visibility for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<Email>> usersSetPrimaryEmailVisibilityForAuthenticatedUserWithHttpInfo(EmailVisibilityBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersSetPrimaryEmailVisibilityForAuthenticatedUser");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/user/email/visibility").build().toUriString();
        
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

        ParameterizedTypeReference<List<Email>> returnType = new ParameterizedTypeReference<List<Email>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Unblock a user
     * Unblocks the given user and returns a 204.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/blocking#unblock-a-user">Unblock a user Documentation</a>
     */
    public void usersUnblock(String username) throws RestClientException {
        usersUnblockWithHttpInfo(username);
    }

    /**
     * Unblock a user
     * Unblocks the given user and returns a 204.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/blocking#unblock-a-user">Unblock a user Documentation</a>
     */
    public ResponseEntity<Void> usersUnblockWithHttpInfo(String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersUnblock");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/user/blocks/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Unfollow a user
     * OAuth app tokens and personal access tokens (classic) need the &#x60;user:follow&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#unfollow-a-user">Unfollow a user Documentation</a>
     */
    public void usersUnfollow(String username) throws RestClientException {
        usersUnfollowWithHttpInfo(username);
    }

    /**
     * Unfollow a user
     * OAuth app tokens and personal access tokens (classic) need the &#x60;user:follow&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/followers#unfollow-a-user">Unfollow a user Documentation</a>
     */
    public ResponseEntity<Void> usersUnfollowWithHttpInfo(String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling usersUnfollow");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/user/following/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Update the authenticated user
     * **Note:** If your email is set to private and you send an &#x60;email&#x60; parameter as part of this request to update your profile, your privacy settings are still enforced: the email address will not be displayed on your public profile or via the API.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (optional)
     * @return PrivateUser
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#update-the-authenticated-user">Update the authenticated user Documentation</a>
     */
    public PrivateUser usersUpdateAuthenticated(UserBody body) throws RestClientException {
        return usersUpdateAuthenticatedWithHttpInfo(body).getBody();
    }

    /**
     * Update the authenticated user
     * **Note:** If your email is set to private and you send an &#x60;email&#x60; parameter as part of this request to update your profile, your privacy settings are still enforced: the email address will not be displayed on your public profile or via the API.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (optional)
     * @return ResponseEntity&lt;PrivateUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/users#update-the-authenticated-user">Update the authenticated user Documentation</a>
     */
    public ResponseEntity<PrivateUser> usersUpdateAuthenticatedWithHttpInfo(UserBody body) throws RestClientException {
        Object postBody = body;
        String localVarPath = UriComponentsBuilder.fromPath("/user").build().toUriString();
        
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

        ParameterizedTypeReference<PrivateUser> returnType = new ParameterizedTypeReference<PrivateUser>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update an issue field
     * Updates an issue field for the authenticated user.  The authenticated user must own the issue field. OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @return UserIssueField
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-fields#update-an-issue-field">Update an issue field Documentation</a>
     */
    public UserIssueField usersUpdateIssueFieldForAuthenticatedUser(UserUpdateIssueField body, Integer issueFieldId) throws RestClientException {
        return usersUpdateIssueFieldForAuthenticatedUserWithHttpInfo(body, issueFieldId).getBody();
    }

    /**
     * Update an issue field
     * Updates an issue field for the authenticated user.  The authenticated user must own the issue field. OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @return ResponseEntity&lt;UserIssueField&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-fields#update-an-issue-field">Update an issue field Documentation</a>
     */
    public ResponseEntity<UserIssueField> usersUpdateIssueFieldForAuthenticatedUserWithHttpInfo(UserUpdateIssueField body, Integer issueFieldId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersUpdateIssueFieldForAuthenticatedUser");
        }
        // verify the required parameter 'issueFieldId' is set
        if (issueFieldId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueFieldId' when calling usersUpdateIssueFieldForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("issue_field_id", issueFieldId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/issue-fields/{issue_field_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<UserIssueField> returnType = new ParameterizedTypeReference<UserIssueField>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update an issue type
     * Updates an issue type for the authenticated user.  The authenticated user must own the issue type. OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param issueTypeId The unique identifier of the issue type. (required)
     * @return IssueType
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-types#update-an-issue-type">Update an issue type Documentation</a>
     */
    public IssueType usersUpdateIssueTypeForAuthenticatedUser(IssueTypeRequest body, Integer issueTypeId) throws RestClientException {
        return usersUpdateIssueTypeForAuthenticatedUserWithHttpInfo(body, issueTypeId).getBody();
    }

    /**
     * Update an issue type
     * Updates an issue type for the authenticated user.  The authenticated user must own the issue type. OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param issueTypeId The unique identifier of the issue type. (required)
     * @return ResponseEntity&lt;IssueType&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/users/issue-types#update-an-issue-type">Update an issue type Documentation</a>
     */
    public ResponseEntity<IssueType> usersUpdateIssueTypeForAuthenticatedUserWithHttpInfo(IssueTypeRequest body, Integer issueTypeId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling usersUpdateIssueTypeForAuthenticatedUser");
        }
        // verify the required parameter 'issueTypeId' is set
        if (issueTypeId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueTypeId' when calling usersUpdateIssueTypeForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("issue_type_id", issueTypeId);
        String localVarPath = UriComponentsBuilder.fromPath("/user/issue-types/{issue_type_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueType> returnType = new ParameterizedTypeReference<IssueType>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
