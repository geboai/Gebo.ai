package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.PostRedactPageRequest;
import ai.gebo.confluence.cloud.client.model.RedactionResponse;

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
public class RedactionsApi {
    private ApiClient apiClient;

    public RedactionsApi() {
        this(new ApiClient());
    }

    public RedactionsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Redact Content in a Confluence Blog Post
     * Redacts sensitive content in a Confluence blog post by replacing specified text ranges with redaction markers.  Each redaction in the response includes a unique UUID for restoration (except code block redactions).  The response metadata items maintain the same order as the input redaction pointers, and completely  overlapping redactions are merged into a single redaction with one UUID.  **Note**: This endpoint requires **Atlassian Guard Premium**. 
     * <p><b>202</b> - Redaction Accepted. The response contains details about the redactions that were applied.
     * <p><b>400</b> - Invalid request. This can be thrown if  - createdAt field is out of date - JSON pointers are invalid
     * @param id The ID of the blog post to redact content from.
     * @param postRedactPageRequest The postRedactPageRequest parameter
     * @return RedactionResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec postRedactBlogRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PostRedactPageRequest postRedactPageRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling postRedactBlog", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<RedactionResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/redact", HttpMethod.POST, pathParams, localVarQueryParams, postRedactPageRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Redact Content in a Confluence Blog Post
     * Redacts sensitive content in a Confluence blog post by replacing specified text ranges with redaction markers.  Each redaction in the response includes a unique UUID for restoration (except code block redactions).  The response metadata items maintain the same order as the input redaction pointers, and completely  overlapping redactions are merged into a single redaction with one UUID.  **Note**: This endpoint requires **Atlassian Guard Premium**. 
     * <p><b>202</b> - Redaction Accepted. The response contains details about the redactions that were applied.
     * <p><b>400</b> - Invalid request. This can be thrown if  - createdAt field is out of date - JSON pointers are invalid
     * @param id The ID of the blog post to redact content from.
     * @param postRedactPageRequest The postRedactPageRequest parameter
     * @return RedactionResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RedactionResponse postRedactBlog(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PostRedactPageRequest postRedactPageRequest) throws RestClientResponseException {
        ParameterizedTypeReference<RedactionResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return postRedactBlogRequestCreation(id, postRedactPageRequest).body(localVarReturnType);
    }

    /**
     * Redact Content in a Confluence Blog Post
     * Redacts sensitive content in a Confluence blog post by replacing specified text ranges with redaction markers.  Each redaction in the response includes a unique UUID for restoration (except code block redactions).  The response metadata items maintain the same order as the input redaction pointers, and completely  overlapping redactions are merged into a single redaction with one UUID.  **Note**: This endpoint requires **Atlassian Guard Premium**. 
     * <p><b>202</b> - Redaction Accepted. The response contains details about the redactions that were applied.
     * <p><b>400</b> - Invalid request. This can be thrown if  - createdAt field is out of date - JSON pointers are invalid
     * @param id The ID of the blog post to redact content from.
     * @param postRedactPageRequest The postRedactPageRequest parameter
     * @return ResponseEntity&lt;RedactionResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RedactionResponse> postRedactBlogWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PostRedactPageRequest postRedactPageRequest) throws RestClientResponseException {
        ParameterizedTypeReference<RedactionResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return postRedactBlogRequestCreation(id, postRedactPageRequest).toEntity(localVarReturnType);
    }

    /**
     * Redact Content in a Confluence Blog Post
     * Redacts sensitive content in a Confluence blog post by replacing specified text ranges with redaction markers.  Each redaction in the response includes a unique UUID for restoration (except code block redactions).  The response metadata items maintain the same order as the input redaction pointers, and completely  overlapping redactions are merged into a single redaction with one UUID.  **Note**: This endpoint requires **Atlassian Guard Premium**. 
     * <p><b>202</b> - Redaction Accepted. The response contains details about the redactions that were applied.
     * <p><b>400</b> - Invalid request. This can be thrown if  - createdAt field is out of date - JSON pointers are invalid
     * @param id The ID of the blog post to redact content from.
     * @param postRedactPageRequest The postRedactPageRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec postRedactBlogWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PostRedactPageRequest postRedactPageRequest) throws RestClientResponseException {
        return postRedactBlogRequestCreation(id, postRedactPageRequest);
    }

    /**
     * Redact Content in a Confluence Page
     * Redacts sensitive content in a Confluence page by replacing specified text ranges with redaction markers.  Each redaction in the response includes a unique UUID for restoration (except code block redactions).  The response metadata items maintain the same order as the input redaction pointers, and completely  overlapping redactions are merged into a single redaction with one UUID.  **Note**: This endpoint requires **Atlassian Guard Premium**. 
     * <p><b>202</b> - Redaction Accepted. The response contains details about the redactions that were applied.
     * <p><b>400</b> - Invalid request. This can be thrown if  - createdAt field is out of date - JSON pointers are invalid
     * @param id The ID of the page to redact content from.
     * @param postRedactPageRequest The postRedactPageRequest parameter
     * @return RedactionResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec postRedactPageRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PostRedactPageRequest postRedactPageRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling postRedactPage", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<RedactionResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/redact", HttpMethod.POST, pathParams, localVarQueryParams, postRedactPageRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Redact Content in a Confluence Page
     * Redacts sensitive content in a Confluence page by replacing specified text ranges with redaction markers.  Each redaction in the response includes a unique UUID for restoration (except code block redactions).  The response metadata items maintain the same order as the input redaction pointers, and completely  overlapping redactions are merged into a single redaction with one UUID.  **Note**: This endpoint requires **Atlassian Guard Premium**. 
     * <p><b>202</b> - Redaction Accepted. The response contains details about the redactions that were applied.
     * <p><b>400</b> - Invalid request. This can be thrown if  - createdAt field is out of date - JSON pointers are invalid
     * @param id The ID of the page to redact content from.
     * @param postRedactPageRequest The postRedactPageRequest parameter
     * @return RedactionResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RedactionResponse postRedactPage(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PostRedactPageRequest postRedactPageRequest) throws RestClientResponseException {
        ParameterizedTypeReference<RedactionResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return postRedactPageRequestCreation(id, postRedactPageRequest).body(localVarReturnType);
    }

    /**
     * Redact Content in a Confluence Page
     * Redacts sensitive content in a Confluence page by replacing specified text ranges with redaction markers.  Each redaction in the response includes a unique UUID for restoration (except code block redactions).  The response metadata items maintain the same order as the input redaction pointers, and completely  overlapping redactions are merged into a single redaction with one UUID.  **Note**: This endpoint requires **Atlassian Guard Premium**. 
     * <p><b>202</b> - Redaction Accepted. The response contains details about the redactions that were applied.
     * <p><b>400</b> - Invalid request. This can be thrown if  - createdAt field is out of date - JSON pointers are invalid
     * @param id The ID of the page to redact content from.
     * @param postRedactPageRequest The postRedactPageRequest parameter
     * @return ResponseEntity&lt;RedactionResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RedactionResponse> postRedactPageWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PostRedactPageRequest postRedactPageRequest) throws RestClientResponseException {
        ParameterizedTypeReference<RedactionResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return postRedactPageRequestCreation(id, postRedactPageRequest).toEntity(localVarReturnType);
    }

    /**
     * Redact Content in a Confluence Page
     * Redacts sensitive content in a Confluence page by replacing specified text ranges with redaction markers.  Each redaction in the response includes a unique UUID for restoration (except code block redactions).  The response metadata items maintain the same order as the input redaction pointers, and completely  overlapping redactions are merged into a single redaction with one UUID.  **Note**: This endpoint requires **Atlassian Guard Premium**. 
     * <p><b>202</b> - Redaction Accepted. The response contains details about the redactions that were applied.
     * <p><b>400</b> - Invalid request. This can be thrown if  - createdAt field is out of date - JSON pointers are invalid
     * @param id The ID of the page to redact content from.
     * @param postRedactPageRequest The postRedactPageRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec postRedactPageWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PostRedactPageRequest postRedactPageRequest) throws RestClientResponseException {
        return postRedactPageRequestCreation(id, postRedactPageRequest);
    }
}
