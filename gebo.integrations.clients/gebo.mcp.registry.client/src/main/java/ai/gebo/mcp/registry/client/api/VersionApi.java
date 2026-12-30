package ai.gebo.mcp.registry.client.api;

import ai.gebo.mcp.registry.client.invoker.ApiClient;

import ai.gebo.mcp.registry.client.model.ErrorModel;
import ai.gebo.mcp.registry.client.model.VersionBody;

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
     * Get version information
     * Returns the version, git commit, and build time of the registry application
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return VersionBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getVersionV0RequestCreation() throws RestClientResponseException {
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

        ParameterizedTypeReference<VersionBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/version", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get version information
     * Returns the version, git commit, and build time of the registry application
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return VersionBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public VersionBody getVersionV0() throws RestClientResponseException {
        ParameterizedTypeReference<VersionBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getVersionV0RequestCreation().body(localVarReturnType);
    }

    /**
     * Get version information
     * Returns the version, git commit, and build time of the registry application
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseEntity&lt;VersionBody&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<VersionBody> getVersionV0WithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<VersionBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getVersionV0RequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Get version information
     * Returns the version, git commit, and build time of the registry application
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getVersionV0WithResponseSpec() throws RestClientResponseException {
        return getVersionV0RequestCreation();
    }

    /**
     * Get version information
     * Returns the version, git commit, and build time of the registry application
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return VersionBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getVersionV01RequestCreation() throws RestClientResponseException {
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

        ParameterizedTypeReference<VersionBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/version", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get version information
     * Returns the version, git commit, and build time of the registry application
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return VersionBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public VersionBody getVersionV01() throws RestClientResponseException {
        ParameterizedTypeReference<VersionBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getVersionV01RequestCreation().body(localVarReturnType);
    }

    /**
     * Get version information
     * Returns the version, git commit, and build time of the registry application
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseEntity&lt;VersionBody&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<VersionBody> getVersionV01WithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<VersionBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getVersionV01RequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Get version information
     * Returns the version, git commit, and build time of the registry application
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getVersionV01WithResponseSpec() throws RestClientResponseException {
        return getVersionV01RequestCreation();
    }
}
