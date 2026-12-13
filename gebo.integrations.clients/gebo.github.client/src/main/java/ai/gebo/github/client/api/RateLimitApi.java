package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.RateLimitOverview;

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

public class RateLimitApi {
    private ApiClient apiClient;

     public RateLimitApi() {
        this(new ApiClient());
    }
    public RateLimitApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get rate limit status for the authenticated user
     * &gt; [!NOTE] &gt; Accessing this endpoint does not count against your REST API rate limit.  Rate limit status reflects the applicable limits for the requester and resource category, not the hostname used for the request. Requests authenticated as a user share the user&#x27;s rate limit across credentials. Requests without authentication use the requesting IP address. API requests routed through either an API hostname or a web hostname can count against the same applicable limit.  Some categories of endpoints have custom rate limits that are separate from the rate limit governing the other REST API endpoints. For this reason, the API response categorizes your rate limit. Under &#x60;resources&#x60;, you&#x27;ll see objects relating to different categories: * The &#x60;core&#x60; object provides your rate limit status for all non-search-related resources in the REST API. * The &#x60;search&#x60; object provides your rate limit status for the REST API for searching (excluding code searches). For more information, see \&quot;[Search](https://docs.github.com/rest/search/search).\&quot; * The &#x60;code_search&#x60; object provides your rate limit status for the REST API for searching code. For more information, see \&quot;[Search code](https://docs.github.com/rest/search/search#search-code).\&quot; * The &#x60;graphql&#x60; object provides your rate limit status for the GraphQL API. For more information, see \&quot;[Resource limitations](https://docs.github.com/graphql/overview/resource-limitations#rate-limit).\&quot; * The &#x60;integration_manifest&#x60; object provides your rate limit status for the &#x60;POST /app-manifests/{code}/conversions&#x60; operation. For more information, see \&quot;[Creating a GitHub App from a manifest](https://docs.github.com/apps/creating-github-apps/setting-up-a-github-app/creating-a-github-app-from-a-manifest#3-you-exchange-the-temporary-code-to-retrieve-the-app-configuration).\&quot; * The &#x60;dependency_snapshots&#x60; object provides your rate limit status for submitting snapshots to the dependency graph. For more information, see \&quot;[Dependency graph](https://docs.github.com/rest/dependency-graph).\&quot; * The &#x60;dependency_sbom&#x60; object provides your rate limit status for requesting SBOMs from the dependency graph. For more information, see \&quot;[Dependency graph](https://docs.github.com/rest/dependency-graph).\&quot; * The &#x60;actions_runner_registration&#x60; object provides your rate limit status for registering self-hosted runners in GitHub Actions. For more information, see \&quot;[Self-hosted runners](https://docs.github.com/rest/actions/self-hosted-runners).\&quot; * The &#x60;source_import&#x60; object is no longer in use for any API endpoints, and it will be removed in the next API version. For more information about API versions, see \&quot;[API Versions](https://docs.github.com/rest/about-the-rest-api/api-versions).\&quot;  &gt; [!NOTE] &gt; The &#x60;rate&#x60; object is closing down. If you&#x27;re writing new API client code or updating existing code, you should use the &#x60;core&#x60; object instead of the &#x60;rate&#x60; object. The &#x60;core&#x60; object contains the same information that is present in the &#x60;rate&#x60; object.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * @return RateLimitOverview
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/rate-limit/rate-limit#get-rate-limit-status-for-the-authenticated-user">Get rate limit status for the authenticated user Documentation</a>
     */
    public RateLimitOverview rateLimitGet() throws RestClientException {
        return rateLimitGetWithHttpInfo().getBody();
    }

    /**
     * Get rate limit status for the authenticated user
     * &gt; [!NOTE] &gt; Accessing this endpoint does not count against your REST API rate limit.  Rate limit status reflects the applicable limits for the requester and resource category, not the hostname used for the request. Requests authenticated as a user share the user&#x27;s rate limit across credentials. Requests without authentication use the requesting IP address. API requests routed through either an API hostname or a web hostname can count against the same applicable limit.  Some categories of endpoints have custom rate limits that are separate from the rate limit governing the other REST API endpoints. For this reason, the API response categorizes your rate limit. Under &#x60;resources&#x60;, you&#x27;ll see objects relating to different categories: * The &#x60;core&#x60; object provides your rate limit status for all non-search-related resources in the REST API. * The &#x60;search&#x60; object provides your rate limit status for the REST API for searching (excluding code searches). For more information, see \&quot;[Search](https://docs.github.com/rest/search/search).\&quot; * The &#x60;code_search&#x60; object provides your rate limit status for the REST API for searching code. For more information, see \&quot;[Search code](https://docs.github.com/rest/search/search#search-code).\&quot; * The &#x60;graphql&#x60; object provides your rate limit status for the GraphQL API. For more information, see \&quot;[Resource limitations](https://docs.github.com/graphql/overview/resource-limitations#rate-limit).\&quot; * The &#x60;integration_manifest&#x60; object provides your rate limit status for the &#x60;POST /app-manifests/{code}/conversions&#x60; operation. For more information, see \&quot;[Creating a GitHub App from a manifest](https://docs.github.com/apps/creating-github-apps/setting-up-a-github-app/creating-a-github-app-from-a-manifest#3-you-exchange-the-temporary-code-to-retrieve-the-app-configuration).\&quot; * The &#x60;dependency_snapshots&#x60; object provides your rate limit status for submitting snapshots to the dependency graph. For more information, see \&quot;[Dependency graph](https://docs.github.com/rest/dependency-graph).\&quot; * The &#x60;dependency_sbom&#x60; object provides your rate limit status for requesting SBOMs from the dependency graph. For more information, see \&quot;[Dependency graph](https://docs.github.com/rest/dependency-graph).\&quot; * The &#x60;actions_runner_registration&#x60; object provides your rate limit status for registering self-hosted runners in GitHub Actions. For more information, see \&quot;[Self-hosted runners](https://docs.github.com/rest/actions/self-hosted-runners).\&quot; * The &#x60;source_import&#x60; object is no longer in use for any API endpoints, and it will be removed in the next API version. For more information about API versions, see \&quot;[API Versions](https://docs.github.com/rest/about-the-rest-api/api-versions).\&quot;  &gt; [!NOTE] &gt; The &#x60;rate&#x60; object is closing down. If you&#x27;re writing new API client code or updating existing code, you should use the &#x60;core&#x60; object instead of the &#x60;rate&#x60; object. The &#x60;core&#x60; object contains the same information that is present in the &#x60;rate&#x60; object.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * @return ResponseEntity&lt;RateLimitOverview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/rate-limit/rate-limit#get-rate-limit-status-for-the-authenticated-user">Get rate limit status for the authenticated user Documentation</a>
     */
    public ResponseEntity<RateLimitOverview> rateLimitGetWithHttpInfo() throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/rate_limit").build().toUriString();
        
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

        ParameterizedTypeReference<RateLimitOverview> returnType = new ParameterizedTypeReference<RateLimitOverview>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
