package gebo.microservices.api.client.brain.api;

import gebo.microservices.api.client.brain.invoker.ApiClient;

import gebo.microservices.api.client.brain.model.AllowedPromptPlaceholders;
import gebo.microservices.api.client.brain.model.GPromptTemplateConfig;
import gebo.microservices.api.client.brain.model.GPromptTemplateLightView;
import gebo.microservices.api.client.brain.model.GPromptUseInfo;
import gebo.microservices.api.client.brain.model.KnownPromptPlaceholders;
import gebo.microservices.api.client.brain.model.OperationStatusGPromptTemplateConfig;
import gebo.microservices.api.client.brain.model.PromptFilter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@javax.annotation.Generated(value = "io.swagger.codegen.v3.generators.java.JavaClientCodegen", date = "2026-12-13T21:55:11.447727900+01:00[Europe/Rome]")

public class GeboAdminPromptsControllerApi {
    private ApiClient apiClient;

     public GeboAdminPromptsControllerApi() {
        this(new ApiClient());
    }
    public GeboAdminPromptsControllerApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param code  (required)
     * @param promptUse  (required)
     * @return OperationStatusGPromptTemplateConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public OperationStatusGPromptTemplateConfig copyPromptConfig(String code, String promptUse) throws RestClientException {
        return copyPromptConfigWithHttpInfo(code, promptUse).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param code  (required)
     * @param promptUse  (required)
     * @return ResponseEntity&lt;OperationStatusGPromptTemplateConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<OperationStatusGPromptTemplateConfig> copyPromptConfigWithHttpInfo(String code, String promptUse) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'code' is set
        if (code == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'code' when calling copyPromptConfig");
        }
        // verify the required parameter 'promptUse' is set
        if (promptUse == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'promptUse' when calling copyPromptConfig");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/copyPromptConfig").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "code", code));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "promptUse", promptUse));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<OperationStatusGPromptTemplateConfig> returnType = new ParameterizedTypeReference<OperationStatusGPromptTemplateConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public void deletePromptConfig(GPromptTemplateConfig body) throws RestClientException {
        deletePromptConfigWithHttpInfo(body);
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deletePromptConfigWithHttpInfo(GPromptTemplateConfig body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling deletePromptConfig");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/deletePromptConfig").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param useCode  (required)
     * @return GPromptUseInfo
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GPromptUseInfo findGPromptUseInfoByUseCode(String useCode) throws RestClientException {
        return findGPromptUseInfoByUseCodeWithHttpInfo(useCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param useCode  (required)
     * @return ResponseEntity&lt;GPromptUseInfo&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GPromptUseInfo> findGPromptUseInfoByUseCodeWithHttpInfo(String useCode) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'useCode' is set
        if (useCode == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'useCode' when calling findGPromptUseInfoByUseCode");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/findGPromptUseInfoByUseCode").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "useCode", useCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<GPromptUseInfo> returnType = new ParameterizedTypeReference<GPromptUseInfo>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param agentId  (required)
     * @return List&lt;GPromptTemplateConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<GPromptTemplateConfig> findPromptConfigByAgentId(String agentId) throws RestClientException {
        return findPromptConfigByAgentIdWithHttpInfo(agentId).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param agentId  (required)
     * @return ResponseEntity&lt;List&lt;GPromptTemplateConfig&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<GPromptTemplateConfig>> findPromptConfigByAgentIdWithHttpInfo(String agentId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'agentId' is set
        if (agentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'agentId' when calling findPromptConfigByAgentId");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/findPromptConfigByAgentId").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "agentId", agentId));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<GPromptTemplateConfig>> returnType = new ParameterizedTypeReference<List<GPromptTemplateConfig>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param code  (required)
     * @return GPromptTemplateConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GPromptTemplateConfig findPromptConfigByCode(String code) throws RestClientException {
        return findPromptConfigByCodeWithHttpInfo(code).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param code  (required)
     * @return ResponseEntity&lt;GPromptTemplateConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GPromptTemplateConfig> findPromptConfigByCodeWithHttpInfo(String code) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'code' is set
        if (code == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'code' when calling findPromptConfigByCode");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/findPromptConfigByCode").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "code", code));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<GPromptTemplateConfig> returnType = new ParameterizedTypeReference<GPromptTemplateConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return List&lt;GPromptTemplateLightView&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<GPromptTemplateLightView> getAllPromptConfigsLightList() throws RestClientException {
        return getAllPromptConfigsLightListWithHttpInfo().getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return ResponseEntity&lt;List&lt;GPromptTemplateLightView&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<GPromptTemplateLightView>> getAllPromptConfigsLightListWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/getAllPromptConfigsLightList").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<GPromptTemplateLightView>> returnType = new ParameterizedTypeReference<List<GPromptTemplateLightView>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param promptUse  (required)
     * @param agentPrompt  (optional)
     * @return AllowedPromptPlaceholders
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public AllowedPromptPlaceholders getAllowedPromptPlaceholders(String promptUse, Boolean agentPrompt) throws RestClientException {
        return getAllowedPromptPlaceholdersWithHttpInfo(promptUse, agentPrompt).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param promptUse  (required)
     * @param agentPrompt  (optional)
     * @return ResponseEntity&lt;AllowedPromptPlaceholders&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<AllowedPromptPlaceholders> getAllowedPromptPlaceholdersWithHttpInfo(String promptUse, Boolean agentPrompt) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'promptUse' is set
        if (promptUse == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'promptUse' when calling getAllowedPromptPlaceholders");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/getAllowedPromptPlaceholders").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "promptUse", promptUse));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "agentPrompt", agentPrompt));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<AllowedPromptPlaceholders> returnType = new ParameterizedTypeReference<AllowedPromptPlaceholders>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return KnownPromptPlaceholders
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public KnownPromptPlaceholders getKnownPromptPlaceholders() throws RestClientException {
        return getKnownPromptPlaceholdersWithHttpInfo().getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return ResponseEntity&lt;KnownPromptPlaceholders&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<KnownPromptPlaceholders> getKnownPromptPlaceholdersWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/getKnownPromptPlaceholders").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<KnownPromptPlaceholders> returnType = new ParameterizedTypeReference<KnownPromptPlaceholders>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return List&lt;String&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<String> getPromptCategories() throws RestClientException {
        return getPromptCategoriesWithHttpInfo().getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return ResponseEntity&lt;List&lt;String&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<String>> getPromptCategoriesWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/getPromptCategories").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<String>> returnType = new ParameterizedTypeReference<List<String>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return GPromptTemplateConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GPromptTemplateConfig getPromptConfigByFilter(PromptFilter body) throws RestClientException {
        return getPromptConfigByFilterWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;GPromptTemplateConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GPromptTemplateConfig> getPromptConfigByFilterWithHttpInfo(PromptFilter body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling getPromptConfigByFilter");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/getPromptConfigByFilter").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<GPromptTemplateConfig> returnType = new ParameterizedTypeReference<GPromptTemplateConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return GPromptTemplateConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GPromptTemplateConfig insertPromptConfig(GPromptTemplateConfig body) throws RestClientException {
        return insertPromptConfigWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;GPromptTemplateConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GPromptTemplateConfig> insertPromptConfigWithHttpInfo(GPromptTemplateConfig body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling insertPromptConfig");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/insertPromptConfig").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<GPromptTemplateConfig> returnType = new ParameterizedTypeReference<GPromptTemplateConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return Boolean
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public Boolean isPromptTemplateEditingEnabled() throws RestClientException {
        return isPromptTemplateEditingEnabledWithHttpInfo().getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return ResponseEntity&lt;Boolean&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Boolean> isPromptTemplateEditingEnabledWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/isPromptTemplateEditingEnabled").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<Boolean> returnType = new ParameterizedTypeReference<Boolean>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return GPromptTemplateConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GPromptTemplateConfig updatePromptConfig(GPromptTemplateConfig body) throws RestClientException {
        return updatePromptConfigWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;GPromptTemplateConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GPromptTemplateConfig> updatePromptConfigWithHttpInfo(GPromptTemplateConfig body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling updatePromptConfig");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/GeboAdminPromptsController/updatePromptConfig").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<GPromptTemplateConfig> returnType = new ParameterizedTypeReference<GPromptTemplateConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
