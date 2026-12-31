package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.MultiEntityResultAncestor;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultAncestor1;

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
public class AncestorsApi {
    private ApiClient apiClient;

    public AncestorsApi() {
        this(new ApiClient());
    }

    public AncestorsApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get all ancestors of database
     * Returns all ancestors for a given database by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get database by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-database/#api-databases-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the database and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseAncestorsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseAncestors", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/ancestors", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get all ancestors of database
     * Returns all ancestors for a given database by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get database by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-database/#api-databases-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the database and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAncestor getDatabaseAncestors(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseAncestorsRequestCreation(id, limit).body(localVarReturnType);
    }

    /**
     * Get all ancestors of database
     * Returns all ancestors for a given database by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get database by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-database/#api-databases-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the database and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAncestor&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAncestor> getDatabaseAncestorsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseAncestorsRequestCreation(id, limit).toEntity(localVarReturnType);
    }

    /**
     * Get all ancestors of database
     * Returns all ancestors for a given database by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get database by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-database/#api-databases-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the database and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified database or the database was not found.
     * @param id The ID of the database.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseAncestorsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getDatabaseAncestorsRequestCreation(id, limit);
    }

    /**
     * Get all ancestors of folder
     * Returns all ancestors for a given folder by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results  (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get folder by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-smart-link/#api-folders-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the folder and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getFolderAncestorsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getFolderAncestors", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/folders/{id}/ancestors", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get all ancestors of folder
     * Returns all ancestors for a given folder by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results  (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get folder by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-smart-link/#api-folders-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the folder and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAncestor getFolderAncestors(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderAncestorsRequestCreation(id, limit).body(localVarReturnType);
    }

    /**
     * Get all ancestors of folder
     * Returns all ancestors for a given folder by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results  (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get folder by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-smart-link/#api-folders-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the folder and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAncestor&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAncestor> getFolderAncestorsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getFolderAncestorsRequestCreation(id, limit).toEntity(localVarReturnType);
    }

    /**
     * Get all ancestors of folder
     * Returns all ancestors for a given folder by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results  (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get folder by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-smart-link/#api-folders-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the folder and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified folder or the folder was not found.
     * @param id The ID of the folder.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getFolderAncestorsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getFolderAncestorsRequestCreation(id, limit);
    }

    /**
     * Get all ancestors of page
     * Returns all ancestors for a given page by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get page by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-page/#api-pages-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param id The ID of the page.
     * @param limit Maximum number of pages per result to return. If more results exist, call this endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor1
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getPageAncestorsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getPageAncestors", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAncestor1> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/pages/{id}/ancestors", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get all ancestors of page
     * Returns all ancestors for a given page by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get page by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-page/#api-pages-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param id The ID of the page.
     * @param limit Maximum number of pages per result to return. If more results exist, call this endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor1
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAncestor1 getPageAncestors(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor1> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageAncestorsRequestCreation(id, limit).body(localVarReturnType);
    }

    /**
     * Get all ancestors of page
     * Returns all ancestors for a given page by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get page by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-page/#api-pages-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param id The ID of the page.
     * @param limit Maximum number of pages per result to return. If more results exist, call this endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAncestor1&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAncestor1> getPageAncestorsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor1> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getPageAncestorsRequestCreation(id, limit).toEntity(localVarReturnType);
    }

    /**
     * Get all ancestors of page
     * Returns all ancestors for a given page by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get page by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-page/#api-pages-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified page or the page was not found.
     * @param id The ID of the page.
     * @param limit Maximum number of pages per result to return. If more results exist, call this endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getPageAncestorsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getPageAncestorsRequestCreation(id, limit);
    }

    /**
     * Get all ancestors of Smart Link in content tree
     * Returns all ancestors for a given Smart Link in the content tree by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results  (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get Smart Link in the content tree by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-smart-link/#api-embeds-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the Smart Link in the content tree and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSmartLinkAncestorsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getSmartLinkAncestors", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/embeds/{id}/ancestors", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get all ancestors of Smart Link in content tree
     * Returns all ancestors for a given Smart Link in the content tree by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results  (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get Smart Link in the content tree by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-smart-link/#api-embeds-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the Smart Link in the content tree and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAncestor getSmartLinkAncestors(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkAncestorsRequestCreation(id, limit).body(localVarReturnType);
    }

    /**
     * Get all ancestors of Smart Link in content tree
     * Returns all ancestors for a given Smart Link in the content tree by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results  (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get Smart Link in the content tree by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-smart-link/#api-embeds-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the Smart Link in the content tree and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAncestor&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAncestor> getSmartLinkAncestorsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSmartLinkAncestorsRequestCreation(id, limit).toEntity(localVarReturnType);
    }

    /**
     * Get all ancestors of Smart Link in content tree
     * Returns all ancestors for a given Smart Link in the content tree by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results  (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get Smart Link in the content tree by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-smart-link/#api-embeds-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the Smart Link in the content tree and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified Smart Link in the content tree or the Smart Link was not found.
     * @param id The ID of the Smart Link in the content tree.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSmartLinkAncestorsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSmartLinkAncestorsRequestCreation(id, limit);
    }

    /**
     * Get all ancestors of whiteboard
     * Returns all ancestors for a given whiteboard by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get whiteboard by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-whiteboard/#api-whiteboards-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the whiteboard and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getWhiteboardAncestorsRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getWhiteboardAncestors", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/whiteboards/{id}/ancestors", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get all ancestors of whiteboard
     * Returns all ancestors for a given whiteboard by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get whiteboard by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-whiteboard/#api-whiteboards-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the whiteboard and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return MultiEntityResultAncestor
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAncestor getWhiteboardAncestors(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardAncestorsRequestCreation(id, limit).body(localVarReturnType);
    }

    /**
     * Get all ancestors of whiteboard
     * Returns all ancestors for a given whiteboard by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get whiteboard by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-whiteboard/#api-whiteboards-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the whiteboard and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAncestor&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAncestor> getWhiteboardAncestorsWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAncestor> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getWhiteboardAncestorsRequestCreation(id, limit).toEntity(localVarReturnType);
    }

    /**
     * Get all ancestors of whiteboard
     * Returns all ancestors for a given whiteboard by ID in top-to-bottom order (that is, the highest ancestor is the first item in the response payload). The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available by calling this endpoint with the ID of first ancestor in the response payload.  This endpoint returns minimal information about each ancestor. To fetch more details, use a related endpoint, such as [Get whiteboard by id](https://developer.atlassian.com/cloud/confluence/rest/v2/api-group-whiteboard/#api-whiteboards-id-get).  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Permission to view the whiteboard and its corresponding space
     * <p><b>200</b> - Returned if the requested ancestors are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified whiteboard or the whiteboard was not found.
     * @param id The ID of the whiteboard.
     * @param limit Maximum number of items per result to return. If more results exist, call the endpoint with the highest ancestor&#39;s ID to fetch the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getWhiteboardAncestorsWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getWhiteboardAncestorsRequestCreation(id, limit);
    }
}
