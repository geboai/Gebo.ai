package ai.gebo.mcp.registry.client.api;

import ai.gebo.mcp.registry.client.invoker.ApiClient;

import ai.gebo.mcp.registry.client.model.ErrorModel;
import ai.gebo.mcp.registry.client.model.ServerJSON;
import ai.gebo.mcp.registry.client.model.ValidationResult;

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
public class ValidateApi {
    private ApiClient apiClient;

    public ValidateApi() {
        this(new ApiClient());
    }

    public ValidateApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Validate MCP server JSON
     * Validate a server.json file without publishing it to the registry
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverJSON The serverJSON parameter
     * @param online Run publisher checks without publishing. Requires publish permission.
     * @param authorization The authorization parameter
     * @return ValidationResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec validateServerV0RequestCreation(@jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable Boolean online, @jakarta.annotation.Nullable String authorization) throws RestClientResponseException {
        // verify the required parameter 'serverJSON' is set
        if (serverJSON == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverJSON' when calling validateServerV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "online", online));

        if (authorization != null) {
            headerParams.add("Authorization", apiClient.parameterToString(authorization));
        }

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<ValidationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/validate", HttpMethod.POST, pathParams, localVarQueryParams, serverJSON, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Validate MCP server JSON
     * Validate a server.json file without publishing it to the registry
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverJSON The serverJSON parameter
     * @param online Run publisher checks without publishing. Requires publish permission.
     * @param authorization The authorization parameter
     * @return ValidationResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ValidationResult validateServerV0(@jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable Boolean online, @jakarta.annotation.Nullable String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<ValidationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return validateServerV0RequestCreation(serverJSON, online, authorization).body(localVarReturnType);
    }

    /**
     * Validate MCP server JSON
     * Validate a server.json file without publishing it to the registry
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverJSON The serverJSON parameter
     * @param online Run publisher checks without publishing. Requires publish permission.
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;ValidationResult&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ValidationResult> validateServerV0WithHttpInfo(@jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable Boolean online, @jakarta.annotation.Nullable String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<ValidationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return validateServerV0RequestCreation(serverJSON, online, authorization).toEntity(localVarReturnType);
    }

    /**
     * Validate MCP server JSON
     * Validate a server.json file without publishing it to the registry
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverJSON The serverJSON parameter
     * @param online Run publisher checks without publishing. Requires publish permission.
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec validateServerV0WithResponseSpec(@jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable Boolean online, @jakarta.annotation.Nullable String authorization) throws RestClientResponseException {
        return validateServerV0RequestCreation(serverJSON, online, authorization);
    }

    /**
     * Validate MCP server JSON
     * Validate a server.json file without publishing it to the registry
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverJSON The serverJSON parameter
     * @param online Run publisher checks without publishing. Requires publish permission.
     * @param authorization The authorization parameter
     * @return ValidationResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec validateServerV01RequestCreation(@jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable Boolean online, @jakarta.annotation.Nullable String authorization) throws RestClientResponseException {
        // verify the required parameter 'serverJSON' is set
        if (serverJSON == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverJSON' when calling validateServerV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "online", online));

        if (authorization != null) {
            headerParams.add("Authorization", apiClient.parameterToString(authorization));
        }

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<ValidationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/validate", HttpMethod.POST, pathParams, localVarQueryParams, serverJSON, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Validate MCP server JSON
     * Validate a server.json file without publishing it to the registry
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverJSON The serverJSON parameter
     * @param online Run publisher checks without publishing. Requires publish permission.
     * @param authorization The authorization parameter
     * @return ValidationResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ValidationResult validateServerV01(@jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable Boolean online, @jakarta.annotation.Nullable String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<ValidationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return validateServerV01RequestCreation(serverJSON, online, authorization).body(localVarReturnType);
    }

    /**
     * Validate MCP server JSON
     * Validate a server.json file without publishing it to the registry
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverJSON The serverJSON parameter
     * @param online Run publisher checks without publishing. Requires publish permission.
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;ValidationResult&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ValidationResult> validateServerV01WithHttpInfo(@jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable Boolean online, @jakarta.annotation.Nullable String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<ValidationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return validateServerV01RequestCreation(serverJSON, online, authorization).toEntity(localVarReturnType);
    }

    /**
     * Validate MCP server JSON
     * Validate a server.json file without publishing it to the registry
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverJSON The serverJSON parameter
     * @param online Run publisher checks without publishing. Requires publish permission.
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec validateServerV01WithResponseSpec(@jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable Boolean online, @jakarta.annotation.Nullable String authorization) throws RestClientResponseException {
        return validateServerV01RequestCreation(serverJSON, online, authorization);
    }
}
