package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.ClassificationLevel;
import ai.gebo.confluence.cloud.client.model.PostPageClassificationLevelRequest;
import ai.gebo.confluence.cloud.client.model.PostWhiteboardClassificationLevelRequest;
import ai.gebo.confluence.cloud.client.model.PutPageClassificationLevelRequest;
import ai.gebo.confluence.cloud.client.model.PutSpaceDefaultClassificationLevelRequest;
import ai.gebo.confluence.cloud.client.model.PutWhiteboardClassificationLevelRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient.ResponseSpec;
import org.springframework.web.client.RestClientResponseException;

@jakarta.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.28.0")
public class ClassificationLevelApi {
    private ApiClient apiClient;

    public ClassificationLevelApi() {
        this(new ApiClient());
    }

    public ClassificationLevelApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Delete space default classification level
     * Returns the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and [&#x60;manage/space&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space.  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the default classification level was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteSpaceDefaultClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteSpaceDefaultClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/classification-level/default", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete space default classification level
     * Returns the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and [&#x60;manage/space&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space.  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the default classification level was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteSpaceDefaultClassificationLevel(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteSpaceDefaultClassificationLevelRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Delete space default classification level
     * Returns the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and [&#x60;manage/space&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space.  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the default classification level was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteSpaceDefaultClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteSpaceDefaultClassificationLevelRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Delete space default classification level
     * Returns the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and [&#x60;manage/space&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space.  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the default classification level was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteSpaceDefaultClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return deleteSpaceDefaultClassificationLevelRequestCreation(id);
    }

    /**
     * Get blog post classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the blog post. &#39;Permission to edit the blog post is required if trying to view classification level for a draft.
     * <p><b>200</b> - Returned if the requested classification level for a blog post is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Blog post does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified blog post or the blog post was not found - The calling user does not have permission to edit the specified blog post when trying to fetch classification level for a draft
     * @param id The ID of the blog post for which classification level should be returned.
     * @param status Status of blog post from which classification level will fetched.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getBlogPostClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String status) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getBlogPostClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "status", status));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/classification-level", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get blog post classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the blog post. &#39;Permission to edit the blog post is required if trying to view classification level for a draft.
     * <p><b>200</b> - Returned if the requested classification level for a blog post is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Blog post does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified blog post or the blog post was not found - The calling user does not have permission to edit the specified blog post when trying to fetch classification level for a draft
     * @param id The ID of the blog post for which classification level should be returned.
     * @param status Status of blog post from which classification level will fetched.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ClassificationLevel getBlogPostClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String status) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostClassificationLevelRequestCreation(id, status).body(localVarReturnType);
    }

    /**
     * Get blog post classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the blog post. &#39;Permission to edit the blog post is required if trying to view classification level for a draft.
     * <p><b>200</b> - Returned if the requested classification level for a blog post is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Blog post does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified blog post or the blog post was not found - The calling user does not have permission to edit the specified blog post when trying to fetch classification level for a draft
     * @param id The ID of the blog post for which classification level should be returned.
     * @param status Status of blog post from which classification level will fetched.
     * @return ResponseEntity&lt;ClassificationLevel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ClassificationLevel> getBlogPostClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String status) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getBlogPostClassificationLevelRequestCreation(id, status).toEntity(localVarReturnType);
    }

    /**
     * Get blog post classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the blog post. &#39;Permission to edit the blog post is required if trying to view classification level for a draft.
     * <p><b>200</b> - Returned if the requested classification level for a blog post is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Blog post does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified blog post or the blog post was not found - The calling user does not have permission to edit the specified blog post when trying to fetch classification level for a draft
     * @param id The ID of the blog post for which classification level should be returned.
     * @param status Status of blog post from which classification level will fetched.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getBlogPostClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String status) throws RestClientResponseException {
        return getBlogPostClassificationLevelRequestCreation(id, status);
    }

    /**
     * Get list of classification levels
     * Returns a list of [classification levels](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level)  available.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if classifications levels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Classification levels do not exist - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permissions to access the Confluence site 
     * @return List&lt;ClassificationLevel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getClassificationLevelsRequestCreation() throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<List<ClassificationLevel>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/classification-levels", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get list of classification levels
     * Returns a list of [classification levels](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level)  available.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if classifications levels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Classification levels do not exist - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permissions to access the Confluence site 
     * @return List&lt;ClassificationLevel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public List<ClassificationLevel> getClassificationLevels() throws RestClientResponseException {
        ParameterizedTypeReference<List<ClassificationLevel>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getClassificationLevelsRequestCreation().body(localVarReturnType);
    }

    /**
     * Get list of classification levels
     * Returns a list of [classification levels](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level)  available.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if classifications levels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Classification levels do not exist - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permissions to access the Confluence site 
     * @return ResponseEntity&lt;List&lt;ClassificationLevel&gt;&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<List<ClassificationLevel>> getClassificationLevelsWithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<List<ClassificationLevel>> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getClassificationLevelsRequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Get list of classification levels
     * Returns a list of [classification levels](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level)  available.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if classifications levels are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Classification levels do not exist - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permissions to access the Confluence site 
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getClassificationLevelsWithResponseSpec() throws RestClientResponseException {
        return getClassificationLevelsRequestCreation();
    }

    /**
     * Get database classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the database.
     * <p><b>200</b> - Returned if the requested classification level for a database is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Database does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified database, or the database was not found
     * @param id The ID of the database for which classification level should be returned.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/classification-level", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get database classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the database.
     * <p><b>200</b> - Returned if the requested classification level for a database is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Database does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified database, or the database was not found
     * @param id The ID of the database for which classification level should be returned.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ClassificationLevel getDatabaseClassificationLevel(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseClassificationLevelRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get database classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the database.
     * <p><b>200</b> - Returned if the requested classification level for a database is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Database does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified database, or the database was not found
     * @param id The ID of the database for which classification level should be returned.
     * @return ResponseEntity&lt;ClassificationLevel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ClassificationLevel> getDatabaseClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseClassificationLevelRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get database classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the database.
     * <p><b>200</b> - Returned if the requested classification level for a database is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Database does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified database, or the database was not found
     * @param id The ID of the database for which classification level should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getDatabaseClassificationLevelRequestCreation(id);
    }

    /**
     * Get page classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the page. &#39;Permission to edit the page is required if trying to view classification level for a draft.
     * <p><b>200</b> - Returned if the requested classification level for a page is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Page does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified page or the page was not found - The calling user does not have permission to edit the specified page when trying to fetch classification level for a draft
     * @param id The ID of the page for which classification level should be returned.
     * @param status Status of page from which classification level will fetched.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String status) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "status", status));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/classification-level", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get page classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the page. &#39;Permission to edit the page is required if trying to view classification level for a draft.
     * <p><b>200</b> - Returned if the requested classification level for a page is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Page does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified page or the page was not found - The calling user does not have permission to edit the specified page when trying to fetch classification level for a draft
     * @param id The ID of the page for which classification level should be returned.
     * @param status Status of page from which classification level will fetched.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ClassificationLevel getPageClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String status) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageClassificationLevelRequestCreation(id, status).body(localVarReturnType);
    }

    /**
     * Get page classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the page. &#39;Permission to edit the page is required if trying to view classification level for a draft.
     * <p><b>200</b> - Returned if the requested classification level for a page is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Page does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified page or the page was not found - The calling user does not have permission to edit the specified page when trying to fetch classification level for a draft
     * @param id The ID of the page for which classification level should be returned.
     * @param status Status of page from which classification level will fetched.
     * @return ResponseEntity&lt;ClassificationLevel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ClassificationLevel> getPageClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String status) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageClassificationLevelRequestCreation(id, status).toEntity(localVarReturnType);
    }

    /**
     * Get page classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the page. &#39;Permission to edit the page is required if trying to view classification level for a draft.
     * <p><b>200</b> - Returned if the requested classification level for a page is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Page does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified page or the page was not found - The calling user does not have permission to edit the specified page when trying to fetch classification level for a draft
     * @param id The ID of the page for which classification level should be returned.
     * @param status Status of page from which classification level will fetched.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable String status) throws RestClientResponseException {
        return getPageClassificationLevelRequestCreation(id, status);
    }

    /**
     * Get space default classification level
     * Returns the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the space.
     * <p><b>200</b> - Returned if the requested default classification level for a space is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Default classification level is not applied to the space - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be returned.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpaceDefaultClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSpaceDefaultClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/classification-level/default", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space default classification level
     * Returns the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the space.
     * <p><b>200</b> - Returned if the requested default classification level for a space is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Default classification level is not applied to the space - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be returned.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ClassificationLevel getSpaceDefaultClassificationLevel(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceDefaultClassificationLevelRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get space default classification level
     * Returns the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the space.
     * <p><b>200</b> - Returned if the requested default classification level for a space is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Default classification level is not applied to the space - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be returned.
     * @return ResponseEntity&lt;ClassificationLevel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ClassificationLevel> getSpaceDefaultClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpaceDefaultClassificationLevelRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get space default classification level
     * Returns the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the space.
     * <p><b>200</b> - Returned if the requested default classification level for a space is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Default classification level is not applied to the space - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpaceDefaultClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getSpaceDefaultClassificationLevelRequestCreation(id);
    }

    /**
     * Get whiteboard classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested classification level for a whiteboard is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Whiteboard does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified whiteboard, or the whiteboard was not found
     * @param id The ID of the whiteboard for which classification level should be returned.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getWhiteboardClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getWhiteboardClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/classification-level", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get whiteboard classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested classification level for a whiteboard is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Whiteboard does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified whiteboard, or the whiteboard was not found
     * @param id The ID of the whiteboard for which classification level should be returned.
     * @return ClassificationLevel
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ClassificationLevel getWhiteboardClassificationLevel(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardClassificationLevelRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Get whiteboard classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested classification level for a whiteboard is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Whiteboard does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified whiteboard, or the whiteboard was not found
     * @param id The ID of the whiteboard for which classification level should be returned.
     * @return ResponseEntity&lt;ClassificationLevel&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<ClassificationLevel> getWhiteboardClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<ClassificationLevel> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardClassificationLevelRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Get whiteboard classification level
     * Returns the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the whiteboard.
     * <p><b>200</b> - Returned if the requested classification level for a whiteboard is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Whiteboard does not have a classification level applied - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified whiteboard, or the whiteboard was not found
     * @param id The ID of the whiteboard for which classification level should be returned.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getWhiteboardClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return getWhiteboardClassificationLevelRequestCreation(id);
    }

    /**
     * Reset blog post classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post for the space   [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the blog post.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified blog post or the blog post was not found
     * @param id The ID of the blog post for which classification level should be updated.
     * @param postPageClassificationLevelRequest The postPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec postBlogPostClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostPageClassificationLevelRequest postPageClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling postBlogPostClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'postPageClassificationLevelRequest' is set
        if (postPageClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'postPageClassificationLevelRequest' when calling postBlogPostClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/classification-level/reset", HttpMethod.POST, pathParams, localVarQueryParams, postPageClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Reset blog post classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post for the space   [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the blog post.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified blog post or the blog post was not found
     * @param id The ID of the blog post for which classification level should be updated.
     * @param postPageClassificationLevelRequest The postPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void postBlogPostClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostPageClassificationLevelRequest postPageClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        postBlogPostClassificationLevelRequestCreation(id, postPageClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Reset blog post classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post for the space   [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the blog post.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified blog post or the blog post was not found
     * @param id The ID of the blog post for which classification level should be updated.
     * @param postPageClassificationLevelRequest The postPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> postBlogPostClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostPageClassificationLevelRequest postPageClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return postBlogPostClassificationLevelRequestCreation(id, postPageClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Reset blog post classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post for the space   [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the blog post.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified blog post or the blog post was not found
     * @param id The ID of the blog post for which classification level should be updated.
     * @param postPageClassificationLevelRequest The postPageClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec postBlogPostClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostPageClassificationLevelRequest postPageClassificationLevelRequest) throws RestClientResponseException {
        return postBlogPostClassificationLevelRequestCreation(id, postPageClassificationLevelRequest);
    }

    /**
     * Reset database classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the database.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified database, or the database was not found
     * @param id The ID of the database for which classification level should be updated.
     * @param postWhiteboardClassificationLevelRequest The postWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec postDatabaseClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostWhiteboardClassificationLevelRequest postWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling postDatabaseClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'postWhiteboardClassificationLevelRequest' is set
        if (postWhiteboardClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'postWhiteboardClassificationLevelRequest' when calling postDatabaseClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/classification-level/reset", HttpMethod.POST, pathParams, localVarQueryParams, postWhiteboardClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Reset database classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the database.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified database, or the database was not found
     * @param id The ID of the database for which classification level should be updated.
     * @param postWhiteboardClassificationLevelRequest The postWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void postDatabaseClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostWhiteboardClassificationLevelRequest postWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        postDatabaseClassificationLevelRequestCreation(id, postWhiteboardClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Reset database classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the database.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified database, or the database was not found
     * @param id The ID of the database for which classification level should be updated.
     * @param postWhiteboardClassificationLevelRequest The postWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> postDatabaseClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostWhiteboardClassificationLevelRequest postWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return postDatabaseClassificationLevelRequestCreation(id, postWhiteboardClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Reset database classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the database.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified database, or the database was not found
     * @param id The ID of the database for which classification level should be updated.
     * @param postWhiteboardClassificationLevelRequest The postWhiteboardClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec postDatabaseClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostWhiteboardClassificationLevelRequest postWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        return postDatabaseClassificationLevelRequestCreation(id, postWhiteboardClassificationLevelRequest);
    }

    /**
     * Reset page classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the page.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified page or the page was not found
     * @param id The ID of the page for which classification level should be updated.
     * @param postPageClassificationLevelRequest The postPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec postPageClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostPageClassificationLevelRequest postPageClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling postPageClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'postPageClassificationLevelRequest' is set
        if (postPageClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'postPageClassificationLevelRequest' when calling postPageClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/classification-level/reset", HttpMethod.POST, pathParams, localVarQueryParams, postPageClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Reset page classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the page.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified page or the page was not found
     * @param id The ID of the page for which classification level should be updated.
     * @param postPageClassificationLevelRequest The postPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void postPageClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostPageClassificationLevelRequest postPageClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        postPageClassificationLevelRequestCreation(id, postPageClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Reset page classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the page.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified page or the page was not found
     * @param id The ID of the page for which classification level should be updated.
     * @param postPageClassificationLevelRequest The postPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> postPageClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostPageClassificationLevelRequest postPageClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return postPageClassificationLevelRequestCreation(id, postPageClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Reset page classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the page.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified page or the page was not found
     * @param id The ID of the page for which classification level should be updated.
     * @param postPageClassificationLevelRequest The postPageClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec postPageClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostPageClassificationLevelRequest postPageClassificationLevelRequest) throws RestClientResponseException {
        return postPageClassificationLevelRequestCreation(id, postPageClassificationLevelRequest);
    }

    /**
     * Reset whiteboard classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the whiteboard.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified whiteboard, or the whiteboard was not found
     * @param id The ID of the whiteboard for which classification level should be updated.
     * @param postWhiteboardClassificationLevelRequest The postWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec postWhiteboardClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostWhiteboardClassificationLevelRequest postWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling postWhiteboardClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'postWhiteboardClassificationLevelRequest' is set
        if (postWhiteboardClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'postWhiteboardClassificationLevelRequest' when calling postWhiteboardClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/classification-level/reset", HttpMethod.POST, pathParams, localVarQueryParams, postWhiteboardClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Reset whiteboard classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the whiteboard.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified whiteboard, or the whiteboard was not found
     * @param id The ID of the whiteboard for which classification level should be updated.
     * @param postWhiteboardClassificationLevelRequest The postWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void postWhiteboardClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostWhiteboardClassificationLevelRequest postWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        postWhiteboardClassificationLevelRequestCreation(id, postWhiteboardClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Reset whiteboard classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the whiteboard.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified whiteboard, or the whiteboard was not found
     * @param id The ID of the whiteboard for which classification level should be updated.
     * @param postWhiteboardClassificationLevelRequest The postWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> postWhiteboardClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostWhiteboardClassificationLevelRequest postWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return postWhiteboardClassificationLevelRequestCreation(id, postWhiteboardClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Reset whiteboard classification level
     * Resets the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard for the space  [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to view the whiteboard.
     * <p><b>204</b> - Returned if the classification level was successfully reset.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified whiteboard, or the whiteboard was not found
     * @param id The ID of the whiteboard for which classification level should be updated.
     * @param postWhiteboardClassificationLevelRequest The postWhiteboardClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec postWhiteboardClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PostWhiteboardClassificationLevelRequest postWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        return postWhiteboardClassificationLevelRequestCreation(id, postWhiteboardClassificationLevelRequest);
    }

    /**
     * Update blog post classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the blog post.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified blog post or the blog post was not found
     * @param id The ID of the blog post for which classification level should be updated.
     * @param putPageClassificationLevelRequest The putPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec putBlogPostClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutPageClassificationLevelRequest putPageClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling putBlogPostClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'putPageClassificationLevelRequest' is set
        if (putPageClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'putPageClassificationLevelRequest' when calling putBlogPostClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/blogposts/{id}/classification-level", HttpMethod.PUT, pathParams, localVarQueryParams, putPageClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update blog post classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the blog post.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified blog post or the blog post was not found
     * @param id The ID of the blog post for which classification level should be updated.
     * @param putPageClassificationLevelRequest The putPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void putBlogPostClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutPageClassificationLevelRequest putPageClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        putBlogPostClassificationLevelRequestCreation(id, putPageClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Update blog post classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the blog post.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified blog post or the blog post was not found
     * @param id The ID of the blog post for which classification level should be updated.
     * @param putPageClassificationLevelRequest The putPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> putBlogPostClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutPageClassificationLevelRequest putPageClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return putBlogPostClassificationLevelRequestCreation(id, putPageClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Update blog post classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific blog post.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the blog post.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified blog post or the blog post was not found
     * @param id The ID of the blog post for which classification level should be updated.
     * @param putPageClassificationLevelRequest The putPageClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec putBlogPostClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutPageClassificationLevelRequest putPageClassificationLevelRequest) throws RestClientResponseException {
        return putBlogPostClassificationLevelRequestCreation(id, putPageClassificationLevelRequest);
    }

    /**
     * Update database classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the database.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified database - The database or the classification level was not found
     * @param id The ID of the database for which classification level should be updated.
     * @param putWhiteboardClassificationLevelRequest The putWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec putDatabaseClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutWhiteboardClassificationLevelRequest putWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling putDatabaseClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'putWhiteboardClassificationLevelRequest' is set
        if (putWhiteboardClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'putWhiteboardClassificationLevelRequest' when calling putDatabaseClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/classification-level", HttpMethod.PUT, pathParams, localVarQueryParams, putWhiteboardClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update database classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the database.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified database - The database or the classification level was not found
     * @param id The ID of the database for which classification level should be updated.
     * @param putWhiteboardClassificationLevelRequest The putWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void putDatabaseClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutWhiteboardClassificationLevelRequest putWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        putDatabaseClassificationLevelRequestCreation(id, putWhiteboardClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Update database classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the database.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified database - The database or the classification level was not found
     * @param id The ID of the database for which classification level should be updated.
     * @param putWhiteboardClassificationLevelRequest The putWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> putDatabaseClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutWhiteboardClassificationLevelRequest putWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return putDatabaseClassificationLevelRequestCreation(id, putWhiteboardClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Update database classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the database.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified database - The database or the classification level was not found
     * @param id The ID of the database for which classification level should be updated.
     * @param putWhiteboardClassificationLevelRequest The putWhiteboardClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec putDatabaseClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutWhiteboardClassificationLevelRequest putWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        return putDatabaseClassificationLevelRequestCreation(id, putWhiteboardClassificationLevelRequest);
    }

    /**
     * Update page classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the page.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified page or the page was not found
     * @param id The ID of the page for which classification level should be updated.
     * @param putPageClassificationLevelRequest The putPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec putPageClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutPageClassificationLevelRequest putPageClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling putPageClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'putPageClassificationLevelRequest' is set
        if (putPageClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'putPageClassificationLevelRequest' when calling putPageClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/classification-level", HttpMethod.PUT, pathParams, localVarQueryParams, putPageClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update page classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the page.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified page or the page was not found
     * @param id The ID of the page for which classification level should be updated.
     * @param putPageClassificationLevelRequest The putPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void putPageClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutPageClassificationLevelRequest putPageClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        putPageClassificationLevelRequestCreation(id, putPageClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Update page classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the page.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified page or the page was not found
     * @param id The ID of the page for which classification level should be updated.
     * @param putPageClassificationLevelRequest The putPageClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> putPageClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutPageClassificationLevelRequest putPageClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return putPageClassificationLevelRequestCreation(id, putPageClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Update page classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific page.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the page.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified page or the page was not found
     * @param id The ID of the page for which classification level should be updated.
     * @param putPageClassificationLevelRequest The putPageClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec putPageClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutPageClassificationLevelRequest putPageClassificationLevelRequest) throws RestClientResponseException {
        return putPageClassificationLevelRequestCreation(id, putPageClassificationLevelRequest);
    }

    /**
     * Update space default classification level
     * Update the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and [&#x60;manage/space&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space.  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the default classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be updated.
     * @param putSpaceDefaultClassificationLevelRequest The putSpaceDefaultClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec putSpaceDefaultClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutSpaceDefaultClassificationLevelRequest putSpaceDefaultClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling putSpaceDefaultClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'putSpaceDefaultClassificationLevelRequest' is set
        if (putSpaceDefaultClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'putSpaceDefaultClassificationLevelRequest' when calling putSpaceDefaultClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{id}/classification-level/default", HttpMethod.PUT, pathParams, localVarQueryParams, putSpaceDefaultClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update space default classification level
     * Update the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and [&#x60;manage/space&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space.  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the default classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be updated.
     * @param putSpaceDefaultClassificationLevelRequest The putSpaceDefaultClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void putSpaceDefaultClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutSpaceDefaultClassificationLevelRequest putSpaceDefaultClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        putSpaceDefaultClassificationLevelRequestCreation(id, putSpaceDefaultClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Update space default classification level
     * Update the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and [&#x60;manage/space&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space.  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the default classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be updated.
     * @param putSpaceDefaultClassificationLevelRequest The putSpaceDefaultClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> putSpaceDefaultClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutSpaceDefaultClassificationLevelRequest putSpaceDefaultClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return putSpaceDefaultClassificationLevelRequestCreation(id, putSpaceDefaultClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Update space default classification level
     * Update the [default classification level](https://support.atlassian.com/security-and-access-policies/docs/what-is-a-default-classification-level/)  for a specific space.  **[Permissions](https://support.atlassian.com/confluence-cloud/docs/what-are-confluences-roles/) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and [&#x60;manage/space&#x60;](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) permission for the space.  **Note:** To find the display name for each permission ID, call the [Get available space permissions](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-space-permissions/#api-space-permissions-get) API.
     * <p><b>204</b> - Returned if the default classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to view the specified space or the space was not found
     * @param id The ID of the space for which default classification level should be updated.
     * @param putSpaceDefaultClassificationLevelRequest The putSpaceDefaultClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec putSpaceDefaultClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutSpaceDefaultClassificationLevelRequest putSpaceDefaultClassificationLevelRequest) throws RestClientResponseException {
        return putSpaceDefaultClassificationLevelRequestCreation(id, putSpaceDefaultClassificationLevelRequest);
    }

    /**
     * Update whiteboard classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the whiteboard.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified whiteboard - The whiteboard or classification level was not found
     * @param id The ID of the whiteboard for which classification level should be updated.
     * @param putWhiteboardClassificationLevelRequest The putWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec putWhiteboardClassificationLevelRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutWhiteboardClassificationLevelRequest putWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling putWhiteboardClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'putWhiteboardClassificationLevelRequest' is set
        if (putWhiteboardClassificationLevelRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'putWhiteboardClassificationLevelRequest' when calling putWhiteboardClassificationLevel", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/classification-level", HttpMethod.PUT, pathParams, localVarQueryParams, putWhiteboardClassificationLevelRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update whiteboard classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the whiteboard.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified whiteboard - The whiteboard or classification level was not found
     * @param id The ID of the whiteboard for which classification level should be updated.
     * @param putWhiteboardClassificationLevelRequest The putWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void putWhiteboardClassificationLevel(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutWhiteboardClassificationLevelRequest putWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        putWhiteboardClassificationLevelRequestCreation(id, putWhiteboardClassificationLevelRequest).body(localVarReturnType);
    }

    /**
     * Update whiteboard classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the whiteboard.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified whiteboard - The whiteboard or classification level was not found
     * @param id The ID of the whiteboard for which classification level should be updated.
     * @param putWhiteboardClassificationLevelRequest The putWhiteboardClassificationLevelRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> putWhiteboardClassificationLevelWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutWhiteboardClassificationLevelRequest putWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return putWhiteboardClassificationLevelRequestCreation(id, putWhiteboardClassificationLevelRequest).toEntity(localVarReturnType);
    }

    /**
     * Update whiteboard classification level
     * Updates the [classification level](https://developer.atlassian.com/cloud/admin/dlp/rest/intro/#Classification%20level) for a specific whiteboard.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: &#39;Permission to access the Confluence site (&#39;Can use&#39; global permission) and permission to edit the whiteboard.
     * <p><b>204</b> - Returned if the classification level was successfully updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - Site&#39;s edition does not have entitlement(s) for [data classification](https://support.atlassian.com/security-and-access-policies/docs/what-is-data-classification/) - The calling user does not have permission to edit the specified whiteboard - The whiteboard or classification level was not found
     * @param id The ID of the whiteboard for which classification level should be updated.
     * @param putWhiteboardClassificationLevelRequest The putWhiteboardClassificationLevelRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec putWhiteboardClassificationLevelWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull PutWhiteboardClassificationLevelRequest putWhiteboardClassificationLevelRequest) throws RestClientResponseException {
        return putWhiteboardClassificationLevelRequestCreation(id, putWhiteboardClassificationLevelRequest);
    }
}
