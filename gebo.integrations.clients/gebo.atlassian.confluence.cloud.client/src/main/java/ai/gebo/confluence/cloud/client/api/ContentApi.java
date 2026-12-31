package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.ContentIdToContentTypeResponse;
import ai.gebo.confluence.cloud.client.model.ConvertContentIdsToContentTypesRequest;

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
public class ContentApi {
    private ApiClient apiClient;

    public ContentApi() {
        this(new ApiClient());
    }

    public ContentApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Convert content ids to content types
     * Converts a list of content ids into their associated content types. This is useful for users migrating from v1 to v2 who may have stored just content ids without their associated type. This will return types as they should be used in v2. Notably, this will return &#x60;inline-comment&#x60; for inline comments and &#x60;footer-comment&#x60; for footer comments, which is distinct from them both being represented by &#x60;comment&#x60; in v1.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the requested content. Any content that the user does not have permission to view or does not exist will map to &#x60;null&#x60; in the response.
     * <p><b>200</b> - Returned if the requested content ids are successfully converted to their content types
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param convertContentIdsToContentTypesRequest The convertContentIdsToContentTypesRequest parameter
     * @return ContentIdToContentTypeResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec convertContentIdsToContentTypesRequestCreation(@jakarta.annotation.Nonnull ConvertContentIdsToContentTypesRequest convertContentIdsToContentTypesRequest) throws RestClientResponseException {
        // verify the required parameter 'convertContentIdsToContentTypesRequest' is set
        if (convertContentIdsToContentTypesRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'convertContentIdsToContentTypesRequest' when calling convertContentIdsToContentTypes", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<ContentIdToContentTypeResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/content/convert-ids-to-types", HttpMethod.POST, pathParams, localVarQueryParams, convertContentIdsToContentTypesRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Convert content ids to content types
     * Converts a list of content ids into their associated content types. This is useful for users migrating from v1 to v2 who may have stored just content ids without their associated type. This will return types as they should be used in v2. Notably, this will return &#x60;inline-comment&#x60; for inline comments and &#x60;footer-comment&#x60; for footer comments, which is distinct from them both being represented by &#x60;comment&#x60; in v1.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the requested content. Any content that the user does not have permission to view or does not exist will map to &#x60;null&#x60; in the response.
     * <p><b>200</b> - Returned if the requested content ids are successfully converted to their content types
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param convertContentIdsToContentTypesRequest The convertContentIdsToContentTypesRequest parameter
     * @return ContentIdToContentTypeResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ContentIdToContentTypeResponse convertContentIdsToContentTypes(@jakarta.annotation.Nonnull ConvertContentIdsToContentTypesRequest convertContentIdsToContentTypesRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentIdToContentTypeResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return convertContentIdsToContentTypesRequestCreation(convertContentIdsToContentTypesRequest).body(localVarReturnType);
    }

    /**
     * Convert content ids to content types
     * Converts a list of content ids into their associated content types. This is useful for users migrating from v1 to v2 who may have stored just content ids without their associated type. This will return types as they should be used in v2. Notably, this will return &#x60;inline-comment&#x60; for inline comments and &#x60;footer-comment&#x60; for footer comments, which is distinct from them both being represented by &#x60;comment&#x60; in v1.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the requested content. Any content that the user does not have permission to view or does not exist will map to &#x60;null&#x60; in the response.
     * <p><b>200</b> - Returned if the requested content ids are successfully converted to their content types
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param convertContentIdsToContentTypesRequest The convertContentIdsToContentTypesRequest parameter
     * @return ResponseEntity&lt;ContentIdToContentTypeResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentIdToContentTypeResponse> convertContentIdsToContentTypesWithHttpInfo(@jakarta.annotation.Nonnull ConvertContentIdsToContentTypesRequest convertContentIdsToContentTypesRequest) throws RestClientResponseException {
        ParameterizedTypeReference<ContentIdToContentTypeResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return convertContentIdsToContentTypesRequestCreation(convertContentIdsToContentTypesRequest).toEntity(localVarReturnType);
    }

    /**
     * Convert content ids to content types
     * Converts a list of content ids into their associated content types. This is useful for users migrating from v1 to v2 who may have stored just content ids without their associated type. This will return types as they should be used in v2. Notably, this will return &#x60;inline-comment&#x60; for inline comments and &#x60;footer-comment&#x60; for footer comments, which is distinct from them both being represented by &#x60;comment&#x60; in v1.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the requested content. Any content that the user does not have permission to view or does not exist will map to &#x60;null&#x60; in the response.
     * <p><b>200</b> - Returned if the requested content ids are successfully converted to their content types
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param convertContentIdsToContentTypesRequest The convertContentIdsToContentTypesRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec convertContentIdsToContentTypesWithResponseSpec(@jakarta.annotation.Nonnull ConvertContentIdsToContentTypesRequest convertContentIdsToContentTypesRequest) throws RestClientResponseException {
        return convertContentIdsToContentTypesRequestCreation(convertContentIdsToContentTypesRequest);
    }
}
