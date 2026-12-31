package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CommentSortOrder;
import ai.gebo.confluence.cloud.client.model.CreateFooterComment201Response;
import ai.gebo.confluence.cloud.client.model.CreateFooterCommentModel;
import ai.gebo.confluence.cloud.client.model.CreateInlineComment201Response;
import ai.gebo.confluence.cloud.client.model.CreateInlineCommentModel;
import ai.gebo.confluence.cloud.client.model.FooterCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultAttachmentCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultBlogPostCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultBlogPostInlineCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultChildrenCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultCustomContentCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultFooterCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultInlineCommentChildrenModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultInlineCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultPageCommentModel;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultPageInlineCommentModel;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentation;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentationSingle;
import ai.gebo.confluence.cloud.client.model.UpdateFooterCommentRequest;
import ai.gebo.confluence.cloud.client.model.UpdateInlineCommentModel;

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
public class CommentApi {
    private ApiClient apiClient;

    public CommentApi() {
        this(new ApiClient());
    }

    public CommentApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create footer comment
     * Create a footer comment.  The footer comment can be made against several locations:  - at the top level (specifying pageId or blogPostId in the request body) - as a reply (specifying parentCommentId in the request body) - against an attachment (note: this is different than the comments added via the attachment properties page on the UI, which are referred to as version comments) - against a custom content  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>201</b> - Returned if the footer comment is created.
     * <p><b>400</b> - Returned if an invalid request is provided
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The page, blog post, parent comment, or attachment was not found - The calling user does not have permission to view the parent page/blog post - The user is forbidden from creating a comment tied to a resource they are allowed to view
     * @param createFooterCommentModel The footer comment to be created
     * @return CreateFooterComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createFooterCommentRequestCreation(@jakarta.annotation.Nonnull CreateFooterCommentModel createFooterCommentModel) throws RestClientResponseException {
        // verify the required parameter 'createFooterCommentModel' is set
        if (createFooterCommentModel == null) {
            throw new RestClientResponseException("Missing the required parameter 'createFooterCommentModel' when calling createFooterComment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateFooterComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/footer-comments", HttpMethod.POST, pathParams, localVarQueryParams, createFooterCommentModel, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create footer comment
     * Create a footer comment.  The footer comment can be made against several locations:  - at the top level (specifying pageId or blogPostId in the request body) - as a reply (specifying parentCommentId in the request body) - against an attachment (note: this is different than the comments added via the attachment properties page on the UI, which are referred to as version comments) - against a custom content  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>201</b> - Returned if the footer comment is created.
     * <p><b>400</b> - Returned if an invalid request is provided
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The page, blog post, parent comment, or attachment was not found - The calling user does not have permission to view the parent page/blog post - The user is forbidden from creating a comment tied to a resource they are allowed to view
     * @param createFooterCommentModel The footer comment to be created
     * @return CreateFooterComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateFooterComment201Response createFooterComment(@jakarta.annotation.Nonnull CreateFooterCommentModel createFooterCommentModel) throws RestClientResponseException {
        ParameterizedTypeReference<CreateFooterComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createFooterCommentRequestCreation(createFooterCommentModel).body(localVarReturnType);
    }

    /**
     * Create footer comment
     * Create a footer comment.  The footer comment can be made against several locations:  - at the top level (specifying pageId or blogPostId in the request body) - as a reply (specifying parentCommentId in the request body) - against an attachment (note: this is different than the comments added via the attachment properties page on the UI, which are referred to as version comments) - against a custom content  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>201</b> - Returned if the footer comment is created.
     * <p><b>400</b> - Returned if an invalid request is provided
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The page, blog post, parent comment, or attachment was not found - The calling user does not have permission to view the parent page/blog post - The user is forbidden from creating a comment tied to a resource they are allowed to view
     * @param createFooterCommentModel The footer comment to be created
     * @return ResponseEntity&lt;CreateFooterComment201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateFooterComment201Response> createFooterCommentWithHttpInfo(@jakarta.annotation.Nonnull CreateFooterCommentModel createFooterCommentModel) throws RestClientResponseException {
        ParameterizedTypeReference<CreateFooterComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createFooterCommentRequestCreation(createFooterCommentModel).toEntity(localVarReturnType);
    }

    /**
     * Create footer comment
     * Create a footer comment.  The footer comment can be made against several locations:  - at the top level (specifying pageId or blogPostId in the request body) - as a reply (specifying parentCommentId in the request body) - against an attachment (note: this is different than the comments added via the attachment properties page on the UI, which are referred to as version comments) - against a custom content  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>201</b> - Returned if the footer comment is created.
     * <p><b>400</b> - Returned if an invalid request is provided
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The page, blog post, parent comment, or attachment was not found - The calling user does not have permission to view the parent page/blog post - The user is forbidden from creating a comment tied to a resource they are allowed to view
     * @param createFooterCommentModel The footer comment to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createFooterCommentWithResponseSpec(@jakarta.annotation.Nonnull CreateFooterCommentModel createFooterCommentModel) throws RestClientResponseException {
        return createFooterCommentRequestCreation(createFooterCommentModel);
    }

    /**
     * Create inline comment
     * Create an inline comment. This can be at the top level (specifying pageId or blogPostId in the request body) or as a reply (specifying parentCommentId in the request body). Note the inlineCommentProperties object in the request body is used to select the text the inline comment should be tied to. This is what determines the text  highlighting when viewing a page in Confluence.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>201</b> - Returned if the inline comment is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The page/blog post was not found - The calling user does not have permission to view the parent page/blog post - The user is forbidden from creating a comment tied to a resource they are allowed to view
     * @param createInlineCommentModel The inline comment to be created
     * @return CreateInlineComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createInlineCommentRequestCreation(@jakarta.annotation.Nonnull CreateInlineCommentModel createInlineCommentModel) throws RestClientResponseException {
        // verify the required parameter 'createInlineCommentModel' is set
        if (createInlineCommentModel == null) {
            throw new RestClientResponseException("Missing the required parameter 'createInlineCommentModel' when calling createInlineComment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/inline-comments", HttpMethod.POST, pathParams, localVarQueryParams, createInlineCommentModel, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create inline comment
     * Create an inline comment. This can be at the top level (specifying pageId or blogPostId in the request body) or as a reply (specifying parentCommentId in the request body). Note the inlineCommentProperties object in the request body is used to select the text the inline comment should be tied to. This is what determines the text  highlighting when viewing a page in Confluence.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>201</b> - Returned if the inline comment is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The page/blog post was not found - The calling user does not have permission to view the parent page/blog post - The user is forbidden from creating a comment tied to a resource they are allowed to view
     * @param createInlineCommentModel The inline comment to be created
     * @return CreateInlineComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateInlineComment201Response createInlineComment(@jakarta.annotation.Nonnull CreateInlineCommentModel createInlineCommentModel) throws RestClientResponseException {
        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createInlineCommentRequestCreation(createInlineCommentModel).body(localVarReturnType);
    }

    /**
     * Create inline comment
     * Create an inline comment. This can be at the top level (specifying pageId or blogPostId in the request body) or as a reply (specifying parentCommentId in the request body). Note the inlineCommentProperties object in the request body is used to select the text the inline comment should be tied to. This is what determines the text  highlighting when viewing a page in Confluence.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>201</b> - Returned if the inline comment is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The page/blog post was not found - The calling user does not have permission to view the parent page/blog post - The user is forbidden from creating a comment tied to a resource they are allowed to view
     * @param createInlineCommentModel The inline comment to be created
     * @return ResponseEntity&lt;CreateInlineComment201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateInlineComment201Response> createInlineCommentWithHttpInfo(@jakarta.annotation.Nonnull CreateInlineCommentModel createInlineCommentModel) throws RestClientResponseException {
        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createInlineCommentRequestCreation(createInlineCommentModel).toEntity(localVarReturnType);
    }

    /**
     * Create inline comment
     * Create an inline comment. This can be at the top level (specifying pageId or blogPostId in the request body) or as a reply (specifying parentCommentId in the request body). Note the inlineCommentProperties object in the request body is used to select the text the inline comment should be tied to. This is what determines the text  highlighting when viewing a page in Confluence.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>201</b> - Returned if the inline comment is created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The page/blog post was not found - The calling user does not have permission to view the parent page/blog post - The user is forbidden from creating a comment tied to a resource they are allowed to view
     * @param createInlineCommentModel The inline comment to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createInlineCommentWithResponseSpec(@jakarta.annotation.Nonnull CreateInlineCommentModel createInlineCommentModel) throws RestClientResponseException {
        return createInlineCommentRequestCreation(createInlineCommentModel);
    }

    /**
     * Delete footer comment
     * Deletes a footer comment. This is a permanent deletion and cannot be reverted.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete comments in the space.
     * <p><b>204</b> - Returned if the footer comment is deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from deleting a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteFooterCommentRequestCreation(@jakarta.annotation.Nonnull Long commentId) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling deleteFooterComment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);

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
        return apiClient.invokeAPI("/footer-comments/{comment-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete footer comment
     * Deletes a footer comment. This is a permanent deletion and cannot be reverted.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete comments in the space.
     * <p><b>204</b> - Returned if the footer comment is deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from deleting a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteFooterComment(@jakarta.annotation.Nonnull Long commentId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteFooterCommentRequestCreation(commentId).body(localVarReturnType);
    }

    /**
     * Delete footer comment
     * Deletes a footer comment. This is a permanent deletion and cannot be reverted.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete comments in the space.
     * <p><b>204</b> - Returned if the footer comment is deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from deleting a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteFooterCommentWithHttpInfo(@jakarta.annotation.Nonnull Long commentId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteFooterCommentRequestCreation(commentId).toEntity(localVarReturnType);
    }

    /**
     * Delete footer comment
     * Deletes a footer comment. This is a permanent deletion and cannot be reverted.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete comments in the space.
     * <p><b>204</b> - Returned if the footer comment is deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from deleting a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteFooterCommentWithResponseSpec(@jakarta.annotation.Nonnull Long commentId) throws RestClientResponseException {
        return deleteFooterCommentRequestCreation(commentId);
    }

    /**
     * Delete inline comment
     * Deletes an inline comment. This is a permanent deletion and cannot be reverted.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete comments in the space.
     * <p><b>204</b> - Returned if the inline comment is deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from deleting a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteInlineCommentRequestCreation(@jakarta.annotation.Nonnull Long commentId) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling deleteInlineComment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);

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
        return apiClient.invokeAPI("/inline-comments/{comment-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete inline comment
     * Deletes an inline comment. This is a permanent deletion and cannot be reverted.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete comments in the space.
     * <p><b>204</b> - Returned if the inline comment is deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from deleting a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteInlineComment(@jakarta.annotation.Nonnull Long commentId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteInlineCommentRequestCreation(commentId).body(localVarReturnType);
    }

    /**
     * Delete inline comment
     * Deletes an inline comment. This is a permanent deletion and cannot be reverted.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete comments in the space.
     * <p><b>204</b> - Returned if the inline comment is deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from deleting a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteInlineCommentWithHttpInfo(@jakarta.annotation.Nonnull Long commentId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteInlineCommentRequestCreation(commentId).toEntity(localVarReturnType);
    }

    /**
     * Delete inline comment
     * Deletes an inline comment. This is a permanent deletion and cannot be reverted.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to delete comments in the space.
     * <p><b>204</b> - Returned if the inline comment is deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from deleting a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteInlineCommentWithResponseSpec(@jakarta.annotation.Nonnull Long commentId) throws RestClientResponseException {
        return deleteInlineCommentRequestCreation(commentId);
    }

    /**
     * Get attachment comments
     * Returns the comments of the specific attachment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding containers.
     * <p><b>200</b> - Returned if the attachment comments were successfully retrieved
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the attachment or associated containers.
     * @param id The ID of the attachment for which comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @param version Version number of the attachment to retrieve comments for. If no version provided, retrieves comments for the latest version.
     * @return MultiEntityResultAttachmentCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentCommentsRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable Long version) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getAttachmentComments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "version", version));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAttachmentCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{id}/footer-comments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get attachment comments
     * Returns the comments of the specific attachment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding containers.
     * <p><b>200</b> - Returned if the attachment comments were successfully retrieved
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the attachment or associated containers.
     * @param id The ID of the attachment for which comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @param version Version number of the attachment to retrieve comments for. If no version provided, retrieves comments for the latest version.
     * @return MultiEntityResultAttachmentCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAttachmentCommentModel getAttachmentComments(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable Long version) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachmentCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentCommentsRequestCreation(id, bodyFormat, cursor, limit, sort, version).body(localVarReturnType);
    }

    /**
     * Get attachment comments
     * Returns the comments of the specific attachment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding containers.
     * <p><b>200</b> - Returned if the attachment comments were successfully retrieved
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the attachment or associated containers.
     * @param id The ID of the attachment for which comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @param version Version number of the attachment to retrieve comments for. If no version provided, retrieves comments for the latest version.
     * @return ResponseEntity&lt;MultiEntityResultAttachmentCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAttachmentCommentModel> getAttachmentCommentsWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable Long version) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAttachmentCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentCommentsRequestCreation(id, bodyFormat, cursor, limit, sort, version).toEntity(localVarReturnType);
    }

    /**
     * Get attachment comments
     * Returns the comments of the specific attachment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding containers.
     * <p><b>200</b> - Returned if the attachment comments were successfully retrieved
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the attachment or associated containers.
     * @param id The ID of the attachment for which comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @param version Version number of the attachment to retrieve comments for. If no version provided, retrieves comments for the latest version.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentCommentsWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable Long version) throws RestClientResponseException {
        return getAttachmentCommentsRequestCreation(id, bodyFormat, cursor, limit, sort, version);
    }

    /**
     * Get footer comments for blog post
     * Returns the root footer comments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which footer comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the footer comment being retrieved by its status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPostCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostFooterCommentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostFooterComments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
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

        ParameterizedTypeReference<MultiEntityResultBlogPostCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/footer-comments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get footer comments for blog post
     * Returns the root footer comments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which footer comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the footer comment being retrieved by its status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPostCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultBlogPostCommentModel getBlogPostFooterComments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPostCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostFooterCommentsRequestCreation(id, bodyFormat, status, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get footer comments for blog post
     * Returns the root footer comments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which footer comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the footer comment being retrieved by its status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultBlogPostCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultBlogPostCommentModel> getBlogPostFooterCommentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPostCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostFooterCommentsRequestCreation(id, bodyFormat, status, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get footer comments for blog post
     * Returns the root footer comments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which footer comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the footer comment being retrieved by its status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostFooterCommentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getBlogPostFooterCommentsRequestCreation(id, bodyFormat, status, sort, cursor, limit);
    }

    /**
     * Get inline comments for blog post
     * Returns the root inline comments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which inline comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the inline comment being retrieved by its status.
     * @param resolutionStatus Filter the inline comment being retrieved by its resolution status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of inline comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPostInlineCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostInlineCommentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable List<String> resolutionStatus, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostInlineComments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "resolution-status", resolutionStatus));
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

        ParameterizedTypeReference<MultiEntityResultBlogPostInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/inline-comments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get inline comments for blog post
     * Returns the root inline comments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which inline comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the inline comment being retrieved by its status.
     * @param resolutionStatus Filter the inline comment being retrieved by its resolution status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of inline comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultBlogPostInlineCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultBlogPostInlineCommentModel getBlogPostInlineComments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable List<String> resolutionStatus, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPostInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostInlineCommentsRequestCreation(id, bodyFormat, status, resolutionStatus, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get inline comments for blog post
     * Returns the root inline comments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which inline comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the inline comment being retrieved by its status.
     * @param resolutionStatus Filter the inline comment being retrieved by its resolution status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of inline comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultBlogPostInlineCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultBlogPostInlineCommentModel> getBlogPostInlineCommentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable List<String> resolutionStatus, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultBlogPostInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostInlineCommentsRequestCreation(id, bodyFormat, status, resolutionStatus, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get inline comments for blog post
     * Returns the root inline comments of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which inline comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the inline comment being retrieved by its status.
     * @param resolutionStatus Filter the inline comment being retrieved by its resolution status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of inline comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostInlineCommentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable List<String> resolutionStatus, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getBlogPostInlineCommentsRequestCreation(id, bodyFormat, status, resolutionStatus, sort, cursor, limit);
    }

    /**
     * Get custom content comments
     * Returns the comments of the specific custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding containers.
     * <p><b>200</b> - Returned if the custom content comments were successfully retrieved
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the custom content or associated containers.
     * @param id The ID of the custom content for which comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultCustomContentCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentCommentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CommentSortOrder sort) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getCustomContentComments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultCustomContentCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{id}/footer-comments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get custom content comments
     * Returns the comments of the specific custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding containers.
     * <p><b>200</b> - Returned if the custom content comments were successfully retrieved
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the custom content or associated containers.
     * @param id The ID of the custom content for which comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultCustomContentCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultCustomContentCommentModel getCustomContentComments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CommentSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContentCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentCommentsRequestCreation(id, bodyFormat, cursor, limit, sort).body(localVarReturnType);
    }

    /**
     * Get custom content comments
     * Returns the comments of the specific custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding containers.
     * <p><b>200</b> - Returned if the custom content comments were successfully retrieved
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the custom content or associated containers.
     * @param id The ID of the custom content for which comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseEntity&lt;MultiEntityResultCustomContentCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultCustomContentCommentModel> getCustomContentCommentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CommentSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultCustomContentCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentCommentsRequestCreation(id, bodyFormat, cursor, limit, sort).toEntity(localVarReturnType);
    }

    /**
     * Get custom content comments
     * Returns the comments of the specific custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding containers.
     * <p><b>200</b> - Returned if the custom content comments were successfully retrieved
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the custom content or associated containers.
     * @param id The ID of the custom content for which comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentCommentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable CommentSortOrder sort) throws RestClientResponseException {
        return getCustomContentCommentsRequestCreation(id, bodyFormat, cursor, limit, sort);
    }

    /**
     * Get footer comment by id
     * Retrieves a footer comment by id  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the container and its corresponding space.
     * <p><b>200</b> - Returned if the footer comment is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the comment or the comment was not found.
     * @param commentId The ID of the comment to be retrieved.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeProperties Includes content properties associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this footer comment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this footer comment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @return CreateFooterComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFooterCommentByIdRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling getFooterCommentById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "version", version));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-properties", includeProperties));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-operations", includeOperations));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-likes", includeLikes));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-versions", includeVersions));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-version", includeVersion));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreateFooterComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/footer-comments/{comment-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get footer comment by id
     * Retrieves a footer comment by id  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the container and its corresponding space.
     * <p><b>200</b> - Returned if the footer comment is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the comment or the comment was not found.
     * @param commentId The ID of the comment to be retrieved.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeProperties Includes content properties associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this footer comment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this footer comment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @return CreateFooterComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateFooterComment201Response getFooterCommentById(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion) throws RestClientResponseException {
        ParameterizedTypeReference<CreateFooterComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentByIdRequestCreation(commentId, bodyFormat, version, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion).body(localVarReturnType);
    }

    /**
     * Get footer comment by id
     * Retrieves a footer comment by id  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the container and its corresponding space.
     * <p><b>200</b> - Returned if the footer comment is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the comment or the comment was not found.
     * @param commentId The ID of the comment to be retrieved.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeProperties Includes content properties associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this footer comment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this footer comment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @return ResponseEntity&lt;CreateFooterComment201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateFooterComment201Response> getFooterCommentByIdWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion) throws RestClientResponseException {
        ParameterizedTypeReference<CreateFooterComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentByIdRequestCreation(commentId, bodyFormat, version, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion).toEntity(localVarReturnType);
    }

    /**
     * Get footer comment by id
     * Retrieves a footer comment by id  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the container and its corresponding space.
     * <p><b>200</b> - Returned if the footer comment is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the comment or the comment was not found.
     * @param commentId The ID of the comment to be retrieved.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeProperties Includes content properties associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this footer comment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this footer comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this footer comment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFooterCommentByIdWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion) throws RestClientResponseException {
        return getFooterCommentByIdRequestCreation(commentId, bodyFormat, version, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion);
    }

    /**
     * Get children footer comments
     * Returns the children footer comments of specific comment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent page/blog post or the page/blog post was not found.
     * @param id The ID of the parent comment for which footer comment children should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultChildrenCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFooterCommentChildrenRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFooterCommentChildren", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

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

        ParameterizedTypeReference<MultiEntityResultChildrenCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/footer-comments/{id}/children", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get children footer comments
     * Returns the children footer comments of specific comment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent page/blog post or the page/blog post was not found.
     * @param id The ID of the parent comment for which footer comment children should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultChildrenCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultChildrenCommentModel getFooterCommentChildren(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultChildrenCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentChildrenRequestCreation(id, bodyFormat, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get children footer comments
     * Returns the children footer comments of specific comment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent page/blog post or the page/blog post was not found.
     * @param id The ID of the parent comment for which footer comment children should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultChildrenCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultChildrenCommentModel> getFooterCommentChildrenWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultChildrenCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentChildrenRequestCreation(id, bodyFormat, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get children footer comments
     * Returns the children footer comments of specific comment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent page/blog post or the page/blog post was not found.
     * @param id The ID of the parent comment for which footer comment children should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFooterCommentChildrenWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getFooterCommentChildrenRequestCreation(id, bodyFormat, sort, cursor, limit);
    }

    /**
     * Get footer comments
     * Returns all footer comments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the container and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultFooterCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFooterCommentsRequestCreation(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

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

        ParameterizedTypeReference<MultiEntityResultFooterCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/footer-comments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get footer comments
     * Returns all footer comments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the container and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultFooterCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultFooterCommentModel getFooterComments(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultFooterCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentsRequestCreation(bodyFormat, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get footer comments
     * Returns all footer comments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the container and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultFooterCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultFooterCommentModel> getFooterCommentsWithHttpInfo(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultFooterCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentsRequestCreation(bodyFormat, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get footer comments
     * Returns all footer comments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the container and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFooterCommentsWithResponseSpec(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getFooterCommentsRequestCreation(bodyFormat, sort, cursor, limit);
    }

    /**
     * Get inline comment by id
     * Retrieves an inline comment by id  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space.
     * <p><b>200</b> - Returned if the inline comment is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the comment or the comment was not found.
     * @param commentId The ID of the comment to be retrieved.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeProperties Includes content properties associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this inline comment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this inline comment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @return CreateInlineComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getInlineCommentByIdRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling getInlineCommentById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("comment-id", commentId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "version", version));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-properties", includeProperties));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-operations", includeOperations));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-likes", includeLikes));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-versions", includeVersions));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-version", includeVersion));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/inline-comments/{comment-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get inline comment by id
     * Retrieves an inline comment by id  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space.
     * <p><b>200</b> - Returned if the inline comment is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the comment or the comment was not found.
     * @param commentId The ID of the comment to be retrieved.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeProperties Includes content properties associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this inline comment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this inline comment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @return CreateInlineComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateInlineComment201Response getInlineCommentById(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion) throws RestClientResponseException {
        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentByIdRequestCreation(commentId, bodyFormat, version, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion).body(localVarReturnType);
    }

    /**
     * Get inline comment by id
     * Retrieves an inline comment by id  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space.
     * <p><b>200</b> - Returned if the inline comment is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the comment or the comment was not found.
     * @param commentId The ID of the comment to be retrieved.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeProperties Includes content properties associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this inline comment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this inline comment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @return ResponseEntity&lt;CreateInlineComment201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateInlineComment201Response> getInlineCommentByIdWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion) throws RestClientResponseException {
        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentByIdRequestCreation(commentId, bodyFormat, version, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion).toEntity(localVarReturnType);
    }

    /**
     * Get inline comment by id
     * Retrieves an inline comment by id  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space.
     * <p><b>200</b> - Returned if the inline comment is successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the comment or the comment was not found.
     * @param commentId The ID of the comment to be retrieved.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param version Allows you to retrieve a previously published version. Specify the previous version&#39;s number to retrieve its details.
     * @param includeProperties Includes content properties associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeOperations Includes operations associated with this inline comment in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeLikes Includes likes associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersions Includes versions associated with this inline comment in the response. The number of results will be limited to 50 and sorted in the default sort order.  A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeVersion Includes the current version associated with this inline comment in the response. By default this is included and can be omitted by setting the value to &#x60;false&#x60;.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getInlineCommentByIdWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nullable PrimaryBodyRepresentationSingle bodyFormat, @jakarta.annotation.Nullable Integer version, @jakarta.annotation.Nullable Boolean includeProperties, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeLikes, @jakarta.annotation.Nullable Boolean includeVersions, @jakarta.annotation.Nullable Boolean includeVersion) throws RestClientResponseException {
        return getInlineCommentByIdRequestCreation(commentId, bodyFormat, version, includeProperties, includeOperations, includeLikes, includeVersions, includeVersion);
    }

    /**
     * Get children inline comments
     * Returns the children inline comments of specific comment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent page/blog post or the page/blog post was not found.
     * @param id The ID of the parent comment for which inline comment children should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultInlineCommentChildrenModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getInlineCommentChildrenRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getInlineCommentChildren", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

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

        ParameterizedTypeReference<MultiEntityResultInlineCommentChildrenModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/inline-comments/{id}/children", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get children inline comments
     * Returns the children inline comments of specific comment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent page/blog post or the page/blog post was not found.
     * @param id The ID of the parent comment for which inline comment children should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultInlineCommentChildrenModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultInlineCommentChildrenModel getInlineCommentChildren(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultInlineCommentChildrenModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentChildrenRequestCreation(id, bodyFormat, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get children inline comments
     * Returns the children inline comments of specific comment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent page/blog post or the page/blog post was not found.
     * @param id The ID of the parent comment for which inline comment children should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultInlineCommentChildrenModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultInlineCommentChildrenModel> getInlineCommentChildrenWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultInlineCommentChildrenModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentChildrenRequestCreation(id, bodyFormat, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get children inline comments
     * Returns the children inline comments of specific comment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent page/blog post or the page/blog post was not found.
     * @param id The ID of the parent comment for which inline comment children should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getInlineCommentChildrenWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getInlineCommentChildrenRequestCreation(id, bodyFormat, sort, cursor, limit);
    }

    /**
     * Get inline comments
     * Returns all inline comments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultInlineCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getInlineCommentsRequestCreation(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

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

        ParameterizedTypeReference<MultiEntityResultInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/inline-comments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get inline comments
     * Returns all inline comments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultInlineCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultInlineCommentModel getInlineComments(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentsRequestCreation(bodyFormat, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get inline comments
     * Returns all inline comments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultInlineCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultInlineCommentModel> getInlineCommentsWithHttpInfo(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentsRequestCreation(bodyFormat, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get inline comments
     * Returns all inline comments. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getInlineCommentsWithResponseSpec(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getInlineCommentsRequestCreation(bodyFormat, sort, cursor, limit);
    }

    /**
     * Get footer comments for page
     * Returns the root footer comments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which footer comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the footer comment being retrieved by its status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPageCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageFooterCommentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageFooterComments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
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

        ParameterizedTypeReference<MultiEntityResultPageCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/footer-comments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get footer comments for page
     * Returns the root footer comments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which footer comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the footer comment being retrieved by its status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPageCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultPageCommentModel getPageFooterComments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPageCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageFooterCommentsRequestCreation(id, bodyFormat, status, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get footer comments for page
     * Returns the root footer comments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which footer comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the footer comment being retrieved by its status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultPageCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultPageCommentModel> getPageFooterCommentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPageCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageFooterCommentsRequestCreation(id, bodyFormat, status, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get footer comments for page
     * Returns the root footer comments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which footer comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the footer comment being retrieved by its status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of footer comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageFooterCommentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPageFooterCommentsRequestCreation(id, bodyFormat, status, sort, cursor, limit);
    }

    /**
     * Get inline comments for page
     * Returns the root inline comments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which inline comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the inline comment being retrieved by its status.
     * @param resolutionStatus Filter the inline comment being retrieved by its resolution status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of inline comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPageInlineCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageInlineCommentsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable List<String> resolutionStatus, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageInlineComments", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "resolution-status", resolutionStatus));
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

        ParameterizedTypeReference<MultiEntityResultPageInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/inline-comments", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get inline comments for page
     * Returns the root inline comments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which inline comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the inline comment being retrieved by its status.
     * @param resolutionStatus Filter the inline comment being retrieved by its resolution status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of inline comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultPageInlineCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultPageInlineCommentModel getPageInlineComments(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable List<String> resolutionStatus, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPageInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageInlineCommentsRequestCreation(id, bodyFormat, status, resolutionStatus, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get inline comments for page
     * Returns the root inline comments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which inline comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the inline comment being retrieved by its status.
     * @param resolutionStatus Filter the inline comment being retrieved by its resolution status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of inline comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultPageInlineCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultPageInlineCommentModel> getPageInlineCommentsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable List<String> resolutionStatus, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultPageInlineCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageInlineCommentsRequestCreation(id, bodyFormat, status, resolutionStatus, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get inline comments for page
     * Returns the root inline comments of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comments are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which inline comments should be returned.
     * @param bodyFormat The content format type to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param status Filter the inline comment being retrieved by its status.
     * @param resolutionStatus Filter the inline comment being retrieved by its resolution status.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of inline comments per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageInlineCommentsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable List<String> status, @jakarta.annotation.Nullable List<String> resolutionStatus, @jakarta.annotation.Nullable CommentSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPageInlineCommentsRequestCreation(id, bodyFormat, status, resolutionStatus, sort, cursor, limit);
    }

    /**
     * Update footer comment
     * Update a footer comment. This can be used to update the body text of a comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>200</b> - Returned if the footer comment is updated successfully
     * <p><b>400</b> - Returned if an invalid request is provided
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from updating a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @param updateFooterCommentRequest The footer comment to be created
     * @return FooterCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateFooterCommentRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull UpdateFooterCommentRequest updateFooterCommentRequest) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling updateFooterComment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateFooterCommentRequest' is set
        if (updateFooterCommentRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateFooterCommentRequest' when calling updateFooterComment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<FooterCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/footer-comments/{comment-id}", HttpMethod.PUT, pathParams, localVarQueryParams, updateFooterCommentRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update footer comment
     * Update a footer comment. This can be used to update the body text of a comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>200</b> - Returned if the footer comment is updated successfully
     * <p><b>400</b> - Returned if an invalid request is provided
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from updating a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @param updateFooterCommentRequest The footer comment to be created
     * @return FooterCommentModel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public FooterCommentModel updateFooterComment(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull UpdateFooterCommentRequest updateFooterCommentRequest) throws RestClientResponseException {
        ParameterizedTypeReference<FooterCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateFooterCommentRequestCreation(commentId, updateFooterCommentRequest).body(localVarReturnType);
    }

    /**
     * Update footer comment
     * Update a footer comment. This can be used to update the body text of a comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>200</b> - Returned if the footer comment is updated successfully
     * <p><b>400</b> - Returned if an invalid request is provided
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from updating a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @param updateFooterCommentRequest The footer comment to be created
     * @return ResponseEntity&lt;FooterCommentModel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<FooterCommentModel> updateFooterCommentWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull UpdateFooterCommentRequest updateFooterCommentRequest) throws RestClientResponseException {
        ParameterizedTypeReference<FooterCommentModel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateFooterCommentRequestCreation(commentId, updateFooterCommentRequest).toEntity(localVarReturnType);
    }

    /**
     * Update footer comment
     * Update a footer comment. This can be used to update the body text of a comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>200</b> - Returned if the footer comment is updated successfully
     * <p><b>400</b> - Returned if an invalid request is provided
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from updating a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @param updateFooterCommentRequest The footer comment to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateFooterCommentWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull UpdateFooterCommentRequest updateFooterCommentRequest) throws RestClientResponseException {
        return updateFooterCommentRequestCreation(commentId, updateFooterCommentRequest);
    }

    /**
     * Update inline comment
     * Update an inline comment. This can be used to update the body text of a comment and/or to resolve the comment  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>200</b> - Returned if the inline comment is updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from updating a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @param updateInlineCommentModel The inline comment to be updated
     * @return CreateInlineComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateInlineCommentRequestCreation(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull UpdateInlineCommentModel updateInlineCommentModel) throws RestClientResponseException {
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'commentId' when calling updateInlineComment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateInlineCommentModel' is set
        if (updateInlineCommentModel == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateInlineCommentModel' when calling updateInlineComment", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/inline-comments/{comment-id}", HttpMethod.PUT, pathParams, localVarQueryParams, updateInlineCommentModel, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update inline comment
     * Update an inline comment. This can be used to update the body text of a comment and/or to resolve the comment  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>200</b> - Returned if the inline comment is updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from updating a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @param updateInlineCommentModel The inline comment to be updated
     * @return CreateInlineComment201Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateInlineComment201Response updateInlineComment(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull UpdateInlineCommentModel updateInlineCommentModel) throws RestClientResponseException {
        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateInlineCommentRequestCreation(commentId, updateInlineCommentModel).body(localVarReturnType);
    }

    /**
     * Update inline comment
     * Update an inline comment. This can be used to update the body text of a comment and/or to resolve the comment  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>200</b> - Returned if the inline comment is updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from updating a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @param updateInlineCommentModel The inline comment to be updated
     * @return ResponseEntity&lt;CreateInlineComment201Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateInlineComment201Response> updateInlineCommentWithHttpInfo(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull UpdateInlineCommentModel updateInlineCommentModel) throws RestClientResponseException {
        ParameterizedTypeReference<CreateInlineComment201Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateInlineCommentRequestCreation(commentId, updateInlineCommentModel).toEntity(localVarReturnType);
    }

    /**
     * Update inline comment
     * Update an inline comment. This can be used to update the body text of a comment and/or to resolve the comment  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blogpost and its corresponding space. Permission to create comments in the space.
     * <p><b>200</b> - Returned if the inline comment is updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The comment was not found - The calling user does not have permission to view the comment - The user is forbidden from updating a comment tied to a resource they are allowed to view
     * @param commentId The ID of the comment to be retrieved.
     * @param updateInlineCommentModel The inline comment to be updated
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateInlineCommentWithResponseSpec(@jakarta.annotation.Nonnull Long commentId, @jakarta.annotation.Nonnull UpdateInlineCommentModel updateInlineCommentModel) throws RestClientResponseException {
        return updateInlineCommentRequestCreation(commentId, updateInlineCommentModel);
    }
}
