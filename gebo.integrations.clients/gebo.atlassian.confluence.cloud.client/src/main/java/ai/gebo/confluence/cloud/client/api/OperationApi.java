package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.PermittedOperationsResponse;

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
public class OperationApi {
    private ApiClient apiClient;

    public OperationApi() {
        this(new ApiClient());
    }

    public OperationApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get permitted operations for attachment
     * Returns the permitted operations on specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested attachment or the attachment was not found.
     * @param id The ID of the attachment for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentOperationsRequestCreation(@jakarta.annotation.Nonnull String id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getAttachmentOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for attachment
     * Returns the permitted operations on specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested attachment or the attachment was not found.
     * @param id The ID of the attachment for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getAttachmentOperations(@jakarta.annotation.Nonnull String id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for attachment
     * Returns the permitted operations on specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested attachment or the attachment was not found.
     * @param id The ID of the attachment for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getAttachmentOperationsWithHttpInfo(@jakarta.annotation.Nonnull String id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for attachment
     * Returns the permitted operations on specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested attachment or the attachment was not found.
     * @param id The ID of the attachment for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentOperationsWithResponseSpec(@jakarta.annotation.Nonnull String id) throws RestClientResponseException {
        return getAttachmentOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for blog post
     * Returns the permitted operations on specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for blog post
     * Returns the permitted operations on specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getBlogPostOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for blog post
     * Returns the permitted operations on specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getBlogPostOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for blog post
     * Returns the permitted operations on specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getBlogPostOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for custom content
     * Returns the permitted operations on specific custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the custom content and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested custom content or the custom content was not found.
     * @param id The ID of the custom content for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getCustomContentOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for custom content
     * Returns the permitted operations on specific custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the custom content and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested custom content or the custom content was not found.
     * @param id The ID of the custom content for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getCustomContentOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for custom content
     * Returns the permitted operations on specific custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the custom content and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested custom content or the custom content was not found.
     * @param id The ID of the custom content for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getCustomContentOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for custom content
     * Returns the permitted operations on specific custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the custom content and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested custom content or the custom content was not found.
     * @param id The ID of the custom content for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getCustomContentOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for a database
     * Returns the permitted operations on specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested database or the database was not found.
     * @param id The ID of the database for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for a database
     * Returns the permitted operations on specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested database or the database was not found.
     * @param id The ID of the database for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getDatabaseOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for a database
     * Returns the permitted operations on specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested database or the database was not found.
     * @param id The ID of the database for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getDatabaseOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for a database
     * Returns the permitted operations on specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested database or the database was not found.
     * @param id The ID of the database for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getDatabaseOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for a folder
     * Returns the permitted operations on specific folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested folder or the folder was not found.
     * @param id The ID of the folder for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFolderOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFolderOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for a folder
     * Returns the permitted operations on specific folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested folder or the folder was not found.
     * @param id The ID of the folder for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getFolderOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for a folder
     * Returns the permitted operations on specific folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested folder or the folder was not found.
     * @param id The ID of the folder for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getFolderOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for a folder
     * Returns the permitted operations on specific folder.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the folder and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested folder or the folder was not found.
     * @param id The ID of the folder for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFolderOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getFolderOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for footer comment
     * Returns the permitted operations on specific footer comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the footer comment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested footer comment or the footer comment was not found.
     * @param id The ID of the footer comment for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFooterCommentOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFooterCommentOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/footer-comments/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for footer comment
     * Returns the permitted operations on specific footer comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the footer comment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested footer comment or the footer comment was not found.
     * @param id The ID of the footer comment for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getFooterCommentOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for footer comment
     * Returns the permitted operations on specific footer comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the footer comment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested footer comment or the footer comment was not found.
     * @param id The ID of the footer comment for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getFooterCommentOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for footer comment
     * Returns the permitted operations on specific footer comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the footer comment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested footer comment or the footer comment was not found.
     * @param id The ID of the footer comment for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFooterCommentOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getFooterCommentOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for inline comment
     * Returns the permitted operations on specific inline comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the inline comment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested inline comment or the inline comment was not found.
     * @param id The ID of the inline comment for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getInlineCommentOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getInlineCommentOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/inline-comments/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for inline comment
     * Returns the permitted operations on specific inline comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the inline comment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested inline comment or the inline comment was not found.
     * @param id The ID of the inline comment for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getInlineCommentOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for inline comment
     * Returns the permitted operations on specific inline comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the inline comment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested inline comment or the inline comment was not found.
     * @param id The ID of the inline comment for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getInlineCommentOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for inline comment
     * Returns the permitted operations on specific inline comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the inline comment and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested inline comment or the inline comment was not found.
     * @param id The ID of the inline comment for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getInlineCommentOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getInlineCommentOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for page
     * Returns the permitted operations on specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested page or the page was not found.
     * @param id The ID of the page for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for page
     * Returns the permitted operations on specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested page or the page was not found.
     * @param id The ID of the page for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getPageOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for page
     * Returns the permitted operations on specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested page or the page was not found.
     * @param id The ID of the page for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getPageOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for page
     * Returns the permitted operations on specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested page or the page was not found.
     * @param id The ID of the page for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getPageOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for a Smart Link in the content tree
     * Returns the permitted operations on specific Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSmartLinkOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSmartLinkOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/embeds/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for a Smart Link in the content tree
     * Returns the permitted operations on specific Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getSmartLinkOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for a Smart Link in the content tree
     * Returns the permitted operations on specific Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getSmartLinkOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for a Smart Link in the content tree
     * Returns the permitted operations on specific Smart Link in the content tree.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the Smart Link in the content tree and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSmartLinkOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getSmartLinkOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for space
     * Returns the permitted operations on specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space or the space was not found.
     * @param id The ID of the space for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpaceOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSpaceOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for space
     * Returns the permitted operations on specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space or the space was not found.
     * @param id The ID of the space for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getSpaceOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for space
     * Returns the permitted operations on specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space or the space was not found.
     * @param id The ID of the space for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getSpaceOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for space
     * Returns the permitted operations on specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the space or the space was not found.
     * @param id The ID of the space for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpaceOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getSpaceOperationsRequestCreation(id);
    }

    /**
     * Get permitted operations for a whiteboard
     * Returns the permitted operations on specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getWhiteboardOperationsRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getWhiteboardOperations", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/operations", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get permitted operations for a whiteboard
     * Returns the permitted operations on specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard for which operations should be returned.
     * @return PermittedOperationsResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PermittedOperationsResponse getWhiteboardOperations(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardOperationsRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get permitted operations for a whiteboard
     * Returns the permitted operations on specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard for which operations should be returned.
     * @return ResponseEntity&lt;PermittedOperationsResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PermittedOperationsResponse> getWhiteboardOperationsWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<PermittedOperationsResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardOperationsRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get permitted operations for a whiteboard
     * Returns the permitted operations on specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the whiteboard and its corresponding space.
     * <p><b>200</b> - Returned if the requested operations are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard for which operations should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getWhiteboardOperationsWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getWhiteboardOperationsRequestCreation(id);
    }
}
