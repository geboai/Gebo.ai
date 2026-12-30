package ai.gebo.mcp.registry.client.api;

import ai.gebo.mcp.registry.client.invoker.ApiClient;

import ai.gebo.mcp.registry.client.model.ApprovalInputBody;
import ai.gebo.mcp.registry.client.model.ApprovalResult;
import ai.gebo.mcp.registry.client.model.AutomationPolicy;
import ai.gebo.mcp.registry.client.model.DismissalPreview;
import ai.gebo.mcp.registry.client.model.EndpointDashboard;
import ai.gebo.mcp.registry.client.model.EndpointModePreview;
import ai.gebo.mcp.registry.client.model.EndpointModeRequest;
import ai.gebo.mcp.registry.client.model.EndpointPreview;
import ai.gebo.mcp.registry.client.model.EndpointRequest;
import ai.gebo.mcp.registry.client.model.ErrorModel;
import ai.gebo.mcp.registry.client.model.FindingsPage;
import ai.gebo.mcp.registry.client.model.HistoryPage;
import ai.gebo.mcp.registry.client.model.InputBody;
import ai.gebo.mcp.registry.client.model.NamespaceBlockListBody;
import ai.gebo.mcp.registry.client.model.ObserveInputBody;
import ai.gebo.mcp.registry.client.model.RemovalInputBody;
import ai.gebo.mcp.registry.client.model.RemovalPreview;
import ai.gebo.mcp.registry.client.model.ReviewInputBody;
import ai.gebo.mcp.registry.client.model.RevokeInputBody;
import ai.gebo.mcp.registry.client.model.RuleInputBody;
import ai.gebo.mcp.registry.client.model.SweepPreview;
import ai.gebo.mcp.registry.client.model.UndoInputBody;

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
public class AdminApi {
    private ApiClient apiClient;

    public AdminApi() {
        this(new ApiClient());
    }

    public AdminApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Preview selected verified findings or apply the reviewed revision once
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param approvalInputBody The approvalInputBody parameter
     * @return ApprovalResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec approveSweepActionsV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ApprovalInputBody approvalInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling approveSweepActionsV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'approvalInputBody' is set
        if (approvalInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'approvalInputBody' when calling approveSweepActionsV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<ApprovalResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/automation-approval", HttpMethod.POST, pathParams, localVarQueryParams, approvalInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Preview selected verified findings or apply the reviewed revision once
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param approvalInputBody The approvalInputBody parameter
     * @return ApprovalResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ApprovalResult approveSweepActionsV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ApprovalInputBody approvalInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<ApprovalResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return approveSweepActionsV0RequestCreation(authorization, approvalInputBody).body(localVarReturnType);
    }

    /**
     * Preview selected verified findings or apply the reviewed revision once
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param approvalInputBody The approvalInputBody parameter
     * @return ResponseEntity&lt;ApprovalResult&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ApprovalResult> approveSweepActionsV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ApprovalInputBody approvalInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<ApprovalResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return approveSweepActionsV0RequestCreation(authorization, approvalInputBody).toEntity(localVarReturnType);
    }

    /**
     * Preview selected verified findings or apply the reviewed revision once
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param approvalInputBody The approvalInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec approveSweepActionsV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ApprovalInputBody approvalInputBody) throws RestClientResponseException {
        return approveSweepActionsV0RequestCreation(authorization, approvalInputBody);
    }

    /**
     * Preview selected verified findings or apply the reviewed revision once
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param approvalInputBody The approvalInputBody parameter
     * @return ApprovalResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec approveSweepActionsV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ApprovalInputBody approvalInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling approveSweepActionsV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'approvalInputBody' is set
        if (approvalInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'approvalInputBody' when calling approveSweepActionsV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<ApprovalResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/automation-approval", HttpMethod.POST, pathParams, localVarQueryParams, approvalInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Preview selected verified findings or apply the reviewed revision once
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param approvalInputBody The approvalInputBody parameter
     * @return ApprovalResult
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ApprovalResult approveSweepActionsV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ApprovalInputBody approvalInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<ApprovalResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return approveSweepActionsV01RequestCreation(authorization, approvalInputBody).body(localVarReturnType);
    }

    /**
     * Preview selected verified findings or apply the reviewed revision once
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param approvalInputBody The approvalInputBody parameter
     * @return ResponseEntity&lt;ApprovalResult&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ApprovalResult> approveSweepActionsV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ApprovalInputBody approvalInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<ApprovalResult> localVarReturnType = new ParameterizedTypeReference<>() {};
        return approveSweepActionsV01RequestCreation(authorization, approvalInputBody).toEntity(localVarReturnType);
    }

    /**
     * Preview selected verified findings or apply the reviewed revision once
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param approvalInputBody The approvalInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec approveSweepActionsV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ApprovalInputBody approvalInputBody) throws RestClientResponseException {
        return approveSweepActionsV01RequestCreation(authorization, approvalInputBody);
    }

    /**
     * Read signed decisions and applied action IDs
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param before The before parameter
     * @param limit The limit parameter
     * @return List&lt;SweepPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec automationRunsV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling automationRunsV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<List<SweepPreview>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/automation-runs", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read signed decisions and applied action IDs
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param before The before parameter
     * @param limit The limit parameter
     * @return List&lt;SweepPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public List<SweepPreview> automationRunsV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        ParameterizedTypeReference<List<SweepPreview>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return automationRunsV0RequestCreation(authorization, before, limit).body(localVarReturnType);
    }

    /**
     * Read signed decisions and applied action IDs
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param before The before parameter
     * @param limit The limit parameter
     * @return ResponseEntity&lt;List&lt;SweepPreview&gt;&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<SweepPreview>> automationRunsV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        ParameterizedTypeReference<List<SweepPreview>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return automationRunsV0RequestCreation(authorization, before, limit).toEntity(localVarReturnType);
    }

    /**
     * Read signed decisions and applied action IDs
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param before The before parameter
     * @param limit The limit parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec automationRunsV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        return automationRunsV0RequestCreation(authorization, before, limit);
    }

    /**
     * Read signed decisions and applied action IDs
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param before The before parameter
     * @param limit The limit parameter
     * @return List&lt;SweepPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec automationRunsV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling automationRunsV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<List<SweepPreview>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/automation-runs", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read signed decisions and applied action IDs
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param before The before parameter
     * @param limit The limit parameter
     * @return List&lt;SweepPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public List<SweepPreview> automationRunsV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        ParameterizedTypeReference<List<SweepPreview>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return automationRunsV01RequestCreation(authorization, before, limit).body(localVarReturnType);
    }

    /**
     * Read signed decisions and applied action IDs
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param before The before parameter
     * @param limit The limit parameter
     * @return ResponseEntity&lt;List&lt;SweepPreview&gt;&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<SweepPreview>> automationRunsV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        ParameterizedTypeReference<List<SweepPreview>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return automationRunsV01RequestCreation(authorization, before, limit).toEntity(localVarReturnType);
    }

    /**
     * Read signed decisions and applied action IDs
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param before The before parameter
     * @param limit The limit parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec automationRunsV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        return automationRunsV01RequestCreation(authorization, before, limit);
    }

    /**
     * Block a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec blockNamespaceV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling blockNamespaceV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'namespace' is set
        if (namespace == null) {
            throw new RestClientResponseException("Missing the required parameter 'namespace' when calling blockNamespaceV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("namespace", namespace);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));
        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/namespace-blocks/{namespace}", HttpMethod.PUT, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Block a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void blockNamespaceV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        blockNamespaceV0RequestCreation(authorization, namespace, xModerationReason).body(localVarReturnType);
    }

    /**
     * Block a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> blockNamespaceV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return blockNamespaceV0RequestCreation(authorization, namespace, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Block a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec blockNamespaceV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return blockNamespaceV0RequestCreation(authorization, namespace, xModerationReason);
    }

    /**
     * Block a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec blockNamespaceV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling blockNamespaceV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'namespace' is set
        if (namespace == null) {
            throw new RestClientResponseException("Missing the required parameter 'namespace' when calling blockNamespaceV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("namespace", namespace);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));
        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/namespace-blocks/{namespace}", HttpMethod.PUT, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Block a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void blockNamespaceV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        blockNamespaceV01RequestCreation(authorization, namespace, xModerationReason).body(localVarReturnType);
    }

    /**
     * Block a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> blockNamespaceV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return blockNamespaceV01RequestCreation(authorization, namespace, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Block a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec blockNamespaceV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return blockNamespaceV01RequestCreation(authorization, namespace, xModerationReason);
    }

    /**
     * Read current preview matches grouped by incident
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return EndpointDashboard
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec endpointIncidentsV0RequestCreation(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling endpointIncidentsV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<EndpointDashboard> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/endpoint-incidents", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read current preview matches grouped by incident
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return EndpointDashboard
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public EndpointDashboard endpointIncidentsV0(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointDashboard> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointIncidentsV0RequestCreation(authorization).body(localVarReturnType);
    }

    /**
     * Read current preview matches grouped by incident
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;EndpointDashboard&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<EndpointDashboard> endpointIncidentsV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointDashboard> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointIncidentsV0RequestCreation(authorization).toEntity(localVarReturnType);
    }

    /**
     * Read current preview matches grouped by incident
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec endpointIncidentsV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        return endpointIncidentsV0RequestCreation(authorization);
    }

    /**
     * Read current preview matches grouped by incident
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return EndpointDashboard
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec endpointIncidentsV01RequestCreation(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling endpointIncidentsV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<EndpointDashboard> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/endpoint-incidents", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read current preview matches grouped by incident
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return EndpointDashboard
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public EndpointDashboard endpointIncidentsV01(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointDashboard> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointIncidentsV01RequestCreation(authorization).body(localVarReturnType);
    }

    /**
     * Read current preview matches grouped by incident
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;EndpointDashboard&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<EndpointDashboard> endpointIncidentsV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointDashboard> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointIncidentsV01RequestCreation(authorization).toEntity(localVarReturnType);
    }

    /**
     * Read current preview matches grouped by incident
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec endpointIncidentsV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        return endpointIncidentsV01RequestCreation(authorization);
    }

    /**
     * Review or apply exact endpoint enforcement for one watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointModeRequest The endpointModeRequest parameter
     * @return EndpointModePreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec endpointModeV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointModeRequest endpointModeRequest) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling endpointModeV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'endpointModeRequest' is set
        if (endpointModeRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'endpointModeRequest' when calling endpointModeV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<EndpointModePreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/endpoint-mode", HttpMethod.POST, pathParams, localVarQueryParams, endpointModeRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Review or apply exact endpoint enforcement for one watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointModeRequest The endpointModeRequest parameter
     * @return EndpointModePreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public EndpointModePreview endpointModeV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointModeRequest endpointModeRequest) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointModePreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointModeV0RequestCreation(authorization, endpointModeRequest).body(localVarReturnType);
    }

    /**
     * Review or apply exact endpoint enforcement for one watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointModeRequest The endpointModeRequest parameter
     * @return ResponseEntity&lt;EndpointModePreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<EndpointModePreview> endpointModeV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointModeRequest endpointModeRequest) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointModePreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointModeV0RequestCreation(authorization, endpointModeRequest).toEntity(localVarReturnType);
    }

    /**
     * Review or apply exact endpoint enforcement for one watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointModeRequest The endpointModeRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec endpointModeV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointModeRequest endpointModeRequest) throws RestClientResponseException {
        return endpointModeV0RequestCreation(authorization, endpointModeRequest);
    }

    /**
     * Review or apply exact endpoint enforcement for one watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointModeRequest The endpointModeRequest parameter
     * @return EndpointModePreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec endpointModeV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointModeRequest endpointModeRequest) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling endpointModeV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'endpointModeRequest' is set
        if (endpointModeRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'endpointModeRequest' when calling endpointModeV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<EndpointModePreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/endpoint-mode", HttpMethod.POST, pathParams, localVarQueryParams, endpointModeRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Review or apply exact endpoint enforcement for one watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointModeRequest The endpointModeRequest parameter
     * @return EndpointModePreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public EndpointModePreview endpointModeV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointModeRequest endpointModeRequest) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointModePreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointModeV01RequestCreation(authorization, endpointModeRequest).body(localVarReturnType);
    }

    /**
     * Review or apply exact endpoint enforcement for one watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointModeRequest The endpointModeRequest parameter
     * @return ResponseEntity&lt;EndpointModePreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<EndpointModePreview> endpointModeV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointModeRequest endpointModeRequest) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointModePreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointModeV01RequestCreation(authorization, endpointModeRequest).toEntity(localVarReturnType);
    }

    /**
     * Review or apply exact endpoint enforcement for one watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointModeRequest The endpointModeRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec endpointModeV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointModeRequest endpointModeRequest) throws RestClientResponseException {
        return endpointModeV01RequestCreation(authorization, endpointModeRequest);
    }

    /**
     * Preview exact reuse or register a reviewed watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointRequest The endpointRequest parameter
     * @return EndpointPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec endpointPreviewV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointRequest endpointRequest) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling endpointPreviewV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'endpointRequest' is set
        if (endpointRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'endpointRequest' when calling endpointPreviewV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<EndpointPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/endpoint-preview", HttpMethod.POST, pathParams, localVarQueryParams, endpointRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Preview exact reuse or register a reviewed watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointRequest The endpointRequest parameter
     * @return EndpointPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public EndpointPreview endpointPreviewV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointRequest endpointRequest) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointPreviewV0RequestCreation(authorization, endpointRequest).body(localVarReturnType);
    }

    /**
     * Preview exact reuse or register a reviewed watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointRequest The endpointRequest parameter
     * @return ResponseEntity&lt;EndpointPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<EndpointPreview> endpointPreviewV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointRequest endpointRequest) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointPreviewV0RequestCreation(authorization, endpointRequest).toEntity(localVarReturnType);
    }

    /**
     * Preview exact reuse or register a reviewed watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointRequest The endpointRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec endpointPreviewV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointRequest endpointRequest) throws RestClientResponseException {
        return endpointPreviewV0RequestCreation(authorization, endpointRequest);
    }

    /**
     * Preview exact reuse or register a reviewed watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointRequest The endpointRequest parameter
     * @return EndpointPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec endpointPreviewV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointRequest endpointRequest) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling endpointPreviewV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'endpointRequest' is set
        if (endpointRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'endpointRequest' when calling endpointPreviewV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<EndpointPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/endpoint-preview", HttpMethod.POST, pathParams, localVarQueryParams, endpointRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Preview exact reuse or register a reviewed watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointRequest The endpointRequest parameter
     * @return EndpointPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public EndpointPreview endpointPreviewV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointRequest endpointRequest) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointPreviewV01RequestCreation(authorization, endpointRequest).body(localVarReturnType);
    }

    /**
     * Preview exact reuse or register a reviewed watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointRequest The endpointRequest parameter
     * @return ResponseEntity&lt;EndpointPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<EndpointPreview> endpointPreviewV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointRequest endpointRequest) throws RestClientResponseException {
        ParameterizedTypeReference<EndpointPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointPreviewV01RequestCreation(authorization, endpointRequest).toEntity(localVarReturnType);
    }

    /**
     * Preview exact reuse or register a reviewed watch
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param endpointRequest The endpointRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec endpointPreviewV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull EndpointRequest endpointRequest) throws RestClientResponseException {
        return endpointPreviewV01RequestCreation(authorization, endpointRequest);
    }

    /**
     * Retire an endpoint watch
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param revokeInputBody The revokeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec endpointRevokeV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RevokeInputBody revokeInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling endpointRevokeV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'revokeInputBody' is set
        if (revokeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'revokeInputBody' when calling endpointRevokeV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/endpoint-revoke", HttpMethod.POST, pathParams, localVarQueryParams, revokeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Retire an endpoint watch
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param revokeInputBody The revokeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void endpointRevokeV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RevokeInputBody revokeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        endpointRevokeV0RequestCreation(authorization, revokeInputBody).body(localVarReturnType);
    }

    /**
     * Retire an endpoint watch
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param revokeInputBody The revokeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> endpointRevokeV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RevokeInputBody revokeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointRevokeV0RequestCreation(authorization, revokeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Retire an endpoint watch
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param revokeInputBody The revokeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec endpointRevokeV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RevokeInputBody revokeInputBody) throws RestClientResponseException {
        return endpointRevokeV0RequestCreation(authorization, revokeInputBody);
    }

    /**
     * Retire an endpoint watch
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param revokeInputBody The revokeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec endpointRevokeV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RevokeInputBody revokeInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling endpointRevokeV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'revokeInputBody' is set
        if (revokeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'revokeInputBody' when calling endpointRevokeV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/endpoint-revoke", HttpMethod.POST, pathParams, localVarQueryParams, revokeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Retire an endpoint watch
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param revokeInputBody The revokeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void endpointRevokeV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RevokeInputBody revokeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        endpointRevokeV01RequestCreation(authorization, revokeInputBody).body(localVarReturnType);
    }

    /**
     * Retire an endpoint watch
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param revokeInputBody The revokeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> endpointRevokeV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RevokeInputBody revokeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return endpointRevokeV01RequestCreation(authorization, revokeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Retire an endpoint watch
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param revokeInputBody The revokeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec endpointRevokeV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RevokeInputBody revokeInputBody) throws RestClientResponseException {
        return endpointRevokeV01RequestCreation(authorization, revokeInputBody);
    }

    /**
     * Read runtime moderation switches
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return AutomationPolicy
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAutomationPolicyV0RequestCreation(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling getAutomationPolicyV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/automation-policy", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read runtime moderation switches
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return AutomationPolicy
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public AutomationPolicy getAutomationPolicyV0(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAutomationPolicyV0RequestCreation(authorization).body(localVarReturnType);
    }

    /**
     * Read runtime moderation switches
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;AutomationPolicy&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<AutomationPolicy> getAutomationPolicyV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAutomationPolicyV0RequestCreation(authorization).toEntity(localVarReturnType);
    }

    /**
     * Read runtime moderation switches
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAutomationPolicyV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        return getAutomationPolicyV0RequestCreation(authorization);
    }

    /**
     * Read runtime moderation switches
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return AutomationPolicy
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAutomationPolicyV01RequestCreation(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling getAutomationPolicyV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/automation-policy", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read runtime moderation switches
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return AutomationPolicy
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public AutomationPolicy getAutomationPolicyV01(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAutomationPolicyV01RequestCreation(authorization).body(localVarReturnType);
    }

    /**
     * Read runtime moderation switches
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;AutomationPolicy&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<AutomationPolicy> getAutomationPolicyV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAutomationPolicyV01RequestCreation(authorization).toEntity(localVarReturnType);
    }

    /**
     * Read runtime moderation switches
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAutomationPolicyV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        return getAutomationPolicyV01RequestCreation(authorization);
    }

    /**
     * List blocked publisher namespaces
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return NamespaceBlockListBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec listNamespaceBlocksV0RequestCreation(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling listNamespaceBlocksV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<NamespaceBlockListBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/namespace-blocks", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * List blocked publisher namespaces
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return NamespaceBlockListBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public NamespaceBlockListBody listNamespaceBlocksV0(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<NamespaceBlockListBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listNamespaceBlocksV0RequestCreation(authorization).body(localVarReturnType);
    }

    /**
     * List blocked publisher namespaces
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;NamespaceBlockListBody&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<NamespaceBlockListBody> listNamespaceBlocksV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<NamespaceBlockListBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listNamespaceBlocksV0RequestCreation(authorization).toEntity(localVarReturnType);
    }

    /**
     * List blocked publisher namespaces
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec listNamespaceBlocksV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        return listNamespaceBlocksV0RequestCreation(authorization);
    }

    /**
     * List blocked publisher namespaces
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return NamespaceBlockListBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec listNamespaceBlocksV01RequestCreation(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling listNamespaceBlocksV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<NamespaceBlockListBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/namespace-blocks", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * List blocked publisher namespaces
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return NamespaceBlockListBody
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public NamespaceBlockListBody listNamespaceBlocksV01(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<NamespaceBlockListBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listNamespaceBlocksV01RequestCreation(authorization).body(localVarReturnType);
    }

    /**
     * List blocked publisher namespaces
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;NamespaceBlockListBody&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<NamespaceBlockListBody> listNamespaceBlocksV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<NamespaceBlockListBody> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listNamespaceBlocksV01RequestCreation(authorization).toEntity(localVarReturnType);
    }

    /**
     * List blocked publisher namespaces
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec listNamespaceBlocksV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        return listNamespaceBlocksV01RequestCreation(authorization);
    }

    /**
     * List open sweep findings
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param after The after parameter
     * @param limit The limit parameter
     * @param all Include reviewed findings.
     * @return FindingsPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec listSweepFindingsV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long after, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable Boolean all) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling listSweepFindingsV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "all", all));

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<FindingsPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/sweep-findings", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * List open sweep findings
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param after The after parameter
     * @param limit The limit parameter
     * @param all Include reviewed findings.
     * @return FindingsPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public FindingsPage listSweepFindingsV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long after, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable Boolean all) throws RestClientResponseException {
        ParameterizedTypeReference<FindingsPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listSweepFindingsV0RequestCreation(authorization, after, limit, all).body(localVarReturnType);
    }

    /**
     * List open sweep findings
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param after The after parameter
     * @param limit The limit parameter
     * @param all Include reviewed findings.
     * @return ResponseEntity&lt;FindingsPage&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<FindingsPage> listSweepFindingsV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long after, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable Boolean all) throws RestClientResponseException {
        ParameterizedTypeReference<FindingsPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listSweepFindingsV0RequestCreation(authorization, after, limit, all).toEntity(localVarReturnType);
    }

    /**
     * List open sweep findings
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param after The after parameter
     * @param limit The limit parameter
     * @param all Include reviewed findings.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec listSweepFindingsV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long after, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable Boolean all) throws RestClientResponseException {
        return listSweepFindingsV0RequestCreation(authorization, after, limit, all);
    }

    /**
     * List open sweep findings
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param after The after parameter
     * @param limit The limit parameter
     * @param all Include reviewed findings.
     * @return FindingsPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec listSweepFindingsV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long after, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable Boolean all) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling listSweepFindingsV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "all", all));

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<FindingsPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/sweep-findings", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * List open sweep findings
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param after The after parameter
     * @param limit The limit parameter
     * @param all Include reviewed findings.
     * @return FindingsPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public FindingsPage listSweepFindingsV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long after, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable Boolean all) throws RestClientResponseException {
        ParameterizedTypeReference<FindingsPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listSweepFindingsV01RequestCreation(authorization, after, limit, all).body(localVarReturnType);
    }

    /**
     * List open sweep findings
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param after The after parameter
     * @param limit The limit parameter
     * @param all Include reviewed findings.
     * @return ResponseEntity&lt;FindingsPage&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<FindingsPage> listSweepFindingsV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long after, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable Boolean all) throws RestClientResponseException {
        ParameterizedTypeReference<FindingsPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return listSweepFindingsV01RequestCreation(authorization, after, limit, all).toEntity(localVarReturnType);
    }

    /**
     * List open sweep findings
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param after The after parameter
     * @param limit The limit parameter
     * @param all Include reviewed findings.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec listSweepFindingsV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long after, @jakarta.annotation.Nullable Long limit, @jakarta.annotation.Nullable Boolean all) throws RestClientResponseException {
        return listSweepFindingsV01RequestCreation(authorization, after, limit, all);
    }

    /**
     * Read moderation history
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param findingId Show previous decisions for this finding.
     * @param before The before parameter
     * @param limit The limit parameter
     * @return HistoryPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec moderationHistoryV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long findingId, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling moderationHistoryV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "findingId", findingId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<HistoryPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/moderation-history", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read moderation history
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param findingId Show previous decisions for this finding.
     * @param before The before parameter
     * @param limit The limit parameter
     * @return HistoryPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public HistoryPage moderationHistoryV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long findingId, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        ParameterizedTypeReference<HistoryPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return moderationHistoryV0RequestCreation(authorization, findingId, before, limit).body(localVarReturnType);
    }

    /**
     * Read moderation history
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param findingId Show previous decisions for this finding.
     * @param before The before parameter
     * @param limit The limit parameter
     * @return ResponseEntity&lt;HistoryPage&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<HistoryPage> moderationHistoryV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long findingId, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        ParameterizedTypeReference<HistoryPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return moderationHistoryV0RequestCreation(authorization, findingId, before, limit).toEntity(localVarReturnType);
    }

    /**
     * Read moderation history
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param findingId Show previous decisions for this finding.
     * @param before The before parameter
     * @param limit The limit parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec moderationHistoryV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long findingId, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        return moderationHistoryV0RequestCreation(authorization, findingId, before, limit);
    }

    /**
     * Read moderation history
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param findingId Show previous decisions for this finding.
     * @param before The before parameter
     * @param limit The limit parameter
     * @return HistoryPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec moderationHistoryV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long findingId, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling moderationHistoryV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "findingId", findingId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<HistoryPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/moderation-history", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read moderation history
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param findingId Show previous decisions for this finding.
     * @param before The before parameter
     * @param limit The limit parameter
     * @return HistoryPage
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public HistoryPage moderationHistoryV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long findingId, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        ParameterizedTypeReference<HistoryPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return moderationHistoryV01RequestCreation(authorization, findingId, before, limit).body(localVarReturnType);
    }

    /**
     * Read moderation history
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param findingId Show previous decisions for this finding.
     * @param before The before parameter
     * @param limit The limit parameter
     * @return ResponseEntity&lt;HistoryPage&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<HistoryPage> moderationHistoryV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long findingId, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        ParameterizedTypeReference<HistoryPage> localVarReturnType = new ParameterizedTypeReference<>() {};
        return moderationHistoryV01RequestCreation(authorization, findingId, before, limit).toEntity(localVarReturnType);
    }

    /**
     * Read moderation history
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param findingId Show previous decisions for this finding.
     * @param before The before parameter
     * @param limit The limit parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec moderationHistoryV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nullable Long findingId, @jakarta.annotation.Nullable Long before, @jakarta.annotation.Nullable Long limit) throws RestClientResponseException {
        return moderationHistoryV01RequestCreation(authorization, findingId, before, limit);
    }

    /**
     * Record findings from a sweep
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param observeInputBody The observeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec observeSweepFindingsV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ObserveInputBody observeInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling observeSweepFindingsV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'observeInputBody' is set
        if (observeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'observeInputBody' when calling observeSweepFindingsV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/sweep-findings", HttpMethod.POST, pathParams, localVarQueryParams, observeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Record findings from a sweep
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param observeInputBody The observeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void observeSweepFindingsV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ObserveInputBody observeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        observeSweepFindingsV0RequestCreation(authorization, observeInputBody).body(localVarReturnType);
    }

    /**
     * Record findings from a sweep
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param observeInputBody The observeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> observeSweepFindingsV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ObserveInputBody observeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return observeSweepFindingsV0RequestCreation(authorization, observeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Record findings from a sweep
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param observeInputBody The observeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec observeSweepFindingsV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ObserveInputBody observeInputBody) throws RestClientResponseException {
        return observeSweepFindingsV0RequestCreation(authorization, observeInputBody);
    }

    /**
     * Record findings from a sweep
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param observeInputBody The observeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec observeSweepFindingsV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ObserveInputBody observeInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling observeSweepFindingsV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'observeInputBody' is set
        if (observeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'observeInputBody' when calling observeSweepFindingsV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/sweep-findings", HttpMethod.POST, pathParams, localVarQueryParams, observeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Record findings from a sweep
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param observeInputBody The observeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void observeSweepFindingsV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ObserveInputBody observeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        observeSweepFindingsV01RequestCreation(authorization, observeInputBody).body(localVarReturnType);
    }

    /**
     * Record findings from a sweep
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param observeInputBody The observeInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> observeSweepFindingsV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ObserveInputBody observeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return observeSweepFindingsV01RequestCreation(authorization, observeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Record findings from a sweep
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param observeInputBody The observeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec observeSweepFindingsV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull ObserveInputBody observeInputBody) throws RestClientResponseException {
        return observeSweepFindingsV01RequestCreation(authorization, observeInputBody);
    }

    /**
     * Preview or apply removal of one exact package reference
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param removalInputBody The removalInputBody parameter
     * @return RemovalPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec removePackageReferenceV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RemovalInputBody removalInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling removePackageReferenceV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'removalInputBody' is set
        if (removalInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'removalInputBody' when calling removePackageReferenceV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<RemovalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/package-removal", HttpMethod.POST, pathParams, localVarQueryParams, removalInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Preview or apply removal of one exact package reference
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param removalInputBody The removalInputBody parameter
     * @return RemovalPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RemovalPreview removePackageReferenceV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RemovalInputBody removalInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<RemovalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return removePackageReferenceV0RequestCreation(authorization, removalInputBody).body(localVarReturnType);
    }

    /**
     * Preview or apply removal of one exact package reference
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param removalInputBody The removalInputBody parameter
     * @return ResponseEntity&lt;RemovalPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RemovalPreview> removePackageReferenceV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RemovalInputBody removalInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<RemovalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return removePackageReferenceV0RequestCreation(authorization, removalInputBody).toEntity(localVarReturnType);
    }

    /**
     * Preview or apply removal of one exact package reference
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param removalInputBody The removalInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec removePackageReferenceV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RemovalInputBody removalInputBody) throws RestClientResponseException {
        return removePackageReferenceV0RequestCreation(authorization, removalInputBody);
    }

    /**
     * Preview or apply removal of one exact package reference
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param removalInputBody The removalInputBody parameter
     * @return RemovalPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec removePackageReferenceV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RemovalInputBody removalInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling removePackageReferenceV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'removalInputBody' is set
        if (removalInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'removalInputBody' when calling removePackageReferenceV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<RemovalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/package-removal", HttpMethod.POST, pathParams, localVarQueryParams, removalInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Preview or apply removal of one exact package reference
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param removalInputBody The removalInputBody parameter
     * @return RemovalPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public RemovalPreview removePackageReferenceV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RemovalInputBody removalInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<RemovalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return removePackageReferenceV01RequestCreation(authorization, removalInputBody).body(localVarReturnType);
    }

    /**
     * Preview or apply removal of one exact package reference
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param removalInputBody The removalInputBody parameter
     * @return ResponseEntity&lt;RemovalPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<RemovalPreview> removePackageReferenceV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RemovalInputBody removalInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<RemovalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return removePackageReferenceV01RequestCreation(authorization, removalInputBody).toEntity(localVarReturnType);
    }

    /**
     * Preview or apply removal of one exact package reference
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param removalInputBody The removalInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec removePackageReferenceV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RemovalInputBody removalInputBody) throws RestClientResponseException {
        return removePackageReferenceV01RequestCreation(authorization, removalInputBody);
    }

    /**
     * Record a decision on the reviewed evidence
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param reviewInputBody The reviewInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec reviewSweepFindingV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ReviewInputBody reviewInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling reviewSweepFindingV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling reviewSweepFindingV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'reviewInputBody' is set
        if (reviewInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'reviewInputBody' when calling reviewSweepFindingV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/sweep-findings/{id}/review", HttpMethod.POST, pathParams, localVarQueryParams, reviewInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Record a decision on the reviewed evidence
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param reviewInputBody The reviewInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void reviewSweepFindingV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ReviewInputBody reviewInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        reviewSweepFindingV0RequestCreation(authorization, id, reviewInputBody).body(localVarReturnType);
    }

    /**
     * Record a decision on the reviewed evidence
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param reviewInputBody The reviewInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> reviewSweepFindingV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ReviewInputBody reviewInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return reviewSweepFindingV0RequestCreation(authorization, id, reviewInputBody).toEntity(localVarReturnType);
    }

    /**
     * Record a decision on the reviewed evidence
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param reviewInputBody The reviewInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec reviewSweepFindingV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ReviewInputBody reviewInputBody) throws RestClientResponseException {
        return reviewSweepFindingV0RequestCreation(authorization, id, reviewInputBody);
    }

    /**
     * Record a decision on the reviewed evidence
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param reviewInputBody The reviewInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec reviewSweepFindingV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ReviewInputBody reviewInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling reviewSweepFindingV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling reviewSweepFindingV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'reviewInputBody' is set
        if (reviewInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'reviewInputBody' when calling reviewSweepFindingV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/sweep-findings/{id}/review", HttpMethod.POST, pathParams, localVarQueryParams, reviewInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Record a decision on the reviewed evidence
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param reviewInputBody The reviewInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void reviewSweepFindingV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ReviewInputBody reviewInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        reviewSweepFindingV01RequestCreation(authorization, id, reviewInputBody).body(localVarReturnType);
    }

    /**
     * Record a decision on the reviewed evidence
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param reviewInputBody The reviewInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> reviewSweepFindingV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ReviewInputBody reviewInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return reviewSweepFindingV01RequestCreation(authorization, id, reviewInputBody).toEntity(localVarReturnType);
    }

    /**
     * Record a decision on the reviewed evidence
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param reviewInputBody The reviewInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec reviewSweepFindingV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull ReviewInputBody reviewInputBody) throws RestClientResponseException {
        return reviewSweepFindingV01RequestCreation(authorization, id, reviewInputBody);
    }

    /**
     * Change one moderation switch at the reviewed revision
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param ruleInputBody The ruleInputBody parameter
     * @return AutomationPolicy
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setAutomationPolicyV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RuleInputBody ruleInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling setAutomationPolicyV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'ruleInputBody' is set
        if (ruleInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'ruleInputBody' when calling setAutomationPolicyV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/automation-policy", HttpMethod.POST, pathParams, localVarQueryParams, ruleInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Change one moderation switch at the reviewed revision
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param ruleInputBody The ruleInputBody parameter
     * @return AutomationPolicy
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public AutomationPolicy setAutomationPolicyV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RuleInputBody ruleInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setAutomationPolicyV0RequestCreation(authorization, ruleInputBody).body(localVarReturnType);
    }

    /**
     * Change one moderation switch at the reviewed revision
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param ruleInputBody The ruleInputBody parameter
     * @return ResponseEntity&lt;AutomationPolicy&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<AutomationPolicy> setAutomationPolicyV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RuleInputBody ruleInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setAutomationPolicyV0RequestCreation(authorization, ruleInputBody).toEntity(localVarReturnType);
    }

    /**
     * Change one moderation switch at the reviewed revision
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param ruleInputBody The ruleInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setAutomationPolicyV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RuleInputBody ruleInputBody) throws RestClientResponseException {
        return setAutomationPolicyV0RequestCreation(authorization, ruleInputBody);
    }

    /**
     * Change one moderation switch at the reviewed revision
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param ruleInputBody The ruleInputBody parameter
     * @return AutomationPolicy
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec setAutomationPolicyV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RuleInputBody ruleInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling setAutomationPolicyV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'ruleInputBody' is set
        if (ruleInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'ruleInputBody' when calling setAutomationPolicyV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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

        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/automation-policy", HttpMethod.POST, pathParams, localVarQueryParams, ruleInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Change one moderation switch at the reviewed revision
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param ruleInputBody The ruleInputBody parameter
     * @return AutomationPolicy
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public AutomationPolicy setAutomationPolicyV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RuleInputBody ruleInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setAutomationPolicyV01RequestCreation(authorization, ruleInputBody).body(localVarReturnType);
    }

    /**
     * Change one moderation switch at the reviewed revision
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param ruleInputBody The ruleInputBody parameter
     * @return ResponseEntity&lt;AutomationPolicy&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<AutomationPolicy> setAutomationPolicyV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RuleInputBody ruleInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<AutomationPolicy> localVarReturnType = new ParameterizedTypeReference<>() {};
        return setAutomationPolicyV01RequestCreation(authorization, ruleInputBody).toEntity(localVarReturnType);
    }

    /**
     * Change one moderation switch at the reviewed revision
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param ruleInputBody The ruleInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec setAutomationPolicyV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull RuleInputBody ruleInputBody) throws RestClientResponseException {
        return setAutomationPolicyV01RequestCreation(authorization, ruleInputBody);
    }

    /**
     * Preview or apply a stale finding dismissal
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param inputBody The inputBody parameter
     * @return DismissalPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec sweepDismissalV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull InputBody inputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling sweepDismissalV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling sweepDismissalV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'inputBody' is set
        if (inputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'inputBody' when calling sweepDismissalV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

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

        ParameterizedTypeReference<DismissalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/sweep-findings/{id}/dismissal", HttpMethod.POST, pathParams, localVarQueryParams, inputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Preview or apply a stale finding dismissal
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param inputBody The inputBody parameter
     * @return DismissalPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DismissalPreview sweepDismissalV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull InputBody inputBody) throws RestClientResponseException {
        ParameterizedTypeReference<DismissalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return sweepDismissalV0RequestCreation(authorization, id, inputBody).body(localVarReturnType);
    }

    /**
     * Preview or apply a stale finding dismissal
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param inputBody The inputBody parameter
     * @return ResponseEntity&lt;DismissalPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DismissalPreview> sweepDismissalV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull InputBody inputBody) throws RestClientResponseException {
        ParameterizedTypeReference<DismissalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return sweepDismissalV0RequestCreation(authorization, id, inputBody).toEntity(localVarReturnType);
    }

    /**
     * Preview or apply a stale finding dismissal
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param inputBody The inputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec sweepDismissalV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull InputBody inputBody) throws RestClientResponseException {
        return sweepDismissalV0RequestCreation(authorization, id, inputBody);
    }

    /**
     * Preview or apply a stale finding dismissal
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param inputBody The inputBody parameter
     * @return DismissalPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec sweepDismissalV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull InputBody inputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling sweepDismissalV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling sweepDismissalV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'inputBody' is set
        if (inputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'inputBody' when calling sweepDismissalV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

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

        ParameterizedTypeReference<DismissalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/sweep-findings/{id}/dismissal", HttpMethod.POST, pathParams, localVarQueryParams, inputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Preview or apply a stale finding dismissal
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param inputBody The inputBody parameter
     * @return DismissalPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DismissalPreview sweepDismissalV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull InputBody inputBody) throws RestClientResponseException {
        ParameterizedTypeReference<DismissalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return sweepDismissalV01RequestCreation(authorization, id, inputBody).body(localVarReturnType);
    }

    /**
     * Preview or apply a stale finding dismissal
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param inputBody The inputBody parameter
     * @return ResponseEntity&lt;DismissalPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DismissalPreview> sweepDismissalV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull InputBody inputBody) throws RestClientResponseException {
        ParameterizedTypeReference<DismissalPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return sweepDismissalV01RequestCreation(authorization, id, inputBody).toEntity(localVarReturnType);
    }

    /**
     * Preview or apply a stale finding dismissal
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param id The id parameter
     * @param inputBody The inputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec sweepDismissalV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull InputBody inputBody) throws RestClientResponseException {
        return sweepDismissalV01RequestCreation(authorization, id, inputBody);
    }

    /**
     * Read the latest automatic moderation preview
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return SweepPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec sweepPreviewV0RequestCreation(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling sweepPreviewV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<SweepPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/sweep-preview", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read the latest automatic moderation preview
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return SweepPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public SweepPreview sweepPreviewV0(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<SweepPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return sweepPreviewV0RequestCreation(authorization).body(localVarReturnType);
    }

    /**
     * Read the latest automatic moderation preview
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;SweepPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<SweepPreview> sweepPreviewV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<SweepPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return sweepPreviewV0RequestCreation(authorization).toEntity(localVarReturnType);
    }

    /**
     * Read the latest automatic moderation preview
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec sweepPreviewV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        return sweepPreviewV0RequestCreation(authorization);
    }

    /**
     * Read the latest automatic moderation preview
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return SweepPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec sweepPreviewV01RequestCreation(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling sweepPreviewV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<SweepPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/sweep-preview", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Read the latest automatic moderation preview
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return SweepPreview
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public SweepPreview sweepPreviewV01(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<SweepPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return sweepPreviewV01RequestCreation(authorization).body(localVarReturnType);
    }

    /**
     * Read the latest automatic moderation preview
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseEntity&lt;SweepPreview&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<SweepPreview> sweepPreviewV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        ParameterizedTypeReference<SweepPreview> localVarReturnType = new ParameterizedTypeReference<>() {};
        return sweepPreviewV01RequestCreation(authorization).toEntity(localVarReturnType);
    }

    /**
     * Read the latest automatic moderation preview
     * 
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec sweepPreviewV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization) throws RestClientResponseException {
        return sweepPreviewV01RequestCreation(authorization);
    }

    /**
     * Unblock a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec unblockNamespaceV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling unblockNamespaceV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'namespace' is set
        if (namespace == null) {
            throw new RestClientResponseException("Missing the required parameter 'namespace' when calling unblockNamespaceV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("namespace", namespace);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));
        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/namespace-blocks/{namespace}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Unblock a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void unblockNamespaceV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        unblockNamespaceV0RequestCreation(authorization, namespace, xModerationReason).body(localVarReturnType);
    }

    /**
     * Unblock a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> unblockNamespaceV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return unblockNamespaceV0RequestCreation(authorization, namespace, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Unblock a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec unblockNamespaceV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return unblockNamespaceV0RequestCreation(authorization, namespace, xModerationReason);
    }

    /**
     * Unblock a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec unblockNamespaceV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling unblockNamespaceV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'namespace' is set
        if (namespace == null) {
            throw new RestClientResponseException("Missing the required parameter 'namespace' when calling unblockNamespaceV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("namespace", namespace);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));
        if (xModerationReason != null) {
            headerParams.add("X-Moderation-Reason", apiClient.parameterToString(xModerationReason));
        }

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/namespace-blocks/{namespace}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Unblock a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void unblockNamespaceV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        unblockNamespaceV01RequestCreation(authorization, namespace, xModerationReason).body(localVarReturnType);
    }

    /**
     * Unblock a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> unblockNamespaceV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return unblockNamespaceV01RequestCreation(authorization, namespace, xModerationReason).toEntity(localVarReturnType);
    }

    /**
     * Unblock a publisher namespace
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param namespace Publisher namespace, e.g. io.github.example
     * @param xModerationReason The xModerationReason parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec unblockNamespaceV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull String namespace, @jakarta.annotation.Nullable String xModerationReason) throws RestClientResponseException {
        return unblockNamespaceV01RequestCreation(authorization, namespace, xModerationReason);
    }

    /**
     * Reverse one unchanged action and reopen the finding for manual review
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param undoInputBody The undoInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec undoAutomationV0RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull UndoInputBody undoInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling undoAutomationV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'undoInputBody' is set
        if (undoInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'undoInputBody' when calling undoAutomationV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/admin/automation-undo", HttpMethod.POST, pathParams, localVarQueryParams, undoInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Reverse one unchanged action and reopen the finding for manual review
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param undoInputBody The undoInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void undoAutomationV0(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull UndoInputBody undoInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        undoAutomationV0RequestCreation(authorization, undoInputBody).body(localVarReturnType);
    }

    /**
     * Reverse one unchanged action and reopen the finding for manual review
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param undoInputBody The undoInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> undoAutomationV0WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull UndoInputBody undoInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return undoAutomationV0RequestCreation(authorization, undoInputBody).toEntity(localVarReturnType);
    }

    /**
     * Reverse one unchanged action and reopen the finding for manual review
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param undoInputBody The undoInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec undoAutomationV0WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull UndoInputBody undoInputBody) throws RestClientResponseException {
        return undoAutomationV0RequestCreation(authorization, undoInputBody);
    }

    /**
     * Reverse one unchanged action and reopen the finding for manual review
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param undoInputBody The undoInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec undoAutomationV01RequestCreation(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull UndoInputBody undoInputBody) throws RestClientResponseException {
        // verify the required parameter 'authorization' is set
        if (authorization == null) {
            throw new RestClientResponseException("Missing the required parameter 'authorization' when calling undoAutomationV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'undoInputBody' is set
        if (undoInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'undoInputBody' when calling undoAutomationV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        headerParams.add("Authorization", apiClient.parameterToString(authorization));

        final String[] localVarAccepts = { 
            "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/admin/automation-undo", HttpMethod.POST, pathParams, localVarQueryParams, undoInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Reverse one unchanged action and reopen the finding for manual review
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param undoInputBody The undoInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void undoAutomationV01(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull UndoInputBody undoInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        undoAutomationV01RequestCreation(authorization, undoInputBody).body(localVarReturnType);
    }

    /**
     * Reverse one unchanged action and reopen the finding for manual review
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param undoInputBody The undoInputBody parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> undoAutomationV01WithHttpInfo(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull UndoInputBody undoInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return undoAutomationV01RequestCreation(authorization, undoInputBody).toEntity(localVarReturnType);
    }

    /**
     * Reverse one unchanged action and reopen the finding for manual review
     * 
     * <p><b>204</b> - No Content
     * <p><b>0</b> - Error
     * @param authorization The authorization parameter
     * @param undoInputBody The undoInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec undoAutomationV01WithResponseSpec(@jakarta.annotation.Nonnull String authorization, @jakarta.annotation.Nonnull UndoInputBody undoInputBody) throws RestClientResponseException {
        return undoAutomationV01RequestCreation(authorization, undoInputBody);
    }
}
