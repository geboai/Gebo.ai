package ai.gebo.mcp.registry.client.api;

import ai.gebo.mcp.registry.client.invoker.ApiClient;

import ai.gebo.mcp.registry.client.model.ErrorModel;
import ai.gebo.mcp.registry.client.model.PublicationResult;
import ai.gebo.mcp.registry.client.model.ServerJSON;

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
public class PublishApi {
    private ApiClient apiClient;

    public PublishApi() {
        this(new ApiClient());
    }

    public PublishApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Publish MCP server
     * Publish a new MCP server to the registry or update an existing one
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token (obtained from /v0/auth/token/github)
     * @param serverJSON The serverJSON parameter
     * @return PublicationResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec publishServerV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ServerJSON serverJSON) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling publishServerV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverJSON' is set
        if (serverJSON == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverJSON' when calling publishServerV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<PublicationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/publish", HttpMethod.POST, pathParams, localVarQueryParams, serverJSON, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Publish MCP server
     * Publish a new MCP server to the registry or update an existing one
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token (obtained from /v0/auth/token/github)
     * @param serverJSON The serverJSON parameter
     * @return PublicationResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PublicationResult publishServerV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ServerJSON serverJSON) throws RestClientResponseException {
        ParameterizedTypeReference<PublicationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return publishServerV0RequestCreation(authorization, serverJSON).body(localVarReturnType);
    }

    /**
     * Publish MCP server
     * Publish a new MCP server to the registry or update an existing one
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token (obtained from /v0/auth/token/github)
     * @param serverJSON The serverJSON parameter
     * @return ResponseEntity&lt;PublicationResult&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PublicationResult> publishServerV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ServerJSON serverJSON) throws RestClientResponseException {
        ParameterizedTypeReference<PublicationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return publishServerV0RequestCreation(authorization, serverJSON).toEntity(localVarReturnType);
    }

    /**
     * Publish MCP server
     * Publish a new MCP server to the registry or update an existing one
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token (obtained from /v0/auth/token/github)
     * @param serverJSON The serverJSON parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec publishServerV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ServerJSON serverJSON) throws RestClientResponseException {
        return publishServerV0RequestCreation(authorization, serverJSON);
    }

    /**
     * Publish MCP server
     * Publish a new MCP server to the registry or update an existing one
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token (obtained from /v0/auth/token/github)
     * @param serverJSON The serverJSON parameter
     * @return PublicationResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec publishServerV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ServerJSON serverJSON) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling publishServerV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverJSON' is set
        if (serverJSON == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverJSON' when calling publishServerV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<PublicationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/publish", HttpMethod.POST, pathParams, localVarQueryParams, serverJSON, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Publish MCP server
     * Publish a new MCP server to the registry or update an existing one
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token (obtained from /v0/auth/token/github)
     * @param serverJSON The serverJSON parameter
     * @return PublicationResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public PublicationResult publishServerV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ServerJSON serverJSON) throws RestClientResponseException {
        ParameterizedTypeReference<PublicationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return publishServerV01RequestCreation(authorization, serverJSON).body(localVarReturnType);
    }

    /**
     * Publish MCP server
     * Publish a new MCP server to the registry or update an existing one
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token (obtained from /v0/auth/token/github)
     * @param serverJSON The serverJSON parameter
     * @return ResponseEntity&lt;PublicationResult&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<PublicationResult> publishServerV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ServerJSON serverJSON) throws RestClientResponseException {
        ParameterizedTypeReference<PublicationResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return publishServerV01RequestCreation(authorization, serverJSON).toEntity(localVarReturnType);
    }

    /**
     * Publish MCP server
     * Publish a new MCP server to the registry or update an existing one
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token (obtained from /v0/auth/token/github)
     * @param serverJSON The serverJSON parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec publishServerV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ServerJSON serverJSON) throws RestClientResponseException {
        return publishServerV01RequestCreation(authorization, serverJSON);
    }
}
