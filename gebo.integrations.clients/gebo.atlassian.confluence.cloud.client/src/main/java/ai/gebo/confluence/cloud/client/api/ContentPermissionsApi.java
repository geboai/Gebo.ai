package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.ContentPermissionErrorResponse;
import ai.gebo.confluence.cloud.client.model.ContentPermissionsRequest;
import ai.gebo.confluence.cloud.client.model.ContentPermissionsResponse;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultContentPermissionOutput;
import ai.gebo.confluence.cloud.client.model.RestrictionStateResponse;
import ai.gebo.confluence.cloud.client.model.SetPageRestrictionStateRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient.ResponseSpec;
import org.springframework.web.client.RestClientResponseException;

@jakarta.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.28.0")
public class ContentPermissionsApi {
    private ApiClient apiClient;

    public ContentPermissionsApi() {
        this(new ApiClient());
    }

    public ContentPermissionsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Add blog post permissions
     * Adds or replaces direct content permissions for the specified principals on a blog post. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec addBlogPostPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling addBlogPostPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling addBlogPostPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/permissions", HttpMethod.POST, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Add blog post permissions
     * Adds or replaces direct content permissions for the specified principals on a blog post. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse addBlogPostPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addBlogPostPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Add blog post permissions
     * Adds or replaces direct content permissions for the specified principals on a blog post. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> addBlogPostPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addBlogPostPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Add blog post permissions
     * Adds or replaces direct content permissions for the specified principals on a blog post. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec addBlogPostPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return addBlogPostPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Add database permissions
     * Adds or replaces direct content permissions for the specified principals on a database. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec addDatabasePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling addDatabasePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling addDatabasePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/permissions", HttpMethod.POST, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Add database permissions
     * Adds or replaces direct content permissions for the specified principals on a database. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse addDatabasePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addDatabasePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Add database permissions
     * Adds or replaces direct content permissions for the specified principals on a database. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> addDatabasePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addDatabasePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Add database permissions
     * Adds or replaces direct content permissions for the specified principals on a database. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec addDatabasePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return addDatabasePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Add folder permissions
     * Adds or replaces direct content permissions for the specified principals on a folder. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec addFolderPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling addFolderPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling addFolderPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/permissions", HttpMethod.POST, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Add folder permissions
     * Adds or replaces direct content permissions for the specified principals on a folder. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse addFolderPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addFolderPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Add folder permissions
     * Adds or replaces direct content permissions for the specified principals on a folder. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> addFolderPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addFolderPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Add folder permissions
     * Adds or replaces direct content permissions for the specified principals on a folder. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec addFolderPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return addFolderPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Add page permissions
     * Adds or replaces direct content permissions for the specified principals on a page. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec addPagePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling addPagePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling addPagePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/permissions", HttpMethod.POST, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Add page permissions
     * Adds or replaces direct content permissions for the specified principals on a page. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse addPagePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addPagePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Add page permissions
     * Adds or replaces direct content permissions for the specified principals on a page. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> addPagePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addPagePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Add page permissions
     * Adds or replaces direct content permissions for the specified principals on a page. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec addPagePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return addPagePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Add slide permissions
     * Adds or replaces direct content permissions for the specified principals on a slide. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec addSlidePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling addSlidePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling addSlidePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/slides/{id}/permissions", HttpMethod.POST, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Add slide permissions
     * Adds or replaces direct content permissions for the specified principals on a slide. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse addSlidePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addSlidePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Add slide permissions
     * Adds or replaces direct content permissions for the specified principals on a slide. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> addSlidePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addSlidePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Add slide permissions
     * Adds or replaces direct content permissions for the specified principals on a slide. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec addSlidePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return addSlidePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Add whiteboard permissions
     * Adds or replaces direct content permissions for the specified principals on a whiteboard. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec addWhiteboardPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling addWhiteboardPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling addWhiteboardPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/permissions", HttpMethod.POST, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Add whiteboard permissions
     * Adds or replaces direct content permissions for the specified principals on a whiteboard. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse addWhiteboardPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addWhiteboardPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Add whiteboard permissions
     * Adds or replaces direct content permissions for the specified principals on a whiteboard. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> addWhiteboardPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return addWhiteboardPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Add whiteboard permissions
     * Adds or replaces direct content permissions for the specified principals on a whiteboard. Permissions for other principals are preserved; use &#x60;PUT&#x60; to replace all permissions at once.  A principal can hold only one &#x60;read&#x60; or &#x60;update&#x60; permission. Adding &#x60;read&#x60; for a principal that currently has &#x60;update&#x60; downgrades that principal to &#x60;read&#x60;; adding &#x60;update&#x60; upgrades them. If the same request contains both operations for a principal, &#x60;update&#x60; takes precedence.  Reasserting a principal&#39;s existing permission is idempotent and returns a successful response without creating a duplicate entry.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully added.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec addWhiteboardPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return addWhiteboardPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Delete blog post permissions
     * Deletes direct content permissions from a blog post. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteBlogPostPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteBlogPostPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/permissions", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete blog post permissions
     * Deletes direct content permissions from a blog post. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteBlogPostPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteBlogPostPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Delete blog post permissions
     * Deletes direct content permissions from a blog post. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteBlogPostPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteBlogPostPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Delete blog post permissions
     * Deletes direct content permissions from a blog post. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteBlogPostPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return deleteBlogPostPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout);
    }

    /**
     * Delete database permissions
     * Deletes direct content permissions from a database. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteDatabasePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteDatabasePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/permissions", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete database permissions
     * Deletes direct content permissions from a database. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteDatabasePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteDatabasePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Delete database permissions
     * Deletes direct content permissions from a database. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteDatabasePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteDatabasePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Delete database permissions
     * Deletes direct content permissions from a database. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteDatabasePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return deleteDatabasePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout);
    }

    /**
     * Delete folder permissions
     * Deletes direct content permissions from a folder. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteFolderPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteFolderPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/permissions", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete folder permissions
     * Deletes direct content permissions from a folder. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteFolderPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteFolderPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Delete folder permissions
     * Deletes direct content permissions from a folder. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteFolderPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteFolderPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Delete folder permissions
     * Deletes direct content permissions from a folder. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteFolderPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return deleteFolderPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout);
    }

    /**
     * Delete page permissions
     * Deletes direct content permissions from a page. Filters narrow the deletion scope; omitting all filters deletes all direct permissions.  The following filter combinations are supported: - No filters: deletes all direct permissions. - &#x60;principal-type&#x60; + &#x60;principal-id&#x60;: deletes the principal&#39;s direct &#x60;read&#x60; or &#x60;update&#x60; permission. - &#x60;operation&#x60; + &#x60;principal-type&#x60; + &#x60;principal-id&#x60;: deletes the permission only when its operation matches.  Providing &#x60;operation&#x60; without &#x60;principal-type&#x60;/&#x60;principal-id&#x60;, or providing only one of &#x60;principal-type&#x60;/&#x60;principal-id&#x60;, returns a 400 error.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deletePagePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deletePagePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/permissions", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete page permissions
     * Deletes direct content permissions from a page. Filters narrow the deletion scope; omitting all filters deletes all direct permissions.  The following filter combinations are supported: - No filters: deletes all direct permissions. - &#x60;principal-type&#x60; + &#x60;principal-id&#x60;: deletes the principal&#39;s direct &#x60;read&#x60; or &#x60;update&#x60; permission. - &#x60;operation&#x60; + &#x60;principal-type&#x60; + &#x60;principal-id&#x60;: deletes the permission only when its operation matches.  Providing &#x60;operation&#x60; without &#x60;principal-type&#x60;/&#x60;principal-id&#x60;, or providing only one of &#x60;principal-type&#x60;/&#x60;principal-id&#x60;, returns a 400 error.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deletePagePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deletePagePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Delete page permissions
     * Deletes direct content permissions from a page. Filters narrow the deletion scope; omitting all filters deletes all direct permissions.  The following filter combinations are supported: - No filters: deletes all direct permissions. - &#x60;principal-type&#x60; + &#x60;principal-id&#x60;: deletes the principal&#39;s direct &#x60;read&#x60; or &#x60;update&#x60; permission. - &#x60;operation&#x60; + &#x60;principal-type&#x60; + &#x60;principal-id&#x60;: deletes the permission only when its operation matches.  Providing &#x60;operation&#x60; without &#x60;principal-type&#x60;/&#x60;principal-id&#x60;, or providing only one of &#x60;principal-type&#x60;/&#x60;principal-id&#x60;, returns a 400 error.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deletePagePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deletePagePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Delete page permissions
     * Deletes direct content permissions from a page. Filters narrow the deletion scope; omitting all filters deletes all direct permissions.  The following filter combinations are supported: - No filters: deletes all direct permissions. - &#x60;principal-type&#x60; + &#x60;principal-id&#x60;: deletes the principal&#39;s direct &#x60;read&#x60; or &#x60;update&#x60; permission. - &#x60;operation&#x60; + &#x60;principal-type&#x60; + &#x60;principal-id&#x60;: deletes the permission only when its operation matches.  Providing &#x60;operation&#x60; without &#x60;principal-type&#x60;/&#x60;principal-id&#x60;, or providing only one of &#x60;principal-type&#x60;/&#x60;principal-id&#x60;, returns a 400 error.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deletePagePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return deletePagePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout);
    }

    /**
     * Delete slide permissions
     * Deletes direct content permissions from a slide. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteSlidePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteSlidePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/slides/{id}/permissions", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete slide permissions
     * Deletes direct content permissions from a slide. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteSlidePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteSlidePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Delete slide permissions
     * Deletes direct content permissions from a slide. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteSlidePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteSlidePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Delete slide permissions
     * Deletes direct content permissions from a slide. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteSlidePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return deleteSlidePermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout);
    }

    /**
     * Delete whiteboard permissions
     * Deletes direct content permissions from a whiteboard. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteWhiteboardPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteWhiteboardPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/permissions", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete whiteboard permissions
     * Deletes direct content permissions from a whiteboard. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteWhiteboardPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteWhiteboardPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Delete whiteboard permissions
     * Deletes direct content permissions from a whiteboard. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteWhiteboardPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteWhiteboardPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Delete whiteboard permissions
     * Deletes direct content permissions from a whiteboard. See &#x60;DELETE /pages/{id}/permissions&#x60; for filter semantics.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>204</b> - Returned if the permissions are successfully deleted.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - Only one of &#x60;principal-type&#x60; and &#x60;principal-id&#x60; is supplied, or &#x60;operation&#x60; is supplied without both principal filters. Omit all   filters, supply both principal filters, or supply all three filters. - The deletion would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Preserve edit   access, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and self-lockout return &#x60;BAD_REQUEST&#x60;. Parameter type validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param operation Filter by operation. Must be provided together with &#x60;principal-type&#x60; and &#x60;principal-id&#x60;.
     * @param principalType Filter by principal type. Must be provided together with &#x60;principal-id&#x60;.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteWhiteboardPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return deleteWhiteboardPermissionsRequestCreation(id, operation, principalType, principalId, allowSelfLockout);
    }

    /**
     * Get blog post permissions
     * Returns the direct content permissions on a blog post with optional filtering by operation, principal-type, and principal-id. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/permissions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get blog post permissions
     * Returns the direct content permissions on a blog post with optional filtering by operation, principal-type, and principal-id. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentPermissionOutput getBlogPostPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get blog post permissions
     * Returns the direct content permissions on a blog post with optional filtering by operation, principal-type, and principal-id. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseEntity&lt;MultiEntityResultContentPermissionOutput&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentPermissionOutput> getBlogPostPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get blog post permissions
     * Returns the direct content permissions on a blog post with optional filtering by operation, principal-type, and principal-id. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getBlogPostPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit);
    }

    /**
     * Get blog post restriction state
     * Returns the restriction state of a blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/restriction-state", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get blog post restriction state
     * Returns the restriction state of a blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse getBlogPostRestrictionState(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostRestrictionStateRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get blog post restriction state
     * Returns the restriction state of a blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> getBlogPostRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostRestrictionStateRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get blog post restriction state
     * Returns the restriction state of a blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getBlogPostRestrictionStateRequestCreation(id);
    }

    /**
     * Get database permissions
     * Returns the direct content permissions on a database with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabasePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabasePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/permissions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get database permissions
     * Returns the direct content permissions on a database with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentPermissionOutput getDatabasePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabasePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get database permissions
     * Returns the direct content permissions on a database with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseEntity&lt;MultiEntityResultContentPermissionOutput&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentPermissionOutput> getDatabasePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabasePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get database permissions
     * Returns the direct content permissions on a database with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabasePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getDatabasePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit);
    }

    /**
     * Get database restriction state
     * Returns the restriction state of a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/restriction-state", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get database restriction state
     * Returns the restriction state of a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse getDatabaseRestrictionState(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseRestrictionStateRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get database restriction state
     * Returns the restriction state of a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> getDatabaseRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseRestrictionStateRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get database restriction state
     * Returns the restriction state of a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getDatabaseRestrictionStateRequestCreation(id);
    }

    /**
     * Get folder permissions
     * Returns the direct content permissions on a folder with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFolderPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFolderPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/permissions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get folder permissions
     * Returns the direct content permissions on a folder with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentPermissionOutput getFolderPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get folder permissions
     * Returns the direct content permissions on a folder with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseEntity&lt;MultiEntityResultContentPermissionOutput&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentPermissionOutput> getFolderPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get folder permissions
     * Returns the direct content permissions on a folder with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFolderPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getFolderPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit);
    }

    /**
     * Get folder restriction state
     * Returns the restriction state of a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFolderRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFolderRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/restriction-state", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get folder restriction state
     * Returns the restriction state of a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse getFolderRestrictionState(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderRestrictionStateRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get folder restriction state
     * Returns the restriction state of a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> getFolderRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderRestrictionStateRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get folder restriction state
     * Returns the restriction state of a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFolderRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getFolderRestrictionStateRequestCreation(id);
    }

    /**
     * Get page permissions
     * Returns the direct content permissions on a page with optional filtering by operation, principal-type, and principal-id. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPagePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPagePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/permissions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get page permissions
     * Returns the direct content permissions on a page with optional filtering by operation, principal-type, and principal-id. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentPermissionOutput getPagePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPagePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get page permissions
     * Returns the direct content permissions on a page with optional filtering by operation, principal-type, and principal-id. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseEntity&lt;MultiEntityResultContentPermissionOutput&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentPermissionOutput> getPagePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPagePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get page permissions
     * Returns the direct content permissions on a page with optional filtering by operation, principal-type, and principal-id. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPagePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPagePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit);
    }

    /**
     * Get page restriction state
     * Returns the restriction state of a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/restriction-state", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get page restriction state
     * Returns the restriction state of a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse getPageRestrictionState(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageRestrictionStateRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get page restriction state
     * Returns the restriction state of a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> getPageRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageRestrictionStateRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get page restriction state
     * Returns the restriction state of a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getPageRestrictionStateRequestCreation(id);
    }

    /**
     * Get slide permissions
     * Returns the direct content permissions on a slide with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the slide.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSlidePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSlidePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/slides/{id}/permissions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get slide permissions
     * Returns the direct content permissions on a slide with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the slide.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentPermissionOutput getSlidePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSlidePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get slide permissions
     * Returns the direct content permissions on a slide with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the slide.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseEntity&lt;MultiEntityResultContentPermissionOutput&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentPermissionOutput> getSlidePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSlidePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get slide permissions
     * Returns the direct content permissions on a slide with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the slide.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSlidePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSlidePermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit);
    }

    /**
     * Get slide restriction state
     * Returns the restriction state of a slide.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the slide.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSlideRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSlideRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/slides/{id}/restriction-state", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get slide restriction state
     * Returns the restriction state of a slide.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the slide.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse getSlideRestrictionState(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSlideRestrictionStateRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get slide restriction state
     * Returns the restriction state of a slide.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the slide.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> getSlideRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSlideRestrictionStateRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get slide restriction state
     * Returns the restriction state of a slide.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the slide.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSlideRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getSlideRestrictionStateRequestCreation(id);
    }

    /**
     * Get whiteboard permissions
     * Returns the direct content permissions on a whiteboard with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getWhiteboardPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getWhiteboardPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "operation", operation));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/permissions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get whiteboard permissions
     * Returns the direct content permissions on a whiteboard with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return MultiEntityResultContentPermissionOutput
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentPermissionOutput getWhiteboardPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get whiteboard permissions
     * Returns the direct content permissions on a whiteboard with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseEntity&lt;MultiEntityResultContentPermissionOutput&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentPermissionOutput> getWhiteboardPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentPermissionOutput> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get whiteboard permissions
     * Returns the direct content permissions on a whiteboard with optional filtering. Results are cursor-paginated (max 250 per page).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the permissions are successfully retrieved.
     * <p><b>400</b> - Returned if:  - &#x60;operation&#x60; or &#x60;principal-type&#x60; has an unsupported value. - &#x60;principal-id&#x60; is supplied without &#x60;principal-type&#x60;. - &#x60;cursor&#x60; is invalid, or &#x60;limit&#x60; is outside the range 1 to 250. - A request parameter has an invalid type or format.  Invalid operations, principal types, filter combinations, and cursors return &#x60;BAD_REQUEST&#x60;. Parameter type or range validation returns &#x60;INVALID_REQUEST_PARAMETER&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param operation Filter by operation (&#x60;read&#x60; or &#x60;update&#x60;).
     * @param principalType Filter by principal type (&#x60;user&#x60; or &#x60;group&#x60;). May be used without &#x60;principal-id&#x60; to return all permissions for that type.
     * @param principalId Filter by principal ID. Must be provided together with &#x60;principal-type&#x60;.
     * @param cursor Opaque cursor for pagination. Use the value from the previous response&#39;s &#x60;_links.next&#x60;.
     * @param limit Maximum number of permission entries to return. Must be between 1 and 250.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getWhiteboardPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String operation, @jakarta.annotation.Nullable String principalType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getWhiteboardPermissionsRequestCreation(id, operation, principalType, principalId, cursor, limit);
    }

    /**
     * Get whiteboard restriction state
     * Returns the restriction state of a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getWhiteboardRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getWhiteboardRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/restriction-state", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get whiteboard restriction state
     * Returns the restriction state of a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse getWhiteboardRestrictionState(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardRestrictionStateRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get whiteboard restriction state
     * Returns the restriction state of a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> getWhiteboardRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardRestrictionStateRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get whiteboard restriction state
     * Returns the restriction state of a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the restriction state is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getWhiteboardRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getWhiteboardRestrictionStateRequestCreation(id);
    }

    /**
     * Set blog post permissions
     * Replaces all direct content permissions on a blog post with the provided set. Any permissions not included in the request body are removed.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setBlogPostPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setBlogPostPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling setBlogPostPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/permissions", HttpMethod.PUT, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set blog post permissions
     * Replaces all direct content permissions on a blog post with the provided set. Any permissions not included in the request body are removed.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse setBlogPostPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setBlogPostPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set blog post permissions
     * Replaces all direct content permissions on a blog post with the provided set. Any permissions not included in the request body are removed.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> setBlogPostPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setBlogPostPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set blog post permissions
     * Replaces all direct content permissions on a blog post with the provided set. Any permissions not included in the request body are removed.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setBlogPostPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setBlogPostPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Set blog post restriction state
     * Sets the restriction state of a blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setBlogPostRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setBlogPostRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'setPageRestrictionStateRequest' is set
        if (setPageRestrictionStateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'setPageRestrictionStateRequest' when calling setBlogPostRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/restriction-state", HttpMethod.PUT, pathParams, localVarQueryParams, setPageRestrictionStateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set blog post restriction state
     * Sets the restriction state of a blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse setBlogPostRestrictionState(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setBlogPostRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set blog post restriction state
     * Sets the restriction state of a blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> setBlogPostRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setBlogPostRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set blog post restriction state
     * Sets the restriction state of a blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the blog post.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setBlogPostRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setBlogPostRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout);
    }

    /**
     * Set database permissions
     * Replaces all direct content permissions on a database with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setDatabasePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setDatabasePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling setDatabasePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/permissions", HttpMethod.PUT, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set database permissions
     * Replaces all direct content permissions on a database with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse setDatabasePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setDatabasePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set database permissions
     * Replaces all direct content permissions on a database with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> setDatabasePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setDatabasePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set database permissions
     * Replaces all direct content permissions on a database with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setDatabasePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setDatabasePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Set database restriction state
     * Sets the restriction state of a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setDatabaseRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setDatabaseRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'setPageRestrictionStateRequest' is set
        if (setPageRestrictionStateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'setPageRestrictionStateRequest' when calling setDatabaseRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/restriction-state", HttpMethod.PUT, pathParams, localVarQueryParams, setPageRestrictionStateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set database restriction state
     * Sets the restriction state of a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse setDatabaseRestrictionState(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setDatabaseRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set database restriction state
     * Sets the restriction state of a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> setDatabaseRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setDatabaseRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set database restriction state
     * Sets the restriction state of a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the database.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setDatabaseRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setDatabaseRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout);
    }

    /**
     * Set folder permissions
     * Replaces all direct content permissions on a folder with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setFolderPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setFolderPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling setFolderPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/permissions", HttpMethod.PUT, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set folder permissions
     * Replaces all direct content permissions on a folder with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse setFolderPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setFolderPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set folder permissions
     * Replaces all direct content permissions on a folder with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> setFolderPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setFolderPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set folder permissions
     * Replaces all direct content permissions on a folder with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setFolderPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setFolderPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Set folder restriction state
     * Sets the restriction state of a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setFolderRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setFolderRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'setPageRestrictionStateRequest' is set
        if (setPageRestrictionStateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'setPageRestrictionStateRequest' when calling setFolderRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/restriction-state", HttpMethod.PUT, pathParams, localVarQueryParams, setPageRestrictionStateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set folder restriction state
     * Sets the restriction state of a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse setFolderRestrictionState(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setFolderRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set folder restriction state
     * Sets the restriction state of a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> setFolderRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setFolderRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set folder restriction state
     * Sets the restriction state of a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the folder.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setFolderRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setFolderRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout);
    }

    /**
     * Set page permissions
     * Replaces all direct content permissions on a page with the provided set. Any permissions not included in the request body are removed.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setPagePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setPagePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling setPagePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/permissions", HttpMethod.PUT, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set page permissions
     * Replaces all direct content permissions on a page with the provided set. Any permissions not included in the request body are removed.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse setPagePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setPagePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set page permissions
     * Replaces all direct content permissions on a page with the provided set. Any permissions not included in the request body are removed.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> setPagePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setPagePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set page permissions
     * Replaces all direct content permissions on a page with the provided set. Any permissions not included in the request body are removed.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setPagePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setPagePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Set page restriction state
     * Sets the restriction state of a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setPageRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setPageRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'setPageRestrictionStateRequest' is set
        if (setPageRestrictionStateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'setPageRestrictionStateRequest' when calling setPageRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/restriction-state", HttpMethod.PUT, pathParams, localVarQueryParams, setPageRestrictionStateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set page restriction state
     * Sets the restriction state of a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse setPageRestrictionState(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setPageRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set page restriction state
     * Sets the restriction state of a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> setPageRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setPageRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set page restriction state
     * Sets the restriction state of a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the page.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setPageRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setPageRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout);
    }

    /**
     * Set slide permissions
     * Replaces all direct content permissions on a slide with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setSlidePermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setSlidePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling setSlidePermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/slides/{id}/permissions", HttpMethod.PUT, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set slide permissions
     * Replaces all direct content permissions on a slide with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse setSlidePermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setSlidePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set slide permissions
     * Replaces all direct content permissions on a slide with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> setSlidePermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setSlidePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set slide permissions
     * Replaces all direct content permissions on a slide with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setSlidePermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setSlidePermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Set slide restriction state
     * Sets the restriction state of a slide.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the restriction state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setSlideRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setSlideRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'setPageRestrictionStateRequest' is set
        if (setPageRestrictionStateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'setPageRestrictionStateRequest' when calling setSlideRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/slides/{id}/restriction-state", HttpMethod.PUT, pathParams, localVarQueryParams, setPageRestrictionStateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set slide restriction state
     * Sets the restriction state of a slide.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the restriction state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse setSlideRestrictionState(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setSlideRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set slide restriction state
     * Sets the restriction state of a slide.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the restriction state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> setSlideRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setSlideRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set slide restriction state
     * Sets the restriction state of a slide.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the slide or administer the space.
     * <p><b>200</b> - Returned if the restriction state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the slide.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setSlideRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setSlideRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout);
    }

    /**
     * Set whiteboard permissions
     * Replaces all direct content permissions on a whiteboard with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setWhiteboardPermissionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setWhiteboardPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPermissionsRequest' is set
        if (contentPermissionsRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPermissionsRequest' when calling setWhiteboardPermissions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/permissions", HttpMethod.PUT, pathParams, localVarQueryParams, contentPermissionsRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set whiteboard permissions
     * Replaces all direct content permissions on a whiteboard with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ContentPermissionsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentPermissionsResponse setWhiteboardPermissions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setWhiteboardPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set whiteboard permissions
     * Replaces all direct content permissions on a whiteboard with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;ContentPermissionsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentPermissionsResponse> setWhiteboardPermissionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<ContentPermissionsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setWhiteboardPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set whiteboard permissions
     * Replaces all direct content permissions on a whiteboard with the provided set.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the permissions are successfully replaced.
     * <p><b>400</b> - Returned if:  - The request body is malformed, required fields are missing, or an operation or principal type is invalid. - A user or group principal cannot be resolved, or a group is disallowed by team admin controls. - The resulting direct-permission set would exceed 500 entries. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). This includes   downgrading the caller&#39;s update permission to read. Preserve edit access, directly or through a group, or explicitly set   &#x60;allow-self-lockout&#x3D;true&#x60;.  Permission validation failures return &#x60;BAD_REQUEST&#x60;. Missing required body fields return &#x60;INVALID_REQUEST_BODY&#x60;. The error title describes the reason; individual validation reasons are not separate error codes.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param contentPermissionsRequest The contentPermissionsRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setWhiteboardPermissionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPermissionsRequest contentPermissionsRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setWhiteboardPermissionsRequestCreation(id, contentPermissionsRequest, allowSelfLockout);
    }

    /**
     * Set whiteboard restriction state
     * Sets the restriction state of a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setWhiteboardRestrictionStateRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setWhiteboardRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'setPageRestrictionStateRequest' is set
        if (setPageRestrictionStateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'setPageRestrictionStateRequest' when calling setWhiteboardRestrictionState", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "allow-self-lockout", allowSelfLockout));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/restriction-state", HttpMethod.PUT, pathParams, localVarQueryParams, setPageRestrictionStateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set whiteboard restriction state
     * Sets the restriction state of a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return RestrictionStateResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RestrictionStateResponse setWhiteboardRestrictionState(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setWhiteboardRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).body(localVarReturnType);
    }

    /**
     * Set whiteboard restriction state
     * Sets the restriction state of a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseEntity&lt;RestrictionStateResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RestrictionStateResponse> setWhiteboardRestrictionStateWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        ParameterizedTypeReference<RestrictionStateResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setWhiteboardRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout).toEntity(localVarReturnType);
    }

    /**
     * Set whiteboard restriction state
     * Sets the restriction state of a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard or administer the space.
     * <p><b>200</b> - Returned if the state was successfully updated.
     * <p><b>400</b> - Returned if:  - The request body is malformed, &#x60;state&#x60; is missing, or its value is invalid. Only &#x60;OPEN&#x60;, &#x60;EDIT_RESTRICTED&#x60;, and   &#x60;VIEW_RESTRICTED&#x60; can be assigned. - The change would remove the calling user&#39;s own edit access and &#x60;allow-self-lockout&#x60; is &#x60;false&#x60; (the default). Ensure the caller   retains an update permission, directly or through a group, or explicitly set &#x60;allow-self-lockout&#x3D;true&#x60;.  Changing the state does not create an update permission for the caller. Self-lockout returns &#x60;BAD_REQUEST&#x60;; missing fields or unrecognized state values return &#x60;INVALID_REQUEST_BODY&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the content was not found or the calling user does not have permission to perform this operation.
     * @param id The ID of the whiteboard.
     * @param setPageRestrictionStateRequest The setPageRestrictionStateRequest parameter
     * @param allowSelfLockout If &#x60;false&#x60; (default), the request is rejected when it would remove the calling user&#39;s own edit access. Set to &#x60;true&#x60; to allow the operation even when it locks out the caller.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setWhiteboardRestrictionStateWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull SetPageRestrictionStateRequest setPageRestrictionStateRequest, @jakarta.annotation.Nullable Boolean allowSelfLockout) throws RestClientResponseException {
        return setWhiteboardRestrictionStateRequestCreation(id, setPageRestrictionStateRequest, allowSelfLockout);
    }
}
