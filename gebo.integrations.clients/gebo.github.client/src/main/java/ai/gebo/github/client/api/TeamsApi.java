package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.MembershipsUsernameBody1;
import ai.gebo.github.client.model.MembershipsUsernameBody2;
import ai.gebo.github.client.model.MinimalRepository;
import ai.gebo.github.client.model.OrgTeamsBody;
import ai.gebo.github.client.model.OrganizationInvitation;
import ai.gebo.github.client.model.OwnerRepoBody;
import ai.gebo.github.client.model.OwnerRepoBody2;
import ai.gebo.github.client.model.Team;
import ai.gebo.github.client.model.TeamFull;
import ai.gebo.github.client.model.TeamMember;
import ai.gebo.github.client.model.TeamMembership;
import ai.gebo.github.client.model.TeamRepository;
import ai.gebo.github.client.model.TeamsTeamIdBody;
import ai.gebo.github.client.model.TeamsTeamSlugBody;
import ai.gebo.github.client.model.ValidationError;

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

public class TeamsApi {
    private ApiClient apiClient;

     public TeamsApi() {
        this(new ApiClient());
    }
    public TeamsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Add team member (Legacy)
     * The \&quot;Add team member\&quot; endpoint (described below) is closing down.  We recommend using the [Add or update team membership for a user](https://docs.github.com/rest/teams/members#add-or-update-team-membership-for-a-user) endpoint instead. It allows you to invite new organization members to your teams.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To add someone to a team, the authenticated user must be an organization owner or a team maintainer in the team they&#x27;re changing. The person being added to the team must be a member of the team&#x27;s organization.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;  Note that you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;
     * <p><b>204</b> - Response
     * <p><b>404</b> - Not Found if team synchronization is set up
     * <p><b>422</b> - Unprocessable Entity if you attempt to add an organization to a team or you attempt to add a user to a team when they are not a member of at least one other team in the same organization
     * <p><b>403</b> - Forbidden
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#add-team-member-legacy">Add team member (Legacy) Documentation</a>
     */
    @Deprecated
    public void teamsAddMemberLegacy(Integer teamId, String username) throws RestClientException {
        teamsAddMemberLegacyWithHttpInfo(teamId, username);
    }

    /**
     * Add team member (Legacy)
     * The \&quot;Add team member\&quot; endpoint (described below) is closing down.  We recommend using the [Add or update team membership for a user](https://docs.github.com/rest/teams/members#add-or-update-team-membership-for-a-user) endpoint instead. It allows you to invite new organization members to your teams.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To add someone to a team, the authenticated user must be an organization owner or a team maintainer in the team they&#x27;re changing. The person being added to the team must be a member of the team&#x27;s organization.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;  Note that you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;
     * <p><b>204</b> - Response
     * <p><b>404</b> - Not Found if team synchronization is set up
     * <p><b>422</b> - Unprocessable Entity if you attempt to add an organization to a team or you attempt to add a user to a team when they are not a member of at least one other team in the same organization
     * <p><b>403</b> - Forbidden
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#add-team-member-legacy">Add team member (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> teamsAddMemberLegacyWithHttpInfo(Integer teamId, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsAddMemberLegacy");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsAddMemberLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/members/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Add or update team membership for a user
     * Adds an organization member to a team. An authenticated organization owner or team maintainer can add organization members to a team.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;  An organization owner can add someone who is not part of the team&#x27;s organization to a team. When an organization owner adds someone to a team who is not an organization member, this endpoint will send an invitation to the person via email. This newly-created membership will be in the \&quot;pending\&quot; state until the person accepts the invitation, at which point the membership will transition to the \&quot;active\&quot; state and the user will be added as a member of the team.  If the user is already a member of the team, this endpoint will update the role of the team member&#x27;s role. To update the membership of a team member, the authenticated user must be an organization owner or a team maintainer.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;PUT /organizations/{org_id}/team/{team_id}/memberships/{username}&#x60;.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden if team synchronization is set up
     * <p><b>422</b> - Unprocessable Entity if you attempt to add an organization to a team
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param body  (optional)
     * @return TeamMembership
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#add-or-update-team-membership-for-a-user">Add or update team membership for a user Documentation</a>
     */
    public TeamMembership teamsAddOrUpdateMembershipForUserInOrg(String org, String teamSlug, String username, MembershipsUsernameBody1 body) throws RestClientException {
        return teamsAddOrUpdateMembershipForUserInOrgWithHttpInfo(org, teamSlug, username, body).getBody();
    }

    /**
     * Add or update team membership for a user
     * Adds an organization member to a team. An authenticated organization owner or team maintainer can add organization members to a team.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;  An organization owner can add someone who is not part of the team&#x27;s organization to a team. When an organization owner adds someone to a team who is not an organization member, this endpoint will send an invitation to the person via email. This newly-created membership will be in the \&quot;pending\&quot; state until the person accepts the invitation, at which point the membership will transition to the \&quot;active\&quot; state and the user will be added as a member of the team.  If the user is already a member of the team, this endpoint will update the role of the team member&#x27;s role. To update the membership of a team member, the authenticated user must be an organization owner or a team maintainer.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;PUT /organizations/{org_id}/team/{team_id}/memberships/{username}&#x60;.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden if team synchronization is set up
     * <p><b>422</b> - Unprocessable Entity if you attempt to add an organization to a team
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;TeamMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#add-or-update-team-membership-for-a-user">Add or update team membership for a user Documentation</a>
     */
    public ResponseEntity<TeamMembership> teamsAddOrUpdateMembershipForUserInOrgWithHttpInfo(String org, String teamSlug, String username, MembershipsUsernameBody1 body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsAddOrUpdateMembershipForUserInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsAddOrUpdateMembershipForUserInOrg");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsAddOrUpdateMembershipForUserInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamMembership> returnType = new ParameterizedTypeReference<TeamMembership>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add or update team membership for a user (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Add or update team membership for a user](https://docs.github.com/rest/teams/members#add-or-update-team-membership-for-a-user) endpoint.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  If the user is already a member of the team&#x27;s organization, this endpoint will add the user to the team. To add a membership between an organization member and a team, the authenticated user must be an organization owner or a team maintainer.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;  If the user is unaffiliated with the team&#x27;s organization, this endpoint will send an invitation to the user via email. This newly-created membership will be in the \&quot;pending\&quot; state until the user accepts the invitation, at which point the membership will transition to the \&quot;active\&quot; state and the user will be added as a member of the team. To add a membership between an unaffiliated user and a team, the authenticated user must be an organization owner.  If the user is already a member of the team, this endpoint will update the role of the team member&#x27;s role. To update the membership of a team member, the authenticated user must be an organization owner or a team maintainer.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden if team synchronization is set up
     * <p><b>422</b> - Unprocessable Entity if you attempt to add an organization to a team
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param body  (optional)
     * @return TeamMembership
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#add-or-update-team-membership-for-a-user-legacy">Add or update team membership for a user (Legacy) Documentation</a>
     */
    @Deprecated
    public TeamMembership teamsAddOrUpdateMembershipForUserLegacy(Integer teamId, String username, MembershipsUsernameBody2 body) throws RestClientException {
        return teamsAddOrUpdateMembershipForUserLegacyWithHttpInfo(teamId, username, body).getBody();
    }

    /**
     * Add or update team membership for a user (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Add or update team membership for a user](https://docs.github.com/rest/teams/members#add-or-update-team-membership-for-a-user) endpoint.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  If the user is already a member of the team&#x27;s organization, this endpoint will add the user to the team. To add a membership between an organization member and a team, the authenticated user must be an organization owner or a team maintainer.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;  If the user is unaffiliated with the team&#x27;s organization, this endpoint will send an invitation to the user via email. This newly-created membership will be in the \&quot;pending\&quot; state until the user accepts the invitation, at which point the membership will transition to the \&quot;active\&quot; state and the user will be added as a member of the team. To add a membership between an unaffiliated user and a team, the authenticated user must be an organization owner.  If the user is already a member of the team, this endpoint will update the role of the team member&#x27;s role. To update the membership of a team member, the authenticated user must be an organization owner or a team maintainer.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden if team synchronization is set up
     * <p><b>422</b> - Unprocessable Entity if you attempt to add an organization to a team
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;TeamMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#add-or-update-team-membership-for-a-user-legacy">Add or update team membership for a user (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<TeamMembership> teamsAddOrUpdateMembershipForUserLegacyWithHttpInfo(Integer teamId, String username, MembershipsUsernameBody2 body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsAddOrUpdateMembershipForUserLegacy");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsAddOrUpdateMembershipForUserLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamMembership> returnType = new ParameterizedTypeReference<TeamMembership>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add or update team repository permissions
     * To add a repository to a team or update the team&#x27;s permission on a repository, the authenticated user must have admin access to the repository, and must be able to see the team. The repository must be owned by the organization, or a direct fork of a repository owned by the organization. You will get a &#x60;422 Unprocessable Entity&#x60; status if you attempt to add a repository to a team that is not owned by the organization. Note that, if you choose not to pass any parameters, you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;PUT /organizations/{org_id}/team/{team_id}/repos/{owner}/{repo}&#x60;.  For more information about the permission levels, see \&quot;[Repository permission levels for an organization](https://docs.github.com/github/setting-up-and-managing-organizations-and-teams/repository-permission-levels-for-an-organization#permission-levels-for-repositories-owned-by-an-organization)\&quot;.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param body  (optional)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#add-or-update-team-repository-permissions">Add or update team repository permissions Documentation</a>
     */
    public void teamsAddOrUpdateRepoPermissionsInOrg(String org, String teamSlug, String owner, String repo, OwnerRepoBody body) throws RestClientException {
        teamsAddOrUpdateRepoPermissionsInOrgWithHttpInfo(org, teamSlug, owner, repo, body);
    }

    /**
     * Add or update team repository permissions
     * To add a repository to a team or update the team&#x27;s permission on a repository, the authenticated user must have admin access to the repository, and must be able to see the team. The repository must be owned by the organization, or a direct fork of a repository owned by the organization. You will get a &#x60;422 Unprocessable Entity&#x60; status if you attempt to add a repository to a team that is not owned by the organization. Note that, if you choose not to pass any parameters, you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;PUT /organizations/{org_id}/team/{team_id}/repos/{owner}/{repo}&#x60;.  For more information about the permission levels, see \&quot;[Repository permission levels for an organization](https://docs.github.com/github/setting-up-and-managing-organizations-and-teams/repository-permission-levels-for-an-organization#permission-levels-for-repositories-owned-by-an-organization)\&quot;.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#add-or-update-team-repository-permissions">Add or update team repository permissions Documentation</a>
     */
    public ResponseEntity<Void> teamsAddOrUpdateRepoPermissionsInOrgWithHttpInfo(String org, String teamSlug, String owner, String repo, OwnerRepoBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsAddOrUpdateRepoPermissionsInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsAddOrUpdateRepoPermissionsInOrg");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling teamsAddOrUpdateRepoPermissionsInOrg");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling teamsAddOrUpdateRepoPermissionsInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/repos/{owner}/{repo}").buildAndExpand(uriVariables).toUriString();
        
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
     * Add or update team repository permissions (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new \&quot;[Add or update team repository permissions](https://docs.github.com/rest/teams/teams#add-or-update-team-repository-permissions)\&quot; endpoint.  To add a repository to a team or update the team&#x27;s permission on a repository, the authenticated user must have admin access to the repository, and must be able to see the team. The repository must be owned by the organization, or a direct fork of a repository owned by the organization. You will get a &#x60;422 Unprocessable Entity&#x60; status if you attempt to add a repository to a team that is not owned by the organization.  Note that, if you choose not to pass any parameters, you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param teamId The unique identifier of the team. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param body  (optional)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#add-or-update-team-repository-permissions-legacy">Add or update team repository permissions (Legacy) Documentation</a>
     */
    @Deprecated
    public void teamsAddOrUpdateRepoPermissionsLegacy(Integer teamId, String owner, String repo, OwnerRepoBody2 body) throws RestClientException {
        teamsAddOrUpdateRepoPermissionsLegacyWithHttpInfo(teamId, owner, repo, body);
    }

    /**
     * Add or update team repository permissions (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new \&quot;[Add or update team repository permissions](https://docs.github.com/rest/teams/teams#add-or-update-team-repository-permissions)\&quot; endpoint.  To add a repository to a team or update the team&#x27;s permission on a repository, the authenticated user must have admin access to the repository, and must be able to see the team. The repository must be owned by the organization, or a direct fork of a repository owned by the organization. You will get a &#x60;422 Unprocessable Entity&#x60; status if you attempt to add a repository to a team that is not owned by the organization.  Note that, if you choose not to pass any parameters, you&#x27;ll need to set &#x60;Content-Length&#x60; to zero when calling out to this endpoint. For more information, see \&quot;[HTTP method](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#http-method).\&quot;
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param teamId The unique identifier of the team. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#add-or-update-team-repository-permissions-legacy">Add or update team repository permissions (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> teamsAddOrUpdateRepoPermissionsLegacyWithHttpInfo(Integer teamId, String owner, String repo, OwnerRepoBody2 body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsAddOrUpdateRepoPermissionsLegacy");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling teamsAddOrUpdateRepoPermissionsLegacy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling teamsAddOrUpdateRepoPermissionsLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/repos/{owner}/{repo}").buildAndExpand(uriVariables).toUriString();
        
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
     * Check team permissions for a repository
     * Checks whether a team has &#x60;admin&#x60;, &#x60;push&#x60;, &#x60;maintain&#x60;, &#x60;triage&#x60;, or &#x60;pull&#x60; permission for a repository. Repositories inherited through a parent team will also be checked.  You can also get information about the specified repository, including what permissions the team grants on it, by passing the following custom [media type](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types/) via the &#x60;application/vnd.github.v3.repository+json&#x60; accept header.  If a team doesn&#x27;t have permission for the repository, you will receive a &#x60;404 Not Found&#x60; response status.  If the repository is private, you must have at least &#x60;read&#x60; permission for that repository, and your token must have the &#x60;repo&#x60; or &#x60;admin:org&#x60; scope. Otherwise, you will receive a &#x60;404 Not Found&#x60; response status.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/repos/{owner}/{repo}&#x60;.
     * <p><b>200</b> - Alternative response with repository permissions
     * <p><b>204</b> - Response if team has permission for the repository. This is the response when the repository media type hasn&#x27;t been provided in the Accept header.
     * <p><b>404</b> - Not Found if team does not have permission for the repository
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return TeamRepository
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#check-team-permissions-for-a-repository">Check team permissions for a repository Documentation</a>
     */
    public TeamRepository teamsCheckPermissionsForRepoInOrg(String org, String teamSlug, String owner, String repo) throws RestClientException {
        return teamsCheckPermissionsForRepoInOrgWithHttpInfo(org, teamSlug, owner, repo).getBody();
    }

    /**
     * Check team permissions for a repository
     * Checks whether a team has &#x60;admin&#x60;, &#x60;push&#x60;, &#x60;maintain&#x60;, &#x60;triage&#x60;, or &#x60;pull&#x60; permission for a repository. Repositories inherited through a parent team will also be checked.  You can also get information about the specified repository, including what permissions the team grants on it, by passing the following custom [media type](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types/) via the &#x60;application/vnd.github.v3.repository+json&#x60; accept header.  If a team doesn&#x27;t have permission for the repository, you will receive a &#x60;404 Not Found&#x60; response status.  If the repository is private, you must have at least &#x60;read&#x60; permission for that repository, and your token must have the &#x60;repo&#x60; or &#x60;admin:org&#x60; scope. Otherwise, you will receive a &#x60;404 Not Found&#x60; response status.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/repos/{owner}/{repo}&#x60;.
     * <p><b>200</b> - Alternative response with repository permissions
     * <p><b>204</b> - Response if team has permission for the repository. This is the response when the repository media type hasn&#x27;t been provided in the Accept header.
     * <p><b>404</b> - Not Found if team does not have permission for the repository
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;TeamRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#check-team-permissions-for-a-repository">Check team permissions for a repository Documentation</a>
     */
    public ResponseEntity<TeamRepository> teamsCheckPermissionsForRepoInOrgWithHttpInfo(String org, String teamSlug, String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsCheckPermissionsForRepoInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsCheckPermissionsForRepoInOrg");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling teamsCheckPermissionsForRepoInOrg");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling teamsCheckPermissionsForRepoInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/repos/{owner}/{repo}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamRepository> returnType = new ParameterizedTypeReference<TeamRepository>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Check team permissions for a repository (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Check team permissions for a repository](https://docs.github.com/rest/teams/teams#check-team-permissions-for-a-repository) endpoint.  &gt; [!NOTE] &gt; Repositories inherited through a parent team will also be checked.  You can also get information about the specified repository, including what permissions the team grants on it, by passing the following custom [media type](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types/) via the &#x60;Accept&#x60; header:
     * <p><b>200</b> - Alternative response with extra repository information
     * <p><b>204</b> - Response if repository is managed by this team
     * <p><b>404</b> - Not Found if repository is not managed by this team
     * @param teamId The unique identifier of the team. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return TeamRepository
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#check-team-permissions-for-a-repository-legacy">Check team permissions for a repository (Legacy) Documentation</a>
     */
    @Deprecated
    public TeamRepository teamsCheckPermissionsForRepoLegacy(Integer teamId, String owner, String repo) throws RestClientException {
        return teamsCheckPermissionsForRepoLegacyWithHttpInfo(teamId, owner, repo).getBody();
    }

    /**
     * Check team permissions for a repository (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Check team permissions for a repository](https://docs.github.com/rest/teams/teams#check-team-permissions-for-a-repository) endpoint.  &gt; [!NOTE] &gt; Repositories inherited through a parent team will also be checked.  You can also get information about the specified repository, including what permissions the team grants on it, by passing the following custom [media type](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types/) via the &#x60;Accept&#x60; header:
     * <p><b>200</b> - Alternative response with extra repository information
     * <p><b>204</b> - Response if repository is managed by this team
     * <p><b>404</b> - Not Found if repository is not managed by this team
     * @param teamId The unique identifier of the team. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;TeamRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#check-team-permissions-for-a-repository-legacy">Check team permissions for a repository (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<TeamRepository> teamsCheckPermissionsForRepoLegacyWithHttpInfo(Integer teamId, String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsCheckPermissionsForRepoLegacy");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling teamsCheckPermissionsForRepoLegacy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling teamsCheckPermissionsForRepoLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/repos/{owner}/{repo}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamRepository> returnType = new ParameterizedTypeReference<TeamRepository>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a team
     * To create a team, the authenticated user must be a member or owner of &#x60;{org}&#x60;. By default, organization members can create teams. Organization owners can limit team creation to organization owners. For more information, see \&quot;[Setting team creation permissions](https://docs.github.com/articles/setting-team-creation-permissions-in-your-organization).\&quot;  When you create a new team, you automatically become a team maintainer without explicitly adding yourself to the optional array of &#x60;maintainers&#x60;. For more information, see \&quot;[About teams](https://docs.github.com/github/setting-up-and-managing-organizations-and-teams/about-teams)\&quot;.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return TeamFull
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#create-a-team">Create a team Documentation</a>
     */
    public TeamFull teamsCreate(OrgTeamsBody body, String org) throws RestClientException {
        return teamsCreateWithHttpInfo(body, org).getBody();
    }

    /**
     * Create a team
     * To create a team, the authenticated user must be a member or owner of &#x60;{org}&#x60;. By default, organization members can create teams. Organization owners can limit team creation to organization owners. For more information, see \&quot;[Setting team creation permissions](https://docs.github.com/articles/setting-team-creation-permissions-in-your-organization).\&quot;  When you create a new team, you automatically become a team maintainer without explicitly adding yourself to the optional array of &#x60;maintainers&#x60;. For more information, see \&quot;[About teams](https://docs.github.com/github/setting-up-and-managing-organizations-and-teams/about-teams)\&quot;.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;TeamFull&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#create-a-team">Create a team Documentation</a>
     */
    public ResponseEntity<TeamFull> teamsCreateWithHttpInfo(OrgTeamsBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling teamsCreate");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsCreate");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamFull> returnType = new ParameterizedTypeReference<TeamFull>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete a team
     * To delete a team, the authenticated user must be an organization owner or team maintainer.  If you are an organization owner, deleting a parent team will delete all of its child teams as well.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;DELETE /organizations/{org_id}/team/{team_id}&#x60;.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Unprocessable entity if you attempt to modify an enterprise team at the organization level.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#delete-a-team">Delete a team Documentation</a>
     */
    public void teamsDeleteInOrg(String org, String teamSlug) throws RestClientException {
        teamsDeleteInOrgWithHttpInfo(org, teamSlug);
    }

    /**
     * Delete a team
     * To delete a team, the authenticated user must be an organization owner or team maintainer.  If you are an organization owner, deleting a parent team will delete all of its child teams as well.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;DELETE /organizations/{org_id}/team/{team_id}&#x60;.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Unprocessable entity if you attempt to modify an enterprise team at the organization level.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#delete-a-team">Delete a team Documentation</a>
     */
    public ResponseEntity<Void> teamsDeleteInOrgWithHttpInfo(String org, String teamSlug) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsDeleteInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsDeleteInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a team (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Delete a team](https://docs.github.com/rest/teams/teams#delete-a-team) endpoint.  To delete a team, the authenticated user must be an organization owner or team maintainer.  If you are an organization owner, deleting a parent team will delete all of its child teams as well.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param teamId The unique identifier of the team. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#delete-a-team-legacy">Delete a team (Legacy) Documentation</a>
     */
    @Deprecated
    public void teamsDeleteLegacy(Integer teamId) throws RestClientException {
        teamsDeleteLegacyWithHttpInfo(teamId);
    }

    /**
     * Delete a team (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Delete a team](https://docs.github.com/rest/teams/teams#delete-a-team) endpoint.  To delete a team, the authenticated user must be an organization owner or team maintainer.  If you are an organization owner, deleting a parent team will delete all of its child teams as well.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param teamId The unique identifier of the team. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#delete-a-team-legacy">Delete a team (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> teamsDeleteLegacyWithHttpInfo(Integer teamId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsDeleteLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Get a team by name
     * Gets a team using the team&#x27;s &#x60;slug&#x60;. To create the &#x60;slug&#x60;, GitHub replaces special characters in the &#x60;name&#x60; string, changes all words to lowercase, and replaces spaces with a &#x60;-&#x60; separator. For example, &#x60;\&quot;My TEam Näme\&quot;&#x60; would become &#x60;my-team-name&#x60;.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @return TeamFull
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#get-a-team-by-name">Get a team by name Documentation</a>
     */
    public TeamFull teamsGetByName(String org, String teamSlug) throws RestClientException {
        return teamsGetByNameWithHttpInfo(org, teamSlug).getBody();
    }

    /**
     * Get a team by name
     * Gets a team using the team&#x27;s &#x60;slug&#x60;. To create the &#x60;slug&#x60;, GitHub replaces special characters in the &#x60;name&#x60; string, changes all words to lowercase, and replaces spaces with a &#x60;-&#x60; separator. For example, &#x60;\&quot;My TEam Näme\&quot;&#x60; would become &#x60;my-team-name&#x60;.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}&#x60;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @return ResponseEntity&lt;TeamFull&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#get-a-team-by-name">Get a team by name Documentation</a>
     */
    public ResponseEntity<TeamFull> teamsGetByNameWithHttpInfo(String org, String teamSlug) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsGetByName");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsGetByName");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamFull> returnType = new ParameterizedTypeReference<TeamFull>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a team (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the [Get a team by name](https://docs.github.com/rest/teams/teams#get-a-team-by-name) endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @return TeamFull
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#get-a-team-legacy">Get a team (Legacy) Documentation</a>
     */
    @Deprecated
    public TeamFull teamsGetLegacy(Integer teamId) throws RestClientException {
        return teamsGetLegacyWithHttpInfo(teamId).getBody();
    }

    /**
     * Get a team (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the [Get a team by name](https://docs.github.com/rest/teams/teams#get-a-team-by-name) endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @return ResponseEntity&lt;TeamFull&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#get-a-team-legacy">Get a team (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<TeamFull> teamsGetLegacyWithHttpInfo(Integer teamId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsGetLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamFull> returnType = new ParameterizedTypeReference<TeamFull>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get team member (Legacy)
     * The \&quot;Get team member\&quot; endpoint (described below) is closing down.  We recommend using the [Get team membership for a user](https://docs.github.com/rest/teams/members#get-team-membership-for-a-user) endpoint instead. It allows you to get both active and pending memberships.  To list members in a team, the team must be visible to the authenticated user.
     * <p><b>204</b> - if user is a member
     * <p><b>404</b> - if user is not a member
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#get-team-member-legacy">Get team member (Legacy) Documentation</a>
     */
    @Deprecated
    public void teamsGetMemberLegacy(Integer teamId, String username) throws RestClientException {
        teamsGetMemberLegacyWithHttpInfo(teamId, username);
    }

    /**
     * Get team member (Legacy)
     * The \&quot;Get team member\&quot; endpoint (described below) is closing down.  We recommend using the [Get team membership for a user](https://docs.github.com/rest/teams/members#get-team-membership-for-a-user) endpoint instead. It allows you to get both active and pending memberships.  To list members in a team, the team must be visible to the authenticated user.
     * <p><b>204</b> - if user is a member
     * <p><b>404</b> - if user is not a member
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#get-team-member-legacy">Get team member (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> teamsGetMemberLegacyWithHttpInfo(Integer teamId, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsGetMemberLegacy");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsGetMemberLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/members/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Get team membership for a user
     * Team members will include the members of child teams.  To get a user&#x27;s membership with a team, the team must be visible to the authenticated user.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/memberships/{username}&#x60;.  &gt; [!NOTE] &gt; The response contains the &#x60;state&#x60; of the membership and the member&#x27;s &#x60;role&#x60;.  The &#x60;role&#x60; for organization owners is set to &#x60;maintainer&#x60;. For more information about &#x60;maintainer&#x60; roles, see [Create a team](https://docs.github.com/rest/teams/teams#create-a-team).
     * <p><b>200</b> - Response
     * <p><b>404</b> - if user has no team membership
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return TeamMembership
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#get-team-membership-for-a-user">Get team membership for a user Documentation</a>
     */
    public TeamMembership teamsGetMembershipForUserInOrg(String org, String teamSlug, String username) throws RestClientException {
        return teamsGetMembershipForUserInOrgWithHttpInfo(org, teamSlug, username).getBody();
    }

    /**
     * Get team membership for a user
     * Team members will include the members of child teams.  To get a user&#x27;s membership with a team, the team must be visible to the authenticated user.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/memberships/{username}&#x60;.  &gt; [!NOTE] &gt; The response contains the &#x60;state&#x60; of the membership and the member&#x27;s &#x60;role&#x60;.  The &#x60;role&#x60; for organization owners is set to &#x60;maintainer&#x60;. For more information about &#x60;maintainer&#x60; roles, see [Create a team](https://docs.github.com/rest/teams/teams#create-a-team).
     * <p><b>200</b> - Response
     * <p><b>404</b> - if user has no team membership
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;TeamMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#get-team-membership-for-a-user">Get team membership for a user Documentation</a>
     */
    public ResponseEntity<TeamMembership> teamsGetMembershipForUserInOrgWithHttpInfo(String org, String teamSlug, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsGetMembershipForUserInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsGetMembershipForUserInOrg");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsGetMembershipForUserInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamMembership> returnType = new ParameterizedTypeReference<TeamMembership>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get team membership for a user (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Get team membership for a user](https://docs.github.com/rest/teams/members#get-team-membership-for-a-user) endpoint.  Team members will include the members of child teams.  To get a user&#x27;s membership with a team, the team must be visible to the authenticated user.  **Note:** The response contains the &#x60;state&#x60; of the membership and the member&#x27;s &#x60;role&#x60;.  The &#x60;role&#x60; for organization owners is set to &#x60;maintainer&#x60;. For more information about &#x60;maintainer&#x60; roles, see [Create a team](https://docs.github.com/rest/teams/teams#create-a-team).
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return TeamMembership
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#get-team-membership-for-a-user-legacy">Get team membership for a user (Legacy) Documentation</a>
     */
    @Deprecated
    public TeamMembership teamsGetMembershipForUserLegacy(Integer teamId, String username) throws RestClientException {
        return teamsGetMembershipForUserLegacyWithHttpInfo(teamId, username).getBody();
    }

    /**
     * Get team membership for a user (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Get team membership for a user](https://docs.github.com/rest/teams/members#get-team-membership-for-a-user) endpoint.  Team members will include the members of child teams.  To get a user&#x27;s membership with a team, the team must be visible to the authenticated user.  **Note:** The response contains the &#x60;state&#x60; of the membership and the member&#x27;s &#x60;role&#x60;.  The &#x60;role&#x60; for organization owners is set to &#x60;maintainer&#x60;. For more information about &#x60;maintainer&#x60; roles, see [Create a team](https://docs.github.com/rest/teams/teams#create-a-team).
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;TeamMembership&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#get-team-membership-for-a-user-legacy">Get team membership for a user (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<TeamMembership> teamsGetMembershipForUserLegacyWithHttpInfo(Integer teamId, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsGetMembershipForUserLegacy");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsGetMembershipForUserLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamMembership> returnType = new ParameterizedTypeReference<TeamMembership>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List teams
     * Lists all teams in an organization that are visible to the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param teamType Filter team results by their type. For more information, see \&quot;[What kind of team should I use?](https://docs.github.com/admin/concepts/enterprise-fundamentals/teams-in-an-enterprise#what-kind-of-team-should-i-use)\&quot; (optional, default to all)
     * @return List&lt;Team&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-teams">List teams Documentation</a>
     */
    public List<Team> teamsList(String org, Integer perPage, Integer page, String teamType) throws RestClientException {
        return teamsListWithHttpInfo(org, perPage, page, teamType).getBody();
    }

    /**
     * List teams
     * Lists all teams in an organization that are visible to the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param teamType Filter team results by their type. For more information, see \&quot;[What kind of team should I use?](https://docs.github.com/admin/concepts/enterprise-fundamentals/teams-in-an-enterprise#what-kind-of-team-should-i-use)\&quot; (optional, default to all)
     * @return ResponseEntity&lt;List&lt;Team&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-teams">List teams Documentation</a>
     */
    public ResponseEntity<List<Team>> teamsListWithHttpInfo(String org, Integer perPage, Integer page, String teamType) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsList");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "team_type", teamType));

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
     * List child teams
     * Lists the child teams of the team specified by &#x60;{team_slug}&#x60;.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/teams&#x60;.
     * <p><b>200</b> - if child teams exist
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Team&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-child-teams">List child teams Documentation</a>
     */
    public List<Team> teamsListChildInOrg(String org, String teamSlug, Integer perPage, Integer page) throws RestClientException {
        return teamsListChildInOrgWithHttpInfo(org, teamSlug, perPage, page).getBody();
    }

    /**
     * List child teams
     * Lists the child teams of the team specified by &#x60;{team_slug}&#x60;.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/teams&#x60;.
     * <p><b>200</b> - if child teams exist
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Team&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-child-teams">List child teams Documentation</a>
     */
    public ResponseEntity<List<Team>> teamsListChildInOrgWithHttpInfo(String org, String teamSlug, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsListChildInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsListChildInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/teams").buildAndExpand(uriVariables).toUriString();
        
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
     * List child teams (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [&#x60;List child teams&#x60;](https://docs.github.com/rest/teams/teams#list-child-teams) endpoint.
     * <p><b>200</b> - if child teams exist
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param teamId The unique identifier of the team. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;Team&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-child-teams-legacy">List child teams (Legacy) Documentation</a>
     */
    @Deprecated
    public List<Team> teamsListChildLegacy(Integer teamId, Integer perPage, Integer page) throws RestClientException {
        return teamsListChildLegacyWithHttpInfo(teamId, perPage, page).getBody();
    }

    /**
     * List child teams (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [&#x60;List child teams&#x60;](https://docs.github.com/rest/teams/teams#list-child-teams) endpoint.
     * <p><b>200</b> - if child teams exist
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param teamId The unique identifier of the team. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;Team&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-child-teams-legacy">List child teams (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<List<Team>> teamsListChildLegacyWithHttpInfo(Integer teamId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsListChildLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/teams").buildAndExpand(uriVariables).toUriString();
        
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
     * List teams for the authenticated user
     * List all of the teams across all of the organizations to which the authenticated user belongs.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60;, &#x60;repo&#x60;, or &#x60;read:org&#x60; scope to use this endpoint.  When using a fine-grained personal access token, the resource owner of the token must be a single organization, and the response will only include the teams from that organization.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;TeamFull&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-teams-for-the-authenticated-user">List teams for the authenticated user Documentation</a>
     */
    public List<TeamFull> teamsListForAuthenticatedUser(Integer perPage, Integer page) throws RestClientException {
        return teamsListForAuthenticatedUserWithHttpInfo(perPage, page).getBody();
    }

    /**
     * List teams for the authenticated user
     * List all of the teams across all of the organizations to which the authenticated user belongs.  OAuth app tokens and personal access tokens (classic) need the &#x60;user&#x60;, &#x60;repo&#x60;, or &#x60;read:org&#x60; scope to use this endpoint.  When using a fine-grained personal access token, the resource owner of the token must be a single organization, and the response will only include the teams from that organization.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;TeamFull&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-teams-for-the-authenticated-user">List teams for the authenticated user Documentation</a>
     */
    public ResponseEntity<List<TeamFull>> teamsListForAuthenticatedUserWithHttpInfo(Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        String localVarPath = UriComponentsBuilder.fromPath("/user/teams").build().toUriString();
        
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

        ParameterizedTypeReference<List<TeamFull>> returnType = new ParameterizedTypeReference<List<TeamFull>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List team members
     * Team members will include the members of child teams.  Each member includes their &#x60;role&#x60; on the team (&#x60;member&#x60; or &#x60;maintainer&#x60;) and an &#x60;inherited&#x60; flag indicating whether the membership is inherited from a child team (&#x60;true&#x60;) or is a direct membership (&#x60;false&#x60;). These fields let you read a member&#x27;s role and direct/inherited status without additional requests.  To list members in a team, the team must be visible to the authenticated user.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/members&#x60;.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param role Filters members returned by their role in the team. (optional, default to all)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;TeamMember&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#list-team-members">List team members Documentation</a>
     */
    public List<TeamMember> teamsListMembersInOrg(String org, String teamSlug, String role, Integer perPage, Integer page) throws RestClientException {
        return teamsListMembersInOrgWithHttpInfo(org, teamSlug, role, perPage, page).getBody();
    }

    /**
     * List team members
     * Team members will include the members of child teams.  Each member includes their &#x60;role&#x60; on the team (&#x60;member&#x60; or &#x60;maintainer&#x60;) and an &#x60;inherited&#x60; flag indicating whether the membership is inherited from a child team (&#x60;true&#x60;) or is a direct membership (&#x60;false&#x60;). These fields let you read a member&#x27;s role and direct/inherited status without additional requests.  To list members in a team, the team must be visible to the authenticated user.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/members&#x60;.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param role Filters members returned by their role in the team. (optional, default to all)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;TeamMember&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#list-team-members">List team members Documentation</a>
     */
    public ResponseEntity<List<TeamMember>> teamsListMembersInOrgWithHttpInfo(String org, String teamSlug, String role, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsListMembersInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsListMembersInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/members").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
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

        ParameterizedTypeReference<List<TeamMember>> returnType = new ParameterizedTypeReference<List<TeamMember>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List team members (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [&#x60;List team members&#x60;](https://docs.github.com/rest/teams/members#list-team-members) endpoint.  Team members will include the members of child teams.  Each member includes their &#x60;role&#x60; on the team (&#x60;member&#x60; or &#x60;maintainer&#x60;) and an &#x60;inherited&#x60; flag indicating whether the membership is inherited from a child team (&#x60;true&#x60;) or is a direct membership (&#x60;false&#x60;).
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @param role Filters members returned by their role in the team. (optional, default to all)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;TeamMember&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#list-team-members-legacy">List team members (Legacy) Documentation</a>
     */
    @Deprecated
    public List<TeamMember> teamsListMembersLegacy(Integer teamId, String role, Integer perPage, Integer page) throws RestClientException {
        return teamsListMembersLegacyWithHttpInfo(teamId, role, perPage, page).getBody();
    }

    /**
     * List team members (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [&#x60;List team members&#x60;](https://docs.github.com/rest/teams/members#list-team-members) endpoint.  Team members will include the members of child teams.  Each member includes their &#x60;role&#x60; on the team (&#x60;member&#x60; or &#x60;maintainer&#x60;) and an &#x60;inherited&#x60; flag indicating whether the membership is inherited from a child team (&#x60;true&#x60;) or is a direct membership (&#x60;false&#x60;).
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @param role Filters members returned by their role in the team. (optional, default to all)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;TeamMember&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#list-team-members-legacy">List team members (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<List<TeamMember>> teamsListMembersLegacyWithHttpInfo(Integer teamId, String role, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsListMembersLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/members").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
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

        ParameterizedTypeReference<List<TeamMember>> returnType = new ParameterizedTypeReference<List<TeamMember>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List pending team invitations
     * The return hash contains a &#x60;role&#x60; field which refers to the Organization Invitation role and will be one of the following values: &#x60;direct_member&#x60;, &#x60;admin&#x60;, &#x60;billing_manager&#x60;, &#x60;hiring_manager&#x60;, or &#x60;reinstate&#x60;. If the invitee is not a GitHub member, the &#x60;login&#x60; field in the return hash will be &#x60;null&#x60;.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/invitations&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Unprocessable entity if you attempt to modify an enterprise team at the organization level.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;OrganizationInvitation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#list-pending-team-invitations">List pending team invitations Documentation</a>
     */
    public List<OrganizationInvitation> teamsListPendingInvitationsInOrg(String org, String teamSlug, Integer perPage, Integer page) throws RestClientException {
        return teamsListPendingInvitationsInOrgWithHttpInfo(org, teamSlug, perPage, page).getBody();
    }

    /**
     * List pending team invitations
     * The return hash contains a &#x60;role&#x60; field which refers to the Organization Invitation role and will be one of the following values: &#x60;direct_member&#x60;, &#x60;admin&#x60;, &#x60;billing_manager&#x60;, &#x60;hiring_manager&#x60;, or &#x60;reinstate&#x60;. If the invitee is not a GitHub member, the &#x60;login&#x60; field in the return hash will be &#x60;null&#x60;.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/invitations&#x60;.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Unprocessable entity if you attempt to modify an enterprise team at the organization level.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;OrganizationInvitation&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#list-pending-team-invitations">List pending team invitations Documentation</a>
     */
    public ResponseEntity<List<OrganizationInvitation>> teamsListPendingInvitationsInOrgWithHttpInfo(String org, String teamSlug, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsListPendingInvitationsInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsListPendingInvitationsInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/invitations").buildAndExpand(uriVariables).toUriString();
        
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
     * List pending team invitations (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [&#x60;List pending team invitations&#x60;](https://docs.github.com/rest/teams/members#list-pending-team-invitations) endpoint.  The return hash contains a &#x60;role&#x60; field which refers to the Organization Invitation role and will be one of the following values: &#x60;direct_member&#x60;, &#x60;admin&#x60;, &#x60;billing_manager&#x60;, &#x60;hiring_manager&#x60;, or &#x60;reinstate&#x60;. If the invitee is not a GitHub member, the &#x60;login&#x60; field in the return hash will be &#x60;null&#x60;.
     * <p><b>200</b> - Response
     * @param teamId The unique identifier of the team. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;OrganizationInvitation&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#list-pending-team-invitations-legacy">List pending team invitations (Legacy) Documentation</a>
     */
    @Deprecated
    public List<OrganizationInvitation> teamsListPendingInvitationsLegacy(Integer teamId, Integer perPage, Integer page) throws RestClientException {
        return teamsListPendingInvitationsLegacyWithHttpInfo(teamId, perPage, page).getBody();
    }

    /**
     * List pending team invitations (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [&#x60;List pending team invitations&#x60;](https://docs.github.com/rest/teams/members#list-pending-team-invitations) endpoint.  The return hash contains a &#x60;role&#x60; field which refers to the Organization Invitation role and will be one of the following values: &#x60;direct_member&#x60;, &#x60;admin&#x60;, &#x60;billing_manager&#x60;, &#x60;hiring_manager&#x60;, or &#x60;reinstate&#x60;. If the invitee is not a GitHub member, the &#x60;login&#x60; field in the return hash will be &#x60;null&#x60;.
     * <p><b>200</b> - Response
     * @param teamId The unique identifier of the team. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;OrganizationInvitation&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#list-pending-team-invitations-legacy">List pending team invitations (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<List<OrganizationInvitation>> teamsListPendingInvitationsLegacyWithHttpInfo(Integer teamId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsListPendingInvitationsLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/invitations").buildAndExpand(uriVariables).toUriString();
        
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
     * List team repositories
     * Lists a team&#x27;s repositories visible to the authenticated user.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/repos&#x60;.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;MinimalRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-team-repositories">List team repositories Documentation</a>
     */
    public List<MinimalRepository> teamsListReposInOrg(String org, String teamSlug, Integer perPage, Integer page) throws RestClientException {
        return teamsListReposInOrgWithHttpInfo(org, teamSlug, perPage, page).getBody();
    }

    /**
     * List team repositories
     * Lists a team&#x27;s repositories visible to the authenticated user.  OAuth app tokens and personal access tokens (classic) need the &#x60;read:org&#x60; or &#x60;repo&#x60; scope to use this endpoint.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;GET /organizations/{org_id}/team/{team_id}/repos&#x60;.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;MinimalRepository&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-team-repositories">List team repositories Documentation</a>
     */
    public ResponseEntity<List<MinimalRepository>> teamsListReposInOrgWithHttpInfo(String org, String teamSlug, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsListReposInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsListReposInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/repos").buildAndExpand(uriVariables).toUriString();
        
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
     * List team repositories (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [List team repositories](https://docs.github.com/rest/teams/teams#list-team-repositories) endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return List&lt;MinimalRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-team-repositories-legacy">List team repositories (Legacy) Documentation</a>
     */
    @Deprecated
    public List<MinimalRepository> teamsListReposLegacy(Integer teamId, Integer perPage, Integer page) throws RestClientException {
        return teamsListReposLegacyWithHttpInfo(teamId, perPage, page).getBody();
    }

    /**
     * List team repositories (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [List team repositories](https://docs.github.com/rest/teams/teams#list-team-repositories) endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param teamId The unique identifier of the team. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;List&lt;MinimalRepository&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#list-team-repositories-legacy">List team repositories (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<List<MinimalRepository>> teamsListReposLegacyWithHttpInfo(Integer teamId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsListReposLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/repos").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove team member (Legacy)
     * The \&quot;Remove team member\&quot; endpoint (described below) is closing down.  We recommend using the [Remove team membership for a user](https://docs.github.com/rest/teams/members#remove-team-membership-for-a-user) endpoint instead. It allows you to remove both active and pending memberships.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To remove a team member, the authenticated user must have &#x27;admin&#x27; permissions to the team or be an owner of the org that the team is associated with. Removing a team member does not delete the user, it just removes them from the team.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;
     * <p><b>204</b> - Response
     * <p><b>404</b> - Not Found if team synchronization is set up
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#remove-team-member-legacy">Remove team member (Legacy) Documentation</a>
     */
    @Deprecated
    public void teamsRemoveMemberLegacy(Integer teamId, String username) throws RestClientException {
        teamsRemoveMemberLegacyWithHttpInfo(teamId, username);
    }

    /**
     * Remove team member (Legacy)
     * The \&quot;Remove team member\&quot; endpoint (described below) is closing down.  We recommend using the [Remove team membership for a user](https://docs.github.com/rest/teams/members#remove-team-membership-for-a-user) endpoint instead. It allows you to remove both active and pending memberships.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To remove a team member, the authenticated user must have &#x27;admin&#x27; permissions to the team or be an owner of the org that the team is associated with. Removing a team member does not delete the user, it just removes them from the team.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;
     * <p><b>204</b> - Response
     * <p><b>404</b> - Not Found if team synchronization is set up
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#remove-team-member-legacy">Remove team member (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> teamsRemoveMemberLegacyWithHttpInfo(Integer teamId, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsRemoveMemberLegacy");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsRemoveMemberLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/members/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove team membership for a user
     * To remove a membership between a user and a team, the authenticated user must have &#x27;admin&#x27; permissions to the team or be an owner of the organization that the team is associated with. Removing team membership does not delete the user, it just removes their membership from the team.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;DELETE /organizations/{org_id}/team/{team_id}/memberships/{username}&#x60;.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden if team synchronization is set up
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#remove-team-membership-for-a-user">Remove team membership for a user Documentation</a>
     */
    public void teamsRemoveMembershipForUserInOrg(String org, String teamSlug, String username) throws RestClientException {
        teamsRemoveMembershipForUserInOrgWithHttpInfo(org, teamSlug, username);
    }

    /**
     * Remove team membership for a user
     * To remove a membership between a user and a team, the authenticated user must have &#x27;admin&#x27; permissions to the team or be an owner of the organization that the team is associated with. Removing team membership does not delete the user, it just removes their membership from the team.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;DELETE /organizations/{org_id}/team/{team_id}/memberships/{username}&#x60;.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden if team synchronization is set up
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#remove-team-membership-for-a-user">Remove team membership for a user Documentation</a>
     */
    public ResponseEntity<Void> teamsRemoveMembershipForUserInOrgWithHttpInfo(String org, String teamSlug, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsRemoveMembershipForUserInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsRemoveMembershipForUserInOrg");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsRemoveMembershipForUserInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove team membership for a user (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Remove team membership for a user](https://docs.github.com/rest/teams/members#remove-team-membership-for-a-user) endpoint.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To remove a membership between a user and a team, the authenticated user must have &#x27;admin&#x27; permissions to the team or be an owner of the organization that the team is associated with. Removing team membership does not delete the user, it just removes their membership from the team.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;
     * <p><b>204</b> - Response
     * <p><b>403</b> - if team synchronization is set up
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#remove-team-membership-for-a-user-legacy">Remove team membership for a user (Legacy) Documentation</a>
     */
    @Deprecated
    public void teamsRemoveMembershipForUserLegacy(Integer teamId, String username) throws RestClientException {
        teamsRemoveMembershipForUserLegacyWithHttpInfo(teamId, username);
    }

    /**
     * Remove team membership for a user (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Remove team membership for a user](https://docs.github.com/rest/teams/members#remove-team-membership-for-a-user) endpoint.  Team synchronization is available for organizations using GitHub Enterprise Cloud. For more information, see [GitHub&#x27;s products](https://docs.github.com/github/getting-started-with-github/githubs-products) in the GitHub Help documentation.  To remove a membership between a user and a team, the authenticated user must have &#x27;admin&#x27; permissions to the team or be an owner of the organization that the team is associated with. Removing team membership does not delete the user, it just removes their membership from the team.  &gt; [!NOTE] &gt; When you have team synchronization set up for a team with your organization&#x27;s identity provider (IdP), you will see an error if you attempt to use the API for making changes to the team&#x27;s membership. If you have access to manage group membership in your IdP, you can manage GitHub team membership through your identity provider, which automatically adds and removes team members in an organization. For more information, see \&quot;[Synchronizing teams between your identity provider and GitHub](https://docs.github.com/articles/synchronizing-teams-between-your-identity-provider-and-github/).\&quot;
     * <p><b>204</b> - Response
     * <p><b>403</b> - if team synchronization is set up
     * @param teamId The unique identifier of the team. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/members#remove-team-membership-for-a-user-legacy">Remove team membership for a user (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> teamsRemoveMembershipForUserLegacyWithHttpInfo(Integer teamId, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsRemoveMembershipForUserLegacy");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling teamsRemoveMembershipForUserLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/memberships/{username}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove a repository from a team
     * If the authenticated user is an organization owner or a team maintainer, they can remove any repositories from the team. To remove a repository from a team as an organization member, the authenticated user must have admin access to the repository and must be able to see the team. This does not delete the repository, it just removes it from the team.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;DELETE /organizations/{org_id}/team/{team_id}/repos/{owner}/{repo}&#x60;.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#remove-a-repository-from-a-team">Remove a repository from a team Documentation</a>
     */
    public void teamsRemoveRepoInOrg(String org, String teamSlug, String owner, String repo) throws RestClientException {
        teamsRemoveRepoInOrgWithHttpInfo(org, teamSlug, owner, repo);
    }

    /**
     * Remove a repository from a team
     * If the authenticated user is an organization owner or a team maintainer, they can remove any repositories from the team. To remove a repository from a team as an organization member, the authenticated user must have admin access to the repository and must be able to see the team. This does not delete the repository, it just removes it from the team.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;DELETE /organizations/{org_id}/team/{team_id}/repos/{owner}/{repo}&#x60;.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#remove-a-repository-from-a-team">Remove a repository from a team Documentation</a>
     */
    public ResponseEntity<Void> teamsRemoveRepoInOrgWithHttpInfo(String org, String teamSlug, String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsRemoveRepoInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsRemoveRepoInOrg");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling teamsRemoveRepoInOrg");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling teamsRemoveRepoInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}/repos/{owner}/{repo}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove a repository from a team (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Remove a repository from a team](https://docs.github.com/rest/teams/teams#remove-a-repository-from-a-team) endpoint.  If the authenticated user is an organization owner or a team maintainer, they can remove any repositories from the team. To remove a repository from a team as an organization member, the authenticated user must have admin access to the repository and must be able to see the team. NOTE: This does not delete the repository, it just removes it from the team.
     * <p><b>204</b> - Response
     * @param teamId The unique identifier of the team. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#remove-a-repository-from-a-team-legacy">Remove a repository from a team (Legacy) Documentation</a>
     */
    @Deprecated
    public void teamsRemoveRepoLegacy(Integer teamId, String owner, String repo) throws RestClientException {
        teamsRemoveRepoLegacyWithHttpInfo(teamId, owner, repo);
    }

    /**
     * Remove a repository from a team (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Remove a repository from a team](https://docs.github.com/rest/teams/teams#remove-a-repository-from-a-team) endpoint.  If the authenticated user is an organization owner or a team maintainer, they can remove any repositories from the team. To remove a repository from a team as an organization member, the authenticated user must have admin access to the repository and must be able to see the team. NOTE: This does not delete the repository, it just removes it from the team.
     * <p><b>204</b> - Response
     * @param teamId The unique identifier of the team. (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#remove-a-repository-from-a-team-legacy">Remove a repository from a team (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<Void> teamsRemoveRepoLegacyWithHttpInfo(Integer teamId, String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsRemoveRepoLegacy");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling teamsRemoveRepoLegacy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling teamsRemoveRepoLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}/repos/{owner}/{repo}").buildAndExpand(uriVariables).toUriString();
        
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
     * Update a team
     * To edit a team, the authenticated user must either be an organization owner or a team maintainer.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;PATCH /organizations/{org_id}/team/{team_id}&#x60;.
     * <p><b>200</b> - Response when the updated information already exists
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param body  (optional)
     * @return TeamFull
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#update-a-team">Update a team Documentation</a>
     */
    public TeamFull teamsUpdateInOrg(String org, String teamSlug, TeamsTeamSlugBody body) throws RestClientException {
        return teamsUpdateInOrgWithHttpInfo(org, teamSlug, body).getBody();
    }

    /**
     * Update a team
     * To edit a team, the authenticated user must either be an organization owner or a team maintainer.  &gt; [!NOTE] &gt; You can also specify a team by &#x60;org_id&#x60; and &#x60;team_id&#x60; using the route &#x60;PATCH /organizations/{org_id}/team/{team_id}&#x60;.
     * <p><b>200</b> - Response when the updated information already exists
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param org The organization name. The name is not case sensitive. (required)
     * @param teamSlug The slug of the team name. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;TeamFull&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#update-a-team">Update a team Documentation</a>
     */
    public ResponseEntity<TeamFull> teamsUpdateInOrgWithHttpInfo(String org, String teamSlug, TeamsTeamSlugBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling teamsUpdateInOrg");
        }
        // verify the required parameter 'teamSlug' is set
        if (teamSlug == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamSlug' when calling teamsUpdateInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("team_slug", teamSlug);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/teams/{team_slug}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamFull> returnType = new ParameterizedTypeReference<TeamFull>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a team (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Update a team](https://docs.github.com/rest/teams/teams#update-a-team) endpoint.  To edit a team, the authenticated user must either be an organization owner or a team maintainer.  &gt; [!NOTE] &gt; With nested teams, the &#x60;privacy&#x60; for parent teams cannot be &#x60;secret&#x60;.
     * <p><b>200</b> - Response when the updated information already exists
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param body  (required)
     * @param teamId The unique identifier of the team. (required)
     * @return TeamFull
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#update-a-team-legacy">Update a team (Legacy) Documentation</a>
     */
    @Deprecated
    public TeamFull teamsUpdateLegacy(TeamsTeamIdBody body, Integer teamId) throws RestClientException {
        return teamsUpdateLegacyWithHttpInfo(body, teamId).getBody();
    }

    /**
     * Update a team (Legacy)
     * &gt; [!WARNING] &gt; **Endpoint closing down notice:** This endpoint route is closing down and will be removed from the Teams API. We recommend migrating your existing code to use the new [Update a team](https://docs.github.com/rest/teams/teams#update-a-team) endpoint.  To edit a team, the authenticated user must either be an organization owner or a team maintainer.  &gt; [!NOTE] &gt; With nested teams, the &#x60;privacy&#x60; for parent teams cannot be &#x60;secret&#x60;.
     * <p><b>200</b> - Response when the updated information already exists
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * @param body  (required)
     * @param teamId The unique identifier of the team. (required)
     * @return ResponseEntity&lt;TeamFull&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/teams/teams#update-a-team-legacy">Update a team (Legacy) Documentation</a>
     */
    @Deprecated
    public ResponseEntity<TeamFull> teamsUpdateLegacyWithHttpInfo(TeamsTeamIdBody body, Integer teamId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling teamsUpdateLegacy");
        }
        // verify the required parameter 'teamId' is set
        if (teamId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'teamId' when calling teamsUpdateLegacy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("team_id", teamId);
        String localVarPath = UriComponentsBuilder.fromPath("/teams/{team_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<TeamFull> returnType = new ParameterizedTypeReference<TeamFull>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
