package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CreateFolder200Response;
import ai.gebo.confluence.cloud.client.model.CreateFolderRequest;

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
public class FolderApi {
    private ApiClient apiClient;

    public FolderApi() {
        this(new ApiClient());
    }

    public FolderApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create folder
     * Creates a folder in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a folder in the space.
     * <p><b>200</b> - Returned if the folder was successfully created in the content tree.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a folder in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createFolderRequest The createFolderRequest parameter
     * @return CreateFolder200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createFolderRequestCreation(@jakarta.annotation.Nonnull CreateFolderRequest createFolderRequest) throws RestClientResponseException {
        // verify the required parameter 'createFolderRequest' is set
        if (createFolderRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createFolderRequest' when calling createFolder", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateFolder200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders", HttpMethod.POST, pathParams, localVarQueryParams, createFolderRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create folder
     * Creates a folder in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a folder in the space.
     * <p><b>200</b> - Returned if the folder was successfully created in the content tree.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a folder in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createFolderRequest The createFolderRequest parameter
     * @return CreateFolder200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateFolder200Response createFolder(@jakarta.annotation.Nonnull CreateFolderRequest createFolderRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateFolder200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createFolderRequestCreation(createFolderRequest).body(localVarReturnType);
    }

    /**
     * Create folder
     * Creates a folder in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a folder in the space.
     * <p><b>200</b> - Returned if the folder was successfully created in the content tree.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a folder in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createFolderRequest The createFolderRequest parameter
     * @return ResponseEntity&lt;CreateFolder200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateFolder200Response> createFolderWithHttpInfo(@jakarta.annotation.Nonnull CreateFolderRequest createFolderRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateFolder200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createFolderRequestCreation(createFolderRequest).toEntity(localVarReturnType);
    }

    /**
     * Create folder
     * Creates a folder in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a folder in the space.
     * <p><b>200</b> - Returned if the folder was successfully created in the content tree.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a folder in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createFolderRequest The createFolderRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createFolderWithResponseSpec(@jakarta.annotation.Nonnull CreateFolderRequest createFolderRequest) throws RestClientResponseException {
        return createFolderRequestCreation(createFolderRequest);
    }

    /**
     * Delete folder
     * Delete a folder by id.  Deleting a folder moves the folder to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space. Permission to delete folders in the space.
     * <p><b>204</b> - Returned if the folder was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided folder does not exist - The user does not have permissions to view the folder - The user does not have the needed permissions to delete folder in the space
     * @param id The ID of the folder to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteFolderRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteFolder", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        return apiClient.invokeAPI("/folders/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete folder
     * Delete a folder by id.  Deleting a folder moves the folder to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space. Permission to delete folders in the space.
     * <p><b>204</b> - Returned if the folder was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided folder does not exist - The user does not have permissions to view the folder - The user does not have the needed permissions to delete folder in the space
     * @param id The ID of the folder to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteFolder(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteFolderRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Delete folder
     * Delete a folder by id.  Deleting a folder moves the folder to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space. Permission to delete folders in the space.
     * <p><b>204</b> - Returned if the folder was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided folder does not exist - The user does not have permissions to view the folder - The user does not have the needed permissions to delete folder in the space
     * @param id The ID of the folder to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteFolderWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteFolderRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Delete folder
     * Delete a folder by id.  Deleting a folder moves the folder to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space. Permission to delete folders in the space.
     * <p><b>204</b> - Returned if the folder was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided folder does not exist - The user does not have permissions to view the folder - The user does not have the needed permissions to delete folder in the space
     * @param id The ID of the folder to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteFolderWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return deleteFolderRequestCreation(id);
    }

    /**
     * Get folder by id
     * Returns a specific folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space.
     * <p><b>200</b> - Returned if the requested folder is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested folder or the folder was not found.
     * @param id The ID of the folder to be returned.
     * @param includeCollaborators Includes collaborators on the folder.
     * @param includeDirectChildren Includes direct children of the folder, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this folder in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this folder in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return CreateFolder200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFolderByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFolderById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateFolder200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get folder by id
     * Returns a specific folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space.
     * <p><b>200</b> - Returned if the requested folder is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested folder or the folder was not found.
     * @param id The ID of the folder to be returned.
     * @param includeCollaborators Includes collaborators on the folder.
     * @param includeDirectChildren Includes direct children of the folder, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this folder in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this folder in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return CreateFolder200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateFolder200Response getFolderById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        ParameterizedTypeReference<CreateFolder200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties).body(localVarReturnType);
    }

    /**
     * Get folder by id
     * Returns a specific folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space.
     * <p><b>200</b> - Returned if the requested folder is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested folder or the folder was not found.
     * @param id The ID of the folder to be returned.
     * @param includeCollaborators Includes collaborators on the folder.
     * @param includeDirectChildren Includes direct children of the folder, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this folder in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this folder in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseEntity&lt;CreateFolder200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateFolder200Response> getFolderByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        ParameterizedTypeReference<CreateFolder200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties).toEntity(localVarReturnType);
    }

    /**
     * Get folder by id
     * Returns a specific folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space.
     * <p><b>200</b> - Returned if the requested folder is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested folder or the folder was not found.
     * @param id The ID of the folder to be returned.
     * @param includeCollaborators Includes collaborators on the folder.
     * @param includeDirectChildren Includes direct children of the folder, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this folder in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this folder in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFolderByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        return getFolderByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties);
    }
}
