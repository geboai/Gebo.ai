package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.BlogPostSortOrder;
import ai.gebo.confluence.cloud.client.model.CreateBlogPost200Response;
import ai.gebo.confluence.cloud.client.model.CreateBlogPostRequest;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultBlogPost;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentation;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentationSingle;
import ai.gebo.confluence.cloud.client.model.UpdateBlogPostRequest;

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
public class BlogPostApi {
    private ApiClient apiClient;

    public BlogPostApi() {
        this(new ApiClient());
    }

    public BlogPostApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create blog post
     * Creates a new blog post in the space specified by the spaceId.  By default this will create the blog post as a non-draft, unless the status is specified as draft. If creating a non-draft, the title must not be empty.  Currently only supports the storage representation specified in the body.representation enums below
     * <p><b>200</b> - Returned if the blog post was created successfully.
     * <p><b>400</b> - Returned if invalid values were passed in for any of the enums, a REQUIRED parameter was missing, or if the given title is a duplicate in the space
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request
     * <p><b>404</b> - Returned if: - The provided space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a blog post in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB)
     * @param createBlogPostRequest The createBlogPostRequest parameter
     * @param _private The blog post will be private. Only the user who creates this blog post will have permission to view and edit one.
     * @return CreateBlogPost200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createBlogPostRequestCreation(@jakarta.annotation.Nonnull CreateBlogPostRequest createBlogPostRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        // verify the required parameter 'createBlogPostRequest' is set
        if (createBlogPostRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createBlogPostRequest' when calling createBlogPost", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts", HttpMethod.POST, pathParams, localVarQueryParams, createBlogPostRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create blog post
     * Creates a new blog post in the space specified by the spaceId.  By default this will create the blog post as a non-draft, unless the status is specified as draft. If creating a non-draft, the title must not be empty.  Currently only supports the storage representation specified in the body.representation enums below
     * <p><b>200</b> - Returned if the blog post was created successfully.
     * <p><b>400</b> - Returned if invalid values were passed in for any of the enums, a REQUIRED parameter was missing, or if the given title is a duplicate in the space
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request
     * <p><b>404</b> - Returned if: - The provided space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a blog post in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB)
     * @param createBlogPostRequest The createBlogPostRequest parameter
     * @param _private The blog post will be private. Only the user who creates this blog post will have permission to view and edit one.
     * @return CreateBlogPost200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateBlogPost200Response createBlogPost(@jakarta.annotation.Nonnull CreateBlogPostRequest createBlogPostRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createBlogPostRequestCreation(createBlogPostRequest, _private).body(localVarReturnType);
    }

    /**
     * Create blog post
     * Creates a new blog post in the space specified by the spaceId.  By default this will create the blog post as a non-draft, unless the status is specified as draft. If creating a non-draft, the title must not be empty.  Currently only supports the storage representation specified in the body.representation enums below
     * <p><b>200</b> - Returned if the blog post was created successfully.
     * <p><b>400</b> - Returned if invalid values were passed in for any of the enums, a REQUIRED parameter was missing, or if the given title is a duplicate in the space
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request
     * <p><b>404</b> - Returned if: - The provided space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a blog post in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB)
     * @param createBlogPostRequest The createBlogPostRequest parameter
     * @param _private The blog post will be private. Only the user who creates this blog post will have permission to view and edit one.
     * @return ResponseEntity&lt;CreateBlogPost200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateBlogPost200Response> createBlogPostWithHttpInfo(@jakarta.annotation.Nonnull CreateBlogPostRequest createBlogPostRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createBlogPostRequestCreation(createBlogPostRequest, _private).toEntity(localVarReturnType);
    }

    /**
     * Create blog post
     * Creates a new blog post in the space specified by the spaceId.  By default this will create the blog post as a non-draft, unless the status is specified as draft. If creating a non-draft, the title must not be empty.  Currently only supports the storage representation specified in the body.representation enums below
     * <p><b>200</b> - Returned if the blog post was created successfully.
     * <p><b>400</b> - Returned if invalid values were passed in for any of the enums, a REQUIRED parameter was missing, or if the given title is a duplicate in the space
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request
     * <p><b>404</b> - Returned if: - The provided space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a blog post in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB)
     * @param createBlogPostRequest The createBlogPostRequest parameter
     * @param _private The blog post will be private. Only the user who creates this blog post will have permission to view and edit one.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createBlogPostWithResponseSpec(@jakarta.annotation.Nonnull CreateBlogPostRequest createBlogPostRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        return createBlogPostRequestCreation(createBlogPostRequest, _private);
    }

    /**
     * Delete blog post
     * Delete a blog post by id.  By default this will delete blog posts that are non-drafts. To delete a blog post that is a draft, the endpoint must be called on a  draft with the following param &#x60;draft&#x3D;true&#x60;. Discarded drafts are not sent to the trash and are permanently deleted.  Deleting a blog post that is not a draft moves the blog post to the trash, where it can be restored later. To permanently delete a blog post (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** blog post with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the blog post and its corresponding space. Permission to delete blog posts in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the blog post was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided blog post does not exist - The user does not have permissions to view the blog post - The user does not have the needed permissions to delete a blog post in the space
     * @param id The ID of the blog post to be deleted.
     * @param purge If attempting to purge the blog post.
     * @param draft If attempting to delete a blog post that is a draft.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteBlogPostRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge, @jakarta.annotation.Nullable Boolean draft) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteBlogPost", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        return apiClient.invokeAPI("/blogposts/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete blog post
     * Delete a blog post by id.  By default this will delete blog posts that are non-drafts. To delete a blog post that is a draft, the endpoint must be called on a  draft with the following param &#x60;draft&#x3D;true&#x60;. Discarded drafts are not sent to the trash and are permanently deleted.  Deleting a blog post that is not a draft moves the blog post to the trash, where it can be restored later. To permanently delete a blog post (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** blog post with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the blog post and its corresponding space. Permission to delete blog posts in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the blog post was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided blog post does not exist - The user does not have permissions to view the blog post - The user does not have the needed permissions to delete a blog post in the space
     * @param id The ID of the blog post to be deleted.
     * @param purge If attempting to purge the blog post.
     * @param draft If attempting to delete a blog post that is a draft.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteBlogPost(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge, @jakarta.annotation.Nullable Boolean draft) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteBlogPostRequestCreation(id, purge, draft).body(localVarReturnType);
    }

    /**
     * Delete blog post
     * Delete a blog post by id.  By default this will delete blog posts that are non-drafts. To delete a blog post that is a draft, the endpoint must be called on a  draft with the following param &#x60;draft&#x3D;true&#x60;. Discarded drafts are not sent to the trash and are permanently deleted.  Deleting a blog post that is not a draft moves the blog post to the trash, where it can be restored later. To permanently delete a blog post (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** blog post with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the blog post and its corresponding space. Permission to delete blog posts in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the blog post was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided blog post does not exist - The user does not have permissions to view the blog post - The user does not have the needed permissions to delete a blog post in the space
     * @param id The ID of the blog post to be deleted.
     * @param purge If attempting to purge the blog post.
     * @param draft If attempting to delete a blog post that is a draft.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteBlogPostWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge, @jakarta.annotation.Nullable Boolean draft) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteBlogPostRequestCreation(id, purge, draft).toEntity(localVarReturnType);
    }

    /**
     * Delete blog post
     * Delete a blog post by id.  By default this will delete blog posts that are non-drafts. To delete a blog post that is a draft, the endpoint must be called on a  draft with the following param &#x60;draft&#x3D;true&#x60;. Discarded drafts are not sent to the trash and are permanently deleted.  Deleting a blog post that is not a draft moves the blog post to the trash, where it can be restored later. To permanently delete a blog post (or \&quot;purge\&quot; it), the endpoint must be called on a **trashed** blog post with the following param &#x60;purge&#x3D;true&#x60;.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to view the blog post and its corresponding space. Permission to delete blog posts in the space. [&#x60;manage/content&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space (if attempting to purge).  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the blog post was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided blog post does not exist - The user does not have permissions to view the blog post - The user does not have the needed permissions to delete a blog post in the space
     * @param id The ID of the blog post to be deleted.
     * @param purge If attempting to purge the blog post.
     * @param draft If attempting to delete a blog post that is a draft.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteBlogPostWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean purge, @jakarta.annotation.Nullable Boolean draft) throws RestClientResponseException {
        return deleteBlogPostRequestCreation(id, purge, draft);
    }

    /**
     * Get blog post by id
     * Returns a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog post is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post to be returned. If you don&#39;t know the blog post ID, use Get blog posts and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param getDraft Retrieve the draft version of this blog post.
     * @param status Filter the blog post being retrieved by its status.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this blog post in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this blog post in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeFavoritedByCurrentUserStatus Includes whether this blog post has been favorited by the current user.
     * @param includeWebresources Includes web resources that can be used to render blog post content on a client.
     * @param includeCollaborators Includes collaborators on the blog post.
     * @return CreateBlogPost200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Boolean getDraft, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeFavoritedByCurrentUserStatus, @jakarta.annotation.Nullable Boolean includeWebresources, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get blog post by id
     * Returns a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog post is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post to be returned. If you don&#39;t know the blog post ID, use Get blog posts and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param getDraft Retrieve the draft version of this blog post.
     * @param status Filter the blog post being retrieved by its status.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this blog post in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this blog post in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeFavoritedByCurrentUserStatus Includes whether this blog post has been favorited by the current user.
     * @param includeWebresources Includes web resources that can be used to render blog post content on a client.
     * @param includeCollaborators Includes collaborators on the blog post.
     * @return CreateBlogPost200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateBlogPost200Response getBlogPostById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Boolean getDraft, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeFavoritedByCurrentUserStatus, @jakarta.annotation.Nullable Boolean includeWebresources, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostByIdRequestCreation(id, bodyFormat, getDraft, status, version, includeLabels, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion, includeFavoritedByCurrentUserStatus, includeWebresources, includeCollaborators).body(localVarReturnType);
    }

    /**
     * Get blog post by id
     * Returns a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog post is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post to be returned. If you don&#39;t know the blog post ID, use Get blog posts and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param getDraft Retrieve the draft version of this blog post.
     * @param status Filter the blog post being retrieved by its status.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this blog post in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this blog post in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeFavoritedByCurrentUserStatus Includes whether this blog post has been favorited by the current user.
     * @param includeWebresources Includes web resources that can be used to render blog post content on a client.
     * @param includeCollaborators Includes collaborators on the blog post.
     * @return ResponseEntity&lt;CreateBlogPost200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateBlogPost200Response> getBlogPostByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Boolean getDraft, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeFavoritedByCurrentUserStatus, @jakarta.annotation.Nullable Boolean includeWebresources, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostByIdRequestCreation(id, bodyFormat, getDraft, status, version, includeLabels, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion, includeFavoritedByCurrentUserStatus, includeWebresources, includeCollaborators).toEntity(localVarReturnType);
    }

    /**
     * Get blog post by id
     * Returns a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog post is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post to be returned. If you don&#39;t know the blog post ID, use Get blog posts and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param getDraft Retrieve the draft version of this blog post.
     * @param status Filter the blog post being retrieved by its status.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeLabels Includes labels associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this blog post in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this blog post in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this blog post in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @param includeFavoritedByCurrentUserStatus Includes whether this blog post has been favorited by the current user.
     * @param includeWebresources Includes web resources that can be used to render blog post content on a client.
     * @param includeCollaborators Includes collaborators on the blog post.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Boolean getDraft, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeLabels, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion, @jakarta.annotation.Nullable Boolean includeFavoritedByCurrentUserStatus, @jakarta.annotation.Nullable Boolean includeWebresources, @jakarta.annotation.Nullable Boolean includeCollaborators) throws RestClientResponseException {
        return getBlogPostByIdRequestCreation(id, bodyFormat, getDraft, status, version, includeLabels, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion, includeFavoritedByCurrentUserStatus, includeWebresources, includeCollaborators);
    }

    /**
     * Get blog posts
     * Returns all blog posts. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only blog posts that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested blog posts are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param id Filter the results based on blog post ids. Multiple blog post ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to blog posts based on their status. By default, &#x60;current&#x60; is used.
     * @param title Filter the results to blog posts based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPost
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostsRequestCreation(@jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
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
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get blog posts
     * Returns all blog posts. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only blog posts that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested blog posts are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param id Filter the results based on blog post ids. Multiple blog post ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to blog posts based on their status. By default, &#x60;current&#x60; is used.
     * @param title Filter the results to blog posts based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPost
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultBlogPost getBlogPosts(@jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostsRequestCreation(id, spaceId, sort, status, title, bodyFormat, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get blog posts
     * Returns all blog posts. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only blog posts that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested blog posts are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param id Filter the results based on blog post ids. Multiple blog post ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to blog posts based on their status. By default, &#x60;current&#x60; is used.
     * @param title Filter the results to blog posts based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultBlogPost&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultBlogPost> getBlogPostsWithHttpInfo(@jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostsRequestCreation(id, spaceId, sort, status, title, bodyFormat, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get blog posts
     * Returns all blog posts. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only blog posts that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested blog posts are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param id Filter the results based on blog post ids. Multiple blog post ids can be specified as a comma-separated list.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to blog posts based on their status. By default, &#x60;current&#x60; is used.
     * @param title Filter the results to blog posts based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostsWithResponseSpec(@jakarta.annotation.Nullable List<Long> id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getBlogPostsRequestCreation(id, spaceId, sort, status, title, bodyFormat, cursor, limit);
    }

    /**
     * Get blog posts in space
     * Returns all blog posts in a space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and view the space. Only blog posts that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested blog posts are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param id The ID of the space for which blog posts should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to blog posts based on their status. By default, &#x60;current&#x60; is used.
     * @param title Filter the results to blog posts based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPost
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostsInSpaceRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostsInSpace", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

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

        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/blogposts", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get blog posts in space
     * Returns all blog posts in a space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and view the space. Only blog posts that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested blog posts are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param id The ID of the space for which blog posts should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to blog posts based on their status. By default, &#x60;current&#x60; is used.
     * @param title Filter the results to blog posts based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPost
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultBlogPost getBlogPostsInSpace(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostsInSpaceRequestCreation(id, sort, status, title, bodyFormat, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get blog posts in space
     * Returns all blog posts in a space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and view the space. Only blog posts that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested blog posts are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param id The ID of the space for which blog posts should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to blog posts based on their status. By default, &#x60;current&#x60; is used.
     * @param title Filter the results to blog posts based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultBlogPost&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultBlogPost> getBlogPostsInSpaceWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostsInSpaceRequestCreation(id, sort, status, title, bodyFormat, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get blog posts in space
     * Returns all blog posts in a space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and view the space. Only blog posts that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested blog posts are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param id The ID of the space for which blog posts should be returned.
     * @param sort Used to sort the result by a particular field.
     * @param status Filter the results to blog posts based on their status. By default, &#x60;current&#x60; is used.
     * @param title Filter the results to blog posts based on their title.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostsInSpaceWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable String title, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getBlogPostsInSpaceRequestCreation(id, sort, status, title, bodyFormat, cursor, limit);
    }

    /**
     * Get blog posts for label
     * Returns the blogposts of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog posts for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which blog posts should be returned.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPost
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getLabelBlogPostsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getLabelBlogPosts", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/labels/{id}/blogposts", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get blog posts for label
     * Returns the blogposts of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog posts for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which blog posts should be returned.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPost
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultBlogPost getLabelBlogPosts(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getLabelBlogPostsRequestCreation(id, spaceId, bodyFormat, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get blog posts for label
     * Returns the blogposts of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog posts for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which blog posts should be returned.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultBlogPost&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultBlogPost> getLabelBlogPostsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPost> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getLabelBlogPostsRequestCreation(id, spaceId, bodyFormat, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get blog posts for label
     * Returns the blogposts of specified label. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog posts for specified label were successfully fetched.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested label or label was not found.
     * @param id The ID of the label for which blog posts should be returned.
     * @param spaceId Filter the results based on space ids. Multiple space ids can be specified as a comma-separated list.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of blog posts per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getLabelBlogPostsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable BlogPostSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getLabelBlogPostsRequestCreation(id, spaceId, bodyFormat, sort, cursor, limit);
    }

    /**
     * Update blog post
     * Update a blog post by id.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space. Permission to update blog posts in the space.
     * <p><b>200</b> - Returned if the requested blog post is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided blog post does not exist - The user does not have permissions to view the blog post - The user does not have the needed permissions to update a blog post in the space
     * @param id The ID of the blog post to be updated. If you don&#39;t know the blog post ID, use Get Blog Posts and filter the results.
     * @param updateBlogPostRequest The updateBlogPostRequest parameter
     * @return CreateBlogPost200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateBlogPostRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateBlogPostRequest updateBlogPostRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling updateBlogPost", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateBlogPostRequest' is set
        if (updateBlogPostRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateBlogPostRequest' when calling updateBlogPost", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}", HttpMethod.PUT, pathParams, localVarQueryParams, updateBlogPostRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update blog post
     * Update a blog post by id.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space. Permission to update blog posts in the space.
     * <p><b>200</b> - Returned if the requested blog post is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided blog post does not exist - The user does not have permissions to view the blog post - The user does not have the needed permissions to update a blog post in the space
     * @param id The ID of the blog post to be updated. If you don&#39;t know the blog post ID, use Get Blog Posts and filter the results.
     * @param updateBlogPostRequest The updateBlogPostRequest parameter
     * @return CreateBlogPost200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateBlogPost200Response updateBlogPost(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateBlogPostRequest updateBlogPostRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateBlogPostRequestCreation(id, updateBlogPostRequest).body(localVarReturnType);
    }

    /**
     * Update blog post
     * Update a blog post by id.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space. Permission to update blog posts in the space.
     * <p><b>200</b> - Returned if the requested blog post is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided blog post does not exist - The user does not have permissions to view the blog post - The user does not have the needed permissions to update a blog post in the space
     * @param id The ID of the blog post to be updated. If you don&#39;t know the blog post ID, use Get Blog Posts and filter the results.
     * @param updateBlogPostRequest The updateBlogPostRequest parameter
     * @return ResponseEntity&lt;CreateBlogPost200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateBlogPost200Response> updateBlogPostWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateBlogPostRequest updateBlogPostRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CreateBlogPost200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateBlogPostRequestCreation(id, updateBlogPostRequest).toEntity(localVarReturnType);
    }

    /**
     * Update blog post
     * Update a blog post by id.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space. Permission to update blog posts in the space.
     * <p><b>200</b> - Returned if the requested blog post is successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided blog post does not exist - The user does not have permissions to view the blog post - The user does not have the needed permissions to update a blog post in the space
     * @param id The ID of the blog post to be updated. If you don&#39;t know the blog post ID, use Get Blog Posts and filter the results.
     * @param updateBlogPostRequest The updateBlogPostRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateBlogPostWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateBlogPostRequest updateBlogPostRequest) throws RestClientResponseException {
        return updateBlogPostRequestCreation(id, updateBlogPostRequest);
    }
}
