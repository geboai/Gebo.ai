package ai.gebo.mcp.registry.client.api;

import ai.gebo.mcp.registry.client.invoker.ApiClient;

import ai.gebo.mcp.registry.client.model.ErrorModel;
import ai.gebo.mcp.registry.client.model.ServerJSON;
import ai.gebo.mcp.registry.client.model.ServerListResponse;
import ai.gebo.mcp.registry.client.model.ServerResponse;
import ai.gebo.mcp.registry.client.model.UpdateAllVersionsStatusResponse;
import ai.gebo.mcp.registry.client.model.UpdateServerStatusBody;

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
public class ServersApi {
    private ApiClient apiClient;

    public ServersApi() {
        this(new ApiClient());
    }

    public ServersApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Edit MCP server
     * Update the configuration of a specific version of an existing MCP server. Requires edit permission for the server. Use PATCH /servers/{serverName}/versions/{version}/status to update status metadata.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to edit
     * @param serverJSON The serverJSON parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec editServerV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling editServerV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling editServerV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new RestClientResponseException("Missing the required parameter 'version' when calling editServerV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverJSON' is set
        if (serverJSON == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverJSON' when calling editServerV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);
        pathParams.put("version", version);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }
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

        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/servers/{serverName}/versions/{version}", HttpMethod.PUT, pathParams, localVarQueryParams, serverJSON, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Edit MCP server
     * Update the configuration of a specific version of an existing MCP server. Requires edit permission for the server. Use PATCH /servers/{serverName}/versions/{version}/status to update status metadata.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to edit
     * @param serverJSON The serverJSON parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerResponse editServerV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return editServerV0RequestCreation(authorization, serverName, version, serverJSON, xModerationReason).body(localVarReturnType);
    }

    /**
     * Edit MCP server
     * Update the configuration of a specific version of an existing MCP server. Requires edit permission for the server. Use PATCH /servers/{serverName}/versions/{version}/status to update status metadata.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to edit
     * @param serverJSON The serverJSON parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseEntity&lt;ServerResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerResponse> editServerV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return editServerV0RequestCreation(authorization, serverName, version, serverJSON, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Edit MCP server
     * Update the configuration of a specific version of an existing MCP server. Requires edit permission for the server. Use PATCH /servers/{serverName}/versions/{version}/status to update status metadata.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to edit
     * @param serverJSON The serverJSON parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec editServerV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return editServerV0RequestCreation(authorization, serverName, version, serverJSON, xModerationReason);
    }

    /**
     * Edit MCP server
     * Update the configuration of a specific version of an existing MCP server. Requires edit permission for the server. Use PATCH /servers/{serverName}/versions/{version}/status to update status metadata.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to edit
     * @param serverJSON The serverJSON parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec editServerV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling editServerV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling editServerV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new RestClientResponseException("Missing the required parameter 'version' when calling editServerV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverJSON' is set
        if (serverJSON == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverJSON' when calling editServerV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);
        pathParams.put("version", version);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }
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

        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/servers/{serverName}/versions/{version}", HttpMethod.PUT, pathParams, localVarQueryParams, serverJSON, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Edit MCP server
     * Update the configuration of a specific version of an existing MCP server. Requires edit permission for the server. Use PATCH /servers/{serverName}/versions/{version}/status to update status metadata.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to edit
     * @param serverJSON The serverJSON parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerResponse editServerV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return editServerV01RequestCreation(authorization, serverName, version, serverJSON, xModerationReason).body(localVarReturnType);
    }

    /**
     * Edit MCP server
     * Update the configuration of a specific version of an existing MCP server. Requires edit permission for the server. Use PATCH /servers/{serverName}/versions/{version}/status to update status metadata.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to edit
     * @param serverJSON The serverJSON parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseEntity&lt;ServerResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerResponse> editServerV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return editServerV01RequestCreation(authorization, serverName, version, serverJSON, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Edit MCP server
     * Update the configuration of a specific version of an existing MCP server. Requires edit permission for the server. Use PATCH /servers/{serverName}/versions/{version}/status to update status metadata.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to edit
     * @param serverJSON The serverJSON parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec editServerV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull ServerJSON serverJSON, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return editServerV01RequestCreation(authorization, serverName, version, serverJSON, xModerationReason);
    }

    /**
     * Get specific MCP server version
     * Get detailed information about a specific version of an MCP server. Use the special version &#39;latest&#39; to get the latest version.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param version URL-encoded server version
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getServerVersionV0RequestCreation(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling getServerVersionV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new RestClientResponseException("Missing the required parameter 'version' when calling getServerVersionV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);
        pathParams.put("version", version);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include_deleted", includeDeleted));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/servers/{serverName}/versions/{version}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get specific MCP server version
     * Get detailed information about a specific version of an MCP server. Use the special version &#39;latest&#39; to get the latest version.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param version URL-encoded server version
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerResponse getServerVersionV0(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getServerVersionV0RequestCreation(serverName, version, includeDeleted).body(localVarReturnType);
    }

    /**
     * Get specific MCP server version
     * Get detailed information about a specific version of an MCP server. Use the special version &#39;latest&#39; to get the latest version.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param version URL-encoded server version
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ResponseEntity&lt;ServerResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerResponse> getServerVersionV0WithHttpInfo(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getServerVersionV0RequestCreation(serverName, version, includeDeleted).toEntity(localVarReturnType);
    }

    /**
     * Get specific MCP server version
     * Get detailed information about a specific version of an MCP server. Use the special version &#39;latest&#39; to get the latest version.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param version URL-encoded server version
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getServerVersionV0WithResponseSpec(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        return getServerVersionV0RequestCreation(serverName, version, includeDeleted);
    }

    /**
     * Get specific MCP server version
     * Get detailed information about a specific version of an MCP server. Use the special version &#39;latest&#39; to get the latest version.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param version URL-encoded server version
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getServerVersionV01RequestCreation(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling getServerVersionV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new RestClientResponseException("Missing the required parameter 'version' when calling getServerVersionV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);
        pathParams.put("version", version);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include_deleted", includeDeleted));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/servers/{serverName}/versions/{version}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get specific MCP server version
     * Get detailed information about a specific version of an MCP server. Use the special version &#39;latest&#39; to get the latest version.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param version URL-encoded server version
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerResponse getServerVersionV01(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getServerVersionV01RequestCreation(serverName, version, includeDeleted).body(localVarReturnType);
    }

    /**
     * Get specific MCP server version
     * Get detailed information about a specific version of an MCP server. Use the special version &#39;latest&#39; to get the latest version.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param version URL-encoded server version
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ResponseEntity&lt;ServerResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerResponse> getServerVersionV01WithHttpInfo(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getServerVersionV01RequestCreation(serverName, version, includeDeleted).toEntity(localVarReturnType);
    }

    /**
     * Get specific MCP server version
     * Get detailed information about a specific version of an MCP server. Use the special version &#39;latest&#39; to get the latest version.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param version URL-encoded server version
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getServerVersionV01WithResponseSpec(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        return getServerVersionV01RequestCreation(serverName, version, includeDeleted);
    }

    /**
     * Get all versions of an MCP server
     * Get all available versions for a specific MCP server
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ServerListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getServerVersionsV0RequestCreation(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling getServerVersionsV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include_deleted", includeDeleted));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/servers/{serverName}/versions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get all versions of an MCP server
     * Get all available versions for a specific MCP server
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ServerListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerListResponse getServerVersionsV0(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getServerVersionsV0RequestCreation(serverName, includeDeleted).body(localVarReturnType);
    }

    /**
     * Get all versions of an MCP server
     * Get all available versions for a specific MCP server
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ResponseEntity&lt;ServerListResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerListResponse> getServerVersionsV0WithHttpInfo(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getServerVersionsV0RequestCreation(serverName, includeDeleted).toEntity(localVarReturnType);
    }

    /**
     * Get all versions of an MCP server
     * Get all available versions for a specific MCP server
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getServerVersionsV0WithResponseSpec(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        return getServerVersionsV0RequestCreation(serverName, includeDeleted);
    }

    /**
     * Get all versions of an MCP server
     * Get all available versions for a specific MCP server
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ServerListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getServerVersionsV01RequestCreation(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling getServerVersionsV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include_deleted", includeDeleted));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/servers/{serverName}/versions", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get all versions of an MCP server
     * Get all available versions for a specific MCP server
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ServerListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerListResponse getServerVersionsV01(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getServerVersionsV01RequestCreation(serverName, includeDeleted).body(localVarReturnType);
    }

    /**
     * Get all versions of an MCP server
     * Get all available versions for a specific MCP server
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ResponseEntity&lt;ServerListResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerListResponse> getServerVersionsV01WithHttpInfo(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getServerVersionsV01RequestCreation(serverName, includeDeleted).toEntity(localVarReturnType);
    }

    /**
     * Get all versions of an MCP server
     * Get all available versions for a specific MCP server
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param serverName URL-encoded server name
     * @param includeDeleted Include deleted servers in results (default: false)
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getServerVersionsV01WithResponseSpec(@jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        return getServerVersionsV01RequestCreation(serverName, includeDeleted);
    }

    /**
     * List MCP servers
     * Get a paginated list with one record per server version. Without a version filter, results include superseded versions, including when search is provided. Results are ordered by server name, then by version string, both ascending. Versions are compared as text, not by semantic version or publication date; the first result for a server is not necessarily its latest version. Use version&#x3D;latest to return only the latest version of each matching server. Keep the same filters when following metadata.nextCursor.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param cursor Pagination cursor
     * @param limit Number of items per page
     * @param updatedSince Filter servers updated since timestamp (RFC3339 datetime)
     * @param search Search servers by name (substring match); nonempty searches require at least 3 characters after trimming surrounding whitespace
     * @param version Filter by version (&#39;latest&#39; for latest version, or an exact version like &#39;1.2.3&#39;)
     * @param includeDeleted Include deleted servers in results (default: false, but always true when updated_since is provided)
     * @return ServerListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec listServersV0RequestCreation(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable String updatedSince, @jakarta.annotation.Nullable String search, @jakarta.annotation.Nullable String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "updated_since", updatedSince));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "search", search));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "version", version));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include_deleted", includeDeleted));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/servers", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * List MCP servers
     * Get a paginated list with one record per server version. Without a version filter, results include superseded versions, including when search is provided. Results are ordered by server name, then by version string, both ascending. Versions are compared as text, not by semantic version or publication date; the first result for a server is not necessarily its latest version. Use version&#x3D;latest to return only the latest version of each matching server. Keep the same filters when following metadata.nextCursor.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param cursor Pagination cursor
     * @param limit Number of items per page
     * @param updatedSince Filter servers updated since timestamp (RFC3339 datetime)
     * @param search Search servers by name (substring match); nonempty searches require at least 3 characters after trimming surrounding whitespace
     * @param version Filter by version (&#39;latest&#39; for latest version, or an exact version like &#39;1.2.3&#39;)
     * @param includeDeleted Include deleted servers in results (default: false, but always true when updated_since is provided)
     * @return ServerListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerListResponse listServersV0(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable String updatedSince, @jakarta.annotation.Nullable String search, @jakarta.annotation.Nullable String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listServersV0RequestCreation(cursor, limit, updatedSince, search, version, includeDeleted).body(localVarReturnType);
    }

    /**
     * List MCP servers
     * Get a paginated list with one record per server version. Without a version filter, results include superseded versions, including when search is provided. Results are ordered by server name, then by version string, both ascending. Versions are compared as text, not by semantic version or publication date; the first result for a server is not necessarily its latest version. Use version&#x3D;latest to return only the latest version of each matching server. Keep the same filters when following metadata.nextCursor.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param cursor Pagination cursor
     * @param limit Number of items per page
     * @param updatedSince Filter servers updated since timestamp (RFC3339 datetime)
     * @param search Search servers by name (substring match); nonempty searches require at least 3 characters after trimming surrounding whitespace
     * @param version Filter by version (&#39;latest&#39; for latest version, or an exact version like &#39;1.2.3&#39;)
     * @param includeDeleted Include deleted servers in results (default: false, but always true when updated_since is provided)
     * @return ResponseEntity&lt;ServerListResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerListResponse> listServersV0WithHttpInfo(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable String updatedSince, @jakarta.annotation.Nullable String search, @jakarta.annotation.Nullable String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listServersV0RequestCreation(cursor, limit, updatedSince, search, version, includeDeleted).toEntity(localVarReturnType);
    }

    /**
     * List MCP servers
     * Get a paginated list with one record per server version. Without a version filter, results include superseded versions, including when search is provided. Results are ordered by server name, then by version string, both ascending. Versions are compared as text, not by semantic version or publication date; the first result for a server is not necessarily its latest version. Use version&#x3D;latest to return only the latest version of each matching server. Keep the same filters when following metadata.nextCursor.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param cursor Pagination cursor
     * @param limit Number of items per page
     * @param updatedSince Filter servers updated since timestamp (RFC3339 datetime)
     * @param search Search servers by name (substring match); nonempty searches require at least 3 characters after trimming surrounding whitespace
     * @param version Filter by version (&#39;latest&#39; for latest version, or an exact version like &#39;1.2.3&#39;)
     * @param includeDeleted Include deleted servers in results (default: false, but always true when updated_since is provided)
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec listServersV0WithResponseSpec(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable String updatedSince, @jakarta.annotation.Nullable String search, @jakarta.annotation.Nullable String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        return listServersV0RequestCreation(cursor, limit, updatedSince, search, version, includeDeleted);
    }

    /**
     * List MCP servers
     * Get a paginated list with one record per server version. Without a version filter, results include superseded versions, including when search is provided. Results are ordered by server name, then by version string, both ascending. Versions are compared as text, not by semantic version or publication date; the first result for a server is not necessarily its latest version. Use version&#x3D;latest to return only the latest version of each matching server. Keep the same filters when following metadata.nextCursor.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param cursor Pagination cursor
     * @param limit Number of items per page
     * @param updatedSince Filter servers updated since timestamp (RFC3339 datetime)
     * @param search Search servers by name (substring match); nonempty searches require at least 3 characters after trimming surrounding whitespace
     * @param version Filter by version (&#39;latest&#39; for latest version, or an exact version like &#39;1.2.3&#39;)
     * @param includeDeleted Include deleted servers in results (default: false, but always true when updated_since is provided)
     * @return ServerListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec listServersV01RequestCreation(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable String updatedSince, @jakarta.annotation.Nullable String search, @jakarta.annotation.Nullable String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "updated_since", updatedSince));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "search", search));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "version", version));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include_deleted", includeDeleted));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/servers", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * List MCP servers
     * Get a paginated list with one record per server version. Without a version filter, results include superseded versions, including when search is provided. Results are ordered by server name, then by version string, both ascending. Versions are compared as text, not by semantic version or publication date; the first result for a server is not necessarily its latest version. Use version&#x3D;latest to return only the latest version of each matching server. Keep the same filters when following metadata.nextCursor.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param cursor Pagination cursor
     * @param limit Number of items per page
     * @param updatedSince Filter servers updated since timestamp (RFC3339 datetime)
     * @param search Search servers by name (substring match); nonempty searches require at least 3 characters after trimming surrounding whitespace
     * @param version Filter by version (&#39;latest&#39; for latest version, or an exact version like &#39;1.2.3&#39;)
     * @param includeDeleted Include deleted servers in results (default: false, but always true when updated_since is provided)
     * @return ServerListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerListResponse listServersV01(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable String updatedSince, @jakarta.annotation.Nullable String search, @jakarta.annotation.Nullable String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listServersV01RequestCreation(cursor, limit, updatedSince, search, version, includeDeleted).body(localVarReturnType);
    }

    /**
     * List MCP servers
     * Get a paginated list with one record per server version. Without a version filter, results include superseded versions, including when search is provided. Results are ordered by server name, then by version string, both ascending. Versions are compared as text, not by semantic version or publication date; the first result for a server is not necessarily its latest version. Use version&#x3D;latest to return only the latest version of each matching server. Keep the same filters when following metadata.nextCursor.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param cursor Pagination cursor
     * @param limit Number of items per page
     * @param updatedSince Filter servers updated since timestamp (RFC3339 datetime)
     * @param search Search servers by name (substring match); nonempty searches require at least 3 characters after trimming surrounding whitespace
     * @param version Filter by version (&#39;latest&#39; for latest version, or an exact version like &#39;1.2.3&#39;)
     * @param includeDeleted Include deleted servers in results (default: false, but always true when updated_since is provided)
     * @return ResponseEntity&lt;ServerListResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerListResponse> listServersV01WithHttpInfo(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable String updatedSince, @jakarta.annotation.Nullable String search, @jakarta.annotation.Nullable String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        ParameterizedTypeReference<ServerListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listServersV01RequestCreation(cursor, limit, updatedSince, search, version, includeDeleted).toEntity(localVarReturnType);
    }

    /**
     * List MCP servers
     * Get a paginated list with one record per server version. Without a version filter, results include superseded versions, including when search is provided. Results are ordered by server name, then by version string, both ascending. Versions are compared as text, not by semantic version or publication date; the first result for a server is not necessarily its latest version. Use version&#x3D;latest to return only the latest version of each matching server. Keep the same filters when following metadata.nextCursor.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param cursor Pagination cursor
     * @param limit Number of items per page
     * @param updatedSince Filter servers updated since timestamp (RFC3339 datetime)
     * @param search Search servers by name (substring match); nonempty searches require at least 3 characters after trimming surrounding whitespace
     * @param version Filter by version (&#39;latest&#39; for latest version, or an exact version like &#39;1.2.3&#39;)
     * @param includeDeleted Include deleted servers in results (default: false, but always true when updated_since is provided)
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec listServersV01WithResponseSpec(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable String updatedSince, @jakarta.annotation.Nullable String search, @jakarta.annotation.Nullable String version, @jakarta.annotation.Nullable Boolean includeDeleted) throws RestClientResponseException {
        return listServersV01RequestCreation(cursor, limit, updatedSince, search, version, includeDeleted);
    }

    /**
     * Update status for all versions of an MCP server
     * Update the status metadata of all versions of an MCP server in a single transaction. Requires publish or edit permission for the server. Either all versions are updated or none on failure.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return UpdateAllVersionsStatusResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateServerAllVersionsStatusV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling updateServerAllVersionsStatusV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling updateServerAllVersionsStatusV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateServerStatusBody' is set
        if (updateServerStatusBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateServerStatusBody' when calling updateServerAllVersionsStatusV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }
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

        ParameterizedTypeReference<UpdateAllVersionsStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/servers/{serverName}/status", HttpMethod.PATCH, pathParams, localVarQueryParams, updateServerStatusBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update status for all versions of an MCP server
     * Update the status metadata of all versions of an MCP server in a single transaction. Requires publish or edit permission for the server. Either all versions are updated or none on failure.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return UpdateAllVersionsStatusResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public UpdateAllVersionsStatusResponse updateServerAllVersionsStatusV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<UpdateAllVersionsStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateServerAllVersionsStatusV0RequestCreation(authorization, serverName, updateServerStatusBody, xModerationReason).body(localVarReturnType);
    }

    /**
     * Update status for all versions of an MCP server
     * Update the status metadata of all versions of an MCP server in a single transaction. Requires publish or edit permission for the server. Either all versions are updated or none on failure.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseEntity&lt;UpdateAllVersionsStatusResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<UpdateAllVersionsStatusResponse> updateServerAllVersionsStatusV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<UpdateAllVersionsStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateServerAllVersionsStatusV0RequestCreation(authorization, serverName, updateServerStatusBody, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Update status for all versions of an MCP server
     * Update the status metadata of all versions of an MCP server in a single transaction. Requires publish or edit permission for the server. Either all versions are updated or none on failure.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateServerAllVersionsStatusV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return updateServerAllVersionsStatusV0RequestCreation(authorization, serverName, updateServerStatusBody, xModerationReason);
    }

    /**
     * Update status for all versions of an MCP server
     * Update the status metadata of all versions of an MCP server in a single transaction. Requires publish or edit permission for the server. Either all versions are updated or none on failure.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return UpdateAllVersionsStatusResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateServerAllVersionsStatusV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling updateServerAllVersionsStatusV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling updateServerAllVersionsStatusV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateServerStatusBody' is set
        if (updateServerStatusBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateServerStatusBody' when calling updateServerAllVersionsStatusV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }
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

        ParameterizedTypeReference<UpdateAllVersionsStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/servers/{serverName}/status", HttpMethod.PATCH, pathParams, localVarQueryParams, updateServerStatusBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update status for all versions of an MCP server
     * Update the status metadata of all versions of an MCP server in a single transaction. Requires publish or edit permission for the server. Either all versions are updated or none on failure.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return UpdateAllVersionsStatusResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public UpdateAllVersionsStatusResponse updateServerAllVersionsStatusV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<UpdateAllVersionsStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateServerAllVersionsStatusV01RequestCreation(authorization, serverName, updateServerStatusBody, xModerationReason).body(localVarReturnType);
    }

    /**
     * Update status for all versions of an MCP server
     * Update the status metadata of all versions of an MCP server in a single transaction. Requires publish or edit permission for the server. Either all versions are updated or none on failure.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseEntity&lt;UpdateAllVersionsStatusResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<UpdateAllVersionsStatusResponse> updateServerAllVersionsStatusV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<UpdateAllVersionsStatusResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateServerAllVersionsStatusV01RequestCreation(authorization, serverName, updateServerStatusBody, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Update status for all versions of an MCP server
     * Update the status metadata of all versions of an MCP server in a single transaction. Requires publish or edit permission for the server. Either all versions are updated or none on failure.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateServerAllVersionsStatusV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return updateServerAllVersionsStatusV01RequestCreation(authorization, serverName, updateServerStatusBody, xModerationReason);
    }

    /**
     * Update MCP server status
     * Update the status metadata of a specific version of an MCP server. Requires publish or edit permission for the server. This endpoint allows changing status and status message without requiring the full server configuration.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to update
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateServerStatusV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling updateServerStatusV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling updateServerStatusV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new RestClientResponseException("Missing the required parameter 'version' when calling updateServerStatusV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateServerStatusBody' is set
        if (updateServerStatusBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateServerStatusBody' when calling updateServerStatusV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);
        pathParams.put("version", version);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }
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

        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/servers/{serverName}/versions/{version}/status", HttpMethod.PATCH, pathParams, localVarQueryParams, updateServerStatusBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update MCP server status
     * Update the status metadata of a specific version of an MCP server. Requires publish or edit permission for the server. This endpoint allows changing status and status message without requiring the full server configuration.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to update
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerResponse updateServerStatusV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateServerStatusV0RequestCreation(authorization, serverName, version, updateServerStatusBody, xModerationReason).body(localVarReturnType);
    }

    /**
     * Update MCP server status
     * Update the status metadata of a specific version of an MCP server. Requires publish or edit permission for the server. This endpoint allows changing status and status message without requiring the full server configuration.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to update
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseEntity&lt;ServerResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerResponse> updateServerStatusV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateServerStatusV0RequestCreation(authorization, serverName, version, updateServerStatusBody, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Update MCP server status
     * Update the status metadata of a specific version of an MCP server. Requires publish or edit permission for the server. This endpoint allows changing status and status message without requiring the full server configuration.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to update
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateServerStatusV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return updateServerStatusV0RequestCreation(authorization, serverName, version, updateServerStatusBody, xModerationReason);
    }

    /**
     * Update MCP server status
     * Update the status metadata of a specific version of an MCP server. Requires publish or edit permission for the server. This endpoint allows changing status and status message without requiring the full server configuration.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to update
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateServerStatusV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling updateServerStatusV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'serverName' is set
        if (serverName == null) {
            throw new RestClientResponseException("Missing the required parameter 'serverName' when calling updateServerStatusV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new RestClientResponseException("Missing the required parameter 'version' when calling updateServerStatusV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateServerStatusBody' is set
        if (updateServerStatusBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateServerStatusBody' when calling updateServerStatusV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("serverName", serverName);
        pathParams.put("version", version);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }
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

        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/servers/{serverName}/versions/{version}/status", HttpMethod.PATCH, pathParams, localVarQueryParams, updateServerStatusBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update MCP server status
     * Update the status metadata of a specific version of an MCP server. Requires publish or edit permission for the server. This endpoint allows changing status and status message without requiring the full server configuration.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to update
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ServerResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ServerResponse updateServerStatusV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateServerStatusV01RequestCreation(authorization, serverName, version, updateServerStatusBody, xModerationReason).body(localVarReturnType);
    }

    /**
     * Update MCP server status
     * Update the status metadata of a specific version of an MCP server. Requires publish or edit permission for the server. This endpoint allows changing status and status message without requiring the full server configuration.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to update
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseEntity&lt;ServerResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ServerResponse> updateServerStatusV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<ServerResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateServerStatusV01RequestCreation(authorization, serverName, version, updateServerStatusBody, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Update MCP server status
     * Update the status metadata of a specific version of an MCP server. Requires publish or edit permission for the server. This endpoint allows changing status and status message without requiring the full server configuration.
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization Registry JWT token with publish or edit permissions
     * @param serverName URL-encoded server name
     * @param version URL-encoded version to update
     * @param updateServerStatusBody The updateServerStatusBody parameter
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateServerStatusV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String serverName, @jakarta.annotation.Nonnull String version, @jakarta.annotation.Nonnull UpdateServerStatusBody updateServerStatusBody, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return updateServerStatusV01RequestCreation(authorization, serverName, version, updateServerStatusBody, xModerationReason);
    }
}
