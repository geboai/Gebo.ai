package gebo.microservices.api.client.brain.api;

import gebo.microservices.api.client.brain.invoker.ApiClient;

import gebo.microservices.api.client.brain.model.ConversationOpening;
import gebo.microservices.api.client.brain.model.GeboChatMessageEnvelope;
import gebo.microservices.api.client.brain.model.GeboChatResponse;
import gebo.microservices.api.client.brain.model.NetworkOfAgentsSuspendedState;
import gebo.microservices.api.client.brain.model.PipelineChatMenu;
import gebo.microservices.api.client.brain.model.PipelineRequestBody;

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

@javax.annotation.Generated(value = "io.swagger.codegen.v3.generators.java.JavaClientCodegen", date = "2026-12-29T13:08:14.166240299+01:00[Europe/Rome]")

public class GeboChatPipelinesControllerApi {
    private ApiClient apiClient;

     public GeboChatPipelinesControllerApi() {
        this(new ApiClient());
    }
    public GeboChatPipelinesControllerApi(ApiClient apiClient) {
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
     * @param pipelineCode  (optional)
     * @return GeboChatResponse
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GeboChatResponse executeChatPipeline(PipelineRequestBody body, String pipelineCode) throws RestClientException {
        return executeChatPipelineWithHttpInfo(body, pipelineCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @param pipelineCode  (optional)
     * @return ResponseEntity&lt;GeboChatResponse&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GeboChatResponse> executeChatPipelineWithHttpInfo(PipelineRequestBody body, String pipelineCode) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling executeChatPipeline");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/executeChatPipeline").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pipelineCode", pipelineCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<GeboChatResponse> returnType = new ParameterizedTypeReference<GeboChatResponse>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return GeboChatResponse
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GeboChatResponse executeDefaultChatPipeline(PipelineRequestBody body) throws RestClientException {
        return executeDefaultChatPipelineWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;GeboChatResponse&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GeboChatResponse> executeDefaultChatPipelineWithHttpInfo(PipelineRequestBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling executeDefaultChatPipeline");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/executeDefaultChatPipeline").build().toUriString();
        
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

        ParameterizedTypeReference<GeboChatResponse> returnType = new ParameterizedTypeReference<GeboChatResponse>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return GeboChatResponse
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GeboChatResponse executeDefaultRespawnAgenticChat(PipelineRequestBody body) throws RestClientException {
        return executeDefaultRespawnAgenticChatWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;GeboChatResponse&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GeboChatResponse> executeDefaultRespawnAgenticChatWithHttpInfo(PipelineRequestBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling executeDefaultRespawnAgenticChat");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/executeDefaultRespawnAgenticChat").build().toUriString();
        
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

        ParameterizedTypeReference<GeboChatResponse> returnType = new ParameterizedTypeReference<GeboChatResponse>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @param pipelineCode  (optional)
     * @return GeboChatResponse
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public GeboChatResponse executeRespawnAgenticChat(PipelineRequestBody body, String pipelineCode) throws RestClientException {
        return executeRespawnAgenticChatWithHttpInfo(body, pipelineCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @param pipelineCode  (optional)
     * @return ResponseEntity&lt;GeboChatResponse&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GeboChatResponse> executeRespawnAgenticChatWithHttpInfo(PipelineRequestBody body, String pipelineCode) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling executeRespawnAgenticChat");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/executeRespawnAgenticChat").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pipelineCode", pipelineCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<GeboChatResponse> returnType = new ParameterizedTypeReference<GeboChatResponse>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param chatProfileCode  (optional)
     * @param pipelineCode  (optional)
     * @param languageCode  (optional)
     * @return ConversationOpening
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ConversationOpening generateConversationOpening(String chatProfileCode, String pipelineCode, String languageCode) throws RestClientException {
        return generateConversationOpeningWithHttpInfo(chatProfileCode, pipelineCode, languageCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param chatProfileCode  (optional)
     * @param pipelineCode  (optional)
     * @param languageCode  (optional)
     * @return ResponseEntity&lt;ConversationOpening&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ConversationOpening> generateConversationOpeningWithHttpInfo(String chatProfileCode, String pipelineCode, String languageCode) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/generateConversationOpening").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "chatProfileCode", chatProfileCode));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pipelineCode", pipelineCode));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "languageCode", languageCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<ConversationOpening> returnType = new ParameterizedTypeReference<ConversationOpening>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param chatProfileCode  (optional)
     * @param pipelineCode  (optional)
     * @return ConversationOpening
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ConversationOpening getConversationOpening(String chatProfileCode, String pipelineCode) throws RestClientException {
        return getConversationOpeningWithHttpInfo(chatProfileCode, pipelineCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param chatProfileCode  (optional)
     * @param pipelineCode  (optional)
     * @return ResponseEntity&lt;ConversationOpening&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ConversationOpening> getConversationOpeningWithHttpInfo(String chatProfileCode, String pipelineCode) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/conversationOpening").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "chatProfileCode", chatProfileCode));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pipelineCode", pipelineCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<ConversationOpening> returnType = new ParameterizedTypeReference<ConversationOpening>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param chatProfileCode  (required)
     * @return List&lt;PipelineChatMenu&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<PipelineChatMenu> getDefaultPersonalPipelinesChatMenu(String chatProfileCode) throws RestClientException {
        return getDefaultPersonalPipelinesChatMenuWithHttpInfo(chatProfileCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param chatProfileCode  (required)
     * @return ResponseEntity&lt;List&lt;PipelineChatMenu&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<PipelineChatMenu>> getDefaultPersonalPipelinesChatMenuWithHttpInfo(String chatProfileCode) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'chatProfileCode' is set
        if (chatProfileCode == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'chatProfileCode' when calling getDefaultPersonalPipelinesChatMenu");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/defaultPersonalPipelinesChatMenu").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "chatProfileCode", chatProfileCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<PipelineChatMenu>> returnType = new ParameterizedTypeReference<List<PipelineChatMenu>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param chatProfileCode  (optional)
     * @param pipelineCode  (optional)
     * @return List&lt;PipelineChatMenu&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<PipelineChatMenu> getPersonalPipelinesChatMenu(String chatProfileCode, String pipelineCode) throws RestClientException {
        return getPersonalPipelinesChatMenuWithHttpInfo(chatProfileCode, pipelineCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param chatProfileCode  (optional)
     * @param pipelineCode  (optional)
     * @return ResponseEntity&lt;List&lt;PipelineChatMenu&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<PipelineChatMenu>> getPersonalPipelinesChatMenuWithHttpInfo(String chatProfileCode, String pipelineCode) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/personalPipelinesChatMenu").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "chatProfileCode", chatProfileCode));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pipelineCode", pipelineCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<PipelineChatMenu>> returnType = new ParameterizedTypeReference<List<PipelineChatMenu>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param userChatContextCode  (required)
     * @return NetworkOfAgentsSuspendedState
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public NetworkOfAgentsSuspendedState pendingNetworkOfAgentsSuspension(String userChatContextCode) throws RestClientException {
        return pendingNetworkOfAgentsSuspensionWithHttpInfo(userChatContextCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param userChatContextCode  (required)
     * @return ResponseEntity&lt;NetworkOfAgentsSuspendedState&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<NetworkOfAgentsSuspendedState> pendingNetworkOfAgentsSuspensionWithHttpInfo(String userChatContextCode) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'userChatContextCode' is set
        if (userChatContextCode == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'userChatContextCode' when calling pendingNetworkOfAgentsSuspension");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/pendingNetworkOfAgentsSuspension").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "userChatContextCode", userChatContextCode));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<NetworkOfAgentsSuspendedState> returnType = new ParameterizedTypeReference<NetworkOfAgentsSuspendedState>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param userChatContextCode  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public void stopChatPipeline(String userChatContextCode) throws RestClientException {
        stopChatPipelineWithHttpInfo(userChatContextCode);
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param userChatContextCode  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> stopChatPipelineWithHttpInfo(String userChatContextCode) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'userChatContextCode' is set
        if (userChatContextCode == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'userChatContextCode' when calling stopChatPipeline");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/stopChatPipeline").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "userChatContextCode", userChatContextCode));

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @param pipelineCode  (optional)
     * @return List&lt;GeboChatMessageEnvelope&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<GeboChatMessageEnvelope> streamChatPipeline(PipelineRequestBody body, String pipelineCode) throws RestClientException {
        return streamChatPipelineWithHttpInfo(body, pipelineCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @param pipelineCode  (optional)
     * @return ResponseEntity&lt;List&lt;GeboChatMessageEnvelope&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<GeboChatMessageEnvelope>> streamChatPipelineWithHttpInfo(PipelineRequestBody body, String pipelineCode) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling streamChatPipeline");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/streamChatPipeline").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pipelineCode", pipelineCode));

        final String[] accepts = { 
            "text/event-stream"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<GeboChatMessageEnvelope>> returnType = new ParameterizedTypeReference<List<GeboChatMessageEnvelope>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return List&lt;GeboChatMessageEnvelope&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<GeboChatMessageEnvelope> streamDefaultChatPipeline(PipelineRequestBody body) throws RestClientException {
        return streamDefaultChatPipelineWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;List&lt;GeboChatMessageEnvelope&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<GeboChatMessageEnvelope>> streamDefaultChatPipelineWithHttpInfo(PipelineRequestBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling streamDefaultChatPipeline");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/streamDefaultChatPipeline").build().toUriString();
        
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

        ParameterizedTypeReference<List<GeboChatMessageEnvelope>> returnType = new ParameterizedTypeReference<List<GeboChatMessageEnvelope>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return List&lt;GeboChatMessageEnvelope&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<GeboChatMessageEnvelope> streamDefaultRespawnAgenticChat(PipelineRequestBody body) throws RestClientException {
        return streamDefaultRespawnAgenticChatWithHttpInfo(body).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @return ResponseEntity&lt;List&lt;GeboChatMessageEnvelope&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<GeboChatMessageEnvelope>> streamDefaultRespawnAgenticChatWithHttpInfo(PipelineRequestBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling streamDefaultRespawnAgenticChat");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/streamDefaultRespawnAgenticChat").build().toUriString();
        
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

        ParameterizedTypeReference<List<GeboChatMessageEnvelope>> returnType = new ParameterizedTypeReference<List<GeboChatMessageEnvelope>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @param pipelineCode  (optional)
     * @return List&lt;GeboChatMessageEnvelope&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public List<GeboChatMessageEnvelope> streamRespawnAgenticChat(PipelineRequestBody body, String pipelineCode) throws RestClientException {
        return streamRespawnAgenticChatWithHttpInfo(body, pipelineCode).getBody();
    }

    /**
     * 
     * 
     * <p><b>200</b> - OK
     * @param body  (required)
     * @param pipelineCode  (optional)
     * @return ResponseEntity&lt;List&lt;GeboChatMessageEnvelope&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<GeboChatMessageEnvelope>> streamRespawnAgenticChatWithHttpInfo(PipelineRequestBody body, String pipelineCode) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling streamRespawnAgenticChat");
        }
        String localVarPath = UriComponentsBuilder.fromPath("/api/users/GeboChatPipelinesController/streamRespawnAgenticChat").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pipelineCode", pipelineCode));

        final String[] accepts = { 
            "text/event-stream"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] {  };

        ParameterizedTypeReference<List<GeboChatMessageEnvelope>> returnType = new ParameterizedTypeReference<List<GeboChatMessageEnvelope>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
