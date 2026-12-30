package ai.gebo.mcp.registry.client.api;

import ai.gebo.mcp.registry.client.invoker.ApiClient;

import ai.gebo.mcp.registry.client.model.ErrorModel;
import ai.gebo.mcp.registry.client.model.HealthBody;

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
public class HealthApi {
    private ApiClient apiClient;

    public HealthApi() {
        this(new ApiClient());
    }

    public HealthApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Health check
     * Check the health status of the API
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return HealthBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getHealthV0RequestCreation() throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<HealthBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/health", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Health check
     * Check the health status of the API
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return HealthBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public HealthBody getHealthV0() throws RestClientResponseException {
        ParameterizedTypeReference<HealthBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getHealthV0RequestCreation().body(localVarReturnType);
    }

    /**
     * Health check
     * Check the health status of the API
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseEntity&lt;HealthBody&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<HealthBody> getHealthV0WithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<HealthBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getHealthV0RequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Health check
     * Check the health status of the API
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getHealthV0WithResponseSpec() throws RestClientResponseException {
        return getHealthV0RequestCreation();
    }

    /**
     * Health check
     * Check the health status of the API
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return HealthBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getHealthV01RequestCreation() throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<HealthBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/health", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Health check
     * Check the health status of the API
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return HealthBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public HealthBody getHealthV01() throws RestClientResponseException {
        ParameterizedTypeReference<HealthBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getHealthV01RequestCreation().body(localVarReturnType);
    }

    /**
     * Health check
     * Check the health status of the API
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseEntity&lt;HealthBody&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<HealthBody> getHealthV01WithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<HealthBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getHealthV01RequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Health check
     * Check the health status of the API
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getHealthV01WithResponseSpec() throws RestClientResponseException {
        return getHealthV01RequestCreation();
    }
}
