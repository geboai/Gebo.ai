package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.CommentIdRepliesBody;
import ai.gebo.github.client.model.CommentsCommentIdBody2;
import ai.gebo.github.client.model.Commit;
import ai.gebo.github.client.model.CopilotCodeReviewRequest;
import ai.gebo.github.client.model.CopilotCodeReviewRequestDenied;
import java.util.Date;
import ai.gebo.github.client.model.DiffEntry;
import ai.gebo.github.client.model.InlineResponse2013;
import ai.gebo.github.client.model.InlineResponse2022;
import ai.gebo.github.client.model.InlineResponse4221;
import ai.gebo.github.client.model.InlineResponse503;
import ai.gebo.github.client.model.PullNumberCommentsBody;
import ai.gebo.github.client.model.PullNumberCopilotcodereviewBody;
import ai.gebo.github.client.model.PullNumberMergeBody;
import ai.gebo.github.client.model.PullNumberMergeasyncBody;
import ai.gebo.github.client.model.PullNumberRequestedReviewersBody;
import ai.gebo.github.client.model.PullNumberRequestedReviewersBody1;
import ai.gebo.github.client.model.PullNumberReviewsBody;
import ai.gebo.github.client.model.PullNumberUpdatebranchBody;
import ai.gebo.github.client.model.PullRequest;
import ai.gebo.github.client.model.PullRequestMergeAsyncResult;
import ai.gebo.github.client.model.PullRequestMergeResult;
import ai.gebo.github.client.model.PullRequestReview;
import ai.gebo.github.client.model.PullRequestReviewComment;
import ai.gebo.github.client.model.PullRequestReviewRequest;
import ai.gebo.github.client.model.PullRequestSimple;
import ai.gebo.github.client.model.PullRequestStackMinimal;
import ai.gebo.github.client.model.PullsPullNumberBody;
import ai.gebo.github.client.model.RepoPullsBody;
import ai.gebo.github.client.model.RepoStacksBody;
import ai.gebo.github.client.model.RequestedReviewersRerequestBody;
import ai.gebo.github.client.model.ReviewComment;
import ai.gebo.github.client.model.ReviewIdDismissalsBody;
import ai.gebo.github.client.model.ReviewIdEventsBody;
import ai.gebo.github.client.model.ReviewsReviewIdBody;
import ai.gebo.github.client.model.StackNumberAddBody;
import ai.gebo.github.client.model.ValidationError;
import ai.gebo.github.client.model.ValidationErrorSimple;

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

public class PullsApi {
    private ApiClient apiClient;

     public PullsApi() {
        this(new ApiClient());
    }
    public PullsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Add pull requests to a pull request stack
     * Appends an ordered list of pull request numbers onto the top of an existing stack. Provide only the pull requests you want to add, from the current top of the stack upward. The first new pull request&#x27;s base ref must match the current top pull request&#x27;s head ref.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict. Returned when the stack is being modified by another request.
     * <p><b>422</b> - Validation failed. Returned when the request references pull requests that don&#x27;t exist in the repository, or when the pull requests can&#x27;t be appended to the stack.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param stackNumber The number that identifies the pull request stack. (required)
     * @return InlineResponse2013
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#add-pull-requests-to-a-pull-request-stack">Add pull requests to a pull request stack Documentation</a>
     */
    public InlineResponse2013 pullRequestStacksAdd(StackNumberAddBody body, String owner, String repo, Integer stackNumber) throws RestClientException {
        return pullRequestStacksAddWithHttpInfo(body, owner, repo, stackNumber).getBody();
    }

    /**
     * Add pull requests to a pull request stack
     * Appends an ordered list of pull request numbers onto the top of an existing stack. Provide only the pull requests you want to add, from the current top of the stack upward. The first new pull request&#x27;s base ref must match the current top pull request&#x27;s head ref.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict. Returned when the stack is being modified by another request.
     * <p><b>422</b> - Validation failed. Returned when the request references pull requests that don&#x27;t exist in the repository, or when the pull requests can&#x27;t be appended to the stack.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param stackNumber The number that identifies the pull request stack. (required)
     * @return ResponseEntity&lt;InlineResponse2013&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#add-pull-requests-to-a-pull-request-stack">Add pull requests to a pull request stack Documentation</a>
     */
    public ResponseEntity<InlineResponse2013> pullRequestStacksAddWithHttpInfo(StackNumberAddBody body, String owner, String repo, Integer stackNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullRequestStacksAdd");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullRequestStacksAdd");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullRequestStacksAdd");
        }
        // verify the required parameter 'stackNumber' is set
        if (stackNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'stackNumber' when calling pullRequestStacksAdd");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("stack_number", stackNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/stacks/{stack_number}/add").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse2013> returnType = new ParameterizedTypeReference<InlineResponse2013>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a pull request stack
     * Creates a stack from an ordered list of pull request numbers. Provide the pull request numbers from the bottom of the stack to the top. Each pull request&#x27;s base ref must match the previous pull request&#x27;s head ref.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed. Returned when the request references pull requests that don&#x27;t exist in the repository, or when the pull requests can&#x27;t form a valid stack.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return InlineResponse2013
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#create-a-pull-request-stack">Create a pull request stack Documentation</a>
     */
    public InlineResponse2013 pullRequestStacksCreate(RepoStacksBody body, String owner, String repo) throws RestClientException {
        return pullRequestStacksCreateWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a pull request stack
     * Creates a stack from an ordered list of pull request numbers. Provide the pull request numbers from the bottom of the stack to the top. Each pull request&#x27;s base ref must match the previous pull request&#x27;s head ref.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed. Returned when the request references pull requests that don&#x27;t exist in the repository, or when the pull requests can&#x27;t form a valid stack.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2013&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#create-a-pull-request-stack">Create a pull request stack Documentation</a>
     */
    public ResponseEntity<InlineResponse2013> pullRequestStacksCreateWithHttpInfo(RepoStacksBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullRequestStacksCreate");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullRequestStacksCreate");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullRequestStacksCreate");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/stacks").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse2013> returnType = new ParameterizedTypeReference<InlineResponse2013>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a pull request stack
     * Gets a pull request stack by providing its stack number.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param stackNumber The number that identifies the pull request stack. (required)
     * @return InlineResponse2013
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#get-a-pull-request-stack">Get a pull request stack Documentation</a>
     */
    public InlineResponse2013 pullRequestStacksGet(String owner, String repo, Integer stackNumber) throws RestClientException {
        return pullRequestStacksGetWithHttpInfo(owner, repo, stackNumber).getBody();
    }

    /**
     * Get a pull request stack
     * Gets a pull request stack by providing its stack number.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param stackNumber The number that identifies the pull request stack. (required)
     * @return ResponseEntity&lt;InlineResponse2013&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#get-a-pull-request-stack">Get a pull request stack Documentation</a>
     */
    public ResponseEntity<InlineResponse2013> pullRequestStacksGetWithHttpInfo(String owner, String repo, Integer stackNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullRequestStacksGet");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullRequestStacksGet");
        }
        // verify the required parameter 'stackNumber' is set
        if (stackNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'stackNumber' when calling pullRequestStacksGet");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("stack_number", stackNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/stacks/{stack_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2013> returnType = new ParameterizedTypeReference<InlineResponse2013>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List pull request stacks
     * Lists pull request stacks in a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullRequest Filter to the stack containing this repository pull request number. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;PullRequestStackMinimal&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#list-pull-request-stacks">List pull request stacks Documentation</a>
     */
    public List<PullRequestStackMinimal> pullRequestStacksList(String owner, String repo, Integer pullRequest, Integer perPage, Integer page) throws RestClientException {
        return pullRequestStacksListWithHttpInfo(owner, repo, pullRequest, perPage, page).getBody();
    }

    /**
     * List pull request stacks
     * Lists pull request stacks in a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullRequest Filter to the stack containing this repository pull request number. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;PullRequestStackMinimal&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#list-pull-request-stacks">List pull request stacks Documentation</a>
     */
    public ResponseEntity<List<PullRequestStackMinimal>> pullRequestStacksListWithHttpInfo(String owner, String repo, Integer pullRequest, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullRequestStacksList");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullRequestStacksList");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/stacks").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pull_request", pullRequest));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<PullRequestStackMinimal>> returnType = new ParameterizedTypeReference<List<PullRequestStackMinimal>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove pull requests from a pull request stack
     * Removes the unmerged pull requests from a stack. Pull requests that cannot be unstacked (for example, those that are queued for merge) are left in place. When pull requests remain in the stack, the updated stack is returned with a &#x60;200&#x60;. When no pull requests remain, the stack is dissolved and a &#x60;204&#x60; is returned.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict. Returned when the stack is being modified by another request.
     * <p><b>422</b> - Validation failed. Returned when the stack can&#x27;t be unstacked because every pull request in it is locked and cannot be removed.
     * <p><b>204</b> - A header with no content is returned.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param stackNumber The number that identifies the pull request stack. (required)
     * @return InlineResponse2013
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#remove-pull-requests-from-a-pull-request-stack">Remove pull requests from a pull request stack Documentation</a>
     */
    public InlineResponse2013 pullRequestStacksUnstack(String owner, String repo, Integer stackNumber) throws RestClientException {
        return pullRequestStacksUnstackWithHttpInfo(owner, repo, stackNumber).getBody();
    }

    /**
     * Remove pull requests from a pull request stack
     * Removes the unmerged pull requests from a stack. Pull requests that cannot be unstacked (for example, those that are queued for merge) are left in place. When pull requests remain in the stack, the updated stack is returned with a &#x60;200&#x60;. When no pull requests remain, the stack is dissolved and a &#x60;204&#x60; is returned.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict. Returned when the stack is being modified by another request.
     * <p><b>422</b> - Validation failed. Returned when the stack can&#x27;t be unstacked because every pull request in it is locked and cannot be removed.
     * <p><b>204</b> - A header with no content is returned.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param stackNumber The number that identifies the pull request stack. (required)
     * @return ResponseEntity&lt;InlineResponse2013&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/stacks#remove-pull-requests-from-a-pull-request-stack">Remove pull requests from a pull request stack Documentation</a>
     */
    public ResponseEntity<InlineResponse2013> pullRequestStacksUnstackWithHttpInfo(String owner, String repo, Integer stackNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullRequestStacksUnstack");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullRequestStacksUnstack");
        }
        // verify the required parameter 'stackNumber' is set
        if (stackNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'stackNumber' when calling pullRequestStacksUnstack");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("stack_number", stackNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/stacks/{stack_number}/unstack").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2013> returnType = new ParameterizedTypeReference<InlineResponse2013>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Check if a pull request has been merged
     * Checks if a pull request has been merged into the base branch. The HTTP status of the response indicates whether or not the pull request has been merged; the response body is empty.
     * <p><b>204</b> - Response if pull request has been merged
     * <p><b>404</b> - Not Found if pull request has not been merged
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#check-if-a-pull-request-has-been-merged">Check if a pull request has been merged Documentation</a>
     */
    public void pullsCheckIfMerged(String owner, String repo, Integer pullNumber) throws RestClientException {
        pullsCheckIfMergedWithHttpInfo(owner, repo, pullNumber);
    }

    /**
     * Check if a pull request has been merged
     * Checks if a pull request has been merged into the base branch. The HTTP status of the response indicates whether or not the pull request has been merged; the response body is empty.
     * <p><b>204</b> - Response if pull request has been merged
     * <p><b>404</b> - Not Found if pull request has not been merged
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#check-if-a-pull-request-has-been-merged">Check if a pull request has been merged Documentation</a>
     */
    public ResponseEntity<Void> pullsCheckIfMergedWithHttpInfo(String owner, String repo, Integer pullNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsCheckIfMerged");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsCheckIfMerged");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsCheckIfMerged");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/merge").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a pull request
     * Draft pull requests are available in public repositories with GitHub Free and GitHub Free for organizations, GitHub Pro, and legacy per-repository billing plans, and in public and private repositories with GitHub Team and GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To open or update a pull request in a public repository, you must have write access to the head or the source branch. For organization-owned repositories, you must be a member of the organization that owns the repository to open or update a pull request.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return PullRequest
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#create-a-pull-request">Create a pull request Documentation</a>
     */
    public PullRequest pullsCreate(RepoPullsBody body, String owner, String repo) throws RestClientException {
        return pullsCreateWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a pull request
     * Draft pull requests are available in public repositories with GitHub Free and GitHub Free for organizations, GitHub Pro, and legacy per-repository billing plans, and in public and private repositories with GitHub Team and GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To open or update a pull request in a public repository, you must have write access to the head or the source branch. For organization-owned repositories, you must be a member of the organization that owns the repository to open or update a pull request.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;PullRequest&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#create-a-pull-request">Create a pull request Documentation</a>
     */
    public ResponseEntity<PullRequest> pullsCreateWithHttpInfo(RepoPullsBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullsCreate");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsCreate");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsCreate");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequest> returnType = new ParameterizedTypeReference<PullRequest>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a reply for a review comment
     * Creates a reply to a review comment for a pull request. For the &#x60;comment_id&#x60;, provide the ID of the review comment you are replying to. This must be the ID of a _top-level review comment_, not a reply to that comment. Replies to replies are not supported.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return PullRequestReviewComment
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#create-a-reply-for-a-review-comment">Create a reply for a review comment Documentation</a>
     */
    public PullRequestReviewComment pullsCreateReplyForReviewComment(CommentIdRepliesBody body, String owner, String repo, Integer pullNumber, Long commentId) throws RestClientException {
        return pullsCreateReplyForReviewCommentWithHttpInfo(body, owner, repo, pullNumber, commentId).getBody();
    }

    /**
     * Create a reply for a review comment
     * Creates a reply to a review comment for a pull request. For the &#x60;comment_id&#x60;, provide the ID of the review comment you are replying to. This must be the ID of a _top-level review comment_, not a reply to that comment. Replies to replies are not supported.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;PullRequestReviewComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#create-a-reply-for-a-review-comment">Create a reply for a review comment Documentation</a>
     */
    public ResponseEntity<PullRequestReviewComment> pullsCreateReplyForReviewCommentWithHttpInfo(CommentIdRepliesBody body, String owner, String repo, Integer pullNumber, Long commentId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullsCreateReplyForReviewComment");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsCreateReplyForReviewComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsCreateReplyForReviewComment");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsCreateReplyForReviewComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling pullsCreateReplyForReviewComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/comments/{comment_id}/replies").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestReviewComment> returnType = new ParameterizedTypeReference<PullRequestReviewComment>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a review for a pull request
     * Creates a review on a specified pull request.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  Pull request reviews created in the &#x60;PENDING&#x60; state are not submitted and therefore do not include the &#x60;submitted_at&#x60; property in the response. To create a pending review for a pull request, leave the &#x60;event&#x60; parameter blank. For more information about submitting a &#x60;PENDING&#x60; review, see \&quot;[Submit a review for a pull request](https://docs.github.com/rest/pulls/reviews#submit-a-review-for-a-pull-request).\&quot;  &gt; [!NOTE] &gt; To comment on a specific line in a file, you need to first determine the position of that line in the diff. To see a pull request diff, add the &#x60;application/vnd.github.v3.diff&#x60; media type to the &#x60;Accept&#x60; header of a call to the [Get a pull request](https://docs.github.com/rest/pulls/pulls#get-a-pull-request) endpoint.  The &#x60;position&#x60; value equals the number of lines down from the first \&quot;@@\&quot; hunk header in the file you want to add a comment. The line just below the \&quot;@@\&quot; line is position 1, the next line is position 2, and so on. The position in the diff continues to increase through lines of whitespace and additional hunks until the beginning of a new file.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return PullRequestReview
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#create-a-review-for-a-pull-request">Create a review for a pull request Documentation</a>
     */
    public PullRequestReview pullsCreateReview(String owner, String repo, Integer pullNumber, PullNumberReviewsBody body) throws RestClientException {
        return pullsCreateReviewWithHttpInfo(owner, repo, pullNumber, body).getBody();
    }

    /**
     * Create a review for a pull request
     * Creates a review on a specified pull request.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  Pull request reviews created in the &#x60;PENDING&#x60; state are not submitted and therefore do not include the &#x60;submitted_at&#x60; property in the response. To create a pending review for a pull request, leave the &#x60;event&#x60; parameter blank. For more information about submitting a &#x60;PENDING&#x60; review, see \&quot;[Submit a review for a pull request](https://docs.github.com/rest/pulls/reviews#submit-a-review-for-a-pull-request).\&quot;  &gt; [!NOTE] &gt; To comment on a specific line in a file, you need to first determine the position of that line in the diff. To see a pull request diff, add the &#x60;application/vnd.github.v3.diff&#x60; media type to the &#x60;Accept&#x60; header of a call to the [Get a pull request](https://docs.github.com/rest/pulls/pulls#get-a-pull-request) endpoint.  The &#x60;position&#x60; value equals the number of lines down from the first \&quot;@@\&quot; hunk header in the file you want to add a comment. The line just below the \&quot;@@\&quot; line is position 1, the next line is position 2, and so on. The position in the diff continues to increase through lines of whitespace and additional hunks until the beginning of a new file.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;PullRequestReview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#create-a-review-for-a-pull-request">Create a review for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReview> pullsCreateReviewWithHttpInfo(String owner, String repo, Integer pullNumber, PullNumberReviewsBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsCreateReview");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsCreateReview");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsCreateReview");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/reviews").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestReview> returnType = new ParameterizedTypeReference<PullRequestReview>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a review comment for a pull request
     * Creates a review comment on the diff of a specified pull request. To add a regular comment to a pull request timeline, see \&quot;[Create an issue comment](https://docs.github.com/rest/issues/comments#create-an-issue-comment).\&quot;  If your comment applies to more than one line in the pull request diff, you should use the parameters &#x60;line&#x60;, &#x60;side&#x60;, and optionally &#x60;start_line&#x60; and &#x60;start_side&#x60; in your request.  The &#x60;position&#x60; parameter is closing down. If you use &#x60;position&#x60;, the &#x60;line&#x60;, &#x60;side&#x60;, &#x60;start_line&#x60;, and &#x60;start_side&#x60; parameters are not required.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return PullRequestReviewComment
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#create-a-review-comment-for-a-pull-request">Create a review comment for a pull request Documentation</a>
     */
    public PullRequestReviewComment pullsCreateReviewComment(PullNumberCommentsBody body, String owner, String repo, Integer pullNumber) throws RestClientException {
        return pullsCreateReviewCommentWithHttpInfo(body, owner, repo, pullNumber).getBody();
    }

    /**
     * Create a review comment for a pull request
     * Creates a review comment on the diff of a specified pull request. To add a regular comment to a pull request timeline, see \&quot;[Create an issue comment](https://docs.github.com/rest/issues/comments#create-an-issue-comment).\&quot;  If your comment applies to more than one line in the pull request diff, you should use the parameters &#x60;line&#x60;, &#x60;side&#x60;, and optionally &#x60;start_line&#x60; and &#x60;start_side&#x60; in your request.  The &#x60;position&#x60; parameter is closing down. If you use &#x60;position&#x60;, the &#x60;line&#x60;, &#x60;side&#x60;, &#x60;start_line&#x60;, and &#x60;start_side&#x60; parameters are not required.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return ResponseEntity&lt;PullRequestReviewComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#create-a-review-comment-for-a-pull-request">Create a review comment for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReviewComment> pullsCreateReviewCommentWithHttpInfo(PullNumberCommentsBody body, String owner, String repo, Integer pullNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullsCreateReviewComment");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsCreateReviewComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsCreateReviewComment");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsCreateReviewComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/comments").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestReviewComment> returnType = new ParameterizedTypeReference<PullRequestReviewComment>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete a pending review for a pull request
     * Deletes a pull request review that has not been submitted. Submitted reviews cannot be deleted.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return PullRequestReview
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#delete-a-pending-review-for-a-pull-request">Delete a pending review for a pull request Documentation</a>
     */
    public PullRequestReview pullsDeletePendingReview(String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        return pullsDeletePendingReviewWithHttpInfo(owner, repo, pullNumber, reviewId).getBody();
    }

    /**
     * Delete a pending review for a pull request
     * Deletes a pull request review that has not been submitted. Submitted reviews cannot be deleted.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return ResponseEntity&lt;PullRequestReview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#delete-a-pending-review-for-a-pull-request">Delete a pending review for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReview> pullsDeletePendingReviewWithHttpInfo(String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsDeletePendingReview");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsDeletePendingReview");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsDeletePendingReview");
        }
        // verify the required parameter 'reviewId' is set
        if (reviewId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'reviewId' when calling pullsDeletePendingReview");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        uriVariables.put("review_id", reviewId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/reviews/{review_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<PullRequestReview> returnType = new ParameterizedTypeReference<PullRequestReview>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete a review comment for a pull request
     * Deletes a review comment.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#delete-a-review-comment-for-a-pull-request">Delete a review comment for a pull request Documentation</a>
     */
    public void pullsDeleteReviewComment(String owner, String repo, Long commentId) throws RestClientException {
        pullsDeleteReviewCommentWithHttpInfo(owner, repo, commentId);
    }

    /**
     * Delete a review comment for a pull request
     * Deletes a review comment.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#delete-a-review-comment-for-a-pull-request">Delete a review comment for a pull request Documentation</a>
     */
    public ResponseEntity<Void> pullsDeleteReviewCommentWithHttpInfo(String owner, String repo, Long commentId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsDeleteReviewComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsDeleteReviewComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling pullsDeleteReviewComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/comments/{comment_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Dismiss a review for a pull request
     * Dismisses a specified review on a pull request.  &gt; [!NOTE] &gt; To dismiss a pull request review on a [protected branch](https://docs.github.com/rest/branches/branch-protection), you must be a repository administrator or be included in the list of people or teams who can dismiss pull request reviews.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return PullRequestReview
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#dismiss-a-review-for-a-pull-request">Dismiss a review for a pull request Documentation</a>
     */
    public PullRequestReview pullsDismissReview(ReviewIdDismissalsBody body, String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        return pullsDismissReviewWithHttpInfo(body, owner, repo, pullNumber, reviewId).getBody();
    }

    /**
     * Dismiss a review for a pull request
     * Dismisses a specified review on a pull request.  &gt; [!NOTE] &gt; To dismiss a pull request review on a [protected branch](https://docs.github.com/rest/branches/branch-protection), you must be a repository administrator or be included in the list of people or teams who can dismiss pull request reviews.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return ResponseEntity&lt;PullRequestReview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#dismiss-a-review-for-a-pull-request">Dismiss a review for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReview> pullsDismissReviewWithHttpInfo(ReviewIdDismissalsBody body, String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullsDismissReview");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsDismissReview");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsDismissReview");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsDismissReview");
        }
        // verify the required parameter 'reviewId' is set
        if (reviewId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'reviewId' when calling pullsDismissReview");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        uriVariables.put("review_id", reviewId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/reviews/{review_id}/dismissals").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestReview> returnType = new ParameterizedTypeReference<PullRequestReview>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a pull request
     * Draft pull requests are available in public repositories with GitHub Free and GitHub Free for organizations, GitHub Pro, and legacy per-repository billing plans, and in public and private repositories with GitHub Team and GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  Lists details of a pull request by providing its number.  When you get, [create](https://docs.github.com/rest/pulls/pulls/#create-a-pull-request), or [edit](https://docs.github.com/rest/pulls/pulls#update-a-pull-request) a pull request, GitHub creates a merge commit to test whether the pull request can be automatically merged into the base branch. This test commit is not added to the base branch or the head branch. You can review the status of the test commit using the &#x60;mergeable&#x60; key. For more information, see \&quot;[Checking mergeability of pull requests](https://docs.github.com/rest/guides/getting-started-with-the-git-database-api#checking-mergeability-of-pull-requests)\&quot;.  The value of the &#x60;mergeable&#x60; attribute can be &#x60;true&#x60;, &#x60;false&#x60;, or &#x60;null&#x60;. If the value is &#x60;null&#x60;, then GitHub has started a background job to compute the mergeability. After giving the job time to complete, resubmit the request. When the job finishes, you will see a non-&#x60;null&#x60; value for the &#x60;mergeable&#x60; attribute in the response. If &#x60;mergeable&#x60; is &#x60;true&#x60;, then &#x60;merge_commit_sha&#x60; will be the SHA of the _test_ merge commit.  The value of the &#x60;merge_commit_sha&#x60; attribute changes depending on the state of the pull request. Before merging a pull request, the &#x60;merge_commit_sha&#x60; attribute holds the SHA of the _test_ merge commit. After merging a pull request, the &#x60;merge_commit_sha&#x60; attribute changes depending on how you merged the pull request:  *   If merged as a [merge commit](https://docs.github.com/articles/about-merge-methods-on-github/), &#x60;merge_commit_sha&#x60; represents the SHA of the merge commit. *   If merged via a [squash](https://docs.github.com/articles/about-merge-methods-on-github/#squashing-your-merge-commits), &#x60;merge_commit_sha&#x60; represents the SHA of the squashed commit on the base branch. *   If [rebased](https://docs.github.com/articles/about-merge-methods-on-github/#rebasing-and-merging-your-commits), &#x60;merge_commit_sha&#x60; represents the commit that the base branch was updated to.  Pass the appropriate [media type](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types) to fetch diff and patch formats.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;. - **&#x60;application/vnd.github.diff&#x60;**: For more information, see \&quot;[git-diff](https://git-scm.com/docs/git-diff)\&quot; in the Git documentation. If a diff is corrupt, contact us through the [GitHub Support portal](https://support.github.com/). Include the repository name and pull request ID in your message.
     * <p><b>200</b> - Pass the appropriate [media type](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types) to fetch diff and patch formats.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>406</b> - Unacceptable
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return PullRequest
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#get-a-pull-request">Get a pull request Documentation</a>
     */
    public PullRequest pullsGet(String owner, String repo, Integer pullNumber) throws RestClientException {
        return pullsGetWithHttpInfo(owner, repo, pullNumber).getBody();
    }

    /**
     * Get a pull request
     * Draft pull requests are available in public repositories with GitHub Free and GitHub Free for organizations, GitHub Pro, and legacy per-repository billing plans, and in public and private repositories with GitHub Team and GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  Lists details of a pull request by providing its number.  When you get, [create](https://docs.github.com/rest/pulls/pulls/#create-a-pull-request), or [edit](https://docs.github.com/rest/pulls/pulls#update-a-pull-request) a pull request, GitHub creates a merge commit to test whether the pull request can be automatically merged into the base branch. This test commit is not added to the base branch or the head branch. You can review the status of the test commit using the &#x60;mergeable&#x60; key. For more information, see \&quot;[Checking mergeability of pull requests](https://docs.github.com/rest/guides/getting-started-with-the-git-database-api#checking-mergeability-of-pull-requests)\&quot;.  The value of the &#x60;mergeable&#x60; attribute can be &#x60;true&#x60;, &#x60;false&#x60;, or &#x60;null&#x60;. If the value is &#x60;null&#x60;, then GitHub has started a background job to compute the mergeability. After giving the job time to complete, resubmit the request. When the job finishes, you will see a non-&#x60;null&#x60; value for the &#x60;mergeable&#x60; attribute in the response. If &#x60;mergeable&#x60; is &#x60;true&#x60;, then &#x60;merge_commit_sha&#x60; will be the SHA of the _test_ merge commit.  The value of the &#x60;merge_commit_sha&#x60; attribute changes depending on the state of the pull request. Before merging a pull request, the &#x60;merge_commit_sha&#x60; attribute holds the SHA of the _test_ merge commit. After merging a pull request, the &#x60;merge_commit_sha&#x60; attribute changes depending on how you merged the pull request:  *   If merged as a [merge commit](https://docs.github.com/articles/about-merge-methods-on-github/), &#x60;merge_commit_sha&#x60; represents the SHA of the merge commit. *   If merged via a [squash](https://docs.github.com/articles/about-merge-methods-on-github/#squashing-your-merge-commits), &#x60;merge_commit_sha&#x60; represents the SHA of the squashed commit on the base branch. *   If [rebased](https://docs.github.com/articles/about-merge-methods-on-github/#rebasing-and-merging-your-commits), &#x60;merge_commit_sha&#x60; represents the commit that the base branch was updated to.  Pass the appropriate [media type](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types) to fetch diff and patch formats.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;. - **&#x60;application/vnd.github.diff&#x60;**: For more information, see \&quot;[git-diff](https://git-scm.com/docs/git-diff)\&quot; in the Git documentation. If a diff is corrupt, contact us through the [GitHub Support portal](https://support.github.com/). Include the repository name and pull request ID in your message.
     * <p><b>200</b> - Pass the appropriate [media type](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types) to fetch diff and patch formats.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>406</b> - Unacceptable
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return ResponseEntity&lt;PullRequest&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#get-a-pull-request">Get a pull request Documentation</a>
     */
    public ResponseEntity<PullRequest> pullsGetWithHttpInfo(String owner, String repo, Integer pullNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsGet");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsGet");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsGet");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<PullRequest> returnType = new ParameterizedTypeReference<PullRequest>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get the result of an asynchronous merge
     * Fetches the current result of an asynchronous merge request, identified by the UUID that was returned when the merge was requested.  While the request&#x27;s status is &#x60;pending&#x60;, the response includes the UUID, merge method, merge action, and expected head SHA of the request. Once the asynchronous request completes, its status is one of:  - &#x60;merged&#x60;: The pull request was merged into the base branch. The response includes the merge commit OID. - &#x60;enqueued&#x60;: The pull request was added to a merge queue. - &#x60;failed&#x60;: The request failed. The response includes a message describing the failure.  An &#x60;enqueued&#x60; result is final for the merge queue requests and does not mean the pull request has merged. This result does not change when the merge queue later merges the pull request. To get the eventual merge status, [check if a pull request has been merged](https://docs.github.com/rest/pulls/pulls#check-if-a-pull-request-has-been-merged).  The result of an asynchronous merge request is retained for 24 hours after its most recent update. After this window the request expires and this endpoint returns a &#x60;404&#x60; response for its UUID.
     * <p><b>200</b> - the current result of the asynchronous merge request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param uuid The UUID of the asynchronous merge request, as returned when the merge was requested. (required)
     * @return PullRequestMergeAsyncResult
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#get-the-result-of-an-asynchronous-merge">Get the result of an asynchronous merge Documentation</a>
     */
    public PullRequestMergeAsyncResult pullsGetMergeAsyncResult(String owner, String repo, Integer pullNumber, String uuid) throws RestClientException {
        return pullsGetMergeAsyncResultWithHttpInfo(owner, repo, pullNumber, uuid).getBody();
    }

    /**
     * Get the result of an asynchronous merge
     * Fetches the current result of an asynchronous merge request, identified by the UUID that was returned when the merge was requested.  While the request&#x27;s status is &#x60;pending&#x60;, the response includes the UUID, merge method, merge action, and expected head SHA of the request. Once the asynchronous request completes, its status is one of:  - &#x60;merged&#x60;: The pull request was merged into the base branch. The response includes the merge commit OID. - &#x60;enqueued&#x60;: The pull request was added to a merge queue. - &#x60;failed&#x60;: The request failed. The response includes a message describing the failure.  An &#x60;enqueued&#x60; result is final for the merge queue requests and does not mean the pull request has merged. This result does not change when the merge queue later merges the pull request. To get the eventual merge status, [check if a pull request has been merged](https://docs.github.com/rest/pulls/pulls#check-if-a-pull-request-has-been-merged).  The result of an asynchronous merge request is retained for 24 hours after its most recent update. After this window the request expires and this endpoint returns a &#x60;404&#x60; response for its UUID.
     * <p><b>200</b> - the current result of the asynchronous merge request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param uuid The UUID of the asynchronous merge request, as returned when the merge was requested. (required)
     * @return ResponseEntity&lt;PullRequestMergeAsyncResult&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#get-the-result-of-an-asynchronous-merge">Get the result of an asynchronous merge Documentation</a>
     */
    public ResponseEntity<PullRequestMergeAsyncResult> pullsGetMergeAsyncResultWithHttpInfo(String owner, String repo, Integer pullNumber, String uuid) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsGetMergeAsyncResult");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsGetMergeAsyncResult");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsGetMergeAsyncResult");
        }
        // verify the required parameter 'uuid' is set
        if (uuid == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'uuid' when calling pullsGetMergeAsyncResult");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        uriVariables.put("uuid", uuid);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/merge-async/{uuid}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<PullRequestMergeAsyncResult> returnType = new ParameterizedTypeReference<PullRequestMergeAsyncResult>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a review for a pull request
     * Retrieves a pull request review by its ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return PullRequestReview
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#get-a-review-for-a-pull-request">Get a review for a pull request Documentation</a>
     */
    public PullRequestReview pullsGetReview(String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        return pullsGetReviewWithHttpInfo(owner, repo, pullNumber, reviewId).getBody();
    }

    /**
     * Get a review for a pull request
     * Retrieves a pull request review by its ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return ResponseEntity&lt;PullRequestReview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#get-a-review-for-a-pull-request">Get a review for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReview> pullsGetReviewWithHttpInfo(String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsGetReview");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsGetReview");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsGetReview");
        }
        // verify the required parameter 'reviewId' is set
        if (reviewId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'reviewId' when calling pullsGetReview");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        uriVariables.put("review_id", reviewId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/reviews/{review_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<PullRequestReview> returnType = new ParameterizedTypeReference<PullRequestReview>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a review comment for a pull request
     * Provides details for a specified review comment.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return PullRequestReviewComment
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#get-a-review-comment-for-a-pull-request">Get a review comment for a pull request Documentation</a>
     */
    public PullRequestReviewComment pullsGetReviewComment(String owner, String repo, Long commentId) throws RestClientException {
        return pullsGetReviewCommentWithHttpInfo(owner, repo, commentId).getBody();
    }

    /**
     * Get a review comment for a pull request
     * Provides details for a specified review comment.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;PullRequestReviewComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#get-a-review-comment-for-a-pull-request">Get a review comment for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReviewComment> pullsGetReviewCommentWithHttpInfo(String owner, String repo, Long commentId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsGetReviewComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsGetReviewComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling pullsGetReviewComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/comments/{comment_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<PullRequestReviewComment> returnType = new ParameterizedTypeReference<PullRequestReviewComment>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List pull requests
     * Lists pull requests in a specified repository.  Draft pull requests are available in public repositories with GitHub Free and GitHub Free for organizations, GitHub Pro, and legacy per-repository billing plans, and in public and private repositories with GitHub Team and GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param state Either &#x60;open&#x60;, &#x60;closed&#x60;, or &#x60;all&#x60; to filter by state. (optional, default to open)
     * @param head Filter pulls by head user or head organization and branch name in the format of &#x60;user:ref-name&#x60; or &#x60;organization:ref-name&#x60;. For example: &#x60;github:new-script-format&#x60; or &#x60;octocat:test-branch&#x60;. (optional)
     * @param base Filter pulls by base branch name. Example: &#x60;gh-pages&#x60;. (optional)
     * @param sort What to sort results by. &#x60;popularity&#x60; will sort by the number of comments. &#x60;long-running&#x60; will sort by date created and will limit the results to pull requests that have been open for more than a month and have had activity within the past month. (optional, default to created)
     * @param direction The direction of the sort. Default: &#x60;desc&#x60; when sort is &#x60;created&#x60; or sort is not specified, otherwise &#x60;asc&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;PullRequestSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#list-pull-requests">List pull requests Documentation</a>
     */
    public List<PullRequestSimple> pullsList(String owner, String repo, String state, String head, String base, String sort, String direction, Integer perPage, Integer page) throws RestClientException {
        return pullsListWithHttpInfo(owner, repo, state, head, base, sort, direction, perPage, page).getBody();
    }

    /**
     * List pull requests
     * Lists pull requests in a specified repository.  Draft pull requests are available in public repositories with GitHub Free and GitHub Free for organizations, GitHub Pro, and legacy per-repository billing plans, and in public and private repositories with GitHub Team and GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param state Either &#x60;open&#x60;, &#x60;closed&#x60;, or &#x60;all&#x60; to filter by state. (optional, default to open)
     * @param head Filter pulls by head user or head organization and branch name in the format of &#x60;user:ref-name&#x60; or &#x60;organization:ref-name&#x60;. For example: &#x60;github:new-script-format&#x60; or &#x60;octocat:test-branch&#x60;. (optional)
     * @param base Filter pulls by base branch name. Example: &#x60;gh-pages&#x60;. (optional)
     * @param sort What to sort results by. &#x60;popularity&#x60; will sort by the number of comments. &#x60;long-running&#x60; will sort by date created and will limit the results to pull requests that have been open for more than a month and have had activity within the past month. (optional, default to created)
     * @param direction The direction of the sort. Default: &#x60;desc&#x60; when sort is &#x60;created&#x60; or sort is not specified, otherwise &#x60;asc&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;PullRequestSimple&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#list-pull-requests">List pull requests Documentation</a>
     */
    public ResponseEntity<List<PullRequestSimple>> pullsListWithHttpInfo(String owner, String repo, String state, String head, String base, String sort, String direction, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsList");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsList");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "state", state));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "head", head));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "base", base));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<PullRequestSimple>> returnType = new ParameterizedTypeReference<List<PullRequestSimple>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List comments for a pull request review
     * Lists comments for a specific pull request review.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;ReviewComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#list-comments-for-a-pull-request-review">List comments for a pull request review Documentation</a>
     */
    public List<ReviewComment> pullsListCommentsForReview(String owner, String repo, Integer pullNumber, Integer reviewId, Integer perPage, Integer page) throws RestClientException {
        return pullsListCommentsForReviewWithHttpInfo(owner, repo, pullNumber, reviewId, perPage, page).getBody();
    }

    /**
     * List comments for a pull request review
     * Lists comments for a specific pull request review.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;ReviewComment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#list-comments-for-a-pull-request-review">List comments for a pull request review Documentation</a>
     */
    public ResponseEntity<List<ReviewComment>> pullsListCommentsForReviewWithHttpInfo(String owner, String repo, Integer pullNumber, Integer reviewId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsListCommentsForReview");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsListCommentsForReview");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsListCommentsForReview");
        }
        // verify the required parameter 'reviewId' is set
        if (reviewId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'reviewId' when calling pullsListCommentsForReview");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        uriVariables.put("review_id", reviewId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/reviews/{review_id}/comments").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<ReviewComment>> returnType = new ParameterizedTypeReference<List<ReviewComment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List commits on a pull request
     * Lists a maximum of 250 commits for a pull request. To receive a complete commit list for pull requests with more than 250 commits, use the [List commits](https://docs.github.com/rest/commits/commits#list-commits) endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Commit&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#list-commits-on-a-pull-request">List commits on a pull request Documentation</a>
     */
    public List<Commit> pullsListCommits(String owner, String repo, Integer pullNumber, Integer perPage, Integer page) throws RestClientException {
        return pullsListCommitsWithHttpInfo(owner, repo, pullNumber, perPage, page).getBody();
    }

    /**
     * List commits on a pull request
     * Lists a maximum of 250 commits for a pull request. To receive a complete commit list for pull requests with more than 250 commits, use the [List commits](https://docs.github.com/rest/commits/commits#list-commits) endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Commit&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#list-commits-on-a-pull-request">List commits on a pull request Documentation</a>
     */
    public ResponseEntity<List<Commit>> pullsListCommitsWithHttpInfo(String owner, String repo, Integer pullNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsListCommits");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsListCommits");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsListCommits");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/commits").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<Commit>> returnType = new ParameterizedTypeReference<List<Commit>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List pull requests files
     * Lists the files in a specified pull request.  &gt; [!NOTE] &gt; Responses include a maximum of 3000 files. The paginated response returns 30 files per page by default.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;DiffEntry&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#list-pull-requests-files">List pull requests files Documentation</a>
     */
    public List<DiffEntry> pullsListFiles(String owner, String repo, Integer pullNumber, Integer perPage, Integer page) throws RestClientException {
        return pullsListFilesWithHttpInfo(owner, repo, pullNumber, perPage, page).getBody();
    }

    /**
     * List pull requests files
     * Lists the files in a specified pull request.  &gt; [!NOTE] &gt; Responses include a maximum of 3000 files. The paginated response returns 30 files per page by default.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;DiffEntry&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#list-pull-requests-files">List pull requests files Documentation</a>
     */
    public ResponseEntity<List<DiffEntry>> pullsListFilesWithHttpInfo(String owner, String repo, Integer pullNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsListFiles");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsListFiles");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsListFiles");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/files").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<DiffEntry>> returnType = new ParameterizedTypeReference<List<DiffEntry>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get all requested reviewers for a pull request
     * Gets the users or teams whose review is requested for a pull request. Once a requested reviewer submits a review, they are no longer considered a requested reviewer. Their review will instead be returned by the [List reviews for a pull request](https://docs.github.com/rest/pulls/reviews#list-reviews-for-a-pull-request) operation.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return PullRequestReviewRequest
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/review-requests#get-all-requested-reviewers-for-a-pull-request">Get all requested reviewers for a pull request Documentation</a>
     */
    public PullRequestReviewRequest pullsListRequestedReviewers(String owner, String repo, Integer pullNumber) throws RestClientException {
        return pullsListRequestedReviewersWithHttpInfo(owner, repo, pullNumber).getBody();
    }

    /**
     * Get all requested reviewers for a pull request
     * Gets the users or teams whose review is requested for a pull request. Once a requested reviewer submits a review, they are no longer considered a requested reviewer. Their review will instead be returned by the [List reviews for a pull request](https://docs.github.com/rest/pulls/reviews#list-reviews-for-a-pull-request) operation.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return ResponseEntity&lt;PullRequestReviewRequest&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/review-requests#get-all-requested-reviewers-for-a-pull-request">Get all requested reviewers for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReviewRequest> pullsListRequestedReviewersWithHttpInfo(String owner, String repo, Integer pullNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsListRequestedReviewers");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsListRequestedReviewers");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsListRequestedReviewers");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/requested_reviewers").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<PullRequestReviewRequest> returnType = new ParameterizedTypeReference<PullRequestReviewRequest>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List review comments on a pull request
     * Lists all review comments for a specified pull request. By default, review comments are in ascending order by ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param sort The property to sort the results by. (optional, default to created)
     * @param direction The direction to sort results. Ignored without &#x60;sort&#x60; parameter. (optional)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;PullRequestReviewComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#list-review-comments-on-a-pull-request">List review comments on a pull request Documentation</a>
     */
    public List<PullRequestReviewComment> pullsListReviewComments(String owner, String repo, Integer pullNumber, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        return pullsListReviewCommentsWithHttpInfo(owner, repo, pullNumber, sort, direction, since, perPage, page).getBody();
    }

    /**
     * List review comments on a pull request
     * Lists all review comments for a specified pull request. By default, review comments are in ascending order by ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param sort The property to sort the results by. (optional, default to created)
     * @param direction The direction to sort results. Ignored without &#x60;sort&#x60; parameter. (optional)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;PullRequestReviewComment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#list-review-comments-on-a-pull-request">List review comments on a pull request Documentation</a>
     */
    public ResponseEntity<List<PullRequestReviewComment>> pullsListReviewCommentsWithHttpInfo(String owner, String repo, Integer pullNumber, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsListReviewComments");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsListReviewComments");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsListReviewComments");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/comments").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "since", since));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<PullRequestReviewComment>> returnType = new ParameterizedTypeReference<List<PullRequestReviewComment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List review comments in a repository
     * Lists review comments for all pull requests in a repository. By default, review comments are in ascending order by ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param sort  (optional)
     * @param direction The direction to sort results. Ignored without &#x60;sort&#x60; parameter. (optional)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;PullRequestReviewComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#list-review-comments-in-a-repository">List review comments in a repository Documentation</a>
     */
    public List<PullRequestReviewComment> pullsListReviewCommentsForRepo(String owner, String repo, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        return pullsListReviewCommentsForRepoWithHttpInfo(owner, repo, sort, direction, since, perPage, page).getBody();
    }

    /**
     * List review comments in a repository
     * Lists review comments for all pull requests in a repository. By default, review comments are in ascending order by ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param sort  (optional)
     * @param direction The direction to sort results. Ignored without &#x60;sort&#x60; parameter. (optional)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;PullRequestReviewComment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#list-review-comments-in-a-repository">List review comments in a repository Documentation</a>
     */
    public ResponseEntity<List<PullRequestReviewComment>> pullsListReviewCommentsForRepoWithHttpInfo(String owner, String repo, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsListReviewCommentsForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsListReviewCommentsForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/comments").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "since", since));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<PullRequestReviewComment>> returnType = new ParameterizedTypeReference<List<PullRequestReviewComment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List reviews for a pull request
     * Lists all reviews for a specified pull request. The list of reviews returns in chronological order.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - The list of reviews returns in chronological order.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;PullRequestReview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#list-reviews-for-a-pull-request">List reviews for a pull request Documentation</a>
     */
    public List<PullRequestReview> pullsListReviews(String owner, String repo, Integer pullNumber, Integer perPage, Integer page) throws RestClientException {
        return pullsListReviewsWithHttpInfo(owner, repo, pullNumber, perPage, page).getBody();
    }

    /**
     * List reviews for a pull request
     * Lists all reviews for a specified pull request. The list of reviews returns in chronological order.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - The list of reviews returns in chronological order.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;PullRequestReview&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#list-reviews-for-a-pull-request">List reviews for a pull request Documentation</a>
     */
    public ResponseEntity<List<PullRequestReview>> pullsListReviewsWithHttpInfo(String owner, String repo, Integer pullNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsListReviews");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsListReviews");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsListReviews");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/reviews").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<PullRequestReview>> returnType = new ParameterizedTypeReference<List<PullRequestReview>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Merge a pull request
     * &gt; [!NOTE] &gt; We recommend using the [asynchronous merge API](https://docs.github.com/rest/pulls/pulls#merge-a-pull-request-asynchronously) instead. This endpoint does not support stacked pull requests or merging with a merge queue.  Merges a pull request into the base branch.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot; 
     * <p><b>200</b> - if merge was successful
     * <p><b>405</b> - Method Not Allowed if merge cannot be performed
     * <p><b>409</b> - Conflict if sha was provided and pull request head did not match
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return PullRequestMergeResult
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#merge-a-pull-request">Merge a pull request Documentation</a>
     */
    public PullRequestMergeResult pullsMerge(String owner, String repo, Integer pullNumber, PullNumberMergeBody body) throws RestClientException {
        return pullsMergeWithHttpInfo(owner, repo, pullNumber, body).getBody();
    }

    /**
     * Merge a pull request
     * &gt; [!NOTE] &gt; We recommend using the [asynchronous merge API](https://docs.github.com/rest/pulls/pulls#merge-a-pull-request-asynchronously) instead. This endpoint does not support stacked pull requests or merging with a merge queue.  Merges a pull request into the base branch.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot; 
     * <p><b>200</b> - if merge was successful
     * <p><b>405</b> - Method Not Allowed if merge cannot be performed
     * <p><b>409</b> - Conflict if sha was provided and pull request head did not match
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;PullRequestMergeResult&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#merge-a-pull-request">Merge a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestMergeResult> pullsMergeWithHttpInfo(String owner, String repo, Integer pullNumber, PullNumberMergeBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsMerge");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsMerge");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsMerge");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/merge").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestMergeResult> returnType = new ParameterizedTypeReference<PullRequestMergeResult>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Merge a pull request asynchronously
     * Merges a pull request into the base branch in the background or adds it to a merge queue. Background processing allows certain types of errors to be retried and reduces the risk of timeouts for complex merges.  This is the required API for merging stacked pull requests. For a stacked pull request, the operation includes all open downstack pull requests.  A new asynchronous merge request returns a &#x60;202&#x60; response with a UUID that can be used to [fetch the result of the merge](https://docs.github.com/rest/pulls/pulls#get-the-result-of-an-asynchronous-merge). If another asynchronous merge request is already pending for this pull request, a &#x60;409&#x60; response returns that request&#x27;s UUID and merge options instead.  If the pull request is already merged or already in a merge queue, a &#x60;200&#x60; response is returned immediately. A &#x60;merged&#x60; result includes the merge commit OID. An &#x60;enqueued&#x60; result means the pull request was added to the merge queue, not that it has merged.  If the pull request cannot be merged (e.g. because it is closed, or still a draft) this result will be returned immediately with a &#x60;400&#x60; response status. Branch protection rules and repository rules are not run at this stage, only basic pull request state checks are performed.
     * <p><b>202</b> - if the merge request was accepted and will run in the background
     * <p><b>200</b> - if the pull request was already merged, or is already in a merge queue
     * <p><b>409</b> - if there is an existing merge request already enqueued for this pull request
     * <p><b>400</b> - if the pull request is not ready to be merged, e.g. because it is closed
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return PullRequestMergeAsyncResult
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#merge-a-pull-request-asynchronously">Merge a pull request asynchronously Documentation</a>
     */
    public PullRequestMergeAsyncResult pullsMergeAsync(String owner, String repo, Integer pullNumber, PullNumberMergeasyncBody body) throws RestClientException {
        return pullsMergeAsyncWithHttpInfo(owner, repo, pullNumber, body).getBody();
    }

    /**
     * Merge a pull request asynchronously
     * Merges a pull request into the base branch in the background or adds it to a merge queue. Background processing allows certain types of errors to be retried and reduces the risk of timeouts for complex merges.  This is the required API for merging stacked pull requests. For a stacked pull request, the operation includes all open downstack pull requests.  A new asynchronous merge request returns a &#x60;202&#x60; response with a UUID that can be used to [fetch the result of the merge](https://docs.github.com/rest/pulls/pulls#get-the-result-of-an-asynchronous-merge). If another asynchronous merge request is already pending for this pull request, a &#x60;409&#x60; response returns that request&#x27;s UUID and merge options instead.  If the pull request is already merged or already in a merge queue, a &#x60;200&#x60; response is returned immediately. A &#x60;merged&#x60; result includes the merge commit OID. An &#x60;enqueued&#x60; result means the pull request was added to the merge queue, not that it has merged.  If the pull request cannot be merged (e.g. because it is closed, or still a draft) this result will be returned immediately with a &#x60;400&#x60; response status. Branch protection rules and repository rules are not run at this stage, only basic pull request state checks are performed.
     * <p><b>202</b> - if the merge request was accepted and will run in the background
     * <p><b>200</b> - if the pull request was already merged, or is already in a merge queue
     * <p><b>409</b> - if there is an existing merge request already enqueued for this pull request
     * <p><b>400</b> - if the pull request is not ready to be merged, e.g. because it is closed
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;PullRequestMergeAsyncResult&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#merge-a-pull-request-asynchronously">Merge a pull request asynchronously Documentation</a>
     */
    public ResponseEntity<PullRequestMergeAsyncResult> pullsMergeAsyncWithHttpInfo(String owner, String repo, Integer pullNumber, PullNumberMergeasyncBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsMergeAsync");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsMergeAsync");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsMergeAsync");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/merge-async").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestMergeAsyncResult> returnType = new ParameterizedTypeReference<PullRequestMergeAsyncResult>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove requested reviewers from a pull request
     * Removes review requests from a pull request for a given set of users and/or teams.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return PullRequestSimple
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/review-requests#remove-requested-reviewers-from-a-pull-request">Remove requested reviewers from a pull request Documentation</a>
     */
    public PullRequestSimple pullsRemoveRequestedReviewers(PullNumberRequestedReviewersBody1 body, String owner, String repo, Integer pullNumber) throws RestClientException {
        return pullsRemoveRequestedReviewersWithHttpInfo(body, owner, repo, pullNumber).getBody();
    }

    /**
     * Remove requested reviewers from a pull request
     * Removes review requests from a pull request for a given set of users and/or teams.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @return ResponseEntity&lt;PullRequestSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/review-requests#remove-requested-reviewers-from-a-pull-request">Remove requested reviewers from a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestSimple> pullsRemoveRequestedReviewersWithHttpInfo(PullNumberRequestedReviewersBody1 body, String owner, String repo, Integer pullNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullsRemoveRequestedReviewers");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsRemoveRequestedReviewers");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsRemoveRequestedReviewers");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsRemoveRequestedReviewers");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/requested_reviewers").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestSimple> returnType = new ParameterizedTypeReference<PullRequestSimple>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Request a Copilot code review for a pull request
     * Requests a Copilot code review for a pull request. Every call expresses intent to start a new review: if no Copilot review has been requested yet, an initial request is created; if the most recent Copilot review has already completed (including if it was later dismissed or superseded), a new request is created automatically to continue the review lifecycle. If a Copilot code review request is already pending for the pull request, no new request is created and the response is &#x60;409&#x60;.  If the actor or repository is not eligible for Copilot code review, the actor has no quota remaining, or the licensing organization is unavailable, no request is created and the response is &#x60;422&#x60; with a stable &#x60;failure_reason&#x60;. A &#x60;review_effort&#x60; is accepted only when that effort level is available for the repository and actor; an unrecognized or unavailable &#x60;review_effort&#x60; returns &#x60;422&#x60; with &#x60;failure_reason&#x60; &#x60;INVALID_REVIEW_EFFORT&#x60;. If the actor, repository owner, or requesting application owner has been flagged, the response is &#x60;403&#x60; with &#x60;failure_reason&#x60; &#x60;ACTOR_FLAGGED&#x60;. If the per-actor or per-owner request rate limit is exceeded, the response is &#x60;429&#x60; with &#x60;failure_reason&#x60; &#x60;RATE_LIMITED&#x60;. If Copilot code review cannot be serviced right now, the response is &#x60;503&#x60;.  Existing human and team review requests on the pull request are left unchanged.
     * <p><b>201</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden. &#x60;failure_reason&#x60; is &#x60;ACTOR_FLAGGED&#x60; when the actor, repository owner, or requesting application owner has been flagged; it is absent for other authorization failures.
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict, a Copilot code review request is already pending for this pull request
     * <p><b>422</b> - Validation failed. &#x60;failure_reason&#x60; is present for a stable business denial (the actor or repository is not eligible, the actor has no quota remaining, or the licensing organization is unavailable) and absent when the request body fails generic request validation. &#x60;failure_reason&#x60; is &#x60;INVALID_REVIEW_EFFORT&#x60; when the requested &#x60;review_effort&#x60; is unrecognized or not available for the repository and actor, and &#x60;message&#x60; lists the available effort levels.
     * <p><b>429</b> - Too many requests. The per-actor or per-owner Copilot code review request rate limit has been exceeded. &#x60;failure_reason&#x60; is &#x60;RATE_LIMITED&#x60;.
     * <p><b>503</b> - Service unavailable, Copilot code review cannot be serviced right now
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return CopilotCodeReviewRequest
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/copilot-code-review#request-a-copilot-code-review-for-a-pull-request">Request a Copilot code review for a pull request Documentation</a>
     */
    public CopilotCodeReviewRequest pullsRequestCopilotCodeReview(String owner, String repo, Integer pullNumber, PullNumberCopilotcodereviewBody body) throws RestClientException {
        return pullsRequestCopilotCodeReviewWithHttpInfo(owner, repo, pullNumber, body).getBody();
    }

    /**
     * Request a Copilot code review for a pull request
     * Requests a Copilot code review for a pull request. Every call expresses intent to start a new review: if no Copilot review has been requested yet, an initial request is created; if the most recent Copilot review has already completed (including if it was later dismissed or superseded), a new request is created automatically to continue the review lifecycle. If a Copilot code review request is already pending for the pull request, no new request is created and the response is &#x60;409&#x60;.  If the actor or repository is not eligible for Copilot code review, the actor has no quota remaining, or the licensing organization is unavailable, no request is created and the response is &#x60;422&#x60; with a stable &#x60;failure_reason&#x60;. A &#x60;review_effort&#x60; is accepted only when that effort level is available for the repository and actor; an unrecognized or unavailable &#x60;review_effort&#x60; returns &#x60;422&#x60; with &#x60;failure_reason&#x60; &#x60;INVALID_REVIEW_EFFORT&#x60;. If the actor, repository owner, or requesting application owner has been flagged, the response is &#x60;403&#x60; with &#x60;failure_reason&#x60; &#x60;ACTOR_FLAGGED&#x60;. If the per-actor or per-owner request rate limit is exceeded, the response is &#x60;429&#x60; with &#x60;failure_reason&#x60; &#x60;RATE_LIMITED&#x60;. If Copilot code review cannot be serviced right now, the response is &#x60;503&#x60;.  Existing human and team review requests on the pull request are left unchanged.
     * <p><b>201</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden. &#x60;failure_reason&#x60; is &#x60;ACTOR_FLAGGED&#x60; when the actor, repository owner, or requesting application owner has been flagged; it is absent for other authorization failures.
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict, a Copilot code review request is already pending for this pull request
     * <p><b>422</b> - Validation failed. &#x60;failure_reason&#x60; is present for a stable business denial (the actor or repository is not eligible, the actor has no quota remaining, or the licensing organization is unavailable) and absent when the request body fails generic request validation. &#x60;failure_reason&#x60; is &#x60;INVALID_REVIEW_EFFORT&#x60; when the requested &#x60;review_effort&#x60; is unrecognized or not available for the repository and actor, and &#x60;message&#x60; lists the available effort levels.
     * <p><b>429</b> - Too many requests. The per-actor or per-owner Copilot code review request rate limit has been exceeded. &#x60;failure_reason&#x60; is &#x60;RATE_LIMITED&#x60;.
     * <p><b>503</b> - Service unavailable, Copilot code review cannot be serviced right now
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;CopilotCodeReviewRequest&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/copilot-code-review#request-a-copilot-code-review-for-a-pull-request">Request a Copilot code review for a pull request Documentation</a>
     */
    public ResponseEntity<CopilotCodeReviewRequest> pullsRequestCopilotCodeReviewWithHttpInfo(String owner, String repo, Integer pullNumber, PullNumberCopilotcodereviewBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsRequestCopilotCodeReview");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsRequestCopilotCodeReview");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsRequestCopilotCodeReview");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/copilot-code-review").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<CopilotCodeReviewRequest> returnType = new ParameterizedTypeReference<CopilotCodeReviewRequest>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Request reviewers for a pull request
     * Requests reviews for a pull request from a given set of users and/or teams. This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>201</b> - Response
     * <p><b>422</b> - Unprocessable Entity if user is not a collaborator
     * <p><b>403</b> - Forbidden
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return PullRequestSimple
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/review-requests#request-reviewers-for-a-pull-request">Request reviewers for a pull request Documentation</a>
     */
    public PullRequestSimple pullsRequestReviewers(String owner, String repo, Integer pullNumber, PullNumberRequestedReviewersBody body) throws RestClientException {
        return pullsRequestReviewersWithHttpInfo(owner, repo, pullNumber, body).getBody();
    }

    /**
     * Request reviewers for a pull request
     * Requests reviews for a pull request from a given set of users and/or teams. This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>201</b> - Response
     * <p><b>422</b> - Unprocessable Entity if user is not a collaborator
     * <p><b>403</b> - Forbidden
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;PullRequestSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/review-requests#request-reviewers-for-a-pull-request">Request reviewers for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestSimple> pullsRequestReviewersWithHttpInfo(String owner, String repo, Integer pullNumber, PullNumberRequestedReviewersBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsRequestReviewers");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsRequestReviewers");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsRequestReviewers");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/requested_reviewers").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestSimple> returnType = new ParameterizedTypeReference<PullRequestSimple>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Rerequest reviewers for a pull request
     * Rerequests reviews for a pull request from a given set of users and/or teams. This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>201</b> - Response
     * <p><b>422</b> - Unprocessable Entity if user is not a collaborator
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return PullRequestSimple
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/review-requests#rerequest-reviewers-for-a-pull-request">Rerequest reviewers for a pull request Documentation</a>
     */
    public PullRequestSimple pullsRerequestReviewers(String owner, String repo, Integer pullNumber, RequestedReviewersRerequestBody body) throws RestClientException {
        return pullsRerequestReviewersWithHttpInfo(owner, repo, pullNumber, body).getBody();
    }

    /**
     * Rerequest reviewers for a pull request
     * Rerequests reviews for a pull request from a given set of users and/or teams. This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>201</b> - Response
     * <p><b>422</b> - Unprocessable Entity if user is not a collaborator
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;PullRequestSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/review-requests#rerequest-reviewers-for-a-pull-request">Rerequest reviewers for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestSimple> pullsRerequestReviewersWithHttpInfo(String owner, String repo, Integer pullNumber, RequestedReviewersRerequestBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsRerequestReviewers");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsRerequestReviewers");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsRerequestReviewers");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/requested_reviewers/rerequest").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestSimple> returnType = new ParameterizedTypeReference<PullRequestSimple>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Submit a review for a pull request
     * Submits a pending review for a pull request. For more information about creating a pending review for a pull request, see \&quot;[Create a review for a pull request](https://docs.github.com/rest/pulls/reviews#create-a-review-for-a-pull-request).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return PullRequestReview
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#submit-a-review-for-a-pull-request">Submit a review for a pull request Documentation</a>
     */
    public PullRequestReview pullsSubmitReview(ReviewIdEventsBody body, String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        return pullsSubmitReviewWithHttpInfo(body, owner, repo, pullNumber, reviewId).getBody();
    }

    /**
     * Submit a review for a pull request
     * Submits a pending review for a pull request. For more information about creating a pending review for a pull request, see \&quot;[Create a review for a pull request](https://docs.github.com/rest/pulls/reviews#create-a-review-for-a-pull-request).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return ResponseEntity&lt;PullRequestReview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#submit-a-review-for-a-pull-request">Submit a review for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReview> pullsSubmitReviewWithHttpInfo(ReviewIdEventsBody body, String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullsSubmitReview");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsSubmitReview");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsSubmitReview");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsSubmitReview");
        }
        // verify the required parameter 'reviewId' is set
        if (reviewId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'reviewId' when calling pullsSubmitReview");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        uriVariables.put("review_id", reviewId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/reviews/{review_id}/events").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestReview> returnType = new ParameterizedTypeReference<PullRequestReview>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a pull request
     * Draft pull requests are available in public repositories with GitHub Free and GitHub Free for organizations, GitHub Pro, and legacy per-repository billing plans, and in public and private repositories with GitHub Team and GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To open or update a pull request in a public repository, you must have write access to the head or the source branch. For organization-owned repositories, you must be a member of the organization that owns the repository to open or update a pull request.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return PullRequest
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#update-a-pull-request">Update a pull request Documentation</a>
     */
    public PullRequest pullsUpdate(String owner, String repo, Integer pullNumber, PullsPullNumberBody body) throws RestClientException {
        return pullsUpdateWithHttpInfo(owner, repo, pullNumber, body).getBody();
    }

    /**
     * Update a pull request
     * Draft pull requests are available in public repositories with GitHub Free and GitHub Free for organizations, GitHub Pro, and legacy per-repository billing plans, and in public and private repositories with GitHub Team and GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To open or update a pull request in a public repository, you must have write access to the head or the source branch. For organization-owned repositories, you must be a member of the organization that owns the repository to open or update a pull request.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;PullRequest&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#update-a-pull-request">Update a pull request Documentation</a>
     */
    public ResponseEntity<PullRequest> pullsUpdateWithHttpInfo(String owner, String repo, Integer pullNumber, PullsPullNumberBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsUpdate");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsUpdate");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsUpdate");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequest> returnType = new ParameterizedTypeReference<PullRequest>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a pull request branch
     * Updates the pull request branch with the latest upstream changes by merging HEAD from the base branch into the pull request branch. Note: If making a request on behalf of a GitHub App you must also have permissions to write the contents of the head repository.
     * <p><b>202</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return InlineResponse2022
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#update-a-pull-request-branch">Update a pull request branch Documentation</a>
     */
    public InlineResponse2022 pullsUpdateBranch(String owner, String repo, Integer pullNumber, PullNumberUpdatebranchBody body) throws RestClientException {
        return pullsUpdateBranchWithHttpInfo(owner, repo, pullNumber, body).getBody();
    }

    /**
     * Update a pull request branch
     * Updates the pull request branch with the latest upstream changes by merging HEAD from the base branch into the pull request branch. Note: If making a request on behalf of a GitHub App you must also have permissions to write the contents of the head repository.
     * <p><b>202</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;InlineResponse2022&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/pulls#update-a-pull-request-branch">Update a pull request branch Documentation</a>
     */
    public ResponseEntity<InlineResponse2022> pullsUpdateBranchWithHttpInfo(String owner, String repo, Integer pullNumber, PullNumberUpdatebranchBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsUpdateBranch");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsUpdateBranch");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsUpdateBranch");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/update-branch").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse2022> returnType = new ParameterizedTypeReference<InlineResponse2022>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a review for a pull request
     * Updates the contents of a specified review summary comment.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return PullRequestReview
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#update-a-review-for-a-pull-request">Update a review for a pull request Documentation</a>
     */
    public PullRequestReview pullsUpdateReview(ReviewsReviewIdBody body, String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        return pullsUpdateReviewWithHttpInfo(body, owner, repo, pullNumber, reviewId).getBody();
    }

    /**
     * Update a review for a pull request
     * Updates the contents of a specified review summary comment.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param pullNumber The number that identifies the pull request. (required)
     * @param reviewId The unique identifier of the review. (required)
     * @return ResponseEntity&lt;PullRequestReview&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/reviews#update-a-review-for-a-pull-request">Update a review for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReview> pullsUpdateReviewWithHttpInfo(ReviewsReviewIdBody body, String owner, String repo, Integer pullNumber, Integer reviewId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullsUpdateReview");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsUpdateReview");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsUpdateReview");
        }
        // verify the required parameter 'pullNumber' is set
        if (pullNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'pullNumber' when calling pullsUpdateReview");
        }
        // verify the required parameter 'reviewId' is set
        if (reviewId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'reviewId' when calling pullsUpdateReview");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("pull_number", pullNumber);
        uriVariables.put("review_id", reviewId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/{pull_number}/reviews/{review_id}").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestReview> returnType = new ParameterizedTypeReference<PullRequestReview>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a review comment for a pull request
     * Edits the content of a specified review comment.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return PullRequestReviewComment
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#update-a-review-comment-for-a-pull-request">Update a review comment for a pull request Documentation</a>
     */
    public PullRequestReviewComment pullsUpdateReviewComment(CommentsCommentIdBody2 body, String owner, String repo, Long commentId) throws RestClientException {
        return pullsUpdateReviewCommentWithHttpInfo(body, owner, repo, commentId).getBody();
    }

    /**
     * Update a review comment for a pull request
     * Edits the content of a specified review comment.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github-commitcomment.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github-commitcomment.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github-commitcomment.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github-commitcomment.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;PullRequestReviewComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/pulls/comments#update-a-review-comment-for-a-pull-request">Update a review comment for a pull request Documentation</a>
     */
    public ResponseEntity<PullRequestReviewComment> pullsUpdateReviewCommentWithHttpInfo(CommentsCommentIdBody2 body, String owner, String repo, Long commentId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling pullsUpdateReviewComment");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling pullsUpdateReviewComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling pullsUpdateReviewComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling pullsUpdateReviewComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/pulls/comments/{comment_id}").buildAndExpand(uriVariables).toUriString();
        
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

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<PullRequestReviewComment> returnType = new ParameterizedTypeReference<PullRequestReviewComment>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
