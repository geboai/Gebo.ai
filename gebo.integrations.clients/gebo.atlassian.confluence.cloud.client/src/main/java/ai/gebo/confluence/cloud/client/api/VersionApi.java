package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CustomContentBodyRepresentation;
import ai.gebo.confluence.cloud.client.model.DetailedVersion;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultVersion;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultVersion1;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultVersion2;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultVersion3;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultVersion4;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentation;
import ai.gebo.confluence.cloud.client.model.VersionSortOrder;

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
public class VersionApi {
    private ApiClient apiClient;

    public VersionApi() {
        this(new ApiClient());
    }

    public VersionApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get version details for attachment version
     * Retrieves version details for the specified attachment and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment, the attachment was not found, or the version number does not exist.
     * @param attachmentId The ID of the attachment for which version details should be returned.
     * @param versionNumber The version number of the attachment to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentVersionDetailsRequestCreation(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        // verify the required parameter 'attachmentId' is set
        if (attachmentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'attachmentId' when calling getAttachmentVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'versionNumber' is set
        if (versionNumber == null) {
            throw new RestClientResponseException("Missing the required parameter 'versionNumber' when calling getAttachmentVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("attachment-id", attachmentId);
        pathParams.put("version-number", versionNumber);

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

        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{attachment-id}/versions/{version-number}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get version details for attachment version
     * Retrieves version details for the specified attachment and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment, the attachment was not found, or the version number does not exist.
     * @param attachmentId The ID of the attachment for which version details should be returned.
     * @param versionNumber The version number of the attachment to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DetailedVersion getAttachmentVersionDetails(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentVersionDetailsRequestCreation(attachmentId, versionNumber).body(localVarReturnType);
    }

    /**
     * Get version details for attachment version
     * Retrieves version details for the specified attachment and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment, the attachment was not found, or the version number does not exist.
     * @param attachmentId The ID of the attachment for which version details should be returned.
     * @param versionNumber The version number of the attachment to be returned.
     * @return ResponseEntity&lt;DetailedVersion&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DetailedVersion> getAttachmentVersionDetailsWithHttpInfo(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentVersionDetailsRequestCreation(attachmentId, versionNumber).toEntity(localVarReturnType);
    }

    /**
     * Get version details for attachment version
     * Retrieves version details for the specified attachment and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified attachment, the attachment was not found, or the version number does not exist.
     * @param attachmentId The ID of the attachment for which version details should be returned.
     * @param versionNumber The version number of the attachment to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentVersionDetailsWithResponseSpec(@jakarta.annotation.Nonnull String attachmentId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        return getAttachmentVersionDetailsRequestCreation(attachmentId, versionNumber);
    }

    /**
     * Get attachment versions
     * Returns the versions of specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the attachment to be queried for its versions. If you don&#39;t know the attachment ID, use Get attachments and filter the results.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentVersionsRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getAttachmentVersions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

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

        ParameterizedTypeReference<MultiEntityResultVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{id}/versions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get attachment versions
     * Returns the versions of specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the attachment to be queried for its versions. If you don&#39;t know the attachment ID, use Get attachments and filter the results.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultVersion getAttachmentVersions(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentVersionsRequestCreation(id, cursor, limit, sort).body(localVarReturnType);
    }

    /**
     * Get attachment versions
     * Returns the versions of specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the attachment to be queried for its versions. If you don&#39;t know the attachment ID, use Get attachments and filter the results.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseEntity&lt;MultiEntityResultVersion&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultVersion> getAttachmentVersionsWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentVersionsRequestCreation(id, cursor, limit, sort).toEntity(localVarReturnType);
    }

    /**
     * Get attachment versions
     * Returns the versions of specific attachment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the attachment and its corresponding space.
     * <p><b>200</b> - Returned if the requested attachment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the attachment to be queried for its versions. If you don&#39;t know the attachment ID, use Get attachments and filter the results.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentVersionsWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        return getAttachmentVersionsRequestCreation(id, cursor, limit, sort);
    }

    /**
     * Get version details for blog post version
     * Retrieves version details for the specified blog post and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post, the blog post was not found, or the version number does not exist.
     * @param blogpostId The ID of the blog post for which version details should be returned.
     * @param versionNumber The version number of the blog post to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostVersionDetailsRequestCreation(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        // verify the required parameter 'blogpostId' is set
        if (blogpostId == null) {
            throw new RestClientResponseException("Missing the required parameter 'blogpostId' when calling getBlogPostVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'versionNumber' is set
        if (versionNumber == null) {
            throw new RestClientResponseException("Missing the required parameter 'versionNumber' when calling getBlogPostVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("blogpost-id", blogpostId);
        pathParams.put("version-number", versionNumber);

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

        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{blogpost-id}/versions/{version-number}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get version details for blog post version
     * Retrieves version details for the specified blog post and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post, the blog post was not found, or the version number does not exist.
     * @param blogpostId The ID of the blog post for which version details should be returned.
     * @param versionNumber The version number of the blog post to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DetailedVersion getBlogPostVersionDetails(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostVersionDetailsRequestCreation(blogpostId, versionNumber).body(localVarReturnType);
    }

    /**
     * Get version details for blog post version
     * Retrieves version details for the specified blog post and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post, the blog post was not found, or the version number does not exist.
     * @param blogpostId The ID of the blog post for which version details should be returned.
     * @param versionNumber The version number of the blog post to be returned.
     * @return ResponseEntity&lt;DetailedVersion&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DetailedVersion> getBlogPostVersionDetailsWithHttpInfo(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostVersionDetailsRequestCreation(blogpostId, versionNumber).toEntity(localVarReturnType);
    }

    /**
     * Get version details for blog post version
     * Retrieves version details for the specified blog post and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified blog post, the blog post was not found, or the version number does not exist.
     * @param blogpostId The ID of the blog post for which version details should be returned.
     * @param versionNumber The version number of the blog post to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostVersionDetailsWithResponseSpec(@jakarta.annotation.Nonnull Long blogpostId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        return getBlogPostVersionDetailsRequestCreation(blogpostId, versionNumber);
    }

    /**
     * Get blog post versions
     * Returns the versions of specific blog post.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog post versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the blog post to be queried for its versions. If you don&#39;t know the blog post ID, use Get blog posts and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion1
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostVersionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostVersions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<MultiEntityResultVersion1> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/versions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get blog post versions
     * Returns the versions of specific blog post.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog post versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the blog post to be queried for its versions. If you don&#39;t know the blog post ID, use Get blog posts and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion1
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultVersion1 getBlogPostVersions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion1> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostVersionsRequestCreation(id, bodyFormat, cursor, limit, sort).body(localVarReturnType);
    }

    /**
     * Get blog post versions
     * Returns the versions of specific blog post.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog post versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the blog post to be queried for its versions. If you don&#39;t know the blog post ID, use Get blog posts and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseEntity&lt;MultiEntityResultVersion1&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultVersion1> getBlogPostVersionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion1> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostVersionsRequestCreation(id, bodyFormat, cursor, limit, sort).toEntity(localVarReturnType);
    }

    /**
     * Get blog post versions
     * Returns the versions of specific blog post.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested blog post versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the blog post to be queried for its versions. If you don&#39;t know the blog post ID, use Get blog posts and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostVersionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        return getBlogPostVersionsRequestCreation(id, bodyFormat, cursor, limit, sort);
    }

    /**
     * Get version details for custom content version
     * Retrieves version details for the specified custom content and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content, the custom content was not found, or the version number does not exist.
     * @param customContentId The ID of the custom content for which version details should be returned.
     * @param versionNumber The version number of the custom content to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentVersionDetailsRequestCreation(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        // verify the required parameter 'customContentId' is set
        if (customContentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'customContentId' when calling getCustomContentVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'versionNumber' is set
        if (versionNumber == null) {
            throw new RestClientResponseException("Missing the required parameter 'versionNumber' when calling getCustomContentVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("custom-content-id", customContentId);
        pathParams.put("version-number", versionNumber);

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

        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{custom-content-id}/versions/{version-number}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get version details for custom content version
     * Retrieves version details for the specified custom content and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content, the custom content was not found, or the version number does not exist.
     * @param customContentId The ID of the custom content for which version details should be returned.
     * @param versionNumber The version number of the custom content to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DetailedVersion getCustomContentVersionDetails(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentVersionDetailsRequestCreation(customContentId, versionNumber).body(localVarReturnType);
    }

    /**
     * Get version details for custom content version
     * Retrieves version details for the specified custom content and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content, the custom content was not found, or the version number does not exist.
     * @param customContentId The ID of the custom content for which version details should be returned.
     * @param versionNumber The version number of the custom content to be returned.
     * @return ResponseEntity&lt;DetailedVersion&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DetailedVersion> getCustomContentVersionDetailsWithHttpInfo(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentVersionDetailsRequestCreation(customContentId, versionNumber).toEntity(localVarReturnType);
    }

    /**
     * Get version details for custom content version
     * Retrieves version details for the specified custom content and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified custom content, the custom content was not found, or the version number does not exist.
     * @param customContentId The ID of the custom content for which version details should be returned.
     * @param versionNumber The version number of the custom content to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentVersionDetailsWithResponseSpec(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        return getCustomContentVersionDetailsRequestCreation(customContentId, versionNumber);
    }

    /**
     * Get custom content versions
     * Returns the versions of specific custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding page and space.
     * <p><b>200</b> - Returned if the requested custom content versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param customContentId The ID of the custom content to be queried for its versions. If you don&#39;t know the custom content ID, use Get custom-content by type and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion3
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentVersionsRequestCreation(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        // verify the required parameter 'customContentId' is set
        if (customContentId == null) {
            throw new RestClientResponseException("Missing the required parameter 'customContentId' when calling getCustomContentVersions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("custom-content-id", customContentId);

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

        ParameterizedTypeReference<MultiEntityResultVersion3> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{custom-content-id}/versions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get custom content versions
     * Returns the versions of specific custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding page and space.
     * <p><b>200</b> - Returned if the requested custom content versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param customContentId The ID of the custom content to be queried for its versions. If you don&#39;t know the custom content ID, use Get custom-content by type and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion3
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultVersion3 getCustomContentVersions(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion3> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentVersionsRequestCreation(customContentId, bodyFormat, cursor, limit, sort).body(localVarReturnType);
    }

    /**
     * Get custom content versions
     * Returns the versions of specific custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding page and space.
     * <p><b>200</b> - Returned if the requested custom content versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param customContentId The ID of the custom content to be queried for its versions. If you don&#39;t know the custom content ID, use Get custom-content by type and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseEntity&lt;MultiEntityResultVersion3&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultVersion3> getCustomContentVersionsWithHttpInfo(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion3> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentVersionsRequestCreation(customContentId, bodyFormat, cursor, limit, sort).toEntity(localVarReturnType);
    }

    /**
     * Get custom content versions
     * Returns the versions of specific custom content.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding page and space.
     * <p><b>200</b> - Returned if the requested custom content versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested custom content or the custom content was not found.
     * @param customContentId The ID of the custom content to be queried for its versions. If you don&#39;t know the custom content ID, use Get custom-content by type and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.  Note: If the custom content body type is &#x60;storage&#x60;, the &#x60;storage&#x60; and &#x60;atlas_doc_format&#x60; body formats are able to be returned. If the custom content body type is &#x60;raw&#x60;, only the &#x60;raw&#x60; body format is able to be returned.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentVersionsWithResponseSpec(@jakarta.annotation.Nonnull Long customContentId, @jakarta.annotation.Nullable CustomContentBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        return getCustomContentVersionsRequestCreation(customContentId, bodyFormat, cursor, limit, sort);
    }

    /**
     * Get version details for footer comment version
     * Retrieves version details for the specified footer comment version.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the footer comment was not found, or the version number does not exist.
     * @param id The ID of the footer comment for which version details should be returned.
     * @param versionNumber The version number of the footer comment to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFooterCommentVersionDetailsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFooterCommentVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'versionNumber' is set
        if (versionNumber == null) {
            throw new RestClientResponseException("Missing the required parameter 'versionNumber' when calling getFooterCommentVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);
        pathParams.put("version-number", versionNumber);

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

        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/footer-comments/{id}/versions/{version-number}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get version details for footer comment version
     * Retrieves version details for the specified footer comment version.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the footer comment was not found, or the version number does not exist.
     * @param id The ID of the footer comment for which version details should be returned.
     * @param versionNumber The version number of the footer comment to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DetailedVersion getFooterCommentVersionDetails(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentVersionDetailsRequestCreation(id, versionNumber).body(localVarReturnType);
    }

    /**
     * Get version details for footer comment version
     * Retrieves version details for the specified footer comment version.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the footer comment was not found, or the version number does not exist.
     * @param id The ID of the footer comment for which version details should be returned.
     * @param versionNumber The version number of the footer comment to be returned.
     * @return ResponseEntity&lt;DetailedVersion&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DetailedVersion> getFooterCommentVersionDetailsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentVersionDetailsRequestCreation(id, versionNumber).toEntity(localVarReturnType);
    }

    /**
     * Get version details for footer comment version
     * Retrieves version details for the specified footer comment version.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the footer comment was not found, or the version number does not exist.
     * @param id The ID of the footer comment for which version details should be returned.
     * @param versionNumber The version number of the footer comment to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFooterCommentVersionDetailsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        return getFooterCommentVersionDetailsRequestCreation(id, versionNumber);
    }

    /**
     * Get footer comment versions
     * Retrieves the versions of the specified footer comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the footer comment was not found, or the version number does not exist.
     * @param id The ID of the footer comment for which versions should be returned
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion4
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFooterCommentVersionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFooterCommentVersions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<MultiEntityResultVersion4> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/footer-comments/{id}/versions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get footer comment versions
     * Retrieves the versions of the specified footer comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the footer comment was not found, or the version number does not exist.
     * @param id The ID of the footer comment for which versions should be returned
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion4
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultVersion4 getFooterCommentVersions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion4> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentVersionsRequestCreation(id, bodyFormat, cursor, limit, sort).body(localVarReturnType);
    }

    /**
     * Get footer comment versions
     * Retrieves the versions of the specified footer comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the footer comment was not found, or the version number does not exist.
     * @param id The ID of the footer comment for which versions should be returned
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseEntity&lt;MultiEntityResultVersion4&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultVersion4> getFooterCommentVersionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion4> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFooterCommentVersionsRequestCreation(id, bodyFormat, cursor, limit, sort).toEntity(localVarReturnType);
    }

    /**
     * Get footer comment versions
     * Retrieves the versions of the specified footer comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested footer comment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the footer comment was not found, or the version number does not exist.
     * @param id The ID of the footer comment for which versions should be returned
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFooterCommentVersionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        return getFooterCommentVersionsRequestCreation(id, bodyFormat, cursor, limit, sort);
    }

    /**
     * Get version details for inline comment version
     * Retrieves version details for the specified inline comment version.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the inline comment was not found, or the version number does not exist.
     * @param id The ID of the inline comment for which version details should be returned.
     * @param versionNumber The version number of the inline comment to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getInlineCommentVersionDetailsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getInlineCommentVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'versionNumber' is set
        if (versionNumber == null) {
            throw new RestClientResponseException("Missing the required parameter 'versionNumber' when calling getInlineCommentVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);
        pathParams.put("version-number", versionNumber);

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

        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/inline-comments/{id}/versions/{version-number}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get version details for inline comment version
     * Retrieves version details for the specified inline comment version.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the inline comment was not found, or the version number does not exist.
     * @param id The ID of the inline comment for which version details should be returned.
     * @param versionNumber The version number of the inline comment to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DetailedVersion getInlineCommentVersionDetails(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentVersionDetailsRequestCreation(id, versionNumber).body(localVarReturnType);
    }

    /**
     * Get version details for inline comment version
     * Retrieves version details for the specified inline comment version.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the inline comment was not found, or the version number does not exist.
     * @param id The ID of the inline comment for which version details should be returned.
     * @param versionNumber The version number of the inline comment to be returned.
     * @return ResponseEntity&lt;DetailedVersion&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DetailedVersion> getInlineCommentVersionDetailsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentVersionDetailsRequestCreation(id, versionNumber).toEntity(localVarReturnType);
    }

    /**
     * Get version details for inline comment version
     * Retrieves version details for the specified inline comment version.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the inline comment was not found, or the version number does not exist.
     * @param id The ID of the inline comment for which version details should be returned.
     * @param versionNumber The version number of the inline comment to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getInlineCommentVersionDetailsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        return getInlineCommentVersionDetailsRequestCreation(id, versionNumber);
    }

    /**
     * Get inline comment versions
     * Retrieves the versions of the specified inline comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the inline comment was not found, or the version number does not exist.
     * @param id The ID of the inline comment for which versions should be returned
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion4
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getInlineCommentVersionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getInlineCommentVersions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<MultiEntityResultVersion4> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/inline-comments/{id}/versions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get inline comment versions
     * Retrieves the versions of the specified inline comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the inline comment was not found, or the version number does not exist.
     * @param id The ID of the inline comment for which versions should be returned
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion4
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultVersion4 getInlineCommentVersions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion4> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentVersionsRequestCreation(id, bodyFormat, cursor, limit, sort).body(localVarReturnType);
    }

    /**
     * Get inline comment versions
     * Retrieves the versions of the specified inline comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the inline comment was not found, or the version number does not exist.
     * @param id The ID of the inline comment for which versions should be returned
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseEntity&lt;MultiEntityResultVersion4&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultVersion4> getInlineCommentVersionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion4> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getInlineCommentVersionsRequestCreation(id, bodyFormat, cursor, limit, sort).toEntity(localVarReturnType);
    }

    /**
     * Get inline comment versions
     * Retrieves the versions of the specified inline comment.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested inline comment versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or blog post, the inline comment was not found, or the version number does not exist.
     * @param id The ID of the inline comment for which versions should be returned
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getInlineCommentVersionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        return getInlineCommentVersionsRequestCreation(id, bodyFormat, cursor, limit, sort);
    }

    /**
     * Get version details for page version
     * Retrieves version details for the specified page and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page, the page was not found, or the version number does not exist.
     * @param pageId The ID of the page for which version details should be returned.
     * @param versionNumber The version number of the page to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageVersionDetailsRequestCreation(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        // verify the required parameter 'pageId' is set
        if (pageId == null) {
            throw new RestClientResponseException("Missing the required parameter 'pageId' when calling getPageVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'versionNumber' is set
        if (versionNumber == null) {
            throw new RestClientResponseException("Missing the required parameter 'versionNumber' when calling getPageVersionDetails", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("page-id", pageId);
        pathParams.put("version-number", versionNumber);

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

        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{page-id}/versions/{version-number}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get version details for page version
     * Retrieves version details for the specified page and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page, the page was not found, or the version number does not exist.
     * @param pageId The ID of the page for which version details should be returned.
     * @param versionNumber The version number of the page to be returned.
     * @return DetailedVersion
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DetailedVersion getPageVersionDetails(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageVersionDetailsRequestCreation(pageId, versionNumber).body(localVarReturnType);
    }

    /**
     * Get version details for page version
     * Retrieves version details for the specified page and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page, the page was not found, or the version number does not exist.
     * @param pageId The ID of the page for which version details should be returned.
     * @param versionNumber The version number of the page to be returned.
     * @return ResponseEntity&lt;DetailedVersion&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DetailedVersion> getPageVersionDetailsWithHttpInfo(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        ParameterizedTypeReference<DetailedVersion> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageVersionDetailsRequestCreation(pageId, versionNumber).toEntity(localVarReturnType);
    }

    /**
     * Get version details for page version
     * Retrieves version details for the specified page and version number.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page.
     * <p><b>200</b> - Returned if the requested version details are successfully retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page, the page was not found, or the version number does not exist.
     * @param pageId The ID of the page for which version details should be returned.
     * @param versionNumber The version number of the page to be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageVersionDetailsWithResponseSpec(@jakarta.annotation.Nonnull Long pageId, @jakarta.annotation.Nonnull Long versionNumber) throws RestClientResponseException {
        return getPageVersionDetailsRequestCreation(pageId, versionNumber);
    }

    /**
     * Get page versions
     * Returns the versions of specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested page versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page to be queried for its versions. If you don&#39;t know the page ID, use Get pages and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion2
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageVersionsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageVersions", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<MultiEntityResultVersion2> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/versions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get page versions
     * Returns the versions of specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested page versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page to be queried for its versions. If you don&#39;t know the page ID, use Get pages and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return MultiEntityResultVersion2
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultVersion2 getPageVersions(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion2> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageVersionsRequestCreation(id, bodyFormat, cursor, limit, sort).body(localVarReturnType);
    }

    /**
     * Get page versions
     * Returns the versions of specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested page versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page to be queried for its versions. If you don&#39;t know the page ID, use Get pages and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseEntity&lt;MultiEntityResultVersion2&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultVersion2> getPageVersionsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultVersion2> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageVersionsRequestCreation(id, bodyFormat, cursor, limit, sort).toEntity(localVarReturnType);
    }

    /**
     * Get page versions
     * Returns the versions of specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the page and its corresponding space.
     * <p><b>200</b> - Returned if the requested page versions are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page to be queried for its versions. If you don&#39;t know the page ID, use Get pages and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of versions per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @param sort Used to sort the result by a particular field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageVersionsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable VersionSortOrder sort) throws RestClientResponseException {
        return getPageVersionsRequestCreation(id, bodyFormat, cursor, limit, sort);
    }
}
