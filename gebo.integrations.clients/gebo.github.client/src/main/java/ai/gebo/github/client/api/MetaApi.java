package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.ApiOverview;
import ai.gebo.github.client.model.BasicError;
import java.util.Date;
import ai.gebo.github.client.model.Root;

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

@javax.annotation.Generated(value = "io.swagger.codegen.v3.generators.java.JavaClientCodegen", date = "2026-12-13T11:41:05.937728600+01:00[Europe/Rome]")

public class MetaApi {
    private ApiClient apiClient;

     public MetaApi() {
        this(new ApiClient());
    }
    public MetaApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get GitHub meta information
     * Returns meta information about GitHub, including a list of GitHub&#x27;s IP addresses. For more information, see \&quot;[About GitHub&#x27;s IP addresses](https://docs.github.com/articles/about-github-s-ip-addresses/).\&quot;  The API&#x27;s response also includes a list of GitHub&#x27;s domain names, and the public keys used by GitHub to sign commits made through the web UI.  The values shown in the documentation&#x27;s response are example values. You must always query the API directly to get the latest values.  &gt; [!NOTE] &gt; This endpoint returns both IPv4 and IPv6 addresses. However, not all features support IPv6. You should refer to the specific documentation for each feature to determine if IPv6 is supported.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * @return ApiOverview
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#get-apiname-meta-information">Get GitHub meta information Documentation</a>
     */
    public ApiOverview metaGet() throws RestClientException {
        return metaGetWithHttpInfo().getBody();
    }

    /**
     * Get GitHub meta information
     * Returns meta information about GitHub, including a list of GitHub&#x27;s IP addresses. For more information, see \&quot;[About GitHub&#x27;s IP addresses](https://docs.github.com/articles/about-github-s-ip-addresses/).\&quot;  The API&#x27;s response also includes a list of GitHub&#x27;s domain names, and the public keys used by GitHub to sign commits made through the web UI.  The values shown in the documentation&#x27;s response are example values. You must always query the API directly to get the latest values.  &gt; [!NOTE] &gt; This endpoint returns both IPv4 and IPv6 addresses. However, not all features support IPv6. You should refer to the specific documentation for each feature to determine if IPv6 is supported.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * @return ResponseEntity&lt;ApiOverview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#get-apiname-meta-information">Get GitHub meta information Documentation</a>
     */
    public ResponseEntity<ApiOverview> metaGetWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/meta").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiOverview> returnType = new ParameterizedTypeReference<ApiOverview>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get all API versions
     * Get all supported GitHub API versions.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @return List&lt;Date&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#get-all-api-versions">Get all API versions Documentation</a>
     */
    public List<Date> metaGetAllVersions() throws RestClientException {
        return metaGetAllVersionsWithHttpInfo().getBody();
    }

    /**
     * Get all API versions
     * Get all supported GitHub API versions.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @return ResponseEntity&lt;List&lt;Date&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#get-all-api-versions">Get all API versions Documentation</a>
     */
    public ResponseEntity<List<Date>> metaGetAllVersionsWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/versions").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<Date>> returnType = new ParameterizedTypeReference<List<Date>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get Octocat
     * Get the octocat as ASCII art
     * <p><b>200</b> - Response
     * @param s The words to show in Octocat&#x27;s speech bubble (optional)
     * @return String
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#get-octocat">Get Octocat Documentation</a>
     */
    public String metaGetOctocat(String s) throws RestClientException {
        return metaGetOctocatWithHttpInfo(s).getBody();
    }

    /**
     * Get Octocat
     * Get the octocat as ASCII art
     * <p><b>200</b> - Response
     * @param s The words to show in Octocat&#x27;s speech bubble (optional)
     * @return ResponseEntity&lt;String&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#get-octocat">Get Octocat Documentation</a>
     */
    public ResponseEntity<String> metaGetOctocatWithHttpInfo(String s) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/octocat").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "s", s));

        final String[] accepts = { 
            "application/octocat-stream"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<String> returnType = new ParameterizedTypeReference<String>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get the Zen of GitHub
     * Get a random sentence from the Zen of GitHub
     * <p><b>200</b> - Response
     * @return String
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#get-the-zen-of-github">Get the Zen of GitHub Documentation</a>
     */
    public String metaGetZen() throws RestClientException {
        return metaGetZenWithHttpInfo().getBody();
    }

    /**
     * Get the Zen of GitHub
     * Get a random sentence from the Zen of GitHub
     * <p><b>200</b> - Response
     * @return ResponseEntity&lt;String&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#get-the-zen-of-github">Get the Zen of GitHub Documentation</a>
     */
    public ResponseEntity<String> metaGetZenWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/zen").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "text/plain"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<String> returnType = new ParameterizedTypeReference<String>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * GitHub API Root
     * Get Hypermedia links to resources accessible in GitHub&#x27;s REST API
     * <p><b>200</b> - Response
     * @return Root
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#github-api-root">GitHub API Root Documentation</a>
     */
    public Root metaRoot() throws RestClientException {
        return metaRootWithHttpInfo().getBody();
    }

    /**
     * GitHub API Root
     * Get Hypermedia links to resources accessible in GitHub&#x27;s REST API
     * <p><b>200</b> - Response
     * @return ResponseEntity&lt;Root&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/meta/meta#github-api-root">GitHub API Root Documentation</a>
     */
    public ResponseEntity<Root> metaRootWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Root> returnType = new ParameterizedTypeReference<Root>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
