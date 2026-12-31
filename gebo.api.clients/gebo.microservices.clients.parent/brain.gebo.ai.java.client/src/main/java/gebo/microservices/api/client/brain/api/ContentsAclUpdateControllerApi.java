package gebo.microservices.api.client.brain.api;

import gebo.microservices.api.client.brain.invoker.ApiClient;

import gebo.microservices.api.client.brain.model.ContentsAclUpdateJobParam;
import gebo.microservices.api.client.brain.model.ContentsAclUpdateProgress;
import gebo.microservices.api.client.brain.model.ContentsAclUpdateStatus;
import gebo.microservices.api.client.brain.model.GObjectRefGBaseObject;
import gebo.microservices.api.client.brain.model.OperationStatusContentsAclUpdateProgress;
import gebo.microservices.api.client.brain.model.ServerSentEventContentsAclUpdateProgress;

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

@javax.annotation.Generated(value = "io.swagger.codegen.v3.generators.java.JavaClientCodegen", date = "2026-12-31T22:45:13.594083600+01:00[Europe/Rome]")

public class ContentsAclUpdateControllerApi {
    private ApiClient apiClient;

     public ContentsAclUpdateControllerApi() {
        this(new ApiClient());
    }
    public ContentsAclUpdateControllerApi(ApiClient apiClient) {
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
     * @param body  (required)
     * @return ContentsAclUpdateStatus
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ContentsAclUpdateStatus getContentsAclUpdateStatus(GObjectRefGBaseObject body) throws RestClientException {
        return getContentsAclUpdateStatusWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;ContentsAclUpdateStatus&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentsAclUpdateStatus> getContentsAclUpdateStatusWithHttpInfo(GObjectRefGBaseObject body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling getContentsAclUpdateStatus");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/ContentsAclUpdateController/getContentsAclUpdateStatus").build().toUriString();
        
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

        ParameterizedTypeReference<ContentsAclUpdateStatus> returnType = new ParameterizedTypeReference<ContentsAclUpdateStatus>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return OperationStatusContentsAclUpdateProgress
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public OperationStatusContentsAclUpdateProgress startContentsAclUpdate(GObjectRefGBaseObject body) throws RestClientException {
        return startContentsAclUpdateWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;OperationStatusContentsAclUpdateProgress&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<OperationStatusContentsAclUpdateProgress> startContentsAclUpdateWithHttpInfo(GObjectRefGBaseObject body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling startContentsAclUpdate");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/ContentsAclUpdateController/startContentsAclUpdate").build().toUriString();
        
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

        ParameterizedTypeReference<OperationStatusContentsAclUpdateProgress> returnType = new ParameterizedTypeReference<OperationStatusContentsAclUpdateProgress>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ContentsAclUpdateProgress
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ContentsAclUpdateProgress stopContentsAclUpdate(ContentsAclUpdateJobParam body) throws RestClientException {
        return stopContentsAclUpdateWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;ContentsAclUpdateProgress&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ContentsAclUpdateProgress> stopContentsAclUpdateWithHttpInfo(ContentsAclUpdateJobParam body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling stopContentsAclUpdate");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/ContentsAclUpdateController/stopContentsAclUpdate").build().toUriString();
        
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

        ParameterizedTypeReference<ContentsAclUpdateProgress> returnType = new ParameterizedTypeReference<ContentsAclUpdateProgress>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return List&lt;ServerSentEventContentsAclUpdateProgress&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<ServerSentEventContentsAclUpdateProgress> streamContentsAclUpdateProgress(ContentsAclUpdateJobParam body) throws RestClientException {
        return streamContentsAclUpdateProgressWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;List&lt;ServerSentEventContentsAclUpdateProgress&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<ServerSentEventContentsAclUpdateProgress>> streamContentsAclUpdateProgressWithHttpInfo(ContentsAclUpdateJobParam body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling streamContentsAclUpdateProgress");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/admin/ContentsAclUpdateController/streamContentsAclUpdateProgress").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "text/event-stream"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<ServerSentEventContentsAclUpdateProgress>> returnType = new ParameterizedTypeReference<List<ServerSentEventContentsAclUpdateProgress>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
