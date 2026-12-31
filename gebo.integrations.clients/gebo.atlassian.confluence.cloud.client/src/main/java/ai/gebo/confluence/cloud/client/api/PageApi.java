package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CreatePage200Response;
import ai.gebo.confluence.cloud.client.model.CreatePageRequest;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultPage;
import ai.gebo.confluence.cloud.client.model.PageSortOrder;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentation;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentationSingle;
import ai.gebo.confluence.cloud.client.model.UpdatePageRequest;
import ai.gebo.confluence.cloud.client.model.UpdatePageTitleRequest;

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
public class PageApi {
    private ApiClient apiClient;

    public PageApi() {
        this(new ApiClient());
    }

    public PageApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create page
     * Creates a page in the space.  Pages are created as published by default unless specified as a draft in the status field. If creating a published page, the title must be specified.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a page in the space.
     * <p><b>200</b> - Returned if the page was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a page in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createPageRequest The createPageRequest parameter
     * @param embedded Tag the content as embedded and content will be created in NCS.
     * @param _private The page will be private. Only the user who creates this page will have permission to view and edit one.
     * @param rootLevel The page will be created at the root level of the space (outside the space homepage tree). If true, then a  value may not be supplied for the &#x60;parentId&#x60; body parameter.
     * @return CreatePage200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createPageRequestCreation(@jakarta.annotation.Nonnull CreatePageRequest createPageRequest, @jakarta.annotation.Nullable Boolean embedded, @jakarta.annotation.Nullable Boolean _private, @jakarta.annotation.Nullable Boolean rootLevel) throws RestClientResponseException {
        // verify the required parameter 'createPageRequest' is set
        if (createPageRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createPageRequest' when calling createPage", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "embedded", embedded));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "private", _private));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "root-level", rootLevel));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages", HttpMethod.POST, pathParams, localVarQueryParams, createPageRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create page
     * Creates a page in the space.  Pages are created as published by default unless specified as a draft in the status field. If creating a published page, the title must be specified.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a page in the space.
     * <p><b>200</b> - Returned if the page was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a page in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createPageRequest The createPageRequest parameter
     * @param embedded Tag the content as embedded and content will be created in NCS.
     * @param _private The page will be private. Only the user who creates this page will have permission to view and edit one.
     * @param rootLevel The page will be created at the root level of the space (outside the space homepage tree). If true, then a  value may not be supplied for the &#x60;parentId&#x60; body parameter.
     * @return CreatePage200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreatePage200Response createPage(@jakarta.annotation.Nonnull CreatePageRequest createPageRequest, @jakarta.annotation.Nullable Boolean embedded, @jakarta.annotation.Nullable Boolean _private, @jakarta.annotation.Nullable Boolean rootLevel) throws RestClientResponseException {
        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createPageRequestCreation(createPageRequest, embedded, _private, rootLevel).body(localVarReturnType);
    }

    /**
     * Create page
     * Creates a page in the space.  Pages are created as published by default unless specified as a draft in the status field. If creating a published page, the title must be specified.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a page in the space.
     * <p><b>200</b> - Returned if the page was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a page in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createPageRequest The createPageRequest parameter
     * @param embedded Tag the content as embedded and content will be created in NCS.
     * @param _private The page will be private. Only the user who creates this page will have permission to view and edit one.
     * @param rootLevel The page will be created at the root level of the space (outside the space homepage tree). If true, then a  value may not be supplied for the &#x60;parentId&#x60; body parameter.
     * @return ResponseEntity&lt;CreatePage200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreatePage200Response> createPageWithHttpInfo(@jakarta.annotation.Nonnull CreatePageRequest createPageRequest, @jakarta.annotation.Nullable Boolean embedded, @jakarta.annotation.Nullable Boolean _private, @jakarta.annotation.Nullable Boolean rootLevel) throws RestClientResponseException {
        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createPageRequestCreation(createPageRequest, embedded, _private, rootLevel).toEntity(localVarReturnType);
    }

    /**
     * Create page
     * Creates a page in the space.  Pages are created as published by default unless specified as a draft in the status field. If creating a published page, the title must be specified.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a page in the space.
     * <p><b>200</b> - Returned if the page was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a page in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createPageRequest The createPageRequest parameter
     * @param embedded Tag the content as embedded and content will be created in NCS.
     * @param _private The page will be private. Only the user who creates this page will have permission to view and edit one.
     * @param rootLevel The page will be created at the root level of the space (outside the space homepage tree). If true, then a  value may not be supplied for the &#x60;parentId&#x60; body parameter.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createPageWithResponseSpec(@jakarta.annotation.Nonnull CreatePageRequest createPageRequest, @jakarta.annotation.Nullable Boolean embedded, @jakarta.annotation.Nullable Boolean _private, @jakarta.annotation.Nullable Boolean rootLevel) throws RestClientResponseException {
        return createPageRequestCreation(createPageRequest, embedded, _private, rootLevel);
    }

    /**
     * Delete page
     * Delete a page by id.  By default this will delete pages that are non-drafts. To delete a page that is a draft, the endpoint must be called on a  draft with the following param &#x60;draft&#x3D;true&#x60;. Discarded drafts are not sent to the trash and are permanently deleted.  Deleting a page moves the page to the trash, where it can be restored later. To permanently delete a page (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** page with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the page and its corresponding space. Permission to delete pages in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the page was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to delete a page in the space
     * @param id The ID of the page to be deleted.
     * @param purge If attempting to purge the page.
     * @param draft If attempting to delete a page that is a draft.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deletePageRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge, @jakarta.annotation.Nullable Boolean draft) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deletePage", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "purge", purge));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "draft", draft));

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete page
     * Delete a page by id.  By default this will delete pages that are non-drafts. To delete a page that is a draft, the endpoint must be called on a  draft with the following param &#x60;draft&#x3D;true&#x60;. Discarded drafts are not sent to the trash and are permanently deleted.  Deleting a page moves the page to the trash, where it can be restored later. To permanently delete a page (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** page with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the page and its corresponding space. Permission to delete pages in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the page was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to delete a page in the space
     * @param id The ID of the page to be deleted.
     * @param purge If attempting to purge the page.
     * @param draft If attempting to delete a page that is a draft.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deletePage(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge, @jakarta.annotation.Nullable Boolean draft) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deletePageRequestCreation(id, purge, draft).body(localVarReturnType);
    }

    /**
     * Delete page
     * Delete a page by id.  By default this will delete pages that are non-drafts. To delete a page that is a draft, the endpoint must be called on a  draft with the following param &#x60;draft&#x3D;true&#x60;. Discarded drafts are not sent to the trash and are permanently deleted.  Deleting a page moves the page to the trash, where it can be restored later. To permanently delete a page (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** page with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the page and its corresponding space. Permission to delete pages in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the page was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to delete a page in the space
     * @param id The ID of the page to be deleted.
     * @param purge If attempting to purge the page.
     * @param draft If attempting to delete a page that is a draft.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deletePageWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge, @jakarta.annotation.Nullable Boolean draft) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deletePageRequestCreation(id, purge, draft).toEntity(localVarReturnType);
    }

    /**
     * Delete page
     * Delete a page by id.  By default this will delete pages that are non-drafts. To delete a page that is a draft, the endpoint must be called on a  draft with the following param &#x60;draft&#x3D;true&#x60;. Discarded drafts are not sent to the trash and are permanently deleted.  Deleting a page moves the page to the trash, where it can be restored later. To permanently delete a page (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** page with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the page and its corresponding space. Permission to delete pages in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the page was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to delete a page in the space
     * @param id The ID of the page to be deleted.
     * @param purge If attempting to purge the page.
     * @param draft If attempting to delete a page that is a draft.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deletePageWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge, @jakarta.annotation.Nullable Boolean draft) throws RestClientResponseException {
        return deletePageRequestCreation(id, purge, draft);
    }

    /**
     * Get pages for label
     * Returns the pages of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested pages for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which pages should be returned.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getLabelPagesRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getLabelPages", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "space-id", spaceId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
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

        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/labels/{id}/pages", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get pages for label
     * Returns the pages of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested pages for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which pages should be returned.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultPage getLabelPages(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getLabelPagesRequestCreation(id, spaceId, bodyFormat, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get pages for label
     * Returns the pages of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested pages for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which pages should be returned.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultPage&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultPage> getLabelPagesWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getLabelPagesRequestCreation(id, spaceId, bodyFormat, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get pages for label
     * Returns the pages of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested pages for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which pages should be returned.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getLabelPagesWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getLabelPagesRequestCreation(id, spaceId, bodyFormat, sort, cursor, limit);
    }

    /**
     * Get page by id
     * Returns a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested page is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page to be returned. If you don&#39;t know the page ID, use Get pages and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param getDraft Retrieve the draft version of this page.
     * @param status Filter the page being retrieved by its status.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this page in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this page in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeFavoritedByCurrentUserStatus Includes whether this page has been favorited by the current user.
     * @param includeWebresources Includes web resources that can be used to render page content on a client.
     * @param includeCollaborators Includes collaborators on the page.
     * @param includeDirectChildren Includes direct children of the page, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @return CreatePage200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Boolean getDraft, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeFavoritedByCurrentUserStatus, @jakarta.annotation.Nullable Boolean includeWebresources, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "get-draft", getDraft));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "version", version));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-labels", includeLabels));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-properties", includeProperties));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-operations", includeOperations));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-likes", includeLikes));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-versions", includeVersions));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-version", includeVersion));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-favorited-by-current-user-status", includeFavoritedByCurrentUserStatus));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-webresources", includeWebresources));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-collaborators", includeCollaborators));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-direct-children", includeDirectChildren));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get page by id
     * Returns a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested page is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page to be returned. If you don&#39;t know the page ID, use Get pages and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param getDraft Retrieve the draft version of this page.
     * @param status Filter the page being retrieved by its status.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this page in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this page in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeFavoritedByCurrentUserStatus Includes whether this page has been favorited by the current user.
     * @param includeWebresources Includes web resources that can be used to render page content on a client.
     * @param includeCollaborators Includes collaborators on the page.
     * @param includeDirectChildren Includes direct children of the page, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @return CreatePage200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreatePage200Response getPageById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Boolean getDraft, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeFavoritedByCurrentUserStatus, @jakarta.annotation.Nullable Boolean includeWebresources, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren) throws RestClientResponseException {
        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageByIdRequestCreation(id, bodyFormat, getDraft, status, version, includeLabels, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion, includeFavoritedByCurrentUserStatus, includeWebresources, includeCollaborators, includeDirectChildren).body(localVarReturnType);
    }

    /**
     * Get page by id
     * Returns a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested page is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page to be returned. If you don&#39;t know the page ID, use Get pages and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param getDraft Retrieve the draft version of this page.
     * @param status Filter the page being retrieved by its status.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this page in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this page in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeFavoritedByCurrentUserStatus Includes whether this page has been favorited by the current user.
     * @param includeWebresources Includes web resources that can be used to render page content on a client.
     * @param includeCollaborators Includes collaborators on the page.
     * @param includeDirectChildren Includes direct children of the page, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @return ResponseEntity&lt;CreatePage200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreatePage200Response> getPageByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Boolean getDraft, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeFavoritedByCurrentUserStatus, @jakarta.annotation.Nullable Boolean includeWebresources, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren) throws RestClientResponseException {
        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageByIdRequestCreation(id, bodyFormat, getDraft, status, version, includeLabels, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion, includeFavoritedByCurrentUserStatus, includeWebresources, includeCollaborators, includeDirectChildren).toEntity(localVarReturnType);
    }

    /**
     * Get page by id
     * Returns a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested page is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page to be returned. If you don&#39;t know the page ID, use Get pages and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param getDraft Retrieve the draft version of this page.
     * @param status Filter the page being retrieved by its status.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this page in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this page in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this page in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeFavoritedByCurrentUserStatus Includes whether this page has been favorited by the current user.
     * @param includeWebresources Includes web resources that can be used to render page content on a client.
     * @param includeCollaborators Includes collaborators on the page.
     * @param includeDirectChildren Includes direct children of the page, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Boolean getDraft, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeFavoritedByCurrentUserStatus, @jakarta.annotation.Nullable Boolean includeWebresources, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren) throws RestClientResponseException {
        return getPageByIdRequestCreation(id, bodyFormat, getDraft, status, version, includeLabels, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion, includeFavoritedByCurrentUserStatus, includeWebresources, includeCollaborators, includeDirectChildren);
    }

    /**
     * Get pages
     * Returns all pages. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only pages that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested pages are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param id Filter the results based on page ids. Multiple page ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to pages based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param title Filter the results to pages based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param subtype Filter the results to pages based on their subtype.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPagesRequestCreation(@jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String subtype, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "id", id));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "space-id", spaceId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "title", title));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "subtype", subtype));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get pages
     * Returns all pages. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only pages that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested pages are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param id Filter the results based on page ids. Multiple page ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to pages based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param title Filter the results to pages based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param subtype Filter the results to pages based on their subtype.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultPage getPages(@jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String subtype, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPagesRequestCreation(id, spaceId, sort, status, title, bodyFormat, subtype, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get pages
     * Returns all pages. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only pages that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested pages are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param id Filter the results based on page ids. Multiple page ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to pages based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param title Filter the results to pages based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param subtype Filter the results to pages based on their subtype.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultPage&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultPage> getPagesWithHttpInfo(@jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String subtype, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPagesRequestCreation(id, spaceId, sort, status, title, bodyFormat, subtype, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get pages
     * Returns all pages. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only pages that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested pages are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param id Filter the results based on page ids. Multiple page ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to pages based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param title Filter the results to pages based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param subtype Filter the results to pages based on their subtype.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPagesWithResponseSpec(@jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String subtype, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPagesRequestCreation(id, spaceId, sort, status, title, bodyFormat, subtype, cursor, limit);
    }

    /**
     * Get pages in space
     * Returns all pages in a space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space. Only pages that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested pages are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param id The ID of the space for which pages should be returned.
     * @param depth Filter the results to pages at the root level of the space or to all pages in the space.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to pages based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param title Filter the results to pages based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPagesInSpaceRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String depth, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPagesInSpace", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "depth", depth));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "title", title));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/pages", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get pages in space
     * Returns all pages in a space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space. Only pages that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested pages are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param id The ID of the space for which pages should be returned.
     * @param depth Filter the results to pages at the root level of the space or to all pages in the space.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to pages based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param title Filter the results to pages based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultPage getPagesInSpace(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String depth, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPagesInSpaceRequestCreation(id, depth, sort, status, title, bodyFormat, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get pages in space
     * Returns all pages in a space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space. Only pages that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested pages are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param id The ID of the space for which pages should be returned.
     * @param depth Filter the results to pages at the root level of the space or to all pages in the space.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to pages based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param title Filter the results to pages based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultPage&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultPage> getPagesInSpaceWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String depth, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPagesInSpaceRequestCreation(id, depth, sort, status, title, bodyFormat, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get pages in space
     * Returns all pages in a space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space. Only pages that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested pages are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param id The ID of the space for which pages should be returned.
     * @param depth Filter the results to pages at the root level of the space or to all pages in the space.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to pages based on their status. By default, &#x60;current&#x60; and &#x60;archived&#x60; are used.
     * @param title Filter the results to pages based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPagesInSpaceWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String depth, @jakarta.annotation.Nullable PageSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPagesInSpaceRequestCreation(id, depth, sort, status, title, bodyFormat, cursor, limit);
    }

    /**
     * Update page
     * Update a page by id.  When the \&quot;current\&quot; version is updated, the provided body content is considered as the latest version. This latest body content will be attempted to be merged into the draft version through a content reconciliation algorithm. If two versions are significantly diverged,  the latest provided content may entirely override what was previously in the draft.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space. Permission to update pages in the space.
     * <p><b>200</b> - Returned if the requested page is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to update a page in the space - The user provides a parentId for a page that does not exist or they do not have permission to view - There are no spaces associated with the given spaceId
     * <p><b>409</b> - Returned if content approvals are enabled for the site and the page&#39;s space is configured to require approval before publishing. Save the changes as a draft, then complete the approval workflow to publish.
     * @param id The ID of the page to be updated. If you don&#39;t know the page ID, use Get Pages and filter the results.
     * @param updatePageRequest The updatePageRequest parameter
     * @return CreatePage200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updatePageRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdatePageRequest updatePageRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling updatePage", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updatePageRequest' is set
        if (updatePageRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'updatePageRequest' when calling updatePage", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}", HttpMethod.PUT, pathParams, localVarQueryParams, updatePageRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update page
     * Update a page by id.  When the \&quot;current\&quot; version is updated, the provided body content is considered as the latest version. This latest body content will be attempted to be merged into the draft version through a content reconciliation algorithm. If two versions are significantly diverged,  the latest provided content may entirely override what was previously in the draft.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space. Permission to update pages in the space.
     * <p><b>200</b> - Returned if the requested page is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to update a page in the space - The user provides a parentId for a page that does not exist or they do not have permission to view - There are no spaces associated with the given spaceId
     * <p><b>409</b> - Returned if content approvals are enabled for the site and the page&#39;s space is configured to require approval before publishing. Save the changes as a draft, then complete the approval workflow to publish.
     * @param id The ID of the page to be updated. If you don&#39;t know the page ID, use Get Pages and filter the results.
     * @param updatePageRequest The updatePageRequest parameter
     * @return CreatePage200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreatePage200Response updatePage(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdatePageRequest updatePageRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updatePageRequestCreation(id, updatePageRequest).body(localVarReturnType);
    }

    /**
     * Update page
     * Update a page by id.  When the \&quot;current\&quot; version is updated, the provided body content is considered as the latest version. This latest body content will be attempted to be merged into the draft version through a content reconciliation algorithm. If two versions are significantly diverged,  the latest provided content may entirely override what was previously in the draft.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space. Permission to update pages in the space.
     * <p><b>200</b> - Returned if the requested page is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to update a page in the space - The user provides a parentId for a page that does not exist or they do not have permission to view - There are no spaces associated with the given spaceId
     * <p><b>409</b> - Returned if content approvals are enabled for the site and the page&#39;s space is configured to require approval before publishing. Save the changes as a draft, then complete the approval workflow to publish.
     * @param id The ID of the page to be updated. If you don&#39;t know the page ID, use Get Pages and filter the results.
     * @param updatePageRequest The updatePageRequest parameter
     * @return ResponseEntity&lt;CreatePage200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreatePage200Response> updatePageWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdatePageRequest updatePageRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updatePageRequestCreation(id, updatePageRequest).toEntity(localVarReturnType);
    }

    /**
     * Update page
     * Update a page by id.  When the \&quot;current\&quot; version is updated, the provided body content is considered as the latest version. This latest body content will be attempted to be merged into the draft version through a content reconciliation algorithm. If two versions are significantly diverged,  the latest provided content may entirely override what was previously in the draft.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space. Permission to update pages in the space.
     * <p><b>200</b> - Returned if the requested page is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to update a page in the space - The user provides a parentId for a page that does not exist or they do not have permission to view - There are no spaces associated with the given spaceId
     * <p><b>409</b> - Returned if content approvals are enabled for the site and the page&#39;s space is configured to require approval before publishing. Save the changes as a draft, then complete the approval workflow to publish.
     * @param id The ID of the page to be updated. If you don&#39;t know the page ID, use Get Pages and filter the results.
     * @param updatePageRequest The updatePageRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updatePageWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdatePageRequest updatePageRequest) throws RestClientResponseException {
        return updatePageRequestCreation(id, updatePageRequest);
    }

    /**
     * Update page title
     * Updates the title of a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space. Permission to update pages in the space.
     * <p><b>200</b> - Returned if the requested page is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to update a page in the space - The user provides a parentId for a page that does not exist or they do not have permission to view - There are no spaces associated with the given spaceId
     * <p><b>409</b> - Returned if content approvals are enabled for the site and the page&#39;s space is configured to require approval before publishing. Save the title change as a draft, then complete the approval workflow to publish.
     * @param id The ID of the page to be updated. If you don&#39;t know the page ID, use Get Pages and filter the results
     * @param updatePageTitleRequest The updatePageTitleRequest parameter
     * @return CreatePage200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updatePageTitleRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdatePageTitleRequest updatePageTitleRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling updatePageTitle", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updatePageTitleRequest' is set
        if (updatePageTitleRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'updatePageTitleRequest' when calling updatePageTitle", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/title", HttpMethod.PUT, pathParams, localVarQueryParams, updatePageTitleRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update page title
     * Updates the title of a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space. Permission to update pages in the space.
     * <p><b>200</b> - Returned if the requested page is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to update a page in the space - The user provides a parentId for a page that does not exist or they do not have permission to view - There are no spaces associated with the given spaceId
     * <p><b>409</b> - Returned if content approvals are enabled for the site and the page&#39;s space is configured to require approval before publishing. Save the title change as a draft, then complete the approval workflow to publish.
     * @param id The ID of the page to be updated. If you don&#39;t know the page ID, use Get Pages and filter the results
     * @param updatePageTitleRequest The updatePageTitleRequest parameter
     * @return CreatePage200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreatePage200Response updatePageTitle(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdatePageTitleRequest updatePageTitleRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updatePageTitleRequestCreation(id, updatePageTitleRequest).body(localVarReturnType);
    }

    /**
     * Update page title
     * Updates the title of a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space. Permission to update pages in the space.
     * <p><b>200</b> - Returned if the requested page is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to update a page in the space - The user provides a parentId for a page that does not exist or they do not have permission to view - There are no spaces associated with the given spaceId
     * <p><b>409</b> - Returned if content approvals are enabled for the site and the page&#39;s space is configured to require approval before publishing. Save the title change as a draft, then complete the approval workflow to publish.
     * @param id The ID of the page to be updated. If you don&#39;t know the page ID, use Get Pages and filter the results
     * @param updatePageTitleRequest The updatePageTitleRequest parameter
     * @return ResponseEntity&lt;CreatePage200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreatePage200Response> updatePageTitleWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdatePageTitleRequest updatePageTitleRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreatePage200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updatePageTitleRequestCreation(id, updatePageTitleRequest).toEntity(localVarReturnType);
    }

    /**
     * Update page title
     * Updates the title of a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space. Permission to update pages in the space.
     * <p><b>200</b> - Returned if the requested page is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided page does not exist - The user does not have permissions to view the page - The user does not have the needed permissions to update a page in the space - The user provides a parentId for a page that does not exist or they do not have permission to view - There are no spaces associated with the given spaceId
     * <p><b>409</b> - Returned if content approvals are enabled for the site and the page&#39;s space is configured to require approval before publishing. Save the title change as a draft, then complete the approval workflow to publish.
     * @param id The ID of the page to be updated. If you don&#39;t know the page ID, use Get Pages and filter the results
     * @param updatePageTitleRequest The updatePageTitleRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updatePageTitleWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdatePageTitleRequest updatePageTitleRequest) throws RestClientResponseException {
        return updatePageTitleRequestCreation(id, updatePageTitleRequest);
    }
}
