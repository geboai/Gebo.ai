package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CreateSmartLink200Response;
import ai.gebo.confluence.cloud.client.model.CreateSmartLinkRequest;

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
public class SmartLinkApi {
    private ApiClient apiClient;

    public SmartLinkApi() {
        this(new ApiClient());
    }

    public SmartLinkApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create Smart Link in the content tree
     * Creates a Smart Link in the content tree in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a Smart Link in the content tree in the space.
     * <p><b>200</b> - Returned if the Smart Link was successfully created in the content tree.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a Smart Link in the content tree in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createSmartLinkRequest The createSmartLinkRequest parameter
     * @return CreateSmartLink200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createSmartLinkRequestCreation(@jakarta.annotation.Nonnull CreateSmartLinkRequest createSmartLinkRequest) throws RestClientResponseException {
        // verify the required parameter 'createSmartLinkRequest' is set
        if (createSmartLinkRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createSmartLinkRequest' when calling createSmartLink", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateSmartLink200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/embeds", HttpMethod.POST, pathParams, localVarQueryParams, createSmartLinkRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create Smart Link in the content tree
     * Creates a Smart Link in the content tree in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a Smart Link in the content tree in the space.
     * <p><b>200</b> - Returned if the Smart Link was successfully created in the content tree.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a Smart Link in the content tree in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createSmartLinkRequest The createSmartLinkRequest parameter
     * @return CreateSmartLink200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateSmartLink200Response createSmartLink(@jakarta.annotation.Nonnull CreateSmartLinkRequest createSmartLinkRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateSmartLink200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSmartLinkRequestCreation(createSmartLinkRequest).body(localVarReturnType);
    }

    /**
     * Create Smart Link in the content tree
     * Creates a Smart Link in the content tree in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a Smart Link in the content tree in the space.
     * <p><b>200</b> - Returned if the Smart Link was successfully created in the content tree.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a Smart Link in the content tree in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createSmartLinkRequest The createSmartLinkRequest parameter
     * @return ResponseEntity&lt;CreateSmartLink200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateSmartLink200Response> createSmartLinkWithHttpInfo(@jakarta.annotation.Nonnull CreateSmartLinkRequest createSmartLinkRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateSmartLink200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSmartLinkRequestCreation(createSmartLinkRequest).toEntity(localVarReturnType);
    }

    /**
     * Create Smart Link in the content tree
     * Creates a Smart Link in the content tree in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a Smart Link in the content tree in the space.
     * <p><b>200</b> - Returned if the Smart Link was successfully created in the content tree.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a Smart Link in the content tree in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createSmartLinkRequest The createSmartLinkRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createSmartLinkWithResponseSpec(@jakarta.annotation.Nonnull CreateSmartLinkRequest createSmartLinkRequest) throws RestClientResponseException {
        return createSmartLinkRequestCreation(createSmartLinkRequest);
    }

    /**
     * Delete Smart Link in the content tree
     * Delete a Smart Link in the content tree by id.  Deleting a Smart Link in the content tree moves the Smart Link to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space. Permission to delete Smart Links in the content tree in the space.
     * <p><b>204</b> - Returned if the Smart Link in the content tree was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided Smart Link in the content tree does not exist - The user does not have permissions to view the Smart Link in the content tree - The user does not have the needed permissions to delete a Smart Link in the content tree in the space
     * @param id The ID of the Smart Link in the content tree to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteSmartLinkRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteSmartLink", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        return apiClient.invokeAPI("/embeds/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete Smart Link in the content tree
     * Delete a Smart Link in the content tree by id.  Deleting a Smart Link in the content tree moves the Smart Link to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space. Permission to delete Smart Links in the content tree in the space.
     * <p><b>204</b> - Returned if the Smart Link in the content tree was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided Smart Link in the content tree does not exist - The user does not have permissions to view the Smart Link in the content tree - The user does not have the needed permissions to delete a Smart Link in the content tree in the space
     * @param id The ID of the Smart Link in the content tree to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteSmartLink(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteSmartLinkRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Delete Smart Link in the content tree
     * Delete a Smart Link in the content tree by id.  Deleting a Smart Link in the content tree moves the Smart Link to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space. Permission to delete Smart Links in the content tree in the space.
     * <p><b>204</b> - Returned if the Smart Link in the content tree was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided Smart Link in the content tree does not exist - The user does not have permissions to view the Smart Link in the content tree - The user does not have the needed permissions to delete a Smart Link in the content tree in the space
     * @param id The ID of the Smart Link in the content tree to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteSmartLinkWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteSmartLinkRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Delete Smart Link in the content tree
     * Delete a Smart Link in the content tree by id.  Deleting a Smart Link in the content tree moves the Smart Link to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space. Permission to delete Smart Links in the content tree in the space.
     * <p><b>204</b> - Returned if the Smart Link in the content tree was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided Smart Link in the content tree does not exist - The user does not have permissions to view the Smart Link in the content tree - The user does not have the needed permissions to delete a Smart Link in the content tree in the space
     * @param id The ID of the Smart Link in the content tree to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteSmartLinkWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return deleteSmartLinkRequestCreation(id);
    }

    /**
     * Get Smart Link in the content tree by id
     * Returns a specific Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space.
     * <p><b>200</b> - Returned if the requested Smart Link in the content tree is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree to be returned.
     * @param includeCollaborators Includes collaborators on the Smart Link.
     * @param includeDirectChildren Includes direct children of the Smart Link, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this Smart Link in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this Smart Link in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return CreateSmartLink200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSmartLinkByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSmartLinkById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateSmartLink200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/embeds/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get Smart Link in the content tree by id
     * Returns a specific Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space.
     * <p><b>200</b> - Returned if the requested Smart Link in the content tree is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree to be returned.
     * @param includeCollaborators Includes collaborators on the Smart Link.
     * @param includeDirectChildren Includes direct children of the Smart Link, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this Smart Link in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this Smart Link in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return CreateSmartLink200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateSmartLink200Response getSmartLinkById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        ParameterizedTypeReference<CreateSmartLink200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties).body(localVarReturnType);
    }

    /**
     * Get Smart Link in the content tree by id
     * Returns a specific Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space.
     * <p><b>200</b> - Returned if the requested Smart Link in the content tree is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree to be returned.
     * @param includeCollaborators Includes collaborators on the Smart Link.
     * @param includeDirectChildren Includes direct children of the Smart Link, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this Smart Link in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this Smart Link in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseEntity&lt;CreateSmartLink200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateSmartLink200Response> getSmartLinkByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        ParameterizedTypeReference<CreateSmartLink200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties).toEntity(localVarReturnType);
    }

    /**
     * Get Smart Link in the content tree by id
     * Returns a specific Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space.
     * <p><b>200</b> - Returned if the requested Smart Link in the content tree is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree to be returned.
     * @param includeCollaborators Includes collaborators on the Smart Link.
     * @param includeDirectChildren Includes direct children of the Smart Link, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this Smart Link in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this Smart Link in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSmartLinkByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        return getSmartLinkByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties);
    }
}
