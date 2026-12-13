package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.ArtifactsArtifactNumberBody;
import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.CommentsCommentIdBody1;
import java.util.Date;
import ai.gebo.github.client.model.DependenciesBlockedByBody;
import ai.gebo.github.client.model.InlineResponse20042;
import ai.gebo.github.client.model.InlineResponse20043;
import ai.gebo.github.client.model.InlineResponse503;
import ai.gebo.github.client.model.Issue;
import ai.gebo.github.client.model.IssueArtifact;
import ai.gebo.github.client.model.IssueComment;
import ai.gebo.github.client.model.IssueEvent;
import ai.gebo.github.client.model.IssueEventForIssue;
import ai.gebo.github.client.model.IssueFieldValue;
import ai.gebo.github.client.model.IssueNumberArtifactsBody;
import ai.gebo.github.client.model.IssueNumberAssigneesBody;
import ai.gebo.github.client.model.IssueNumberAssigneesBody1;
import ai.gebo.github.client.model.IssueNumberCommentsBody;
import ai.gebo.github.client.model.IssueNumberIssuefieldvaluesBody;
import ai.gebo.github.client.model.IssueNumberIssuefieldvaluesBody1;
import ai.gebo.github.client.model.IssueNumberLockBody;
import ai.gebo.github.client.model.IssueNumberRelatesToBody;
import ai.gebo.github.client.model.IssueNumberSubIssueBody;
import ai.gebo.github.client.model.IssueNumberSubIssuesBody;
import ai.gebo.github.client.model.IssueSuggestion;
import ai.gebo.github.client.model.IssuesIssueNumberBody;
import ai.gebo.github.client.model.Label;
import ai.gebo.github.client.model.LabelsNameBody;
import ai.gebo.github.client.model.Milestone;
import ai.gebo.github.client.model.MilestonesMilestoneNumberBody;
import ai.gebo.github.client.model.RepoIssuesBody;
import ai.gebo.github.client.model.RepoLabelsBody;
import ai.gebo.github.client.model.RepoMilestonesBody;
import ai.gebo.github.client.model.SimpleUser;
import ai.gebo.github.client.model.SubIssuesPriorityBody;
import ai.gebo.github.client.model.TimelineIssueEvents;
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

public class IssuesApi {
    private ApiClient apiClient;

     public IssuesApi() {
        this(new ApiClient());
    }
    public IssuesApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Add assignees to an issue
     * Adds up to 10 assignees to an issue. Users already assigned to an issue are not replaced.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#add-assignees-to-an-issue">Add assignees to an issue Documentation</a>
     */
    public Issue issuesAddAssignees(String owner, String repo, Integer issueNumber, IssueNumberAssigneesBody body) throws RestClientException {
        return issuesAddAssigneesWithHttpInfo(owner, repo, issueNumber, body).getBody();
    }

    /**
     * Add assignees to an issue
     * Adds up to 10 assignees to an issue. Users already assigned to an issue are not replaced.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#add-assignees-to-an-issue">Add assignees to an issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesAddAssigneesWithHttpInfo(String owner, String repo, Integer issueNumber, IssueNumberAssigneesBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesAddAssignees");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesAddAssignees");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesAddAssignees");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/assignees").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add a dependency an issue is blocked by
     * You can use the REST API to add a &#x27;blocked by&#x27; relationship to an issue.  Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see [Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits) and [Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>403</b> - Forbidden
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-dependencies#add-a-dependency-an-issue-is-blocked-by">Add a dependency an issue is blocked by Documentation</a>
     */
    public Issue issuesAddBlockedByDependency(DependenciesBlockedByBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesAddBlockedByDependencyWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Add a dependency an issue is blocked by
     * You can use the REST API to add a &#x27;blocked by&#x27; relationship to an issue.  Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see [Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits) and [Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>403</b> - Forbidden
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-dependencies#add-a-dependency-an-issue-is-blocked-by">Add a dependency an issue is blocked by Documentation</a>
     */
    public ResponseEntity<Issue> issuesAddBlockedByDependencyWithHttpInfo(DependenciesBlockedByBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesAddBlockedByDependency");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesAddBlockedByDependency");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesAddBlockedByDependency");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesAddBlockedByDependency");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/dependencies/blocked_by").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add issue field values to an issue
     * Add custom field values to an issue. You can set values for issue fields that have been defined for the repository&#x27;s owner. Adding an empty array will clear all existing field values for the issue.  This endpoint supports the following field data types: - **&#x60;text&#x60;**: String values for text fields - **&#x60;single_select&#x60;**: Option names for single-select fields (must match an existing option name) - **&#x60;number&#x60;**: Numeric values for number fields - **&#x60;date&#x60;**: ISO 8601 date strings for date fields  Only users with push access to the repository can add issue field values. If you don&#x27;t have the proper permissions, you&#x27;ll receive a &#x60;403 Forbidden&#x60; response.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return List&lt;IssueFieldValue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-field-values#add-issue-field-values-to-an-issue">Add issue field values to an issue Documentation</a>
     */
    public List<IssueFieldValue> issuesAddIssueFieldValues(IssueNumberIssuefieldvaluesBody1 body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesAddIssueFieldValuesWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Add issue field values to an issue
     * Add custom field values to an issue. You can set values for issue fields that have been defined for the repository&#x27;s owner. Adding an empty array will clear all existing field values for the issue.  This endpoint supports the following field data types: - **&#x60;text&#x60;**: String values for text fields - **&#x60;single_select&#x60;**: Option names for single-select fields (must match an existing option name) - **&#x60;number&#x60;**: Numeric values for number fields - **&#x60;date&#x60;**: ISO 8601 date strings for date fields  Only users with push access to the repository can add issue field values. If you don&#x27;t have the proper permissions, you&#x27;ll receive a &#x60;403 Forbidden&#x60; response.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;List&lt;IssueFieldValue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-field-values#add-issue-field-values-to-an-issue">Add issue field values to an issue Documentation</a>
     */
    public ResponseEntity<List<IssueFieldValue>> issuesAddIssueFieldValuesWithHttpInfo(IssueNumberIssuefieldvaluesBody1 body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesAddIssueFieldValues");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesAddIssueFieldValues");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesAddIssueFieldValues");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesAddIssueFieldValues");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/issue-field-values").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<IssueFieldValue>> returnType = new ParameterizedTypeReference<List<IssueFieldValue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add labels to an issue
     * Adds labels to an issue.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return List&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#add-labels-to-an-issue">Add labels to an issue Documentation</a>
     */
    public List<Label> issuesAddLabels(String owner, String repo, Integer issueNumber, Object body) throws RestClientException {
        return issuesAddLabelsWithHttpInfo(owner, repo, issueNumber, body).getBody();
    }

    /**
     * Add labels to an issue
     * Adds labels to an issue.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;List&lt;Label&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#add-labels-to-an-issue">Add labels to an issue Documentation</a>
     */
    public ResponseEntity<List<Label>> issuesAddLabelsWithHttpInfo(String owner, String repo, Integer issueNumber, Object body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesAddLabels");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesAddLabels");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesAddLabels");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Label>> returnType = new ParameterizedTypeReference<List<Label>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add a related issue
     * You can use the REST API to mark an issue as related to another issue.  Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see [Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits) and [Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#add-a-related-issue">Add a related issue Documentation</a>
     */
    public Issue issuesAddRelatesTo(IssueNumberRelatesToBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesAddRelatesToWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Add a related issue
     * You can use the REST API to mark an issue as related to another issue.  Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see [Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits) and [Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#add-a-related-issue">Add a related issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesAddRelatesToWithHttpInfo(IssueNumberRelatesToBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesAddRelatesTo");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesAddRelatesTo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesAddRelatesTo");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesAddRelatesTo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/relates_to").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add sub-issue
     * You can use the REST API to add sub-issues to issues.  Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#add-sub-issue">Add sub-issue Documentation</a>
     */
    public Issue issuesAddSubIssue(IssueNumberSubIssuesBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesAddSubIssueWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Add sub-issue
     * You can use the REST API to add sub-issues to issues.  Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#add-sub-issue">Add sub-issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesAddSubIssueWithHttpInfo(IssueNumberSubIssuesBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesAddSubIssue");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesAddSubIssue");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesAddSubIssue");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesAddSubIssue");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/sub_issues").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Approve an issue suggestion
     * Approves a pending suggestion on an issue. Applies the proposed change (creating the corresponding timeline event), transitions the suggestion to &#x60;approved&#x60;, and dismisses any competing pending suggestions for the same change.  Requires triage access to the repository. Approving a suggestion also requires permission to perform the change it applies (for example, setting the issue type, adding a label or assignee, or closing the issue); this only affects fine-grained access tokens and GitHub Apps whose permissions are narrower than the triage role. This endpoint only supports issues, not pull requests.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param suggestionId The unique identifier of the suggestion. (required)
     * @return IssueSuggestion
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#approve-an-issue-suggestion">Approve an issue suggestion Documentation</a>
     */
    public IssueSuggestion issuesApproveSuggestion(String owner, String repo, Integer issueNumber, Integer suggestionId) throws RestClientException {
        return issuesApproveSuggestionWithHttpInfo(owner, repo, issueNumber, suggestionId).getBody();
    }

    /**
     * Approve an issue suggestion
     * Approves a pending suggestion on an issue. Applies the proposed change (creating the corresponding timeline event), transitions the suggestion to &#x60;approved&#x60;, and dismisses any competing pending suggestions for the same change.  Requires triage access to the repository. Approving a suggestion also requires permission to perform the change it applies (for example, setting the issue type, adding a label or assignee, or closing the issue); this only affects fine-grained access tokens and GitHub Apps whose permissions are narrower than the triage role. This endpoint only supports issues, not pull requests.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param suggestionId The unique identifier of the suggestion. (required)
     * @return ResponseEntity&lt;IssueSuggestion&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#approve-an-issue-suggestion">Approve an issue suggestion Documentation</a>
     */
    public ResponseEntity<IssueSuggestion> issuesApproveSuggestionWithHttpInfo(String owner, String repo, Integer issueNumber, Integer suggestionId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesApproveSuggestion");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesApproveSuggestion");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesApproveSuggestion");
        }
        // verify the required parameter 'suggestionId' is set
        if (suggestionId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'suggestionId' when calling issuesApproveSuggestion");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("suggestion_id", suggestionId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/suggestions/{suggestion_id}/approve").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueSuggestion> returnType = new ParameterizedTypeReference<IssueSuggestion>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Check if a user can be assigned
     * Checks if a user has permission to be assigned to an issue in this repository.  If the &#x60;assignee&#x60; can be assigned to issues in the repository, a &#x60;204&#x60; header with no content is returned.  Otherwise a &#x60;404&#x60; status code is returned.
     * <p><b>204</b> - If the &#x60;assignee&#x60; can be assigned to issues in the repository, a &#x60;204&#x60; header with no content is returned.
     * <p><b>404</b> - Otherwise a &#x60;404&#x60; status code is returned.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param assignee  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#check-if-a-user-can-be-assigned">Check if a user can be assigned Documentation</a>
     */
    public void issuesCheckUserCanBeAssigned(String owner, String repo, String assignee) throws RestClientException {
        issuesCheckUserCanBeAssignedWithHttpInfo(owner, repo, assignee);
    }

    /**
     * Check if a user can be assigned
     * Checks if a user has permission to be assigned to an issue in this repository.  If the &#x60;assignee&#x60; can be assigned to issues in the repository, a &#x60;204&#x60; header with no content is returned.  Otherwise a &#x60;404&#x60; status code is returned.
     * <p><b>204</b> - If the &#x60;assignee&#x60; can be assigned to issues in the repository, a &#x60;204&#x60; header with no content is returned.
     * <p><b>404</b> - Otherwise a &#x60;404&#x60; status code is returned.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param assignee  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#check-if-a-user-can-be-assigned">Check if a user can be assigned Documentation</a>
     */
    public ResponseEntity<Void> issuesCheckUserCanBeAssignedWithHttpInfo(String owner, String repo, String assignee) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesCheckUserCanBeAssigned");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesCheckUserCanBeAssigned");
        }
        // verify the required parameter 'assignee' is set
        if (assignee == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'assignee' when calling issuesCheckUserCanBeAssigned");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("assignee", assignee);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/assignees/{assignee}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Check if a user can be assigned to a issue
     * Checks if a user has permission to be assigned to a specific issue.  If the &#x60;assignee&#x60; can be assigned to this issue, a &#x60;204&#x60; status code with no content is returned.  Otherwise a &#x60;404&#x60; status code is returned.
     * <p><b>204</b> - Response if &#x60;assignee&#x60; can be assigned to &#x60;issue_number&#x60;
     * <p><b>404</b> - Response if &#x60;assignee&#x60; can not be assigned to &#x60;issue_number&#x60;
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param assignee  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#check-if-a-user-can-be-assigned-to-a-issue">Check if a user can be assigned to a issue Documentation</a>
     */
    public void issuesCheckUserCanBeAssignedToIssue(String owner, String repo, Integer issueNumber, String assignee) throws RestClientException {
        issuesCheckUserCanBeAssignedToIssueWithHttpInfo(owner, repo, issueNumber, assignee);
    }

    /**
     * Check if a user can be assigned to a issue
     * Checks if a user has permission to be assigned to a specific issue.  If the &#x60;assignee&#x60; can be assigned to this issue, a &#x60;204&#x60; status code with no content is returned.  Otherwise a &#x60;404&#x60; status code is returned.
     * <p><b>204</b> - Response if &#x60;assignee&#x60; can be assigned to &#x60;issue_number&#x60;
     * <p><b>404</b> - Response if &#x60;assignee&#x60; can not be assigned to &#x60;issue_number&#x60;
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param assignee  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#check-if-a-user-can-be-assigned-to-a-issue">Check if a user can be assigned to a issue Documentation</a>
     */
    public ResponseEntity<Void> issuesCheckUserCanBeAssignedToIssueWithHttpInfo(String owner, String repo, Integer issueNumber, String assignee) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesCheckUserCanBeAssignedToIssue");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesCheckUserCanBeAssignedToIssue");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesCheckUserCanBeAssignedToIssue");
        }
        // verify the required parameter 'assignee' is set
        if (assignee == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'assignee' when calling issuesCheckUserCanBeAssignedToIssue");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("assignee", assignee);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/assignees/{assignee}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an issue
     * Any user with pull access to a repository can create an issue. If [issues are disabled in the repository](https://docs.github.com/articles/disabling-issues/), the API returns a &#x60;410 Gone&#x60; status.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#create-an-issue">Create an issue Documentation</a>
     */
    public Issue issuesCreate(RepoIssuesBody body, String owner, String repo) throws RestClientException {
        return issuesCreateWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create an issue
     * Any user with pull access to a repository can create an issue. If [issues are disabled in the repository](https://docs.github.com/articles/disabling-issues/), the API returns a &#x60;410 Gone&#x60; status.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#create-an-issue">Create an issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesCreateWithHttpInfo(RepoIssuesBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesCreate");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesCreate");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesCreate");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an issue comment
     * You can use the REST API to create comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return IssueComment
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#create-an-issue-comment">Create an issue comment Documentation</a>
     */
    public IssueComment issuesCreateComment(IssueNumberCommentsBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesCreateCommentWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Create an issue comment
     * You can use the REST API to create comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;IssueComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#create-an-issue-comment">Create an issue comment Documentation</a>
     */
    public ResponseEntity<IssueComment> issuesCreateCommentWithHttpInfo(IssueNumberCommentsBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesCreateComment");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesCreateComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesCreateComment");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesCreateComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/comments").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueComment> returnType = new ParameterizedTypeReference<IssueComment>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an issue artifact
     * Creates an artifact attached to an issue.  The artifact type defaults to &#x60;generic&#x60; when omitted. Creating an artifact requires permission to update the issue.  The request can return &#x60;403&#x60; if the repository is read-only or locked, or a GitHub App installation has only &#x60;issues: read&#x60; permission.  To create an HTML artifact, set &#x60;type&#x60; to &#x60;embedded_html&#x60; and provide the HTML source in &#x60;body&#x60;. Open the returned &#x60;html_url&#x60; to inspect the source, then select **Preview** to view the rendered artifact. Select **Show source** to return to the HTML source.
     * <p><b>201</b> - The created artifact.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>429</b> - Artifact writes are temporarily throttled. Retry after the indicated delay.
     * <p><b>500</b> - Internal Error
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return IssueArtifact
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#create-an-issue-artifact">Create an issue artifact Documentation</a>
     */
    public IssueArtifact issuesCreateIssueArtifact(IssueNumberArtifactsBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesCreateIssueArtifactWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Create an issue artifact
     * Creates an artifact attached to an issue.  The artifact type defaults to &#x60;generic&#x60; when omitted. Creating an artifact requires permission to update the issue.  The request can return &#x60;403&#x60; if the repository is read-only or locked, or a GitHub App installation has only &#x60;issues: read&#x60; permission.  To create an HTML artifact, set &#x60;type&#x60; to &#x60;embedded_html&#x60; and provide the HTML source in &#x60;body&#x60;. Open the returned &#x60;html_url&#x60; to inspect the source, then select **Preview** to view the rendered artifact. Select **Show source** to return to the HTML source.
     * <p><b>201</b> - The created artifact.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>429</b> - Artifact writes are temporarily throttled. Retry after the indicated delay.
     * <p><b>500</b> - Internal Error
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;IssueArtifact&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#create-an-issue-artifact">Create an issue artifact Documentation</a>
     */
    public ResponseEntity<IssueArtifact> issuesCreateIssueArtifactWithHttpInfo(IssueNumberArtifactsBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesCreateIssueArtifact");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesCreateIssueArtifact");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesCreateIssueArtifact");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesCreateIssueArtifact");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/artifacts").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueArtifact> returnType = new ParameterizedTypeReference<IssueArtifact>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a label
     * Creates a label for the specified repository with the given name and color. The name and color parameters are required. The color must be a valid [hexadecimal color code](http://www.color-hex.com/).
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return Label
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#create-a-label">Create a label Documentation</a>
     */
    public Label issuesCreateLabel(RepoLabelsBody body, String owner, String repo) throws RestClientException {
        return issuesCreateLabelWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a label
     * Creates a label for the specified repository with the given name and color. The name and color parameters are required. The color must be a valid [hexadecimal color code](http://www.color-hex.com/).
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#create-a-label">Create a label Documentation</a>
     */
    public ResponseEntity<Label> issuesCreateLabelWithHttpInfo(RepoLabelsBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesCreateLabel");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesCreateLabel");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesCreateLabel");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Label> returnType = new ParameterizedTypeReference<Label>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a milestone
     * Creates a milestone.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return Milestone
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#create-a-milestone">Create a milestone Documentation</a>
     */
    public Milestone issuesCreateMilestone(RepoMilestonesBody body, String owner, String repo) throws RestClientException {
        return issuesCreateMilestoneWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a milestone
     * Creates a milestone.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Milestone&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#create-a-milestone">Create a milestone Documentation</a>
     */
    public ResponseEntity<Milestone> issuesCreateMilestoneWithHttpInfo(RepoMilestonesBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesCreateMilestone");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesCreateMilestone");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesCreateMilestone");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/milestones").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Milestone> returnType = new ParameterizedTypeReference<Milestone>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete an issue comment
     * You can use the REST API to delete comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#delete-an-issue-comment">Delete an issue comment Documentation</a>
     */
    public void issuesDeleteComment(String owner, String repo, Long commentId) throws RestClientException {
        issuesDeleteCommentWithHttpInfo(owner, repo, commentId);
    }

    /**
     * Delete an issue comment
     * You can use the REST API to delete comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#delete-an-issue-comment">Delete an issue comment Documentation</a>
     */
    public ResponseEntity<Void> issuesDeleteCommentWithHttpInfo(String owner, String repo, Long commentId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesDeleteComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesDeleteComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling issuesDeleteComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/comments/{comment_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete an issue artifact
     * Permanently deletes an artifact attached to an issue.  Deleting an artifact requires permission to update the issue.  The request can return &#x60;403&#x60; if the repository is read-only or locked, or a GitHub App installation has only &#x60;issues: read&#x60; permission.
     * <p><b>204</b> - The artifact was deleted successfully. No content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>429</b> - Artifact writes are temporarily throttled. Retry after the indicated delay.
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param artifactNumber The artifact number within the issue. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#delete-an-issue-artifact">Delete an issue artifact Documentation</a>
     */
    public void issuesDeleteIssueArtifact(String owner, String repo, Integer issueNumber, Integer artifactNumber) throws RestClientException {
        issuesDeleteIssueArtifactWithHttpInfo(owner, repo, issueNumber, artifactNumber);
    }

    /**
     * Delete an issue artifact
     * Permanently deletes an artifact attached to an issue.  Deleting an artifact requires permission to update the issue.  The request can return &#x60;403&#x60; if the repository is read-only or locked, or a GitHub App installation has only &#x60;issues: read&#x60; permission.
     * <p><b>204</b> - The artifact was deleted successfully. No content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>429</b> - Artifact writes are temporarily throttled. Retry after the indicated delay.
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param artifactNumber The artifact number within the issue. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#delete-an-issue-artifact">Delete an issue artifact Documentation</a>
     */
    public ResponseEntity<Void> issuesDeleteIssueArtifactWithHttpInfo(String owner, String repo, Integer issueNumber, Integer artifactNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesDeleteIssueArtifact");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesDeleteIssueArtifact");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesDeleteIssueArtifact");
        }
        // verify the required parameter 'artifactNumber' is set
        if (artifactNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'artifactNumber' when calling issuesDeleteIssueArtifact");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("artifact_number", artifactNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/artifacts/{artifact_number}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an issue field value from an issue
     * Remove a specific custom field value from an issue.  Only users with push access to the repository can delete issue field values. If you don&#x27;t have the proper permissions, you&#x27;ll receive a &#x60;403 Forbidden&#x60; response.  If the specified field does not have a value set on the issue, this operation will return a &#x60;404&#x60; error.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>204</b> - Issue field value deleted successfully
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-field-values#delete-an-issue-field-value-from-an-issue">Delete an issue field value from an issue Documentation</a>
     */
    public void issuesDeleteIssueFieldValue(String owner, String repo, Integer issueNumber, Integer issueFieldId) throws RestClientException {
        issuesDeleteIssueFieldValueWithHttpInfo(owner, repo, issueNumber, issueFieldId);
    }

    /**
     * Delete an issue field value from an issue
     * Remove a specific custom field value from an issue.  Only users with push access to the repository can delete issue field values. If you don&#x27;t have the proper permissions, you&#x27;ll receive a &#x60;403 Forbidden&#x60; response.  If the specified field does not have a value set on the issue, this operation will return a &#x60;404&#x60; error.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>204</b> - Issue field value deleted successfully
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-field-values#delete-an-issue-field-value-from-an-issue">Delete an issue field value from an issue Documentation</a>
     */
    public ResponseEntity<Void> issuesDeleteIssueFieldValueWithHttpInfo(String owner, String repo, Integer issueNumber, Integer issueFieldId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesDeleteIssueFieldValue");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesDeleteIssueFieldValue");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesDeleteIssueFieldValue");
        }
        // verify the required parameter 'issueFieldId' is set
        if (issueFieldId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueFieldId' when calling issuesDeleteIssueFieldValue");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("issue_field_id", issueFieldId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/issue-field-values/{issue_field_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a label
     * Deletes a label using the given label name.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#delete-a-label">Delete a label Documentation</a>
     */
    public void issuesDeleteLabel(String owner, String repo, String name) throws RestClientException {
        issuesDeleteLabelWithHttpInfo(owner, repo, name);
    }

    /**
     * Delete a label
     * Deletes a label using the given label name.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#delete-a-label">Delete a label Documentation</a>
     */
    public ResponseEntity<Void> issuesDeleteLabelWithHttpInfo(String owner, String repo, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesDeleteLabel");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesDeleteLabel");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling issuesDeleteLabel");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/labels/{name}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete a milestone
     * Deletes a milestone using the given milestone number.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestoneNumber The number that identifies the milestone. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#delete-a-milestone">Delete a milestone Documentation</a>
     */
    public void issuesDeleteMilestone(String owner, String repo, Integer milestoneNumber) throws RestClientException {
        issuesDeleteMilestoneWithHttpInfo(owner, repo, milestoneNumber);
    }

    /**
     * Delete a milestone
     * Deletes a milestone using the given milestone number.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestoneNumber The number that identifies the milestone. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#delete-a-milestone">Delete a milestone Documentation</a>
     */
    public ResponseEntity<Void> issuesDeleteMilestoneWithHttpInfo(String owner, String repo, Integer milestoneNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesDeleteMilestone");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesDeleteMilestone");
        }
        // verify the required parameter 'milestoneNumber' is set
        if (milestoneNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'milestoneNumber' when calling issuesDeleteMilestone");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("milestone_number", milestoneNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/milestones/{milestone_number}").buildAndExpand(uriVariables).toUriString();
        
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
     * Dismiss an issue suggestion
     * Dismisses a pending suggestion on an issue. Transitions the suggestion to &#x60;dismissed&#x60; without applying any change or creating a timeline event.  Requires triage access to the repository. This endpoint only supports issues, not pull requests.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param suggestionId The unique identifier of the suggestion. (required)
     * @return IssueSuggestion
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#dismiss-an-issue-suggestion">Dismiss an issue suggestion Documentation</a>
     */
    public IssueSuggestion issuesDismissSuggestion(String owner, String repo, Integer issueNumber, Integer suggestionId) throws RestClientException {
        return issuesDismissSuggestionWithHttpInfo(owner, repo, issueNumber, suggestionId).getBody();
    }

    /**
     * Dismiss an issue suggestion
     * Dismisses a pending suggestion on an issue. Transitions the suggestion to &#x60;dismissed&#x60; without applying any change or creating a timeline event.  Requires triage access to the repository. This endpoint only supports issues, not pull requests.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param suggestionId The unique identifier of the suggestion. (required)
     * @return ResponseEntity&lt;IssueSuggestion&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#dismiss-an-issue-suggestion">Dismiss an issue suggestion Documentation</a>
     */
    public ResponseEntity<IssueSuggestion> issuesDismissSuggestionWithHttpInfo(String owner, String repo, Integer issueNumber, Integer suggestionId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesDismissSuggestion");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesDismissSuggestion");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesDismissSuggestion");
        }
        // verify the required parameter 'suggestionId' is set
        if (suggestionId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'suggestionId' when calling issuesDismissSuggestion");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("suggestion_id", suggestionId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/suggestions/{suggestion_id}/dismiss").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueSuggestion> returnType = new ParameterizedTypeReference<IssueSuggestion>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an issue
     * The API returns a [&#x60;301 Moved Permanently&#x60; status](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api#follow-redirects) if the issue was [transferred](https://docs.github.com/articles/transferring-an-issue-to-another-repository/) to another repository. If the issue was transferred to or deleted from a repository where the authenticated user lacks read access, the API returns a &#x60;404 Not Found&#x60; status. If the issue was deleted from a repository where the authenticated user has read access, the API returns a &#x60;410 Gone&#x60; status. To receive webhook events for transferred and deleted issues, subscribe to the [&#x60;issues&#x60;](https://docs.github.com/webhooks/event-payloads/#issues) webhook.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>304</b> - Not modified
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#get-an-issue">Get an issue Documentation</a>
     */
    public Issue issuesGet(String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesGetWithHttpInfo(owner, repo, issueNumber).getBody();
    }

    /**
     * Get an issue
     * The API returns a [&#x60;301 Moved Permanently&#x60; status](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api#follow-redirects) if the issue was [transferred](https://docs.github.com/articles/transferring-an-issue-to-another-repository/) to another repository. If the issue was transferred to or deleted from a repository where the authenticated user lacks read access, the API returns a &#x60;404 Not Found&#x60; status. If the issue was deleted from a repository where the authenticated user has read access, the API returns a &#x60;410 Gone&#x60; status. To receive webhook events for transferred and deleted issues, subscribe to the [&#x60;issues&#x60;](https://docs.github.com/webhooks/event-payloads/#issues) webhook.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>304</b> - Not modified
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#get-an-issue">Get an issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesGetWithHttpInfo(String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesGet");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesGet");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesGet");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an issue comment
     * You can use the REST API to get comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return IssueComment
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#get-an-issue-comment">Get an issue comment Documentation</a>
     */
    public IssueComment issuesGetComment(String owner, String repo, Long commentId) throws RestClientException {
        return issuesGetCommentWithHttpInfo(owner, repo, commentId).getBody();
    }

    /**
     * Get an issue comment
     * You can use the REST API to get comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;IssueComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#get-an-issue-comment">Get an issue comment Documentation</a>
     */
    public ResponseEntity<IssueComment> issuesGetCommentWithHttpInfo(String owner, String repo, Long commentId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesGetComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesGetComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling issuesGetComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/comments/{comment_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueComment> returnType = new ParameterizedTypeReference<IssueComment>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an issue event
     * Gets a single event by the event id.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param eventId  (required)
     * @return IssueEvent
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/events#get-an-issue-event">Get an issue event Documentation</a>
     */
    public IssueEvent issuesGetEvent(String owner, String repo, Integer eventId) throws RestClientException {
        return issuesGetEventWithHttpInfo(owner, repo, eventId).getBody();
    }

    /**
     * Get an issue event
     * Gets a single event by the event id.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param eventId  (required)
     * @return ResponseEntity&lt;IssueEvent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/events#get-an-issue-event">Get an issue event Documentation</a>
     */
    public ResponseEntity<IssueEvent> issuesGetEventWithHttpInfo(String owner, String repo, Integer eventId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesGetEvent");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesGetEvent");
        }
        // verify the required parameter 'eventId' is set
        if (eventId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'eventId' when calling issuesGetEvent");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("event_id", eventId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/events/{event_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueEvent> returnType = new ParameterizedTypeReference<IssueEvent>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an issue artifact
     * Returns an artifact attached to an issue by its per-issue artifact number, along with its version history ordered from newest to oldest.  This endpoint can be used without authentication for public repositories. Unauthenticated requests are subject to the standard unauthenticated rate limit.
     * <p><b>200</b> - The requested artifact.
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param artifactNumber The artifact number within the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20043
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#get-an-issue-artifact">Get an issue artifact Documentation</a>
     */
    public InlineResponse20043 issuesGetIssueArtifact(String owner, String repo, Integer issueNumber, Integer artifactNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesGetIssueArtifactWithHttpInfo(owner, repo, issueNumber, artifactNumber, perPage, page).getBody();
    }

    /**
     * Get an issue artifact
     * Returns an artifact attached to an issue by its per-issue artifact number, along with its version history ordered from newest to oldest.  This endpoint can be used without authentication for public repositories. Unauthenticated requests are subject to the standard unauthenticated rate limit.
     * <p><b>200</b> - The requested artifact.
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param artifactNumber The artifact number within the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20043&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#get-an-issue-artifact">Get an issue artifact Documentation</a>
     */
    public ResponseEntity<InlineResponse20043> issuesGetIssueArtifactWithHttpInfo(String owner, String repo, Integer issueNumber, Integer artifactNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesGetIssueArtifact");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesGetIssueArtifact");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesGetIssueArtifact");
        }
        // verify the required parameter 'artifactNumber' is set
        if (artifactNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'artifactNumber' when calling issuesGetIssueArtifact");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("artifact_number", artifactNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/artifacts/{artifact_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20043> returnType = new ParameterizedTypeReference<InlineResponse20043>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a label
     * Gets a label using the given name.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name  (required)
     * @return Label
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#get-a-label">Get a label Documentation</a>
     */
    public Label issuesGetLabel(String owner, String repo, String name) throws RestClientException {
        return issuesGetLabelWithHttpInfo(owner, repo, name).getBody();
    }

    /**
     * Get a label
     * Gets a label using the given name.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name  (required)
     * @return ResponseEntity&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#get-a-label">Get a label Documentation</a>
     */
    public ResponseEntity<Label> issuesGetLabelWithHttpInfo(String owner, String repo, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesGetLabel");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesGetLabel");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling issuesGetLabel");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/labels/{name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Label> returnType = new ParameterizedTypeReference<Label>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a milestone
     * Gets a milestone using the given milestone number.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestoneNumber The number that identifies the milestone. (required)
     * @return Milestone
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#get-a-milestone">Get a milestone Documentation</a>
     */
    public Milestone issuesGetMilestone(String owner, String repo, Integer milestoneNumber) throws RestClientException {
        return issuesGetMilestoneWithHttpInfo(owner, repo, milestoneNumber).getBody();
    }

    /**
     * Get a milestone
     * Gets a milestone using the given milestone number.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestoneNumber The number that identifies the milestone. (required)
     * @return ResponseEntity&lt;Milestone&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#get-a-milestone">Get a milestone Documentation</a>
     */
    public ResponseEntity<Milestone> issuesGetMilestoneWithHttpInfo(String owner, String repo, Integer milestoneNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesGetMilestone");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesGetMilestone");
        }
        // verify the required parameter 'milestoneNumber' is set
        if (milestoneNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'milestoneNumber' when calling issuesGetMilestone");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("milestone_number", milestoneNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/milestones/{milestone_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Milestone> returnType = new ParameterizedTypeReference<Milestone>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get parent issue
     * You can use the REST API to get the parent issue of a sub-issue.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#get-parent-issue">Get parent issue Documentation</a>
     */
    public Issue issuesGetParent(String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesGetParentWithHttpInfo(owner, repo, issueNumber).getBody();
    }

    /**
     * Get parent issue
     * You can use the REST API to get the parent issue of a sub-issue.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#get-parent-issue">Get parent issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesGetParentWithHttpInfo(String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesGetParent");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesGetParent");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesGetParent");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/parent").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issues assigned to the authenticated user
     * List issues assigned to the authenticated user across all visible repositories including owned repositories, member repositories, and organization repositories. You can use the &#x60;filter&#x60; query parameter to fetch issues that are not necessarily assigned to you.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * @param filter Indicates which sorts of issues to return. &#x60;assigned&#x60; means issues assigned to you. &#x60;created&#x60; means issues created by you. &#x60;mentioned&#x60; means issues mentioning you. &#x60;subscribed&#x60; means issues you&#x27;re subscribed to updates for. &#x60;all&#x60; or &#x60;repos&#x60; means all issues you can see, regardless of participation or creation. (optional, default to assigned)
     * @param state Indicates the state of the issues to return. (optional, default to open)
     * @param labels A list of comma separated label names. Example: &#x60;bug,ui,@high&#x60; (optional)
     * @param sort What to sort results by. (optional, default to created)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param collab  (optional)
     * @param orgs  (optional)
     * @param owned  (optional)
     * @param pulls  (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-issues-assigned-to-the-authenticated-user">List issues assigned to the authenticated user Documentation</a>
     */
    public List<Issue> issuesList(String filter, String state, String labels, String sort, String direction, Date since, Boolean collab, Boolean orgs, Boolean owned, Boolean pulls, Integer perPage, Integer page) throws RestClientException {
        return issuesListWithHttpInfo(filter, state, labels, sort, direction, since, collab, orgs, owned, pulls, perPage, page).getBody();
    }

    /**
     * List issues assigned to the authenticated user
     * List issues assigned to the authenticated user across all visible repositories including owned repositories, member repositories, and organization repositories. You can use the &#x60;filter&#x60; query parameter to fetch issues that are not necessarily assigned to you.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * @param filter Indicates which sorts of issues to return. &#x60;assigned&#x60; means issues assigned to you. &#x60;created&#x60; means issues created by you. &#x60;mentioned&#x60; means issues mentioning you. &#x60;subscribed&#x60; means issues you&#x27;re subscribed to updates for. &#x60;all&#x60; or &#x60;repos&#x60; means all issues you can see, regardless of participation or creation. (optional, default to assigned)
     * @param state Indicates the state of the issues to return. (optional, default to open)
     * @param labels A list of comma separated label names. Example: &#x60;bug,ui,@high&#x60; (optional)
     * @param sort What to sort results by. (optional, default to created)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param collab  (optional)
     * @param orgs  (optional)
     * @param owned  (optional)
     * @param pulls  (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Issue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-issues-assigned-to-the-authenticated-user">List issues assigned to the authenticated user Documentation</a>
     */
    public ResponseEntity<List<Issue>> issuesListWithHttpInfo(String filter, String state, String labels, String sort, String direction, Date since, Boolean collab, Boolean orgs, Boolean owned, Boolean pulls, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/issues").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "filter", filter));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "state", state));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "labels", labels));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "since", since));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "collab", collab));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "orgs", orgs));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "owned", owned));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "pulls", pulls));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<Issue>> returnType = new ParameterizedTypeReference<List<Issue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List assignees
     * Lists the [available assignees](https://docs.github.com/articles/assigning-issues-and-pull-requests-to-other-github-users/) for issues in a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#list-assignees">List assignees Documentation</a>
     */
    public List<SimpleUser> issuesListAssignees(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        return issuesListAssigneesWithHttpInfo(owner, repo, perPage, page).getBody();
    }

    /**
     * List assignees
     * Lists the [available assignees](https://docs.github.com/articles/assigning-issues-and-pull-requests-to-other-github-users/) for issues in a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#list-assignees">List assignees Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> issuesListAssigneesWithHttpInfo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListAssignees");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListAssignees");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/assignees").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<SimpleUser>> returnType = new ParameterizedTypeReference<List<SimpleUser>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue comments
     * You can use the REST API to list comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.  Issue comments are ordered by ascending ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;IssueComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#list-issue-comments">List issue comments Documentation</a>
     */
    public List<IssueComment> issuesListComments(String owner, String repo, Integer issueNumber, Date since, Integer perPage, Integer page) throws RestClientException {
        return issuesListCommentsWithHttpInfo(owner, repo, issueNumber, since, perPage, page).getBody();
    }

    /**
     * List issue comments
     * You can use the REST API to list comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.  Issue comments are ordered by ascending ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;IssueComment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#list-issue-comments">List issue comments Documentation</a>
     */
    public ResponseEntity<List<IssueComment>> issuesListCommentsWithHttpInfo(String owner, String repo, Integer issueNumber, Date since, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListComments");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListComments");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListComments");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/comments").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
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

        ParameterizedTypeReference<List<IssueComment>> returnType = new ParameterizedTypeReference<List<IssueComment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue comments for a repository
     * You can use the REST API to list comments on issues and pull requests for a repository. Every pull request is an issue, but not every issue is a pull request.  By default, issue comments are ordered by ascending ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param sort The property to sort the results by. (optional, default to created)
     * @param direction Either &#x60;asc&#x60; or &#x60;desc&#x60;. Ignored without the &#x60;sort&#x60; parameter. (optional)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;IssueComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#list-issue-comments-for-a-repository">List issue comments for a repository Documentation</a>
     */
    public List<IssueComment> issuesListCommentsForRepo(String owner, String repo, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        return issuesListCommentsForRepoWithHttpInfo(owner, repo, sort, direction, since, perPage, page).getBody();
    }

    /**
     * List issue comments for a repository
     * You can use the REST API to list comments on issues and pull requests for a repository. Every pull request is an issue, but not every issue is a pull request.  By default, issue comments are ordered by ascending ID.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param sort The property to sort the results by. (optional, default to created)
     * @param direction Either &#x60;asc&#x60; or &#x60;desc&#x60;. Ignored without the &#x60;sort&#x60; parameter. (optional)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;IssueComment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#list-issue-comments-for-a-repository">List issue comments for a repository Documentation</a>
     */
    public ResponseEntity<List<IssueComment>> issuesListCommentsForRepoWithHttpInfo(String owner, String repo, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListCommentsForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListCommentsForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/comments").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<IssueComment>> returnType = new ParameterizedTypeReference<List<IssueComment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List dependencies an issue is blocked by
     * You can use the REST API to list the dependencies an issue is blocked by.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-dependencies#list-dependencies-an-issue-is-blocked-by">List dependencies an issue is blocked by Documentation</a>
     */
    public List<Issue> issuesListDependenciesBlockedBy(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesListDependenciesBlockedByWithHttpInfo(owner, repo, issueNumber, perPage, page).getBody();
    }

    /**
     * List dependencies an issue is blocked by
     * You can use the REST API to list the dependencies an issue is blocked by.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Issue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-dependencies#list-dependencies-an-issue-is-blocked-by">List dependencies an issue is blocked by Documentation</a>
     */
    public ResponseEntity<List<Issue>> issuesListDependenciesBlockedByWithHttpInfo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListDependenciesBlockedBy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListDependenciesBlockedBy");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListDependenciesBlockedBy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/dependencies/blocked_by").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Issue>> returnType = new ParameterizedTypeReference<List<Issue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List dependencies an issue is blocking
     * You can use the REST API to list the dependencies an issue is blocking.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-dependencies#list-dependencies-an-issue-is-blocking">List dependencies an issue is blocking Documentation</a>
     */
    public List<Issue> issuesListDependenciesBlocking(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesListDependenciesBlockingWithHttpInfo(owner, repo, issueNumber, perPage, page).getBody();
    }

    /**
     * List dependencies an issue is blocking
     * You can use the REST API to list the dependencies an issue is blocking.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Issue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-dependencies#list-dependencies-an-issue-is-blocking">List dependencies an issue is blocking Documentation</a>
     */
    public ResponseEntity<List<Issue>> issuesListDependenciesBlockingWithHttpInfo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListDependenciesBlocking");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListDependenciesBlocking");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListDependenciesBlocking");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/dependencies/blocking").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Issue>> returnType = new ParameterizedTypeReference<List<Issue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue events
     * Lists all events for an issue.
     * <p><b>200</b> - Response
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;IssueEventForIssue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/events#list-issue-events">List issue events Documentation</a>
     */
    public List<IssueEventForIssue> issuesListEvents(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesListEventsWithHttpInfo(owner, repo, issueNumber, perPage, page).getBody();
    }

    /**
     * List issue events
     * Lists all events for an issue.
     * <p><b>200</b> - Response
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;IssueEventForIssue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/events#list-issue-events">List issue events Documentation</a>
     */
    public ResponseEntity<List<IssueEventForIssue>> issuesListEventsWithHttpInfo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListEvents");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListEvents");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListEvents");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/events").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<IssueEventForIssue>> returnType = new ParameterizedTypeReference<List<IssueEventForIssue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue events for a repository
     * Lists events for a repository.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;IssueEvent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/events#list-issue-events-for-a-repository">List issue events for a repository Documentation</a>
     */
    public List<IssueEvent> issuesListEventsForRepo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        return issuesListEventsForRepoWithHttpInfo(owner, repo, perPage, page).getBody();
    }

    /**
     * List issue events for a repository
     * Lists events for a repository.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;IssueEvent&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/events#list-issue-events-for-a-repository">List issue events for a repository Documentation</a>
     */
    public ResponseEntity<List<IssueEvent>> issuesListEventsForRepoWithHttpInfo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListEventsForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListEventsForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/events").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<IssueEvent>> returnType = new ParameterizedTypeReference<List<IssueEvent>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List timeline events for an issue
     * List all timeline events for an issue.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>400</b> - Bad Request
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param exclude A comma-separated list of timeline event names to exclude from the response. (optional)
     * @return List&lt;TimelineIssueEvents&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/timeline#list-timeline-events-for-an-issue">List timeline events for an issue Documentation</a>
     */
    public List<TimelineIssueEvents> issuesListEventsForTimeline(String owner, String repo, Integer issueNumber, Integer perPage, Integer page, String exclude) throws RestClientException {
        return issuesListEventsForTimelineWithHttpInfo(owner, repo, issueNumber, perPage, page, exclude).getBody();
    }

    /**
     * List timeline events for an issue
     * List all timeline events for an issue.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>400</b> - Bad Request
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param exclude A comma-separated list of timeline event names to exclude from the response. (optional)
     * @return ResponseEntity&lt;List&lt;TimelineIssueEvents&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/timeline#list-timeline-events-for-an-issue">List timeline events for an issue Documentation</a>
     */
    public ResponseEntity<List<TimelineIssueEvents>> issuesListEventsForTimelineWithHttpInfo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page, String exclude) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListEventsForTimeline");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListEventsForTimeline");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListEventsForTimeline");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/timeline").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "exclude", exclude));

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<TimelineIssueEvents>> returnType = new ParameterizedTypeReference<List<TimelineIssueEvents>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List user account issues assigned to the authenticated user
     * List issues across owned and member repositories assigned to the authenticated user.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>304</b> - Not modified
     * @param filter Indicates which sorts of issues to return. &#x60;assigned&#x60; means issues assigned to you. &#x60;created&#x60; means issues created by you. &#x60;mentioned&#x60; means issues mentioning you. &#x60;subscribed&#x60; means issues you&#x27;re subscribed to updates for. &#x60;all&#x60; or &#x60;repos&#x60; means all issues you can see, regardless of participation or creation. (optional, default to assigned)
     * @param state Indicates the state of the issues to return. (optional, default to open)
     * @param labels A list of comma separated label names. Example: &#x60;bug,ui,@high&#x60; (optional)
     * @param sort What to sort results by. (optional, default to created)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-user-account-issues-assigned-to-the-authenticated-user">List user account issues assigned to the authenticated user Documentation</a>
     */
    public List<Issue> issuesListForAuthenticatedUser(String filter, String state, String labels, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        return issuesListForAuthenticatedUserWithHttpInfo(filter, state, labels, sort, direction, since, perPage, page).getBody();
    }

    /**
     * List user account issues assigned to the authenticated user
     * List issues across owned and member repositories assigned to the authenticated user.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>304</b> - Not modified
     * @param filter Indicates which sorts of issues to return. &#x60;assigned&#x60; means issues assigned to you. &#x60;created&#x60; means issues created by you. &#x60;mentioned&#x60; means issues mentioning you. &#x60;subscribed&#x60; means issues you&#x27;re subscribed to updates for. &#x60;all&#x60; or &#x60;repos&#x60; means all issues you can see, regardless of participation or creation. (optional, default to assigned)
     * @param state Indicates the state of the issues to return. (optional, default to open)
     * @param labels A list of comma separated label names. Example: &#x60;bug,ui,@high&#x60; (optional)
     * @param sort What to sort results by. (optional, default to created)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Issue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-user-account-issues-assigned-to-the-authenticated-user">List user account issues assigned to the authenticated user Documentation</a>
     */
    public ResponseEntity<List<Issue>> issuesListForAuthenticatedUserWithHttpInfo(String filter, String state, String labels, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/issues").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "filter", filter));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "state", state));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "labels", labels));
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

        ParameterizedTypeReference<List<Issue>> returnType = new ParameterizedTypeReference<List<Issue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organization issues assigned to the authenticated user
     * List issues in an organization assigned to the authenticated user.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param filter Indicates which sorts of issues to return. &#x60;assigned&#x60; means issues assigned to you. &#x60;created&#x60; means issues created by you. &#x60;mentioned&#x60; means issues mentioning you. &#x60;subscribed&#x60; means issues you&#x27;re subscribed to updates for. &#x60;all&#x60; or &#x60;repos&#x60; means all issues you can see, regardless of participation or creation. (optional, default to assigned)
     * @param state Indicates the state of the issues to return. (optional, default to open)
     * @param labels A list of comma separated label names. Example: &#x60;bug,ui,@high&#x60; (optional)
     * @param type Can be the name of an issue type. (optional)
     * @param sort What to sort results by. (optional, default to created)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-organization-issues-assigned-to-the-authenticated-user">List organization issues assigned to the authenticated user Documentation</a>
     */
    public List<Issue> issuesListForOrg(String org, String filter, String state, String labels, String type, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        return issuesListForOrgWithHttpInfo(org, filter, state, labels, type, sort, direction, since, perPage, page).getBody();
    }

    /**
     * List organization issues assigned to the authenticated user
     * List issues in an organization assigned to the authenticated user.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param filter Indicates which sorts of issues to return. &#x60;assigned&#x60; means issues assigned to you. &#x60;created&#x60; means issues created by you. &#x60;mentioned&#x60; means issues mentioning you. &#x60;subscribed&#x60; means issues you&#x27;re subscribed to updates for. &#x60;all&#x60; or &#x60;repos&#x60; means all issues you can see, regardless of participation or creation. (optional, default to assigned)
     * @param state Indicates the state of the issues to return. (optional, default to open)
     * @param labels A list of comma separated label names. Example: &#x60;bug,ui,@high&#x60; (optional)
     * @param type Can be the name of an issue type. (optional)
     * @param sort What to sort results by. (optional, default to created)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Issue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-organization-issues-assigned-to-the-authenticated-user">List organization issues assigned to the authenticated user Documentation</a>
     */
    public ResponseEntity<List<Issue>> issuesListForOrgWithHttpInfo(String org, String filter, String state, String labels, String type, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling issuesListForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issues").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "filter", filter));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "state", state));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "labels", labels));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "type", type));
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

        ParameterizedTypeReference<List<Issue>> returnType = new ParameterizedTypeReference<List<Issue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repository issues
     * List issues in a repository. Only open issues will be listed.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestone If an &#x60;integer&#x60; is passed, it should refer to a milestone by its &#x60;number&#x60; field. If the string &#x60;*&#x60; is passed, issues with any milestone are accepted. If the string &#x60;none&#x60; is passed, issues without milestones are returned. (optional)
     * @param state Indicates the state of the issues to return. (optional, default to open)
     * @param assignee Can be the name of a user. Pass in &#x60;none&#x60; for issues with no assigned user, and &#x60;*&#x60; for issues assigned to any user. (optional)
     * @param type Can be the name of an issue type. If the string &#x60;*&#x60; is passed, issues with any type are accepted. If the string &#x60;none&#x60; is passed, issues without type are returned. (optional)
     * @param creator The user that created the issue. (optional)
     * @param mentioned A user that&#x27;s mentioned in the issue. (optional)
     * @param issueFieldValues A comma-separated list of issue field filters in &#x60;field_slug:value&#x60; format. Only issues matching all specified field values are returned. Requires issue fields to be enabled for the repository. Supports both user-owned and organization-owned repositories. Field availability depends on the owner&#x27;s issue field visibility settings and the caller&#x27;s access. For example, &#x60;priority:Urgent,severity:High&#x60; filters issues where the &#x60;priority&#x60; field is &#x60;Urgent&#x60; AND the &#x60;severity&#x60; field is &#x60;High&#x60;. (optional)
     * @param labels A list of comma separated label names. Example: &#x60;bug,ui,@high&#x60; (optional)
     * @param sort What to sort results by. (optional, default to created)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-repository-issues">List repository issues Documentation</a>
     */
    public List<Issue> issuesListForRepo(String owner, String repo, String milestone, String state, String assignee, String type, String creator, String mentioned, String issueFieldValues, String labels, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        return issuesListForRepoWithHttpInfo(owner, repo, milestone, state, assignee, type, creator, mentioned, issueFieldValues, labels, sort, direction, since, perPage, page).getBody();
    }

    /**
     * List repository issues
     * List issues in a repository. Only open issues will be listed.  &gt; [!NOTE] &gt; GitHub&#x27;s REST API considers every pull request an issue, but not every issue is a pull request. For this reason, \&quot;Issues\&quot; endpoints may return both issues and pull requests in the response. You can identify pull requests by the &#x60;pull_request&#x60; key. Be aware that the &#x60;id&#x60; of a pull request returned from \&quot;Issues\&quot; endpoints will be an _issue id_. To find out the pull request id, use the \&quot;[List pull requests](https://docs.github.com/rest/pulls/pulls#list-pull-requests)\&quot; endpoint.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestone If an &#x60;integer&#x60; is passed, it should refer to a milestone by its &#x60;number&#x60; field. If the string &#x60;*&#x60; is passed, issues with any milestone are accepted. If the string &#x60;none&#x60; is passed, issues without milestones are returned. (optional)
     * @param state Indicates the state of the issues to return. (optional, default to open)
     * @param assignee Can be the name of a user. Pass in &#x60;none&#x60; for issues with no assigned user, and &#x60;*&#x60; for issues assigned to any user. (optional)
     * @param type Can be the name of an issue type. If the string &#x60;*&#x60; is passed, issues with any type are accepted. If the string &#x60;none&#x60; is passed, issues without type are returned. (optional)
     * @param creator The user that created the issue. (optional)
     * @param mentioned A user that&#x27;s mentioned in the issue. (optional)
     * @param issueFieldValues A comma-separated list of issue field filters in &#x60;field_slug:value&#x60; format. Only issues matching all specified field values are returned. Requires issue fields to be enabled for the repository. Supports both user-owned and organization-owned repositories. Field availability depends on the owner&#x27;s issue field visibility settings and the caller&#x27;s access. For example, &#x60;priority:Urgent,severity:High&#x60; filters issues where the &#x60;priority&#x60; field is &#x60;Urgent&#x60; AND the &#x60;severity&#x60; field is &#x60;High&#x60;. (optional)
     * @param labels A list of comma separated label names. Example: &#x60;bug,ui,@high&#x60; (optional)
     * @param sort What to sort results by. (optional, default to created)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param since Only show results that were last updated after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Issue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-repository-issues">List repository issues Documentation</a>
     */
    public ResponseEntity<List<Issue>> issuesListForRepoWithHttpInfo(String owner, String repo, String milestone, String state, String assignee, String type, String creator, String mentioned, String issueFieldValues, String labels, String sort, String direction, Date since, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "milestone", milestone));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "state", state));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "assignee", assignee));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "type", type));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "creator", creator));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "mentioned", mentioned));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "issue_field_values", issueFieldValues));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "labels", labels));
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

        ParameterizedTypeReference<List<Issue>> returnType = new ParameterizedTypeReference<List<Issue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue artifacts
     * Lists artifacts attached to an issue. Results are ordered by artifact number.  This endpoint can be used without authentication for public repositories. Unauthenticated requests are subject to the standard unauthenticated rate limit.  The &#x60;type&#x60; parameter filters the response to artifacts of one type. Results can be requested by page. The page defaults to &#x60;1&#x60;; the page size defaults to &#x60;30&#x60; and can be set from &#x60;1&#x60; to &#x60;100&#x60;.  The response is a bare array and does not include pagination metadata such as a &#x60;Link&#x60; header, a total count, or the service&#x27;s &#x60;has_next_page&#x60; signal.
     * <p><b>200</b> - A list of artifacts attached to the issue.
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param type The artifact type to return. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;IssueArtifact&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#list-issue-artifacts">List issue artifacts Documentation</a>
     */
    public List<IssueArtifact> issuesListIssueArtifacts(String owner, String repo, Integer issueNumber, String type, Integer perPage, Integer page) throws RestClientException {
        return issuesListIssueArtifactsWithHttpInfo(owner, repo, issueNumber, type, perPage, page).getBody();
    }

    /**
     * List issue artifacts
     * Lists artifacts attached to an issue. Results are ordered by artifact number.  This endpoint can be used without authentication for public repositories. Unauthenticated requests are subject to the standard unauthenticated rate limit.  The &#x60;type&#x60; parameter filters the response to artifacts of one type. Results can be requested by page. The page defaults to &#x60;1&#x60;; the page size defaults to &#x60;30&#x60; and can be set from &#x60;1&#x60; to &#x60;100&#x60;.  The response is a bare array and does not include pagination metadata such as a &#x60;Link&#x60; header, a total count, or the service&#x27;s &#x60;has_next_page&#x60; signal.
     * <p><b>200</b> - A list of artifacts attached to the issue.
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param type The artifact type to return. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;IssueArtifact&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#list-issue-artifacts">List issue artifacts Documentation</a>
     */
    public ResponseEntity<List<IssueArtifact>> issuesListIssueArtifactsWithHttpInfo(String owner, String repo, Integer issueNumber, String type, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListIssueArtifacts");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListIssueArtifacts");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListIssueArtifacts");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/artifacts").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "type", type));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<IssueArtifact>> returnType = new ParameterizedTypeReference<List<IssueArtifact>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue field values for an issue
     * Lists all issue field values for an issue.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;IssueFieldValue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-field-values#list-issue-field-values-for-an-issue">List issue field values for an issue Documentation</a>
     */
    public List<IssueFieldValue> issuesListIssueFieldValuesForIssue(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesListIssueFieldValuesForIssueWithHttpInfo(owner, repo, issueNumber, perPage, page).getBody();
    }

    /**
     * List issue field values for an issue
     * Lists all issue field values for an issue.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;IssueFieldValue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-field-values#list-issue-field-values-for-an-issue">List issue field values for an issue Documentation</a>
     */
    public ResponseEntity<List<IssueFieldValue>> issuesListIssueFieldValuesForIssueWithHttpInfo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListIssueFieldValuesForIssue");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListIssueFieldValuesForIssue");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListIssueFieldValuesForIssue");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/issue-field-values").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<IssueFieldValue>> returnType = new ParameterizedTypeReference<List<IssueFieldValue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List labels for issues in a milestone
     * Lists labels for issues in a milestone.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestoneNumber The number that identifies the milestone. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#list-labels-for-issues-in-a-milestone">List labels for issues in a milestone Documentation</a>
     */
    public List<Label> issuesListLabelsForMilestone(String owner, String repo, Integer milestoneNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesListLabelsForMilestoneWithHttpInfo(owner, repo, milestoneNumber, perPage, page).getBody();
    }

    /**
     * List labels for issues in a milestone
     * Lists labels for issues in a milestone.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestoneNumber The number that identifies the milestone. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Label&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#list-labels-for-issues-in-a-milestone">List labels for issues in a milestone Documentation</a>
     */
    public ResponseEntity<List<Label>> issuesListLabelsForMilestoneWithHttpInfo(String owner, String repo, Integer milestoneNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListLabelsForMilestone");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListLabelsForMilestone");
        }
        // verify the required parameter 'milestoneNumber' is set
        if (milestoneNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'milestoneNumber' when calling issuesListLabelsForMilestone");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("milestone_number", milestoneNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/milestones/{milestone_number}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Label>> returnType = new ParameterizedTypeReference<List<Label>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List labels for a repository
     * Lists all labels for a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#list-labels-for-a-repository">List labels for a repository Documentation</a>
     */
    public List<Label> issuesListLabelsForRepo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        return issuesListLabelsForRepoWithHttpInfo(owner, repo, perPage, page).getBody();
    }

    /**
     * List labels for a repository
     * Lists all labels for a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Label&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#list-labels-for-a-repository">List labels for a repository Documentation</a>
     */
    public ResponseEntity<List<Label>> issuesListLabelsForRepoWithHttpInfo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListLabelsForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListLabelsForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Label>> returnType = new ParameterizedTypeReference<List<Label>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List labels for an issue
     * Lists all labels for an issue.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#list-labels-for-an-issue">List labels for an issue Documentation</a>
     */
    public List<Label> issuesListLabelsOnIssue(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesListLabelsOnIssueWithHttpInfo(owner, repo, issueNumber, perPage, page).getBody();
    }

    /**
     * List labels for an issue
     * Lists all labels for an issue.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Label&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#list-labels-for-an-issue">List labels for an issue Documentation</a>
     */
    public ResponseEntity<List<Label>> issuesListLabelsOnIssueWithHttpInfo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListLabelsOnIssue");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListLabelsOnIssue");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListLabelsOnIssue");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Label>> returnType = new ParameterizedTypeReference<List<Label>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List milestones
     * Lists milestones for a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param state The state of the milestone. Either &#x60;open&#x60;, &#x60;closed&#x60;, or &#x60;all&#x60;. (optional, default to open)
     * @param sort What to sort results by. Either &#x60;due_on&#x60; or &#x60;completeness&#x60;. (optional, default to due_on)
     * @param direction The direction of the sort. Either &#x60;asc&#x60; or &#x60;desc&#x60;. (optional, default to asc)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Milestone&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#list-milestones">List milestones Documentation</a>
     */
    public List<Milestone> issuesListMilestones(String owner, String repo, String state, String sort, String direction, Integer perPage, Integer page) throws RestClientException {
        return issuesListMilestonesWithHttpInfo(owner, repo, state, sort, direction, perPage, page).getBody();
    }

    /**
     * List milestones
     * Lists milestones for a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param state The state of the milestone. Either &#x60;open&#x60;, &#x60;closed&#x60;, or &#x60;all&#x60;. (optional, default to open)
     * @param sort What to sort results by. Either &#x60;due_on&#x60; or &#x60;completeness&#x60;. (optional, default to due_on)
     * @param direction The direction of the sort. Either &#x60;asc&#x60; or &#x60;desc&#x60;. (optional, default to asc)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Milestone&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#list-milestones">List milestones Documentation</a>
     */
    public ResponseEntity<List<Milestone>> issuesListMilestonesWithHttpInfo(String owner, String repo, String state, String sort, String direction, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListMilestones");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListMilestones");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/milestones").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "state", state));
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

        ParameterizedTypeReference<List<Milestone>> returnType = new ParameterizedTypeReference<List<Milestone>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issues related to an issue
     * You can use the REST API to list the issues that are related to an issue.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-issues-related-to-an-issue">List issues related to an issue Documentation</a>
     */
    public List<Issue> issuesListRelatesTo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesListRelatesToWithHttpInfo(owner, repo, issueNumber, perPage, page).getBody();
    }

    /**
     * List issues related to an issue
     * You can use the REST API to list the issues that are related to an issue.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Issue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-issues-related-to-an-issue">List issues related to an issue Documentation</a>
     */
    public ResponseEntity<List<Issue>> issuesListRelatesToWithHttpInfo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListRelatesTo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListRelatesTo");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListRelatesTo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/relates_to").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Issue>> returnType = new ParameterizedTypeReference<List<Issue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List sub-issues
     * You can use the REST API to list the sub-issues on an issue.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#list-sub-issues">List sub-issues Documentation</a>
     */
    public List<Issue> issuesListSubIssues(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        return issuesListSubIssuesWithHttpInfo(owner, repo, issueNumber, perPage, page).getBody();
    }

    /**
     * List sub-issues
     * You can use the REST API to list the sub-issues on an issue.  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Issue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#list-sub-issues">List sub-issues Documentation</a>
     */
    public ResponseEntity<List<Issue>> issuesListSubIssuesWithHttpInfo(String owner, String repo, Integer issueNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListSubIssues");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListSubIssues");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListSubIssues");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/sub_issues").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Issue>> returnType = new ParameterizedTypeReference<List<Issue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue suggestions
     * Lists the suggestions on an issue. A suggestion is an agent-proposed change to an issue&#x27;s type, labels, fields, assignees, or closed state that a maintainer can approve or dismiss.  By default only pending suggestions are returned. Use &#x60;state&#x3D;all&#x60; to return suggestions in every state, or &#x60;state&#x3D;&lt;state&gt;&#x60; to filter to a single state. Use &#x60;action&#x3D;&lt;action&gt;&#x60; to return only suggestions for a specific change.  This endpoint is only available while the issue suggestions feature is enabled for the repository, and only supports issues, not pull requests.  Requires triage access to the repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param state Filter suggestions by their state. (optional, default to pending)
     * @param action Filter suggestions by the change they propose. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;IssueSuggestion&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-issue-suggestions">List issue suggestions Documentation</a>
     */
    public List<IssueSuggestion> issuesListSuggestions(String owner, String repo, Integer issueNumber, String state, String action, Integer perPage, Integer page) throws RestClientException {
        return issuesListSuggestionsWithHttpInfo(owner, repo, issueNumber, state, action, perPage, page).getBody();
    }

    /**
     * List issue suggestions
     * Lists the suggestions on an issue. A suggestion is an agent-proposed change to an issue&#x27;s type, labels, fields, assignees, or closed state that a maintainer can approve or dismiss.  By default only pending suggestions are returned. Use &#x60;state&#x3D;all&#x60; to return suggestions in every state, or &#x60;state&#x3D;&lt;state&gt;&#x60; to filter to a single state. Use &#x60;action&#x3D;&lt;action&gt;&#x60; to return only suggestions for a specific change.  This endpoint is only available while the issue suggestions feature is enabled for the repository, and only supports issues, not pull requests.  Requires triage access to the repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param state Filter suggestions by their state. (optional, default to pending)
     * @param action Filter suggestions by the change they propose. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;IssueSuggestion&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#list-issue-suggestions">List issue suggestions Documentation</a>
     */
    public ResponseEntity<List<IssueSuggestion>> issuesListSuggestionsWithHttpInfo(String owner, String repo, Integer issueNumber, String state, String action, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesListSuggestions");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesListSuggestions");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesListSuggestions");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/suggestions").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "state", state));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "action", action));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<IssueSuggestion>> returnType = new ParameterizedTypeReference<List<IssueSuggestion>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Lock an issue
     * Users with push access can lock an issue or pull request&#x27;s conversation.  Note that, if you choose not to pass any parameters, you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>410</b> - Gone
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#lock-an-issue">Lock an issue Documentation</a>
     */
    public void issuesLock(String owner, String repo, Integer issueNumber, IssueNumberLockBody body) throws RestClientException {
        issuesLockWithHttpInfo(owner, repo, issueNumber, body);
    }

    /**
     * Lock an issue
     * Users with push access can lock an issue or pull request&#x27;s conversation.  Note that, if you choose not to pass any parameters, you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>410</b> - Gone
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#lock-an-issue">Lock an issue Documentation</a>
     */
    public ResponseEntity<Void> issuesLockWithHttpInfo(String owner, String repo, Integer issueNumber, IssueNumberLockBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesLock");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesLock");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesLock");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/lock").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Pin an issue comment
     * You can use the REST API to pin comments on issues.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return IssueComment
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#pin-an-issue-comment">Pin an issue comment Documentation</a>
     */
    public IssueComment issuesPinComment(String owner, String repo, Long commentId) throws RestClientException {
        return issuesPinCommentWithHttpInfo(owner, repo, commentId).getBody();
    }

    /**
     * Pin an issue comment
     * You can use the REST API to pin comments on issues.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;IssueComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#pin-an-issue-comment">Pin an issue comment Documentation</a>
     */
    public ResponseEntity<IssueComment> issuesPinCommentWithHttpInfo(String owner, String repo, Long commentId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesPinComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesPinComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling issuesPinComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/comments/{comment_id}/pin").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueComment> returnType = new ParameterizedTypeReference<IssueComment>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove all labels from an issue
     * Removes all labels from an issue.
     * <p><b>204</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#remove-all-labels-from-an-issue">Remove all labels from an issue Documentation</a>
     */
    public void issuesRemoveAllLabels(String owner, String repo, Integer issueNumber) throws RestClientException {
        issuesRemoveAllLabelsWithHttpInfo(owner, repo, issueNumber);
    }

    /**
     * Remove all labels from an issue
     * Removes all labels from an issue.
     * <p><b>204</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#remove-all-labels-from-an-issue">Remove all labels from an issue Documentation</a>
     */
    public ResponseEntity<Void> issuesRemoveAllLabelsWithHttpInfo(String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesRemoveAllLabels");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesRemoveAllLabels");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesRemoveAllLabels");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/labels").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove assignees from an issue
     * Removes one or more assignees from an issue.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#remove-assignees-from-an-issue">Remove assignees from an issue Documentation</a>
     */
    public Issue issuesRemoveAssignees(String owner, String repo, Integer issueNumber, IssueNumberAssigneesBody1 body) throws RestClientException {
        return issuesRemoveAssigneesWithHttpInfo(owner, repo, issueNumber, body).getBody();
    }

    /**
     * Remove assignees from an issue
     * Removes one or more assignees from an issue.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/assignees#remove-assignees-from-an-issue">Remove assignees from an issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesRemoveAssigneesWithHttpInfo(String owner, String repo, Integer issueNumber, IssueNumberAssigneesBody1 body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesRemoveAssignees");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesRemoveAssignees");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesRemoveAssignees");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/assignees").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove dependency an issue is blocked by
     * You can use the REST API to remove a dependency that an issue is blocked by.  Removing content too quickly using this endpoint may result in secondary rate limiting. For more information, see [Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits) and [Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types). - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass a specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>400</b> - Bad Request
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param issueId The id of the blocking issue to remove as a dependency (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-dependencies#remove-dependency-an-issue-is-blocked-by">Remove dependency an issue is blocked by Documentation</a>
     */
    public Issue issuesRemoveDependencyBlockedBy(String owner, String repo, Integer issueNumber, Integer issueId) throws RestClientException {
        return issuesRemoveDependencyBlockedByWithHttpInfo(owner, repo, issueNumber, issueId).getBody();
    }

    /**
     * Remove dependency an issue is blocked by
     * You can use the REST API to remove a dependency that an issue is blocked by.  Removing content too quickly using this endpoint may result in secondary rate limiting. For more information, see [Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits) and [Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types). - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass a specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>400</b> - Bad Request
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param issueId The id of the blocking issue to remove as a dependency (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-dependencies#remove-dependency-an-issue-is-blocked-by">Remove dependency an issue is blocked by Documentation</a>
     */
    public ResponseEntity<Issue> issuesRemoveDependencyBlockedByWithHttpInfo(String owner, String repo, Integer issueNumber, Integer issueId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesRemoveDependencyBlockedBy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesRemoveDependencyBlockedBy");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesRemoveDependencyBlockedBy");
        }
        // verify the required parameter 'issueId' is set
        if (issueId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueId' when calling issuesRemoveDependencyBlockedBy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("issue_id", issueId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/dependencies/blocked_by/{issue_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove a label from an issue
     * Removes the specified label from the issue, and returns the remaining labels on the issue. This endpoint returns a &#x60;404 Not Found&#x60; status if the label does not exist.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param name  (required)
     * @return List&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#remove-a-label-from-an-issue">Remove a label from an issue Documentation</a>
     */
    public List<Label> issuesRemoveLabel(String owner, String repo, Integer issueNumber, String name) throws RestClientException {
        return issuesRemoveLabelWithHttpInfo(owner, repo, issueNumber, name).getBody();
    }

    /**
     * Remove a label from an issue
     * Removes the specified label from the issue, and returns the remaining labels on the issue. This endpoint returns a &#x60;404 Not Found&#x60; status if the label does not exist.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param name  (required)
     * @return ResponseEntity&lt;List&lt;Label&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#remove-a-label-from-an-issue">Remove a label from an issue Documentation</a>
     */
    public ResponseEntity<List<Label>> issuesRemoveLabelWithHttpInfo(String owner, String repo, Integer issueNumber, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesRemoveLabel");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesRemoveLabel");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesRemoveLabel");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling issuesRemoveLabel");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/labels/{name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Label>> returnType = new ParameterizedTypeReference<List<Label>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove a related issue
     * You can use the REST API to remove a &#x27;relates to&#x27; relationship between two issues.  Removing content too quickly using this endpoint may result in secondary rate limiting. For more information, see [Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits) and [Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param issueId The id of the related issue to remove (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#remove-a-related-issue">Remove a related issue Documentation</a>
     */
    public Issue issuesRemoveRelatesTo(String owner, String repo, Integer issueNumber, Integer issueId) throws RestClientException {
        return issuesRemoveRelatesToWithHttpInfo(owner, repo, issueNumber, issueId).getBody();
    }

    /**
     * Remove a related issue
     * You can use the REST API to remove a &#x27;relates to&#x27; relationship between two issues.  Removing content too quickly using this endpoint may result in secondary rate limiting. For more information, see [Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits) and [Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).  This endpoint supports the following custom media types. For more information, see [Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw Markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the Markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s Markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param issueId The id of the related issue to remove (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#remove-a-related-issue">Remove a related issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesRemoveRelatesToWithHttpInfo(String owner, String repo, Integer issueNumber, Integer issueId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesRemoveRelatesTo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesRemoveRelatesTo");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesRemoveRelatesTo");
        }
        // verify the required parameter 'issueId' is set
        if (issueId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueId' when calling issuesRemoveRelatesTo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("issue_id", issueId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/relates_to/{issue_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove sub-issue
     * You can use the REST API to remove a sub-issue from an issue. Removing content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot; This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot; - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass a specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#remove-sub-issue">Remove sub-issue Documentation</a>
     */
    public Issue issuesRemoveSubIssue(IssueNumberSubIssueBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesRemoveSubIssueWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Remove sub-issue
     * You can use the REST API to remove a sub-issue from an issue. Removing content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot; This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot; - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass a specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#remove-sub-issue">Remove sub-issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesRemoveSubIssueWithHttpInfo(IssueNumberSubIssueBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesRemoveSubIssue");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesRemoveSubIssue");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesRemoveSubIssue");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesRemoveSubIssue");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/sub_issue").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Reprioritize sub-issue
     * You can use the REST API to reprioritize a sub-issue to a different position in the parent list.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return Issue
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#reprioritize-sub-issue">Reprioritize sub-issue Documentation</a>
     */
    public Issue issuesReprioritizeSubIssue(SubIssuesPriorityBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesReprioritizeSubIssueWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Reprioritize sub-issue
     * You can use the REST API to reprioritize a sub-issue to a different position in the parent list.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Issue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/sub-issues#reprioritize-sub-issue">Reprioritize sub-issue Documentation</a>
     */
    public ResponseEntity<Issue> issuesReprioritizeSubIssueWithHttpInfo(SubIssuesPriorityBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesReprioritizeSubIssue");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesReprioritizeSubIssue");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesReprioritizeSubIssue");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesReprioritizeSubIssue");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/sub_issues/priority").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Issue> returnType = new ParameterizedTypeReference<Issue>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set issue field values for an issue
     * Set custom field values for an issue, replacing any existing values. You can set values for issue fields that have been defined for the repository&#x27;s owner.  This endpoint supports the following field data types: - **&#x60;text&#x60;**: String values for text fields - **&#x60;single_select&#x60;**: Option names for single-select fields (must match an existing option name) - **&#x60;number&#x60;**: Numeric values for number fields - **&#x60;date&#x60;**: ISO 8601 date strings for date fields  This operation will replace all existing field values with the provided ones. If you want to add field values without replacing existing ones, use the &#x60;POST&#x60; endpoint instead.  Only users with push access to the repository can set issue field values. If you don&#x27;t have the proper permissions, you&#x27;ll receive a &#x60;403 Forbidden&#x60; response.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return List&lt;IssueFieldValue&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-field-values#set-issue-field-values-for-an-issue">Set issue field values for an issue Documentation</a>
     */
    public List<IssueFieldValue> issuesSetIssueFieldValues(IssueNumberIssuefieldvaluesBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        return issuesSetIssueFieldValuesWithHttpInfo(body, owner, repo, issueNumber).getBody();
    }

    /**
     * Set issue field values for an issue
     * Set custom field values for an issue, replacing any existing values. You can set values for issue fields that have been defined for the repository&#x27;s owner.  This endpoint supports the following field data types: - **&#x60;text&#x60;**: String values for text fields - **&#x60;single_select&#x60;**: Option names for single-select fields (must match an existing option name) - **&#x60;number&#x60;**: Numeric values for number fields - **&#x60;date&#x60;**: ISO 8601 date strings for date fields  This operation will replace all existing field values with the provided ones. If you want to add field values without replacing existing ones, use the &#x60;POST&#x60; endpoint instead.  Only users with push access to the repository can set issue field values. If you don&#x27;t have the proper permissions, you&#x27;ll receive a &#x60;403 Forbidden&#x60; response.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;List&lt;IssueFieldValue&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issue-field-values#set-issue-field-values-for-an-issue">Set issue field values for an issue Documentation</a>
     */
    public ResponseEntity<List<IssueFieldValue>> issuesSetIssueFieldValuesWithHttpInfo(IssueNumberIssuefieldvaluesBody body, String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesSetIssueFieldValues");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesSetIssueFieldValues");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesSetIssueFieldValues");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesSetIssueFieldValues");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/issue-field-values").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<IssueFieldValue>> returnType = new ParameterizedTypeReference<List<IssueFieldValue>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set labels for an issue
     * Removes any previous labels and sets the new labels for an issue.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return List&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#set-labels-for-an-issue">Set labels for an issue Documentation</a>
     */
    public List<Label> issuesSetLabels(String owner, String repo, Integer issueNumber, Object body) throws RestClientException {
        return issuesSetLabelsWithHttpInfo(owner, repo, issueNumber, body).getBody();
    }

    /**
     * Set labels for an issue
     * Removes any previous labels and sets the new labels for an issue.
     * <p><b>200</b> - Response
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;List&lt;Label&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#set-labels-for-an-issue">Set labels for an issue Documentation</a>
     */
    public ResponseEntity<List<Label>> issuesSetLabelsWithHttpInfo(String owner, String repo, Integer issueNumber, Object body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesSetLabels");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesSetLabels");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesSetLabels");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Label>> returnType = new ParameterizedTypeReference<List<Label>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Unlock an issue
     * Users with push access can unlock an issue&#x27;s conversation.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#unlock-an-issue">Unlock an issue Documentation</a>
     */
    public void issuesUnlock(String owner, String repo, Integer issueNumber) throws RestClientException {
        issuesUnlockWithHttpInfo(owner, repo, issueNumber);
    }

    /**
     * Unlock an issue
     * Users with push access can unlock an issue&#x27;s conversation.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#unlock-an-issue">Unlock an issue Documentation</a>
     */
    public ResponseEntity<Void> issuesUnlockWithHttpInfo(String owner, String repo, Integer issueNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesUnlock");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesUnlock");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesUnlock");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/lock").buildAndExpand(uriVariables).toUriString();
        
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
     * Unpin an issue comment
     * You can use the REST API to unpin comments on issues.
     * <p><b>204</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#unpin-an-issue-comment">Unpin an issue comment Documentation</a>
     */
    public void issuesUnpinComment(String owner, String repo, Long commentId) throws RestClientException {
        issuesUnpinCommentWithHttpInfo(owner, repo, commentId);
    }

    /**
     * Unpin an issue comment
     * You can use the REST API to unpin comments on issues.
     * <p><b>204</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>503</b> - Service unavailable
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#unpin-an-issue-comment">Unpin an issue comment Documentation</a>
     */
    public ResponseEntity<Void> issuesUnpinCommentWithHttpInfo(String owner, String repo, Long commentId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesUnpinComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesUnpinComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling issuesUnpinComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/comments/{comment_id}/pin").buildAndExpand(uriVariables).toUriString();
        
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
     * Update an issue
     * Issue owners and users with push access or Triage role can edit an issue.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * <p><b>403</b> - Forbidden
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return InlineResponse20042
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#update-an-issue">Update an issue Documentation</a>
     */
    public InlineResponse20042 issuesUpdate(String owner, String repo, Integer issueNumber, IssuesIssueNumberBody body) throws RestClientException {
        return issuesUpdateWithHttpInfo(owner, repo, issueNumber, body).getBody();
    }

    /**
     * Update an issue
     * Issue owners and users with push access or Triage role can edit an issue.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * <p><b>403</b> - Forbidden
     * <p><b>301</b> - Moved permanently
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;InlineResponse20042&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/issues#update-an-issue">Update an issue Documentation</a>
     */
    public ResponseEntity<InlineResponse20042> issuesUpdateWithHttpInfo(String owner, String repo, Integer issueNumber, IssuesIssueNumberBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesUpdate");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesUpdate");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesUpdate");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20042> returnType = new ParameterizedTypeReference<InlineResponse20042>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update an issue comment
     * You can use the REST API to update comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return IssueComment
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#update-an-issue-comment">Update an issue comment Documentation</a>
     */
    public IssueComment issuesUpdateComment(CommentsCommentIdBody1 body, String owner, String repo, Long commentId) throws RestClientException {
        return issuesUpdateCommentWithHttpInfo(body, owner, repo, commentId).getBody();
    }

    /**
     * Update an issue comment
     * You can use the REST API to update comments on issues and pull requests. Every pull request is an issue, but not every issue is a pull request.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw markdown body. Response will include &#x60;body&#x60;. This is the default if you do not pass any specific media type. - **&#x60;application/vnd.github.text+json&#x60;**: Returns a text only representation of the markdown body. Response will include &#x60;body_text&#x60;. - **&#x60;application/vnd.github.html+json&#x60;**: Returns HTML rendered from the body&#x27;s markdown. Response will include &#x60;body_html&#x60;. - **&#x60;application/vnd.github.full+json&#x60;**: Returns raw, text, and HTML representations. Response will include &#x60;body&#x60;, &#x60;body_text&#x60;, and &#x60;body_html&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commentId The unique identifier of the comment. (required)
     * @return ResponseEntity&lt;IssueComment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/comments#update-an-issue-comment">Update an issue comment Documentation</a>
     */
    public ResponseEntity<IssueComment> issuesUpdateCommentWithHttpInfo(CommentsCommentIdBody1 body, String owner, String repo, Long commentId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesUpdateComment");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesUpdateComment");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesUpdateComment");
        }
        // verify the required parameter 'commentId' is set
        if (commentId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commentId' when calling issuesUpdateComment");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("comment_id", commentId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/comments/{comment_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueComment> returnType = new ParameterizedTypeReference<IssueComment>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update an issue artifact
     * Updates the name, body, or both for an artifact attached to an issue.  Updating an artifact requires permission to update the issue.  The request can return &#x60;403&#x60; if the repository is read-only or locked, or a GitHub App installation has only &#x60;issues: read&#x60; permission.
     * <p><b>200</b> - The updated artifact.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>429</b> - Artifact writes are temporarily throttled. Retry after the indicated delay.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param artifactNumber The artifact number within the issue. (required)
     * @return IssueArtifact
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#update-an-issue-artifact">Update an issue artifact Documentation</a>
     */
    public IssueArtifact issuesUpdateIssueArtifact(ArtifactsArtifactNumberBody body, String owner, String repo, Integer issueNumber, Integer artifactNumber) throws RestClientException {
        return issuesUpdateIssueArtifactWithHttpInfo(body, owner, repo, issueNumber, artifactNumber).getBody();
    }

    /**
     * Update an issue artifact
     * Updates the name, body, or both for an artifact attached to an issue.  Updating an artifact requires permission to update the issue.  The request can return &#x60;403&#x60; if the repository is read-only or locked, or a GitHub App installation has only &#x60;issues: read&#x60; permission.
     * <p><b>200</b> - The updated artifact.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>410</b> - Gone
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>429</b> - Artifact writes are temporarily throttled. Retry after the indicated delay.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param issueNumber The number that identifies the issue. (required)
     * @param artifactNumber The artifact number within the issue. (required)
     * @return ResponseEntity&lt;IssueArtifact&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/artifacts#update-an-issue-artifact">Update an issue artifact Documentation</a>
     */
    public ResponseEntity<IssueArtifact> issuesUpdateIssueArtifactWithHttpInfo(ArtifactsArtifactNumberBody body, String owner, String repo, Integer issueNumber, Integer artifactNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling issuesUpdateIssueArtifact");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesUpdateIssueArtifact");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesUpdateIssueArtifact");
        }
        // verify the required parameter 'issueNumber' is set
        if (issueNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueNumber' when calling issuesUpdateIssueArtifact");
        }
        // verify the required parameter 'artifactNumber' is set
        if (artifactNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'artifactNumber' when calling issuesUpdateIssueArtifact");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("issue_number", issueNumber);
        uriVariables.put("artifact_number", artifactNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/issues/{issue_number}/artifacts/{artifact_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueArtifact> returnType = new ParameterizedTypeReference<IssueArtifact>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a label
     * Updates a label using the given label name.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name  (required)
     * @param body  (optional)
     * @return Label
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#update-a-label">Update a label Documentation</a>
     */
    public Label issuesUpdateLabel(String owner, String repo, String name, LabelsNameBody body) throws RestClientException {
        return issuesUpdateLabelWithHttpInfo(owner, repo, name, body).getBody();
    }

    /**
     * Update a label
     * Updates a label using the given label name.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name  (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Label&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/labels#update-a-label">Update a label Documentation</a>
     */
    public ResponseEntity<Label> issuesUpdateLabelWithHttpInfo(String owner, String repo, String name, LabelsNameBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesUpdateLabel");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesUpdateLabel");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling issuesUpdateLabel");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/labels/{name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Label> returnType = new ParameterizedTypeReference<Label>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a milestone
     * 
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestoneNumber The number that identifies the milestone. (required)
     * @param body  (optional)
     * @return Milestone
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#update-a-milestone">Update a milestone Documentation</a>
     */
    public Milestone issuesUpdateMilestone(String owner, String repo, Integer milestoneNumber, MilestonesMilestoneNumberBody body) throws RestClientException {
        return issuesUpdateMilestoneWithHttpInfo(owner, repo, milestoneNumber, body).getBody();
    }

    /**
     * Update a milestone
     * 
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param milestoneNumber The number that identifies the milestone. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Milestone&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/issues/milestones#update-a-milestone">Update a milestone Documentation</a>
     */
    public ResponseEntity<Milestone> issuesUpdateMilestoneWithHttpInfo(String owner, String repo, Integer milestoneNumber, MilestonesMilestoneNumberBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling issuesUpdateMilestone");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling issuesUpdateMilestone");
        }
        // verify the required parameter 'milestoneNumber' is set
        if (milestoneNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'milestoneNumber' when calling issuesUpdateMilestone");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("milestone_number", milestoneNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/milestones/{milestone_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Milestone> returnType = new ParameterizedTypeReference<Milestone>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
