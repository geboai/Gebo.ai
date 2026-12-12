package gebo.microservices.api.client.brain.api;

import gebo.microservices.api.client.brain.invoker.ApiClient;

import gebo.microservices.api.client.brain.model.HumanInTheLoopAnswerAck;
import gebo.microservices.api.client.brain.model.HumanInTheLoopRequestView;
import gebo.microservices.api.client.brain.model.NetworkOfAgentsSuspendedStateReaction;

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

@javax.annotation.Generated(value = "io.swagger.codegen.v3.generators.java.JavaClientCodegen", date = "2026-12-12T14:23:01.991482600+01:00[Europe/Rome]")

public class HumanInTheLoopRequestsControllerApi {
    private ApiClient apiClient;

     public HumanInTheLoopRequestsControllerApi() {
        this(new ApiClient());
    }
    public HumanInTheLoopRequestsControllerApi(ApiClient apiClient) {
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
     * @param blockCode  (required)
     * @param requestId  (optional)
     * @return HumanInTheLoopAnswerAck
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public HumanInTheLoopAnswerAck answer(NetworkOfAgentsSuspendedStateReaction body, String blockCode, String requestId) throws RestClientException {
        return answerWithHttpInfo(body, blockCode, requestId).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @param blockCode  (required)
     * @param requestId  (optional)
     * @return ResponseEntity&lt;HumanInTheLoopAnswerAck&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<HumanInTheLoopAnswerAck> answerWithHttpInfo(NetworkOfAgentsSuspendedStateReaction body, String blockCode, String requestId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling answer");
        }
        // verify the required parameter 'blockCode' is set
        if (blockCode == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'blockCode' when calling answer");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/HumanInTheLoopRequestsController/answer").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "blockCode", blockCode));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "requestId", requestId));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<HumanInTheLoopAnswerAck> returnType = new ParameterizedTypeReference<HumanInTheLoopAnswerAck>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param blockCode  (required)
     * @return HumanInTheLoopRequestView
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public HumanInTheLoopRequestView humanInTheLoopRequest(String blockCode) throws RestClientException {
        return humanInTheLoopRequestWithHttpInfo(blockCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param blockCode  (required)
     * @return ResponseEntity&lt;HumanInTheLoopRequestView&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<HumanInTheLoopRequestView> humanInTheLoopRequestWithHttpInfo(String blockCode) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'blockCode' is set
        if (blockCode == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'blockCode' when calling humanInTheLoopRequest");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/HumanInTheLoopRequestsController/humanInTheLoopRequest").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "blockCode", blockCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<HumanInTheLoopRequestView> returnType = new ParameterizedTypeReference<HumanInTheLoopRequestView>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
