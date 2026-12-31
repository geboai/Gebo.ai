package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.ContentProperty;
import ai.gebo.confluence.cloud.client.model.ContentPropertyCreateRequest;
import ai.gebo.confluence.cloud.client.model.ContentPropertySortOrder;
import ai.gebo.confluence.cloud.client.model.ContentPropertyUpdateRequest;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultContentProperty;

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
public class ContentPropertiesApi {
    private ApiClient apiClient;

    public ContentPropertiesApi() {
        this(new ApiClient());
    }

    public ContentPropertiesApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create content property for attachment
     * Creates a new content property for an attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the attachment.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createAttachmentPropertyRequestCreation(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'attachmentId' is set
        if (attachmentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'attachmentId' when calling createAttachmentProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createAttachmentProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("attachment-id", attachmentId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{attachment-id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for attachment
     * Creates a new content property for an attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the attachment.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createAttachmentProperty(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createAttachmentPropertyRequestCreation(attachmentId, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for attachment
     * Creates a new content property for an attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the attachment.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createAttachmentPropertyWithHttpInfo(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createAttachmentPropertyRequestCreation(attachmentId, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for attachment
     * Creates a new content property for an attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the attachment.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createAttachmentPropertyWithResponseSpec(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createAttachmentPropertyRequestCreation(attachmentId, contentPropertyCreateRequest);
    }

    /**
     * Create content property for blog post
     * Creates a new property for a blogpost.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the blog post.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createBlogpostPropertyRequestCreation(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'blogpostId' is set
        if (blogpostId == null) {
            throw new RestClientResponseException("Missing the required parameter 'blogpostId' when calling createBlogpostProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createBlogpostProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("blogpost-id", blogpostId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{blogpost-id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for blog post
     * Creates a new property for a blogpost.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the blog post.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createBlogpostProperty(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createBlogpostPropertyRequestCreation(blogpostId, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for blog post
     * Creates a new property for a blogpost.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the blog post.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createBlogpostPropertyWithHttpInfo(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createBlogpostPropertyRequestCreation(blogpostId, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for blog post
     * Creates a new property for a blogpost.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the blog post.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createBlogpostPropertyWithResponseSpec(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createBlogpostPropertyRequestCreation(blogpostId, contentPropertyCreateRequest);
    }

    /**
     * Create content property for comment
     * Creates a new content property for a comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the comment.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param commentId The ID of the comment to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createCommentPropertyRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling createCommentProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createCommentProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/comments/{comment-id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for comment
     * Creates a new content property for a comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the comment.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param commentId The ID of the comment to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createCommentProperty(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createCommentPropertyRequestCreation(commentId, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for comment
     * Creates a new content property for a comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the comment.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param commentId The ID of the comment to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createCommentPropertyWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createCommentPropertyRequestCreation(commentId, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for comment
     * Creates a new content property for a comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the comment.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param commentId The ID of the comment to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createCommentPropertyWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createCommentPropertyRequestCreation(commentId, contentPropertyCreateRequest);
    }

    /**
     * Create content property for custom content
     * Creates a new content property for a piece of custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the custom content.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createCustomContentPropertyRequestCreation(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'customContentId' is set
        if (customContentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'customContentId' when calling createCustomContentProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createCustomContentProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("custom-content-id", customContentId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{custom-content-id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for custom content
     * Creates a new content property for a piece of custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the custom content.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createCustomContentProperty(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createCustomContentPropertyRequestCreation(customContentId, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for custom content
     * Creates a new content property for a piece of custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the custom content.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createCustomContentPropertyWithHttpInfo(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createCustomContentPropertyRequestCreation(customContentId, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for custom content
     * Creates a new content property for a piece of custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the custom content.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createCustomContentPropertyWithResponseSpec(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createCustomContentPropertyRequestCreation(customContentId, contentPropertyCreateRequest);
    }

    /**
     * Create content property for database
     * Creates a new content property for a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the database.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createDatabasePropertyRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling createDatabaseProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createDatabaseProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for database
     * Creates a new content property for a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the database.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createDatabaseProperty(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createDatabasePropertyRequestCreation(id, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for database
     * Creates a new content property for a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the database.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createDatabasePropertyWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createDatabasePropertyRequestCreation(id, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for database
     * Creates a new content property for a database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the database.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createDatabasePropertyWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createDatabasePropertyRequestCreation(id, contentPropertyCreateRequest);
    }

    /**
     * Create content property for folder
     * Creates a new content property for a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the folder.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createFolderPropertyRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling createFolderProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createFolderProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for folder
     * Creates a new content property for a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the folder.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createFolderProperty(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createFolderPropertyRequestCreation(id, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for folder
     * Creates a new content property for a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the folder.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createFolderPropertyWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createFolderPropertyRequestCreation(id, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for folder
     * Creates a new content property for a folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the folder.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createFolderPropertyWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createFolderPropertyRequestCreation(id, contentPropertyCreateRequest);
    }

    /**
     * Create content property for page
     * Creates a new content property for a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the page.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createPagePropertyRequestCreation(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'pageId' is set
        if (pageId == null) {
            throw new RestClientResponseException("Missing the required parameter 'pageId' when calling createPageProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createPageProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("page-id", pageId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{page-id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for page
     * Creates a new content property for a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the page.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createPageProperty(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createPagePropertyRequestCreation(pageId, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for page
     * Creates a new content property for a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the page.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createPagePropertyWithHttpInfo(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createPagePropertyRequestCreation(pageId, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for page
     * Creates a new content property for a page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the page.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createPagePropertyWithResponseSpec(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createPagePropertyRequestCreation(pageId, contentPropertyCreateRequest);
    }

    /**
     * Create content property for Smart Link in the content tree
     * Creates a new content property for a Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createSmartLinkPropertyRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling createSmartLinkProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createSmartLinkProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/embeds/{id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for Smart Link in the content tree
     * Creates a new content property for a Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createSmartLinkProperty(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSmartLinkPropertyRequestCreation(id, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for Smart Link in the content tree
     * Creates a new content property for a Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createSmartLinkPropertyWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSmartLinkPropertyRequestCreation(id, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for Smart Link in the content tree
     * Creates a new content property for a Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createSmartLinkPropertyWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createSmartLinkPropertyRequestCreation(id, contentPropertyCreateRequest);
    }

    /**
     * Create content property for whiteboard
     * Creates a new content property for a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the whiteboard.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createWhiteboardPropertyRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling createWhiteboardProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyCreateRequest' is set
        if (contentPropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyCreateRequest' when calling createWhiteboardProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, contentPropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create content property for whiteboard
     * Creates a new content property for a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the whiteboard.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty createWhiteboardProperty(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createWhiteboardPropertyRequestCreation(id, contentPropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create content property for whiteboard
     * Creates a new content property for a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the whiteboard.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> createWhiteboardPropertyWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createWhiteboardPropertyRequestCreation(id, contentPropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create content property for whiteboard
     * Creates a new content property for a whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to update the whiteboard.
     * <p><b>200</b> - Returned if the content property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard to create a property for.
     * @param contentPropertyCreateRequest The content property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createWhiteboardPropertyWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ContentPropertyCreateRequest contentPropertyCreateRequest) throws RestClientResponseException {
        return createWhiteboardPropertyRequestCreation(id, contentPropertyCreateRequest);
    }

    /**
     * Delete content property for attachment by id
     * Deletes a content property for an attachment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to attachment the page.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteAttachmentPropertyByIdRequestCreation(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'attachmentId' is set
        if (attachmentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'attachmentId' when calling deleteAttachmentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteAttachmentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("attachment-id", attachmentId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/attachments/{attachment-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for attachment by id
     * Deletes a content property for an attachment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to attachment the page.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteAttachmentPropertyById(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteAttachmentPropertyByIdRequestCreation(attachmentId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for attachment by id
     * Deletes a content property for an attachment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to attachment the page.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteAttachmentPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteAttachmentPropertyByIdRequestCreation(attachmentId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for attachment by id
     * Deletes a content property for an attachment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to attachment the page.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteAttachmentPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteAttachmentPropertyByIdRequestCreation(attachmentId, propertyId);
    }

    /**
     * Delete content property for blogpost by id
     * Deletes a content property for a blogpost by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteBlogpostPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'blogpostId' is set
        if (blogpostId == null) {
            throw new RestClientResponseException("Missing the required parameter 'blogpostId' when calling deleteBlogpostPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteBlogpostPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("blogpost-id", blogpostId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/blogposts/{blogpost-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for blogpost by id
     * Deletes a content property for a blogpost by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteBlogpostPropertyById(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteBlogpostPropertyByIdRequestCreation(blogpostId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for blogpost by id
     * Deletes a content property for a blogpost by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteBlogpostPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteBlogpostPropertyByIdRequestCreation(blogpostId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for blogpost by id
     * Deletes a content property for a blogpost by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteBlogpostPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteBlogpostPropertyByIdRequestCreation(blogpostId, propertyId);
    }

    /**
     * Delete content property for comment by id
     * Deletes a content property for a comment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the comment.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteCommentPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling deleteCommentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteCommentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/comments/{comment-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for comment by id
     * Deletes a content property for a comment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the comment.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteCommentPropertyById(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteCommentPropertyByIdRequestCreation(commentId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for comment by id
     * Deletes a content property for a comment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the comment.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteCommentPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteCommentPropertyByIdRequestCreation(commentId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for comment by id
     * Deletes a content property for a comment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the comment.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteCommentPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteCommentPropertyByIdRequestCreation(commentId, propertyId);
    }

    /**
     * Delete content property for custom content by id
     * Deletes a content property for a piece of custom content by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the custom content.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteCustomContentPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'customContentId' is set
        if (customContentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'customContentId' when calling deleteCustomContentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteCustomContentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("custom-content-id", customContentId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/custom-content/{custom-content-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for custom content by id
     * Deletes a content property for a piece of custom content by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the custom content.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteCustomContentPropertyById(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteCustomContentPropertyByIdRequestCreation(customContentId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for custom content by id
     * Deletes a content property for a piece of custom content by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the custom content.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteCustomContentPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteCustomContentPropertyByIdRequestCreation(customContentId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for custom content by id
     * Deletes a content property for a piece of custom content by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the custom content.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteCustomContentPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteCustomContentPropertyByIdRequestCreation(customContentId, propertyId);
    }

    /**
     * Delete content property for database by id
     * Deletes a content property for a database by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param databaseId The ID of the database the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteDatabasePropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'databaseId' is set
        if (databaseId == null) {
            throw new RestClientResponseException("Missing the required parameter 'databaseId' when calling deleteDatabasePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteDatabasePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("database-id", databaseId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/databases/{database-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for database by id
     * Deletes a content property for a database by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param databaseId The ID of the database the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteDatabasePropertyById(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteDatabasePropertyByIdRequestCreation(databaseId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for database by id
     * Deletes a content property for a database by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param databaseId The ID of the database the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteDatabasePropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteDatabasePropertyByIdRequestCreation(databaseId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for database by id
     * Deletes a content property for a database by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param databaseId The ID of the database the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteDatabasePropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteDatabasePropertyByIdRequestCreation(databaseId, propertyId);
    }

    /**
     * Delete content property for folder by id
     * Deletes a content property for a folder by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param folderId The ID of the folder the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteFolderPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'folderId' is set
        if (folderId == null) {
            throw new RestClientResponseException("Missing the required parameter 'folderId' when calling deleteFolderPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteFolderPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("folder-id", folderId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/folders/{folder-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for folder by id
     * Deletes a content property for a folder by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param folderId The ID of the folder the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteFolderPropertyById(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteFolderPropertyByIdRequestCreation(folderId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for folder by id
     * Deletes a content property for a folder by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param folderId The ID of the folder the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteFolderPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteFolderPropertyByIdRequestCreation(folderId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for folder by id
     * Deletes a content property for a folder by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param folderId The ID of the folder the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteFolderPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteFolderPropertyByIdRequestCreation(folderId, propertyId);
    }

    /**
     * Delete content property for page by id
     * Deletes a content property for a page by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deletePagePropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'pageId' is set
        if (pageId == null) {
            throw new RestClientResponseException("Missing the required parameter 'pageId' when calling deletePagePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deletePagePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("page-id", pageId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/pages/{page-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for page by id
     * Deletes a content property for a page by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deletePagePropertyById(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deletePagePropertyByIdRequestCreation(pageId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for page by id
     * Deletes a content property for a page by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deletePagePropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deletePagePropertyByIdRequestCreation(pageId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for page by id
     * Deletes a content property for a page by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deletePagePropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deletePagePropertyByIdRequestCreation(pageId, propertyId);
    }

    /**
     * Delete content property for Smart Link in the content tree by id
     * Deletes a content property for a Smart Link in the content tree by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the Smart Link in the content tree.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param embedId The ID of the Smart Link in the content tree the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteSmartLinkPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'embedId' is set
        if (embedId == null) {
            throw new RestClientResponseException("Missing the required parameter 'embedId' when calling deleteSmartLinkPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteSmartLinkPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("embed-id", embedId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/embeds/{embed-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for Smart Link in the content tree by id
     * Deletes a content property for a Smart Link in the content tree by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the Smart Link in the content tree.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param embedId The ID of the Smart Link in the content tree the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteSmartLinkPropertyById(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteSmartLinkPropertyByIdRequestCreation(embedId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for Smart Link in the content tree by id
     * Deletes a content property for a Smart Link in the content tree by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the Smart Link in the content tree.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param embedId The ID of the Smart Link in the content tree the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteSmartLinkPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteSmartLinkPropertyByIdRequestCreation(embedId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for Smart Link in the content tree by id
     * Deletes a content property for a Smart Link in the content tree by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the Smart Link in the content tree.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param embedId The ID of the Smart Link in the content tree the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteSmartLinkPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteSmartLinkPropertyByIdRequestCreation(embedId, propertyId);
    }

    /**
     * Delete content property for whiteboard by id
     * Deletes a content property for a whiteboard by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param whiteboardId The ID of the whiteboard the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteWhiteboardPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'whiteboardId' is set
        if (whiteboardId == null) {
            throw new RestClientResponseException("Missing the required parameter 'whiteboardId' when calling deleteWhiteboardPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteWhiteboardPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("whiteboard-id", whiteboardId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/whiteboards/{whiteboard-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete content property for whiteboard by id
     * Deletes a content property for a whiteboard by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param whiteboardId The ID of the whiteboard the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteWhiteboardPropertyById(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteWhiteboardPropertyByIdRequestCreation(whiteboardId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete content property for whiteboard by id
     * Deletes a content property for a whiteboard by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param whiteboardId The ID of the whiteboard the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteWhiteboardPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteWhiteboardPropertyByIdRequestCreation(whiteboardId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete content property for whiteboard by id
     * Deletes a content property for a whiteboard by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard.
     * <p><b>204</b> - Returned if the content property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param whiteboardId The ID of the whiteboard the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteWhiteboardPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteWhiteboardPropertyByIdRequestCreation(whiteboardId, propertyId);
    }

    /**
     * Get content properties for attachment
     * Retrieves all Content Properties tied to a specified attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentContentPropertiesRequestCreation(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'attachmentId' is set
        if (attachmentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'attachmentId' when calling getAttachmentContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("attachment-id", attachmentId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{attachment-id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for attachment
     * Retrieves all Content Properties tied to a specified attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getAttachmentContentProperties(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentContentPropertiesRequestCreation(attachmentId, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for attachment
     * Retrieves all Content Properties tied to a specified attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getAttachmentContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentContentPropertiesRequestCreation(attachmentId, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for attachment
     * Retrieves all Content Properties tied to a specified attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getAttachmentContentPropertiesRequestCreation(attachmentId, key, sort, cursor, limit);
    }

    /**
     * Get content property for attachment by id
     * Retrieves a specific Content Property by ID that is attached to a specified attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment,the attachment was not found, or the property was not found.
     * @param attachmentId The ID of the attachment for which content properties should be returned.
     * @param propertyId The ID of the content property to be returned
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'attachmentId' is set
        if (attachmentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'attachmentId' when calling getAttachmentContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getAttachmentContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("attachment-id", attachmentId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{attachment-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for attachment by id
     * Retrieves a specific Content Property by ID that is attached to a specified attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment,the attachment was not found, or the property was not found.
     * @param attachmentId The ID of the attachment for which content properties should be returned.
     * @param propertyId The ID of the content property to be returned
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getAttachmentContentPropertiesById(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentContentPropertiesByIdRequestCreation(attachmentId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for attachment by id
     * Retrieves a specific Content Property by ID that is attached to a specified attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment,the attachment was not found, or the property was not found.
     * @param attachmentId The ID of the attachment for which content properties should be returned.
     * @param propertyId The ID of the content property to be returned
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getAttachmentContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentContentPropertiesByIdRequestCreation(attachmentId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for attachment by id
     * Retrieves a specific Content Property by ID that is attached to a specified attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment,the attachment was not found, or the property was not found.
     * @param attachmentId The ID of the attachment for which content properties should be returned.
     * @param propertyId The ID of the content property to be returned
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getAttachmentContentPropertiesByIdRequestCreation(attachmentId, propertyId);
    }

    /**
     * Get content properties for blog post
     * Retrieves all Content Properties tied to a specified blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogpostContentPropertiesRequestCreation(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'blogpostId' is set
        if (blogpostId == null) {
            throw new RestClientResponseException("Missing the required parameter 'blogpostId' when calling getBlogpostContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("blogpost-id", blogpostId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{blogpost-id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for blog post
     * Retrieves all Content Properties tied to a specified blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getBlogpostContentProperties(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogpostContentPropertiesRequestCreation(blogpostId, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for blog post
     * Retrieves all Content Properties tied to a specified blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getBlogpostContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogpostContentPropertiesRequestCreation(blogpostId, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for blog post
     * Retrieves all Content Properties tied to a specified blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogpostContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getBlogpostContentPropertiesRequestCreation(blogpostId, key, sort, cursor, limit);
    }

    /**
     * Get content property for blog post by id
     * Retrieves a specific Content Property by ID that is attached to a specified blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post,the blog post was not found, or the property was not found.
     * @param blogpostId The ID of the blog post for which content properties should be returned.
     * @param propertyId The ID of the property being requested
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogpostContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'blogpostId' is set
        if (blogpostId == null) {
            throw new RestClientResponseException("Missing the required parameter 'blogpostId' when calling getBlogpostContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getBlogpostContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("blogpost-id", blogpostId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{blogpost-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for blog post by id
     * Retrieves a specific Content Property by ID that is attached to a specified blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post,the blog post was not found, or the property was not found.
     * @param blogpostId The ID of the blog post for which content properties should be returned.
     * @param propertyId The ID of the property being requested
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getBlogpostContentPropertiesById(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogpostContentPropertiesByIdRequestCreation(blogpostId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for blog post by id
     * Retrieves a specific Content Property by ID that is attached to a specified blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post,the blog post was not found, or the property was not found.
     * @param blogpostId The ID of the blog post for which content properties should be returned.
     * @param propertyId The ID of the property being requested
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getBlogpostContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogpostContentPropertiesByIdRequestCreation(blogpostId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for blog post by id
     * Retrieves a specific Content Property by ID that is attached to a specified blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post,the blog post was not found, or the property was not found.
     * @param blogpostId The ID of the blog post for which content properties should be returned.
     * @param propertyId The ID of the property being requested
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogpostContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getBlogpostContentPropertiesByIdRequestCreation(blogpostId, propertyId);
    }

    /**
     * Get content properties for comment
     * Retrieves Content Properties attached to a specified comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the comment.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCommentContentPropertiesRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling getCommentContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/comments/{comment-id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for comment
     * Retrieves Content Properties attached to a specified comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the comment.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getCommentContentProperties(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCommentContentPropertiesRequestCreation(commentId, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for comment
     * Retrieves Content Properties attached to a specified comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the comment.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getCommentContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCommentContentPropertiesRequestCreation(commentId, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for comment
     * Retrieves Content Properties attached to a specified comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the comment.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCommentContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getCommentContentPropertiesRequestCreation(commentId, key, sort, cursor, limit);
    }

    /**
     * Get content property for comment by id
     * Retrieves a specific Content Property by ID that is attached to a specified comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the comment.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment, the comment was not found, or the property was not found.
     * @param commentId The ID of the comment for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCommentContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling getCommentContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getCommentContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/comments/{comment-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for comment by id
     * Retrieves a specific Content Property by ID that is attached to a specified comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the comment.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment, the comment was not found, or the property was not found.
     * @param commentId The ID of the comment for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getCommentContentPropertiesById(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCommentContentPropertiesByIdRequestCreation(commentId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for comment by id
     * Retrieves a specific Content Property by ID that is attached to a specified comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the comment.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment, the comment was not found, or the property was not found.
     * @param commentId The ID of the comment for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getCommentContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCommentContentPropertiesByIdRequestCreation(commentId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for comment by id
     * Retrieves a specific Content Property by ID that is attached to a specified comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the comment.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment, the comment was not found, or the property was not found.
     * @param commentId The ID of the comment for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCommentContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getCommentContentPropertiesByIdRequestCreation(commentId, propertyId);
    }

    /**
     * Get content properties for custom content
     * Retrieves Content Properties tied to a specified custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentContentPropertiesRequestCreation(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'customContentId' is set
        if (customContentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'customContentId' when calling getCustomContentContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("custom-content-id", customContentId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{custom-content-id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for custom content
     * Retrieves Content Properties tied to a specified custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getCustomContentContentProperties(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentContentPropertiesRequestCreation(customContentId, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for custom content
     * Retrieves Content Properties tied to a specified custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getCustomContentContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentContentPropertiesRequestCreation(customContentId, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for custom content
     * Retrieves Content Properties tied to a specified custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getCustomContentContentPropertiesRequestCreation(customContentId, key, sort, cursor, limit);
    }

    /**
     * Get content property for custom content by id
     * Retrieves a specific Content Property by ID that is attached to a specified custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content, the custom content was not found, or the property was not found.
     * @param customContentId The ID of the custom content for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'customContentId' is set
        if (customContentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'customContentId' when calling getCustomContentContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getCustomContentContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("custom-content-id", customContentId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{custom-content-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for custom content by id
     * Retrieves a specific Content Property by ID that is attached to a specified custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content, the custom content was not found, or the property was not found.
     * @param customContentId The ID of the custom content for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getCustomContentContentPropertiesById(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentContentPropertiesByIdRequestCreation(customContentId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for custom content by id
     * Retrieves a specific Content Property by ID that is attached to a specified custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content, the custom content was not found, or the property was not found.
     * @param customContentId The ID of the custom content for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getCustomContentContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentContentPropertiesByIdRequestCreation(customContentId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for custom content by id
     * Retrieves a specific Content Property by ID that is attached to a specified custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content, the custom content was not found, or the property was not found.
     * @param customContentId The ID of the custom content for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getCustomContentContentPropertiesByIdRequestCreation(customContentId, propertyId);
    }

    /**
     * Get content properties for database
     * Retrieves Content Properties tied to a specified database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseContentPropertiesRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for database
     * Retrieves Content Properties tied to a specified database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getDatabaseContentProperties(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseContentPropertiesRequestCreation(id, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for database
     * Retrieves Content Properties tied to a specified database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getDatabaseContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseContentPropertiesRequestCreation(id, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for database
     * Retrieves Content Properties tied to a specified database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getDatabaseContentPropertiesRequestCreation(id, key, sort, cursor, limit);
    }

    /**
     * Get content property for database by id
     * Retrieves a specific Content Property by ID that is attached to a specified database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database, the database was not found, or the property was not found.
     * @param databaseId The ID of the database for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'databaseId' is set
        if (databaseId == null) {
            throw new RestClientResponseException("Missing the required parameter 'databaseId' when calling getDatabaseContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getDatabaseContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("database-id", databaseId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{database-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for database by id
     * Retrieves a specific Content Property by ID that is attached to a specified database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database, the database was not found, or the property was not found.
     * @param databaseId The ID of the database for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getDatabaseContentPropertiesById(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseContentPropertiesByIdRequestCreation(databaseId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for database by id
     * Retrieves a specific Content Property by ID that is attached to a specified database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database, the database was not found, or the property was not found.
     * @param databaseId The ID of the database for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getDatabaseContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseContentPropertiesByIdRequestCreation(databaseId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for database by id
     * Retrieves a specific Content Property by ID that is attached to a specified database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database, the database was not found, or the property was not found.
     * @param databaseId The ID of the database for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getDatabaseContentPropertiesByIdRequestCreation(databaseId, propertyId);
    }

    /**
     * Get content properties for folder
     * Retrieves Content Properties tied to a specified folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFolderContentPropertiesRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFolderContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for folder
     * Retrieves Content Properties tied to a specified folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getFolderContentProperties(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderContentPropertiesRequestCreation(id, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for folder
     * Retrieves Content Properties tied to a specified folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getFolderContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderContentPropertiesRequestCreation(id, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for folder
     * Retrieves Content Properties tied to a specified folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFolderContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getFolderContentPropertiesRequestCreation(id, key, sort, cursor, limit);
    }

    /**
     * Get content property for folder by id
     * Retrieves a specific Content Property by ID that is attached to a specified folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder, the folder was not found, or the property was not found.
     * @param folderId The ID of the folder for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFolderContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'folderId' is set
        if (folderId == null) {
            throw new RestClientResponseException("Missing the required parameter 'folderId' when calling getFolderContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getFolderContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("folder-id", folderId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{folder-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for folder by id
     * Retrieves a specific Content Property by ID that is attached to a specified folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder, the folder was not found, or the property was not found.
     * @param folderId The ID of the folder for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getFolderContentPropertiesById(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderContentPropertiesByIdRequestCreation(folderId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for folder by id
     * Retrieves a specific Content Property by ID that is attached to a specified folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder, the folder was not found, or the property was not found.
     * @param folderId The ID of the folder for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getFolderContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderContentPropertiesByIdRequestCreation(folderId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for folder by id
     * Retrieves a specific Content Property by ID that is attached to a specified folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder, the folder was not found, or the property was not found.
     * @param folderId The ID of the folder for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFolderContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getFolderContentPropertiesByIdRequestCreation(folderId, propertyId);
    }

    /**
     * Get content properties for page
     * Retrieves Content Properties tied to a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageContentPropertiesRequestCreation(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'pageId' is set
        if (pageId == null) {
            throw new RestClientResponseException("Missing the required parameter 'pageId' when calling getPageContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("page-id", pageId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{page-id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for page
     * Retrieves Content Properties tied to a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getPageContentProperties(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageContentPropertiesRequestCreation(pageId, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for page
     * Retrieves Content Properties tied to a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getPageContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageContentPropertiesRequestCreation(pageId, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for page
     * Retrieves Content Properties tied to a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPageContentPropertiesRequestCreation(pageId, key, sort, cursor, limit);
    }

    /**
     * Get content property for page by id
     * Retrieves a specific Content Property by ID that is attached to a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page, the page was not found, or the property was not found.
     * @param pageId The ID of the page for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'pageId' is set
        if (pageId == null) {
            throw new RestClientResponseException("Missing the required parameter 'pageId' when calling getPageContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getPageContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("page-id", pageId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{page-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for page by id
     * Retrieves a specific Content Property by ID that is attached to a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page, the page was not found, or the property was not found.
     * @param pageId The ID of the page for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getPageContentPropertiesById(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageContentPropertiesByIdRequestCreation(pageId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for page by id
     * Retrieves a specific Content Property by ID that is attached to a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page, the page was not found, or the property was not found.
     * @param pageId The ID of the page for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getPageContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageContentPropertiesByIdRequestCreation(pageId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for page by id
     * Retrieves a specific Content Property by ID that is attached to a specified page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page, the page was not found, or the property was not found.
     * @param pageId The ID of the page for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getPageContentPropertiesByIdRequestCreation(pageId, propertyId);
    }

    /**
     * Get content properties for Smart Link in the content tree
     * Retrieves Content Properties tied to a specified Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of Smart Links per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSmartLinkContentPropertiesRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSmartLinkContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/embeds/{id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for Smart Link in the content tree
     * Retrieves Content Properties tied to a specified Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of Smart Links per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getSmartLinkContentProperties(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkContentPropertiesRequestCreation(id, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for Smart Link in the content tree
     * Retrieves Content Properties tied to a specified Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of Smart Links per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getSmartLinkContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkContentPropertiesRequestCreation(id, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for Smart Link in the content tree
     * Retrieves Content Properties tied to a specified Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of Smart Links per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSmartLinkContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSmartLinkContentPropertiesRequestCreation(id, key, sort, cursor, limit);
    }

    /**
     * Get content property for Smart Link in the content tree by id
     * Retrieves a specific Content Property by ID that is attached to a specified Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree, the Smart Link was not found, or the property was not found.
     * @param embedId The ID of the Smart Link in the content tree for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSmartLinkContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'embedId' is set
        if (embedId == null) {
            throw new RestClientResponseException("Missing the required parameter 'embedId' when calling getSmartLinkContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getSmartLinkContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("embed-id", embedId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/embeds/{embed-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for Smart Link in the content tree by id
     * Retrieves a specific Content Property by ID that is attached to a specified Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree, the Smart Link was not found, or the property was not found.
     * @param embedId The ID of the Smart Link in the content tree for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getSmartLinkContentPropertiesById(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkContentPropertiesByIdRequestCreation(embedId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for Smart Link in the content tree by id
     * Retrieves a specific Content Property by ID that is attached to a specified Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree, the Smart Link was not found, or the property was not found.
     * @param embedId The ID of the Smart Link in the content tree for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getSmartLinkContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkContentPropertiesByIdRequestCreation(embedId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for Smart Link in the content tree by id
     * Retrieves a specific Content Property by ID that is attached to a specified Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree, the Smart Link was not found, or the property was not found.
     * @param embedId The ID of the Smart Link in the content tree for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSmartLinkContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getSmartLinkContentPropertiesByIdRequestCreation(embedId, propertyId);
    }

    /**
     * Get content properties for whiteboard
     * Retrieves Content Properties tied to a specified whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getWhiteboardContentPropertiesRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getWhiteboardContentProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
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

        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content properties for whiteboard
     * Retrieves Content Properties tied to a specified whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultContentProperty getWhiteboardContentProperties(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardContentPropertiesRequestCreation(id, key, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get content properties for whiteboard
     * Retrieves Content Properties tied to a specified whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultContentProperty> getWhiteboardContentPropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardContentPropertiesRequestCreation(id, key, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get content properties for whiteboard
     * Retrieves Content Properties tied to a specified whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested content properties are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard for which content properties should be returned.
     * @param key Filters the response to return a specific content property with matching key (case sensitive).
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of attachments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getWhiteboardContentPropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable ContentPropertySortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getWhiteboardContentPropertiesRequestCreation(id, key, sort, cursor, limit);
    }

    /**
     * Get content property for whiteboard by id
     * Retrieves a specific Content Property by ID that is attached to a specified whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard, the whiteboard was not found, or the property was not found.
     * @param whiteboardId The ID of the whiteboard for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getWhiteboardContentPropertiesByIdRequestCreation(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'whiteboardId' is set
        if (whiteboardId == null) {
            throw new RestClientResponseException("Missing the required parameter 'whiteboardId' when calling getWhiteboardContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getWhiteboardContentPropertiesById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("whiteboard-id", whiteboardId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{whiteboard-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get content property for whiteboard by id
     * Retrieves a specific Content Property by ID that is attached to a specified whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard, the whiteboard was not found, or the property was not found.
     * @param whiteboardId The ID of the whiteboard for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty getWhiteboardContentPropertiesById(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardContentPropertiesByIdRequestCreation(whiteboardId, propertyId).body(localVarReturnType);
    }

    /**
     * Get content property for whiteboard by id
     * Retrieves a specific Content Property by ID that is attached to a specified whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard, the whiteboard was not found, or the property was not found.
     * @param whiteboardId The ID of the whiteboard for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> getWhiteboardContentPropertiesByIdWithHttpInfo(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardContentPropertiesByIdRequestCreation(whiteboardId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get content property for whiteboard by id
     * Retrieves a specific Content Property by ID that is attached to a specified whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested content property is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard, the whiteboard was not found, or the property was not found.
     * @param whiteboardId The ID of the whiteboard for which content properties should be returned.
     * @param propertyId The ID of the content property being requested.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getWhiteboardContentPropertiesByIdWithResponseSpec(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getWhiteboardContentPropertiesByIdRequestCreation(whiteboardId, propertyId);
    }

    /**
     * Update content property for attachment by id
     * Update a content property for attachment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the attachment.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateAttachmentPropertyByIdRequestCreation(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'attachmentId' is set
        if (attachmentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'attachmentId' when calling updateAttachmentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateAttachmentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updateAttachmentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("attachment-id", attachmentId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{attachment-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for attachment by id
     * Update a content property for attachment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the attachment.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updateAttachmentPropertyById(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateAttachmentPropertyByIdRequestCreation(attachmentId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for attachment by id
     * Update a content property for attachment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the attachment.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updateAttachmentPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateAttachmentPropertyByIdRequestCreation(attachmentId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for attachment by id
     * Update a content property for attachment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the attachment.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment or the attachment was not found.
     * @param attachmentId The ID of the attachment the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateAttachmentPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updateAttachmentPropertyByIdRequestCreation(attachmentId, propertyId, contentPropertyUpdateRequest);
    }

    /**
     * Update content property for blog post by id
     * Update a content property for blog post by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateBlogpostPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'blogpostId' is set
        if (blogpostId == null) {
            throw new RestClientResponseException("Missing the required parameter 'blogpostId' when calling updateBlogpostPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateBlogpostPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updateBlogpostPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("blogpost-id", blogpostId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{blogpost-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for blog post by id
     * Update a content property for blog post by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updateBlogpostPropertyById(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateBlogpostPropertyByIdRequestCreation(blogpostId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for blog post by id
     * Update a content property for blog post by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updateBlogpostPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateBlogpostPropertyByIdRequestCreation(blogpostId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for blog post by id
     * Update a content property for blog post by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the blog post.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post or the blog post was not found.
     * @param blogpostId The ID of the blog post the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateBlogpostPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updateBlogpostPropertyByIdRequestCreation(blogpostId, propertyId, contentPropertyUpdateRequest);
    }

    /**
     * Update content property for comment by id
     * Update a content property for a comment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the comment.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateCommentPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling updateCommentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateCommentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updateCommentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/comments/{comment-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for comment by id
     * Update a content property for a comment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the comment.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updateCommentPropertyById(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateCommentPropertyByIdRequestCreation(commentId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for comment by id
     * Update a content property for a comment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the comment.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updateCommentPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateCommentPropertyByIdRequestCreation(commentId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for comment by id
     * Update a content property for a comment by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the comment.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified comment or the comment was not found.
     * @param commentId The ID of the comment the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateCommentPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updateCommentPropertyByIdRequestCreation(commentId, propertyId, contentPropertyUpdateRequest);
    }

    /**
     * Update content property for custom content by id
     * Update a content property for a piece of custom content by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the custom content.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateCustomContentPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'customContentId' is set
        if (customContentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'customContentId' when calling updateCustomContentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateCustomContentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updateCustomContentPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("custom-content-id", customContentId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{custom-content-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for custom content by id
     * Update a content property for a piece of custom content by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the custom content.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updateCustomContentPropertyById(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateCustomContentPropertyByIdRequestCreation(customContentId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for custom content by id
     * Update a content property for a piece of custom content by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the custom content.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updateCustomContentPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateCustomContentPropertyByIdRequestCreation(customContentId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for custom content by id
     * Update a content property for a piece of custom content by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the custom content.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content or the custom content was not found.
     * @param customContentId The ID of the custom content the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateCustomContentPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updateCustomContentPropertyByIdRequestCreation(customContentId, propertyId, contentPropertyUpdateRequest);
    }

    /**
     * Update content property for database by id
     * Update a content property for a database by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param databaseId The ID of the database the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateDatabasePropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'databaseId' is set
        if (databaseId == null) {
            throw new RestClientResponseException("Missing the required parameter 'databaseId' when calling updateDatabasePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateDatabasePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updateDatabasePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("database-id", databaseId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{database-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for database by id
     * Update a content property for a database by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param databaseId The ID of the database the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updateDatabasePropertyById(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateDatabasePropertyByIdRequestCreation(databaseId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for database by id
     * Update a content property for a database by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param databaseId The ID of the database the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updateDatabasePropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateDatabasePropertyByIdRequestCreation(databaseId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for database by id
     * Update a content property for a database by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the database.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param databaseId The ID of the database the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateDatabasePropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long databaseId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updateDatabasePropertyByIdRequestCreation(databaseId, propertyId, contentPropertyUpdateRequest);
    }

    /**
     * Update content property for folder by id
     * Update a content property for a folder by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param folderId The ID of the folder the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateFolderPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'folderId' is set
        if (folderId == null) {
            throw new RestClientResponseException("Missing the required parameter 'folderId' when calling updateFolderPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateFolderPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updateFolderPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("folder-id", folderId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{folder-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for folder by id
     * Update a content property for a folder by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param folderId The ID of the folder the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updateFolderPropertyById(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateFolderPropertyByIdRequestCreation(folderId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for folder by id
     * Update a content property for a folder by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param folderId The ID of the folder the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updateFolderPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateFolderPropertyByIdRequestCreation(folderId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for folder by id
     * Update a content property for a folder by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the folder.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param folderId The ID of the folder the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateFolderPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long folderId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updateFolderPropertyByIdRequestCreation(folderId, propertyId, contentPropertyUpdateRequest);
    }

    /**
     * Update content property for page by id
     * Update a content property for a page by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updatePagePropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'pageId' is set
        if (pageId == null) {
            throw new RestClientResponseException("Missing the required parameter 'pageId' when calling updatePagePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updatePagePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updatePagePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("page-id", pageId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{page-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for page by id
     * Update a content property for a page by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updatePagePropertyById(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updatePagePropertyByIdRequestCreation(pageId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for page by id
     * Update a content property for a page by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updatePagePropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updatePagePropertyByIdRequestCreation(pageId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for page by id
     * Update a content property for a page by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the page.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param pageId The ID of the page the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updatePagePropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updatePagePropertyByIdRequestCreation(pageId, propertyId, contentPropertyUpdateRequest);
    }

    /**
     * Update content property for Smart Link in the content tree by id
     * Update a content property for a Smart Link in the content tree by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param embedId The ID of the Smart Link in the content tree the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateSmartLinkPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'embedId' is set
        if (embedId == null) {
            throw new RestClientResponseException("Missing the required parameter 'embedId' when calling updateSmartLinkPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateSmartLinkPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updateSmartLinkPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("embed-id", embedId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/embeds/{embed-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for Smart Link in the content tree by id
     * Update a content property for a Smart Link in the content tree by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param embedId The ID of the Smart Link in the content tree the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updateSmartLinkPropertyById(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateSmartLinkPropertyByIdRequestCreation(embedId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for Smart Link in the content tree by id
     * Update a content property for a Smart Link in the content tree by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param embedId The ID of the Smart Link in the content tree the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updateSmartLinkPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateSmartLinkPropertyByIdRequestCreation(embedId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for Smart Link in the content tree by id
     * Update a content property for a Smart Link in the content tree by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the Smart Link in the content tree.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param embedId The ID of the Smart Link in the content tree the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateSmartLinkPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long embedId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updateSmartLinkPropertyByIdRequestCreation(embedId, propertyId, contentPropertyUpdateRequest);
    }

    /**
     * Update content property for whiteboard by id
     * Update a content property for a whiteboard by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param whiteboardId The ID of the whiteboard the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateWhiteboardPropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'whiteboardId' is set
        if (whiteboardId == null) {
            throw new RestClientResponseException("Missing the required parameter 'whiteboardId' when calling updateWhiteboardPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateWhiteboardPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'contentPropertyUpdateRequest' is set
        if (contentPropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'contentPropertyUpdateRequest' when calling updateWhiteboardPropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("whiteboard-id", whiteboardId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{whiteboard-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, contentPropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update content property for whiteboard by id
     * Update a content property for a whiteboard by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param whiteboardId The ID of the whiteboard the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ContentProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentProperty updateWhiteboardPropertyById(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateWhiteboardPropertyByIdRequestCreation(whiteboardId, propertyId, contentPropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update content property for whiteboard by id
     * Update a content property for a whiteboard by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param whiteboardId The ID of the whiteboard the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseEntity&lt;ContentProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentProperty> updateWhiteboardPropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateWhiteboardPropertyByIdRequestCreation(whiteboardId, propertyId, contentPropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update content property for whiteboard by id
     * Update a content property for a whiteboard by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the whiteboard.
     * <p><b>200</b> - Returned if the content property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param whiteboardId The ID of the whiteboard the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param contentPropertyUpdateRequest The content property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateWhiteboardPropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long whiteboardId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull ContentPropertyUpdateRequest contentPropertyUpdateRequest) throws RestClientResponseException {
        return updateWhiteboardPropertyByIdRequestCreation(whiteboardId, propertyId, contentPropertyUpdateRequest);
    }
}
