package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CreateWhiteboard200Response;
import ai.gebo.confluence.cloud.client.model.CreateWhiteboardRequest;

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
public class WhiteboardApi {
    private ApiClient apiClient;

    public WhiteboardApi() {
        this(new ApiClient());
    }

    public WhiteboardApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create whiteboard
     * Creates a whiteboard in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a whiteboard in the space.
     * <p><b>200</b> - Returned if the whiteboard was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a whiteboard in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createWhiteboardRequest The createWhiteboardRequest parameter
     * @param _private The whiteboard will be private. Only the user who creates this whiteboard will have permission to view and edit one.
     * @return CreateWhiteboard200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createWhiteboardRequestCreation(@jakarta.annotation.Nonnull CreateWhiteboardRequest createWhiteboardRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        // verify the required parameter 'createWhiteboardRequest' is set
        if (createWhiteboardRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createWhiteboardRequest' when calling createWhiteboard", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "private", _private));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreateWhiteboard200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards", HttpMethod.POST, pathParams, localVarQueryParams, createWhiteboardRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create whiteboard
     * Creates a whiteboard in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a whiteboard in the space.
     * <p><b>200</b> - Returned if the whiteboard was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a whiteboard in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createWhiteboardRequest The createWhiteboardRequest parameter
     * @param _private The whiteboard will be private. Only the user who creates this whiteboard will have permission to view and edit one.
     * @return CreateWhiteboard200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateWhiteboard200Response createWhiteboard(@jakarta.annotation.Nonnull CreateWhiteboardRequest createWhiteboardRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        ParameterizedTypeReference<CreateWhiteboard200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createWhiteboardRequestCreation(createWhiteboardRequest, _private).body(localVarReturnType);
    }

    /**
     * Create whiteboard
     * Creates a whiteboard in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a whiteboard in the space.
     * <p><b>200</b> - Returned if the whiteboard was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a whiteboard in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createWhiteboardRequest The createWhiteboardRequest parameter
     * @param _private The whiteboard will be private. Only the user who creates this whiteboard will have permission to view and edit one.
     * @return ResponseEntity&lt;CreateWhiteboard200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateWhiteboard200Response> createWhiteboardWithHttpInfo(@jakarta.annotation.Nonnull CreateWhiteboardRequest createWhiteboardRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        ParameterizedTypeReference<CreateWhiteboard200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createWhiteboardRequestCreation(createWhiteboardRequest, _private).toEntity(localVarReturnType);
    }

    /**
     * Create whiteboard
     * Creates a whiteboard in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a whiteboard in the space.
     * <p><b>200</b> - Returned if the whiteboard was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a whiteboard in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createWhiteboardRequest The createWhiteboardRequest parameter
     * @param _private The whiteboard will be private. Only the user who creates this whiteboard will have permission to view and edit one.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createWhiteboardWithResponseSpec(@jakarta.annotation.Nonnull CreateWhiteboardRequest createWhiteboardRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        return createWhiteboardRequestCreation(createWhiteboardRequest, _private);
    }

    /**
     * Delete whiteboard
     * Delete a whiteboard by id.  Deleting a whiteboard moves the whiteboard to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space. Permission to delete whiteboards in the space.
     * <p><b>204</b> - Returned if the whiteboard was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided whiteboard does not exist - The user does not have permissions to view the whiteboard - The user does not have the needed permissions to delete a whiteboard in the space
     * @param id The ID of the whiteboard to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteWhiteboardRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteWhiteboard", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete whiteboard
     * Delete a whiteboard by id.  Deleting a whiteboard moves the whiteboard to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space. Permission to delete whiteboards in the space.
     * <p><b>204</b> - Returned if the whiteboard was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided whiteboard does not exist - The user does not have permissions to view the whiteboard - The user does not have the needed permissions to delete a whiteboard in the space
     * @param id The ID of the whiteboard to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteWhiteboard(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteWhiteboardRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Delete whiteboard
     * Delete a whiteboard by id.  Deleting a whiteboard moves the whiteboard to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space. Permission to delete whiteboards in the space.
     * <p><b>204</b> - Returned if the whiteboard was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided whiteboard does not exist - The user does not have permissions to view the whiteboard - The user does not have the needed permissions to delete a whiteboard in the space
     * @param id The ID of the whiteboard to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteWhiteboardWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteWhiteboardRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Delete whiteboard
     * Delete a whiteboard by id.  Deleting a whiteboard moves the whiteboard to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space. Permission to delete whiteboards in the space.
     * <p><b>204</b> - Returned if the whiteboard was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided whiteboard does not exist - The user does not have permissions to view the whiteboard - The user does not have the needed permissions to delete a whiteboard in the space
     * @param id The ID of the whiteboard to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteWhiteboardWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return deleteWhiteboardRequestCreation(id);
    }

    /**
     * Get whiteboard by id
     * Returns a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space.
     * <p><b>200</b> - Returned if the requested whiteboard is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard to be returned
     * @param includeCollaborators Includes collaborators on the whiteboard.
     * @param includeDirectChildren Includes direct children of the whiteboard, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this whiteboard in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this whiteboard in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return CreateWhiteboard200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getWhiteboardByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getWhiteboardById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-collaborators", includeCollaborators));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-direct-children", includeDirectChildren));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-operations", includeOperations));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-properties", includeProperties));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreateWhiteboard200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get whiteboard by id
     * Returns a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space.
     * <p><b>200</b> - Returned if the requested whiteboard is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard to be returned
     * @param includeCollaborators Includes collaborators on the whiteboard.
     * @param includeDirectChildren Includes direct children of the whiteboard, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this whiteboard in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this whiteboard in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return CreateWhiteboard200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateWhiteboard200Response getWhiteboardById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        ParameterizedTypeReference<CreateWhiteboard200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties).body(localVarReturnType);
    }

    /**
     * Get whiteboard by id
     * Returns a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space.
     * <p><b>200</b> - Returned if the requested whiteboard is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard to be returned
     * @param includeCollaborators Includes collaborators on the whiteboard.
     * @param includeDirectChildren Includes direct children of the whiteboard, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this whiteboard in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this whiteboard in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseEntity&lt;CreateWhiteboard200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateWhiteboard200Response> getWhiteboardByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        ParameterizedTypeReference<CreateWhiteboard200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties).toEntity(localVarReturnType);
    }

    /**
     * Get whiteboard by id
     * Returns a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space.
     * <p><b>200</b> - Returned if the requested whiteboard is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard to be returned
     * @param includeCollaborators Includes collaborators on the whiteboard.
     * @param includeDirectChildren Includes direct children of the whiteboard, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this whiteboard in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this whiteboard in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getWhiteboardByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        return getWhiteboardByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties);
    }
}
