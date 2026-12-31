package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.MultiEntityResultSpacePermission;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultSpacePermissionAssignment;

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
public class SpacePermissionsApi {
    private ApiClient apiClient;

    public SpacePermissionsApi() {
        this(new ApiClient());
    }

    public SpacePermissionsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get available space permissions
     * Retrieves the available space permissions.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site.
     * <p><b>200</b> - Returned if the requested space permissions are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the available space permissions.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space permissions to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpacePermission
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAvailableSpacePermissionsRequestCreation(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultSpacePermission> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-permissions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get available space permissions
     * Retrieves the available space permissions.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site.
     * <p><b>200</b> - Returned if the requested space permissions are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the available space permissions.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space permissions to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpacePermission
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultSpacePermission getAvailableSpacePermissions(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpacePermission> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAvailableSpacePermissionsRequestCreation(cursor, limit).body(localVarReturnType);
    }

    /**
     * Get available space permissions
     * Retrieves the available space permissions.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site.
     * <p><b>200</b> - Returned if the requested space permissions are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the available space permissions.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space permissions to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultSpacePermission&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultSpacePermission> getAvailableSpacePermissionsWithHttpInfo(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpacePermission> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAvailableSpacePermissionsRequestCreation(cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get available space permissions
     * Retrieves the available space permissions.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site.
     * <p><b>200</b> - Returned if the requested space permissions are retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the available space permissions.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of space permissions to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAvailableSpacePermissionsWithResponseSpec(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getAvailableSpacePermissionsRequestCreation(cursor, limit);
    }

    /**
     * Get space permissions assignments
     * Returns space permission assignments for a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested assignments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space permission assignments or the space was not found.
     * @param id The ID of the space to be returned.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of assignments to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpacePermissionAssignment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpacePermissionsAssignmentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSpacePermissionsAssignments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultSpacePermissionAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/permissions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space permissions assignments
     * Returns space permission assignments for a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested assignments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space permission assignments or the space was not found.
     * @param id The ID of the space to be returned.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of assignments to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpacePermissionAssignment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultSpacePermissionAssignment getSpacePermissionsAssignments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpacePermissionAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacePermissionsAssignmentsRequestCreation(id, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get space permissions assignments
     * Returns space permission assignments for a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested assignments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space permission assignments or the space was not found.
     * @param id The ID of the space to be returned.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of assignments to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultSpacePermissionAssignment&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultSpacePermissionAssignment> getSpacePermissionsAssignmentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpacePermissionAssignment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacePermissionsAssignmentsRequestCreation(id, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get space permissions assignments
     * Returns space permission assignments for a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested assignments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space permission assignments or the space was not found.
     * @param id The ID of the space to be returned.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of assignments to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpacePermissionsAssignmentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSpacePermissionsAssignmentsRequestCreation(id, cursor, limit);
    }
}
