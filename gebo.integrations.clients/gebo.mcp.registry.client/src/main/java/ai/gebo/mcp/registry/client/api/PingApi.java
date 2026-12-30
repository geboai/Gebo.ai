package ai.gebo.mcp.registry.client.api;

import ai.gebo.mcp.registry.client.invoker.ApiClient;

import ai.gebo.mcp.registry.client.model.ErrorModel;
import ai.gebo.mcp.registry.client.model.PingBody;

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
public class PingApi {
    private ApiClient apiClient;

    public PingApi() {
        this(new ApiClient());
    }

    public PingApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Ping
     * Simple ping endpoint
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return PingBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec pingV0RequestCreation() throws RestClientResponseException {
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

        ParameterizedTypeReference<PingBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/ping", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Ping
     * Simple ping endpoint
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return PingBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PingBody pingV0() throws RestClientResponseException {
        ParameterizedTypeReference<PingBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return pingV0RequestCreation().body(localVarReturnType);
    }

    /**
     * Ping
     * Simple ping endpoint
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseEntity&lt;PingBody&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PingBody> pingV0WithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<PingBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return pingV0RequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Ping
     * Simple ping endpoint
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec pingV0WithResponseSpec() throws RestClientResponseException {
        return pingV0RequestCreation();
    }

    /**
     * Ping
     * Simple ping endpoint
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return PingBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec pingV01RequestCreation() throws RestClientResponseException {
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

        ParameterizedTypeReference<PingBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/ping", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Ping
     * Simple ping endpoint
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return PingBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PingBody pingV01() throws RestClientResponseException {
        ParameterizedTypeReference<PingBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return pingV01RequestCreation().body(localVarReturnType);
    }

    /**
     * Ping
     * Simple ping endpoint
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseEntity&lt;PingBody&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PingBody> pingV01WithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<PingBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return pingV01RequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Ping
     * Simple ping endpoint
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec pingV01WithResponseSpec() throws RestClientResponseException {
        return pingV01RequestCreation();
    }
}
