package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.BulkAssignRolesRequest;
import ai.gebo.confluence.cloud.client.model.BulkRemoveAccessRequest;
import ai.gebo.confluence.cloud.client.model.BulkTransitionTaskResponse;
import ai.gebo.confluence.cloud.client.model.BulkTransitionTaskStatusResponse;
import ai.gebo.confluence.cloud.client.model.ListSpacePermissionCombinationsResponse;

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
public class SpacePermissionTransitionApi {
    private ApiClient apiClient;

    public SpacePermissionTransitionApi() {
        this(new ApiClient());
    }

    public SpacePermissionTransitionApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Bulk assign space permission roles
     * Bulk assigns roles for one or more permission combination IDs obtained from the space permission combinations. Supports targeting all spaces, specific spaces, or excluding specific spaces.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the bulk assign roles task is successfully submitted.
     * <p><b>400</b> - Returned if the request is invalid (e.g., empty assignments, missing space selection).
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param bulkAssignRolesRequest The bulkAssignRolesRequest parameter
     * @return BulkTransitionTaskResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec bulkAssignSpacePermissionRolesRequestCreation(@jakarta.annotation.Nonnull BulkAssignRolesRequest bulkAssignRolesRequest) throws RestClientResponseException {
        // verify the required parameter 'bulkAssignRolesRequest' is set
        if (bulkAssignRolesRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'bulkAssignRolesRequest' when calling bulkAssignSpacePermissionRoles", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-permissions/transition/role-assignments", HttpMethod.POST, pathParams, localVarQueryParams, bulkAssignRolesRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Bulk assign space permission roles
     * Bulk assigns roles for one or more permission combination IDs obtained from the space permission combinations. Supports targeting all spaces, specific spaces, or excluding specific spaces.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the bulk assign roles task is successfully submitted.
     * <p><b>400</b> - Returned if the request is invalid (e.g., empty assignments, missing space selection).
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param bulkAssignRolesRequest The bulkAssignRolesRequest parameter
     * @return BulkTransitionTaskResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public BulkTransitionTaskResponse bulkAssignSpacePermissionRoles(@jakarta.annotation.Nonnull BulkAssignRolesRequest bulkAssignRolesRequest) throws RestClientResponseException {
        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return bulkAssignSpacePermissionRolesRequestCreation(bulkAssignRolesRequest).body(localVarReturnType);
    }

    /**
     * Bulk assign space permission roles
     * Bulk assigns roles for one or more permission combination IDs obtained from the space permission combinations. Supports targeting all spaces, specific spaces, or excluding specific spaces.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the bulk assign roles task is successfully submitted.
     * <p><b>400</b> - Returned if the request is invalid (e.g., empty assignments, missing space selection).
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param bulkAssignRolesRequest The bulkAssignRolesRequest parameter
     * @return ResponseEntity&lt;BulkTransitionTaskResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<BulkTransitionTaskResponse> bulkAssignSpacePermissionRolesWithHttpInfo(@jakarta.annotation.Nonnull BulkAssignRolesRequest bulkAssignRolesRequest) throws RestClientResponseException {
        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return bulkAssignSpacePermissionRolesRequestCreation(bulkAssignRolesRequest).toEntity(localVarReturnType);
    }

    /**
     * Bulk assign space permission roles
     * Bulk assigns roles for one or more permission combination IDs obtained from the space permission combinations. Supports targeting all spaces, specific spaces, or excluding specific spaces.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the bulk assign roles task is successfully submitted.
     * <p><b>400</b> - Returned if the request is invalid (e.g., empty assignments, missing space selection).
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param bulkAssignRolesRequest The bulkAssignRolesRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec bulkAssignSpacePermissionRolesWithResponseSpec(@jakarta.annotation.Nonnull BulkAssignRolesRequest bulkAssignRolesRequest) throws RestClientResponseException {
        return bulkAssignSpacePermissionRolesRequestCreation(bulkAssignRolesRequest);
    }

    /**
     * Bulk remove space permission access
     * Bulk removes access for one or more permission combination IDs obtained from the space permission combinations. This removes all space permissions for the specified combinations across the targeted spaces.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the bulk remove access task is successfully submitted.
     * <p><b>400</b> - Returned if the request is invalid (e.g., empty permission combination IDs, missing space selection).
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param bulkRemoveAccessRequest The bulkRemoveAccessRequest parameter
     * @return BulkTransitionTaskResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec bulkRemoveSpacePermissionAccessRequestCreation(@jakarta.annotation.Nonnull BulkRemoveAccessRequest bulkRemoveAccessRequest) throws RestClientResponseException {
        // verify the required parameter 'bulkRemoveAccessRequest' is set
        if (bulkRemoveAccessRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'bulkRemoveAccessRequest' when calling bulkRemoveSpacePermissionAccess", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-permissions/transition/access-removals", HttpMethod.POST, pathParams, localVarQueryParams, bulkRemoveAccessRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Bulk remove space permission access
     * Bulk removes access for one or more permission combination IDs obtained from the space permission combinations. This removes all space permissions for the specified combinations across the targeted spaces.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the bulk remove access task is successfully submitted.
     * <p><b>400</b> - Returned if the request is invalid (e.g., empty permission combination IDs, missing space selection).
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param bulkRemoveAccessRequest The bulkRemoveAccessRequest parameter
     * @return BulkTransitionTaskResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public BulkTransitionTaskResponse bulkRemoveSpacePermissionAccess(@jakarta.annotation.Nonnull BulkRemoveAccessRequest bulkRemoveAccessRequest) throws RestClientResponseException {
        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return bulkRemoveSpacePermissionAccessRequestCreation(bulkRemoveAccessRequest).body(localVarReturnType);
    }

    /**
     * Bulk remove space permission access
     * Bulk removes access for one or more permission combination IDs obtained from the space permission combinations. This removes all space permissions for the specified combinations across the targeted spaces.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the bulk remove access task is successfully submitted.
     * <p><b>400</b> - Returned if the request is invalid (e.g., empty permission combination IDs, missing space selection).
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param bulkRemoveAccessRequest The bulkRemoveAccessRequest parameter
     * @return ResponseEntity&lt;BulkTransitionTaskResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<BulkTransitionTaskResponse> bulkRemoveSpacePermissionAccessWithHttpInfo(@jakarta.annotation.Nonnull BulkRemoveAccessRequest bulkRemoveAccessRequest) throws RestClientResponseException {
        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return bulkRemoveSpacePermissionAccessRequestCreation(bulkRemoveAccessRequest).toEntity(localVarReturnType);
    }

    /**
     * Bulk remove space permission access
     * Bulk removes access for one or more permission combination IDs obtained from the space permission combinations. This removes all space permissions for the specified combinations across the targeted spaces.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the bulk remove access task is successfully submitted.
     * <p><b>400</b> - Returned if the request is invalid (e.g., empty permission combination IDs, missing space selection).
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param bulkRemoveAccessRequest The bulkRemoveAccessRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec bulkRemoveSpacePermissionAccessWithResponseSpec(@jakarta.annotation.Nonnull BulkRemoveAccessRequest bulkRemoveAccessRequest) throws RestClientResponseException {
        return bulkRemoveSpacePermissionAccessRequestCreation(bulkRemoveAccessRequest);
    }

    /**
     * Generate space permission combinations
     * Submits a task to refresh the space permission combinations in the database, which identifies all unique permission combinations across the site. This provides permission combination IDs that can be used with the assign-roles and remove-access endpoints.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the generation task is successfully submitted.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @return BulkTransitionTaskResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec generateSpacePermissionCombinationsRequestCreation() throws RestClientResponseException {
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

        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-permissions/transition/combinations", HttpMethod.POST, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Generate space permission combinations
     * Submits a task to refresh the space permission combinations in the database, which identifies all unique permission combinations across the site. This provides permission combination IDs that can be used with the assign-roles and remove-access endpoints.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the generation task is successfully submitted.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @return BulkTransitionTaskResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public BulkTransitionTaskResponse generateSpacePermissionCombinations() throws RestClientResponseException {
        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return generateSpacePermissionCombinationsRequestCreation().body(localVarReturnType);
    }

    /**
     * Generate space permission combinations
     * Submits a task to refresh the space permission combinations in the database, which identifies all unique permission combinations across the site. This provides permission combination IDs that can be used with the assign-roles and remove-access endpoints.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the generation task is successfully submitted.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @return ResponseEntity&lt;BulkTransitionTaskResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<BulkTransitionTaskResponse> generateSpacePermissionCombinationsWithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<BulkTransitionTaskResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return generateSpacePermissionCombinationsRequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Generate space permission combinations
     * Submits a task to refresh the space permission combinations in the database, which identifies all unique permission combinations across the site. This provides permission combination IDs that can be used with the assign-roles and remove-access endpoints.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>202</b> - Returned if the generation task is successfully submitted.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec generateSpacePermissionCombinationsWithResponseSpec() throws RestClientResponseException {
        return generateSpacePermissionCombinationsRequestCreation();
    }

    /**
     * Get space permission transition task status
     * Retrieves the status of an async space permission transition task. Use the taskId returned from the generate-combinations, assign-roles, or remove-access endpoints to poll for progress and completion.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>200</b> - Returned if the task is found and the status is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the task does not exist or the calling user does not have permission to view it.
     * @param taskId The ID of the async task, as returned by the generate-combinations, assign-roles, or remove-access endpoints.
     * @return BulkTransitionTaskStatusResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpacePermissionTransitionTaskStatusRequestCreation(@jakarta.annotation.Nonnull String taskId) throws RestClientResponseException {
        // verify the required parameter 'taskId' is set
        if (taskId == null) {
            throw new RestClientResponseException("Missing the required parameter 'taskId' when calling getSpacePermissionTransitionTaskStatus", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("taskId", taskId);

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

        ParameterizedTypeReference<BulkTransitionTaskStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-permissions/transition/tasks/{taskId}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space permission transition task status
     * Retrieves the status of an async space permission transition task. Use the taskId returned from the generate-combinations, assign-roles, or remove-access endpoints to poll for progress and completion.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>200</b> - Returned if the task is found and the status is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the task does not exist or the calling user does not have permission to view it.
     * @param taskId The ID of the async task, as returned by the generate-combinations, assign-roles, or remove-access endpoints.
     * @return BulkTransitionTaskStatusResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public BulkTransitionTaskStatusResponse getSpacePermissionTransitionTaskStatus(@jakarta.annotation.Nonnull String taskId) throws RestClientResponseException {
        ParameterizedTypeReference<BulkTransitionTaskStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacePermissionTransitionTaskStatusRequestCreation(taskId).body(localVarReturnType);
    }

    /**
     * Get space permission transition task status
     * Retrieves the status of an async space permission transition task. Use the taskId returned from the generate-combinations, assign-roles, or remove-access endpoints to poll for progress and completion.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>200</b> - Returned if the task is found and the status is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the task does not exist or the calling user does not have permission to view it.
     * @param taskId The ID of the async task, as returned by the generate-combinations, assign-roles, or remove-access endpoints.
     * @return ResponseEntity&lt;BulkTransitionTaskStatusResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<BulkTransitionTaskStatusResponse> getSpacePermissionTransitionTaskStatusWithHttpInfo(@jakarta.annotation.Nonnull String taskId) throws RestClientResponseException {
        ParameterizedTypeReference<BulkTransitionTaskStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacePermissionTransitionTaskStatusRequestCreation(taskId).toEntity(localVarReturnType);
    }

    /**
     * Get space permission transition task status
     * Retrieves the status of an async space permission transition task. Use the taskId returned from the generate-combinations, assign-roles, or remove-access endpoints to poll for progress and completion.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>200</b> - Returned if the task is found and the status is successfully retrieved.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the task does not exist or the calling user does not have permission to view it.
     * @param taskId The ID of the async task, as returned by the generate-combinations, assign-roles, or remove-access endpoints.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpacePermissionTransitionTaskStatusWithResponseSpec(@jakarta.annotation.Nonnull String taskId) throws RestClientResponseException {
        return getSpacePermissionTransitionTaskStatusRequestCreation(taskId);
    }

    /**
     * List unassigned space permission combinations
     * Lists the unique unassigned space permission combinations currently present on the tenant. Combinations that already map to a space role are filtered out server-side. Each row carries the decoded set of space permissions and the principal types that currently hold the combination — these inform which &#x60;principalType&#x60; values are valid to include in the matching bulk role-assignments request.  Results are always sorted by &#x60;principalCount&#x60; descending. Sort field and sort order are not configurable; page size is controlled by the &#x60;limit&#x60; query parameter (default 25, min 1, max 250). Use the &#x60;cursor&#x60; field to page through additional results. The &#x60;generatedAt&#x60; field reflects the last audit run that populated the combinations table — call the generate-combinations endpoint to refresh stale data.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>200</b> - Returned with the page of unassigned combinations (possibly an empty &#x60;results&#x60; array if no combinations exist or if combinations have not yet been generated for this tenant).
     * <p><b>400</b> - Returned if the &#x60;cursor&#x60; query parameter is malformed, or if &#x60;limit&#x60; is not an integer in the range &#x60;1&#x60;–&#x60;250&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param cursor Opaque cursor returned from a previous page in the &#x60;cursor&#x60; field of the response. Omit for the first page.
     * @param limit The maximum number of combinations to return per page. Requests outside the supported range return &#x60;400&#x60;.
     * @return ListSpacePermissionCombinationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec listSpacePermissionCombinationsRequestCreation(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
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

        ParameterizedTypeReference<ListSpacePermissionCombinationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/space-permissions/transition/combinations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * List unassigned space permission combinations
     * Lists the unique unassigned space permission combinations currently present on the tenant. Combinations that already map to a space role are filtered out server-side. Each row carries the decoded set of space permissions and the principal types that currently hold the combination — these inform which &#x60;principalType&#x60; values are valid to include in the matching bulk role-assignments request.  Results are always sorted by &#x60;principalCount&#x60; descending. Sort field and sort order are not configurable; page size is controlled by the &#x60;limit&#x60; query parameter (default 25, min 1, max 250). Use the &#x60;cursor&#x60; field to page through additional results. The &#x60;generatedAt&#x60; field reflects the last audit run that populated the combinations table — call the generate-combinations endpoint to refresh stale data.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>200</b> - Returned with the page of unassigned combinations (possibly an empty &#x60;results&#x60; array if no combinations exist or if combinations have not yet been generated for this tenant).
     * <p><b>400</b> - Returned if the &#x60;cursor&#x60; query parameter is malformed, or if &#x60;limit&#x60; is not an integer in the range &#x60;1&#x60;–&#x60;250&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param cursor Opaque cursor returned from a previous page in the &#x60;cursor&#x60; field of the response. Omit for the first page.
     * @param limit The maximum number of combinations to return per page. Requests outside the supported range return &#x60;400&#x60;.
     * @return ListSpacePermissionCombinationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ListSpacePermissionCombinationsResponse listSpacePermissionCombinations(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<ListSpacePermissionCombinationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listSpacePermissionCombinationsRequestCreation(cursor, limit).body(localVarReturnType);
    }

    /**
     * List unassigned space permission combinations
     * Lists the unique unassigned space permission combinations currently present on the tenant. Combinations that already map to a space role are filtered out server-side. Each row carries the decoded set of space permissions and the principal types that currently hold the combination — these inform which &#x60;principalType&#x60; values are valid to include in the matching bulk role-assignments request.  Results are always sorted by &#x60;principalCount&#x60; descending. Sort field and sort order are not configurable; page size is controlled by the &#x60;limit&#x60; query parameter (default 25, min 1, max 250). Use the &#x60;cursor&#x60; field to page through additional results. The &#x60;generatedAt&#x60; field reflects the last audit run that populated the combinations table — call the generate-combinations endpoint to refresh stale data.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>200</b> - Returned with the page of unassigned combinations (possibly an empty &#x60;results&#x60; array if no combinations exist or if combinations have not yet been generated for this tenant).
     * <p><b>400</b> - Returned if the &#x60;cursor&#x60; query parameter is malformed, or if &#x60;limit&#x60; is not an integer in the range &#x60;1&#x60;–&#x60;250&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param cursor Opaque cursor returned from a previous page in the &#x60;cursor&#x60; field of the response. Omit for the first page.
     * @param limit The maximum number of combinations to return per page. Requests outside the supported range return &#x60;400&#x60;.
     * @return ResponseEntity&lt;ListSpacePermissionCombinationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ListSpacePermissionCombinationsResponse> listSpacePermissionCombinationsWithHttpInfo(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<ListSpacePermissionCombinationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listSpacePermissionCombinationsRequestCreation(cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * List unassigned space permission combinations
     * Lists the unique unassigned space permission combinations currently present on the tenant. Combinations that already map to a space role are filtered out server-side. Each row carries the decoded set of space permissions and the principal types that currently hold the combination — these inform which &#x60;principalType&#x60; values are valid to include in the matching bulk role-assignments request.  Results are always sorted by &#x60;principalCount&#x60; descending. Sort field and sort order are not configurable; page size is controlled by the &#x60;limit&#x60; query parameter (default 25, min 1, max 250). Use the &#x60;cursor&#x60; field to page through additional results. The &#x60;generatedAt&#x60; field reflects the last audit run that populated the combinations table — call the generate-combinations endpoint to refresh stale data.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: User must be a Confluence administrator.
     * <p><b>200</b> - Returned with the page of unassigned combinations (possibly an empty &#x60;results&#x60; array if no combinations exist or if combinations have not yet been generated for this tenant).
     * <p><b>400</b> - Returned if the &#x60;cursor&#x60; query parameter is malformed, or if &#x60;limit&#x60; is not an integer in the range &#x60;1&#x60;–&#x60;250&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission or the resource is not found.
     * @param cursor Opaque cursor returned from a previous page in the &#x60;cursor&#x60; field of the response. Omit for the first page.
     * @param limit The maximum number of combinations to return per page. Requests outside the supported range return &#x60;400&#x60;.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec listSpacePermissionCombinationsWithResponseSpec(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return listSpacePermissionCombinationsRequestCreation(cursor, limit);
    }
}
