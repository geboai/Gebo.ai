package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CreateCustomContent201Response;
import ai.gebo.confluence.cloud.client.model.CreateCustomContentRequest;
import ai.gebo.confluence.cloud.client.model.CustomContentBodyRepresentation;
import ai.gebo.confluence.cloud.client.model.CustomContentBodyRepresentationSingle;
import ai.gebo.confluence.cloud.client.model.CustomContentSortOrder;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultCustomContent;
import ai.gebo.confluence.cloud.client.model.UpdateCustomContentRequest;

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
public class CustomContentApi {
    private ApiClient apiClient;

    public CustomContentApi() {
        this(new ApiClient());
    }

    public CustomContentApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create custom content
     * Creates a new custom content in the given space, page, blogpost or other custom content.  Only one of &#x60;spaceId&#x60;, &#x60;pageId&#x60;, &#x60;blogPostId&#x60;, or &#x60;customContentId&#x60; is required in the request body. **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create custom content in the space.
     * <p><b>201</b> - Returned if the requested custom content is created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found.
     * @param createCustomContentRequest The createCustomContentRequest parameter
     * @return CreateCustomContent201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createCustomContentRequestCreation(@jakarta.annotation.Nonnull CreateCustomContentRequest createCustomContentRequest) throws RestClientResponseException {
        // verify the required parameter 'createCustomContentRequest' is set
        if (createCustomContentRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createCustomContentRequest' when calling createCustomContent", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content", HttpMethod.POST, pathParams, localVarQueryParams, createCustomContentRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create custom content
     * Creates a new custom content in the given space, page, blogpost or other custom content.  Only one of &#x60;spaceId&#x60;, &#x60;pageId&#x60;, &#x60;blogPostId&#x60;, or &#x60;customContentId&#x60; is required in the request body. **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create custom content in the space.
     * <p><b>201</b> - Returned if the requested custom content is created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found.
     * @param createCustomContentRequest The createCustomContentRequest parameter
     * @return CreateCustomContent201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateCustomContent201Response createCustomContent(@jakarta.annotation.Nonnull CreateCustomContentRequest createCustomContentRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createCustomContentRequestCreation(createCustomContentRequest).body(localVarReturnType);
    }

    /**
     * Create custom content
     * Creates a new custom content in the given space, page, blogpost or other custom content.  Only one of &#x60;spaceId&#x60;, &#x60;pageId&#x60;, &#x60;blogPostId&#x60;, or &#x60;customContentId&#x60; is required in the request body. **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create custom content in the space.
     * <p><b>201</b> - Returned if the requested custom content is created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found.
     * @param createCustomContentRequest The createCustomContentRequest parameter
     * @return ResponseEntity&lt;CreateCustomContent201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateCustomContent201Response> createCustomContentWithHttpInfo(@jakarta.annotation.Nonnull CreateCustomContentRequest createCustomContentRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createCustomContentRequestCreation(createCustomContentRequest).toEntity(localVarReturnType);
    }

    /**
     * Create custom content
     * Creates a new custom content in the given space, page, blogpost or other custom content.  Only one of &#x60;spaceId&#x60;, &#x60;pageId&#x60;, &#x60;blogPostId&#x60;, or &#x60;customContentId&#x60; is required in the request body. **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create custom content in the space.
     * <p><b>201</b> - Returned if the requested custom content is created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found.
     * @param createCustomContentRequest The createCustomContentRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createCustomContentWithResponseSpec(@jakarta.annotation.Nonnull CreateCustomContentRequest createCustomContentRequest) throws RestClientResponseException {
        return createCustomContentRequestCreation(createCustomContentRequest);
    }

    /**
     * Delete custom content
     * Delete a custom content by id.  Deleting a custom content will either move it to the trash or permanently delete it (purge it), depending on the apiSupport. To permanently delete a **trashed** custom content, the endpoint must be called with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete custom content in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the custom content was deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the custom content is not found.
     * @param id The ID of the custom content to be deleted.
     * @param purge If attempting to purge the custom content.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteCustomContentRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteCustomContent", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "purge", purge));

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete custom content
     * Delete a custom content by id.  Deleting a custom content will either move it to the trash or permanently delete it (purge it), depending on the apiSupport. To permanently delete a **trashed** custom content, the endpoint must be called with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete custom content in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the custom content was deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the custom content is not found.
     * @param id The ID of the custom content to be deleted.
     * @param purge If attempting to purge the custom content.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteCustomContent(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteCustomContentRequestCreation(id, purge).body(localVarReturnType);
    }

    /**
     * Delete custom content
     * Delete a custom content by id.  Deleting a custom content will either move it to the trash or permanently delete it (purge it), depending on the apiSupport. To permanently delete a **trashed** custom content, the endpoint must be called with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete custom content in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the custom content was deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the custom content is not found.
     * @param id The ID of the custom content to be deleted.
     * @param purge If attempting to purge the custom content.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteCustomContentWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteCustomContentRequestCreation(id, purge).toEntity(localVarReturnType);
    }

    /**
     * Delete custom content
     * Delete a custom content by id.  Deleting a custom content will either move it to the trash or permanently delete it (purge it), depending on the apiSupport. To permanently delete a **trashed** custom content, the endpoint must be called with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete custom content in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the custom content was deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the custom content is not found.
     * @param id The ID of the custom content to be deleted.
     * @param purge If attempting to purge the custom content.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteCustomContentWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge) throws RestClientResponseException {
        return deleteCustomContentRequestCreation(id, purge);
    }

    /**
     * Get custom content by id
     * Returns a specific piece of custom content.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content, and the corresponding space (if different from the container).
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param id The ID of the custom content to be returned. If you don&#39;t know the custom content ID, use Get Custom Content by Type and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this custom content in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this custom content in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeCollaborators Includes collaborators on the custom content.
     * @return CreateCustomContent201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable CustomContentBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getCustomContentById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "version", version));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-labels", includeLabels));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-properties", includeProperties));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-operations", includeOperations));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-versions", includeVersions));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-version", includeVersion));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-collaborators", includeCollaborators));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get custom content by id
     * Returns a specific piece of custom content.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content, and the corresponding space (if different from the container).
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param id The ID of the custom content to be returned. If you don&#39;t know the custom content ID, use Get Custom Content by Type and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this custom content in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this custom content in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeCollaborators Includes collaborators on the custom content.
     * @return CreateCustomContent201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateCustomContent201Response getCustomContentById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable CustomContentBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByIdRequestCreation(id, bodyFormat, version, includeLabels, includeProperties, includeOperations, includeVersions, includeVersion, includeCollaborators).body(localVarReturnType);
    }

    /**
     * Get custom content by id
     * Returns a specific piece of custom content.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content, and the corresponding space (if different from the container).
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param id The ID of the custom content to be returned. If you don&#39;t know the custom content ID, use Get Custom Content by Type and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this custom content in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this custom content in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeCollaborators Includes collaborators on the custom content.
     * @return ResponseEntity&lt;CreateCustomContent201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateCustomContent201Response> getCustomContentByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable CustomContentBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByIdRequestCreation(id, bodyFormat, version, includeLabels, includeProperties, includeOperations, includeVersions, includeVersion, includeCollaborators).toEntity(localVarReturnType);
    }

    /**
     * Get custom content by id
     * Returns a specific piece of custom content.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content, and the corresponding space (if different from the container).
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param id The ID of the custom content to be returned. If you don&#39;t know the custom content ID, use Get Custom Content by Type and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this custom content in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this custom content in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this custom content in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeCollaborators Includes collaborators on the custom content.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable CustomContentBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        return getCustomContentByIdRequestCreation(id, bodyFormat, version, includeLabels, includeProperties, includeOperations, includeVersions, includeVersion, includeCollaborators);
    }

    /**
     * Get custom content by type
     * Returns all custom content for a given type. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content, and the corresponding space (if different from the container).
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param id Filter the results based on custom content ids. Multiple custom content ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return MultiEntityResultCustomContent
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentByTypeRequestCreation(@jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        // verify the required parameter 'type' is set
        if (type == null) {
            throw new RestClientResponseException("Missing the required parameter 'type' when calling getCustomContentByType", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "type", type));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "id", id));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "space-id", spaceId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get custom content by type
     * Returns all custom content for a given type. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content, and the corresponding space (if different from the container).
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param id Filter the results based on custom content ids. Multiple custom content ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return MultiEntityResultCustomContent
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultCustomContent getCustomContentByType(@jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByTypeRequestCreation(type, id, spaceId, sort, cursor, limit, bodyFormat).body(localVarReturnType);
    }

    /**
     * Get custom content by type
     * Returns all custom content for a given type. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content, and the corresponding space (if different from the container).
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param id Filter the results based on custom content ids. Multiple custom content ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return ResponseEntity&lt;MultiEntityResultCustomContent&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultCustomContent> getCustomContentByTypeWithHttpInfo(@jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByTypeRequestCreation(type, id, spaceId, sort, cursor, limit, bodyFormat).toEntity(localVarReturnType);
    }

    /**
     * Get custom content by type
     * Returns all custom content for a given type. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content, and the corresponding space (if different from the container).
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param id Filter the results based on custom content ids. Multiple custom content ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentByTypeWithResponseSpec(@jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        return getCustomContentByTypeRequestCreation(type, id, spaceId, sort, cursor, limit, bodyFormat);
    }

    /**
     * Get custom content by type in blog post
     * Returns all custom content for a given type within a given blogpost. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content (blog post), and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the given blog post is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the blog post for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return MultiEntityResultCustomContent
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentByTypeInBlogPostRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getCustomContentByTypeInBlogPost", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'type' is set
        if (type == null) {
            throw new RestClientResponseException("Missing the required parameter 'type' when calling getCustomContentByTypeInBlogPost", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "type", type));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/custom-content", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get custom content by type in blog post
     * Returns all custom content for a given type within a given blogpost. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content (blog post), and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the given blog post is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the blog post for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return MultiEntityResultCustomContent
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultCustomContent getCustomContentByTypeInBlogPost(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByTypeInBlogPostRequestCreation(id, type, sort, cursor, limit, bodyFormat).body(localVarReturnType);
    }

    /**
     * Get custom content by type in blog post
     * Returns all custom content for a given type within a given blogpost. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content (blog post), and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the given blog post is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the blog post for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return ResponseEntity&lt;MultiEntityResultCustomContent&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultCustomContent> getCustomContentByTypeInBlogPostWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByTypeInBlogPostRequestCreation(id, type, sort, cursor, limit, bodyFormat).toEntity(localVarReturnType);
    }

    /**
     * Get custom content by type in blog post
     * Returns all custom content for a given type within a given blogpost. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content (blog post), and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the given blog post is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the blog post for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentByTypeInBlogPostWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        return getCustomContentByTypeInBlogPostRequestCreation(id, type, sort, cursor, limit, bodyFormat);
    }

    /**
     * Get custom content by type in page
     * Returns all custom content for a given type within a given page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content (page), and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the given page is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the page for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return MultiEntityResultCustomContent
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentByTypeInPageRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getCustomContentByTypeInPage", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'type' is set
        if (type == null) {
            throw new RestClientResponseException("Missing the required parameter 'type' when calling getCustomContentByTypeInPage", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "type", type));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/custom-content", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get custom content by type in page
     * Returns all custom content for a given type within a given page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content (page), and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the given page is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the page for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return MultiEntityResultCustomContent
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultCustomContent getCustomContentByTypeInPage(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByTypeInPageRequestCreation(id, type, sort, cursor, limit, bodyFormat).body(localVarReturnType);
    }

    /**
     * Get custom content by type in page
     * Returns all custom content for a given type within a given page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content (page), and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the given page is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the page for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return ResponseEntity&lt;MultiEntityResultCustomContent&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultCustomContent> getCustomContentByTypeInPageWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByTypeInPageRequestCreation(id, type, sort, cursor, limit, bodyFormat).toEntity(localVarReturnType);
    }

    /**
     * Get custom content by type in page
     * Returns all custom content for a given type within a given page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content, the container of the custom content (page), and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the given page is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the page for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentByTypeInPageWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable CustomContentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        return getCustomContentByTypeInPageRequestCreation(id, type, sort, cursor, limit, bodyFormat);
    }

    /**
     * Get custom content by type in space
     * Returns all custom content for a given type within a given space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the space is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the space for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return MultiEntityResultCustomContent
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentByTypeInSpaceRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getCustomContentByTypeInSpace", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'type' is set
        if (type == null) {
            throw new RestClientResponseException("Missing the required parameter 'type' when calling getCustomContentByTypeInSpace", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "type", type));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/custom-content", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get custom content by type in space
     * Returns all custom content for a given type within a given space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the space is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the space for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return MultiEntityResultCustomContent
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultCustomContent getCustomContentByTypeInSpace(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByTypeInSpaceRequestCreation(id, type, cursor, limit, bodyFormat).body(localVarReturnType);
    }

    /**
     * Get custom content by type in space
     * Returns all custom content for a given type within a given space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the space is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the space for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return ResponseEntity&lt;MultiEntityResultCustomContent&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultCustomContent> getCustomContentByTypeInSpaceWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContent> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentByTypeInSpaceRequestCreation(id, type, cursor, limit, bodyFormat).toEntity(localVarReturnType);
    }

    /**
     * Get custom content by type in space
     * Returns all custom content for a given type within a given space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and the corresponding space.
     * <p><b>200</b> - Returned if the requested custom content is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the space is not found. Returned if the type of custom content is not found. Note, this is distinct from the type being present, but no instances of the type, which would be a 200 with empty results.
     * @param id The ID of the space for which custom content should be returned.
     * @param type The type of custom content being requested. See: https://developer.atlassian.com/cloud/confluence/custom-content/ for additional details on custom content.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentByTypeInSpaceWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull String type, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat) throws RestClientResponseException {
        return getCustomContentByTypeInSpaceRequestCreation(id, type, cursor, limit, bodyFormat);
    }

    /**
     * Update custom content
     * Update a custom content by id. At most one of &#x60;spaceId&#x60;, &#x60;pageId&#x60;, &#x60;blogPostId&#x60;, or &#x60;customContentId&#x60; is allowed in the request body. Note that if &#x60;spaceId&#x60; is specified, it must be the same as the &#x60;spaceId&#x60; used for creating the custom content as moving custom content to a different space is not supported.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to update custom content in the space.
     * <p><b>200</b> - Returned if the requested custom content is updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found.
     * @param id The ID of the custom content to be updated. If you don&#39;t know the custom content ID, use Get Custom Content by Type and filter the results.
     * @param updateCustomContentRequest The updateCustomContentRequest parameter
     * @return CreateCustomContent201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateCustomContentRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateCustomContentRequest updateCustomContentRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling updateCustomContent", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateCustomContentRequest' is set
        if (updateCustomContentRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateCustomContentRequest' when calling updateCustomContent", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{id}", HttpMethod.PUT, pathParams, localVarQueryParams, updateCustomContentRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update custom content
     * Update a custom content by id. At most one of &#x60;spaceId&#x60;, &#x60;pageId&#x60;, &#x60;blogPostId&#x60;, or &#x60;customContentId&#x60; is allowed in the request body. Note that if &#x60;spaceId&#x60; is specified, it must be the same as the &#x60;spaceId&#x60; used for creating the custom content as moving custom content to a different space is not supported.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to update custom content in the space.
     * <p><b>200</b> - Returned if the requested custom content is updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found.
     * @param id The ID of the custom content to be updated. If you don&#39;t know the custom content ID, use Get Custom Content by Type and filter the results.
     * @param updateCustomContentRequest The updateCustomContentRequest parameter
     * @return CreateCustomContent201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateCustomContent201Response updateCustomContent(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateCustomContentRequest updateCustomContentRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateCustomContentRequestCreation(id, updateCustomContentRequest).body(localVarReturnType);
    }

    /**
     * Update custom content
     * Update a custom content by id. At most one of &#x60;spaceId&#x60;, &#x60;pageId&#x60;, &#x60;blogPostId&#x60;, or &#x60;customContentId&#x60; is allowed in the request body. Note that if &#x60;spaceId&#x60; is specified, it must be the same as the &#x60;spaceId&#x60; used for creating the custom content as moving custom content to a different space is not supported.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to update custom content in the space.
     * <p><b>200</b> - Returned if the requested custom content is updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found.
     * @param id The ID of the custom content to be updated. If you don&#39;t know the custom content ID, use Get Custom Content by Type and filter the results.
     * @param updateCustomContentRequest The updateCustomContentRequest parameter
     * @return ResponseEntity&lt;CreateCustomContent201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateCustomContent201Response> updateCustomContentWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateCustomContentRequest updateCustomContentRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateCustomContent201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateCustomContentRequestCreation(id, updateCustomContentRequest).toEntity(localVarReturnType);
    }

    /**
     * Update custom content
     * Update a custom content by id. At most one of &#x60;spaceId&#x60;, &#x60;pageId&#x60;, &#x60;blogPostId&#x60;, or &#x60;customContentId&#x60; is allowed in the request body. Note that if &#x60;spaceId&#x60; is specified, it must be the same as the &#x60;spaceId&#x60; used for creating the custom content as moving custom content to a different space is not supported.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to update custom content in the space.
     * <p><b>200</b> - Returned if the requested custom content is updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the type of custom content is not found.
     * @param id The ID of the custom content to be updated. If you don&#39;t know the custom content ID, use Get Custom Content by Type and filter the results.
     * @param updateCustomContentRequest The updateCustomContentRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateCustomContentWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateCustomContentRequest updateCustomContentRequest) throws RestClientResponseException {
        return updateCustomContentRequestCreation(id, updateCustomContentRequest);
    }
}
