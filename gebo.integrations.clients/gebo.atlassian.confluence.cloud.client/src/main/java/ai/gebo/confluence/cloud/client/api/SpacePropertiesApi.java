package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.MultiEntityResultSpaceProperty;
import ai.gebo.confluence.cloud.client.model.SpaceProperty;
import ai.gebo.confluence.cloud.client.model.SpacePropertyCreateRequest;
import ai.gebo.confluence.cloud.client.model.SpacePropertyUpdateRequest;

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
public class SpacePropertiesApi {
    private ApiClient apiClient;

    public SpacePropertiesApi() {
        this(new ApiClient());
    }

    public SpacePropertiesApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create space property in space
     * Creates a new space property.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>201</b> - Returned if the space property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space for which space properties should be returned.
     * @param spacePropertyCreateRequest The space property to be created
     * @return SpaceProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createSpacePropertyRequestCreation(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull SpacePropertyCreateRequest spacePropertyCreateRequest) throws RestClientResponseException {
        // verify the required parameter 'spaceId' is set
        if (spaceId == null) {
            throw new RestClientResponseException("Missing the required parameter 'spaceId' when calling createSpaceProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'spacePropertyCreateRequest' is set
        if (spacePropertyCreateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'spacePropertyCreateRequest' when calling createSpaceProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("space-id", spaceId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{space-id}/properties", HttpMethod.POST, pathParams, localVarQueryParams, spacePropertyCreateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create space property in space
     * Creates a new space property.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>201</b> - Returned if the space property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space for which space properties should be returned.
     * @param spacePropertyCreateRequest The space property to be created
     * @return SpaceProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public SpaceProperty createSpaceProperty(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull SpacePropertyCreateRequest spacePropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSpacePropertyRequestCreation(spaceId, spacePropertyCreateRequest).body(localVarReturnType);
    }

    /**
     * Create space property in space
     * Creates a new space property.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>201</b> - Returned if the space property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space for which space properties should be returned.
     * @param spacePropertyCreateRequest The space property to be created
     * @return ResponseEntity&lt;SpaceProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<SpaceProperty> createSpacePropertyWithHttpInfo(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull SpacePropertyCreateRequest spacePropertyCreateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createSpacePropertyRequestCreation(spaceId, spacePropertyCreateRequest).toEntity(localVarReturnType);
    }

    /**
     * Create space property in space
     * Creates a new space property.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>201</b> - Returned if the space property was created successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space for which space properties should be returned.
     * @param spacePropertyCreateRequest The space property to be created
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createSpacePropertyWithResponseSpec(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull SpacePropertyCreateRequest spacePropertyCreateRequest) throws RestClientResponseException {
        return createSpacePropertyRequestCreation(spaceId, spacePropertyCreateRequest);
    }

    /**
     * Delete space property by id
     * Deletes a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>204</b> - Returned if the space property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteSpacePropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'spaceId' is set
        if (spaceId == null) {
            throw new RestClientResponseException("Missing the required parameter 'spaceId' when calling deleteSpacePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling deleteSpacePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("space-id", spaceId);
        pathParams.put("property-id", propertyId);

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
        return apiClient.invokeAPI("/spaces/{space-id}/properties/{property-id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete space property by id
     * Deletes a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>204</b> - Returned if the space property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteSpacePropertyById(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteSpacePropertyByIdRequestCreation(spaceId, propertyId).body(localVarReturnType);
    }

    /**
     * Delete space property by id
     * Deletes a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>204</b> - Returned if the space property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteSpacePropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteSpacePropertyByIdRequestCreation(spaceId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Delete space property by id
     * Deletes a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>204</b> - Returned if the space property was deleted successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteSpacePropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return deleteSpacePropertyByIdRequestCreation(spaceId, propertyId);
    }

    /**
     * Get space properties in space
     * Returns all properties for the given space. Space properties are a key-value storage associated with a space. The limit parameter specifies the maximum number of results returned in a single response. Use the &#x60;link&#x60; response header to paginate through additional results.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space.
     * <p><b>200</b> - Returned if the requested space properties are returned. &#x60;results&#x60; may be empty if no results were found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space for which space properties should be returned.
     * @param key The key of the space property to retrieve. This should be used when a user knows the key of their property, but needs to retrieve the id for use in other methods.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpaceProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpacePropertiesRequestCreation(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // verify the required parameter 'spaceId' is set
        if (spaceId == null) {
            throw new RestClientResponseException("Missing the required parameter 'spaceId' when calling getSpaceProperties", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("space-id", spaceId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "key", key));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultSpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{space-id}/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space properties in space
     * Returns all properties for the given space. Space properties are a key-value storage associated with a space. The limit parameter specifies the maximum number of results returned in a single response. Use the &#x60;link&#x60; response header to paginate through additional results.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space.
     * <p><b>200</b> - Returned if the requested space properties are returned. &#x60;results&#x60; may be empty if no results were found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space for which space properties should be returned.
     * @param key The key of the space property to retrieve. This should be used when a user knows the key of their property, but needs to retrieve the id for use in other methods.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultSpaceProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultSpaceProperty getSpaceProperties(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacePropertiesRequestCreation(spaceId, key, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get space properties in space
     * Returns all properties for the given space. Space properties are a key-value storage associated with a space. The limit parameter specifies the maximum number of results returned in a single response. Use the &#x60;link&#x60; response header to paginate through additional results.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space.
     * <p><b>200</b> - Returned if the requested space properties are returned. &#x60;results&#x60; may be empty if no results were found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space for which space properties should be returned.
     * @param key The key of the space property to retrieve. This should be used when a user knows the key of their property, but needs to retrieve the id for use in other methods.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultSpaceProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultSpaceProperty> getSpacePropertiesWithHttpInfo(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultSpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacePropertiesRequestCreation(spaceId, key, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get space properties in space
     * Returns all properties for the given space. Space properties are a key-value storage associated with a space. The limit parameter specifies the maximum number of results returned in a single response. Use the &#x60;link&#x60; response header to paginate through additional results.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space.
     * <p><b>200</b> - Returned if the requested space properties are returned. &#x60;results&#x60; may be empty if no results were found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space for which space properties should be returned.
     * @param key The key of the space property to retrieve. This should be used when a user knows the key of their property, but needs to retrieve the id for use in other methods.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of pages per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpacePropertiesWithResponseSpec(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nullable String key, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getSpacePropertiesRequestCreation(spaceId, key, cursor, limit);
    }

    /**
     * Get space property by id
     * Retrieve a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space.
     * <p><b>200</b> - Returned if the space property was retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be retrieved.
     * @return SpaceProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getSpacePropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        // verify the required parameter 'spaceId' is set
        if (spaceId == null) {
            throw new RestClientResponseException("Missing the required parameter 'spaceId' when calling getSpacePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling getSpacePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("space-id", spaceId);
        pathParams.put("property-id", propertyId);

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

        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{space-id}/properties/{property-id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get space property by id
     * Retrieve a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space.
     * <p><b>200</b> - Returned if the space property was retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be retrieved.
     * @return SpaceProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public SpaceProperty getSpacePropertyById(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacePropertyByIdRequestCreation(spaceId, propertyId).body(localVarReturnType);
    }

    /**
     * Get space property by id
     * Retrieve a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space.
     * <p><b>200</b> - Returned if the space property was retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be retrieved.
     * @return ResponseEntity&lt;SpaceProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<SpaceProperty> getSpacePropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getSpacePropertyByIdRequestCreation(spaceId, propertyId).toEntity(localVarReturnType);
    }

    /**
     * Get space property by id
     * Retrieve a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;View&#39; permission for the space.
     * <p><b>200</b> - Returned if the space property was retrieved.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be retrieved.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getSpacePropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId) throws RestClientResponseException {
        return getSpacePropertyByIdRequestCreation(spaceId, propertyId);
    }

    /**
     * Update space property by id
     * Update a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>200</b> - Returned if the space property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param spacePropertyUpdateRequest The space property to be updated.
     * @return SpaceProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateSpacePropertyByIdRequestCreation(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull SpacePropertyUpdateRequest spacePropertyUpdateRequest) throws RestClientResponseException {
        // verify the required parameter 'spaceId' is set
        if (spaceId == null) {
            throw new RestClientResponseException("Missing the required parameter 'spaceId' when calling updateSpacePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'propertyId' is set
        if (propertyId == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyId' when calling updateSpacePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'spacePropertyUpdateRequest' is set
        if (spacePropertyUpdateRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'spacePropertyUpdateRequest' when calling updateSpacePropertyById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("space-id", spaceId);
        pathParams.put("property-id", propertyId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/spaces/{space-id}/properties/{property-id}", HttpMethod.PUT, pathParams, localVarQueryParams, spacePropertyUpdateRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update space property by id
     * Update a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>200</b> - Returned if the space property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param spacePropertyUpdateRequest The space property to be updated.
     * @return SpaceProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public SpaceProperty updateSpacePropertyById(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull SpacePropertyUpdateRequest spacePropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateSpacePropertyByIdRequestCreation(spaceId, propertyId, spacePropertyUpdateRequest).body(localVarReturnType);
    }

    /**
     * Update space property by id
     * Update a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>200</b> - Returned if the space property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param spacePropertyUpdateRequest The space property to be updated.
     * @return ResponseEntity&lt;SpaceProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<SpaceProperty> updateSpacePropertyByIdWithHttpInfo(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull SpacePropertyUpdateRequest spacePropertyUpdateRequest) throws RestClientResponseException {
        ParameterizedTypeReference<SpaceProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateSpacePropertyByIdRequestCreation(spaceId, propertyId, spacePropertyUpdateRequest).toEntity(localVarReturnType);
    }

    /**
     * Update space property by id
     * Update a space property by its id.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission) and &#39;Admin&#39; permission for the space.
     * <p><b>200</b> - Returned if the space property was updated successfully.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the specified space or the space was not found.
     * @param spaceId The ID of the space the property belongs to.
     * @param propertyId The ID of the property to be updated.
     * @param spacePropertyUpdateRequest The space property to be updated.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateSpacePropertyByIdWithResponseSpec(@jakarta.annotation.Nonnull Long spaceId, @jakarta.annotation.Nonnull Long propertyId, @jakarta.annotation.Nonnull SpacePropertyUpdateRequest spacePropertyUpdateRequest) throws RestClientResponseException {
        return updateSpacePropertyByIdRequestCreation(spaceId, propertyId, spacePropertyUpdateRequest);
    }
}
