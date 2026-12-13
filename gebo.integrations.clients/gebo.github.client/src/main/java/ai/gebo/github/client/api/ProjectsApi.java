package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.ItemsItemIdBody;
import ai.gebo.github.client.model.ItemsItemIdBody1;
import ai.gebo.github.client.model.ProjectNumberDraftsBody;
import ai.gebo.github.client.model.ProjectNumberDraftsBody1;
import ai.gebo.github.client.model.ProjectNumberFieldsBody;
import ai.gebo.github.client.model.ProjectNumberFieldsBody1;
import ai.gebo.github.client.model.ProjectNumberItemsBody;
import ai.gebo.github.client.model.ProjectNumberItemsBody1;
import ai.gebo.github.client.model.ProjectNumberViewsBody;
import ai.gebo.github.client.model.ProjectNumberViewsBody1;
import ai.gebo.github.client.model.ProjectsV2;
import ai.gebo.github.client.model.ProjectsV2Field;
import ai.gebo.github.client.model.ProjectsV2ItemSimple;
import ai.gebo.github.client.model.ProjectsV2ItemWithContent;
import ai.gebo.github.client.model.ProjectsV2View;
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

public class ProjectsApi {
    private ApiClient apiClient;

     public ProjectsApi() {
        this(new ApiClient());
    }
    public ProjectsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Add a field to an organization-owned project.
     * Add a field to an organization-owned project.
     * <p><b>201</b> - Response for adding a field to an organization-owned project.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ProjectsV2Field
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#add-a-field-to-an-organization-owned-project">Add a field to an organization-owned project. Documentation</a>
     */
    public ProjectsV2Field projectsAddFieldForOrg(ProjectNumberFieldsBody body, Integer projectNumber, String org) throws RestClientException {
        return projectsAddFieldForOrgWithHttpInfo(body, projectNumber, org).getBody();
    }

    /**
     * Add a field to an organization-owned project.
     * Add a field to an organization-owned project.
     * <p><b>201</b> - Response for adding a field to an organization-owned project.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ProjectsV2Field&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#add-a-field-to-an-organization-owned-project">Add a field to an organization-owned project. Documentation</a>
     */
    public ResponseEntity<ProjectsV2Field> projectsAddFieldForOrgWithHttpInfo(ProjectNumberFieldsBody body, Integer projectNumber, String org) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsAddFieldForOrg");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsAddFieldForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsAddFieldForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/fields").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2Field> returnType = new ParameterizedTypeReference<ProjectsV2Field>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add field to user owned project
     * Add a field to a specified user owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param username The handle for the GitHub user account. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ProjectsV2Field
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#add-field-to-user-owned-project">Add field to user owned project Documentation</a>
     */
    public ProjectsV2Field projectsAddFieldForUser(ProjectNumberFieldsBody1 body, String username, Integer projectNumber) throws RestClientException {
        return projectsAddFieldForUserWithHttpInfo(body, username, projectNumber).getBody();
    }

    /**
     * Add field to user owned project
     * Add a field to a specified user owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body  (required)
     * @param username The handle for the GitHub user account. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ResponseEntity&lt;ProjectsV2Field&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#add-field-to-user-owned-project">Add field to user owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2Field> projectsAddFieldForUserWithHttpInfo(ProjectNumberFieldsBody1 body, String username, Integer projectNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsAddFieldForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsAddFieldForUser");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsAddFieldForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        uriVariables.put("project_number", projectNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/fields").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2Field> returnType = new ParameterizedTypeReference<ProjectsV2Field>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add item to organization owned project
     * Add an issue or pull request item to the specified organization owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body Details of the item to add to the project. You can specify either the unique ID or the repository owner, name, and issue/PR number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ProjectsV2ItemSimple
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#add-item-to-organization-owned-project">Add item to organization owned project Documentation</a>
     */
    public ProjectsV2ItemSimple projectsAddItemForOrg(ProjectNumberItemsBody body, String org, Integer projectNumber) throws RestClientException {
        return projectsAddItemForOrgWithHttpInfo(body, org, projectNumber).getBody();
    }

    /**
     * Add item to organization owned project
     * Add an issue or pull request item to the specified organization owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body Details of the item to add to the project. You can specify either the unique ID or the repository owner, name, and issue/PR number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ResponseEntity&lt;ProjectsV2ItemSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#add-item-to-organization-owned-project">Add item to organization owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2ItemSimple> projectsAddItemForOrgWithHttpInfo(ProjectNumberItemsBody body, String org, Integer projectNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsAddItemForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsAddItemForOrg");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsAddItemForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("project_number", projectNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/items").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2ItemSimple> returnType = new ParameterizedTypeReference<ProjectsV2ItemSimple>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Add item to user owned project
     * Add an issue or pull request item to the specified user owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body Details of the item to add to the project. You can specify either the unique ID or the repository owner, name, and issue/PR number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ProjectsV2ItemSimple
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#add-item-to-user-owned-project">Add item to user owned project Documentation</a>
     */
    public ProjectsV2ItemSimple projectsAddItemForUser(ProjectNumberItemsBody1 body, String username, Integer projectNumber) throws RestClientException {
        return projectsAddItemForUserWithHttpInfo(body, username, projectNumber).getBody();
    }

    /**
     * Add item to user owned project
     * Add an issue or pull request item to the specified user owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body Details of the item to add to the project. You can specify either the unique ID or the repository owner, name, and issue/PR number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ResponseEntity&lt;ProjectsV2ItemSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#add-item-to-user-owned-project">Add item to user owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2ItemSimple> projectsAddItemForUserWithHttpInfo(ProjectNumberItemsBody1 body, String username, Integer projectNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsAddItemForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsAddItemForUser");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsAddItemForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        uriVariables.put("project_number", projectNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/items").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2ItemSimple> returnType = new ParameterizedTypeReference<ProjectsV2ItemSimple>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create draft item for user owned project
     * Create draft issue item for the specified user owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body Details of the draft item to create in the project. (required)
     * @param userId The unique identifier of the user. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ProjectsV2ItemSimple
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/drafts#create-draft-item-for-user-owned-project">Create draft item for user owned project Documentation</a>
     */
    public ProjectsV2ItemSimple projectsCreateDraftItemForAuthenticatedUser(ProjectNumberDraftsBody1 body, String userId, Integer projectNumber) throws RestClientException {
        return projectsCreateDraftItemForAuthenticatedUserWithHttpInfo(body, userId, projectNumber).getBody();
    }

    /**
     * Create draft item for user owned project
     * Create draft issue item for the specified user owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body Details of the draft item to create in the project. (required)
     * @param userId The unique identifier of the user. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ResponseEntity&lt;ProjectsV2ItemSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/drafts#create-draft-item-for-user-owned-project">Create draft item for user owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2ItemSimple> projectsCreateDraftItemForAuthenticatedUserWithHttpInfo(ProjectNumberDraftsBody1 body, String userId, Integer projectNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsCreateDraftItemForAuthenticatedUser");
        }
        // verify the required parameter 'userId' is set
        if (userId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'userId' when calling projectsCreateDraftItemForAuthenticatedUser");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsCreateDraftItemForAuthenticatedUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("user_id", userId);
        uriVariables.put("project_number", projectNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/user/{user_id}/projectsV2/{project_number}/drafts").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2ItemSimple> returnType = new ParameterizedTypeReference<ProjectsV2ItemSimple>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create draft item for organization owned project
     * Create draft issue item for the specified organization owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body Details of the draft item to create in the project. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ProjectsV2ItemSimple
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/drafts#create-draft-item-for-organization-owned-project">Create draft item for organization owned project Documentation</a>
     */
    public ProjectsV2ItemSimple projectsCreateDraftItemForOrg(ProjectNumberDraftsBody body, String org, Integer projectNumber) throws RestClientException {
        return projectsCreateDraftItemForOrgWithHttpInfo(body, org, projectNumber).getBody();
    }

    /**
     * Create draft item for organization owned project
     * Create draft issue item for the specified organization owned project.
     * <p><b>201</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param body Details of the draft item to create in the project. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ResponseEntity&lt;ProjectsV2ItemSimple&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/drafts#create-draft-item-for-organization-owned-project">Create draft item for organization owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2ItemSimple> projectsCreateDraftItemForOrgWithHttpInfo(ProjectNumberDraftsBody body, String org, Integer projectNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsCreateDraftItemForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsCreateDraftItemForOrg");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsCreateDraftItemForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("project_number", projectNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/drafts").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2ItemSimple> returnType = new ParameterizedTypeReference<ProjectsV2ItemSimple>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a view for an organization-owned project
     * Create a new view in an organization-owned project. Views allow you to customize how items in a project are displayed and filtered.
     * <p><b>201</b> - Response for creating a view in an organization-owned project.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ProjectsV2View
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/views#create-a-view-for-an-organization-owned-project">Create a view for an organization-owned project Documentation</a>
     */
    public ProjectsV2View projectsCreateViewForOrg(ProjectNumberViewsBody body, String org, Integer projectNumber) throws RestClientException {
        return projectsCreateViewForOrgWithHttpInfo(body, org, projectNumber).getBody();
    }

    /**
     * Create a view for an organization-owned project
     * Create a new view in an organization-owned project. Views allow you to customize how items in a project are displayed and filtered.
     * <p><b>201</b> - Response for creating a view in an organization-owned project.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ResponseEntity&lt;ProjectsV2View&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/views#create-a-view-for-an-organization-owned-project">Create a view for an organization-owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2View> projectsCreateViewForOrgWithHttpInfo(ProjectNumberViewsBody body, String org, Integer projectNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsCreateViewForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsCreateViewForOrg");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsCreateViewForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        uriVariables.put("project_number", projectNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/views").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2View> returnType = new ParameterizedTypeReference<ProjectsV2View>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a view for a user-owned project
     * Create a new view in a user-owned project. Views allow you to customize how items in a project are displayed and filtered.
     * <p><b>201</b> - Response for creating a view in a user-owned project.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param userId The unique identifier of the user. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ProjectsV2View
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/views#create-a-view-for-a-user-owned-project">Create a view for a user-owned project Documentation</a>
     */
    public ProjectsV2View projectsCreateViewForUser(ProjectNumberViewsBody1 body, String userId, Integer projectNumber) throws RestClientException {
        return projectsCreateViewForUserWithHttpInfo(body, userId, projectNumber).getBody();
    }

    /**
     * Create a view for a user-owned project
     * Create a new view in a user-owned project. Views allow you to customize how items in a project are displayed and filtered.
     * <p><b>201</b> - Response for creating a view in a user-owned project.
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>503</b> - Service unavailable
     * @param body  (required)
     * @param userId The unique identifier of the user. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @return ResponseEntity&lt;ProjectsV2View&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/views#create-a-view-for-a-user-owned-project">Create a view for a user-owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2View> projectsCreateViewForUserWithHttpInfo(ProjectNumberViewsBody1 body, String userId, Integer projectNumber) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsCreateViewForUser");
        }
        // verify the required parameter 'userId' is set
        if (userId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'userId' when calling projectsCreateViewForUser");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsCreateViewForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("user_id", userId);
        uriVariables.put("project_number", projectNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{user_id}/projectsV2/{project_number}/views").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2View> returnType = new ParameterizedTypeReference<ProjectsV2View>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete project item for organization
     * Delete a specific item from an organization-owned project.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#delete-project-item-for-organization">Delete project item for organization Documentation</a>
     */
    public void projectsDeleteItemForOrg(Integer projectNumber, String org, Integer itemId) throws RestClientException {
        projectsDeleteItemForOrgWithHttpInfo(projectNumber, org, itemId);
    }

    /**
     * Delete project item for organization
     * Delete a specific item from an organization-owned project.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#delete-project-item-for-organization">Delete project item for organization Documentation</a>
     */
    public ResponseEntity<Void> projectsDeleteItemForOrgWithHttpInfo(Integer projectNumber, String org, Integer itemId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsDeleteItemForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsDeleteItemForOrg");
        }
        // verify the required parameter 'itemId' is set
        if (itemId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'itemId' when calling projectsDeleteItemForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("org", org);
        uriVariables.put("item_id", itemId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/items/{item_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Delete project item for user
     * Delete a specific item from a user-owned project.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#delete-project-item-for-user">Delete project item for user Documentation</a>
     */
    public void projectsDeleteItemForUser(Integer projectNumber, String username, Integer itemId) throws RestClientException {
        projectsDeleteItemForUserWithHttpInfo(projectNumber, username, itemId);
    }

    /**
     * Delete project item for user
     * Delete a specific item from a user-owned project.
     * <p><b>204</b> - Response
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#delete-project-item-for-user">Delete project item for user Documentation</a>
     */
    public ResponseEntity<Void> projectsDeleteItemForUserWithHttpInfo(Integer projectNumber, String username, Integer itemId) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsDeleteItemForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsDeleteItemForUser");
        }
        // verify the required parameter 'itemId' is set
        if (itemId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'itemId' when calling projectsDeleteItemForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("username", username);
        uriVariables.put("item_id", itemId);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/items/{item_id}").buildAndExpand(uriVariables).toUriString();
        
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
     * Get project field for organization
     * Get a specific field for an organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param fieldId The unique identifier of the field. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ProjectsV2Field
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#get-project-field-for-organization">Get project field for organization Documentation</a>
     */
    public ProjectsV2Field projectsGetFieldForOrg(Integer projectNumber, Integer fieldId, String org) throws RestClientException {
        return projectsGetFieldForOrgWithHttpInfo(projectNumber, fieldId, org).getBody();
    }

    /**
     * Get project field for organization
     * Get a specific field for an organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param fieldId The unique identifier of the field. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ProjectsV2Field&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#get-project-field-for-organization">Get project field for organization Documentation</a>
     */
    public ResponseEntity<ProjectsV2Field> projectsGetFieldForOrgWithHttpInfo(Integer projectNumber, Integer fieldId, String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsGetFieldForOrg");
        }
        // verify the required parameter 'fieldId' is set
        if (fieldId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'fieldId' when calling projectsGetFieldForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsGetFieldForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("field_id", fieldId);
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/fields/{field_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2Field> returnType = new ParameterizedTypeReference<ProjectsV2Field>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get project field for user
     * Get a specific field for a user-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param fieldId The unique identifier of the field. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ProjectsV2Field
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#get-project-field-for-user">Get project field for user Documentation</a>
     */
    public ProjectsV2Field projectsGetFieldForUser(Integer projectNumber, Integer fieldId, String username) throws RestClientException {
        return projectsGetFieldForUserWithHttpInfo(projectNumber, fieldId, username).getBody();
    }

    /**
     * Get project field for user
     * Get a specific field for a user-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param fieldId The unique identifier of the field. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;ProjectsV2Field&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#get-project-field-for-user">Get project field for user Documentation</a>
     */
    public ResponseEntity<ProjectsV2Field> projectsGetFieldForUserWithHttpInfo(Integer projectNumber, Integer fieldId, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsGetFieldForUser");
        }
        // verify the required parameter 'fieldId' is set
        if (fieldId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'fieldId' when calling projectsGetFieldForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsGetFieldForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("field_id", fieldId);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/fields/{field_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2Field> returnType = new ParameterizedTypeReference<ProjectsV2Field>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get project for organization
     * Get a specific organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ProjectsV2
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/projects#get-project-for-organization">Get project for organization Documentation</a>
     */
    public ProjectsV2 projectsGetForOrg(Integer projectNumber, String org) throws RestClientException {
        return projectsGetForOrgWithHttpInfo(projectNumber, org).getBody();
    }

    /**
     * Get project for organization
     * Get a specific organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ProjectsV2&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/projects#get-project-for-organization">Get project for organization Documentation</a>
     */
    public ResponseEntity<ProjectsV2> projectsGetForOrgWithHttpInfo(Integer projectNumber, String org) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsGetForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsGetForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2> returnType = new ParameterizedTypeReference<ProjectsV2>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get project for user
     * Get a specific user-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ProjectsV2
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/projects#get-project-for-user">Get project for user Documentation</a>
     */
    public ProjectsV2 projectsGetForUser(Integer projectNumber, String username) throws RestClientException {
        return projectsGetForUserWithHttpInfo(projectNumber, username).getBody();
    }

    /**
     * Get project for user
     * Get a specific user-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @return ResponseEntity&lt;ProjectsV2&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/projects#get-project-for-user">Get project for user Documentation</a>
     */
    public ResponseEntity<ProjectsV2> projectsGetForUserWithHttpInfo(Integer projectNumber, String username) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsGetForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsGetForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2> returnType = new ParameterizedTypeReference<ProjectsV2>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an item for an organization owned project
     * Get a specific item from an organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789 or fields&#x3D;123,456,789 (optional)
     * @return ProjectsV2ItemWithContent
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#get-an-item-for-an-organization-owned-project">Get an item for an organization owned project Documentation</a>
     */
    public ProjectsV2ItemWithContent projectsGetOrgItem(Integer projectNumber, String org, Integer itemId, Object fields) throws RestClientException {
        return projectsGetOrgItemWithHttpInfo(projectNumber, org, itemId, fields).getBody();
    }

    /**
     * Get an item for an organization owned project
     * Get a specific item from an organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789 or fields&#x3D;123,456,789 (optional)
     * @return ResponseEntity&lt;ProjectsV2ItemWithContent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#get-an-item-for-an-organization-owned-project">Get an item for an organization owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2ItemWithContent> projectsGetOrgItemWithHttpInfo(Integer projectNumber, String org, Integer itemId, Object fields) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsGetOrgItem");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsGetOrgItem");
        }
        // verify the required parameter 'itemId' is set
        if (itemId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'itemId' when calling projectsGetOrgItem");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("org", org);
        uriVariables.put("item_id", itemId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/items/{item_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "fields", fields));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ProjectsV2ItemWithContent> returnType = new ParameterizedTypeReference<ProjectsV2ItemWithContent>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get an item for a user owned project
     * Get a specific item from a user-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789 or fields&#x3D;123,456,789 (optional)
     * @return ProjectsV2ItemWithContent
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#get-an-item-for-a-user-owned-project">Get an item for a user owned project Documentation</a>
     */
    public ProjectsV2ItemWithContent projectsGetUserItem(Integer projectNumber, String username, Integer itemId, Object fields) throws RestClientException {
        return projectsGetUserItemWithHttpInfo(projectNumber, username, itemId, fields).getBody();
    }

    /**
     * Get an item for a user owned project
     * Get a specific item from a user-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789 or fields&#x3D;123,456,789 (optional)
     * @return ResponseEntity&lt;ProjectsV2ItemWithContent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#get-an-item-for-a-user-owned-project">Get an item for a user owned project Documentation</a>
     */
    public ResponseEntity<ProjectsV2ItemWithContent> projectsGetUserItemWithHttpInfo(Integer projectNumber, String username, Integer itemId, Object fields) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsGetUserItem");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsGetUserItem");
        }
        // verify the required parameter 'itemId' is set
        if (itemId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'itemId' when calling projectsGetUserItem");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("username", username);
        uriVariables.put("item_id", itemId);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/items/{item_id}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "fields", fields));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<ProjectsV2ItemWithContent> returnType = new ParameterizedTypeReference<ProjectsV2ItemWithContent>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List project fields for organization
     * List all fields for a specific organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return List&lt;ProjectsV2Field&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#list-project-fields-for-organization">List project fields for organization Documentation</a>
     */
    public List<ProjectsV2Field> projectsListFieldsForOrg(Integer projectNumber, String org, Integer perPage, String before, String after) throws RestClientException {
        return projectsListFieldsForOrgWithHttpInfo(projectNumber, org, perPage, before, after).getBody();
    }

    /**
     * List project fields for organization
     * List all fields for a specific organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return ResponseEntity&lt;List&lt;ProjectsV2Field&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#list-project-fields-for-organization">List project fields for organization Documentation</a>
     */
    public ResponseEntity<List<ProjectsV2Field>> projectsListFieldsForOrgWithHttpInfo(Integer projectNumber, String org, Integer perPage, String before, String after) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsListFieldsForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsListFieldsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/fields").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<ProjectsV2Field>> returnType = new ParameterizedTypeReference<List<ProjectsV2Field>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List project fields for user
     * List all fields for a specific user-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return List&lt;ProjectsV2Field&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#list-project-fields-for-user">List project fields for user Documentation</a>
     */
    public List<ProjectsV2Field> projectsListFieldsForUser(Integer projectNumber, String username, Integer perPage, String before, String after) throws RestClientException {
        return projectsListFieldsForUserWithHttpInfo(projectNumber, username, perPage, before, after).getBody();
    }

    /**
     * List project fields for user
     * List all fields for a specific user-owned project.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @return ResponseEntity&lt;List&lt;ProjectsV2Field&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/fields#list-project-fields-for-user">List project fields for user Documentation</a>
     */
    public ResponseEntity<List<ProjectsV2Field>> projectsListFieldsForUserWithHttpInfo(Integer projectNumber, String username, Integer perPage, String before, String after) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsListFieldsForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsListFieldsForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/fields").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<ProjectsV2Field>> returnType = new ParameterizedTypeReference<List<ProjectsV2Field>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List projects for organization
     * List all projects owned by a specific organization accessible by the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param org The organization name. The name is not case sensitive. (required)
     * @param q Limit results to projects of the specified type. (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return List&lt;ProjectsV2&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/projects#list-projects-for-organization">List projects for organization Documentation</a>
     */
    public List<ProjectsV2> projectsListForOrg(String org, String q, String before, String after, Integer perPage) throws RestClientException {
        return projectsListForOrgWithHttpInfo(org, q, before, after, perPage).getBody();
    }

    /**
     * List projects for organization
     * List all projects owned by a specific organization accessible by the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param org The organization name. The name is not case sensitive. (required)
     * @param q Limit results to projects of the specified type. (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;List&lt;ProjectsV2&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/projects#list-projects-for-organization">List projects for organization Documentation</a>
     */
    public ResponseEntity<List<ProjectsV2>> projectsListForOrgWithHttpInfo(String org, String q, String before, String after, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsListForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "q", q));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<ProjectsV2>> returnType = new ParameterizedTypeReference<List<ProjectsV2>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List projects for user
     * List all projects owned by a specific user accessible by the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param username The handle for the GitHub user account. (required)
     * @param q Limit results to projects of the specified type. (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return List&lt;ProjectsV2&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/projects#list-projects-for-user">List projects for user Documentation</a>
     */
    public List<ProjectsV2> projectsListForUser(String username, String q, String before, String after, Integer perPage) throws RestClientException {
        return projectsListForUserWithHttpInfo(username, q, before, after, perPage).getBody();
    }

    /**
     * List projects for user
     * List all projects owned by a specific user accessible by the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param username The handle for the GitHub user account. (required)
     * @param q Limit results to projects of the specified type. (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;List&lt;ProjectsV2&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/projects#list-projects-for-user">List projects for user Documentation</a>
     */
    public ResponseEntity<List<ProjectsV2>> projectsListForUserWithHttpInfo(String username, String q, String before, String after, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsListForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "q", q));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<ProjectsV2>> returnType = new ParameterizedTypeReference<List<ProjectsV2>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List items for an organization owned project
     * List all items for a specific organization-owned project accessible by the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param q Search query to filter items, see [Filtering projects](https://docs.github.com/issues/planning-and-tracking-with-projects/customizing-views-in-your-project/filtering-projects) for more information. (optional)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: &#x60;fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789&#x60; or &#x60;fields&#x3D;123,456,789&#x60; (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return List&lt;ProjectsV2ItemWithContent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#list-items-for-an-organization-owned-project">List items for an organization owned project Documentation</a>
     */
    public List<ProjectsV2ItemWithContent> projectsListItemsForOrg(Integer projectNumber, String org, String q, Object fields, String before, String after, Integer perPage) throws RestClientException {
        return projectsListItemsForOrgWithHttpInfo(projectNumber, org, q, fields, before, after, perPage).getBody();
    }

    /**
     * List items for an organization owned project
     * List all items for a specific organization-owned project accessible by the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param q Search query to filter items, see [Filtering projects](https://docs.github.com/issues/planning-and-tracking-with-projects/customizing-views-in-your-project/filtering-projects) for more information. (optional)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: &#x60;fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789&#x60; or &#x60;fields&#x3D;123,456,789&#x60; (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;List&lt;ProjectsV2ItemWithContent&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#list-items-for-an-organization-owned-project">List items for an organization owned project Documentation</a>
     */
    public ResponseEntity<List<ProjectsV2ItemWithContent>> projectsListItemsForOrgWithHttpInfo(Integer projectNumber, String org, String q, Object fields, String before, String after, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsListItemsForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsListItemsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("org", org);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/items").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "q", q));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "fields", fields));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<ProjectsV2ItemWithContent>> returnType = new ParameterizedTypeReference<List<ProjectsV2ItemWithContent>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List items for a user owned project
     * List all items for a specific user-owned project accessible by the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param q Search query to filter items, see [Filtering projects](https://docs.github.com/issues/planning-and-tracking-with-projects/customizing-views-in-your-project/filtering-projects) for more information. (optional)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: &#x60;fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789&#x60; or &#x60;fields&#x3D;123,456,789&#x60; (optional)
     * @return List&lt;ProjectsV2ItemWithContent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#list-items-for-a-user-owned-project">List items for a user owned project Documentation</a>
     */
    public List<ProjectsV2ItemWithContent> projectsListItemsForUser(Integer projectNumber, String username, String before, String after, Integer perPage, String q, Object fields) throws RestClientException {
        return projectsListItemsForUserWithHttpInfo(projectNumber, username, before, after, perPage, q, fields).getBody();
    }

    /**
     * List items for a user owned project
     * List all items for a specific user-owned project accessible by the authenticated user.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @param q Search query to filter items, see [Filtering projects](https://docs.github.com/issues/planning-and-tracking-with-projects/customizing-views-in-your-project/filtering-projects) for more information. (optional)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: &#x60;fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789&#x60; or &#x60;fields&#x3D;123,456,789&#x60; (optional)
     * @return ResponseEntity&lt;List&lt;ProjectsV2ItemWithContent&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#list-items-for-a-user-owned-project">List items for a user owned project Documentation</a>
     */
    public ResponseEntity<List<ProjectsV2ItemWithContent>> projectsListItemsForUserWithHttpInfo(Integer projectNumber, String username, String before, String after, Integer perPage, String q, Object fields) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsListItemsForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsListItemsForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("username", username);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/items").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "q", q));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "fields", fields));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<ProjectsV2ItemWithContent>> returnType = new ParameterizedTypeReference<List<ProjectsV2ItemWithContent>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List items for an organization project view
     * List items in an organization project with the saved view&#x27;s filter applied.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param viewNumber The number that identifies the project view. (required)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: &#x60;fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789&#x60; or &#x60;fields&#x3D;123,456,789&#x60; (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return List&lt;ProjectsV2ItemWithContent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#list-items-for-an-organization-project-view">List items for an organization project view Documentation</a>
     */
    public List<ProjectsV2ItemWithContent> projectsListViewItemsForOrg(Integer projectNumber, String org, Integer viewNumber, Object fields, String before, String after, Integer perPage) throws RestClientException {
        return projectsListViewItemsForOrgWithHttpInfo(projectNumber, org, viewNumber, fields, before, after, perPage).getBody();
    }

    /**
     * List items for an organization project view
     * List items in an organization project with the saved view&#x27;s filter applied.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param viewNumber The number that identifies the project view. (required)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: &#x60;fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789&#x60; or &#x60;fields&#x3D;123,456,789&#x60; (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;List&lt;ProjectsV2ItemWithContent&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#list-items-for-an-organization-project-view">List items for an organization project view Documentation</a>
     */
    public ResponseEntity<List<ProjectsV2ItemWithContent>> projectsListViewItemsForOrgWithHttpInfo(Integer projectNumber, String org, Integer viewNumber, Object fields, String before, String after, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsListViewItemsForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsListViewItemsForOrg");
        }
        // verify the required parameter 'viewNumber' is set
        if (viewNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'viewNumber' when calling projectsListViewItemsForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("org", org);
        uriVariables.put("view_number", viewNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/views/{view_number}/items").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "fields", fields));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<ProjectsV2ItemWithContent>> returnType = new ParameterizedTypeReference<List<ProjectsV2ItemWithContent>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List items for a user project view
     * List items in a user project with the saved view&#x27;s filter applied.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param viewNumber The number that identifies the project view. (required)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: &#x60;fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789&#x60; or &#x60;fields&#x3D;123,456,789&#x60; (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return List&lt;ProjectsV2ItemWithContent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#list-items-for-a-user-project-view">List items for a user project view Documentation</a>
     */
    public List<ProjectsV2ItemWithContent> projectsListViewItemsForUser(Integer projectNumber, String username, Integer viewNumber, Object fields, String before, String after, Integer perPage) throws RestClientException {
        return projectsListViewItemsForUserWithHttpInfo(projectNumber, username, viewNumber, fields, before, after, perPage).getBody();
    }

    /**
     * List items for a user project view
     * List items in a user project with the saved view&#x27;s filter applied.
     * <p><b>200</b> - Response
     * <p><b>304</b> - Not modified
     * <p><b>403</b> - Forbidden
     * <p><b>401</b> - Requires authentication
     * <p><b>404</b> - Resource not found
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param viewNumber The number that identifies the project view. (required)
     * @param fields Limit results to specific fields, by their IDs. If not specified, the title field will be returned.  Example: &#x60;fields[]&#x3D;123&amp;fields[]&#x3D;456&amp;fields[]&#x3D;789&#x60; or &#x60;fields&#x3D;123,456,789&#x60; (optional)
     * @param before A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results before this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param after A cursor, as given in the [Link header](https://docs.github.com/rest/guides/using-pagination-in-the-rest-api#using-link-headers). If specified, the query only searches for results after this cursor. For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional)
     * @param perPage The number of results per page (max 100). For more information, see \&quot;[Using pagination in the REST API](https://docs.github.com/rest/using-the-rest-api/using-pagination-in-the-rest-api).\&quot; (optional, default to 30)
     * @return ResponseEntity&lt;List&lt;ProjectsV2ItemWithContent&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#list-items-for-a-user-project-view">List items for a user project view Documentation</a>
     */
    public ResponseEntity<List<ProjectsV2ItemWithContent>> projectsListViewItemsForUserWithHttpInfo(Integer projectNumber, String username, Integer viewNumber, Object fields, String before, String after, Integer perPage) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsListViewItemsForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsListViewItemsForUser");
        }
        // verify the required parameter 'viewNumber' is set
        if (viewNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'viewNumber' when calling projectsListViewItemsForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("username", username);
        uriVariables.put("view_number", viewNumber);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/views/{view_number}/items").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "fields", fields));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "before", before));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "after", after));
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "per_page", perPage));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<List<ProjectsV2ItemWithContent>> returnType = new ParameterizedTypeReference<List<ProjectsV2ItemWithContent>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update project item for organization
     * Update a specific item in an organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body Field updates to apply to the project item. Only text, number, date, single select, and iteration fields are supported. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @return ProjectsV2ItemWithContent
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#update-project-item-for-organization">Update project item for organization Documentation</a>
     */
    public ProjectsV2ItemWithContent projectsUpdateItemForOrg(ItemsItemIdBody body, Integer projectNumber, String org, Integer itemId) throws RestClientException {
        return projectsUpdateItemForOrgWithHttpInfo(body, projectNumber, org, itemId).getBody();
    }

    /**
     * Update project item for organization
     * Update a specific item in an organization-owned project.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body Field updates to apply to the project item. Only text, number, date, single select, and iteration fields are supported. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @param org The organization name. The name is not case sensitive. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @return ResponseEntity&lt;ProjectsV2ItemWithContent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#update-project-item-for-organization">Update project item for organization Documentation</a>
     */
    public ResponseEntity<ProjectsV2ItemWithContent> projectsUpdateItemForOrgWithHttpInfo(ItemsItemIdBody body, Integer projectNumber, String org, Integer itemId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsUpdateItemForOrg");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsUpdateItemForOrg");
        }
        // verify the required parameter 'org' is set
        if (org == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'org' when calling projectsUpdateItemForOrg");
        }
        // verify the required parameter 'itemId' is set
        if (itemId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'itemId' when calling projectsUpdateItemForOrg");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("org", org);
        uriVariables.put("item_id", itemId);
        String localVarPath = UriComponentsBuilder.fromPath("/orgs/{org}/projectsV2/{project_number}/items/{item_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2ItemWithContent> returnType = new ParameterizedTypeReference<ProjectsV2ItemWithContent>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update project item for user
     * Update a specific item in a user-owned project.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body Field updates to apply to the project item. Only text, number, date, single select, and iteration fields are supported. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @return ProjectsV2ItemWithContent
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#update-project-item-for-user">Update project item for user Documentation</a>
     */
    public ProjectsV2ItemWithContent projectsUpdateItemForUser(ItemsItemIdBody1 body, Integer projectNumber, String username, Integer itemId) throws RestClientException {
        return projectsUpdateItemForUserWithHttpInfo(body, projectNumber, username, itemId).getBody();
    }

    /**
     * Update project item for user
     * Update a specific item in a user-owned project.
     * <p><b>200</b> - Response
     * <p><b>401</b> - Requires authentication
     * <p><b>403</b> - Forbidden
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * @param body Field updates to apply to the project item. Only text, number, date, single select, and iteration fields are supported. (required)
     * @param projectNumber The project&#x27;s number. (required)
     * @param username The handle for the GitHub user account. (required)
     * @param itemId The unique identifier of the project item. (required)
     * @return ResponseEntity&lt;ProjectsV2ItemWithContent&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/projects/items#update-project-item-for-user">Update project item for user Documentation</a>
     */
    public ResponseEntity<ProjectsV2ItemWithContent> projectsUpdateItemForUserWithHttpInfo(ItemsItemIdBody1 body, Integer projectNumber, String username, Integer itemId) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling projectsUpdateItemForUser");
        }
        // verify the required parameter 'projectNumber' is set
        if (projectNumber == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'projectNumber' when calling projectsUpdateItemForUser");
        }
        // verify the required parameter 'username' is set
        if (username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'username' when calling projectsUpdateItemForUser");
        }
        // verify the required parameter 'itemId' is set
        if (itemId == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'itemId' when calling projectsUpdateItemForUser");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("project_number", projectNumber);
        uriVariables.put("username", username);
        uriVariables.put("item_id", itemId);
        String localVarPath = UriComponentsBuilder.fromPath("/users/{username}/projectsV2/{project_number}/items/{item_id}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ProjectsV2ItemWithContent> returnType = new ParameterizedTypeReference<ProjectsV2ItemWithContent>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
