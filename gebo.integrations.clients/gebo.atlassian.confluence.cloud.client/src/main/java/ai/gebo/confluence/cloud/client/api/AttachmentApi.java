package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.AttachmentSortOrder;
import ai.gebo.confluence.cloud.client.model.GetAttachmentById200Response;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultAttachment;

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
public class AttachmentApi {
    private ApiClient apiClient;

    public AttachmentApi() {
        this(new ApiClient());
    }

    public AttachmentApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Delete attachment
     * Delete an attachment by id.  Deleting an attachment moves the attachment to the trash, where it can be restored later. To permanently delete an attachment (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** attachment with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the container of the attachment. Permission to delete attachments in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the attachment was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided attachment does not exist - The user does not have permissions to view the container of the attachment - The user does not have the needed permissions to delete an attachment in the space
     * @param id The ID of the attachment to be deleted.
     * @param purge If attempting to purge the attachment.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteAttachmentRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteAttachment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        return apiClient.invokeAPI("/attachments/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete attachment
     * Delete an attachment by id.  Deleting an attachment moves the attachment to the trash, where it can be restored later. To permanently delete an attachment (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** attachment with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the container of the attachment. Permission to delete attachments in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the attachment was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided attachment does not exist - The user does not have permissions to view the container of the attachment - The user does not have the needed permissions to delete an attachment in the space
     * @param id The ID of the attachment to be deleted.
     * @param purge If attempting to purge the attachment.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteAttachment(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteAttachmentRequestCreation(id, purge).body(localVarReturnType);
    }

    /**
     * Delete attachment
     * Delete an attachment by id.  Deleting an attachment moves the attachment to the trash, where it can be restored later. To permanently delete an attachment (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** attachment with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the container of the attachment. Permission to delete attachments in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the attachment was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided attachment does not exist - The user does not have permissions to view the container of the attachment - The user does not have the needed permissions to delete an attachment in the space
     * @param id The ID of the attachment to be deleted.
     * @param purge If attempting to purge the attachment.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteAttachmentWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteAttachmentRequestCreation(id, purge).toEntity(localVarReturnType);
    }

    /**
     * Delete attachment
     * Delete an attachment by id.  Deleting an attachment moves the attachment to the trash, where it can be restored later. To permanently delete an attachment (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** attachment with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the container of the attachment. Permission to delete attachments in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the attachment was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided attachment does not exist - The user does not have permissions to view the container of the attachment - The user does not have the needed permissions to delete an attachment in the space
     * @param id The ID of the attachment to be deleted.
     * @param purge If attempting to purge the attachment.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteAttachmentWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge) throws RestClientResponseException {
        return deleteAttachmentRequestCreation(id, purge);
    }

    /**
     * Get attachment by id
     * Returns a specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment&#39;s container.
     * <p><b>200</b> - Returned if the requested attachment is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested attachment or the attachment was not found.
     * @param id The ID of the attachment to be returned. If you don&#39;t know the attachment&#39;s ID, use Get attachments for page/blogpost/custom content.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this attachment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this attachment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeCollaborators Includes collaborators on the attachment.
     * @return GetAttachmentById200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentByIdRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getAttachmentById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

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

        ParameterizedTypeReference<GetAttachmentById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get attachment by id
     * Returns a specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment&#39;s container.
     * <p><b>200</b> - Returned if the requested attachment is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested attachment or the attachment was not found.
     * @param id The ID of the attachment to be returned. If you don&#39;t know the attachment&#39;s ID, use Get attachments for page/blogpost/custom content.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this attachment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this attachment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeCollaborators Includes collaborators on the attachment.
     * @return GetAttachmentById200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public GetAttachmentById200Response getAttachmentById(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        ParameterizedTypeReference<GetAttachmentById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentByIdRequestCreation(id, version, includeLabels, includeProperties, includeOperations, includeVersions, includeVersion, includeCollaborators).body(localVarReturnType);
    }

    /**
     * Get attachment by id
     * Returns a specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment&#39;s container.
     * <p><b>200</b> - Returned if the requested attachment is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested attachment or the attachment was not found.
     * @param id The ID of the attachment to be returned. If you don&#39;t know the attachment&#39;s ID, use Get attachments for page/blogpost/custom content.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this attachment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this attachment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeCollaborators Includes collaborators on the attachment.
     * @return ResponseEntity&lt;GetAttachmentById200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GetAttachmentById200Response> getAttachmentByIdWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        ParameterizedTypeReference<GetAttachmentById200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentByIdRequestCreation(id, version, includeLabels, includeProperties, includeOperations, includeVersions, includeVersion, includeCollaborators).toEntity(localVarReturnType);
    }

    /**
     * Get attachment by id
     * Returns a specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment&#39;s container.
     * <p><b>200</b> - Returned if the requested attachment is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested attachment or the attachment was not found.
     * @param id The ID of the attachment to be returned. If you don&#39;t know the attachment&#39;s ID, use Get attachments for page/blogpost/custom content.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this attachment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this attachment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this attachment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeCollaborators Includes collaborators on the attachment.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentByIdWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        return getAttachmentByIdRequestCreation(id, version, includeLabels, includeProperties, includeOperations, includeVersions, includeVersion, includeCollaborators);
    }

    /**
     * Download attachment thumbnail by id
     * Redirects the client to a URL that serves an attachment thumbnail&#39;s binary data.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment&#39;s container.
     * <p><b>302</b> - Returned if download URL is found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested attachment or the attachment was not found.
     * @param id The ID of the attachment to be returned. If you don&#39;t know the attachment&#39;s ID, use Get attachments for page/blogpost/custom content.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param height Allows you to define the thumbnail height.
     * @param width Allows you to define the thumbnail width.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentThumbnailByIdRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Integer height, @jakarta.annotation.Nullable Integer width) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getAttachmentThumbnailById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "version", version));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "height", height));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "width", width));

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{id}/thumbnail/download", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Download attachment thumbnail by id
     * Redirects the client to a URL that serves an attachment thumbnail&#39;s binary data.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment&#39;s container.
     * <p><b>302</b> - Returned if download URL is found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested attachment or the attachment was not found.
     * @param id The ID of the attachment to be returned. If you don&#39;t know the attachment&#39;s ID, use Get attachments for page/blogpost/custom content.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param height Allows you to define the thumbnail height.
     * @param width Allows you to define the thumbnail width.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void getAttachmentThumbnailById(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Integer height, @jakarta.annotation.Nullable Integer width) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        getAttachmentThumbnailByIdRequestCreation(id, version, height, width).body(localVarReturnType);
    }

    /**
     * Download attachment thumbnail by id
     * Redirects the client to a URL that serves an attachment thumbnail&#39;s binary data.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment&#39;s container.
     * <p><b>302</b> - Returned if download URL is found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested attachment or the attachment was not found.
     * @param id The ID of the attachment to be returned. If you don&#39;t know the attachment&#39;s ID, use Get attachments for page/blogpost/custom content.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param height Allows you to define the thumbnail height.
     * @param width Allows you to define the thumbnail width.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> getAttachmentThumbnailByIdWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Integer height, @jakarta.annotation.Nullable Integer width) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentThumbnailByIdRequestCreation(id, version, height, width).toEntity(localVarReturnType);
    }

    /**
     * Download attachment thumbnail by id
     * Redirects the client to a URL that serves an attachment thumbnail&#39;s binary data.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment&#39;s container.
     * <p><b>302</b> - Returned if download URL is found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested attachment or the attachment was not found.
     * @param id The ID of the attachment to be returned. If you don&#39;t know the attachment&#39;s ID, use Get attachments for page/blogpost/custom content.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param height Allows you to define the thumbnail height.
     * @param width Allows you to define the thumbnail width.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentThumbnailByIdWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Integer height, @jakarta.annotation.Nullable Integer width) throws RestClientResponseException {
        return getAttachmentThumbnailByIdRequestCreation(id, version, height, width);
    }

    /**
     * Get attachments
     * Returns all attachments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the container of the attachment.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentsRequestCreation(@jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "mediaType", mediaType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "filename", filename));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get attachments
     * Returns all attachments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the container of the attachment.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAttachment getAttachments(@jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentsRequestCreation(sort, cursor, status, mediaType, filename, limit).body(localVarReturnType);
    }

    /**
     * Get attachments
     * Returns all attachments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the container of the attachment.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAttachment&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAttachment> getAttachmentsWithHttpInfo(@jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentsRequestCreation(sort, cursor, status, mediaType, filename, limit).toEntity(localVarReturnType);
    }

    /**
     * Get attachments
     * Returns all attachments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the container of the attachment.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentsWithResponseSpec(@jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getAttachmentsRequestCreation(sort, cursor, status, mediaType, filename, limit);
    }

    /**
     * Get attachments for blog post
     * Returns the attachments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogpostAttachmentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogpostAttachments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "mediaType", mediaType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "filename", filename));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/attachments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get attachments for blog post
     * Returns the attachments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAttachment getBlogpostAttachments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogpostAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit).body(localVarReturnType);
    }

    /**
     * Get attachments for blog post
     * Returns the attachments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAttachment&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAttachment> getBlogpostAttachmentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogpostAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit).toEntity(localVarReturnType);
    }

    /**
     * Get attachments for blog post
     * Returns the attachments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogpostAttachmentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getBlogpostAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit);
    }

    /**
     * Get attachments for custom content
     * Returns the attachments of specific custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the custom content and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param id The ID of the custom content for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentAttachmentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getCustomContentAttachments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "mediaType", mediaType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "filename", filename));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{id}/attachments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get attachments for custom content
     * Returns the attachments of specific custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the custom content and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param id The ID of the custom content for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAttachment getCustomContentAttachments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit).body(localVarReturnType);
    }

    /**
     * Get attachments for custom content
     * Returns the attachments of specific custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the custom content and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param id The ID of the custom content for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAttachment&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAttachment> getCustomContentAttachmentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit).toEntity(localVarReturnType);
    }

    /**
     * Get attachments for custom content
     * Returns the attachments of specific custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the custom content and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param id The ID of the custom content for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentAttachmentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getCustomContentAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit);
    }

    /**
     * Get attachments for label
     * Returns the attachments of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getLabelAttachmentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getLabelAttachments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/labels/{id}/attachments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get attachments for label
     * Returns the attachments of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAttachment getLabelAttachments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getLabelAttachmentsRequestCreation(id, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get attachments for label
     * Returns the attachments of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAttachment&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAttachment> getLabelAttachmentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getLabelAttachmentsRequestCreation(id, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get attachments for label
     * Returns the attachments of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getLabelAttachmentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getLabelAttachmentsRequestCreation(id, sort, cursor, limit);
    }

    /**
     * Get attachments for page
     * Returns the attachments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageAttachmentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageAttachments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "mediaType", mediaType));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "filename", filename));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/attachments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get attachments for page
     * Returns the attachments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultAttachment
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAttachment getPageAttachments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit).body(localVarReturnType);
    }

    /**
     * Get attachments for page
     * Returns the attachments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAttachment&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAttachment> getPageAttachmentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachment> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit).toEntity(localVarReturnType);
    }

    /**
     * Get attachments for page
     * Returns the attachments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which attachments should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param status Filter the results to attachments based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param mediaType Filters on the mediaType of attachments. Only one may be specified.
     * @param filename Filters on the file-name of attachments. Only one may be specified.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageAttachmentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable AttachmentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String mediaType, @jakarta.annotation.Nullable String filename, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPageAttachmentsRequestCreation(id, sort, cursor, status, mediaType, filename, limit);
    }
}
