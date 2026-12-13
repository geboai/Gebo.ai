package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.ApiInsightsRouteStats;
import ai.gebo.github.client.model.ApiInsightsSubjectStats;
import ai.gebo.github.client.model.ApiInsightsSummaryStats;
import ai.gebo.github.client.model.ApiInsightsTimeStats;
import ai.gebo.github.client.model.ApiInsightsUserStats;
import ai.gebo.github.client.model.AttestationsBulklistBody;
import ai.gebo.github.client.model.AttestationsDeleterequestBody;
import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.ClusterClusterBody;
import ai.gebo.github.client.model.ClusterJobsBody;
import ai.gebo.github.client.model.CustomProperty;
import ai.gebo.github.client.model.CustomPropertySetPayload;
import java.util.Date;
import ai.gebo.github.client.model.ExternalProperty;
import ai.gebo.github.client.model.HookDelivery;
import ai.gebo.github.client.model.HookDeliveryItem;
import ai.gebo.github.client.model.HookIdConfigBody;
import ai.gebo.github.client.model.HooksHookIdBody;
import ai.gebo.github.client.model.ImmutableReleasesOrganizationSettings;
import ai.gebo.github.client.model.ImmutablereleasesRepositoriesBody;
import ai.gebo.github.client.model.InlineResponse20019;
import ai.gebo.github.client.model.InlineResponse20021;
import ai.gebo.github.client.model.InlineResponse20022;
import ai.gebo.github.client.model.InlineResponse20023;
import ai.gebo.github.client.model.InlineResponse20024;
import ai.gebo.github.client.model.InlineResponse20025;
import ai.gebo.github.client.model.InlineResponse20026;
import ai.gebo.github.client.model.InlineResponse20027;
import ai.gebo.github.client.model.InlineResponse20028;
import ai.gebo.github.client.model.InlineResponse20029;
import ai.gebo.github.client.model.InlineResponse20030;
import ai.gebo.github.client.model.InlineResponse202;
import ai.gebo.github.client.model.InlineResponse207;
import ai.gebo.github.client.model.InlineResponse422;
import ai.gebo.github.client.model.InlineResponse4221;
import ai.gebo.github.client.model.InstallationsValuesBody;
import ai.gebo.github.client.model.IssueField;
import ai.gebo.github.client.model.IssueType;
import ai.gebo.github.client.model.IssueTypeRequest;
import ai.gebo.github.client.model.MembershipsUsernameBody;
import ai.gebo.github.client.model.MetadataDeploymentrecordBody;
import ai.gebo.github.client.model.MetadataStoragerecordBody;
import ai.gebo.github.client.model.MinimalRepository;
import ai.gebo.github.client.model.OrgHook;
import ai.gebo.github.client.model.OrgHooksBody;
import ai.gebo.github.client.model.OrgInvitationsBody;
import ai.gebo.github.client.model.OrgMembership;
import ai.gebo.github.client.model.OrgPersonalaccesstokenrequestsBody;
import ai.gebo.github.client.model.OrgPersonalaccesstokensBody;
import ai.gebo.github.client.model.OrgRepoCustomPropertyValues;
import ai.gebo.github.client.model.OrganizationCreateIssueField;
import ai.gebo.github.client.model.OrganizationExternalPropertyInstallation;
import ai.gebo.github.client.model.OrganizationFull;
import ai.gebo.github.client.model.OrganizationInvitation;
import ai.gebo.github.client.model.OrganizationProgrammaticAccessGrant;
import ai.gebo.github.client.model.OrganizationProgrammaticAccessGrantRequest;
import ai.gebo.github.client.model.OrganizationRole;
import ai.gebo.github.client.model.OrganizationSimple;
import ai.gebo.github.client.model.OrganizationUpdateIssueField;
import ai.gebo.github.client.model.OrgsOrgBody;
import ai.gebo.github.client.model.OrgsOrgBody1;
import ai.gebo.github.client.model.OutsideCollaboratorsUsernameBody;
import ai.gebo.github.client.model.PersonalaccesstokenrequestsPatRequestIdBody;
import ai.gebo.github.client.model.PersonalaccesstokensPatIdBody;
import ai.gebo.github.client.model.PropertiesInstallationsBody;
import ai.gebo.github.client.model.PropertiesSchemaBody;
import ai.gebo.github.client.model.PropertiesValuesBody;
import ai.gebo.github.client.model.RulesetVersion;
import ai.gebo.github.client.model.RulesetVersionWithState;
import ai.gebo.github.client.model.SecurityProductEnablementBody;
import ai.gebo.github.client.model.SettingsImmutablereleasesBody;
import ai.gebo.github.client.model.SimpleUser;
import ai.gebo.github.client.model.Team;
import ai.gebo.github.client.model.TeamRoleAssignment;
import ai.gebo.github.client.model.TeamSimple;
import ai.gebo.github.client.model.UserRoleAssignment;
import ai.gebo.github.client.model.ValidationError;
import ai.gebo.github.client.model.ValidationErrorSimple;
import ai.gebo.github.client.model.ValuesPropertyNameBody;
import ai.gebo.github.client.model.WebhookConfig;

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

public class OrgsApi {
    private ApiClient apiClient;

     public OrgsApi() {
        this(new ApiClient());
    }
    public OrgsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get route stats by actor
     * Get API request count statistics for an actor broken down by route within a specified time frame.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param actorType The type of the actor (required)
     * @param actorId The ID of the actor (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param sort The property to sort the results by. (optional)
     * @param apiRouteSubstring Providing a substring will filter results where the API route contains the substring. This is a case-insensitive search. (optional)
     * @return ApiInsightsRouteStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-route-stats-by-actor">Get route stats by actor Documentation</a>
     */
    public ApiInsightsRouteStats apiInsightsGetRouteStatsByActor(String org, String actorType, Integer actorId, String minTimestamp, String maxTimestamp, Integer page, Integer perPage, String direction, List<String> sort, String apiRouteSubstring) throws RestClientException {
        return apiInsightsGetRouteStatsByActorWithHttpInfo(org, actorType, actorId, minTimestamp, maxTimestamp, page, perPage, direction, sort, apiRouteSubstring).getBody();
    }

    /**
     * Get route stats by actor
     * Get API request count statistics for an actor broken down by route within a specified time frame.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param actorType The type of the actor (required)
     * @param actorId The ID of the actor (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param sort The property to sort the results by. (optional)
     * @param apiRouteSubstring Providing a substring will filter results where the API route contains the substring. This is a case-insensitive search. (optional)
     * @return ResponseEntity&lt;ApiInsightsRouteStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-route-stats-by-actor">Get route stats by actor Documentation</a>
     */
    public ResponseEntity<ApiInsightsRouteStats> apiInsightsGetRouteStatsByActorWithHttpInfo(String org, String actorType, Integer actorId, String minTimestamp, String maxTimestamp, Integer page, Integer perPage, String direction, List<String> sort, String apiRouteSubstring) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetRouteStatsByActor");
        }
        // verify the required parameter 'actorType' is set
        if (actorType == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'actorType' when calling apiInsightsGetRouteStatsByActor");
        }
        // verify the required parameter 'actorId' is set
        if (actorId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'actorId' when calling apiInsightsGetRouteStatsByActor");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetRouteStatsByActor");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("actor_type", actorType);
        uriVariables.put("actor_id", actorId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/route-stats/{actor_type}/{actor_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase()), "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "api_route_substring", apiRouteSubstring));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsRouteStats> returnType = new ParameterizedTypeReference<ApiInsightsRouteStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get subject stats
     * Get API request statistics for all subjects within an organization within a specified time frame. Subjects can be users or GitHub Apps.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param sort The property to sort the results by. (optional)
     * @param subjectNameSubstring Providing a substring will filter results where the subject name contains the substring. This is a case-insensitive search. (optional)
     * @return ApiInsightsSubjectStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-subject-stats">Get subject stats Documentation</a>
     */
    public ApiInsightsSubjectStats apiInsightsGetSubjectStats(String org, String minTimestamp, String maxTimestamp, Integer page, Integer perPage, String direction, List<String> sort, String subjectNameSubstring) throws RestClientException {
        return apiInsightsGetSubjectStatsWithHttpInfo(org, minTimestamp, maxTimestamp, page, perPage, direction, sort, subjectNameSubstring).getBody();
    }

    /**
     * Get subject stats
     * Get API request statistics for all subjects within an organization within a specified time frame. Subjects can be users or GitHub Apps.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param sort The property to sort the results by. (optional)
     * @param subjectNameSubstring Providing a substring will filter results where the subject name contains the substring. This is a case-insensitive search. (optional)
     * @return ResponseEntity&lt;ApiInsightsSubjectStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-subject-stats">Get subject stats Documentation</a>
     */
    public ResponseEntity<ApiInsightsSubjectStats> apiInsightsGetSubjectStatsWithHttpInfo(String org, String minTimestamp, String maxTimestamp, Integer page, Integer perPage, String direction, List<String> sort, String subjectNameSubstring) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetSubjectStats");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetSubjectStats");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/subject-stats").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase()), "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "subject_name_substring", subjectNameSubstring));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsSubjectStats> returnType = new ParameterizedTypeReference<ApiInsightsSubjectStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get summary stats
     * Get overall statistics of API requests made within an organization by all users and apps within a specified time frame.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ApiInsightsSummaryStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-summary-stats">Get summary stats Documentation</a>
     */
    public ApiInsightsSummaryStats apiInsightsGetSummaryStats(String org, String minTimestamp, String maxTimestamp) throws RestClientException {
        return apiInsightsGetSummaryStatsWithHttpInfo(org, minTimestamp, maxTimestamp).getBody();
    }

    /**
     * Get summary stats
     * Get overall statistics of API requests made within an organization by all users and apps within a specified time frame.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ResponseEntity&lt;ApiInsightsSummaryStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-summary-stats">Get summary stats Documentation</a>
     */
    public ResponseEntity<ApiInsightsSummaryStats> apiInsightsGetSummaryStatsWithHttpInfo(String org, String minTimestamp, String maxTimestamp) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetSummaryStats");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetSummaryStats");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/summary-stats").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsSummaryStats> returnType = new ParameterizedTypeReference<ApiInsightsSummaryStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get summary stats by actor
     * Get overall statistics of API requests within the organization made by a specific actor. Actors can be GitHub App installations, OAuth apps or other tokens on behalf of a user.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param actorType The type of the actor (required)
     * @param actorId The ID of the actor (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ApiInsightsSummaryStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-summary-stats-by-actor">Get summary stats by actor Documentation</a>
     */
    public ApiInsightsSummaryStats apiInsightsGetSummaryStatsByActor(String org, String minTimestamp, String actorType, Integer actorId, String maxTimestamp) throws RestClientException {
        return apiInsightsGetSummaryStatsByActorWithHttpInfo(org, minTimestamp, actorType, actorId, maxTimestamp).getBody();
    }

    /**
     * Get summary stats by actor
     * Get overall statistics of API requests within the organization made by a specific actor. Actors can be GitHub App installations, OAuth apps or other tokens on behalf of a user.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param actorType The type of the actor (required)
     * @param actorId The ID of the actor (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ResponseEntity&lt;ApiInsightsSummaryStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-summary-stats-by-actor">Get summary stats by actor Documentation</a>
     */
    public ResponseEntity<ApiInsightsSummaryStats> apiInsightsGetSummaryStatsByActorWithHttpInfo(String org, String minTimestamp, String actorType, Integer actorId, String maxTimestamp) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetSummaryStatsByActor");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetSummaryStatsByActor");
        }
        // verify the required parameter 'actorType' is set
        if (actorType == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'actorType' when calling apiInsightsGetSummaryStatsByActor");
        }
        // verify the required parameter 'actorId' is set
        if (actorId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'actorId' when calling apiInsightsGetSummaryStatsByActor");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("actor_type", actorType);
        uriVariables.put("actor_id", actorId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/summary-stats/{actor_type}/{actor_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsSummaryStats> returnType = new ParameterizedTypeReference<ApiInsightsSummaryStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get summary stats by user
     * Get overall statistics of API requests within the organization for a user.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param userId The ID of the user to query for stats (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ApiInsightsSummaryStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-summary-stats-by-user">Get summary stats by user Documentation</a>
     */
    public ApiInsightsSummaryStats apiInsightsGetSummaryStatsByUser(String org, String userId, String minTimestamp, String maxTimestamp) throws RestClientException {
        return apiInsightsGetSummaryStatsByUserWithHttpInfo(org, userId, minTimestamp, maxTimestamp).getBody();
    }

    /**
     * Get summary stats by user
     * Get overall statistics of API requests within the organization for a user.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param userId The ID of the user to query for stats (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ResponseEntity&lt;ApiInsightsSummaryStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-summary-stats-by-user">Get summary stats by user Documentation</a>
     */
    public ResponseEntity<ApiInsightsSummaryStats> apiInsightsGetSummaryStatsByUserWithHttpInfo(String org, String userId, String minTimestamp, String maxTimestamp) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetSummaryStatsByUser");
        }
        // verify the required parameter 'userId' is set
        if (userId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'userId' when calling apiInsightsGetSummaryStatsByUser");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetSummaryStatsByUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("user_id", userId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/summary-stats/users/{user_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsSummaryStats> returnType = new ParameterizedTypeReference<ApiInsightsSummaryStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get time stats
     * Get the number of API requests and rate-limited requests made within an organization over a specified time period.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param timestampIncrement The increment of time used to breakdown the query results (5m, 10m, 1h, etc.) (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ApiInsightsTimeStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-time-stats">Get time stats Documentation</a>
     */
    public ApiInsightsTimeStats apiInsightsGetTimeStats(String org, String minTimestamp, String timestampIncrement, String maxTimestamp) throws RestClientException {
        return apiInsightsGetTimeStatsWithHttpInfo(org, minTimestamp, timestampIncrement, maxTimestamp).getBody();
    }

    /**
     * Get time stats
     * Get the number of API requests and rate-limited requests made within an organization over a specified time period.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param timestampIncrement The increment of time used to breakdown the query results (5m, 10m, 1h, etc.) (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ResponseEntity&lt;ApiInsightsTimeStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-time-stats">Get time stats Documentation</a>
     */
    public ResponseEntity<ApiInsightsTimeStats> apiInsightsGetTimeStatsWithHttpInfo(String org, String minTimestamp, String timestampIncrement, String maxTimestamp) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetTimeStats");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetTimeStats");
        }
        // verify the required parameter 'timestampIncrement' is set
        if (timestampIncrement == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'timestampIncrement' when calling apiInsightsGetTimeStats");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/time-stats").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "timestamp_increment", timestampIncrement));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsTimeStats> returnType = new ParameterizedTypeReference<ApiInsightsTimeStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get time stats by actor
     * Get the number of API requests and rate-limited requests made within an organization by a specific actor within a specified time period.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param actorType The type of the actor (required)
     * @param actorId The ID of the actor (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param timestampIncrement The increment of time used to breakdown the query results (5m, 10m, 1h, etc.) (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ApiInsightsTimeStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-time-stats-by-actor">Get time stats by actor Documentation</a>
     */
    public ApiInsightsTimeStats apiInsightsGetTimeStatsByActor(String org, String actorType, Integer actorId, String minTimestamp, String timestampIncrement, String maxTimestamp) throws RestClientException {
        return apiInsightsGetTimeStatsByActorWithHttpInfo(org, actorType, actorId, minTimestamp, timestampIncrement, maxTimestamp).getBody();
    }

    /**
     * Get time stats by actor
     * Get the number of API requests and rate-limited requests made within an organization by a specific actor within a specified time period.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param actorType The type of the actor (required)
     * @param actorId The ID of the actor (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param timestampIncrement The increment of time used to breakdown the query results (5m, 10m, 1h, etc.) (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ResponseEntity&lt;ApiInsightsTimeStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-time-stats-by-actor">Get time stats by actor Documentation</a>
     */
    public ResponseEntity<ApiInsightsTimeStats> apiInsightsGetTimeStatsByActorWithHttpInfo(String org, String actorType, Integer actorId, String minTimestamp, String timestampIncrement, String maxTimestamp) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetTimeStatsByActor");
        }
        // verify the required parameter 'actorType' is set
        if (actorType == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'actorType' when calling apiInsightsGetTimeStatsByActor");
        }
        // verify the required parameter 'actorId' is set
        if (actorId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'actorId' when calling apiInsightsGetTimeStatsByActor");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetTimeStatsByActor");
        }
        // verify the required parameter 'timestampIncrement' is set
        if (timestampIncrement == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'timestampIncrement' when calling apiInsightsGetTimeStatsByActor");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("actor_type", actorType);
        uriVariables.put("actor_id", actorId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/time-stats/{actor_type}/{actor_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "timestamp_increment", timestampIncrement));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsTimeStats> returnType = new ParameterizedTypeReference<ApiInsightsTimeStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get time stats by user
     * Get the number of API requests and rate-limited requests made within an organization by a specific user over a specified time period.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param userId The ID of the user to query for stats (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param timestampIncrement The increment of time used to breakdown the query results (5m, 10m, 1h, etc.) (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ApiInsightsTimeStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-time-stats-by-user">Get time stats by user Documentation</a>
     */
    public ApiInsightsTimeStats apiInsightsGetTimeStatsByUser(String org, String userId, String minTimestamp, String timestampIncrement, String maxTimestamp) throws RestClientException {
        return apiInsightsGetTimeStatsByUserWithHttpInfo(org, userId, minTimestamp, timestampIncrement, maxTimestamp).getBody();
    }

    /**
     * Get time stats by user
     * Get the number of API requests and rate-limited requests made within an organization by a specific user over a specified time period.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param userId The ID of the user to query for stats (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param timestampIncrement The increment of time used to breakdown the query results (5m, 10m, 1h, etc.) (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @return ResponseEntity&lt;ApiInsightsTimeStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-time-stats-by-user">Get time stats by user Documentation</a>
     */
    public ResponseEntity<ApiInsightsTimeStats> apiInsightsGetTimeStatsByUserWithHttpInfo(String org, String userId, String minTimestamp, String timestampIncrement, String maxTimestamp) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetTimeStatsByUser");
        }
        // verify the required parameter 'userId' is set
        if (userId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'userId' when calling apiInsightsGetTimeStatsByUser");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetTimeStatsByUser");
        }
        // verify the required parameter 'timestampIncrement' is set
        if (timestampIncrement == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'timestampIncrement' when calling apiInsightsGetTimeStatsByUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("user_id", userId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/time-stats/users/{user_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "timestamp_increment", timestampIncrement));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsTimeStats> returnType = new ParameterizedTypeReference<ApiInsightsTimeStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get user stats
     * Get API usage statistics within an organization for a user broken down by the type of access.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param userId The ID of the user to query for stats (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param sort The property to sort the results by. (optional)
     * @param actorNameSubstring Providing a substring will filter results where the actor name contains the substring. This is a case-insensitive search. (optional)
     * @return ApiInsightsUserStats
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-user-stats">Get user stats Documentation</a>
     */
    public ApiInsightsUserStats apiInsightsGetUserStats(String org, String userId, String minTimestamp, String maxTimestamp, Integer page, Integer perPage, String direction, List<String> sort, String actorNameSubstring) throws RestClientException {
        return apiInsightsGetUserStatsWithHttpInfo(org, userId, minTimestamp, maxTimestamp, page, perPage, direction, sort, actorNameSubstring).getBody();
    }

    /**
     * Get user stats
     * Get API usage statistics within an organization for a user broken down by the type of access.  Under normal conditions, you can expect API data to appear within 4–6 hours after making a request. During incidents or periods of unusually high volume, it may take longer to show up.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param userId The ID of the user to query for stats (required)
     * @param minTimestamp The minimum timestamp to query for stats. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (required)
     * @param maxTimestamp The maximum timestamp to query for stats. Defaults to the time 30 days ago. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param sort The property to sort the results by. (optional)
     * @param actorNameSubstring Providing a substring will filter results where the actor name contains the substring. This is a case-insensitive search. (optional)
     * @return ResponseEntity&lt;ApiInsightsUserStats&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/api-insights#get-user-stats">Get user stats Documentation</a>
     */
    public ResponseEntity<ApiInsightsUserStats> apiInsightsGetUserStatsWithHttpInfo(String org, String userId, String minTimestamp, String maxTimestamp, Integer page, Integer perPage, String direction, List<String> sort, String actorNameSubstring) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling apiInsightsGetUserStats");
        }
        // verify the required parameter 'userId' is set
        if (userId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'userId' when calling apiInsightsGetUserStats");
        }
        // verify the required parameter 'minTimestamp' is set
        if (minTimestamp == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'minTimestamp' when calling apiInsightsGetUserStats");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("user_id", userId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/insights/api/user-stats/{user_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "min_timestamp", minTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "max_timestamp", maxTimestamp));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase()), "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "actor_name_substring", actorNameSubstring));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ApiInsightsUserStats> returnType = new ParameterizedTypeReference<ApiInsightsUserStats>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add a security manager team
     * &gt; [!WARNING] &gt; **Closing down notice:** This operation is closing down and will be removed starting January 1, 2026. Please use the \&quot;[Organization Roles](https://docs.github.com/rest/orgs/organization-roles)\&quot; endpoints instead.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/security-managers#add-a-security-manager-team">Add a security manager team Documentation</a>
     */
    @Deprecated
    public void orgsAddSecurityManagerTeam(String org, String teamSlug) throws RestClientException {
        orgsAddSecurityManagerTeamWithHttpInfo(org, teamSlug);
    }

    /**
     * Add a security manager team
     * &gt; [!WARNING] &gt; **Closing down notice:** This operation is closing down and will be removed starting January 1, 2026. Please use the \&quot;[Organization Roles](https://docs.github.com/rest/orgs/organization-roles)\&quot; endpoints instead.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/security-managers#add-a-security-manager-team">Add a security manager team Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> orgsAddSecurityManagerTeamWithHttpInfo(String org, String teamSlug) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsAddSecurityManagerTeam");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling orgsAddSecurityManagerTeam");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/security-managers/teams/{team_slug}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Assign an organization role to a team
     * Assigns an organization role to a team in an organization. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Response if the organization, team or role does not exist.
     * <p><b>422</b> - Response if the organization roles feature is not enabled for the organization, or validation failed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param roleId The unique identifier of the role. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#assign-an-organization-role-to-a-team">Assign an organization role to a team Documentation</a>
     */
    public void orgsAssignTeamToOrgRole(String org, String teamSlug, Integer roleId) throws RestClientException {
        orgsAssignTeamToOrgRoleWithHttpInfo(org, teamSlug, roleId);
    }

    /**
     * Assign an organization role to a team
     * Assigns an organization role to a team in an organization. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Response if the organization, team or role does not exist.
     * <p><b>422</b> - Response if the organization roles feature is not enabled for the organization, or validation failed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param roleId The unique identifier of the role. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#assign-an-organization-role-to-a-team">Assign an organization role to a team Documentation</a>
     */
    public ResponseEntity<Void> orgsAssignTeamToOrgRoleWithHttpInfo(String org, String teamSlug, Integer roleId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsAssignTeamToOrgRole");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling orgsAssignTeamToOrgRole");
        }
        // verify the required parameter 'roleId' is set
        if (roleId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'roleId' when calling orgsAssignTeamToOrgRole");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        uriVariables.put("role_id", roleId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/teams/{team_slug}/{role_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Assign an organization role to a user
     * Assigns an organization role to a member of an organization. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Response if the organization, user or role does not exist.
     * <p><b>422</b> - Response if the organization roles feature is not enabled enabled for the organization, the validation failed, or the user is not an organization member.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param roleId The unique identifier of the role. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#assign-an-organization-role-to-a-user">Assign an organization role to a user Documentation</a>
     */
    public void orgsAssignUserToOrgRole(String org, String username, Integer roleId) throws RestClientException {
        orgsAssignUserToOrgRoleWithHttpInfo(org, username, roleId);
    }

    /**
     * Assign an organization role to a user
     * Assigns an organization role to a member of an organization. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Response if the organization, user or role does not exist.
     * <p><b>422</b> - Response if the organization roles feature is not enabled enabled for the organization, the validation failed, or the user is not an organization member.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param roleId The unique identifier of the role. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#assign-an-organization-role-to-a-user">Assign an organization role to a user Documentation</a>
     */
    public ResponseEntity<Void> orgsAssignUserToOrgRoleWithHttpInfo(String org, String username, Integer roleId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsAssignUserToOrgRole");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsAssignUserToOrgRole");
        }
        // verify the required parameter 'roleId' is set
        if (roleId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'roleId' when calling orgsAssignUserToOrgRole");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        uriVariables.put("role_id", roleId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/users/{username}/{role_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Block a user from an organization
     * Blocks the given user on behalf of the specified organization and returns a 204. If the organization cannot block the given user a 422 is returned.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/blocking#block-a-user-from-an-organization">Block a user from an organization Documentation</a>
     */
    public void orgsBlockUser(String org, String username) throws RestClientException {
        orgsBlockUserWithHttpInfo(org, username);
    }

    /**
     * Block a user from an organization
     * Blocks the given user on behalf of the specified organization and returns a 204. If the organization cannot block the given user a 422 is returned.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/blocking#block-a-user-from-an-organization">Block a user from an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsBlockUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsBlockUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsBlockUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/blocks/{username}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Cancel an organization invitation
     * Cancel an organization invitation. In order to cancel an organization invitation, the authenticated user must be an organization owner.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications).
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param invitationId The unique identifier of the invitation. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#cancel-an-organization-invitation">Cancel an organization invitation Documentation</a>
     */
    public void orgsCancelInvitation(String org, Integer invitationId) throws RestClientException {
        orgsCancelInvitationWithHttpInfo(org, invitationId);
    }

    /**
     * Cancel an organization invitation
     * Cancel an organization invitation. In order to cancel an organization invitation, the authenticated user must be an organization owner.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications).
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param invitationId The unique identifier of the invitation. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#cancel-an-organization-invitation">Cancel an organization invitation Documentation</a>
     */
    public ResponseEntity<Void> orgsCancelInvitationWithHttpInfo(String org, Integer invitationId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCancelInvitation");
        }
        // verify the required parameter 'invitationId' is set
        if (invitationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'invitationId' when calling orgsCancelInvitation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("invitation_id", invitationId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/invitations/{invitation_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Check if a user is blocked by an organization
     * Returns a 204 if the given user is blocked by the given organization. Returns a 404 if the organization is not blocking the user, or if the user account has been identified as spam by GitHub.
     * <p><b>204</b> - If the user is blocked
     * <p><b>404</b> - If the user is not blocked
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/blocking#check-if-a-user-is-blocked-by-an-organization">Check if a user is blocked by an organization Documentation</a>
     */
    public void orgsCheckBlockedUser(String org, String username) throws RestClientException {
        orgsCheckBlockedUserWithHttpInfo(org, username);
    }

    /**
     * Check if a user is blocked by an organization
     * Returns a 204 if the given user is blocked by the given organization. Returns a 404 if the organization is not blocking the user, or if the user account has been identified as spam by GitHub.
     * <p><b>204</b> - If the user is blocked
     * <p><b>404</b> - If the user is not blocked
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/blocking#check-if-a-user-is-blocked-by-an-organization">Check if a user is blocked by an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsCheckBlockedUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCheckBlockedUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsCheckBlockedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/blocks/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Check organization membership for a user
     * Check if a user is, publicly or privately, a member of the organization.
     * <p><b>204</b> - Response if requester is an organization member and user is a member
     * <p><b>302</b> - Response if requester is not an organization member
     * <p><b>404</b> - Not Found if requester is an organization member and user is not a member
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#check-organization-membership-for-a-user">Check organization membership for a user Documentation</a>
     */
    public void orgsCheckMembershipForUser(String org, String username) throws RestClientException {
        orgsCheckMembershipForUserWithHttpInfo(org, username);
    }

    /**
     * Check organization membership for a user
     * Check if a user is, publicly or privately, a member of the organization.
     * <p><b>204</b> - Response if requester is an organization member and user is a member
     * <p><b>302</b> - Response if requester is not an organization member
     * <p><b>404</b> - Not Found if requester is an organization member and user is not a member
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#check-organization-membership-for-a-user">Check organization membership for a user Documentation</a>
     */
    public ResponseEntity<Void> orgsCheckMembershipForUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCheckMembershipForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsCheckMembershipForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/members/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Check public organization membership for a user
     * Check if the provided user is a public member of the organization.
     * <p><b>204</b> - Response if user is a public member
     * <p><b>404</b> - Not Found if user is not a public member
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#check-public-organization-membership-for-a-user">Check public organization membership for a user Documentation</a>
     */
    public void orgsCheckPublicMembershipForUser(String org, String username) throws RestClientException {
        orgsCheckPublicMembershipForUserWithHttpInfo(org, username);
    }

    /**
     * Check public organization membership for a user
     * Check if the provided user is a public member of the organization.
     * <p><b>204</b> - Response if user is a public member
     * <p><b>404</b> - Not Found if user is not a public member
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#check-public-organization-membership-for-a-user">Check public organization membership for a user Documentation</a>
     */
    public ResponseEntity<Void> orgsCheckPublicMembershipForUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCheckPublicMembershipForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsCheckPublicMembershipForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/public_members/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Convert an organization member to outside collaborator
     * When an organization member is converted to an outside collaborator, they&#x27;ll only have access to the repositories that their current team membership allows. The user will no longer be a member of the organization. For more information, see \&quot;[Converting an organization member to an outside collaborator](https://docs.github.com/articles/converting-an-organization-member-to-an-outside-collaborator/)\&quot;. Converting an organization member to an outside collaborator may be restricted by enterprise administrators. For more information, see \&quot;[Enforcing repository management policies in your enterprise](https://docs.github.com/admin/policies/enforcing-policies-for-your-enterprise/enforcing-repository-management-policies-in-your-enterprise#enforcing-a-policy-for-inviting-outside-collaborators-to-repositories).\&quot;
     * <p><b>202</b> - User is getting converted asynchronously
     * <p><b>204</b> - User was converted
     * <p><b>403</b> - Forbidden if user is the last owner of the organization, not a member of the organization, or if the enterprise enforces a policy for inviting outside collaborators. For more information, see \&quot;[Enforcing repository management policies in your enterprise](https://docs.github.com/admin/policies/enforcing-policies-for-your-enterprise/enforcing-repository-management-policies-in-your-enterprise#enforcing-a-policy-for-inviting-outside-collaborators-to-repositories).\&quot;
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param body  (optional)
     * @return Object
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/outside-collaborators#convert-an-organization-member-to-outside-collaborator">Convert an organization member to outside collaborator Documentation</a>
     */
    public Object orgsConvertMemberToOutsideCollaborator(String org, String username, OutsideCollaboratorsUsernameBody body) throws RestClientException {
        return orgsConvertMemberToOutsideCollaboratorWithHttpInfo(org, username, body).getBody();
    }

    /**
     * Convert an organization member to outside collaborator
     * When an organization member is converted to an outside collaborator, they&#x27;ll only have access to the repositories that their current team membership allows. The user will no longer be a member of the organization. For more information, see \&quot;[Converting an organization member to an outside collaborator](https://docs.github.com/articles/converting-an-organization-member-to-an-outside-collaborator/)\&quot;. Converting an organization member to an outside collaborator may be restricted by enterprise administrators. For more information, see \&quot;[Enforcing repository management policies in your enterprise](https://docs.github.com/admin/policies/enforcing-policies-for-your-enterprise/enforcing-repository-management-policies-in-your-enterprise#enforcing-a-policy-for-inviting-outside-collaborators-to-repositories).\&quot;
     * <p><b>202</b> - User is getting converted asynchronously
     * <p><b>204</b> - User was converted
     * <p><b>403</b> - Forbidden if user is the last owner of the organization, not a member of the organization, or if the enterprise enforces a policy for inviting outside collaborators. For more information, see \&quot;[Enforcing repository management policies in your enterprise](https://docs.github.com/admin/policies/enforcing-policies-for-your-enterprise/enforcing-repository-management-policies-in-your-enterprise#enforcing-a-policy-for-inviting-outside-collaborators-to-repositories).\&quot;
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Object&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/outside-collaborators#convert-an-organization-member-to-outside-collaborator">Convert an organization member to outside collaborator Documentation</a>
     */
    public ResponseEntity<Object> orgsConvertMemberToOutsideCollaboratorWithHttpInfo(String org, String username, OutsideCollaboratorsUsernameBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsConvertMemberToOutsideCollaborator");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsConvertMemberToOutsideCollaborator");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/outside_collaborators/{username}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Object> returnType = new ParameterizedTypeReference<Object>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an artifact deployment record
     * Create or update deployment records for an artifact associated with an organization. This endpoint allows you to record information about a specific artifact, such as its name, digest, environments, cluster, and deployment. The deployment name has to be unique within a cluster (i.e a combination of logical, physical environment and cluster) as it identifies unique deployment. Multiple requests for the same combination of logical, physical environment, cluster and deployment name will only create one record, successive request will update the existing record. This allows for a stable tracking of a deployment where the actual deployed artifact can change over time.
     * <p><b>200</b> - Artifact deployment record stored successfully.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse20021
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#create-an-artifact-deployment-record">Create an artifact deployment record Documentation</a>
     */
    public InlineResponse20021 orgsCreateArtifactDeploymentRecord(MetadataDeploymentrecordBody body, String org) throws RestClientException {
        return orgsCreateArtifactDeploymentRecordWithHttpInfo(body, org).getBody();
    }

    /**
     * Create an artifact deployment record
     * Create or update deployment records for an artifact associated with an organization. This endpoint allows you to record information about a specific artifact, such as its name, digest, environments, cluster, and deployment. The deployment name has to be unique within a cluster (i.e a combination of logical, physical environment and cluster) as it identifies unique deployment. Multiple requests for the same combination of logical, physical environment, cluster and deployment name will only create one record, successive request will update the existing record. This allows for a stable tracking of a deployment where the actual deployed artifact can change over time.
     * <p><b>200</b> - Artifact deployment record stored successfully.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse20021&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#create-an-artifact-deployment-record">Create an artifact deployment record Documentation</a>
     */
    public ResponseEntity<InlineResponse20021> orgsCreateArtifactDeploymentRecordWithHttpInfo(MetadataDeploymentrecordBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCreateArtifactDeploymentRecord");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCreateArtifactDeploymentRecord");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/artifacts/metadata/deployment-record").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20021> returnType = new ParameterizedTypeReference<InlineResponse20021>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create artifact metadata storage record
     * Create metadata storage records for artifacts associated with an organization. This endpoint will create a new artifact storage record on behalf of any artifact matching the provided digest and associated with a repository owned by the organization.
     * <p><b>200</b> - Artifact metadata storage record stored successfully.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse20023
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#create-artifact-metadata-storage-record">Create artifact metadata storage record Documentation</a>
     */
    public InlineResponse20023 orgsCreateArtifactStorageRecord(MetadataStoragerecordBody body, String org) throws RestClientException {
        return orgsCreateArtifactStorageRecordWithHttpInfo(body, org).getBody();
    }

    /**
     * Create artifact metadata storage record
     * Create metadata storage records for artifacts associated with an organization. This endpoint will create a new artifact storage record on behalf of any artifact matching the provided digest and associated with a repository owned by the organization.
     * <p><b>200</b> - Artifact metadata storage record stored successfully.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse20023&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#create-artifact-metadata-storage-record">Create artifact metadata storage record Documentation</a>
     */
    public ResponseEntity<InlineResponse20023> orgsCreateArtifactStorageRecordWithHttpInfo(MetadataStoragerecordBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCreateArtifactStorageRecord");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCreateArtifactStorageRecord");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/artifacts/metadata/storage-record").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20023> returnType = new ParameterizedTypeReference<InlineResponse20023>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a cluster deployment records job
     * Create a background job to set deployment records for a given cluster. Performs validation and permission checks synchronously, returning rejected deployments immediately, then enqueues a background job for the actual deployment updates. Use the companion GET endpoint to poll for job status.
     * <p><b>202</b> - Job created successfully. Authorized deployments will be processed in the background. 
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - A job is already in progress for this cluster.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param cluster The cluster name. (required)
     * @return InlineResponse202
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#create-a-cluster-deployment-records-job">Create a cluster deployment records job Documentation</a>
     */
    public InlineResponse202 orgsCreateClusterDeploymentRecordsJob(ClusterJobsBody body, String org, String cluster) throws RestClientException {
        return orgsCreateClusterDeploymentRecordsJobWithHttpInfo(body, org, cluster).getBody();
    }

    /**
     * Create a cluster deployment records job
     * Create a background job to set deployment records for a given cluster. Performs validation and permission checks synchronously, returning rejected deployments immediately, then enqueues a background job for the actual deployment updates. Use the companion GET endpoint to poll for job status.
     * <p><b>202</b> - Job created successfully. Authorized deployments will be processed in the background. 
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - A job is already in progress for this cluster.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param cluster The cluster name. (required)
     * @return ResponseEntity&lt;InlineResponse202&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#create-a-cluster-deployment-records-job">Create a cluster deployment records job Documentation</a>
     */
    public ResponseEntity<InlineResponse202> orgsCreateClusterDeploymentRecordsJobWithHttpInfo(ClusterJobsBody body, String org, String cluster) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCreateClusterDeploymentRecordsJob");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCreateClusterDeploymentRecordsJob");
        }
        // verify the required parameter 'cluster' is set
        if (cluster == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'cluster' when calling orgsCreateClusterDeploymentRecordsJob");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("cluster", cluster);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/artifacts/metadata/deployment-record/cluster/{cluster}/jobs").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse202> returnType = new ParameterizedTypeReference<InlineResponse202>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an organization invitation
     * Invite people to an organization by using their GitHub user ID or their email address. In order to create invitations in an organization, the authenticated user must be an organization owner.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return OrganizationInvitation
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#create-an-organization-invitation">Create an organization invitation Documentation</a>
     */
    public OrganizationInvitation orgsCreateInvitation(String org, OrgInvitationsBody body) throws RestClientException {
        return orgsCreateInvitationWithHttpInfo(org, body).getBody();
    }

    /**
     * Create an organization invitation
     * Invite people to an organization by using their GitHub user ID or their email address. In order to create invitations in an organization, the authenticated user must be an organization owner.  This endpoint triggers [notifications](https://docs.github.com/github/managing-subscriptions-and-notifications-on-github/about-notifications). Creating content too quickly using this endpoint may result in secondary rate limiting. For more information, see \&quot;[Rate limits for the API](https://docs.github.com/rest/using-the-rest-api/rate-limits-for-the-rest-api#about-secondary-rate-limits)\&quot; and \&quot;[Best practices for using the REST API](https://docs.github.com/rest/guides/best-practices-for-using-the-rest-api).\&quot;
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;OrganizationInvitation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#create-an-organization-invitation">Create an organization invitation Documentation</a>
     */
    public ResponseEntity<OrganizationInvitation> orgsCreateInvitationWithHttpInfo(String org, OrgInvitationsBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCreateInvitation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/invitations").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrganizationInvitation> returnType = new ParameterizedTypeReference<OrganizationInvitation>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create issue field for an organization
     * Creates a new issue field for an organization.  You can find out more about issue fields in [Managing issue fields in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/using-issues/managing-issue-fields-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return IssueField
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-fields#create-issue-field-for-an-organization">Create issue field for an organization Documentation</a>
     */
    public IssueField orgsCreateIssueField(OrganizationCreateIssueField body, String org) throws RestClientException {
        return orgsCreateIssueFieldWithHttpInfo(body, org).getBody();
    }

    /**
     * Create issue field for an organization
     * Creates a new issue field for an organization.  You can find out more about issue fields in [Managing issue fields in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/using-issues/managing-issue-fields-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;IssueField&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-fields#create-issue-field-for-an-organization">Create issue field for an organization Documentation</a>
     */
    public ResponseEntity<IssueField> orgsCreateIssueFieldWithHttpInfo(OrganizationCreateIssueField body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCreateIssueField");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCreateIssueField");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issue-fields").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueField> returnType = new ParameterizedTypeReference<IssueField>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create issue type for an organization
     * Create a new issue type for an organization.  You can find out more about issue types in [Managing issue types in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/configuring-issues/managing-issue-types-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return IssueType
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-types#create-issue-type-for-an-organization">Create issue type for an organization Documentation</a>
     */
    public IssueType orgsCreateIssueType(IssueTypeRequest body, String org) throws RestClientException {
        return orgsCreateIssueTypeWithHttpInfo(body, org).getBody();
    }

    /**
     * Create issue type for an organization
     * Create a new issue type for an organization.  You can find out more about issue types in [Managing issue types in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/configuring-issues/managing-issue-types-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;IssueType&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-types#create-issue-type-for-an-organization">Create issue type for an organization Documentation</a>
     */
    public ResponseEntity<IssueType> orgsCreateIssueTypeWithHttpInfo(IssueTypeRequest body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCreateIssueType");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCreateIssueType");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issue-types").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueType> returnType = new ParameterizedTypeReference<IssueType>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an organization webhook
     * Create a hook that posts payloads in JSON format.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return OrgHook
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#create-an-organization-webhook">Create an organization webhook Documentation</a>
     */
    public OrgHook orgsCreateWebhook(OrgHooksBody body, String org) throws RestClientException {
        return orgsCreateWebhookWithHttpInfo(body, org).getBody();
    }

    /**
     * Create an organization webhook
     * Create a hook that posts payloads in JSON format.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;OrgHook&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#create-an-organization-webhook">Create an organization webhook Documentation</a>
     */
    public ResponseEntity<OrgHook> orgsCreateWebhookWithHttpInfo(OrgHooksBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCreateWebhook");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCreateWebhook");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrgHook> returnType = new ParameterizedTypeReference<OrgHook>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create or update a custom property for an organization
     * Creates a new or updates an existing custom property that is defined for an organization.  To use this endpoint, the authenticated user must be one of: - An administrator for the organization. - A user, or a user on a team, with the fine-grained permission of &#x60;custom_properties_org_definitions_manager&#x60; in the organization.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param customPropertyName The custom property name (required)
     * @return CustomProperty
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-a-custom-property-for-an-organization">Create or update a custom property for an organization Documentation</a>
     */
    public CustomProperty orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinition(CustomPropertySetPayload body, String org, String customPropertyName) throws RestClientException {
        return orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinitionWithHttpInfo(body, org, customPropertyName).getBody();
    }

    /**
     * Create or update a custom property for an organization
     * Creates a new or updates an existing custom property that is defined for an organization.  To use this endpoint, the authenticated user must be one of: - An administrator for the organization. - A user, or a user on a team, with the fine-grained permission of &#x60;custom_properties_org_definitions_manager&#x60; in the organization.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param customPropertyName The custom property name (required)
     * @return ResponseEntity&lt;CustomProperty&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-a-custom-property-for-an-organization">Create or update a custom property for an organization Documentation</a>
     */
    public ResponseEntity<CustomProperty> orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinitionWithHttpInfo(CustomPropertySetPayload body, String org, String customPropertyName) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinition");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinition");
        }
        // verify the required parameter 'customPropertyName' is set
        if (customPropertyName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'customPropertyName' when calling orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinition");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("custom_property_name", customPropertyName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/schema/{custom_property_name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<CustomProperty> returnType = new ParameterizedTypeReference<CustomProperty>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create or update custom properties for an organization
     * Creates new or updates existing custom properties defined for an organization in a batch.  If the property already exists, the existing property will be replaced with the new values. Missing optional values will fall back to default values, previous values will be overwritten. E.g. if a property exists with &#x60;values_editable_by: org_and_repo_actors&#x60; and it&#x27;s updated without specifying &#x60;values_editable_by&#x60;, it will be updated to default value &#x60;org_actors&#x60;.  To use this endpoint, the authenticated user must be one of:   - An administrator for the organization.   - A user, or a user on a team, with the fine-grained permission of &#x60;custom_properties_org_definitions_manager&#x60; in the organization.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return List&lt;CustomProperty&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-custom-properties-for-an-organization">Create or update custom properties for an organization Documentation</a>
     */
    public List<CustomProperty> orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinitions(PropertiesSchemaBody body, String org) throws RestClientException {
        return orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinitionsWithHttpInfo(body, org).getBody();
    }

    /**
     * Create or update custom properties for an organization
     * Creates new or updates existing custom properties defined for an organization in a batch.  If the property already exists, the existing property will be replaced with the new values. Missing optional values will fall back to default values, previous values will be overwritten. E.g. if a property exists with &#x60;values_editable_by: org_and_repo_actors&#x60; and it&#x27;s updated without specifying &#x60;values_editable_by&#x60;, it will be updated to default value &#x60;org_actors&#x60;.  To use this endpoint, the authenticated user must be one of:   - An administrator for the organization.   - A user, or a user on a team, with the fine-grained permission of &#x60;custom_properties_org_definitions_manager&#x60; in the organization.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;CustomProperty&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-custom-properties-for-an-organization">Create or update custom properties for an organization Documentation</a>
     */
    public ResponseEntity<List<CustomProperty>> orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinitionsWithHttpInfo(PropertiesSchemaBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinitions");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCustomPropertiesForReposCreateOrUpdateOrganizationDefinitions");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/schema").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<CustomProperty>> returnType = new ParameterizedTypeReference<List<CustomProperty>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create or update custom property values for organization repositories
     * Create new or update existing custom property values for repositories in a batch that belong to an organization. Each target repository will have its custom property values updated to match the values provided in the request.  A maximum of 30 repositories can be updated in a single request.  Using a value of &#x60;null&#x60; for a custom property will remove or &#x27;unset&#x27; the property value from the repository.  To use this endpoint, the authenticated user must be one of:   - An administrator for the organization.   - A user, or a user on a team, with the fine-grained permission of &#x60;custom_properties_org_values_editor&#x60; in the organization.
     * <p><b>204</b> - No Content when custom property values are successfully created or updated
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-custom-property-values-for-organization-repositories">Create or update custom property values for organization repositories Documentation</a>
     */
    public void orgsCustomPropertiesForReposCreateOrUpdateOrganizationValues(PropertiesValuesBody body, String org) throws RestClientException {
        orgsCustomPropertiesForReposCreateOrUpdateOrganizationValuesWithHttpInfo(body, org);
    }

    /**
     * Create or update custom property values for organization repositories
     * Create new or update existing custom property values for repositories in a batch that belong to an organization. Each target repository will have its custom property values updated to match the values provided in the request.  A maximum of 30 repositories can be updated in a single request.  Using a value of &#x60;null&#x60; for a custom property will remove or &#x27;unset&#x27; the property value from the repository.  To use this endpoint, the authenticated user must be one of:   - An administrator for the organization.   - A user, or a user on a team, with the fine-grained permission of &#x60;custom_properties_org_values_editor&#x60; in the organization.
     * <p><b>204</b> - No Content when custom property values are successfully created or updated
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-custom-property-values-for-organization-repositories">Create or update custom property values for organization repositories Documentation</a>
     */
    public ResponseEntity<Void> orgsCustomPropertiesForReposCreateOrUpdateOrganizationValuesWithHttpInfo(PropertiesValuesBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsCustomPropertiesForReposCreateOrUpdateOrganizationValues");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCustomPropertiesForReposCreateOrUpdateOrganizationValues");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/values").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove a custom property for an organization
     * Removes a custom property that is defined for an organization.  To use this endpoint, the authenticated user must be one of:   - An administrator for the organization.   - A user, or a user on a team, with the fine-grained permission of &#x60;custom_properties_org_definitions_manager&#x60; in the organization.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param customPropertyName The custom property name (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#remove-a-custom-property-for-an-organization">Remove a custom property for an organization Documentation</a>
     */
    public void orgsCustomPropertiesForReposDeleteOrganizationDefinition(String org, String customPropertyName) throws RestClientException {
        orgsCustomPropertiesForReposDeleteOrganizationDefinitionWithHttpInfo(org, customPropertyName);
    }

    /**
     * Remove a custom property for an organization
     * Removes a custom property that is defined for an organization.  To use this endpoint, the authenticated user must be one of:   - An administrator for the organization.   - A user, or a user on a team, with the fine-grained permission of &#x60;custom_properties_org_definitions_manager&#x60; in the organization.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param customPropertyName The custom property name (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#remove-a-custom-property-for-an-organization">Remove a custom property for an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsCustomPropertiesForReposDeleteOrganizationDefinitionWithHttpInfo(String org, String customPropertyName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCustomPropertiesForReposDeleteOrganizationDefinition");
        }
        // verify the required parameter 'customPropertyName' is set
        if (customPropertyName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'customPropertyName' when calling orgsCustomPropertiesForReposDeleteOrganizationDefinition");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("custom_property_name", customPropertyName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/schema/{custom_property_name}").buildAndExpand(uriVariables).toUriString();
        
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
     * Get a custom property for an organization
     * Gets a custom property that is defined for an organization. Organization members can read these properties.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param customPropertyName The custom property name (required)
     * @return CustomProperty
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#get-a-custom-property-for-an-organization">Get a custom property for an organization Documentation</a>
     */
    public CustomProperty orgsCustomPropertiesForReposGetOrganizationDefinition(String org, String customPropertyName) throws RestClientException {
        return orgsCustomPropertiesForReposGetOrganizationDefinitionWithHttpInfo(org, customPropertyName).getBody();
    }

    /**
     * Get a custom property for an organization
     * Gets a custom property that is defined for an organization. Organization members can read these properties.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param customPropertyName The custom property name (required)
     * @return ResponseEntity&lt;CustomProperty&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#get-a-custom-property-for-an-organization">Get a custom property for an organization Documentation</a>
     */
    public ResponseEntity<CustomProperty> orgsCustomPropertiesForReposGetOrganizationDefinitionWithHttpInfo(String org, String customPropertyName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCustomPropertiesForReposGetOrganizationDefinition");
        }
        // verify the required parameter 'customPropertyName' is set
        if (customPropertyName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'customPropertyName' when calling orgsCustomPropertiesForReposGetOrganizationDefinition");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("custom_property_name", customPropertyName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/schema/{custom_property_name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<CustomProperty> returnType = new ParameterizedTypeReference<CustomProperty>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get all custom properties for an organization
     * Gets all custom properties defined for an organization. Organization members can read these properties.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return List&lt;CustomProperty&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#get-all-custom-properties-for-an-organization">Get all custom properties for an organization Documentation</a>
     */
    public List<CustomProperty> orgsCustomPropertiesForReposGetOrganizationDefinitions(String org) throws RestClientException {
        return orgsCustomPropertiesForReposGetOrganizationDefinitionsWithHttpInfo(org).getBody();
    }

    /**
     * Get all custom properties for an organization
     * Gets all custom properties defined for an organization. Organization members can read these properties.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;CustomProperty&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#get-all-custom-properties-for-an-organization">Get all custom properties for an organization Documentation</a>
     */
    public ResponseEntity<List<CustomProperty>> orgsCustomPropertiesForReposGetOrganizationDefinitionsWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCustomPropertiesForReposGetOrganizationDefinitions");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/schema").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<CustomProperty>> returnType = new ParameterizedTypeReference<List<CustomProperty>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List custom property values for organization repositories
     * Lists organization repositories with all of their custom property values. Organization members can read these properties.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param repositoryQuery Finds repositories in the organization with a query containing one or more search keywords and qualifiers. Qualifiers allow you to limit your search to specific areas of GitHub. The REST API supports the same qualifiers as the web interface for GitHub. To learn more about the format of the query, see [Constructing a search query](https://docs.github.com/rest/search/search#constructing-a-search-query). See \&quot;[Searching for repositories](https://docs.github.com/articles/searching-for-repositories/)\&quot; for a detailed list of qualifiers. (optional)
     * @return List&lt;OrgRepoCustomPropertyValues&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#list-custom-property-values-for-organization-repositories">List custom property values for organization repositories Documentation</a>
     */
    public List<OrgRepoCustomPropertyValues> orgsCustomPropertiesForReposGetOrganizationValues(String org, Integer perPage, Integer page, String repositoryQuery) throws RestClientException {
        return orgsCustomPropertiesForReposGetOrganizationValuesWithHttpInfo(org, perPage, page, repositoryQuery).getBody();
    }

    /**
     * List custom property values for organization repositories
     * Lists organization repositories with all of their custom property values. Organization members can read these properties.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param repositoryQuery Finds repositories in the organization with a query containing one or more search keywords and qualifiers. Qualifiers allow you to limit your search to specific areas of GitHub. The REST API supports the same qualifiers as the web interface for GitHub. To learn more about the format of the query, see [Constructing a search query](https://docs.github.com/rest/search/search#constructing-a-search-query). See \&quot;[Searching for repositories](https://docs.github.com/articles/searching-for-repositories/)\&quot; for a detailed list of qualifiers. (optional)
     * @return ResponseEntity&lt;List&lt;OrgRepoCustomPropertyValues&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#list-custom-property-values-for-organization-repositories">List custom property values for organization repositories Documentation</a>
     */
    public ResponseEntity<List<OrgRepoCustomPropertyValues>> orgsCustomPropertiesForReposGetOrganizationValuesWithHttpInfo(String org, Integer perPage, Integer page, String repositoryQuery) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsCustomPropertiesForReposGetOrganizationValues");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/values").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "repository_query", repositoryQuery));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<OrgRepoCustomPropertyValues>> returnType = new ParameterizedTypeReference<List<OrgRepoCustomPropertyValues>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete an organization
     * Deletes an organization and all its repositories.  The organization login will be unavailable for 90 days after deletion.  Please review the Terms of Service regarding account deletion before using this endpoint:  https://docs.github.com/site-policy/github-terms/github-terms-of-service
     * <p><b>202</b> - Accepted
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @return Object
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#delete-an-organization">Delete an organization Documentation</a>
     */
    public Object orgsDelete(String org) throws RestClientException {
        return orgsDeleteWithHttpInfo(org).getBody();
    }

    /**
     * Delete an organization
     * Deletes an organization and all its repositories.  The organization login will be unavailable for 90 days after deletion.  Please review the Terms of Service regarding account deletion before using this endpoint:  https://docs.github.com/site-policy/github-terms/github-terms-of-service
     * <p><b>202</b> - Accepted
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Object&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#delete-an-organization">Delete an organization Documentation</a>
     */
    public ResponseEntity<Object> orgsDeleteWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsDelete");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Object> returnType = new ParameterizedTypeReference<Object>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete attestations in bulk
     * Delete artifact attestations in bulk by either subject digests or unique ID.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#delete-attestations-in-bulk">Delete attestations in bulk Documentation</a>
     */
    public void orgsDeleteAttestationsBulk(AttestationsDeleterequestBody body, String org) throws RestClientException {
        orgsDeleteAttestationsBulkWithHttpInfo(body, org);
    }

    /**
     * Delete attestations in bulk
     * Delete artifact attestations in bulk by either subject digests or unique ID.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#delete-attestations-in-bulk">Delete attestations in bulk Documentation</a>
     */
    public ResponseEntity<Void> orgsDeleteAttestationsBulkWithHttpInfo(AttestationsDeleterequestBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsDeleteAttestationsBulk");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsDeleteAttestationsBulk");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/attestations/delete-request").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete attestations by ID
     * Delete an artifact attestation by unique ID that is associated with a repository owned by an org.
     * <p><b>200</b> - Response
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param attestationId Attestation ID (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#delete-attestations-by-id">Delete attestations by ID Documentation</a>
     */
    public void orgsDeleteAttestationsById(String org, Integer attestationId) throws RestClientException {
        orgsDeleteAttestationsByIdWithHttpInfo(org, attestationId);
    }

    /**
     * Delete attestations by ID
     * Delete an artifact attestation by unique ID that is associated with a repository owned by an org.
     * <p><b>200</b> - Response
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param attestationId Attestation ID (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#delete-attestations-by-id">Delete attestations by ID Documentation</a>
     */
    public ResponseEntity<Void> orgsDeleteAttestationsByIdWithHttpInfo(String org, Integer attestationId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsDeleteAttestationsById");
        }
        // verify the required parameter 'attestationId' is set
        if (attestationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'attestationId' when calling orgsDeleteAttestationsById");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("attestation_id", attestationId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/attestations/{attestation_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete attestations by subject digest
     * Delete an artifact attestation by subject digest.
     * <p><b>200</b> - Response
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param subjectDigest Subject Digest (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#delete-attestations-by-subject-digest">Delete attestations by subject digest Documentation</a>
     */
    public void orgsDeleteAttestationsBySubjectDigest(String org, String subjectDigest) throws RestClientException {
        orgsDeleteAttestationsBySubjectDigestWithHttpInfo(org, subjectDigest);
    }

    /**
     * Delete attestations by subject digest
     * Delete an artifact attestation by subject digest.
     * <p><b>200</b> - Response
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param subjectDigest Subject Digest (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#delete-attestations-by-subject-digest">Delete attestations by subject digest Documentation</a>
     */
    public ResponseEntity<Void> orgsDeleteAttestationsBySubjectDigestWithHttpInfo(String org, String subjectDigest) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsDeleteAttestationsBySubjectDigest");
        }
        // verify the required parameter 'subjectDigest' is set
        if (subjectDigest == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'subjectDigest' when calling orgsDeleteAttestationsBySubjectDigest");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("subject_digest", subjectDigest);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/attestations/digest/{subject_digest}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete issue field for an organization
     * Deletes an issue field for an organization.  You can find out more about issue fields in [Managing issue fields in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/using-issues/managing-issue-fields-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-fields#delete-issue-field-for-an-organization">Delete issue field for an organization Documentation</a>
     */
    public void orgsDeleteIssueField(String org, Integer issueFieldId) throws RestClientException {
        orgsDeleteIssueFieldWithHttpInfo(org, issueFieldId);
    }

    /**
     * Delete issue field for an organization
     * Deletes an issue field for an organization.  You can find out more about issue fields in [Managing issue fields in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/using-issues/managing-issue-fields-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-fields#delete-issue-field-for-an-organization">Delete issue field for an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsDeleteIssueFieldWithHttpInfo(String org, Integer issueFieldId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsDeleteIssueField");
        }
        // verify the required parameter 'issueFieldId' is set
        if (issueFieldId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueFieldId' when calling orgsDeleteIssueField");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("issue_field_id", issueFieldId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issue-fields/{issue_field_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete issue type for an organization
     * Deletes an issue type for an organization.  You can find out more about issue types in [Managing issue types in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/configuring-issues/managing-issue-types-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param issueTypeId The unique identifier of the issue type. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-types#delete-issue-type-for-an-organization">Delete issue type for an organization Documentation</a>
     */
    public void orgsDeleteIssueType(String org, Integer issueTypeId) throws RestClientException {
        orgsDeleteIssueTypeWithHttpInfo(org, issueTypeId);
    }

    /**
     * Delete issue type for an organization
     * Deletes an issue type for an organization.  You can find out more about issue types in [Managing issue types in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/configuring-issues/managing-issue-types-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param issueTypeId The unique identifier of the issue type. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-types#delete-issue-type-for-an-organization">Delete issue type for an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsDeleteIssueTypeWithHttpInfo(String org, Integer issueTypeId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsDeleteIssueType");
        }
        // verify the required parameter 'issueTypeId' is set
        if (issueTypeId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueTypeId' when calling orgsDeleteIssueType");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("issue_type_id", issueTypeId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issue-types/{issue_type_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an organization webhook
     * Delete a webhook for an organization.  The authenticated user must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#delete-an-organization-webhook">Delete an organization webhook Documentation</a>
     */
    public void orgsDeleteWebhook(String org, Integer hookId) throws RestClientException {
        orgsDeleteWebhookWithHttpInfo(org, hookId);
    }

    /**
     * Delete an organization webhook
     * Delete a webhook for an organization.  The authenticated user must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#delete-an-organization-webhook">Delete an organization webhook Documentation</a>
     */
    public ResponseEntity<Void> orgsDeleteWebhookWithHttpInfo(String org, Integer hookId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsDeleteWebhook");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsDeleteWebhook");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Disable a selected repository for immutable releases in an organization
     * Removes a repository from the list of selected repositories that are enforced for immutable releases in an organization. To use this endpoint, the organization immutable releases policy for &#x60;enforced_repositories&#x60; must be configured to &#x60;selected&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#disable-a-selected-repository-for-immutable-releases-in-an-organization">Disable a selected repository for immutable releases in an organization Documentation</a>
     */
    public void orgsDisableSelectedRepositoryImmutableReleasesOrganization(String org, Integer repositoryId) throws RestClientException {
        orgsDisableSelectedRepositoryImmutableReleasesOrganizationWithHttpInfo(org, repositoryId);
    }

    /**
     * Disable a selected repository for immutable releases in an organization
     * Removes a repository from the list of selected repositories that are enforced for immutable releases in an organization. To use this endpoint, the organization immutable releases policy for &#x60;enforced_repositories&#x60; must be configured to &#x60;selected&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#disable-a-selected-repository-for-immutable-releases-in-an-organization">Disable a selected repository for immutable releases in an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsDisableSelectedRepositoryImmutableReleasesOrganizationWithHttpInfo(String org, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsDisableSelectedRepositoryImmutableReleasesOrganization");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling orgsDisableSelectedRepositoryImmutableReleasesOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/settings/immutable-releases/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Enable or disable a security feature for an organization
     * &gt; [!WARNING] &gt; **Closing down notice:** The ability to enable or disable a security feature for all eligible repositories in an organization is closing down. Please use [code security configurations](https://docs.github.com/rest/code-security/configurations) instead. For more information, see the [changelog](https://github.blog/changelog/2024-07-22-deprecation-of-api-endpoint-to-enable-or-disable-a-security-feature-for-an-organization/).  Enables or disables the specified security feature for all eligible repositories in an organization. For more information, see \&quot;[Managing security managers in your organization](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/managing-security-managers-in-your-organization).\&quot;  The authenticated user must be an organization owner or be member of a team with the security manager role to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60;, &#x60;write:org&#x60;, or &#x60;repo&#x60; scopes to use this endpoint.
     * <p><b>204</b> - Action started
     * <p><b>422</b> - The action could not be taken due to an in progress enablement, or a policy is preventing enablement
     * @param org The organization name. The name is not case sensitive. (required)
     * @param securityProduct The security feature to enable or disable. (required)
     * @param enablement The action to take.  &#x60;enable_all&#x60; means to enable the specified security feature for all repositories in the organization. &#x60;disable_all&#x60; means to disable the specified security feature for all repositories in the organization. (required)
     * @param body  (optional)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#enable-or-disable-a-security-feature-for-an-organization">Enable or disable a security feature for an organization Documentation</a>
     */
    @Deprecated
    public void orgsEnableOrDisableSecurityProductOnAllOrgRepos(String org, String securityProduct, String enablement, SecurityProductEnablementBody body) throws RestClientException {
        orgsEnableOrDisableSecurityProductOnAllOrgReposWithHttpInfo(org, securityProduct, enablement, body);
    }

    /**
     * Enable or disable a security feature for an organization
     * &gt; [!WARNING] &gt; **Closing down notice:** The ability to enable or disable a security feature for all eligible repositories in an organization is closing down. Please use [code security configurations](https://docs.github.com/rest/code-security/configurations) instead. For more information, see the [changelog](https://github.blog/changelog/2024-07-22-deprecation-of-api-endpoint-to-enable-or-disable-a-security-feature-for-an-organization/).  Enables or disables the specified security feature for all eligible repositories in an organization. For more information, see \&quot;[Managing security managers in your organization](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/managing-security-managers-in-your-organization).\&quot;  The authenticated user must be an organization owner or be member of a team with the security manager role to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60;, &#x60;write:org&#x60;, or &#x60;repo&#x60; scopes to use this endpoint.
     * <p><b>204</b> - Action started
     * <p><b>422</b> - The action could not be taken due to an in progress enablement, or a policy is preventing enablement
     * @param org The organization name. The name is not case sensitive. (required)
     * @param securityProduct The security feature to enable or disable. (required)
     * @param enablement The action to take.  &#x60;enable_all&#x60; means to enable the specified security feature for all repositories in the organization. &#x60;disable_all&#x60; means to disable the specified security feature for all repositories in the organization. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#enable-or-disable-a-security-feature-for-an-organization">Enable or disable a security feature for an organization Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> orgsEnableOrDisableSecurityProductOnAllOrgReposWithHttpInfo(String org, String securityProduct, String enablement, SecurityProductEnablementBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsEnableOrDisableSecurityProductOnAllOrgRepos");
        }
        // verify the required parameter 'securityProduct' is set
        if (securityProduct == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'securityProduct' when calling orgsEnableOrDisableSecurityProductOnAllOrgRepos");
        }
        // verify the required parameter 'enablement' is set
        if (enablement == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'enablement' when calling orgsEnableOrDisableSecurityProductOnAllOrgRepos");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("security_product", securityProduct);
        uriVariables.put("enablement", enablement);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/{security_product}/{enablement}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Enable a selected repository for immutable releases in an organization
     * Adds a repository to the list of selected repositories that are enforced for immutable releases in an organization. To use this endpoint, the organization immutable releases policy for &#x60;enforced_repositories&#x60; must be configured to &#x60;selected&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#enable-a-selected-repository-for-immutable-releases-in-an-organization">Enable a selected repository for immutable releases in an organization Documentation</a>
     */
    public void orgsEnableSelectedRepositoryImmutableReleasesOrganization(String org, Integer repositoryId) throws RestClientException {
        orgsEnableSelectedRepositoryImmutableReleasesOrganizationWithHttpInfo(org, repositoryId);
    }

    /**
     * Enable a selected repository for immutable releases in an organization
     * Adds a repository to the list of selected repositories that are enforced for immutable releases in an organization. To use this endpoint, the organization immutable releases policy for &#x60;enforced_repositories&#x60; must be configured to &#x60;selected&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#enable-a-selected-repository-for-immutable-releases-in-an-organization">Enable a selected repository for immutable releases in an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsEnableSelectedRepositoryImmutableReleasesOrganizationWithHttpInfo(String org, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsEnableSelectedRepositoryImmutableReleasesOrganization");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling orgsEnableSelectedRepositoryImmutableReleasesOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/settings/immutable-releases/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create or update external custom property values for organization repositories
     * Create new or update existing external custom property values for repositories in a batch that belong to an organization. Each target repository will have its external custom property values updated to match the values provided in the request.  A maximum of 30 repositories can be updated in a single request.  Using a value of &#x60;null&#x60; for an external custom property will remove or &#x27;unset&#x27; the property value from the repository.  To use this endpoint, the authenticated GitHub App must have the &#x60;organization_external_properties_for_repos:write&#x60; permission.
     * <p><b>204</b> - No Content when external custom property values are successfully created or updated
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-external-custom-property-values-for-organization-repositories">Create or update external custom property values for organization repositories Documentation</a>
     */
    public void orgsExternalPropertiesForReposCreateOrUpdateOrganizationValues(InstallationsValuesBody body, String org) throws RestClientException {
        orgsExternalPropertiesForReposCreateOrUpdateOrganizationValuesWithHttpInfo(body, org);
    }

    /**
     * Create or update external custom property values for organization repositories
     * Create new or update existing external custom property values for repositories in a batch that belong to an organization. Each target repository will have its external custom property values updated to match the values provided in the request.  A maximum of 30 repositories can be updated in a single request.  Using a value of &#x60;null&#x60; for an external custom property will remove or &#x27;unset&#x27; the property value from the repository.  To use this endpoint, the authenticated GitHub App must have the &#x60;organization_external_properties_for_repos:write&#x60; permission.
     * <p><b>204</b> - No Content when external custom property values are successfully created or updated
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-external-custom-property-values-for-organization-repositories">Create or update external custom property values for organization repositories Documentation</a>
     */
    public ResponseEntity<Void> orgsExternalPropertiesForReposCreateOrUpdateOrganizationValuesWithHttpInfo(InstallationsValuesBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsExternalPropertiesForReposCreateOrUpdateOrganizationValues");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsExternalPropertiesForReposCreateOrUpdateOrganizationValues");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/installations/values").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create or update external custom property values for a property across organization repositories
     * Create new or update existing external custom property values for a single named property across repositories that belong to an organization.  Up to 100 repository values can be updated in a single request. Repositories not included in the request are left unchanged.  Using a value of &#x60;null&#x60; for a repository will remove or &#x27;unset&#x27; the property value for that repository. A request that only contains &#x60;null&#x60; values for a property that does not yet exist is a no-op.  To use this endpoint, the authenticated GitHub App must have the &#x60;organization_external_properties_for_repos:write&#x60; permission.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param propertyName The name of the external custom property (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-external-custom-property-values-for-a-property-across-organization-repositories">Create or update external custom property values for a property across organization repositories Documentation</a>
     */
    public void orgsExternalPropertiesForReposCreateOrUpdateValuesForOrganizationProperty(ValuesPropertyNameBody body, String org, String propertyName) throws RestClientException {
        orgsExternalPropertiesForReposCreateOrUpdateValuesForOrganizationPropertyWithHttpInfo(body, org, propertyName);
    }

    /**
     * Create or update external custom property values for a property across organization repositories
     * Create new or update existing external custom property values for a single named property across repositories that belong to an organization.  Up to 100 repository values can be updated in a single request. Repositories not included in the request are left unchanged.  Using a value of &#x60;null&#x60; for a repository will remove or &#x27;unset&#x27; the property value for that repository. A request that only contains &#x60;null&#x60; values for a property that does not yet exist is a no-op.  To use this endpoint, the authenticated GitHub App must have the &#x60;organization_external_properties_for_repos:write&#x60; permission.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param propertyName The name of the external custom property (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#create-or-update-external-custom-property-values-for-a-property-across-organization-repositories">Create or update external custom property values for a property across organization repositories Documentation</a>
     */
    public ResponseEntity<Void> orgsExternalPropertiesForReposCreateOrUpdateValuesForOrganizationPropertyWithHttpInfo(ValuesPropertyNameBody body, String org, String propertyName) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsExternalPropertiesForReposCreateOrUpdateValuesForOrganizationProperty");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsExternalPropertiesForReposCreateOrUpdateValuesForOrganizationProperty");
        }
        // verify the required parameter 'propertyName' is set
        if (propertyName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'propertyName' when calling orgsExternalPropertiesForReposCreateOrUpdateValuesForOrganizationProperty");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("property_name", propertyName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/installations/values/{property_name}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove all external custom property values for a property across all organization repositories
     * Removes all external custom property values for a specified property name across all repositories that belong to an organization.  To use this endpoint, the authenticated GitHub App must have the &#x60;organization_external_properties_for_repos:write&#x60; permission.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param propertyName The name of the external custom property (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#remove-all-external-custom-property-values-for-a-property-across-all-organization-repositories">Remove all external custom property values for a property across all organization repositories Documentation</a>
     */
    public void orgsExternalPropertiesForReposDeleteOrganizationValues(String org, String propertyName) throws RestClientException {
        orgsExternalPropertiesForReposDeleteOrganizationValuesWithHttpInfo(org, propertyName);
    }

    /**
     * Remove all external custom property values for a property across all organization repositories
     * Removes all external custom property values for a specified property name across all repositories that belong to an organization.  To use this endpoint, the authenticated GitHub App must have the &#x60;organization_external_properties_for_repos:write&#x60; permission.
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param propertyName The name of the external custom property (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#remove-all-external-custom-property-values-for-a-property-across-all-organization-repositories">Remove all external custom property values for a property across all organization repositories Documentation</a>
     */
    public ResponseEntity<Void> orgsExternalPropertiesForReposDeleteOrganizationValuesWithHttpInfo(String org, String propertyName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsExternalPropertiesForReposDeleteOrganizationValues");
        }
        // verify the required parameter 'propertyName' is set
        if (propertyName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'propertyName' when calling orgsExternalPropertiesForReposDeleteOrganizationValues");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("property_name", propertyName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/installations/values/{property_name}").buildAndExpand(uriVariables).toUriString();
        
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
     * Get registered app installations for external custom properties
     * Gets the registered GitHub App installations used to read and write external custom properties for an organization.  A GitHub App installation token will only be able to see its own registration info, whereas an authenticated user will be able to see all registrations for the organization.  To use this endpoint, the authenticated caller must have the &#x60;organization_external_properties_for_repos:admin&#x60; permission.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @return List&lt;OrganizationExternalPropertyInstallation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#get-registered-app-installations-for-external-custom-properties">Get registered app installations for external custom properties Documentation</a>
     */
    public List<OrganizationExternalPropertyInstallation> orgsExternalPropertiesForReposGetOrganizationAppInstallations(String org) throws RestClientException {
        return orgsExternalPropertiesForReposGetOrganizationAppInstallationsWithHttpInfo(org).getBody();
    }

    /**
     * Get registered app installations for external custom properties
     * Gets the registered GitHub App installations used to read and write external custom properties for an organization.  A GitHub App installation token will only be able to see its own registration info, whereas an authenticated user will be able to see all registrations for the organization.  To use this endpoint, the authenticated caller must have the &#x60;organization_external_properties_for_repos:admin&#x60; permission.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;OrganizationExternalPropertyInstallation&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#get-registered-app-installations-for-external-custom-properties">Get registered app installations for external custom properties Documentation</a>
     */
    public ResponseEntity<List<OrganizationExternalPropertyInstallation>> orgsExternalPropertiesForReposGetOrganizationAppInstallationsWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsExternalPropertiesForReposGetOrganizationAppInstallations");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/installations").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<OrganizationExternalPropertyInstallation>> returnType = new ParameterizedTypeReference<List<OrganizationExternalPropertyInstallation>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get all external custom properties for a GitHub App installation in an organization
     * Gets all external custom properties defined for the authenticated GitHub App installation on an organization.  To use this endpoint, the authenticated GitHub App must have the &#x60;organization_external_properties_for_repos:read&#x60; permission.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @return List&lt;ExternalProperty&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * REST API endpoint documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#get-all-external-custom-properties-for-a-github-app-installation-in-an-organization">Get all external custom properties for a GitHub App installation in an organization Documentation</a>
     */
    public List<ExternalProperty> orgsExternalPropertiesForReposGetOrganizationDefinitions(String org) throws RestClientException {
        return orgsExternalPropertiesForReposGetOrganizationDefinitionsWithHttpInfo(org).getBody();
    }

    /**
     * Get all external custom properties for a GitHub App installation in an organization
     * Gets all external custom properties defined for the authenticated GitHub App installation on an organization.  To use this endpoint, the authenticated GitHub App must have the &#x60;organization_external_properties_for_repos:read&#x60; permission.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;ExternalProperty&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * REST API endpoint documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#get-all-external-custom-properties-for-a-github-app-installation-in-an-organization">Get all external custom properties for a GitHub App installation in an organization Documentation</a>
     */
    public ResponseEntity<List<ExternalProperty>> orgsExternalPropertiesForReposGetOrganizationDefinitionsWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsExternalPropertiesForReposGetOrganizationDefinitions");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/installations/schema").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<ExternalProperty>> returnType = new ParameterizedTypeReference<List<ExternalProperty>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Register an app installation for external custom properties
     * Registers a GitHub App installation so it can read and write external custom properties for an organization, and assigns it a display name.  The display name must be 1 to 15 characters and contain only letters and numbers. Capitalization is preserved as entered.  An app installation can only be registered once, and its display name can&#x27;t be changed afterward. Calling with an app installation that has already been registered returns a &#x60;422&#x60; response with an &#x60;already_exists&#x60; error code for &#x60;installation_id&#x60;. If the display name is already in use by another app installation in the organization, the response is &#x60;422&#x60; with an &#x60;already_exists&#x60; error code for &#x60;display_name&#x60;. An invalid display name also returns &#x60;422&#x60;.  The app installation being registered must have write or admin permission for organization external custom properties for repositories. If it doesn&#x27;t, the response is &#x60;422&#x60;. This is the permission of the installation being registered, which isn&#x27;t necessarily the caller.  Uninstalling the GitHub App unregisters it, and removes the external custom properties it created.  To use this endpoint, the authenticated caller must have the &#x60;organization_external_properties_for_repos:admin&#x60; permission.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return OrganizationExternalPropertyInstallation
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#register-an-app-installation-for-external-custom-properties">Register an app installation for external custom properties Documentation</a>
     */
    public OrganizationExternalPropertyInstallation orgsExternalPropertiesForReposRegisterOrganizationAppInstallation(PropertiesInstallationsBody body, String org) throws RestClientException {
        return orgsExternalPropertiesForReposRegisterOrganizationAppInstallationWithHttpInfo(body, org).getBody();
    }

    /**
     * Register an app installation for external custom properties
     * Registers a GitHub App installation so it can read and write external custom properties for an organization, and assigns it a display name.  The display name must be 1 to 15 characters and contain only letters and numbers. Capitalization is preserved as entered.  An app installation can only be registered once, and its display name can&#x27;t be changed afterward. Calling with an app installation that has already been registered returns a &#x60;422&#x60; response with an &#x60;already_exists&#x60; error code for &#x60;installation_id&#x60;. If the display name is already in use by another app installation in the organization, the response is &#x60;422&#x60; with an &#x60;already_exists&#x60; error code for &#x60;display_name&#x60;. An invalid display name also returns &#x60;422&#x60;.  The app installation being registered must have write or admin permission for organization external custom properties for repositories. If it doesn&#x27;t, the response is &#x60;422&#x60;. This is the permission of the installation being registered, which isn&#x27;t necessarily the caller.  Uninstalling the GitHub App unregisters it, and removes the external custom properties it created.  To use this endpoint, the authenticated caller must have the &#x60;organization_external_properties_for_repos:admin&#x60; permission.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;OrganizationExternalPropertyInstallation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/custom-properties#register-an-app-installation-for-external-custom-properties">Register an app installation for external custom properties Documentation</a>
     */
    public ResponseEntity<OrganizationExternalPropertyInstallation> orgsExternalPropertiesForReposRegisterOrganizationAppInstallationWithHttpInfo(PropertiesInstallationsBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsExternalPropertiesForReposRegisterOrganizationAppInstallation");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsExternalPropertiesForReposRegisterOrganizationAppInstallation");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/properties/installations").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrganizationExternalPropertyInstallation> returnType = new ParameterizedTypeReference<OrganizationExternalPropertyInstallation>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization
     * Gets information about an organization.  When the value of &#x60;two_factor_requirement_enabled&#x60; is &#x60;true&#x60;, the organization requires all members, billing managers, outside collaborators, guest collaborators, repository collaborators, or everyone with access to any repository within the organization to enable [two-factor authentication](https://docs.github.com/articles/securing-your-account-with-two-factor-authentication-2fa/).  To see the full details about an organization, the authenticated user must be an organization owner.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to see the full details about an organization.  To see information about an organization&#x27;s GitHub plan, GitHub Apps need the &#x60;Organization plan&#x60; permission.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return OrganizationFull
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#get-an-organization">Get an organization Documentation</a>
     */
    public OrganizationFull orgsGet(String org) throws RestClientException {
        return orgsGetWithHttpInfo(org).getBody();
    }

    /**
     * Get an organization
     * Gets information about an organization.  When the value of &#x60;two_factor_requirement_enabled&#x60; is &#x60;true&#x60;, the organization requires all members, billing managers, outside collaborators, guest collaborators, repository collaborators, or everyone with access to any repository within the organization to enable [two-factor authentication](https://docs.github.com/articles/securing-your-account-with-two-factor-authentication-2fa/).  To see the full details about an organization, the authenticated user must be an organization owner.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to see the full details about an organization.  To see information about an organization&#x27;s GitHub plan, GitHub Apps need the &#x60;Organization plan&#x60; permission.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;OrganizationFull&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#get-an-organization">Get an organization Documentation</a>
     */
    public ResponseEntity<OrganizationFull> orgsGetWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGet");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrganizationFull> returnType = new ParameterizedTypeReference<OrganizationFull>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get cluster deployment records job status
     * Get the status and results of a previously created cluster deployment records job.
     * <p><b>200</b> - Job status retrieved successfully. 
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param cluster The cluster name. (required)
     * @param jobId The ID of the job. (required)
     * @return InlineResponse20022
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#get-cluster-deployment-records-job-status">Get cluster deployment records job status Documentation</a>
     */
    public InlineResponse20022 orgsGetClusterDeploymentRecordsJob(String org, String cluster, Integer jobId) throws RestClientException {
        return orgsGetClusterDeploymentRecordsJobWithHttpInfo(org, cluster, jobId).getBody();
    }

    /**
     * Get cluster deployment records job status
     * Get the status and results of a previously created cluster deployment records job.
     * <p><b>200</b> - Job status retrieved successfully. 
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param cluster The cluster name. (required)
     * @param jobId The ID of the job. (required)
     * @return ResponseEntity&lt;InlineResponse20022&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#get-cluster-deployment-records-job-status">Get cluster deployment records job status Documentation</a>
     */
    public ResponseEntity<InlineResponse20022> orgsGetClusterDeploymentRecordsJobWithHttpInfo(String org, String cluster, Integer jobId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetClusterDeploymentRecordsJob");
        }
        // verify the required parameter 'cluster' is set
        if (cluster == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'cluster' when calling orgsGetClusterDeploymentRecordsJob");
        }
        // verify the required parameter 'jobId' is set
        if (jobId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'jobId' when calling orgsGetClusterDeploymentRecordsJob");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("cluster", cluster);
        uriVariables.put("job_id", jobId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/artifacts/metadata/deployment-record/cluster/{cluster}/jobs/{job_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20022> returnType = new ParameterizedTypeReference<InlineResponse20022>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get immutable releases settings for an organization
     * Gets the immutable releases policy for repositories in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Immutable releases settings response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ImmutableReleasesOrganizationSettings
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#get-immutable-releases-settings-for-an-organization">Get immutable releases settings for an organization Documentation</a>
     */
    public ImmutableReleasesOrganizationSettings orgsGetImmutableReleasesSettings(String org) throws RestClientException {
        return orgsGetImmutableReleasesSettingsWithHttpInfo(org).getBody();
    }

    /**
     * Get immutable releases settings for an organization
     * Gets the immutable releases policy for repositories in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Immutable releases settings response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ImmutableReleasesOrganizationSettings&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#get-immutable-releases-settings-for-an-organization">Get immutable releases settings for an organization Documentation</a>
     */
    public ResponseEntity<ImmutableReleasesOrganizationSettings> orgsGetImmutableReleasesSettingsWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetImmutableReleasesSettings");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/settings/immutable-releases").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ImmutableReleasesOrganizationSettings> returnType = new ParameterizedTypeReference<ImmutableReleasesOrganizationSettings>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List selected repositories for immutable releases enforcement
     * List all of the repositories that have been selected for immutable releases enforcement in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return InlineResponse20019
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-selected-repositories-for-immutable-releases-enforcement">List selected repositories for immutable releases enforcement Documentation</a>
     */
    public InlineResponse20019 orgsGetImmutableReleasesSettingsRepositories(String org, Integer page, Integer perPage) throws RestClientException {
        return orgsGetImmutableReleasesSettingsRepositoriesWithHttpInfo(org, page, perPage).getBody();
    }

    /**
     * List selected repositories for immutable releases enforcement
     * List all of the repositories that have been selected for immutable releases enforcement in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;InlineResponse20019&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-selected-repositories-for-immutable-releases-enforcement">List selected repositories for immutable releases enforcement Documentation</a>
     */
    public ResponseEntity<InlineResponse20019> orgsGetImmutableReleasesSettingsRepositoriesWithHttpInfo(String org, Integer page, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetImmutableReleasesSettingsRepositories");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/settings/immutable-releases/repositories").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20019> returnType = new ParameterizedTypeReference<InlineResponse20019>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization membership for the authenticated user
     * If the authenticated user is an active or pending member of the organization, this endpoint will return the user&#x27;s membership. If the authenticated user is not affiliated with the organization, a &#x60;404&#x60; is returned. This endpoint will return a &#x60;403&#x60; if the request is made by a GitHub App that is blocked by the organization.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return OrgMembership
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#get-an-organization-membership-for-the-authenticated-user">Get an organization membership for the authenticated user Documentation</a>
     */
    public OrgMembership orgsGetMembershipForAuthenticatedUser(String org) throws RestClientException {
        return orgsGetMembershipForAuthenticatedUserWithHttpInfo(org).getBody();
    }

    /**
     * Get an organization membership for the authenticated user
     * If the authenticated user is an active or pending member of the organization, this endpoint will return the user&#x27;s membership. If the authenticated user is not affiliated with the organization, a &#x60;404&#x60; is returned. This endpoint will return a &#x60;403&#x60; if the request is made by a GitHub App that is blocked by the organization.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;OrgMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#get-an-organization-membership-for-the-authenticated-user">Get an organization membership for the authenticated user Documentation</a>
     */
    public ResponseEntity<OrgMembership> orgsGetMembershipForAuthenticatedUserWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetMembershipForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/user/memberships/orgs/{org}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrgMembership> returnType = new ParameterizedTypeReference<OrgMembership>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get organization membership for a user
     * In order to get a user&#x27;s membership with an organization, the authenticated user must be an organization member. The &#x60;state&#x60; parameter in the response can be used to identify the user&#x27;s membership status.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return OrgMembership
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#get-organization-membership-for-a-user">Get organization membership for a user Documentation</a>
     */
    public OrgMembership orgsGetMembershipForUser(String org, String username) throws RestClientException {
        return orgsGetMembershipForUserWithHttpInfo(org, username).getBody();
    }

    /**
     * Get organization membership for a user
     * In order to get a user&#x27;s membership with an organization, the authenticated user must be an organization member. The &#x60;state&#x60; parameter in the response can be used to identify the user&#x27;s membership status.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;OrgMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#get-organization-membership-for-a-user">Get organization membership for a user Documentation</a>
     */
    public ResponseEntity<OrgMembership> orgsGetMembershipForUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetMembershipForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsGetMembershipForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrgMembership> returnType = new ParameterizedTypeReference<OrgMembership>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization role
     * Gets an organization role that is available to this organization. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  To use this endpoint, the authenticated user must be one of:  - An administrator for the organization. - An organization member (or a member of a team) assigned a custom organization role that includes the **View organization roles** (&#x60;read_organization_custom_org_role&#x60;) permission. For more information, see \&quot;[Permissions for organization access](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/permissions-of-custom-organization-roles#permissions-for-organization-access).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param roleId The unique identifier of the role. (required)
     * @return OrganizationRole
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#get-an-organization-role">Get an organization role Documentation</a>
     */
    public OrganizationRole orgsGetOrgRole(String org, Integer roleId) throws RestClientException {
        return orgsGetOrgRoleWithHttpInfo(org, roleId).getBody();
    }

    /**
     * Get an organization role
     * Gets an organization role that is available to this organization. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  To use this endpoint, the authenticated user must be one of:  - An administrator for the organization. - An organization member (or a member of a team) assigned a custom organization role that includes the **View organization roles** (&#x60;read_organization_custom_org_role&#x60;) permission. For more information, see \&quot;[Permissions for organization access](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/permissions-of-custom-organization-roles#permissions-for-organization-access).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param roleId The unique identifier of the role. (required)
     * @return ResponseEntity&lt;OrganizationRole&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#get-an-organization-role">Get an organization role Documentation</a>
     */
    public ResponseEntity<OrganizationRole> orgsGetOrgRoleWithHttpInfo(String org, Integer roleId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetOrgRole");
        }
        // verify the required parameter 'roleId' is set
        if (roleId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'roleId' when calling orgsGetOrgRole");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("role_id", roleId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/{role_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrganizationRole> returnType = new ParameterizedTypeReference<OrganizationRole>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get organization ruleset history
     * Get the history of an organization ruleset.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param rulesetId The ID of the ruleset. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;RulesetVersion&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/rules#get-organization-ruleset-history">Get organization ruleset history Documentation</a>
     */
    public List<RulesetVersion> orgsGetOrgRulesetHistory(String org, Integer rulesetId, Integer perPage, Integer page) throws RestClientException {
        return orgsGetOrgRulesetHistoryWithHttpInfo(org, rulesetId, perPage, page).getBody();
    }

    /**
     * Get organization ruleset history
     * Get the history of an organization ruleset.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param rulesetId The ID of the ruleset. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;RulesetVersion&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/rules#get-organization-ruleset-history">Get organization ruleset history Documentation</a>
     */
    public ResponseEntity<List<RulesetVersion>> orgsGetOrgRulesetHistoryWithHttpInfo(String org, Integer rulesetId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetOrgRulesetHistory");
        }
        // verify the required parameter 'rulesetId' is set
        if (rulesetId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'rulesetId' when calling orgsGetOrgRulesetHistory");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("ruleset_id", rulesetId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/rulesets/{ruleset_id}/history").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<RulesetVersion>> returnType = new ParameterizedTypeReference<List<RulesetVersion>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get organization ruleset version
     * Get a version of an organization ruleset.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param rulesetId The ID of the ruleset. (required)
     * @param versionId The ID of the version (required)
     * @return RulesetVersionWithState
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/rules#get-organization-ruleset-version">Get organization ruleset version Documentation</a>
     */
    public RulesetVersionWithState orgsGetOrgRulesetVersion(String org, Integer rulesetId, Integer versionId) throws RestClientException {
        return orgsGetOrgRulesetVersionWithHttpInfo(org, rulesetId, versionId).getBody();
    }

    /**
     * Get organization ruleset version
     * Get a version of an organization ruleset.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param rulesetId The ID of the ruleset. (required)
     * @param versionId The ID of the version (required)
     * @return ResponseEntity&lt;RulesetVersionWithState&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/rules#get-organization-ruleset-version">Get organization ruleset version Documentation</a>
     */
    public ResponseEntity<RulesetVersionWithState> orgsGetOrgRulesetVersionWithHttpInfo(String org, Integer rulesetId, Integer versionId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetOrgRulesetVersion");
        }
        // verify the required parameter 'rulesetId' is set
        if (rulesetId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'rulesetId' when calling orgsGetOrgRulesetVersion");
        }
        // verify the required parameter 'versionId' is set
        if (versionId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'versionId' when calling orgsGetOrgRulesetVersion");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("ruleset_id", rulesetId);
        uriVariables.put("version_id", versionId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/rulesets/{ruleset_id}/history/{version_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<RulesetVersionWithState> returnType = new ParameterizedTypeReference<RulesetVersionWithState>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization webhook
     * Returns a webhook configured in an organization. To get only the webhook &#x60;config&#x60; properties, see \&quot;[Get a webhook configuration for an organization](/rest/orgs/webhooks#get-a-webhook-configuration-for-an-organization).  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @return OrgHook
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#get-an-organization-webhook">Get an organization webhook Documentation</a>
     */
    public OrgHook orgsGetWebhook(String org, Integer hookId) throws RestClientException {
        return orgsGetWebhookWithHttpInfo(org, hookId).getBody();
    }

    /**
     * Get an organization webhook
     * Returns a webhook configured in an organization. To get only the webhook &#x60;config&#x60; properties, see \&quot;[Get a webhook configuration for an organization](/rest/orgs/webhooks#get-a-webhook-configuration-for-an-organization).  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @return ResponseEntity&lt;OrgHook&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#get-an-organization-webhook">Get an organization webhook Documentation</a>
     */
    public ResponseEntity<OrgHook> orgsGetWebhookWithHttpInfo(String org, Integer hookId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetWebhook");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsGetWebhook");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrgHook> returnType = new ParameterizedTypeReference<OrgHook>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a webhook configuration for an organization
     * Returns the webhook configuration for an organization. To get more information about the webhook, including the &#x60;active&#x60; state and &#x60;events&#x60;, use \&quot;[Get an organization webhook ](/rest/orgs/webhooks#get-an-organization-webhook).\&quot;  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @return WebhookConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#get-a-webhook-configuration-for-an-organization">Get a webhook configuration for an organization Documentation</a>
     */
    public WebhookConfig orgsGetWebhookConfigForOrg(String org, Integer hookId) throws RestClientException {
        return orgsGetWebhookConfigForOrgWithHttpInfo(org, hookId).getBody();
    }

    /**
     * Get a webhook configuration for an organization
     * Returns the webhook configuration for an organization. To get more information about the webhook, including the &#x60;active&#x60; state and &#x60;events&#x60;, use \&quot;[Get an organization webhook ](/rest/orgs/webhooks#get-an-organization-webhook).\&quot;  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @return ResponseEntity&lt;WebhookConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#get-a-webhook-configuration-for-an-organization">Get a webhook configuration for an organization Documentation</a>
     */
    public ResponseEntity<WebhookConfig> orgsGetWebhookConfigForOrgWithHttpInfo(String org, Integer hookId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetWebhookConfigForOrg");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsGetWebhookConfigForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}/config").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<WebhookConfig> returnType = new ParameterizedTypeReference<WebhookConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a webhook delivery for an organization webhook
     * Returns a delivery for a webhook configured in an organization.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param deliveryId  (required)
     * @return HookDelivery
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#get-a-webhook-delivery-for-an-organization-webhook">Get a webhook delivery for an organization webhook Documentation</a>
     */
    public HookDelivery orgsGetWebhookDelivery(String org, Integer hookId, Integer deliveryId) throws RestClientException {
        return orgsGetWebhookDeliveryWithHttpInfo(org, hookId, deliveryId).getBody();
    }

    /**
     * Get a webhook delivery for an organization webhook
     * Returns a delivery for a webhook configured in an organization.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param deliveryId  (required)
     * @return ResponseEntity&lt;HookDelivery&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#get-a-webhook-delivery-for-an-organization-webhook">Get a webhook delivery for an organization webhook Documentation</a>
     */
    public ResponseEntity<HookDelivery> orgsGetWebhookDeliveryWithHttpInfo(String org, Integer hookId, Integer deliveryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsGetWebhookDelivery");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsGetWebhookDelivery");
        }
        // verify the required parameter 'deliveryId' is set
        if (deliveryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'deliveryId' when calling orgsGetWebhookDelivery");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        uriVariables.put("delivery_id", deliveryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}/deliveries/{delivery_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<HookDelivery> returnType = new ParameterizedTypeReference<HookDelivery>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organizations
     * Lists all organizations, in the order that they were created.  &gt; [!NOTE] &gt; Pagination is powered exclusively by the &#x60;since&#x60; parameter. Use the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers) to get the URL for the next page of organizations.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * @param since An organization ID. Only return organizations with an ID greater than this ID. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return List&lt;OrganizationSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-organizations">List organizations Documentation</a>
     */
    public List<OrganizationSimple> orgsList(Integer since, Integer perPage) throws RestClientException {
        return orgsListWithHttpInfo(since, perPage).getBody();
    }

    /**
     * List organizations
     * Lists all organizations, in the order that they were created.  &gt; [!NOTE] &gt; Pagination is powered exclusively by the &#x60;since&#x60; parameter. Use the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers) to get the URL for the next page of organizations.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * @param since An organization ID. Only return organizations with an ID greater than this ID. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;List&lt;OrganizationSimple&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-organizations">List organizations Documentation</a>
     */
    public ResponseEntity<List<OrganizationSimple>> orgsListWithHttpInfo(Integer since, Integer perPage) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/organizations").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "since", since));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<OrganizationSimple>> returnType = new ParameterizedTypeReference<List<OrganizationSimple>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List app installations for an organization
     * Lists all GitHub Apps in an organization. The installation count includes all GitHub Apps installed on repositories in the organization.  The authenticated user must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:read&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20029
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-app-installations-for-an-organization">List app installations for an organization Documentation</a>
     */
    public InlineResponse20029 orgsListAppInstallations(String org, Integer perPage, Integer page) throws RestClientException {
        return orgsListAppInstallationsWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List app installations for an organization
     * Lists all GitHub Apps in an organization. The installation count includes all GitHub Apps installed on repositories in the organization.  The authenticated user must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:read&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20029&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-app-installations-for-an-organization">List app installations for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20029> orgsListAppInstallationsWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListAppInstallations");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/installations").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20029> returnType = new ParameterizedTypeReference<InlineResponse20029>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List artifact deployment records
     * List deployment records for an artifact metadata associated with an organization.
     * <p><b>200</b> - Successful response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param subjectDigest The SHA256 digest of the artifact, in the form &#x60;sha256:HEX_DIGEST&#x60;. (required)
     * @return InlineResponse20024
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#list-artifact-deployment-records">List artifact deployment records Documentation</a>
     */
    public InlineResponse20024 orgsListArtifactDeploymentRecords(String org, String subjectDigest) throws RestClientException {
        return orgsListArtifactDeploymentRecordsWithHttpInfo(org, subjectDigest).getBody();
    }

    /**
     * List artifact deployment records
     * List deployment records for an artifact metadata associated with an organization.
     * <p><b>200</b> - Successful response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param subjectDigest The SHA256 digest of the artifact, in the form &#x60;sha256:HEX_DIGEST&#x60;. (required)
     * @return ResponseEntity&lt;InlineResponse20024&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#list-artifact-deployment-records">List artifact deployment records Documentation</a>
     */
    public ResponseEntity<InlineResponse20024> orgsListArtifactDeploymentRecordsWithHttpInfo(String org, String subjectDigest) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListArtifactDeploymentRecords");
        }
        // verify the required parameter 'subjectDigest' is set
        if (subjectDigest == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'subjectDigest' when calling orgsListArtifactDeploymentRecords");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("subject_digest", subjectDigest);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/artifacts/{subject_digest}/metadata/deployment-records").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20024> returnType = new ParameterizedTypeReference<InlineResponse20024>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List artifact storage records
     * List artifact storage records with a given subject digest for repositories owned by an organization.  Results are filtered by the authenticated user&#x27;s permissions; records for repositories the user cannot read are omitted. Fine-grained access tokens require the &#x60;artifact-metadata:read&#x60; permission.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param subjectDigest The parameter should be set to the attestation&#x27;s subject&#x27;s SHA256 digest, in the form &#x60;sha256:HEX_DIGEST&#x60;. (required)
     * @return InlineResponse20025
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#list-artifact-storage-records">List artifact storage records Documentation</a>
     */
    public InlineResponse20025 orgsListArtifactStorageRecords(String org, String subjectDigest) throws RestClientException {
        return orgsListArtifactStorageRecordsWithHttpInfo(org, subjectDigest).getBody();
    }

    /**
     * List artifact storage records
     * List artifact storage records with a given subject digest for repositories owned by an organization.  Results are filtered by the authenticated user&#x27;s permissions; records for repositories the user cannot read are omitted. Fine-grained access tokens require the &#x60;artifact-metadata:read&#x60; permission.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param subjectDigest The parameter should be set to the attestation&#x27;s subject&#x27;s SHA256 digest, in the form &#x60;sha256:HEX_DIGEST&#x60;. (required)
     * @return ResponseEntity&lt;InlineResponse20025&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#list-artifact-storage-records">List artifact storage records Documentation</a>
     */
    public ResponseEntity<InlineResponse20025> orgsListArtifactStorageRecordsWithHttpInfo(String org, String subjectDigest) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListArtifactStorageRecords");
        }
        // verify the required parameter 'subjectDigest' is set
        if (subjectDigest == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'subjectDigest' when calling orgsListArtifactStorageRecords");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("subject_digest", subjectDigest);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/artifacts/{subject_digest}/metadata/storage-records").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20025> returnType = new ParameterizedTypeReference<InlineResponse20025>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List attestation repositories
     * List repositories owned by the provided organization that have created at least one attested artifact. Results will be sorted in ascending order by repository ID.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param predicateType Optional filter for fetching attestations with a given predicate type. This option accepts &#x60;provenance&#x60;, &#x60;sbom&#x60;, &#x60;release&#x60;, or freeform text for custom predicate types. (optional)
     * @return List&lt;InlineResponse20027&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#list-attestation-repositories">List attestation repositories Documentation</a>
     */
    public List<InlineResponse20027> orgsListAttestationRepositories(String org, Integer perPage, String before, String after, String predicateType) throws RestClientException {
        return orgsListAttestationRepositoriesWithHttpInfo(org, perPage, before, after, predicateType).getBody();
    }

    /**
     * List attestation repositories
     * List repositories owned by the provided organization that have created at least one attested artifact. Results will be sorted in ascending order by repository ID.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param predicateType Optional filter for fetching attestations with a given predicate type. This option accepts &#x60;provenance&#x60;, &#x60;sbom&#x60;, &#x60;release&#x60;, or freeform text for custom predicate types. (optional)
     * @return ResponseEntity&lt;List&lt;InlineResponse20027&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#list-attestation-repositories">List attestation repositories Documentation</a>
     */
    public ResponseEntity<List<InlineResponse20027>> orgsListAttestationRepositoriesWithHttpInfo(String org, Integer perPage, String before, String after, String predicateType) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListAttestationRepositories");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/attestations/repositories").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "predicate_type", predicateType));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<InlineResponse20027>> returnType = new ParameterizedTypeReference<List<InlineResponse20027>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List attestations
     * List a collection of artifact attestations with a given subject digest that are associated with repositories owned by an organization.  The collection of attestations returned by this endpoint is filtered according to the authenticated user&#x27;s permissions; if the authenticated user cannot read a repository, the attestations associated with that repository will not be included in the response. In addition, when using a fine-grained access token the &#x60;attestations:read&#x60; permission is required.  **Please note:** in order to offer meaningful security benefits, an attestation&#x27;s signature and timestamps **must** be cryptographically verified, and the identity of the attestation signer **must** be validated. Attestations can be verified using the [GitHub CLI &#x60;attestation verify&#x60; command](https://cli.github.com/manual/gh_attestation_verify). For more information, see [our guide on how to use artifact attestations to establish a build&#x27;s provenance](https://docs.github.com/actions/security-guides/using-artifact-attestations-to-establish-provenance-for-builds).
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param subjectDigest The parameter should be set to the attestation&#x27;s subject&#x27;s SHA256 digest, in the form &#x60;sha256:HEX_DIGEST&#x60;. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param predicateType Optional filter for fetching attestations with a given predicate type. This option accepts &#x60;provenance&#x60;, &#x60;sbom&#x60;, &#x60;release&#x60;, or freeform text for custom predicate types. (optional)
     * @return InlineResponse20028
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#list-attestations">List attestations Documentation</a>
     */
    public InlineResponse20028 orgsListAttestations(String org, String subjectDigest, Integer perPage, String before, String after, String predicateType) throws RestClientException {
        return orgsListAttestationsWithHttpInfo(org, subjectDigest, perPage, before, after, predicateType).getBody();
    }

    /**
     * List attestations
     * List a collection of artifact attestations with a given subject digest that are associated with repositories owned by an organization.  The collection of attestations returned by this endpoint is filtered according to the authenticated user&#x27;s permissions; if the authenticated user cannot read a repository, the attestations associated with that repository will not be included in the response. In addition, when using a fine-grained access token the &#x60;attestations:read&#x60; permission is required.  **Please note:** in order to offer meaningful security benefits, an attestation&#x27;s signature and timestamps **must** be cryptographically verified, and the identity of the attestation signer **must** be validated. Attestations can be verified using the [GitHub CLI &#x60;attestation verify&#x60; command](https://cli.github.com/manual/gh_attestation_verify). For more information, see [our guide on how to use artifact attestations to establish a build&#x27;s provenance](https://docs.github.com/actions/security-guides/using-artifact-attestations-to-establish-provenance-for-builds).
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param subjectDigest The parameter should be set to the attestation&#x27;s subject&#x27;s SHA256 digest, in the form &#x60;sha256:HEX_DIGEST&#x60;. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param predicateType Optional filter for fetching attestations with a given predicate type. This option accepts &#x60;provenance&#x60;, &#x60;sbom&#x60;, &#x60;release&#x60;, or freeform text for custom predicate types. (optional)
     * @return ResponseEntity&lt;InlineResponse20028&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#list-attestations">List attestations Documentation</a>
     */
    public ResponseEntity<InlineResponse20028> orgsListAttestationsWithHttpInfo(String org, String subjectDigest, Integer perPage, String before, String after, String predicateType) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListAttestations");
        }
        // verify the required parameter 'subjectDigest' is set
        if (subjectDigest == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'subjectDigest' when calling orgsListAttestations");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("subject_digest", subjectDigest);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/attestations/{subject_digest}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "predicate_type", predicateType));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20028> returnType = new ParameterizedTypeReference<InlineResponse20028>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List attestations by bulk subject digests
     * List a collection of artifact attestations associated with any entry in a list of subject digests owned by an organization.  The collection of attestations returned by this endpoint is filtered according to the authenticated user&#x27;s permissions; if the authenticated user cannot read a repository, the attestations associated with that repository will not be included in the response. In addition, when using a fine-grained access token the &#x60;attestations:read&#x60; permission is required.  **Please note:** in order to offer meaningful security benefits, an attestation&#x27;s signature and timestamps **must** be cryptographically verified, and the identity of the attestation signer **must** be validated. Attestations can be verified using the [GitHub CLI &#x60;attestation verify&#x60; command](https://cli.github.com/manual/gh_attestation_verify). For more information, see [our guide on how to use artifact attestations to establish a build&#x27;s provenance](https://docs.github.com/actions/security-guides/using-artifact-attestations-to-establish-provenance-for-builds).
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return InlineResponse20026
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#list-attestations-by-bulk-subject-digests">List attestations by bulk subject digests Documentation</a>
     */
    public InlineResponse20026 orgsListAttestationsBulk(AttestationsBulklistBody body, String org, Integer perPage, String before, String after) throws RestClientException {
        return orgsListAttestationsBulkWithHttpInfo(body, org, perPage, before, after).getBody();
    }

    /**
     * List attestations by bulk subject digests
     * List a collection of artifact attestations associated with any entry in a list of subject digests owned by an organization.  The collection of attestations returned by this endpoint is filtered according to the authenticated user&#x27;s permissions; if the authenticated user cannot read a repository, the attestations associated with that repository will not be included in the response. In addition, when using a fine-grained access token the &#x60;attestations:read&#x60; permission is required.  **Please note:** in order to offer meaningful security benefits, an attestation&#x27;s signature and timestamps **must** be cryptographically verified, and the identity of the attestation signer **must** be validated. Attestations can be verified using the [GitHub CLI &#x60;attestation verify&#x60; command](https://cli.github.com/manual/gh_attestation_verify). For more information, see [our guide on how to use artifact attestations to establish a build&#x27;s provenance](https://docs.github.com/actions/security-guides/using-artifact-attestations-to-establish-provenance-for-builds).
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return ResponseEntity&lt;InlineResponse20026&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/attestations#list-attestations-by-bulk-subject-digests">List attestations by bulk subject digests Documentation</a>
     */
    public ResponseEntity<InlineResponse20026> orgsListAttestationsBulkWithHttpInfo(AttestationsBulklistBody body, String org, Integer perPage, String before, String after) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsListAttestationsBulk");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListAttestationsBulk");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/attestations/bulk-list").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = { 
            "application/json"
         };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20026> returnType = new ParameterizedTypeReference<InlineResponse20026>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List users blocked by an organization
     * List the users blocked by an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/blocking#list-users-blocked-by-an-organization">List users blocked by an organization Documentation</a>
     */
    public List<SimpleUser> orgsListBlockedUsers(String org, Integer perPage, Integer page) throws RestClientException {
        return orgsListBlockedUsersWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List users blocked by an organization
     * List the users blocked by an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/blocking#list-users-blocked-by-an-organization">List users blocked by an organization Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> orgsListBlockedUsersWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListBlockedUsers");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/blocks").buildAndExpand(uriVariables).toUriString();
        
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
     * List failed organization invitations
     * The return hash contains &#x60;failed_at&#x60; and &#x60;failed_reason&#x60; fields which represent the time at which the invitation failed and the reason for the failure.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;OrganizationInvitation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-failed-organization-invitations">List failed organization invitations Documentation</a>
     */
    public List<OrganizationInvitation> orgsListFailedInvitations(String org, Integer perPage, Integer page) throws RestClientException {
        return orgsListFailedInvitationsWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List failed organization invitations
     * The return hash contains &#x60;failed_at&#x60; and &#x60;failed_reason&#x60; fields which represent the time at which the invitation failed and the reason for the failure.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;OrganizationInvitation&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-failed-organization-invitations">List failed organization invitations Documentation</a>
     */
    public ResponseEntity<List<OrganizationInvitation>> orgsListFailedInvitationsWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListFailedInvitations");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/failed_invitations").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<OrganizationInvitation>> returnType = new ParameterizedTypeReference<List<OrganizationInvitation>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organizations for the authenticated user
     * List organizations for the authenticated user.  For OAuth app tokens and personal access tokens (classic), this endpoint only lists organizations that your authorization allows you to operate on in some way (e.g., you can list teams with &#x60;read:org&#x60; scope, you can publicize your organization membership with &#x60;user&#x60; scope, etc.). Therefore, this API requires at least &#x60;user&#x60; or &#x60;read:org&#x60; scope for OAuth app tokens and personal access tokens (classic). Requests with insufficient scope will receive a &#x60;403 Forbidden&#x60; response.  &gt; [!NOTE] &gt; Requests using a fine-grained access token will receive a &#x60;200 Success&#x60; response with an empty list.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;OrganizationSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-organizations-for-the-authenticated-user">List organizations for the authenticated user Documentation</a>
     */
    public List<OrganizationSimple> orgsListForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return orgsListForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List organizations for the authenticated user
     * List organizations for the authenticated user.  For OAuth app tokens and personal access tokens (classic), this endpoint only lists organizations that your authorization allows you to operate on in some way (e.g., you can list teams with &#x60;read:org&#x60; scope, you can publicize your organization membership with &#x60;user&#x60; scope, etc.). Therefore, this API requires at least &#x60;user&#x60; or &#x60;read:org&#x60; scope for OAuth app tokens and personal access tokens (classic). Requests with insufficient scope will receive a &#x60;403 Forbidden&#x60; response.  &gt; [!NOTE] &gt; Requests using a fine-grained access token will receive a &#x60;200 Success&#x60; response with an empty list.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;OrganizationSimple&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-organizations-for-the-authenticated-user">List organizations for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<OrganizationSimple>> orgsListForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/orgs").build().toUriString();
        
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

        ParameterizedTypeReference<List<OrganizationSimple>> returnType = new ParameterizedTypeReference<List<OrganizationSimple>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organizations for a user
     * List [public organization memberships](https://docs.github.com/articles/publicizing-or-concealing-organization-membership) for the specified user.  This method only lists _public_ memberships, regardless of authentication. If you need to fetch all of the organization memberships (public and private) for the authenticated user, use the [List organizations for the authenticated user](https://docs.github.com/rest/orgs/orgs#list-organizations-for-the-authenticated-user) API instead.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;OrganizationSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-organizations-for-a-user">List organizations for a user Documentation</a>
     */
    public List<OrganizationSimple> orgsListForUser(String username, Integer perPage, Integer page) throws RestClientException {
        return orgsListForUserWithHttpInfo(username, perPage, page).getBody();
    }

    /**
     * List organizations for a user
     * List [public organization memberships](https://docs.github.com/articles/publicizing-or-concealing-organization-membership) for the specified user.  This method only lists _public_ memberships, regardless of authentication. If you need to fetch all of the organization memberships (public and private) for the authenticated user, use the [List organizations for the authenticated user](https://docs.github.com/rest/orgs/orgs#list-organizations-for-the-authenticated-user) API instead.
     * <p><b>200</b> - Response
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;OrganizationSimple&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#list-organizations-for-a-user">List organizations for a user Documentation</a>
     */
    public ResponseEntity<List<OrganizationSimple>> orgsListForUserWithHttpInfo(String username, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsListForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/orgs").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<OrganizationSimple>> returnType = new ParameterizedTypeReference<List<OrganizationSimple>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organization invitation teams
     * List all teams associated with an invitation. In order to see invitations in an organization, the authenticated user must be an organization owner.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param invitationId The unique identifier of the invitation. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Team&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-organization-invitation-teams">List organization invitation teams Documentation</a>
     */
    public List<Team> orgsListInvitationTeams(String org, Integer invitationId, Integer perPage, Integer page) throws RestClientException {
        return orgsListInvitationTeamsWithHttpInfo(org, invitationId, perPage, page).getBody();
    }

    /**
     * List organization invitation teams
     * List all teams associated with an invitation. In order to see invitations in an organization, the authenticated user must be an organization owner.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param invitationId The unique identifier of the invitation. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Team&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-organization-invitation-teams">List organization invitation teams Documentation</a>
     */
    public ResponseEntity<List<Team>> orgsListInvitationTeamsWithHttpInfo(String org, Integer invitationId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListInvitationTeams");
        }
        // verify the required parameter 'invitationId' is set
        if (invitationId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'invitationId' when calling orgsListInvitationTeams");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("invitation_id", invitationId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/invitations/{invitation_id}/teams").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Team>> returnType = new ParameterizedTypeReference<List<Team>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue fields for an organization
     * Lists all issue fields for an organization. OAuth app tokens and personal access tokens (classic) need the read:org scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return List&lt;IssueField&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-fields#list-issue-fields-for-an-organization">List issue fields for an organization Documentation</a>
     */
    public List<IssueField> orgsListIssueFields(String org) throws RestClientException {
        return orgsListIssueFieldsWithHttpInfo(org).getBody();
    }

    /**
     * List issue fields for an organization
     * Lists all issue fields for an organization. OAuth app tokens and personal access tokens (classic) need the read:org scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;IssueField&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-fields#list-issue-fields-for-an-organization">List issue fields for an organization Documentation</a>
     */
    public ResponseEntity<List<IssueField>> orgsListIssueFieldsWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListIssueFields");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issue-fields").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<IssueField>> returnType = new ParameterizedTypeReference<List<IssueField>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List issue types for an organization
     * Lists all issue types for an organization. OAuth app tokens and personal access tokens (classic) need the read:org scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return List&lt;IssueType&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-types#list-issue-types-for-an-organization">List issue types for an organization Documentation</a>
     */
    public List<IssueType> orgsListIssueTypes(String org) throws RestClientException {
        return orgsListIssueTypesWithHttpInfo(org).getBody();
    }

    /**
     * List issue types for an organization
     * Lists all issue types for an organization. OAuth app tokens and personal access tokens (classic) need the read:org scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;IssueType&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-types#list-issue-types-for-an-organization">List issue types for an organization Documentation</a>
     */
    public ResponseEntity<List<IssueType>> orgsListIssueTypesWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListIssueTypes");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issue-types").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<IssueType>> returnType = new ParameterizedTypeReference<List<IssueType>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organization members
     * List all users who are members of an organization. If the authenticated user is also a member of this organization then both concealed and public members will be returned.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param filter Filter members returned in the list. &#x60;2fa_disabled&#x60; means that only members without [two-factor authentication](https://github.com/blog/1614-two-factor-authentication) enabled will be returned. &#x60;2fa_insecure&#x60; means that only members with [insecure 2FA methods](https://docs.github.com/organizations/keeping-your-organization-secure/managing-two-factor-authentication-for-your-organization/requiring-two-factor-authentication-in-your-organization#requiring-secure-methods-of-two-factor-authentication-in-your-organization) will be returned. These options are only available for organization owners. (optional, default to all)
     * @param role Filter members returned by their role. (optional, default to all)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-organization-members">List organization members Documentation</a>
     */
    public List<SimpleUser> orgsListMembers(String org, String filter, String role, Integer perPage, Integer page) throws RestClientException {
        return orgsListMembersWithHttpInfo(org, filter, role, perPage, page).getBody();
    }

    /**
     * List organization members
     * List all users who are members of an organization. If the authenticated user is also a member of this organization then both concealed and public members will be returned.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param filter Filter members returned in the list. &#x60;2fa_disabled&#x60; means that only members without [two-factor authentication](https://github.com/blog/1614-two-factor-authentication) enabled will be returned. &#x60;2fa_insecure&#x60; means that only members with [insecure 2FA methods](https://docs.github.com/organizations/keeping-your-organization-secure/managing-two-factor-authentication-for-your-organization/requiring-two-factor-authentication-in-your-organization#requiring-secure-methods-of-two-factor-authentication-in-your-organization) will be returned. These options are only available for organization owners. (optional, default to all)
     * @param role Filter members returned by their role. (optional, default to all)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-organization-members">List organization members Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> orgsListMembersWithHttpInfo(String org, String filter, String role, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListMembers");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/members").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "filter", filter));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "role", role));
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
     * List organization memberships for the authenticated user
     * Lists all of the authenticated user&#x27;s organization memberships.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param state Indicates the state of the memberships to return. If not specified, the API returns both active and pending memberships. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;OrgMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-organization-memberships-for-the-authenticated-user">List organization memberships for the authenticated user Documentation</a>
     */
    public List<OrgMembership> orgsListMembershipsForAuthenticatedUser(String state, Integer perPage, Integer page) throws RestClientException {
        return orgsListMembershipsForAuthenticatedUserWithHttpInfo(state, perPage, page).getBody();
    }

    /**
     * List organization memberships for the authenticated user
     * Lists all of the authenticated user&#x27;s organization memberships.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param state Indicates the state of the memberships to return. If not specified, the API returns both active and pending memberships. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;OrgMembership&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-organization-memberships-for-the-authenticated-user">List organization memberships for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<OrgMembership>> orgsListMembershipsForAuthenticatedUserWithHttpInfo(String state, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/memberships/orgs").build().toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "state", state));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<OrgMembership>> returnType = new ParameterizedTypeReference<List<OrgMembership>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List teams that are assigned to an organization role
     * Lists the teams that are assigned to an organization role. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  To use this endpoint, you must be an administrator for the organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response - List of assigned teams
     * <p><b>404</b> - Response if the organization or role does not exist.
     * <p><b>422</b> - Response if the organization roles feature is not enabled or validation failed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param roleId The unique identifier of the role. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;TeamRoleAssignment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#list-teams-that-are-assigned-to-an-organization-role">List teams that are assigned to an organization role Documentation</a>
     */
    public List<TeamRoleAssignment> orgsListOrgRoleTeams(String org, Integer roleId, Integer perPage, Integer page) throws RestClientException {
        return orgsListOrgRoleTeamsWithHttpInfo(org, roleId, perPage, page).getBody();
    }

    /**
     * List teams that are assigned to an organization role
     * Lists the teams that are assigned to an organization role. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  To use this endpoint, you must be an administrator for the organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response - List of assigned teams
     * <p><b>404</b> - Response if the organization or role does not exist.
     * <p><b>422</b> - Response if the organization roles feature is not enabled or validation failed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param roleId The unique identifier of the role. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;TeamRoleAssignment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#list-teams-that-are-assigned-to-an-organization-role">List teams that are assigned to an organization role Documentation</a>
     */
    public ResponseEntity<List<TeamRoleAssignment>> orgsListOrgRoleTeamsWithHttpInfo(String org, Integer roleId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListOrgRoleTeams");
        }
        // verify the required parameter 'roleId' is set
        if (roleId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'roleId' when calling orgsListOrgRoleTeams");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("role_id", roleId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/{role_id}/teams").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<TeamRoleAssignment>> returnType = new ParameterizedTypeReference<List<TeamRoleAssignment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List users that are assigned to an organization role
     * Lists organization members that are assigned to an organization role. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  To use this endpoint, you must be an administrator for the organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response - List of assigned users
     * <p><b>404</b> - Response if the organization or role does not exist.
     * <p><b>422</b> - Response if the organization roles feature is not enabled or validation failed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param roleId The unique identifier of the role. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;UserRoleAssignment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#list-users-that-are-assigned-to-an-organization-role">List users that are assigned to an organization role Documentation</a>
     */
    public List<UserRoleAssignment> orgsListOrgRoleUsers(String org, Integer roleId, Integer perPage, Integer page) throws RestClientException {
        return orgsListOrgRoleUsersWithHttpInfo(org, roleId, perPage, page).getBody();
    }

    /**
     * List users that are assigned to an organization role
     * Lists organization members that are assigned to an organization role. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  To use this endpoint, you must be an administrator for the organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response - List of assigned users
     * <p><b>404</b> - Response if the organization or role does not exist.
     * <p><b>422</b> - Response if the organization roles feature is not enabled or validation failed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param roleId The unique identifier of the role. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;UserRoleAssignment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#list-users-that-are-assigned-to-an-organization-role">List users that are assigned to an organization role Documentation</a>
     */
    public ResponseEntity<List<UserRoleAssignment>> orgsListOrgRoleUsersWithHttpInfo(String org, Integer roleId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListOrgRoleUsers");
        }
        // verify the required parameter 'roleId' is set
        if (roleId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'roleId' when calling orgsListOrgRoleUsers");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("role_id", roleId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/{role_id}/users").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<UserRoleAssignment>> returnType = new ParameterizedTypeReference<List<UserRoleAssignment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get all organization roles for an organization
     * Lists the organization roles available in this organization. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  To use this endpoint, the authenticated user must be one of:  - An administrator for the organization. - An organization member (or a member of a team) assigned a custom organization role that includes the **View organization roles** (&#x60;read_organization_custom_org_role&#x60;) permission. For more information, see \&quot;[Permissions for organization access](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/permissions-of-custom-organization-roles#permissions-for-organization-access).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response - list of organization roles
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse20030
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#get-all-organization-roles-for-an-organization">Get all organization roles for an organization Documentation</a>
     */
    public InlineResponse20030 orgsListOrgRoles(String org) throws RestClientException {
        return orgsListOrgRolesWithHttpInfo(org).getBody();
    }

    /**
     * Get all organization roles for an organization
     * Lists the organization roles available in this organization. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  To use this endpoint, the authenticated user must be one of:  - An administrator for the organization. - An organization member (or a member of a team) assigned a custom organization role that includes the **View organization roles** (&#x60;read_organization_custom_org_role&#x60;) permission. For more information, see \&quot;[Permissions for organization access](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/permissions-of-custom-organization-roles#permissions-for-organization-access).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response - list of organization roles
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse20030&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#get-all-organization-roles-for-an-organization">Get all organization roles for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20030> orgsListOrgRolesWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListOrgRoles");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20030> returnType = new ParameterizedTypeReference<InlineResponse20030>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List outside collaborators for an organization
     * List all users who are outside collaborators of an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param filter Filter the list of outside collaborators. &#x60;2fa_disabled&#x60; means that only outside collaborators without [two-factor authentication](https://github.com/blog/1614-two-factor-authentication) enabled will be returned. &#x60;2fa_insecure&#x60; means that only outside collaborators with [insecure 2FA methods](https://docs.github.com/organizations/keeping-your-organization-secure/managing-two-factor-authentication-for-your-organization/requiring-two-factor-authentication-in-your-organization#requiring-secure-methods-of-two-factor-authentication-in-your-organization) will be returned. (optional, default to all)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/outside-collaborators#list-outside-collaborators-for-an-organization">List outside collaborators for an organization Documentation</a>
     */
    public List<SimpleUser> orgsListOutsideCollaborators(String org, String filter, Integer perPage, Integer page) throws RestClientException {
        return orgsListOutsideCollaboratorsWithHttpInfo(org, filter, perPage, page).getBody();
    }

    /**
     * List outside collaborators for an organization
     * List all users who are outside collaborators of an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param filter Filter the list of outside collaborators. &#x60;2fa_disabled&#x60; means that only outside collaborators without [two-factor authentication](https://github.com/blog/1614-two-factor-authentication) enabled will be returned. &#x60;2fa_insecure&#x60; means that only outside collaborators with [insecure 2FA methods](https://docs.github.com/organizations/keeping-your-organization-secure/managing-two-factor-authentication-for-your-organization/requiring-two-factor-authentication-in-your-organization#requiring-secure-methods-of-two-factor-authentication-in-your-organization) will be returned. (optional, default to all)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/outside-collaborators#list-outside-collaborators-for-an-organization">List outside collaborators for an organization Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> orgsListOutsideCollaboratorsWithHttpInfo(String org, String filter, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListOutsideCollaborators");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/outside_collaborators").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "filter", filter));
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
     * List repositories a fine-grained personal access token has access to
     * Lists the repositories a fine-grained personal access token has access to.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param patId Unique identifier of the fine-grained personal access token. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;MinimalRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#list-repositories-a-fine-grained-personal-access-token-has-access-to">List repositories a fine-grained personal access token has access to Documentation</a>
     */
    public List<MinimalRepository> orgsListPatGrantRepositories(String org, Integer patId, Integer perPage, Integer page) throws RestClientException {
        return orgsListPatGrantRepositoriesWithHttpInfo(org, patId, perPage, page).getBody();
    }

    /**
     * List repositories a fine-grained personal access token has access to
     * Lists the repositories a fine-grained personal access token has access to.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param patId Unique identifier of the fine-grained personal access token. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;MinimalRepository&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#list-repositories-a-fine-grained-personal-access-token-has-access-to">List repositories a fine-grained personal access token has access to Documentation</a>
     */
    public ResponseEntity<List<MinimalRepository>> orgsListPatGrantRepositoriesWithHttpInfo(String org, Integer patId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListPatGrantRepositories");
        }
        // verify the required parameter 'patId' is set
        if (patId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'patId' when calling orgsListPatGrantRepositories");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("pat_id", patId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/personal-access-tokens/{pat_id}/repositories").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<MinimalRepository>> returnType = new ParameterizedTypeReference<List<MinimalRepository>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repositories requested to be accessed by a fine-grained personal access token
     * Lists the repositories a fine-grained personal access token request is requesting access to.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param patRequestId Unique identifier of the request for access via fine-grained personal access token. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;MinimalRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#list-repositories-requested-to-be-accessed-by-a-fine-grained-personal-access-token">List repositories requested to be accessed by a fine-grained personal access token Documentation</a>
     */
    public List<MinimalRepository> orgsListPatGrantRequestRepositories(String org, Integer patRequestId, Integer perPage, Integer page) throws RestClientException {
        return orgsListPatGrantRequestRepositoriesWithHttpInfo(org, patRequestId, perPage, page).getBody();
    }

    /**
     * List repositories requested to be accessed by a fine-grained personal access token
     * Lists the repositories a fine-grained personal access token request is requesting access to.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param patRequestId Unique identifier of the request for access via fine-grained personal access token. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;MinimalRepository&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#list-repositories-requested-to-be-accessed-by-a-fine-grained-personal-access-token">List repositories requested to be accessed by a fine-grained personal access token Documentation</a>
     */
    public ResponseEntity<List<MinimalRepository>> orgsListPatGrantRequestRepositoriesWithHttpInfo(String org, Integer patRequestId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListPatGrantRequestRepositories");
        }
        // verify the required parameter 'patRequestId' is set
        if (patRequestId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'patRequestId' when calling orgsListPatGrantRequestRepositories");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("pat_request_id", patRequestId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/personal-access-token-requests/{pat_request_id}/repositories").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<MinimalRepository>> returnType = new ParameterizedTypeReference<List<MinimalRepository>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List requests to access organization resources with fine-grained personal access tokens
     * Lists requests from organization members to access organization resources with a fine-grained personal access token.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param sort The property by which to sort the results. (optional, default to created_at)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param owner A list of owner usernames to use to filter the results. (optional)
     * @param repository The name of the repository to use to filter the results. (optional)
     * @param permission The permission to use to filter the results. (optional)
     * @param lastUsedBefore Only show fine-grained personal access tokens used before the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param lastUsedAfter Only show fine-grained personal access tokens used after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param tokenId The ID of the token (optional)
     * @return List&lt;OrganizationProgrammaticAccessGrantRequest&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#list-requests-to-access-organization-resources-with-fine-grained-personal-access-tokens">List requests to access organization resources with fine-grained personal access tokens Documentation</a>
     */
    public List<OrganizationProgrammaticAccessGrantRequest> orgsListPatGrantRequests(String org, Integer perPage, Integer page, String sort, String direction, List<String> owner, String repository, String permission, Date lastUsedBefore, Date lastUsedAfter, List<String> tokenId) throws RestClientException {
        return orgsListPatGrantRequestsWithHttpInfo(org, perPage, page, sort, direction, owner, repository, permission, lastUsedBefore, lastUsedAfter, tokenId).getBody();
    }

    /**
     * List requests to access organization resources with fine-grained personal access tokens
     * Lists requests from organization members to access organization resources with a fine-grained personal access token.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param sort The property by which to sort the results. (optional, default to created_at)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param owner A list of owner usernames to use to filter the results. (optional)
     * @param repository The name of the repository to use to filter the results. (optional)
     * @param permission The permission to use to filter the results. (optional)
     * @param lastUsedBefore Only show fine-grained personal access tokens used before the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param lastUsedAfter Only show fine-grained personal access tokens used after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param tokenId The ID of the token (optional)
     * @return ResponseEntity&lt;List&lt;OrganizationProgrammaticAccessGrantRequest&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#list-requests-to-access-organization-resources-with-fine-grained-personal-access-tokens">List requests to access organization resources with fine-grained personal access tokens Documentation</a>
     */
    public ResponseEntity<List<OrganizationProgrammaticAccessGrantRequest>> orgsListPatGrantRequestsWithHttpInfo(String org, Integer perPage, Integer page, String sort, String direction, List<String> owner, String repository, String permission, Date lastUsedBefore, Date lastUsedAfter, List<String> tokenId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListPatGrantRequests");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/personal-access-token-requests").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase()), "owner", owner));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "repository", repository));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "permission", permission));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "last_used_before", lastUsedBefore));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "last_used_after", lastUsedAfter));
        queryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase()), "token_id", tokenId));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<OrganizationProgrammaticAccessGrantRequest>> returnType = new ParameterizedTypeReference<List<OrganizationProgrammaticAccessGrantRequest>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List fine-grained personal access tokens with access to organization resources
     * Lists approved fine-grained personal access tokens owned by organization members that can access organization resources.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param sort The property by which to sort the results. (optional, default to created_at)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param owner A list of owner usernames to use to filter the results. (optional)
     * @param repository The name of the repository to use to filter the results. (optional)
     * @param permission The permission to use to filter the results. (optional)
     * @param lastUsedBefore Only show fine-grained personal access tokens used before the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param lastUsedAfter Only show fine-grained personal access tokens used after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param tokenId The ID of the token (optional)
     * @return List&lt;OrganizationProgrammaticAccessGrant&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#list-fine-grained-personal-access-tokens-with-access-to-organization-resources">List fine-grained personal access tokens with access to organization resources Documentation</a>
     */
    public List<OrganizationProgrammaticAccessGrant> orgsListPatGrants(String org, Integer perPage, Integer page, String sort, String direction, List<String> owner, String repository, String permission, Date lastUsedBefore, Date lastUsedAfter, List<String> tokenId) throws RestClientException {
        return orgsListPatGrantsWithHttpInfo(org, perPage, page, sort, direction, owner, repository, permission, lastUsedBefore, lastUsedAfter, tokenId).getBody();
    }

    /**
     * List fine-grained personal access tokens with access to organization resources
     * Lists approved fine-grained personal access tokens owned by organization members that can access organization resources.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param sort The property by which to sort the results. (optional, default to created_at)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @param owner A list of owner usernames to use to filter the results. (optional)
     * @param repository The name of the repository to use to filter the results. (optional)
     * @param permission The permission to use to filter the results. (optional)
     * @param lastUsedBefore Only show fine-grained personal access tokens used before the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param lastUsedAfter Only show fine-grained personal access tokens used after the given time. This is a timestamp in [ISO 8601](https://en.wikipedia.org/wiki/ISO_8601) format: &#x60;YYYY-MM-DDTHH:MM:SSZ&#x60;. (optional)
     * @param tokenId The ID of the token (optional)
     * @return ResponseEntity&lt;List&lt;OrganizationProgrammaticAccessGrant&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#list-fine-grained-personal-access-tokens-with-access-to-organization-resources">List fine-grained personal access tokens with access to organization resources Documentation</a>
     */
    public ResponseEntity<List<OrganizationProgrammaticAccessGrant>> orgsListPatGrantsWithHttpInfo(String org, Integer perPage, Integer page, String sort, String direction, List<String> owner, String repository, String permission, Date lastUsedBefore, Date lastUsedAfter, List<String> tokenId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListPatGrants");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/personal-access-tokens").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));
        queryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase()), "owner", owner));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "repository", repository));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "permission", permission));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "last_used_before", lastUsedBefore));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "last_used_after", lastUsedAfter));
        queryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase()), "token_id", tokenId));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<OrganizationProgrammaticAccessGrant>> returnType = new ParameterizedTypeReference<List<OrganizationProgrammaticAccessGrant>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List pending organization invitations
     * The return hash contains a &#x60;role&#x60; field which refers to the Organization Invitation role and will be one of the following values: &#x60;direct_member&#x60;, &#x60;admin&#x60;, &#x60;billing_manager&#x60;, or &#x60;hiring_manager&#x60;. If the invitee is not a GitHub member, the &#x60;login&#x60; field in the return hash will be &#x60;null&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param role Filter invitations by their member role. (optional, default to all)
     * @param invitationSource Filter invitations by their invitation source. (optional, default to all)
     * @return List&lt;OrganizationInvitation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-pending-organization-invitations">List pending organization invitations Documentation</a>
     */
    public List<OrganizationInvitation> orgsListPendingInvitations(String org, Integer perPage, Integer page, String role, String invitationSource) throws RestClientException {
        return orgsListPendingInvitationsWithHttpInfo(org, perPage, page, role, invitationSource).getBody();
    }

    /**
     * List pending organization invitations
     * The return hash contains a &#x60;role&#x60; field which refers to the Organization Invitation role and will be one of the following values: &#x60;direct_member&#x60;, &#x60;admin&#x60;, &#x60;billing_manager&#x60;, or &#x60;hiring_manager&#x60;. If the invitee is not a GitHub member, the &#x60;login&#x60; field in the return hash will be &#x60;null&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param role Filter invitations by their member role. (optional, default to all)
     * @param invitationSource Filter invitations by their invitation source. (optional, default to all)
     * @return ResponseEntity&lt;List&lt;OrganizationInvitation&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-pending-organization-invitations">List pending organization invitations Documentation</a>
     */
    public ResponseEntity<List<OrganizationInvitation>> orgsListPendingInvitationsWithHttpInfo(String org, Integer perPage, Integer page, String role, String invitationSource) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListPendingInvitations");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/invitations").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "role", role));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "invitation_source", invitationSource));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<OrganizationInvitation>> returnType = new ParameterizedTypeReference<List<OrganizationInvitation>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List public organization members
     * Members of an organization can choose to have their membership publicized or not.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;SimpleUser&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-public-organization-members">List public organization members Documentation</a>
     */
    public List<SimpleUser> orgsListPublicMembers(String org, Integer perPage, Integer page) throws RestClientException {
        return orgsListPublicMembersWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List public organization members
     * Members of an organization can choose to have their membership publicized or not.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;SimpleUser&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#list-public-organization-members">List public organization members Documentation</a>
     */
    public ResponseEntity<List<SimpleUser>> orgsListPublicMembersWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListPublicMembers");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/public_members").buildAndExpand(uriVariables).toUriString();
        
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
     * List security manager teams
     * &gt; [!WARNING] &gt; **Closing down notice:** This operation is closing down and will be removed starting January 1, 2026. Please use the \&quot;[Organization Roles](https://docs.github.com/rest/orgs/organization-roles)\&quot; endpoints instead.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return List&lt;TeamSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/security-managers#list-security-manager-teams">List security manager teams Documentation</a>
     */
    @Deprecated
    public List<TeamSimple> orgsListSecurityManagerTeams(String org) throws RestClientException {
        return orgsListSecurityManagerTeamsWithHttpInfo(org).getBody();
    }

    /**
     * List security manager teams
     * &gt; [!WARNING] &gt; **Closing down notice:** This operation is closing down and will be removed starting January 1, 2026. Please use the \&quot;[Organization Roles](https://docs.github.com/rest/orgs/organization-roles)\&quot; endpoints instead.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;TeamSimple&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/security-managers#list-security-manager-teams">List security manager teams Documentation</a>
     */
    @Deprecated
    public ResponseEntity<List<TeamSimple>> orgsListSecurityManagerTeamsWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListSecurityManagerTeams");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/security-managers").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<TeamSimple>> returnType = new ParameterizedTypeReference<List<TeamSimple>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List deliveries for an organization webhook
     * Returns a list of webhook deliveries for a webhook configured in an organization.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param cursor Used for pagination: the starting delivery from which the page of deliveries is fetched. Refer to the &#x60;link&#x60; header for the next and previous page cursors. (optional)
     * @param status Returns webhook deliveries filtered by delivery outcome classification based on &#x60;status_code&#x60; range. A &#x60;status&#x60; of &#x60;success&#x60; returns deliveries with a &#x60;status_code&#x60; in the 200-399 range (inclusive). A &#x60;status&#x60; of &#x60;failure&#x60; returns deliveries with a &#x60;status_code&#x60; in the 400-599 range (inclusive). (optional)
     * @return List&lt;HookDeliveryItem&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#list-deliveries-for-an-organization-webhook">List deliveries for an organization webhook Documentation</a>
     */
    public List<HookDeliveryItem> orgsListWebhookDeliveries(String org, Integer hookId, Integer perPage, String cursor, String status) throws RestClientException {
        return orgsListWebhookDeliveriesWithHttpInfo(org, hookId, perPage, cursor, status).getBody();
    }

    /**
     * List deliveries for an organization webhook
     * Returns a list of webhook deliveries for a webhook configured in an organization.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param cursor Used for pagination: the starting delivery from which the page of deliveries is fetched. Refer to the &#x60;link&#x60; header for the next and previous page cursors. (optional)
     * @param status Returns webhook deliveries filtered by delivery outcome classification based on &#x60;status_code&#x60; range. A &#x60;status&#x60; of &#x60;success&#x60; returns deliveries with a &#x60;status_code&#x60; in the 200-399 range (inclusive). A &#x60;status&#x60; of &#x60;failure&#x60; returns deliveries with a &#x60;status_code&#x60; in the 400-599 range (inclusive). (optional)
     * @return ResponseEntity&lt;List&lt;HookDeliveryItem&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#list-deliveries-for-an-organization-webhook">List deliveries for an organization webhook Documentation</a>
     */
    public ResponseEntity<List<HookDeliveryItem>> orgsListWebhookDeliveriesWithHttpInfo(String org, Integer hookId, Integer perPage, String cursor, String status) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListWebhookDeliveries");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsListWebhookDeliveries");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}/deliveries").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "status", status));

        final String[] accepts = { 
            "application/json", "application/scim+json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<HookDeliveryItem>> returnType = new ParameterizedTypeReference<List<HookDeliveryItem>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organization webhooks
     * List webhooks for an organization.  The authenticated user must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;OrgHook&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#list-organization-webhooks">List organization webhooks Documentation</a>
     */
    public List<OrgHook> orgsListWebhooks(String org, Integer perPage, Integer page) throws RestClientException {
        return orgsListWebhooksWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List organization webhooks
     * List webhooks for an organization.  The authenticated user must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;OrgHook&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#list-organization-webhooks">List organization webhooks Documentation</a>
     */
    public ResponseEntity<List<OrgHook>> orgsListWebhooksWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsListWebhooks");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<OrgHook>> returnType = new ParameterizedTypeReference<List<OrgHook>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Ping an organization webhook
     * This will trigger a [ping event](https://docs.github.com/webhooks/#ping-event) to be sent to the hook.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#ping-an-organization-webhook">Ping an organization webhook Documentation</a>
     */
    public void orgsPingWebhook(String org, Integer hookId) throws RestClientException {
        orgsPingWebhookWithHttpInfo(org, hookId);
    }

    /**
     * Ping an organization webhook
     * This will trigger a [ping event](https://docs.github.com/webhooks/#ping-event) to be sent to the hook.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#ping-an-organization-webhook">Ping an organization webhook Documentation</a>
     */
    public ResponseEntity<Void> orgsPingWebhookWithHttpInfo(String org, Integer hookId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsPingWebhook");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsPingWebhook");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}/pings").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Redeliver a delivery for an organization webhook
     * Redeliver a delivery for a webhook configured in an organization.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>202</b> - Accepted
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param deliveryId  (required)
     * @return Object
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#redeliver-a-delivery-for-an-organization-webhook">Redeliver a delivery for an organization webhook Documentation</a>
     */
    public Object orgsRedeliverWebhookDelivery(String org, Integer hookId, Integer deliveryId) throws RestClientException {
        return orgsRedeliverWebhookDeliveryWithHttpInfo(org, hookId, deliveryId).getBody();
    }

    /**
     * Redeliver a delivery for an organization webhook
     * Redeliver a delivery for a webhook configured in an organization.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>202</b> - Accepted
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param deliveryId  (required)
     * @return ResponseEntity&lt;Object&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#redeliver-a-delivery-for-an-organization-webhook">Redeliver a delivery for an organization webhook Documentation</a>
     */
    public ResponseEntity<Object> orgsRedeliverWebhookDeliveryWithHttpInfo(String org, Integer hookId, Integer deliveryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRedeliverWebhookDelivery");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsRedeliverWebhookDelivery");
        }
        // verify the required parameter 'deliveryId' is set
        if (deliveryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'deliveryId' when calling orgsRedeliverWebhookDelivery");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        uriVariables.put("delivery_id", deliveryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}/deliveries/{delivery_id}/attempts").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Object> returnType = new ParameterizedTypeReference<Object>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove an organization member
     * Removing a user from this list will remove them from all teams and they will no longer have any access to the organization&#x27;s repositories.  &gt; [!NOTE] &gt; If a user has both direct membership in the organization as well as indirect membership via an enterprise team, only their direct membership will be removed. Their indirect membership via an enterprise team remains until the user is removed from the enterprise team.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#remove-an-organization-member">Remove an organization member Documentation</a>
     */
    public void orgsRemoveMember(String org, String username) throws RestClientException {
        orgsRemoveMemberWithHttpInfo(org, username);
    }

    /**
     * Remove an organization member
     * Removing a user from this list will remove them from all teams and they will no longer have any access to the organization&#x27;s repositories.  &gt; [!NOTE] &gt; If a user has both direct membership in the organization as well as indirect membership via an enterprise team, only their direct membership will be removed. Their indirect membership via an enterprise team remains until the user is removed from the enterprise team.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#remove-an-organization-member">Remove an organization member Documentation</a>
     */
    public ResponseEntity<Void> orgsRemoveMemberWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRemoveMember");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsRemoveMember");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/members/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove organization membership for a user
     * In order to remove a user&#x27;s membership with an organization, the authenticated user must be an organization owner.  If the specified user is an active member of the organization, this will remove them from the organization. If the specified user has been invited to the organization, this will cancel their invitation. The specified user will receive an email notification in both cases.  &gt; [!NOTE] &gt; If a user has both direct membership in the organization as well as indirect membership via an enterprise team, only their direct membership will be removed. Their indirect membership via an enterprise team remains until the user is removed from the enterprise team.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#remove-organization-membership-for-a-user">Remove organization membership for a user Documentation</a>
     */
    public void orgsRemoveMembershipForUser(String org, String username) throws RestClientException {
        orgsRemoveMembershipForUserWithHttpInfo(org, username);
    }

    /**
     * Remove organization membership for a user
     * In order to remove a user&#x27;s membership with an organization, the authenticated user must be an organization owner.  If the specified user is an active member of the organization, this will remove them from the organization. If the specified user has been invited to the organization, this will cancel their invitation. The specified user will receive an email notification in both cases.  &gt; [!NOTE] &gt; If a user has both direct membership in the organization as well as indirect membership via an enterprise team, only their direct membership will be removed. Their indirect membership via an enterprise team remains until the user is removed from the enterprise team.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#remove-organization-membership-for-a-user">Remove organization membership for a user Documentation</a>
     */
    public ResponseEntity<Void> orgsRemoveMembershipForUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRemoveMembershipForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsRemoveMembershipForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove outside collaborator from an organization
     * Removing a user from this list will remove them from all the organization&#x27;s repositories.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Unprocessable Entity if user is a member of the organization
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/outside-collaborators#remove-outside-collaborator-from-an-organization">Remove outside collaborator from an organization Documentation</a>
     */
    public void orgsRemoveOutsideCollaborator(String org, String username) throws RestClientException {
        orgsRemoveOutsideCollaboratorWithHttpInfo(org, username);
    }

    /**
     * Remove outside collaborator from an organization
     * Removing a user from this list will remove them from all the organization&#x27;s repositories.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Unprocessable Entity if user is a member of the organization
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/outside-collaborators#remove-outside-collaborator-from-an-organization">Remove outside collaborator from an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsRemoveOutsideCollaboratorWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRemoveOutsideCollaborator");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsRemoveOutsideCollaborator");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/outside_collaborators/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove public organization membership for the authenticated user
     * Removes the public membership for the authenticated user from the specified organization, unless public visibility is enforced by default.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#remove-public-organization-membership-for-the-authenticated-user">Remove public organization membership for the authenticated user Documentation</a>
     */
    public void orgsRemovePublicMembershipForAuthenticatedUser(String org, String username) throws RestClientException {
        orgsRemovePublicMembershipForAuthenticatedUserWithHttpInfo(org, username);
    }

    /**
     * Remove public organization membership for the authenticated user
     * Removes the public membership for the authenticated user from the specified organization, unless public visibility is enforced by default.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#remove-public-organization-membership-for-the-authenticated-user">Remove public organization membership for the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> orgsRemovePublicMembershipForAuthenticatedUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRemovePublicMembershipForAuthenticatedUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsRemovePublicMembershipForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/public_members/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove a security manager team
     * &gt; [!WARNING] &gt; **Closing down notice:** This operation is closing down and will be removed starting January 1, 2026. Please use the \&quot;[Organization Roles](https://docs.github.com/rest/orgs/organization-roles)\&quot; endpoints instead.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/security-managers#remove-a-security-manager-team">Remove a security manager team Documentation</a>
     */
    @Deprecated
    public void orgsRemoveSecurityManagerTeam(String org, String teamSlug) throws RestClientException {
        orgsRemoveSecurityManagerTeamWithHttpInfo(org, teamSlug);
    }

    /**
     * Remove a security manager team
     * &gt; [!WARNING] &gt; **Closing down notice:** This operation is closing down and will be removed starting January 1, 2026. Please use the \&quot;[Organization Roles](https://docs.github.com/rest/orgs/organization-roles)\&quot; endpoints instead.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/security-managers#remove-a-security-manager-team">Remove a security manager team Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> orgsRemoveSecurityManagerTeamWithHttpInfo(String org, String teamSlug) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRemoveSecurityManagerTeam");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling orgsRemoveSecurityManagerTeam");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/security-managers/teams/{team_slug}").buildAndExpand(uriVariables).toUriString();
        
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
     * Review a request to access organization resources with a fine-grained personal access token
     * Approves or denies a pending request to access organization resources via a fine-grained personal access token.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>204</b> - A header with no content is returned.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param patRequestId Unique identifier of the request for access via fine-grained personal access token. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#review-a-request-to-access-organization-resources-with-a-fine-grained-personal-access-token">Review a request to access organization resources with a fine-grained personal access token Documentation</a>
     */
    public void orgsReviewPatGrantRequest(PersonalaccesstokenrequestsPatRequestIdBody body, String org, Integer patRequestId) throws RestClientException {
        orgsReviewPatGrantRequestWithHttpInfo(body, org, patRequestId);
    }

    /**
     * Review a request to access organization resources with a fine-grained personal access token
     * Approves or denies a pending request to access organization resources via a fine-grained personal access token.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>204</b> - A header with no content is returned.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param patRequestId Unique identifier of the request for access via fine-grained personal access token. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#review-a-request-to-access-organization-resources-with-a-fine-grained-personal-access-token">Review a request to access organization resources with a fine-grained personal access token Documentation</a>
     */
    public ResponseEntity<Void> orgsReviewPatGrantRequestWithHttpInfo(PersonalaccesstokenrequestsPatRequestIdBody body, String org, Integer patRequestId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsReviewPatGrantRequest");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsReviewPatGrantRequest");
        }
        // verify the required parameter 'patRequestId' is set
        if (patRequestId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'patRequestId' when calling orgsReviewPatGrantRequest");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("pat_request_id", patRequestId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/personal-access-token-requests/{pat_request_id}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Review requests to access organization resources with fine-grained personal access tokens
     * Approves or denies multiple pending requests to access organization resources via a fine-grained personal access token.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>202</b> - Accepted
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return Object
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#review-requests-to-access-organization-resources-with-fine-grained-personal-access-tokens">Review requests to access organization resources with fine-grained personal access tokens Documentation</a>
     */
    public Object orgsReviewPatGrantRequestsInBulk(OrgPersonalaccesstokenrequestsBody body, String org) throws RestClientException {
        return orgsReviewPatGrantRequestsInBulkWithHttpInfo(body, org).getBody();
    }

    /**
     * Review requests to access organization resources with fine-grained personal access tokens
     * Approves or denies multiple pending requests to access organization resources via a fine-grained personal access token.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>202</b> - Accepted
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Object&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#review-requests-to-access-organization-resources-with-fine-grained-personal-access-tokens">Review requests to access organization resources with fine-grained personal access tokens Documentation</a>
     */
    public ResponseEntity<Object> orgsReviewPatGrantRequestsInBulkWithHttpInfo(OrgPersonalaccesstokenrequestsBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsReviewPatGrantRequestsInBulk");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsReviewPatGrantRequestsInBulk");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/personal-access-token-requests").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Object> returnType = new ParameterizedTypeReference<Object>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove all organization roles for a team
     * Removes all assigned organization roles from a team. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#remove-all-organization-roles-for-a-team">Remove all organization roles for a team Documentation</a>
     */
    public void orgsRevokeAllOrgRolesTeam(String org, String teamSlug) throws RestClientException {
        orgsRevokeAllOrgRolesTeamWithHttpInfo(org, teamSlug);
    }

    /**
     * Remove all organization roles for a team
     * Removes all assigned organization roles from a team. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#remove-all-organization-roles-for-a-team">Remove all organization roles for a team Documentation</a>
     */
    public ResponseEntity<Void> orgsRevokeAllOrgRolesTeamWithHttpInfo(String org, String teamSlug) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRevokeAllOrgRolesTeam");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling orgsRevokeAllOrgRolesTeam");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/teams/{team_slug}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove all organization roles for a user
     * Revokes all assigned organization roles from a user. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#remove-all-organization-roles-for-a-user">Remove all organization roles for a user Documentation</a>
     */
    public void orgsRevokeAllOrgRolesUser(String org, String username) throws RestClientException {
        orgsRevokeAllOrgRolesUserWithHttpInfo(org, username);
    }

    /**
     * Remove all organization roles for a user
     * Revokes all assigned organization roles from a user. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#remove-all-organization-roles-for-a-user">Remove all organization roles for a user Documentation</a>
     */
    public ResponseEntity<Void> orgsRevokeAllOrgRolesUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRevokeAllOrgRolesUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsRevokeAllOrgRolesUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/users/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove an organization role from a team
     * Removes an organization role from a team. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param roleId The unique identifier of the role. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#remove-an-organization-role-from-a-team">Remove an organization role from a team Documentation</a>
     */
    public void orgsRevokeOrgRoleTeam(String org, String teamSlug, Integer roleId) throws RestClientException {
        orgsRevokeOrgRoleTeamWithHttpInfo(org, teamSlug, roleId);
    }

    /**
     * Remove an organization role from a team
     * Removes an organization role from a team. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param roleId The unique identifier of the role. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#remove-an-organization-role-from-a-team">Remove an organization role from a team Documentation</a>
     */
    public ResponseEntity<Void> orgsRevokeOrgRoleTeamWithHttpInfo(String org, String teamSlug, Integer roleId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRevokeOrgRoleTeam");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling orgsRevokeOrgRoleTeam");
        }
        // verify the required parameter 'roleId' is set
        if (roleId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'roleId' when calling orgsRevokeOrgRoleTeam");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        uriVariables.put("role_id", roleId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/teams/{team_slug}/{role_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove an organization role from a user
     * Remove an organization role from a user. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param roleId The unique identifier of the role. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#remove-an-organization-role-from-a-user">Remove an organization role from a user Documentation</a>
     */
    public void orgsRevokeOrgRoleUser(String org, String username, Integer roleId) throws RestClientException {
        orgsRevokeOrgRoleUserWithHttpInfo(org, username, roleId);
    }

    /**
     * Remove an organization role from a user
     * Remove an organization role from a user. For more information on organization roles, see \&quot;[Using organization roles](https://docs.github.com/organizations/managing-peoples-access-to-your-organization-with-roles/using-organization-roles).\&quot;  The authenticated user must be an administrator for the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param roleId The unique identifier of the role. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/organization-roles#remove-an-organization-role-from-a-user">Remove an organization role from a user Documentation</a>
     */
    public ResponseEntity<Void> orgsRevokeOrgRoleUserWithHttpInfo(String org, String username, Integer roleId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsRevokeOrgRoleUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsRevokeOrgRoleUser");
        }
        // verify the required parameter 'roleId' is set
        if (roleId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'roleId' when calling orgsRevokeOrgRoleUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        uriVariables.put("role_id", roleId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/organization-roles/users/{username}/{role_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Set cluster deployment records
     * Set deployment records for a given cluster. If proposed records in the &#x27;deployments&#x27; field have identical &#x27;cluster&#x27;, &#x27;logical_environment&#x27;, &#x27;physical_environment&#x27;, and &#x27;deployment_name&#x27; values as existing records, the existing records will be updated. If no existing records match, new records will be created. Note: Artifacts are uniquely identified by the combination of their repository and digest fields. If two entries in the deployments array resolve to the same repository and have identical digest fields but differing name and version fields, the endpoint will use the artifact name and version from the record processed first, since a single artifact (identified by repository and digest) can only have one name and version.
     * <p><b>200</b> - Deployment records created or updated successfully. 
     * <p><b>207</b> - This response format is only returned when &#x60;partial_success&#x60; is set to true in the request body. Successfully processed deployments are included in the &#x60;deployment_records&#x60; field. Records that could not be processed and were skipped because of unresolvable repositories, missing actor permissions, or lack of a matching attestation are included in the &#x60;errors&#x60; field. 
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param cluster The cluster name. (required)
     * @return InlineResponse20021
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#set-cluster-deployment-records">Set cluster deployment records Documentation</a>
     */
    public InlineResponse20021 orgsSetClusterDeploymentRecords(ClusterClusterBody body, String org, String cluster) throws RestClientException {
        return orgsSetClusterDeploymentRecordsWithHttpInfo(body, org, cluster).getBody();
    }

    /**
     * Set cluster deployment records
     * Set deployment records for a given cluster. If proposed records in the &#x27;deployments&#x27; field have identical &#x27;cluster&#x27;, &#x27;logical_environment&#x27;, &#x27;physical_environment&#x27;, and &#x27;deployment_name&#x27; values as existing records, the existing records will be updated. If no existing records match, new records will be created. Note: Artifacts are uniquely identified by the combination of their repository and digest fields. If two entries in the deployments array resolve to the same repository and have identical digest fields but differing name and version fields, the endpoint will use the artifact name and version from the record processed first, since a single artifact (identified by repository and digest) can only have one name and version.
     * <p><b>200</b> - Deployment records created or updated successfully. 
     * <p><b>207</b> - This response format is only returned when &#x60;partial_success&#x60; is set to true in the request body. Successfully processed deployments are included in the &#x60;deployment_records&#x60; field. Records that could not be processed and were skipped because of unresolvable repositories, missing actor permissions, or lack of a matching attestation are included in the &#x60;errors&#x60; field. 
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param cluster The cluster name. (required)
     * @return ResponseEntity&lt;InlineResponse20021&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/artifact-metadata#set-cluster-deployment-records">Set cluster deployment records Documentation</a>
     */
    public ResponseEntity<InlineResponse20021> orgsSetClusterDeploymentRecordsWithHttpInfo(ClusterClusterBody body, String org, String cluster) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsSetClusterDeploymentRecords");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsSetClusterDeploymentRecords");
        }
        // verify the required parameter 'cluster' is set
        if (cluster == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'cluster' when calling orgsSetClusterDeploymentRecords");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("cluster", cluster);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/artifacts/metadata/deployment-record/cluster/{cluster}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20021> returnType = new ParameterizedTypeReference<InlineResponse20021>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set immutable releases settings for an organization
     * Sets the immutable releases policy for repositories in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#set-immutable-releases-settings-for-an-organization">Set immutable releases settings for an organization Documentation</a>
     */
    public void orgsSetImmutableReleasesSettings(SettingsImmutablereleasesBody body, String org) throws RestClientException {
        orgsSetImmutableReleasesSettingsWithHttpInfo(body, org);
    }

    /**
     * Set immutable releases settings for an organization
     * Sets the immutable releases policy for repositories in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#set-immutable-releases-settings-for-an-organization">Set immutable releases settings for an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsSetImmutableReleasesSettingsWithHttpInfo(SettingsImmutablereleasesBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsSetImmutableReleasesSettings");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsSetImmutableReleasesSettings");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/settings/immutable-releases").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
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
     * Set selected repositories for immutable releases enforcement
     * Replaces all repositories that have been selected for immutable releases enforcement in an organization. To use this endpoint, the organization immutable releases policy for &#x60;enforced_repositories&#x60; must be configured to &#x60;selected&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#set-selected-repositories-for-immutable-releases-enforcement">Set selected repositories for immutable releases enforcement Documentation</a>
     */
    public void orgsSetImmutableReleasesSettingsRepositories(ImmutablereleasesRepositoriesBody body, String org) throws RestClientException {
        orgsSetImmutableReleasesSettingsRepositoriesWithHttpInfo(body, org);
    }

    /**
     * Set selected repositories for immutable releases enforcement
     * Replaces all repositories that have been selected for immutable releases enforcement in an organization. To use this endpoint, the organization immutable releases policy for &#x60;enforced_repositories&#x60; must be configured to &#x60;selected&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#set-selected-repositories-for-immutable-releases-enforcement">Set selected repositories for immutable releases enforcement Documentation</a>
     */
    public ResponseEntity<Void> orgsSetImmutableReleasesSettingsRepositoriesWithHttpInfo(ImmutablereleasesRepositoriesBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsSetImmutableReleasesSettingsRepositories");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsSetImmutableReleasesSettingsRepositories");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/settings/immutable-releases/repositories").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();

        final String[] accepts = {  };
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
     * Set organization membership for a user
     * Only authenticated organization owners can add a member to the organization or update the member&#x27;s role.  *   If the authenticated user is _adding_ a member to the organization, the invited user will receive an email inviting them to the organization. The user&#x27;s [membership status](https://docs.github.com/rest/orgs/members#get-organization-membership-for-a-user) will be &#x60;pending&#x60; until they accept the invitation.      *   Authenticated users can _update_ a user&#x27;s membership by passing the &#x60;role&#x60; parameter. If the authenticated user changes a member&#x27;s role to &#x60;admin&#x60;, the affected user will receive an email notifying them that they&#x27;ve been made an organization owner. If the authenticated user changes an owner&#x27;s role to &#x60;member&#x60;, no email will be sent.  **Rate limits**  To prevent abuse, organization owners are limited to creating 50 organization invitations for an organization within a 24 hour period. If the organization is more than one month old or on a paid plan, the limit is 500 invitations per 24 hour period.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param body  (optional)
     * @return OrgMembership
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#set-organization-membership-for-a-user">Set organization membership for a user Documentation</a>
     */
    public OrgMembership orgsSetMembershipForUser(String org, String username, MembershipsUsernameBody body) throws RestClientException {
        return orgsSetMembershipForUserWithHttpInfo(org, username, body).getBody();
    }

    /**
     * Set organization membership for a user
     * Only authenticated organization owners can add a member to the organization or update the member&#x27;s role.  *   If the authenticated user is _adding_ a member to the organization, the invited user will receive an email inviting them to the organization. The user&#x27;s [membership status](https://docs.github.com/rest/orgs/members#get-organization-membership-for-a-user) will be &#x60;pending&#x60; until they accept the invitation.      *   Authenticated users can _update_ a user&#x27;s membership by passing the &#x60;role&#x60; parameter. If the authenticated user changes a member&#x27;s role to &#x60;admin&#x60;, the affected user will receive an email notifying them that they&#x27;ve been made an organization owner. If the authenticated user changes an owner&#x27;s role to &#x60;member&#x60;, no email will be sent.  **Rate limits**  To prevent abuse, organization owners are limited to creating 50 organization invitations for an organization within a 24 hour period. If the organization is more than one month old or on a paid plan, the limit is 500 invitations per 24 hour period.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;OrgMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#set-organization-membership-for-a-user">Set organization membership for a user Documentation</a>
     */
    public ResponseEntity<OrgMembership> orgsSetMembershipForUserWithHttpInfo(String org, String username, MembershipsUsernameBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsSetMembershipForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsSetMembershipForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrgMembership> returnType = new ParameterizedTypeReference<OrgMembership>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set public organization membership for the authenticated user
     * The user can publicize their own membership. (A user cannot publicize the membership for another user.)  Note that you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#set-public-organization-membership-for-the-authenticated-user">Set public organization membership for the authenticated user Documentation</a>
     */
    public void orgsSetPublicMembershipForAuthenticatedUser(String org, String username) throws RestClientException {
        orgsSetPublicMembershipForAuthenticatedUserWithHttpInfo(org, username);
    }

    /**
     * Set public organization membership for the authenticated user
     * The user can publicize their own membership. (A user cannot publicize the membership for another user.)  Note that you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#set-public-organization-membership-for-the-authenticated-user">Set public organization membership for the authenticated user Documentation</a>
     */
    public ResponseEntity<Void> orgsSetPublicMembershipForAuthenticatedUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsSetPublicMembershipForAuthenticatedUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsSetPublicMembershipForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/public_members/{username}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Unblock a user from an organization
     * Unblocks the given user on behalf of the specified organization.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/blocking#unblock-a-user-from-an-organization">Unblock a user from an organization Documentation</a>
     */
    public void orgsUnblockUser(String org, String username) throws RestClientException {
        orgsUnblockUserWithHttpInfo(org, username);
    }

    /**
     * Unblock a user from an organization
     * Unblocks the given user on behalf of the specified organization.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/blocking#unblock-a-user-from-an-organization">Unblock a user from an organization Documentation</a>
     */
    public ResponseEntity<Void> orgsUnblockUserWithHttpInfo(String org, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUnblockUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling orgsUnblockUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/blocks/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Update an organization
     * &gt; [!WARNING] &gt; **Closing down notice:** GitHub will replace and discontinue &#x60;members_allowed_repository_creation_type&#x60; in favor of more granular permissions. The new input parameters are &#x60;members_can_create_public_repositories&#x60;, &#x60;members_can_create_private_repositories&#x60; for all organizations and &#x60;members_can_create_internal_repositories&#x60; for organizations associated with an enterprise account using GitHub Enterprise Cloud or GitHub Enterprise Server 2.20+. For more information, see the [blog post](https://developer.github.com/changes/2019-12-03-internal-visibility-changes).  &gt; [!WARNING] &gt; **Closing down notice:** Code security product enablement for new repositories through the organization API is closing down. Please use [code security configurations](https://docs.github.com/rest/code-security/configurations#set-a-code-security-configuration-as-a-default-for-an-organization) to set defaults instead. For more information on setting a default security configuration, see the [changelog](https://github.blog/changelog/2024-07-09-sunsetting-security-settings-defaults-parameters-in-the-organizations-rest-api/).  Updates the organization&#x27;s profile and member privileges.  The authenticated user must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed
     * <p><b>409</b> - Conflict
     * @param org The organization name. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return OrganizationFull
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#update-an-organization">Update an organization Documentation</a>
     */
    public OrganizationFull orgsUpdate(String org, OrgsOrgBody body) throws RestClientException {
        return orgsUpdateWithHttpInfo(org, body).getBody();
    }

    /**
     * Update an organization
     * &gt; [!WARNING] &gt; **Closing down notice:** GitHub will replace and discontinue &#x60;members_allowed_repository_creation_type&#x60; in favor of more granular permissions. The new input parameters are &#x60;members_can_create_public_repositories&#x60;, &#x60;members_can_create_private_repositories&#x60; for all organizations and &#x60;members_can_create_internal_repositories&#x60; for organizations associated with an enterprise account using GitHub Enterprise Cloud or GitHub Enterprise Server 2.20+. For more information, see the [blog post](https://developer.github.com/changes/2019-12-03-internal-visibility-changes).  &gt; [!WARNING] &gt; **Closing down notice:** Code security product enablement for new repositories through the organization API is closing down. Please use [code security configurations](https://docs.github.com/rest/code-security/configurations#set-a-code-security-configuration-as-a-default-for-an-organization) to set defaults instead. For more information on setting a default security configuration, see the [changelog](https://github.blog/changelog/2024-07-09-sunsetting-security-settings-defaults-parameters-in-the-organizations-rest-api/).  Updates the organization&#x27;s profile and member privileges.  The authenticated user must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed
     * <p><b>409</b> - Conflict
     * @param org The organization name. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;OrganizationFull&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/orgs#update-an-organization">Update an organization Documentation</a>
     */
    public ResponseEntity<OrganizationFull> orgsUpdateWithHttpInfo(String org, OrgsOrgBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUpdate");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrganizationFull> returnType = new ParameterizedTypeReference<OrganizationFull>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update issue field for an organization
     * Updates an issue field for an organization.  You can find out more about issue fields in [Managing issue fields in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/using-issues/managing-issue-fields-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @return IssueField
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-fields#update-issue-field-for-an-organization">Update issue field for an organization Documentation</a>
     */
    public IssueField orgsUpdateIssueField(OrganizationUpdateIssueField body, String org, Integer issueFieldId) throws RestClientException {
        return orgsUpdateIssueFieldWithHttpInfo(body, org, issueFieldId).getBody();
    }

    /**
     * Update issue field for an organization
     * Updates an issue field for an organization.  You can find out more about issue fields in [Managing issue fields in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/using-issues/managing-issue-fields-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param issueFieldId The unique identifier of the issue field. (required)
     * @return ResponseEntity&lt;IssueField&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-fields#update-issue-field-for-an-organization">Update issue field for an organization Documentation</a>
     */
    public ResponseEntity<IssueField> orgsUpdateIssueFieldWithHttpInfo(OrganizationUpdateIssueField body, String org, Integer issueFieldId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsUpdateIssueField");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUpdateIssueField");
        }
        // verify the required parameter 'issueFieldId' is set
        if (issueFieldId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueFieldId' when calling orgsUpdateIssueField");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("issue_field_id", issueFieldId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issue-fields/{issue_field_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueField> returnType = new ParameterizedTypeReference<IssueField>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update issue type for an organization
     * Updates an issue type for an organization.  You can find out more about issue types in [Managing issue types in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/configuring-issues/managing-issue-types-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param issueTypeId The unique identifier of the issue type. (required)
     * @return IssueType
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-types#update-issue-type-for-an-organization">Update issue type for an organization Documentation</a>
     */
    public IssueType orgsUpdateIssueType(IssueTypeRequest body, String org, Integer issueTypeId) throws RestClientException {
        return orgsUpdateIssueTypeWithHttpInfo(body, org, issueTypeId).getBody();
    }

    /**
     * Update issue type for an organization
     * Updates an issue type for an organization.  You can find out more about issue types in [Managing issue types in an organization](https://docs.github.com/issues/tracking-your-work-with-issues/configuring-issues/managing-issue-types-in-an-organization).  To use this endpoint, the authenticated user must be an administrator for the organization. OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param issueTypeId The unique identifier of the issue type. (required)
     * @return ResponseEntity&lt;IssueType&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/issue-types#update-issue-type-for-an-organization">Update issue type for an organization Documentation</a>
     */
    public ResponseEntity<IssueType> orgsUpdateIssueTypeWithHttpInfo(IssueTypeRequest body, String org, Integer issueTypeId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsUpdateIssueType");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUpdateIssueType");
        }
        // verify the required parameter 'issueTypeId' is set
        if (issueTypeId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'issueTypeId' when calling orgsUpdateIssueType");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("issue_type_id", issueTypeId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/issue-types/{issue_type_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<IssueType> returnType = new ParameterizedTypeReference<IssueType>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update an organization membership for the authenticated user
     * Converts the authenticated user to an active member of the organization, if that user has a pending invitation from the organization.
     * <p><b>200</b> - The user&#x27;s organization invitation was accepted synchronously.
     * <p><b>202</b> - The acceptance of the user&#x27;s organization invitation is being processed asynchronously.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return OrgMembership
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#update-an-organization-membership-for-the-authenticated-user">Update an organization membership for the authenticated user Documentation</a>
     */
    public OrgMembership orgsUpdateMembershipForAuthenticatedUser(OrgsOrgBody1 body, String org) throws RestClientException {
        return orgsUpdateMembershipForAuthenticatedUserWithHttpInfo(body, org).getBody();
    }

    /**
     * Update an organization membership for the authenticated user
     * Converts the authenticated user to an active member of the organization, if that user has a pending invitation from the organization.
     * <p><b>200</b> - The user&#x27;s organization invitation was accepted synchronously.
     * <p><b>202</b> - The acceptance of the user&#x27;s organization invitation is being processed asynchronously.
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;OrgMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/members#update-an-organization-membership-for-the-authenticated-user">Update an organization membership for the authenticated user Documentation</a>
     */
    public ResponseEntity<OrgMembership> orgsUpdateMembershipForAuthenticatedUserWithHttpInfo(OrgsOrgBody1 body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsUpdateMembershipForAuthenticatedUser");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUpdateMembershipForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/user/memberships/orgs/{org}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrgMembership> returnType = new ParameterizedTypeReference<OrgMembership>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update the access a fine-grained personal access token has to organization resources
     * Updates the access an organization member has to organization resources via a fine-grained personal access token. Limited to revoking the token&#x27;s existing access. Limited to revoking a token&#x27;s existing access.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>404</b> - Resource not found
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param patId The unique identifier of the fine-grained personal access token. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#update-the-access-a-fine-grained-personal-access-token-has-to-organization-resources">Update the access a fine-grained personal access token has to organization resources Documentation</a>
     */
    public void orgsUpdatePatAccess(PersonalaccesstokensPatIdBody body, String org, Integer patId) throws RestClientException {
        orgsUpdatePatAccessWithHttpInfo(body, org, patId);
    }

    /**
     * Update the access a fine-grained personal access token has to organization resources
     * Updates the access an organization member has to organization resources via a fine-grained personal access token. Limited to revoking the token&#x27;s existing access. Limited to revoking a token&#x27;s existing access.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>404</b> - Resource not found
     * <p><b>204</b> - A header with no content is returned.
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param patId The unique identifier of the fine-grained personal access token. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#update-the-access-a-fine-grained-personal-access-token-has-to-organization-resources">Update the access a fine-grained personal access token has to organization resources Documentation</a>
     */
    public ResponseEntity<Void> orgsUpdatePatAccessWithHttpInfo(PersonalaccesstokensPatIdBody body, String org, Integer patId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsUpdatePatAccess");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUpdatePatAccess");
        }
        // verify the required parameter 'patId' is set
        if (patId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'patId' when calling orgsUpdatePatAccess");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("pat_id", patId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/personal-access-tokens/{pat_id}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update the access to organization resources via fine-grained personal access tokens
     * Updates the access organization members have to organization resources via fine-grained personal access tokens. Limited to revoking a token&#x27;s existing access.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>404</b> - Resource not found
     * <p><b>202</b> - Accepted
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return Object
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#update-the-access-to-organization-resources-via-fine-grained-personal-access-tokens">Update the access to organization resources via fine-grained personal access tokens Documentation</a>
     */
    public Object orgsUpdatePatAccesses(OrgPersonalaccesstokensBody body, String org) throws RestClientException {
        return orgsUpdatePatAccessesWithHttpInfo(body, org).getBody();
    }

    /**
     * Update the access to organization resources via fine-grained personal access tokens
     * Updates the access organization members have to organization resources via fine-grained personal access tokens. Limited to revoking a token&#x27;s existing access.  Only GitHub Apps can use this endpoint.
     * <p><b>500</b> - Internal Error
     * <p><b>404</b> - Resource not found
     * <p><b>202</b> - Accepted
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Object&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/personal-access-tokens#update-the-access-to-organization-resources-via-fine-grained-personal-access-tokens">Update the access to organization resources via fine-grained personal access tokens Documentation</a>
     */
    public ResponseEntity<Object> orgsUpdatePatAccessesWithHttpInfo(OrgPersonalaccesstokensBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling orgsUpdatePatAccesses");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUpdatePatAccesses");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/personal-access-tokens").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Object> returnType = new ParameterizedTypeReference<Object>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update an organization webhook
     * Updates a webhook configured in an organization. When you update a webhook, the &#x60;secret&#x60; will be overwritten. If you previously had a &#x60;secret&#x60; set, you must provide the same &#x60;secret&#x60; or set a new &#x60;secret&#x60; or the secret will be removed. If you are only updating individual webhook &#x60;config&#x60; properties, use \&quot;[Update a webhook configuration for an organization](/rest/orgs/webhooks#update-a-webhook-configuration-for-an-organization)\&quot;.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param body  (optional)
     * @return OrgHook
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#update-an-organization-webhook">Update an organization webhook Documentation</a>
     */
    public OrgHook orgsUpdateWebhook(String org, Integer hookId, HooksHookIdBody body) throws RestClientException {
        return orgsUpdateWebhookWithHttpInfo(org, hookId, body).getBody();
    }

    /**
     * Update an organization webhook
     * Updates a webhook configured in an organization. When you update a webhook, the &#x60;secret&#x60; will be overwritten. If you previously had a &#x60;secret&#x60; set, you must provide the same &#x60;secret&#x60; or set a new &#x60;secret&#x60; or the secret will be removed. If you are only updating individual webhook &#x60;config&#x60; properties, use \&quot;[Update a webhook configuration for an organization](/rest/orgs/webhooks#update-a-webhook-configuration-for-an-organization)\&quot;.  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;OrgHook&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#update-an-organization-webhook">Update an organization webhook Documentation</a>
     */
    public ResponseEntity<OrgHook> orgsUpdateWebhookWithHttpInfo(String org, Integer hookId, HooksHookIdBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUpdateWebhook");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsUpdateWebhook");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrgHook> returnType = new ParameterizedTypeReference<OrgHook>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a webhook configuration for an organization
     * Updates the webhook configuration for an organization. To update more information about the webhook, including the &#x60;active&#x60; state and &#x60;events&#x60;, use \&quot;[Update an organization webhook ](/rest/orgs/webhooks#update-an-organization-webhook).\&quot;  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param body  (optional)
     * @return WebhookConfig
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#update-a-webhook-configuration-for-an-organization">Update a webhook configuration for an organization Documentation</a>
     */
    public WebhookConfig orgsUpdateWebhookConfigForOrg(String org, Integer hookId, HookIdConfigBody body) throws RestClientException {
        return orgsUpdateWebhookConfigForOrgWithHttpInfo(org, hookId, body).getBody();
    }

    /**
     * Update a webhook configuration for an organization
     * Updates the webhook configuration for an organization. To update more information about the webhook, including the &#x60;active&#x60; state and &#x60;events&#x60;, use \&quot;[Update an organization webhook ](/rest/orgs/webhooks#update-an-organization-webhook).\&quot;  You must be an organization owner to use this endpoint.  OAuth app tokens and personal access tokens (classic) need &#x60;admin:org_hook&#x60; scope. OAuth apps cannot list, view, or edit webhooks that they did not create and users cannot list, view, or edit webhooks that were created by OAuth apps.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hookId The unique identifier of the hook. You can find this value in the &#x60;X-GitHub-Hook-ID&#x60; header of a webhook delivery. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;WebhookConfig&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/orgs/webhooks#update-a-webhook-configuration-for-an-organization">Update a webhook configuration for an organization Documentation</a>
     */
    public ResponseEntity<WebhookConfig> orgsUpdateWebhookConfigForOrgWithHttpInfo(String org, Integer hookId, HookIdConfigBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling orgsUpdateWebhookConfigForOrg");
        }
        // verify the required parameter 'hookId' is set
        if (hookId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hookId' when calling orgsUpdateWebhookConfigForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hook_id", hookId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/hooks/{hook_id}/config").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<WebhookConfig> returnType = new ParameterizedTypeReference<WebhookConfig>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
