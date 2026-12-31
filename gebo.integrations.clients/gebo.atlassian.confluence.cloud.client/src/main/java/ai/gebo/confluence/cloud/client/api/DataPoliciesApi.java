package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.DataPolicyMetadata;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultDataPolicySpace;
import ai.gebo.confluence.cloud.client.model.SpaceSortOrder;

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
public class DataPoliciesApi {
    private ApiClient apiClient;

    public DataPoliciesApi() {
        this(new ApiClient());
    }

    public DataPoliciesApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get data policy metadata for the workspace
     * Returns data policy metadata for the workspace.  **[Permissions](#permissions) required:** Only apps can make this request. Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the request is successful.
     * <p><b>400</b> - Returned if the request is not valid.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing.
     * @return DataPolicyMetadata
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDataPolicyMetadataRequestCreation() throws RestClientResponseException {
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<DataPolicyMetadata> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/data-policies/metadata", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get data policy metadata for the workspace
     * Returns data policy metadata for the workspace.  **[Permissions](#permissions) required:** Only apps can make this request. Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the request is successful.
     * <p><b>400</b> - Returned if the request is not valid.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing.
     * @return DataPolicyMetadata
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DataPolicyMetadata getDataPolicyMetadata() throws RestClientResponseException {
        ParameterizedTypeReference<DataPolicyMetadata> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDataPolicyMetadataRequestCreation().body(localVarReturnType);
    }

    /**
     * Get data policy metadata for the workspace
     * Returns data policy metadata for the workspace.  **[Permissions](#permissions) required:** Only apps can make this request. Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the request is successful.
     * <p><b>400</b> - Returned if the request is not valid.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing.
     * @return ResponseEntity&lt;DataPolicyMetadata&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DataPolicyMetadata> getDataPolicyMetadataWithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<DataPolicyMetadata> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDataPolicyMetadataRequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Get data policy metadata for the workspace
     * Returns data policy metadata for the workspace.  **[Permissions](#permissions) required:** Only apps can make this request. Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the request is successful.
     * <p><b>400</b> - Returned if the request is not valid.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDataPolicyMetadataWithResponseSpec() throws RestClientResponseException {
        return getDataPolicyMetadataRequestCreation();
    }

    /**
     * Get spaces with data policies
     * Returns all spaces. The results will be sorted by id ascending. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Only apps can make this request. Permission to access the Confluence site (&#39;Can use&#39; global permission). Only spaces that the app has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested spaces are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param ids Filter the results to spaces based on their IDs. Multiple IDs can be specified as a comma-separated list.
     * @param keys Filter the results to spaces based on their keys. Multiple keys can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of spaces per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultDataPolicySpace
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDataPolicySpacesRequestCreation(@jakarta.annotation.Nullable List<Long> ids, @jakarta.annotation.Nullable List<String> keys, @jakarta.annotation.Nullable SpaceSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "ids", ids));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "keys", keys));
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

        ParameterizedTypeReference<MultiEntityResultDataPolicySpace> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/data-policies/spaces", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get spaces with data policies
     * Returns all spaces. The results will be sorted by id ascending. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Only apps can make this request. Permission to access the Confluence site (&#39;Can use&#39; global permission). Only spaces that the app has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested spaces are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param ids Filter the results to spaces based on their IDs. Multiple IDs can be specified as a comma-separated list.
     * @param keys Filter the results to spaces based on their keys. Multiple keys can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of spaces per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultDataPolicySpace
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultDataPolicySpace getDataPolicySpaces(@jakarta.annotation.Nullable List<Long> ids, @jakarta.annotation.Nullable List<String> keys, @jakarta.annotation.Nullable SpaceSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultDataPolicySpace> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDataPolicySpacesRequestCreation(ids, keys, sort, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get spaces with data policies
     * Returns all spaces. The results will be sorted by id ascending. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Only apps can make this request. Permission to access the Confluence site (&#39;Can use&#39; global permission). Only spaces that the app has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested spaces are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param ids Filter the results to spaces based on their IDs. Multiple IDs can be specified as a comma-separated list.
     * @param keys Filter the results to spaces based on their keys. Multiple keys can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of spaces per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultDataPolicySpace&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultDataPolicySpace> getDataPolicySpacesWithHttpInfo(@jakarta.annotation.Nullable List<Long> ids, @jakarta.annotation.Nullable List<String> keys, @jakarta.annotation.Nullable SpaceSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultDataPolicySpace> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDataPolicySpacesRequestCreation(ids, keys, sort, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get spaces with data policies
     * Returns all spaces. The results will be sorted by id ascending. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Only apps can make this request. Permission to access the Confluence site (&#39;Can use&#39; global permission). Only spaces that the app has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested spaces are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param ids Filter the results to spaces based on their IDs. Multiple IDs can be specified as a comma-separated list.
     * @param keys Filter the results to spaces based on their keys. Multiple keys can be specified as a comma-separated list.
     * @param sort Used to sort the result by a particular field.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of spaces per result to return. If more results exist, use the &#x60;Link&#x60; response header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDataPolicySpacesWithResponseSpec(@jakarta.annotation.Nullable List<Long> ids, @jakarta.annotation.Nullable List<String> keys, @jakarta.annotation.Nullable SpaceSortOrder sort, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getDataPolicySpacesRequestCreation(ids, keys, sort, cursor, limit);
    }
}
