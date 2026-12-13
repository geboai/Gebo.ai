package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.ActionsArtifactAndLogRetention;
import ai.gebo.github.client.model.ActionsArtifactAndLogRetentionResponse;
import ai.gebo.github.client.model.ActionsCacheList;
import ai.gebo.github.client.model.ActionsCacheRetentionLimitForEnterprise;
import ai.gebo.github.client.model.ActionsCacheRetentionLimitForOrganization;
import ai.gebo.github.client.model.ActionsCacheRetentionLimitForRepository;
import ai.gebo.github.client.model.ActionsCacheStorageLimitForEnterprise;
import ai.gebo.github.client.model.ActionsCacheStorageLimitForOrganization;
import ai.gebo.github.client.model.ActionsCacheStorageLimitForRepository;
import ai.gebo.github.client.model.ActionsCacheUsageByRepository;
import ai.gebo.github.client.model.ActionsCacheUsageOrgEnterprise;
import ai.gebo.github.client.model.ActionsForkPrContributorApproval;
import ai.gebo.github.client.model.ActionsForkPrWorkflowsPrivateRepos;
import ai.gebo.github.client.model.ActionsForkPrWorkflowsPrivateReposRequest;
import ai.gebo.github.client.model.ActionsGetDefaultWorkflowPermissions;
import ai.gebo.github.client.model.ActionsHostedRunner;
import ai.gebo.github.client.model.ActionsHostedRunnerCustomImage;
import ai.gebo.github.client.model.ActionsHostedRunnerCustomImageVersion;
import ai.gebo.github.client.model.ActionsHostedRunnerLimits;
import ai.gebo.github.client.model.ActionsHostedrunnersBody;
import ai.gebo.github.client.model.ActionsOIDCSubjectCustomizationForARepository;
import ai.gebo.github.client.model.ActionsOrganizationPermissions;
import ai.gebo.github.client.model.ActionsPermissionsBody;
import ai.gebo.github.client.model.ActionsPermissionsBody1;
import ai.gebo.github.client.model.ActionsPoliciesBody;
import ai.gebo.github.client.model.ActionsPoliciesBody1;
import ai.gebo.github.client.model.ActionsPolicy;
import ai.gebo.github.client.model.ActionsPublicKey;
import ai.gebo.github.client.model.ActionsRepositoryPermissions;
import ai.gebo.github.client.model.ActionsRunnergroupsBody;
import ai.gebo.github.client.model.ActionsSecret;
import ai.gebo.github.client.model.ActionsSetDefaultWorkflowPermissions;
import ai.gebo.github.client.model.ActionsVariable;
import ai.gebo.github.client.model.ActionsVariablesBody;
import ai.gebo.github.client.model.ActionsVariablesBody1;
import ai.gebo.github.client.model.ActionsWorkflowAccessToRepository;
import ai.gebo.github.client.model.Artifact;
import ai.gebo.github.client.model.AuthenticationToken;
import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.ConcurrencyGroup;
import ai.gebo.github.client.model.ConcurrencyGroupList;
import ai.gebo.github.client.model.ConcurrencyGroupRunList;
import java.util.Date;
import ai.gebo.github.client.model.Deployment;
import ai.gebo.github.client.model.EmptyObject;
import ai.gebo.github.client.model.EnvironmentApprovals;
import ai.gebo.github.client.model.EnvironmentNameVariablesBody;
import ai.gebo.github.client.model.HostedrunnersHostedRunnerIdBody;
import ai.gebo.github.client.model.InlineResponse2001;
import ai.gebo.github.client.model.InlineResponse20010;
import ai.gebo.github.client.model.InlineResponse20011;
import ai.gebo.github.client.model.InlineResponse20012;
import ai.gebo.github.client.model.InlineResponse20013;
import ai.gebo.github.client.model.InlineResponse20014;
import ai.gebo.github.client.model.InlineResponse20015;
import ai.gebo.github.client.model.InlineResponse20016;
import ai.gebo.github.client.model.InlineResponse20017;
import ai.gebo.github.client.model.InlineResponse20018;
import ai.gebo.github.client.model.InlineResponse20019;
import ai.gebo.github.client.model.InlineResponse2002;
import ai.gebo.github.client.model.InlineResponse20020;
import ai.gebo.github.client.model.InlineResponse2003;
import ai.gebo.github.client.model.InlineResponse20031;
import ai.gebo.github.client.model.InlineResponse20032;
import ai.gebo.github.client.model.InlineResponse20033;
import ai.gebo.github.client.model.InlineResponse20034;
import ai.gebo.github.client.model.InlineResponse20035;
import ai.gebo.github.client.model.InlineResponse20036;
import ai.gebo.github.client.model.InlineResponse2004;
import ai.gebo.github.client.model.InlineResponse2005;
import ai.gebo.github.client.model.InlineResponse2006;
import ai.gebo.github.client.model.InlineResponse2007;
import ai.gebo.github.client.model.InlineResponse2008;
import ai.gebo.github.client.model.InlineResponse2009;
import ai.gebo.github.client.model.InlineResponse2011;
import ai.gebo.github.client.model.Job;
import ai.gebo.github.client.model.JobIdRerunBody;
import ai.gebo.github.client.model.NameRepositoriesBody;
import ai.gebo.github.client.model.OidcCustomSubRepo;
import ai.gebo.github.client.model.OrganizationActionsSecret;
import ai.gebo.github.client.model.OrganizationActionsVariable;
import ai.gebo.github.client.model.PendingDeployment;
import ai.gebo.github.client.model.PermissionsRepositoriesBody;
import ai.gebo.github.client.model.PermissionsSelfhostedrunnersBody;
import ai.gebo.github.client.model.PoliciesPolicyIdBody;
import ai.gebo.github.client.model.PoliciesPolicyIdBody1;
import ai.gebo.github.client.model.RunIdDeploymentProtectionRuleBody;
import ai.gebo.github.client.model.RunIdPendingDeploymentsBody;
import ai.gebo.github.client.model.RunIdRerunBody;
import ai.gebo.github.client.model.RunIdRerunfailedjobsBody;
import ai.gebo.github.client.model.Runner;
import ai.gebo.github.client.model.RunnerApplication;
import ai.gebo.github.client.model.RunnerGroupIdRepositoriesBody;
import ai.gebo.github.client.model.RunnerGroupIdRunnersBody;
import ai.gebo.github.client.model.RunnerGroupsOrg;
import ai.gebo.github.client.model.RunnerIdLabelsBody;
import ai.gebo.github.client.model.RunnerIdLabelsBody1;
import ai.gebo.github.client.model.RunnerIdLabelsBody2;
import ai.gebo.github.client.model.RunnerIdLabelsBody3;
import ai.gebo.github.client.model.RunnergroupsRunnerGroupIdBody;
import ai.gebo.github.client.model.RunnersGeneratejitconfigBody;
import ai.gebo.github.client.model.RunnersGeneratejitconfigBody1;
import ai.gebo.github.client.model.SecretNameRepositoriesBody;
import ai.gebo.github.client.model.SecretsSecretNameBody;
import ai.gebo.github.client.model.SecretsSecretNameBody1;
import ai.gebo.github.client.model.SecretsSecretNameBody2;
import ai.gebo.github.client.model.SelectedActions;
import ai.gebo.github.client.model.SelfHostedRunnersSettings;
import ai.gebo.github.client.model.SelfhostedrunnersRepositoriesBody;
import ai.gebo.github.client.model.ValidationError;
import ai.gebo.github.client.model.ValidationErrorSimple;
import ai.gebo.github.client.model.VariablesNameBody;
import ai.gebo.github.client.model.VariablesNameBody1;
import ai.gebo.github.client.model.VariablesNameBody2;
import ai.gebo.github.client.model.Workflow;
import ai.gebo.github.client.model.WorkflowDispatchResponse;
import ai.gebo.github.client.model.WorkflowId;
import ai.gebo.github.client.model.WorkflowIdDispatchesBody;
import ai.gebo.github.client.model.WorkflowRun;
import ai.gebo.github.client.model.WorkflowRunUsage;
import ai.gebo.github.client.model.WorkflowUsage;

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

public class ActionsApi {
    private ApiClient apiClient;

     public ActionsApi() {
        this(new ApiClient());
    }
    public ActionsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Add custom labels to a self-hosted runner for an organization
     * Adds custom labels to a self-hosted runner configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#add-custom-labels-to-a-self-hosted-runner-for-an-organization">Add custom labels to a self-hosted runner for an organization Documentation</a>
     */
    public InlineResponse20017 actionsAddCustomLabelsToSelfHostedRunnerForOrg(RunnerIdLabelsBody1 body, String org, Integer runnerId) throws RestClientException {
        return actionsAddCustomLabelsToSelfHostedRunnerForOrgWithHttpInfo(body, org, runnerId).getBody();
    }

    /**
     * Add custom labels to a self-hosted runner for an organization
     * Adds custom labels to a self-hosted runner configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#add-custom-labels-to-a-self-hosted-runner-for-an-organization">Add custom labels to a self-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsAddCustomLabelsToSelfHostedRunnerForOrgWithHttpInfo(RunnerIdLabelsBody1 body, String org, Integer runnerId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsAddCustomLabelsToSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsAddCustomLabelsToSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsAddCustomLabelsToSelfHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/{runner_id}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add custom labels to a self-hosted runner for a repository
     * Adds custom labels to a self-hosted runner configured in a repository.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#add-custom-labels-to-a-self-hosted-runner-for-a-repository">Add custom labels to a self-hosted runner for a repository Documentation</a>
     */
    public InlineResponse20017 actionsAddCustomLabelsToSelfHostedRunnerForRepo(RunnerIdLabelsBody3 body, String owner, String repo, Integer runnerId) throws RestClientException {
        return actionsAddCustomLabelsToSelfHostedRunnerForRepoWithHttpInfo(body, owner, repo, runnerId).getBody();
    }

    /**
     * Add custom labels to a self-hosted runner for a repository
     * Adds custom labels to a self-hosted runner configured in a repository.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#add-custom-labels-to-a-self-hosted-runner-for-a-repository">Add custom labels to a self-hosted runner for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsAddCustomLabelsToSelfHostedRunnerForRepoWithHttpInfo(RunnerIdLabelsBody3 body, String owner, String repo, Integer runnerId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsAddCustomLabelsToSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsAddCustomLabelsToSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsAddCustomLabelsToSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsAddCustomLabelsToSelfHostedRunnerForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/{runner_id}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add repository access to a self-hosted runner group in an organization
     * Adds a repository to the list of repositories that can access a self-hosted runner group. The runner group must have &#x60;visibility&#x60; set to &#x60;selected&#x60;. For more information, see \&quot;[Create a self-hosted runner group for an organization](#create-a-self-hosted-runner-group-for-an-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#add-repository-access-to-a-self-hosted-runner-group-in-an-organization">Add repository access to a self-hosted runner group in an organization Documentation</a>
     */
    public void actionsAddRepoAccessToSelfHostedRunnerGroupInOrg(String org, Integer runnerGroupId, Integer repositoryId) throws RestClientException {
        actionsAddRepoAccessToSelfHostedRunnerGroupInOrgWithHttpInfo(org, runnerGroupId, repositoryId);
    }

    /**
     * Add repository access to a self-hosted runner group in an organization
     * Adds a repository to the list of repositories that can access a self-hosted runner group. The runner group must have &#x60;visibility&#x60; set to &#x60;selected&#x60;. For more information, see \&quot;[Create a self-hosted runner group for an organization](#create-a-self-hosted-runner-group-for-an-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#add-repository-access-to-a-self-hosted-runner-group-in-an-organization">Add repository access to a self-hosted runner group in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsAddRepoAccessToSelfHostedRunnerGroupInOrgWithHttpInfo(String org, Integer runnerGroupId, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsAddRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsAddRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsAddRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Add selected repository to an organization secret
     * Adds a repository to an organization secret when the &#x60;visibility&#x60; for repository access is set to &#x60;selected&#x60;. For more information about setting the visibility, see [Create or update an organization secret](https://docs.github.com/rest/actions/secrets#create-or-update-an-organization-secret).  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - No Content when repository was added to the selected list
     * <p><b>409</b> - Conflict when visibility type is not set to selected
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @param repositoryId  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#add-selected-repository-to-an-organization-secret">Add selected repository to an organization secret Documentation</a>
     */
    public void actionsAddSelectedRepoToOrgSecret(String org, String secretName, Integer repositoryId) throws RestClientException {
        actionsAddSelectedRepoToOrgSecretWithHttpInfo(org, secretName, repositoryId);
    }

    /**
     * Add selected repository to an organization secret
     * Adds a repository to an organization secret when the &#x60;visibility&#x60; for repository access is set to &#x60;selected&#x60;. For more information about setting the visibility, see [Create or update an organization secret](https://docs.github.com/rest/actions/secrets#create-or-update-an-organization-secret).  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - No Content when repository was added to the selected list
     * <p><b>409</b> - Conflict when visibility type is not set to selected
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @param repositoryId  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#add-selected-repository-to-an-organization-secret">Add selected repository to an organization secret Documentation</a>
     */
    public ResponseEntity<Void> actionsAddSelectedRepoToOrgSecretWithHttpInfo(String org, String secretName, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsAddSelectedRepoToOrgSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsAddSelectedRepoToOrgSecret");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsAddSelectedRepoToOrgSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("secret_name", secretName);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets/{secret_name}/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Add selected repository to an organization variable
     * Adds a repository to an organization variable that is available to selected repositories. Organization variables that are available to selected repositories have their &#x60;visibility&#x60; field set to &#x60;selected&#x60;.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>409</b> - Response when the visibility of the variable is not set to &#x60;selected&#x60;
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param repositoryId  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#add-selected-repository-to-an-organization-variable">Add selected repository to an organization variable Documentation</a>
     */
    public void actionsAddSelectedRepoToOrgVariable(String org, String name, Integer repositoryId) throws RestClientException {
        actionsAddSelectedRepoToOrgVariableWithHttpInfo(org, name, repositoryId);
    }

    /**
     * Add selected repository to an organization variable
     * Adds a repository to an organization variable that is available to selected repositories. Organization variables that are available to selected repositories have their &#x60;visibility&#x60; field set to &#x60;selected&#x60;.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>409</b> - Response when the visibility of the variable is not set to &#x60;selected&#x60;
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param repositoryId  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#add-selected-repository-to-an-organization-variable">Add selected repository to an organization variable Documentation</a>
     */
    public ResponseEntity<Void> actionsAddSelectedRepoToOrgVariableWithHttpInfo(String org, String name, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsAddSelectedRepoToOrgVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsAddSelectedRepoToOrgVariable");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsAddSelectedRepoToOrgVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("name", name);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables/{name}/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Add a self-hosted runner to a group for an organization
     * Adds a self-hosted runner to a runner group configured in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#add-a-self-hosted-runner-to-a-group-for-an-organization">Add a self-hosted runner to a group for an organization Documentation</a>
     */
    public void actionsAddSelfHostedRunnerToGroupForOrg(String org, Integer runnerGroupId, Integer runnerId) throws RestClientException {
        actionsAddSelfHostedRunnerToGroupForOrgWithHttpInfo(org, runnerGroupId, runnerId);
    }

    /**
     * Add a self-hosted runner to a group for an organization
     * Adds a self-hosted runner to a runner group configured in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#add-a-self-hosted-runner-to-a-group-for-an-organization">Add a self-hosted runner to a group for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsAddSelfHostedRunnerToGroupForOrgWithHttpInfo(String org, Integer runnerGroupId, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsAddSelfHostedRunnerToGroupForOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsAddSelfHostedRunnerToGroupForOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsAddSelfHostedRunnerToGroupForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/runners/{runner_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Approve a workflow run for a fork pull request
     * Approves a workflow run for a pull request from a public fork of a first time contributor. For more information, see [\&quot;Approving workflow runs from public forks](https://docs.github.com/actions/managing-workflow-runs/approving-workflow-runs-from-public-forks).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#approve-a-workflow-run-for-a-fork-pull-request">Approve a workflow run for a fork pull request Documentation</a>
     */
    public EmptyObject actionsApproveWorkflowRun(String owner, String repo, Integer runId) throws RestClientException {
        return actionsApproveWorkflowRunWithHttpInfo(owner, repo, runId).getBody();
    }

    /**
     * Approve a workflow run for a fork pull request
     * Approves a workflow run for a pull request from a public fork of a first time contributor. For more information, see [\&quot;Approving workflow runs from public forks](https://docs.github.com/actions/managing-workflow-runs/approving-workflow-runs-from-public-forks).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#approve-a-workflow-run-for-a-fork-pull-request">Approve a workflow run for a fork pull request Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsApproveWorkflowRunWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsApproveWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsApproveWorkflowRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsApproveWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/approve").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Cancel a workflow run
     * Cancels a workflow run using its &#x60;id&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>202</b> - Response
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#cancel-a-workflow-run">Cancel a workflow run Documentation</a>
     */
    public EmptyObject actionsCancelWorkflowRun(String owner, String repo, Integer runId) throws RestClientException {
        return actionsCancelWorkflowRunWithHttpInfo(owner, repo, runId).getBody();
    }

    /**
     * Cancel a workflow run
     * Cancels a workflow run using its &#x60;id&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>202</b> - Response
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#cancel-a-workflow-run">Cancel a workflow run Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsCancelWorkflowRunWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCancelWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCancelWorkflowRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsCancelWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/cancel").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an environment variable
     * Create an environment variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#create-an-environment-variable">Create an environment variable Documentation</a>
     */
    public EmptyObject actionsCreateEnvironmentVariable(EnvironmentNameVariablesBody body, String owner, String repo, String environmentName) throws RestClientException {
        return actionsCreateEnvironmentVariableWithHttpInfo(body, owner, repo, environmentName).getBody();
    }

    /**
     * Create an environment variable
     * Create an environment variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#create-an-environment-variable">Create an environment variable Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsCreateEnvironmentVariableWithHttpInfo(EnvironmentNameVariablesBody body, String owner, String repo, String environmentName) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateEnvironmentVariable");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCreateEnvironmentVariable");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCreateEnvironmentVariable");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsCreateEnvironmentVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("environment_name", environmentName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/variables").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a GitHub-hosted runner for an organization
     * Creates a GitHub-hosted runner for an organization. OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsHostedRunner
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#create-a-github-hosted-runner-for-an-organization">Create a GitHub-hosted runner for an organization Documentation</a>
     */
    public ActionsHostedRunner actionsCreateHostedRunnerForOrg(ActionsHostedrunnersBody body, String org) throws RestClientException {
        return actionsCreateHostedRunnerForOrgWithHttpInfo(body, org).getBody();
    }

    /**
     * Create a GitHub-hosted runner for an organization
     * Creates a GitHub-hosted runner for an organization. OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsHostedRunner&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#create-a-github-hosted-runner-for-an-organization">Create a GitHub-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<ActionsHostedRunner> actionsCreateHostedRunnerForOrgWithHttpInfo(ActionsHostedrunnersBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateHostedRunnerForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsCreateHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsHostedRunner> returnType = new ParameterizedTypeReference<ActionsHostedRunner>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create or update an environment secret
     * Creates or updates an environment secret with an encrypted value. Encrypt your secret using [LibSodium](https://libsodium.gitbook.io/doc/bindings_for_other_languages). For more information, see \&quot;[Encrypting secrets for the REST API](https://docs.github.com/rest/guides/encrypting-secrets-for-the-rest-api).\&quot;  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response when creating a secret
     * <p><b>204</b> - Response when updating a secret
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param secretName The name of the secret. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#create-or-update-an-environment-secret">Create or update an environment secret Documentation</a>
     */
    public EmptyObject actionsCreateOrUpdateEnvironmentSecret(SecretsSecretNameBody2 body, String owner, String repo, String environmentName, String secretName) throws RestClientException {
        return actionsCreateOrUpdateEnvironmentSecretWithHttpInfo(body, owner, repo, environmentName, secretName).getBody();
    }

    /**
     * Create or update an environment secret
     * Creates or updates an environment secret with an encrypted value. Encrypt your secret using [LibSodium](https://libsodium.gitbook.io/doc/bindings_for_other_languages). For more information, see \&quot;[Encrypting secrets for the REST API](https://docs.github.com/rest/guides/encrypting-secrets-for-the-rest-api).\&quot;  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response when creating a secret
     * <p><b>204</b> - Response when updating a secret
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#create-or-update-an-environment-secret">Create or update an environment secret Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsCreateOrUpdateEnvironmentSecretWithHttpInfo(SecretsSecretNameBody2 body, String owner, String repo, String environmentName, String secretName) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateOrUpdateEnvironmentSecret");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCreateOrUpdateEnvironmentSecret");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCreateOrUpdateEnvironmentSecret");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsCreateOrUpdateEnvironmentSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsCreateOrUpdateEnvironmentSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("environment_name", environmentName);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create or update an organization secret
     * Creates or updates an organization secret with an encrypted value. Encrypt your secret using [LibSodium](https://libsodium.gitbook.io/doc/bindings_for_other_languages). For more information, see \&quot;[Encrypting secrets for the REST API](https://docs.github.com/rest/guides/encrypting-secrets-for-the-rest-api).\&quot;  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response when creating a secret
     * <p><b>204</b> - Response when updating a secret
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#create-or-update-an-organization-secret">Create or update an organization secret Documentation</a>
     */
    public EmptyObject actionsCreateOrUpdateOrgSecret(SecretsSecretNameBody body, String org, String secretName) throws RestClientException {
        return actionsCreateOrUpdateOrgSecretWithHttpInfo(body, org, secretName).getBody();
    }

    /**
     * Create or update an organization secret
     * Creates or updates an organization secret with an encrypted value. Encrypt your secret using [LibSodium](https://libsodium.gitbook.io/doc/bindings_for_other_languages). For more information, see \&quot;[Encrypting secrets for the REST API](https://docs.github.com/rest/guides/encrypting-secrets-for-the-rest-api).\&quot;  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response when creating a secret
     * <p><b>204</b> - Response when updating a secret
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#create-or-update-an-organization-secret">Create or update an organization secret Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsCreateOrUpdateOrgSecretWithHttpInfo(SecretsSecretNameBody body, String org, String secretName) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateOrUpdateOrgSecret");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsCreateOrUpdateOrgSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsCreateOrUpdateOrgSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create or update a repository secret
     * Creates or updates a repository secret with an encrypted value. Encrypt your secret using [LibSodium](https://libsodium.gitbook.io/doc/bindings_for_other_languages). For more information, see \&quot;[Encrypting secrets for the REST API](https://docs.github.com/rest/guides/encrypting-secrets-for-the-rest-api).\&quot;  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response when creating a secret
     * <p><b>204</b> - Response when updating a secret
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#create-or-update-a-repository-secret">Create or update a repository secret Documentation</a>
     */
    public EmptyObject actionsCreateOrUpdateRepoSecret(SecretsSecretNameBody1 body, String owner, String repo, String secretName) throws RestClientException {
        return actionsCreateOrUpdateRepoSecretWithHttpInfo(body, owner, repo, secretName).getBody();
    }

    /**
     * Create or update a repository secret
     * Creates or updates a repository secret with an encrypted value. Encrypt your secret using [LibSodium](https://libsodium.gitbook.io/doc/bindings_for_other_languages). For more information, see \&quot;[Encrypting secrets for the REST API](https://docs.github.com/rest/guides/encrypting-secrets-for-the-rest-api).\&quot;  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response when creating a secret
     * <p><b>204</b> - Response when updating a secret
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#create-or-update-a-repository-secret">Create or update a repository secret Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsCreateOrUpdateRepoSecretWithHttpInfo(SecretsSecretNameBody1 body, String owner, String repo, String secretName) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateOrUpdateRepoSecret");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCreateOrUpdateRepoSecret");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCreateOrUpdateRepoSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsCreateOrUpdateRepoSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an organization Actions policy
     * Create an Actions policy for an organization. Omitting &#x60;workflow_path&#x60; targets all workflows without storing an explicit condition.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * @param body Request body (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsPolicy
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#create-an-organization-actions-policy">Create an organization Actions policy Documentation</a>
     */
    public ActionsPolicy actionsCreateOrgActionsPolicy(ActionsPoliciesBody body, String org) throws RestClientException {
        return actionsCreateOrgActionsPolicyWithHttpInfo(body, org).getBody();
    }

    /**
     * Create an organization Actions policy
     * Create an Actions policy for an organization. Omitting &#x60;workflow_path&#x60; targets all workflows without storing an explicit condition.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * @param body Request body (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsPolicy&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#create-an-organization-actions-policy">Create an organization Actions policy Documentation</a>
     */
    public ResponseEntity<ActionsPolicy> actionsCreateOrgActionsPolicyWithHttpInfo(ActionsPoliciesBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateOrgActionsPolicy");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsCreateOrgActionsPolicy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/policies").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPolicy> returnType = new ParameterizedTypeReference<ActionsPolicy>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create an organization variable
     * Creates an organization variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response when creating a variable
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#create-an-organization-variable">Create an organization variable Documentation</a>
     */
    public EmptyObject actionsCreateOrgVariable(ActionsVariablesBody body, String org) throws RestClientException {
        return actionsCreateOrgVariableWithHttpInfo(body, org).getBody();
    }

    /**
     * Create an organization variable
     * Creates an organization variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response when creating a variable
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#create-an-organization-variable">Create an organization variable Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsCreateOrgVariableWithHttpInfo(ActionsVariablesBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateOrgVariable");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsCreateOrgVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a registration token for an organization
     * Returns a token that you can pass to the &#x60;config&#x60; script. The token expires after one hour.  For example, you can replace &#x60;TOKEN&#x60; in the following example with the registration token provided by this endpoint to configure your self-hosted runner:  &#x60;&#x60;&#x60; ./config.sh --url https://github.com/octo-org --token TOKEN &#x60;&#x60;&#x60;  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return AuthenticationToken
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-a-registration-token-for-an-organization">Create a registration token for an organization Documentation</a>
     */
    public AuthenticationToken actionsCreateRegistrationTokenForOrg(String org) throws RestClientException {
        return actionsCreateRegistrationTokenForOrgWithHttpInfo(org).getBody();
    }

    /**
     * Create a registration token for an organization
     * Returns a token that you can pass to the &#x60;config&#x60; script. The token expires after one hour.  For example, you can replace &#x60;TOKEN&#x60; in the following example with the registration token provided by this endpoint to configure your self-hosted runner:  &#x60;&#x60;&#x60; ./config.sh --url https://github.com/octo-org --token TOKEN &#x60;&#x60;&#x60;  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;AuthenticationToken&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-a-registration-token-for-an-organization">Create a registration token for an organization Documentation</a>
     */
    public ResponseEntity<AuthenticationToken> actionsCreateRegistrationTokenForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsCreateRegistrationTokenForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/registration-token").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<AuthenticationToken> returnType = new ParameterizedTypeReference<AuthenticationToken>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a registration token for a repository
     * Returns a token that you can pass to the &#x60;config&#x60; script. The token expires after one hour.  For example, you can replace &#x60;TOKEN&#x60; in the following example with the registration token provided by this endpoint to configure your self-hosted runner:  &#x60;&#x60;&#x60; ./config.sh --url https://github.com/octo-org --token TOKEN &#x60;&#x60;&#x60;  Authenticated users must have admin access to the repository to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return AuthenticationToken
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-a-registration-token-for-a-repository">Create a registration token for a repository Documentation</a>
     */
    public AuthenticationToken actionsCreateRegistrationTokenForRepo(String owner, String repo) throws RestClientException {
        return actionsCreateRegistrationTokenForRepoWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Create a registration token for a repository
     * Returns a token that you can pass to the &#x60;config&#x60; script. The token expires after one hour.  For example, you can replace &#x60;TOKEN&#x60; in the following example with the registration token provided by this endpoint to configure your self-hosted runner:  &#x60;&#x60;&#x60; ./config.sh --url https://github.com/octo-org --token TOKEN &#x60;&#x60;&#x60;  Authenticated users must have admin access to the repository to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;AuthenticationToken&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-a-registration-token-for-a-repository">Create a registration token for a repository Documentation</a>
     */
    public ResponseEntity<AuthenticationToken> actionsCreateRegistrationTokenForRepoWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCreateRegistrationTokenForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCreateRegistrationTokenForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/registration-token").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<AuthenticationToken> returnType = new ParameterizedTypeReference<AuthenticationToken>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a remove token for an organization
     * Returns a token that you can pass to the &#x60;config&#x60; script to remove a self-hosted runner from an organization. The token expires after one hour.  For example, you can replace &#x60;TOKEN&#x60; in the following example with the registration token provided by this endpoint to remove your self-hosted runner from an organization:  &#x60;&#x60;&#x60; ./config.sh remove --token TOKEN &#x60;&#x60;&#x60;  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return AuthenticationToken
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-a-remove-token-for-an-organization">Create a remove token for an organization Documentation</a>
     */
    public AuthenticationToken actionsCreateRemoveTokenForOrg(String org) throws RestClientException {
        return actionsCreateRemoveTokenForOrgWithHttpInfo(org).getBody();
    }

    /**
     * Create a remove token for an organization
     * Returns a token that you can pass to the &#x60;config&#x60; script to remove a self-hosted runner from an organization. The token expires after one hour.  For example, you can replace &#x60;TOKEN&#x60; in the following example with the registration token provided by this endpoint to remove your self-hosted runner from an organization:  &#x60;&#x60;&#x60; ./config.sh remove --token TOKEN &#x60;&#x60;&#x60;  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;AuthenticationToken&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-a-remove-token-for-an-organization">Create a remove token for an organization Documentation</a>
     */
    public ResponseEntity<AuthenticationToken> actionsCreateRemoveTokenForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsCreateRemoveTokenForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/remove-token").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<AuthenticationToken> returnType = new ParameterizedTypeReference<AuthenticationToken>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a remove token for a repository
     * Returns a token that you can pass to the &#x60;config&#x60; script to remove a self-hosted runner from an repository. The token expires after one hour.  For example, you can replace &#x60;TOKEN&#x60; in the following example with the registration token provided by this endpoint to remove your self-hosted runner from an organization:  &#x60;&#x60;&#x60; ./config.sh remove --token TOKEN &#x60;&#x60;&#x60;  Authenticated users must have admin access to the repository to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return AuthenticationToken
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-a-remove-token-for-a-repository">Create a remove token for a repository Documentation</a>
     */
    public AuthenticationToken actionsCreateRemoveTokenForRepo(String owner, String repo) throws RestClientException {
        return actionsCreateRemoveTokenForRepoWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Create a remove token for a repository
     * Returns a token that you can pass to the &#x60;config&#x60; script to remove a self-hosted runner from an repository. The token expires after one hour.  For example, you can replace &#x60;TOKEN&#x60; in the following example with the registration token provided by this endpoint to remove your self-hosted runner from an organization:  &#x60;&#x60;&#x60; ./config.sh remove --token TOKEN &#x60;&#x60;&#x60;  Authenticated users must have admin access to the repository to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;AuthenticationToken&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-a-remove-token-for-a-repository">Create a remove token for a repository Documentation</a>
     */
    public ResponseEntity<AuthenticationToken> actionsCreateRemoveTokenForRepoWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCreateRemoveTokenForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCreateRemoveTokenForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/remove-token").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<AuthenticationToken> returnType = new ParameterizedTypeReference<AuthenticationToken>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a repository Actions policy
     * Create an Actions policy for a repository. Omitting &#x60;workflow_path&#x60; targets all workflows without storing an explicit condition.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * @param body Request body (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsPolicy
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#create-a-repository-actions-policy">Create a repository Actions policy Documentation</a>
     */
    public ActionsPolicy actionsCreateRepoActionsPolicy(ActionsPoliciesBody1 body, String owner, String repo) throws RestClientException {
        return actionsCreateRepoActionsPolicyWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a repository Actions policy
     * Create an Actions policy for a repository. Omitting &#x60;workflow_path&#x60; targets all workflows without storing an explicit condition.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * @param body Request body (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsPolicy&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#create-a-repository-actions-policy">Create a repository Actions policy Documentation</a>
     */
    public ResponseEntity<ActionsPolicy> actionsCreateRepoActionsPolicyWithHttpInfo(ActionsPoliciesBody1 body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateRepoActionsPolicy");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCreateRepoActionsPolicy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCreateRepoActionsPolicy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/policies").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPolicy> returnType = new ParameterizedTypeReference<ActionsPolicy>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a repository variable
     * Creates a repository variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#create-a-repository-variable">Create a repository variable Documentation</a>
     */
    public EmptyObject actionsCreateRepoVariable(ActionsVariablesBody1 body, String owner, String repo) throws RestClientException {
        return actionsCreateRepoVariableWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a repository variable
     * Creates a repository variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#create-a-repository-variable">Create a repository variable Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsCreateRepoVariableWithHttpInfo(ActionsVariablesBody1 body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateRepoVariable");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCreateRepoVariable");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCreateRepoVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/variables").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a self-hosted runner group for an organization
     * Creates a new self-hosted runner group for an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return RunnerGroupsOrg
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#create-a-self-hosted-runner-group-for-an-organization">Create a self-hosted runner group for an organization Documentation</a>
     */
    public RunnerGroupsOrg actionsCreateSelfHostedRunnerGroupForOrg(ActionsRunnergroupsBody body, String org) throws RestClientException {
        return actionsCreateSelfHostedRunnerGroupForOrgWithHttpInfo(body, org).getBody();
    }

    /**
     * Create a self-hosted runner group for an organization
     * Creates a new self-hosted runner group for an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;RunnerGroupsOrg&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#create-a-self-hosted-runner-group-for-an-organization">Create a self-hosted runner group for an organization Documentation</a>
     */
    public ResponseEntity<RunnerGroupsOrg> actionsCreateSelfHostedRunnerGroupForOrgWithHttpInfo(ActionsRunnergroupsBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateSelfHostedRunnerGroupForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsCreateSelfHostedRunnerGroupForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<RunnerGroupsOrg> returnType = new ParameterizedTypeReference<RunnerGroupsOrg>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a workflow dispatch event
     * You can use this endpoint to manually trigger a GitHub Actions workflow run. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  You must configure your GitHub Actions workflow to run when the [&#x60;workflow_dispatch&#x60; webhook](/developers/webhooks-and-events/webhook-events-and-payloads#workflow_dispatch) event occurs. The &#x60;inputs&#x60; are configured in the workflow file. For more information about how to configure the &#x60;workflow_dispatch&#x60; event in the workflow file, see \&quot;[Events that trigger workflows](/actions/reference/events-that-trigger-workflows#workflow_dispatch).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Empty response when &#x60;return_run_details&#x60; parameter is &#x60;false&#x60;.
     * <p><b>200</b> - Response including the workflow run ID and URLs when &#x60;return_run_details&#x60; parameter is &#x60;true&#x60;.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @return WorkflowDispatchResponse
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#create-a-workflow-dispatch-event">Create a workflow dispatch event Documentation</a>
     */
    public WorkflowDispatchResponse actionsCreateWorkflowDispatch(WorkflowIdDispatchesBody body, String owner, String repo, WorkflowId workflowId) throws RestClientException {
        return actionsCreateWorkflowDispatchWithHttpInfo(body, owner, repo, workflowId).getBody();
    }

    /**
     * Create a workflow dispatch event
     * You can use this endpoint to manually trigger a GitHub Actions workflow run. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  You must configure your GitHub Actions workflow to run when the [&#x60;workflow_dispatch&#x60; webhook](/developers/webhooks-and-events/webhook-events-and-payloads#workflow_dispatch) event occurs. The &#x60;inputs&#x60; are configured in the workflow file. For more information about how to configure the &#x60;workflow_dispatch&#x60; event in the workflow file, see \&quot;[Events that trigger workflows](/actions/reference/events-that-trigger-workflows#workflow_dispatch).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Empty response when &#x60;return_run_details&#x60; parameter is &#x60;false&#x60;.
     * <p><b>200</b> - Response including the workflow run ID and URLs when &#x60;return_run_details&#x60; parameter is &#x60;true&#x60;.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @return ResponseEntity&lt;WorkflowDispatchResponse&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#create-a-workflow-dispatch-event">Create a workflow dispatch event Documentation</a>
     */
    public ResponseEntity<WorkflowDispatchResponse> actionsCreateWorkflowDispatchWithHttpInfo(WorkflowIdDispatchesBody body, String owner, String repo, WorkflowId workflowId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsCreateWorkflowDispatch");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsCreateWorkflowDispatch");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsCreateWorkflowDispatch");
        }
        // verify the required parameter 'workflowId' is set
        if (workflowId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'workflowId' when calling actionsCreateWorkflowDispatch");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("workflow_id", workflowId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/workflows/{workflow_id}/dispatches").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<WorkflowDispatchResponse> returnType = new ParameterizedTypeReference<WorkflowDispatchResponse>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete a GitHub Actions cache for a repository (using a cache ID)
     * Deletes a GitHub Actions cache for a repository, using a cache ID.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param cacheId The unique identifier of the GitHub Actions cache. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#delete-a-github-actions-cache-for-a-repository-using-a-cache-id">Delete a GitHub Actions cache for a repository (using a cache ID) Documentation</a>
     */
    public void actionsDeleteActionsCacheById(String owner, String repo, Integer cacheId) throws RestClientException {
        actionsDeleteActionsCacheByIdWithHttpInfo(owner, repo, cacheId);
    }

    /**
     * Delete a GitHub Actions cache for a repository (using a cache ID)
     * Deletes a GitHub Actions cache for a repository, using a cache ID.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param cacheId The unique identifier of the GitHub Actions cache. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#delete-a-github-actions-cache-for-a-repository-using-a-cache-id">Delete a GitHub Actions cache for a repository (using a cache ID) Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteActionsCacheByIdWithHttpInfo(String owner, String repo, Integer cacheId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteActionsCacheById");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteActionsCacheById");
        }
        // verify the required parameter 'cacheId' is set
        if (cacheId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'cacheId' when calling actionsDeleteActionsCacheById");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("cache_id", cacheId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/caches/{cache_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete GitHub Actions caches for a repository (using a cache key)
     * Deletes one or more GitHub Actions caches for a repository, using a complete cache key. By default, all caches that match the provided key are deleted, but you can optionally provide a Git ref to restrict deletions to caches that match both the provided key and the Git ref.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param key A key for identifying the cache. (required)
     * @param ref The full Git reference for narrowing down the cache. The &#x60;ref&#x60; for a branch should be formatted as &#x60;refs/heads/&lt;branch name&gt;&#x60;. To reference a pull request use &#x60;refs/pull/&lt;number&gt;/merge&#x60;. (optional)
     * @return ActionsCacheList
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#delete-github-actions-caches-for-a-repository-using-a-cache-key">Delete GitHub Actions caches for a repository (using a cache key) Documentation</a>
     */
    public ActionsCacheList actionsDeleteActionsCacheByKey(String owner, String repo, String key, String ref) throws RestClientException {
        return actionsDeleteActionsCacheByKeyWithHttpInfo(owner, repo, key, ref).getBody();
    }

    /**
     * Delete GitHub Actions caches for a repository (using a cache key)
     * Deletes one or more GitHub Actions caches for a repository, using a complete cache key. By default, all caches that match the provided key are deleted, but you can optionally provide a Git ref to restrict deletions to caches that match both the provided key and the Git ref.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param key A key for identifying the cache. (required)
     * @param ref The full Git reference for narrowing down the cache. The &#x60;ref&#x60; for a branch should be formatted as &#x60;refs/heads/&lt;branch name&gt;&#x60;. To reference a pull request use &#x60;refs/pull/&lt;number&gt;/merge&#x60;. (optional)
     * @return ResponseEntity&lt;ActionsCacheList&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#delete-github-actions-caches-for-a-repository-using-a-cache-key">Delete GitHub Actions caches for a repository (using a cache key) Documentation</a>
     */
    public ResponseEntity<ActionsCacheList> actionsDeleteActionsCacheByKeyWithHttpInfo(String owner, String repo, String key, String ref) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteActionsCacheByKey");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteActionsCacheByKey");
        }
        // verify the required parameter 'key' is set
        if (key == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'key' when calling actionsDeleteActionsCacheByKey");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/caches").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "ref", ref));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ActionsCacheList> returnType = new ParameterizedTypeReference<ActionsCacheList>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete an artifact
     * Deletes an artifact for a workflow run. OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param artifactId The unique identifier of the artifact. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#delete-an-artifact">Delete an artifact Documentation</a>
     */
    public void actionsDeleteArtifact(String owner, String repo, Integer artifactId) throws RestClientException {
        actionsDeleteArtifactWithHttpInfo(owner, repo, artifactId);
    }

    /**
     * Delete an artifact
     * Deletes an artifact for a workflow run. OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param artifactId The unique identifier of the artifact. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#delete-an-artifact">Delete an artifact Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteArtifactWithHttpInfo(String owner, String repo, Integer artifactId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteArtifact");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteArtifact");
        }
        // verify the required parameter 'artifactId' is set
        if (artifactId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'artifactId' when calling actionsDeleteArtifact");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("artifact_id", artifactId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/artifacts/{artifact_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a custom image from the organization
     * Delete a custom image from the organization.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#delete-a-custom-image-from-the-organization">Delete a custom image from the organization Documentation</a>
     */
    public void actionsDeleteCustomImageFromOrg(String org, Integer imageDefinitionId) throws RestClientException {
        actionsDeleteCustomImageFromOrgWithHttpInfo(org, imageDefinitionId);
    }

    /**
     * Delete a custom image from the organization
     * Delete a custom image from the organization.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#delete-a-custom-image-from-the-organization">Delete a custom image from the organization Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteCustomImageFromOrgWithHttpInfo(String org, Integer imageDefinitionId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDeleteCustomImageFromOrg");
        }
        // verify the required parameter 'imageDefinitionId' is set
        if (imageDefinitionId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'imageDefinitionId' when calling actionsDeleteCustomImageFromOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("image_definition_id", imageDefinitionId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/images/custom/{image_definition_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an image version of custom image from the organization
     * Delete an image version of custom image from the organization.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @param version Version of a custom image (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#delete-an-image-version-of-custom-image-from-the-organization">Delete an image version of custom image from the organization Documentation</a>
     */
    public void actionsDeleteCustomImageVersionFromOrg(String org, Integer imageDefinitionId, String version) throws RestClientException {
        actionsDeleteCustomImageVersionFromOrgWithHttpInfo(org, imageDefinitionId, version);
    }

    /**
     * Delete an image version of custom image from the organization
     * Delete an image version of custom image from the organization.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @param version Version of a custom image (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#delete-an-image-version-of-custom-image-from-the-organization">Delete an image version of custom image from the organization Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteCustomImageVersionFromOrgWithHttpInfo(String org, Integer imageDefinitionId, String version) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDeleteCustomImageVersionFromOrg");
        }
        // verify the required parameter 'imageDefinitionId' is set
        if (imageDefinitionId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'imageDefinitionId' when calling actionsDeleteCustomImageVersionFromOrg");
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'version' when calling actionsDeleteCustomImageVersionFromOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("image_definition_id", imageDefinitionId);
        uriVariables.put("version", version);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/images/custom/{image_definition_id}/versions/{version}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an environment secret
     * Deletes a secret in an environment using the secret name.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Default response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param secretName The name of the secret. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#delete-an-environment-secret">Delete an environment secret Documentation</a>
     */
    public void actionsDeleteEnvironmentSecret(String owner, String repo, String environmentName, String secretName) throws RestClientException {
        actionsDeleteEnvironmentSecretWithHttpInfo(owner, repo, environmentName, secretName);
    }

    /**
     * Delete an environment secret
     * Deletes a secret in an environment using the secret name.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Default response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#delete-an-environment-secret">Delete an environment secret Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteEnvironmentSecretWithHttpInfo(String owner, String repo, String environmentName, String secretName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteEnvironmentSecret");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteEnvironmentSecret");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsDeleteEnvironmentSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsDeleteEnvironmentSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("environment_name", environmentName);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an environment variable
     * Deletes an environment variable using the variable name.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#delete-an-environment-variable">Delete an environment variable Documentation</a>
     */
    public void actionsDeleteEnvironmentVariable(String owner, String repo, String name, String environmentName) throws RestClientException {
        actionsDeleteEnvironmentVariableWithHttpInfo(owner, repo, name, environmentName);
    }

    /**
     * Delete an environment variable
     * Deletes an environment variable using the variable name.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#delete-an-environment-variable">Delete an environment variable Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteEnvironmentVariableWithHttpInfo(String owner, String repo, String name, String environmentName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteEnvironmentVariable");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteEnvironmentVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsDeleteEnvironmentVariable");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsDeleteEnvironmentVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("name", name);
        uriVariables.put("environment_name", environmentName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a GitHub-hosted runner for an organization
     * Deletes a GitHub-hosted runner for an organization.
     * <p><b>202</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hostedRunnerId Unique identifier of the GitHub-hosted runner. (required)
     * @return ActionsHostedRunner
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#delete-a-github-hosted-runner-for-an-organization">Delete a GitHub-hosted runner for an organization Documentation</a>
     */
    public ActionsHostedRunner actionsDeleteHostedRunnerForOrg(String org, Integer hostedRunnerId) throws RestClientException {
        return actionsDeleteHostedRunnerForOrgWithHttpInfo(org, hostedRunnerId).getBody();
    }

    /**
     * Delete a GitHub-hosted runner for an organization
     * Deletes a GitHub-hosted runner for an organization.
     * <p><b>202</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hostedRunnerId Unique identifier of the GitHub-hosted runner. (required)
     * @return ResponseEntity&lt;ActionsHostedRunner&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#delete-a-github-hosted-runner-for-an-organization">Delete a GitHub-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<ActionsHostedRunner> actionsDeleteHostedRunnerForOrgWithHttpInfo(String org, Integer hostedRunnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDeleteHostedRunnerForOrg");
        }
        // verify the required parameter 'hostedRunnerId' is set
        if (hostedRunnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hostedRunnerId' when calling actionsDeleteHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hosted_runner_id", hostedRunnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/{hosted_runner_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsHostedRunner> returnType = new ParameterizedTypeReference<ActionsHostedRunner>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete an organization Actions policy
     * Delete an Actions policy for an organization.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#delete-an-organization-actions-policy">Delete an organization Actions policy Documentation</a>
     */
    public void actionsDeleteOrgActionsPolicy(String org, Integer policyId) throws RestClientException {
        actionsDeleteOrgActionsPolicyWithHttpInfo(org, policyId);
    }

    /**
     * Delete an organization Actions policy
     * Delete an Actions policy for an organization.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#delete-an-organization-actions-policy">Delete an organization Actions policy Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteOrgActionsPolicyWithHttpInfo(String org, Integer policyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDeleteOrgActionsPolicy");
        }
        // verify the required parameter 'policyId' is set
        if (policyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'policyId' when calling actionsDeleteOrgActionsPolicy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("policy_id", policyId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/policies/{policy_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an organization secret
     * Deletes a secret in an organization using the secret name.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#delete-an-organization-secret">Delete an organization secret Documentation</a>
     */
    public void actionsDeleteOrgSecret(String org, String secretName) throws RestClientException {
        actionsDeleteOrgSecretWithHttpInfo(org, secretName);
    }

    /**
     * Delete an organization secret
     * Deletes a secret in an organization using the secret name.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#delete-an-organization-secret">Delete an organization secret Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteOrgSecretWithHttpInfo(String org, String secretName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDeleteOrgSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsDeleteOrgSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete an organization variable
     * Deletes an organization variable using the variable name.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#delete-an-organization-variable">Delete an organization variable Documentation</a>
     */
    public void actionsDeleteOrgVariable(String org, String name) throws RestClientException {
        actionsDeleteOrgVariableWithHttpInfo(org, name);
    }

    /**
     * Delete an organization variable
     * Deletes an organization variable using the variable name.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#delete-an-organization-variable">Delete an organization variable Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteOrgVariableWithHttpInfo(String org, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDeleteOrgVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsDeleteOrgVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a repository Actions policy
     * Delete an Actions policy for a repository.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#delete-a-repository-actions-policy">Delete a repository Actions policy Documentation</a>
     */
    public void actionsDeleteRepoActionsPolicy(String owner, String repo, Integer policyId) throws RestClientException {
        actionsDeleteRepoActionsPolicyWithHttpInfo(owner, repo, policyId);
    }

    /**
     * Delete a repository Actions policy
     * Delete an Actions policy for a repository.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#delete-a-repository-actions-policy">Delete a repository Actions policy Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteRepoActionsPolicyWithHttpInfo(String owner, String repo, Integer policyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteRepoActionsPolicy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteRepoActionsPolicy");
        }
        // verify the required parameter 'policyId' is set
        if (policyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'policyId' when calling actionsDeleteRepoActionsPolicy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("policy_id", policyId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/policies/{policy_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a repository secret
     * Deletes a secret in a repository using the secret name.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#delete-a-repository-secret">Delete a repository secret Documentation</a>
     */
    public void actionsDeleteRepoSecret(String owner, String repo, String secretName) throws RestClientException {
        actionsDeleteRepoSecretWithHttpInfo(owner, repo, secretName);
    }

    /**
     * Delete a repository secret
     * Deletes a secret in a repository using the secret name.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#delete-a-repository-secret">Delete a repository secret Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteRepoSecretWithHttpInfo(String owner, String repo, String secretName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteRepoSecret");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteRepoSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsDeleteRepoSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a repository variable
     * Deletes a repository variable using the variable name.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#delete-a-repository-variable">Delete a repository variable Documentation</a>
     */
    public void actionsDeleteRepoVariable(String owner, String repo, String name) throws RestClientException {
        actionsDeleteRepoVariableWithHttpInfo(owner, repo, name);
    }

    /**
     * Delete a repository variable
     * Deletes a repository variable using the variable name.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#delete-a-repository-variable">Delete a repository variable Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteRepoVariableWithHttpInfo(String owner, String repo, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteRepoVariable");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteRepoVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsDeleteRepoVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a self-hosted runner from an organization
     * Forces the removal of a self-hosted runner from an organization. You can use this endpoint to completely remove the runner when the machine you were using no longer exists.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#delete-a-self-hosted-runner-from-an-organization">Delete a self-hosted runner from an organization Documentation</a>
     */
    public void actionsDeleteSelfHostedRunnerFromOrg(String org, Integer runnerId) throws RestClientException {
        actionsDeleteSelfHostedRunnerFromOrgWithHttpInfo(org, runnerId);
    }

    /**
     * Delete a self-hosted runner from an organization
     * Forces the removal of a self-hosted runner from an organization. You can use this endpoint to completely remove the runner when the machine you were using no longer exists.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#delete-a-self-hosted-runner-from-an-organization">Delete a self-hosted runner from an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteSelfHostedRunnerFromOrgWithHttpInfo(String org, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDeleteSelfHostedRunnerFromOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsDeleteSelfHostedRunnerFromOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/{runner_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a self-hosted runner from a repository
     * Forces the removal of a self-hosted runner from a repository. You can use this endpoint to completely remove the runner when the machine you were using no longer exists.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#delete-a-self-hosted-runner-from-a-repository">Delete a self-hosted runner from a repository Documentation</a>
     */
    public void actionsDeleteSelfHostedRunnerFromRepo(String owner, String repo, Integer runnerId) throws RestClientException {
        actionsDeleteSelfHostedRunnerFromRepoWithHttpInfo(owner, repo, runnerId);
    }

    /**
     * Delete a self-hosted runner from a repository
     * Forces the removal of a self-hosted runner from a repository. You can use this endpoint to completely remove the runner when the machine you were using no longer exists.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#delete-a-self-hosted-runner-from-a-repository">Delete a self-hosted runner from a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteSelfHostedRunnerFromRepoWithHttpInfo(String owner, String repo, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteSelfHostedRunnerFromRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteSelfHostedRunnerFromRepo");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsDeleteSelfHostedRunnerFromRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/{runner_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a self-hosted runner group from an organization
     * Deletes a self-hosted runner group for an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#delete-a-self-hosted-runner-group-from-an-organization">Delete a self-hosted runner group from an organization Documentation</a>
     */
    public void actionsDeleteSelfHostedRunnerGroupFromOrg(String org, Integer runnerGroupId) throws RestClientException {
        actionsDeleteSelfHostedRunnerGroupFromOrgWithHttpInfo(org, runnerGroupId);
    }

    /**
     * Delete a self-hosted runner group from an organization
     * Deletes a self-hosted runner group for an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#delete-a-self-hosted-runner-group-from-an-organization">Delete a self-hosted runner group from an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteSelfHostedRunnerGroupFromOrgWithHttpInfo(String org, Integer runnerGroupId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDeleteSelfHostedRunnerGroupFromOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsDeleteSelfHostedRunnerGroupFromOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete a workflow run
     * Deletes a specific workflow run.  Anyone with write access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#delete-a-workflow-run">Delete a workflow run Documentation</a>
     */
    public void actionsDeleteWorkflowRun(String owner, String repo, Integer runId) throws RestClientException {
        actionsDeleteWorkflowRunWithHttpInfo(owner, repo, runId);
    }

    /**
     * Delete a workflow run
     * Deletes a specific workflow run.  Anyone with write access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#delete-a-workflow-run">Delete a workflow run Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteWorkflowRunWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteWorkflowRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsDeleteWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete workflow run logs
     * Deletes all logs for a workflow run.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>500</b> - Internal Error
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#delete-workflow-run-logs">Delete workflow run logs Documentation</a>
     */
    public void actionsDeleteWorkflowRunLogs(String owner, String repo, Integer runId) throws RestClientException {
        actionsDeleteWorkflowRunLogsWithHttpInfo(owner, repo, runId);
    }

    /**
     * Delete workflow run logs
     * Deletes all logs for a workflow run.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>500</b> - Internal Error
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#delete-workflow-run-logs">Delete workflow run logs Documentation</a>
     */
    public ResponseEntity<Void> actionsDeleteWorkflowRunLogsWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDeleteWorkflowRunLogs");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDeleteWorkflowRunLogs");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsDeleteWorkflowRunLogs");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/logs").buildAndExpand(uriVariables).toUriString();
        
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
     * Disable a selected repository for GitHub Actions in an organization
     * Removes a repository from the list of selected repositories that are enabled for GitHub Actions in an organization. To use this endpoint, the organization permission policy for &#x60;enabled_repositories&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#disable-a-selected-repository-for-github-actions-in-an-organization">Disable a selected repository for GitHub Actions in an organization Documentation</a>
     */
    public void actionsDisableSelectedRepositoryGithubActionsOrganization(String org, Integer repositoryId) throws RestClientException {
        actionsDisableSelectedRepositoryGithubActionsOrganizationWithHttpInfo(org, repositoryId);
    }

    /**
     * Disable a selected repository for GitHub Actions in an organization
     * Removes a repository from the list of selected repositories that are enabled for GitHub Actions in an organization. To use this endpoint, the organization permission policy for &#x60;enabled_repositories&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#disable-a-selected-repository-for-github-actions-in-an-organization">Disable a selected repository for GitHub Actions in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsDisableSelectedRepositoryGithubActionsOrganizationWithHttpInfo(String org, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDisableSelectedRepositoryGithubActionsOrganization");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsDisableSelectedRepositoryGithubActionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove a repository from the list of repositories allowed to use self-hosted runners in an organization
     * Removes a repository from the list of repositories that are allowed to use self-hosted runners in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#remove-a-repository-from-the-list-of-repositories-allowed-to-use-self-hosted-runners-in-an-organization">Remove a repository from the list of repositories allowed to use self-hosted runners in an organization Documentation</a>
     */
    public void actionsDisableSelectedRepositorySelfHostedRunnersOrganization(String org, Integer repositoryId) throws RestClientException {
        actionsDisableSelectedRepositorySelfHostedRunnersOrganizationWithHttpInfo(org, repositoryId);
    }

    /**
     * Remove a repository from the list of repositories allowed to use self-hosted runners in an organization
     * Removes a repository from the list of repositories that are allowed to use self-hosted runners in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#remove-a-repository-from-the-list-of-repositories-allowed-to-use-self-hosted-runners-in-an-organization">Remove a repository from the list of repositories allowed to use self-hosted runners in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsDisableSelectedRepositorySelfHostedRunnersOrganizationWithHttpInfo(String org, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsDisableSelectedRepositorySelfHostedRunnersOrganization");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsDisableSelectedRepositorySelfHostedRunnersOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/self-hosted-runners/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Disable a workflow
     * Disables a workflow and sets the &#x60;state&#x60; of the workflow to &#x60;disabled_manually&#x60;. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#disable-a-workflow">Disable a workflow Documentation</a>
     */
    public void actionsDisableWorkflow(String owner, String repo, WorkflowId workflowId) throws RestClientException {
        actionsDisableWorkflowWithHttpInfo(owner, repo, workflowId);
    }

    /**
     * Disable a workflow
     * Disables a workflow and sets the &#x60;state&#x60; of the workflow to &#x60;disabled_manually&#x60;. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#disable-a-workflow">Disable a workflow Documentation</a>
     */
    public ResponseEntity<Void> actionsDisableWorkflowWithHttpInfo(String owner, String repo, WorkflowId workflowId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDisableWorkflow");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDisableWorkflow");
        }
        // verify the required parameter 'workflowId' is set
        if (workflowId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'workflowId' when calling actionsDisableWorkflow");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("workflow_id", workflowId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/workflows/{workflow_id}/disable").buildAndExpand(uriVariables).toUriString();
        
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
     * Download an artifact
     * Gets a redirect URL to download an archive for a repository. This URL expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download. The &#x60;:archive_format&#x60; must be &#x60;zip&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param artifactId The unique identifier of the artifact. (required)
     * @param archiveFormat  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#download-an-artifact">Download an artifact Documentation</a>
     */
    public void actionsDownloadArtifact(String owner, String repo, Integer artifactId, String archiveFormat) throws RestClientException {
        actionsDownloadArtifactWithHttpInfo(owner, repo, artifactId, archiveFormat);
    }

    /**
     * Download an artifact
     * Gets a redirect URL to download an archive for a repository. This URL expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download. The &#x60;:archive_format&#x60; must be &#x60;zip&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * <p><b>410</b> - Gone
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param artifactId The unique identifier of the artifact. (required)
     * @param archiveFormat  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#download-an-artifact">Download an artifact Documentation</a>
     */
    public ResponseEntity<Void> actionsDownloadArtifactWithHttpInfo(String owner, String repo, Integer artifactId, String archiveFormat) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDownloadArtifact");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDownloadArtifact");
        }
        // verify the required parameter 'artifactId' is set
        if (artifactId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'artifactId' when calling actionsDownloadArtifact");
        }
        // verify the required parameter 'archiveFormat' is set
        if (archiveFormat == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'archiveFormat' when calling actionsDownloadArtifact");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("artifact_id", artifactId);
        uriVariables.put("archive_format", archiveFormat);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/artifacts/{artifact_id}/{archive_format}").buildAndExpand(uriVariables).toUriString();
        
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
     * Download job logs for a workflow run
     * Gets a redirect URL to download a plain text file of logs for a workflow job. This link expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param jobId The unique identifier of the job. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#download-job-logs-for-a-workflow-run">Download job logs for a workflow run Documentation</a>
     */
    public void actionsDownloadJobLogsForWorkflowRun(String owner, String repo, Long jobId) throws RestClientException {
        actionsDownloadJobLogsForWorkflowRunWithHttpInfo(owner, repo, jobId);
    }

    /**
     * Download job logs for a workflow run
     * Gets a redirect URL to download a plain text file of logs for a workflow job. This link expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param jobId The unique identifier of the job. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#download-job-logs-for-a-workflow-run">Download job logs for a workflow run Documentation</a>
     */
    public ResponseEntity<Void> actionsDownloadJobLogsForWorkflowRunWithHttpInfo(String owner, String repo, Long jobId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDownloadJobLogsForWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDownloadJobLogsForWorkflowRun");
        }
        // verify the required parameter 'jobId' is set
        if (jobId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'jobId' when calling actionsDownloadJobLogsForWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("job_id", jobId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/jobs/{job_id}/logs").buildAndExpand(uriVariables).toUriString();
        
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
     * Download step logs for a workflow run job
     * Gets a redirect URL to download a plain text file of logs for a specific step of a workflow job. This link expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download.  This endpoint is intended for selective retrieval of one step. To download complete job logs, use the [job logs endpoint](https://docs.github.com/rest/actions/workflow-jobs#download-job-logs-for-a-workflow-run).  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param jobId The unique identifier of the job. (required)
     * @param stepNumber The number assigned to the step, as shown in the &#x60;number&#x60; field of the workflow job&#x27;s &#x60;steps&#x60; array. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#download-step-logs-for-a-workflow-run-job">Download step logs for a workflow run job Documentation</a>
     */
    public void actionsDownloadStepLogsForWorkflowRunJob(String owner, String repo, Long jobId, Integer stepNumber) throws RestClientException {
        actionsDownloadStepLogsForWorkflowRunJobWithHttpInfo(owner, repo, jobId, stepNumber);
    }

    /**
     * Download step logs for a workflow run job
     * Gets a redirect URL to download a plain text file of logs for a specific step of a workflow job. This link expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download.  This endpoint is intended for selective retrieval of one step. To download complete job logs, use the [job logs endpoint](https://docs.github.com/rest/actions/workflow-jobs#download-job-logs-for-a-workflow-run).  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param jobId The unique identifier of the job. (required)
     * @param stepNumber The number assigned to the step, as shown in the &#x60;number&#x60; field of the workflow job&#x27;s &#x60;steps&#x60; array. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#download-step-logs-for-a-workflow-run-job">Download step logs for a workflow run job Documentation</a>
     */
    public ResponseEntity<Void> actionsDownloadStepLogsForWorkflowRunJobWithHttpInfo(String owner, String repo, Long jobId, Integer stepNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDownloadStepLogsForWorkflowRunJob");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDownloadStepLogsForWorkflowRunJob");
        }
        // verify the required parameter 'jobId' is set
        if (jobId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'jobId' when calling actionsDownloadStepLogsForWorkflowRunJob");
        }
        // verify the required parameter 'stepNumber' is set
        if (stepNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'stepNumber' when calling actionsDownloadStepLogsForWorkflowRunJob");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("job_id", jobId);
        uriVariables.put("step_number", stepNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/jobs/{job_id}/steps/{step_number}/logs").buildAndExpand(uriVariables).toUriString();
        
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
     * Download workflow run attempt logs
     * Gets a redirect URL to download an archive of log files for a specific workflow run attempt. This link expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param attemptNumber The attempt number of the workflow run. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#download-workflow-run-attempt-logs">Download workflow run attempt logs Documentation</a>
     */
    public void actionsDownloadWorkflowRunAttemptLogs(String owner, String repo, Integer runId, Integer attemptNumber) throws RestClientException {
        actionsDownloadWorkflowRunAttemptLogsWithHttpInfo(owner, repo, runId, attemptNumber);
    }

    /**
     * Download workflow run attempt logs
     * Gets a redirect URL to download an archive of log files for a specific workflow run attempt. This link expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param attemptNumber The attempt number of the workflow run. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#download-workflow-run-attempt-logs">Download workflow run attempt logs Documentation</a>
     */
    public ResponseEntity<Void> actionsDownloadWorkflowRunAttemptLogsWithHttpInfo(String owner, String repo, Integer runId, Integer attemptNumber) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDownloadWorkflowRunAttemptLogs");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDownloadWorkflowRunAttemptLogs");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsDownloadWorkflowRunAttemptLogs");
        }
        // verify the required parameter 'attemptNumber' is set
        if (attemptNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'attemptNumber' when calling actionsDownloadWorkflowRunAttemptLogs");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        uriVariables.put("attempt_number", attemptNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/attempts/{attempt_number}/logs").buildAndExpand(uriVariables).toUriString();
        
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
     * Download workflow run logs
     * Gets a redirect URL to download an archive of log files for a workflow run. This link expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#download-workflow-run-logs">Download workflow run logs Documentation</a>
     */
    public void actionsDownloadWorkflowRunLogs(String owner, String repo, Integer runId) throws RestClientException {
        actionsDownloadWorkflowRunLogsWithHttpInfo(owner, repo, runId);
    }

    /**
     * Download workflow run logs
     * Gets a redirect URL to download an archive of log files for a workflow run. This link expires after 1 minute. Look for &#x60;Location:&#x60; in the response header to find the URL for the download.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>302</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#download-workflow-run-logs">Download workflow run logs Documentation</a>
     */
    public ResponseEntity<Void> actionsDownloadWorkflowRunLogsWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsDownloadWorkflowRunLogs");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsDownloadWorkflowRunLogs");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsDownloadWorkflowRunLogs");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/logs").buildAndExpand(uriVariables).toUriString();
        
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
     * Enable a selected repository for GitHub Actions in an organization
     * Adds a repository to the list of selected repositories that are enabled for GitHub Actions in an organization. To use this endpoint, the organization permission policy for &#x60;enabled_repositories&#x60; must be must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#enable-a-selected-repository-for-github-actions-in-an-organization">Enable a selected repository for GitHub Actions in an organization Documentation</a>
     */
    public void actionsEnableSelectedRepositoryGithubActionsOrganization(String org, Integer repositoryId) throws RestClientException {
        actionsEnableSelectedRepositoryGithubActionsOrganizationWithHttpInfo(org, repositoryId);
    }

    /**
     * Enable a selected repository for GitHub Actions in an organization
     * Adds a repository to the list of selected repositories that are enabled for GitHub Actions in an organization. To use this endpoint, the organization permission policy for &#x60;enabled_repositories&#x60; must be must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#enable-a-selected-repository-for-github-actions-in-an-organization">Enable a selected repository for GitHub Actions in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsEnableSelectedRepositoryGithubActionsOrganizationWithHttpInfo(String org, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsEnableSelectedRepositoryGithubActionsOrganization");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsEnableSelectedRepositoryGithubActionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Add a repository to the list of repositories allowed to use self-hosted runners in an organization
     * Adds a repository to the list of repositories that are allowed to use self-hosted runners in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#add-a-repository-to-the-list-of-repositories-allowed-to-use-self-hosted-runners-in-an-organization">Add a repository to the list of repositories allowed to use self-hosted runners in an organization Documentation</a>
     */
    public void actionsEnableSelectedRepositorySelfHostedRunnersOrganization(String org, Integer repositoryId) throws RestClientException {
        actionsEnableSelectedRepositorySelfHostedRunnersOrganizationWithHttpInfo(org, repositoryId);
    }

    /**
     * Add a repository to the list of repositories allowed to use self-hosted runners in an organization
     * Adds a repository to the list of repositories that are allowed to use self-hosted runners in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#add-a-repository-to-the-list-of-repositories-allowed-to-use-self-hosted-runners-in-an-organization">Add a repository to the list of repositories allowed to use self-hosted runners in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsEnableSelectedRepositorySelfHostedRunnersOrganizationWithHttpInfo(String org, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsEnableSelectedRepositorySelfHostedRunnersOrganization");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsEnableSelectedRepositorySelfHostedRunnersOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/self-hosted-runners/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Enable a workflow
     * Enables a workflow and sets the &#x60;state&#x60; of the workflow to &#x60;active&#x60;. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#enable-a-workflow">Enable a workflow Documentation</a>
     */
    public void actionsEnableWorkflow(String owner, String repo, WorkflowId workflowId) throws RestClientException {
        actionsEnableWorkflowWithHttpInfo(owner, repo, workflowId);
    }

    /**
     * Enable a workflow
     * Enables a workflow and sets the &#x60;state&#x60; of the workflow to &#x60;active&#x60;. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#enable-a-workflow">Enable a workflow Documentation</a>
     */
    public ResponseEntity<Void> actionsEnableWorkflowWithHttpInfo(String owner, String repo, WorkflowId workflowId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsEnableWorkflow");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsEnableWorkflow");
        }
        // verify the required parameter 'workflowId' is set
        if (workflowId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'workflowId' when calling actionsEnableWorkflow");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("workflow_id", workflowId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/workflows/{workflow_id}/enable").buildAndExpand(uriVariables).toUriString();
        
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
     * Force cancel a workflow run
     * Cancels a workflow run and bypasses conditions that would otherwise cause a workflow execution to continue, such as an &#x60;always()&#x60; condition on a job. You should only use this endpoint to cancel a workflow run when the workflow run is not responding to [&#x60;POST /repos/{owner}/{repo}/actions/runs/{run_id}/cancel&#x60;](/rest/actions/workflow-runs#cancel-a-workflow-run).  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>202</b> - Response
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#force-cancel-a-workflow-run">Force cancel a workflow run Documentation</a>
     */
    public EmptyObject actionsForceCancelWorkflowRun(String owner, String repo, Integer runId) throws RestClientException {
        return actionsForceCancelWorkflowRunWithHttpInfo(owner, repo, runId).getBody();
    }

    /**
     * Force cancel a workflow run
     * Cancels a workflow run and bypasses conditions that would otherwise cause a workflow execution to continue, such as an &#x60;always()&#x60; condition on a job. You should only use this endpoint to cancel a workflow run when the workflow run is not responding to [&#x60;POST /repos/{owner}/{repo}/actions/runs/{run_id}/cancel&#x60;](/rest/actions/workflow-runs#cancel-a-workflow-run).  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>202</b> - Response
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#force-cancel-a-workflow-run">Force cancel a workflow run Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsForceCancelWorkflowRunWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsForceCancelWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsForceCancelWorkflowRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsForceCancelWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/force-cancel").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create configuration for a just-in-time runner for an organization
     * Generates a configuration that can be passed to the runner application at startup.  The authenticated user must have admin access to the organization.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse2011
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-configuration-for-a-just-in-time-runner-for-an-organization">Create configuration for a just-in-time runner for an organization Documentation</a>
     */
    public InlineResponse2011 actionsGenerateRunnerJitconfigForOrg(RunnersGeneratejitconfigBody body, String org) throws RestClientException {
        return actionsGenerateRunnerJitconfigForOrgWithHttpInfo(body, org).getBody();
    }

    /**
     * Create configuration for a just-in-time runner for an organization
     * Generates a configuration that can be passed to the runner application at startup.  The authenticated user must have admin access to the organization.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2011&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-configuration-for-a-just-in-time-runner-for-an-organization">Create configuration for a just-in-time runner for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2011> actionsGenerateRunnerJitconfigForOrgWithHttpInfo(RunnersGeneratejitconfigBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsGenerateRunnerJitconfigForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGenerateRunnerJitconfigForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/generate-jitconfig").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2011> returnType = new ParameterizedTypeReference<InlineResponse2011>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create configuration for a just-in-time runner for a repository
     * Generates a configuration that can be passed to the runner application at startup.  The authenticated user must have admin access to the repository.  OAuth tokens and personal access tokens (classic) need the&#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return InlineResponse2011
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-configuration-for-a-just-in-time-runner-for-a-repository">Create configuration for a just-in-time runner for a repository Documentation</a>
     */
    public InlineResponse2011 actionsGenerateRunnerJitconfigForRepo(RunnersGeneratejitconfigBody1 body, String owner, String repo) throws RestClientException {
        return actionsGenerateRunnerJitconfigForRepoWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create configuration for a just-in-time runner for a repository
     * Generates a configuration that can be passed to the runner application at startup.  The authenticated user must have admin access to the repository.  OAuth tokens and personal access tokens (classic) need the&#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2011&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#create-configuration-for-a-just-in-time-runner-for-a-repository">Create configuration for a just-in-time runner for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse2011> actionsGenerateRunnerJitconfigForRepoWithHttpInfo(RunnersGeneratejitconfigBody1 body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsGenerateRunnerJitconfigForRepo");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGenerateRunnerJitconfigForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGenerateRunnerJitconfigForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/generate-jitconfig").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2011> returnType = new ParameterizedTypeReference<InlineResponse2011>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List GitHub Actions caches for a repository
     * Lists the GitHub Actions caches for a repository.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param ref The full Git reference for narrowing down the cache. The &#x60;ref&#x60; for a branch should be formatted as &#x60;refs/heads/&lt;branch name&gt;&#x60;. To reference a pull request use &#x60;refs/pull/&lt;number&gt;/merge&#x60;. (optional)
     * @param key An explicit key or prefix for identifying the cache (optional)
     * @param sort The property to sort the results by. &#x60;created_at&#x60; means when the cache was created. &#x60;last_accessed_at&#x60; means when the cache was last accessed. &#x60;size_in_bytes&#x60; is the size of the cache in bytes. (optional, default to last_accessed_at)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @return ActionsCacheList
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#list-github-actions-caches-for-a-repository">List GitHub Actions caches for a repository Documentation</a>
     */
    public ActionsCacheList actionsGetActionsCacheList(String owner, String repo, Integer perPage, Integer page, String ref, String key, String sort, String direction) throws RestClientException {
        return actionsGetActionsCacheListWithHttpInfo(owner, repo, perPage, page, ref, key, sort, direction).getBody();
    }

    /**
     * List GitHub Actions caches for a repository
     * Lists the GitHub Actions caches for a repository.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param ref The full Git reference for narrowing down the cache. The &#x60;ref&#x60; for a branch should be formatted as &#x60;refs/heads/&lt;branch name&gt;&#x60;. To reference a pull request use &#x60;refs/pull/&lt;number&gt;/merge&#x60;. (optional)
     * @param key An explicit key or prefix for identifying the cache (optional)
     * @param sort The property to sort the results by. &#x60;created_at&#x60; means when the cache was created. &#x60;last_accessed_at&#x60; means when the cache was last accessed. &#x60;size_in_bytes&#x60; is the size of the cache in bytes. (optional, default to last_accessed_at)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @return ResponseEntity&lt;ActionsCacheList&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#list-github-actions-caches-for-a-repository">List GitHub Actions caches for a repository Documentation</a>
     */
    public ResponseEntity<ActionsCacheList> actionsGetActionsCacheListWithHttpInfo(String owner, String repo, Integer perPage, Integer page, String ref, String key, String sort, String direction) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetActionsCacheList");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetActionsCacheList");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/caches").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "ref", ref));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ActionsCacheList> returnType = new ParameterizedTypeReference<ActionsCacheList>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions cache retention limit for an enterprise
     * Gets GitHub Actions cache retention limit for an enterprise. All organizations and repositories under this enterprise may not set a higher cache retention limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:enterprise&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param enterprise The slug version of the enterprise name. (required)
     * @return ActionsCacheRetentionLimitForEnterprise
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-retention-limit-for-an-enterprise">Get GitHub Actions cache retention limit for an enterprise Documentation</a>
     */
    public ActionsCacheRetentionLimitForEnterprise actionsGetActionsCacheRetentionLimitForEnterprise(String enterprise) throws RestClientException {
        return actionsGetActionsCacheRetentionLimitForEnterpriseWithHttpInfo(enterprise).getBody();
    }

    /**
     * Get GitHub Actions cache retention limit for an enterprise
     * Gets GitHub Actions cache retention limit for an enterprise. All organizations and repositories under this enterprise may not set a higher cache retention limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:enterprise&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param enterprise The slug version of the enterprise name. (required)
     * @return ResponseEntity&lt;ActionsCacheRetentionLimitForEnterprise&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-retention-limit-for-an-enterprise">Get GitHub Actions cache retention limit for an enterprise Documentation</a>
     */
    public ResponseEntity<ActionsCacheRetentionLimitForEnterprise> actionsGetActionsCacheRetentionLimitForEnterpriseWithHttpInfo(String enterprise) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'enterprise' is set
        if (enterprise == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'enterprise' when calling actionsGetActionsCacheRetentionLimitForEnterprise");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("enterprise", enterprise);
        String localVarPath = UriComponentsBuilder.fromPath("/enterprises/{enterprise}/actions/cache/retention-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsCacheRetentionLimitForEnterprise> returnType = new ParameterizedTypeReference<ActionsCacheRetentionLimitForEnterprise>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions cache retention limit for an organization
     * Gets GitHub Actions cache retention limit for an organization. All repositories under this organization may not set a higher cache retention limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:organization&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsCacheRetentionLimitForOrganization
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-retention-limit-for-an-organization">Get GitHub Actions cache retention limit for an organization Documentation</a>
     */
    public ActionsCacheRetentionLimitForOrganization actionsGetActionsCacheRetentionLimitForOrganization(String org) throws RestClientException {
        return actionsGetActionsCacheRetentionLimitForOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get GitHub Actions cache retention limit for an organization
     * Gets GitHub Actions cache retention limit for an organization. All repositories under this organization may not set a higher cache retention limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:organization&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsCacheRetentionLimitForOrganization&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-retention-limit-for-an-organization">Get GitHub Actions cache retention limit for an organization Documentation</a>
     */
    public ResponseEntity<ActionsCacheRetentionLimitForOrganization> actionsGetActionsCacheRetentionLimitForOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetActionsCacheRetentionLimitForOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/organizations/{org}/actions/cache/retention-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsCacheRetentionLimitForOrganization> returnType = new ParameterizedTypeReference<ActionsCacheRetentionLimitForOrganization>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions cache retention limit for a repository
     * Gets GitHub Actions cache retention limit for a repository. This determines how long caches will be retained for, if not manually removed or evicted due to size constraints.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:repository&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsCacheRetentionLimitForRepository
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-retention-limit-for-a-repository">Get GitHub Actions cache retention limit for a repository Documentation</a>
     */
    public ActionsCacheRetentionLimitForRepository actionsGetActionsCacheRetentionLimitForRepository(String owner, String repo) throws RestClientException {
        return actionsGetActionsCacheRetentionLimitForRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get GitHub Actions cache retention limit for a repository
     * Gets GitHub Actions cache retention limit for a repository. This determines how long caches will be retained for, if not manually removed or evicted due to size constraints.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:repository&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsCacheRetentionLimitForRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-retention-limit-for-a-repository">Get GitHub Actions cache retention limit for a repository Documentation</a>
     */
    public ResponseEntity<ActionsCacheRetentionLimitForRepository> actionsGetActionsCacheRetentionLimitForRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetActionsCacheRetentionLimitForRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetActionsCacheRetentionLimitForRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/cache/retention-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsCacheRetentionLimitForRepository> returnType = new ParameterizedTypeReference<ActionsCacheRetentionLimitForRepository>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions cache storage limit for an enterprise
     * Gets GitHub Actions cache storage limit for an enterprise. All organizations and repositories under this enterprise may not set a higher cache storage limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:enterprise&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param enterprise The slug version of the enterprise name. (required)
     * @return ActionsCacheStorageLimitForEnterprise
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-storage-limit-for-an-enterprise">Get GitHub Actions cache storage limit for an enterprise Documentation</a>
     */
    public ActionsCacheStorageLimitForEnterprise actionsGetActionsCacheStorageLimitForEnterprise(String enterprise) throws RestClientException {
        return actionsGetActionsCacheStorageLimitForEnterpriseWithHttpInfo(enterprise).getBody();
    }

    /**
     * Get GitHub Actions cache storage limit for an enterprise
     * Gets GitHub Actions cache storage limit for an enterprise. All organizations and repositories under this enterprise may not set a higher cache storage limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:enterprise&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param enterprise The slug version of the enterprise name. (required)
     * @return ResponseEntity&lt;ActionsCacheStorageLimitForEnterprise&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-storage-limit-for-an-enterprise">Get GitHub Actions cache storage limit for an enterprise Documentation</a>
     */
    public ResponseEntity<ActionsCacheStorageLimitForEnterprise> actionsGetActionsCacheStorageLimitForEnterpriseWithHttpInfo(String enterprise) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'enterprise' is set
        if (enterprise == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'enterprise' when calling actionsGetActionsCacheStorageLimitForEnterprise");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("enterprise", enterprise);
        String localVarPath = UriComponentsBuilder.fromPath("/enterprises/{enterprise}/actions/cache/storage-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsCacheStorageLimitForEnterprise> returnType = new ParameterizedTypeReference<ActionsCacheStorageLimitForEnterprise>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions cache storage limit for an organization
     * Gets GitHub Actions cache storage limit for an organization. All repositories under this organization may not set a higher cache storage limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:organization&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsCacheStorageLimitForOrganization
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-storage-limit-for-an-organization">Get GitHub Actions cache storage limit for an organization Documentation</a>
     */
    public ActionsCacheStorageLimitForOrganization actionsGetActionsCacheStorageLimitForOrganization(String org) throws RestClientException {
        return actionsGetActionsCacheStorageLimitForOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get GitHub Actions cache storage limit for an organization
     * Gets GitHub Actions cache storage limit for an organization. All repositories under this organization may not set a higher cache storage limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:organization&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsCacheStorageLimitForOrganization&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-storage-limit-for-an-organization">Get GitHub Actions cache storage limit for an organization Documentation</a>
     */
    public ResponseEntity<ActionsCacheStorageLimitForOrganization> actionsGetActionsCacheStorageLimitForOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetActionsCacheStorageLimitForOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/organizations/{org}/actions/cache/storage-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsCacheStorageLimitForOrganization> returnType = new ParameterizedTypeReference<ActionsCacheStorageLimitForOrganization>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions cache storage limit for a repository
     * Gets GitHub Actions cache storage limit for a repository. This determines the maximum size of caches that can be stored before eviction occurs.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:repository&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsCacheStorageLimitForRepository
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-storage-limit-for-a-repository">Get GitHub Actions cache storage limit for a repository Documentation</a>
     */
    public ActionsCacheStorageLimitForRepository actionsGetActionsCacheStorageLimitForRepository(String owner, String repo) throws RestClientException {
        return actionsGetActionsCacheStorageLimitForRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get GitHub Actions cache storage limit for a repository
     * Gets GitHub Actions cache storage limit for a repository. This determines the maximum size of caches that can be stored before eviction occurs.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:repository&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsCacheStorageLimitForRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-storage-limit-for-a-repository">Get GitHub Actions cache storage limit for a repository Documentation</a>
     */
    public ResponseEntity<ActionsCacheStorageLimitForRepository> actionsGetActionsCacheStorageLimitForRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetActionsCacheStorageLimitForRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetActionsCacheStorageLimitForRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/cache/storage-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsCacheStorageLimitForRepository> returnType = new ParameterizedTypeReference<ActionsCacheStorageLimitForRepository>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions cache usage for a repository
     * Gets GitHub Actions cache usage for a repository. The data fetched using this API is refreshed approximately every 5 minutes, so values returned from this endpoint may take at least 5 minutes to get updated.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsCacheUsageByRepository
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-usage-for-a-repository">Get GitHub Actions cache usage for a repository Documentation</a>
     */
    public ActionsCacheUsageByRepository actionsGetActionsCacheUsage(String owner, String repo) throws RestClientException {
        return actionsGetActionsCacheUsageWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get GitHub Actions cache usage for a repository
     * Gets GitHub Actions cache usage for a repository. The data fetched using this API is refreshed approximately every 5 minutes, so values returned from this endpoint may take at least 5 minutes to get updated.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsCacheUsageByRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-usage-for-a-repository">Get GitHub Actions cache usage for a repository Documentation</a>
     */
    public ResponseEntity<ActionsCacheUsageByRepository> actionsGetActionsCacheUsageWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetActionsCacheUsage");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetActionsCacheUsage");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/cache/usage").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsCacheUsageByRepository> returnType = new ParameterizedTypeReference<ActionsCacheUsageByRepository>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repositories with GitHub Actions cache usage for an organization
     * Lists repositories and their GitHub Actions cache usage for an organization. The data fetched using this API is refreshed approximately every 5 minutes, so values returned from this endpoint may take at least 5 minutes to get updated.  OAuth tokens and personal access tokens (classic) need the &#x60;read:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse2001
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#list-repositories-with-github-actions-cache-usage-for-an-organization">List repositories with GitHub Actions cache usage for an organization Documentation</a>
     */
    public InlineResponse2001 actionsGetActionsCacheUsageByRepoForOrg(String org, Integer perPage, Integer page) throws RestClientException {
        return actionsGetActionsCacheUsageByRepoForOrgWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List repositories with GitHub Actions cache usage for an organization
     * Lists repositories and their GitHub Actions cache usage for an organization. The data fetched using this API is refreshed approximately every 5 minutes, so values returned from this endpoint may take at least 5 minutes to get updated.  OAuth tokens and personal access tokens (classic) need the &#x60;read:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse2001&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#list-repositories-with-github-actions-cache-usage-for-an-organization">List repositories with GitHub Actions cache usage for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2001> actionsGetActionsCacheUsageByRepoForOrgWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetActionsCacheUsageByRepoForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/cache/usage-by-repository").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2001> returnType = new ParameterizedTypeReference<InlineResponse2001>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions cache usage for an organization
     * Gets the total GitHub Actions cache usage for an organization. The data fetched using this API is refreshed approximately every 5 minutes, so values returned from this endpoint may take at least 5 minutes to get updated.  OAuth tokens and personal access tokens (classic) need the &#x60;read:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsCacheUsageOrgEnterprise
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-usage-for-an-organization">Get GitHub Actions cache usage for an organization Documentation</a>
     */
    public ActionsCacheUsageOrgEnterprise actionsGetActionsCacheUsageForOrg(String org) throws RestClientException {
        return actionsGetActionsCacheUsageForOrgWithHttpInfo(org).getBody();
    }

    /**
     * Get GitHub Actions cache usage for an organization
     * Gets the total GitHub Actions cache usage for an organization. The data fetched using this API is refreshed approximately every 5 minutes, so values returned from this endpoint may take at least 5 minutes to get updated.  OAuth tokens and personal access tokens (classic) need the &#x60;read:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsCacheUsageOrgEnterprise&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#get-github-actions-cache-usage-for-an-organization">Get GitHub Actions cache usage for an organization Documentation</a>
     */
    public ResponseEntity<ActionsCacheUsageOrgEnterprise> actionsGetActionsCacheUsageForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetActionsCacheUsageForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/cache/usage").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsCacheUsageOrgEnterprise> returnType = new ParameterizedTypeReference<ActionsCacheUsageOrgEnterprise>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get allowed actions and reusable workflows for an organization
     * Gets the selected actions and reusable workflows that are allowed in an organization. To use this endpoint, the organization permission policy for &#x60;allowed_actions&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return SelectedActions
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-allowed-actions-and-reusable-workflows-for-an-organization">Get allowed actions and reusable workflows for an organization Documentation</a>
     */
    public SelectedActions actionsGetAllowedActionsOrganization(String org) throws RestClientException {
        return actionsGetAllowedActionsOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get allowed actions and reusable workflows for an organization
     * Gets the selected actions and reusable workflows that are allowed in an organization. To use this endpoint, the organization permission policy for &#x60;allowed_actions&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;SelectedActions&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-allowed-actions-and-reusable-workflows-for-an-organization">Get allowed actions and reusable workflows for an organization Documentation</a>
     */
    public ResponseEntity<SelectedActions> actionsGetAllowedActionsOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetAllowedActionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/selected-actions").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<SelectedActions> returnType = new ParameterizedTypeReference<SelectedActions>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get allowed actions and reusable workflows for a repository
     * Gets the settings for selected actions and reusable workflows that are allowed in a repository. To use this endpoint, the repository policy for &#x60;allowed_actions&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for a repository](#set-github-actions-permissions-for-a-repository).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return SelectedActions
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-allowed-actions-and-reusable-workflows-for-a-repository">Get allowed actions and reusable workflows for a repository Documentation</a>
     */
    public SelectedActions actionsGetAllowedActionsRepository(String owner, String repo) throws RestClientException {
        return actionsGetAllowedActionsRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get allowed actions and reusable workflows for a repository
     * Gets the settings for selected actions and reusable workflows that are allowed in a repository. To use this endpoint, the repository policy for &#x60;allowed_actions&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for a repository](#set-github-actions-permissions-for-a-repository).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;SelectedActions&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-allowed-actions-and-reusable-workflows-for-a-repository">Get allowed actions and reusable workflows for a repository Documentation</a>
     */
    public ResponseEntity<SelectedActions> actionsGetAllowedActionsRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetAllowedActionsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetAllowedActionsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/selected-actions").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<SelectedActions> returnType = new ParameterizedTypeReference<SelectedActions>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an artifact
     * Gets a specific artifact for a workflow run.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param artifactId The unique identifier of the artifact. (required)
     * @return Artifact
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#get-an-artifact">Get an artifact Documentation</a>
     */
    public Artifact actionsGetArtifact(String owner, String repo, Integer artifactId) throws RestClientException {
        return actionsGetArtifactWithHttpInfo(owner, repo, artifactId).getBody();
    }

    /**
     * Get an artifact
     * Gets a specific artifact for a workflow run.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param artifactId The unique identifier of the artifact. (required)
     * @return ResponseEntity&lt;Artifact&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#get-an-artifact">Get an artifact Documentation</a>
     */
    public ResponseEntity<Artifact> actionsGetArtifactWithHttpInfo(String owner, String repo, Integer artifactId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetArtifact");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetArtifact");
        }
        // verify the required parameter 'artifactId' is set
        if (artifactId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'artifactId' when calling actionsGetArtifact");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("artifact_id", artifactId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/artifacts/{artifact_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Artifact> returnType = new ParameterizedTypeReference<Artifact>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get artifact and log retention settings for an organization
     * Gets retention settings for checks, workflow runs, commit statuses, artifacts, and logs for an organization.  Checks include check suites, check runs, and check annotations. These settings also apply to checks and commit statuses created by third-party integrations, and are not limited to data created by GitHub Actions.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsArtifactAndLogRetentionResponse
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-artifact-and-log-retention-settings-for-an-organization">Get artifact and log retention settings for an organization Documentation</a>
     */
    public ActionsArtifactAndLogRetentionResponse actionsGetArtifactAndLogRetentionSettingsOrganization(String org) throws RestClientException {
        return actionsGetArtifactAndLogRetentionSettingsOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get artifact and log retention settings for an organization
     * Gets retention settings for checks, workflow runs, commit statuses, artifacts, and logs for an organization.  Checks include check suites, check runs, and check annotations. These settings also apply to checks and commit statuses created by third-party integrations, and are not limited to data created by GitHub Actions.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsArtifactAndLogRetentionResponse&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-artifact-and-log-retention-settings-for-an-organization">Get artifact and log retention settings for an organization Documentation</a>
     */
    public ResponseEntity<ActionsArtifactAndLogRetentionResponse> actionsGetArtifactAndLogRetentionSettingsOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetArtifactAndLogRetentionSettingsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/artifact-and-log-retention").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsArtifactAndLogRetentionResponse> returnType = new ParameterizedTypeReference<ActionsArtifactAndLogRetentionResponse>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get artifact and log retention settings for a repository
     * Gets retention settings for checks, workflow runs, commit statuses, artifacts, and logs for a repository.  Checks include check suites, check runs, and check annotations. These settings also apply to checks and commit statuses created by third-party integrations, and are not limited to data created by GitHub Actions.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsArtifactAndLogRetentionResponse
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-artifact-and-log-retention-settings-for-a-repository">Get artifact and log retention settings for a repository Documentation</a>
     */
    public ActionsArtifactAndLogRetentionResponse actionsGetArtifactAndLogRetentionSettingsRepository(String owner, String repo) throws RestClientException {
        return actionsGetArtifactAndLogRetentionSettingsRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get artifact and log retention settings for a repository
     * Gets retention settings for checks, workflow runs, commit statuses, artifacts, and logs for a repository.  Checks include check suites, check runs, and check annotations. These settings also apply to checks and commit statuses created by third-party integrations, and are not limited to data created by GitHub Actions.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsArtifactAndLogRetentionResponse&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-artifact-and-log-retention-settings-for-a-repository">Get artifact and log retention settings for a repository Documentation</a>
     */
    public ResponseEntity<ActionsArtifactAndLogRetentionResponse> actionsGetArtifactAndLogRetentionSettingsRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetArtifactAndLogRetentionSettingsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetArtifactAndLogRetentionSettingsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/artifact-and-log-retention").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsArtifactAndLogRetentionResponse> returnType = new ParameterizedTypeReference<ActionsArtifactAndLogRetentionResponse>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a concurrency group for a repository
     * Gets a specific concurrency group for a repository, including all instances in the group&#x27;s queue. Returns 404 if the group is inactive or does not exist.  Optionally, pass &#x60;ahead_of_run&#x60; or &#x60;ahead_of_job&#x60; to filter the results to only the items ahead of the specified workflow run or job in the queue, plus the specified item itself (returned as the last element). This is useful for determining what is blocking a particular run or job. Returns 422 if the specified run or job is not in this concurrency group.  When using &#x60;ahead_of_run&#x60;, this matches workflow-level concurrency and any reusable-workflow leases held on behalf of that run. Job-level leases within the run are not considered to block the run as a whole. Use &#x60;ahead_of_job&#x60; to match job-level concurrency and reusable-workflow leases on the job&#x27;s ancestor paths.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param concurrencyGroupName The name of the concurrency group. (required)
     * @param aheadOfRun Filter to items ahead of this workflow run ID in the queue, plus the run itself. Matches workflow-level concurrency and reusable-workflow leases held on behalf of the run. Mutually exclusive with &#x60;ahead_of_job&#x60;. (optional)
     * @param aheadOfJob Filter to items ahead of this job ID in the queue, plus the job itself. Matches job-level concurrency and reusable-workflow leases on the job&#x27;s ancestor paths. Mutually exclusive with &#x60;ahead_of_run&#x60;. (optional)
     * @return ConcurrencyGroup
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/concurrency-groups#get-a-concurrency-group-for-a-repository">Get a concurrency group for a repository Documentation</a>
     */
    public ConcurrencyGroup actionsGetConcurrencyGroupForRepository(String owner, String repo, String concurrencyGroupName, Integer aheadOfRun, Integer aheadOfJob) throws RestClientException {
        return actionsGetConcurrencyGroupForRepositoryWithHttpInfo(owner, repo, concurrencyGroupName, aheadOfRun, aheadOfJob).getBody();
    }

    /**
     * Get a concurrency group for a repository
     * Gets a specific concurrency group for a repository, including all instances in the group&#x27;s queue. Returns 404 if the group is inactive or does not exist.  Optionally, pass &#x60;ahead_of_run&#x60; or &#x60;ahead_of_job&#x60; to filter the results to only the items ahead of the specified workflow run or job in the queue, plus the specified item itself (returned as the last element). This is useful for determining what is blocking a particular run or job. Returns 422 if the specified run or job is not in this concurrency group.  When using &#x60;ahead_of_run&#x60;, this matches workflow-level concurrency and any reusable-workflow leases held on behalf of that run. Job-level leases within the run are not considered to block the run as a whole. Use &#x60;ahead_of_job&#x60; to match job-level concurrency and reusable-workflow leases on the job&#x27;s ancestor paths.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param concurrencyGroupName The name of the concurrency group. (required)
     * @param aheadOfRun Filter to items ahead of this workflow run ID in the queue, plus the run itself. Matches workflow-level concurrency and reusable-workflow leases held on behalf of the run. Mutually exclusive with &#x60;ahead_of_job&#x60;. (optional)
     * @param aheadOfJob Filter to items ahead of this job ID in the queue, plus the job itself. Matches job-level concurrency and reusable-workflow leases on the job&#x27;s ancestor paths. Mutually exclusive with &#x60;ahead_of_run&#x60;. (optional)
     * @return ResponseEntity&lt;ConcurrencyGroup&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/concurrency-groups#get-a-concurrency-group-for-a-repository">Get a concurrency group for a repository Documentation</a>
     */
    public ResponseEntity<ConcurrencyGroup> actionsGetConcurrencyGroupForRepositoryWithHttpInfo(String owner, String repo, String concurrencyGroupName, Integer aheadOfRun, Integer aheadOfJob) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetConcurrencyGroupForRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetConcurrencyGroupForRepository");
        }
        // verify the required parameter 'concurrencyGroupName' is set
        if (concurrencyGroupName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'concurrencyGroupName' when calling actionsGetConcurrencyGroupForRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("concurrency_group_name", concurrencyGroupName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/concurrency_groups/{concurrency_group_name}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "ahead_of_run", aheadOfRun));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "ahead_of_job", aheadOfJob));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ConcurrencyGroup> returnType = new ParameterizedTypeReference<ConcurrencyGroup>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a custom image definition for GitHub Actions Hosted Runners
     * Get a custom image definition for GitHub Actions Hosted Runners.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @return ActionsHostedRunnerCustomImage
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-a-custom-image-definition-for-github-actions-hosted-runners">Get a custom image definition for GitHub Actions Hosted Runners Documentation</a>
     */
    public ActionsHostedRunnerCustomImage actionsGetCustomImageForOrg(String org, Integer imageDefinitionId) throws RestClientException {
        return actionsGetCustomImageForOrgWithHttpInfo(org, imageDefinitionId).getBody();
    }

    /**
     * Get a custom image definition for GitHub Actions Hosted Runners
     * Get a custom image definition for GitHub Actions Hosted Runners.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @return ResponseEntity&lt;ActionsHostedRunnerCustomImage&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-a-custom-image-definition-for-github-actions-hosted-runners">Get a custom image definition for GitHub Actions Hosted Runners Documentation</a>
     */
    public ResponseEntity<ActionsHostedRunnerCustomImage> actionsGetCustomImageForOrgWithHttpInfo(String org, Integer imageDefinitionId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetCustomImageForOrg");
        }
        // verify the required parameter 'imageDefinitionId' is set
        if (imageDefinitionId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'imageDefinitionId' when calling actionsGetCustomImageForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("image_definition_id", imageDefinitionId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/images/custom/{image_definition_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsHostedRunnerCustomImage> returnType = new ParameterizedTypeReference<ActionsHostedRunnerCustomImage>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an image version of a custom image for GitHub Actions Hosted Runners
     * Get an image version of a custom image for GitHub Actions Hosted Runners.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @param version Version of a custom image (required)
     * @return ActionsHostedRunnerCustomImageVersion
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-an-image-version-of-a-custom-image-for-github-actions-hosted-runners">Get an image version of a custom image for GitHub Actions Hosted Runners Documentation</a>
     */
    public ActionsHostedRunnerCustomImageVersion actionsGetCustomImageVersionForOrg(String org, Integer imageDefinitionId, String version) throws RestClientException {
        return actionsGetCustomImageVersionForOrgWithHttpInfo(org, imageDefinitionId, version).getBody();
    }

    /**
     * Get an image version of a custom image for GitHub Actions Hosted Runners
     * Get an image version of a custom image for GitHub Actions Hosted Runners.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @param version Version of a custom image (required)
     * @return ResponseEntity&lt;ActionsHostedRunnerCustomImageVersion&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-an-image-version-of-a-custom-image-for-github-actions-hosted-runners">Get an image version of a custom image for GitHub Actions Hosted Runners Documentation</a>
     */
    public ResponseEntity<ActionsHostedRunnerCustomImageVersion> actionsGetCustomImageVersionForOrgWithHttpInfo(String org, Integer imageDefinitionId, String version) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetCustomImageVersionForOrg");
        }
        // verify the required parameter 'imageDefinitionId' is set
        if (imageDefinitionId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'imageDefinitionId' when calling actionsGetCustomImageVersionForOrg");
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'version' when calling actionsGetCustomImageVersionForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("image_definition_id", imageDefinitionId);
        uriVariables.put("version", version);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/images/custom/{image_definition_id}/versions/{version}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsHostedRunnerCustomImageVersion> returnType = new ParameterizedTypeReference<ActionsHostedRunnerCustomImageVersion>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get the customization template for an OIDC subject claim for a repository
     * Gets the customization template for an OpenID Connect (OIDC) subject claim.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Status response
     * <p><b>400</b> - Bad Request
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return OidcCustomSubRepo
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/oidc#get-the-customization-template-for-an-oidc-subject-claim-for-a-repository">Get the customization template for an OIDC subject claim for a repository Documentation</a>
     */
    public OidcCustomSubRepo actionsGetCustomOidcSubClaimForRepo(String owner, String repo) throws RestClientException {
        return actionsGetCustomOidcSubClaimForRepoWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get the customization template for an OIDC subject claim for a repository
     * Gets the customization template for an OpenID Connect (OIDC) subject claim.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Status response
     * <p><b>400</b> - Bad Request
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;OidcCustomSubRepo&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/oidc#get-the-customization-template-for-an-oidc-subject-claim-for-a-repository">Get the customization template for an OIDC subject claim for a repository Documentation</a>
     */
    public ResponseEntity<OidcCustomSubRepo> actionsGetCustomOidcSubClaimForRepoWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetCustomOidcSubClaimForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetCustomOidcSubClaimForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/oidc/customization/sub").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OidcCustomSubRepo> returnType = new ParameterizedTypeReference<OidcCustomSubRepo>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an environment public key
     * Get the public key for an environment, which you need to encrypt environment secrets. You need to encrypt a secret before you can create or update secrets.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @return ActionsPublicKey
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-an-environment-public-key">Get an environment public key Documentation</a>
     */
    public ActionsPublicKey actionsGetEnvironmentPublicKey(String owner, String repo, String environmentName) throws RestClientException {
        return actionsGetEnvironmentPublicKeyWithHttpInfo(owner, repo, environmentName).getBody();
    }

    /**
     * Get an environment public key
     * Get the public key for an environment, which you need to encrypt environment secrets. You need to encrypt a secret before you can create or update secrets.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @return ResponseEntity&lt;ActionsPublicKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-an-environment-public-key">Get an environment public key Documentation</a>
     */
    public ResponseEntity<ActionsPublicKey> actionsGetEnvironmentPublicKeyWithHttpInfo(String owner, String repo, String environmentName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetEnvironmentPublicKey");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetEnvironmentPublicKey");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsGetEnvironmentPublicKey");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("environment_name", environmentName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/secrets/public-key").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPublicKey> returnType = new ParameterizedTypeReference<ActionsPublicKey>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an environment secret
     * Gets a single environment secret without revealing its encrypted value.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param secretName The name of the secret. (required)
     * @return ActionsSecret
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-an-environment-secret">Get an environment secret Documentation</a>
     */
    public ActionsSecret actionsGetEnvironmentSecret(String owner, String repo, String environmentName, String secretName) throws RestClientException {
        return actionsGetEnvironmentSecretWithHttpInfo(owner, repo, environmentName, secretName).getBody();
    }

    /**
     * Get an environment secret
     * Gets a single environment secret without revealing its encrypted value.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;ActionsSecret&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-an-environment-secret">Get an environment secret Documentation</a>
     */
    public ResponseEntity<ActionsSecret> actionsGetEnvironmentSecretWithHttpInfo(String owner, String repo, String environmentName, String secretName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetEnvironmentSecret");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetEnvironmentSecret");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsGetEnvironmentSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsGetEnvironmentSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("environment_name", environmentName);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsSecret> returnType = new ParameterizedTypeReference<ActionsSecret>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an environment variable
     * Gets a specific variable in an environment.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param name The name of the variable. (required)
     * @return ActionsVariable
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#get-an-environment-variable">Get an environment variable Documentation</a>
     */
    public ActionsVariable actionsGetEnvironmentVariable(String owner, String repo, String environmentName, String name) throws RestClientException {
        return actionsGetEnvironmentVariableWithHttpInfo(owner, repo, environmentName, name).getBody();
    }

    /**
     * Get an environment variable
     * Gets a specific variable in an environment.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param name The name of the variable. (required)
     * @return ResponseEntity&lt;ActionsVariable&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#get-an-environment-variable">Get an environment variable Documentation</a>
     */
    public ResponseEntity<ActionsVariable> actionsGetEnvironmentVariableWithHttpInfo(String owner, String repo, String environmentName, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetEnvironmentVariable");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetEnvironmentVariable");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsGetEnvironmentVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsGetEnvironmentVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("environment_name", environmentName);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsVariable> returnType = new ParameterizedTypeReference<ActionsVariable>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get fork PR contributor approval permissions for an organization
     * Gets the fork PR contributor approval policy for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsForkPrContributorApproval
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-fork-pr-contributor-approval-permissions-for-an-organization">Get fork PR contributor approval permissions for an organization Documentation</a>
     */
    public ActionsForkPrContributorApproval actionsGetForkPrContributorApprovalPermissionsOrganization(String org) throws RestClientException {
        return actionsGetForkPrContributorApprovalPermissionsOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get fork PR contributor approval permissions for an organization
     * Gets the fork PR contributor approval policy for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsForkPrContributorApproval&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-fork-pr-contributor-approval-permissions-for-an-organization">Get fork PR contributor approval permissions for an organization Documentation</a>
     */
    public ResponseEntity<ActionsForkPrContributorApproval> actionsGetForkPrContributorApprovalPermissionsOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetForkPrContributorApprovalPermissionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/fork-pr-contributor-approval").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsForkPrContributorApproval> returnType = new ParameterizedTypeReference<ActionsForkPrContributorApproval>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get fork PR contributor approval permissions for a repository
     * Gets the fork PR contributor approval policy for a repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsForkPrContributorApproval
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-fork-pr-contributor-approval-permissions-for-a-repository">Get fork PR contributor approval permissions for a repository Documentation</a>
     */
    public ActionsForkPrContributorApproval actionsGetForkPrContributorApprovalPermissionsRepository(String owner, String repo) throws RestClientException {
        return actionsGetForkPrContributorApprovalPermissionsRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get fork PR contributor approval permissions for a repository
     * Gets the fork PR contributor approval policy for a repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsForkPrContributorApproval&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-fork-pr-contributor-approval-permissions-for-a-repository">Get fork PR contributor approval permissions for a repository Documentation</a>
     */
    public ResponseEntity<ActionsForkPrContributorApproval> actionsGetForkPrContributorApprovalPermissionsRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetForkPrContributorApprovalPermissionsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetForkPrContributorApprovalPermissionsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/fork-pr-contributor-approval").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsForkPrContributorApproval> returnType = new ParameterizedTypeReference<ActionsForkPrContributorApproval>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get default workflow permissions for an organization
     * Gets the default workflow permissions granted to the &#x60;GITHUB_TOKEN&#x60; when running workflows in an organization, as well as whether GitHub Actions can submit approving pull request reviews. For more information, see \&quot;[Setting the permissions of the GITHUB_TOKEN for your organization](https://docs.github.com/organizations/managing-organization-settings/disabling-or-limiting-github-actions-for-your-organization#setting-the-permissions-of-the-github_token-for-your-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsGetDefaultWorkflowPermissions
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-default-workflow-permissions-for-an-organization">Get default workflow permissions for an organization Documentation</a>
     */
    public ActionsGetDefaultWorkflowPermissions actionsGetGithubActionsDefaultWorkflowPermissionsOrganization(String org) throws RestClientException {
        return actionsGetGithubActionsDefaultWorkflowPermissionsOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get default workflow permissions for an organization
     * Gets the default workflow permissions granted to the &#x60;GITHUB_TOKEN&#x60; when running workflows in an organization, as well as whether GitHub Actions can submit approving pull request reviews. For more information, see \&quot;[Setting the permissions of the GITHUB_TOKEN for your organization](https://docs.github.com/organizations/managing-organization-settings/disabling-or-limiting-github-actions-for-your-organization#setting-the-permissions-of-the-github_token-for-your-organization).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsGetDefaultWorkflowPermissions&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-default-workflow-permissions-for-an-organization">Get default workflow permissions for an organization Documentation</a>
     */
    public ResponseEntity<ActionsGetDefaultWorkflowPermissions> actionsGetGithubActionsDefaultWorkflowPermissionsOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetGithubActionsDefaultWorkflowPermissionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/workflow").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsGetDefaultWorkflowPermissions> returnType = new ParameterizedTypeReference<ActionsGetDefaultWorkflowPermissions>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get default workflow permissions for a repository
     * Gets the default workflow permissions granted to the &#x60;GITHUB_TOKEN&#x60; when running workflows in a repository, as well as if GitHub Actions can submit approving pull request reviews. For more information, see \&quot;[Setting the permissions of the GITHUB_TOKEN for your repository](https://docs.github.com/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository#setting-the-permissions-of-the-github_token-for-your-repository).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsGetDefaultWorkflowPermissions
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-default-workflow-permissions-for-a-repository">Get default workflow permissions for a repository Documentation</a>
     */
    public ActionsGetDefaultWorkflowPermissions actionsGetGithubActionsDefaultWorkflowPermissionsRepository(String owner, String repo) throws RestClientException {
        return actionsGetGithubActionsDefaultWorkflowPermissionsRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get default workflow permissions for a repository
     * Gets the default workflow permissions granted to the &#x60;GITHUB_TOKEN&#x60; when running workflows in a repository, as well as if GitHub Actions can submit approving pull request reviews. For more information, see \&quot;[Setting the permissions of the GITHUB_TOKEN for your repository](https://docs.github.com/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository#setting-the-permissions-of-the-github_token-for-your-repository).\&quot;  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsGetDefaultWorkflowPermissions&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-default-workflow-permissions-for-a-repository">Get default workflow permissions for a repository Documentation</a>
     */
    public ResponseEntity<ActionsGetDefaultWorkflowPermissions> actionsGetGithubActionsDefaultWorkflowPermissionsRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetGithubActionsDefaultWorkflowPermissionsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetGithubActionsDefaultWorkflowPermissionsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/workflow").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsGetDefaultWorkflowPermissions> returnType = new ParameterizedTypeReference<ActionsGetDefaultWorkflowPermissions>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions permissions for an organization
     * Gets the GitHub Actions permissions policy for repositories and allowed actions and reusable workflows in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsOrganizationPermissions
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-github-actions-permissions-for-an-organization">Get GitHub Actions permissions for an organization Documentation</a>
     */
    public ActionsOrganizationPermissions actionsGetGithubActionsPermissionsOrganization(String org) throws RestClientException {
        return actionsGetGithubActionsPermissionsOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get GitHub Actions permissions for an organization
     * Gets the GitHub Actions permissions policy for repositories and allowed actions and reusable workflows in an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsOrganizationPermissions&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-github-actions-permissions-for-an-organization">Get GitHub Actions permissions for an organization Documentation</a>
     */
    public ResponseEntity<ActionsOrganizationPermissions> actionsGetGithubActionsPermissionsOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetGithubActionsPermissionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsOrganizationPermissions> returnType = new ParameterizedTypeReference<ActionsOrganizationPermissions>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub Actions permissions for a repository
     * Gets the GitHub Actions permissions policy for a repository, including whether GitHub Actions is enabled and the actions and reusable workflows allowed to run in the repository.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsRepositoryPermissions
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-github-actions-permissions-for-a-repository">Get GitHub Actions permissions for a repository Documentation</a>
     */
    public ActionsRepositoryPermissions actionsGetGithubActionsPermissionsRepository(String owner, String repo) throws RestClientException {
        return actionsGetGithubActionsPermissionsRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get GitHub Actions permissions for a repository
     * Gets the GitHub Actions permissions policy for a repository, including whether GitHub Actions is enabled and the actions and reusable workflows allowed to run in the repository.  OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsRepositoryPermissions&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-github-actions-permissions-for-a-repository">Get GitHub Actions permissions for a repository Documentation</a>
     */
    public ResponseEntity<ActionsRepositoryPermissions> actionsGetGithubActionsPermissionsRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetGithubActionsPermissionsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetGithubActionsPermissionsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsRepositoryPermissions> returnType = new ParameterizedTypeReference<ActionsRepositoryPermissions>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a GitHub-hosted runner for an organization
     * Gets a GitHub-hosted runner configured in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hostedRunnerId Unique identifier of the GitHub-hosted runner. (required)
     * @return ActionsHostedRunner
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-a-github-hosted-runner-for-an-organization">Get a GitHub-hosted runner for an organization Documentation</a>
     */
    public ActionsHostedRunner actionsGetHostedRunnerForOrg(String org, Integer hostedRunnerId) throws RestClientException {
        return actionsGetHostedRunnerForOrgWithHttpInfo(org, hostedRunnerId).getBody();
    }

    /**
     * Get a GitHub-hosted runner for an organization
     * Gets a GitHub-hosted runner configured in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hostedRunnerId Unique identifier of the GitHub-hosted runner. (required)
     * @return ResponseEntity&lt;ActionsHostedRunner&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-a-github-hosted-runner-for-an-organization">Get a GitHub-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<ActionsHostedRunner> actionsGetHostedRunnerForOrgWithHttpInfo(String org, Integer hostedRunnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetHostedRunnerForOrg");
        }
        // verify the required parameter 'hostedRunnerId' is set
        if (hostedRunnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hostedRunnerId' when calling actionsGetHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hosted_runner_id", hostedRunnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/{hosted_runner_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsHostedRunner> returnType = new ParameterizedTypeReference<ActionsHostedRunner>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub-owned images for GitHub-hosted runners in an organization
     * Get the list of GitHub-owned images available for GitHub-hosted runners for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse2005
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-github-owned-images-for-github-hosted-runners-in-an-organization">Get GitHub-owned images for GitHub-hosted runners in an organization Documentation</a>
     */
    public InlineResponse2005 actionsGetHostedRunnersGithubOwnedImagesForOrg(String org) throws RestClientException {
        return actionsGetHostedRunnersGithubOwnedImagesForOrgWithHttpInfo(org).getBody();
    }

    /**
     * Get GitHub-owned images for GitHub-hosted runners in an organization
     * Get the list of GitHub-owned images available for GitHub-hosted runners for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2005&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-github-owned-images-for-github-hosted-runners-in-an-organization">Get GitHub-owned images for GitHub-hosted runners in an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2005> actionsGetHostedRunnersGithubOwnedImagesForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetHostedRunnersGithubOwnedImagesForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/images/github-owned").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2005> returnType = new ParameterizedTypeReference<InlineResponse2005>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get limits on GitHub-hosted runners for an organization
     * Get the GitHub-hosted runners limits for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsHostedRunnerLimits
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-limits-on-github-hosted-runners-for-an-organization">Get limits on GitHub-hosted runners for an organization Documentation</a>
     */
    public ActionsHostedRunnerLimits actionsGetHostedRunnersLimitsForOrg(String org) throws RestClientException {
        return actionsGetHostedRunnersLimitsForOrgWithHttpInfo(org).getBody();
    }

    /**
     * Get limits on GitHub-hosted runners for an organization
     * Get the GitHub-hosted runners limits for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsHostedRunnerLimits&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-limits-on-github-hosted-runners-for-an-organization">Get limits on GitHub-hosted runners for an organization Documentation</a>
     */
    public ResponseEntity<ActionsHostedRunnerLimits> actionsGetHostedRunnersLimitsForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetHostedRunnersLimitsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/limits").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsHostedRunnerLimits> returnType = new ParameterizedTypeReference<ActionsHostedRunnerLimits>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get GitHub-hosted runners machine specs for an organization
     * Get the list of machine specs available for GitHub-hosted runners for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse2006
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-github-hosted-runners-machine-specs-for-an-organization">Get GitHub-hosted runners machine specs for an organization Documentation</a>
     */
    public InlineResponse2006 actionsGetHostedRunnersMachineSpecsForOrg(String org) throws RestClientException {
        return actionsGetHostedRunnersMachineSpecsForOrgWithHttpInfo(org).getBody();
    }

    /**
     * Get GitHub-hosted runners machine specs for an organization
     * Get the list of machine specs available for GitHub-hosted runners for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2006&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-github-hosted-runners-machine-specs-for-an-organization">Get GitHub-hosted runners machine specs for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2006> actionsGetHostedRunnersMachineSpecsForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetHostedRunnersMachineSpecsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/machine-sizes").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2006> returnType = new ParameterizedTypeReference<InlineResponse2006>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get partner images for GitHub-hosted runners in an organization
     * Get the list of partner images available for GitHub-hosted runners for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse2005
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-partner-images-for-github-hosted-runners-in-an-organization">Get partner images for GitHub-hosted runners in an organization Documentation</a>
     */
    public InlineResponse2005 actionsGetHostedRunnersPartnerImagesForOrg(String org) throws RestClientException {
        return actionsGetHostedRunnersPartnerImagesForOrgWithHttpInfo(org).getBody();
    }

    /**
     * Get partner images for GitHub-hosted runners in an organization
     * Get the list of partner images available for GitHub-hosted runners for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2005&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-partner-images-for-github-hosted-runners-in-an-organization">Get partner images for GitHub-hosted runners in an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2005> actionsGetHostedRunnersPartnerImagesForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetHostedRunnersPartnerImagesForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/images/partner").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2005> returnType = new ParameterizedTypeReference<InlineResponse2005>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get platforms for GitHub-hosted runners in an organization
     * Get the list of platforms available for GitHub-hosted runners for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse2007
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-platforms-for-github-hosted-runners-in-an-organization">Get platforms for GitHub-hosted runners in an organization Documentation</a>
     */
    public InlineResponse2007 actionsGetHostedRunnersPlatformsForOrg(String org) throws RestClientException {
        return actionsGetHostedRunnersPlatformsForOrgWithHttpInfo(org).getBody();
    }

    /**
     * Get platforms for GitHub-hosted runners in an organization
     * Get the list of platforms available for GitHub-hosted runners for an organization.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2007&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#get-platforms-for-github-hosted-runners-in-an-organization">Get platforms for GitHub-hosted runners in an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2007> actionsGetHostedRunnersPlatformsForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetHostedRunnersPlatformsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/platforms").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2007> returnType = new ParameterizedTypeReference<InlineResponse2007>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a job for a workflow run
     * Gets a specific job in a workflow run.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param jobId The unique identifier of the job. (required)
     * @return Job
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#get-a-job-for-a-workflow-run">Get a job for a workflow run Documentation</a>
     */
    public Job actionsGetJobForWorkflowRun(String owner, String repo, Long jobId) throws RestClientException {
        return actionsGetJobForWorkflowRunWithHttpInfo(owner, repo, jobId).getBody();
    }

    /**
     * Get a job for a workflow run
     * Gets a specific job in a workflow run.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param jobId The unique identifier of the job. (required)
     * @return ResponseEntity&lt;Job&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#get-a-job-for-a-workflow-run">Get a job for a workflow run Documentation</a>
     */
    public ResponseEntity<Job> actionsGetJobForWorkflowRunWithHttpInfo(String owner, String repo, Long jobId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetJobForWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetJobForWorkflowRun");
        }
        // verify the required parameter 'jobId' is set
        if (jobId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'jobId' when calling actionsGetJobForWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("job_id", jobId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/jobs/{job_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Job> returnType = new ParameterizedTypeReference<Job>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organization Actions policies
     * List all Actions policies for an organization.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param hasParents Include policies configured at higher levels that apply to this organization (optional, default to true)
     * @return InlineResponse20010
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#list-organization-actions-policies">List organization Actions policies Documentation</a>
     */
    public InlineResponse20010 actionsGetOrgActionsPolicies(String org, Integer perPage, Integer page, Boolean hasParents) throws RestClientException {
        return actionsGetOrgActionsPoliciesWithHttpInfo(org, perPage, page, hasParents).getBody();
    }

    /**
     * List organization Actions policies
     * List all Actions policies for an organization.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param hasParents Include policies configured at higher levels that apply to this organization (optional, default to true)
     * @return ResponseEntity&lt;InlineResponse20010&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#list-organization-actions-policies">List organization Actions policies Documentation</a>
     */
    public ResponseEntity<InlineResponse20010> actionsGetOrgActionsPoliciesWithHttpInfo(String org, Integer perPage, Integer page, Boolean hasParents) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetOrgActionsPolicies");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/policies").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "has_parents", hasParents));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20010> returnType = new ParameterizedTypeReference<InlineResponse20010>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization Actions policy
     * Get a specific Actions policy for an organization.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ActionsPolicy
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#get-an-organization-actions-policy">Get an organization Actions policy Documentation</a>
     */
    public ActionsPolicy actionsGetOrgActionsPolicy(String org, Integer policyId) throws RestClientException {
        return actionsGetOrgActionsPolicyWithHttpInfo(org, policyId).getBody();
    }

    /**
     * Get an organization Actions policy
     * Get a specific Actions policy for an organization.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param org The organization name. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ResponseEntity&lt;ActionsPolicy&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#get-an-organization-actions-policy">Get an organization Actions policy Documentation</a>
     */
    public ResponseEntity<ActionsPolicy> actionsGetOrgActionsPolicyWithHttpInfo(String org, Integer policyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetOrgActionsPolicy");
        }
        // verify the required parameter 'policyId' is set
        if (policyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'policyId' when calling actionsGetOrgActionsPolicy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("policy_id", policyId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/policies/{policy_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPolicy> returnType = new ParameterizedTypeReference<ActionsPolicy>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization public key
     * Gets your public key, which you need to encrypt secrets. You need to encrypt a secret before you can create or update secrets.  The authenticated user must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsPublicKey
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-an-organization-public-key">Get an organization public key Documentation</a>
     */
    public ActionsPublicKey actionsGetOrgPublicKey(String org) throws RestClientException {
        return actionsGetOrgPublicKeyWithHttpInfo(org).getBody();
    }

    /**
     * Get an organization public key
     * Gets your public key, which you need to encrypt secrets. You need to encrypt a secret before you can create or update secrets.  The authenticated user must have collaborator access to a repository to create, update, or read secrets.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsPublicKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-an-organization-public-key">Get an organization public key Documentation</a>
     */
    public ResponseEntity<ActionsPublicKey> actionsGetOrgPublicKeyWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetOrgPublicKey");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets/public-key").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPublicKey> returnType = new ParameterizedTypeReference<ActionsPublicKey>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization secret
     * Gets a single organization secret without revealing its encrypted value.  The authenticated user must have collaborator access to a repository to create, update, or read secrets  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return OrganizationActionsSecret
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-an-organization-secret">Get an organization secret Documentation</a>
     */
    public OrganizationActionsSecret actionsGetOrgSecret(String org, String secretName) throws RestClientException {
        return actionsGetOrgSecretWithHttpInfo(org, secretName).getBody();
    }

    /**
     * Get an organization secret
     * Gets a single organization secret without revealing its encrypted value.  The authenticated user must have collaborator access to a repository to create, update, or read secrets  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;OrganizationActionsSecret&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-an-organization-secret">Get an organization secret Documentation</a>
     */
    public ResponseEntity<OrganizationActionsSecret> actionsGetOrgSecretWithHttpInfo(String org, String secretName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetOrgSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsGetOrgSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrganizationActionsSecret> returnType = new ParameterizedTypeReference<OrganizationActionsSecret>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an organization variable
     * Gets a specific variable in an organization.  The authenticated user must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return OrganizationActionsVariable
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#get-an-organization-variable">Get an organization variable Documentation</a>
     */
    public OrganizationActionsVariable actionsGetOrgVariable(String org, String name) throws RestClientException {
        return actionsGetOrgVariableWithHttpInfo(org, name).getBody();
    }

    /**
     * Get an organization variable
     * Gets a specific variable in an organization.  The authenticated user must have collaborator access to a repository to create, update, or read variables.  OAuth tokens and personal access tokens (classic) need the&#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return ResponseEntity&lt;OrganizationActionsVariable&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#get-an-organization-variable">Get an organization variable Documentation</a>
     */
    public ResponseEntity<OrganizationActionsVariable> actionsGetOrgVariableWithHttpInfo(String org, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetOrgVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsGetOrgVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<OrganizationActionsVariable> returnType = new ParameterizedTypeReference<OrganizationActionsVariable>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get pending deployments for a workflow run
     * Get all deployment environments for a workflow run that are waiting for protection rules to pass.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return List&lt;PendingDeployment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-pending-deployments-for-a-workflow-run">Get pending deployments for a workflow run Documentation</a>
     */
    public List<PendingDeployment> actionsGetPendingDeploymentsForRun(String owner, String repo, Integer runId) throws RestClientException {
        return actionsGetPendingDeploymentsForRunWithHttpInfo(owner, repo, runId).getBody();
    }

    /**
     * Get pending deployments for a workflow run
     * Get all deployment environments for a workflow run that are waiting for protection rules to pass.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;List&lt;PendingDeployment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-pending-deployments-for-a-workflow-run">Get pending deployments for a workflow run Documentation</a>
     */
    public ResponseEntity<List<PendingDeployment>> actionsGetPendingDeploymentsForRunWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetPendingDeploymentsForRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetPendingDeploymentsForRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsGetPendingDeploymentsForRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/pending_deployments").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<PendingDeployment>> returnType = new ParameterizedTypeReference<List<PendingDeployment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get private repo fork PR workflow settings for an organization
     * Gets the settings for whether workflows from fork pull requests can run on private repositories in an organization.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ActionsForkPrWorkflowsPrivateRepos
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-private-repo-fork-pr-workflow-settings-for-an-organization">Get private repo fork PR workflow settings for an organization Documentation</a>
     */
    public ActionsForkPrWorkflowsPrivateRepos actionsGetPrivateRepoForkPrWorkflowsSettingsOrganization(String org) throws RestClientException {
        return actionsGetPrivateRepoForkPrWorkflowsSettingsOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get private repo fork PR workflow settings for an organization
     * Gets the settings for whether workflows from fork pull requests can run on private repositories in an organization.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsForkPrWorkflowsPrivateRepos&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-private-repo-fork-pr-workflow-settings-for-an-organization">Get private repo fork PR workflow settings for an organization Documentation</a>
     */
    public ResponseEntity<ActionsForkPrWorkflowsPrivateRepos> actionsGetPrivateRepoForkPrWorkflowsSettingsOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetPrivateRepoForkPrWorkflowsSettingsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/fork-pr-workflows-private-repos").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsForkPrWorkflowsPrivateRepos> returnType = new ParameterizedTypeReference<ActionsForkPrWorkflowsPrivateRepos>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get private repo fork PR workflow settings for a repository
     * Gets the settings for whether workflows from fork pull requests can run on a private repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsForkPrWorkflowsPrivateRepos
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-private-repo-fork-pr-workflow-settings-for-a-repository">Get private repo fork PR workflow settings for a repository Documentation</a>
     */
    public ActionsForkPrWorkflowsPrivateRepos actionsGetPrivateRepoForkPrWorkflowsSettingsRepository(String owner, String repo) throws RestClientException {
        return actionsGetPrivateRepoForkPrWorkflowsSettingsRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get private repo fork PR workflow settings for a repository
     * Gets the settings for whether workflows from fork pull requests can run on a private repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsForkPrWorkflowsPrivateRepos&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-private-repo-fork-pr-workflow-settings-for-a-repository">Get private repo fork PR workflow settings for a repository Documentation</a>
     */
    public ResponseEntity<ActionsForkPrWorkflowsPrivateRepos> actionsGetPrivateRepoForkPrWorkflowsSettingsRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetPrivateRepoForkPrWorkflowsSettingsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetPrivateRepoForkPrWorkflowsSettingsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/fork-pr-workflows-private-repos").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsForkPrWorkflowsPrivateRepos> returnType = new ParameterizedTypeReference<ActionsForkPrWorkflowsPrivateRepos>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repository Actions policies
     * List all Actions policies for a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param hasParents Include policies configured at higher levels that apply to this repository (optional, default to true)
     * @return InlineResponse20010
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#list-repository-actions-policies">List repository Actions policies Documentation</a>
     */
    public InlineResponse20010 actionsGetRepoActionsPolicies(String owner, String repo, Integer perPage, Integer page, Boolean hasParents) throws RestClientException {
        return actionsGetRepoActionsPoliciesWithHttpInfo(owner, repo, perPage, page, hasParents).getBody();
    }

    /**
     * List repository Actions policies
     * List all Actions policies for a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param hasParents Include policies configured at higher levels that apply to this repository (optional, default to true)
     * @return ResponseEntity&lt;InlineResponse20010&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#list-repository-actions-policies">List repository Actions policies Documentation</a>
     */
    public ResponseEntity<InlineResponse20010> actionsGetRepoActionsPoliciesWithHttpInfo(String owner, String repo, Integer perPage, Integer page, Boolean hasParents) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetRepoActionsPolicies");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetRepoActionsPolicies");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/policies").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "has_parents", hasParents));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20010> returnType = new ParameterizedTypeReference<InlineResponse20010>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a repository Actions policy
     * Get a specific Actions policy for a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ActionsPolicy
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#get-a-repository-actions-policy">Get a repository Actions policy Documentation</a>
     */
    public ActionsPolicy actionsGetRepoActionsPolicy(String owner, String repo, Integer policyId) throws RestClientException {
        return actionsGetRepoActionsPolicyWithHttpInfo(owner, repo, policyId).getBody();
    }

    /**
     * Get a repository Actions policy
     * Get a specific Actions policy for a repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>500</b> - Internal Error
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ResponseEntity&lt;ActionsPolicy&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#get-a-repository-actions-policy">Get a repository Actions policy Documentation</a>
     */
    public ResponseEntity<ActionsPolicy> actionsGetRepoActionsPolicyWithHttpInfo(String owner, String repo, Integer policyId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetRepoActionsPolicy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetRepoActionsPolicy");
        }
        // verify the required parameter 'policyId' is set
        if (policyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'policyId' when calling actionsGetRepoActionsPolicy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("policy_id", policyId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/policies/{policy_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPolicy> returnType = new ParameterizedTypeReference<ActionsPolicy>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a repository public key
     * Gets your public key, which you need to encrypt secrets. You need to encrypt a secret before you can create or update secrets.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsPublicKey
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-a-repository-public-key">Get a repository public key Documentation</a>
     */
    public ActionsPublicKey actionsGetRepoPublicKey(String owner, String repo) throws RestClientException {
        return actionsGetRepoPublicKeyWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get a repository public key
     * Gets your public key, which you need to encrypt secrets. You need to encrypt a secret before you can create or update secrets.  Anyone with read access to the repository can use this endpoint.  If the repository is private, OAuth tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsPublicKey&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-a-repository-public-key">Get a repository public key Documentation</a>
     */
    public ResponseEntity<ActionsPublicKey> actionsGetRepoPublicKeyWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetRepoPublicKey");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetRepoPublicKey");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/secrets/public-key").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPublicKey> returnType = new ParameterizedTypeReference<ActionsPublicKey>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a repository secret
     * Gets a single repository secret without revealing its encrypted value.  The authenticated user must have collaborator access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return ActionsSecret
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-a-repository-secret">Get a repository secret Documentation</a>
     */
    public ActionsSecret actionsGetRepoSecret(String owner, String repo, String secretName) throws RestClientException {
        return actionsGetRepoSecretWithHttpInfo(owner, repo, secretName).getBody();
    }

    /**
     * Get a repository secret
     * Gets a single repository secret without revealing its encrypted value.  The authenticated user must have collaborator access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;ActionsSecret&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#get-a-repository-secret">Get a repository secret Documentation</a>
     */
    public ResponseEntity<ActionsSecret> actionsGetRepoSecretWithHttpInfo(String owner, String repo, String secretName) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetRepoSecret");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetRepoSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsGetRepoSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/secrets/{secret_name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsSecret> returnType = new ParameterizedTypeReference<ActionsSecret>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a repository variable
     * Gets a specific variable in a repository.  The authenticated user must have collaborator access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return ActionsVariable
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#get-a-repository-variable">Get a repository variable Documentation</a>
     */
    public ActionsVariable actionsGetRepoVariable(String owner, String repo, String name) throws RestClientException {
        return actionsGetRepoVariableWithHttpInfo(owner, repo, name).getBody();
    }

    /**
     * Get a repository variable
     * Gets a specific variable in a repository.  The authenticated user must have collaborator access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return ResponseEntity&lt;ActionsVariable&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#get-a-repository-variable">Get a repository variable Documentation</a>
     */
    public ResponseEntity<ActionsVariable> actionsGetRepoVariableWithHttpInfo(String owner, String repo, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetRepoVariable");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetRepoVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsGetRepoVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsVariable> returnType = new ParameterizedTypeReference<ActionsVariable>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get the review history for a workflow run
     * Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return List&lt;EnvironmentApprovals&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-the-review-history-for-a-workflow-run">Get the review history for a workflow run Documentation</a>
     */
    public List<EnvironmentApprovals> actionsGetReviewsForRun(String owner, String repo, Integer runId) throws RestClientException {
        return actionsGetReviewsForRunWithHttpInfo(owner, repo, runId).getBody();
    }

    /**
     * Get the review history for a workflow run
     * Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;List&lt;EnvironmentApprovals&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-the-review-history-for-a-workflow-run">Get the review history for a workflow run Documentation</a>
     */
    public ResponseEntity<List<EnvironmentApprovals>> actionsGetReviewsForRunWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetReviewsForRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetReviewsForRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsGetReviewsForRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/approvals").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<EnvironmentApprovals>> returnType = new ParameterizedTypeReference<List<EnvironmentApprovals>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get runner version end-of-life schedule for an organization
     * Gets the end-of-life schedule for a specific runner version in an organization. Returns the runner version and the dates when registration and runtime support will end.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param version The runner version to look up. (required)
     * @return InlineResponse20016
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#get-runner-version-end-of-life-schedule-for-an-organization">Get runner version end-of-life schedule for an organization Documentation</a>
     */
    public InlineResponse20016 actionsGetRunnerVersionDeprecationForOrg(String org, String version) throws RestClientException {
        return actionsGetRunnerVersionDeprecationForOrgWithHttpInfo(org, version).getBody();
    }

    /**
     * Get runner version end-of-life schedule for an organization
     * Gets the end-of-life schedule for a specific runner version in an organization. Returns the runner version and the dates when registration and runtime support will end.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param version The runner version to look up. (required)
     * @return ResponseEntity&lt;InlineResponse20016&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#get-runner-version-end-of-life-schedule-for-an-organization">Get runner version end-of-life schedule for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20016> actionsGetRunnerVersionDeprecationForOrgWithHttpInfo(String org, String version) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetRunnerVersionDeprecationForOrg");
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'version' when calling actionsGetRunnerVersionDeprecationForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("version", version);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/deprecations/{version}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20016> returnType = new ParameterizedTypeReference<InlineResponse20016>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get runner version end-of-life schedule for a repository
     * Gets the end-of-life schedule for a specific runner version in a repository. Returns the runner version and the dates when registration and runtime support will end.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param version The runner version to look up. (required)
     * @return InlineResponse20016
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#get-runner-version-end-of-life-schedule-for-a-repository">Get runner version end-of-life schedule for a repository Documentation</a>
     */
    public InlineResponse20016 actionsGetRunnerVersionDeprecationForRepo(String owner, String repo, String version) throws RestClientException {
        return actionsGetRunnerVersionDeprecationForRepoWithHttpInfo(owner, repo, version).getBody();
    }

    /**
     * Get runner version end-of-life schedule for a repository
     * Gets the end-of-life schedule for a specific runner version in a repository. Returns the runner version and the dates when registration and runtime support will end.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param version The runner version to look up. (required)
     * @return ResponseEntity&lt;InlineResponse20016&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#get-runner-version-end-of-life-schedule-for-a-repository">Get runner version end-of-life schedule for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20016> actionsGetRunnerVersionDeprecationForRepoWithHttpInfo(String owner, String repo, String version) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetRunnerVersionDeprecationForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetRunnerVersionDeprecationForRepo");
        }
        // verify the required parameter 'version' is set
        if (version == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'version' when calling actionsGetRunnerVersionDeprecationForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("version", version);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/deprecations/{version}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20016> returnType = new ParameterizedTypeReference<InlineResponse20016>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a self-hosted runner for an organization
     * Gets a specific self-hosted runner configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return Runner
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#get-a-self-hosted-runner-for-an-organization">Get a self-hosted runner for an organization Documentation</a>
     */
    public Runner actionsGetSelfHostedRunnerForOrg(String org, Integer runnerId) throws RestClientException {
        return actionsGetSelfHostedRunnerForOrgWithHttpInfo(org, runnerId).getBody();
    }

    /**
     * Get a self-hosted runner for an organization
     * Gets a specific self-hosted runner configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;Runner&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#get-a-self-hosted-runner-for-an-organization">Get a self-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<Runner> actionsGetSelfHostedRunnerForOrgWithHttpInfo(String org, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsGetSelfHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/{runner_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Runner> returnType = new ParameterizedTypeReference<Runner>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a self-hosted runner for a repository
     * Gets a specific self-hosted runner configured in a repository.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return Runner
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#get-a-self-hosted-runner-for-a-repository">Get a self-hosted runner for a repository Documentation</a>
     */
    public Runner actionsGetSelfHostedRunnerForRepo(String owner, String repo, Integer runnerId) throws RestClientException {
        return actionsGetSelfHostedRunnerForRepoWithHttpInfo(owner, repo, runnerId).getBody();
    }

    /**
     * Get a self-hosted runner for a repository
     * Gets a specific self-hosted runner configured in a repository.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;Runner&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#get-a-self-hosted-runner-for-a-repository">Get a self-hosted runner for a repository Documentation</a>
     */
    public ResponseEntity<Runner> actionsGetSelfHostedRunnerForRepoWithHttpInfo(String owner, String repo, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsGetSelfHostedRunnerForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/{runner_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Runner> returnType = new ParameterizedTypeReference<Runner>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a self-hosted runner group for an organization
     * Gets a specific self-hosted runner group for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @return RunnerGroupsOrg
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#get-a-self-hosted-runner-group-for-an-organization">Get a self-hosted runner group for an organization Documentation</a>
     */
    public RunnerGroupsOrg actionsGetSelfHostedRunnerGroupForOrg(String org, Integer runnerGroupId) throws RestClientException {
        return actionsGetSelfHostedRunnerGroupForOrgWithHttpInfo(org, runnerGroupId).getBody();
    }

    /**
     * Get a self-hosted runner group for an organization
     * Gets a specific self-hosted runner group for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @return ResponseEntity&lt;RunnerGroupsOrg&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#get-a-self-hosted-runner-group-for-an-organization">Get a self-hosted runner group for an organization Documentation</a>
     */
    public ResponseEntity<RunnerGroupsOrg> actionsGetSelfHostedRunnerGroupForOrgWithHttpInfo(String org, Integer runnerGroupId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetSelfHostedRunnerGroupForOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsGetSelfHostedRunnerGroupForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<RunnerGroupsOrg> returnType = new ParameterizedTypeReference<RunnerGroupsOrg>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get self-hosted runners settings for an organization
     * Gets the settings for self-hosted runners for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return SelfHostedRunnersSettings
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-self-hosted-runners-settings-for-an-organization">Get self-hosted runners settings for an organization Documentation</a>
     */
    public SelfHostedRunnersSettings actionsGetSelfHostedRunnersPermissionsOrganization(String org) throws RestClientException {
        return actionsGetSelfHostedRunnersPermissionsOrganizationWithHttpInfo(org).getBody();
    }

    /**
     * Get self-hosted runners settings for an organization
     * Gets the settings for self-hosted runners for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;SelfHostedRunnersSettings&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-self-hosted-runners-settings-for-an-organization">Get self-hosted runners settings for an organization Documentation</a>
     */
    public ResponseEntity<SelfHostedRunnersSettings> actionsGetSelfHostedRunnersPermissionsOrganizationWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsGetSelfHostedRunnersPermissionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/self-hosted-runners").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<SelfHostedRunnersSettings> returnType = new ParameterizedTypeReference<SelfHostedRunnersSettings>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a workflow
     * Gets a specific workflow. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @return Workflow
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#get-a-workflow">Get a workflow Documentation</a>
     */
    public Workflow actionsGetWorkflow(String owner, String repo, WorkflowId workflowId) throws RestClientException {
        return actionsGetWorkflowWithHttpInfo(owner, repo, workflowId).getBody();
    }

    /**
     * Get a workflow
     * Gets a specific workflow. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @return ResponseEntity&lt;Workflow&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#get-a-workflow">Get a workflow Documentation</a>
     */
    public ResponseEntity<Workflow> actionsGetWorkflowWithHttpInfo(String owner, String repo, WorkflowId workflowId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetWorkflow");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetWorkflow");
        }
        // verify the required parameter 'workflowId' is set
        if (workflowId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'workflowId' when calling actionsGetWorkflow");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("workflow_id", workflowId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/workflows/{workflow_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Workflow> returnType = new ParameterizedTypeReference<Workflow>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get the level of access for workflows outside of the repository
     * Gets the level of access that workflows outside of the repository have to actions and reusable workflows in the repository. This endpoint only applies to private repositories. For more information, see \&quot;[Allowing access to components in a private repository](https://docs.github.com/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository#allowing-access-to-components-in-a-private-repository).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ActionsWorkflowAccessToRepository
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-the-level-of-access-for-workflows-outside-of-the-repository">Get the level of access for workflows outside of the repository Documentation</a>
     */
    public ActionsWorkflowAccessToRepository actionsGetWorkflowAccessToRepository(String owner, String repo) throws RestClientException {
        return actionsGetWorkflowAccessToRepositoryWithHttpInfo(owner, repo).getBody();
    }

    /**
     * Get the level of access for workflows outside of the repository
     * Gets the level of access that workflows outside of the repository have to actions and reusable workflows in the repository. This endpoint only applies to private repositories. For more information, see \&quot;[Allowing access to components in a private repository](https://docs.github.com/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository#allowing-access-to-components-in-a-private-repository).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ActionsWorkflowAccessToRepository&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#get-the-level-of-access-for-workflows-outside-of-the-repository">Get the level of access for workflows outside of the repository Documentation</a>
     */
    public ResponseEntity<ActionsWorkflowAccessToRepository> actionsGetWorkflowAccessToRepositoryWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetWorkflowAccessToRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetWorkflowAccessToRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/access").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsWorkflowAccessToRepository> returnType = new ParameterizedTypeReference<ActionsWorkflowAccessToRepository>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a workflow run
     * Gets a specific workflow run.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param excludePullRequests If &#x60;true&#x60; pull requests are omitted from the response (empty array). (optional, default to false)
     * @return WorkflowRun
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-a-workflow-run">Get a workflow run Documentation</a>
     */
    public WorkflowRun actionsGetWorkflowRun(String owner, String repo, Integer runId, Boolean excludePullRequests) throws RestClientException {
        return actionsGetWorkflowRunWithHttpInfo(owner, repo, runId, excludePullRequests).getBody();
    }

    /**
     * Get a workflow run
     * Gets a specific workflow run.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param excludePullRequests If &#x60;true&#x60; pull requests are omitted from the response (empty array). (optional, default to false)
     * @return ResponseEntity&lt;WorkflowRun&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-a-workflow-run">Get a workflow run Documentation</a>
     */
    public ResponseEntity<WorkflowRun> actionsGetWorkflowRunWithHttpInfo(String owner, String repo, Integer runId, Boolean excludePullRequests) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetWorkflowRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsGetWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "exclude_pull_requests", excludePullRequests));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<WorkflowRun> returnType = new ParameterizedTypeReference<WorkflowRun>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a workflow run attempt
     * Gets a specific workflow run attempt.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param attemptNumber The attempt number of the workflow run. (required)
     * @param excludePullRequests If &#x60;true&#x60; pull requests are omitted from the response (empty array). (optional, default to false)
     * @return WorkflowRun
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-a-workflow-run-attempt">Get a workflow run attempt Documentation</a>
     */
    public WorkflowRun actionsGetWorkflowRunAttempt(String owner, String repo, Integer runId, Integer attemptNumber, Boolean excludePullRequests) throws RestClientException {
        return actionsGetWorkflowRunAttemptWithHttpInfo(owner, repo, runId, attemptNumber, excludePullRequests).getBody();
    }

    /**
     * Get a workflow run attempt
     * Gets a specific workflow run attempt.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param attemptNumber The attempt number of the workflow run. (required)
     * @param excludePullRequests If &#x60;true&#x60; pull requests are omitted from the response (empty array). (optional, default to false)
     * @return ResponseEntity&lt;WorkflowRun&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-a-workflow-run-attempt">Get a workflow run attempt Documentation</a>
     */
    public ResponseEntity<WorkflowRun> actionsGetWorkflowRunAttemptWithHttpInfo(String owner, String repo, Integer runId, Integer attemptNumber, Boolean excludePullRequests) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetWorkflowRunAttempt");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetWorkflowRunAttempt");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsGetWorkflowRunAttempt");
        }
        // verify the required parameter 'attemptNumber' is set
        if (attemptNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'attemptNumber' when calling actionsGetWorkflowRunAttempt");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        uriVariables.put("attempt_number", attemptNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/attempts/{attempt_number}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "exclude_pull_requests", excludePullRequests));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<WorkflowRun> returnType = new ParameterizedTypeReference<WorkflowRun>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get workflow run usage
     * &gt; [!WARNING]   &gt; This endpoint is in the process of closing down. Refer to \&quot;[Actions Get workflow usage and Get workflow run usage endpoints closing down](https://github.blog/changelog/2025-02-02-actions-get-workflow-usage-and-get-workflow-run-usage-endpoints-closing-down/)\&quot; for more information.  Gets the number of billable minutes and total run time for a specific workflow run. Billable minutes only apply to workflows in private repositories that use GitHub-hosted runners. Usage is listed for each GitHub-hosted runner operating system in milliseconds. Any job re-runs are also included in the usage. The usage does not include the multiplier for macOS and Windows runners and is not rounded up to the nearest whole minute. For more information, see \&quot;[Managing billing for GitHub Actions](https://docs.github.com/github/setting-up-and-managing-billing-and-payments-on-github/managing-billing-for-github-actions)\&quot;.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return WorkflowRunUsage
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-workflow-run-usage">Get workflow run usage Documentation</a>
     */
    public WorkflowRunUsage actionsGetWorkflowRunUsage(String owner, String repo, Integer runId) throws RestClientException {
        return actionsGetWorkflowRunUsageWithHttpInfo(owner, repo, runId).getBody();
    }

    /**
     * Get workflow run usage
     * &gt; [!WARNING]   &gt; This endpoint is in the process of closing down. Refer to \&quot;[Actions Get workflow usage and Get workflow run usage endpoints closing down](https://github.blog/changelog/2025-02-02-actions-get-workflow-usage-and-get-workflow-run-usage-endpoints-closing-down/)\&quot; for more information.  Gets the number of billable minutes and total run time for a specific workflow run. Billable minutes only apply to workflows in private repositories that use GitHub-hosted runners. Usage is listed for each GitHub-hosted runner operating system in milliseconds. Any job re-runs are also included in the usage. The usage does not include the multiplier for macOS and Windows runners and is not rounded up to the nearest whole minute. For more information, see \&quot;[Managing billing for GitHub Actions](https://docs.github.com/github/setting-up-and-managing-billing-and-payments-on-github/managing-billing-for-github-actions)\&quot;.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;WorkflowRunUsage&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#get-workflow-run-usage">Get workflow run usage Documentation</a>
     */
    public ResponseEntity<WorkflowRunUsage> actionsGetWorkflowRunUsageWithHttpInfo(String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetWorkflowRunUsage");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetWorkflowRunUsage");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsGetWorkflowRunUsage");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/timing").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<WorkflowRunUsage> returnType = new ParameterizedTypeReference<WorkflowRunUsage>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get workflow usage
     * &gt; [!WARNING]   &gt; This endpoint is in the process of closing down. Refer to \&quot;[Actions Get workflow usage and Get workflow run usage endpoints closing down](https://github.blog/changelog/2025-02-02-actions-get-workflow-usage-and-get-workflow-run-usage-endpoints-closing-down/)\&quot; for more information.  Gets the number of billable minutes used by a specific workflow during the current billing cycle. Billable minutes only apply to workflows in private repositories that use GitHub-hosted runners. Usage is listed for each GitHub-hosted runner operating system in milliseconds. Any job re-runs are also included in the usage. The usage does not include the multiplier for macOS and Windows runners and is not rounded up to the nearest whole minute. For more information, see \&quot;[Managing billing for GitHub Actions](https://docs.github.com/github/setting-up-and-managing-billing-and-payments-on-github/managing-billing-for-github-actions)\&quot;.  You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @return WorkflowUsage
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#get-workflow-usage">Get workflow usage Documentation</a>
     */
    public WorkflowUsage actionsGetWorkflowUsage(String owner, String repo, WorkflowId workflowId) throws RestClientException {
        return actionsGetWorkflowUsageWithHttpInfo(owner, repo, workflowId).getBody();
    }

    /**
     * Get workflow usage
     * &gt; [!WARNING]   &gt; This endpoint is in the process of closing down. Refer to \&quot;[Actions Get workflow usage and Get workflow run usage endpoints closing down](https://github.blog/changelog/2025-02-02-actions-get-workflow-usage-and-get-workflow-run-usage-endpoints-closing-down/)\&quot; for more information.  Gets the number of billable minutes used by a specific workflow during the current billing cycle. Billable minutes only apply to workflows in private repositories that use GitHub-hosted runners. Usage is listed for each GitHub-hosted runner operating system in milliseconds. Any job re-runs are also included in the usage. The usage does not include the multiplier for macOS and Windows runners and is not rounded up to the nearest whole minute. For more information, see \&quot;[Managing billing for GitHub Actions](https://docs.github.com/github/setting-up-and-managing-billing-and-payments-on-github/managing-billing-for-github-actions)\&quot;.  You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @return ResponseEntity&lt;WorkflowUsage&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#get-workflow-usage">Get workflow usage Documentation</a>
     */
    public ResponseEntity<WorkflowUsage> actionsGetWorkflowUsageWithHttpInfo(String owner, String repo, WorkflowId workflowId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsGetWorkflowUsage");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsGetWorkflowUsage");
        }
        // verify the required parameter 'workflowId' is set
        if (workflowId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'workflowId' when calling actionsGetWorkflowUsage");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("workflow_id", workflowId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/workflows/{workflow_id}/timing").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<WorkflowUsage> returnType = new ParameterizedTypeReference<WorkflowUsage>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List artifacts for a repository
     * Lists all artifacts for a repository.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param name The name field of an artifact. When specified, only artifacts with this name will be returned. (optional)
     * @return InlineResponse20031
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#list-artifacts-for-a-repository">List artifacts for a repository Documentation</a>
     */
    public InlineResponse20031 actionsListArtifactsForRepo(String owner, String repo, Integer perPage, Integer page, String name) throws RestClientException {
        return actionsListArtifactsForRepoWithHttpInfo(owner, repo, perPage, page, name).getBody();
    }

    /**
     * List artifacts for a repository
     * Lists all artifacts for a repository.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param name The name field of an artifact. When specified, only artifacts with this name will be returned. (optional)
     * @return ResponseEntity&lt;InlineResponse20031&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#list-artifacts-for-a-repository">List artifacts for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20031> actionsListArtifactsForRepoWithHttpInfo(String owner, String repo, Integer perPage, Integer page, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListArtifactsForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListArtifactsForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/artifacts").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "name", name));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20031> returnType = new ParameterizedTypeReference<InlineResponse20031>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List concurrency groups for a repository
     * Lists the active concurrency groups for a repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return ConcurrencyGroupList
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/concurrency-groups#list-concurrency-groups-for-a-repository">List concurrency groups for a repository Documentation</a>
     */
    public ConcurrencyGroupList actionsListConcurrencyGroupsForRepository(String owner, String repo, Integer perPage, String after) throws RestClientException {
        return actionsListConcurrencyGroupsForRepositoryWithHttpInfo(owner, repo, perPage, after).getBody();
    }

    /**
     * List concurrency groups for a repository
     * Lists the active concurrency groups for a repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return ResponseEntity&lt;ConcurrencyGroupList&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/concurrency-groups#list-concurrency-groups-for-a-repository">List concurrency groups for a repository Documentation</a>
     */
    public ResponseEntity<ConcurrencyGroupList> actionsListConcurrencyGroupsForRepositoryWithHttpInfo(String owner, String repo, Integer perPage, String after) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListConcurrencyGroupsForRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListConcurrencyGroupsForRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/concurrency_groups").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ConcurrencyGroupList> returnType = new ParameterizedTypeReference<ConcurrencyGroupList>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List concurrency groups for a workflow run
     * Lists all concurrency groups associated with a workflow run or its jobs.  The set of groups is derived from the run&#x27;s configuration, so a group is included even when the run no longer has any items currently holding or waiting in it. In that case the &#x60;group_members&#x60; array will be empty. &#x60;total_count&#x60; reflects the number of groups the run participates in by configuration, not the number with active items.  This differs from &#x60;GET /repos/{owner}/{repo}/actions/concurrency_groups/{group_name}&#x60;, which returns 404 when a group has no active items. That endpoint reports the live state of a group repo-wide, while this endpoint reports the groups associated with a specific run by configuration.  Results are sorted by group name and support cursor-based pagination via &#x60;before&#x60; and &#x60;after&#x60;. The &#x60;after&#x60; cursor paginates forward only and does not emit a &#x60;rel&#x3D;\&quot;prev\&quot;&#x60; Link; use &#x60;before&#x60; to page backward from a forward page&#x27;s &#x60;next&#x60; cursor.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return ConcurrencyGroupRunList
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/concurrency-groups#list-concurrency-groups-for-a-workflow-run">List concurrency groups for a workflow run Documentation</a>
     */
    public ConcurrencyGroupRunList actionsListConcurrencyGroupsForWorkflowRun(String owner, String repo, Integer runId, Integer perPage, String before, String after) throws RestClientException {
        return actionsListConcurrencyGroupsForWorkflowRunWithHttpInfo(owner, repo, runId, perPage, before, after).getBody();
    }

    /**
     * List concurrency groups for a workflow run
     * Lists all concurrency groups associated with a workflow run or its jobs.  The set of groups is derived from the run&#x27;s configuration, so a group is included even when the run no longer has any items currently holding or waiting in it. In that case the &#x60;group_members&#x60; array will be empty. &#x60;total_count&#x60; reflects the number of groups the run participates in by configuration, not the number with active items.  This differs from &#x60;GET /repos/{owner}/{repo}/actions/concurrency_groups/{group_name}&#x60;, which returns 404 when a group has no active items. That endpoint reports the live state of a group repo-wide, while this endpoint reports the groups associated with a specific run by configuration.  Results are sorted by group name and support cursor-based pagination via &#x60;before&#x60; and &#x60;after&#x60;. The &#x60;after&#x60; cursor paginates forward only and does not emit a &#x60;rel&#x3D;\&quot;prev\&quot;&#x60; Link; use &#x60;before&#x60; to page backward from a forward page&#x27;s &#x60;next&#x60; cursor.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return ResponseEntity&lt;ConcurrencyGroupRunList&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/concurrency-groups#list-concurrency-groups-for-a-workflow-run">List concurrency groups for a workflow run Documentation</a>
     */
    public ResponseEntity<ConcurrencyGroupRunList> actionsListConcurrencyGroupsForWorkflowRunWithHttpInfo(String owner, String repo, Integer runId, Integer perPage, String before, String after) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListConcurrencyGroupsForWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListConcurrencyGroupsForWorkflowRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsListConcurrencyGroupsForWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/concurrency_groups").buildAndExpand(uriVariables).toUriString();
        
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
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ConcurrencyGroupRunList> returnType = new ParameterizedTypeReference<ConcurrencyGroupRunList>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List image versions of a custom image for an organization
     * List image versions of a custom image for an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse2004
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#list-image-versions-of-a-custom-image-for-an-organization">List image versions of a custom image for an organization Documentation</a>
     */
    public InlineResponse2004 actionsListCustomImageVersionsForOrg(Integer imageDefinitionId, String org) throws RestClientException {
        return actionsListCustomImageVersionsForOrgWithHttpInfo(imageDefinitionId, org).getBody();
    }

    /**
     * List image versions of a custom image for an organization
     * List image versions of a custom image for an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param imageDefinitionId Image definition ID of custom image (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2004&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#list-image-versions-of-a-custom-image-for-an-organization">List image versions of a custom image for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2004> actionsListCustomImageVersionsForOrgWithHttpInfo(Integer imageDefinitionId, String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'imageDefinitionId' is set
        if (imageDefinitionId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'imageDefinitionId' when calling actionsListCustomImageVersionsForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListCustomImageVersionsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("image_definition_id", imageDefinitionId);
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/images/custom/{image_definition_id}/versions").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2004> returnType = new ParameterizedTypeReference<InlineResponse2004>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List custom images for an organization
     * List custom images for an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return InlineResponse2003
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#list-custom-images-for-an-organization">List custom images for an organization Documentation</a>
     */
    public InlineResponse2003 actionsListCustomImagesForOrg(String org) throws RestClientException {
        return actionsListCustomImagesForOrgWithHttpInfo(org).getBody();
    }

    /**
     * List custom images for an organization
     * List custom images for an organization.  OAuth tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;InlineResponse2003&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#list-custom-images-for-an-organization">List custom images for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2003> actionsListCustomImagesForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListCustomImagesForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/images/custom").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2003> returnType = new ParameterizedTypeReference<InlineResponse2003>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List environment secrets
     * Lists all secrets available in an environment without revealing their encrypted values.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20032
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-environment-secrets">List environment secrets Documentation</a>
     */
    public InlineResponse20032 actionsListEnvironmentSecrets(String owner, String repo, String environmentName, Integer perPage, Integer page) throws RestClientException {
        return actionsListEnvironmentSecretsWithHttpInfo(owner, repo, environmentName, perPage, page).getBody();
    }

    /**
     * List environment secrets
     * Lists all secrets available in an environment without revealing their encrypted values.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20032&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-environment-secrets">List environment secrets Documentation</a>
     */
    public ResponseEntity<InlineResponse20032> actionsListEnvironmentSecretsWithHttpInfo(String owner, String repo, String environmentName, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListEnvironmentSecrets");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListEnvironmentSecrets");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsListEnvironmentSecrets");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("environment_name", environmentName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/secrets").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20032> returnType = new ParameterizedTypeReference<InlineResponse20032>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List environment variables
     * Lists all environment variables.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param perPage The number of results per page (max 30). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 10)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20033
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-environment-variables">List environment variables Documentation</a>
     */
    public InlineResponse20033 actionsListEnvironmentVariables(String owner, String repo, String environmentName, Integer perPage, Integer page) throws RestClientException {
        return actionsListEnvironmentVariablesWithHttpInfo(owner, repo, environmentName, perPage, page).getBody();
    }

    /**
     * List environment variables
     * Lists all environment variables.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @param perPage The number of results per page (max 30). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 10)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20033&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-environment-variables">List environment variables Documentation</a>
     */
    public ResponseEntity<InlineResponse20033> actionsListEnvironmentVariablesWithHttpInfo(String owner, String repo, String environmentName, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListEnvironmentVariables");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListEnvironmentVariables");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsListEnvironmentVariables");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("environment_name", environmentName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/variables").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20033> returnType = new ParameterizedTypeReference<InlineResponse20033>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List GitHub-hosted runners in a group for an organization
     * Lists the GitHub-hosted runners in an organization group.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20012
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#list-github-hosted-runners-in-a-group-for-an-organization">List GitHub-hosted runners in a group for an organization Documentation</a>
     */
    public InlineResponse20012 actionsListGithubHostedRunnersInGroupForOrg(String org, Integer runnerGroupId, Integer perPage, Integer page) throws RestClientException {
        return actionsListGithubHostedRunnersInGroupForOrgWithHttpInfo(org, runnerGroupId, perPage, page).getBody();
    }

    /**
     * List GitHub-hosted runners in a group for an organization
     * Lists the GitHub-hosted runners in an organization group.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20012&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#list-github-hosted-runners-in-a-group-for-an-organization">List GitHub-hosted runners in a group for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20012> actionsListGithubHostedRunnersInGroupForOrgWithHttpInfo(String org, Integer runnerGroupId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListGithubHostedRunnersInGroupForOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsListGithubHostedRunnersInGroupForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/hosted-runners").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20012> returnType = new ParameterizedTypeReference<InlineResponse20012>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List GitHub-hosted runners for an organization
     * Lists all GitHub-hosted runners configured in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;manage_runner:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse2002
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#list-github-hosted-runners-for-an-organization">List GitHub-hosted runners for an organization Documentation</a>
     */
    public InlineResponse2002 actionsListHostedRunnersForOrg(String org, Integer perPage, Integer page) throws RestClientException {
        return actionsListHostedRunnersForOrgWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List GitHub-hosted runners for an organization
     * Lists all GitHub-hosted runners configured in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;manage_runner:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse2002&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#list-github-hosted-runners-for-an-organization">List GitHub-hosted runners for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2002> actionsListHostedRunnersForOrgWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListHostedRunnersForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2002> returnType = new ParameterizedTypeReference<InlineResponse2002>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List jobs for a workflow run
     * Lists jobs for a workflow run. You can use parameters to narrow the list of results. For more information about using parameters, see [Parameters](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#parameters).  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param filter Filters jobs by their &#x60;completed_at&#x60; timestamp. &#x60;latest&#x60; returns jobs from the most recent execution of the workflow run. &#x60;all&#x60; returns all jobs for a workflow run, including from old executions of the workflow run. (optional, default to latest)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20035
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#list-jobs-for-a-workflow-run">List jobs for a workflow run Documentation</a>
     */
    public InlineResponse20035 actionsListJobsForWorkflowRun(String owner, String repo, Integer runId, String filter, Integer perPage, Integer page) throws RestClientException {
        return actionsListJobsForWorkflowRunWithHttpInfo(owner, repo, runId, filter, perPage, page).getBody();
    }

    /**
     * List jobs for a workflow run
     * Lists jobs for a workflow run. You can use parameters to narrow the list of results. For more information about using parameters, see [Parameters](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#parameters).  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param filter Filters jobs by their &#x60;completed_at&#x60; timestamp. &#x60;latest&#x60; returns jobs from the most recent execution of the workflow run. &#x60;all&#x60; returns all jobs for a workflow run, including from old executions of the workflow run. (optional, default to latest)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20035&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#list-jobs-for-a-workflow-run">List jobs for a workflow run Documentation</a>
     */
    public ResponseEntity<InlineResponse20035> actionsListJobsForWorkflowRunWithHttpInfo(String owner, String repo, Integer runId, String filter, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListJobsForWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListJobsForWorkflowRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsListJobsForWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/jobs").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20035> returnType = new ParameterizedTypeReference<InlineResponse20035>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List jobs for a workflow run attempt
     * Lists jobs for a specific workflow run attempt. You can use parameters to narrow the list of results. For more information about using parameters, see [Parameters](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#parameters).  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint  with a private repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param attemptNumber The attempt number of the workflow run. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20035
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#list-jobs-for-a-workflow-run-attempt">List jobs for a workflow run attempt Documentation</a>
     */
    public InlineResponse20035 actionsListJobsForWorkflowRunAttempt(String owner, String repo, Integer runId, Integer attemptNumber, Integer perPage, Integer page) throws RestClientException {
        return actionsListJobsForWorkflowRunAttemptWithHttpInfo(owner, repo, runId, attemptNumber, perPage, page).getBody();
    }

    /**
     * List jobs for a workflow run attempt
     * Lists jobs for a specific workflow run attempt. You can use parameters to narrow the list of results. For more information about using parameters, see [Parameters](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#parameters).  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint  with a private repository.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param attemptNumber The attempt number of the workflow run. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20035&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-jobs#list-jobs-for-a-workflow-run-attempt">List jobs for a workflow run attempt Documentation</a>
     */
    public ResponseEntity<InlineResponse20035> actionsListJobsForWorkflowRunAttemptWithHttpInfo(String owner, String repo, Integer runId, Integer attemptNumber, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListJobsForWorkflowRunAttempt");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListJobsForWorkflowRunAttempt");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsListJobsForWorkflowRunAttempt");
        }
        // verify the required parameter 'attemptNumber' is set
        if (attemptNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'attemptNumber' when calling actionsListJobsForWorkflowRunAttempt");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        uriVariables.put("attempt_number", attemptNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/attempts/{attempt_number}/jobs").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20035> returnType = new ParameterizedTypeReference<InlineResponse20035>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List labels for a self-hosted runner for an organization
     * Lists all labels for a self-hosted runner configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-labels-for-a-self-hosted-runner-for-an-organization">List labels for a self-hosted runner for an organization Documentation</a>
     */
    public InlineResponse20017 actionsListLabelsForSelfHostedRunnerForOrg(String org, Integer runnerId) throws RestClientException {
        return actionsListLabelsForSelfHostedRunnerForOrgWithHttpInfo(org, runnerId).getBody();
    }

    /**
     * List labels for a self-hosted runner for an organization
     * Lists all labels for a self-hosted runner configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-labels-for-a-self-hosted-runner-for-an-organization">List labels for a self-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsListLabelsForSelfHostedRunnerForOrgWithHttpInfo(String org, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListLabelsForSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsListLabelsForSelfHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/{runner_id}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List labels for a self-hosted runner for a repository
     * Lists all labels for a self-hosted runner configured in a repository.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-labels-for-a-self-hosted-runner-for-a-repository">List labels for a self-hosted runner for a repository Documentation</a>
     */
    public InlineResponse20017 actionsListLabelsForSelfHostedRunnerForRepo(String owner, String repo, Integer runnerId) throws RestClientException {
        return actionsListLabelsForSelfHostedRunnerForRepoWithHttpInfo(owner, repo, runnerId).getBody();
    }

    /**
     * List labels for a self-hosted runner for a repository
     * Lists all labels for a self-hosted runner configured in a repository.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-labels-for-a-self-hosted-runner-for-a-repository">List labels for a self-hosted runner for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsListLabelsForSelfHostedRunnerForRepoWithHttpInfo(String owner, String repo, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListLabelsForSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListLabelsForSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsListLabelsForSelfHostedRunnerForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/{runner_id}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organization secrets
     * Lists all secrets available in an organization without revealing their encrypted values.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20018
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-organization-secrets">List organization secrets Documentation</a>
     */
    public InlineResponse20018 actionsListOrgSecrets(String org, Integer perPage, Integer page) throws RestClientException {
        return actionsListOrgSecretsWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List organization secrets
     * Lists all secrets available in an organization without revealing their encrypted values.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20018&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-organization-secrets">List organization secrets Documentation</a>
     */
    public ResponseEntity<InlineResponse20018> actionsListOrgSecretsWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListOrgSecrets");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20018> returnType = new ParameterizedTypeReference<InlineResponse20018>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List organization variables
     * Lists all organization variables.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 30). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 10)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20020
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-organization-variables">List organization variables Documentation</a>
     */
    public InlineResponse20020 actionsListOrgVariables(String org, Integer perPage, Integer page) throws RestClientException {
        return actionsListOrgVariablesWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List organization variables
     * Lists all organization variables.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 30). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 10)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20020&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-organization-variables">List organization variables Documentation</a>
     */
    public ResponseEntity<InlineResponse20020> actionsListOrgVariablesWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListOrgVariables");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20020> returnType = new ParameterizedTypeReference<InlineResponse20020>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repository access to a self-hosted runner group in an organization
     * Lists the repositories with access to a self-hosted runner group configured in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return InlineResponse20013
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#list-repository-access-to-a-self-hosted-runner-group-in-an-organization">List repository access to a self-hosted runner group in an organization Documentation</a>
     */
    public InlineResponse20013 actionsListRepoAccessToSelfHostedRunnerGroupInOrg(String org, Integer runnerGroupId, Integer page, Integer perPage) throws RestClientException {
        return actionsListRepoAccessToSelfHostedRunnerGroupInOrgWithHttpInfo(org, runnerGroupId, page, perPage).getBody();
    }

    /**
     * List repository access to a self-hosted runner group in an organization
     * Lists the repositories with access to a self-hosted runner group configured in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;InlineResponse20013&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#list-repository-access-to-a-self-hosted-runner-group-in-an-organization">List repository access to a self-hosted runner group in an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20013> actionsListRepoAccessToSelfHostedRunnerGroupInOrgWithHttpInfo(String org, Integer runnerGroupId, Integer page, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsListRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/repositories").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20013> returnType = new ParameterizedTypeReference<InlineResponse20013>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repository organization secrets
     * Lists all organization secrets shared with a repository without revealing their encrypted values.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20032
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-repository-organization-secrets">List repository organization secrets Documentation</a>
     */
    public InlineResponse20032 actionsListRepoOrganizationSecrets(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        return actionsListRepoOrganizationSecretsWithHttpInfo(owner, repo, perPage, page).getBody();
    }

    /**
     * List repository organization secrets
     * Lists all organization secrets shared with a repository without revealing their encrypted values.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20032&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-repository-organization-secrets">List repository organization secrets Documentation</a>
     */
    public ResponseEntity<InlineResponse20032> actionsListRepoOrganizationSecretsWithHttpInfo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListRepoOrganizationSecrets");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListRepoOrganizationSecrets");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/organization-secrets").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20032> returnType = new ParameterizedTypeReference<InlineResponse20032>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repository organization variables
     * Lists all organization variables shared with a repository.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 30). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 10)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20033
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-repository-organization-variables">List repository organization variables Documentation</a>
     */
    public InlineResponse20033 actionsListRepoOrganizationVariables(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        return actionsListRepoOrganizationVariablesWithHttpInfo(owner, repo, perPage, page).getBody();
    }

    /**
     * List repository organization variables
     * Lists all organization variables shared with a repository.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 30). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 10)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20033&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-repository-organization-variables">List repository organization variables Documentation</a>
     */
    public ResponseEntity<InlineResponse20033> actionsListRepoOrganizationVariablesWithHttpInfo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListRepoOrganizationVariables");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListRepoOrganizationVariables");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/organization-variables").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20033> returnType = new ParameterizedTypeReference<InlineResponse20033>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repository secrets
     * Lists all secrets available in a repository without revealing their encrypted values.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20032
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-repository-secrets">List repository secrets Documentation</a>
     */
    public InlineResponse20032 actionsListRepoSecrets(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        return actionsListRepoSecretsWithHttpInfo(owner, repo, perPage, page).getBody();
    }

    /**
     * List repository secrets
     * Lists all secrets available in a repository without revealing their encrypted values.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20032&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-repository-secrets">List repository secrets Documentation</a>
     */
    public ResponseEntity<InlineResponse20032> actionsListRepoSecretsWithHttpInfo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListRepoSecrets");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListRepoSecrets");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/secrets").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20032> returnType = new ParameterizedTypeReference<InlineResponse20032>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repository variables
     * Lists all repository variables.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 30). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 10)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20033
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-repository-variables">List repository variables Documentation</a>
     */
    public InlineResponse20033 actionsListRepoVariables(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        return actionsListRepoVariablesWithHttpInfo(owner, repo, perPage, page).getBody();
    }

    /**
     * List repository variables
     * Lists all repository variables.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 30). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 10)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20033&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-repository-variables">List repository variables Documentation</a>
     */
    public ResponseEntity<InlineResponse20033> actionsListRepoVariablesWithHttpInfo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListRepoVariables");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListRepoVariables");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/variables").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20033> returnType = new ParameterizedTypeReference<InlineResponse20033>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repository workflows
     * Lists the workflows in a repository.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20036
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#list-repository-workflows">List repository workflows Documentation</a>
     */
    public InlineResponse20036 actionsListRepoWorkflows(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        return actionsListRepoWorkflowsWithHttpInfo(owner, repo, perPage, page).getBody();
    }

    /**
     * List repository workflows
     * Lists the workflows in a repository.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20036&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflows#list-repository-workflows">List repository workflows Documentation</a>
     */
    public ResponseEntity<InlineResponse20036> actionsListRepoWorkflowsWithHttpInfo(String owner, String repo, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListRepoWorkflows");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListRepoWorkflows");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/workflows").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20036> returnType = new ParameterizedTypeReference<InlineResponse20036>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List runner applications for an organization
     * Lists binaries for the runner application that you can download and run.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.  If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return List&lt;RunnerApplication&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-runner-applications-for-an-organization">List runner applications for an organization Documentation</a>
     */
    public List<RunnerApplication> actionsListRunnerApplicationsForOrg(String org) throws RestClientException {
        return actionsListRunnerApplicationsForOrgWithHttpInfo(org).getBody();
    }

    /**
     * List runner applications for an organization
     * Lists binaries for the runner application that you can download and run.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.  If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;RunnerApplication&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-runner-applications-for-an-organization">List runner applications for an organization Documentation</a>
     */
    public ResponseEntity<List<RunnerApplication>> actionsListRunnerApplicationsForOrgWithHttpInfo(String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListRunnerApplicationsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/downloads").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<RunnerApplication>> returnType = new ParameterizedTypeReference<List<RunnerApplication>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List runner applications for a repository
     * Lists binaries for the runner application that you can download and run.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return List&lt;RunnerApplication&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-runner-applications-for-a-repository">List runner applications for a repository Documentation</a>
     */
    public List<RunnerApplication> actionsListRunnerApplicationsForRepo(String owner, String repo) throws RestClientException {
        return actionsListRunnerApplicationsForRepoWithHttpInfo(owner, repo).getBody();
    }

    /**
     * List runner applications for a repository
     * Lists binaries for the runner application that you can download and run.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;List&lt;RunnerApplication&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-runner-applications-for-a-repository">List runner applications for a repository Documentation</a>
     */
    public ResponseEntity<List<RunnerApplication>> actionsListRunnerApplicationsForRepoWithHttpInfo(String owner, String repo) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListRunnerApplicationsForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListRunnerApplicationsForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/downloads").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<RunnerApplication>> returnType = new ParameterizedTypeReference<List<RunnerApplication>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List selected repositories for an organization secret
     * Lists all repositories that have been selected when the &#x60;visibility&#x60; for repository access to a secret is set to &#x60;selected&#x60;.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return InlineResponse20019
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-selected-repositories-for-an-organization-secret">List selected repositories for an organization secret Documentation</a>
     */
    public InlineResponse20019 actionsListSelectedReposForOrgSecret(String org, String secretName, Integer page, Integer perPage) throws RestClientException {
        return actionsListSelectedReposForOrgSecretWithHttpInfo(org, secretName, page, perPage).getBody();
    }

    /**
     * List selected repositories for an organization secret
     * Lists all repositories that have been selected when the &#x60;visibility&#x60; for repository access to a secret is set to &#x60;selected&#x60;.  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;InlineResponse20019&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#list-selected-repositories-for-an-organization-secret">List selected repositories for an organization secret Documentation</a>
     */
    public ResponseEntity<InlineResponse20019> actionsListSelectedReposForOrgSecretWithHttpInfo(String org, String secretName, Integer page, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListSelectedReposForOrgSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsListSelectedReposForOrgSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets/{secret_name}/repositories").buildAndExpand(uriVariables).toUriString();
        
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
     * List selected repositories for an organization variable
     * Lists all repositories that can access an organization variable that is available to selected repositories.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>409</b> - Response when the visibility of the variable is not set to &#x60;selected&#x60;
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return InlineResponse20019
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-selected-repositories-for-an-organization-variable">List selected repositories for an organization variable Documentation</a>
     */
    public InlineResponse20019 actionsListSelectedReposForOrgVariable(String org, String name, Integer page, Integer perPage) throws RestClientException {
        return actionsListSelectedReposForOrgVariableWithHttpInfo(org, name, page, perPage).getBody();
    }

    /**
     * List selected repositories for an organization variable
     * Lists all repositories that can access an organization variable that is available to selected repositories.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>409</b> - Response when the visibility of the variable is not set to &#x60;selected&#x60;
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;InlineResponse20019&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#list-selected-repositories-for-an-organization-variable">List selected repositories for an organization variable Documentation</a>
     */
    public ResponseEntity<InlineResponse20019> actionsListSelectedReposForOrgVariableWithHttpInfo(String org, String name, Integer page, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListSelectedReposForOrgVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsListSelectedReposForOrgVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables/{name}/repositories").buildAndExpand(uriVariables).toUriString();
        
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
     * List selected repositories enabled for GitHub Actions in an organization
     * Lists the selected repositories that are enabled for GitHub Actions in an organization. To use this endpoint, the organization permission policy for &#x60;enabled_repositories&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse2008
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#list-selected-repositories-enabled-for-github-actions-in-an-organization">List selected repositories enabled for GitHub Actions in an organization Documentation</a>
     */
    public InlineResponse2008 actionsListSelectedRepositoriesEnabledGithubActionsOrganization(String org, Integer perPage, Integer page) throws RestClientException {
        return actionsListSelectedRepositoriesEnabledGithubActionsOrganizationWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List selected repositories enabled for GitHub Actions in an organization
     * Lists the selected repositories that are enabled for GitHub Actions in an organization. To use this endpoint, the organization permission policy for &#x60;enabled_repositories&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse2008&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#list-selected-repositories-enabled-for-github-actions-in-an-organization">List selected repositories enabled for GitHub Actions in an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2008> actionsListSelectedRepositoriesEnabledGithubActionsOrganizationWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListSelectedRepositoriesEnabledGithubActionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/repositories").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2008> returnType = new ParameterizedTypeReference<InlineResponse2008>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List repositories allowed to use self-hosted runners in an organization
     * Lists repositories that are allowed to use self-hosted runners in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse2009
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#list-repositories-allowed-to-use-self-hosted-runners-in-an-organization">List repositories allowed to use self-hosted runners in an organization Documentation</a>
     */
    public InlineResponse2009 actionsListSelectedRepositoriesSelfHostedRunnersOrganization(String org, Integer perPage, Integer page) throws RestClientException {
        return actionsListSelectedRepositoriesSelfHostedRunnersOrganizationWithHttpInfo(org, perPage, page).getBody();
    }

    /**
     * List repositories allowed to use self-hosted runners in an organization
     * Lists repositories that are allowed to use self-hosted runners in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse2009&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#list-repositories-allowed-to-use-self-hosted-runners-in-an-organization">List repositories allowed to use self-hosted runners in an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse2009> actionsListSelectedRepositoriesSelfHostedRunnersOrganizationWithHttpInfo(String org, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListSelectedRepositoriesSelfHostedRunnersOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/self-hosted-runners/repositories").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse2009> returnType = new ParameterizedTypeReference<InlineResponse2009>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List self-hosted runner groups for an organization
     * Lists all self-hosted runner groups configured in an organization and inherited from an enterprise.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param visibleToRepository Only return runner groups that are allowed to be used by this repository. (optional)
     * @return InlineResponse20011
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#list-self-hosted-runner-groups-for-an-organization">List self-hosted runner groups for an organization Documentation</a>
     */
    public InlineResponse20011 actionsListSelfHostedRunnerGroupsForOrg(String org, Integer perPage, Integer page, String visibleToRepository) throws RestClientException {
        return actionsListSelfHostedRunnerGroupsForOrgWithHttpInfo(org, perPage, page, visibleToRepository).getBody();
    }

    /**
     * List self-hosted runner groups for an organization
     * Lists all self-hosted runner groups configured in an organization and inherited from an enterprise.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param visibleToRepository Only return runner groups that are allowed to be used by this repository. (optional)
     * @return ResponseEntity&lt;InlineResponse20011&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#list-self-hosted-runner-groups-for-an-organization">List self-hosted runner groups for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20011> actionsListSelfHostedRunnerGroupsForOrgWithHttpInfo(String org, Integer perPage, Integer page, String visibleToRepository) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListSelfHostedRunnerGroupsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "visible_to_repository", visibleToRepository));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20011> returnType = new ParameterizedTypeReference<InlineResponse20011>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List self-hosted runners for an organization
     * Lists all self-hosted runners configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of a self-hosted runner. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20015
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-self-hosted-runners-for-an-organization">List self-hosted runners for an organization Documentation</a>
     */
    public InlineResponse20015 actionsListSelfHostedRunnersForOrg(String org, String name, Integer perPage, Integer page) throws RestClientException {
        return actionsListSelfHostedRunnersForOrgWithHttpInfo(org, name, perPage, page).getBody();
    }

    /**
     * List self-hosted runners for an organization
     * Lists all self-hosted runners configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of a self-hosted runner. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20015&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-self-hosted-runners-for-an-organization">List self-hosted runners for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20015> actionsListSelfHostedRunnersForOrgWithHttpInfo(String org, String name, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListSelfHostedRunnersForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "name", name));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20015> returnType = new ParameterizedTypeReference<InlineResponse20015>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List self-hosted runners for a repository
     * Lists all self-hosted runners configured in a repository.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of a self-hosted runner. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20015
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-self-hosted-runners-for-a-repository">List self-hosted runners for a repository Documentation</a>
     */
    public InlineResponse20015 actionsListSelfHostedRunnersForRepo(String owner, String repo, String name, Integer perPage, Integer page) throws RestClientException {
        return actionsListSelfHostedRunnersForRepoWithHttpInfo(owner, repo, name, perPage, page).getBody();
    }

    /**
     * List self-hosted runners for a repository
     * Lists all self-hosted runners configured in a repository.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of a self-hosted runner. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20015&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#list-self-hosted-runners-for-a-repository">List self-hosted runners for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20015> actionsListSelfHostedRunnersForRepoWithHttpInfo(String owner, String repo, String name, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListSelfHostedRunnersForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListSelfHostedRunnersForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "name", name));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20015> returnType = new ParameterizedTypeReference<InlineResponse20015>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List self-hosted runners in a group for an organization
     * Lists self-hosted runners that are in a specific organization group.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return InlineResponse20014
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#list-self-hosted-runners-in-a-group-for-an-organization">List self-hosted runners in a group for an organization Documentation</a>
     */
    public InlineResponse20014 actionsListSelfHostedRunnersInGroupForOrg(String org, Integer runnerGroupId, Integer perPage, Integer page) throws RestClientException {
        return actionsListSelfHostedRunnersInGroupForOrgWithHttpInfo(org, runnerGroupId, perPage, page).getBody();
    }

    /**
     * List self-hosted runners in a group for an organization
     * Lists self-hosted runners that are in a specific organization group.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @return ResponseEntity&lt;InlineResponse20014&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#list-self-hosted-runners-in-a-group-for-an-organization">List self-hosted runners in a group for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20014> actionsListSelfHostedRunnersInGroupForOrgWithHttpInfo(String org, Integer runnerGroupId, Integer perPage, Integer page) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsListSelfHostedRunnersInGroupForOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsListSelfHostedRunnersInGroupForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/runners").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20014> returnType = new ParameterizedTypeReference<InlineResponse20014>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List workflow run artifacts
     * Lists artifacts for a workflow run.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param name The name field of an artifact. When specified, only artifacts with this name will be returned. (optional)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @return InlineResponse20031
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#list-workflow-run-artifacts">List workflow run artifacts Documentation</a>
     */
    public InlineResponse20031 actionsListWorkflowRunArtifacts(String owner, String repo, Integer runId, Integer perPage, Integer page, String name, String direction) throws RestClientException {
        return actionsListWorkflowRunArtifactsWithHttpInfo(owner, repo, runId, perPage, page, name, direction).getBody();
    }

    /**
     * List workflow run artifacts
     * Lists artifacts for a workflow run.  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param name The name field of an artifact. When specified, only artifacts with this name will be returned. (optional)
     * @param direction The direction to sort the results by. (optional, default to desc)
     * @return ResponseEntity&lt;InlineResponse20031&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/artifacts#list-workflow-run-artifacts">List workflow run artifacts Documentation</a>
     */
    public ResponseEntity<InlineResponse20031> actionsListWorkflowRunArtifactsWithHttpInfo(String owner, String repo, Integer runId, Integer perPage, Integer page, String name, String direction) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListWorkflowRunArtifacts");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListWorkflowRunArtifacts");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsListWorkflowRunArtifacts");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/artifacts").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "name", name));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "direction", direction));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20031> returnType = new ParameterizedTypeReference<InlineResponse20031>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List workflow runs for a workflow
     * List all workflow runs for a workflow. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;. You can use parameters to narrow the list of results. For more information about using parameters, see [Parameters](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#parameters).  Anyone with read access to the repository can use this endpoint  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.  This endpoint will return up to 1,000 results for each search when using the following parameters: &#x60;actor&#x60;, &#x60;branch&#x60;, &#x60;check_suite_id&#x60;, &#x60;created&#x60;, &#x60;event&#x60;, &#x60;head_sha&#x60;, &#x60;status&#x60;.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @param actor Returns someone&#x27;s workflow runs. Use the login for the user who created the &#x60;push&#x60; associated with the check suite or workflow run. (optional)
     * @param branch Returns workflow runs associated with a branch. Use the name of the branch of the &#x60;push&#x60;. (optional)
     * @param event Returns workflow run triggered by the event you specify. For example, &#x60;push&#x60;, &#x60;pull_request&#x60; or &#x60;issue&#x60;. For more information, see \&quot;[Events that trigger workflows](https://docs.github.com/actions/automating-your-workflow-with-github-actions/events-that-trigger-workflows).\&quot; (optional)
     * @param status Returns workflow runs with the check run &#x60;status&#x60; or &#x60;conclusion&#x60; that you specify. For example, a conclusion can be &#x60;success&#x60; or a status can be &#x60;in_progress&#x60;. Only GitHub Actions can set a status of &#x60;waiting&#x60;, &#x60;pending&#x60;, or &#x60;requested&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param created Returns workflow runs created within the given date-time range. For more information on the syntax, see \&quot;[Understanding the search syntax](https://docs.github.com/search-github/getting-started-with-searching-on-github/understanding-the-search-syntax#query-for-dates).\&quot; (optional)
     * @param excludePullRequests If &#x60;true&#x60; pull requests are omitted from the response (empty array). (optional, default to false)
     * @param checkSuiteId Returns workflow runs with the &#x60;check_suite_id&#x60; that you specify. (optional)
     * @param headSha Only returns workflow runs that are associated with the specified &#x60;head_sha&#x60;. (optional)
     * @return InlineResponse20034
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#list-workflow-runs-for-a-workflow">List workflow runs for a workflow Documentation</a>
     */
    public InlineResponse20034 actionsListWorkflowRuns(String owner, String repo, WorkflowId workflowId, String actor, String branch, String event, String status, Integer perPage, Integer page, Date created, Boolean excludePullRequests, Long checkSuiteId, String headSha) throws RestClientException {
        return actionsListWorkflowRunsWithHttpInfo(owner, repo, workflowId, actor, branch, event, status, perPage, page, created, excludePullRequests, checkSuiteId, headSha).getBody();
    }

    /**
     * List workflow runs for a workflow
     * List all workflow runs for a workflow. You can replace &#x60;workflow_id&#x60; with the workflow file name. For example, you could use &#x60;main.yaml&#x60;. You can use parameters to narrow the list of results. For more information about using parameters, see [Parameters](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#parameters).  Anyone with read access to the repository can use this endpoint  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.  This endpoint will return up to 1,000 results for each search when using the following parameters: &#x60;actor&#x60;, &#x60;branch&#x60;, &#x60;check_suite_id&#x60;, &#x60;created&#x60;, &#x60;event&#x60;, &#x60;head_sha&#x60;, &#x60;status&#x60;.
     * <p><b>200</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param workflowId The ID of the workflow. You can also pass the workflow file name as a string. (required)
     * @param actor Returns someone&#x27;s workflow runs. Use the login for the user who created the &#x60;push&#x60; associated with the check suite or workflow run. (optional)
     * @param branch Returns workflow runs associated with a branch. Use the name of the branch of the &#x60;push&#x60;. (optional)
     * @param event Returns workflow run triggered by the event you specify. For example, &#x60;push&#x60;, &#x60;pull_request&#x60; or &#x60;issue&#x60;. For more information, see \&quot;[Events that trigger workflows](https://docs.github.com/actions/automating-your-workflow-with-github-actions/events-that-trigger-workflows).\&quot; (optional)
     * @param status Returns workflow runs with the check run &#x60;status&#x60; or &#x60;conclusion&#x60; that you specify. For example, a conclusion can be &#x60;success&#x60; or a status can be &#x60;in_progress&#x60;. Only GitHub Actions can set a status of &#x60;waiting&#x60;, &#x60;pending&#x60;, or &#x60;requested&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param created Returns workflow runs created within the given date-time range. For more information on the syntax, see \&quot;[Understanding the search syntax](https://docs.github.com/search-github/getting-started-with-searching-on-github/understanding-the-search-syntax#query-for-dates).\&quot; (optional)
     * @param excludePullRequests If &#x60;true&#x60; pull requests are omitted from the response (empty array). (optional, default to false)
     * @param checkSuiteId Returns workflow runs with the &#x60;check_suite_id&#x60; that you specify. (optional)
     * @param headSha Only returns workflow runs that are associated with the specified &#x60;head_sha&#x60;. (optional)
     * @return ResponseEntity&lt;InlineResponse20034&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#list-workflow-runs-for-a-workflow">List workflow runs for a workflow Documentation</a>
     */
    public ResponseEntity<InlineResponse20034> actionsListWorkflowRunsWithHttpInfo(String owner, String repo, WorkflowId workflowId, String actor, String branch, String event, String status, Integer perPage, Integer page, Date created, Boolean excludePullRequests, Long checkSuiteId, String headSha) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListWorkflowRuns");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListWorkflowRuns");
        }
        // verify the required parameter 'workflowId' is set
        if (workflowId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'workflowId' when calling actionsListWorkflowRuns");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("workflow_id", workflowId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/workflows/{workflow_id}/runs").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "actor", actor));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "branch", branch));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "event", event));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "status", status));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "created", created));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "exclude_pull_requests", excludePullRequests));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "check_suite_id", checkSuiteId));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "head_sha", headSha));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20034> returnType = new ParameterizedTypeReference<InlineResponse20034>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List workflow runs for a repository
     * Lists all workflow runs for a repository. You can use parameters to narrow the list of results. For more information about using parameters, see [Parameters](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#parameters).  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.  This endpoint will return up to 1,000 results for each search when using the following parameters: &#x60;actor&#x60;, &#x60;branch&#x60;, &#x60;check_suite_id&#x60;, &#x60;created&#x60;, &#x60;event&#x60;, &#x60;head_sha&#x60;, &#x60;status&#x60;.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param actor Returns someone&#x27;s workflow runs. Use the login for the user who created the &#x60;push&#x60; associated with the check suite or workflow run. (optional)
     * @param branch Returns workflow runs associated with a branch. Use the name of the branch of the &#x60;push&#x60;. (optional)
     * @param event Returns workflow run triggered by the event you specify. For example, &#x60;push&#x60;, &#x60;pull_request&#x60; or &#x60;issue&#x60;. For more information, see \&quot;[Events that trigger workflows](https://docs.github.com/actions/automating-your-workflow-with-github-actions/events-that-trigger-workflows).\&quot; (optional)
     * @param status Returns workflow runs with the check run &#x60;status&#x60; or &#x60;conclusion&#x60; that you specify. For example, a conclusion can be &#x60;success&#x60; or a status can be &#x60;in_progress&#x60;. Only GitHub Actions can set a status of &#x60;waiting&#x60;, &#x60;pending&#x60;, or &#x60;requested&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param created Returns workflow runs created within the given date-time range. For more information on the syntax, see \&quot;[Understanding the search syntax](https://docs.github.com/search-github/getting-started-with-searching-on-github/understanding-the-search-syntax#query-for-dates).\&quot; (optional)
     * @param excludePullRequests If &#x60;true&#x60; pull requests are omitted from the response (empty array). (optional, default to false)
     * @param checkSuiteId Returns workflow runs with the &#x60;check_suite_id&#x60; that you specify. (optional)
     * @param headSha Only returns workflow runs that are associated with the specified &#x60;head_sha&#x60;. (optional)
     * @return InlineResponse20034
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#list-workflow-runs-for-a-repository">List workflow runs for a repository Documentation</a>
     */
    public InlineResponse20034 actionsListWorkflowRunsForRepo(String owner, String repo, String actor, String branch, String event, String status, Integer perPage, Integer page, Date created, Boolean excludePullRequests, Long checkSuiteId, String headSha) throws RestClientException {
        return actionsListWorkflowRunsForRepoWithHttpInfo(owner, repo, actor, branch, event, status, perPage, page, created, excludePullRequests, checkSuiteId, headSha).getBody();
    }

    /**
     * List workflow runs for a repository
     * Lists all workflow runs for a repository. You can use parameters to narrow the list of results. For more information about using parameters, see [Parameters](https://docs.github.com/rest/guides/getting-started-with-the-rest-api#parameters).  Anyone with read access to the repository can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.  This endpoint will return up to 1,000 results for each search when using the following parameters: &#x60;actor&#x60;, &#x60;branch&#x60;, &#x60;check_suite_id&#x60;, &#x60;created&#x60;, &#x60;event&#x60;, &#x60;head_sha&#x60;, &#x60;status&#x60;.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param actor Returns someone&#x27;s workflow runs. Use the login for the user who created the &#x60;push&#x60; associated with the check suite or workflow run. (optional)
     * @param branch Returns workflow runs associated with a branch. Use the name of the branch of the &#x60;push&#x60;. (optional)
     * @param event Returns workflow run triggered by the event you specify. For example, &#x60;push&#x60;, &#x60;pull_request&#x60; or &#x60;issue&#x60;. For more information, see \&quot;[Events that trigger workflows](https://docs.github.com/actions/automating-your-workflow-with-github-actions/events-that-trigger-workflows).\&quot; (optional)
     * @param status Returns workflow runs with the check run &#x60;status&#x60; or &#x60;conclusion&#x60; that you specify. For example, a conclusion can be &#x60;success&#x60; or a status can be &#x60;in_progress&#x60;. Only GitHub Actions can set a status of &#x60;waiting&#x60;, &#x60;pending&#x60;, or &#x60;requested&#x60;. (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param page The page number of the results to fetch. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 1)
     * @param created Returns workflow runs created within the given date-time range. For more information on the syntax, see \&quot;[Understanding the search syntax](https://docs.github.com/search-github/getting-started-with-searching-on-github/understanding-the-search-syntax#query-for-dates).\&quot; (optional)
     * @param excludePullRequests If &#x60;true&#x60; pull requests are omitted from the response (empty array). (optional, default to false)
     * @param checkSuiteId Returns workflow runs with the &#x60;check_suite_id&#x60; that you specify. (optional)
     * @param headSha Only returns workflow runs that are associated with the specified &#x60;head_sha&#x60;. (optional)
     * @return ResponseEntity&lt;InlineResponse20034&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#list-workflow-runs-for-a-repository">List workflow runs for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20034> actionsListWorkflowRunsForRepoWithHttpInfo(String owner, String repo, String actor, String branch, String event, String status, Integer perPage, Integer page, Date created, Boolean excludePullRequests, Long checkSuiteId, String headSha) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsListWorkflowRunsForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsListWorkflowRunsForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "actor", actor));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "branch", branch));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "event", event));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "status", status));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "page", page));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "created", created));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "exclude_pull_requests", excludePullRequests));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "check_suite_id", checkSuiteId));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "head_sha", headSha));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<InlineResponse20034> returnType = new ParameterizedTypeReference<InlineResponse20034>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Re-run a job from a workflow run
     * Re-run a job and its dependent jobs in a workflow run.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param jobId The unique identifier of the job. (required)
     * @param body  (optional)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#re-run-a-job-from-a-workflow-run">Re-run a job from a workflow run Documentation</a>
     */
    public EmptyObject actionsReRunJobForWorkflowRun(String owner, String repo, Long jobId, JobIdRerunBody body) throws RestClientException {
        return actionsReRunJobForWorkflowRunWithHttpInfo(owner, repo, jobId, body).getBody();
    }

    /**
     * Re-run a job from a workflow run
     * Re-run a job and its dependent jobs in a workflow run.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * <p><b>403</b> - Forbidden
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param jobId The unique identifier of the job. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#re-run-a-job-from-a-workflow-run">Re-run a job from a workflow run Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsReRunJobForWorkflowRunWithHttpInfo(String owner, String repo, Long jobId, JobIdRerunBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsReRunJobForWorkflowRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsReRunJobForWorkflowRun");
        }
        // verify the required parameter 'jobId' is set
        if (jobId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'jobId' when calling actionsReRunJobForWorkflowRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("job_id", jobId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/jobs/{job_id}/rerun").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Re-run a workflow
     * Re-runs your workflow run using its &#x60;id&#x60;.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param body  (optional)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#re-run-a-workflow">Re-run a workflow Documentation</a>
     */
    public EmptyObject actionsReRunWorkflow(String owner, String repo, Integer runId, RunIdRerunBody body) throws RestClientException {
        return actionsReRunWorkflowWithHttpInfo(owner, repo, runId, body).getBody();
    }

    /**
     * Re-run a workflow
     * Re-runs your workflow run using its &#x60;id&#x60;.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#re-run-a-workflow">Re-run a workflow Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsReRunWorkflowWithHttpInfo(String owner, String repo, Integer runId, RunIdRerunBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsReRunWorkflow");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsReRunWorkflow");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsReRunWorkflow");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/rerun").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Re-run failed jobs from a workflow run
     * Re-run all of the failed jobs and their dependent jobs in a workflow run using the &#x60;id&#x60; of the workflow run.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param body  (optional)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#re-run-failed-jobs-from-a-workflow-run">Re-run failed jobs from a workflow run Documentation</a>
     */
    public EmptyObject actionsReRunWorkflowFailedJobs(String owner, String repo, Integer runId, RunIdRerunfailedjobsBody body) throws RestClientException {
        return actionsReRunWorkflowFailedJobsWithHttpInfo(owner, repo, runId, body).getBody();
    }

    /**
     * Re-run failed jobs from a workflow run
     * Re-run all of the failed jobs and their dependent jobs in a workflow run using the &#x60;id&#x60; of the workflow run.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#re-run-failed-jobs-from-a-workflow-run">Re-run failed jobs from a workflow run Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsReRunWorkflowFailedJobsWithHttpInfo(String owner, String repo, Integer runId, RunIdRerunfailedjobsBody body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsReRunWorkflowFailedJobs");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsReRunWorkflowFailedJobs");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsReRunWorkflowFailedJobs");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/rerun-failed-jobs").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove all custom labels from a self-hosted runner for an organization
     * Remove all custom labels from a self-hosted runner configured in an organization. Returns the remaining read-only labels from the runner.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#remove-all-custom-labels-from-a-self-hosted-runner-for-an-organization">Remove all custom labels from a self-hosted runner for an organization Documentation</a>
     */
    public InlineResponse20017 actionsRemoveAllCustomLabelsFromSelfHostedRunnerForOrg(String org, Integer runnerId) throws RestClientException {
        return actionsRemoveAllCustomLabelsFromSelfHostedRunnerForOrgWithHttpInfo(org, runnerId).getBody();
    }

    /**
     * Remove all custom labels from a self-hosted runner for an organization
     * Remove all custom labels from a self-hosted runner configured in an organization. Returns the remaining read-only labels from the runner.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#remove-all-custom-labels-from-a-self-hosted-runner-for-an-organization">Remove all custom labels from a self-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsRemoveAllCustomLabelsFromSelfHostedRunnerForOrgWithHttpInfo(String org, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsRemoveAllCustomLabelsFromSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsRemoveAllCustomLabelsFromSelfHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/{runner_id}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove all custom labels from a self-hosted runner for a repository
     * Remove all custom labels from a self-hosted runner configured in a repository. Returns the remaining read-only labels from the runner.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#remove-all-custom-labels-from-a-self-hosted-runner-for-a-repository">Remove all custom labels from a self-hosted runner for a repository Documentation</a>
     */
    public InlineResponse20017 actionsRemoveAllCustomLabelsFromSelfHostedRunnerForRepo(String owner, String repo, Integer runnerId) throws RestClientException {
        return actionsRemoveAllCustomLabelsFromSelfHostedRunnerForRepoWithHttpInfo(owner, repo, runnerId).getBody();
    }

    /**
     * Remove all custom labels from a self-hosted runner for a repository
     * Remove all custom labels from a self-hosted runner configured in a repository. Returns the remaining read-only labels from the runner.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#remove-all-custom-labels-from-a-self-hosted-runner-for-a-repository">Remove all custom labels from a self-hosted runner for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsRemoveAllCustomLabelsFromSelfHostedRunnerForRepoWithHttpInfo(String owner, String repo, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsRemoveAllCustomLabelsFromSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsRemoveAllCustomLabelsFromSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsRemoveAllCustomLabelsFromSelfHostedRunnerForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/{runner_id}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove a custom label from a self-hosted runner for an organization
     * Remove a custom label from a self-hosted runner configured in an organization. Returns the remaining labels from the runner.  This endpoint returns a &#x60;404 Not Found&#x60; status if the custom label is not present on the runner.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @param name The name of a self-hosted runner&#x27;s custom label. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#remove-a-custom-label-from-a-self-hosted-runner-for-an-organization">Remove a custom label from a self-hosted runner for an organization Documentation</a>
     */
    public InlineResponse20017 actionsRemoveCustomLabelFromSelfHostedRunnerForOrg(String org, Integer runnerId, String name) throws RestClientException {
        return actionsRemoveCustomLabelFromSelfHostedRunnerForOrgWithHttpInfo(org, runnerId, name).getBody();
    }

    /**
     * Remove a custom label from a self-hosted runner for an organization
     * Remove a custom label from a self-hosted runner configured in an organization. Returns the remaining labels from the runner.  This endpoint returns a &#x60;404 Not Found&#x60; status if the custom label is not present on the runner.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @param name The name of a self-hosted runner&#x27;s custom label. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#remove-a-custom-label-from-a-self-hosted-runner-for-an-organization">Remove a custom label from a self-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsRemoveCustomLabelFromSelfHostedRunnerForOrgWithHttpInfo(String org, Integer runnerId, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsRemoveCustomLabelFromSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsRemoveCustomLabelFromSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsRemoveCustomLabelFromSelfHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_id", runnerId);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/{runner_id}/labels/{name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove a custom label from a self-hosted runner for a repository
     * Remove a custom label from a self-hosted runner configured in a repository. Returns the remaining labels from the runner.  This endpoint returns a &#x60;404 Not Found&#x60; status if the custom label is not present on the runner.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @param name The name of a self-hosted runner&#x27;s custom label. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#remove-a-custom-label-from-a-self-hosted-runner-for-a-repository">Remove a custom label from a self-hosted runner for a repository Documentation</a>
     */
    public InlineResponse20017 actionsRemoveCustomLabelFromSelfHostedRunnerForRepo(String owner, String repo, Integer runnerId, String name) throws RestClientException {
        return actionsRemoveCustomLabelFromSelfHostedRunnerForRepoWithHttpInfo(owner, repo, runnerId, name).getBody();
    }

    /**
     * Remove a custom label from a self-hosted runner for a repository
     * Remove a custom label from a self-hosted runner configured in a repository. Returns the remaining labels from the runner.  This endpoint returns a &#x60;404 Not Found&#x60; status if the custom label is not present on the runner.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @param name The name of a self-hosted runner&#x27;s custom label. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#remove-a-custom-label-from-a-self-hosted-runner-for-a-repository">Remove a custom label from a self-hosted runner for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsRemoveCustomLabelFromSelfHostedRunnerForRepoWithHttpInfo(String owner, String repo, Integer runnerId, String name) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsRemoveCustomLabelFromSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsRemoveCustomLabelFromSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsRemoveCustomLabelFromSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsRemoveCustomLabelFromSelfHostedRunnerForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("runner_id", runnerId);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/{runner_id}/labels/{name}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.DELETE, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Remove repository access to a self-hosted runner group in an organization
     * Removes a repository from the list of selected repositories that can access a self-hosted runner group. The runner group must have &#x60;visibility&#x60; set to &#x60;selected&#x60;. For more information, see \&quot;[Create a self-hosted runner group for an organization](#create-a-self-hosted-runner-group-for-an-organization).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#remove-repository-access-to-a-self-hosted-runner-group-in-an-organization">Remove repository access to a self-hosted runner group in an organization Documentation</a>
     */
    public void actionsRemoveRepoAccessToSelfHostedRunnerGroupInOrg(String org, Integer runnerGroupId, Integer repositoryId) throws RestClientException {
        actionsRemoveRepoAccessToSelfHostedRunnerGroupInOrgWithHttpInfo(org, runnerGroupId, repositoryId);
    }

    /**
     * Remove repository access to a self-hosted runner group in an organization
     * Removes a repository from the list of selected repositories that can access a self-hosted runner group. The runner group must have &#x60;visibility&#x60; set to &#x60;selected&#x60;. For more information, see \&quot;[Create a self-hosted runner group for an organization](#create-a-self-hosted-runner-group-for-an-organization).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param repositoryId The unique identifier of the repository. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#remove-repository-access-to-a-self-hosted-runner-group-in-an-organization">Remove repository access to a self-hosted runner group in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsRemoveRepoAccessToSelfHostedRunnerGroupInOrgWithHttpInfo(String org, Integer runnerGroupId, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsRemoveRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsRemoveRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsRemoveRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove selected repository from an organization secret
     * Removes a repository from an organization secret when the &#x60;visibility&#x60; for repository access is set to &#x60;selected&#x60;. The visibility is set when you [Create or update an organization secret](https://docs.github.com/rest/actions/secrets#create-or-update-an-organization-secret).  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response when repository was removed from the selected list
     * <p><b>409</b> - Conflict when visibility type not set to selected
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @param repositoryId  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#remove-selected-repository-from-an-organization-secret">Remove selected repository from an organization secret Documentation</a>
     */
    public void actionsRemoveSelectedRepoFromOrgSecret(String org, String secretName, Integer repositoryId) throws RestClientException {
        actionsRemoveSelectedRepoFromOrgSecretWithHttpInfo(org, secretName, repositoryId);
    }

    /**
     * Remove selected repository from an organization secret
     * Removes a repository from an organization secret when the &#x60;visibility&#x60; for repository access is set to &#x60;selected&#x60;. The visibility is set when you [Create or update an organization secret](https://docs.github.com/rest/actions/secrets#create-or-update-an-organization-secret).  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response when repository was removed from the selected list
     * <p><b>409</b> - Conflict when visibility type not set to selected
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @param repositoryId  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#remove-selected-repository-from-an-organization-secret">Remove selected repository from an organization secret Documentation</a>
     */
    public ResponseEntity<Void> actionsRemoveSelectedRepoFromOrgSecretWithHttpInfo(String org, String secretName, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsRemoveSelectedRepoFromOrgSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsRemoveSelectedRepoFromOrgSecret");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsRemoveSelectedRepoFromOrgSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("secret_name", secretName);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets/{secret_name}/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove selected repository from an organization variable
     * Removes a repository from an organization variable that is available to selected repositories. Organization variables that are available to selected repositories have their &#x60;visibility&#x60; field set to &#x60;selected&#x60;.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response
     * <p><b>409</b> - Response when the visibility of the variable is not set to &#x60;selected&#x60;
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param repositoryId  (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#remove-selected-repository-from-an-organization-variable">Remove selected repository from an organization variable Documentation</a>
     */
    public void actionsRemoveSelectedRepoFromOrgVariable(String org, String name, Integer repositoryId) throws RestClientException {
        actionsRemoveSelectedRepoFromOrgVariableWithHttpInfo(org, name, repositoryId);
    }

    /**
     * Remove selected repository from an organization variable
     * Removes a repository from an organization variable that is available to selected repositories. Organization variables that are available to selected repositories have their &#x60;visibility&#x60; field set to &#x60;selected&#x60;.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response
     * <p><b>409</b> - Response when the visibility of the variable is not set to &#x60;selected&#x60;
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param repositoryId  (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#remove-selected-repository-from-an-organization-variable">Remove selected repository from an organization variable Documentation</a>
     */
    public ResponseEntity<Void> actionsRemoveSelectedRepoFromOrgVariableWithHttpInfo(String org, String name, Integer repositoryId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsRemoveSelectedRepoFromOrgVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsRemoveSelectedRepoFromOrgVariable");
        }
        // verify the required parameter 'repositoryId' is set
        if (repositoryId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repositoryId' when calling actionsRemoveSelectedRepoFromOrgVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("name", name);
        uriVariables.put("repository_id", repositoryId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables/{name}/repositories/{repository_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Remove a self-hosted runner from a group for an organization
     * Removes a self-hosted runner from a group configured in an organization. The runner is then returned to the default group.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#remove-a-self-hosted-runner-from-a-group-for-an-organization">Remove a self-hosted runner from a group for an organization Documentation</a>
     */
    public void actionsRemoveSelfHostedRunnerFromGroupForOrg(String org, Integer runnerGroupId, Integer runnerId) throws RestClientException {
        actionsRemoveSelfHostedRunnerFromGroupForOrgWithHttpInfo(org, runnerGroupId, runnerId);
    }

    /**
     * Remove a self-hosted runner from a group for an organization
     * Removes a self-hosted runner from a group configured in an organization. The runner is then returned to the default group.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#remove-a-self-hosted-runner-from-a-group-for-an-organization">Remove a self-hosted runner from a group for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsRemoveSelfHostedRunnerFromGroupForOrgWithHttpInfo(String org, Integer runnerGroupId, Integer runnerId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsRemoveSelfHostedRunnerFromGroupForOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsRemoveSelfHostedRunnerFromGroupForOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsRemoveSelfHostedRunnerFromGroupForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/runners/{runner_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Review custom deployment protection rules for a workflow run
     * Approve or reject custom deployment protection rules provided by a GitHub App for a workflow run. For more information, see \&quot;[Using environments for deployment](https://docs.github.com/actions/deployment/targeting-different-environments/using-environments-for-deployment).\&quot;  &gt; [!NOTE] &gt; GitHub Apps can only review their own custom deployment protection rules. To approve or reject pending deployments that are waiting for review from a specific person or team, see [&#x60;POST /repos/{owner}/{repo}/actions/runs/{run_id}/pending_deployments&#x60;](/rest/actions/workflow-runs#review-pending-deployments-for-a-workflow-run).  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#review-custom-deployment-protection-rules-for-a-workflow-run">Review custom deployment protection rules for a workflow run Documentation</a>
     */
    public void actionsReviewCustomGatesForRun(RunIdDeploymentProtectionRuleBody body, String owner, String repo, Integer runId) throws RestClientException {
        actionsReviewCustomGatesForRunWithHttpInfo(body, owner, repo, runId);
    }

    /**
     * Review custom deployment protection rules for a workflow run
     * Approve or reject custom deployment protection rules provided by a GitHub App for a workflow run. For more information, see \&quot;[Using environments for deployment](https://docs.github.com/actions/deployment/targeting-different-environments/using-environments-for-deployment).\&quot;  &gt; [!NOTE] &gt; GitHub Apps can only review their own custom deployment protection rules. To approve or reject pending deployments that are waiting for review from a specific person or team, see [&#x60;POST /repos/{owner}/{repo}/actions/runs/{run_id}/pending_deployments&#x60;](/rest/actions/workflow-runs#review-pending-deployments-for-a-workflow-run).  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint with a private repository.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#review-custom-deployment-protection-rules-for-a-workflow-run">Review custom deployment protection rules for a workflow run Documentation</a>
     */
    public ResponseEntity<Void> actionsReviewCustomGatesForRunWithHttpInfo(RunIdDeploymentProtectionRuleBody body, String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsReviewCustomGatesForRun");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsReviewCustomGatesForRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsReviewCustomGatesForRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsReviewCustomGatesForRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/deployment_protection_rule").buildAndExpand(uriVariables).toUriString();
        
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
     * Review pending deployments for a workflow run
     * Approve or reject pending deployments that are waiting on approval by a required reviewer.  Required reviewers with read access to the repository contents and deployments can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return List&lt;Deployment&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#review-pending-deployments-for-a-workflow-run">Review pending deployments for a workflow run Documentation</a>
     */
    public List<Deployment> actionsReviewPendingDeploymentsForRun(RunIdPendingDeploymentsBody body, String owner, String repo, Integer runId) throws RestClientException {
        return actionsReviewPendingDeploymentsForRunWithHttpInfo(body, owner, repo, runId).getBody();
    }

    /**
     * Review pending deployments for a workflow run
     * Approve or reject pending deployments that are waiting on approval by a required reviewer.  Required reviewers with read access to the repository contents and deployments can use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runId The unique identifier of the workflow run. (required)
     * @return ResponseEntity&lt;List&lt;Deployment&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/workflow-runs#review-pending-deployments-for-a-workflow-run">Review pending deployments for a workflow run Documentation</a>
     */
    public ResponseEntity<List<Deployment>> actionsReviewPendingDeploymentsForRunWithHttpInfo(RunIdPendingDeploymentsBody body, String owner, String repo, Integer runId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsReviewPendingDeploymentsForRun");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsReviewPendingDeploymentsForRun");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsReviewPendingDeploymentsForRun");
        }
        // verify the required parameter 'runId' is set
        if (runId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runId' when calling actionsReviewPendingDeploymentsForRun");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("run_id", runId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runs/{run_id}/pending_deployments").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<Deployment>> returnType = new ParameterizedTypeReference<List<Deployment>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set GitHub Actions cache retention limit for an enterprise
     * Sets GitHub Actions cache retention limit for an enterprise. All organizations and repositories under this enterprise may not set a higher cache retention limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:enterprise&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param enterprise The slug version of the enterprise name. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-retention-limit-for-an-enterprise">Set GitHub Actions cache retention limit for an enterprise Documentation</a>
     */
    public void actionsSetActionsCacheRetentionLimitForEnterprise(ActionsCacheRetentionLimitForEnterprise body, String enterprise) throws RestClientException {
        actionsSetActionsCacheRetentionLimitForEnterpriseWithHttpInfo(body, enterprise);
    }

    /**
     * Set GitHub Actions cache retention limit for an enterprise
     * Sets GitHub Actions cache retention limit for an enterprise. All organizations and repositories under this enterprise may not set a higher cache retention limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:enterprise&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param enterprise The slug version of the enterprise name. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-retention-limit-for-an-enterprise">Set GitHub Actions cache retention limit for an enterprise Documentation</a>
     */
    public ResponseEntity<Void> actionsSetActionsCacheRetentionLimitForEnterpriseWithHttpInfo(ActionsCacheRetentionLimitForEnterprise body, String enterprise) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetActionsCacheRetentionLimitForEnterprise");
        }
        // verify the required parameter 'enterprise' is set
        if (enterprise == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'enterprise' when calling actionsSetActionsCacheRetentionLimitForEnterprise");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("enterprise", enterprise);
        String localVarPath = UriComponentsBuilder.fromPath("/enterprises/{enterprise}/actions/cache/retention-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set GitHub Actions cache retention limit for an organization
     * Sets GitHub Actions cache retention limit for an organization. All repositories under this organization may not set a higher cache retention limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:organization&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-retention-limit-for-an-organization">Set GitHub Actions cache retention limit for an organization Documentation</a>
     */
    public void actionsSetActionsCacheRetentionLimitForOrganization(ActionsCacheRetentionLimitForOrganization body, String org) throws RestClientException {
        actionsSetActionsCacheRetentionLimitForOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set GitHub Actions cache retention limit for an organization
     * Sets GitHub Actions cache retention limit for an organization. All repositories under this organization may not set a higher cache retention limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:organization&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-retention-limit-for-an-organization">Set GitHub Actions cache retention limit for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetActionsCacheRetentionLimitForOrganizationWithHttpInfo(ActionsCacheRetentionLimitForOrganization body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetActionsCacheRetentionLimitForOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetActionsCacheRetentionLimitForOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/organizations/{org}/actions/cache/retention-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set GitHub Actions cache retention limit for a repository
     * Sets GitHub Actions cache retention limit for a repository. This determines how long caches will be retained for, if not manually removed or evicted due to size constraints.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:repository&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-retention-limit-for-a-repository">Set GitHub Actions cache retention limit for a repository Documentation</a>
     */
    public void actionsSetActionsCacheRetentionLimitForRepository(ActionsCacheRetentionLimitForRepository body, String owner, String repo) throws RestClientException {
        actionsSetActionsCacheRetentionLimitForRepositoryWithHttpInfo(body, owner, repo);
    }

    /**
     * Set GitHub Actions cache retention limit for a repository
     * Sets GitHub Actions cache retention limit for a repository. This determines how long caches will be retained for, if not manually removed or evicted due to size constraints.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:repository&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-retention-limit-for-a-repository">Set GitHub Actions cache retention limit for a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetActionsCacheRetentionLimitForRepositoryWithHttpInfo(ActionsCacheRetentionLimitForRepository body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetActionsCacheRetentionLimitForRepository");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetActionsCacheRetentionLimitForRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetActionsCacheRetentionLimitForRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/cache/retention-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set GitHub Actions cache storage limit for an enterprise
     * Sets GitHub Actions cache storage limit for an enterprise. All organizations and repositories under this enterprise may not set a higher cache storage limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:enterprise&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param enterprise The slug version of the enterprise name. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-storage-limit-for-an-enterprise">Set GitHub Actions cache storage limit for an enterprise Documentation</a>
     */
    public void actionsSetActionsCacheStorageLimitForEnterprise(ActionsCacheStorageLimitForEnterprise body, String enterprise) throws RestClientException {
        actionsSetActionsCacheStorageLimitForEnterpriseWithHttpInfo(body, enterprise);
    }

    /**
     * Set GitHub Actions cache storage limit for an enterprise
     * Sets GitHub Actions cache storage limit for an enterprise. All organizations and repositories under this enterprise may not set a higher cache storage limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:enterprise&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param enterprise The slug version of the enterprise name. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-storage-limit-for-an-enterprise">Set GitHub Actions cache storage limit for an enterprise Documentation</a>
     */
    public ResponseEntity<Void> actionsSetActionsCacheStorageLimitForEnterpriseWithHttpInfo(ActionsCacheStorageLimitForEnterprise body, String enterprise) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetActionsCacheStorageLimitForEnterprise");
        }
        // verify the required parameter 'enterprise' is set
        if (enterprise == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'enterprise' when calling actionsSetActionsCacheStorageLimitForEnterprise");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("enterprise", enterprise);
        String localVarPath = UriComponentsBuilder.fromPath("/enterprises/{enterprise}/actions/cache/storage-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set GitHub Actions cache storage limit for an organization
     * Sets GitHub Actions cache storage limit for an organization. All organizations and repositories under this organization may not set a higher cache storage limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:organization&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-storage-limit-for-an-organization">Set GitHub Actions cache storage limit for an organization Documentation</a>
     */
    public void actionsSetActionsCacheStorageLimitForOrganization(ActionsCacheStorageLimitForOrganization body, String org) throws RestClientException {
        actionsSetActionsCacheStorageLimitForOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set GitHub Actions cache storage limit for an organization
     * Sets GitHub Actions cache storage limit for an organization. All organizations and repositories under this organization may not set a higher cache storage limit.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:organization&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-storage-limit-for-an-organization">Set GitHub Actions cache storage limit for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetActionsCacheStorageLimitForOrganizationWithHttpInfo(ActionsCacheStorageLimitForOrganization body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetActionsCacheStorageLimitForOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetActionsCacheStorageLimitForOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/organizations/{org}/actions/cache/storage-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set GitHub Actions cache storage limit for a repository
     * Sets GitHub Actions cache storage limit for a repository. This determines the maximum size of caches that can be stored before eviction occurs.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:repository&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-storage-limit-for-a-repository">Set GitHub Actions cache storage limit for a repository Documentation</a>
     */
    public void actionsSetActionsCacheStorageLimitForRepository(ActionsCacheStorageLimitForRepository body, String owner, String repo) throws RestClientException {
        actionsSetActionsCacheStorageLimitForRepositoryWithHttpInfo(body, owner, repo);
    }

    /**
     * Set GitHub Actions cache storage limit for a repository
     * Sets GitHub Actions cache storage limit for a repository. This determines the maximum size of caches that can be stored before eviction occurs.  OAuth tokens and personal access tokens (classic) need the &#x60;admin:repository&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>400</b> - Bad Request
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/cache#set-github-actions-cache-storage-limit-for-a-repository">Set GitHub Actions cache storage limit for a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetActionsCacheStorageLimitForRepositoryWithHttpInfo(ActionsCacheStorageLimitForRepository body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetActionsCacheStorageLimitForRepository");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetActionsCacheStorageLimitForRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetActionsCacheStorageLimitForRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/cache/storage-limit").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Void> returnType = new ParameterizedTypeReference<Void>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set allowed actions and reusable workflows for an organization
     * Sets the actions and reusable workflows that are allowed in an organization. To use this endpoint, the organization permission policy for &#x60;allowed_actions&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param body  (optional)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-allowed-actions-and-reusable-workflows-for-an-organization">Set allowed actions and reusable workflows for an organization Documentation</a>
     */
    public void actionsSetAllowedActionsOrganization(String org, SelectedActions body) throws RestClientException {
        actionsSetAllowedActionsOrganizationWithHttpInfo(org, body);
    }

    /**
     * Set allowed actions and reusable workflows for an organization
     * Sets the actions and reusable workflows that are allowed in an organization. To use this endpoint, the organization permission policy for &#x60;allowed_actions&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-allowed-actions-and-reusable-workflows-for-an-organization">Set allowed actions and reusable workflows for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetAllowedActionsOrganizationWithHttpInfo(String org, SelectedActions body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetAllowedActionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/selected-actions").buildAndExpand(uriVariables).toUriString();
        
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
     * Set allowed actions and reusable workflows for a repository
     * Sets the actions and reusable workflows that are allowed in a repository. To use this endpoint, the repository permission policy for &#x60;allowed_actions&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for a repository](#set-github-actions-permissions-for-a-repository).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param body  (optional)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-allowed-actions-and-reusable-workflows-for-a-repository">Set allowed actions and reusable workflows for a repository Documentation</a>
     */
    public void actionsSetAllowedActionsRepository(String owner, String repo, SelectedActions body) throws RestClientException {
        actionsSetAllowedActionsRepositoryWithHttpInfo(owner, repo, body);
    }

    /**
     * Set allowed actions and reusable workflows for a repository
     * Sets the actions and reusable workflows that are allowed in a repository. To use this endpoint, the repository permission policy for &#x60;allowed_actions&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for a repository](#set-github-actions-permissions-for-a-repository).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-allowed-actions-and-reusable-workflows-for-a-repository">Set allowed actions and reusable workflows for a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetAllowedActionsRepositoryWithHttpInfo(String owner, String repo, SelectedActions body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetAllowedActionsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetAllowedActionsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/selected-actions").buildAndExpand(uriVariables).toUriString();
        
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
     * Set artifact and log retention settings for an organization
     * Sets retention settings for checks, workflow runs, commit statuses, artifacts, and logs for an organization.  Checks include check suites, check runs, and check annotations. These settings also apply to checks and commit statuses created by third-party integrations, and are not limited to data created by GitHub Actions.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-artifact-and-log-retention-settings-for-an-organization">Set artifact and log retention settings for an organization Documentation</a>
     */
    public void actionsSetArtifactAndLogRetentionSettingsOrganization(ActionsArtifactAndLogRetention body, String org) throws RestClientException {
        actionsSetArtifactAndLogRetentionSettingsOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set artifact and log retention settings for an organization
     * Sets retention settings for checks, workflow runs, commit statuses, artifacts, and logs for an organization.  Checks include check suites, check runs, and check annotations. These settings also apply to checks and commit statuses created by third-party integrations, and are not limited to data created by GitHub Actions.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-artifact-and-log-retention-settings-for-an-organization">Set artifact and log retention settings for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetArtifactAndLogRetentionSettingsOrganizationWithHttpInfo(ActionsArtifactAndLogRetention body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetArtifactAndLogRetentionSettingsOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetArtifactAndLogRetentionSettingsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/artifact-and-log-retention").buildAndExpand(uriVariables).toUriString();
        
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
     * Set artifact and log retention settings for a repository
     * Sets retention settings for checks, workflow runs, commit statuses, artifacts, and logs for a repository.  Checks include check suites, check runs, and check annotations. These settings also apply to checks and commit statuses created by third-party integrations, and are not limited to data created by GitHub Actions.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Empty response for successful settings update
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-artifact-and-log-retention-settings-for-a-repository">Set artifact and log retention settings for a repository Documentation</a>
     */
    public void actionsSetArtifactAndLogRetentionSettingsRepository(ActionsArtifactAndLogRetention body, String owner, String repo) throws RestClientException {
        actionsSetArtifactAndLogRetentionSettingsRepositoryWithHttpInfo(body, owner, repo);
    }

    /**
     * Set artifact and log retention settings for a repository
     * Sets retention settings for checks, workflow runs, commit statuses, artifacts, and logs for a repository.  Checks include check suites, check runs, and check annotations. These settings also apply to checks and commit statuses created by third-party integrations, and are not limited to data created by GitHub Actions.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Empty response for successful settings update
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-artifact-and-log-retention-settings-for-a-repository">Set artifact and log retention settings for a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetArtifactAndLogRetentionSettingsRepositoryWithHttpInfo(ActionsArtifactAndLogRetention body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetArtifactAndLogRetentionSettingsRepository");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetArtifactAndLogRetentionSettingsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetArtifactAndLogRetentionSettingsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/artifact-and-log-retention").buildAndExpand(uriVariables).toUriString();
        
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
     * Set custom labels for a self-hosted runner for an organization
     * Remove all previous custom labels and set the new custom labels for a specific self-hosted runner configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#set-custom-labels-for-a-self-hosted-runner-for-an-organization">Set custom labels for a self-hosted runner for an organization Documentation</a>
     */
    public InlineResponse20017 actionsSetCustomLabelsForSelfHostedRunnerForOrg(RunnerIdLabelsBody body, String org, Integer runnerId) throws RestClientException {
        return actionsSetCustomLabelsForSelfHostedRunnerForOrgWithHttpInfo(body, org, runnerId).getBody();
    }

    /**
     * Set custom labels for a self-hosted runner for an organization
     * Remove all previous custom labels and set the new custom labels for a specific self-hosted runner configured in an organization.  Authenticated users must have admin access to the organization to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#set-custom-labels-for-a-self-hosted-runner-for-an-organization">Set custom labels for a self-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsSetCustomLabelsForSelfHostedRunnerForOrgWithHttpInfo(RunnerIdLabelsBody body, String org, Integer runnerId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetCustomLabelsForSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetCustomLabelsForSelfHostedRunnerForOrg");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsSetCustomLabelsForSelfHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runners/{runner_id}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set custom labels for a self-hosted runner for a repository
     * Remove all previous custom labels and set the new custom labels for a specific self-hosted runner configured in a repository.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return InlineResponse20017
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#set-custom-labels-for-a-self-hosted-runner-for-a-repository">Set custom labels for a self-hosted runner for a repository Documentation</a>
     */
    public InlineResponse20017 actionsSetCustomLabelsForSelfHostedRunnerForRepo(RunnerIdLabelsBody2 body, String owner, String repo, Integer runnerId) throws RestClientException {
        return actionsSetCustomLabelsForSelfHostedRunnerForRepoWithHttpInfo(body, owner, repo, runnerId).getBody();
    }

    /**
     * Set custom labels for a self-hosted runner for a repository
     * Remove all previous custom labels and set the new custom labels for a specific self-hosted runner configured in a repository.  Authenticated users must have admin access to the repository to use this endpoint.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param runnerId Unique identifier of the self-hosted runner. (required)
     * @return ResponseEntity&lt;InlineResponse20017&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runners#set-custom-labels-for-a-self-hosted-runner-for-a-repository">Set custom labels for a self-hosted runner for a repository Documentation</a>
     */
    public ResponseEntity<InlineResponse20017> actionsSetCustomLabelsForSelfHostedRunnerForRepoWithHttpInfo(RunnerIdLabelsBody2 body, String owner, String repo, Integer runnerId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetCustomLabelsForSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetCustomLabelsForSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetCustomLabelsForSelfHostedRunnerForRepo");
        }
        // verify the required parameter 'runnerId' is set
        if (runnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerId' when calling actionsSetCustomLabelsForSelfHostedRunnerForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("runner_id", runnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/runners/{runner_id}/labels").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<InlineResponse20017> returnType = new ParameterizedTypeReference<InlineResponse20017>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set the customization template for an OIDC subject claim for a repository
     * Sets the customization template and &#x60;opt-in&#x60; or &#x60;opt-out&#x60; flag for an OpenID Connect (OIDC) subject claim for a repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Empty response
     * <p><b>404</b> - Resource not found
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return EmptyObject
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/oidc#set-the-customization-template-for-an-oidc-subject-claim-for-a-repository">Set the customization template for an OIDC subject claim for a repository Documentation</a>
     */
    public EmptyObject actionsSetCustomOidcSubClaimForRepo(ActionsOIDCSubjectCustomizationForARepository body, String owner, String repo) throws RestClientException {
        return actionsSetCustomOidcSubClaimForRepoWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Set the customization template for an OIDC subject claim for a repository
     * Sets the customization template and &#x60;opt-in&#x60; or &#x60;opt-out&#x60; flag for an OpenID Connect (OIDC) subject claim for a repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>201</b> - Empty response
     * <p><b>404</b> - Resource not found
     * <p><b>400</b> - Bad Request
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;EmptyObject&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/oidc#set-the-customization-template-for-an-oidc-subject-claim-for-a-repository">Set the customization template for an OIDC subject claim for a repository Documentation</a>
     */
    public ResponseEntity<EmptyObject> actionsSetCustomOidcSubClaimForRepoWithHttpInfo(ActionsOIDCSubjectCustomizationForARepository body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetCustomOidcSubClaimForRepo");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetCustomOidcSubClaimForRepo");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetCustomOidcSubClaimForRepo");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/oidc/customization/sub").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<EmptyObject> returnType = new ParameterizedTypeReference<EmptyObject>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Set fork PR contributor approval permissions for an organization
     * Sets the fork PR contributor approval policy for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-fork-pr-contributor-approval-permissions-for-an-organization">Set fork PR contributor approval permissions for an organization Documentation</a>
     */
    public void actionsSetForkPrContributorApprovalPermissionsOrganization(ActionsForkPrContributorApproval body, String org) throws RestClientException {
        actionsSetForkPrContributorApprovalPermissionsOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set fork PR contributor approval permissions for an organization
     * Sets the fork PR contributor approval policy for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-fork-pr-contributor-approval-permissions-for-an-organization">Set fork PR contributor approval permissions for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetForkPrContributorApprovalPermissionsOrganizationWithHttpInfo(ActionsForkPrContributorApproval body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetForkPrContributorApprovalPermissionsOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetForkPrContributorApprovalPermissionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/fork-pr-contributor-approval").buildAndExpand(uriVariables).toUriString();
        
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
     * Set fork PR contributor approval permissions for a repository
     * Sets the fork PR contributor approval policy for a repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-fork-pr-contributor-approval-permissions-for-a-repository">Set fork PR contributor approval permissions for a repository Documentation</a>
     */
    public void actionsSetForkPrContributorApprovalPermissionsRepository(ActionsForkPrContributorApproval body, String owner, String repo) throws RestClientException {
        actionsSetForkPrContributorApprovalPermissionsRepositoryWithHttpInfo(body, owner, repo);
    }

    /**
     * Set fork PR contributor approval permissions for a repository
     * Sets the fork PR contributor approval policy for a repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-fork-pr-contributor-approval-permissions-for-a-repository">Set fork PR contributor approval permissions for a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetForkPrContributorApprovalPermissionsRepositoryWithHttpInfo(ActionsForkPrContributorApproval body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetForkPrContributorApprovalPermissionsRepository");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetForkPrContributorApprovalPermissionsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetForkPrContributorApprovalPermissionsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/fork-pr-contributor-approval").buildAndExpand(uriVariables).toUriString();
        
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
     * Set default workflow permissions for an organization
     * Sets the default workflow permissions granted to the &#x60;GITHUB_TOKEN&#x60; when running workflows in an organization, and sets if GitHub Actions can submit approving pull request reviews. For more information, see \&quot;[Setting the permissions of the GITHUB_TOKEN for your organization](https://docs.github.com/organizations/managing-organization-settings/disabling-or-limiting-github-actions-for-your-organization#setting-the-permissions-of-the-github_token-for-your-organization).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Success response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param body  (optional)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-default-workflow-permissions-for-an-organization">Set default workflow permissions for an organization Documentation</a>
     */
    public void actionsSetGithubActionsDefaultWorkflowPermissionsOrganization(String org, ActionsSetDefaultWorkflowPermissions body) throws RestClientException {
        actionsSetGithubActionsDefaultWorkflowPermissionsOrganizationWithHttpInfo(org, body);
    }

    /**
     * Set default workflow permissions for an organization
     * Sets the default workflow permissions granted to the &#x60;GITHUB_TOKEN&#x60; when running workflows in an organization, and sets if GitHub Actions can submit approving pull request reviews. For more information, see \&quot;[Setting the permissions of the GITHUB_TOKEN for your organization](https://docs.github.com/organizations/managing-organization-settings/disabling-or-limiting-github-actions-for-your-organization#setting-the-permissions-of-the-github_token-for-your-organization).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Success response
     * @param org The organization name. The name is not case sensitive. (required)
     * @param body  (optional)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-default-workflow-permissions-for-an-organization">Set default workflow permissions for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetGithubActionsDefaultWorkflowPermissionsOrganizationWithHttpInfo(String org, ActionsSetDefaultWorkflowPermissions body) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetGithubActionsDefaultWorkflowPermissionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/workflow").buildAndExpand(uriVariables).toUriString();
        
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
     * Set default workflow permissions for a repository
     * Sets the default workflow permissions granted to the &#x60;GITHUB_TOKEN&#x60; when running workflows in a repository, and sets if GitHub Actions can submit approving pull request reviews. For more information, see \&quot;[Setting the permissions of the GITHUB_TOKEN for your repository](https://docs.github.com/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository#setting-the-permissions-of-the-github_token-for-your-repository).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Success response
     * <p><b>409</b> - Conflict response when changing a setting is prevented by the owning organization
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-default-workflow-permissions-for-a-repository">Set default workflow permissions for a repository Documentation</a>
     */
    public void actionsSetGithubActionsDefaultWorkflowPermissionsRepository(ActionsSetDefaultWorkflowPermissions body, String owner, String repo) throws RestClientException {
        actionsSetGithubActionsDefaultWorkflowPermissionsRepositoryWithHttpInfo(body, owner, repo);
    }

    /**
     * Set default workflow permissions for a repository
     * Sets the default workflow permissions granted to the &#x60;GITHUB_TOKEN&#x60; when running workflows in a repository, and sets if GitHub Actions can submit approving pull request reviews. For more information, see \&quot;[Setting the permissions of the GITHUB_TOKEN for your repository](https://docs.github.com/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository#setting-the-permissions-of-the-github_token-for-your-repository).\&quot;  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Success response
     * <p><b>409</b> - Conflict response when changing a setting is prevented by the owning organization
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-default-workflow-permissions-for-a-repository">Set default workflow permissions for a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetGithubActionsDefaultWorkflowPermissionsRepositoryWithHttpInfo(ActionsSetDefaultWorkflowPermissions body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetGithubActionsDefaultWorkflowPermissionsRepository");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetGithubActionsDefaultWorkflowPermissionsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetGithubActionsDefaultWorkflowPermissionsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/workflow").buildAndExpand(uriVariables).toUriString();
        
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
     * Set GitHub Actions permissions for an organization
     * Sets the GitHub Actions permissions policy for repositories and allowed actions and reusable workflows in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-github-actions-permissions-for-an-organization">Set GitHub Actions permissions for an organization Documentation</a>
     */
    public void actionsSetGithubActionsPermissionsOrganization(ActionsPermissionsBody body, String org) throws RestClientException {
        actionsSetGithubActionsPermissionsOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set GitHub Actions permissions for an organization
     * Sets the GitHub Actions permissions policy for repositories and allowed actions and reusable workflows in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-github-actions-permissions-for-an-organization">Set GitHub Actions permissions for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetGithubActionsPermissionsOrganizationWithHttpInfo(ActionsPermissionsBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetGithubActionsPermissionsOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetGithubActionsPermissionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions").buildAndExpand(uriVariables).toUriString();
        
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
     * Set GitHub Actions permissions for a repository
     * Sets the GitHub Actions permissions policy for enabling GitHub Actions and allowed actions and reusable workflows in the repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-github-actions-permissions-for-a-repository">Set GitHub Actions permissions for a repository Documentation</a>
     */
    public void actionsSetGithubActionsPermissionsRepository(ActionsPermissionsBody1 body, String owner, String repo) throws RestClientException {
        actionsSetGithubActionsPermissionsRepositoryWithHttpInfo(body, owner, repo);
    }

    /**
     * Set GitHub Actions permissions for a repository
     * Sets the GitHub Actions permissions policy for enabling GitHub Actions and allowed actions and reusable workflows in the repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-github-actions-permissions-for-a-repository">Set GitHub Actions permissions for a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetGithubActionsPermissionsRepositoryWithHttpInfo(ActionsPermissionsBody1 body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetGithubActionsPermissionsRepository");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetGithubActionsPermissionsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetGithubActionsPermissionsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions").buildAndExpand(uriVariables).toUriString();
        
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
     * Set private repo fork PR workflow settings for an organization
     * Sets the settings for whether workflows from fork pull requests can run on private repositories in an organization.
     * <p><b>204</b> - Empty response for successful settings update
     * <p><b>403</b> - Forbidden - Fork PR workflow settings for private repositories are managed by the enterprise owner
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-private-repo-fork-pr-workflow-settings-for-an-organization">Set private repo fork PR workflow settings for an organization Documentation</a>
     */
    public void actionsSetPrivateRepoForkPrWorkflowsSettingsOrganization(ActionsForkPrWorkflowsPrivateReposRequest body, String org) throws RestClientException {
        actionsSetPrivateRepoForkPrWorkflowsSettingsOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set private repo fork PR workflow settings for an organization
     * Sets the settings for whether workflows from fork pull requests can run on private repositories in an organization.
     * <p><b>204</b> - Empty response for successful settings update
     * <p><b>403</b> - Forbidden - Fork PR workflow settings for private repositories are managed by the enterprise owner
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-private-repo-fork-pr-workflow-settings-for-an-organization">Set private repo fork PR workflow settings for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetPrivateRepoForkPrWorkflowsSettingsOrganizationWithHttpInfo(ActionsForkPrWorkflowsPrivateReposRequest body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetPrivateRepoForkPrWorkflowsSettingsOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetPrivateRepoForkPrWorkflowsSettingsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/fork-pr-workflows-private-repos").buildAndExpand(uriVariables).toUriString();
        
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
     * Set private repo fork PR workflow settings for a repository
     * Sets the settings for whether workflows from fork pull requests can run on a private repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Empty response for successful settings update
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-private-repo-fork-pr-workflow-settings-for-a-repository">Set private repo fork PR workflow settings for a repository Documentation</a>
     */
    public void actionsSetPrivateRepoForkPrWorkflowsSettingsRepository(ActionsForkPrWorkflowsPrivateReposRequest body, String owner, String repo) throws RestClientException {
        actionsSetPrivateRepoForkPrWorkflowsSettingsRepositoryWithHttpInfo(body, owner, repo);
    }

    /**
     * Set private repo fork PR workflow settings for a repository
     * Sets the settings for whether workflows from fork pull requests can run on a private repository.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Empty response for successful settings update
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-private-repo-fork-pr-workflow-settings-for-a-repository">Set private repo fork PR workflow settings for a repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetPrivateRepoForkPrWorkflowsSettingsRepositoryWithHttpInfo(ActionsForkPrWorkflowsPrivateReposRequest body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetPrivateRepoForkPrWorkflowsSettingsRepository");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetPrivateRepoForkPrWorkflowsSettingsRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetPrivateRepoForkPrWorkflowsSettingsRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/fork-pr-workflows-private-repos").buildAndExpand(uriVariables).toUriString();
        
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
     * Set repository access for a self-hosted runner group in an organization
     * Replaces the list of repositories that have access to a self-hosted runner group configured in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#set-repository-access-for-a-self-hosted-runner-group-in-an-organization">Set repository access for a self-hosted runner group in an organization Documentation</a>
     */
    public void actionsSetRepoAccessToSelfHostedRunnerGroupInOrg(RunnerGroupIdRepositoriesBody body, String org, Integer runnerGroupId) throws RestClientException {
        actionsSetRepoAccessToSelfHostedRunnerGroupInOrgWithHttpInfo(body, org, runnerGroupId);
    }

    /**
     * Set repository access for a self-hosted runner group in an organization
     * Replaces the list of repositories that have access to a self-hosted runner group configured in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#set-repository-access-for-a-self-hosted-runner-group-in-an-organization">Set repository access for a self-hosted runner group in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetRepoAccessToSelfHostedRunnerGroupInOrgWithHttpInfo(RunnerGroupIdRepositoriesBody body, String org, Integer runnerGroupId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsSetRepoAccessToSelfHostedRunnerGroupInOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/repositories").buildAndExpand(uriVariables).toUriString();
        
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
     * Set selected repositories for an organization secret
     * Replaces all repositories for an organization secret when the &#x60;visibility&#x60; for repository access is set to &#x60;selected&#x60;. The visibility is set when you [Create or update an organization secret](https://docs.github.com/rest/actions/secrets#create-or-update-an-organization-secret).  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#set-selected-repositories-for-an-organization-secret">Set selected repositories for an organization secret Documentation</a>
     */
    public void actionsSetSelectedReposForOrgSecret(SecretNameRepositoriesBody body, String org, String secretName) throws RestClientException {
        actionsSetSelectedReposForOrgSecretWithHttpInfo(body, org, secretName);
    }

    /**
     * Set selected repositories for an organization secret
     * Replaces all repositories for an organization secret when the &#x60;visibility&#x60; for repository access is set to &#x60;selected&#x60;. The visibility is set when you [Create or update an organization secret](https://docs.github.com/rest/actions/secrets#create-or-update-an-organization-secret).  Authenticated users must have collaborator access to a repository to create, update, or read secrets.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param secretName The name of the secret. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/secrets#set-selected-repositories-for-an-organization-secret">Set selected repositories for an organization secret Documentation</a>
     */
    public ResponseEntity<Void> actionsSetSelectedReposForOrgSecretWithHttpInfo(SecretNameRepositoriesBody body, String org, String secretName) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetSelectedReposForOrgSecret");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetSelectedReposForOrgSecret");
        }
        // verify the required parameter 'secretName' is set
        if (secretName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'secretName' when calling actionsSetSelectedReposForOrgSecret");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("secret_name", secretName);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/secrets/{secret_name}/repositories").buildAndExpand(uriVariables).toUriString();
        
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
     * Set selected repositories for an organization variable
     * Replaces all repositories for an organization variable that is available to selected repositories. Organization variables that are available to selected repositories have their &#x60;visibility&#x60; field set to &#x60;selected&#x60;.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response
     * <p><b>409</b> - Response when the visibility of the variable is not set to &#x60;selected&#x60;
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#set-selected-repositories-for-an-organization-variable">Set selected repositories for an organization variable Documentation</a>
     */
    public void actionsSetSelectedReposForOrgVariable(NameRepositoriesBody body, String org, String name) throws RestClientException {
        actionsSetSelectedReposForOrgVariableWithHttpInfo(body, org, name);
    }

    /**
     * Set selected repositories for an organization variable
     * Replaces all repositories for an organization variable that is available to selected repositories. Organization variables that are available to selected repositories have their &#x60;visibility&#x60; field set to &#x60;selected&#x60;.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response
     * <p><b>409</b> - Response when the visibility of the variable is not set to &#x60;selected&#x60;
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#set-selected-repositories-for-an-organization-variable">Set selected repositories for an organization variable Documentation</a>
     */
    public ResponseEntity<Void> actionsSetSelectedReposForOrgVariableWithHttpInfo(NameRepositoriesBody body, String org, String name) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetSelectedReposForOrgVariable");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetSelectedReposForOrgVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsSetSelectedReposForOrgVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables/{name}/repositories").buildAndExpand(uriVariables).toUriString();
        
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
     * Set selected repositories enabled for GitHub Actions in an organization
     * Replaces the list of selected repositories that are enabled for GitHub Actions in an organization. To use this endpoint, the organization permission policy for &#x60;enabled_repositories&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;   OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-selected-repositories-enabled-for-github-actions-in-an-organization">Set selected repositories enabled for GitHub Actions in an organization Documentation</a>
     */
    public void actionsSetSelectedRepositoriesEnabledGithubActionsOrganization(PermissionsRepositoriesBody body, String org) throws RestClientException {
        actionsSetSelectedRepositoriesEnabledGithubActionsOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set selected repositories enabled for GitHub Actions in an organization
     * Replaces the list of selected repositories that are enabled for GitHub Actions in an organization. To use this endpoint, the organization permission policy for &#x60;enabled_repositories&#x60; must be configured to &#x60;selected&#x60;. For more information, see \&quot;[Set GitHub Actions permissions for an organization](#set-github-actions-permissions-for-an-organization).\&quot;   OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-selected-repositories-enabled-for-github-actions-in-an-organization">Set selected repositories enabled for GitHub Actions in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetSelectedRepositoriesEnabledGithubActionsOrganizationWithHttpInfo(PermissionsRepositoriesBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetSelectedRepositoriesEnabledGithubActionsOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetSelectedRepositoriesEnabledGithubActionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/repositories").buildAndExpand(uriVariables).toUriString();
        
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
     * Set repositories allowed to use self-hosted runners in an organization
     * Sets repositories that are allowed to use self-hosted runners in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-repositories-allowed-to-use-self-hosted-runners-in-an-organization">Set repositories allowed to use self-hosted runners in an organization Documentation</a>
     */
    public void actionsSetSelectedRepositoriesSelfHostedRunnersOrganization(SelfhostedrunnersRepositoriesBody body, String org) throws RestClientException {
        actionsSetSelectedRepositoriesSelfHostedRunnersOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set repositories allowed to use self-hosted runners in an organization
     * Sets repositories that are allowed to use self-hosted runners in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-repositories-allowed-to-use-self-hosted-runners-in-an-organization">Set repositories allowed to use self-hosted runners in an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetSelectedRepositoriesSelfHostedRunnersOrganizationWithHttpInfo(SelfhostedrunnersRepositoriesBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetSelectedRepositoriesSelfHostedRunnersOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetSelectedRepositoriesSelfHostedRunnersOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/self-hosted-runners/repositories").buildAndExpand(uriVariables).toUriString();
        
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
     * Set self-hosted runners in a group for an organization
     * Replaces the list of self-hosted runners that are part of an organization runner group.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#set-self-hosted-runners-in-a-group-for-an-organization">Set self-hosted runners in a group for an organization Documentation</a>
     */
    public void actionsSetSelfHostedRunnersInGroupForOrg(RunnerGroupIdRunnersBody body, String org, Integer runnerGroupId) throws RestClientException {
        actionsSetSelfHostedRunnersInGroupForOrgWithHttpInfo(body, org, runnerGroupId);
    }

    /**
     * Set self-hosted runners in a group for an organization
     * Replaces the list of self-hosted runners that are part of an organization runner group.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#set-self-hosted-runners-in-a-group-for-an-organization">Set self-hosted runners in a group for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetSelfHostedRunnersInGroupForOrgWithHttpInfo(RunnerGroupIdRunnersBody body, String org, Integer runnerGroupId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetSelfHostedRunnersInGroupForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetSelfHostedRunnersInGroupForOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsSetSelfHostedRunnersInGroupForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}/runners").buildAndExpand(uriVariables).toUriString();
        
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
     * Set self-hosted runners settings for an organization
     * Sets the settings for self-hosted runners for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-self-hosted-runners-settings-for-an-organization">Set self-hosted runners settings for an organization Documentation</a>
     */
    public void actionsSetSelfHostedRunnersPermissionsOrganization(PermissionsSelfhostedrunnersBody body, String org) throws RestClientException {
        actionsSetSelfHostedRunnersPermissionsOrganizationWithHttpInfo(body, org);
    }

    /**
     * Set self-hosted runners settings for an organization
     * Sets the settings for self-hosted runners for an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope or the \&quot;Actions policies\&quot; fine-grained permission to use this endpoint.
     * <p><b>204</b> - No content
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-self-hosted-runners-settings-for-an-organization">Set self-hosted runners settings for an organization Documentation</a>
     */
    public ResponseEntity<Void> actionsSetSelfHostedRunnersPermissionsOrganizationWithHttpInfo(PermissionsSelfhostedrunnersBody body, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetSelfHostedRunnersPermissionsOrganization");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsSetSelfHostedRunnersPermissionsOrganization");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/permissions/self-hosted-runners").buildAndExpand(uriVariables).toUriString();
        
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
     * Set the level of access for workflows outside of the repository
     * Sets the level of access that workflows outside of the repository have to actions and reusable workflows in the repository. This endpoint only applies to private repositories. For more information, see \&quot;[Allowing access to components in a private repository](https://docs.github.com/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository#allowing-access-to-components-in-a-private-repository)\&quot;.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-the-level-of-access-for-workflows-outside-of-the-repository">Set the level of access for workflows outside of the repository Documentation</a>
     */
    public void actionsSetWorkflowAccessToRepository(ActionsWorkflowAccessToRepository body, String owner, String repo) throws RestClientException {
        actionsSetWorkflowAccessToRepositoryWithHttpInfo(body, owner, repo);
    }

    /**
     * Set the level of access for workflows outside of the repository
     * Sets the level of access that workflows outside of the repository have to actions and reusable workflows in the repository. This endpoint only applies to private repositories. For more information, see \&quot;[Allowing access to components in a private repository](https://docs.github.com/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository#allowing-access-to-components-in-a-private-repository)\&quot;.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/permissions#set-the-level-of-access-for-workflows-outside-of-the-repository">Set the level of access for workflows outside of the repository Documentation</a>
     */
    public ResponseEntity<Void> actionsSetWorkflowAccessToRepositoryWithHttpInfo(ActionsWorkflowAccessToRepository body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsSetWorkflowAccessToRepository");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsSetWorkflowAccessToRepository");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsSetWorkflowAccessToRepository");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/permissions/access").buildAndExpand(uriVariables).toUriString();
        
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
     * Update an environment variable
     * Updates an environment variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#update-an-environment-variable">Update an environment variable Documentation</a>
     */
    public void actionsUpdateEnvironmentVariable(VariablesNameBody2 body, String owner, String repo, String name, String environmentName) throws RestClientException {
        actionsUpdateEnvironmentVariableWithHttpInfo(body, owner, repo, name, environmentName);
    }

    /**
     * Update an environment variable
     * Updates an environment variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @param environmentName The name of the environment. The name must be URL encoded. For example, any slashes in the name must be replaced with &#x60;%2F&#x60;. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#update-an-environment-variable">Update an environment variable Documentation</a>
     */
    public ResponseEntity<Void> actionsUpdateEnvironmentVariableWithHttpInfo(VariablesNameBody2 body, String owner, String repo, String name, String environmentName) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsUpdateEnvironmentVariable");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsUpdateEnvironmentVariable");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsUpdateEnvironmentVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsUpdateEnvironmentVariable");
        }
        // verify the required parameter 'environmentName' is set
        if (environmentName == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'environmentName' when calling actionsUpdateEnvironmentVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("name", name);
        uriVariables.put("environment_name", environmentName);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/environments/{environment_name}/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a GitHub-hosted runner for an organization
     * Updates a GitHub-hosted runner for an organization. OAuth app tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hostedRunnerId Unique identifier of the GitHub-hosted runner. (required)
     * @return ActionsHostedRunner
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#update-a-github-hosted-runner-for-an-organization">Update a GitHub-hosted runner for an organization Documentation</a>
     */
    public ActionsHostedRunner actionsUpdateHostedRunnerForOrg(HostedrunnersHostedRunnerIdBody body, String org, Integer hostedRunnerId) throws RestClientException {
        return actionsUpdateHostedRunnerForOrgWithHttpInfo(body, org, hostedRunnerId).getBody();
    }

    /**
     * Update a GitHub-hosted runner for an organization
     * Updates a GitHub-hosted runner for an organization. OAuth app tokens and personal access tokens (classic) need the &#x60;manage_runners:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param hostedRunnerId Unique identifier of the GitHub-hosted runner. (required)
     * @return ResponseEntity&lt;ActionsHostedRunner&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/hosted-runners#update-a-github-hosted-runner-for-an-organization">Update a GitHub-hosted runner for an organization Documentation</a>
     */
    public ResponseEntity<ActionsHostedRunner> actionsUpdateHostedRunnerForOrgWithHttpInfo(HostedrunnersHostedRunnerIdBody body, String org, Integer hostedRunnerId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsUpdateHostedRunnerForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsUpdateHostedRunnerForOrg");
        }
        // verify the required parameter 'hostedRunnerId' is set
        if (hostedRunnerId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'hostedRunnerId' when calling actionsUpdateHostedRunnerForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("hosted_runner_id", hostedRunnerId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/hosted-runners/{hosted_runner_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsHostedRunner> returnType = new ParameterizedTypeReference<ActionsHostedRunner>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update an organization Actions policy
     * Update an Actions policy for an organization. Omitting &#x60;workflow_path&#x60; preserves the policy&#x27;s existing workflow targeting.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * @param body Request body (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ActionsPolicy
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#update-an-organization-actions-policy">Update an organization Actions policy Documentation</a>
     */
    public ActionsPolicy actionsUpdateOrgActionsPolicy(PoliciesPolicyIdBody body, String org, Integer policyId) throws RestClientException {
        return actionsUpdateOrgActionsPolicyWithHttpInfo(body, org, policyId).getBody();
    }

    /**
     * Update an organization Actions policy
     * Update an Actions policy for an organization. Omitting &#x60;workflow_path&#x60; preserves the policy&#x27;s existing workflow targeting.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * @param body Request body (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ResponseEntity&lt;ActionsPolicy&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#update-an-organization-actions-policy">Update an organization Actions policy Documentation</a>
     */
    public ResponseEntity<ActionsPolicy> actionsUpdateOrgActionsPolicyWithHttpInfo(PoliciesPolicyIdBody body, String org, Integer policyId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsUpdateOrgActionsPolicy");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsUpdateOrgActionsPolicy");
        }
        // verify the required parameter 'policyId' is set
        if (policyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'policyId' when calling actionsUpdateOrgActionsPolicy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("policy_id", policyId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/policies/{policy_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPolicy> returnType = new ParameterizedTypeReference<ActionsPolicy>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update an organization variable
     * Updates an organization variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#update-an-organization-variable">Update an organization variable Documentation</a>
     */
    public void actionsUpdateOrgVariable(VariablesNameBody body, String org, String name) throws RestClientException {
        actionsUpdateOrgVariableWithHttpInfo(body, org, name);
    }

    /**
     * Update an organization variable
     * Updates an organization variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint. If the repository is private, the &#x60;repo&#x60; scope is also required.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#update-an-organization-variable">Update an organization variable Documentation</a>
     */
    public ResponseEntity<Void> actionsUpdateOrgVariableWithHttpInfo(VariablesNameBody body, String org, String name) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsUpdateOrgVariable");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsUpdateOrgVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsUpdateOrgVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a repository Actions policy
     * Update an Actions policy for a repository. Omitting &#x60;workflow_path&#x60; preserves the policy&#x27;s existing workflow targeting.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * @param body Request body (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ActionsPolicy
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#update-a-repository-actions-policy">Update a repository Actions policy Documentation</a>
     */
    public ActionsPolicy actionsUpdateRepoActionsPolicy(PoliciesPolicyIdBody1 body, String owner, String repo, Integer policyId) throws RestClientException {
        return actionsUpdateRepoActionsPolicyWithHttpInfo(body, owner, repo, policyId).getBody();
    }

    /**
     * Update a repository Actions policy
     * Update an Actions policy for a repository. Omitting &#x60;workflow_path&#x60; preserves the policy&#x27;s existing workflow targeting.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>500</b> - Internal Error
     * @param body Request body (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param policyId The ID of the policy. (required)
     * @return ResponseEntity&lt;ActionsPolicy&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/policies#update-a-repository-actions-policy">Update a repository Actions policy Documentation</a>
     */
    public ResponseEntity<ActionsPolicy> actionsUpdateRepoActionsPolicyWithHttpInfo(PoliciesPolicyIdBody1 body, String owner, String repo, Integer policyId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsUpdateRepoActionsPolicy");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsUpdateRepoActionsPolicy");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsUpdateRepoActionsPolicy");
        }
        // verify the required parameter 'policyId' is set
        if (policyId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'policyId' when calling actionsUpdateRepoActionsPolicy");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("policy_id", policyId);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/policies/{policy_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ActionsPolicy> returnType = new ParameterizedTypeReference<ActionsPolicy>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PUT, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a repository variable
     * Updates a repository variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#update-a-repository-variable">Update a repository variable Documentation</a>
     */
    public void actionsUpdateRepoVariable(VariablesNameBody1 body, String owner, String repo, String name) throws RestClientException {
        actionsUpdateRepoVariableWithHttpInfo(body, owner, repo, name);
    }

    /**
     * Update a repository variable
     * Updates a repository variable that you can reference in a GitHub Actions workflow.  Authenticated users must have collaborator access to a repository to create, update, or read variables.  OAuth app tokens and personal access tokens (classic) need the &#x60;repo&#x60; scope to use this endpoint.
     * <p><b>204</b> - Response
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param name The name of the variable. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/variables#update-a-repository-variable">Update a repository variable Documentation</a>
     */
    public ResponseEntity<Void> actionsUpdateRepoVariableWithHttpInfo(VariablesNameBody1 body, String owner, String repo, String name) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsUpdateRepoVariable");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling actionsUpdateRepoVariable");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling actionsUpdateRepoVariable");
        }
        // verify the required parameter 'name' is set
        if (name == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'name' when calling actionsUpdateRepoVariable");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("name", name);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/actions/variables/{name}").buildAndExpand(uriVariables).toUriString();
        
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
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a self-hosted runner group for an organization
     * Updates the &#x60;name&#x60; and &#x60;visibility&#x60; of a self-hosted runner group in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @return RunnerGroupsOrg
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#update-a-self-hosted-runner-group-for-an-organization">Update a self-hosted runner group for an organization Documentation</a>
     */
    public RunnerGroupsOrg actionsUpdateSelfHostedRunnerGroupForOrg(RunnergroupsRunnerGroupIdBody body, String org, Integer runnerGroupId) throws RestClientException {
        return actionsUpdateSelfHostedRunnerGroupForOrgWithHttpInfo(body, org, runnerGroupId).getBody();
    }

    /**
     * Update a self-hosted runner group for an organization
     * Updates the &#x60;name&#x60; and &#x60;visibility&#x60; of a self-hosted runner group in an organization.  OAuth app tokens and personal access tokens (classic) need the &#x60;admin:org&#x60; scope to use this endpoint.
     * <p><b>200</b> - Response
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param runnerGroupId Unique identifier of the self-hosted runner group. (required)
     * @return ResponseEntity&lt;RunnerGroupsOrg&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/actions/self-hosted-runner-groups#update-a-self-hosted-runner-group-for-an-organization">Update a self-hosted runner group for an organization Documentation</a>
     */
    public ResponseEntity<RunnerGroupsOrg> actionsUpdateSelfHostedRunnerGroupForOrgWithHttpInfo(RunnergroupsRunnerGroupIdBody body, String org, Integer runnerGroupId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling actionsUpdateSelfHostedRunnerGroupForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling actionsUpdateSelfHostedRunnerGroupForOrg");
        }
        // verify the required parameter 'runnerGroupId' is set
        if (runnerGroupId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'runnerGroupId' when calling actionsUpdateSelfHostedRunnerGroupForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("runner_group_id", runnerGroupId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/actions/runner-groups/{runner_group_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<RunnerGroupsOrg> returnType = new ParameterizedTypeReference<RunnerGroupsOrg>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
