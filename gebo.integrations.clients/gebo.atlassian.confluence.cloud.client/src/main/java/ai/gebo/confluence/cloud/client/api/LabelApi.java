package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.LabelSortOrder;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultLabel;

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
public class LabelApi {
    private ApiClient apiClient;

    public LabelApi() {
        this(new ApiClient());
    }

    public LabelApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get labels for attachment
     * Returns the labels of specific attachment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the attachment and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested attachment or the attachment was not found.
     * @param id The ID of the attachment for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAttachmentLabelsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getAttachmentLabels", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "prefix", prefix));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/attachments/{id}/labels", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get labels for attachment
     * Returns the labels of specific attachment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the attachment and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested attachment or the attachment was not found.
     * @param id The ID of the attachment for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultLabel getAttachmentLabels(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentLabelsRequestCreation(id, prefix, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get labels for attachment
     * Returns the labels of specific attachment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the attachment and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested attachment or the attachment was not found.
     * @param id The ID of the attachment for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultLabel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultLabel> getAttachmentLabelsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAttachmentLabelsRequestCreation(id, prefix, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get labels for attachment
     * Returns the labels of specific attachment. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the parent content of the attachment and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the parent content of the requested attachment or the attachment was not found.
     * @param id The ID of the attachment for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAttachmentLabelsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getAttachmentLabelsRequestCreation(id, prefix, sort, cursor, limit);
    }

    /**
     * Get labels for blog post
     * Returns the labels of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostLabelsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostLabels", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "prefix", prefix));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/labels", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get labels for blog post
     * Returns the labels of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultLabel getBlogPostLabels(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostLabelsRequestCreation(id, prefix, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get labels for blog post
     * Returns the labels of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultLabel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultLabel> getBlogPostLabelsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostLabelsRequestCreation(id, prefix, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get labels for blog post
     * Returns the labels of specific blog post. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the blog post and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested blog post or the blog post was not found.
     * @param id The ID of the blog post for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostLabelsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getBlogPostLabelsRequestCreation(id, prefix, sort, cursor, limit);
    }

    /**
     * Get labels for custom content
     * Returns the labels for a specific piece of custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the custom content for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getCustomContentLabelsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getCustomContentLabels", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "prefix", prefix));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/custom-content/{id}/labels", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get labels for custom content
     * Returns the labels for a specific piece of custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the custom content for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultLabel getCustomContentLabels(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentLabelsRequestCreation(id, prefix, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get labels for custom content
     * Returns the labels for a specific piece of custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the custom content for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultLabel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultLabel> getCustomContentLabelsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getCustomContentLabelsRequestCreation(id, prefix, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get labels for custom content
     * Returns the labels for a specific piece of custom content. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the custom content and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the custom content for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getCustomContentLabelsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getCustomContentLabelsRequestCreation(id, prefix, sort, cursor, limit);
    }

    /**
     * Get labels
     * Returns all labels. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param labelId Filters on label ID. Multiple IDs can be specified as a comma-separated list.
     * @param prefix Filters on label prefix. Multiple IDs can be specified as a comma-separated list.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param sort Used to sort the result by a particular field.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getLabelsRequestCreation(@jakarta.annotation.Nullable List<Long> labelId, @jakarta.annotation.Nullable List<String> prefix, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "label-id", labelId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "prefix", prefix));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/labels", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get labels
     * Returns all labels. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param labelId Filters on label ID. Multiple IDs can be specified as a comma-separated list.
     * @param prefix Filters on label prefix. Multiple IDs can be specified as a comma-separated list.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param sort Used to sort the result by a particular field.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultLabel getLabels(@jakarta.annotation.Nullable List<Long> labelId, @jakarta.annotation.Nullable List<String> prefix, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getLabelsRequestCreation(labelId, prefix, cursor, sort, limit).body(localVarReturnType);
    }

    /**
     * Get labels
     * Returns all labels. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param labelId Filters on label ID. Multiple IDs can be specified as a comma-separated list.
     * @param prefix Filters on label prefix. Multiple IDs can be specified as a comma-separated list.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param sort Used to sort the result by a particular field.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultLabel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultLabel> getLabelsWithHttpInfo(@jakarta.annotation.Nullable List<Long> labelId, @jakarta.annotation.Nullable List<String> prefix, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getLabelsRequestCreation(labelId, prefix, cursor, sort, limit).toEntity(localVarReturnType);
    }

    /**
     * Get labels
     * Returns all labels. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param labelId Filters on label ID. Multiple IDs can be specified as a comma-separated list.
     * @param prefix Filters on label prefix. Multiple IDs can be specified as a comma-separated list.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param sort Used to sort the result by a particular field.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getLabelsWithResponseSpec(@jakarta.annotation.Nullable List<Long> labelId, @jakarta.annotation.Nullable List<String> prefix, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getLabelsRequestCreation(labelId, prefix, cursor, sort, limit);
    }

    /**
     * Get labels for page
     * Returns the labels of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageLabelsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageLabels", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "prefix", prefix));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/labels", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get labels for page
     * Returns the labels of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultLabel getPageLabels(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageLabelsRequestCreation(id, prefix, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get labels for page
     * Returns the labels of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultLabel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultLabel> getPageLabelsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageLabelsRequestCreation(id, prefix, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get labels for page
     * Returns the labels of specific page. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the content of the page and its corresponding space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested page or the page was not found.
     * @param id The ID of the page for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageLabelsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPageLabelsRequestCreation(id, prefix, sort, cursor, limit);
    }

    /**
     * Get labels for space content
     * Returns the labels of space content (pages, blogposts etc). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpaceContentLabelsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSpaceContentLabels", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "prefix", prefix));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/content/labels", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get labels for space content
     * Returns the labels of space content (pages, blogposts etc). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultLabel getSpaceContentLabels(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceContentLabelsRequestCreation(id, prefix, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get labels for space content
     * Returns the labels of space content (pages, blogposts etc). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultLabel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultLabel> getSpaceContentLabelsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceContentLabelsRequestCreation(id, prefix, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get labels for space content
     * Returns the labels of space content (pages, blogposts etc). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpaceContentLabelsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSpaceContentLabelsRequestCreation(id, prefix, sort, cursor, limit);
    }

    /**
     * Get labels for space
     * Returns the labels of specific space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpaceLabelsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSpaceLabels", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "prefix", prefix));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/labels", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get labels for space
     * Returns the labels of specific space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultLabel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultLabel getSpaceLabels(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceLabelsRequestCreation(id, prefix, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get labels for space
     * Returns the labels of specific space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultLabel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultLabel> getSpaceLabelsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultLabel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceLabelsRequestCreation(id, prefix, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get labels for space
     * Returns the labels of specific space. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the space. Only labels that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested labels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested space or the space was not found.
     * @param id The ID of the space for which labels should be returned.
     * @param prefix Filter the results to labels based on their prefix.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of labels per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpaceLabelsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String prefix, @jakarta.annotation.Nullable List<LabelSortOrder> sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSpaceLabelsRequestCreation(id, prefix, sort, cursor, limit);
    }
}
