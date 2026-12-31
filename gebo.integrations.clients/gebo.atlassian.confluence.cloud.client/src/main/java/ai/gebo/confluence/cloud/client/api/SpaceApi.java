package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CreateSpace201Response;
import ai.gebo.confluence.cloud.client.model.CreateSpaceRequest;
import ai.gebo.confluence.cloud.client.model.GetSpaceById200Response;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultSpace;
import ai.gebo.confluence.cloud.client.model.SpaceDescriptionBodyRepresentation;
import ai.gebo.confluence.cloud.client.model.SpaceSortOrder;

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
public class SpaceApi {
    private ApiClient apiClient;

    public SpaceApi() {
        this(new ApiClient());
    }

    public SpaceApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create space
     * Creates a Space as specified in the payload.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to create spaces.
     * <p><b>201</b> - Returned if the requested space is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to create spaces.
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createSpaceRequest The createSpaceRequest parameter
     * @return CreateSpace201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createSpaceRequestCreation(@jakarta.annotation.Nonnull CreateSpaceRequest createSpaceRequest) throws RestClientResponseException {
        // verify the required parameter 'createSpaceRequest' is set
        if (createSpaceRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createSpaceRequest' when calling createSpace", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateSpace201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces", HttpMethod.POST, pathParams, localVarQueryParams, createSpaceRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create space
     * Creates a Space as specified in the payload.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to create spaces.
     * <p><b>201</b> - Returned if the requested space is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to create spaces.
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createSpaceRequest The createSpaceRequest parameter
     * @return CreateSpace201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateSpace201Response createSpace(@jakarta.annotation.Nonnull CreateSpaceRequest createSpaceRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateSpace201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSpaceRequestCreation(createSpaceRequest).body(localVarReturnType);
    }

    /**
     * Create space
     * Creates a Space as specified in the payload.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to create spaces.
     * <p><b>201</b> - Returned if the requested space is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to create spaces.
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createSpaceRequest The createSpaceRequest parameter
     * @return ResponseEntity&lt;CreateSpace201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateSpace201Response> createSpaceWithHttpInfo(@jakarta.annotation.Nonnull CreateSpaceRequest createSpaceRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateSpace201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSpaceRequestCreation(createSpaceRequest).toEntity(localVarReturnType);
    }

    /**
     * Create space
     * Creates a Space as specified in the payload.  Available on tenants with [Role-Based Access Control](https://support.atlassian.com/confluence-cloud/docs/manage-user-roles/).   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to create spaces.
     * <p><b>201</b> - Returned if the requested space is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to create spaces.
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createSpaceRequest The createSpaceRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createSpaceWithResponseSpec(@jakarta.annotation.Nonnull CreateSpaceRequest createSpaceRequest) throws RestClientResponseException {
        return createSpaceRequestCreation(createSpaceRequest);
    }

    /**
     * Get space by id
     * Returns a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested space is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space to be returned.
     * @param descriptionFormat The content format type to be returned in the &#x60;description&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;description&#x60; field.
     * @param includeIcon If the icon for the space should be fetched or not.
     * @param includeOperations Includes operations associated with this space in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes space properties associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includePermissions Includes space permissions associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeRoleAssignments Includes role assignments associated with this space in the response. This parameter is only accepted for EAP sites. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLabels Includes labels associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return GetSpaceById200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpaceByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable SpaceDescriptionBodyRepresentation descriptionFormat, @jakarta.annotation.Nullable Boolean includeIcon, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includePermissions, @jakarta.annotation.Nullable Boolean includeRoleAssignments, @jakarta.annotation.Nullable Boolean includeLabels) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSpaceById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "description-format", descriptionFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-icon", includeIcon));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-operations", includeOperations));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-properties", includeProperties));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-permissions", includePermissions));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-role-assignments", includeRoleAssignments));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-labels", includeLabels));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<GetSpaceById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space by id
     * Returns a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested space is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space to be returned.
     * @param descriptionFormat The content format type to be returned in the &#x60;description&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;description&#x60; field.
     * @param includeIcon If the icon for the space should be fetched or not.
     * @param includeOperations Includes operations associated with this space in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes space properties associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includePermissions Includes space permissions associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeRoleAssignments Includes role assignments associated with this space in the response. This parameter is only accepted for EAP sites. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLabels Includes labels associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return GetSpaceById200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public GetSpaceById200Response getSpaceById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable SpaceDescriptionBodyRepresentation descriptionFormat, @jakarta.annotation.Nullable Boolean includeIcon, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includePermissions, @jakarta.annotation.Nullable Boolean includeRoleAssignments, @jakarta.annotation.Nullable Boolean includeLabels) throws RestClientResponseException {
        ParameterizedTypeReference<GetSpaceById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceByIdRequestCreation(id, descriptionFormat, includeIcon, includeOperations, includeProperties, includePermissions, includeRoleAssignments, includeLabels).body(localVarReturnType);
    }

    /**
     * Get space by id
     * Returns a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested space is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space to be returned.
     * @param descriptionFormat The content format type to be returned in the &#x60;description&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;description&#x60; field.
     * @param includeIcon If the icon for the space should be fetched or not.
     * @param includeOperations Includes operations associated with this space in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes space properties associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includePermissions Includes space permissions associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeRoleAssignments Includes role assignments associated with this space in the response. This parameter is only accepted for EAP sites. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLabels Includes labels associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseEntity&lt;GetSpaceById200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GetSpaceById200Response> getSpaceByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable SpaceDescriptionBodyRepresentation descriptionFormat, @jakarta.annotation.Nullable Boolean includeIcon, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includePermissions, @jakarta.annotation.Nullable Boolean includeRoleAssignments, @jakarta.annotation.Nullable Boolean includeLabels) throws RestClientResponseException {
        ParameterizedTypeReference<GetSpaceById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceByIdRequestCreation(id, descriptionFormat, includeIcon, includeOperations, includeProperties, includePermissions, includeRoleAssignments, includeLabels).toEntity(localVarReturnType);
    }

    /**
     * Get space by id
     * Returns a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space.
     * <p><b>200</b> - Returned if the requested space is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space to be returned.
     * @param descriptionFormat The content format type to be returned in the &#x60;description&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;description&#x60; field.
     * @param includeIcon If the icon for the space should be fetched or not.
     * @param includeOperations Includes operations associated with this space in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes space properties associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includePermissions Includes space permissions associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeRoleAssignments Includes role assignments associated with this space in the response. This parameter is only accepted for EAP sites. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLabels Includes labels associated with this space in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpaceByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable SpaceDescriptionBodyRepresentation descriptionFormat, @jakarta.annotation.Nullable Boolean includeIcon, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includePermissions, @jakarta.annotation.Nullable Boolean includeRoleAssignments, @jakarta.annotation.Nullable Boolean includeLabels) throws RestClientResponseException {
        return getSpaceByIdRequestCreation(id, descriptionFormat, includeIcon, includeOperations, includeProperties, includePermissions, includeRoleAssignments, includeLabels);
    }

    /**
     * Get spaces
     * Returns all spaces. The results will be sorted by id ascending. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only spaces that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested spaces are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param ids Filter the results to spaces based on their IDs. Multiple IDs can be specified as a comma-separated list.
     * @param keys Filter the results to spaces based on their keys. Multiple keys can be specified as a comma-separated list.
     * @param type Filter the results to spaces based on their type.
     * @param status Filter the results to spaces based on their status.
     * @param labels Filter the results to spaces based on their labels. Multiple labels can be specified as a comma-separated list.
     * @param favoritedBy Filter the results to spaces favorited by the user with the specified account ID.
     * @param notFavoritedBy Filter the results to spaces NOT favorited by the user with the specified account ID.
     * @param sort Used to sort the result by a particular field.
     * @param descriptionFormat The content format type to be returned in the &#x60;description&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;description&#x60; field.
     * @param includeIcon If the icon for the space should be fetched or not.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of spaces per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpace
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpacesRequestCreation(@jakarta.annotation.Nullable List<Long> ids, @jakarta.annotation.Nullable List<String> keys, @jakarta.annotation.Nullable String type, @jakarta.annotation.Nullable String status, @jakarta.annotation.Nullable List<String> labels, @jakarta.annotation.Nullable String favoritedBy, @jakarta.annotation.Nullable String notFavoritedBy, @jakarta.annotation.Nullable SpaceSortOrder sort, @jakarta.annotation.Nullable SpaceDescriptionBodyRepresentation descriptionFormat, @jakarta.annotation.Nullable Boolean includeIcon, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "ids", ids));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "keys", keys));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "type", type));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "labels", labels));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "favorited-by", favoritedBy));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "not-favorited-by", notFavoritedBy));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "description-format", descriptionFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-icon", includeIcon));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultSpace> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get spaces
     * Returns all spaces. The results will be sorted by id ascending. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only spaces that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested spaces are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param ids Filter the results to spaces based on their IDs. Multiple IDs can be specified as a comma-separated list.
     * @param keys Filter the results to spaces based on their keys. Multiple keys can be specified as a comma-separated list.
     * @param type Filter the results to spaces based on their type.
     * @param status Filter the results to spaces based on their status.
     * @param labels Filter the results to spaces based on their labels. Multiple labels can be specified as a comma-separated list.
     * @param favoritedBy Filter the results to spaces favorited by the user with the specified account ID.
     * @param notFavoritedBy Filter the results to spaces NOT favorited by the user with the specified account ID.
     * @param sort Used to sort the result by a particular field.
     * @param descriptionFormat The content format type to be returned in the &#x60;description&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;description&#x60; field.
     * @param includeIcon If the icon for the space should be fetched or not.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of spaces per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpace
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultSpace getSpaces(@jakarta.annotation.Nullable List<Long> ids, @jakarta.annotation.Nullable List<String> keys, @jakarta.annotation.Nullable String type, @jakarta.annotation.Nullable String status, @jakarta.annotation.Nullable List<String> labels, @jakarta.annotation.Nullable String favoritedBy, @jakarta.annotation.Nullable String notFavoritedBy, @jakarta.annotation.Nullable SpaceSortOrder sort, @jakarta.annotation.Nullable SpaceDescriptionBodyRepresentation descriptionFormat, @jakarta.annotation.Nullable Boolean includeIcon, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpace> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacesRequestCreation(ids, keys, type, status, labels, favoritedBy, notFavoritedBy, sort, descriptionFormat, includeIcon, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get spaces
     * Returns all spaces. The results will be sorted by id ascending. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only spaces that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested spaces are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param ids Filter the results to spaces based on their IDs. Multiple IDs can be specified as a comma-separated list.
     * @param keys Filter the results to spaces based on their keys. Multiple keys can be specified as a comma-separated list.
     * @param type Filter the results to spaces based on their type.
     * @param status Filter the results to spaces based on their status.
     * @param labels Filter the results to spaces based on their labels. Multiple labels can be specified as a comma-separated list.
     * @param favoritedBy Filter the results to spaces favorited by the user with the specified account ID.
     * @param notFavoritedBy Filter the results to spaces NOT favorited by the user with the specified account ID.
     * @param sort Used to sort the result by a particular field.
     * @param descriptionFormat The content format type to be returned in the &#x60;description&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;description&#x60; field.
     * @param includeIcon If the icon for the space should be fetched or not.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of spaces per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultSpace&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultSpace> getSpacesWithHttpInfo(@jakarta.annotation.Nullable List<Long> ids, @jakarta.annotation.Nullable List<String> keys, @jakarta.annotation.Nullable String type, @jakarta.annotation.Nullable String status, @jakarta.annotation.Nullable List<String> labels, @jakarta.annotation.Nullable String favoritedBy, @jakarta.annotation.Nullable String notFavoritedBy, @jakarta.annotation.Nullable SpaceSortOrder sort, @jakarta.annotation.Nullable SpaceDescriptionBodyRepresentation descriptionFormat, @jakarta.annotation.Nullable Boolean includeIcon, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpace> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacesRequestCreation(ids, keys, type, status, labels, favoritedBy, notFavoritedBy, sort, descriptionFormat, includeIcon, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get spaces
     * Returns all spaces. The results will be sorted by id ascending. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only spaces that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested spaces are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param ids Filter the results to spaces based on their IDs. Multiple IDs can be specified as a comma-separated list.
     * @param keys Filter the results to spaces based on their keys. Multiple keys can be specified as a comma-separated list.
     * @param type Filter the results to spaces based on their type.
     * @param status Filter the results to spaces based on their status.
     * @param labels Filter the results to spaces based on their labels. Multiple labels can be specified as a comma-separated list.
     * @param favoritedBy Filter the results to spaces favorited by the user with the specified account ID.
     * @param notFavoritedBy Filter the results to spaces NOT favorited by the user with the specified account ID.
     * @param sort Used to sort the result by a particular field.
     * @param descriptionFormat The content format type to be returned in the &#x60;description&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;description&#x60; field.
     * @param includeIcon If the icon for the space should be fetched or not.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of spaces per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpacesWithResponseSpec(@jakarta.annotation.Nullable List<Long> ids, @jakarta.annotation.Nullable List<String> keys, @jakarta.annotation.Nullable String type, @jakarta.annotation.Nullable String status, @jakarta.annotation.Nullable List<String> labels, @jakarta.annotation.Nullable String favoritedBy, @jakarta.annotation.Nullable String notFavoritedBy, @jakarta.annotation.Nullable SpaceSortOrder sort, @jakarta.annotation.Nullable SpaceDescriptionBodyRepresentation descriptionFormat, @jakarta.annotation.Nullable Boolean includeIcon, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSpacesRequestCreation(ids, keys, type, status, labels, favoritedBy, notFavoritedBy, sort, descriptionFormat, includeIcon, cursor, limit);
    }
}
