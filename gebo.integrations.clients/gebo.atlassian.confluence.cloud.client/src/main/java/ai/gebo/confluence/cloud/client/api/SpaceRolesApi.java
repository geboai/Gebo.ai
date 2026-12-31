package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CreateSpaceRoleRequest;
import ai.gebo.confluence.cloud.client.model.DeleteSpaceRoleResponse;
import ai.gebo.confluence.cloud.client.model.GetSpaceRoleMode200Response;
import ai.gebo.confluence.cloud.client.model.GetSpaceRolesById200Response;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultSpaceRole;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultSpaceRoleAssignment;
import ai.gebo.confluence.cloud.client.model.PrincipalType;
import ai.gebo.confluence.cloud.client.model.SetSpaceRoleAssignmentsRequestInner;
import ai.gebo.confluence.cloud.client.model.SpaceRole;
import ai.gebo.confluence.cloud.client.model.UpdateSpaceRoleRequest;
import ai.gebo.confluence.cloud.client.model.UpdateSpaceRoleResponse;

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
public class SpaceRolesApi {
    private ApiClient apiClient;

    public SpaceRolesApi() {
        this(new ApiClient());
    }

    public SpaceRolesApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create a space role
     * Create a space role.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>201</b> - Returned if the requested space role is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to create space roles.
     * @param createSpaceRoleRequest The createSpaceRoleRequest parameter
     * @return SpaceRole
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createSpaceRoleRequestCreation(@jakarta.annotation.Nonnull CreateSpaceRoleRequest createSpaceRoleRequest) throws RestClientResponseException {
        // verify the required parameter 'createSpaceRoleRequest' is set
        if (createSpaceRoleRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createSpaceRoleRequest' when calling createSpaceRole", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<SpaceRole> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-roles", HttpMethod.POST, pathParams, localVarQueryParams, createSpaceRoleRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create a space role
     * Create a space role.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>201</b> - Returned if the requested space role is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to create space roles.
     * @param createSpaceRoleRequest The createSpaceRoleRequest parameter
     * @return SpaceRole
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public SpaceRole createSpaceRole(@jakarta.annotation.Nonnull CreateSpaceRoleRequest createSpaceRoleRequest) throws RestClientResponseException {
        ParameterizedTypeReference<SpaceRole> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSpaceRoleRequestCreation(createSpaceRoleRequest).body(localVarReturnType);
    }

    /**
     * Create a space role
     * Create a space role.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>201</b> - Returned if the requested space role is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to create space roles.
     * @param createSpaceRoleRequest The createSpaceRoleRequest parameter
     * @return ResponseEntity&lt;SpaceRole&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<SpaceRole> createSpaceRoleWithHttpInfo(@jakarta.annotation.Nonnull CreateSpaceRoleRequest createSpaceRoleRequest) throws RestClientResponseException {
        ParameterizedTypeReference<SpaceRole> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSpaceRoleRequestCreation(createSpaceRoleRequest).toEntity(localVarReturnType);
    }

    /**
     * Create a space role
     * Create a space role.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>201</b> - Returned if the requested space role is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to create space roles.
     * @param createSpaceRoleRequest The createSpaceRoleRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createSpaceRoleWithResponseSpec(@jakarta.annotation.Nonnull CreateSpaceRoleRequest createSpaceRoleRequest) throws RestClientResponseException {
        return createSpaceRoleRequestCreation(createSpaceRoleRequest);
    }

    /**
     * Delete a space role
     * Delete a space role  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>202</b> - Returned if the deletion of the space role was accepted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to delete space roles.
     * @param id Id of the space role
     * @return DeleteSpaceRoleResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteSpaceRoleRequestCreation(@jakarta.annotation.Nonnull String id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteSpaceRole", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<DeleteSpaceRoleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-roles/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete a space role
     * Delete a space role  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>202</b> - Returned if the deletion of the space role was accepted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to delete space roles.
     * @param id Id of the space role
     * @return DeleteSpaceRoleResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DeleteSpaceRoleResponse deleteSpaceRole(@jakarta.annotation.Nonnull String id) throws RestClientResponseException {
        ParameterizedTypeReference<DeleteSpaceRoleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteSpaceRoleRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Delete a space role
     * Delete a space role  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>202</b> - Returned if the deletion of the space role was accepted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to delete space roles.
     * @param id Id of the space role
     * @return ResponseEntity&lt;DeleteSpaceRoleResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DeleteSpaceRoleResponse> deleteSpaceRoleWithHttpInfo(@jakarta.annotation.Nonnull String id) throws RestClientResponseException {
        ParameterizedTypeReference<DeleteSpaceRoleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteSpaceRoleRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Delete a space role
     * Delete a space role  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>202</b> - Returned if the deletion of the space role was accepted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to delete space roles.
     * @param id Id of the space role
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteSpaceRoleWithResponseSpec(@jakarta.annotation.Nonnull String id) throws RestClientResponseException {
        return deleteSpaceRoleRequestCreation(id);
    }

    /**
     * Get available space roles
     * Retrieves the available space roles.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site; if requesting a certain space&#39;s roles, permission to view the space.
     * <p><b>200</b> - Returned if the requested space roles are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the available space roles.
     * @param spaceId The space ID for which to filter available space roles; if empty, return all available space roles for the tenant.
     * @param roleType The space role type to filter results by.
     * @param principalId The principal ID to filter results by. If specified, a principal-type must also be specified. Paired with a &#x60;principal-type&#x60; of &#x60;ACCESS_CLASS&#x60;, valid values include [&#x60;anonymous-users&#x60;, &#x60;jsm-project-admins&#x60;, &#x60;authenticated-users&#x60;, &#x60;all-licensed-users&#x60;, &#x60;all-product-admins&#x60;]
     * @param principalType The principal type to filter results by. If specified, a principal-id must also be specified.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space roles to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpaceRole
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAvailableSpaceRolesRequestCreation(@jakarta.annotation.Nullable String spaceId, @jakarta.annotation.Nullable String roleType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable PrincipalType principalType, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "space-id", spaceId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "role-type", roleType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultSpaceRole> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-roles", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get available space roles
     * Retrieves the available space roles.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site; if requesting a certain space&#39;s roles, permission to view the space.
     * <p><b>200</b> - Returned if the requested space roles are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the available space roles.
     * @param spaceId The space ID for which to filter available space roles; if empty, return all available space roles for the tenant.
     * @param roleType The space role type to filter results by.
     * @param principalId The principal ID to filter results by. If specified, a principal-type must also be specified. Paired with a &#x60;principal-type&#x60; of &#x60;ACCESS_CLASS&#x60;, valid values include [&#x60;anonymous-users&#x60;, &#x60;jsm-project-admins&#x60;, &#x60;authenticated-users&#x60;, &#x60;all-licensed-users&#x60;, &#x60;all-product-admins&#x60;]
     * @param principalType The principal type to filter results by. If specified, a principal-id must also be specified.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space roles to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpaceRole
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultSpaceRole getAvailableSpaceRoles(@jakarta.annotation.Nullable String spaceId, @jakarta.annotation.Nullable String roleType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable PrincipalType principalType, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpaceRole> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAvailableSpaceRolesRequestCreation(spaceId, roleType, principalId, principalType, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get available space roles
     * Retrieves the available space roles.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site; if requesting a certain space&#39;s roles, permission to view the space.
     * <p><b>200</b> - Returned if the requested space roles are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the available space roles.
     * @param spaceId The space ID for which to filter available space roles; if empty, return all available space roles for the tenant.
     * @param roleType The space role type to filter results by.
     * @param principalId The principal ID to filter results by. If specified, a principal-type must also be specified. Paired with a &#x60;principal-type&#x60; of &#x60;ACCESS_CLASS&#x60;, valid values include [&#x60;anonymous-users&#x60;, &#x60;jsm-project-admins&#x60;, &#x60;authenticated-users&#x60;, &#x60;all-licensed-users&#x60;, &#x60;all-product-admins&#x60;]
     * @param principalType The principal type to filter results by. If specified, a principal-id must also be specified.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space roles to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultSpaceRole&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultSpaceRole> getAvailableSpaceRolesWithHttpInfo(@jakarta.annotation.Nullable String spaceId, @jakarta.annotation.Nullable String roleType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable PrincipalType principalType, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpaceRole> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAvailableSpaceRolesRequestCreation(spaceId, roleType, principalId, principalType, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get available space roles
     * Retrieves the available space roles.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site; if requesting a certain space&#39;s roles, permission to view the space.
     * <p><b>200</b> - Returned if the requested space roles are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the available space roles.
     * @param spaceId The space ID for which to filter available space roles; if empty, return all available space roles for the tenant.
     * @param roleType The space role type to filter results by.
     * @param principalId The principal ID to filter results by. If specified, a principal-type must also be specified. Paired with a &#x60;principal-type&#x60; of &#x60;ACCESS_CLASS&#x60;, valid values include [&#x60;anonymous-users&#x60;, &#x60;jsm-project-admins&#x60;, &#x60;authenticated-users&#x60;, &#x60;all-licensed-users&#x60;, &#x60;all-product-admins&#x60;]
     * @param principalType The principal type to filter results by. If specified, a principal-id must also be specified.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space roles to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAvailableSpaceRolesWithResponseSpec(@jakarta.annotation.Nullable String spaceId, @jakarta.annotation.Nullable String roleType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable PrincipalType principalType, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getAvailableSpaceRolesRequestCreation(spaceId, roleType, principalId, principalType, cursor, limit);
    }

    /**
     * Get space role assignments
     * Retrieves the space role assignments.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested space role assignments are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space or the space was not found.
     * @param id The ID of the space for which to retrieve assignments.
     * @param roleId Filters the returned role assignments to the provided role ID.
     * @param roleType Filters the returned role assignments to the provided role type.
     * @param principalId Filters the returned role assignments to the provided principal id. If specified, a principal-type must also be specified. Paired with a &#x60;principal-type&#x60; of &#x60;ACCESS_CLASS&#x60;, valid values include [&#x60;anonymous-users&#x60;, &#x60;jsm-project-admins&#x60;, &#x60;authenticated-users&#x60;, &#x60;all-licensed-users&#x60;, &#x60;all-product-admins&#x60;]
     * @param principalType Filters the returned role assignments to the provided principal type. If specified, a principal-id must also be specified.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space roles to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpaceRoleAssignment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpaceRoleAssignmentsRequestCreation(@jakarta.annotation.Nonnull Integer id, @jakarta.annotation.Nullable String roleId, @jakarta.annotation.Nullable String roleType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable PrincipalType principalType, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSpaceRoleAssignments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "role-id", roleId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "role-type", roleType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-id", principalId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "principal-type", principalType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultSpaceRoleAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/role-assignments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space role assignments
     * Retrieves the space role assignments.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested space role assignments are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space or the space was not found.
     * @param id The ID of the space for which to retrieve assignments.
     * @param roleId Filters the returned role assignments to the provided role ID.
     * @param roleType Filters the returned role assignments to the provided role type.
     * @param principalId Filters the returned role assignments to the provided principal id. If specified, a principal-type must also be specified. Paired with a &#x60;principal-type&#x60; of &#x60;ACCESS_CLASS&#x60;, valid values include [&#x60;anonymous-users&#x60;, &#x60;jsm-project-admins&#x60;, &#x60;authenticated-users&#x60;, &#x60;all-licensed-users&#x60;, &#x60;all-product-admins&#x60;]
     * @param principalType Filters the returned role assignments to the provided principal type. If specified, a principal-id must also be specified.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space roles to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpaceRoleAssignment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultSpaceRoleAssignment getSpaceRoleAssignments(@jakarta.annotation.Nonnull Integer id, @jakarta.annotation.Nullable String roleId, @jakarta.annotation.Nullable String roleType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable PrincipalType principalType, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpaceRoleAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceRoleAssignmentsRequestCreation(id, roleId, roleType, principalId, principalType, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get space role assignments
     * Retrieves the space role assignments.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested space role assignments are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space or the space was not found.
     * @param id The ID of the space for which to retrieve assignments.
     * @param roleId Filters the returned role assignments to the provided role ID.
     * @param roleType Filters the returned role assignments to the provided role type.
     * @param principalId Filters the returned role assignments to the provided principal id. If specified, a principal-type must also be specified. Paired with a &#x60;principal-type&#x60; of &#x60;ACCESS_CLASS&#x60;, valid values include [&#x60;anonymous-users&#x60;, &#x60;jsm-project-admins&#x60;, &#x60;authenticated-users&#x60;, &#x60;all-licensed-users&#x60;, &#x60;all-product-admins&#x60;]
     * @param principalType Filters the returned role assignments to the provided principal type. If specified, a principal-id must also be specified.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space roles to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultSpaceRoleAssignment&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultSpaceRoleAssignment> getSpaceRoleAssignmentsWithHttpInfo(@jakarta.annotation.Nonnull Integer id, @jakarta.annotation.Nullable String roleId, @jakarta.annotation.Nullable String roleType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable PrincipalType principalType, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpaceRoleAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceRoleAssignmentsRequestCreation(id, roleId, roleType, principalId, principalType, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get space role assignments
     * Retrieves the space role assignments.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested space role assignments are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space or the space was not found.
     * @param id The ID of the space for which to retrieve assignments.
     * @param roleId Filters the returned role assignments to the provided role ID.
     * @param roleType Filters the returned role assignments to the provided role type.
     * @param principalId Filters the returned role assignments to the provided principal id. If specified, a principal-type must also be specified. Paired with a &#x60;principal-type&#x60; of &#x60;ACCESS_CLASS&#x60;, valid values include [&#x60;anonymous-users&#x60;, &#x60;jsm-project-admins&#x60;, &#x60;authenticated-users&#x60;, &#x60;all-licensed-users&#x60;, &#x60;all-product-admins&#x60;]
     * @param principalType Filters the returned role assignments to the provided principal type. If specified, a principal-id must also be specified.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space roles to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpaceRoleAssignmentsWithResponseSpec(@jakarta.annotation.Nonnull Integer id, @jakarta.annotation.Nullable String roleId, @jakarta.annotation.Nullable String roleType, @jakarta.annotation.Nullable String principalId, @jakarta.annotation.Nullable PrincipalType principalType, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSpaceRoleAssignmentsRequestCreation(id, roleId, roleType, principalId, principalType, cursor, limit);
    }

    /**
     * Get space role mode
     * Retrieves the space role mode.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the requested space role mode is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space role mode.
     * @return GetSpaceRoleMode200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpaceRoleModeRequestCreation() throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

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

        ParameterizedTypeReference<GetSpaceRoleMode200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-role-mode", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space role mode
     * Retrieves the space role mode.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the requested space role mode is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space role mode.
     * @return GetSpaceRoleMode200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public GetSpaceRoleMode200Response getSpaceRoleMode() throws RestClientResponseException {
        ParameterizedTypeReference<GetSpaceRoleMode200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceRoleModeRequestCreation().body(localVarReturnType);
    }

    /**
     * Get space role mode
     * Retrieves the space role mode.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the requested space role mode is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space role mode.
     * @return ResponseEntity&lt;GetSpaceRoleMode200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GetSpaceRoleMode200Response> getSpaceRoleModeWithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<GetSpaceRoleMode200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceRoleModeRequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Get space role mode
     * Retrieves the space role mode.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the requested space role mode is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space role mode.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpaceRoleModeWithResponseSpec() throws RestClientResponseException {
        return getSpaceRoleModeRequestCreation();
    }

    /**
     * Get space role by ID
     * Retrieves the space role by ID.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site.
     * <p><b>200</b> - Returned if the requested space role is retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space role.
     * @param id The ID of the space role to retrieve.
     * @return GetSpaceRolesById200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpaceRolesByIdRequestCreation(@jakarta.annotation.Nonnull Integer id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSpaceRolesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<GetSpaceRolesById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-roles/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space role by ID
     * Retrieves the space role by ID.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site.
     * <p><b>200</b> - Returned if the requested space role is retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space role.
     * @param id The ID of the space role to retrieve.
     * @return GetSpaceRolesById200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public GetSpaceRolesById200Response getSpaceRolesById(@jakarta.annotation.Nonnull Integer id) throws RestClientResponseException {
        ParameterizedTypeReference<GetSpaceRolesById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceRolesByIdRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get space role by ID
     * Retrieves the space role by ID.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site.
     * <p><b>200</b> - Returned if the requested space role is retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space role.
     * @param id The ID of the space role to retrieve.
     * @return ResponseEntity&lt;GetSpaceRolesById200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GetSpaceRolesById200Response> getSpaceRolesByIdWithHttpInfo(@jakarta.annotation.Nonnull Integer id) throws RestClientResponseException {
        ParameterizedTypeReference<GetSpaceRolesById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceRolesByIdRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get space role by ID
     * Retrieves the space role by ID.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site.
     * <p><b>200</b> - Returned if the requested space role is retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space role.
     * @param id The ID of the space role to retrieve.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpaceRolesByIdWithResponseSpec(@jakarta.annotation.Nonnull Integer id) throws RestClientResponseException {
        return getSpaceRolesByIdRequestCreation(id);
    }

    /**
     * Set space role assignments
     * Sets space role assignments as specified in the payload. For each entry, if &#x60;roleId&#x60; is provided the principal is assigned to that role. If &#x60;roleId&#x60; is omitted, the role assignment for that principal is removed, if it exists.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to manage roles in the space.
     * <p><b>200</b> - Returned if the requested update to space role assignments succeeds in its entirety.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to set roles in the space, or the space was not found.
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param id The ID of the space for which to retrieve assignments.
     * @param setSpaceRoleAssignmentsRequestInner The setSpaceRoleAssignmentsRequestInner parameter
     * @return MultiEntityResultSpaceRoleAssignment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setSpaceRoleAssignmentsRequestCreation(@jakarta.annotation.Nonnull Integer id, @jakarta.annotation.Nonnull List<SetSpaceRoleAssignmentsRequestInner> setSpaceRoleAssignmentsRequestInner) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling setSpaceRoleAssignments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'setSpaceRoleAssignmentsRequestInner' is set
        if (setSpaceRoleAssignmentsRequestInner == null) {
            throw new RestClientResponseException("Missing the required parameter 'setSpaceRoleAssignmentsRequestInner' when calling setSpaceRoleAssignments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultSpaceRoleAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/role-assignments", HttpMethod.POST, pathParams, localVarQueryParams, setSpaceRoleAssignmentsRequestInner, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Set space role assignments
     * Sets space role assignments as specified in the payload. For each entry, if &#x60;roleId&#x60; is provided the principal is assigned to that role. If &#x60;roleId&#x60; is omitted, the role assignment for that principal is removed, if it exists.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to manage roles in the space.
     * <p><b>200</b> - Returned if the requested update to space role assignments succeeds in its entirety.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to set roles in the space, or the space was not found.
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param id The ID of the space for which to retrieve assignments.
     * @param setSpaceRoleAssignmentsRequestInner The setSpaceRoleAssignmentsRequestInner parameter
     * @return MultiEntityResultSpaceRoleAssignment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultSpaceRoleAssignment setSpaceRoleAssignments(@jakarta.annotation.Nonnull Integer id, @jakarta.annotation.Nonnull List<SetSpaceRoleAssignmentsRequestInner> setSpaceRoleAssignmentsRequestInner) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpaceRoleAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setSpaceRoleAssignmentsRequestCreation(id, setSpaceRoleAssignmentsRequestInner).body(localVarReturnType);
    }

    /**
     * Set space role assignments
     * Sets space role assignments as specified in the payload. For each entry, if &#x60;roleId&#x60; is provided the principal is assigned to that role. If &#x60;roleId&#x60; is omitted, the role assignment for that principal is removed, if it exists.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to manage roles in the space.
     * <p><b>200</b> - Returned if the requested update to space role assignments succeeds in its entirety.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to set roles in the space, or the space was not found.
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param id The ID of the space for which to retrieve assignments.
     * @param setSpaceRoleAssignmentsRequestInner The setSpaceRoleAssignmentsRequestInner parameter
     * @return ResponseEntity&lt;MultiEntityResultSpaceRoleAssignment&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultSpaceRoleAssignment> setSpaceRoleAssignmentsWithHttpInfo(@jakarta.annotation.Nonnull Integer id, @jakarta.annotation.Nonnull List<SetSpaceRoleAssignmentsRequestInner> setSpaceRoleAssignmentsRequestInner) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpaceRoleAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setSpaceRoleAssignmentsRequestCreation(id, setSpaceRoleAssignmentsRequestInner).toEntity(localVarReturnType);
    }

    /**
     * Set space role assignments
     * Sets space role assignments as specified in the payload. For each entry, if &#x60;roleId&#x60; is provided the principal is assigned to that role. If &#x60;roleId&#x60; is omitted, the role assignment for that principal is removed, if it exists.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to manage roles in the space.
     * <p><b>200</b> - Returned if the requested update to space role assignments succeeds in its entirety.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to set roles in the space, or the space was not found.
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param id The ID of the space for which to retrieve assignments.
     * @param setSpaceRoleAssignmentsRequestInner The setSpaceRoleAssignmentsRequestInner parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setSpaceRoleAssignmentsWithResponseSpec(@jakarta.annotation.Nonnull Integer id, @jakarta.annotation.Nonnull List<SetSpaceRoleAssignmentsRequestInner> setSpaceRoleAssignmentsRequestInner) throws RestClientResponseException {
        return setSpaceRoleAssignmentsRequestCreation(id, setSpaceRoleAssignmentsRequestInner);
    }

    /**
     * Update a space role
     * Update a space role.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>202</b> - Returned if the update of the space role was accepted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to update space roles.
     * @param id Id of the space role
     * @param updateSpaceRoleRequest The updateSpaceRoleRequest parameter
     * @return UpdateSpaceRoleResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateSpaceRoleRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull UpdateSpaceRoleRequest updateSpaceRoleRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling updateSpaceRole", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateSpaceRoleRequest' is set
        if (updateSpaceRoleRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateSpaceRoleRequest' when calling updateSpaceRole", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<UpdateSpaceRoleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-roles/{id}", HttpMethod.PUT, pathParams, localVarQueryParams, updateSpaceRoleRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update a space role
     * Update a space role.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>202</b> - Returned if the update of the space role was accepted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to update space roles.
     * @param id Id of the space role
     * @param updateSpaceRoleRequest The updateSpaceRoleRequest parameter
     * @return UpdateSpaceRoleResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public UpdateSpaceRoleResponse updateSpaceRole(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull UpdateSpaceRoleRequest updateSpaceRoleRequest) throws RestClientResponseException {
        ParameterizedTypeReference<UpdateSpaceRoleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateSpaceRoleRequestCreation(id, updateSpaceRoleRequest).body(localVarReturnType);
    }

    /**
     * Update a space role
     * Update a space role.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>202</b> - Returned if the update of the space role was accepted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to update space roles.
     * @param id Id of the space role
     * @param updateSpaceRoleRequest The updateSpaceRoleRequest parameter
     * @return ResponseEntity&lt;UpdateSpaceRoleResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<UpdateSpaceRoleResponse> updateSpaceRoleWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull UpdateSpaceRoleRequest updateSpaceRoleRequest) throws RestClientResponseException {
        ParameterizedTypeReference<UpdateSpaceRoleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateSpaceRoleRequestCreation(id, updateSpaceRoleRequest).toEntity(localVarReturnType);
    }

    /**
     * Update a space role
     * Update a space role.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be an organization or site admin. Service accounts, Connect app users, and Forge app users are not authorized to access this resource.
     * <p><b>202</b> - Returned if the update of the space role was accepted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to update space roles.
     * @param id Id of the space role
     * @param updateSpaceRoleRequest The updateSpaceRoleRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateSpaceRoleWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull UpdateSpaceRoleRequest updateSpaceRoleRequest) throws RestClientResponseException {
        return updateSpaceRoleRequestCreation(id, updateSpaceRoleRequest);
    }
}
