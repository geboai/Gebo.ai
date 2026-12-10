package gebo.microservices.api.client.brain.api;

import gebo.microservices.api.client.brain.invoker.ApiClient;

import gebo.microservices.api.client.brain.model.JinferCachedModel;
import gebo.microservices.api.client.brain.model.JinferCatalogModel;
import gebo.microservices.api.client.brain.model.JinferDownloadRequest;
import gebo.microservices.api.client.brain.model.JinferDownloadStatus;
import gebo.microservices.api.client.brain.model.JinferRuntimeInfo;
import gebo.microservices.api.client.brain.model.OperationStatusBoolean;
import gebo.microservices.api.client.brain.model.OperationStatusJinferDownloadStatus;
import gebo.microservices.api.client.brain.model.OperationStatusJinferHubSearchPage;
import gebo.microservices.api.client.brain.model.OperationStatusJinferRemoteModelInfo;
import gebo.microservices.api.client.brain.model.OperationStatusListJinferModelCompanion;
import gebo.microservices.api.client.brain.model.OperationStatusListJinferRemoteFile;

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

@javax.annotation.Generated(value = "io.swagger.codegen.v3.generators.java.JavaClientCodegen", date = "2026-12-10T13:02:11.811339600+01:00[Europe/Rome]")

public class JinferModelsHubControllerApi {
    private ApiClient apiClient;

     public JinferModelsHubControllerApi() {
        this(new ApiClient());
    }
    public JinferModelsHubControllerApi(ApiClient apiClient) {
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
     * @param kind  (required)
     * @param ref  (required)
     * @param secretCode  (optional)
     * @return OperationStatusJinferRemoteModelInfo
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public OperationStatusJinferRemoteModelInfo describeJinferModel(String kind, String ref, String secretCode) throws RestClientException {
        return describeJinferModelWithHttpInfo(kind, ref, secretCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (required)
     * @param ref  (required)
     * @param secretCode  (optional)
     * @return ResponseEntity&lt;OperationStatusJinferRemoteModelInfo&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<OperationStatusJinferRemoteModelInfo> describeJinferModelWithHttpInfo(String kind, String ref, String secretCode) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'kind' is set
        if (kind == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'kind' when calling describeJinferModel");
        }
        // verify the required parameter 'ref' is set
        if (ref == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'ref' when calling describeJinferModel");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/describeJinferModel").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "kind", kind));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "ref", ref));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "secretCode", secretCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<OperationStatusJinferRemoteModelInfo> returnType = new ParameterizedTypeReference<OperationStatusJinferRemoteModelInfo>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return OperationStatusListJinferModelCompanion
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public OperationStatusListJinferModelCompanion describeJinferModelCompanions(JinferDownloadRequest body) throws RestClientException {
        return describeJinferModelCompanionsWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;OperationStatusListJinferModelCompanion&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<OperationStatusListJinferModelCompanion> describeJinferModelCompanionsWithHttpInfo(JinferDownloadRequest body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling describeJinferModelCompanions");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/describeJinferModelCompanions").build().toUriString();
        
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

        ParameterizedTypeReference<OperationStatusListJinferModelCompanion> returnType = new ParameterizedTypeReference<OperationStatusListJinferModelCompanion>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (optional)
     * @return List&lt;JinferCachedModel&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<JinferCachedModel> getJinferCachedModels(String kind) throws RestClientException {
        return getJinferCachedModelsWithHttpInfo(kind).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (optional)
     * @return ResponseEntity&lt;List&lt;JinferCachedModel&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<JinferCachedModel>> getJinferCachedModelsWithHttpInfo(String kind) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/getJinferCachedModels").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "kind", kind));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<JinferCachedModel>> returnType = new ParameterizedTypeReference<List<JinferCachedModel>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (optional)
     * @return List&lt;JinferCatalogModel&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<JinferCatalogModel> getJinferCatalogModels(String kind) throws RestClientException {
        return getJinferCatalogModelsWithHttpInfo(kind).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (optional)
     * @return ResponseEntity&lt;List&lt;JinferCatalogModel&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<JinferCatalogModel>> getJinferCatalogModelsWithHttpInfo(String kind) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/getJinferCatalogModels").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "kind", kind));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<JinferCatalogModel>> returnType = new ParameterizedTypeReference<List<JinferCatalogModel>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (required)
     * @param ref  (required)
     * @return JinferDownloadStatus
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public JinferDownloadStatus getJinferDownloadStatus(String kind, String ref) throws RestClientException {
        return getJinferDownloadStatusWithHttpInfo(kind, ref).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (required)
     * @param ref  (required)
     * @return ResponseEntity&lt;JinferDownloadStatus&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<JinferDownloadStatus> getJinferDownloadStatusWithHttpInfo(String kind, String ref) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'kind' is set
        if (kind == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'kind' when calling getJinferDownloadStatus");
        }
        // verify the required parameter 'ref' is set
        if (ref == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'ref' when calling getJinferDownloadStatus");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/getJinferDownloadStatus").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "kind", kind));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "ref", ref));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<JinferDownloadStatus> returnType = new ParameterizedTypeReference<JinferDownloadStatus>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return List&lt;JinferDownloadStatus&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<JinferDownloadStatus> getJinferDownloads() throws RestClientException {
        return getJinferDownloadsWithHttpInfo().getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return ResponseEntity&lt;List&lt;JinferDownloadStatus&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<JinferDownloadStatus>> getJinferDownloadsWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/getJinferDownloads").build().toUriString();
        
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

        ParameterizedTypeReference<List<JinferDownloadStatus>> returnType = new ParameterizedTypeReference<List<JinferDownloadStatus>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (required)
     * @param repository  (required)
     * @param secretCode  (optional)
     * @return OperationStatusListJinferRemoteFile
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public OperationStatusListJinferRemoteFile getJinferRepositoryFiles(String kind, String repository, String secretCode) throws RestClientException {
        return getJinferRepositoryFilesWithHttpInfo(kind, repository, secretCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (required)
     * @param repository  (required)
     * @param secretCode  (optional)
     * @return ResponseEntity&lt;OperationStatusListJinferRemoteFile&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<OperationStatusListJinferRemoteFile> getJinferRepositoryFilesWithHttpInfo(String kind, String repository, String secretCode) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'kind' is set
        if (kind == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'kind' when calling getJinferRepositoryFiles");
        }
        // verify the required parameter 'repository' is set
        if (repository == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repository' when calling getJinferRepositoryFiles");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/getJinferRepositoryFiles").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "kind", kind));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "repository", repository));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "secretCode", secretCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<OperationStatusListJinferRemoteFile> returnType = new ParameterizedTypeReference<OperationStatusListJinferRemoteFile>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return JinferRuntimeInfo
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public JinferRuntimeInfo getJinferRuntimeInfo() throws RestClientException {
        return getJinferRuntimeInfoWithHttpInfo().getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @return ResponseEntity&lt;JinferRuntimeInfo&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<JinferRuntimeInfo> getJinferRuntimeInfoWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/getJinferRuntimeInfo").build().toUriString();
        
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

        ParameterizedTypeReference<JinferRuntimeInfo> returnType = new ParameterizedTypeReference<JinferRuntimeInfo>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return OperationStatusBoolean
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public OperationStatusBoolean removeJinferCachedModel(JinferDownloadRequest body) throws RestClientException {
        return removeJinferCachedModelWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;OperationStatusBoolean&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<OperationStatusBoolean> removeJinferCachedModelWithHttpInfo(JinferDownloadRequest body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling removeJinferCachedModel");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/removeJinferCachedModel").build().toUriString();
        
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

        ParameterizedTypeReference<OperationStatusBoolean> returnType = new ParameterizedTypeReference<OperationStatusBoolean>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (required)
     * @param filter  (optional)
     * @param page  (optional, default to 0)
     * @param secretCode  (optional)
     * @return OperationStatusJinferHubSearchPage
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public OperationStatusJinferHubSearchPage searchJinferHubModels(String kind, String filter, Integer page, String secretCode) throws RestClientException {
        return searchJinferHubModelsWithHttpInfo(kind, filter, page, secretCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param kind  (required)
     * @param filter  (optional)
     * @param page  (optional, default to 0)
     * @param secretCode  (optional)
     * @return ResponseEntity&lt;OperationStatusJinferHubSearchPage&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<OperationStatusJinferHubSearchPage> searchJinferHubModelsWithHttpInfo(String kind, String filter, Integer page, String secretCode) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'kind' is set
        if (kind == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'kind' when calling searchJinferHubModels");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/searchJinferHubModels").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "kind", kind));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "filter", filter));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "secretCode", secretCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<OperationStatusJinferHubSearchPage> returnType = new ParameterizedTypeReference<OperationStatusJinferHubSearchPage>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return OperationStatusJinferDownloadStatus
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public OperationStatusJinferDownloadStatus startJinferDownload(JinferDownloadRequest body) throws RestClientException {
        return startJinferDownloadWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;OperationStatusJinferDownloadStatus&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<OperationStatusJinferDownloadStatus> startJinferDownloadWithHttpInfo(JinferDownloadRequest body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling startJinferDownload");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/JinferModelsHubController/startJinferDownload").build().toUriString();
        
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

        ParameterizedTypeReference<OperationStatusJinferDownloadStatus> returnType = new ParameterizedTypeReference<OperationStatusJinferDownloadStatus>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
